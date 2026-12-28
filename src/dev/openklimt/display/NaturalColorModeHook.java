package dev.openklimt.display;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.WindowManager;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class NaturalColorModeHook {
    private static final String TAG = "[OpenKlimtNaturalColor] ";
    private static final long AOD_DROP_DELAY_MS = 1000L;
    private static final int AOD_RATE_ID_60HZ = 2;

    private static final Handler sMainHandler = new Handler(Looper.getMainLooper());
    private static volatile long sAodShownAtMs = 0L;
    private static volatile boolean sWasAodShowing = false;
    private static volatile boolean sTraversalScheduled = false;
    private static volatile Object sLastPolicy = null;
    private static final Runnable sAodDropRunnable = new Runnable() {
        @Override
        public void run() {
            sTraversalScheduled = false;
            Object policy = sLastPolicy;
            if (policy == null || !sWasAodShowing || sAodShownAtMs == 0L) {
                return;
            }
            long elapsed = SystemClock.elapsedRealtime() - sAodShownAtMs;
            if (elapsed < AOD_DROP_DELAY_MS) {
                sTraversalScheduled = true;
                sMainHandler.postDelayed(this, AOD_DROP_DELAY_MS - elapsed + 50L);
                return;
            }
            try {
                if (!Boolean.TRUE.equals(XposedHelpers.callMethod(policy, "isAodShowing"))) {
                    resetAodTimer();
                    return;
                }
                Object wms = XposedHelpers.getObjectField(policy, "mWmService");
                if (wms != null) {
                    Object globalLock = XposedHelpers.getObjectField(wms, "mGlobalLock");
                    if (globalLock != null) {
                        synchronized (globalLock) {
                            XposedHelpers.callMethod(wms, "requestTraversal");
                        }
                    } else {
                        XposedHelpers.callMethod(wms, "requestTraversal");
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static void resetAodTimer() {
        sWasAodShowing = false;
        sAodShownAtMs = 0L;
        if (sTraversalScheduled) {
            sTraversalScheduled = false;
            sMainHandler.removeCallbacks(sAodDropRunnable);
        }
    }

    private static void onAodShowingChanged(boolean showing) {
        if (!showing) {
            resetAodTimer();
            return;
        }
        if (!sWasAodShowing || sAodShownAtMs == 0L) {
            sWasAodShowing = true;
            sAodShownAtMs = SystemClock.elapsedRealtime();
            if (!sTraversalScheduled) {
                sTraversalScheduled = true;
                sMainHandler.removeCallbacks(sAodDropRunnable);
                sMainHandler.postDelayed(sAodDropRunnable, AOD_DROP_DELAY_MS + 50L);
            }
        }
    }

    private static boolean shouldDropAodRefreshRate(Object policy) {
        if (policy == null) {
            return false;
        }
        sLastPolicy = policy;
        boolean aodNow;
        try {
            aodNow = Boolean.TRUE.equals(XposedHelpers.callMethod(policy, "isAodShowing"));
        } catch (Throwable ignored) {
            return false;
        }
        if (!aodNow) {
            resetAodTimer();
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (!sWasAodShowing || sAodShownAtMs == 0L) {
            onAodShowingChanged(true);
            return false;
        }
        long elapsed = now - sAodShownAtMs;
        if (elapsed >= AOD_DROP_DELAY_MS) {
            return true;
        }
        if (!sTraversalScheduled) {
            sTraversalScheduled = true;
            sMainHandler.postDelayed(sAodDropRunnable, AOD_DROP_DELAY_MS - elapsed + 50L);
        }
        return false;
    }

    private static boolean isKlimtDevice() {
        try {
            if ("klimt".equalsIgnoreCase(Build.DEVICE)
                    || "klimt".equalsIgnoreCase(Build.PRODUCT)
                    || "2506BPN68G".equalsIgnoreCase(Build.MODEL)) {
                return true;
            }
            Class<?> sp = Class.forName("android.os.SystemProperties");
            String dev = (String) sp.getMethod("get", String.class, String.class)
                    .invoke(null, "ro.product.device", "");
            return "klimt".equalsIgnoreCase(dev);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void hookAodRefreshRate(ClassLoader cl) {
        try {
            Class<?> policyCls = XposedHelpers.findClassIfExists(
                    "com.android.server.wm.OplusRefreshRatePolicyImpl", cl);
            Class<?> pickDataCls = XposedHelpers.findClassIfExists(
                    "com.android.server.wm.OplusRefreshRatePolicyImpl$PickRefreshRateData", cl);
            if (policyCls == null) {
                return;
            }
            // rateId 2 = 60 Hz (lowest mode exposed by dsi_o12u_42_02_0a_dsc_cmd; no 30 Hz hardware mode)
            XposedHelpers.findAndHookMethod(policyCls, "getKeyguardRefreshRateId", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (shouldDropAodRefreshRate(param.thisObject)) {
                            param.setResult(Integer.valueOf(AOD_RATE_ID_60HZ));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            if (pickDataCls != null) {
                XposedBridge.hookAllMethods(pickDataCls, "getNormalModePickPreferredId", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object outer = XposedHelpers.getObjectField(param.thisObject, "this$0");
                            if (shouldDropAodRefreshRate(outer)) {
                                param.setResult(Integer.valueOf(AOD_RATE_ID_60HZ));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
            Class<?> keyguardCtrlCls = XposedHelpers.findClassIfExists(
                    "com.android.server.wm.KeyguardController", cl);
            if (keyguardCtrlCls != null) {
                XposedBridge.hookAllMethods(keyguardCtrlCls, "setAodShowing", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (param.args != null && param.args.length >= 1 && param.args[0] instanceof Boolean) {
                            onAodShowingChanged(((Boolean) param.args[0]).booleanValue());
                        }
                    }
                });
            }
            XposedBridge.log(TAG + "Active AOD refresh rate cap (60 Hz after 1s delay) in system_server");
        } catch (Throwable th) {
            XposedBridge.log(TAG + "hookAodRefreshRate error: " + th);
        }
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null || !isKlimtDevice()) {
            return;
        }
        String pkg = lpparam.packageName;
        if ("android".equals(pkg)) {
            hookAodRefreshRate(lpparam.classLoader);
            return;
        }
        if (!"com.android.systemui".equals(pkg)
                && !"com.android.launcher".equals(pkg)
                && !"com.oplus.wallpapers".equals(pkg)) {
            return;
        }

        try {
            XposedHelpers.findAndHookMethod(
                    WindowManager.LayoutParams.class,
                    "setColorMode",
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (param.args != null && param.args.length >= 1 && param.args[0] instanceof Integer) {
                                int mode = ((Integer) param.args[0]).intValue();
                                // Prevent WCG (1) / HDR (2) switches so lockscreen, OneShot, and launcher stay Natural/default
                                if (mode == 1 || mode == 2) {
                                    param.args[0] = Integer.valueOf(0);
                                }
                            }
                        }
                    });
            XposedHelpers.findAndHookMethod(
                    WindowManager.LayoutParams.class,
                    "setDesiredHdrHeadroom",
                    float.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (param.args != null && param.args.length >= 1) {
                                param.args[0] = Float.valueOf(1.0f);
                            }
                        }
                    });
        } catch (Throwable th) {
            XposedBridge.log(TAG + "LayoutParams hook error in " + pkg + ": " + th);
        }

        if ("com.android.systemui".equals(pkg)) {
            try {
                Class<?> hdrCls = XposedHelpers.findClassIfExists(
                        "com.oplus.systemui.common.OplusHdrUIController", lpparam.classLoader);
                if (hdrCls != null) {
                    XposedBridge.hookAllMethods(hdrCls, "isHdrEffectEnabled",
                            XC_MethodReplacement.returnConstant(Boolean.FALSE));
                    XposedBridge.log(TAG + "Disabled HDR color mode switching in OplusHdrUIController");
                }
            } catch (Throwable th) {
                XposedBridge.log(TAG + "OplusHdrUIController hook error: " + th);
            }
        }

        XposedBridge.log(TAG + "Active (Natural/default color mode lock) in " + pkg);
    }
}
