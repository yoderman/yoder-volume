package io.github.yoderman.yodervolume;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Turns the bar back on after a restart or an update, if it was on before. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        boolean ours = Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
        if (ours && ControllerService.chosen(context)) ControllerService.choose(context, true);
    }
}
