package io.github.yoderman.yodervolume;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Hears from Yoder Launcher which speed volume setting is picked. The launcher finds this receiver
 * to know it can leave speed volume to this app.
 */
public class LevelReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Level level = Level.named(intent.getStringExtra("level"));
        Settings.setLevel(context, level);
        VolumeService.sync(context);
    }
}
