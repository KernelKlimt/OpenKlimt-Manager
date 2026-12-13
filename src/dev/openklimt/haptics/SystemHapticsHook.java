package dev.openklimt.haptics;

import android.app.AndroidAppHelper;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class SystemHapticsHook {
    private static final int EFFECT_3D_TOUCH = 49;
    private static final int EFFECT_ALERTSLIDER_DOWN = 308;
    private static final int EFFECT_BIG_SCALE = 9;
    private static final int EFFECT_CONVERGE = 51;
    private static final int EFFECT_ELASTICITY = 286;
    private static final int EFFECT_KEYBOARD_DOWN = 302;
    private static final int EFFECT_KEYBOARD_UP = 303;
    private static final int EFFECT_MODERATE_SHORT = 2;
    private static final int EFFECT_SCREENSHOT = 409;
    private static final int EFFECT_SMALL_SCALE = 10;
    private static final int EFFECT_SPREAD_OUT = 50;
    private static final int EFFECT_STRONG_GRANULAR = 69;
    private static final int EFFECT_STYLE_SWITCH = 280;
    private static final int EFFECT_THREE_STAGE_KEY = 430;
    public static final String KEY_VIB_CAMERA = "vib_camera";
    public static final String KEY_VIB_CHARGER_PULSE = "vib_charger_pulse";
    public static final String KEY_VIB_FINGERPRINT = "vib_fingerprint";
    public static final String KEY_VIB_QS_SLIDERS = "vib_qs_sliders";
    private static final String PREF_NAME = "klimt_camera_prefs";
    private static final String TAG = "[OpenKlimt-Haptics] ";
    private static volatile Handler sMainHandler;
    private static XSharedPreferences sPrefs;
    private static volatile boolean sChargerReceiverRegistered = false;
    private static volatile long sLastSliderTickMs = 0;
    private static volatile long sLastCameraTickMs = 0;
    private static volatile long sLastBurstTickMs = 0;
    private static volatile long sLastBurstEndMs = 0;
    private static volatile long sLastVideoThudMs = 0;
    private static volatile long sLastShutterMs = 0;
    private static volatile int sLastBrightnessBucket = -1;
    private static volatile int sLastBrightnessEdge = -1;
    private static volatile int sLastTorchLevel = -1;
    private static volatile long sLastChargerPulseMs = 0;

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
    public static boolean isPrefEnabled(String str, boolean z) {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(str, z);
            }
            return z;
        } catch (Throwable th) {
            return z;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Handler getMainHandler() {
        Looper mainLooper;
        if (sMainHandler == null) {
            synchronized (SystemHapticsHook.class) {
                if (sMainHandler == null && (mainLooper = Looper.getMainLooper()) != null) {
                    sMainHandler = new Handler(mainLooper);
                }
            }
        }
        return sMainHandler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void vibrateEffect(Context context, int i, int i2, long j) {
        if (context != null) {
            Object systemService = context.getSystemService("linearmotor");
            if (systemService != null) {
                try {
                    Class<?> clsFindClassIfExists = XposedHelpers.findClassIfExists("com.oplus.os.WaveformEffect$Builder", context.getClassLoader());
                    if (clsFindClassIfExists == null) {
                        clsFindClassIfExists = Class.forName("com.oplus.os.WaveformEffect$Builder");
                    }
                    Object objNewInstance = clsFindClassIfExists.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
                    XposedHelpers.callMethod(objNewInstance, "setEffectType", new Object[]{Integer.valueOf(i)});
                    XposedHelpers.callMethod(objNewInstance, "setEffectLoop", new Object[]{false});
                    XposedHelpers.callMethod(objNewInstance, "setStrengthSettingEnabled", new Object[]{false});
                    XposedHelpers.callMethod(objNewInstance, "setEffectStrength", new Object[]{Integer.valueOf(i2)});
                    XposedHelpers.callMethod(objNewInstance, "setUsageHint", new Object[]{11});
                    Object objCallMethod = XposedHelpers.callMethod(objNewInstance, "build", new Object[0]);
                    if (objCallMethod != null) {
                        XposedHelpers.callMethod(systemService, "vibrate", new Object[]{objCallMethod});
                        return;
                    }
                } catch (Throwable th0) {
                }
            }
            try {
                Vibrator vibrator = (Vibrator) context.getSystemService("vibrator");
                if (vibrator != null && Build.VERSION.SDK_INT >= 26) {
                    vibrator.vibrate(VibrationEffect.createOneShot(j, 255));
                }
            } catch (Throwable th) {
            }
        }
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if ("android".equals(loadPackageParam.packageName)) {
            hookSystemServer(loadPackageParam.classLoader);
        } else if ("com.android.systemui".equals(loadPackageParam.packageName)) {
            hookSystemUI(loadPackageParam.classLoader);
        } else if ("com.android.camera".equals(loadPackageParam.packageName)) {
            hookCamera(loadPackageParam.classLoader);
        }
    }

    private static void hookSystemServer(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.android.server.policy.PhoneWindowManager", classLoader);
            if (clsFindClassIfExists != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists, "systemReady", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.1
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (!SystemHapticsHook.sChargerReceiverRegistered) {
                            try {
                                Context context = (Context) XposedHelpers.getObjectField(methodHookParam.thisObject, "mContext");
                                if (context != null) {
                                    boolean unused = SystemHapticsHook.sChargerReceiverRegistered = true;
                                    context.registerReceiver(new BroadcastReceiver() { // from class: dev.openklimt.haptics.SystemHapticsHook.1.1
                                        @Override // android.content.BroadcastReceiver
                                        public void onReceive(final Context context2, Intent intent) {
                                            if (SystemHapticsHook.isPrefEnabled("vib_charger_pulse", true)) {
                                                long jUptimeMillis = SystemClock.uptimeMillis();
                                                if (jUptimeMillis - SystemHapticsHook.sLastChargerPulseMs >= 500) {
                                                    long unused2 = SystemHapticsHook.sLastChargerPulseMs = jUptimeMillis;
                                                    SystemHapticsHook.vibrateEffect(context2, 2, 1500, 14L);
                                                    Handler mainHandler = SystemHapticsHook.getMainHandler();
                                                    if (mainHandler != null) {
                                                        mainHandler.postDelayed(new Runnable() { // from class: dev.openklimt.haptics.SystemHapticsHook.1.1.1
                                                            @Override // java.lang.Runnable
                                                            public void run() {
                                                                SystemHapticsHook.vibrateEffect(context2, SystemHapticsHook.EFFECT_THREE_STAGE_KEY, 2400, 24L);
                                                            }
                                                        }, 90L);
                                                    }
                                                }
                                            }
                                        }
                                    }, new IntentFilter("android.intent.action.ACTION_POWER_CONNECTED"));
                                    XposedBridge.log("[OpenKlimt-Haptics] Registered charger plug-in haptic receiver");
                                }
                            } catch (Throwable th) {
                                XposedBridge.log("[OpenKlimt-Haptics] Charger receiver error: " + th);
                            }
                        }
                    }
                });
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt-Haptics] hookSystemServer error: " + th);
        }
    }

    private static void hookSystemUI(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.oplus.systemui.qs.slider.OplusQsBrightnessSliderController$seekListener$1", classLoader);
            if (clsFindClassIfExists != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists, "onStartTrackingTouch", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.2
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        int unused = SystemHapticsHook.sLastBrightnessBucket = -1;
                        int unused2 = SystemHapticsHook.sLastBrightnessEdge = -1;
                    }
                });
                XposedBridge.hookAllMethods(clsFindClassIfExists, "onProgressChanged", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.3
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        int i;
                        if (SystemHapticsHook.isPrefEnabled("vib_qs_sliders", true) && methodHookParam.args != null && methodHookParam.args.length >= 3 && (methodHookParam.args[2] instanceof Boolean) && ((Boolean) methodHookParam.args[2]).booleanValue() && (methodHookParam.args[0] instanceof View)) {
                            View view = (View) methodHookParam.args[0];
                            int iIntValue = ((Integer) methodHookParam.args[1]).intValue();
                            int iIntValue2 = 100;
                            try {
                                iIntValue2 = ((Integer) XposedHelpers.callMethod(view, "getMax", new Object[0])).intValue();
                            } catch (Throwable th) {
                            }
                            if (iIntValue2 > 0) {
                                if (iIntValue <= 0) {
                                    i = 0;
                                } else {
                                    i = iIntValue >= iIntValue2 ? 1 : -1;
                                }
                                if (i != -1) {
                                    if (SystemHapticsHook.sLastBrightnessEdge != i) {
                                        int unused = SystemHapticsHook.sLastBrightnessEdge = i;
                                        long unused2 = SystemHapticsHook.sLastSliderTickMs = SystemClock.uptimeMillis();
                                        SystemHapticsHook.vibrateEffect(view.getContext(), 2, 2100, 16L);
                                        return;
                                    }
                                    return;
                                }
                                int unused3 = SystemHapticsHook.sLastBrightnessEdge = -1;
                                int i2 = (iIntValue * 20) / iIntValue2;
                                if (SystemHapticsHook.sLastBrightnessBucket == -1) {
                                    int unused4 = SystemHapticsHook.sLastBrightnessBucket = i2;
                                    return;
                                }
                                if (i2 != SystemHapticsHook.sLastBrightnessBucket) {
                                    int unused5 = SystemHapticsHook.sLastBrightnessBucket = i2;
                                    long jUptimeMillis = SystemClock.uptimeMillis();
                                    if (jUptimeMillis - SystemHapticsHook.sLastSliderTickMs >= 28) {
                                        long unused6 = SystemHapticsHook.sLastSliderTickMs = jUptimeMillis;
                                        SystemHapticsHook.vibrateEffect(view.getContext(), SystemHapticsHook.EFFECT_SMALL_SCALE, 1200, 8L);
                                    }
                                }
                            }
                        }
                    }
                });
                XposedBridge.log("[OpenKlimt-Haptics] Hooked QS brightness slider detents");
            }
            Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.oplus.systemui.qs.detail.flashlight.OplusFlashlightDetailCommandDispatcher", classLoader);
            if (clsFindClassIfExists2 != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists2, "setFlashlightLevel", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.4
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        int iIntValue;
                        if (SystemHapticsHook.isPrefEnabled("vib_qs_sliders", true) && methodHookParam.args != null && methodHookParam.args.length >= 1 && (iIntValue = ((Integer) methodHookParam.args[0]).intValue()) != SystemHapticsHook.sLastTorchLevel) {
                            int unused = SystemHapticsHook.sLastTorchLevel = iIntValue;
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if (jUptimeMillis - SystemHapticsHook.sLastSliderTickMs >= 28) {
                                long unused2 = SystemHapticsHook.sLastSliderTickMs = jUptimeMillis;
                                try {
                                    Object objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "flashlightController");
                                    Context context = objectField != null ? (Context) XposedHelpers.getObjectField(objectField, "mContext") : null;
                                    if (context != null) {
                                        boolean z = iIntValue <= 1;
                                        SystemHapticsHook.vibrateEffect(context, z ? 2 : SystemHapticsHook.EFFECT_SMALL_SCALE, z ? 2100 : 1200, z ? 16L : 8L);
                                    }
                                } catch (Throwable th) {
                                }
                            }
                        }
                    }
                });
                XposedBridge.log("[OpenKlimt-Haptics] Hooked QS torch slider detents");
            }
            Class clsFindClassIfExists3 = XposedHelpers.findClassIfExists("com.oplus.systemui.statusbar.phone.OplusBiometricUnlockControllerExImpl", classLoader);
            if (clsFindClassIfExists3 != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists3, "vibrateError", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.5
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (SystemHapticsHook.isPrefEnabled("vib_fingerprint", true)) {
                            try {
                                final Context context = (Context) XposedHelpers.getObjectField(methodHookParam.thisObject, "context");
                                if (context != null) {
                                    SystemHapticsHook.vibrateEffect(context, SystemHapticsHook.EFFECT_THREE_STAGE_KEY, 2400, 22L);
                                    Handler mainHandler = SystemHapticsHook.getMainHandler();
                                    if (mainHandler != null) {
                                        mainHandler.postDelayed(new Runnable() { // from class: dev.openklimt.haptics.SystemHapticsHook.5.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                SystemHapticsHook.vibrateEffect(context, SystemHapticsHook.EFFECT_THREE_STAGE_KEY, 2400, 22L);
                                            }
                                        }, 95L);
                                    }
                                    methodHookParam.setResult((Object) null);
                                }
                            } catch (Throwable th) {
                                XposedBridge.log("[OpenKlimt-Haptics] vibrateError hook error: " + th);
                            }
                        }
                    }
                });
                XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.6
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (SystemHapticsHook.isPrefEnabled("vib_fingerprint", true)) {
                            try {
                                Context context = (Context) XposedHelpers.getObjectField(methodHookParam.thisObject, "context");
                                if (context != null) {
                                    SystemHapticsHook.vibrateEffect(context, 2, 1800, 14L);
                                    methodHookParam.setResult((Object) null);
                                }
                            } catch (Throwable th) {
                                XposedBridge.log("[OpenKlimt-Haptics] vibrateSuccess hook error: " + th);
                            }
                        }
                    }
                };
                XposedBridge.hookAllMethods(clsFindClassIfExists3, "vibrateSuccess", xC_MethodHook);
                XposedBridge.hookAllMethods(clsFindClassIfExists3, "vibrateShort", xC_MethodHook);
                XposedBridge.log("[OpenKlimt-Haptics] Hooked fingerprint unlock & error haptics");
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt-Haptics] hookSystemUI error: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void playCameraTwoThuds(Context context) {
        if (context != null) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (jUptimeMillis - sLastVideoThudMs >= 180) {
                sLastVideoThudMs = jUptimeMillis;
                sLastCameraTickMs = jUptimeMillis;
                vibrateEffect(context, EFFECT_THREE_STAGE_KEY, 2400, 22L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void playCameraBurstFrame(Context context) {
        if (context != null) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (jUptimeMillis - sLastBurstTickMs >= 16) {
                sLastBurstTickMs = jUptimeMillis;
                sLastCameraTickMs = jUptimeMillis;
                vibrateEffect(context, 2, 1850, 12L);
            }
        }
    }

    private static void hookCamera(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("cs.d", classLoader);
            if (clsFindClassIfExists != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists, "s", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.7
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true)) {
                            methodHookParam.setResult(Boolean.TRUE);
                        }
                    }
                });
                XposedBridge.hookAllMethods(clsFindClassIfExists, "l", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.8
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true)) {
                            try {
                                XposedHelpers.setBooleanField(methodHookParam.thisObject, "d", true);
                            } catch (Throwable th) {
                            }
                        }
                    }
                });
                XposedBridge.hookAllMethods(clsFindClassIfExists, "e", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.9
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Application applicationCurrentApplication;
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true) && (applicationCurrentApplication = AndroidAppHelper.currentApplication()) != null) {
                            SystemHapticsHook.playCameraBurstFrame(applicationCurrentApplication);
                            methodHookParam.setResult((Object) null);
                        }
                    }
                });
                XposedBridge.hookAllMethods(clsFindClassIfExists, "t", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.10
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Application applicationCurrentApplication;
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true) && methodHookParam.args != null && methodHookParam.args.length >= 1 && (methodHookParam.args[0] instanceof Enum) && (applicationCurrentApplication = AndroidAppHelper.currentApplication()) != null) {
                            String strName = ((Enum) methodHookParam.args[0]).name();
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if ("SNAPCLICK".equals(strName) || "DELAYSNAPCLICK".equals(strName)) {
                                if (jUptimeMillis - SystemHapticsHook.sLastVideoThudMs >= 300) {
                                    long unused = SystemHapticsHook.sLastCameraTickMs = jUptimeMillis;
                                    SystemHapticsHook.vibrateEffect(applicationCurrentApplication, SystemHapticsHook.EFFECT_THREE_STAGE_KEY, 2200, 18L);
                                } else {
                                    methodHookParam.setResult((Object) null);
                                    return;
                                }
                            } else if ("BURSTCAPTURE".equals(strName)) {
                                SystemHapticsHook.playCameraBurstFrame(applicationCurrentApplication);
                            } else if ("MODESWITCH".equals(strName) || "SWITCHCAMERA".equals(strName) || "SWITCHFILTER".equals(strName) || "ZOOMPANELPOP".equals(strName) || "EDITMODELIST".equals(strName) || "TOP_EDITOR_LONG_CLICK_ENTER".equals(strName)) {
                                if (jUptimeMillis - SystemHapticsHook.sLastCameraTickMs >= 20) {
                                    long unused2 = SystemHapticsHook.sLastCameraTickMs = jUptimeMillis;
                                    SystemHapticsHook.vibrateEffect(applicationCurrentApplication, 2, 1850, 14L);
                                }
                            } else if ("ZOOMNORMAL".equals(strName) || "ZOOMNORMALMM".equals(strName) || "SCALENORMALMM".equals(strName) || "COLOR_PICKER".equals(strName) || "IMAGEPRINT".equals(strName)) {
                                if (jUptimeMillis - SystemHapticsHook.sLastCameraTickMs >= 18) {
                                    long unused3 = SystemHapticsHook.sLastCameraTickMs = jUptimeMillis;
                                    SystemHapticsHook.vibrateEffect(applicationCurrentApplication, 2, 1650, 12L);
                                }
                            } else if (jUptimeMillis - SystemHapticsHook.sLastCameraTickMs >= 16) {
                                long unused4 = SystemHapticsHook.sLastCameraTickMs = jUptimeMillis;
                                SystemHapticsHook.vibrateEffect(applicationCurrentApplication, SystemHapticsHook.EFFECT_SMALL_SCALE, 1150, 8L);
                            }
                            methodHookParam.setResult((Object) null);
                        }
                    }
                });
                XposedBridge.log("[OpenKlimt-Haptics] Hooked Xiaomi Camera VibratorContext (cs.d)");
            }
            Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("o6.v", classLoader);
            if (clsFindClassIfExists2 != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists2, "g", new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.11
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Application applicationCurrentApplication;
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true) && (applicationCurrentApplication = AndroidAppHelper.currentApplication()) != null) {
                            SystemHapticsHook.playCameraBurstFrame(applicationCurrentApplication);
                        }
                    }
                });
            }
            XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.12
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    Application applicationCurrentApplication;
                    if (SystemHapticsHook.isPrefEnabled("vib_camera", true) && methodHookParam.args != null && methodHookParam.args.length >= 1 && (methodHookParam.args[0] instanceof Integer) && (applicationCurrentApplication = AndroidAppHelper.currentApplication()) != null) {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        if (iIntValue == 2 || iIntValue == 3) {
                            SystemHapticsHook.playCameraTwoThuds(applicationCurrentApplication);
                        } else if (iIntValue == 4) {
                            SystemHapticsHook.playCameraBurstFrame(applicationCurrentApplication);
                        }
                    }
                }
            };
            Class clsFindClassIfExists3 = XposedHelpers.findClassIfExists("com.android.camera.module.t", classLoader);
            if (clsFindClassIfExists3 != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists3, "playCameraSound", xC_MethodHook);
            }
            Class clsFindClassIfExists4 = XposedHelpers.findClassIfExists("com.android.camera.module.VideoModule", classLoader);
            if (clsFindClassIfExists4 != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists4, "playCameraSound", xC_MethodHook);
                XC_MethodHook xC_MethodHook2 = new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.13
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Application applicationCurrentApplication;
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true) && (applicationCurrentApplication = AndroidAppHelper.currentApplication()) != null) {
                            SystemHapticsHook.playCameraTwoThuds(applicationCurrentApplication);
                        }
                    }
                };
                XposedBridge.hookAllMethods(clsFindClassIfExists4, "onStartRecordButtonClick", xC_MethodHook2);
                XposedBridge.hookAllMethods(clsFindClassIfExists4, "doStop", xC_MethodHook2);
            }
            Class clsFindClassIfExists5 = XposedHelpers.findClassIfExists("jz.a", classLoader);
            if (clsFindClassIfExists5 != null) {
                XC_MethodHook xC_MethodHook3 = new XC_MethodHook() { // from class: dev.openklimt.haptics.SystemHapticsHook.14
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Application applicationCurrentApplication;
                        if (SystemHapticsHook.isPrefEnabled("vib_camera", true) && (applicationCurrentApplication = AndroidAppHelper.currentApplication()) != null) {
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if (jUptimeMillis - SystemHapticsHook.sLastCameraTickMs >= 18) {
                                long unused = SystemHapticsHook.sLastCameraTickMs = jUptimeMillis;
                                SystemHapticsHook.vibrateEffect(applicationCurrentApplication, SystemHapticsHook.EFFECT_SMALL_SCALE, 1250, 10L);
                            }
                            Class<?> returnType = ((Method) methodHookParam.method).getReturnType();
                            if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                                methodHookParam.setResult(Boolean.TRUE);
                            } else {
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                };
                for (String str : new String[]{"a", "b", "c", "d", "e"}) {
                    XposedBridge.hookAllMethods(clsFindClassIfExists5, str, xC_MethodHook3);
                }
                XposedBridge.log("[OpenKlimt-Haptics] Hooked Xiaomi Camera HapticFeedbackCompat (jz.a)");
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt-Haptics] hookCamera error: " + th);
        }
    }
}
