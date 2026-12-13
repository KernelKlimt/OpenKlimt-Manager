package dev.openklimt.launcher;

import android.animation.Animator;
import android.app.Application;
import android.app.Instrumentation;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import dev.openklimt.SettingsActivity;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
public class LauncherParallelAnimHook {
    private static final String KEY_ENABLE = "enable_launcher_parallel_fix";
    private static final String TAG = "[OpenKlimtLauncher] ";
    private static XSharedPreferences sPrefs;
    private static final AtomicBoolean sHooksInstalled = new AtomicBoolean(false);
    private static final CopyOnWriteArrayList<WeakReference<Object>> sPreservedHandlers = new CopyOnWriteArrayList<>();
    private static final Set<Object> sSupersededHandlers = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap()));
    private static volatile int sStateHandlerInvalidatedFlag = 0;

    private static synchronized XSharedPreferences getPrefs() {
        try {
            if (sPrefs == null) {
                sPrefs = new XSharedPreferences("dev.openklimt", SettingsActivity.PREF_NAME);
                sPrefs.makeWorldReadable();
            } else {
                sPrefs.reload();
            }
        } catch (Throwable th) {
        }
        return sPrefs;
    }

    public static boolean isEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean("enable_launcher_parallel_fix", false);
            }
        } catch (Throwable th) {
        }
        return true;
    }

    public static boolean isDarkFolderBgEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(LauncherSettingsHelper.KEY_ENABLE_DARK_FOLDER_BG, false);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private static void installDarkFolderBgHook(ClassLoader classLoader) {
        try {
            Class<?> clsFindClassNoInit = findClassNoInit("com.android.launcher3.uioverrides.states.OplusDepthController", classLoader);
            if (clsFindClassNoInit == null) {
                XposedBridge.log("[OpenKlimtLauncher] OplusDepthController not found");
                return;
            }
            XposedBridge.hookAllMethods(clsFindClassNoInit, "setBlur", new XC_MethodHook() { // from class: dev.openklimt.launcher.LauncherParallelAnimHook.1
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (methodHookParam.thisObject != null) {
                        try {
                            Object fieldValueQuiet = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "mBlurBlendColor");
                            if (fieldValueQuiet instanceof float[]) {
                                float[] fArr = (float[]) fieldValueQuiet;
                                if (fArr.length >= 4) {
                                    if (LauncherParallelAnimHook.isDarkFolderBgEnabled()) {
                                        fArr[0] = 0.02f;
                                        fArr[1] = 0.02f;
                                        fArr[2] = 0.02f;
                                        fArr[3] = 0.35f;
                                    } else {
                                        fArr[0] = 0.10980392f;
                                        fArr[1] = 0.14901961f;
                                        fArr[2] = 0.20392157f;
                                        fArr[3] = 0.3f;
                                    }
                                }
                            }
                        } catch (Throwable th) {
                        }
                    }
                }
            });
            XposedBridge.log("[OpenKlimtLauncher] Hooked OplusDepthController.setBlur for dark folder bg");
            try {
                installOplusBlurParamHook(classLoader);
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLauncher] OplusBlurParam hook error: " + th);
            }
        } catch (Throwable th2) {
            XposedBridge.log("[OpenKlimtLauncher] installDarkFolderBgHook error: " + th2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void neutralizeFloatArray(float[] fArr) {
        if (fArr != null && fArr.length >= 4 && fArr[3] > 0.0f && fArr[2] > fArr[0] + 0.01f) {
            float f = fArr[3] * 0.06f;
            fArr[0] = f;
            fArr[1] = f;
            fArr[2] = f;
        }
    }

    private static void installOplusBlurParamHook(ClassLoader classLoader) {
        try {
            Class<?> clsFindClassNoInit = findClassNoInit("com.oplus.graphics.OplusBlurParam", classLoader);
            if (clsFindClassNoInit == null) {
                clsFindClassNoInit = findClassNoInit("com.oplus.graphics.OplusBlurParam", ClassLoader.getSystemClassLoader());
            }
            if (clsFindClassNoInit != null) {
                final long[] jArr = {0};
                XposedBridge.hookAllMethods(clsFindClassNoInit, "setMaterialParams", new XC_MethodHook() { // from class: dev.openklimt.launcher.LauncherParallelAnimHook.2
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (LauncherParallelAnimHook.isDarkFolderBgEnabled() && methodHookParam.args != null && methodHookParam.args.length >= 3) {
                            float[] fArr = methodHookParam.args[1] instanceof float[] ? (float[]) methodHookParam.args[1] : null;
                            float[] fArr2 = methodHookParam.args[2] instanceof float[] ? (float[]) methodHookParam.args[2] : null;
                            long jCurrentTimeMillis = System.currentTimeMillis();
                            if (jCurrentTimeMillis - jArr[0] > 2000 && ((fArr2 != null && fArr2.length >= 4 && fArr2[3] > 0.0f) || (fArr != null && fArr.length >= 4 && fArr[3] > 0.0f))) {
                                jArr[0] = jCurrentTimeMillis;
                                XposedBridge.log("[OpenKlimtLauncher] setMaterialParams mode=" + methodHookParam.args[0] + " mix=" + Arrays.toString(fArr) + " blend=" + Arrays.toString(fArr2));
                            }
                            LauncherParallelAnimHook.neutralizeFloatArray(fArr);
                            LauncherParallelAnimHook.neutralizeFloatArray(fArr2);
                        }
                    }
                });
                XposedBridge.log("[OpenKlimtLauncher] Hooked OplusBlurParam.setMaterialParams for dark blur");
                return;
            }
            XposedBridge.log("[OpenKlimtLauncher] OplusBlurParam class not found");
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtLauncher] OplusBlurParam hook error: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int neutralizeBlueScrim(int i) {
        int iAlpha = Color.alpha(i);
        if (iAlpha > 0 && iAlpha < 250) {
            int iRed = Color.red(i);
            Color.green(i);
            int iBlue = Color.blue(i);
            if (iBlue > iRed + 3 && iBlue < 160 && iRed < 140) {
                return Color.argb(iAlpha, 12, 12, 14);
            }
            return i;
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void installAssistantScreenDarkHook(ClassLoader classLoader) {
        installOplusBlurParamHook(classLoader);
        try {
            XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.launcher.LauncherParallelAnimHook.3
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (LauncherParallelAnimHook.isDarkFolderBgEnabled() && methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof Integer)) {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        int iNeutralizeBlueScrim = LauncherParallelAnimHook.neutralizeBlueScrim(iIntValue);
                        if (iNeutralizeBlueScrim != iIntValue) {
                            methodHookParam.args[0] = Integer.valueOf(iNeutralizeBlueScrim);
                        }
                    }
                }
            };
            XposedHelpers.findAndHookMethod(View.class, "setBackgroundColor", new Object[]{Integer.TYPE, xC_MethodHook});
            XposedHelpers.findAndHookMethod(ColorDrawable.class, "setColor", new Object[]{Integer.TYPE, xC_MethodHook});
            XposedHelpers.findAndHookMethod(GradientDrawable.class, "setColor", new Object[]{Integer.TYPE, xC_MethodHook});
            XposedBridge.log("[OpenKlimtLauncher] Hooked AssistantScreen dark scrim colors");
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtLauncher] installAssistantScreenDarkHook error: " + th);
        }
    }

    private static Class<?> findClassNoInit(String str, ClassLoader classLoader) {
        try {
            return Class.forName(str, false, classLoader);
        } catch (Throwable th) {
            return null;
        }
    }

    public static void handleLoadPackage(final XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (loadPackageParam != null) {
            if ("com.android.launcher".equals(loadPackageParam.packageName) || "com.coloros.assistantscreen".equals(loadPackageParam.packageName)) {
                try {
                    XposedHelpers.findAndHookMethod(Instrumentation.class, "callApplicationOnCreate", new Object[]{Application.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.LauncherParallelAnimHook.4
                        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            Object obj = (methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
                            ClassLoader classLoader = obj != null ? obj.getClass().getClassLoader() : null;
                            if (classLoader == null) {
                                classLoader = loadPackageParam.classLoader;
                            }
                            if (classLoader != null && LauncherParallelAnimHook.sHooksInstalled.compareAndSet(false, true)) {
                                if ("com.coloros.assistantscreen".equals(loadPackageParam.packageName)) {
                                    LauncherParallelAnimHook.installAssistantScreenDarkHook(classLoader);
                                } else {
                                    LauncherParallelAnimHook.installHooks(classLoader);
                                }
                            }
                        }
                    }});
                } catch (Throwable th) {
                    XposedBridge.log("[OpenKlimtLauncher] Instrumentation.callApplicationOnCreate hook error: " + th);
                }
            }
        }
    }

    public static void installHooks(ClassLoader classLoader) {
        XposedBridge.log("[OpenKlimtLauncher] LauncherApplication.onCreate complete, installing dark folder bg hook");
        installDarkFolderBgHook(classLoader);
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$5, reason: invalid class name */
    class AnonymousClass5 extends XC_MethodHook {
        AnonymousClass5() {
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null && methodHookParam.args != null && methodHookParam.args.length >= 3) {
                try {
                    Object obj = methodHookParam.args[0];
                    if (obj != null && obj == LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "U2") && LauncherParallelAnimHook.isAnimRunning(obj)) {
                        XposedBridge.log("[OpenKlimtLauncher] Preserved U2 via Z0(), handler=" + System.identityHashCode(methodHookParam.thisObject));
                        LauncherParallelAnimHook.trackPreservedHandler(methodHookParam.thisObject);
                        methodHookParam.setResult((Object) null);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$6, reason: invalid class name */
    class AnonymousClass6 extends XC_MethodHook {
        AnonymousClass6() {
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null && methodHookParam.args != null && methodHookParam.args.length != 0 && !Boolean.TRUE.equals(methodHookParam.args[0])) {
                try {
                    Object obj = methodHookParam.thisObject;
                    Object fieldValue = LauncherParallelAnimHook.getFieldValue(obj, "t");
                    Object fieldValue2 = fieldValue != null ? LauncherParallelAnimHook.getFieldValue(fieldValue, "v") : null;
                    if (fieldValue2 != null) {
                        String string = fieldValue2.toString();
                        if ("HOME".equals(string) || "NEW_TASK".equals(string)) {
                            int iResolveInvalidatedFlag = LauncherParallelAnimHook.resolveInvalidatedFlag(obj);
                            Object fieldValue3 = LauncherParallelAnimHook.getFieldValue(obj, "b0");
                            if (iResolveInvalidatedFlag != 0 && fieldValue3 != null) {
                                Method declaredMethod = fieldValue3.getClass().getDeclaredMethod("e", Integer.TYPE);
                                declaredMethod.setAccessible(true);
                                if (!Boolean.TRUE.equals(declaredMethod.invoke(fieldValue3, Integer.valueOf(iResolveInvalidatedFlag)))) {
                                    return;
                                }
                            }
                            Object fieldValue4 = LauncherParallelAnimHook.getFieldValue(obj, "U2");
                            if (fieldValue4 != null && LauncherParallelAnimHook.isAnimRunning(fieldValue4)) {
                                XposedBridge.log("[OpenKlimtLauncher] Preserved U2 via u(false), target=" + string + ", handler=" + System.identityHashCode(obj));
                                LauncherParallelAnimHook.setBooleanFieldValue(obj, "z2", false);
                                LauncherParallelAnimHook.endLegacyWindowAnims(obj);
                                LauncherParallelAnimHook.trackPreservedHandler(obj);
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$7, reason: invalid class name */
    class AnonymousClass7 extends XC_MethodHook {
        AnonymousClass7() {
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object fieldValue;
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null) {
                try {
                    Object obj = methodHookParam.thisObject;
                    Object fieldValue2 = LauncherParallelAnimHook.getFieldValue(obj, "t");
                    Object fieldValue3 = fieldValue2 != null ? LauncherParallelAnimHook.getFieldValue(fieldValue2, "v") : null;
                    if (fieldValue3 != null) {
                        String string = fieldValue3.toString();
                        if (("HOME".equals(string) || "NEW_TASK".equals(string)) && !LauncherParallelAnimHook.isAnimRunning(LauncherParallelAnimHook.getFieldValueQuiet(obj, "T2")) && (fieldValue = LauncherParallelAnimHook.getFieldValue(obj, "U2")) != null && LauncherParallelAnimHook.isAnimRunning(fieldValue)) {
                            XposedBridge.log("[OpenKlimtLauncher] Preserved U2 via b1(), target=" + string + ", handler=" + System.identityHashCode(obj));
                            LauncherParallelAnimHook.setBooleanFieldValue(obj, "z2", false);
                            LauncherParallelAnimHook.endLegacyWindowAnims(obj);
                            LauncherParallelAnimHook.trackPreservedHandler(obj);
                            methodHookParam.setResult((Object) null);
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$8, reason: invalid class name */
    class AnonymousClass8 extends XC_MethodHook {
        AnonymousClass8() {
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null) {
                try {
                    Object fieldValueQuiet = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "c");
                    if (fieldValueQuiet != null) {
                        if (LauncherParallelAnimHook.isSupersededHandler(fieldValueQuiet) || LauncherParallelAnimHook.isPreservedHandler(fieldValueQuiet)) {
                            XposedBridge.log("[OpenKlimtLauncher] Suppressed stale r67.onAnimationSuccess(), handler=" + System.identityHashCode(fieldValueQuiet));
                            LauncherParallelAnimHook.clearHandlerReverseOpts(fieldValueQuiet);
                            LauncherParallelAnimHook.untrackPreservedHandler(fieldValueQuiet);
                            methodHookParam.setResult((Object) null);
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$9, reason: invalid class name */
    class AnonymousClass9 extends XC_MethodHook {
        AnonymousClass9() {
        }

        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object fieldValueQuiet;
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null) {
                try {
                    Object fieldValueQuiet2 = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "c");
                    Object fieldValueQuiet3 = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "q");
                    Object fieldValueQuiet4 = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "r");
                    Object fieldValueQuiet5 = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "s");
                    if (fieldValueQuiet2 != null && fieldValueQuiet3 != null && (fieldValueQuiet4 instanceof Object[]) && fieldValueQuiet5 != null && !LauncherParallelAnimHook.getBooleanFieldValue(fieldValueQuiet2, "D0") && (fieldValueQuiet = LauncherParallelAnimHook.getFieldValueQuiet(fieldValueQuiet3, "x")) != null && fieldValueQuiet != fieldValueQuiet2 && LauncherParallelAnimHook.getBooleanFieldValue(fieldValueQuiet, "D0")) {
                        Object fieldValueQuiet6 = LauncherParallelAnimHook.getFieldValueQuiet(fieldValueQuiet3, "f");
                        if (fieldValueQuiet6 instanceof Collection) {
                            Collection collection = (Collection) fieldValueQuiet6;
                            Object fieldValueQuiet7 = LauncherParallelAnimHook.getFieldValueQuiet(fieldValueQuiet3, "v");
                            int intFieldValue = fieldValueQuiet7 != null ? LauncherParallelAnimHook.getIntFieldValue(fieldValueQuiet7, "taskId") : -1;
                            Method declaredMethod = null;
                            for (Object obj : (Object[]) fieldValueQuiet4) {
                                if (obj != null) {
                                    int intFieldValue2 = LauncherParallelAnimHook.getIntFieldValue(obj, "s");
                                    int intFieldValue3 = LauncherParallelAnimHook.getIntFieldValue(obj, "a");
                                    if (intFieldValue2 == 1 && intFieldValue3 != intFieldValue && collection.contains(Integer.valueOf(intFieldValue3))) {
                                        collection.remove(Integer.valueOf(intFieldValue3));
                                        if (declaredMethod == null) {
                                            declaredMethod = fieldValueQuiet5.getClass().getDeclaredMethod("l", obj.getClass());
                                            declaredMethod.setAccessible(true);
                                        }
                                        XposedBridge.log("[OpenKlimtLauncher] ri.onAnimationEnd fixed removeTaskTarget taskId=" + intFieldValue3);
                                        declaredMethod.invoke(fieldValueQuiet5, obj);
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$10, reason: invalid class name */
    class AnonymousClass10 extends XC_MethodHook {
        final /* synthetic */ Map val$mapSynchronizedMap;

        AnonymousClass10(Map map) {
            this.val$mapSynchronizedMap = map;
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            int iExtractOpeningTaskId;
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null && methodHookParam.args != null && methodHookParam.args.length != 0 && (iExtractOpeningTaskId = LauncherParallelAnimHook.extractOpeningTaskId(methodHookParam.args[0])) != -1) {
                ArrayList arrayList = new ArrayList();
                for (WeakReference weakReference : LauncherParallelAnimHook.sPreservedHandlers) {
                    Object obj = weakReference.get();
                    if (obj == null) {
                        LauncherParallelAnimHook.sPreservedHandlers.remove(weakReference);
                    } else {
                        Object fieldValueQuiet = LauncherParallelAnimHook.getFieldValueQuiet(obj, "U2");
                        if (!LauncherParallelAnimHook.isAnimRunning(fieldValueQuiet)) {
                            LauncherParallelAnimHook.sPreservedHandlers.remove(weakReference);
                        } else if (LauncherParallelAnimHook.animContainsTask(fieldValueQuiet, iExtractOpeningTaskId)) {
                            try {
                                Object objInvokeNoArg = LauncherParallelAnimHook.invokeNoArg(fieldValueQuiet, "getLauncherRecord");
                                Object fieldValueQuiet2 = LauncherParallelAnimHook.getFieldValueQuiet(obj, "M2");
                                Object objInvokeNoArg2 = fieldValueQuiet2 != null ? LauncherParallelAnimHook.invokeNoArg(fieldValueQuiet2, "getAppTransitionHelper") : null;
                                if (objInvokeNoArg != null && objInvokeNoArg2 != null) {
                                    LauncherParallelAnimHook.setFieldValue(objInvokeNoArg2, "mAppCloseAnimRecord", objInvokeNoArg);
                                }
                                arrayList.add(fieldValueQuiet);
                            } catch (Throwable th) {
                            }
                        }
                    }
                }
                if (!arrayList.isEmpty()) {
                    this.val$mapSynchronizedMap.put(methodHookParam.thisObject, arrayList);
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$11, reason: invalid class name */
    class AnonymousClass11 extends XC_MethodHook {
        final /* synthetic */ Map val$mapSynchronizedMap;

        AnonymousClass11(Map map) {
            this.val$mapSynchronizedMap = map;
        }

        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            List list;
            if (methodHookParam.args != null && methodHookParam.args.length != 0 && methodHookParam.args[0] != null && (list = (List) this.val$mapSynchronizedMap.remove(methodHookParam.args[0])) != null) {
                Iterator it = list.iterator();
                while (it.hasNext()) {
                    try {
                        Object objInvokeNoArg = LauncherParallelAnimHook.invokeNoArg(it.next(), "getLauncherRecord");
                        Object objInvokeNoArg2 = objInvokeNoArg != null ? LauncherParallelAnimHook.invokeNoArg(objInvokeNoArg, "getAnimatorSet") : null;
                        if (objInvokeNoArg2 != null) {
                            Method declaredMethod = objInvokeNoArg2.getClass().getDeclaredMethod("c", Integer.TYPE);
                            declaredMethod.setAccessible(true);
                            declaredMethod.invoke(objInvokeNoArg2, 4);
                        }
                    } catch (Throwable th) {
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$12, reason: invalid class name */
    class AnonymousClass12 extends XC_MethodHook {
        AnonymousClass12() {
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            int iIntValue;
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null) {
                try {
                    Object fieldValueQuiet = LauncherParallelAnimHook.getFieldValueQuiet(methodHookParam.thisObject, "a");
                    if (fieldValueQuiet != null) {
                        Object fieldValueQuiet2 = LauncherParallelAnimHook.getFieldValueQuiet(fieldValueQuiet, "U2");
                        boolean z = LauncherParallelAnimHook.isSupersededHandler(fieldValueQuiet) || LauncherParallelAnimHook.isPreservedHandler(fieldValueQuiet);
                        boolean zIsEnginePhaseRunning = LauncherParallelAnimHook.isEnginePhaseRunning(fieldValueQuiet2);
                        Object fieldValueQuiet3 = LauncherParallelAnimHook.getFieldValueQuiet(fieldValueQuiet, "t");
                        if (fieldValueQuiet3 != null) {
                            Object objInvokeNoArg = LauncherParallelAnimHook.invokeNoArg(fieldValueQuiet3, "c");
                            iIntValue = objInvokeNoArg instanceof Integer ? ((Integer) objInvokeNoArg).intValue() : -1;
                        } else {
                            iIntValue = -1;
                        }
                        boolean z2 = (iIntValue == -1 || LauncherParallelAnimHook.animContainsTask(fieldValueQuiet2, iIntValue)) ? false : true;
                        if (z || !zIsEnginePhaseRunning || z2) {
                            XposedBridge.log("[OpenKlimtLauncher] Blocked stale zh7.a(): superseded=" + z + ", phaseRunning=" + zIsEnginePhaseRunning + ", taskMismatch=" + z2 + ", reqTaskId=" + iIntValue + ", handler=" + System.identityHashCode(fieldValueQuiet));
                            LauncherParallelAnimHook.clearHandlerReverseOpts(fieldValueQuiet);
                            methodHookParam.setResult(Boolean.FALSE);
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.launcher.LauncherParallelAnimHook$13, reason: invalid class name */
    class AnonymousClass13 extends XC_MethodHook {
        AnonymousClass13() {
        }

        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            boolean z;
            if (LauncherParallelAnimHook.isEnabled() && methodHookParam.thisObject != null && methodHookParam.args != null && methodHookParam.args.length != 0 && methodHookParam.args[0] != null) {
                try {
                    Object obj = methodHookParam.args[0];
                    if ("ICON_CLICK".equals(String.valueOf(LauncherParallelAnimHook.invokeNoArg(obj, "getSource")))) {
                        Object objInvokeNoArg = LauncherParallelAnimHook.invokeNoArg(obj, "getTaskId");
                        int iIntValue = objInvokeNoArg instanceof Integer ? ((Integer) objInvokeNoArg).intValue() : -1;
                        if (iIntValue > 0) {
                            Object objInvokeNoArg2 = LauncherParallelAnimHook.invokeNoArg(methodHookParam.thisObject, "getAnimRegistry");
                            Object objInvokeNoArg3 = objInvokeNoArg2 != null ? LauncherParallelAnimHook.invokeNoArg(objInvokeNoArg2, "d") : null;
                            if (!(objInvokeNoArg3 instanceof Iterable)) {
                                z = false;
                            } else {
                            Iterator it = ((Iterable) objInvokeNoArg3).iterator();
                            while (true) {
                                if (!it.hasNext()) {
                                    z = false;
                                    break;
                                }
                                Object next = it.next();
                                if (next != null) {
                                    Object objInvokeNoArg4 = LauncherParallelAnimHook.invokeNoArg(next, "getAnimationType");
                                    boolean z2 = objInvokeNoArg4 != null && Boolean.TRUE.equals(LauncherParallelAnimHook.invokeNoArg(objInvokeNoArg4, "getIsOpenAnim"));
                                    boolean zEquals = Boolean.TRUE.equals(LauncherParallelAnimHook.invokeNoArg(next, "isReversed"));
                                    if (!z2 && !zEquals && LauncherParallelAnimHook.isEnginePhaseRunning(next) && LauncherParallelAnimHook.animContainsTask(next, iIntValue) && !LauncherParallelAnimHook.isSupersededAnim(next)) {
                                        z = true;
                                        break;
                                    }
                                }
                            }
                            }
                            if (!z) {
                                XposedBridge.log("[OpenKlimtLauncher] Blocked reverseAnimation ICON_CLICK fallback to wrong app, reqTaskId=" + iIntValue);
                                methodHookParam.setResult((Object) null);
                                return;
                            }
                            return;
                        }
                        methodHookParam.setResult((Object) null);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    public static int resolveInvalidatedFlag(Object obj) {
        int i = sStateHandlerInvalidatedFlag;
        if (i == 0) {
            try {
                int i2 = findField(obj.getClass(), "c1").getInt(null);
                sStateHandlerInvalidatedFlag = i2;
                return i2;
            } catch (Throwable th) {
                return 0;
            }
        }
        return i;
    }

    public static void endLegacyWindowAnims(Object obj) {
        try {
            Object fieldValueQuiet = getFieldValueQuiet(obj, "n0");
            if (fieldValueQuiet instanceof Object[]) {
                for (Object obj2 : (Object[]) fieldValueQuiet) {
                    if (obj2 != null) {
                        try {
                            invokeNoArg(obj2, "end");
                        } catch (Throwable th) {
                        }
                    }
                }
            }
            Object fieldValueQuiet2 = getFieldValueQuiet(obj, "o0");
            if (fieldValueQuiet2 instanceof Animator) {
                ((Animator) fieldValueQuiet2).end();
            }
        } catch (Throwable th2) {
        }
    }

    private static void clearSessionReverseOpts(Object obj) {
        if (obj != null) {
            try {
                invokeNoArg(obj, "resetRecentReverseOpts");
            } catch (Throwable th) {
            }
            try {
                Object objInvokeNoArg = invokeNoArg(obj, "getFloatingIconView");
                if (objInvokeNoArg instanceof View) {
                    View view = (View) objInvokeNoArg;
                    view.setOnClickListener(null);
                    view.setOnTouchListener(null);
                    view.setClickable(false);
                }
            } catch (Throwable th2) {
            }
        }
    }

    public static void clearHandlerReverseOpts(Object obj) {
        Object obj2;
        if (obj != null) {
            try {
                Object fieldValueQuiet = getFieldValueQuiet(obj, "T3");
                Object fieldValueQuiet2 = fieldValueQuiet != null ? getFieldValueQuiet(fieldValueQuiet, "b") : null;
                try {
                    clearSessionReverseOpts(fieldValueQuiet2);
                } catch (Throwable th) {
                }
                obj2 = fieldValueQuiet2;
            } catch (Throwable th2) {
                obj2 = null;
            }
            try {
                Object fieldValueQuiet3 = getFieldValueQuiet(obj, "U2");
                Object objInvokeNoArg = fieldValueQuiet3 != null ? invokeNoArg(fieldValueQuiet3, "getLauncherRecord") : null;
                Object objInvokeNoArg2 = objInvokeNoArg != null ? invokeNoArg(objInvokeNoArg, "getIconSurfaceSession") : null;
                if (objInvokeNoArg2 != null && objInvokeNoArg2 != obj2) {
                    clearSessionReverseOpts(objInvokeNoArg2);
                }
            } catch (Throwable th3) {
            }
        }
    }

    public static void trackPreservedHandler(Object obj) {
        if (obj != null) {
            sSupersededHandlers.add(obj);
            clearHandlerReverseOpts(obj);
            for (WeakReference<Object> weakReference : sPreservedHandlers) {
                Object obj2 = weakReference.get();
                if (obj2 == null) {
                    sPreservedHandlers.remove(weakReference);
                } else if (obj2 == obj) {
                    return;
                }
            }
            sPreservedHandlers.add(new WeakReference<>(obj));
        }
    }

    public static boolean isSupersededHandler(Object obj) {
        return obj != null && sSupersededHandlers.contains(obj);
    }

    public static boolean isSupersededAnim(Object obj) {
        boolean z = false;
        if (obj != null) {
            synchronized (sSupersededHandlers) {
                for (Object obj2 : sSupersededHandlers) {
                    if (obj2 != null && getFieldValueQuiet(obj2, "U2") == obj) {
                        z = true;
                    }
                }
            }
        }
        return z;
    }

    public static boolean isPreservedHandler(Object obj) {
        if (obj == null) {
            return false;
        }
        for (WeakReference<Object> weakReference : sPreservedHandlers) {
            Object obj2 = weakReference.get();
            if (obj2 == null) {
                sPreservedHandlers.remove(weakReference);
            } else if (obj2 == obj) {
                return true;
            }
        }
        return false;
    }

    public static void untrackPreservedHandler(Object obj) {
        if (obj != null) {
            for (WeakReference<Object> weakReference : sPreservedHandlers) {
                Object obj2 = weakReference.get();
                if (obj2 == null || obj2 == obj) {
                    sPreservedHandlers.remove(weakReference);
                }
            }
        }
    }

    public static boolean isEnginePhaseRunning(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            Object objInvokeNoArg = invokeNoArg(obj, "getState");
            if (objInvokeNoArg != null) {
                return "RUNNING".equals(objInvokeNoArg.toString());
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static boolean isAnimRunning(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            Object objInvokeNoArg = invokeNoArg(obj, "getLauncherRecord");
            Object objInvokeNoArg2 = objInvokeNoArg != null ? invokeNoArg(objInvokeNoArg, "getAnimatorSet") : null;
            if (objInvokeNoArg2 != null) {
                return Boolean.TRUE.equals(invokeNoArg(objInvokeNoArg2, "f"));
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static boolean animContainsTask(Object obj, int i) {
        try {
            Object objInvokeNoArg = invokeNoArg(obj, "getLauncherRecord");
            if (objInvokeNoArg == null) {
                return false;
            }
            Object objInvokeNoArg2 = invokeNoArg(objInvokeNoArg, "getAnimTaskIds");
            if (!(objInvokeNoArg2 instanceof Iterable)) {
                return false;
            }
            for (Object obj2 : (Iterable) objInvokeNoArg2) {
                if ((obj2 instanceof Integer) && ((Integer) obj2).intValue() == i) {
                    return true;
                }
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static int extractOpeningTaskId(Object obj) {
        try {
            if (!(obj instanceof Object[])) {
                return -1;
            }
            for (Object obj2 : (Object[]) obj) {
                if (obj2 != null && getIntFieldValue(obj2, "mode") == 0) {
                    return getIntFieldValue(obj2, "taskId");
                }
            }
            return -1;
        } catch (Throwable th) {
            return -1;
        }
    }

    private static Field findField(Class<?> cls, String str) throws NoSuchFieldException {
        while (cls != null) {
            try {
                Field declaredField = cls.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(str);
    }

    public static Object getFieldValue(Object obj, String str) throws Exception {
        return findField(obj.getClass(), str).get(obj);
    }

    public static Object getFieldValueQuiet(Object obj, String str) {
        try {
            return getFieldValue(obj, str);
        } catch (Throwable th) {
            return null;
        }
    }

    public static void setFieldValue(Object obj, String str, Object obj2) throws Exception {
        findField(obj.getClass(), str).set(obj, obj2);
    }

    public static boolean getBooleanFieldValue(Object obj, String str) throws Exception {
        return findField(obj.getClass(), str).getBoolean(obj);
    }

    public static void setBooleanFieldValue(Object obj, String str, boolean z) throws Exception {
        findField(obj.getClass(), str).setBoolean(obj, z);
    }

    public static int getIntFieldValue(Object obj, String str) throws Exception {
        return findField(obj.getClass(), str).getInt(obj);
    }

    public static Object invokeNoArg(Object obj, String str) throws Exception {
        for (Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            try {
                Method declaredMethod = superclass.getDeclaredMethod(str, new Class[0]);
                declaredMethod.setAccessible(true);
                return declaredMethod.invoke(obj, new Object[0]);
            } catch (NoSuchMethodException e) {
            }
        }
        throw new NoSuchMethodException(str);
    }
}
