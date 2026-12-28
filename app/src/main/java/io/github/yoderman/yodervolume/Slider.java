package io.github.yoderman.yodervolume;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** A draft volume slider across the top of the screen, until it has its real design. */
final class Slider {
    private static final int PINK = Color.rgb(255, 46, 136);
    private static final String TAG = "Slider";
    private final Context context;
    private final int windowType;
    private final AudioManager audio;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hide = this::remove;
    private LinearLayout bar;
    private TextView label;
    private SeekBar seek;

    Slider(Context context, int windowType) {
        this.context = context;
        this.windowType = windowType;
        audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    /** Shows the media volume as it is now, for three seconds after the last change or touch. */
    void show() {
        try {
            if (bar == null) add();
        } catch (RuntimeException refused) {
            bar = null;
            Log.e(TAG, "Slider could not be shown", refused);
            return;
        }
        seek.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        int value = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        seek.setProgress(value);
        label(value);
        hideLater();
    }

    private void label(int value) {
        label.setText("VOL " + value + " / " + audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
    }

    private void hideLater() {
        handler.removeCallbacks(hide);
        handler.postDelayed(hide, 3000);
    }

    private void add() {
        float dp = context.getResources().getDisplayMetrics().density;
        bar = new LinearLayout(context);
        bar.setBackgroundColor(Color.rgb(0, 70, 75));
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Math.round(20 * dp), 0, Math.round(20 * dp), 0);
        label = new TextView(context);
        label.setTextColor(Color.YELLOW);
        label.setTextSize(22);
        label.setMinWidth(Math.round(140 * dp));
        bar.addView(label);
        seek = new SeekBar(context);
        seek.setProgressTintList(ColorStateList.valueOf(PINK));
        seek.setThumbTintList(ColorStateList.valueOf(Color.YELLOW));
        seek.setScaleY(1.6f);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar view, int value, boolean byHand) {
                if (!byHand) return;
                try {
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0);
                } catch (SecurityException refused) {
                    Log.e(TAG, "Volume change refused", refused);
                }
                label(value);
                hideLater();
            }

            @Override public void onStartTrackingTouch(SeekBar view) {
                handler.removeCallbacks(hide);
            }

            @Override public void onStopTrackingTouch(SeekBar view) {
                hideLater();
            }
        });
        bar.addView(seek, new LinearLayout.LayoutParams(0, -1, 1));
        WindowManager.LayoutParams where = new WindowManager.LayoutParams(
                -1, Math.round(64 * dp), windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.OPAQUE);
        where.gravity = Gravity.TOP;
        context.getSystemService(WindowManager.class).addView(bar, where);
    }

    void remove() {
        handler.removeCallbacks(hide);
        View shown = bar;
        bar = null;
        if (shown != null) context.getSystemService(WindowManager.class).removeView(shown);
    }
}
