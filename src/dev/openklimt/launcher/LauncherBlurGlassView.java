package dev.openklimt.launcher;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import de.robv.android.xposed.XposedBridge;
import dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class LauncherBlurGlassView extends View {
    private static final String SHADER_TOUCH_LIGHT = "uniform vec4 u_lightPosAndHeight;\nuniform vec4 u_lightColorAndAmbient;\nuniform vec4 u_lightingParams;\nuniform vec2 resolution;\nfloat luminance(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\nhalf4 main(float2 fragCoord) {\n    float2 lightP = u_lightPosAndHeight.xy;\n    float radius = u_lightPosAndHeight.z;\n    float intensity = u_lightPosAndHeight.w;\n    vec3 lightCol = u_lightColorAndAmbient.rgb;\n    float ambientStr = u_lightColorAndAmbient.w;\n    float diffuseStr = u_lightingParams.x;\n    float lightH = u_lightingParams.y;\n    vec2 delta = fragCoord - lightP;\n    vec3 L = vec3(delta, lightH);\n    float dist = length(L);\n    if (dist >= radius) return half4(0.0);\n    L = normalize(L);\n    float diff = max(L.z, 0.0);\n    vec3 lighting = (ambientStr + diffuseStr * diff) * lightCol;\n    float att = smoothstep(1.0, 0.0, dist / radius);\n    lighting *= att * 1.5 * intensity;\n    float alpha = clamp(luminance(lighting), 0.0, 1.0);\n    return half4(lighting, alpha);\n}\n";
    private static final String TAG = "[OpenKlimtGlass] ";
    private static boolean sBlurFactoryReflectInit;
    private static Constructor<?> sCornerCtor;
    private static Constructor<?> sEdgeCtor;
    private static boolean sForceDarkInit;
    private static Method sGetBlurDrawable;
    private static Method sMultiBlend4;
    private static Method sMultiBlend5;
    private static Constructor<?> sOplusViewCtor;
    private static Method sPrepBlurBase;
    private static Constructor<?> sRuntimeShaderCtor;
    private static boolean sRuntimeShaderInit;
    private static Method sSetBlurAlpha;
    private static Method sSetCornerParams;
    private static Method sSetEdgeParams;
    private static Method sSetForceDarkAllowed;
    private static Method sSetIgnorePageScrollBlurAnim;
    private static Method sSetOverrideLight;
    private static Method sSetShadowParams;
    private static Constructor<?> sShadowCtor;
    private static Method sUniform1f;
    private static Method sUniform2f;
    private static Method sUniform4f;
    private static Method sUniformArr;
    private static boolean sUniformReflectInit;
    private float mAppliedBlurCtrlCornerPx;
    private float mAppliedCornerPx;
    private int mBlendColor;
    private int mBlendMode;
    private Object mBlurController;
    private Drawable mBlurDrawable;
    private final int mBlurType;
    private float mCornerRadiusPx;
    private final float mDensity;
    private boolean mEdgeParamsApplied;
    private final float[] mEdgeUniformArray;
    private final Paint mFallbackPaint;
    private ValueAnimator mGlassFadeAnim;
    private boolean mHasBlurParams;
    private final boolean mIsDark;
    private boolean mIsTouching;
    private Object mLastBoostedEffect;
    private final Activity mLauncherActivity;
    private final ClassLoader mLauncherCl;
    private final Runnable mLightAnimStep;
    private boolean mMetaBallActive;
    private int mMixColor;
    private boolean mOplusBgBlurApplied;
    private final Paint mSdfPaint;
    private Object mSdfShader;
    private boolean mShadowParamsApplied;
    private final float[] mShadowUniformArray;
    private boolean mStaticMatApplied;
    private float mTouchLightIntensity;
    private float mTouchLightTarget;
    private float mTouchLightX;
    private float mTouchLightY;
    private final Paint mTouchPaint;
    private Object mTouchShader;
    private float mTransitionTintAlpha;
    private final Paint mTransitionTintPaint;
    private static boolean sMatReflectInit = false;
    private static Method sSetBlurCornerMethod = null;
    private static Method sBlurApplyMethod = null;
    private static boolean sBlurCornerReflectInit = false;

    static /* synthetic */ float access$516(LauncherBlurGlassView launcherBlurGlassView, float f) {
        float f2 = launcherBlurGlassView.mTouchLightIntensity + f;
        launcherBlurGlassView.mTouchLightIntensity = f2;
        return f2;
    }

    public LauncherBlurGlassView(Activity activity, ClassLoader classLoader, boolean z, float f) {
        this(activity, classLoader, z, f, 3);
    }

    public LauncherBlurGlassView(Activity activity, ClassLoader classLoader, boolean z, float f, int i) {
        super(activity);
        this.mBlendMode = 2;
        this.mBlendColor = 0;
        this.mMixColor = 0;
        this.mHasBlurParams = false;
        this.mAppliedCornerPx = -1.0f;
        this.mMetaBallActive = false;
        this.mBlurController = null;
        this.mBlurDrawable = null;
        this.mTouchShader = null;
        this.mSdfShader = null;
        this.mTouchPaint = new Paint(1);
        this.mSdfPaint = new Paint(1);
        this.mFallbackPaint = new Paint(1);
        this.mEdgeUniformArray = new float[16];
        this.mShadowUniformArray = new float[16];
        this.mEdgeParamsApplied = false;
        this.mShadowParamsApplied = false;
        this.mTouchLightIntensity = 0.0f;
        this.mTouchLightTarget = 0.0f;
        this.mTouchLightX = 0.0f;
        this.mTouchLightY = 0.0f;
        this.mIsTouching = false;
        this.mStaticMatApplied = false;
        this.mOplusBgBlurApplied = false;
        this.mTransitionTintAlpha = 0.0f;
        this.mTransitionTintPaint = new Paint(1);
        this.mLastBoostedEffect = null;
        this.mAppliedBlurCtrlCornerPx = -1.0f;
        this.mLightAnimStep = new Runnable() { // from class: dev.openklimt.launcher.LauncherBlurGlassView.4
            @Override // java.lang.Runnable
            public void run() {
                LauncherBlurGlassView.access$516(LauncherBlurGlassView.this, Math.min(1.0f, (LauncherBlurGlassView.this.mIsTouching ? 16.0f : 24.0f) * 0.032f) * (LauncherBlurGlassView.this.mTouchLightTarget - LauncherBlurGlassView.this.mTouchLightIntensity));
                if (!LauncherBlurGlassView.this.mIsTouching && LauncherBlurGlassView.this.mTouchLightIntensity < 0.02f) {
                    LauncherBlurGlassView.this.mTouchLightIntensity = 0.0f;
                }
                if (Math.abs(LauncherBlurGlassView.this.mTouchLightTarget - LauncherBlurGlassView.this.mTouchLightIntensity) <= 0.005f) {
                    LauncherBlurGlassView.this.mTouchLightIntensity = LauncherBlurGlassView.this.mTouchLightTarget;
                } else {
                    LauncherBlurGlassView.this.postOnAnimation(this);
                }
                LauncherBlurGlassView.this.invalidate();
            }
        };
        this.mLauncherActivity = activity;
        this.mLauncherCl = classLoader == null ? activity.getClassLoader() : classLoader;
        this.mIsDark = z;
        this.mBlurType = i;
        this.mDensity = activity.getResources().getDisplayMetrics().density;
        this.mCornerRadiusPx = f;
        setWillNotDraw(false);
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                if (!sForceDarkInit) {
                    sForceDarkInit = true;
                    sSetForceDarkAllowed = View.class.getMethod("setForceDarkAllowed", Boolean.TYPE);
                }
                if (sSetForceDarkAllowed != null) {
                    sSetForceDarkAllowed.invoke(this, false);
                }
            } catch (Throwable th) {
            }
        }
        if (Build.VERSION.SDK_INT >= 21) {
            setElevation(0.0f);
        }
        setClipToOutline(i != 99);
        if (i != 99) {
            setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.launcher.LauncherBlurGlassView.1
                @Override // android.view.ViewOutlineProvider
                public void getOutline(View view, Outline outline) {
                    int width = view.getWidth();
                    int height = view.getHeight();
                    outline.setRoundRect(0, 0, Math.max(1, width), Math.max(1, height), LauncherBlurGlassView.this.resolveCornerRadiusPx(width, height));
                }
            });
        }
    }

    private void ensureTouchShader() {
        if (this.mTouchShader == null && this.mBlurType != 99 && Build.VERSION.SDK_INT >= 33) {
            try {
                if (!sRuntimeShaderInit) {
                    sRuntimeShaderInit = true;
                    sRuntimeShaderCtor = Class.forName("android.graphics.RuntimeShader").getConstructor(String.class);
                }
                if (sRuntimeShaderCtor != null) {
                    this.mTouchShader = sRuntimeShaderCtor.newInstance(SHADER_TOUCH_LIGHT);
                    if (getWidth() > 0 && getHeight() > 0) {
                        setFloatUniform(this.mTouchShader, "resolution", getWidth(), getHeight());
                    }
                }
            } catch (Throwable th) {
                this.mTouchShader = null;
            }
        }
    }

    private static void ensureMatReflect() {
        if (!sMatReflectInit) {
            sMatReflectInit = true;
            try {
                Class<?> cls = Class.forName("com.oplus.view.material.OplusMaterialUtil");
                Class<?> cls2 = Class.forName("com.oplus.view.material.OplusMaterialEdgeParams");
                Class<?> cls3 = Class.forName("com.oplus.view.material.OplusMaterialCornerParams");
                Class<?> cls4 = Class.forName("com.oplus.view.material.OplusMaterialShadowParams");
                sSetCornerParams = cls.getMethod("setCornerParams", View.class, cls3);
                sSetEdgeParams = cls.getMethod("setEdgeParams", View.class, cls2);
                sSetShadowParams = cls.getMethod("setShadowParams", View.class, cls4);
                sCornerCtor = cls3.getConstructor(Float.TYPE, Float.TYPE);
                sEdgeCtor = cls2.getConstructor(Integer.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
                sShadowCtor = cls4.getConstructor(Integer.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
            } catch (Throwable th) {
            }
            try {
                Class<?> cls5 = Class.forName("com.oplus.view.OplusView");
                sOplusViewCtor = cls5.getConstructor(View.class);
                sSetOverrideLight = cls5.getMethod("setOverrideLightSourceGeometry", Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
            } catch (Throwable th2) {
            }
        }
    }

    private float resolveCornerWeight(float f, float f2, float f3) {
        float fMin = Math.min(f2, f3) / 2.0f;
        return (fMin <= 0.0f || f >= fMin - 1.0f) ? 1.0f : 2.0f;
    }

    private void applyOplusMaterialParams() {
        if (this.mBlurType != 3 && this.mBlurType != 99) {
            int width = getWidth();
            int height = getHeight();
            if (width > 0 && height > 0) {
                ensureMatReflect();
                try {
                    float fResolveCornerRadiusPx = resolveCornerRadiusPx(width, height);
                    float fResolveCornerWeight = resolveCornerWeight(fResolveCornerRadiusPx, width, height);
                    if (sSetCornerParams != null && sCornerCtor != null) {
                        sSetCornerParams.invoke(null, this, sCornerCtor.newInstance(Float.valueOf(fResolveCornerRadiusPx), Float.valueOf(fResolveCornerWeight)));
                    }
                    if (this.mBlurDrawable != null) {
                        this.mStaticMatApplied = true;
                        setClipToOutline(this.mMetaBallActive ? false : true);
                        return;
                    }
                    if (!this.mStaticMatApplied && this.mOplusBgBlurApplied) {
                        this.mStaticMatApplied = true;
                        Object objInvoke = sSetEdgeParams != null ? sSetEdgeParams.invoke(null, this, sEdgeCtor != null ? sEdgeCtor.newInstance(1, Float.valueOf(this.mDensity * 2.5f), Float.valueOf(this.mIsDark ? 0.8f : 0.25f), Float.valueOf(0.0f)) : null) : null;
                        this.mEdgeParamsApplied = !(objInvoke instanceof Boolean) || ((Boolean) objInvoke).booleanValue();
                        Object objInvoke2 = sSetShadowParams != null ? sSetShadowParams.invoke(null, this, sShadowCtor != null ? sShadowCtor.newInstance(1, Float.valueOf(1.0f), Float.valueOf(this.mIsDark ? 0.03f : 0.08f), Float.valueOf(1.0f)) : null) : null;
                        this.mShadowParamsApplied = !(objInvoke2 instanceof Boolean) || ((Boolean) objInvoke2).booleanValue();
                        if (sOplusViewCtor != null && sSetOverrideLight != null) {
                            try {
                                sSetOverrideLight.invoke(sOplusViewCtor.newInstance(this), Float.valueOf(-1.0f), Float.valueOf((-320.0f) * this.mDensity), Float.valueOf(0.0f), Float.valueOf(1600.0f * this.mDensity), Float.valueOf(0.0f));
                            } catch (Throwable th) {
                            }
                        }
                        setClipToOutline(!this.mMetaBallActive);
                    }
                } catch (Throwable th2) {
                }
            }
        }
    }

    private void updateSdfUniforms(float f, float f2) {
        if (this.mBlurType == 3 || this.mBlurDrawable != null || this.mSdfShader == null) {
            return;
        }
        if ((!this.mEdgeParamsApplied || !this.mShadowParamsApplied) && f > 0.0f && f2 > 0.0f) {
            try {
                float fResolveCornerRadiusPx = resolveCornerRadiusPx(f, f2);
                setFloatUniform(this.mSdfShader, "u_commonArray", f, f2, 0.0f, 0.0f, f, f2, fResolveCornerRadiusPx, fResolveCornerRadiusPx, fResolveCornerRadiusPx, fResolveCornerRadiusPx, resolveCornerWeight(fResolveCornerRadiusPx, f, f2), 1.0f);
                float fMax = Math.max(1.0f, this.mDensity) * 0.34f;
                float fMax2 = Math.max(1.0f, f) / fMax;
                float fMax3 = Math.max(1.0f, f2) / fMax;
                float f3 = (this.mDensity * 2.0f) / 8.0f;
                float f4 = f3 * 2.0f;
                float fMax4 = Math.max(f4, 2.0f);
                float fMax5 = Math.max(6.0f * f3, 2.0f) + fMax4;
                float fMax6 = Math.max(f4, 2.0f);
                float fMax7 = Math.max(f3 * 3.0f, 2.0f) + fMax6;
                float[] fArrF = ColorOsGlassBackgroundView.f(0.2f, 0.4f, fMax2, fMax3, 400.0f, 100.0f);
                float[] fArrF2 = ColorOsGlassBackgroundView.f(0.15f, 0.35f, fMax2, fMax3, 400.0f, 100.0f);
                float f5 = this.mIsDark ? 0.15f : 0.8f;
                this.mEdgeUniformArray[0] = 1.0f;
                this.mEdgeUniformArray[1] = 1.0f;
                this.mEdgeUniformArray[2] = 1.0f;
                this.mEdgeUniformArray[3] = fMax4;
                this.mEdgeUniformArray[4] = fMax5;
                this.mEdgeUniformArray[5] = fMax6;
                this.mEdgeUniformArray[6] = fMax7;
                this.mEdgeUniformArray[7] = 0.7f * f5;
                this.mEdgeUniformArray[8] = f5;
                this.mEdgeUniformArray[9] = fArrF[0];
                this.mEdgeUniformArray[10] = fArrF[1];
                this.mEdgeUniformArray[11] = fArrF2[0];
                this.mEdgeUniformArray[12] = fArrF2[1];
                this.mEdgeUniformArray[13] = 0.0f;
                this.mEdgeUniformArray[14] = 4.0f;
                this.mEdgeUniformArray[15] = 0.8f;
                setFloatUniform(this.mSdfShader, "u_edgeArray", this.mEdgeUniformArray);
                setFloatUniform(this.mSdfShader, "u_shadow", 0.0f);
                setFloatUniform(this.mSdfShader, "u_shadowArray", this.mShadowUniformArray);
                setFloatUniform(this.mSdfShader, "u_edge", 1.0f);
            } catch (Throwable th) {
            }
        }
    }

    public void copyBlurParamsFromStockPill(View view) {
        if (view != null) {
            try {
                Class<?> cls = view.getClass();
                Field fieldFindField = findField(cls, "m0");
                Field fieldFindField2 = findField(cls, "n0");
                Field fieldFindField3 = findField(cls, "o0");
                if (fieldFindField != null && fieldFindField2 != null && fieldFindField3 != null) {
                    setBlurParams(fieldFindField.getInt(view), fieldFindField2.getInt(view), fieldFindField3.getInt(view));
                }
            } catch (Throwable th) {
            }
        }
    }

    public void setBlurParams(int i, int i2, int i3) {
        if (!this.mHasBlurParams || this.mBlendMode != i || this.mBlendColor != i2 || this.mMixColor != i3) {
            this.mHasBlurParams = true;
            this.mBlendMode = i;
            this.mBlendColor = i2;
            this.mMixColor = i3;
            if (this.mBlurController != null) {
                applyControllerParams(true);
            }
        }
    }

    public int getBlendMode() {
        return this.mBlendMode;
    }

    public int getBlendColor() {
        return this.mBlendColor;
    }

    public int getMixColor() {
        return this.mMixColor;
    }

    public boolean hasBlurParams() {
        return this.mHasBlurParams;
    }

    public void setMetaBallActive(boolean z) {
        if (this.mMetaBallActive != z) {
            this.mMetaBallActive = z;
            setClipToOutline(!z);
            invalidateOutline();
        }
    }

    public float getLiveCornerRadiusPx() {
        return resolveCornerRadiusPx(getWidth(), getHeight());
    }

    public void setCornerRadiusPx(float f) {
        if (Math.abs(this.mCornerRadiusPx - f) >= 0.35f) {
            this.mCornerRadiusPx = f;
            updateLiveCornerRadius(false);
            invalidateOutline();
            invalidate();
        }
    }

    public void setCornerRadiusDp(float f) {
        setCornerRadiusPx(this.mDensity * f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float resolveCornerRadiusPx(float f, float f2) {
        if (this.mBlurType == 99) {
            return 0.0f;
        }
        float fMin = Math.min(f, f2) * 0.5f;
        if (fMin <= 0.0f) {
            return 0.0f;
        }
        return this.mCornerRadiusPx > 0.0f ? Math.min(this.mCornerRadiusPx, fMin) : fMin;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        expandParentClipping();
        ensureLauncherBlurAttached();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        removeCallbacks(this.mLightAnimStep);
        recycleBlur();
        super.onDetachedFromWindow();
    }

    public void recycleBlur() {
        if (this.mOplusBgBlurApplied && Build.VERSION.SDK_INT >= 31) {
            try {
                Class.forName("com.oplus.view.OplusViewBackgroundRenderEffect").getMethod("setBackgroundRenderEffect", Class.forName("android.graphics.RenderEffect"), View.class).invoke(null, null, this);
            } catch (Throwable th) {
            }
            this.mOplusBgBlurApplied = false;
            this.mStaticMatApplied = false;
        }
        if (this.mBlurController != null) {
            try {
                this.mBlurController.getClass().getMethod("recycle", new Class[0]).invoke(this.mBlurController, new Object[0]);
            } catch (Throwable th2) {
            }
            this.mBlurController = null;
            this.mBlurDrawable = null;
            this.mLastBoostedEffect = null;
            this.mAppliedCornerPx = -1.0f;
        }
    }

    public void refreshBlur() {
        ensureLauncherBlurAttached();
        if (this.mBlurDrawable != null) {
            try {
                this.mBlurDrawable.getClass().getMethod("setBlurAlpha", Float.TYPE).invoke(this.mBlurDrawable, Float.valueOf(this.mBlurType == 99 ? 0.3f : 1.0f));
            } catch (Throwable th) {
            }
        }
        if (this.mBlurController != null || this.mOplusBgBlurApplied) {
            applyControllerParams(true);
        }
        invalidate();
    }

    public void fadeInGlassSmoothly(long j) {
        if (this.mGlassFadeAnim != null) {
            this.mGlassFadeAnim.cancel();
            this.mGlassFadeAnim = null;
        }
        refreshBlur();
        final float f = this.mBlurType == 99 ? 0.3f : 1.0f;
        setAlpha(1.0f);
        this.mTransitionTintAlpha = 1.0f;
        if (this.mBlurDrawable != null) {
            try {
                this.mBlurDrawable.getClass().getMethod("setBlurAlpha", Float.TYPE).invoke(this.mBlurDrawable, Float.valueOf(0.0f));
            } catch (Throwable th) {
            }
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mGlassFadeAnim = valueAnimatorOfFloat;
        valueAnimatorOfFloat.setDuration(j);
        if (Build.VERSION.SDK_INT >= 21) {
            valueAnimatorOfFloat.setInterpolator(new PathInterpolator(0.22f, 0.85f, 0.25f, 1.0f));
        } else {
            valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator(2.0f));
        }
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.LauncherBlurGlassView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                LauncherBlurGlassView.this.mTransitionTintAlpha = Math.max(0.0f, 1.0f - fFloatValue);
                if (LauncherBlurGlassView.this.mBlurDrawable != null) {
                    try {
                        LauncherBlurGlassView.this.mBlurDrawable.getClass().getMethod("setBlurAlpha", Float.TYPE).invoke(LauncherBlurGlassView.this.mBlurDrawable, Float.valueOf(fFloatValue * f));
                    } catch (Throwable th2) {
                    }
                }
                LauncherBlurGlassView.this.invalidate();
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.LauncherBlurGlassView.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                LauncherBlurGlassView.this.mTransitionTintAlpha = 0.0f;
                LauncherBlurGlassView.this.invalidate();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                LauncherBlurGlassView.this.mTransitionTintAlpha = 0.0f;
            }
        });
        valueAnimatorOfFloat.start();
    }

    private void expandParentClipping() {
        ViewParent parent = getParent();
        for (int i = 0; (parent instanceof ViewGroup) && i < 3; i++) {
            ViewGroup viewGroup = (ViewGroup) parent;
            viewGroup.setClipChildren(false);
            viewGroup.setClipToPadding(false);
            if (viewGroup.getId() != 16908290) {
                parent = viewGroup.getParent();
            } else {
                return;
            }
        }
    }

    private boolean applyOplusBackgroundRenderEffect() {
        boolean z = false;
        if (Build.VERSION.SDK_INT < 31) {
            return false;
        }
        try {
            Class<?> cls = Class.forName("android.graphics.RenderEffect");
            Enum enumValueOf = Enum.valueOf(Shader.TileMode.class, "MIRROR");
            float f = this.mBlurType == 99 ? 8.0f : 42.0f * this.mDensity;
            Class.forName("com.oplus.view.OplusViewBackgroundRenderEffect").getMethod("setBackgroundRenderEffect", cls, View.class).invoke(null, cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class).invoke(null, Float.valueOf(f), Float.valueOf(f), enumValueOf), this);
            z = true;
            return true;
        } catch (Throwable th) {
            XposedBridge.log("[OpenKlimtGlass] OplusViewBackgroundRenderEffect error: " + th);
            return z;
        }
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        int visibility = getVisibility();
        super.setVisibility(i);
        if (i == 0 && visibility != 0 && this.mBlurController == null && getWidth() > 0 && getHeight() > 0) {
            ensureLauncherBlurAttached();
        }
    }

    private void ensureLauncherBlurAttached() {
        if (getVisibility() == 0) {
            if (this.mBlurType != 3 && this.mBlurType != 12 && !this.mOplusBgBlurApplied && getWidth() > 0 && getHeight() > 0) {
                this.mOplusBgBlurApplied = applyOplusBackgroundRenderEffect();
            }
            if (this.mBlurController == null && this.mLauncherActivity != null) {
                try {
                    if (!sBlurFactoryReflectInit) {
                        sBlurFactoryReflectInit = true;
                        sPrepBlurBase = Class.forName("com.android.launcher3.uioverrides.states.blurdrawable.BlurBaseFactory", false, this.mLauncherCl).getMethod("prepareBlurBase", View.class, Context.class, Boolean.TYPE, Boolean.TYPE, Integer.TYPE, Boolean.TYPE);
                        try {
                            Class<?> cls = Class.forName("com.android.launcher3.uioverrides.states.blurdrawable.BlurTransitionDrawable", false, this.mLauncherCl);
                            try {
                                sMultiBlend5 = cls.getMethod("setMultiBlendColor$default", cls, Boolean.TYPE, Integer.TYPE, Integer.TYPE, Object.class);
                            } catch (Throwable th) {
                                sMultiBlend4 = cls.getMethod("setMultiBlendColor$default", cls, Boolean.TYPE, Integer.TYPE, Integer.TYPE);
                            }
                        } catch (Throwable th2) {
                        }
                    }
                    if (sPrepBlurBase != null) {
                        Object objInvoke = sPrepBlurBase.invoke(null, this, this.mLauncherActivity, true, false, Integer.valueOf(this.mBlurType == 99 ? 9 : this.mBlurType), false);
                        if (objInvoke != null) {
                            this.mBlurController = objInvoke;
                            if (sGetBlurDrawable == null) {
                                sGetBlurDrawable = objInvoke.getClass().getMethod("getBlurDrawable", new Class[0]);
                            }
                            Object objInvoke2 = sGetBlurDrawable.invoke(objInvoke, new Object[0]);
                            if (objInvoke2 instanceof Drawable) {
                                this.mBlurDrawable = (Drawable) objInvoke2;
                                setBackground(this.mBlurDrawable);
                                try {
                                    if (sSetIgnorePageScrollBlurAnim == null) {
                                        sSetIgnorePageScrollBlurAnim = objInvoke2.getClass().getMethod("setIgnorePageScrollBlurAnim", Boolean.TYPE);
                                    }
                                    sSetIgnorePageScrollBlurAnim.invoke(objInvoke2, true);
                                } catch (Throwable th3) {
                                }
                                try {
                                    if (sSetBlurAlpha == null) {
                                        sSetBlurAlpha = objInvoke2.getClass().getMethod("setBlurAlpha", Float.TYPE);
                                    }
                                    sSetBlurAlpha.invoke(objInvoke2, Float.valueOf(this.mBlurType == 99 ? 0.3f : 1.0f));
                                } catch (Throwable th4) {
                                }
                                try {
                                    if (sMultiBlend5 != null) {
                                        sMultiBlend5.invoke(null, objInvoke2, false, 0, 6, null);
                                    } else if (sMultiBlend4 != null) {
                                        sMultiBlend4.invoke(null, objInvoke2, false, 0, 6);
                                    }
                                } catch (Throwable th5) {
                                }
                            }
                            applyControllerParams(true);
                        }
                    }
                } catch (Throwable th6) {
                    XposedBridge.log("[OpenKlimtGlass] BlurBaseFactory attach failed: " + th6);
                }
            }
        }
    }

    private void boostBackdropBlurStrength() {
    }

    private void applyControllerParams(boolean z) {
        if (this.mBlurController != null) {
            try {
                if (this.mHasBlurParams) {
                    this.mBlurController.getClass().getMethod("setBlurParams", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(this.mBlurController, Integer.valueOf(this.mBlendMode), Integer.valueOf(this.mBlendColor), Integer.valueOf(this.mMixColor));
                }
                updateLiveCornerRadius(z);
            } catch (Throwable th) {
            }
        }
    }

    public void flushCornerRadius() {
        updateLiveCornerRadius(true);
        invalidateOutline();
    }

    private void updateLiveCornerRadius(boolean z) {
        if (this.mBlurController != null || this.mOplusBgBlurApplied) {
            int width = getWidth();
            int height = getHeight();
            if (width > 0 && height > 0) {
                float fResolveCornerRadiusPx = resolveCornerRadiusPx(width, height);
                if (z || Math.abs(this.mAppliedCornerPx - fResolveCornerRadiusPx) >= 0.8f) {
                    this.mAppliedCornerPx = fResolveCornerRadiusPx;
                    if (this.mBlurController != null && (z || this.mAppliedBlurCtrlCornerPx < 0.0f)) {
                        this.mAppliedBlurCtrlCornerPx = fResolveCornerRadiusPx;
                        try {
                            if (!sBlurCornerReflectInit) {
                                sBlurCornerReflectInit = true;
                                sSetBlurCornerMethod = this.mBlurController.getClass().getMethod("setBlurCornerRadius", Float.TYPE, Boolean.TYPE, Class.forName("com.android.launcher3.model.data.ItemInfo", false, this.mLauncherCl), Boolean.TYPE);
                                sBlurApplyMethod = this.mBlurController.getClass().getMethod("apply", new Class[0]);
                            }
                            if (sSetBlurCornerMethod != null && sBlurApplyMethod != null) {
                                sSetBlurCornerMethod.invoke(this.mBlurController, Float.valueOf(fResolveCornerRadiusPx), false, null, false);
                                sBlurApplyMethod.invoke(this.mBlurController, new Object[0]);
                                if (this.mLastBoostedEffect == null) {
                                    boostBackdropBlurStrength();
                                }
                            }
                        } catch (Throwable th) {
                        }
                    }
                    if (this.mBlurType != 3) {
                        if (z || !this.mStaticMatApplied) {
                            applyOplusMaterialParams();
                            updateSdfUniforms(width, height);
                        }
                    }
                }
            }
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        if (i > 0 && i2 > 0) {
            ensureLauncherBlurAttached();
            if (this.mBlurDrawable != null && getBackground() != this.mBlurDrawable) {
                setBackground(this.mBlurDrawable);
            } else if (this.mBlurDrawable == null) {
                setBackground(new ColorDrawable(0));
            }
            updateLiveCornerRadius(false);
            if (this.mBlurType != 3 && !this.mStaticMatApplied) {
                applyOplusMaterialParams();
                updateSdfUniforms(i, i2);
            }
            if (this.mTouchShader != null) {
                setFloatUniform(this.mTouchShader, "resolution", i, i2);
            }
            invalidateOutline();
        }
    }

    public void onTouchDown(float f, float f2) {
        ensureTouchShader();
        this.mTouchLightX = f;
        this.mTouchLightY = f2;
        this.mTouchLightTarget = 1.0f;
        this.mIsTouching = true;
        removeCallbacks(this.mLightAnimStep);
        postOnAnimation(this.mLightAnimStep);
    }

    public void onTouchMove(float f, float f2) {
        if (this.mIsTouching && this.mTouchShader != null && this.mTouchLightIntensity > 0.005f) {
            float f3 = f - this.mTouchLightX;
            float f4 = f2 - this.mTouchLightY;
            if ((f3 * f3) + (f4 * f4) >= 9.0f) {
                this.mTouchLightX = f;
                this.mTouchLightY = f2;
                invalidate();
            }
        }
    }

    public void onTouchUp() {
        if (this.mIsTouching || this.mTouchLightIntensity > 0.005f || this.mTouchLightTarget > 0.005f) {
            this.mTouchLightTarget = 0.0f;
            this.mIsTouching = false;
            removeCallbacks(this.mLightAnimStep);
            postOnAnimation(this.mLightAnimStep);
        }
    }

    @Override // android.view.View
    public void draw(Canvas canvas) {
        if (this.mBlurType != 3 && this.mBlurType != 99 && this.mBlurDrawable != null) {
            int width = getWidth();
            int height = getHeight();
            if (width > 0 && height > 0) {
                Rect bounds = this.mBlurDrawable.getBounds();
                if (bounds.left != 0 || bounds.top != 0 || bounds.right != width || bounds.bottom != height) {
                    this.mBlurDrawable.setBounds(0, 0, width, height);
                }
                boostBackdropBlurStrength();
            }
        }
        super.draw(canvas);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width > 0 && height > 0) {
            if (this.mBlurDrawable == null && !this.mOplusBgBlurApplied) {
                float fResolveCornerRadiusPx = resolveCornerRadiusPx(width, height);
                this.mFallbackPaint.setColor(this.mIsDark ? -1725421524 : -1192037641);
                canvas.drawRoundRect(0.0f, 0.0f, width, height, fResolveCornerRadiusPx, fResolveCornerRadiusPx, this.mFallbackPaint);
            }
            if (this.mTransitionTintAlpha > 0.005f) {
                this.mTransitionTintPaint.setColor((Math.max(0, Math.min(255, Math.round(85.0f * this.mTransitionTintAlpha))) << 24) | 12106948);
                float fResolveCornerRadiusPx2 = resolveCornerRadiusPx(width, height);
                canvas.drawRoundRect(0.0f, 0.0f, width, height, fResolveCornerRadiusPx2, fResolveCornerRadiusPx2, this.mTransitionTintPaint);
            }
            if (this.mBlurType != 3 && this.mBlurDrawable == null && ((!this.mEdgeParamsApplied || !this.mShadowParamsApplied) && this.mSdfShader != null && canvas.isHardwareAccelerated())) {
                Object obj = this.mSdfShader;
                float[] fArr = new float[1];
                fArr[0] = this.mEdgeParamsApplied ? 0.0f : 1.0f;
                setFloatUniform(obj, "u_edge", fArr);
                Object obj2 = this.mSdfShader;
                float[] fArr2 = new float[1];
                fArr2[0] = this.mShadowParamsApplied ? 0.0f : 1.0f;
                setFloatUniform(obj2, "u_shadow", fArr2);
                this.mSdfPaint.setShader((Shader) this.mSdfShader);
                canvas.drawPaint(this.mSdfPaint);
                this.mSdfPaint.setShader(null);
            }
            if (this.mTouchShader != null && this.mTouchLightIntensity > 0.005f && canvas.isHardwareAccelerated()) {
                try {
                    setFloatUniform(this.mTouchShader, "u_lightPosAndHeight", this.mTouchLightX, this.mTouchLightY, 460.0f, 0.14f * this.mTouchLightIntensity);
                    setFloatUniform(this.mTouchShader, "u_lightColorAndAmbient", 1.0f, 1.0f, 1.0f, 0.4f);
                    setFloatUniform(this.mTouchShader, "u_lightingParams", 0.4f, 200.0f, 0.0f, 0.0f);
                    float fResolveCornerRadiusPx3 = resolveCornerRadiusPx(width, height);
                    this.mTouchPaint.setShader((Shader) this.mTouchShader);
                    canvas.drawRoundRect(0.0f, 0.0f, width, height, fResolveCornerRadiusPx3, fResolveCornerRadiusPx3, this.mTouchPaint);
                    this.mTouchPaint.setShader(null);
                } catch (Throwable th) {
                }
            }
        }
    }

    private static Field findField(Class<?> cls, String str) {
        while (cls != null && cls != Object.class) {
            try {
                Field declaredField = cls.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    private static void setFloatUniform(Object obj, String str, float... fArr) {
        if (obj != null && fArr != null) {
            try {
                if (!sUniformReflectInit) {
                    sUniformReflectInit = true;
                    Class<?> cls = obj.getClass();
                    sUniform1f = cls.getMethod("setFloatUniform", String.class, Float.TYPE);
                    sUniform2f = cls.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE);
                    sUniform4f = cls.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
                    sUniformArr = cls.getMethod("setFloatUniform", String.class, float[].class);
                }
                if (fArr.length == 1 && sUniform1f != null) {
                    sUniform1f.invoke(obj, str, Float.valueOf(fArr[0]));
                    return;
                }
                if (fArr.length == 2 && sUniform2f != null) {
                    sUniform2f.invoke(obj, str, Float.valueOf(fArr[0]), Float.valueOf(fArr[1]));
                    return;
                }
                if (fArr.length == 4 && sUniform4f != null) {
                    sUniform4f.invoke(obj, str, Float.valueOf(fArr[0]), Float.valueOf(fArr[1]), Float.valueOf(fArr[2]), Float.valueOf(fArr[3]));
                } else if (sUniformArr != null) {
                    sUniformArr.invoke(obj, str, fArr);
                }
            } catch (Throwable th) {
            }
        }
    }
}
