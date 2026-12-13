package dev.openklimt.wallpaper;

import android.app.AndroidAppHelper;
import android.app.Application;
import android.content.SharedPreferences;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/* JADX INFO: loaded from: classes.dex */
public class WallpaperLockHook {
    public static final String KEY_LOCK_WALLPAPER_EPOCH = "lock_wallpaper_epoch";
    public static final String KEY_LOCK_WALLPAPER_TIME_WEATHER = "lock_wallpaper_time_weather";
    private static final String LOCAL_PREFS = "openklimt_wallpaper_lock";
    private static final String PREF_EPOCH = "epoch";
    private static final String PREF_TIME_MS = "locked_time_ms";
    private static final String PREF_WEATHER_JSON = "locked_weather_json";
    private static XSharedPreferences sPrefs;

    private static XSharedPreferences getPrefs() {
        if (sPrefs == null) {
            sPrefs = new XSharedPreferences("dev.openklimt", "openklimt_prefs");
            sPrefs.makeWorldReadable();
        } else {
            sPrefs.reload();
        }
        return sPrefs;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isLockedEnabled() {
        try {
            return getPrefs().getBoolean("lock_wallpaper_time_weather", false);
        } catch (Throwable th) {
            return false;
        }
    }

    private static long getPrefsEpoch() {
        try {
            return getPrefs().getLong("lock_wallpaper_epoch", 0L);
        } catch (Throwable th) {
            return 0L;
        }
    }

    private static SharedPreferences getLocalPrefs() {
        Application applicationCurrentApplication = AndroidAppHelper.currentApplication();
        if (applicationCurrentApplication == null) {
            return null;
        }
        return applicationCurrentApplication.getSharedPreferences(LOCAL_PREFS, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized long ensureSnapshotAndGetTime() {
        long jCurrentTimeMillis;
        SharedPreferences localPrefs = getLocalPrefs();
        long prefsEpoch = getPrefsEpoch();
        if (localPrefs == null) {
            jCurrentTimeMillis = System.currentTimeMillis();
        } else {
            long j = localPrefs.getLong(PREF_EPOCH, -1L);
            jCurrentTimeMillis = localPrefs.getLong(PREF_TIME_MS, 0L);
            if (j != prefsEpoch || jCurrentTimeMillis <= 0) {
                jCurrentTimeMillis = System.currentTimeMillis();
                localPrefs.edit().putLong(PREF_EPOCH, prefsEpoch).putLong(PREF_TIME_MS, jCurrentTimeMillis).remove(PREF_WEATHER_JSON).apply();
                XposedBridge.log("[OpenKlimtWallpaper] Captured new time snapshot: " + jCurrentTimeMillis + " (epoch=" + prefsEpoch + ")");
            }
        }
        return jCurrentTimeMillis;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized String ensureSnapshotAndGetWeather(String str) {
        SharedPreferences localPrefs = getLocalPrefs();
        long prefsEpoch = getPrefsEpoch();
        if (localPrefs != null) {
            long j = localPrefs.getLong(PREF_EPOCH, -1L);
            String string = localPrefs.getString(PREF_WEATHER_JSON, "");
            if (j != prefsEpoch || string == null || string.isEmpty()) {
                long jCurrentTimeMillis = System.currentTimeMillis();
                long j2 = localPrefs.getLong(PREF_TIME_MS, 0L);
                if (j != prefsEpoch || j2 <= 0) {
                    j2 = jCurrentTimeMillis;
                }
                if (str != null && !str.isEmpty()) {
                    localPrefs.edit().putLong(PREF_EPOCH, prefsEpoch).putLong(PREF_TIME_MS, j2).putString(PREF_WEATHER_JSON, str).apply();
                    XposedBridge.log("[OpenKlimtWallpaper] Captured new weather snapshot (epoch=" + prefsEpoch + ")");
                }
            } else {
                str = string;
            }
        }
        return str;
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (loadPackageParam != null && "com.heytap.colorfulengine".equals(loadPackageParam.packageName)) {
            ClassLoader classLoader = loadPackageParam.classLoader;
            try {
                Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.heytap.colorfulengine.theme.view.impl.ThemeRenderView$onSystemClockTimeChanged$1", classLoader);
                if (clsFindClassIfExists != null) {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists, "a", new Object[]{Long.TYPE, new XC_MethodHook() { // from class: dev.openklimt.wallpaper.WallpaperLockHook.1
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            if (WallpaperLockHook.isLockedEnabled() && methodHookParam.args != null && methodHookParam.args.length > 0) {
                                methodHookParam.args[0] = Long.valueOf(WallpaperLockHook.ensureSnapshotAndGetTime());
                            }
                        }
                    }});
                    XposedBridge.log("[OpenKlimtWallpaper] Hooked ThemeRenderView$onSystemClockTimeChanged$1.a(long)");
                }
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtWallpaper] Time hook error: " + th);
            }
            try {
                Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.heytap.colorfulengine.theme.view.impl.ThemeRenderView", classLoader);
                Class clsFindClassIfExists3 = XposedHelpers.findClassIfExists("com.oplus.weatherservicesdk.data.Weather", classLoader);
                if (clsFindClassIfExists2 != null && clsFindClassIfExists3 != null) {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists2, "J0", new Object[]{clsFindClassIfExists3, new XC_MethodHook() { // from class: dev.openklimt.wallpaper.WallpaperLockHook.2
                        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            String strEnsureSnapshotAndGetWeather;
                            if (WallpaperLockHook.isLockedEnabled()) {
                                Object result = methodHookParam.getResult();
                                if ((result instanceof String) && (strEnsureSnapshotAndGetWeather = WallpaperLockHook.ensureSnapshotAndGetWeather((String) result)) != null && !strEnsureSnapshotAndGetWeather.isEmpty()) {
                                    methodHookParam.setResult(strEnsureSnapshotAndGetWeather);
                                }
                            }
                        }
                    }});
                    XposedBridge.log("[OpenKlimtWallpaper] Hooked ThemeRenderView.J0(Weather)");
                }
            } catch (Throwable th2) {
                XposedBridge.log("[OpenKlimtWallpaper] Weather hook error: " + th2);
            }
        }
    }
}
