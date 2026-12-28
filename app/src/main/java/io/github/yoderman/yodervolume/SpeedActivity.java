package io.github.yoderman.yodervolume;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Fine tuning: the speeds of each of the launcher's High, Mid and Low. */
public class SpeedActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Style style;
    private Level level = Level.MID;
    private Runnable repeat;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        style = new Style(this);
        if (Settings.level(this) != Level.OFF) level = Settings.level(this);
        if (saved != null) level = Level.named(saved.getString("level"));
        draw();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("level", level.name());
        super.onSaveInstanceState(state);
    }

    @Override protected void onPause() {
        handler.removeCallbacksAndMessages(null);
        super.onPause();
    }

    private void draw() {
        LinearLayout page = style.page(getString(R.string.speed_volume), this::finish);
        LinearLayout split = new LinearLayout(this);
        page.addView(split, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setBackgroundColor(Style.LIST);
        list.setPadding(0, style.px(2), 0, 0);
        split.addView(list, new LinearLayout.LayoutParams(0, -1, 24));
        int[] names = {R.string.high, R.string.mid, R.string.low};
        for (int i = 0; i < names.length; i++) {
            Level choice = Level.values()[i];
            TextView row = style.text(getString(names[i]), 5.3f);
            row.setPadding(style.px(4.6f), 0, 0, 0);
            if (choice == level) row.setBackgroundColor(Style.SELECTED);
            row.setOnClickListener(v -> {
                level = choice;
                draw();
            });
            list.addView(row, new LinearLayout.LayoutParams(-1, style.px(12.6f)));
        }

        LinearLayout tune = new LinearLayout(this);
        tune.setOrientation(LinearLayout.VERTICAL);
        tune.setPadding(style.px(4), style.px(2), style.px(4), style.px(3));
        split.addView(tune, new LinearLayout.LayoutParams(0, -1, 76));

        LinearLayout heads = new LinearLayout(this);
        heads.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 16));
        for (int head : new int[] {R.string.louder_at, R.string.quieter_below}) {
            TextView words = style.text(getString(head), 3.8f);
            words.setTextColor(Style.HINT);
            words.setGravity(Gravity.CENTER);
            heads.addView(words, new LinearLayout.LayoutParams(0, -2, 42));
        }
        tune.addView(heads);

        Steps steps = Settings.steps(this, level);
        for (int i = 0; i < steps.count(); i++) {
            int step = i;
            LinearLayout row = new LinearLayout(this);
            row.addView(style.text(getString(R.string.step, i + 1), 5), new LinearLayout.LayoutParams(0, -1, 16));
            row.addView(stepper(step, true), new LinearLayout.LayoutParams(0, -1, 42));
            row.addView(stepper(step, false), new LinearLayout.LayoutParams(0, -1, 42));
            LinearLayout.LayoutParams where = new LinearLayout.LayoutParams(-1, style.px(11.5f));
            where.topMargin = style.px(2);
            tune.addView(row, where);
        }
        tune.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));

        LinearLayout buttons = new LinearLayout(this);
        addButton(buttons, R.string.add_step, () -> save(Settings.steps(this, level).added()));
        addButton(buttons, R.string.remove_step, () -> save(Settings.steps(this, level).removed()));
        addButton(buttons, R.string.defaults, () -> save(level.defaults()));
        tune.addView(buttons, new LinearLayout.LayoutParams(-1, style.px(10.7f)));
        setContentView(page);
    }

    private void addButton(LinearLayout row, int words, Runnable action) {
        TextView button = style.button(getString(words), 5);
        button.setOnClickListener(v -> {
            action.run();
            draw();
        });
        LinearLayout.LayoutParams where = new LinearLayout.LayoutParams(0, -1, 1);
        where.rightMargin = style.px(2);
        row.addView(button, where);
    }

    private void save(Steps steps) {
        Settings.setSteps(this, level, steps);
    }

    /** "- 33 mph +". Holding a sign keeps counting. */
    private View stepper(int step, boolean up) {
        LinearLayout row = new LinearLayout(this);
        row.setPadding(style.px(2), 0, style.px(2), 0);
        TextView value = style.text(speed(step, up), 5.6f);
        value.setGravity(Gravity.CENTER);
        row.addView(sign("\u2212", step, up, -1, value), new LinearLayout.LayoutParams(style.px(11.5f), -1));
        row.addView(value, new LinearLayout.LayoutParams(0, -1, 1));
        row.addView(sign("+", step, up, 1, value), new LinearLayout.LayoutParams(style.px(11.5f), -1));
        return row;
    }

    private String speed(int step, boolean up) {
        Steps steps = Settings.steps(this, level);
        return getString(R.string.mph, up ? steps.up(step) : steps.down(step));
    }

    @SuppressLint("ClickableViewAccessibility") // The click listener still does the work.
    private View sign(String mark, int step, boolean up, int by, TextView value) {
        TextView button = style.button(mark, 6.3f);
        Runnable count = () -> {
            Steps steps = Settings.steps(this, level);
            save(up ? steps.withUp(step, steps.up(step) + by) : steps.withDown(step, steps.down(step) + by));
            value.setText(speed(step, up));
        };
        button.setOnClickListener(v -> count.run());
        button.setOnLongClickListener(v -> {
            repeat = () -> {
                count.run();
                handler.postDelayed(repeat, 120);
            };
            repeat.run();
            return true;
        });
        button.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                handler.removeCallbacksAndMessages(null);
            }
            return false;
        });
        return button;
    }
}
