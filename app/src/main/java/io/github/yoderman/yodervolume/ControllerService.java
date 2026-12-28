package io.github.yoderman.yodervolume;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.IVolumeController;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

/** Takes the system popup's place: Android tells us about volume changes instead of telling it. */
public class ControllerService extends Service {
    private static final String TAG = "ControllerService";
    private static final int TYPE_VOLUME_OVERLAY = 2020; // Above the status bar. System apps only.
    private static final String PREFS = "volume";
    private static final String ON = "on";

    static boolean running;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Slider slider;

    static boolean chosen(Context context) {
        return context.getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(ON, false);
    }

    static void choose(Context context, boolean on) {
        context.getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(ON, on).apply();
        Intent service = new Intent(context, ControllerService.class);
        if (on) context.startForegroundService(service);
        else context.stopService(service);
    }

    private final IVolumeController.Stub controller = new IVolumeController.Stub() {
        @Override public void volumeChanged(int stream, int flags) {
            handler.post(() -> {
                boolean popup = (flags & AudioManager.FLAG_SHOW_UI) != 0;
                if (running && (popup || stream == AudioManager.STREAM_MUSIC)) slider.show();
            });
        }

        @Override public void dismiss() {
            handler.post(() -> slider.remove());
        }

        @Override public void displaySafeVolumeWarning(int flags) {}

        @Override public void masterMuteChanged(int flags) {}

        @Override public void setLayoutDirection(int layoutDirection) {}

        @Override public void setA11yMode(int mode) {}
    };

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager notes = getSystemService(NotificationManager.class);
        notes.createNotificationChannel(new NotificationChannel(
                TAG, getString(R.string.app_name), NotificationManager.IMPORTANCE_MIN));
        startForeground(1, new Notification.Builder(this, TAG)
                .setSmallIcon(R.drawable.icon)
                .setContentTitle(getString(R.string.notification))
                .build());
        slider = new Slider(this, TYPE_VOLUME_OVERLAY);
        try {
            // Hidden from ordinary apps, open to apps signed with the system's key.
            AudioManager.class.getMethod("setVolumeController", IVolumeController.class)
                    .invoke(getSystemService(AudioManager.class), controller);
            running = true;
        } catch (ReflectiveOperationException refused) {
            Log.e(TAG, "Could not take over from the system popup", refused);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override public void onDestroy() {
        running = false;
        slider.remove();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) {
        return null;
    }
}
