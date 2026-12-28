package io.github.yoderman.yodervolume;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Yoder's night look, in its default blue. */
final class Style {
    static final int INK = Color.rgb(0xF3, 0xF2, 0xFF);
    static final int HINT = Color.rgb(0xC4, 0xC8, 0xE4);
    static final int LIST = Color.rgb(0x35, 0x34, 0x3F);
    static final int SELECTED = Color.rgb(0x63, 0x60, 0x7A);
    static final int BUTTON = Color.rgb(0x3A, 0x42, 0x62);

    final Context context;
    final float u; // One percent of the screen's height, as in Yoder Launcher.

    Style(Context context) {
        this.context = context;
        u = Math.min(context.getResources().getDisplayMetrics().widthPixels,
                context.getResources().getDisplayMetrics().heightPixels) / 100f;
    }

    int px(float units) {
        return Math.round(units * u);
    }

    TextView text(CharSequence words, float size) {
        TextView view = new TextView(context);
        view.setText(words);
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * u);
        view.setTextColor(INK);
        view.setTypeface(context.getResources().getFont(R.font.yoder_sans_regular));
        view.setIncludeFontPadding(false);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    TextView button(CharSequence words, float size) {
        TextView view = text(words, size);
        view.setGravity(Gravity.CENTER);
        view.setBackgroundColor(BUTTON);
        view.setClickable(true);
        return view;
    }

    /** A black title bar over a blue page. Tapping the title goes back. */
    LinearLayout page(CharSequence title, Runnable back) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {Color.rgb(0x21, 0x27, 0x4E), Color.rgb(0x0B, 0x0D, 0x10)}));
        TextView bar = text(title, 6.9f);
        bar.setTypeface(context.getResources().getFont(R.font.yoder_sans_medium));
        bar.setBackgroundColor(Color.BLACK);
        bar.setPadding(px(2.8f), 0, 0, 0);
        bar.setOnClickListener(v -> back.run());
        page.addView(bar, new LinearLayout.LayoutParams(-1, px(14)));
        return page;
    }
}
