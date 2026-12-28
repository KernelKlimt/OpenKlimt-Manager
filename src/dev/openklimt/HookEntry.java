package dev.openklimt;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.camera2.CaptureRequest;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Range;
import android.util.SparseBooleanArray;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;
import com.kmiit.actionbutton.ActionButtonHook;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import dev.openklimt.audio.AudioEffectsHook;
import dev.openklimt.haptics.SystemHapticsHook;
import dev.openklimt.launcher.BetterGlobalSearchHook;
import dev.openklimt.launcher.LauncherParallelAnimHook;
import dev.openklimt.launcher.SettingsSearchHighlightHook;
import dev.openklimt.launcher.SystemUiQuickBridgeHook;
import dev.openklimt.searchbar.SearchBarHook;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class HookEntry implements IXposedHookZygoteInit, IXposedHookLoadPackage {
    private static final String MODULE_PKG = "dev.openklimt";
    private static final String TAG = "[OpenKlimt] ";
    private static final String TOAST_PRO_UW_RESTRICTED = "Ultrawide is unavailable for 4k/30 in PRO mode";
    private static final String TOAST_VIDEO_UW_RESTRICTED = "Currently in development, use 1080/60 or 4k/60";
    private static long sLastCustomToastTime = 0;
    private static String sLastCustomToastText = "";
    private static XSharedPreferences sPrefs = null;
    private static boolean sReceiverRegistered = false;
    private static Context sAppContext = null;
    private static WeakReference<Object> sLastZoomManager = null;
    private static WeakReference<Activity> sCameraActivity = null;
    private static View sZoomFadeOverlay = null;
    private static float sLastZoomValue = -1.0f;
    private static long sLastZoomFadeTime = 0;
    private static Handler sMainHandler = null;
    private static ValueAnimator sZoomAnimator = null;
    private static volatile boolean sIsAnimatingZoom = false;
    private static volatile boolean sIsFinalizingZoom = false;
    private static volatile float sAnimTargetZoom = -1.0f;
    private static volatile float sZoomAnimOrigin = -1.0f;
    private static volatile boolean sWasRestrictedVideoMode = false;
    private static volatile boolean sPendingVideo1xReset = false;
    private static WeakReference<Object> sLastWObj = null;
    private static WeakReference<Object> sZoom2FeatureModelRef = null;
    private static WeakReference<Object> sZoomPanelFeatureModelRef = null;
    private static volatile boolean sZoomPanelDialDragging = false;
    private static volatile long sLastLensSwitchTime = 0;
    private static volatile int sLastRequestedLensGroup = -1;
    private static volatile boolean sIsVideoRecording = false;
    private static volatile int sRecordingLensGroup = -1;
    private static ValueAnimator sMviZoomAnimator = null;
    private static String sSavedWatermarkBg = null;

    public void initZygote(IXposedHookZygoteInit.StartupParam startupParam) throws Throwable {
        try {
            new ActionButtonHook().initZygote(startupParam);
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt] HookEntry initZygote error: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getLensGroupForZoom(float f) {
        if (f < 1.0f) {
            return 0;
        }
        if (f >= 4.99f) {
            return 2;
        }
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getLensGroupForCapabilities(Object obj) {
        if (obj == null) {
            return -1;
        }
        try {
            int iIntValue = ((Integer) XposedHelpers.callMethod(obj, "q", new Object[0])).intValue();
            if (iIntValue == 21 || iIntValue == 63) {
                return 0;
            }
            if (iIntValue == 20 || iIntValue == 23 || iIntValue == 68) {
                return 2;
            }
            return 1;
        } catch (Throwable th) {
            return -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void cancelMviZoomAnimator() {
        try {
            if (sMviZoomAnimator != null) {
                sMviZoomAnimator.cancel();
                sMviZoomAnimator = null;
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void startMviSmoothZoom(Object obj, Object obj2, float f, float f2, int i) {
        Handler mainHandler = getMainHandler();
        if (mainHandler == null || obj2 == null) {
            try {
                XposedHelpers.callMethod(obj2, "b", new Object[]{Float.valueOf(f2), Integer.valueOf(i)});
            } catch (Throwable th) {
            }
        } else {
            mainHandler.post(new AnonymousClass1(f, f2, obj2, i, mainHandler));
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.HookEntry$1, reason: invalid class name */
    static class AnonymousClass1 implements Runnable {
        final /* synthetic */ Object val$dataLayer;
        final /* synthetic */ float val$fromZoom;
        final /* synthetic */ Handler val$mainHandler;
        final /* synthetic */ int val$mode;
        final /* synthetic */ float val$toZoom;

        AnonymousClass1(float f, float f2, Object obj, int i, Handler handler) {
            this.val$fromZoom = f;
            this.val$toZoom = f2;
            this.val$dataLayer = obj;
            this.val$mode = i;
            this.val$mainHandler = handler;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                HookEntry.cancelMviZoomAnimator();
                final boolean[] zArr = {false};
                final float f = this.val$fromZoom > 0.1f ? this.val$fromZoom : 1.0f;
                final float f2 = this.val$toZoom > 0.1f ? this.val$toZoom : 1.0f;
                try {
                    XposedHelpers.setBooleanField(this.val$dataLayer, "h", true);
                    Object obj = this.val$dataLayer;
                    Object[] objArr = new Object[2];
                    objArr[0] = Boolean.valueOf(f2 > f);
                    objArr[1] = Boolean.valueOf(f2 < f);
                    XposedHelpers.callMethod(obj, "i", objArr);
                } catch (Throwable th) {
                }
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                valueAnimatorOfFloat.setDuration(HookEntry.getSmoothZoomDurationMs());
                valueAnimatorOfFloat.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.HookEntry.1.1
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        Object obj2;
                        if (!zArr[0]) {
                            float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                            float fPow = fFloatValue >= 0.995f ? f2 : (float) (Math.pow(f2 / f, fFloatValue) * ((double) f));
                            try {
                                XposedHelpers.setBooleanField(AnonymousClass1.this.val$dataLayer, "h", true);
                                XposedHelpers.callMethod(AnonymousClass1.this.val$dataLayer, "j", new Object[]{Float.valueOf(fPow), Boolean.FALSE});
                                XposedHelpers.callMethod(AnonymousClass1.this.val$dataLayer, "a", new Object[]{Float.valueOf(fPow), Float.valueOf(f2)});
                            } catch (Throwable th2) {
                            }
                            try {
                                if (HookEntry.sZoomPanelFeatureModelRef != null) {
                                    obj2 = HookEntry.sZoomPanelFeatureModelRef.get();
                                } else {
                                    obj2 = null;
                                }
                                if (obj2 != null) {
                                    XposedHelpers.callMethod(obj2, "l", new Object[]{Float.valueOf(fPow)});
                                }
                            } catch (Throwable th3) {
                            }
                        }
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.HookEntry.1.2
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animator) {
                        zArr[0] = true;
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        if (HookEntry.sMviZoomAnimator == animator) {
                            ValueAnimator unused = HookEntry.sMviZoomAnimator = null;
                        }
                        if (!zArr[0]) {
                            try {
                                XposedHelpers.setBooleanField(AnonymousClass1.this.val$dataLayer, "h", true);
                                XposedHelpers.callMethod(AnonymousClass1.this.val$dataLayer, "a", new Object[]{Float.valueOf(f2), Float.valueOf(f2)});
                                XposedHelpers.callMethod(AnonymousClass1.this.val$dataLayer, "b", new Object[]{Float.valueOf(f2), Integer.valueOf(AnonymousClass1.this.val$mode)});
                            } catch (Throwable th2) {
                            }
                            try {
                                Object obj2 = HookEntry.sZoomPanelFeatureModelRef != null ? HookEntry.sZoomPanelFeatureModelRef.get() : null;
                                if (obj2 != null) {
                                    XposedHelpers.callMethod(obj2, "l", new Object[]{Float.valueOf(f2)});
                                }
                            } catch (Throwable th3) {
                            }
                            AnonymousClass1.this.val$mainHandler.postDelayed(new Runnable() { // from class: dev.openklimt.HookEntry.1.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (HookEntry.sMviZoomAnimator == null) {
                                        try {
                                            XposedHelpers.setBooleanField(AnonymousClass1.this.val$dataLayer, "h", false);
                                            XposedHelpers.callMethod(AnonymousClass1.this.val$dataLayer, "j", new Object[]{Float.valueOf(f2), Boolean.TRUE});
                                        } catch (Throwable th4) {
                                        }
                                    }
                                }
                            }, 65L);
                        }
                    }
                });
                ValueAnimator unused = HookEntry.sMviZoomAnimator = valueAnimatorOfFloat;
                valueAnimatorOfFloat.start();
            } catch (Throwable th2) {
                try {
                    XposedHelpers.callMethod(this.val$dataLayer, "b", new Object[]{Float.valueOf(this.val$toZoom), Integer.valueOf(this.val$mode)});
                } catch (Throwable th3) {
                }
            }
        }
    }

    public static boolean handleSmoothZoom(final Object obj, final float f, final int i) {
        if (sIsAnimatingZoom || sIsFinalizingZoom) {
            sLastZoomValue = f;
            return false;
        }
        if (!isSmoothPreviewZoomEnabled()) {
            sLastZoomValue = f;
            return false;
        }
        if (i == 1 || i == 2 || i == 3) {
            if (sZoomAnimator != null && sZoomAnimator.isRunning()) {
                sZoomAnimator.cancel();
            }
            sLastZoomValue = f;
            return false;
        }
        float floatField = -1.0f;
        try {
            floatField = XposedHelpers.getFloatField(obj, "l");
        } catch (Throwable th) {
        }
        final float f2 = floatField > 0.0f ? floatField : sLastZoomValue;
        if (f2 <= 0.0f || f <= 0.0f || Math.abs(f - f2) < 0.01f) {
            sLastZoomValue = f;
            return false;
        }
        if (sZoomAnimator != null && sZoomAnimator.isRunning() && Math.abs(f - sAnimTargetZoom) < 0.01f) {
            return true;
        }
        try {
            Object moduleFromZoomMgr = getModuleFromZoomMgr(obj);
            if (moduleFromZoomMgr != null) {
                int iIntValue = ((Integer) XposedHelpers.callMethod(moduleFromZoomMgr, "getActualCameraId", new Object[0])).intValue();
                Object objCallStaticMethod = XposedHelpers.callStaticMethod(XposedHelpers.findClass("x6.e", obj.getClass().getClassLoader()), "V", new Object[0]);
                int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "w", new Object[0])).intValue();
                int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                int iIntValue4 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                if (iIntValue != iIntValue2 && ((iIntValue == iIntValue4 && f < 4.99f) || (iIntValue == iIntValue3 && (f < 1.0f || f >= 4.99f)))) {
                    if (sZoomAnimator != null && sZoomAnimator.isRunning()) {
                        sZoomAnimator.cancel();
                    }
                    sLastZoomValue = f;
                    return false;
                }
            }
        } catch (Throwable th2) {
        }
        float fAbs = Math.abs(f - f2) / Math.max(0.6f, Math.min(f2, f));
        boolean z = (f2 < 1.0f && f >= 1.0f) || (f2 >= 1.0f && f < 1.0f) || ((f2 < 4.99f && f >= 4.99f) || (f2 >= 4.99f && f < 4.99f));
        if (fAbs < 0.12f && !z) {
            if (sZoomAnimator != null && sZoomAnimator.isRunning()) {
                sZoomAnimator.cancel();
            }
            sLastZoomValue = f;
            return false;
        }
        Handler mainHandler = getMainHandler();
        if (mainHandler == null) {
            sLastZoomValue = f;
            return false;
        }
        if (sZoomAnimator == null || !sZoomAnimator.isRunning()) {
            sZoomAnimOrigin = f2;
        }
        sAnimTargetZoom = f;
        mainHandler.post(new Runnable() { // from class: dev.openklimt.HookEntry.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (HookEntry.sZoomAnimator != null) {
                        HookEntry.sZoomAnimator.cancel();
                    }
                    float f3Tmp = f2;
                    try {
                        float floatField2 = XposedHelpers.getFloatField(obj, "l");
                        if (floatField2 > 0.0f) {
                            f3Tmp = floatField2;
                        }
                    } catch (Throwable th3) {
                    }
                    final float f3 = f3Tmp;
                    final float f4 = HookEntry.sZoomAnimOrigin > 0.0f ? HookEntry.sZoomAnimOrigin : f3;
                    final boolean[] zArr = {false};
                    ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                    valueAnimatorOfFloat.setDuration(HookEntry.getSmoothZoomDurationMs());
                    valueAnimatorOfFloat.setInterpolator(new PathInterpolator(0.22f, 0.0f, 0.2f, 1.0f));
                    valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.HookEntry.2.1
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                            Object objCallMethod;
                            if (!zArr[0]) {
                                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                if (fFloatValue < 0.995f) {
                                    float fPow = (float) (Math.pow(f / f3, fFloatValue) * ((double) f3));
                                    float unused = HookEntry.sLastZoomValue = fPow;
                                    boolean unused2 = HookEntry.sIsAnimatingZoom = true;
                                    try {
                                        XposedHelpers.setFloatField(obj, "l", fPow);
                                        XposedHelpers.callMethod(obj, "h0", new Object[0]);
                                        Object moduleFromZoomMgr2 = HookEntry.getModuleFromZoomMgr(obj);
                                        if (moduleFromZoomMgr2 != null && (objCallMethod = XposedHelpers.callMethod(moduleFromZoomMgr2, "getUserEventMgr", new Object[0])) != null) {
                                            XposedHelpers.callMethod(objCallMethod, "updatePreferenceInWorkThread", new Object[]{new int[]{24}});
                                        }
                                    } catch (Throwable th4) {
                                    } finally {
                                        boolean unused3 = HookEntry.sIsAnimatingZoom = false;
                                    }
                                }
                            }
                        }
                    });
                    valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.HookEntry.2.2
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationCancel(Animator animator) {
                            zArr[0] = true;
                        }

                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            if (!zArr[0]) {
                                float unused = HookEntry.sLastZoomValue = f;
                                boolean unused2 = HookEntry.sIsFinalizingZoom = true;
                                try {
                                    XposedHelpers.setFloatField(obj, "l", f4);
                                    XposedHelpers.callMethod(obj, "E0", new Object[]{Float.valueOf(f), Integer.valueOf(i)});
                                } catch (Throwable th4) {
                                } finally {
                                    boolean unused3 = HookEntry.sIsFinalizingZoom = false;
                                }
                            }
                            if (HookEntry.sZoomAnimator == animator) {
                                ValueAnimator unused4 = HookEntry.sZoomAnimator = null;
                                float unused5 = HookEntry.sAnimTargetZoom = -1.0f;
                                float unused6 = HookEntry.sZoomAnimOrigin = -1.0f;
                            }
                        }
                    });
                    ValueAnimator unused = HookEntry.sZoomAnimator = valueAnimatorOfFloat;
                    valueAnimatorOfFloat.start();
                } catch (Throwable th4) {
                }
            }
        });
        return true;
    }

    private static synchronized XSharedPreferences getPrefs() {
        try {
            if (sPrefs == null) {
                sPrefs = new XSharedPreferences(MODULE_PKG, SettingsActivity.PREF_NAME);
                sPrefs.makeWorldReadable();
            } else {
                sPrefs.reload();
            }
        } catch (Throwable th) {
        }
        return sPrefs;
    }

    public static boolean isFullShotSteadyEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_UNLOCK_FULL_SHOTSTEADY, false);
            }
            return true;
        } catch (Throwable th) {
            return true;
        }
    }

    public static boolean isWatermarkAlwaysOnEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_ENABLE_WATERMARK, false);
            }
            return true;
        } catch (Throwable th) {
            return true;
        }
    }

    public static String getWatermarkModelSeries() {
        String string;
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null && prefs.getBoolean(SettingsActivity.KEY_ENABLE_CUSTOM_WATERMARK_MODEL, false)) {
                if (prefs.getInt(SettingsActivity.KEY_WATERMARK_MODEL_MODE, 0) != 0 && (string = prefs.getString(SettingsActivity.KEY_WATERMARK_CUSTOM_TEXT, "15T Pro")) != null && !string.trim().isEmpty()) {
                    return string.trim();
                }
                return "15T Pro";
            }
        } catch (Throwable th) {
        }
        return null;
    }

    public static boolean isCustomPhotoZoomEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_ENABLE_CUSTOM_PHOTO_ZOOM, false);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static float getCustomMaxPhotoZoom() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                int i = prefs.getInt(SettingsActivity.KEY_MAX_PHOTO_ZOOM, 100);
                if (i < 10) {
                    i = 10;
                }
                if (i <= 200) {
                    return i;
                }
                return 200.0f;
            }
        } catch (Throwable th) {
        }
        return 100.0f;
    }

    public static boolean isCustomVideoZoomEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_ENABLE_CUSTOM_VIDEO_ZOOM, false);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static float getCustomMaxVideoZoom() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                int i = prefs.getInt(SettingsActivity.KEY_MAX_VIDEO_ZOOM, 15);
                if (i < 15) {
                    i = 15;
                }
                if (i <= 125) {
                    return i;
                }
                return 125.0f;
            }
        } catch (Throwable th) {
        }
        return 15.0f;
    }

    public static boolean isSmoothPreviewZoomEnabled() {
        XSharedPreferences prefs;
        try {
            if ((sAppContext == null || getCurrentCameraMode(sAppContext.getClassLoader()) != 175) && (prefs = getPrefs()) != null) {
                return prefs.getBoolean(SettingsActivity.KEY_SMOOTH_PREVIEW_ZOOM, false);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static long getSmoothZoomDurationMs() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return 400L;
            }
            int i = prefs.getInt(SettingsActivity.KEY_SMOOTH_ZOOM_SPEED_MS, 400);
            int i2 = i >= 150 ? i : 150;
            return i2 <= 700 ? i2 : 700;
        } catch (Throwable th) {
            return 400L;
        }
    }

    public static boolean isAdd10xButtonEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_ADD_10X_ZOOM_BUTTON, false);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static boolean is10xSharpnessBoostEnabled() {
        try {
            if (getPrefs() != null) {
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static View findLargestPreviewSurface(View view) {
        int width;
        View view2 = null;
        if (view == null) {
            return null;
        }
        if ((view instanceof SurfaceView) || (view instanceof TextureView)) {
            int width2 = view.getWidth() * view.getHeight();
            if (view.getWidth() >= 200 && view.getHeight() >= 200 && width2 > 0) {
                return view;
            }
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup viewGroup = (ViewGroup) view;
        int childCount = viewGroup.getChildCount();
        int i = 0;
        int i2 = 0;
        while (i < childCount) {
            View viewFindLargestPreviewSurface = findLargestPreviewSurface(viewGroup.getChildAt(i));
            if (viewFindLargestPreviewSurface == null || (width = viewFindLargestPreviewSurface.getWidth() * viewFindLargestPreviewSurface.getHeight()) <= i2) {
                width = i2;
                viewFindLargestPreviewSurface = view2;
            }
            i++;
            i2 = width;
            view2 = viewFindLargestPreviewSurface;
        }
        return view2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Handler getMainHandler() {
        Looper mainLooper;
        if (sMainHandler == null && (mainLooper = Looper.getMainLooper()) != null) {
            sMainHandler = new Handler(mainLooper);
        }
        return sMainHandler;
    }

    public static void triggerPreviewZoomFade() {
        if (isSmoothPreviewZoomEnabled()) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (jUptimeMillis - sLastZoomFadeTime >= 180) {
                sLastZoomFadeTime = jUptimeMillis;
                Handler mainHandler = getMainHandler();
                if (mainHandler != null) {
                    mainHandler.post(new Runnable() { // from class: dev.openklimt.HookEntry.3
                        @Override // java.lang.Runnable
                        public void run() {
                            Activity activity;
                            try {
                                if (HookEntry.sCameraActivity != null) {
                                    activity = (Activity) HookEntry.sCameraActivity.get();
                                } else {
                                    activity = null;
                                }
                                final View viewEnsureZoomFadeOverlay = HookEntry.ensureZoomFadeOverlay(activity);
                                if (viewEnsureZoomFadeOverlay != null) {
                                    viewEnsureZoomFadeOverlay.setVisibility(0);
                                    viewEnsureZoomFadeOverlay.animate().cancel();
                                    viewEnsureZoomFadeOverlay.animate().alpha(0.55f).setDuration(90L).setInterpolator(new AccelerateInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.HookEntry.3.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            viewEnsureZoomFadeOverlay.animate().alpha(0.0f).setStartDelay(40L).setDuration(180L).setInterpolator(new DecelerateInterpolator()).start();
                                        }
                                    }).start();
                                }
                            } catch (Throwable th) {
                            }
                        }
                    });
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static View ensureZoomFadeOverlay(Activity activity) {
        ViewGroup.LayoutParams layoutParams;
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) {
            return null;
        }
        View viewFindLargestPreviewSurface = findLargestPreviewSurface(activity.getWindow().getDecorView());
        if (viewFindLargestPreviewSurface == null) {
            return null;
        }
        ViewParent parent = viewFindLargestPreviewSurface.getParent();
        if ((parent instanceof FrameLayout) || (parent instanceof RelativeLayout)) {
            ViewGroup viewGroup = (ViewGroup) parent;
            if (sZoomFadeOverlay == null || sZoomFadeOverlay.getParent() != viewGroup) {
                if (sZoomFadeOverlay != null && (sZoomFadeOverlay.getParent() instanceof ViewGroup)) {
                    ((ViewGroup) sZoomFadeOverlay.getParent()).removeView(sZoomFadeOverlay);
                }
                View view = new View(activity);
                view.setBackgroundColor(-16777216);
                view.setAlpha(0.0f);
                view.setClickable(false);
                view.setFocusable(false);
                int iIndexOfChild = viewGroup.indexOfChild(viewFindLargestPreviewSurface);
                if (parent instanceof FrameLayout) {
                    layoutParams = new FrameLayout.LayoutParams(-1, -1);
                } else {
                    layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                }
                viewGroup.addView(view, iIndexOfChild + 1, layoutParams);
                sZoomFadeOverlay = view;
            }
            return sZoomFadeOverlay;
        }
        View viewFindViewById = activity.findViewById(android.R.id.content);
        if (!(viewFindViewById instanceof FrameLayout)) {
            return null;
        }
        FrameLayout frameLayout = (FrameLayout) viewFindViewById;
        if (sZoomFadeOverlay == null || sZoomFadeOverlay.getParent() != frameLayout) {
            if (sZoomFadeOverlay != null && (sZoomFadeOverlay.getParent() instanceof ViewGroup)) {
                ((ViewGroup) sZoomFadeOverlay.getParent()).removeView(sZoomFadeOverlay);
            }
            View view2 = new View(activity);
            view2.setBackgroundColor(-16777216);
            view2.setAlpha(0.0f);
            view2.setClickable(false);
            view2.setFocusable(false);
            frameLayout.addView(view2, 0, new FrameLayout.LayoutParams(viewFindLargestPreviewSurface.getWidth(), viewFindLargestPreviewSurface.getHeight()));
            sZoomFadeOverlay = view2;
        }
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        viewFindLargestPreviewSurface.getLocationInWindow(iArr);
        frameLayout.getLocationInWindow(iArr2);
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) sZoomFadeOverlay.getLayoutParams();
        layoutParams2.width = viewFindLargestPreviewSurface.getWidth();
        layoutParams2.height = viewFindLargestPreviewSurface.getHeight();
        layoutParams2.leftMargin = iArr[0] - iArr2[0];
        layoutParams2.topMargin = iArr[1] - iArr2[1];
        sZoomFadeOverlay.setLayoutParams(layoutParams2);
        return sZoomFadeOverlay;
    }

    public static synchronized void registerRestartReceiver(Context context) {
        if (!sReceiverRegistered && context != null) {
            try {
                if (context.getApplicationContext() != null) {
                    context = context.getApplicationContext();
                }
                IntentFilter intentFilter = new IntentFilter(SettingsActivity.ACTION_RESTART_CAMERA);
                BroadcastReceiver broadcastReceiver = new BroadcastReceiver() { // from class: dev.openklimt.HookEntry.4
                    @Override // android.content.BroadcastReceiver
                    public void onReceive(Context context2, Intent intent) {
                        XposedBridge.log("[KlimtCameraFix] Received ACTION_RESTART_CAMERA broadcast! Terminating camera process...");
                        Process.killProcess(Process.myPid());
                        System.exit(0);
                    }
                };
                if (Build.VERSION.SDK_INT >= 33) {
                    XposedHelpers.callMethod(context, "registerReceiver", new Object[]{broadcastReceiver, intentFilter, 2});
                } else {
                    context.registerReceiver(broadcastReceiver, intentFilter);
                }
                sReceiverRegistered = true;
                XposedBridge.log("[KlimtCameraFix] Registered ACTION_RESTART_CAMERA receiver in com.android.camera");
            } catch (Throwable th) {
                XposedBridge.log("[KlimtCameraFix] Failed to register restart receiver: " + th);
            }
        }
    }

    public static void autoResetPreferences(Context context) {
        boolean z;
        if (context == null) {
            try {
                context = (Context) XposedHelpers.callStaticMethod(Class.forName("android.app.ActivityThread"), "currentApplication", new Object[0]);
            } catch (Throwable th) {
            }
        }
        if (context != null) {
            try {
                XposedBridge.log("[KlimtCameraFix] Auto Stuck Detect: resetting corrupted camera preferences...");
                for (String str : new String[]{"camera_settings_global", "camera_settings_simple_mode_local_0", "camera_settings_simple_mode_local_1", "camera_settings_simple_mode_local_100", "camera_settings_simple_mode_local_101", "camera_settings_live", "camera_settings_workspace"}) {
                    SharedPreferences sharedPreferences = context.getSharedPreferences(str, 0);
                    if (sharedPreferences != null) {
                        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
                        if (sharedPreferences.contains("open_camera_fail_key")) {
                            editorEdit.putLong("open_camera_fail_key", 0L);
                            z = true;
                        } else {
                            z = false;
                        }
                        if (z) {
                            editorEdit.commit();
                            XposedBridge.log("[KlimtCameraFix] Auto Stuck Detect: Reset preferences in " + str);
                        }
                    }
                }
                ensureWatermarkEnabled(context);
            } catch (Throwable th2) {
                XposedBridge.log("[KlimtCameraFix] Failed autoResetPreferences: " + th2);
            }
        }
    }

    public static String getSavedWatermarkFrameBackground() {
        if (sSavedWatermarkBg != null && !sSavedWatermarkBg.isEmpty()) {
            return sSavedWatermarkBg;
        }
        try {
            if (sAppContext != null) {
                sSavedWatermarkBg = sAppContext.getSharedPreferences("watermark_setting", 0).getString("watermark_frame_background", null);
            }
        } catch (Throwable th) {
        }
        if (sSavedWatermarkBg == null) {
            try {
                XSharedPreferences prefs = getPrefs();
                if (prefs != null) {
                    sSavedWatermarkBg = prefs.getString("watermark_frame_background", (String) null);
                }
            } catch (Throwable th2) {
            }
        }
        if (sSavedWatermarkBg == null) {
            try {
                File file = new File("/data/user/0/com.android.camera/shared_prefs/watermark_setting.xml");
                if (file.exists() && file.canRead()) {
                    BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        }
                        if (line.contains("watermark_frame_background")) {
                            int iIndexOf = line.indexOf(62);
                            int iLastIndexOf = line.lastIndexOf(60);
                            if (iIndexOf != -1 && iLastIndexOf > iIndexOf) {
                                sSavedWatermarkBg = line.substring(iIndexOf + 1, iLastIndexOf).trim();
                                break;
                            }
                        }
                    }
                    bufferedReader.close();
                }
            } catch (Throwable th3) {
            }
        }
        return sSavedWatermarkBg;
    }

    public static void saveWatermarkFrameBackground(String str) {
        if (str != null && !str.trim().isEmpty()) {
            sSavedWatermarkBg = str.trim();
            try {
                if (sAppContext != null) {
                    sAppContext.getSharedPreferences("watermark_setting", 0).edit().putString("watermark_frame_background", sSavedWatermarkBg).commit();
                }
            } catch (Throwable th) {
            }
            try {
                if (sAppContext != null) {
                    updateUserConfigBackground(new File(sAppContext.getFilesDir(), "watermarks"), sSavedWatermarkBg);
                }
            } catch (Throwable th2) {
            }
            try {
                updateUserConfigBackground(new File("/data/vendor/camera/watermarks"), sSavedWatermarkBg);
            } catch (Throwable th3) {
            }
        }
    }

    private static void updateUserConfigBackground(File file, String str) {
        File[] fileArrListFiles;
        if (file != null && file.exists() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.isDirectory()) {
                    updateUserConfigBackground(file2, str);
                } else if ("userConfig.json".equals(file2.getName())) {
                    try {
                        FileInputStream fileInputStream = new FileInputStream(file2);
                        byte[] bArr = new byte[(int) file2.length()];
                        int i = fileInputStream.read(bArr);
                        fileInputStream.close();
                        if (i > 0) {
                            JSONObject jSONObject = new JSONObject(new String(bArr, 0, i, "UTF-8"));
                            jSONObject.put("frame_background", str);
                            FileOutputStream fileOutputStream = new FileOutputStream(file2);
                            fileOutputStream.write(jSONObject.toString().getBytes("UTF-8"));
                            fileOutputStream.flush();
                            fileOutputStream.close();
                            file2.setReadable(true, false);
                            file2.setWritable(true, false);
                        }
                    } catch (Throwable th) {
                    }
                }
            }
        }
    }

    public static void ensureWatermarkEnabled(Context context) {
        if (context != null && isWatermarkAlwaysOnEnabled()) {
            try {
                SharedPreferences sharedPreferences = context.getSharedPreferences("watermark_setting", 0);
                if (sharedPreferences != null && !sharedPreferences.getBoolean("watermark_enable", false)) {
                    sharedPreferences.edit().putBoolean("watermark_enable", true).commit();
                    XposedBridge.log("[KlimtCameraFix] Ensured watermark_enable is true");
                }
                SharedPreferences sharedPreferences2 = context.getSharedPreferences("camera_settings_live", 0);
                if (sharedPreferences2 != null && !"true".equals(sharedPreferences2.getString("pref_watermark_switch_key", "false"))) {
                    sharedPreferences2.edit().putString("pref_watermark_switch_key", "true").commit();
                    XposedBridge.log("[KlimtCameraFix] Ensured pref_watermark_switch_key is true");
                }
                String savedWatermarkFrameBackground = getSavedWatermarkFrameBackground();
                if (savedWatermarkFrameBackground != null && !savedWatermarkFrameBackground.isEmpty()) {
                    updateUserConfigBackground(new File(context.getFilesDir(), "watermarks"), savedWatermarkFrameBackground);
                    updateUserConfigBackground(new File("/data/vendor/camera/watermarks"), savedWatermarkFrameBackground);
                }
            } catch (Throwable th) {
                XposedBridge.log("[KlimtCameraFix] Failed to ensure watermark enabled: " + th);
            }
        }
    }

    public static synchronized void showCustomToast(Context context, ClassLoader classLoader, final String str) {
        Context context2;
        final Context applicationContext;
        long jUptimeMillis = SystemClock.uptimeMillis();
        if (jUptimeMillis - sLastCustomToastTime >= 2000 || !str.equals(sLastCustomToastText)) {
            sLastCustomToastTime = jUptimeMillis;
            sLastCustomToastText = str;
            if (context != null || classLoader == null) {
                context2 = context;
            } else {
                try {
                    context2 = (Context) XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.xiaomi.camera.basic.Global", classLoader), "getApplication", new Object[0]);
                } catch (Throwable th) {
                    context2 = context;
                }
            }
            Context tmpCtx;
            if (context2 == null) {
                try {
                    tmpCtx = (Context) XposedHelpers.callStaticMethod(Class.forName("android.app.ActivityThread"), "currentApplication", new Object[0]);
                } catch (Throwable th2) {
                    tmpCtx = context2;
                }
            } else {
                tmpCtx = context2;
            }
            if (tmpCtx != null) {
                applicationContext = tmpCtx.getApplicationContext() != null ? tmpCtx.getApplicationContext() : tmpCtx;
                new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: dev.openklimt.HookEntry.5
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Toast.makeText(applicationContext, str, 0).show();
                            XposedBridge.log("[KlimtCameraFix] Toast popup: " + str);
                        } catch (Throwable th3) {
                            XposedBridge.log("[KlimtCameraFix] Failed to show toast: " + th3);
                        }
                    }
                });
            }
        }
    }

    public static boolean isRestrictedVideoMode(ClassLoader classLoader) {
        boolean zBooleanValue;
        boolean z;
        if (isMainOnlyVideoMode(classLoader)) {
            return false;
        }
        try {
            Class clsFindClass = XposedHelpers.findClass("h2.a", classLoader);
            Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(clsFindClass, "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.h0", classLoader)});
            if (objCallMethod == null) {
                return false;
            }
            String str = (String) XposedHelpers.callMethod(objCallMethod, "w", new Object[]{162});
            String str2 = (String) XposedHelpers.callMethod(objCallMethod, "getComponentValue", new Object[]{162});
            Object objectField = XposedHelpers.getObjectField(objCallMethod, "h");
            if ("60".equals(objectField != null ? (String) XposedHelpers.callMethod(objectField, "getComponentValue", new Object[]{162}) : "")) {
                return false;
            }
            if (str2 != null && str2.contains(",60")) {
                return false;
            }
            if ("8".equals(str) || (str2 != null && str2.startsWith("8"))) {
                try {
                    zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.E", classLoader), "U", new Object[]{162})).booleanValue();
                } catch (Throwable th) {
                    zBooleanValue = false;
                }
                if (!zBooleanValue) {
                    try {
                        Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass, "j", new Object[0]);
                        if (objCallStaticMethod == null) {
                            z = zBooleanValue;
                        } else {
                            if (!"off".equalsIgnoreCase((String) XposedHelpers.callMethod(objCallStaticMethod, "h", new Object[]{"pref_camera_super_eis", "off"}))) {
                                zBooleanValue = true;
                            }
                            z = "off".equalsIgnoreCase((String) XposedHelpers.callMethod(objCallStaticMethod, "h", new Object[]{"pref_camera_super_eis_162", "off"})) ? zBooleanValue : true;
                        }
                        zBooleanValue = z;
                    } catch (Throwable th2) {
                    }
                }
                return zBooleanValue ? false : true;
            }
            return "6".equals(str);
        } catch (Throwable th3) {
            return false;
        }
    }

    public static boolean isMainOnlyVideoMode(ClassLoader classLoader) {
        boolean zBooleanValue;
        try {
            Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", classLoader), "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.h0", classLoader)});
            if (objCallMethod == null) {
                return false;
            }
            String str = (String) XposedHelpers.callMethod(objCallMethod, "getComponentValue", new Object[]{162});
            Object objectField = XposedHelpers.getObjectField(objCallMethod, "h");
            String str2 = objectField != null ? (String) XposedHelpers.callMethod(objectField, "getComponentValue", new Object[]{162}) : "";
            boolean z = "120".equals(str2) || (str != null && str.contains(",120"));
            boolean z2 = str != null && str.startsWith("3001") && ("30".equals(str2) || str.contains(",30") || str2 == null || str2.isEmpty());
            if (z2) {
                zBooleanValue = z2;
            } else {
                try {
                    zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.o", classLoader), "r0", new Object[]{162})).booleanValue();
                } catch (Throwable th) {
                    zBooleanValue = z2;
                }
            }
            return z || zBooleanValue;
        } catch (Throwable th2) {
            return false;
        }
    }

    public static boolean is4k60VideoMode(ClassLoader classLoader) {
        try {
            Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", classLoader), "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.h0", classLoader)});
            if (objCallMethod == null) {
                return false;
            }
            String str = (String) XposedHelpers.callMethod(objCallMethod, "getComponentValue", new Object[]{162});
            Object objectField = XposedHelpers.getObjectField(objCallMethod, "h");
            return ("60".equals(objectField != null ? (String) XposedHelpers.callMethod(objectField, "getComponentValue", new Object[]{162}) : "") || (str != null && str.contains(",60"))) && ("8".equals(str) || (str != null && str.startsWith("8")));
        } catch (Throwable th) {
            return false;
        }
    }

    public static boolean isLensLockedDuringRecording(ClassLoader classLoader) {
        return sIsVideoRecording && sRecordingLensGroup != -1 && is4k60VideoMode(classLoader);
    }

    public static boolean isRestrictedProMode(ClassLoader classLoader) {
        boolean zBooleanValue;
        try {
            Class clsFindClass = XposedHelpers.findClass("h2.a", classLoader);
            Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(clsFindClass, "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.h0", classLoader)});
            if (objCallMethod == null) {
                return false;
            }
            String str = (String) XposedHelpers.callMethod(objCallMethod, "w", new Object[]{180});
            String str2 = (String) XposedHelpers.callMethod(objCallMethod, "getComponentValue", new Object[]{180});
            Object objectField = XposedHelpers.getObjectField(objCallMethod, "h");
            String str3 = objectField != null ? (String) XposedHelpers.callMethod(objectField, "getComponentValue", new Object[]{180}) : "";
            if (!"8".equals(str) && (str2 == null || !str2.startsWith("8"))) {
                return false;
            }
            if ("60".equals(str3) || (str2 != null && str2.contains(",60"))) {
                return false;
            }
            try {
                zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.j", classLoader), "T0", new Object[0])).booleanValue();
            } catch (Throwable th) {
                zBooleanValue = false;
            }
            if (!zBooleanValue) {
                try {
                    zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.E", classLoader), "U", new Object[]{180})).booleanValue();
                } catch (Throwable th2) {
                }
            }
            if (!zBooleanValue) {
                try {
                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass, "g", new Object[0]);
                    return objCallStaticMethod != null ? ((Boolean) XposedHelpers.callMethod(objCallStaticMethod, "h", new Object[]{"pref_camera_pro_mode_movie_solid_key", false})).booleanValue() : zBooleanValue;
                } catch (Throwable th3) {
                    return zBooleanValue;
                }
            }
            return zBooleanValue;
        } catch (Throwable th4) {
            return false;
        }
    }

    public static void enforceProModeAntiBug(final ClassLoader classLoader) {
        boolean z;
        final Object obj;
        boolean z2;
        boolean z3;
        int i = 0;
        try {
            if (isRestrictedProMode(classLoader)) {
                Class clsFindClass = XposedHelpers.findClass("com.android.camera.data.data.j", classLoader);
                try {
                    Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", classLoader), "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.B0", classLoader)});
                    if (objCallMethod != null) {
                        int[] iArr = {180, 167};
                        int length = iArr.length;
                        int i2 = 0;
                        z = false;
                        while (i2 < length) {
                            try {
                                int i3 = iArr[i2];
                                if ("ultra".equals((String) XposedHelpers.callMethod(objCallMethod, "getComponentValue", new Object[]{Integer.valueOf(i3)}))) {
                                    XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{Integer.valueOf(i3), "wide"});
                                    z3 = true;
                                } else {
                                    z3 = z;
                                }
                                i2++;
                                z = z3;
                            } catch (Throwable th) {
                            }
                        }
                    } else {
                        z = false;
                    }
                } catch (Throwable th2) {
                    z = false;
                }
                int[] iArr2 = {180, 167};
                int length2 = iArr2.length;
                while (i < length2) {
                    int i4 = iArr2[i];
                    try {
                        if (((Float) XposedHelpers.callStaticMethod(clsFindClass, "O", new Object[]{Integer.valueOf(i4)})).floatValue() < 1.0f) {
                            XposedHelpers.callStaticMethod(clsFindClass, "R", new Object[]{Integer.valueOf(i4), Float.valueOf(1.0f)});
                            z2 = true;
                        } else {
                            z2 = z;
                        }
                    } catch (Throwable th3) {
                        z2 = z;
                    }
                    i++;
                    z = z2;
                }
                if (z) {
                    showCustomToast(sAppContext, classLoader, TOAST_PRO_UW_RESTRICTED);
                    if (sLastZoomManager != null && (obj = sLastZoomManager.get()) != null) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: dev.openklimt.HookEntry.6
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    XposedHelpers.callMethod(obj, "setZoomRatio", new Object[]{Float.valueOf(1.0f)});
                                } catch (Throwable th4) {
                                }
                                try {
                                    Object moduleFromZoomMgr = HookEntry.getModuleFromZoomMgr(obj);
                                    if (moduleFromZoomMgr != null) {
                                        XposedHelpers.callStaticMethod(XposedHelpers.findClass("k9.k", classLoader), "U8", new Object[]{moduleFromZoomMgr, false});
                                    }
                                } catch (Throwable th5) {
                                }
                            }
                        });
                    }
                }
            }
        } catch (Throwable th4) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:40:0x011e  */
    public static void resetVideoTeleZoomTo1x(final ClassLoader classLoader) {
        boolean z;
        Object objCallMethod;
        boolean z2 = false;
        try {
            float fFloatValue = ((Float) XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.j", classLoader), "O", new Object[]{162})).floatValue();
            final Object obj = sLastZoomManager != null ? sLastZoomManager.get() : null;
            if (obj != null) {
                try {
                    Object moduleFromZoomMgr = getModuleFromZoomMgr(obj);
                    if (moduleFromZoomMgr != null) {
                        int iIntValue = ((Integer) XposedHelpers.callMethod(moduleFromZoomMgr, "getActualCameraId", new Object[0])).intValue();
                        int iIntValue2 = ((Integer) XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("x6.e", classLoader), "V", new Object[0]), "s", new Object[0])).intValue();
                        if (iIntValue2 == -1 || iIntValue != iIntValue2) {
                            z = false;
                        } else {
                            z = true;
                        }
                    } else {
                        z = false;
                    }
                    z2 = z;
                } catch (Throwable th) {
                }
            }
            if (fFloatValue >= 4.99f || sLastZoomValue >= 4.99f || z2) {
                XposedBridge.log("[KlimtCameraFix] 4K60->4K30 from telephoto (zoom=" + fFloatValue + ", isOnTele=" + z2 + "): resetting zoom to 1.0x");
                sPendingVideo1xReset = true;
                sLastZoomValue = 1.0f;
                try {
                    XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.E", classLoader), "F0", new Object[]{162, false});
                } catch (Throwable th2) {
                }
                try {
                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", classLoader), "j", new Object[0]);
                    if (objCallStaticMethod != null && (objCallMethod = XposedHelpers.callMethod(objCallStaticMethod, "x", new Object[]{XposedHelpers.findClass("w2.v0", classLoader)})) != null) {
                        XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{162, "1.0"});
                    }
                } catch (Throwable th3) {
                }
                if (obj != null) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: dev.openklimt.HookEntry.7
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                XposedHelpers.setFloatField(obj, "l", 1.0f);
                                XposedHelpers.callMethod(obj, "setZoomRatio", new Object[]{Float.valueOf(1.0f)});
                                XposedHelpers.callMethod(obj, "h0", new Object[0]);
                            } catch (Throwable th4) {
                            }
                            try {
                                Object moduleFromZoomMgr2 = HookEntry.getModuleFromZoomMgr(obj);
                                if (moduleFromZoomMgr2 != null) {
                                    int iIntValue3 = ((Integer) XposedHelpers.callMethod(moduleFromZoomMgr2, "getActualCameraId", new Object[0])).intValue();
                                    int iIntValue4 = ((Integer) XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("x6.e", classLoader), "V", new Object[0]), "s", new Object[0])).intValue();
                                    if (iIntValue4 != -1 && iIntValue3 == iIntValue4) {
                                        XposedHelpers.callStaticMethod(XposedHelpers.findClass("k9.k", classLoader), "U8", new Object[]{moduleFromZoomMgr2, false});
                                    }
                                }
                            } catch (Throwable th5) {
                            }
                        }
                    });
                }
            }
        } catch (Throwable th4) {
        }
    }

    public static int getCurrentCameraMode(ClassLoader classLoader) {
        Object objCallStaticMethod = XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", classLoader), "g", new Object[0]);
        if (objCallStaticMethod != null) {
            return ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "D", new Object[]{Integer.valueOf(XposedHelpers.getIntField(objCallStaticMethod, "u"))})).intValue();
        }
        try {
            Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", classLoader), "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.h0", classLoader)});
            if (objCallMethod != null) {
                return ((Integer) XposedHelpers.callMethod(objCallMethod, "getCurrentMode", new Object[0])).intValue();
            }
        } catch (Throwable th) {
        }
        return 162;
    }

    public static String getItemValue(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return (String) XposedHelpers.getObjectField(obj, "r");
        } catch (Throwable th) {
            try {
                return (String) XposedHelpers.getObjectField(obj, "mValue");
            } catch (Throwable th2) {
                return null;
            }
        }
    }

    public static Object getModuleFromZoomMgr(Object obj) {
        if (obj == null) {
            return null;
        }
        Object objectField = XposedHelpers.getObjectField(obj, "b");
        if (objectField instanceof WeakReference) {
            return ((WeakReference) objectField).get();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isHdrBrightnessFixEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_ENABLE_HDR_BRIGHTNESS_FIX, false);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private static void installHdrBrightnessFixHooks(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.android.server.display.brightness.clamper.HdrBrightnessModifier", classLoader);
            if (clsFindClassIfExists != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists, "apply", new XC_MethodHook() { // from class: dev.openklimt.HookEntry.8
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isHdrBrightnessFixEnabled() && methodHookParam.args != null && methodHookParam.args.length >= 2) {
                            Object objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "mMode");
                            float floatField = XposedHelpers.getFloatField(methodHookParam.thisObject, "mHdrLayerSize");
                            if ((objectField != null && "NO_HDR".equals(objectField.toString())) || floatField <= 0.0f) {
                                Object obj = methodHookParam.args[1];
                                if (obj != null) {
                                    XposedHelpers.callMethod(obj, "setHdrBrightness", new Object[]{Float.valueOf(((Float) XposedHelpers.callMethod(obj, "getBrightness", new Object[0])).floatValue())});
                                }
                                XposedHelpers.setFloatField(methodHookParam.thisObject, "mMaxDesiredHdrRatio", 1.0f);
                                XposedHelpers.setFloatField(methodHookParam.thisObject, "mTransitionRate", -1.0f);
                            }
                        }
                    }
                });
                XposedBridge.hookAllMethods(clsFindClassIfExists, "applyStateChange", new XC_MethodHook() { // from class: dev.openklimt.HookEntry.9
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj;
                        if (HookEntry.isHdrBrightnessFixEnabled() && methodHookParam.args != null && methodHookParam.args.length >= 1) {
                            Object objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "mMode");
                            float floatField = XposedHelpers.getFloatField(methodHookParam.thisObject, "mHdrLayerSize");
                            if (((objectField != null && "NO_HDR".equals(objectField.toString())) || floatField <= 0.0f) && (obj = methodHookParam.args[0]) != null) {
                                XposedHelpers.setFloatField(obj, "mMaxDesiredHdrRatio", 1.0f);
                            }
                        }
                    }
                });
                XposedBridge.log("[OpenKlimt] Installed HdrBrightnessModifier fix hooks in system_server");
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt] HdrBrightnessModifier hook error: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isGalleryRetouchFixEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_ENABLE_GALLERY_RETOUCH_FIX, false);
            }
        } catch (Throwable th) {
        }
        return true;
    }

    private static void installGalleryRetouchFixHooks(ClassLoader classLoader) {
        try {
            Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.oplus.gallery.business_lib.photoeditor.airetouch.AiRetouchTemplateHelper", classLoader);
            if (clsFindClassIfExists != null) {
                XposedBridge.hookAllMethods(clsFindClassIfExists, "h", new XC_MethodHook() { // from class: dev.openklimt.HookEntry.10
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isGalleryRetouchFixEnabled()) {
                            methodHookParam.setResult(false);
                        }
                    }
                });
                XposedBridge.log("[OpenKlimt] Installed AiRetouchTemplateHelper.h() fix hook in com.coloros.gallery3d");
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt] AiRetouchTemplateHelper hook error: " + th);
        }
    }

    private static volatile boolean sRestoringGalleryFilter = false;
    private static volatile long sVmCreatedMs = 0L;

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isKeepGalleryFilterEnabled() {
        try {
            XSharedPreferences prefs = getPrefs();
            if (prefs != null) {
                return prefs.getBoolean(SettingsActivity.KEY_KEEP_GALLERY_FILTER, false);
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static void saveGalleryFilterMap(android.content.Context ctx, Object mapObj) {
        if (ctx == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            if (mapObj instanceof java.util.Map) {
                for (Object entryObj : ((java.util.Map) mapObj).entrySet()) {
                    java.util.Map.Entry entry = (java.util.Map.Entry) entryObj;
                    Object k = entry.getKey();
                    Object v = entry.getValue();
                    if (k != null && v != null) {
                        StringBuilder vals = new StringBuilder();
                        if (v instanceof java.util.Collection) {
                            for (Object item : (java.util.Collection) v) {
                                if (item != null) {
                                    if (vals.length() > 0) {
                                        vals.append(",");
                                    }
                                    vals.append(item.toString());
                                }
                            }
                        } else {
                            vals.append(v.toString());
                        }
                        if (vals.length() > 0) {
                            if (sb.length() > 0) {
                                sb.append(";");
                            }
                            sb.append(((Enum) k).name()).append("=").append(vals.toString());
                        }
                    }
                }
            }
            ctx.getSharedPreferences("openklimt_gallery_filter", 0)
                    .edit()
                    .putString("saved_filter", sb.toString())
                    .apply();
            XposedBridge.log("[OpenKlimt] Saved gallery filter: " + sb.toString());
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt] saveGalleryFilterMap error: " + th);
        }
    }

    private static void restoreGalleryFilterState(android.content.Context ctx, final Object vm, ClassLoader classLoader) {
        if (ctx == null || vm == null) {
            return;
        }
        try {
            String raw = ctx.getSharedPreferences("openklimt_gallery_filter", 0).getString("saved_filter", "");
            XposedBridge.log("[OpenKlimt] restoreGalleryFilterState raw=" + raw);
            if (raw == null || raw.isEmpty()) {
                return;
            }
            Class<?> propCls = XposedHelpers.findClassIfExists("com.oplus.gallery.business_lib.model.data.filter.DataFilterType$DataFilterProperty", classLoader);
            if (propCls == null) {
                return;
            }
            final java.util.HashMap<Object, Object> map = new java.util.HashMap<>();
            String[] parts = raw.split(";");
            for (String part : parts) {
                int eq = part.indexOf('=');
                if (eq > 0 && eq < part.length() - 1) {
                    String name = part.substring(0, eq);
                    String valStr = part.substring(eq + 1).replace("[", "").replace("]", "").trim();
                    java.util.HashSet<Integer> set = new java.util.HashSet<>();
                    for (String num : valStr.split(",")) {
                        String trimmed = num.trim();
                        if (!trimmed.isEmpty()) {
                            set.add(Integer.valueOf(Integer.parseInt(trimmed)));
                        }
                    }
                    if (!set.isEmpty()) {
                        @SuppressWarnings({"unchecked", "rawtypes"})
                        Object enumKey = Enum.valueOf((Class) propCls, name);
                        map.put(enumKey, set);
                    }
                }
            }
            if (!map.isEmpty()) {
                android.os.Handler mainH = new android.os.Handler(android.os.Looper.getMainLooper());
                long[] delays = new long[]{120L, 450L};
                for (long delay : delays) {
                    mainH.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                sRestoringGalleryFilter = true;
                                XposedHelpers.callMethod(vm, "r", map);
                            } catch (Throwable th) {
                                XposedBridge.log("[OpenKlimt] restore delayed r() error: " + th);
                            } finally {
                                sRestoringGalleryFilter = false;
                            }
                        }
                    }, delay);
                }
            }
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt] restoreGalleryFilterState error: " + th);
        }
    }

    private static boolean isHomeTimelineTabVm(Object vm) {
        return vm != null && "com.oplus.gallery.timelinepage.TimelineTabViewModel".equals(vm.getClass().getName());
    }

    private static void installGalleryFilterPersistHooks(final ClassLoader classLoader) {
        try {
            Class<?> vmCls = XposedHelpers.findClassIfExists("com.oplus.gallery.business_lib.timeline.viewmodel.TimelineViewModel", classLoader);
            if (vmCls != null) {
                XposedBridge.hookAllConstructors(vmCls, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam param) throws Throwable {
                        if (!HookEntry.isKeepGalleryFilterEnabled() || !HookEntry.isHomeTimelineTabVm(param.thisObject)) {
                            return;
                        }
                        sVmCreatedMs = android.os.SystemClock.uptimeMillis();
                        android.content.Context ctx = android.app.AndroidAppHelper.currentApplication();
                        HookEntry.restoreGalleryFilterState(ctx, param.thisObject, classLoader);
                    }
                });
                XposedBridge.hookAllMethods(vmCls, "r", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam param) throws Throwable {
                        if (!HookEntry.isKeepGalleryFilterEnabled() || sRestoringGalleryFilter || !HookEntry.isHomeTimelineTabVm(param.thisObject)) {
                            return;
                        }
                        Object mapArg = (param.args != null && param.args.length > 0) ? param.args[0] : null;
                        boolean nonEmpty = (mapArg instanceof java.util.Map) && !((java.util.Map) mapArg).isEmpty();
                        boolean pastBootGrace = (android.os.SystemClock.uptimeMillis() - sVmCreatedMs) > 600L;
                        if (nonEmpty || pastBootGrace) {
                            android.content.Context ctx = android.app.AndroidAppHelper.currentApplication();
                            HookEntry.saveGalleryFilterMap(ctx, mapArg);
                        }
                    }
                });
            }
            XposedBridge.log("[OpenKlimt] Installed TimelineTabViewModel (home-only) filter persistence hooks");
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimt] TimelineViewModel hook error: " + th);
        }
    }

    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if (MODULE_PKG.equals(loadPackageParam.packageName) || "dev.openklimt.universal".equals(loadPackageParam.packageName)) {
            try {
                XposedHelpers.findAndHookMethod("dev.openklimt.SettingsActivity", loadPackageParam.classLoader, "isHookActive", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.11
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        methodHookParam.setResult(true);
                    }
                }});
                return;
            } catch (Throwable th) {
                return;
            }
        }
        if ("com.coloros.gallery3d".equals(loadPackageParam.packageName)) {
            installGalleryRetouchFixHooks(loadPackageParam.classLoader);
            installGalleryFilterPersistHooks(loadPackageParam.classLoader);
            return;
        }
        if ("com.coloros.assistantscreen".equals(loadPackageParam.packageName)) {
            try {
                LauncherParallelAnimHook.handleLoadPackage(loadPackageParam);
                return;
            } catch (Throwable th2) {
                XposedBridge.log("[OpenKlimt] AssistantScreen dark blur error: " + th2);
                return;
            }
        }
        if ("com.android.systemui".equals(loadPackageParam.packageName)) {
            try {
                SystemUiQuickBridgeHook.init(loadPackageParam);
            } catch (Throwable th3) {
                XposedBridge.log("[OpenKlimt] SystemUiQuickBridgeHook error: " + th3);
            }
        }
        if ("com.android.launcher".equals(loadPackageParam.packageName)) {
            try {
                LauncherParallelAnimHook.handleLoadPackage(loadPackageParam);
            } catch (Throwable th4) {
                XposedBridge.log("[OpenKlimt] LauncherParallelAnimHook error: " + th4);
            }
            try {
                new SearchBarHook().handleLoadPackage(loadPackageParam);
            } catch (Throwable th5) {
                XposedBridge.log("[OpenKlimt] SearchBarHook error: " + th5);
            }
            try {
                BetterGlobalSearchHook.handleLoadPackage(loadPackageParam);
            } catch (Throwable th6) {
                XposedBridge.log("[OpenKlimt] BetterGlobalSearchHook error: " + th6);
            }
            try {
                dev.openklimt.lockscreen.LockscreenClockHook.handleLoadPackage(loadPackageParam);
            } catch (Throwable th67) {
                XposedBridge.log("[OpenKlimt] LockscreenClockHook error: " + th67);
            }
            try {
                dev.openklimt.display.NaturalColorModeHook.handleLoadPackage(loadPackageParam);
            } catch (Throwable th68) {
                XposedBridge.log("[OpenKlimt] NaturalColorModeHook error: " + th68);
            }
            return;
        }
        if ("android".equals(loadPackageParam.packageName)) {
            installHdrBrightnessFixHooks(loadPackageParam.classLoader);
        }
        if ("com.android.camera".equals(loadPackageParam.packageName)) {
            XposedBridge.log("[OpenKlimt] com.android.camera loaded! Installing camera fixes...");
            try {
                XposedHelpers.findAndHookMethod(Application.class, "onCreate", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.12
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Context unused = HookEntry.sAppContext = (Context) methodHookParam.thisObject;
                        HookEntry.registerRestartReceiver(HookEntry.sAppContext);
                        HookEntry.ensureWatermarkEnabled(HookEntry.sAppContext);
                        final Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
                        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: dev.openklimt.HookEntry.12.1
                            @Override // java.lang.Thread.UncaughtExceptionHandler
                            public void uncaughtException(Thread thread, Throwable th7) {
                                XposedBridge.log("[KlimtCameraFix] Auto Stuck Detect: Uncaught exception in thread " + thread.getName() + ": " + th7);
                                try {
                                    HookEntry.autoResetPreferences(HookEntry.sAppContext);
                                } catch (Throwable th8) {
                                }
                                if (defaultUncaughtExceptionHandler != null) {
                                    defaultUncaughtExceptionHandler.uncaughtException(thread, th7);
                                }
                            }
                        });
                        XposedBridge.log("[KlimtCameraFix] Auto Stuck Detect: Installed UncaughtExceptionHandler watchdog.");
                    }
                }});
            } catch (Throwable th7) {
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.camera.data.data.w", loadPackageParam.classLoader), "o1", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.13
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        XposedBridge.log("[KlimtCameraFix] Auto Stuck Detect: x.o1() called (KEY_OPEN_CAMERA_FAIL)! Resetting corrupted preferences.");
                        HookEntry.autoResetPreferences(HookEntry.sAppContext);
                        methodHookParam.setResult(0L);
                    }
                }});
            } catch (Throwable th8) {
                XposedBridge.log("[KlimtCameraFix] Hook x.o1() error: " + th8);
            }
            for (String str : new String[]{"com.android.camera.module.VideoBase", "j7.A"}) {
                try {
                    XposedHelpers.findAndHookMethod(XposedHelpers.findClass(str, loadPackageParam.classLoader), "onCameraError", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.14
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                            XposedBridge.log("[KlimtCameraFix] Auto Stuck Detect: onCameraError(" + ((Integer) methodHookParam.args[0]).intValue() + ") triggered!");
                            HookEntry.autoResetPreferences(HookEntry.sAppContext);
                        }
                    }});
                } catch (Throwable th9) {
                }
            }
            try {
                Class clsFindClass = XposedHelpers.findClass("s2.h0", loadPackageParam.classLoader);
                XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.15
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        String str2 = (String) methodHookParam.args[1];
                        if (iIntValue == 162 && str2 != null && !str2.contains(",60") && !"60".equals(str2) && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                            HookEntry.resetVideoTeleZoomTo1x(loadPackageParam.classLoader);
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass, "S", new Object[]{Integer.TYPE, String.class, xC_MethodHook});
                XposedHelpers.findAndHookMethod(clsFindClass, "setComponentValue", new Object[]{Integer.TYPE, String.class, xC_MethodHook});
            } catch (Throwable th10) {
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("s2.t1", loadPackageParam.classLoader), "setComponentValue", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.16
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        String str2 = (String) methodHookParam.args[1];
                        if (iIntValue == 162 && str2 != null && !"60".equals(str2) && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                            HookEntry.resetVideoTeleZoomTo1x(loadPackageParam.classLoader);
                        }
                    }
                }});
            } catch (Throwable th11) {
            }
            try {
                Class<?> cls = Class.forName("android.app.SharedPreferencesImpl$EditorImpl");
                XposedHelpers.findAndHookMethod(cls, "putString", new Object[]{String.class, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.17
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2 = (String) methodHookParam.args[0];
                        if (str2 != null) {
                            if (str2.contains("pref_camera_pro_video_quality") || str2.contains("pref_video_quality")) {
                                HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(cls, "putBoolean", new Object[]{String.class, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.18
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2 = (String) methodHookParam.args[0];
                        if (((Boolean) methodHookParam.args[1]).booleanValue() && "pref_camera_pro_mode_movie_solid_key".equals(str2) && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                            try {
                                Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", loadPackageParam.classLoader), "a", new Object[0]), "x", new Object[]{XposedHelpers.findClass("s2.B0", loadPackageParam.classLoader)});
                                if (objCallMethod != null && "ultra".equals(XposedHelpers.callMethod(objCallMethod, "getComponentValue", new Object[]{180}))) {
                                    HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                    XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{180, "wide"});
                                }
                            } catch (Throwable th12) {
                            }
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2 = (String) methodHookParam.args[0];
                        if (str2 != null) {
                            if (str2.contains("movie_solid") || str2.contains("super_eis")) {
                                HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                            }
                        }
                    }
                }});
            } catch (Throwable th12) {
            }
            try {
                Class clsFindClass2 = XposedHelpers.findClass("s2.h0", loadPackageParam.classLoader);
                Class clsFindClass3 = XposedHelpers.findClass("s2.t1$a", loadPackageParam.classLoader);
                Class clsFindClass4 = XposedHelpers.findClass("n9.g", loadPackageParam.classLoader);
                final Class clsFindClass5 = XposedHelpers.findClass("com.android.camera.data.data.E", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass2, "K", new Object[]{Integer.TYPE, Integer.TYPE, clsFindClass4, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.19
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        int iIntValue2 = ((Integer) methodHookParam.args[1]).intValue();
                        if ((iIntValue == 1920 && iIntValue2 == 1080) || (iIntValue == 3840 && iIntValue2 == 2160)) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass2, "p", new Object[]{Integer.TYPE, clsFindClass3, List.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.20
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        if (iIntValue == 1596 || iIntValue == 2108 || iIntValue == 2078) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass3, "b", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.21
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        boolean zBooleanValue;
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        try {
                            zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(clsFindClass5, "U", new Object[]{162})).booleanValue();
                        } catch (Throwable th13) {
                            zBooleanValue = false;
                        }
                        if (zBooleanValue) {
                            if (HookEntry.isFullShotSteadyEnabled()) {
                                if (iIntValue == 1566 || iIntValue == 1596 || iIntValue == 2078 || iIntValue == 2108) {
                                    methodHookParam.setResult(true);
                                    return;
                                }
                                return;
                            }
                            return;
                        }
                        if (iIntValue == 1596 || iIntValue == 2108) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass2, "o", new Object[]{ArrayList.class, List.class, clsFindClass3, List.class, Integer.TYPE, clsFindClass4, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.22
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        ArrayList arrayList = (ArrayList) methodHookParam.args[0];
                        if (arrayList != null) {
                            if (!arrayList.contains(1596)) {
                                arrayList.add(1596);
                            }
                            if (!arrayList.contains(2078)) {
                                arrayList.add(2078);
                            }
                            if (!arrayList.contains(2108)) {
                                arrayList.add(2108);
                            }
                        }
                        Object obj = methodHookParam.args[2];
                        if (obj != null) {
                            if (XposedHelpers.getIntField(obj, "d") < 60) {
                                XposedHelpers.setIntField(obj, "d", 60);
                            }
                            if (XposedHelpers.getIntField(obj, "b") < 2048) {
                                XposedHelpers.setIntField(obj, "b", 2048);
                            }
                            List list = (List) XposedHelpers.getObjectField(obj, "a");
                            if (list != null) {
                                if (!list.contains(1596)) {
                                    list.add(1596);
                                }
                                if (!list.contains(2078)) {
                                    list.add(2078);
                                }
                                if (!list.contains(2108)) {
                                    list.add(2108);
                                }
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass2, "Q", new Object[]{Integer.TYPE, Integer.TYPE, Integer.TYPE, clsFindClass4, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.23
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        boolean zBooleanValue;
                        Object objCallStaticMethod;
                        Object objCallStaticMethod2;
                        Object objCallStaticMethod3;
                        Object obj = methodHookParam.thisObject;
                        try {
                            zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(clsFindClass5, "U", new Object[]{(Integer) methodHookParam.args[0]})).booleanValue();
                        } catch (Throwable th13) {
                            zBooleanValue = false;
                        }
                        SparseBooleanArray sparseBooleanArray = (SparseBooleanArray) XposedHelpers.getObjectField(obj, "d");
                        SparseBooleanArray sparseBooleanArray2 = (SparseBooleanArray) XposedHelpers.getObjectField(obj, "b");
                        SparseBooleanArray sparseBooleanArray3 = (SparseBooleanArray) XposedHelpers.getObjectField(obj, "a");
                        if (zBooleanValue) {
                            if (HookEntry.isFullShotSteadyEnabled()) {
                                if (sparseBooleanArray != null) {
                                    sparseBooleanArray.put(1566, true);
                                    sparseBooleanArray.put(1596, true);
                                    sparseBooleanArray.put(2078, true);
                                    sparseBooleanArray.put(2108, true);
                                }
                                if (sparseBooleanArray2 != null) {
                                    sparseBooleanArray2.put(1566, true);
                                    sparseBooleanArray2.put(1596, true);
                                    sparseBooleanArray2.put(2078, true);
                                    sparseBooleanArray2.put(2108, true);
                                }
                                if (sparseBooleanArray3 != null) {
                                    sparseBooleanArray3.put(1566, true);
                                    sparseBooleanArray2.put(1596, true);
                                    sparseBooleanArray3.put(1596, true);
                                    sparseBooleanArray3.put(2078, true);
                                    sparseBooleanArray3.put(2108, true);
                                }
                            }
                        } else {
                            if (sparseBooleanArray != null) {
                                sparseBooleanArray.put(1596, true);
                                sparseBooleanArray.put(2108, true);
                            }
                            if (sparseBooleanArray2 != null) {
                                sparseBooleanArray2.put(1596, true);
                                sparseBooleanArray2.put(2108, true);
                            }
                            if (sparseBooleanArray3 != null) {
                                sparseBooleanArray3.put(1596, true);
                                sparseBooleanArray3.put(2108, true);
                            }
                        }
                        List list = (List) XposedHelpers.getObjectField(obj, "mItems");
                        if (list != null) {
                            boolean z = false;
                            boolean z2 = false;
                            boolean z3 = false;
                            Iterator it = list.iterator();
                            while (it.hasNext()) {
                                String itemValue = HookEntry.getItemValue(it.next());
                                if ("6,60".equals(itemValue)) {
                                    z = true;
                                }
                                if ("8".equals(itemValue)) {
                                    z2 = true;
                                }
                                if ("8,60".equals(itemValue)) {
                                    z3 = true;
                                }
                            }
                            Class<?> cls2 = methodHookParam.thisObject.getClass();
                            if (!z && (objCallStaticMethod3 = XposedHelpers.callStaticMethod(cls2, "q", new Object[]{1596, true})) != null) {
                                list.add(objCallStaticMethod3);
                            }
                            if (!z2 && (objCallStaticMethod2 = XposedHelpers.callStaticMethod(cls2, "q", new Object[]{2078, true})) != null) {
                                list.add(objCallStaticMethod2);
                            }
                            if (!z3 && (objCallStaticMethod = XposedHelpers.callStaticMethod(cls2, "q", new Object[]{2108, true})) != null) {
                                list.add(objCallStaticMethod);
                            }
                        }
                        try {
                            Object objectField = XposedHelpers.getObjectField(obj, "g");
                            Object objectField2 = XposedHelpers.getObjectField(obj, "h");
                            Object objectField3 = XposedHelpers.getObjectField(obj, "c");
                            Object objCallMethod = XposedHelpers.callMethod(obj, "getComponentValue", new Object[]{methodHookParam.args[0]});
                            String string = objCallMethod != null ? objCallMethod.toString() : "6";
                            Class clsFindClass6 = XposedHelpers.findClass("s2.t1", loadPackageParam.classLoader);
                            int iIntValue = ((Integer) XposedHelpers.callStaticMethod(clsFindClass6, "d", new Object[]{(Integer) XposedHelpers.callStaticMethod(clsFindClass6, "e", new Object[]{string})})).intValue();
                            if (objectField != null && sparseBooleanArray2 != null && sparseBooleanArray != null) {
                                XposedHelpers.callMethod(objectField, "m", new Object[]{sparseBooleanArray2, objectField3, sparseBooleanArray});
                            }
                            if (objectField2 != null && sparseBooleanArray2 != null && sparseBooleanArray != null) {
                                XposedHelpers.callMethod(objectField2, "n", new Object[]{sparseBooleanArray2, objectField3, Integer.valueOf(iIntValue), sparseBooleanArray});
                            }
                        } catch (Throwable th14) {
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass2, "checkValueValid", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.24
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2 = (String) methodHookParam.args[1];
                        if ("6,60".equals(str2) || "8".equals(str2) || "8,60".equals(str2)) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("s2.j0", loadPackageParam.classLoader), "checkValueValid", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.25
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2 = (String) methodHookParam.args[1];
                        if ("6".equals(str2) || "8".equals(str2)) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                Class clsFindClass6 = XposedHelpers.findClass("s2.i0", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass6, "checkValueValid", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.26
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2 = (String) methodHookParam.args[1];
                        if ("".equals(str2) || "30".equals(str2) || "60".equals(str2)) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass6, "n", new Object[]{SparseBooleanArray.class, clsFindClass3, Integer.TYPE, SparseBooleanArray.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.27
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        boolean zBooleanValue;
                        try {
                            zBooleanValue = ((Boolean) XposedHelpers.callStaticMethod(clsFindClass5, "U", new Object[]{162})).booleanValue();
                        } catch (Throwable th13) {
                            zBooleanValue = false;
                        }
                        SparseBooleanArray sparseBooleanArray = (SparseBooleanArray) methodHookParam.args[0];
                        SparseBooleanArray sparseBooleanArray2 = (SparseBooleanArray) methodHookParam.args[3];
                        if (zBooleanValue) {
                            if (HookEntry.isFullShotSteadyEnabled()) {
                                if (sparseBooleanArray != null) {
                                    sparseBooleanArray.put(1566, true);
                                    sparseBooleanArray.put(1596, true);
                                    sparseBooleanArray.put(2078, true);
                                    sparseBooleanArray.put(2108, true);
                                }
                                if (sparseBooleanArray2 != null) {
                                    sparseBooleanArray2.put(1566, true);
                                    sparseBooleanArray2.put(1596, true);
                                    sparseBooleanArray2.put(2078, true);
                                    sparseBooleanArray2.put(2108, true);
                                    return;
                                }
                                return;
                            }
                            return;
                        }
                        if (sparseBooleanArray != null) {
                            sparseBooleanArray.put(1596, true);
                            sparseBooleanArray.put(2108, true);
                        }
                        if (sparseBooleanArray2 != null) {
                            sparseBooleanArray2.put(1596, true);
                            sparseBooleanArray2.put(2108, true);
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Part 2 (1080p@60fps & 4K@60fps & Full ShotSteady) hooked successfully!");
            } catch (Throwable th13) {
                XposedBridge.log("[KlimtCameraFix] Failed to install Part 2 hooks: " + th13);
            }
            try {
                Class clsFindClass7 = XposedHelpers.findClass("w2.v0", loadPackageParam.classLoader);
                Class clsFindClass8 = XposedHelpers.findClass("Tl.c", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass7, "x", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.28
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[0]).intValue() == 163) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass8, "k", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.29
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        if (iIntValue == 2 || iIntValue == 3) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass7, "y", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.30
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[0]).intValue() == 163) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass7, "n", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.31
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str2;
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        if (iIntValue == 163 && (str2 = (String) XposedHelpers.callMethod(methodHookParam.thisObject, "getComponentValue", new Object[]{Integer.valueOf(iIntValue)})) != null) {
                            try {
                                float f = Float.parseFloat(str2);
                                if (Math.abs(f - 5.0f) < 0.5f) {
                                    methodHookParam.setResult("10");
                                } else if (Math.abs(f - 10.0f) < 0.5f) {
                                    methodHookParam.setResult("5");
                                }
                            } catch (Throwable th14) {
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass7, "o", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.32
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        if (Math.abs(fFloatValue - 10.0f) < 0.2f) {
                            methodHookParam.setResult("230");
                        } else if (Math.abs(fFloatValue - 5.0f) < 0.2f) {
                            methodHookParam.setResult("115");
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass7, "q", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.33
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        if (Math.abs(fFloatValue - 10.0f) < 0.2f) {
                            methodHookParam.setResult(Float.valueOf(230.0f));
                        } else if (Math.abs(fFloatValue - 5.0f) < 0.2f) {
                            methodHookParam.setResult(Float.valueOf(115.0f));
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass7, "getItems", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.34
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        List list = (List) methodHookParam.getResult();
                        if (list != null) {
                            for (Object obj : list) {
                                try {
                                    String itemValue = HookEntry.getItemValue(obj);
                                    if ("5".equals(itemValue) || "5.0".equals(itemValue) || "5.00".equals(itemValue)) {
                                        XposedHelpers.setIntField(obj, "l", 115);
                                    } else if ("10".equals(itemValue) || "10.0".equals(itemValue) || "10.00".equals(itemValue)) {
                                        XposedHelpers.setIntField(obj, "l", 230);
                                    }
                                } catch (Throwable th14) {
                                }
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Bug 1 (5x <-> 10x switch zoom, 230 & 115 labels) hooked successfully!");
            } catch (Throwable th14) {
                XposedBridge.log("[KlimtCameraFix] Failed to install Bug 1 hooks: " + th14);
            }
            try {
                Class clsFindClass9 = XposedHelpers.findClass("Vr.i", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass9, "h", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.35
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        methodHookParam.setResult(Float.valueOf(5.0f));
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass9, "j", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.36
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        methodHookParam.setResult(Float.valueOf(0.6f));
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Bug 5A: Hooked Vr.i.h() -> 5.0f and Vr.i.j() -> 0.6f");
            } catch (Throwable th15) {
                XposedBridge.log("[KlimtCameraFix] Bug 5A failed (Vr.i): " + th15);
            }
            try {
                Class clsFindClass10 = XposedHelpers.findClass("n9.g", loadPackageParam.classLoader);
                final Class clsFindClass11 = XposedHelpers.findClass("x6.e", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass10, "C", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.37
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue;
                        try {
                            iIntValue = ((Integer) XposedHelpers.callMethod(methodHookParam.thisObject, "q", new Object[0])).intValue();
                        } catch (Throwable th16) {
                            iIntValue = -1;
                        }
                        try {
                            if (iIntValue == 20) {
                                XposedHelpers.setObjectField(methodHookParam.thisObject, "A", Float.valueOf(5.0f));
                                methodHookParam.setResult(Float.valueOf(5.0f));
                            } else if (iIntValue == 21) {
                                XposedHelpers.setObjectField(methodHookParam.thisObject, "A", Float.valueOf(0.6f));
                                methodHookParam.setResult(Float.valueOf(0.6f));
                            } else {
                                int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "e");
                                Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass11, "V", new Object[0]);
                                int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                                int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "l", new Object[0])).intValue();
                                if (iIntValue2 != -1 && intField == iIntValue2) {
                                    XposedHelpers.setObjectField(methodHookParam.thisObject, "A", Float.valueOf(5.0f));
                                    methodHookParam.setResult(Float.valueOf(5.0f));
                                } else if (iIntValue3 != -1 && intField == iIntValue3) {
                                    XposedHelpers.setObjectField(methodHookParam.thisObject, "A", Float.valueOf(0.6f));
                                    methodHookParam.setResult(Float.valueOf(0.6f));
                                }
                            }
                        } catch (Throwable th17) {
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Bug 5B: Hooked n9.f.C() -> 5.0f for Telephoto and 0.6f for Ultrawide");
            } catch (Throwable th16) {
                XposedBridge.log("[KlimtCameraFix] Bug 5B failed (n9.f.C): " + th16);
            }
            try {
                final Class clsFindClass12 = XposedHelpers.findClass("k9.k", loadPackageParam.classLoader);
                Class clsFindClass13 = XposedHelpers.findClass("com.android.camera.module.X", loadPackageParam.classLoader);
                final Class clsFindClass14 = XposedHelpers.findClass("x6.e", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass12, "F7", new Object[]{Float.TYPE, Float.TYPE, clsFindClass13, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.38
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIntValue;
                        WeakReference unused = HookEntry.sLastZoomManager = new WeakReference(methodHookParam.thisObject);
                        if (HookEntry.sIsAnimatingZoom) {
                            methodHookParam.setResult(false);
                            return;
                        }
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        float fFloatValue2 = ((Float) methodHookParam.args[1]).floatValue();
                        Object obj = methodHookParam.args[2];
                        int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                        if (intField == 162 || intField == 180 || obj == null) {
                            iIntValue = intField;
                        } else {
                            try {
                                iIntValue = ((Integer) XposedHelpers.callMethod(obj, "getModuleIndex", new Object[0])).intValue();
                            } catch (Throwable th17) {
                                iIntValue = intField;
                            }
                        }
                        if (fFloatValue2 < 1.0f) {
                            if (iIntValue == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult(false);
                                return;
                            } else if (iIntValue == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult(false);
                                return;
                            }
                        }
                        if (iIntValue == 162) {
                            if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) || HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(false);
                                return;
                            }
                            int iIntValue2 = -1;
                            if (obj != null) {
                                try {
                                    iIntValue2 = ((Integer) XposedHelpers.callMethod(obj, "getActualCameraId", new Object[0])).intValue();
                                } catch (Throwable th18) {
                                }
                            }
                            Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass14, "V", new Object[0]);
                            int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                            int iIntValue4 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                            if (fFloatValue2 < 1.0f || fFloatValue2 >= 4.99f) {
                                if (fFloatValue2 >= 4.99f && iIntValue2 == iIntValue4) {
                                    methodHookParam.setResult(false);
                                    return;
                                }
                                return;
                            }
                            if (iIntValue2 == iIntValue3 || (fFloatValue >= 1.0f && fFloatValue < 4.99f && iIntValue2 != iIntValue4)) {
                                methodHookParam.setResult(false);
                            }
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!HookEntry.sIsAnimatingZoom && !((Boolean) methodHookParam.getResult()).booleanValue()) {
                            float fFloatValue = ((Float) methodHookParam.args[1]).floatValue();
                            Object obj = methodHookParam.args[2];
                            int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                            if ((intField == 162 || intField == 175) && obj != null) {
                                if (intField != 162 || (!HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) && !HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader))) {
                                    int iIntValue = ((Integer) XposedHelpers.callMethod(obj, "getActualCameraId", new Object[0])).intValue();
                                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass14, "V", new Object[0]);
                                    int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                                    int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                                    if (iIntValue == iIntValue3 && fFloatValue >= 1.0f && fFloatValue < 4.99f) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5C: Forcing switch from 5x tele back to 1x/2x main lens (to=" + fFloatValue + ")");
                                        XposedHelpers.callStaticMethod(clsFindClass12, "U8", new Object[]{obj, false});
                                        methodHookParam.setResult(true);
                                    } else if (iIntValue == iIntValue2 && fFloatValue >= 4.99f && iIntValue3 != -1) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5C: Forcing switch from main lens to 5x tele lens (to=" + fFloatValue + ")");
                                        XposedHelpers.callStaticMethod(clsFindClass12, "U8", new Object[]{obj, false});
                                        methodHookParam.setResult(true);
                                    }
                                }
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Bug 5C: Hooked k9.l.G7 successfully");
            } catch (Throwable th17) {
                XposedBridge.log("[KlimtCameraFix] Bug 5C failed (k9.l.G7): " + th17);
            }
            try {
                final Class clsFindClass15 = XposedHelpers.findClass("k9.k", loadPackageParam.classLoader);
                Class clsFindClass16 = XposedHelpers.findClass("l9.L", loadPackageParam.classLoader);
                final Class clsFindClass17 = XposedHelpers.findClass("x6.e", loadPackageParam.classLoader);
                XC_MethodHook xC_MethodHook2 = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.39
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object moduleFromZoomMgr;
                        if (HookEntry.sIsAnimatingZoom) {
                            methodHookParam.setResult(false);
                            return;
                        }
                        int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                        float fFloatValue = ((Float) methodHookParam.args[1]).floatValue();
                        float fFloatValue2 = ((Float) methodHookParam.args[2]).floatValue();
                        if (fFloatValue2 < 1.0f) {
                            if (intField == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult(false);
                                return;
                            } else if (intField == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult(false);
                                return;
                            }
                        }
                        if (intField == 163 && (((fFloatValue2 < 2.0f && fFloatValue >= 2.0f) || (fFloatValue < 2.0f && fFloatValue2 >= 2.0f)) && (moduleFromZoomMgr = HookEntry.getModuleFromZoomMgr(methodHookParam.thisObject)) != null)) {
                            try {
                                if (((Integer) XposedHelpers.callMethod(moduleFromZoomMgr, "getActualCameraId", new Object[0])).intValue() == ((Integer) XposedHelpers.callMethod(XposedHelpers.callStaticMethod(clsFindClass17, "V", new Object[0]), "w", new Object[0])).intValue()) {
                                    methodHookParam.setResult(false);
                                    return;
                                }
                            } catch (Throwable th18) {
                            }
                        }
                        if (intField == 162) {
                            if (HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(false);
                                return;
                            }
                            Object moduleFromZoomMgr2 = HookEntry.getModuleFromZoomMgr(methodHookParam.thisObject);
                            int iIntValue = -1;
                            if (moduleFromZoomMgr2 != null) {
                                try {
                                    iIntValue = ((Integer) XposedHelpers.callMethod(moduleFromZoomMgr2, "getActualCameraId", new Object[0])).intValue();
                                } catch (Throwable th19) {
                                }
                            }
                            Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass17, "V", new Object[0]);
                            int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                            int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                            if (fFloatValue2 >= 1.0f && fFloatValue2 < 4.99f && (iIntValue == iIntValue2 || (fFloatValue >= 1.0f && fFloatValue < 4.99f && iIntValue != iIntValue3))) {
                                methodHookParam.setResult(false);
                            } else if (fFloatValue2 >= 4.99f && iIntValue == iIntValue3 && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(false);
                            }
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!HookEntry.sIsAnimatingZoom && !((Boolean) methodHookParam.getResult()).booleanValue()) {
                            int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                            if (intField == 162 || intField == 175) {
                                if (intField != 162 || !HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                    float fFloatValue = ((Float) methodHookParam.args[2]).floatValue();
                                    Object moduleFromZoomMgr = HookEntry.getModuleFromZoomMgr(methodHookParam.thisObject);
                                    if (moduleFromZoomMgr != null) {
                                        int iIntValue = ((Integer) XposedHelpers.callMethod(moduleFromZoomMgr, "getActualCameraId", new Object[0])).intValue();
                                        Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass17, "V", new Object[0]);
                                        int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                                        int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                                        if (iIntValue == iIntValue3 && fFloatValue < 4.99f) {
                                            if (intField != 162 || fFloatValue >= 1.0f || !HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                                XposedBridge.log("[KlimtCameraFix] Bug 5D: O8 returned false on tele (" + iIntValue3 + ") at to=" + fFloatValue + ", forcing V8 lens switch!");
                                                XposedHelpers.callStaticMethod(clsFindClass15, "U8", new Object[]{moduleFromZoomMgr, false});
                                                methodHookParam.setResult(true);
                                                return;
                                            }
                                            return;
                                        }
                                        if (iIntValue != iIntValue2 || fFloatValue < 4.99f || iIntValue3 == -1) {
                                            return;
                                        }
                                        if (intField != 162 || !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                            XposedBridge.log("[KlimtCameraFix] Bug 5D: O8 returned false on main (" + iIntValue2 + ") at to=" + fFloatValue + ", forcing V8 lens switch!");
                                            XposedHelpers.callStaticMethod(clsFindClass15, "U8", new Object[]{moduleFromZoomMgr, false});
                                            methodHookParam.setResult(true);
                                        }
                                    }
                                }
                            }
                        }
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass15, "N8", new Object[]{Integer.TYPE, Float.TYPE, Float.TYPE, xC_MethodHook2});
                XposedHelpers.findAndHookMethod(clsFindClass16, "N8", new Object[]{Integer.TYPE, Float.TYPE, Float.TYPE, xC_MethodHook2});
                XposedBridge.log("[KlimtCameraFix] Bug 5D: Hooked k9.l.O8 and l9.N.O8 successfully");
            } catch (Throwable th18) {
                XposedBridge.log("[KlimtCameraFix] Bug 5D failed (O8): " + th18);
            }
            try {
                Class clsFindClass18 = XposedHelpers.findClass("C2.c", loadPackageParam.classLoader);
                final Class clsFindClass19 = XposedHelpers.findClass("com.android.camera.data.data.j", loadPackageParam.classLoader);
                final Class clsFindClass20 = XposedHelpers.findClass("x6.e", loadPackageParam.classLoader);
                XC_MethodHook xC_MethodHook3 = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.40
                    /* JADX WARN: Code duplicated, block: B:131:0x03ed A[PHI: r0
                      0x03ed: PHI (r0v58 float) = (r0v57 float), (r0v63 float), (r0v63 float), (r0v57 float) binds: [B:28:0x00f4, B:52:0x01e1, B:53:0x01e3, B:31:0x0101] A[DONT_GENERATE, DONT_INLINE]] */
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float f;
                        Object obj;
                        Object obj2;
                        Object objCallMethod;
                        int iIntValue;
                        int iIntValue2 = ((Integer) methodHookParam.args[0]).intValue();
                        int iIntValue3 = ((Integer) methodHookParam.args[1]).intValue();
                        if (iIntValue2 == 0) {
                            Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass20, "V", new Object[0]);
                            int iIntValue4 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                            int iIntValue5 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                            int iIntValue6 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "l", new Object[0])).intValue();
                            int iIntValue7 = ((Integer) methodHookParam.getResult()).intValue();
                            if (iIntValue3 == 162) {
                                float fFloatValue = ((Float) XposedHelpers.callStaticMethod(clsFindClass19, "O", new Object[]{162})).floatValue();
                                boolean zIsRestrictedVideoMode = HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader);
                                if (zIsRestrictedVideoMode) {
                                    boolean unused = HookEntry.sWasRestrictedVideoMode = true;
                                    f = fFloatValue;
                                } else if (HookEntry.sWasRestrictedVideoMode) {
                                    boolean unused2 = HookEntry.sWasRestrictedVideoMode = false;
                                    if (fFloatValue >= 4.99f || iIntValue7 == iIntValue5) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5E: Switching from 4K60/60fps telephoto (zoom=" + fFloatValue + ") to 30fps -> resetting zoom to 1.0x and main lens");
                                        boolean unused3 = HookEntry.sPendingVideo1xReset = true;
                                        fFloatValue = 1.0f;
                                        float unused4 = HookEntry.sLastZoomValue = 1.0f;
                                        try {
                                            XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.E", loadPackageParam.classLoader), "F0", new Object[]{162, false});
                                        } catch (Throwable th19) {
                                        }
                                        try {
                                            Object objCallStaticMethod2 = XposedHelpers.callStaticMethod(XposedHelpers.findClass("h2.a", loadPackageParam.classLoader), "j", new Object[0]);
                                            if (objCallStaticMethod2 != null && (objCallMethod = XposedHelpers.callMethod(objCallStaticMethod2, "x", new Object[]{XposedHelpers.findClass("w2.v0", loadPackageParam.classLoader)})) != null) {
                                                XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{162, "1.0"});
                                            }
                                            if (HookEntry.sLastZoomManager != null && (obj2 = HookEntry.sLastZoomManager.get()) != null) {
                                                XposedHelpers.setFloatField(obj2, "l", 1.0f);
                                            }
                                            if (HookEntry.sLastWObj != null && (obj = HookEntry.sLastWObj.get()) != null) {
                                                XposedHelpers.setFloatField(obj, "l", 1.0f);
                                                Object objectField = XposedHelpers.getObjectField(obj, "j");
                                                if (objectField != null) {
                                                    XposedHelpers.setFloatField(objectField, "p", 1.0f);
                                                }
                                            }
                                        } catch (Throwable th20) {
                                        }
                                        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: dev.openklimt.HookEntry.40.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                if (HookEntry.sPendingVideo1xReset) {
                                                    boolean unused5 = HookEntry.sPendingVideo1xReset = false;
                                                    boolean unused6 = HookEntry.sIsFinalizingZoom = true;
                                                    try {
                                                        Object obj3 = HookEntry.sLastWObj != null ? HookEntry.sLastWObj.get() : null;
                                                        if (obj3 != null && XposedHelpers.getIntField(obj3, "mCurrentMode") == 162) {
                                                            XposedHelpers.setFloatField(obj3, "l", 1.0f);
                                                            Object objectField2 = XposedHelpers.getObjectField(obj3, "j");
                                                            if (objectField2 != null) {
                                                                XposedHelpers.setFloatField(objectField2, "p", 1.0f);
                                                            }
                                                            XposedHelpers.callStaticMethod(XposedHelpers.findClass("I4.c0", loadPackageParam.classLoader), "mt", new Object[]{Float.valueOf(1.0f), 0});
                                                            XposedHelpers.callMethod(obj3, "xd", new Object[]{0});
                                                            XposedHelpers.callMethod(obj3, "At", new Object[]{0, false});
                                                        }
                                                        Object obj4 = HookEntry.sLastZoomManager != null ? HookEntry.sLastZoomManager.get() : null;
                                                        if (obj4 != null) {
                                                            XposedHelpers.setFloatField(obj4, "l", 1.0f);
                                                            XposedHelpers.callMethod(obj4, "setZoomRatio", new Object[]{Float.valueOf(1.0f)});
                                                            XposedHelpers.callMethod(obj4, "h0", new Object[0]);
                                                        }
                                                        boolean unused7 = HookEntry.sIsFinalizingZoom = false;
                                                    } catch (Throwable th21) {
                                                        boolean unused8 = HookEntry.sIsFinalizingZoom = false;
                                                        throw th21;
                                                    }
                                                }
                                            }
                                        }, 200L);
                                        if (iIntValue4 == -1 || iIntValue7 != iIntValue5) {
                                            f = fFloatValue;
                                        } else {
                                            methodHookParam.setResult(Integer.valueOf(iIntValue4));
                                            f = 1.0f;
                                            iIntValue7 = iIntValue4;
                                        }
                                    } else {
                                        f = fFloatValue;
                                    }
                                } else {
                                    f = fFloatValue;
                                }
                                int iIntValue8 = -1;
                                iIntValue8 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "i", new Object[0])).intValue();
                                try {
                                    iIntValue = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "w", new Object[0])).intValue();
                                } catch (Throwable th21) {
                                    iIntValue = -1;
                                }
                                boolean z = (iIntValue8 != -1 && iIntValue7 == iIntValue8) || (iIntValue != -1 && iIntValue7 == iIntValue);
                                if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                    if (iIntValue4 != -1 && iIntValue7 != iIntValue4) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5E: 120fps main-only mode -> overriding ActualOpenCameraId from (" + iIntValue7 + ") to main (" + iIntValue4 + ")");
                                        methodHookParam.setResult(Integer.valueOf(iIntValue4));
                                        return;
                                    }
                                    return;
                                }
                                if (HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                    if (HookEntry.sRecordingLensGroup == 0) {
                                        iIntValue4 = iIntValue6;
                                    } else if (HookEntry.sRecordingLensGroup == 2) {
                                        iIntValue4 = iIntValue5;
                                    }
                                    if (iIntValue4 != -1 && iIntValue7 != iIntValue4) {
                                        methodHookParam.setResult(Integer.valueOf(iIntValue4));
                                        return;
                                    }
                                    return;
                                }
                                if (zIsRestrictedVideoMode || !z) {
                                    if (f >= 1.0f && f < 4.99f && iIntValue7 == iIntValue5 && iIntValue4 != -1) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5E: Overriding ActualOpenCameraId from tele (" + iIntValue5 + ") to main (" + iIntValue4 + ") at zoom=" + f);
                                        methodHookParam.setResult(Integer.valueOf(iIntValue4));
                                    } else if (f < 1.0f && !zIsRestrictedVideoMode && iIntValue7 != iIntValue6 && iIntValue6 != -1) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5E: Overriding ActualOpenCameraId from (" + iIntValue7 + ") to uw (" + iIntValue6 + ") at zoom=" + f);
                                        methodHookParam.setResult(Integer.valueOf(iIntValue6));
                                    } else if (f >= 4.99f && iIntValue7 != iIntValue5 && iIntValue5 != -1) {
                                        XposedBridge.log("[KlimtCameraFix] Bug 5E: Overriding ActualOpenCameraId from (" + iIntValue7 + ") to tele (" + iIntValue5 + ") at zoom=" + f);
                                        methodHookParam.setResult(Integer.valueOf(iIntValue5));
                                    }
                                }
                                if ((iIntValue7 == iIntValue6 || f < 1.0f) && zIsRestrictedVideoMode) {
                                    HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                    if (iIntValue4 != -1) {
                                        methodHookParam.setResult(Integer.valueOf(iIntValue4));
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            if (iIntValue3 != 175) {
                                if (iIntValue3 == 180) {
                                    float fFloatValue2 = ((Float) XposedHelpers.callStaticMethod(clsFindClass19, "O", new Object[]{180})).floatValue();
                                    if ((iIntValue7 == iIntValue6 || fFloatValue2 < 1.0f) && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                        HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                        if (iIntValue4 != -1) {
                                            methodHookParam.setResult(Integer.valueOf(iIntValue4));
                                            return;
                                        }
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            float fFloatValue3 = ((Float) XposedHelpers.callStaticMethod(clsFindClass19, "O", new Object[]{175})).floatValue();
                            if (fFloatValue3 >= 4.99f && iIntValue5 != -1 && iIntValue7 != iIntValue5) {
                                XposedBridge.log("[KlimtCameraFix] Bug 5E: Ultra HD 5x -> overriding ActualOpenCameraId from (" + iIntValue7 + ") to tele (" + iIntValue5 + ")");
                                methodHookParam.setResult(Integer.valueOf(iIntValue5));
                            } else if (fFloatValue3 < 4.99f && iIntValue4 != -1 && iIntValue7 != iIntValue4) {
                                XposedBridge.log("[KlimtCameraFix] Bug 5E: Ultra HD 1x -> overriding ActualOpenCameraId from (" + iIntValue7 + ") to main (" + iIntValue4 + ")");
                                methodHookParam.setResult(Integer.valueOf(iIntValue4));
                            }
                        }
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass18, "c", new Object[]{Integer.TYPE, Integer.TYPE, Boolean.TYPE, xC_MethodHook3});
                XposedHelpers.findAndHookMethod(clsFindClass18, "m", new Object[]{Integer.TYPE, Integer.TYPE, Boolean.TYPE, xC_MethodHook3});
                XposedBridge.log("[KlimtCameraFix] Bug 5E: Hooked C2.c.c and C2.c.m (ActualOpenCameraId) successfully");
            } catch (Throwable th19) {
                XposedBridge.log("[KlimtCameraFix] Bug 5E failed (C2.c): " + th19);
            }
            try {
                final Class clsB0Check = XposedHelpers.findClass("s2.B0", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.camera.data.data.c", loadPackageParam.classLoader), "setComponentValue", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.41
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!clsB0Check.isInstance(methodHookParam.thisObject)) {
                            return;
                        }
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        String str2 = (String) methodHookParam.args[1];
                        if ((iIntValue == 180 || iIntValue == 167) && "ultra".equals(str2) && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                            HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                            methodHookParam.args[1] = "wide";
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!clsB0Check.isInstance(methodHookParam.thisObject)) {
                            return;
                        }
                        HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked s2.B0 (Pro Mode lens selector) successfully");
            } catch (Throwable th20) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking s2.B0: " + th20);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.xiaomi.camera.features.zoom.ui.view.toggle.a", loadPackageParam.classLoader), "onClick", new Object[]{View.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.42
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int iIndexOfChild;
                        float[] fArr;
                        float f;
                        View view = (View) methodHookParam.args[0];
                        Object obj = methodHookParam.thisObject;
                        Object objectField = XposedHelpers.getObjectField(obj, "a");
                        if (!(objectField instanceof ViewGroup)) {
                            iIndexOfChild = -1;
                        } else {
                            iIndexOfChild = ((ViewGroup) objectField).indexOfChild(view);
                        }
                        Object objectField2 = XposedHelpers.getObjectField(obj, "b");
                        if (objectField2 != null) {
                            try {
                                fArr = (float[]) XposedHelpers.callMethod(objectField2, "getZoomArray", new Object[0]);
                            } catch (Throwable th21) {
                                fArr = null;
                            }
                        } else {
                            fArr = null;
                        }
                        if (fArr != null && iIndexOfChild >= 0 && iIndexOfChild < fArr.length) {
                            f = fArr[iIndexOfChild];
                        } else {
                            f = iIndexOfChild == 0 ? 0.6f : 1.0f;
                        }
                        if (f < 1.0f) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked com.xiaomi.camera.features.zoom.ui.view.toggle.a.onClick successfully");
            } catch (Throwable th21) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking zoom.ui.view.toggle.a: " + th21);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.xiaomi.camera.features.zoom.ui.view.toggle.ZoomIndexButtonsLayout", loadPackageParam.classLoader), "onClick", new Object[]{View.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.43
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue;
                        try {
                            Object tag = ((View) methodHookParam.args[0]).getTag();
                            if (tag != null) {
                                Object objectField = XposedHelpers.getObjectField(tag, "b");
                                fFloatValue = objectField instanceof Number ? ((Number) objectField).floatValue() : 1.0f;
                            } else {
                                fFloatValue = 1.0f;
                            }
                        } catch (Throwable th22) {
                            fFloatValue = 1.0f;
                        }
                        if (fFloatValue < 1.0f) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked ZoomIndexButtonsLayout.onClick successfully");
            } catch (Throwable th22) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking ZoomIndexButtonsLayout: " + th22);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.camera.ui.zoom.ZoomRatioToggleView", loadPackageParam.classLoader), "onClick", new Object[]{View.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.44
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue;
                        View view = (View) methodHookParam.args[0];
                        ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                        int iIndexOfChild = viewGroup.indexOfChild(view);
                        try {
                            fFloatValue = ((Float) XposedHelpers.callMethod(viewGroup, "l", new Object[]{Integer.valueOf(XposedHelpers.getIntField(viewGroup, "q")), Integer.valueOf(iIndexOfChild), Boolean.valueOf(XposedHelpers.getBooleanField(viewGroup, "a")), false})).floatValue();
                        } catch (Throwable th23) {
                            fFloatValue = iIndexOfChild == 0 ? 0.6f : 1.0f;
                        }
                        if (HookEntry.isAdd10xButtonEnabled() && Math.abs(fFloatValue - 5.0f) < 0.05f) {
                            try {
                                int intField = XposedHelpers.getIntField(viewGroup, "q");
                                float floatField = XposedHelpers.getFloatField(viewGroup, "p");
                                if (intField == 163 && Math.abs(floatField - 5.0f) < 0.05f) {
                                    methodHookParam.setResult((Object) null);
                                    return;
                                }
                            } catch (Throwable th24) {
                            }
                        }
                        if (fFloatValue < 1.0f) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                                return;
                            }
                        }
                        try {
                            Object objectField = XposedHelpers.getObjectField(viewGroup, "o0");
                            if (objectField instanceof ValueAnimator) {
                                ValueAnimator valueAnimator = (ValueAnimator) objectField;
                                if (valueAnimator.isRunning()) {
                                    valueAnimator.end();
                                }
                            }
                        } catch (Throwable th25) {
                        }
                        try {
                            if (((Boolean) XposedHelpers.callMethod(viewGroup, "x", new Object[0])).booleanValue()) {
                                XposedHelpers.callMethod(viewGroup, "J", new Object[0]);
                            }
                        } catch (Throwable th26) {
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked legacy ZoomRatioToggleView.onClick successfully");
            } catch (Throwable th23) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking legacy ZoomRatioToggleView: " + th23);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.camera.data.data.j", loadPackageParam.classLoader), "V", new Object[]{Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.45
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isAdd10xButtonEnabled()) {
                            int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                            if (iIntValue == 163 || iIntValue == 162) {
                                if (iIntValue == 162 && HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                    methodHookParam.setResult(new float[]{1.0f, 2.5f, 5.0f});
                                    return;
                                }
                                if (iIntValue == 162 && HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                    if (HookEntry.sRecordingLensGroup != 0) {
                                        if (HookEntry.sRecordingLensGroup == 2) {
                                            methodHookParam.setResult(new float[]{5.0f, 10.0f});
                                            return;
                                        } else {
                                            methodHookParam.setResult(new float[]{1.0f, 2.0f, 3.0f});
                                            return;
                                        }
                                    }
                                    methodHookParam.setResult(new float[]{0.6f, 1.2f});
                                    return;
                                }
                                Object result = methodHookParam.getResult();
                                if (result instanceof float[]) {
                                    float[] fArr = (float[]) result;
                                    if (fArr.length >= 2) {
                                        int length = fArr.length;
                                        float[] fArr2 = (float[]) fArr.clone();
                                        boolean z = false;
                                        boolean z2 = false;
                                        boolean z3 = false;
                                        for (int i = 0; i < fArr2.length; i++) {
                                            if (Math.abs(fArr2[i] - 2.0f) < 0.05f) {
                                                fArr2[i] = 2.5f;
                                                z = true;
                                            }
                                            if (Math.abs(fArr2[i] - 5.0f) < 0.1f) {
                                                length = i + 1;
                                                z3 = true;
                                            }
                                            if (Math.abs(fArr2[i] - 10.0f) < 0.1f) {
                                                z2 = true;
                                            }
                                        }
                                        if (z3 && !z2) {
                                            float[] fArr3 = new float[fArr2.length + 1];
                                            for (int i2 = 0; i2 < length; i2++) {
                                                fArr3[i2] = fArr2[i2];
                                            }
                                            fArr3[length] = 10.0f;
                                            while (length < fArr2.length) {
                                                fArr3[length + 1] = fArr2[length];
                                                length++;
                                            }
                                            methodHookParam.setResult(fArr3);
                                            return;
                                        }
                                        if (z) {
                                            methodHookParam.setResult(fArr2);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked j.V() for dedicated 10x button successfully");
            } catch (Throwable th24) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking j.V() for 10x button: " + th24);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.camera.ui.zoom.ZoomRatioToggleView", loadPackageParam.classLoader), "t", new Object[]{float[].class, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.46
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isAdd10xButtonEnabled()) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                methodHookParam.args[2] = Boolean.FALSE;
                                methodHookParam.args[3] = Boolean.FALSE;
                                methodHookParam.args[0] = new float[]{1.0f, 2.5f, 5.0f};
                            } else if (currentCameraMode == 162 && HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                methodHookParam.args[2] = Boolean.FALSE;
                                methodHookParam.args[3] = Boolean.FALSE;
                                if (HookEntry.sRecordingLensGroup != 0) {
                                    if (HookEntry.sRecordingLensGroup == 2) {
                                        methodHookParam.args[0] = new float[]{5.0f, 10.0f};
                                        return;
                                    } else {
                                        methodHookParam.args[0] = new float[]{1.0f, 2.0f, 3.0f};
                                        return;
                                    }
                                }
                                methodHookParam.args[0] = new float[]{0.6f, 1.2f};
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked ZoomRatioToggleView.t() for 4k120/8k30 buttons successfully");
            } catch (Throwable th25) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking ZoomRatioToggleView.t(): " + th25);
            }
            try {
                final Class clsFindClass21 = XposedHelpers.findClass("com.android.camera.ui.zoom.ZoomRatioToggleView$f", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("I4.e0", loadPackageParam.classLoader), "a", new Object[]{Integer.TYPE, Boolean.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.47
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isAdd10xButtonEnabled() && ((Integer) methodHookParam.args[0]).intValue() == 162) {
                            if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) || HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(XposedHelpers.newInstance(clsFindClass21, new Object[]{1, 1, false, true}));
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked I4.Y.a() for 4k120/8k30 ZoomViewSpec successfully");
                try {
                    Class clsFindClassIfExists = XposedHelpers.findClassIfExists("com.android.camera.module.VideoBase", loadPackageParam.classLoader);
                    if (clsFindClassIfExists != null) {
                        XposedBridge.hookAllMethods(clsFindClassIfExists, "startVideoRecording", new XC_MethodHook() { // from class: dev.openklimt.HookEntry.48
                            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                                int lensGroupForZoom;
                                boolean unused = HookEntry.sIsVideoRecording = true;
                                try {
                                    int iIntValue = ((Integer) XposedHelpers.callMethod(methodHookParam.thisObject, "getActualCameraId", new Object[0])).intValue();
                                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(XposedHelpers.findClass("x6.e", loadPackageParam.classLoader), "V", new Object[0]);
                                    int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "g", new Object[0])).intValue();
                                    int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "l", new Object[0])).intValue();
                                    int iIntValue4 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod, "s", new Object[0])).intValue();
                                    if (iIntValue == iIntValue3) {
                                        lensGroupForZoom = 0;
                                    } else if (iIntValue == iIntValue4) {
                                        lensGroupForZoom = 2;
                                    } else {
                                        lensGroupForZoom = iIntValue == iIntValue2 ? 1 : -1;
                                    }
                                } catch (Throwable th26) {
                                    lensGroupForZoom = -1;
                                }
                                if (lensGroupForZoom == -1) {
                                    lensGroupForZoom = HookEntry.getLensGroupForZoom(HookEntry.sLastZoomValue);
                                }
                                int unused2 = HookEntry.sRecordingLensGroup = lensGroupForZoom;
                                XposedBridge.log("[KlimtCameraFix] Video recording started: locked lensGroup=" + lensGroupForZoom);
                            }
                        });
                        XC_MethodHook xC_MethodHook4 = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.49
                            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                                if (HookEntry.sIsVideoRecording) {
                                    boolean unused = HookEntry.sIsVideoRecording = false;
                                    int unused2 = HookEntry.sRecordingLensGroup = -1;
                                }
                            }
                        };
                        XposedBridge.hookAllMethods(clsFindClassIfExists, "stopVideoRecording", xC_MethodHook4);
                        XposedBridge.hookAllMethods(clsFindClassIfExists, "onPause", xC_MethodHook4);
                    }
                } catch (Throwable th26) {
                }
            } catch (Throwable th27) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking I4.Y.a(): " + th27);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.camera.ui.zoom.ZoomIndexButtonsLayout", loadPackageParam.classLoader), "onClick", new Object[]{View.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.50
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                        if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                            HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                            methodHookParam.setResult((Object) null);
                        } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                            HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                            methodHookParam.setResult((Object) null);
                        }
                    }
                }});
            } catch (Throwable th28) {
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Fl.v", loadPackageParam.classLoader), "b", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.51
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Float) methodHookParam.args[0]).floatValue() < 1.0f) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked Fl.u.b successfully");
            } catch (Throwable th29) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Fl.u.b: " + th29);
            }
            try {
                XposedHelpers.findAndHookMethod(Activity.class, "onResume", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.52
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (methodHookParam.thisObject instanceof Activity) {
                            WeakReference unused = HookEntry.sCameraActivity = new WeakReference((Activity) methodHookParam.thisObject);
                        }
                    }
                }});
            } catch (Throwable th30) {
            }
            try {
                Class clsFindClass22 = XposedHelpers.findClass("k9.k", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass22, "E0", new Object[]{Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.53
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        WeakReference unused = HookEntry.sLastZoomManager = new WeakReference(methodHookParam.thisObject);
                        if (((Float) methodHookParam.args[0]).floatValue() < 1.0f) {
                            int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                            if (intField == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult(false);
                            } else if (intField == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult(false);
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass22, "H9", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.54
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.sIsAnimatingZoom) {
                            methodHookParam.setResult((Object) null);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass22, "setZoomRatio", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.55
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        WeakReference unused = HookEntry.sLastZoomManager = new WeakReference(methodHookParam.thisObject);
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        if (fFloatValue < 1.0f) {
                            int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                            if (intField == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                methodHookParam.setResult((Object) null);
                                return;
                            } else if (intField == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                methodHookParam.setResult((Object) null);
                                return;
                            }
                        }
                        if (!HookEntry.sIsAnimatingZoom && fFloatValue > 0.0f) {
                            float unused2 = HookEntry.sLastZoomValue = fFloatValue;
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked k9.l.E0, I9, and setZoomRatio successfully");
            } catch (Throwable th31) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking k9.l.E0: " + th31);
            }
            try {
                final Class clsFindClass23 = XposedHelpers.findClass("I4.c0", loadPackageParam.classLoader);
                XposedHelpers.findClass("I4.c0$c", loadPackageParam.classLoader);
                final Class clsFindClass24 = XposedHelpers.findClass("h2.a", loadPackageParam.classLoader);
                final WeakReference[] weakReferenceArr = {null};
                XposedHelpers.findAndHookMethod(clsFindClass23, "initView", new Object[]{View.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.56
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        weakReferenceArr[0] = new WeakReference(methodHookParam.thisObject);
                        WeakReference unused = HookEntry.sLastWObj = weakReferenceArr[0];
                    }
                }});
                try {
                    XposedHelpers.findAndHookMethod(clsFindClass23, "lt", new Object[]{XposedHelpers.findClass("com.android.camera.ui.zoom.ZoomRatioToggleView$f", loadPackageParam.classLoader), Boolean.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.57
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                            Object objCallMethod;
                            Object obj = methodHookParam.thisObject;
                            weakReferenceArr[0] = new WeakReference(obj);
                            WeakReference unused = HookEntry.sLastWObj = weakReferenceArr[0];
                            if (HookEntry.sPendingVideo1xReset && XposedHelpers.getIntField(obj, "mCurrentMode") == 162) {
                                XposedHelpers.setFloatField(obj, "l", 1.0f);
                                try {
                                    Object objectField = XposedHelpers.getObjectField(obj, "j");
                                    if (objectField != null) {
                                        XposedHelpers.setFloatField(objectField, "p", 1.0f);
                                    }
                                } catch (Throwable th32) {
                                }
                                try {
                                    XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.camera.data.data.E", loadPackageParam.classLoader), "F0", new Object[]{162, false});
                                } catch (Throwable th33) {
                                }
                                try {
                                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass24, "j", new Object[0]);
                                    if (objCallStaticMethod != null && (objCallMethod = XposedHelpers.callMethod(objCallStaticMethod, "x", new Object[]{XposedHelpers.findClass("w2.v0", loadPackageParam.classLoader)})) != null) {
                                        XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{162, "1.0"});
                                    }
                                } catch (Throwable th34) {
                                }
                            }
                        }

                        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                            Object obj;
                            Object obj2 = methodHookParam.thisObject;
                            if (HookEntry.sPendingVideo1xReset && XposedHelpers.getIntField(obj2, "mCurrentMode") == 162) {
                                boolean unused = HookEntry.sPendingVideo1xReset = false;
                                boolean unused2 = HookEntry.sIsFinalizingZoom = true;
                                try {
                                    XposedHelpers.setFloatField(obj2, "l", 1.0f);
                                    Object objectField = XposedHelpers.getObjectField(obj2, "j");
                                    if (objectField != null) {
                                        XposedHelpers.setFloatField(objectField, "p", 1.0f);
                                    }
                                    XposedHelpers.callStaticMethod(clsFindClass23, "mt", new Object[]{Float.valueOf(1.0f), 0});
                                    if (HookEntry.sLastZoomManager != null) {
                                        obj = HookEntry.sLastZoomManager.get();
                                    } else {
                                        obj = null;
                                    }
                                    if (obj != null) {
                                        XposedHelpers.setFloatField(obj, "l", 1.0f);
                                        XposedHelpers.callMethod(obj, "setZoomRatio", new Object[]{Float.valueOf(1.0f)});
                                        XposedHelpers.callMethod(obj, "h0", new Object[0]);
                                    }
                                    XposedHelpers.callMethod(obj2, "wd", new Object[]{0});
                                    XposedHelpers.callMethod(obj2, "xt", new Object[]{0, false});
                                } catch (Throwable th32) {
                                } finally {
                                    boolean unused3 = HookEntry.sIsFinalizingZoom = false;
                                }
                            }
                        }
                    }});
                } catch (Throwable th32) {
                }
                XposedHelpers.findAndHookMethod(clsFindClass23, "mt", new Object[]{Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.58
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!HookEntry.sIsAnimatingZoom && !HookEntry.sIsFinalizingZoom && HookEntry.isSmoothPreviewZoomEnabled()) {
                            float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                            int iIntValue = ((Integer) methodHookParam.args[1]).intValue();
                            if (fFloatValue > 0.0f) {
                                Object obj = weakReferenceArr[0] != null ? weakReferenceArr[0].get() : null;
                                if (obj == null) {
                                    XposedBridge.log("[KlimtCameraFix] I4.W.pt skip: lastWRef null, to=" + fFloatValue);
                                    return;
                                }
                                for (StackTraceElement stackTraceElement : Thread.currentThread().getStackTrace()) {
                                    String className = stackTraceElement.getClassName();
                                    if ("I4.W$b".equals(className) || "I4.W$e".equals(className) || className.startsWith("dev.openklimt.HookEntry")) {
                                        return;
                                    }
                                }
                                float floatField = -1.0f;
                                Object obj2 = HookEntry.sLastZoomManager != null ? HookEntry.sLastZoomManager.get() : null;
                                if (obj2 != null) {
                                    try {
                                        floatField = XposedHelpers.getFloatField(obj2, "l");
                                    } catch (Throwable th33) {
                                    }
                                }
                                if (floatField <= 0.0f) {
                                    try {
                                        floatField = XposedHelpers.getFloatField(obj, "l");
                                    } catch (Throwable th34) {
                                    }
                                }
                                if (floatField > 0.0f && Math.abs(fFloatValue - floatField) >= 0.05f) {
                                    try {
                                        XposedHelpers.setIntField(obj, "Q", iIntValue);
                                    } catch (Throwable th35) {
                                    }
                                    XposedHelpers.callMethod(obj, "pt", new Object[]{Float.valueOf(floatField), Float.valueOf(fFloatValue)});
                                    methodHookParam.setResult((Object) null);
                                }
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass23, "isInteractive", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.59
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!Boolean.TRUE.equals(methodHookParam.getResult())) {
                            Object obj = methodHookParam.thisObject;
                            if (XposedHelpers.getIntField(obj, "mCurrentMode") == 163 && ((Boolean) XposedHelpers.callMethod(obj, "isEnableClick", new Object[0])).booleanValue()) {
                                methodHookParam.setResult(Boolean.TRUE);
                            }
                        }
                    }
                }});
                XC_MethodHook xC_MethodHook5 = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.60
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        try {
                            Object objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "n");
                            if (objectField instanceof ValueAnimator) {
                                ValueAnimator valueAnimator = (ValueAnimator) objectField;
                                if (valueAnimator.isRunning()) {
                                    valueAnimator.cancel();
                                }
                            }
                        } catch (Throwable th33) {
                        }
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass23, "ft", new Object[]{Integer.TYPE, Integer.TYPE, xC_MethodHook5});
                XposedHelpers.findAndHookMethod(clsFindClass23, "lt", new Object[]{Float.TYPE, Integer.TYPE, xC_MethodHook5});
                XposedHelpers.findAndHookMethod(clsFindClass23, "qt", new Object[]{Float.TYPE, Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.61
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isSmoothPreviewZoomEnabled()) {
                            Object obj = methodHookParam.thisObject;
                            weakReferenceArr[0] = new WeakReference(obj);
                            float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                            int iIntValue = ((Integer) methodHookParam.args[1]).intValue();
                            float floatField = 1.0f;
                            try {
                                floatField = XposedHelpers.getFloatField(obj, "l");
                            } catch (Throwable th33) {
                            }
                            try {
                                XposedHelpers.setIntField(obj, "Q", iIntValue);
                            } catch (Throwable th34) {
                            }
                            XposedHelpers.callMethod(obj, "pt", new Object[]{Float.valueOf(floatField), Float.valueOf(fFloatValue)});
                            methodHookParam.setResult((Object) null);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass23, "pt", new Object[]{Float.TYPE, Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.62
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int intField;
                        boolean zBooleanValue;
                        final Object obj;
                        Object objCallMethod;
                        final Object obj2 = methodHookParam.thisObject;
                        weakReferenceArr[0] = new WeakReference(obj2);
                        final float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        final float fFloatValue2 = ((Float) methodHookParam.args[1]).floatValue();
                        try {
                            intField = XposedHelpers.getIntField(obj2, "mCurrentMode");
                        } catch (Throwable th33) {
                            intField = -1;
                        }
                        boolean zIsSmoothPreviewZoomEnabled = HookEntry.isSmoothPreviewZoomEnabled();
                        try {
                            Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass24, "g", new Object[0]);
                            zBooleanValue = objCallStaticMethod != null ? ((Boolean) XposedHelpers.callMethod(objCallStaticMethod, "O", new Object[0])).booleanValue() : false;
                        } catch (Throwable th34) {
                            zBooleanValue = false;
                        }
                        if (zIsSmoothPreviewZoomEnabled && fFloatValue2 > 0.0f && intField != 167 && intField != 180 && !zBooleanValue) {
                            try {
                                Object objectField = XposedHelpers.getObjectField(obj2, "m");
                                if (objectField instanceof ValueAnimator) {
                                    ValueAnimator valueAnimator = (ValueAnimator) objectField;
                                    if (valueAnimator.isRunning()) {
                                        valueAnimator.cancel();
                                    }
                                }
                            } catch (Throwable th35) {
                            }
                            if (HookEntry.sLastZoomManager != null) {
                                obj = HookEntry.sLastZoomManager.get();
                            } else {
                                obj = null;
                            }
                            float curZoom = fFloatValue;
                            if (obj != null) {
                                try {
                                    float floatField = XposedHelpers.getFloatField(obj, "l");
                                    if (floatField > 0.0f) {
                                        curZoom = floatField;
                                    }
                                } catch (Throwable th36) {
                                }
                            }
                            if (curZoom > 0.0f && Math.abs(fFloatValue2 - curZoom) >= 0.01f) {
                                if (obj != null) {
                                    try {
                                        Object moduleFromZoomMgr = HookEntry.getModuleFromZoomMgr(obj);
                                        if (moduleFromZoomMgr != null) {
                                            int iIntValue = ((Integer) XposedHelpers.callMethod(moduleFromZoomMgr, "getActualCameraId", new Object[0])).intValue();
                                            Object objCallStaticMethod2 = XposedHelpers.callStaticMethod(XposedHelpers.findClass("x6.e", loadPackageParam.classLoader), "V", new Object[0]);
                                            int iIntValue2 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod2, "w", new Object[0])).intValue();
                                            int iIntValue3 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod2, "g", new Object[0])).intValue();
                                            int iIntValue4 = ((Integer) XposedHelpers.callMethod(objCallStaticMethod2, "s", new Object[0])).intValue();
                                            if (iIntValue != iIntValue2 && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                                if (iIntValue == iIntValue4 && fFloatValue2 < 4.99f) {
                                                    return;
                                                }
                                                if (iIntValue == iIntValue3 && (fFloatValue2 < 1.0f || fFloatValue2 >= 4.99f)) {
                                                    return;
                                                }
                                            }
                                        }
                                    } catch (Throwable th37) {
                                    }
                                }
                                final float f = HookEntry.sZoomAnimOrigin > 0.0f ? HookEntry.sZoomAnimOrigin : fFloatValue;
                                float unused = HookEntry.sZoomAnimOrigin = f;
                                float unused2 = HookEntry.sAnimTargetZoom = fFloatValue2;
                                try {
                                    XposedHelpers.setFloatField(obj2, "l", fFloatValue2);
                                    Object objectField2 = XposedHelpers.getObjectField(obj2, "j");
                                    if (objectField2 != null) {
                                        XposedHelpers.setFloatField(objectField2, "p", fFloatValue2);
                                    }
                                    Object objCallStaticMethod3 = XposedHelpers.callStaticMethod(clsFindClass24, "j", new Object[0]);
                                    if (objCallStaticMethod3 != null && (objCallMethod = XposedHelpers.callMethod(objCallStaticMethod3, "x", new Object[]{XposedHelpers.findClass("w2.v0", loadPackageParam.classLoader)})) != null && ((Boolean) XposedHelpers.callMethod(objCallMethod, "isSupportMode", new Object[]{Integer.valueOf(intField)})).booleanValue()) {
                                        XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{Integer.valueOf(intField), String.valueOf(fFloatValue2)});
                                    }
                                } catch (Throwable th38) {
                                }
                                final int intField2 = XposedHelpers.getIntField(obj2, "Q");
                                final boolean[] zArr = {false};
                                final Class clsFindClassIfExists2 = XposedHelpers.findClassIfExists("com.android.camera.data.data.o", loadPackageParam.classLoader);
                                try {
                                    XposedHelpers.callStaticMethod(clsFindClass23, "dt", new Object[]{Boolean.TRUE});
                                    if (clsFindClassIfExists2 != null) {
                                        XposedHelpers.callStaticMethod(clsFindClassIfExists2, "c1", new Object[]{Float.valueOf(fFloatValue2)});
                                    }
                                } catch (Throwable th39) {
                                }
                                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                                valueAnimatorOfFloat.setDuration(HookEntry.getSmoothZoomDurationMs());
                                valueAnimatorOfFloat.setInterpolator(new PathInterpolator(0.22f, 0.0f, 0.2f, 1.0f));
                                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.HookEntry.62.1
                                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                                    public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                                        Object obj3;
                                        Object objCallMethod2;
                                        if (!zArr[0]) {
                                            float fFloatValue3 = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                                            if (fFloatValue3 < 0.995f) {
                                                float fPow = (float) (Math.pow(fFloatValue2 / fFloatValue, fFloatValue3) * ((double) fFloatValue));
                                                float unused3 = HookEntry.sLastZoomValue = fPow;
                                                boolean unused4 = HookEntry.sIsAnimatingZoom = true;
                                                try {
                                                    if (clsFindClassIfExists2 != null) {
                                                        XposedHelpers.callStaticMethod(clsFindClassIfExists2, "c1", new Object[]{Float.valueOf(fFloatValue2)});
                                                    }
                                                    if (HookEntry.sLastZoomManager != null) {
                                                        obj3 = HookEntry.sLastZoomManager.get();
                                                    } else {
                                                        obj3 = obj;
                                                    }
                                                    if (obj3 != null) {
                                                        XposedHelpers.setFloatField(obj3, "l", fPow);
                                                        XposedHelpers.callMethod(obj3, "h0", new Object[0]);
                                                        Object moduleFromZoomMgr2 = HookEntry.getModuleFromZoomMgr(obj3);
                                                        if (moduleFromZoomMgr2 != null && (objCallMethod2 = XposedHelpers.callMethod(moduleFromZoomMgr2, "getUserEventMgr", new Object[0])) != null) {
                                                            XposedHelpers.callMethod(objCallMethod2, "updatePreferenceInWorkThread", new Object[]{new int[]{24, 111, 112}});
                                                        }
                                                    } else {
                                                        XposedHelpers.callStaticMethod(clsFindClass23, "mt", new Object[]{Float.valueOf(fPow), Integer.valueOf(intField2)});
                                                    }
                                                    boolean unused5 = HookEntry.sIsAnimatingZoom = false;
                                                } catch (Throwable th40) {
                                                    boolean unused6 = HookEntry.sIsAnimatingZoom = false;
                                                    throw th40;
                                                }
                                            }
                                        }
                                    }
                                });
                                final Object obj3 = obj;
                                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.HookEntry.62.2
                                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                                    public void onAnimationCancel(Animator animator) {
                                        zArr[0] = true;
                                        try {
                                            XposedHelpers.callStaticMethod(clsFindClass23, "dt", new Object[]{Boolean.FALSE});
                                            if (clsFindClassIfExists2 != null) {
                                                XposedHelpers.callStaticMethod(clsFindClassIfExists2, "c1", new Object[]{Float.valueOf(0.0f)});
                                            }
                                        } catch (Throwable th40) {
                                        }
                                    }

                                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                                    public void onAnimationEnd(Animator animator) {
                                        Object obj4;
                                        if (!zArr[0]) {
                                            float unused3 = HookEntry.sLastZoomValue = fFloatValue2;
                                            boolean unused4 = HookEntry.sIsFinalizingZoom = true;
                                            try {
                                                if (HookEntry.sLastZoomManager != null) {
                                                    obj4 = HookEntry.sLastZoomManager.get();
                                                } else {
                                                    obj4 = obj3;
                                                }
                                                if (obj4 != null) {
                                                    XposedHelpers.setFloatField(obj4, "l", f);
                                                }
                                                XposedHelpers.callStaticMethod(clsFindClass23, "mt", new Object[]{Float.valueOf(fFloatValue2), Integer.valueOf(intField2)});
                                                XposedHelpers.callStaticMethod(clsFindClass23, "dt", new Object[]{Boolean.FALSE});
                                                if (clsFindClassIfExists2 != null) {
                                                    XposedHelpers.callStaticMethod(clsFindClassIfExists2, "c1", new Object[]{Float.valueOf(0.0f)});
                                                }
                                                XposedHelpers.setFloatField(obj2, "l", fFloatValue2);
                                                XposedHelpers.callMethod(obj2, "wd", new Object[]{Integer.valueOf(intField2)});
                                                XposedHelpers.callMethod(obj2, "xt", new Object[]{Integer.valueOf(intField2), Boolean.valueOf(((Boolean) XposedHelpers.callMethod(obj2, "Ys", new Object[0])).booleanValue())});
                                            } catch (Throwable th40) {
                                            } finally {
                                                boolean unused5 = HookEntry.sIsFinalizingZoom = false;
                                            }
                                            float unused6 = HookEntry.sZoomAnimOrigin = -1.0f;
                                            float unused7 = HookEntry.sAnimTargetZoom = -1.0f;
                                        }
                                    }
                                });
                                XposedHelpers.setObjectField(obj2, "m", valueAnimatorOfFloat);
                                ValueAnimator unused3 = HookEntry.sZoomAnimator = valueAnimatorOfFloat;
                                valueAnimatorOfFloat.start();
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked Vr.i splines + I4.W.Zs/tt/nt/st for native smooth zoom across all Photo & Video modes");
            } catch (Throwable th33) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking I4.W smooth zoom: " + th33);
            }
            try {
                Class clsFindClass25 = XposedHelpers.findClass("Ql.f", loadPackageParam.classLoader);
                Class clsFindClass26 = XposedHelpers.findClass("om.e", loadPackageParam.classLoader);
                final Class clsFindClass27 = XposedHelpers.findClass("Rl.a$h", loadPackageParam.classLoader);
                Class clsFindClass28 = XposedHelpers.findClass("Sl.h", loadPackageParam.classLoader);
                Class clsFindClass29 = XposedHelpers.findClass("qm.b", loadPackageParam.classLoader);
                final Class clsFindClass30 = XposedHelpers.findClass("pa.e$f", loadPackageParam.classLoader);
                final Class clsFindClass31 = XposedHelpers.findClass("pa.y", loadPackageParam.classLoader);
                XposedHelpers.findAndHookConstructor(clsFindClass25, new Object[]{XposedHelpers.findClass("Yw.D", loadPackageParam.classLoader), XposedHelpers.findClass("kh.a", loadPackageParam.classLoader), new XC_MethodHook() { // from class: dev.openklimt.HookEntry.63
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        WeakReference unused = HookEntry.sZoom2FeatureModelRef = new WeakReference(methodHookParam.thisObject);
                    }
                }});
                XposedHelpers.findAndHookConstructor(clsFindClass26, new Object[]{XposedHelpers.findClass("Yw.D", loadPackageParam.classLoader), XposedHelpers.findClass("kh.a", loadPackageParam.classLoader), new XC_MethodHook() { // from class: dev.openklimt.HookEntry.64
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        WeakReference unused = HookEntry.sZoomPanelFeatureModelRef = new WeakReference(methodHookParam.thisObject);
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass28, "a", new Object[]{Float.TYPE, Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.65
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj = methodHookParam.thisObject;
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        try {
                            XposedHelpers.setBooleanField(obj, "h", true);
                            XposedHelpers.callMethod(obj, "j", new Object[]{Float.valueOf(fFloatValue), Boolean.FALSE});
                        } catch (Throwable th34) {
                        }
                    }
                }});
                final ThreadLocal<Boolean> threadLocal = new ThreadLocal<Boolean>() { // from class: dev.openklimt.HookEntry.66
                    /* JADX INFO: Access modifiers changed from: protected */
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.lang.ThreadLocal
                    public Boolean initialValue() {
                        return Boolean.FALSE;
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass25, "l", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.67
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        HookEntry.cancelMviZoomAnimator();
                        final Object obj = methodHookParam.thisObject;
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        final Object objectField = XposedHelpers.getObjectField(obj, "h");
                        int intField = XposedHelpers.getIntField(XposedHelpers.getObjectField(obj, "b"), "g");
                        Object objCallMethod = XposedHelpers.callMethod(objectField, "g", new Object[0]);
                        int lensGroupForCapabilities = HookEntry.getLensGroupForCapabilities(XposedHelpers.getObjectField(objectField, "f"));
                        int lensGroupForZoom = HookEntry.getLensGroupForZoom(fFloatValue);
                        if (!Boolean.TRUE.equals(threadLocal.get()) && lensGroupForCapabilities != -1 && lensGroupForCapabilities == lensGroupForZoom) {
                            float floatField = XposedHelpers.getFloatField(XposedHelpers.callMethod(XposedHelpers.getObjectField(objectField, "c"), "getValue", new Object[0]), "c");
                            methodHookParam.setResult((Object) null);
                            if (HookEntry.isSmoothPreviewZoomEnabled() && Math.abs(fFloatValue - floatField) > 0.05f && !HookEntry.sZoomPanelDialDragging) {
                                HookEntry.startMviSmoothZoom(obj, objectField, floatField, fFloatValue, intField);
                                return;
                            } else {
                                XposedHelpers.callMethod(objectField, "b", new Object[]{Float.valueOf(fFloatValue), Integer.valueOf(intField)});
                                return;
                            }
                        }
                        try {
                            XposedHelpers.callMethod(objCallMethod, "o", new Object[]{Float.valueOf(fFloatValue)});
                        } catch (Throwable th34) {
                        }
                        long unused = HookEntry.sLastLensSwitchTime = SystemClock.uptimeMillis();
                        int unused2 = HookEntry.sLastRequestedLensGroup = lensGroupForZoom;
                        Handler mainHandler = HookEntry.getMainHandler();
                        if (mainHandler != null && !Boolean.TRUE.equals(threadLocal.get())) {
                            mainHandler.postDelayed(new Runnable() { // from class: dev.openklimt.HookEntry.67.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        if (((Boolean) XposedHelpers.callMethod(XposedHelpers.callMethod(objectField, "g", new Object[0]), "l", new Object[0])).booleanValue() && HookEntry.sMviZoomAnimator == null) {
                                            float floatField2 = XposedHelpers.getFloatField(XposedHelpers.callMethod(XposedHelpers.getObjectField(objectField, "c"), "getValue", new Object[0]), "c");
                                            int lensGroupForZoom2 = HookEntry.getLensGroupForZoom(floatField2);
                                            int lensGroupForCapabilities2 = HookEntry.getLensGroupForCapabilities(XposedHelpers.getObjectField(objectField, "f"));
                                            if (lensGroupForCapabilities2 != -1 && lensGroupForCapabilities2 != lensGroupForZoom2) {
                                                XposedBridge.log("[OpenKlimt] Retrying dropped lens switch: openGroup=" + lensGroupForCapabilities2 + " -> desiredGroup=" + lensGroupForZoom2 + " (ratio=" + floatField2 + ")");
                                                threadLocal.set(Boolean.TRUE);
                                                try {
                                                    XposedHelpers.callMethod(obj, "l", new Object[]{Float.valueOf(floatField2)});
                                                } finally {
                                                    threadLocal.set(Boolean.FALSE);
                                                }
                                            }
                                        }
                                    } catch (Throwable th35) {
                                    }
                                }
                            }, 420L);
                        }
                    }
                }});
                final ThreadLocal<Boolean> threadLocal2 = new ThreadLocal<Boolean>() { // from class: dev.openklimt.HookEntry.68
                    /* JADX INFO: Access modifiers changed from: protected */
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.lang.ThreadLocal
                    public Boolean initialValue() {
                        return Boolean.FALSE;
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass28, "b", new Object[]{Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.69
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        boolean z = false;
                        if (!Boolean.TRUE.equals(threadLocal2.get())) {
                            final Object obj = methodHookParam.thisObject;
                            final float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                            int iIntValue = ((Integer) methodHookParam.args[1]).intValue();
                            boolean zBooleanValue = ((Boolean) XposedHelpers.callMethod(XposedHelpers.callMethod(obj, "g", new Object[0]), "l", new Object[0])).booleanValue();
                            float floatField = XposedHelpers.getFloatField(XposedHelpers.callMethod(XposedHelpers.getObjectField(obj, "c"), "getValue", new Object[0]), "c");
                            Object obj2 = HookEntry.sZoom2FeatureModelRef != null ? HookEntry.sZoom2FeatureModelRef.get() : null;
                            boolean z2 = iIntValue == 162 && (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) || HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader));
                            if (zBooleanValue && !z2) {
                                int lensGroupForCapabilities = HookEntry.getLensGroupForCapabilities(XposedHelpers.getObjectField(obj, "f"));
                                if (lensGroupForCapabilities == -1) {
                                    lensGroupForCapabilities = HookEntry.getLensGroupForZoom(floatField);
                                }
                                int lensGroupForZoom = HookEntry.getLensGroupForZoom(fFloatValue);
                                if (lensGroupForCapabilities != lensGroupForZoom && obj2 != null) {
                                    HookEntry.cancelMviZoomAnimator();
                                    long unused = HookEntry.sLastLensSwitchTime = SystemClock.uptimeMillis();
                                    int unused2 = HookEntry.sLastRequestedLensGroup = lensGroupForZoom;
                                    XposedHelpers.callMethod(obj2, "l", new Object[]{Float.valueOf(fFloatValue)});
                                    methodHookParam.setResult((Object) null);
                                    return;
                                }
                            }
                            for (StackTraceElement stackTraceElement : Thread.currentThread().getStackTrace()) {
                                String className = stackTraceElement.getClassName();
                                if ("Ql.n".equals(className) || "Ql.p".equals(className) || className.startsWith("dev.openklimt.HookEntry")) {
                                    z = true;
                                    break;
                                }
                            }
                            if (!z && HookEntry.isSmoothPreviewZoomEnabled() && Math.abs(fFloatValue - floatField) > 0.05f && !HookEntry.sZoomPanelDialDragging) {
                                methodHookParam.setResult((Object) null);
                                HookEntry.startMviSmoothZoom(obj2, obj, floatField, fFloatValue, iIntValue);
                            } else if (!zBooleanValue) {
                                try {
                                    XposedHelpers.setBooleanField(obj, "h", true);
                                    XposedHelpers.callMethod(obj, "a", new Object[]{Float.valueOf(fFloatValue), Float.valueOf(fFloatValue)});
                                    Handler mainHandler = HookEntry.getMainHandler();
                                    if (mainHandler != null) {
                                        mainHandler.postDelayed(new Runnable() { // from class: dev.openklimt.HookEntry.69.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                if (HookEntry.sMviZoomAnimator == null) {
                                                    try {
                                                        XposedHelpers.setBooleanField(obj, "h", false);
                                                        XposedHelpers.callMethod(obj, "j", new Object[]{Float.valueOf(fFloatValue), Boolean.TRUE});
                                                    } catch (Throwable th34) {
                                                    }
                                                }
                                            }
                                        }, 65L);
                                    }
                                } catch (Throwable th34) {
                                }
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass25, "c", new Object[]{XposedHelpers.findClass("lh.c", loadPackageParam.classLoader), XposedHelpers.findClass("lh.e$b", loadPackageParam.classLoader), new XC_MethodHook() { // from class: dev.openklimt.HookEntry.70
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj;
                        Object obj2;
                        Object obj3 = methodHookParam.args[0];
                        if (obj3 != null && clsFindClass27.isInstance(obj3)) {
                            Object obj4 = methodHookParam.thisObject;
                            WeakReference unused = HookEntry.sZoom2FeatureModelRef = new WeakReference(obj4);
                            float floatField = XposedHelpers.getFloatField(obj3, "a");
                            if (floatField < 1.0f) {
                                int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                                if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                    HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                    return;
                                } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                    HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                    return;
                                }
                            }
                            Object objectField = XposedHelpers.getObjectField(obj4, "h");
                            float floatField2 = XposedHelpers.getFloatField(XposedHelpers.callMethod(XposedHelpers.getObjectField(objectField, "c"), "getValue", new Object[0]), "c");
                            int intField = XposedHelpers.getIntField(XposedHelpers.getObjectField(obj4, "b"), "g");
                            boolean zBooleanValue = ((Boolean) XposedHelpers.callMethod(XposedHelpers.callMethod(objectField, "g", new Object[0]), "l", new Object[0])).booleanValue();
                            boolean z = HookEntry.sZoomPanelDialDragging;
                            boolean unused2 = HookEntry.sZoomPanelDialDragging = false;
                            XposedHelpers.callMethod(objectField, "h", new Object[]{Integer.valueOf(intField)});
                            if (zBooleanValue) {
                                boolean z2 = intField == 162 && (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) || HookEntry.isLensLockedDuringRecording(loadPackageParam.classLoader));
                                int lensGroupForCapabilities = HookEntry.getLensGroupForCapabilities(XposedHelpers.getObjectField(objectField, "f"));
                                if (lensGroupForCapabilities == -1) {
                                    lensGroupForCapabilities = HookEntry.getLensGroupForZoom(floatField2);
                                }
                                int lensGroupForZoom = HookEntry.getLensGroupForZoom(floatField);
                                if (!z2 && lensGroupForCapabilities != lensGroupForZoom) {
                                    HookEntry.cancelMviZoomAnimator();
                                    long unused3 = HookEntry.sLastLensSwitchTime = SystemClock.uptimeMillis();
                                    int unused4 = HookEntry.sLastRequestedLensGroup = lensGroupForZoom;
                                    XposedHelpers.callMethod(obj4, "l", new Object[]{Float.valueOf(floatField)});
                                    if (HookEntry.sZoomPanelFeatureModelRef != null) {
                                        obj2 = HookEntry.sZoomPanelFeatureModelRef.get();
                                    } else {
                                        obj2 = null;
                                    }
                                    if (obj2 != null) {
                                        XposedHelpers.callMethod(obj2, "l", new Object[]{Float.valueOf(floatField)});
                                    }
                                    methodHookParam.setResult(XposedHelpers.getStaticObjectField(XposedHelpers.findClass("pv.z", loadPackageParam.classLoader), "a"));
                                    return;
                                }
                                if (!z && HookEntry.isSmoothPreviewZoomEnabled() && Math.abs(floatField - floatField2) > 0.05f) {
                                    HookEntry.startMviSmoothZoom(obj4, objectField, floatField2, floatField, intField);
                                    methodHookParam.setResult(XposedHelpers.getStaticObjectField(XposedHelpers.findClass("pv.z", loadPackageParam.classLoader), "a"));
                                    return;
                                }
                                threadLocal2.set(Boolean.TRUE);
                                try {
                                    XposedHelpers.callMethod(objectField, "b", new Object[]{Float.valueOf(floatField), Integer.valueOf(intField)});
                                    threadLocal2.set(Boolean.FALSE);
                                    if (HookEntry.sZoomPanelFeatureModelRef != null) {
                                        obj = HookEntry.sZoomPanelFeatureModelRef.get();
                                    } else {
                                        obj = null;
                                    }
                                    if (obj != null) {
                                        XposedHelpers.callMethod(obj, "l", new Object[]{Float.valueOf(floatField)});
                                    }
                                    methodHookParam.setResult(XposedHelpers.getStaticObjectField(XposedHelpers.findClass("pv.z", loadPackageParam.classLoader), "a"));
                                    return;
                                } catch (Throwable th34) {
                                    threadLocal2.set(Boolean.FALSE);
                                    throw th34;
                                }
                            }
                            if (!z && HookEntry.isSmoothPreviewZoomEnabled() && Math.abs(floatField - floatField2) > 0.05f) {
                                HookEntry.startMviSmoothZoom(obj4, objectField, floatField2, floatField, intField);
                                methodHookParam.setResult(XposedHelpers.getStaticObjectField(XposedHelpers.findClass("pv.z", loadPackageParam.classLoader), "a"));
                            } else {
                                threadLocal2.set(Boolean.TRUE);
                                try {
                                    XposedHelpers.callMethod(objectField, "b", new Object[]{Float.valueOf(floatField), Integer.valueOf(intField)});
                                } finally {
                                    threadLocal2.set(Boolean.FALSE);
                                }
                            }
                        }
                    }
                }});
                final ThreadLocal<Boolean> threadLocal3 = new ThreadLocal<Boolean>() { // from class: dev.openklimt.HookEntry.71
                    /* JADX INFO: Access modifiers changed from: protected */
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.lang.ThreadLocal
                    public Boolean initialValue() {
                        return Boolean.FALSE;
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass26, "h", new Object[]{Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.72
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!Boolean.TRUE.equals(threadLocal3.get())) {
                            HookEntry.cancelMviZoomAnimator();
                            boolean unused = HookEntry.sZoomPanelDialDragging = true;
                            WeakReference unused2 = HookEntry.sZoomPanelFeatureModelRef = new WeakReference(methodHookParam.thisObject);
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj;
                        if (!Boolean.TRUE.equals(threadLocal3.get())) {
                            float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                            Object objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "h");
                            if (XposedHelpers.getBooleanField(XposedHelpers.callMethod(XposedHelpers.getObjectField(objectField, "a"), "getValue", new Object[0]), "k")) {
                                if (fFloatValue < 1.0f) {
                                    int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                                    if (currentCameraMode != 162 || !HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                        if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                            return;
                                        }
                                    } else {
                                        return;
                                    }
                                }
                                if (HookEntry.sZoom2FeatureModelRef != null) {
                                    obj = HookEntry.sZoom2FeatureModelRef.get();
                                } else {
                                    obj = null;
                                }
                                if (obj != null) {
                                    Object objectField2 = XposedHelpers.getObjectField(obj, "h");
                                    XposedHelpers.callMethod(objectField2, "j", new Object[]{Float.valueOf(fFloatValue), Boolean.FALSE});
                                    Object objectField3 = XposedHelpers.getObjectField(objectField, "e");
                                    if (objectField3 == null) {
                                        objectField3 = XposedHelpers.getObjectField(objectField2, "f");
                                    }
                                    int lensGroupForCapabilities = HookEntry.getLensGroupForCapabilities(objectField3);
                                    int lensGroupForZoom = HookEntry.getLensGroupForZoom(fFloatValue);
                                    if (lensGroupForCapabilities != -1 && lensGroupForCapabilities != lensGroupForZoom) {
                                        long jUptimeMillis = SystemClock.uptimeMillis();
                                        if (lensGroupForZoom != HookEntry.sLastRequestedLensGroup || jUptimeMillis - HookEntry.sLastLensSwitchTime > 450) {
                                            long unused = HookEntry.sLastLensSwitchTime = jUptimeMillis;
                                            int unused2 = HookEntry.sLastRequestedLensGroup = lensGroupForZoom;
                                            XposedBridge.log("[OpenKlimt] ZoomPanel dial crossed lens boundary: group " + lensGroupForCapabilities + " -> " + lensGroupForZoom + " at ratio=" + fFloatValue);
                                            XposedHelpers.callMethod(obj, "l", new Object[]{Float.valueOf(fFloatValue)});
                                            return;
                                        }
                                        return;
                                    }
                                    if (lensGroupForCapabilities == lensGroupForZoom) {
                                        int unused3 = HookEntry.sLastRequestedLensGroup = lensGroupForCapabilities;
                                    }
                                }
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass26, "i", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.73
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Handler mainHandler = HookEntry.getMainHandler();
                        if (mainHandler == null) {
                            boolean unused = HookEntry.sZoomPanelDialDragging = false;
                        } else {
                            mainHandler.postDelayed(new Runnable() { // from class: dev.openklimt.HookEntry.73.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    boolean unused2 = HookEntry.sZoomPanelDialDragging = false;
                                }
                            }, 80L);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass29, "invokeSuspend", new Object[]{Object.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.74
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj;
                        Object obj2 = methodHookParam.thisObject;
                        Object objectField = XposedHelpers.getObjectField(obj2, "b");
                        Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.getObjectField(objectField, "a"), "getValue", new Object[0]);
                        boolean booleanField = XposedHelpers.getBooleanField(objCallMethod, "a");
                        boolean booleanField2 = XposedHelpers.getBooleanField(objCallMethod, "k");
                        if (booleanField && booleanField2) {
                            Object objectField2 = XposedHelpers.getObjectField(obj2, "a");
                            if (objectField2 != null && clsFindClass30.isInstance(objectField2)) {
                                int intField = XposedHelpers.getIntField(objectField2, "a");
                                Object objectField3 = XposedHelpers.getObjectField(objectField2, "c");
                                boolean z = objectField3 == XposedHelpers.getStaticObjectField(clsFindClass31, "FRONT");
                                boolean booleanField3 = XposedHelpers.getBooleanField(objectField, "d");
                                Object objectField4 = XposedHelpers.getObjectField(objectField2, "b");
                                if (z == booleanField3) {
                                    XposedHelpers.setObjectField(objectField, "f", XposedHelpers.newInstance(XposedHelpers.findClass("qm.a", loadPackageParam.classLoader), new Object[]{Integer.valueOf(intField), objectField3}));
                                    XposedHelpers.setBooleanField(objectField, "d", z);
                                    XposedHelpers.setObjectField(objectField, "e", objectField4);
                                    int unused = HookEntry.sLastRequestedLensGroup = HookEntry.getLensGroupForCapabilities(objectField4);
                                    float floatField = XposedHelpers.getFloatField(objCallMethod, "b");
                                    if (HookEntry.sZoomPanelFeatureModelRef != null) {
                                        obj = HookEntry.sZoomPanelFeatureModelRef.get();
                                    } else {
                                        obj = null;
                                    }
                                    if (obj != null && floatField > 0.0f) {
                                        threadLocal3.set(Boolean.TRUE);
                                        try {
                                            XposedHelpers.callMethod(obj, "h", new Object[]{Float.valueOf(floatField), 3});
                                            threadLocal3.set(Boolean.FALSE);
                                        } catch (Throwable th34) {
                                            threadLocal3.set(Boolean.FALSE);
                                            throw th34;
                                        }
                                    }
                                    methodHookParam.setResult(XposedHelpers.getStaticObjectField(XposedHelpers.findClass("pv.z", loadPackageParam.classLoader), "a"));
                                    return;
                                }
                                return;
                            }
                            methodHookParam.setResult(XposedHelpers.getStaticObjectField(XposedHelpers.findClass("pv.z", loadPackageParam.classLoader), "a"));
                        }
                    }
                }});
                XposedBridge.log("[OpenKlimt] Hooked MVI Zoom2 & ZoomPanel smooth zoom and real-time lens switch successfully");
            } catch (Throwable th34) {
                XposedBridge.log("[OpenKlimt] Failed hooking MVI Zoom2/ZoomPanel: " + th34);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("I4.c0", loadPackageParam.classLoader), "ft", new Object[]{Integer.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.75
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[0]).intValue() == 0) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked I4.W.jt successfully");
            } catch (Throwable th35) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking I4.W.jt: " + th35);
            }
            try {
                Class clsFindClass32 = XposedHelpers.findClass("t6.h1", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass32, "Z4", new Object[]{Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.76
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Float) methodHookParam.args[0]).floatValue() < 1.0f) {
                            int currentCameraMode = HookEntry.getCurrentCameraMode(loadPackageParam.classLoader);
                            if (currentCameraMode == 162 && HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            } else if (currentCameraMode == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader)) {
                                HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass32, "P2", new Object[]{XposedHelpers.findClass("s2.B0", loadPackageParam.classLoader), Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.77
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[1]).intValue() == 180 && HookEntry.isRestrictedProMode(loadPackageParam.classLoader) && "ultra".equals((String) XposedHelpers.callMethod(methodHookParam.args[0], "getComponentValue", new Object[]{180}))) {
                            HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_PRO_UW_RESTRICTED);
                            methodHookParam.setResult((Object) null);
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked t6.Z0 b5 & Q2 successfully");
            } catch (Throwable th36) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking t6.Z0: " + th36);
            }
            try {
                Class clsFindClass33 = XposedHelpers.findClass("Ul.c", loadPackageParam.classLoader);
                Class clsFindClass34 = XposedHelpers.findClass("Tl.c", loadPackageParam.classLoader);
                Class clsFindClass35 = XposedHelpers.findClass("n9.g", loadPackageParam.classLoader);
                Class clsFindClass36 = XposedHelpers.findClass("n9.h", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass33, "a", new Object[]{clsFindClass35, Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.78
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[2]).intValue() == 163 && HookEntry.isCustomPhotoZoomEnabled()) {
                            float customMaxPhotoZoom = HookEntry.getCustomMaxPhotoZoom();
                            Range range = (Range) methodHookParam.getResult();
                            if (range != null) {
                                methodHookParam.setResult(new Range((Float) range.getLower(), Float.valueOf(customMaxPhotoZoom)));
                            } else {
                                methodHookParam.setResult(new Range(Float.valueOf(0.6f), Float.valueOf(customMaxPhotoZoom)));
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass34, "h", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.79
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isCustomPhotoZoomEnabled()) {
                            float customMaxPhotoZoom = HookEntry.getCustomMaxPhotoZoom();
                            Range range = (Range) methodHookParam.getResult();
                            if (range != null && ((Float) range.getUpper()).floatValue() >= 50.0f) {
                                methodHookParam.setResult(new Range((Float) range.getLower(), Float.valueOf(customMaxPhotoZoom)));
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass35, "B", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.80
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue = ((Float) methodHookParam.getResult()).floatValue();
                        if (fFloatValue >= 99.0f && HookEntry.isCustomPhotoZoomEnabled()) {
                            methodHookParam.setResult(Float.valueOf(HookEntry.getCustomMaxPhotoZoom()));
                            return;
                        }
                        try {
                            if (((Integer) XposedHelpers.callMethod(methodHookParam.thisObject, "q", new Object[0])).intValue() == 20) {
                                float fMax = HookEntry.isCustomPhotoZoomEnabled() ? Math.max(fFloatValue, HookEntry.getCustomMaxPhotoZoom() / 5.0f) : fFloatValue;
                                if (HookEntry.isCustomVideoZoomEnabled() && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                    fMax = Math.max(fMax, HookEntry.getCustomMaxVideoZoom() / 5.0f);
                                }
                                if (fMax != fFloatValue) {
                                    methodHookParam.setResult(Float.valueOf(fMax));
                                    return;
                                }
                                return;
                            }
                            if (HookEntry.isCustomVideoZoomEnabled() && HookEntry.getCurrentCameraMode(loadPackageParam.classLoader) == 162 && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) && fFloatValue >= 6.0f && fFloatValue < 99.0f) {
                                float fMax2 = Math.max(fFloatValue, HookEntry.getCustomMaxVideoZoom());
                                if (fMax2 != fFloatValue) {
                                    methodHookParam.setResult(Float.valueOf(fMax2));
                                }
                            }
                        } catch (Throwable th37) {
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass36, "l", new Object[]{clsFindClass35, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.81
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isCustomPhotoZoomEnabled() && ((Float) methodHookParam.getResult()).floatValue() >= 99.0f) {
                            methodHookParam.setResult(Float.valueOf(HookEntry.getCustomMaxPhotoZoom()));
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Part 3A (Configurable Photo Max Zoom) hooked successfully!");
            } catch (Throwable th37) {
                XposedBridge.log("[KlimtCameraFix] Failed to install Part 3A hooks: " + th37);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Te.c", loadPackageParam.classLoader), "w", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.82
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isCustomVideoZoomEnabled() && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                            methodHookParam.setResult(String.valueOf(HookEntry.getCustomMaxVideoZoom() / 5.0f));
                        }
                    }
                }});
            } catch (Throwable th38) {
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Ul.h", loadPackageParam.classLoader), "a", new Object[]{XposedHelpers.findClass("n9.g", loadPackageParam.classLoader), Float.TYPE, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.83
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Range range;
                        if (((Integer) methodHookParam.args[2]).intValue() == 162 && (range = (Range) methodHookParam.getResult()) != null) {
                            if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), 6.0f)), Float.valueOf(6.0f)));
                            } else if (HookEntry.isCustomVideoZoomEnabled() && ((Float) range.getUpper()).floatValue() >= 6.0f) {
                                float customMaxVideoZoom = HookEntry.getCustomMaxVideoZoom();
                                methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), customMaxVideoZoom)), Float.valueOf(customMaxVideoZoom)));
                            }
                        }
                    }
                }});
            } catch (Throwable th39) {
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Tl.c", loadPackageParam.classLoader), "c", new Object[]{Float.TYPE, XposedHelpers.findClass("n9.g", loadPackageParam.classLoader), new XC_MethodHook() { // from class: dev.openklimt.HookEntry.84
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Range range;
                        if (XposedHelpers.getIntField(methodHookParam.thisObject, "a") == 162 && (range = (Range) methodHookParam.getResult()) != null) {
                            if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), 6.0f)), Float.valueOf(6.0f)));
                            } else if (HookEntry.isCustomVideoZoomEnabled() && ((Float) range.getUpper()).floatValue() >= 6.0f) {
                                float customMaxVideoZoom = HookEntry.getCustomMaxVideoZoom();
                                methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), customMaxVideoZoom)), Float.valueOf(customMaxVideoZoom)));
                            }
                        }
                    }
                }});
            } catch (Throwable th40) {
            }
            try {
                Class clsBlH = XposedHelpers.findClass("Bl.H", loadPackageParam.classLoader);
                XC_MethodHook blRangeHook = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.85
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Range range;
                        Object obj = methodHookParam.args[0];
                        if (obj != null && XposedHelpers.getIntField(obj, "c") == 162 && (range = (Range) methodHookParam.getResult()) != null) {
                            if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), 6.0f)), Float.valueOf(6.0f)));
                            } else if (HookEntry.isCustomVideoZoomEnabled() && ((Float) range.getUpper()).floatValue() >= 6.0f) {
                                float customMaxVideoZoom = HookEntry.getCustomMaxVideoZoom();
                                methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), customMaxVideoZoom)), Float.valueOf(customMaxVideoZoom)));
                            }
                        }
                    }
                };
                for (String blClsName : new String[]{"Bl.x", "Bl.s", "Bl.v"}) {
                    Class blCls = XposedHelpers.findClassIfExists(blClsName, loadPackageParam.classLoader);
                    if (blCls != null) {
                        XposedHelpers.findAndHookMethod(blCls, "o", new Object[]{clsBlH, blRangeHook});
                    }
                }
            } catch (Throwable th41) {
            }
            try {
                Class clsFindClass37 = XposedHelpers.findClass("k9.k", loadPackageParam.classLoader);
                Class clsFindClass38 = XposedHelpers.findClass("l9.L", loadPackageParam.classLoader);
                Class clsFindClass39 = XposedHelpers.findClass("n9.g", loadPackageParam.classLoader);
                XC_MethodHook xC_MethodHook6 = new XC_MethodHook() { // from class: dev.openklimt.HookEntry.86
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Range range;
                        if (XposedHelpers.getIntField(methodHookParam.thisObject, "c") == 162 && (range = (Range) methodHookParam.getResult()) != null) {
                            float fFloatValue = ((Float) range.getUpper()).floatValue();
                            if (HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                                if (fFloatValue > 6.0f) {
                                    methodHookParam.setResult(new Range(Float.valueOf(Math.min(((Float) range.getLower()).floatValue(), 6.0f)), Float.valueOf(6.0f)));
                                }
                                return;
                            }
                            if (HookEntry.isCustomVideoZoomEnabled()) {
                                float customMaxVideoZoom = fFloatValue >= 6.0f ? HookEntry.getCustomMaxVideoZoom() : HookEntry.getCustomMaxVideoZoom() / 5.0f;
                                if (customMaxVideoZoom > fFloatValue) {
                                    methodHookParam.setResult(new Range((Float) range.getLower(), Float.valueOf(customMaxVideoZoom)));
                                }
                            }
                        }
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass37, "K5", new Object[]{Integer.TYPE, clsFindClass39, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.87
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[0]).intValue() == 162 && HookEntry.isCustomVideoZoomEnabled() && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                            float fFloatValue = ((Float) methodHookParam.getResult()).floatValue();
                            methodHookParam.setResult(Float.valueOf(Math.max(fFloatValue, fFloatValue >= 6.0f ? HookEntry.getCustomMaxVideoZoom() : HookEntry.getCustomMaxVideoZoom() / 5.0f)));
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass37, "B4", new Object[]{Integer.TYPE, clsFindClass39, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.88
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Range range;
                        if (((Integer) methodHookParam.args[0]).intValue() == 162 && HookEntry.isCustomVideoZoomEnabled() && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader) && (range = (Range) methodHookParam.getResult()) != null) {
                            float fFloatValue = ((Float) range.getUpper()).floatValue();
                            float customMaxVideoZoom = fFloatValue >= 6.0f ? HookEntry.getCustomMaxVideoZoom() : HookEntry.getCustomMaxVideoZoom() / 5.0f;
                            if (customMaxVideoZoom > fFloatValue) {
                                methodHookParam.setResult(new Range((Float) range.getLower(), Float.valueOf(customMaxVideoZoom)));
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass38, "V5", new Object[]{xC_MethodHook6});
                XposedHelpers.findAndHookMethod(clsFindClass38, "e6", new Object[]{xC_MethodHook6});
                XposedHelpers.findAndHookMethod(clsFindClass38, "o5", new Object[]{xC_MethodHook6});
                XposedHelpers.findAndHookMethod(clsFindClass38, "f5", new Object[]{xC_MethodHook6});
                XposedHelpers.findAndHookMethod(clsFindClass38, "C3", new Object[]{Float.TYPE, Float.TYPE, String.class, clsFindClass39, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.89
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (XposedHelpers.getIntField(methodHookParam.thisObject, "c") == 162 && HookEntry.isCustomVideoZoomEnabled() && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                            float fFloatValue = ((Float) methodHookParam.getResult()).floatValue();
                            methodHookParam.setResult(Float.valueOf(Math.max(fFloatValue, fFloatValue >= 6.0f ? HookEntry.getCustomMaxVideoZoom() : HookEntry.getCustomMaxVideoZoom() / 5.0f)));
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass37, "C3", new Object[]{Float.TYPE, Float.TYPE, String.class, clsFindClass39, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.90
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        int intField = XposedHelpers.getIntField(methodHookParam.thisObject, "c");
                        if (intField == 163 && HookEntry.isCustomPhotoZoomEnabled()) {
                            methodHookParam.setResult(Float.valueOf(Math.max(((Float) methodHookParam.getResult()).floatValue(), HookEntry.getCustomMaxPhotoZoom() / 5.0f)));
                        } else if (intField == 162 && HookEntry.isCustomVideoZoomEnabled() && !HookEntry.isMainOnlyVideoMode(loadPackageParam.classLoader)) {
                            float fFloatValue = ((Float) methodHookParam.getResult()).floatValue();
                            methodHookParam.setResult(Float.valueOf(Math.max(fFloatValue, fFloatValue >= 6.0f ? HookEntry.getCustomMaxVideoZoom() : HookEntry.getCustomMaxVideoZoom() / 5.0f)));
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Part 3B (Configurable Video Max Zoom) hooked successfully!");
            } catch (Throwable th42) {
                XposedBridge.log("[KlimtCameraFix] Failed to install Part 3B video zoom hooks: " + th42);
            }
            try {
                Class clsFindClass40 = XposedHelpers.findClass("s2.h0", loadPackageParam.classLoader);
                Class clsFindClass41 = XposedHelpers.findClass("s2.t1$a", loadPackageParam.classLoader);
                Class clsFindClass42 = XposedHelpers.findClass("n9.g", loadPackageParam.classLoader);
                final Class clsFindClass43 = XposedHelpers.findClass("com.android.camera.data.data.E", loadPackageParam.classLoader);
                final Class clsFindClass44 = XposedHelpers.findClass("s2.t1", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass40, "C", new Object[]{clsFindClass41, ArrayList.class, Integer.TYPE, clsFindClass42, Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.91
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj = methodHookParam.args[3];
                        if (obj != null) {
                            if (HookEntry.isFullShotSteadyEnabled()) {
                                ArrayList arrayList = new ArrayList();
                                arrayList.add(1566);
                                arrayList.add(1596);
                                arrayList.add(2078);
                                arrayList.add(2108);
                                XposedHelpers.setObjectField(obj, "L3", arrayList);
                                return;
                            }
                            XposedHelpers.setObjectField(obj, "L3", new ArrayList());
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isFullShotSteadyEnabled()) {
                            int iIntValue = ((Integer) methodHookParam.args[4]).intValue();
                            if (((Boolean) XposedHelpers.callStaticMethod(clsFindClass43, "U", new Object[]{Integer.valueOf(iIntValue)})).booleanValue()) {
                                Object obj = methodHookParam.args[0];
                                if (obj != null) {
                                    ArrayList arrayList = new ArrayList();
                                    arrayList.add(1566);
                                    arrayList.add(1596);
                                    arrayList.add(2078);
                                    arrayList.add(2108);
                                    XposedHelpers.setObjectField(obj, "a", arrayList);
                                    if (XposedHelpers.getIntField(obj, "b") < 2048) {
                                        XposedHelpers.setIntField(obj, "b", 2048);
                                    }
                                    if (XposedHelpers.getIntField(obj, "d") < 60) {
                                        XposedHelpers.setIntField(obj, "d", 60);
                                    }
                                }
                                try {
                                    int iIntValue2 = ((Integer) XposedHelpers.callStaticMethod(clsFindClass44, "e", new Object[]{(String) XposedHelpers.callMethod(methodHookParam.thisObject, "getPersistValue", new Object[]{Integer.valueOf(iIntValue)})})).intValue();
                                    if (iIntValue2 == 1596 || iIntValue2 == 2078 || iIntValue2 == 2108) {
                                        XposedHelpers.setIntField(methodHookParam.thisObject, "j", iIntValue2);
                                    }
                                } catch (Throwable th43) {
                                }
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass40, "D", new Object[]{clsFindClass41, clsFindClass42, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.92
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj = methodHookParam.args[1];
                        if (obj != null) {
                            if (HookEntry.isFullShotSteadyEnabled()) {
                                ArrayList arrayList = new ArrayList();
                                arrayList.add(1566);
                                arrayList.add(1596);
                                arrayList.add(2078);
                                arrayList.add(2108);
                                XposedHelpers.setObjectField(obj, "L3", arrayList);
                                return;
                            }
                            XposedHelpers.setObjectField(obj, "L3", new ArrayList());
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj;
                        if (HookEntry.isFullShotSteadyEnabled() && ((Boolean) XposedHelpers.callStaticMethod(clsFindClass43, "U", new Object[]{162})).booleanValue() && (obj = methodHookParam.args[0]) != null) {
                            ArrayList arrayList = new ArrayList();
                            arrayList.add(1566);
                            arrayList.add(1596);
                            arrayList.add(2078);
                            arrayList.add(2108);
                            XposedHelpers.setObjectField(obj, "a", arrayList);
                            if (XposedHelpers.getIntField(obj, "b") < 2048) {
                                XposedHelpers.setIntField(obj, "b", 2048);
                            }
                            if (XposedHelpers.getIntField(obj, "d") < 60) {
                                XposedHelpers.setIntField(obj, "d", 60);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Part 6A: Hooked s2.h0.C and s2.h0.D for ShootSteady in 1080p/60, 4K/30, and 4K/60");
            } catch (Throwable th43) {
                XposedBridge.log("[KlimtCameraFix] Part 6A failed: " + th43);
            }
            try {
                Class clsFindClass45 = XposedHelpers.findClass("t6.d0", loadPackageParam.classLoader);
                final Class clsFindClass46 = XposedHelpers.findClass("com.android.camera.data.data.E", loadPackageParam.classLoader);
                final Class clsFindClass47 = XposedHelpers.findClass("h2.a", loadPackageParam.classLoader);
                final Class clsFindClass48 = XposedHelpers.findClass("s2.h0", loadPackageParam.classLoader);
                final Class clsFindClass49 = XposedHelpers.findClass("com.android.camera.data.data.j", loadPackageParam.classLoader);
                XposedHelpers.findClass("k9.k", loadPackageParam.classLoader);
                final ThreadLocal<Boolean> threadLocal4 = new ThreadLocal<Boolean>() { // from class: dev.openklimt.HookEntry.93
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.lang.ThreadLocal
                    public Boolean initialValue() {
                        return false;
                    }
                };
                XposedHelpers.findAndHookMethod(clsFindClass45, "N8", new Object[]{String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.94
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isFullShotSteadyEnabled()) {
                            String str2 = (String) methodHookParam.args[0];
                            if (("6".equals(str2) || "8".equals(str2)) && ((Boolean) XposedHelpers.callStaticMethod(clsFindClass46, "U", new Object[]{162})).booleanValue()) {
                                String str3 = (String) XposedHelpers.callMethod(XposedHelpers.getObjectField(XposedHelpers.callMethod(XposedHelpers.callStaticMethod(clsFindClass47, "a", new Object[0]), "x", new Object[]{clsFindClass48}), "h"), "getComponentValue", new Object[]{162});
                                if (str3 == null || "".equals(str3) || "30".equals(str3) || "60".equals(str3)) {
                                    threadLocal4.set(true);
                                }
                            }
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        threadLocal4.set(false);
                        if (HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                            try {
                                if (((Float) XposedHelpers.callStaticMethod(clsFindClass49, "O", new Object[]{162})).floatValue() < 1.0f) {
                                    HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                    XposedHelpers.callStaticMethod(clsFindClass49, "R", new Object[]{162, Float.valueOf(1.0f)});
                                }
                            } catch (Throwable th44) {
                            }
                        }
                        HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass45, "I4", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.95
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj;
                        Object obj2;
                        int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                        String str2 = (String) methodHookParam.args[1];
                        if (iIntValue == 174 && !"60".equals(str2)) {
                            try {
                                float fFloatValue = ((Float) XposedHelpers.callStaticMethod(clsFindClass49, "O", new Object[]{162})).floatValue();
                                if (fFloatValue >= 4.99f || HookEntry.sLastZoomValue >= 4.99f) {
                                    XposedBridge.log("[KlimtCameraFix] t6.W.I4: Switching FPS to '" + str2 + "' from telephoto zoom=" + fFloatValue + " -> resetting to 1.0x");
                                    boolean unused = HookEntry.sPendingVideo1xReset = true;
                                    float unused2 = HookEntry.sLastZoomValue = 1.0f;
                                    HookEntry.resetVideoTeleZoomTo1x(loadPackageParam.classLoader);
                                    if (HookEntry.sLastWObj != null) {
                                        obj = HookEntry.sLastWObj.get();
                                    } else {
                                        obj = null;
                                    }
                                    if (obj != null) {
                                        XposedHelpers.setFloatField(obj, "l", 1.0f);
                                        Object objectField = XposedHelpers.getObjectField(obj, "j");
                                        if (objectField != null) {
                                            XposedHelpers.setFloatField(objectField, "p", 1.0f);
                                        }
                                    }
                                    if (HookEntry.sLastZoomManager != null) {
                                        obj2 = HookEntry.sLastZoomManager.get();
                                    } else {
                                        obj2 = null;
                                    }
                                    if (obj2 != null) {
                                        XposedHelpers.setFloatField(obj2, "l", 1.0f);
                                    }
                                }
                            } catch (Throwable th44) {
                            }
                        }
                        if (HookEntry.isFullShotSteadyEnabled() && iIntValue == 174 && ((Boolean) XposedHelpers.callStaticMethod(clsFindClass46, "U", new Object[]{162})).booleanValue()) {
                            if ("".equals(str2) || "30".equals(str2) || "60".equals(str2)) {
                                Object objCallMethod = XposedHelpers.callMethod(XposedHelpers.callStaticMethod(clsFindClass47, "a", new Object[0]), "x", new Object[]{clsFindClass48});
                                String str3 = (String) XposedHelpers.callMethod(objCallMethod, "w", new Object[]{162});
                                if ("6".equals(str3) || "8".equals(str3)) {
                                    threadLocal4.set(true);
                                    SparseBooleanArray sparseBooleanArray = (SparseBooleanArray) XposedHelpers.getObjectField(objCallMethod, "d");
                                    if (sparseBooleanArray != null) {
                                        sparseBooleanArray.put(1566, true);
                                        sparseBooleanArray.put(1596, true);
                                        sparseBooleanArray.put(2078, true);
                                        sparseBooleanArray.put(2108, true);
                                    }
                                }
                            }
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object objCallMethod;
                        Object obj;
                        Object obj2;
                        Object objCallMethod2;
                        if (((Integer) methodHookParam.args[0]).intValue() == 174) {
                            threadLocal4.set(false);
                            if (!"60".equals((String) methodHookParam.args[1]) && HookEntry.sPendingVideo1xReset) {
                                boolean unused = HookEntry.sPendingVideo1xReset = false;
                                boolean unused2 = HookEntry.sIsFinalizingZoom = true;
                                try {
                                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(clsFindClass47, "j", new Object[0]);
                                    if (objCallStaticMethod != null && (objCallMethod2 = XposedHelpers.callMethod(objCallStaticMethod, "x", new Object[]{XposedHelpers.findClass("w2.v0", loadPackageParam.classLoader)})) != null) {
                                        XposedHelpers.callMethod(objCallMethod2, "setComponentValue", new Object[]{162, "1.0"});
                                    }
                                    if (HookEntry.sLastWObj != null) {
                                        obj = HookEntry.sLastWObj.get();
                                    } else {
                                        obj = null;
                                    }
                                    if (obj != null && XposedHelpers.getIntField(obj, "mCurrentMode") == 162) {
                                        XposedHelpers.setFloatField(obj, "l", 1.0f);
                                        Object objectField = XposedHelpers.getObjectField(obj, "j");
                                        if (objectField != null) {
                                            XposedHelpers.setFloatField(objectField, "p", 1.0f);
                                        }
                                        XposedHelpers.callStaticMethod(XposedHelpers.findClass("I4.c0", loadPackageParam.classLoader), "mt", new Object[]{Float.valueOf(1.0f), 0});
                                        XposedHelpers.callMethod(obj, "xd", new Object[]{0});
                                        XposedHelpers.callMethod(obj, "At", new Object[]{0, false});
                                    }
                                    if (HookEntry.sLastZoomManager != null) {
                                        obj2 = HookEntry.sLastZoomManager.get();
                                    } else {
                                        obj2 = null;
                                    }
                                    if (obj2 != null) {
                                        XposedHelpers.setFloatField(obj2, "l", 1.0f);
                                        XposedHelpers.callMethod(obj2, "setZoomRatio", new Object[]{Float.valueOf(1.0f)});
                                        XposedHelpers.callMethod(obj2, "h0", new Object[0]);
                                    }
                                } catch (Throwable th44) {
                                } finally {
                                    boolean unused3 = HookEntry.sIsFinalizingZoom = false;
                                }
                            }
                            if (HookEntry.isRestrictedVideoMode(loadPackageParam.classLoader)) {
                                try {
                                    if (((Float) XposedHelpers.callStaticMethod(clsFindClass49, "O", new Object[]{162})).floatValue() < 1.0f) {
                                        HookEntry.showCustomToast(HookEntry.sAppContext, loadPackageParam.classLoader, HookEntry.TOAST_VIDEO_UW_RESTRICTED);
                                        Object objCallStaticMethod2 = XposedHelpers.callStaticMethod(clsFindClass47, "j", new Object[0]);
                                        if (objCallStaticMethod2 != null && (objCallMethod = XposedHelpers.callMethod(objCallStaticMethod2, "x", new Object[]{XposedHelpers.findClass("w2.v0", loadPackageParam.classLoader)})) != null) {
                                            XposedHelpers.callMethod(objCallMethod, "setComponentValue", new Object[]{162, "1.0"});
                                        }
                                    }
                                } catch (Throwable th45) {
                                }
                            }
                            HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass46, "H0", new Object[]{Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.96
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!((Boolean) methodHookParam.args[1]).booleanValue() && Boolean.TRUE.equals(threadLocal4.get())) {
                            XposedBridge.log("[KlimtCameraFix] Part 6B: Blocked E.H0(false) to preserve ShootSteady in 1080p/60, 4K/30, or 4K/60!");
                            methodHookParam.setResult((Object) null);
                        }
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        HookEntry.enforceProModeAntiBug(loadPackageParam.classLoader);
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass45, "Oe", new Object[]{String.class, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.97
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if ("super_eis_mutex".equals((String) methodHookParam.args[0]) && Boolean.TRUE.equals(threadLocal4.get())) {
                            methodHookParam.setResult((Object) null);
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Part 6B: Hooked t6.W.O8, t6.W.I4, and E.H0 for ShootSteady 1080p/60, 4K/30 & 4K/60 mutexes");
            } catch (Throwable th44) {
                XposedBridge.log("[KlimtCameraFix] Part 6B failed: " + th44);
            }
            try {
                try {
                    XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Te.c", loadPackageParam.classLoader), "X", new Object[]{String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.98
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                            String watermarkModelSeries = HookEntry.getWatermarkModelSeries();
                            if (watermarkModelSeries != null) {
                                methodHookParam.args[0] = watermarkModelSeries;
                            }
                        }
                    }});
                } catch (Throwable th45) {
                    XposedBridge.log("[KlimtCameraFix] Part 8 failed: " + th45);
                }
            } catch (Throwable th46) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Te.b.X for watermark: " + th46);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("kv.a", loadPackageParam.classLoader), "d", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.99
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String watermarkModelSeries = HookEntry.getWatermarkModelSeries();
                        if (watermarkModelSeries != null) {
                            methodHookParam.setResult(watermarkModelSeries);
                        }
                    }
                }});
            } catch (Throwable th47) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking kv.a.d for watermark: " + th47);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Fs.m", loadPackageParam.classLoader), "c", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.100
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String watermarkModelSeries = HookEntry.getWatermarkModelSeries();
                        if (watermarkModelSeries != null) {
                            methodHookParam.setResult(watermarkModelSeries);
                        }
                    }
                }});
            } catch (Throwable th48) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Fs.m.c for watermark: " + th48);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Fs.m", loadPackageParam.classLoader), "i", new Object[]{Context.class, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.101
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String watermarkModelSeries = HookEntry.getWatermarkModelSeries();
                        if (watermarkModelSeries != null) {
                            methodHookParam.args[1] = watermarkModelSeries;
                        }
                    }
                }});
            } catch (Throwable th49) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Fs.m.i for watermark: " + th49);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("Mu.a$a", loadPackageParam.classLoader), "a", new Object[]{String.class, Boolean.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.102
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String watermarkModelSeries = HookEntry.getWatermarkModelSeries();
                        if (watermarkModelSeries != null) {
                            methodHookParam.args[0] = watermarkModelSeries;
                        }
                    }
                }});
            } catch (Throwable th50) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Mu.a$a.a for watermark: " + th50);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.xiaomi.cam.watermark.a", loadPackageParam.classLoader), "K0", new Object[]{String.class, String.class, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.103
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String watermarkModelSeries = HookEntry.getWatermarkModelSeries();
                        if (watermarkModelSeries != null) {
                            methodHookParam.args[1] = watermarkModelSeries;
                        }
                    }
                }});
            } catch (Throwable th51) {
            }
            XposedBridge.log("[KlimtCameraFix] Part 8: Hooked watermark model pipeline (Te.b, kv.a, Fs.m, Mu.a, SystemProperties)");
            try {
                try {
                    Class clsFindClass50 = XposedHelpers.findClass("Rg.O", loadPackageParam.classLoader);
                    XposedHelpers.findAndHookMethod(clsFindClass50, "g", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.104
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                            if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                                methodHookParam.setResult(true);
                            }
                        }
                    }});
                    XposedHelpers.findAndHookMethod(clsFindClass50, "c", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.105
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                            if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                                methodHookParam.args[0] = true;
                            }
                        }
                    }});
                } catch (Throwable th52) {
                    XposedBridge.log("[OpenKlimt] Part 9 failed: " + th52);
                }
            } catch (Throwable th53) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Rg.M: " + th53);
            }
            try {
                Class clsFindClass51 = XposedHelpers.findClass("Zh.d", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass51, "a", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.106
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass51, "c", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.107
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                            methodHookParam.setResult(true);
                        }
                    }
                }});
            } catch (Throwable th54) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking Zh.d: " + th54);
            }
            try {
                final Class clsFindClass52 = XposedHelpers.findClass("u2.h", loadPackageParam.classLoader);
                Class clsDataC = XposedHelpers.findClass("com.android.camera.data.data.c", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass52, "getDefaultValue", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.108
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                            methodHookParam.setResult("true");
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsDataC, "getComponentValue", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.109
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (clsFindClass52.isInstance(methodHookParam.thisObject) && HookEntry.isWatermarkAlwaysOnEnabled()) {
                            methodHookParam.setResult("true");
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsDataC, "setComponentValue", new Object[]{Integer.TYPE, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.110
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (clsFindClass52.isInstance(methodHookParam.thisObject) && HookEntry.isWatermarkAlwaysOnEnabled()) {
                            methodHookParam.args[1] = "true";
                        }
                    }
                }});
            } catch (Throwable th55) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking u2.h: " + th55);
            }
            try {
                Class clsFindClass53 = XposedHelpers.findClass("com.android.camera.data.data.j", loadPackageParam.classLoader);
                for (String str2 : new String[]{"B0", "w0", "v0", "f1", "v1"}) {
                    try {
                        XposedHelpers.findAndHookMethod(clsFindClass53, str2, new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.111
                            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                                if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                                    methodHookParam.setResult(true);
                                }
                            }
                        }});
                    } catch (Throwable th56) {
                    }
                }
            } catch (Throwable th57) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking data.data.j watermark: " + th57);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("n9.k0", loadPackageParam.classLoader), "o1", new Object[]{CaptureRequest.Builder.class, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.112
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.isWatermarkAlwaysOnEnabled()) {
                            methodHookParam.args[1] = true;
                        }
                    }
                }});
            } catch (Throwable th58) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking n9.k0.p1: " + th58);
            }
            try {
                final ThreadLocal threadLocal5 = new ThreadLocal();
                final Class clsFindClass54 = XposedHelpers.findClass("com.android.camera.data.data.j", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(CaptureRequest.Builder.class, "set", new Object[]{CaptureRequest.Key.class, Object.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.113
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!Boolean.TRUE.equals(threadLocal5.get()) && HookEntry.is10xSharpnessBoostEnabled() && HookEntry.getCurrentCameraMode(loadPackageParam.classLoader) == 163 && ((Float) XposedHelpers.callStaticMethod(clsFindClass54, "O", new Object[]{163})).floatValue() >= 9.95f) {
                            Object obj = methodHookParam.args[0];
                            if (CaptureRequest.EDGE_MODE.equals(obj)) {
                                methodHookParam.args[1] = 2;
                            } else if (CaptureRequest.NOISE_REDUCTION_MODE.equals(obj)) {
                                methodHookParam.args[1] = 1;
                            } else if (CaptureRequest.JPEG_QUALITY.equals(obj)) {
                                methodHookParam.args[1] = (byte) 100;
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(CaptureRequest.Builder.class, "build", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.114
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (HookEntry.is10xSharpnessBoostEnabled() && HookEntry.getCurrentCameraMode(loadPackageParam.classLoader) == 163 && ((Float) XposedHelpers.callStaticMethod(clsFindClass54, "O", new Object[]{163})).floatValue() >= 9.95f) {
                            threadLocal5.set(Boolean.TRUE);
                            try {
                                CaptureRequest.Builder builder = (CaptureRequest.Builder) methodHookParam.thisObject;
                                builder.set(CaptureRequest.EDGE_MODE, 2);
                                builder.set(CaptureRequest.NOISE_REDUCTION_MODE, 1);
                                builder.set(CaptureRequest.JPEG_QUALITY, (byte) 100);
                            } finally {
                                threadLocal5.set(Boolean.FALSE);
                            }
                        }
                    }
                }});
                XposedBridge.log("[KlimtCameraFix] Hooked CaptureRequest.Builder for 10x+ Sharpness Boost successfully!");
            } catch (Throwable th59) {
                XposedBridge.log("[KlimtCameraFix] Failed hooking CaptureRequest.Builder for 10x+ Sharpness Boost: " + th59);
            }
            try {
                Class clsFindClass55 = XposedHelpers.findClass("Rg.b0", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass55, "w", new Object[]{String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.115
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str3 = (String) methodHookParam.args[0];
                        if (str3 != null && !str3.isEmpty()) {
                            HookEntry.saveWatermarkFrameBackground(str3);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass55, "v", new Object[]{Object.class, String.class, new XC_MethodHook() { // from class: dev.openklimt.HookEntry.116
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String str3;
                        if ("frame_background".equals(methodHookParam.args[1]) && (methodHookParam.args[0] instanceof String) && (str3 = (String) methodHookParam.args[0]) != null && !str3.isEmpty()) {
                            HookEntry.saveWatermarkFrameBackground(str3);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass55, "i", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.117
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String savedWatermarkFrameBackground = HookEntry.getSavedWatermarkFrameBackground();
                        if (savedWatermarkFrameBackground != null && !savedWatermarkFrameBackground.isEmpty()) {
                            methodHookParam.setResult(savedWatermarkFrameBackground);
                        }
                    }
                }});
            } catch (Throwable th60) {
                XposedBridge.log("[OpenKlimt] Failed hooking Rg.Z for watermark background: " + th60);
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.xiaomi.cam.watermark.a", loadPackageParam.classLoader), "N", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.118
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object result;
                        String savedWatermarkFrameBackground = HookEntry.getSavedWatermarkFrameBackground();
                        if (savedWatermarkFrameBackground != null && !savedWatermarkFrameBackground.isEmpty() && (result = methodHookParam.getResult()) != null) {
                            try {
                                XposedHelpers.callMethod(result, "v", new Object[]{savedWatermarkFrameBackground, "frame_background"});
                            } catch (Throwable th61) {
                            }
                        }
                    }
                }});
            } catch (Throwable th61) {
                XposedBridge.log("[OpenKlimt] Failed hooking Rg.J for watermark background: " + th61);
            }
            try {
                Class clsFindClass56 = XposedHelpers.findClass("com.android.camera.data.data.w", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass56, "O0", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.119
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String savedWatermarkFrameBackground = HookEntry.getSavedWatermarkFrameBackground();
                        if (savedWatermarkFrameBackground != null && !savedWatermarkFrameBackground.isEmpty()) {
                            if ("black".equalsIgnoreCase(savedWatermarkFrameBackground) || savedWatermarkFrameBackground.toLowerCase().contains("dark") || !"white".equalsIgnoreCase(savedWatermarkFrameBackground)) {
                                methodHookParam.setResult(false);
                            } else {
                                methodHookParam.setResult(true);
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass56, "Q0", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.HookEntry.120
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        String savedWatermarkFrameBackground = HookEntry.getSavedWatermarkFrameBackground();
                        if (savedWatermarkFrameBackground != null && !savedWatermarkFrameBackground.isEmpty()) {
                            if ("black".equalsIgnoreCase(savedWatermarkFrameBackground) || savedWatermarkFrameBackground.toLowerCase().contains("dark") || !"white".equalsIgnoreCase(savedWatermarkFrameBackground)) {
                                methodHookParam.setResult(false);
                            } else {
                                methodHookParam.setResult(true);
                            }
                        }
                    }
                }});
            } catch (Throwable th62) {
                XposedBridge.log("[OpenKlimt] Failed hooking data.data.x O0/Q0: " + th62);
            }
            XposedBridge.log("[OpenKlimt] Part 9: Always-On Watermark & Background Presave hooks registered successfully");
            XposedBridge.log("[OpenKlimt] All camera hooks successfully registered!");
        }
        try {
            new ActionButtonHook().handleLoadPackage(loadPackageParam);
        } catch (Throwable th63) {
            XposedBridge.log("[OpenKlimt] ActionButtonHook delegation error for " + loadPackageParam.packageName + ": " + th63);
        }
        try {
            new AudioEffectsHook().handleLoadPackage(loadPackageParam);
        } catch (Throwable th64) {
            XposedBridge.log("[OpenKlimt] AudioEffectsHook delegation error for " + loadPackageParam.packageName + ": " + th64);
        }
        try {
            SystemHapticsHook.handleLoadPackage(loadPackageParam);
        } catch (Throwable th65) {
            XposedBridge.log("[OpenKlimt] SystemHapticsHook delegation error for " + loadPackageParam.packageName + ": " + th65);
        }
        try {
            SettingsSearchHighlightHook.handleLoadPackage(loadPackageParam);
        } catch (Throwable th66) {
            XposedBridge.log("[OpenKlimt] SettingsSearchHighlightHook delegation error for " + loadPackageParam.packageName + ": " + th66);
        }
        try {
            dev.openklimt.lockscreen.LockscreenClockHook.handleLoadPackage(loadPackageParam);
        } catch (Throwable th67) {
            XposedBridge.log("[OpenKlimt] LockscreenClockHook delegation error for " + loadPackageParam.packageName + ": " + th67);
        }
        try {
            dev.openklimt.settings.RefreshRate144Hook.handleLoadPackage(loadPackageParam);
        } catch (Throwable th68) {
            XposedBridge.log("[OpenKlimt] RefreshRate144Hook delegation error for " + loadPackageParam.packageName + ": " + th68);
        }
        try {
            dev.openklimt.display.NaturalColorModeHook.handleLoadPackage(loadPackageParam);
        } catch (Throwable th69) {
            XposedBridge.log("[OpenKlimt] NaturalColorModeHook delegation error for " + loadPackageParam.packageName + ": " + th69);
        }
    }
}
