package io.github.yoderman.yodervolume;

import android.app.Activity;
import android.content.Intent;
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
    private TextView picked;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(32, 24, 32, 24);

        Switch replace = new Switch(this);
        replace.setText(R.string.replace_popup);
        replace.setTextSize(22);
        replace.setChecked(Settings.bar(this));
        replace.setOnCheckedChangeListener((view, on) -> {
            Settings.setBar(this, on);
            VolumeService.sync(this);
            handler.postDelayed(refresh, 500); // The service starts a moment later.
        });
        column.addView(replace);
        state = text(column, 18);
        text(column, 16).setText(R.string.replace_help);

        Switch fill = new Switch(this);
        fill.setText(R.string.fill_line);
        fill.setTextSize(22);
        fill.setPadding(0, 24, 0, 24);
        fill.setChecked(Settings.fill(this));
        fill.setOnCheckedChangeListener((view, on) -> Settings.setFill(this, on));
        column.addView(fill);

        Button speed = new Button(this);
        speed.setText(R.string.speed_volume);
        speed.setOnClickListener(v -> startActivity(new Intent(this, SpeedActivity.class)));
        column.addView(speed);
        picked = text(column, 16);

        Button check = new Button(this);
        check.setText(R.string.check_update);
        check.setOnClickListener(v -> Updater.update(this));
        column.addView(check);
        update = text(column, 16);
        text(column, 14).setText(getString(R.string.version, BuildConfig.VERSION_NAME));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(column);
        setContentView(scroll);

        // Opening the app brings the service back if something stopped it.
        VolumeService.sync(this);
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
        boolean chosen = Settings.bar(this);
        int[] levels = {R.string.high, R.string.mid, R.string.low, R.string.off};
        picked.setText(getString(R.string.picked, getString(levels[Settings.level(this).ordinal()])));
        if (VolumeService.barRunning) state.setText(R.string.running);
        else if (chosen) state.setText(R.string.refused);
        else state.setText(R.string.not_running);
        update.setText(Updater.status);
    }
}
