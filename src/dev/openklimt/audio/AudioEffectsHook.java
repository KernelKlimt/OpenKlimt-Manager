package dev.openklimt.audio;

import android.content.Context;
import android.provider.Settings;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/* JADX INFO: loaded from: classes.dex */
public class AudioEffectsHook implements IXposedHookLoadPackage {
    private static final String KEY_ENABLE_OREALITY_FIX = "enable_oreality_fix";
    private static final String PREF_NAME = "klimt_camera_prefs";
    private static final String TAG = "[OpenKlimtAudio] ";
    private static XSharedPreferences sPrefs;

    private static synchronized XSharedPreferences getPrefs() {
        try {
            if (sPrefs == null) {
                sPrefs = new XSharedPreferences("dev.openklimt", "klimt_camera_prefs");
                sPrefs.makeWorldReadable();
            } else {
                sPrefs.reload();
            }
        } catch (Throwable th) {
        }
        return sPrefs;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isOrealityFixEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean("enable_oreality_fix", false);
            }
        } catch (Throwable th) {
        }
        return true;
    }

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if ("com.android.settings".equals(loadPackageParam.packageName)) {
            try {
                Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.oplus.settings.utils.SysFeatureUtils", loadPackageParam.classLoader);
                if (clsFindClassIfExists != null) {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists, "isSoundEffectCombinedSupport", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.audio.AudioEffectsHook.1
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            if (AudioEffectsHook.isOrealityFixEnabled()) {
                                methodHookParam.setResult(false);
                            }
                        }
                    }});
                    XposedBridge.log("[OpenKlimtAudio] Hooked SysFeatureUtils.isSoundEffectCombinedSupport in com.android.settings");
                }
                Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.oplus.settings.feature.spatial.model.SpatialAudioModelImpl", loadPackageParam.classLoader);
                if (clsFindClassIfExists2 != null) {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists2, "isSpatialAudioEnable", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.audio.AudioEffectsHook.2
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            if (AudioEffectsHook.isOrealityFixEnabled()) {
                                try {
                                    Context context = (Context) XposedHelpers.callMethod(methodHookParam.thisObject, "getContext", new Object[0]);
                                    if ((context != null ? Settings.System.getInt(context.getContentResolver(), "custom_sound_effect_mode", 2) : 2) != 3) {
                                        methodHookParam.setResult(false);
                                    }
                                } catch (Throwable th) {
                                    methodHookParam.setResult(false);
                                }
                            }
                        }
                    }});
                    XposedBridge.log("[OpenKlimtAudio] Hooked SpatialAudioModelImpl.isSpatialAudioEnable in com.android.settings");
                }
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtAudio] Hook error: " + th);
            }
        }
    }
}
