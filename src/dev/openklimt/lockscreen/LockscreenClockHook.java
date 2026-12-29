package dev.openklimt.lockscreen;

import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.graphics.Matrix;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.SurfaceControl;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.PathInterpolator;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class LockscreenClockHook {
    public static final String PREF_KEY_IOS_CLOCK = "ios_like_clock_position";
    public static final String SYS_KEY_IOS_CLOCK = "openklimt_ios_like_clock_position";
    public static final int CLOCK_OFFSET_DP = -10;

    private static final class ShaderEffectRecord {
        final Method createMethod;
        final Object[] createArgs;
        final RuntimeShader shader;

        ShaderEffectRecord(Method createMethod, Object[] createArgs, RuntimeShader shader) {
            this.createMethod = createMethod;
            this.createArgs = createArgs;
            this.shader = shader;
        }
    }

    private static XSharedPreferences sPrefs;
    private static final Set<ViewGroup> sClockContainers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<ViewGroup, Boolean>()));
    private static final Set<ClassLoader> sHookedPluginLoaders =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<ClassLoader, Boolean>()));
    private static final Set<Object> sGlassHelpers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<Object, Boolean>()));
    private static final Map<RuntimeShader, float[]> sTrackedShaders =
            Collections.synchronizedMap(new WeakHashMap<RuntimeShader, float[]>());
    private static final Map<RenderEffect, ShaderEffectRecord> sEffectRecords =
            Collections.synchronizedMap(new WeakHashMap<RenderEffect, ShaderEffectRecord>());
    private static final Map<View, ShaderEffectRecord> sViewEffectRecords =
            Collections.synchronizedMap(new WeakHashMap<View, ShaderEffectRecord>());
    private static final ThreadLocal<Boolean> sUpdatingShader = new ThreadLocal<Boolean>();
    private static volatile float sLastAppliedOffsetPx = 0f;
    private static volatile float sConfiguredOffsetPx = 0f;
    private static final String ACTION_LAUNCHER_CLOCK_OFFSET = "dev.openklimt.ACTION_LAUNCHER_CLOCK_OFFSET";
    private static volatile boolean sIsLauncherPkg = false;
    private static volatile float sLauncherOffsetPx = 0f;
    private static volatile boolean sLauncherReceiverRegistered = false;
    private static volatile boolean sObserverRegistered = false;
    private static volatile int sCurrentUiState = 2;
    private static final Handler sMainHandler = new Handler(Looper.getMainLooper());
    private static ValueAnimator sLockVhscAnimator = null;
    private static volatile Object sActiveVhscHelper = null;
    private static volatile SurfaceControl sActiveVhscSc = null;
    private static volatile float sCurrentVhscOffsetY = 0f;
    private static volatile float sBaseVhscTranslationY = 0f;

    // ColorOS uiState: 1 = UNLOCK (Home), 2 = KEYGUARD (Lockscreen), 3 = WORKSHOP_AOD
    private static boolean shouldApplyOffsetForState(int uiState) {
        return uiState != 1;
    }

    private static XSharedPreferences getPrefs() {
        if (sPrefs == null) {
            sPrefs = new XSharedPreferences("dev.openklimt", "klimt_camera_prefs");
            sPrefs.makeWorldReadable();
        } else {
            sPrefs.reload();
        }
        return sPrefs;
    }

    public static boolean isEnabled(Context ctx) {
        if (ctx != null) {
            try {
                int sysVal = Settings.System.getInt(ctx.getContentResolver(), SYS_KEY_IOS_CLOCK, -1);
                if (sysVal != -1) {
                    return sysVal == 1;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            return getPrefs().getBoolean(PREF_KEY_IOS_CLOCK, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static float getClockOffsetPx(Context ctx) {
        if (ctx == null || !isEnabled(ctx)) return 0f;
        return CLOCK_OFFSET_DP * ctx.getResources().getDisplayMetrics().density;
    }

    private static void ensureObserver(Context ctx) {
        if (sObserverRegistered || ctx == null) return;
        synchronized (LockscreenClockHook.class) {
            if (sObserverRegistered) return;
            try {
                final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                ContentResolver cr = appCtx.getContentResolver();
                ContentObserver observer = new ContentObserver(sMainHandler) {
                    @Override
                    public void onChange(boolean selfChange, Uri uri) {
                        applyToAll(false);
                    }
                };
                cr.registerContentObserver(Settings.System.getUriFor(SYS_KEY_IOS_CLOCK), false, observer);
                sObserverRegistered = true;
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLockscreen] Observer registration failed: " + th);
            }
        }
    }

    private static void invalidateTree(View v) {
        if (v == null) return;
        v.invalidate();
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                invalidateTree(vg.getChildAt(i));
            }
        }
    }

    private static void updateTrackedShaders(float offsetPx) {
        sLastAppliedOffsetPx = offsetPx;
        ArrayList<Map.Entry<RuntimeShader, float[]>> entries;
        synchronized (sTrackedShaders) {
            entries = new ArrayList<Map.Entry<RuntimeShader, float[]>>(sTrackedShaders.entrySet());
        }
        ArrayList<Map.Entry<View, ShaderEffectRecord>> viewEntries;
        synchronized (sViewEffectRecords) {
            viewEntries = new ArrayList<Map.Entry<View, ShaderEffectRecord>>(sViewEffectRecords.entrySet());
        }
        if (!entries.isEmpty() || !viewEntries.isEmpty()) {
            sUpdatingShader.set(Boolean.TRUE);
            try {
                for (Map.Entry<RuntimeShader, float[]> e : entries) {
                    RuntimeShader shader = e.getKey();
                    float[] base = e.getValue();
                    if (shader != null && base != null && base.length >= 2) {
                        try {
                            shader.setFloatUniform("u_translation", base[0], base[1] + offsetPx);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                for (Map.Entry<View, ShaderEffectRecord> ve : viewEntries) {
                    View view = ve.getKey();
                    ShaderEffectRecord rec = ve.getValue();
                    if (view != null && rec != null && rec.shader != null && sTrackedShaders.containsKey(rec.shader)) {
                        try {
                            rec.createMethod.setAccessible(true);
                            Object fresh = rec.createMethod.invoke(null, rec.createArgs);
                            if (fresh instanceof RenderEffect) {
                                view.setRenderEffect((RenderEffect) fresh);
                                view.invalidate();
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } finally {
                sUpdatingShader.set(Boolean.FALSE);
            }
        }

        ArrayList<Object> helpers;
        synchronized (sGlassHelpers) {
            helpers = new ArrayList<Object>(sGlassHelpers);
        }
        for (Object helper : helpers) {
            if (helper != null) {
                try {
                    XposedHelpers.callMethod(helper, "refreshRenderEffect");
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static boolean isDepthForegroundView(View v) {
        if (v == null) return false;
        int id = v.getId();
        if (id == View.NO_ID) return false;
        try {
            String entry = v.getResources().getResourceEntryName(id);
            return "depth_scenery_panel".equals(entry)
                    || "wallpaper_dynamic_depth_video_layout".equals(entry)
                    || "text_clock_shell_depth_field".equals(entry)
                    || "text_clock_shell_wallpaper_dynamic_depth_video".equals(entry);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void counterTranslateDepthViews(ViewGroup root, float counterPx, boolean animate, int depth) {
        if (root == null || depth > 4) return;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            if (isDepthForegroundView(child)) {
                if (animate) {
                    child.animate().cancel();
                    child.animate()
                            .translationY(counterPx)
                            .setDuration(260L)
                            .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                            .start();
                } else {
                    child.animate().cancel();
                    child.setTranslationY(counterPx);
                }
            } else if (child instanceof ViewGroup) {
                counterTranslateDepthViews((ViewGroup) child, counterPx, animate, depth + 1);
            }
        }
    }

    private static void applyToContainer(ViewGroup container, boolean animate) {
        if (container == null) return;
        try {
            Context ctx = container.getContext();
            float configuredPx = getClockOffsetPx(ctx);
            sConfiguredOffsetPx = configuredPx;
            float offsetPx = shouldApplyOffsetForState(sCurrentUiState) ? configuredPx : 0f;

            if (offsetPx != sLastAppliedOffsetPx) {
                updateTrackedShaders(offsetPx);
            }

            if (offsetPx != 0f) {
                container.setClipChildren(false);
                container.setClipToPadding(false);
                ViewParent parent = container.getParent();
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).setClipChildren(false);
                    ((ViewGroup) parent).setClipToPadding(false);
                }
            }

            if (animate) {
                container.animate().cancel();
                container.animate()
                        .translationY(offsetPx)
                        .setDuration(260L)
                        .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                        .start();
            } else {
                container.animate().cancel();
                container.setTranslationY(offsetPx);
            }

            if (container.getClass().getName().endsWith("ClockPluginContainer")) {
                counterTranslateDepthViews(container, -offsetPx, animate, 0);
                invalidateTree(container);
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtLockscreen] applyToContainer error: " + th);
        }
    }

    private static void applyToAll(final boolean animate) {
        final ArrayList<ViewGroup> containers;
        synchronized (sClockContainers) {
            containers = new ArrayList<ViewGroup>(sClockContainers);
        }
        Runnable r = new Runnable() {
            @Override
            public void run() {
                for (ViewGroup vg : containers) {
                    if (vg != null) {
                        applyToContainer(vg, animate);
                    }
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            sMainHandler.post(r);
        }
    }

    private static boolean isClockOrWidgetContainer(Object obj) {
        if (!(obj instanceof ViewGroup)) return false;
        String name = obj.getClass().getName();
        return name.endsWith("ClockPluginContainer") || name.endsWith("WidgetPluginContainer");
    }

    private static void tryHookGlassEffectPlugin(ClassLoader pluginCl) {
        if (pluginCl == null) return;
        if (!sHookedPluginLoaders.add(pluginCl)) {
            return;
        }
        try {
            Class<?> builderCls = XposedHelpers.findClassIfExists(
                    "com.oplus.keyguard.clock.common.view.livecontent.effect.shader.glass.GlassEffectBuilder",
                    pluginCl);
            if (builderCls != null) {
                XposedBridge.hookAllMethods(builderCls, "configureWallpaperMatrix", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (Boolean.TRUE.equals(param.getResult())
                                && param.args != null && param.args.length >= 3
                                && param.args[2] instanceof Matrix) {
                            float offsetPx = sIsLauncherPkg ? sLauncherOffsetPx : sConfiguredOffsetPx;
                            if (offsetPx != 0f) {
                                ((Matrix) param.args[2]).postTranslate(0f, -offsetPx);
                            }
                        }
                    }
                });
                XposedBridge.log("[OpenKlimtLockscreen] Hooked GlassEffectBuilder.configureWallpaperMatrix");
            }

            Class<?> helperCls = XposedHelpers.findClassIfExists(
                    "com.oplus.keyguard.clock.common.view.livecontent.effect.shader.glass.GlassEffectHelper",
                    pluginCl);
            if (helperCls != null) {
                XC_MethodHook trackHelper = new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (param.thisObject != null) {
                            sGlassHelpers.add(param.thisObject);
                        }
                    }
                };
                XposedBridge.hookAllConstructors(helperCls, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (param.thisObject != null) {
                            sGlassHelpers.add(param.thisObject);
                        }
                    }
                });
                XposedBridge.hookAllMethods(helperCls, "refreshRenderEffect", trackHelper);
                XposedBridge.hookAllMethods(helperCls, "setRenderEffectImpl", trackHelper);
                XposedBridge.hookAllMethods(helperCls, "submitEffectCommand", trackHelper);
                XposedBridge.hookAllMethods(helperCls, "onBackgroundChange", trackHelper);
                XposedBridge.log("[OpenKlimtLockscreen] Hooked GlassEffectHelper for glass blur sync");
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtLockscreen] tryHookGlassEffectPlugin error: " + th);
        }
    }

    private static void trackContainer(ViewGroup vg) {
        boolean added = sClockContainers.add(vg);
        ensureObserver(vg.getContext());
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = vg.getChildAt(i);
            if (child != null && child.getClass().getName().startsWith("com.oplus.keyguard.clock.")) {
                tryHookGlassEffectPlugin(child.getClass().getClassLoader());
            }
        }
        applyToContainer(vg, false);
        if (added) {
            XposedBridge.log("[OpenKlimtLockscreen] Tracked " + vg.getClass().getName()
                    + " (enabled=" + isEnabled(vg.getContext()) + ")");
        }
    }

    private static void hookRuntimeShader(ClassLoader cl, String pkgName) {
        try {
            XposedHelpers.findAndHookMethod(
                    RuntimeShader.class,
                    "setFloatUniform",
                    String.class,
                    float.class,
                    float.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (Boolean.TRUE.equals(sUpdatingShader.get())) {
                                return;
                            }
                            if (!(param.thisObject instanceof RuntimeShader)) {
                                return;
                            }
                            String uniform = (String) param.args[0];
                            if ("u_translation".equals(uniform)) {
                                RuntimeShader shader = (RuntimeShader) param.thisObject;
                                float x = ((Float) param.args[1]).floatValue();
                                float y = ((Float) param.args[2]).floatValue();
                                sTrackedShaders.put(shader, new float[]{x, y});
                                float offsetPx = sLastAppliedOffsetPx;
                                if (offsetPx != 0f) {
                                    param.args[2] = Float.valueOf(y + offsetPx);
                                }
                            }
                        }

                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            if (Boolean.TRUE.equals(sUpdatingShader.get())) {
                                return;
                            }
                            if (!(param.thisObject instanceof RuntimeShader)) {
                                return;
                            }
                            String uniform = (String) param.args[0];
                            if ("u_foregroundLeftTop".equals(uniform)) {
                                RuntimeShader shader = (RuntimeShader) param.thisObject;
                                if (!sTrackedShaders.containsKey(shader)) {
                                    sTrackedShaders.put(shader, new float[]{0f, 0f});
                                    float offsetPx = sLastAppliedOffsetPx;
                                    if (offsetPx != 0f) {
                                        sUpdatingShader.set(Boolean.TRUE);
                                        try {
                                            shader.setFloatUniform("u_translation", 0f, offsetPx);
                                        } catch (Throwable ignored) {
                                        } finally {
                                            sUpdatingShader.set(Boolean.FALSE);
                                        }
                                    }
                                }
                            }
                        }
                    });

            XposedBridge.hookAllMethods(RenderEffect.class, "createRuntimeShaderEffect", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (Boolean.TRUE.equals(sUpdatingShader.get())) {
                        return;
                    }
                    if (param.args != null && param.args.length >= 1 && param.args[0] instanceof RuntimeShader) {
                        RuntimeShader shader = (RuntimeShader) param.args[0];
                        float[] base = sTrackedShaders.get(shader);
                        if (base != null && base.length >= 2) {
                            sUpdatingShader.set(Boolean.TRUE);
                            try {
                                shader.setFloatUniform("u_translation", base[0], base[1] + sLastAppliedOffsetPx);
                            } catch (Throwable ignored) {
                            } finally {
                                sUpdatingShader.set(Boolean.FALSE);
                            }
                        }
                    }
                }

                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (Boolean.TRUE.equals(sUpdatingShader.get())) {
                        return;
                    }
                    Object res = param.getResult();
                    if (res instanceof RenderEffect && param.args != null && param.args.length >= 1
                            && param.args[0] instanceof RuntimeShader && param.method instanceof Method) {
                        RuntimeShader shader = (RuntimeShader) param.args[0];
                        sEffectRecords.put((RenderEffect) res,
                                new ShaderEffectRecord((Method) param.method, param.args.clone(), shader));
                    }
                }
            });

            XposedHelpers.findAndHookMethod(View.class, "setRenderEffect", RenderEffect.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (Boolean.TRUE.equals(sUpdatingShader.get())) {
                        return;
                    }
                    if (!(param.thisObject instanceof View)) {
                        return;
                    }
                    View v = (View) param.thisObject;
                    RenderEffect eff = (RenderEffect) param.args[0];
                    if (eff == null) {
                        sViewEffectRecords.remove(v);
                    } else {
                        ShaderEffectRecord rec = sEffectRecords.get(eff);
                        if (rec != null) {
                            sViewEffectRecords.put(v, rec);
                        }
                    }
                }
            });

            Class<?> asyncAnimCls = XposedHelpers.findClassIfExists("com.oplus.animation.OplusAsyncAnimatorUtils", cl);
            if (asyncAnimCls != null) {
                XposedBridge.hookAllMethods(asyncAnimCls, "setRenderEffect", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (Boolean.TRUE.equals(sUpdatingShader.get())) {
                            return;
                        }
                        if (param.args != null && param.args.length >= 2 && param.args[0] instanceof View) {
                            View v = (View) param.args[0];
                            RenderEffect eff = param.args[1] instanceof RenderEffect ? (RenderEffect) param.args[1] : null;
                            if (eff == null) {
                                sViewEffectRecords.remove(v);
                            } else {
                                ShaderEffectRecord rec = sEffectRecords.get(eff);
                                if (rec != null) {
                                    sViewEffectRecords.put(v, rec);
                                }
                            }
                        }
                    }
                });
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtLockscreen] RuntimeShader hook error in " + pkgName + ": " + th);
        }
    }

    private static void hookClockContainers(ClassLoader cl, String pkgName) {
        Class<?> containerCls = XposedHelpers.findClassIfExists("com.oplus.keyguard.ui.ClockPluginContainer", cl);
        if (containerCls != null) {
            XposedBridge.hookAllConstructors(containerCls, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (param.thisObject instanceof ViewGroup) {
                        trackContainer((ViewGroup) param.thisObject);
                    }
                }
            });
        }
        XposedBridge.hookAllMethods(ViewGroup.class, "addView", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (isClockOrWidgetContainer(param.thisObject)) {
                    trackContainer((ViewGroup) param.thisObject);
                }
            }
        });
        XposedHelpers.findAndHookMethod(View.class, "onAttachedToWindow", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (isClockOrWidgetContainer(param.thisObject)) {
                    trackContainer((ViewGroup) param.thisObject);
                } else if (param.thisObject instanceof View && isDepthForegroundView((View) param.thisObject)) {
                    View depthView = (View) param.thisObject;
                    float offsetPx = shouldApplyOffsetForState(sCurrentUiState) ? getClockOffsetPx(depthView.getContext()) : 0f;
                    depthView.setTranslationY(-offsetPx);
                } else if (param.thisObject != null
                        && param.thisObject.getClass().getName().startsWith("com.oplus.keyguard.clock.")) {
                    tryHookGlassEffectPlugin(param.thisObject.getClass().getClassLoader());
                }
            }
        });
        hookRuntimeShader(cl, pkgName);
        XposedBridge.log("[OpenKlimtLockscreen] Hooked clock/widget containers in " + pkgName);
    }

    private static void cancelLockVhscAnimator() {
        Runnable cancel = new Runnable() {
            @Override
            public void run() {
                if (sLockVhscAnimator != null) {
                    sLockVhscAnimator.cancel();
                    sLockVhscAnimator = null;
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cancel.run();
        } else {
            sMainHandler.post(cancel);
        }
    }

    private static void hookOneShotSurfaceHelper(ClassLoader cl) {
        Class<?> helperCls = XposedHelpers.findClassIfExists(
                "com.oplus.systemui.keyguard.oneshot.OneShotSurfaceHelper", cl);
        if (helperCls == null) {
            return;
        }
        XposedBridge.hookAllMethods(helperCls, "setLauncherVHSC", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                cancelLockVhscAnimator();
                if (param.args == null || param.args.length < 1 || !(param.args[0] instanceof SurfaceControl)) {
                    return;
                }
                final SurfaceControl sc = (SurfaceControl) param.args[0];
                final Object helper = param.thisObject;
                if (helper == null || !sc.isValid()) {
                    return;
                }
                sActiveVhscHelper = helper;
                sActiveVhscSc = sc;
                sBaseVhscTranslationY = 0f;
                sCurrentVhscOffsetY = 0f;
                Context ctx = null;
                try {
                    ctx = (Context) XposedHelpers.getObjectField(helper, "context");
                } catch (Throwable ignored) {
                }
                final float targetPx = getClockOffsetPx(ctx);
                if (targetPx == 0f) {
                    return;
                }
                sendLauncherOffset(ctx, targetPx);
                Runnable startAnim = new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (sLockVhscAnimator != null) {
                                sLockVhscAnimator.cancel();
                            }
                            ValueAnimator anim = ValueAnimator.ofFloat(0f, targetPx);
                            anim.setDuration(450L);
                            anim.setInterpolator(new PathInterpolator(0.22f, 1f, 0.36f, 1f));
                            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                                @Override
                                public void onAnimationUpdate(ValueAnimator animation) {
                                    try {
                                        Object cur = XposedHelpers.getObjectField(helper, "launcherVHSC");
                                        if (cur != sc || !sc.isValid()) {
                                            animation.cancel();
                                            return;
                                        }
                                        float val = ((Float) animation.getAnimatedValue()).floatValue();
                                        sCurrentVhscOffsetY = val;
                                        XposedHelpers.setFloatField(helper, "lastLauncherVHSCTranslationY",
                                                sBaseVhscTranslationY + val);
                                        XposedHelpers.callMethod(helper, "applyLauncherVHSCTransform");
                                    } catch (Throwable ignored) {
                                        animation.cancel();
                                    }
                                }
                            });
                            sLockVhscAnimator = anim;
                            anim.start();
                        } catch (Throwable th) {
                            XposedBridge.log("[OpenKlimtLockscreen] lock VHSC anim error: " + th);
                        }
                    }
                };
                if (Looper.myLooper() == Looper.getMainLooper()) {
                    startAnim.run();
                } else {
                    sMainHandler.post(startAnim);
                }
            }
        });
        XposedBridge.hookAllMethods(helperCls, "clearLauncherVHSC", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                cancelLockVhscAnimator();
                sActiveVhscHelper = null;
                sActiveVhscSc = null;
                sBaseVhscTranslationY = 0f;
                sCurrentVhscOffsetY = 0f;
                try {
                    Context ctx = (Context) XposedHelpers.getObjectField(param.thisObject, "context");
                    sendLauncherOffset(ctx, 0f);
                } catch (Throwable ignored) {
                }
            }
        });
        XposedBridge.log("[OpenKlimtLockscreen] Hooked OneShotSurfaceHelper for lock animation sync");
    }

    private static void animateVhscToZero() {
        final Object helper = sActiveVhscHelper;
        final SurfaceControl sc = sActiveVhscSc;
        if (helper == null || sc == null || !sc.isValid()) {
            return;
        }
        Runnable r = new Runnable() {
            @Override
            public void run() {
                try {
                    if (sLockVhscAnimator != null) {
                        sLockVhscAnimator.cancel();
                        sLockVhscAnimator = null;
                    }
                    Object cur = XposedHelpers.getObjectField(helper, "launcherVHSC");
                    if (cur != sc || !sc.isValid()) {
                        return;
                    }
                    Context ctx = null;
                    try {
                        ctx = (Context) XposedHelpers.getObjectField(helper, "context");
                    } catch (Throwable ignored) {
                    }
                    sendLauncherOffset(ctx, 0f);
                    float startVal = sCurrentVhscOffsetY;
                    if (Math.abs(startVal) < 0.5f) {
                        sCurrentVhscOffsetY = 0f;
                        XposedHelpers.setFloatField(helper, "lastLauncherVHSCTranslationY", sBaseVhscTranslationY);
                        XposedHelpers.callMethod(helper, "applyLauncherVHSCTransform");
                        return;
                    }
                    ValueAnimator anim = ValueAnimator.ofFloat(startVal, 0f);
                    anim.setDuration(280L);
                    anim.setInterpolator(new PathInterpolator(0.22f, 1f, 0.36f, 1f));
                    anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            try {
                                Object active = XposedHelpers.getObjectField(helper, "launcherVHSC");
                                if (active != sc || !sc.isValid()) {
                                    animation.cancel();
                                    return;
                                }
                                float val = ((Float) animation.getAnimatedValue()).floatValue();
                                sCurrentVhscOffsetY = val;
                                XposedHelpers.setFloatField(helper, "lastLauncherVHSCTranslationY",
                                        sBaseVhscTranslationY + val);
                                XposedHelpers.callMethod(helper, "applyLauncherVHSCTransform");
                            } catch (Throwable ignored) {
                                animation.cancel();
                            }
                        }
                    });
                    sLockVhscAnimator = anim;
                    anim.start();
                } catch (Throwable th) {
                    XposedBridge.log("[OpenKlimtLockscreen] unlock VHSC anim error: " + th);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            sMainHandler.post(r);
        }
    }

    private static void hookOneShotAnimController(ClassLoader cl) {
        Class<?> animCls = XposedHelpers.findClassIfExists(
                "com.oplus.systemui.keyguard.oneshot.OneShotAnimController", cl);
        if (animCls == null) {
            return;
        }
        XposedBridge.hookAllMethods(animCls, "setOneShotState", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.args != null && param.args.length >= 1 && param.args[0] instanceof Enum) {
                    String name = ((Enum<?>) param.args[0]).name();
                    if ("UNLOCK_ANIM_LAUNCHER".equals(name)) {
                        animateVhscToZero();
                    }
                }
            }
        });
        XposedBridge.hookAllMethods(animCls, "scaleLauncherVHSC", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (param.args != null && param.args.length >= 4 && param.args[3] instanceof Float) {
                    float origY = ((Float) param.args[3]).floatValue();
                    sBaseVhscTranslationY = origY;
                    param.args[3] = Float.valueOf(origY + sCurrentVhscOffsetY);
                }
            }
        });
        XposedBridge.log("[OpenKlimtLockscreen] Hooked OneShotAnimController for unsettled & fullscreen AOD sync");
    }

    private static void sendLauncherOffset(Context ctx, float offsetPx) {
        if (ctx == null) return;
        try {
            Intent intent = new Intent(ACTION_LAUNCHER_CLOCK_OFFSET);
            intent.setPackage("com.android.launcher");
            intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            intent.putExtra("offsetPx", offsetPx);
            ctx.sendBroadcast(intent);
        } catch (Throwable ignored) {
        }
    }

    private static void ensureLauncherReceiver(Context ctx) {
        if (sLauncherReceiverRegistered || ctx == null) return;
        synchronized (LockscreenClockHook.class) {
            if (sLauncherReceiverRegistered) return;
            try {
                Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                IntentFilter filter = new IntentFilter(ACTION_LAUNCHER_CLOCK_OFFSET);
                appCtx.registerReceiver(new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context context, Intent intent) {
                        if (intent == null) return;
                        float next = intent.getFloatExtra("offsetPx", 0f);
                        if (Math.abs(next - sLauncherOffsetPx) > 0.1f) {
                            sLauncherOffsetPx = next;
                            updateTrackedShaders(next);
                        }
                    }
                }, filter, Context.RECEIVER_EXPORTED);
                sLauncherReceiverRegistered = true;
                XposedBridge.log("[OpenKlimtLockscreen] Registered launcher blur offset receiver");
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLockscreen] Launcher receiver error: " + th);
            }
        }
    }

    private static void hookLauncherClockBlur() {
        sIsLauncherPkg = true;
        XposedHelpers.findAndHookMethod(View.class, "onAttachedToWindow", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.thisObject instanceof View) {
                    View v = (View) param.thisObject;
                    if (v.getClass().getName().startsWith("com.oplus.keyguard.clock.")) {
                        ensureLauncherReceiver(v.getContext());
                        tryHookGlassEffectPlugin(v.getClass().getClassLoader());
                    }
                }
            }
        });
        XposedBridge.log("[OpenKlimtLockscreen] Hooked GlassEffect sync in com.android.launcher");
    }

    private static void hookKeyguardStyleClockController(ClassLoader cl) {
        Class<?> ctrlCls = XposedHelpers.findClassIfExists(
                "com.oplus.systemui.keyguard.clockstyle.KeyguardStyleClockControllerImpl", cl);
        if (ctrlCls == null) {
            return;
        }
        XposedBridge.hookAllMethods(ctrlCls, "deliverPluginClockState", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (param.args != null && param.args.length >= 1 && param.args[0] instanceof Integer) {
                    int newState = ((Integer) param.args[0]).intValue();
                    boolean anim = param.args.length >= 4 && param.args[3] instanceof Boolean
                            && ((Boolean) param.args[3]).booleanValue();
                    int oldState = sCurrentUiState;
                    sCurrentUiState = newState;
                    boolean wasApplied = shouldApplyOffsetForState(oldState);
                    boolean nowApplied = shouldApplyOffsetForState(newState);
                    if (wasApplied != nowApplied || newState == 1) {
                        applyToAll(anim || wasApplied != nowApplied);
                    }
                }
            }
        });

        XC_MethodHook notifPosHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (!(param.getResult() instanceof Integer)) {
                    return;
                }
                Context ctx = null;
                try {
                    ctx = (Context) XposedHelpers.getObjectField(param.thisObject, "context");
                } catch (Throwable ignored) {
                }
                float offsetPx = getClockOffsetPx(ctx);
                if (offsetPx != 0f) {
                    int orig = ((Integer) param.getResult()).intValue();
                    int shifted = orig + Math.round(offsetPx);
                    if (shifted < 0) shifted = 0;
                    param.setResult(Integer.valueOf(shifted));
                }
            }
        };
        XposedBridge.hookAllMethods(ctrlCls, "getStyleClockBottomPositionForNotification", notifPosHook);
        XposedBridge.hookAllMethods(ctrlCls, "getSmallClockBottomPositionForNotification", notifPosHook);
        XposedBridge.hookAllMethods(ctrlCls, "setKeyguardStyleForegroundTranslationY", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (param.args != null && param.args.length >= 1 && param.args[0] instanceof Float) {
                    float f = ((Float) param.args[0]).floatValue();
                    param.args[0] = Float.valueOf(f - sLastAppliedOffsetPx);
                }
            }
        });
        XposedBridge.hookAllMethods(ctrlCls, "access$addDeepSceneryImageView", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                applyToAll(false);
            }
        });
        XposedBridge.log("[OpenKlimtLockscreen] Hooked KeyguardStyleClockControllerImpl for state, depth & notification sync");
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null) return;
        String pkg = lpparam.packageName;
        if ("com.android.launcher".equals(pkg)) {
            try {
                hookLauncherClockBlur();
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLockscreen] hookLauncherClockBlur error: " + th);
            }
            return;
        }
        if (!"com.oplus.wallpapers".equals(pkg) && !"com.android.systemui".equals(pkg)) {
            return;
        }

        try {
            hookClockContainers(lpparam.classLoader, pkg);
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtLockscreen] hookClockContainers error in " + pkg + ": " + th);
        }

        if ("com.android.systemui".equals(pkg)) {
            try {
                hookKeyguardStyleClockController(lpparam.classLoader);
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLockscreen] hookKeyguardStyleClockController error: " + th);
            }
            try {
                hookOneShotSurfaceHelper(lpparam.classLoader);
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLockscreen] hookOneShotSurfaceHelper error: " + th);
            }
            try {
                hookOneShotAnimController(lpparam.classLoader);
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtLockscreen] hookOneShotAnimController error: " + th);
            }
        }
    }
}
