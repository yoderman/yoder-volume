package io.github.yoderman.yodervolume;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONException;
import org.json.JSONObject;

/** Installs the newest release of this app from GitHub over the one that is running. */
final class Updater {
    private static final String LATEST = "https://api.github.com/repos/yoderman/yoder-volume/releases/latest";
    private static final String APK =
            "https://github.com/yoderman/yoder-volume/releases/download/%s/yoder-volume.apk";

    /** Where the screen is told how it is going. */
    static Runnable onChange;
    static String status = "";
    private static boolean busy;

    static void report(String text) {
        new Handler(Looper.getMainLooper()).post(() -> {
            status = text;
            if (onChange != null) onChange.run();
        });
    }

    static void update(Context context) {
        if (busy) return;
        busy = true;
        Context app = context.getApplicationContext();
        report(app.getString(R.string.checking));
        new Thread(() -> {
            try {
                ByteArrayOutputStream body = new ByteArrayOutputStream();
                fetch(LATEST, body);
                // Releases are tagged v<version code>.
                String tag = new JSONObject(new String(body.toByteArray(), StandardCharsets.UTF_8))
                        .getString("tag_name");
                if (Integer.parseInt(tag.substring(1)) <= BuildConfig.VERSION_CODE) {
                    report(app.getString(R.string.up_to_date));
                    return;
                }
                report(app.getString(R.string.downloading, tag));
                File apk = new File(app.getCacheDir(), "update.apk");
                try (OutputStream out = new FileOutputStream(apk)) {
                    fetch(String.format(APK, tag), out);
                }
                PackageInfo found = app.getPackageManager().getPackageArchiveInfo(apk.getPath(), 0);
                if (found == null || !app.getPackageName().equals(found.packageName)) {
                    throw new IOException("that file is not this app");
                }
                report(app.getString(R.string.installing));
                install(app, apk);
            } catch (IOException | JSONException | RuntimeException failed) {
                Log.e("Updater", "Update failed", failed);
                report(app.getString(R.string.update_failed, failed.getMessage()));
            } finally {
                busy = false;
            }
        }).start();
    }

    private static void fetch(String address, OutputStream out) throws IOException {
        HttpURLConnection link = (HttpURLConnection) new URL(address).openConnection();
        link.setConnectTimeout(15_000);
        link.setReadTimeout(30_000);
        try {
            if (link.getResponseCode() != 200) throw new IOException("GitHub said " + link.getResponseCode());
            try (InputStream in = link.getInputStream()) {
                byte[] buffer = new byte[16384];
                for (int read; (read = in.read(buffer)) > 0; ) out.write(buffer, 0, read);
            }
        } finally {
            link.disconnect();
        }
    }

    // As the system, this installs without asking. Android still insists on the same signing key.
    private static void install(Context context, File apk) throws IOException {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());
        int id = installer.createSession(params);
        try (PackageInstaller.Session session = installer.openSession(id)) {
            try (OutputStream out = session.openWrite("update", 0, apk.length())) {
                Files.copy(apk.toPath(), out);
                session.fsync(out);
            }
            session.commit(PendingIntent.getBroadcast(context, 0,
                    new Intent(context, InstallReceiver.class),
                    PendingIntent.FLAG_UPDATE_CURRENT).getIntentSender());
        }
    }
}
