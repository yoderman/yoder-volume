package io.github.yoderman.yodervolume;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = this::refresh;
    private TextView state;
    private TextView update;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(32, 24, 32, 24);

        Switch replace = new Switch(this);
        replace.setText(R.string.replace_popup);
        replace.setTextSize(22);
        replace.setChecked(ControllerService.chosen(this));
        replace.setOnCheckedChangeListener((view, on) -> {
            ControllerService.choose(this, on);
            handler.postDelayed(refresh, 500); // The service starts a moment later.
        });
        column.addView(replace);
        state = text(column, 18);
        text(column, 16).setText(R.string.replace_help);

        Button check = new Button(this);
        check.setText(R.string.check_update);
        check.setOnClickListener(v -> Updater.update(this));
        column.addView(check);
        update = text(column, 16);
        text(column, 14).setText(getString(R.string.version, BuildConfig.VERSION_NAME));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(column);
        setContentView(scroll);

        // Opening the app brings the bar back if something stopped it.
        if (ControllerService.chosen(this)) ControllerService.choose(this, true);
    }

    private TextView text(LinearLayout column, int size) {
        TextView view = new TextView(this);
        view.setTextSize(size);
        view.setPadding(0, 16, 0, 0);
        column.addView(view);
        return view;
    }

    @Override protected void onResume() {
        super.onResume();
        Updater.onChange = refresh;
        handler.postDelayed(refresh, 500);
        refresh();
    }

    @Override protected void onPause() {
        Updater.onChange = null;
        handler.removeCallbacks(refresh);
        super.onPause();
    }

    private void refresh() {
        boolean chosen = ControllerService.chosen(this);
        if (ControllerService.running) state.setText(R.string.running);
        else if (chosen) state.setText(R.string.refused);
        else state.setText(R.string.not_running);
        update.setText(Updater.status);
    }
}
