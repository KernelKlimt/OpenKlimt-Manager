package dev.openklimt;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

public class OtaUpdateReceiver extends BroadcastReceiver {
    public static final String ACTION_TRIGGER_OTA_UPDATE = "dev.openklimt.ACTION_TRIGGER_OTA_UPDATE";
    public static final String CHANNEL_ID = "openklimt_ota_updates";
    public static final int NOTIFICATION_ID = 45901;
    public static final String PREFS_NAME = "openklimt_ota";
    public static final String KEY_OTA_AVAILABLE = "ota_available";
    public static final String KEY_OTA_VERSION = "ota_version";
    public static final String KEY_OTA_CHANGELOG = "ota_changelog";
    public static final String KEY_OTA_URL = "ota_url";
    public static final String KEY_OTA_TIMESTAMP = "ota_timestamp";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        if (!ACTION_TRIGGER_OTA_UPDATE.equals(intent.getAction())) {
            return;
        }
        String version = intent.getStringExtra("version");
        if (version == null || version.trim().isEmpty()) {
            version = "4.7.0-test";
        }
        String changelog = intent.getStringExtra("changelog");
        if (changelog == null || changelog.trim().isEmpty()) {
            changelog = "• Test OTA update notification\n• ColorOS 17 compatibility improvements\n• Stability and performance fixes";
        }
        String url = intent.getStringExtra("url");
        saveOtaState(context, version, changelog, url);
        showOtaNotification(context, version, changelog);
    }

    public static void saveOtaState(Context context, String version, String changelog) {
        saveOtaState(context, version, changelog, null);
    }

    public static void saveOtaState(Context context, String version, String changelog, String url) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = prefs.edit()
                .putBoolean(KEY_OTA_AVAILABLE, true)
                .putString(KEY_OTA_VERSION, version)
                .putString(KEY_OTA_CHANGELOG, changelog)
                .putLong(KEY_OTA_TIMESTAMP, System.currentTimeMillis());
        if (url != null && !url.trim().isEmpty()) {
            ed.putString(KEY_OTA_URL, url.trim());
        } else {
            ed.remove(KEY_OTA_URL);
        }
        ed.commit();
    }

    public static void clearOtaState(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putBoolean(KEY_OTA_AVAILABLE, false)
                .remove(KEY_OTA_VERSION)
                .remove(KEY_OTA_CHANGELOG)
                .remove(KEY_OTA_URL)
                .remove(KEY_OTA_TIMESTAMP)
                .commit();
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable th) {
        }
    }

    public static void showOtaNotification(Context context, String version, String changelog) {
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        "OTA Updates",
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("OpenKlimt OTA update notifications");
                nm.createNotificationChannel(channel);
            }

            Intent launchIntent = new Intent(context, SettingsActivity.class);
            launchIntent.putExtra("open_ota_page", true);
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID, launchIntent, flags);

            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= 26) {
                builder = new Notification.Builder(context, CHANNEL_ID);
            } else {
                builder = new Notification.Builder(context);
                builder.setPriority(Notification.PRIORITY_HIGH);
            }

            String summary = "Version " + version + " is available. Tap to view.";
            builder.setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle("OpenKlimt OTA Update")
                    .setContentText(summary)
                    .setStyle(new Notification.BigTextStyle().bigText("Version " + version + "\n" + changelog))
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent);

            nm.notify(NOTIFICATION_ID, builder.build());
        } catch (Throwable th) {
        }
    }
}
