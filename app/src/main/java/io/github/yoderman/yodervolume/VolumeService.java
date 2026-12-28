package io.github.yoderman.yodervolume;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioManager;
import android.media.IVolumeController;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

/**
 * Does both jobs while other apps are on the screen: takes the system popup's place (Android tells
 * us about volume changes instead of telling it), and turns the volume up with GPS speed.
 */
public class VolumeService extends Service {
    private static final String TAG = "VolumeService";
    private static final int TYPE_VOLUME_OVERLAY = 2020; // Above the status bar. System apps only.
    private static final float MPH = 2.23694f; // From metres a second.
    private static final long LOST_MILLIS = 120_000;
    private static final long OWN_CHANGE_MILLIS = 700;

    static boolean barRunning;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Leveler leveler = new Leveler();
    private Boost boost;
    private AudioManager audio;
    private LocationManager locations;
    private VolumeBar bar;
    private boolean listening;
    private boolean takenOver;
    private long changedByUsAt = -OWN_CHANGE_MILLIS;

    /** Starts, updates or stops the service to match the settings. */
    static void sync(Context context) {
        Intent service = new Intent(context, VolumeService.class);
        // With nothing to do it still has to run once if some of the volume is its own.
        if (Settings.bar(context) || Settings.level(context) != Level.OFF || Settings.added(context) > 0
                || barRunning) {
            context.startForegroundService(service);
        }
    }

    private final IVolumeController.Stub controller = new IVolumeController.Stub() {
        @Override public void volumeChanged(int stream, int flags) {
            handler.post(() -> {
                if (!barRunning) return;
                boolean asked = (flags & AudioManager.FLAG_SHOW_UI) != 0;
                // Speed volume's own steps pass silently.
                boolean ours = SystemClock.elapsedRealtime() - changedByUsAt < OWN_CHANGE_MILLIS;
                if (asked || (stream == AudioManager.STREAM_MUSIC && !ours)) bar.show(stream);
            });
        }

        @Override public void dismiss() {
            handler.post(() -> bar.remove());
        }

        @Override public void displaySafeVolumeWarning(int flags) {}

        @Override public void masterMuteChanged(int flags) {}

        @Override public void setLayoutDirection(int layoutDirection) {}

        @Override public void setA11yMode(int mode) {}
    };

    // No speed for a long while: GPS is off or lost, and the car may well have stopped.
    private final Runnable lost = () -> {
        leveler.forget();
        apply(0);
    };

    // Android 9 calls all of these, so none can be left to the newer SDK's default versions.
    private final LocationListener listener = new LocationListener() {
        @Override public void onLocationChanged(Location fix) {
            Level level = Settings.level(VolumeService.this);
            if (!fix.hasSpeed() || level == Level.OFF) return;
            leveler.update(Settings.steps(VolumeService.this, level), fix.getSpeed() * MPH,
                    SystemClock.elapsedRealtime());
            apply(leveler.step());
            handler.removeCallbacks(lost);
            handler.postDelayed(lost, LOST_MILLIS);
        }

        @Override public void onProviderEnabled(String provider) {}

        @Override public void onProviderDisabled(String provider) {}

        @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
    };

    @Override public void onCreate() {
        super.onCreate();
        audio = getSystemService(AudioManager.class);
        locations = getSystemService(LocationManager.class);
        boost = new Boost(Settings.added(this));
        bar = new VolumeBar(this, TYPE_VOLUME_OVERLAY);
        NotificationManager notes = getSystemService(NotificationManager.class);
        notes.createNotificationChannel(new NotificationChannel(
                TAG, getString(R.string.app_name), NotificationManager.IMPORTANCE_MIN));
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, new Notification.Builder(this, TAG)
                .setSmallIcon(R.drawable.icon)
                .setContentTitle(getString(R.string.notification))
                .build());
        boolean wantBar = Settings.bar(this);
        if (wantBar && !takenOver) takeOver();
        barRunning = wantBar && takenOver;
        if (!barRunning) bar.remove();
        if (Settings.level(this) != Level.OFF) listen();
        else stopListening();
        // Android keeps sending a volume controller its changes while the process lives, so once
        // taken over the service stays, and a restart gives the popup back.
        if (!wantBar && !listening && !takenOver) {
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    private void takeOver() {
        try {
            // Hidden from ordinary apps, open to apps signed with the system's key.
            AudioManager.class.getMethod("setVolumeController", IVolumeController.class)
                    .invoke(audio, controller);
            takenOver = true;
        } catch (ReflectiveOperationException refused) {
            Log.e(TAG, "Could not take over from the system popup", refused);
        }
    }

    @SuppressLint("MissingPermission") // The system has it.
    private void listen() {
        if (listening || !locations.getAllProviders().contains(LocationManager.GPS_PROVIDER)) return;
        apply(0); // Takes back what an earlier run left behind.
        locations.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, listener);
        listening = true;
    }

    private void stopListening() {
        handler.removeCallbacks(lost);
        if (listening) locations.removeUpdates(listener);
        listening = false;
        leveler.forget();
        apply(0);
    }

    private void apply(int step) {
        try {
            int before = boost.added();
            int stream = AudioManager.STREAM_MUSIC;
            int volume = boost.volumeFor(
                    step, audio.getStreamVolume(stream), audio.getStreamMaxVolume(stream));
            if (volume >= 0) {
                changedByUsAt = SystemClock.elapsedRealtime();
                audio.setStreamVolume(stream, volume, 0);
            }
            if (boost.added() != before) Settings.setAdded(this, boost.added());
        } catch (SecurityException refused) {
            Log.e(TAG, "Volume refused", refused); // Do Not Disturb can do this.
        }
    }

    @Override public void onDestroy() {
        barRunning = false;
        handler.removeCallbacks(lost);
        locations.removeUpdates(listener);
        bar.remove();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) {
        return null;
    }
}
