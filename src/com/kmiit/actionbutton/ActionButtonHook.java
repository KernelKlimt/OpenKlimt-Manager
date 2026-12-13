package com.kmiit.actionbutton;

import android.app.KeyguardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.KeyEvent;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public class ActionButtonHook implements IXposedHookZygoteInit, IXposedHookLoadPackage {
    private static final int KEYCODE_ACTION_BUTTON_HOLD = 782;
    private static final int KEYCODE_ACTION_BUTTON_RAW = 780;
    private static final int KEYCODE_ACTION_BUTTON_TAP = 781;
    private static final int KEYCODE_POWER = 26;
    private static final String KEY_ENABLE_ACTION_BUTTON = "enable_action_button";
    private static final String KEY_ENABLE_BREENO_AI = "enable_breeno_ai";
    private static final String KEY_IMPROVE_ACTION_VIBRATION = "improve_action_button_vibration";
    private static final String PREF_NAME = "klimt_camera_prefs";
    private static final String PROP_ACTION_BUTTON = "ro.oplus.key.actionbutton";
    private static final int SOURCE_KEYBOARD = 257;
    private static final String TAG = "ActionButtonHook: ";
    private static XSharedPreferences sPrefs;
    private static volatile boolean sPowerHoldActive = false;
    private static volatile long sPowerDownTime = 0;
    private static volatile long sLastPowerUpTime = 0;
    private static volatile boolean sIsDoublePressHold = false;
    private static volatile boolean sPowerMenuShown = false;
    private static volatile Object sPhoneWindowManagerInstance = null;
    private static volatile Handler sSystemServerHandler = null;
    private static final Runnable sFiveSecondPowerMenuRunnable = new Runnable() { // from class: com.kmiit.actionbutton.ActionButtonHook.1
        @Override // java.lang.Runnable
        public void run() {
            if (ActionButtonHook.sPowerDownTime > 0 && !ActionButtonHook.sIsDoublePressHold) {
                boolean unused = ActionButtonHook.sPowerMenuShown = true;
                if (ActionButtonHook.sPhoneWindowManagerInstance != null) {
                    try {
                        XposedBridge.log("ActionButtonHook: 5 seconds reached! Showing power menu (showGlobalActions)");
                        XposedHelpers.callMethod(ActionButtonHook.sPhoneWindowManagerInstance, "showGlobalActions", new Object[0]);
                    } catch (Throwable th) {
                        XposedBridge.log("ActionButtonHook: Error calling showGlobalActions: " + th);
                    }
                }
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public static Handler getSystemServerHandler() {
        Looper mainLooper;
        if (sSystemServerHandler == null) {
            synchronized (ActionButtonHook.class) {
                if (sSystemServerHandler == null && (mainLooper = Looper.getMainLooper()) != null) {
                    sSystemServerHandler = new Handler(mainLooper);
                }
            }
        }
        return sSystemServerHandler;
    }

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

    private static boolean isEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean("enable_action_button", false);
            }
        } catch (Throwable th) {
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isBreenoEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean("enable_breeno_ai", false);
            }
        } catch (Throwable th) {
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isImproveVibrationEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean("improve_action_button_vibration", false);
            }
        } catch (Throwable th) {
        }
        return true;
    }

    public void initZygote(IXposedHookZygoteInit.StartupParam startupParam) throws Throwable {
        if (isEnabled()) {
            hookSystemProperties(null);
        }
    }

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if (isEnabled()) {
            String str = loadPackageParam.packageName;
            if ("android".equals(str)) {
                hookSystemProperties(loadPackageParam.classLoader);
                hookSystemServer(loadPackageParam.classLoader);
            } else if ("com.android.settings".equals(str)) {
                hookSystemProperties(loadPackageParam.classLoader);
                hookSettings(loadPackageParam.classLoader);
            } else if ("com.oplus.gesture".equals(str)) {
                hookSystemProperties(loadPackageParam.classLoader);
                hookOplusGesture(loadPackageParam.classLoader);
            }
        }
    }

    private void hookSystemProperties(ClassLoader classLoader) {
        Class<?> cls;
        try {
            if (classLoader != null) {
                cls = XposedHelpers.findClass("android.os.SystemProperties", classLoader);
            } else {
                cls = Class.forName("android.os.SystemProperties");
            }
            XposedHelpers.findAndHookMethod(cls, "getInt", new Object[]{String.class, Integer.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.2
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (ActionButtonHook.PROP_ACTION_BUTTON.equals((String) methodHookParam.args[0])) {
                        methodHookParam.setResult(1);
                    }
                }
            }});
            XposedHelpers.findAndHookMethod(cls, "get", new Object[]{String.class, String.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.3
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (ActionButtonHook.PROP_ACTION_BUTTON.equals((String) methodHookParam.args[0])) {
                        methodHookParam.setResult("1");
                    }
                }
            }});
            XposedHelpers.findAndHookMethod(cls, "get", new Object[]{String.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.4
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (ActionButtonHook.PROP_ACTION_BUTTON.equals((String) methodHookParam.args[0])) {
                        methodHookParam.setResult("1");
                    }
                }
            }});
            XposedHelpers.findAndHookMethod(cls, "getBoolean", new Object[]{String.class, Boolean.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.5
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (ActionButtonHook.PROP_ACTION_BUTTON.equals((String) methodHookParam.args[0])) {
                        methodHookParam.setResult(true);
                    }
                }
            }});
        } catch (Throwable th) {
            XposedBridge.log("ActionButtonHook: hookSystemProperties error: " + th);
        }
    }

    private void hookSettings(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.oplus.settings.feature.homepage.controller.TopMagicCubeKeyController$Companion", classLoader);
            if (clsFindClassIfExists != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists, "isSupportSecurityFeature", new Object[]{XC_MethodReplacement.returnConstant(true)});
                XposedHelpers.findAndHookMethod(clsFindClassIfExists, "isSupportMagicCubeKeyFunction", new Object[]{XC_MethodReplacement.returnConstant(true)});
                XposedHelpers.findAndHookMethod(clsFindClassIfExists, "isSupportMagicCubeKeyPackage", new Object[]{XC_MethodReplacement.returnConstant(true)});
            }
            Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.oplus.settings.feature.homepage.controller.TopMagicCubeKeyController", classLoader);
            if (clsFindClassIfExists2 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists2, "getAvailabilityStatus", new Object[]{XC_MethodReplacement.returnConstant(0)});
            }
            XposedBridge.log("ActionButtonHook: Hooked com.android.settings TopMagicCubeKeyController");
        } catch (Throwable th) {
            XposedBridge.log("ActionButtonHook: hookSettings error: " + th);
        }
    }

    private void hookOplusGesture(ClassLoader classLoader) {
        Class clsFindClassIfExists;
        try {
            final Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.oplus.gesture.util.GestureUtil", classLoader);
            if (clsFindClassIfExists2 != null) {
                try {
                    XposedHelpers.setStaticIntField(clsFindClassIfExists2, "SUPPORT_ACTION_KEY", 1);
                } catch (Throwable th) {
                }
                XposedHelpers.findAndHookMethod(clsFindClassIfExists2, "isSupportActionButtonKey", new Object[]{new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.6
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            XposedHelpers.setStaticIntField(clsFindClassIfExists2, "SUPPORT_ACTION_KEY", 1);
                        } catch (Throwable th2) {
                        }
                        methodHookParam.setResult(true);
                    }
                }});
            }
            Class clsFindClassIfExists3 = XposedHelpers.findClassIfExists("gb.a", classLoader);
            if (clsFindClassIfExists3 != null) {
                XposedBridge.hookAllConstructors(clsFindClassIfExists3, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.7
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            Object obj = methodHookParam.thisObject;
                            XposedHelpers.setObjectField(obj, "f11320d", "1000.0,1140.0");
                            XposedHelpers.setBooleanField(obj, "f11321e", true);
                        } catch (Throwable th2) {
                        }
                    }
                });
                try {
                    XposedBridge.hookAllMethods(clsFindClassIfExists3, "e", new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.8
                        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            try {
                                Object obj = methodHookParam.thisObject;
                                XposedHelpers.setObjectField(obj, "f11320d", "1000.0,1140.0");
                                XposedHelpers.setBooleanField(obj, "f11321e", true);
                            } catch (Throwable th2) {
                            }
                        }
                    });
                } catch (Throwable th2) {
                }
            }
            Class clsFindClassIfExists4 = XposedHelpers.findClassIfExists("com.oplus.gesture.q", classLoader);
            if (clsFindClassIfExists4 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists4, "I", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.9
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        methodHookParam.args[0] = true;
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClassIfExists4, "m", new Object[]{Context.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.10
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            Context context = (Context) methodHookParam.args[0];
                            if (context != null) {
                                context.getPackageManager().setComponentEnabledSetting(new ComponentName(context, "com.oplus.gesture.actionbuttonkey.ActionButtonSettingsActivity"), 1, 1);
                                Settings.Global.putInt(context.getContentResolver(), "action_button_position_direction", 1);
                            }
                        } catch (Throwable th3) {
                            XposedBridge.log("ActionButtonHook: enable ActionButtonSettingsActivity error: " + th3);
                        }
                    }
                }});
            }
            Class clsFindClassIfExists5 = XposedHelpers.findClassIfExists("com.oplus.gesture.util.GestureUtil", classLoader);
            if (clsFindClassIfExists5 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists5, "checkAppInstalled", new Object[]{Context.class, String.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.11
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if ("com.oplus.camera".equals((String) methodHookParam.args[1])) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
            }
            Class clsFindClassIfExists6 = XposedHelpers.findClassIfExists("i9.b", classLoader);
            if (clsFindClassIfExists6 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists6, "w", new Object[]{String.class, Integer.TYPE, Context.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.12
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if ("com.oplus.camera".equals((String) methodHookParam.args[0])) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClassIfExists6, "x", new Object[]{String.class, Integer.TYPE, Context.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.13
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if ("com.oplus.camera".equals((String) methodHookParam.args[0])) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                try {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists6, "h", new Object[]{XC_MethodReplacement.returnConstant(true)});
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists6, "i", new Object[]{XC_MethodReplacement.returnConstant("1000.0,1140.0")});
                } catch (Throwable th3) {
                }
            }
            String[] strArr = {"ab.g", "za.g"};
            int length = strArr.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    clsFindClassIfExists = null;
                    break;
                }
                clsFindClassIfExists = XposedHelpers.findClassIfExists(strArr[i], classLoader);
                if (clsFindClassIfExists != null && XposedHelpers.findMethodExactIfExists(clsFindClassIfExists, "f", new Object[]{String.class, Intent.class, String.class}) != null) {
                    break;
                } else {
                    i++;
                }
            }
            if (clsFindClassIfExists != null) {
                XposedBridge.log("ActionButtonHook: Hooked KeyStartCamera class: " + clsFindClassIfExists.getName());
                try {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists, "e", new Object[]{XC_MethodReplacement.returnConstant((Object) null)});
                } catch (Throwable th4) {
                }
                try {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists, "f", new Object[]{String.class, Intent.class, String.class, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.14
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            boolean z = false;
                            Intent intent = (Intent) methodHookParam.args[1];
                            String str = (String) methodHookParam.args[2];
                            boolean z2 = "com.oplus.camera".equals(str) || "com.android.camera".equals(str) || (intent != null && ("com.oplus.camera".equals(intent.getPackage()) || "com.oplus.action.CAMERA".equals(intent.getAction())));
                            if (intent != null && z2) {
                                intent.setPackage("com.android.camera");
                                intent.setComponent(null);
                                try {
                                    for (Field field : methodHookParam.thisObject.getClass().getDeclaredFields()) {
                                        if (KeyguardManager.class.isAssignableFrom(field.getType())) {
                                            field.setAccessible(true);
                                            Object obj = field.get(methodHookParam.thisObject);
                                            if (!(obj instanceof KeyguardManager)) {
                                                break;
                                            }
                                            KeyguardManager keyguardManager = (KeyguardManager) obj;
                                            z = keyguardManager.isKeyguardSecure() && keyguardManager.isKeyguardLocked();
                                            break;
                                        }
                                    }
                                } catch (Throwable th5) {
                                }
                                if (z) {
                                    intent.setAction("android.media.action.STILL_IMAGE_CAMERA_SECURE");
                                } else {
                                    intent.setAction("android.media.action.STILL_IMAGE_CAMERA");
                                }
                                XposedBridge.log("ActionButtonHook: KeyStartCamera.f redirected to: " + intent);
                            }
                            methodHookParam.args[2] = "com.oplus.camera";
                        }
                    }});
                } catch (Throwable th5) {
                }
                try {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists, "d", new Object[]{Intent.class, String.class, Boolean.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.15
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            methodHookParam.args[2] = false;
                            Intent intent = (Intent) methodHookParam.args[0];
                            if (intent != null) {
                                String str = intent.getPackage();
                                String action = intent.getAction();
                                if ("com.oplus.camera".equals(str) || "com.android.camera".equals(str) || "com.oplus.action.CAMERA".equals(action)) {
                                    intent.setPackage("com.android.camera");
                                    intent.setComponent(null);
                                    if (action == null || "com.oplus.action.CAMERA".equals(action) || action.startsWith("oplus.media.action.")) {
                                        boolean z = action != null && action.contains("SECURE");
                                        try {
                                            for (Field field : methodHookParam.thisObject.getClass().getDeclaredFields()) {
                                                if (KeyguardManager.class.isAssignableFrom(field.getType())) {
                                                    field.setAccessible(true);
                                                    Object obj = field.get(methodHookParam.thisObject);
                                                    if (!(obj instanceof KeyguardManager)) {
                                                        break;
                                                    }
                                                    KeyguardManager keyguardManager = (KeyguardManager) obj;
                                                    if (!keyguardManager.isKeyguardSecure() || !keyguardManager.isKeyguardLocked()) {
                                                        break;
                                                    } else {
                                                        z = true;
                                                        break;
                                                    }
                                                }
                                            }
                                        } catch (Throwable th6) {
                                        }
                                        intent.setAction(z ? "android.media.action.STILL_IMAGE_CAMERA_SECURE" : "android.media.action.STILL_IMAGE_CAMERA");
                                    }
                                }
                            }
                        }
                    }});
                } catch (Throwable th6) {
                }
                try {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists, "h", new Object[]{Intent.class, Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.16
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            boolean z = false;
                            methodHookParam.args[2] = false;
                            Intent intent = (Intent) methodHookParam.args[0];
                            if (intent != null) {
                                String str = intent.getPackage();
                                String action = intent.getAction();
                                if ("com.oplus.camera".equals(str) || "com.android.camera".equals(str) || "com.oplus.action.CAMERA".equals(action)) {
                                    intent.setPackage("com.android.camera");
                                    intent.setComponent(null);
                                    if (action == null || "com.oplus.action.CAMERA".equals(action) || action.startsWith("oplus.media.action.")) {
                                        if (action != null && action.contains("SECURE")) {
                                            z = true;
                                        }
                                        intent.setAction(z ? "android.media.action.STILL_IMAGE_CAMERA_SECURE" : "android.media.action.STILL_IMAGE_CAMERA");
                                    }
                                }
                            }
                        }
                    }});
                } catch (Throwable th7) {
                }
            }
            Class clsFindClassIfExists7 = XposedHelpers.findClassIfExists("com.oplus.gesture.remote.transition.d", classLoader);
            if (clsFindClassIfExists7 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists7, "m", new Object[]{Context.class, Intent.class, Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.17
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Intent intent = (Intent) methodHookParam.args[1];
                        if (intent != null) {
                            String str = intent.getPackage();
                            String action = intent.getAction();
                            if ("com.oplus.camera".equals(str) || "com.android.camera".equals(str) || ((intent.getComponent() != null && "com.oplus.camera".equals(intent.getComponent().getPackageName())) || "com.oplus.action.CAMERA".equals(action))) {
                                intent.setPackage("com.android.camera");
                                intent.setComponent(null);
                                if (action == null || "com.oplus.action.CAMERA".equals(action) || action.startsWith("oplus.media.action.")) {
                                    if (action != null && action.contains("SECURE")) {
                                        intent.setAction("android.media.action.STILL_IMAGE_CAMERA_SECURE");
                                    } else {
                                        intent.setAction("android.media.action.STILL_IMAGE_CAMERA");
                                    }
                                }
                                XposedBridge.log("ActionButtonHook: Redirected transition launch to com.android.camera (action=" + intent.getAction() + ")");
                            }
                        }
                    }
                }});
            }
            XposedBridge.log("ActionButtonHook: Hooked com.oplus.gesture for Action Button (standard right side)");
        } catch (Throwable th8) {
            XposedBridge.log("ActionButtonHook: hookOplusGesture error: " + th8);
        }
    }

    private void hookSystemServer(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.android.server.oplus.input.globalgesture.OplusInputGestureMonitorUtils", classLoader);
            if (clsFindClassIfExists != null) {
                try {
                    XposedHelpers.setStaticIntField(clsFindClassIfExists, "SUPPORT_ACTION_KEY", 1);
                } catch (Throwable th) {
                }
                XposedHelpers.findAndHookMethod(clsFindClassIfExists, "isSupportActionButton", new Object[]{XC_MethodReplacement.returnConstant(true)});
            }
            Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.android.server.audio.AudioServiceExtImpl", classLoader);
            if (clsFindClassIfExists2 != null) {
                XposedBridge.hookAllConstructors(clsFindClassIfExists2, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.18
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            XposedHelpers.setIntField(methodHookParam.thisObject, "mActionButtonSupport", XposedHelpers.getIntField(methodHookParam.thisObject, "mActionButtonSupport") | 1);
                        } catch (Throwable th2) {
                        }
                    }
                });
                XposedHelpers.findAndHookMethod(clsFindClassIfExists2, "isActionButtonSupported", new Object[]{XC_MethodReplacement.returnConstant(true)});
            }
            final Class clsFindClassIfExists3 = XposedHelpers.findClassIfExists("com.android.server.policy.InputPolicy", classLoader);
            final Class clsFindClassIfExists4 = XposedHelpers.findClassIfExists("com.android.server.policy.StrategyActionButtonKeyLaunchApp", classLoader);
            if (clsFindClassIfExists3 != null && clsFindClassIfExists4 != null) {
                try {
                    XposedHelpers.setStaticIntField(clsFindClassIfExists3, "SUPPORT_ACTION_KEY", 1);
                } catch (Throwable th2) {
                }
                XposedHelpers.findAndHookMethod(clsFindClassIfExists3, "initializeStrategy", new Object[]{new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.19
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            XposedHelpers.setStaticIntField(clsFindClassIfExists3, "SUPPORT_ACTION_KEY", 1);
                        } catch (Throwable th3) {
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            Object objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "mStrategyManager");
                            Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClassIfExists4, "getInstance", new Object[0]);
                            if (objectField != null && objCallStaticMethod != null) {
                                XposedHelpers.callMethod(objectField, "addStrategy", new Object[]{objCallStaticMethod});
                                XposedBridge.log("ActionButtonHook: Added StrategyActionButtonKeyLaunchApp to StrategyManager");
                            }
                        } catch (Throwable th3) {
                            XposedBridge.log("ActionButtonHook: InputPolicy.initializeStrategy after error: " + th3);
                        }
                    }
                }});
            }
            if (clsFindClassIfExists4 != null) {
                try {
                    XposedHelpers.findAndHookMethod(clsFindClassIfExists4, "longPressStartVibrate", new Object[]{new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.20
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            Vibrator vibrator;
                            Object objectField = null;
                            if (ActionButtonHook.isImproveVibrationEnabled()) {
                                try {
                                    final Object objCallMethod = XposedHelpers.callMethod(methodHookParam.thisObject, "getPhoneWindowManagerExt", new Object[0]);
                                    if (objCallMethod != null) {
                                        try {
                                            objectField = XposedHelpers.getObjectField(objCallMethod, "mLinearmotorVibrator");
                                        } catch (Throwable th3) {
                                        }
                                        XposedHelpers.callMethod(objCallMethod, "performHapticFeedbackWithAccType", new Object[]{430, 2400});
                                        if (objectField == null) {
                                            try {
                                                objectField = XposedHelpers.getObjectField(objCallMethod, "mLinearmotorVibrator");
                                            } catch (Throwable th4) {
                                            }
                                        }
                                        if (objectField != null) {
                                            Handler systemServerHandler = ActionButtonHook.getSystemServerHandler();
                                            if (systemServerHandler != null) {
                                                Runnable runnable = new Runnable() { // from class: com.kmiit.actionbutton.ActionButtonHook.20.1
                                                    @Override // java.lang.Runnable
                                                    public void run() {
                                                        try {
                                                            XposedHelpers.callMethod(objCallMethod, "performHapticFeedbackWithAccType", new Object[]{430, 2400});
                                                        } catch (Throwable th5) {
                                                        }
                                                    }
                                                };
                                                systemServerHandler.postDelayed(runnable, 75L);
                                                systemServerHandler.postDelayed(runnable, 150L);
                                            }
                                            methodHookParam.setResult((Object) null);
                                            return;
                                        }
                                    }
                                    Context context = (Context) XposedHelpers.getObjectField(methodHookParam.thisObject, "mContext");
                                    if (context != null && (vibrator = (Vibrator) context.getSystemService("vibrator")) != null && Build.VERSION.SDK_INT >= ActionButtonHook.KEYCODE_POWER) {
                                        vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 18, 55, 18, 55, 22}, new int[]{0, 255, 0, 255, 0, 255}, -1));
                                        methodHookParam.setResult((Object) null);
                                    }
                                } catch (Throwable th5) {
                                    XposedBridge.log("ActionButtonHook: longPressStartVibrate hook error: " + th5);
                                }
                            }
                        }
                    }});
                } catch (Throwable th3) {
                    XposedBridge.log("ActionButtonHook: Hook longPressStartVibrate failed: " + th3);
                }
            }
            Class clsFindClassIfExists5 = XposedHelpers.findClassIfExists("com.android.server.policy.PhoneWindowManager", classLoader);
            if (clsFindClassIfExists5 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists5, "interceptKeyBeforeQueueing", new Object[]{KeyEvent.class, Integer.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.21
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        KeyEvent keyEvent = (KeyEvent) methodHookParam.args[0];
                        if (keyEvent != null && keyEvent.getKeyCode() == ActionButtonHook.KEYCODE_POWER) {
                            Object unused = ActionButtonHook.sPhoneWindowManagerInstance = methodHookParam.thisObject;
                            int action = keyEvent.getAction();
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if (action == 0) {
                                if (keyEvent.getRepeatCount() == 0) {
                                    long unused2 = ActionButtonHook.sPowerDownTime = jUptimeMillis;
                                    boolean unused3 = ActionButtonHook.sPowerMenuShown = false;
                                    long j = jUptimeMillis - ActionButtonHook.sLastPowerUpTime;
                                    if (j <= 0 || j >= 450) {
                                        boolean unused4 = ActionButtonHook.sIsDoublePressHold = false;
                                    } else {
                                        boolean unused5 = ActionButtonHook.sIsDoublePressHold = true;
                                        XposedBridge.log("ActionButtonHook: Double-press detected (interval=" + j + "ms) - waiting for hold");
                                    }
                                    Handler systemServerHandler = ActionButtonHook.getSystemServerHandler();
                                    if (systemServerHandler != null) {
                                        systemServerHandler.removeCallbacks(ActionButtonHook.sFiveSecondPowerMenuRunnable);
                                        if (!ActionButtonHook.sIsDoublePressHold) {
                                            systemServerHandler.postDelayed(ActionButtonHook.sFiveSecondPowerMenuRunnable, 5000L);
                                            return;
                                        }
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            if (action == 1) {
                                long unused6 = ActionButtonHook.sPowerDownTime = 0L;
                                long unused7 = ActionButtonHook.sLastPowerUpTime = jUptimeMillis;
                                Handler systemServerHandler2 = ActionButtonHook.getSystemServerHandler();
                                if (systemServerHandler2 != null) {
                                    systemServerHandler2.removeCallbacks(ActionButtonHook.sFiveSecondPowerMenuRunnable);
                                }
                                boolean unused8 = ActionButtonHook.sIsDoublePressHold = false;
                            }
                        }
                    }
                }});
            }
            Class clsFindClassIfExists6 = XposedHelpers.findClassIfExists("com.android.server.policy.SinglePowerKeyMonitor$OplusPowerKeyRule", classLoader);
            if (clsFindClassIfExists6 != null && clsFindClassIfExists4 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists6, "onLongPress", new Object[]{Long.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.22
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Object objCallStaticMethod;
                        try {
                            if (ActionButtonHook.sIsDoublePressHold && (objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClassIfExists4, "getInstance", new Object[0])) != null) {
                                String str = (String) XposedHelpers.getObjectField(objCallStaticMethod, "mActionSwitchState");
                                if (str == null || str.isEmpty()) {
                                    try {
                                        XposedHelpers.callMethod(objCallStaticMethod, "readActionButtonSwitchState", new Object[]{0});
                                        str = (String) XposedHelpers.getObjectField(objCallStaticMethod, "mActionSwitchState");
                                    } catch (Throwable th4) {
                                    }
                                }
                                if (!"nothing".equals(str)) {
                                    try {
                                        Object objectField = XposedHelpers.getObjectField(XposedHelpers.getSurroundingThis(methodHookParam.thisObject), "mBase");
                                        if (objectField != null) {
                                            XposedHelpers.setBooleanField(objectField, "mPowerKeyHandled", true);
                                        }
                                    } catch (Throwable th5) {
                                    }
                                    long jUptimeMillis = SystemClock.uptimeMillis();
                                    boolean unused = ActionButtonHook.sPowerHoldActive = true;
                                    XposedHelpers.callStaticMethod(clsFindClassIfExists4, "injectActionButtonPressKeyEvent", new Object[]{new KeyEvent(jUptimeMillis, jUptimeMillis, 0, ActionButtonHook.KEYCODE_ACTION_BUTTON_HOLD, 0, 0, -1, 0, 0, ActionButtonHook.SOURCE_KEYBOARD)});
                                    XposedBridge.log("ActionButtonHook: Double press + hold -> injected Action Button 782 ACTION_DOWN (state=" + str + ")");
                                    methodHookParam.setResult((Object) null);
                                    return;
                                }
                            }
                            if (!ActionButtonHook.isBreenoEnabled()) {
                                methodHookParam.setResult((Object) null);
                            }
                        } catch (Throwable th6) {
                            XposedBridge.log("ActionButtonHook: onLongPress hook error: " + th6);
                        }
                    }
                }});
            }
            Class clsFindClassIfExists7 = XposedHelpers.findClassIfExists("com.android.server.policy.PhoneWindowManagerExtImpl", classLoader);
            if (clsFindClassIfExists7 != null && clsFindClassIfExists4 != null) {
                XposedHelpers.findAndHookMethod(clsFindClassIfExists7, "oplusInterceptPowerKeyUp", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: com.kmiit.actionbutton.ActionButtonHook.23
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Handler systemServerHandler = ActionButtonHook.getSystemServerHandler();
                        if (systemServerHandler != null) {
                            systemServerHandler.removeCallbacks(ActionButtonHook.sFiveSecondPowerMenuRunnable);
                        }
                        if (ActionButtonHook.sPowerHoldActive) {
                            boolean unused = ActionButtonHook.sPowerHoldActive = false;
                            methodHookParam.args[0] = true;
                            try {
                                long jUptimeMillis = SystemClock.uptimeMillis();
                                XposedHelpers.callStaticMethod(clsFindClassIfExists4, "injectActionButtonPressKeyEvent", new Object[]{new KeyEvent(jUptimeMillis, jUptimeMillis, 1, ActionButtonHook.KEYCODE_ACTION_BUTTON_HOLD, 0, 0, -1, 0, 0, ActionButtonHook.SOURCE_KEYBOARD)});
                                XposedBridge.log("ActionButtonHook: Power button release -> injected Action Button 782 ACTION_UP");
                                return;
                            } catch (Throwable th4) {
                                XposedBridge.log("ActionButtonHook: inject 782 ACTION_UP error: " + th4);
                                return;
                            }
                        }
                        if (ActionButtonHook.sPowerMenuShown) {
                            boolean unused2 = ActionButtonHook.sPowerMenuShown = false;
                            methodHookParam.args[0] = true;
                        }
                    }
                }});
            }
            XposedBridge.log("ActionButtonHook: Hooked system_server for Action Button + 5s Power Menu + DoublePress Hold");
        } catch (Throwable th4) {
            XposedBridge.log("ActionButtonHook: hookSystemServer error: " + th4);
        }
    }
}
