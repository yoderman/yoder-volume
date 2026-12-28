package io.github.yoderman.yodervolume;

import android.content.Context;
import android.content.SharedPreferences;

/** What is remembered between runs. */
final class Settings {
    private static final String BAR = "on"; // The name version 1 used.
    private static final String FILL = "fill";
    private static final String LEVEL = "level";
    private static final String ADDED = "added"; // Kept, so a boost cut off by a restart is taken back.
    private static final String STEPS = "steps_";

    private Settings() {}

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("volume", Context.MODE_PRIVATE);
    }

    static boolean bar(Context context) {
        return preferences(context).getBoolean(BAR, false);
    }

    static void setBar(Context context, boolean on) {
        preferences(context).edit().putBoolean(BAR, on).apply();
    }

    static boolean fill(Context context) {
        return preferences(context).getBoolean(FILL, true);
    }

    static void setFill(Context context, boolean fill) {
        preferences(context).edit().putBoolean(FILL, fill).apply();
    }

    /** The speed volume setting last picked in Yoder Launcher. */
    static Level level(Context context) {
        return Level.named(preferences(context).getString(LEVEL, null));
    }

    static void setLevel(Context context, Level level) {
        preferences(context).edit().putString(LEVEL, level.name()).apply();
    }

    static int added(Context context) {
        return preferences(context).getInt(ADDED, 0);
    }

    static void setAdded(Context context, int added) {
        preferences(context).edit().putInt(ADDED, added).apply();
    }

    static Steps steps(Context context, Level level) {
        return Steps.parse(preferences(context).getString(STEPS + level.name(), null), level.defaults());
    }

    static void setSteps(Context context, Level level, Steps steps) {
        preferences(context).edit().putString(STEPS + level.name(), steps.toString()).apply();
    }
}
