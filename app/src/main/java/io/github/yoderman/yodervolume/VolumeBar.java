package io.github.yoderman.yodervolume;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

/**
 * The volume bar: it slides over the title bar from the top, says "Audio" and "VOL n", and has a
 * line along its bottom that can fill with the volume. Sizes match Yoder Launcher's title bar.
 */
final class VolumeBar {
    private static final long SHOWN_MILLIS = 2500;
    private static final long SLIDE_MILLIS = 220;

    private final Context context;
    private final int windowType;
    private final AudioManager audio;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hide = this::slideOut;
    private FrameLayout window;
    private Face face;

    VolumeBar(Context context, int windowType) {
        this.context = context;
        this.windowType = windowType;
        audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    void show(int stream) {
        try {
            if (window == null) add();
        } catch (RuntimeException refused) {
            window = null;
            Log.e("VolumeBar", "Could not show the bar", refused);
            return;
        }
        face.volume = audio.getStreamVolume(stream);
        face.max = Math.max(1, audio.getStreamMaxVolume(stream));
        face.fill = Settings.fill(context);
        face.invalidate();
        face.animate().cancel();
        face.animate().translationY(0).setDuration(SLIDE_MILLIS).withEndAction(null);
        handler.removeCallbacks(hide);
        handler.postDelayed(hide, SHOWN_MILLIS);
    }

    private void slideOut() {
        if (face == null) return;
        face.animate().translationY(-face.height).setDuration(SLIDE_MILLIS).withEndAction(this::remove);
    }

    private void add() {
        WindowManager windows = context.getSystemService(WindowManager.class);
        DisplayMetrics screen = new DisplayMetrics();
        windows.getDefaultDisplay().getRealMetrics(screen);
        float u = Math.min(screen.widthPixels, screen.heightPixels) / 100f;
        face = new Face(context, u, screen.density);
        face.setTranslationY(-face.height);
        window = new FrameLayout(context);
        window.addView(face, new FrameLayout.LayoutParams(-1, face.height));
        WindowManager.LayoutParams where = new WindowManager.LayoutParams(-1, face.height, windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
        where.gravity = android.view.Gravity.TOP;
        where.windowAnimations = 0;
        windows.addView(window, where);
    }

    void remove() {
        handler.removeCallbacks(hide);
        View shown = window;
        window = null;
        face = null;
        if (shown != null) context.getSystemService(WindowManager.class).removeView(shown);
    }

    private static final class Face extends View {
        final int height;
        int volume;
        int max = 1;
        boolean fill;
        private final float u;
        private final float left;
        private final Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint value = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint line = new Paint();

        Face(Context context, float u, float density) {
            super(context);
            this.u = u;
            height = Math.round(u * 14);
            left = Math.max(u * 2.4f, 16 * density);
            title.setTypeface(context.getResources().getFont(R.font.yoder_sans_medium));
            value.setTypeface(context.getResources().getFont(R.font.yoder_sans_regular));
            title.setTextSize(u * 6.9f);
            value.setTextSize(u * 6.9f);
            title.setColor(Color.rgb(0xF4, 0xF4, 0xF6));
            value.setColor(Color.rgb(0xF4, 0xF4, 0xF6));
            value.setTextAlign(Paint.Align.CENTER);
        }

        @Override protected void onDraw(Canvas canvas) {
            float width = getWidth();
            canvas.drawColor(Color.BLACK);
            float baseline = height / 2f - (value.ascent() + value.descent()) / 2;
            canvas.drawText("Audio", left, baseline, title);
            canvas.drawText("VOL " + volume, width / 2, baseline, value);
            if (fill) {
                float thick = Math.max(3, u * 0.7f);
                line.setColor(Color.rgb(0x34, 0x34, 0x3C));
                canvas.drawRect(0, height - thick, width, height, line);
                line.setColor(Color.rgb(0xAA, 0xB8, 0xF0));
                canvas.drawRect(0, height - thick, width * volume / max, height, line);
            } else {
                line.setColor(Color.rgb(0x8A, 0x8C, 0x99));
                canvas.drawRect(0, height - Math.max(2, u / 3), width, height, line);
            }
        }
    }
}
