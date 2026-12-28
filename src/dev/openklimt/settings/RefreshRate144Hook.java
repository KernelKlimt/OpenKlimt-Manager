package dev.openklimt.settings;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.graphics.Point;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Display;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class RefreshRate144Hook {
    public static final String KEY_UNLOCK_144HZ = "unlock_144hz_refresh_rate";
    public static final String GLOBAL_KEY_UNLOCK_144HZ = "openklimt_unlock_144hz_refresh_rate";

    private static XSharedPreferences sPrefs;

    // system_server global extreme refresh state
    private static final class TargetState {
        final int rateId;
        final float hz;
        final Set<Integer> lowerRateIds;

        TargetState(int rateId, float hz, Set<Integer> lowerRateIds) {
            this.rateId = rateId;
            this.hz = hz;
            this.lowerRateIds = lowerRateIds;
        }

        static final TargetState NONE = new TargetState(0, 0f, Collections.<Integer>emptySet());
    }

    private static volatile TargetState sTarget = TargetState.NONE;
    private static volatile int sExtremeSettingModeIndex = -1;
    private static volatile Object sPolicyInstance = null;
    private static Method sGetRefreshRateIdByRate = null;
    private static Method sGetRefreshRateById = null;
    private static Method sGetSettingModeIndex = null;

    private static boolean isEnabled(Context ctx) {
        if (ctx != null) {
            try {
                int v = Settings.Global.getInt(ctx.getContentResolver(), GLOBAL_KEY_UNLOCK_144HZ, -1);
                if (v != -1) {
                    return v == 1;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            if (sPrefs == null) {
                sPrefs = new XSharedPreferences("dev.openklimt", "klimt_camera_prefs");
                sPrefs.makeWorldReadable();
            } else {
                sPrefs.reload();
            }
            return sPrefs.getBoolean(KEY_UNLOCK_144HZ, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void hookSettings(ClassLoader cl) {
        final Class<?> utilsCls = XposedHelpers.findClassIfExists(
                "com.oplus.settings.feature.display.ScreenRefreshUtils", cl);
        if (utilsCls == null) {
            return;
        }

        // Unlock native 144Hz extreme refresh option
        XposedBridge.hookAllMethods(utilsCls, "getExtremeRefreshLevelRate", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (!isEnabled(null)) return;
                int orig = (param.getResult() instanceof Integer)
                        ? ((Integer) param.getResult()).intValue() : 0;
                if (orig <= 120) {
                    param.setResult(Integer.valueOf(144));
                }
            }
        });

        XposedBridge.log("[OpenKlimtSettings] Hooked ScreenRefreshUtils for 144Hz");
    }

    // ---- system_server ("android") global 144Hz enforcement ----

    private static Object getFieldSafe(Object obj, String name) {
        if (obj == null) return null;
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static TargetState computeTarget(Context ctx, Object policyObj) {
        if (ctx == null || policyObj == null) return TargetState.NONE;
        try {
            Object dispId = getFieldSafe(policyObj, "mDisplayId");
            if (!(dispId instanceof Integer) || ((Integer) dispId).intValue() != 0) {
                return TargetState.NONE;
            }
            ContentResolver cr = ctx.getContentResolver();
            if (Settings.Global.getInt(cr, GLOBAL_KEY_UNLOCK_144HZ, 0) != 1) {
                return TargetState.NONE;
            }
            if (Settings.Secure.getInt(cr, "oplus_customize_screen_refresh_rate", 0) != 8) {
                return TargetState.NONE;
            }
            int choiceRate = Settings.Secure.getInt(cr, "choice_mode_rate", 0);
            if (choiceRate <= 120) {
                return TargetState.NONE;
            }
            Object displayInfo = getFieldSafe(policyObj, "mDisplayInfo");
            Object service = getFieldSafe(policyObj, "sService");
            if (displayInfo == null || service == null) return TargetState.NONE;

            Method getRes = service.getClass().getDeclaredMethod("getCurrentResolution");
            getRes.setAccessible(true);
            Object resObj = getRes.invoke(service);
            if (!(resObj instanceof Point)) return TargetState.NONE;
            Point pt = (Point) resObj;

            Object modesObj = displayInfo.getClass().getField("supportedModes").get(displayInfo);
            if (!(modesObj instanceof Object[])) return TargetState.NONE;
            for (Object mObj : (Object[]) modesObj) {
                if (!(mObj instanceof Display.Mode)) continue;
                Display.Mode mode = (Display.Mode) mObj;
                if (mode.getPhysicalWidth() == pt.x && mode.getPhysicalHeight() == pt.y
                        && Math.abs(mode.getRefreshRate() - (float) choiceRate) < 0.5f) {
                    Object idObj = sGetRefreshRateIdByRate != null
                            ? sGetRefreshRateIdByRate.invoke(null, Float.valueOf((float) choiceRate)) : null;
                    if (!(idObj instanceof Integer)) return TargetState.NONE;
                    int targetId = ((Integer) idObj).intValue();
                    Object hzObj = sGetRefreshRateById != null
                            ? sGetRefreshRateById.invoke(null, Integer.valueOf(targetId)) : null;
                    if (!(hzObj instanceof Float)) return TargetState.NONE;
                    float targetHz = ((Float) hzObj).floatValue();
                    if (targetHz <= 120.0f || Math.abs(targetHz - (float) choiceRate) >= 1.0f) {
                        return TargetState.NONE;
                    }
                    Set<Integer> lowerIds = new LinkedHashSet<Integer>();
                    for (int cand = 1; cand <= 8; cand++) {
                        try {
                            Object cHzObj = sGetRefreshRateById.invoke(null, Integer.valueOf(cand));
                            if (cHzObj instanceof Float) {
                                float cHz = ((Float) cHzObj).floatValue();
                                if (cHz >= 120.0f && cHz + 0.5f < targetHz) {
                                    lowerIds.add(Integer.valueOf(cand));
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    return new TargetState(targetId, targetHz, lowerIds);
                }
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt144] computeTarget error: " + th);
        }
        return TargetState.NONE;
    }

    private static void setupSystemObserver(final Object policyObj) {
        if (policyObj == null || sPolicyInstance != null) return;
        try {
            Object dispId = getFieldSafe(policyObj, "mDisplayId");
            if (!(dispId instanceof Integer) || ((Integer) dispId).intValue() != 0) return;
            Object ctxObj = getFieldSafe(policyObj, "mContext");
            if (!(ctxObj instanceof Context)) return;
            final Context ctx = (Context) ctxObj;
            Object configs = getFieldSafe(policyObj, "mConfigs");
            if (configs == null) return;
            Method getListener = configs.getClass().getDeclaredMethod("getConfigListChangeListener");
            getListener.setAccessible(true);
            final Object listener = getListener.invoke(configs);
            if (listener == null) return;
            final Method onChangeMethod = listener.getClass().getDeclaredMethod("onConfigListChange");
            onChangeMethod.setAccessible(true);

            Object modeIdxObj = sGetSettingModeIndex != null ? sGetSettingModeIndex.invoke(null, Integer.valueOf(8)) : null;
            if (!(modeIdxObj instanceof Integer)) return;
            int modeIdx = ((Integer) modeIdxObj).intValue();
            if (modeIdx < 1 || modeIdx >= 8) return;

            sExtremeSettingModeIndex = modeIdx;
            sPolicyInstance = policyObj;
            sTarget = computeTarget(ctx, policyObj);

            ContentResolver cr = ctx.getContentResolver();
            Handler handler = new Handler(Looper.getMainLooper());
            ContentObserver obs = new ContentObserver(handler) {
                @Override
                public void onChange(boolean selfChange, Uri uri) {
                    TargetState next = computeTarget(ctx, policyObj);
                    if (next.rateId != sTarget.rateId || next.hz != sTarget.hz) {
                        sTarget = next;
                        try {
                            onChangeMethod.invoke(listener);
                            XposedBridge.log("[OpenKlimt144] Global extreme target: " + next.hz + " Hz (ID " + next.rateId + ")");
                        } catch (Throwable th) {
                            XposedBridge.log("[OpenKlimt144] onConfigListChange error: " + th);
                        }
                    }
                }
            };
            cr.registerContentObserver(Settings.Global.getUriFor(GLOBAL_KEY_UNLOCK_144HZ), false, obs);
            cr.registerContentObserver(Settings.Global.getUriFor("low_power"), false, obs);
            cr.registerContentObserver(Settings.Secure.getUriFor("oplus_customize_screen_refresh_rate"), false, obs);
            cr.registerContentObserver(Settings.Secure.getUriFor("choice_mode_rate"), false, obs);
            cr.registerContentObserver(Settings.Secure.getUriFor("oplus_customize_screen_resolution_adjust"), false, obs);
            XposedBridge.log("[OpenKlimt144] System observer ready (modeIdx=" + modeIdx + ", target=" + sTarget.hz + "Hz)");
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt144] setupSystemObserver error: " + th);
        }
    }

    private static void hookSystemServer(ClassLoader cl) {
        try {
            Class<?> configsCls = XposedHelpers.findClassIfExists("com.android.server.wm.OplusRefreshRateConfigs", cl);
            Class<?> prefDataCls = XposedHelpers.findClassIfExists("com.android.server.wm.OplusRefreshRateConstants$PreferredRefreshRateData", cl);
            Class<?> policyCls = XposedHelpers.findClassIfExists("com.android.server.wm.OplusRefreshRatePolicyImpl", cl);
            Class<?> pickDataCls = XposedHelpers.findClassIfExists("com.android.server.wm.OplusRefreshRatePolicyImpl$PickRefreshRateData", cl);
            Class<?> utilsCls = XposedHelpers.findClassIfExists("com.android.server.wm.OplusRefreshRateUtils", cl);
            if (configsCls == null || prefDataCls == null || policyCls == null || utilsCls == null) {
                return;
            }

            sGetRefreshRateIdByRate = utilsCls.getDeclaredMethod("getRefreshRateIdByRate", float.class);
            sGetRefreshRateIdByRate.setAccessible(true);
            sGetRefreshRateById = utilsCls.getDeclaredMethod("getRefreshRateById", int.class);
            sGetRefreshRateById.setAccessible(true);
            sGetSettingModeIndex = utilsCls.getDeclaredMethod("getSettingModeIndex", int.class);
            sGetSettingModeIndex.setAccessible(true);

            XposedHelpers.findAndHookMethod(configsCls, "getDefaultRateId", int.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    TargetState t = sTarget;
                    if (t.rateId == 0) return;
                    if (param.args != null && param.args.length >= 1 && Integer.valueOf(8).equals(param.args[0])
                            && param.getResult() instanceof Integer && t.lowerRateIds.contains(param.getResult())) {
                        param.setResult(Integer.valueOf(t.rateId));
                    }
                }
            });

            XposedHelpers.findAndHookMethod(configsCls, "getDefaultMaxRate", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    TargetState t = sTarget;
                    if (t.rateId == 0 || !(param.getResult() instanceof Float)) return;
                    if (((Float) param.getResult()).floatValue() < t.hz) {
                        param.setResult(Float.valueOf(t.hz));
                    }
                }
            });

            XposedBridge.hookAllMethods(prefDataCls, "getPreferredRefreshRateId", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    TargetState t = sTarget;
                    if (t.rateId == 0 || param.args == null || param.args.length == 0) return;
                    Object lastArg = param.args[param.args.length - 1];
                    if (!Integer.valueOf(sExtremeSettingModeIndex).equals(lastArg)) return;
                    if (param.args.length == 2 && !Integer.valueOf(0).equals(param.args[0])) return;
                    if (param.getResult() instanceof Integer && t.lowerRateIds.contains(param.getResult())) {
                        param.setResult(Integer.valueOf(t.rateId));
                    }
                }
            });

            if (pickDataCls != null) {
                XposedBridge.hookAllMethods(pickDataCls, "getNormalModePickPreferredId", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        TargetState t = sTarget;
                        if (t.rateId == 0 || !(param.getResult() instanceof Integer)) {
                            return;
                        }
                        Object self = param.thisObject;
                        if (self == null || !Boolean.TRUE.equals(getFieldSafe(self, "mFocusFromKeyguard"))) {
                            return;
                        }
                        if (Integer.valueOf(t.rateId).equals(param.getResult())) {
                            try {
                                Object id120 = sGetRefreshRateIdByRate != null
                                        ? sGetRefreshRateIdByRate.invoke(null, Float.valueOf(120.0f)) : null;
                                if (id120 instanceof Integer && ((Integer) id120).intValue() > 0) {
                                    int capId = ((Integer) id120).intValue();
                                    Field f = self.getClass().getDeclaredField("mLastPickPreferredId");
                                    f.setAccessible(true);
                                    f.setInt(self, capId);
                                    param.setResult(Integer.valueOf(capId));
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                });
            }

            XposedHelpers.findAndHookMethod(policyCls, "onSystemReady", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    setupSystemObserver(param.thisObject);
                }
            });

            XposedBridge.log("[OpenKlimt144] Hooked system_server OplusRefreshRate for global 144Hz");
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt144] hookSystemServer error: " + th);
        }
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null) return;
        if ("com.android.settings".equals(lpparam.packageName)) {
            hookSettings(lpparam.classLoader);
        } else if ("android".equals(lpparam.packageName)) {
            hookSystemServer(lpparam.classLoader);
        }
    }
}
