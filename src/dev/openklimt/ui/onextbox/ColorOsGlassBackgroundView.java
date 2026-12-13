package dev.openklimt.ui.onextbox;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import dev.openklimt.NativeEngine;
import dev.openklimt.SettingsActivity;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class ColorOsGlassBackgroundView extends View {
    public static final String SHADER_CAPSULE_SDF = "uniform float u_commonArray[12];\nuniform float u_shadow;\nuniform float u_shadowArray[16];\nuniform float u_edge;\nuniform float u_edgeArray[16];\n\nconst float EPS = 1e-6;\nconst float EFFECT_PARAM_THRESHOLD = 0.001;\nconst float DEFAULT_TRANSITION_PIXELS = 4.0;\nconst float kAbs = 1.0;\nconst float rRef = 80.0;\nconst float kMax = 26.6;\nconst float junctionXBand = 70.0;\nconst float junctionYBand = 60.0;\n\nstruct CommonDataRect {\n    vec2 halfResolution;\n    vec2 pos;\n    vec2 halfSize;\n    float coner;\n    float weight;\n    float preCalcMinC;\n};\n\nfloat getQuadrantValue(vec2 pos, vec4 values) {\n    vec2 s = step(vec2(0.0), pos);\n    float valueTop = mix(values.x, values.y, s.x);\n    float valueBot = mix(values.w, values.z, s.x);\n    return mix(valueTop, valueBot, s.y);\n}\n\nfloat noise(vec2 p) {\n    return fract(sin(dot(p.yx, vec2(79.1214, 78.233))) * 43760.5453);\n}\n\nfloat softLight(float A, float B) {\n    float l = B - (1.0 - 2.0 * A) * B * (1.0 - B);\n    float h = B + (2.0 * A - 1.0) * (sqrt(B) - B);\n    return mix(l, h, step(0.5, A));\n}\n\nfloat smoothAbs(float x, float k) {\n    return sqrt(x * x + k * k);\n}\n\nfloat smoothMaxSqrt(float a, float b, float k) {\n    float d = a - b;\n    return 0.5 * (a + b + sqrt(d * d + k * k));\n}\n\nfloat sdCapsule(vec2 pLocal, vec2 halfSize, inout float zoneCap, inout float transitionPixels) {\n    bool isVertical = halfSize.x < halfSize.y;\n    vec2 hs = isVertical ? halfSize.yx : halfSize;\n    vec2 pl = isVertical ? pLocal.yx : pLocal;\n    vec2 q = vec2(smoothAbs(pl.x, kAbs), smoothAbs(pl.y, kAbs));\n    float r = hs.y;\n    float a = max(hs.x - r, 0.0);\n    zoneCap = abs(pl.x) - a;\n    float scale = r * 0.0125;\n    float kMaxEff = kMax * scale;\n    float xBandEff = junctionXBand * scale;\n    float yBandEff = junctionYBand * scale;\n    transitionPixels = max(DEFAULT_TRANSITION_PIXELS, xBandEff);\n    float s = q.x - a;\n    float xHard = max(s, 0.0);\n    float xSoft = kMaxEff > 0.0 ? smoothMaxSqrt(s, 0.0, kMaxEff) : xHard;\n    float wx = 1.0 - smoothstep(0.0, max(xBandEff, 1e-3), abs(s));\n    float wy = smoothstep(r - max(yBandEff, 1e-3), r, q.y);\n    float w = clamp(wx * wy, 0.0, 1.0);\n    float x = mix(xHard, xSoft, w);\n    return length(vec2(x, q.y)) - r;\n}\n\nfloat powFast(float x, float n) {\n    x = max(x, 1e-8);\n    return exp2(log2(x) * n);\n}\n\nfloat lpNorm(vec2 v, float n) {\n    v = abs(v);\n    float m = max(v.x, v.y);\n    if (m < 1e-8) return 0.0;\n    vec2 u = v / m;\n    float s = powFast(u.x, n) + powFast(u.y, n);\n    return m * exp2(log2(max(s, EPS)) / n);\n}\n\nfloat lpNorm4(vec2 v) {\n    v = abs(v);\n    vec2 v2 = v * v;\n    vec2 v4 = v2 * v2;\n    return sqrt(sqrt(max(v4.x + v4.y, 0.0)));\n}\n\nfloat sdRoundRect(vec2 p, vec2 halfSize, float r, float n, inout vec2 q) {\n    q = abs(p) - halfSize + vec2(r);\n    float nClamped = max(n, 2.0);\n    float dCorner = abs(nClamped - 4.0) < 1e-3\n        ? lpNorm4(max(q, 0.0))\n        : lpNorm(max(q, 0.0), nClamped);\n    if (q.x > 0.0 && q.y > 0.0) return dCorner - r;\n    return max(q.x, q.y) - r;\n}\n\nfloat smoothSDF_D(vec2 p, vec2 b, float corner, float weight, inout float aaFactor) {\n    float rectSdf = 0.0;\n    float dCornerZone = 0.0;\n    vec2 qRect = vec2(0.0);\n    float transitionPixels = DEFAULT_TRANSITION_PIXELS;\n    if (weight < 2.0) {\n        float zoneCap = 0.0;\n        if (weight > 1.005) {\n            float t = smoothstep(2.0, 1.0, weight);\n            float dG2 = sdRoundRect(p, b, corner, 2.0, qRect);\n            float zoneG2 = min(qRect.x, qRect.y);\n            float dCapsule = sdCapsule(p, b, zoneCap, transitionPixels);\n            rectSdf = mix(dG2, dCapsule, t);\n            dCornerZone = mix(zoneG2, zoneCap, t);\n        } else {\n            rectSdf = sdCapsule(p, b, zoneCap, transitionPixels);\n            dCornerZone = zoneCap;\n        }\n    } else {\n        rectSdf = sdRoundRect(p, b, corner, weight, qRect);\n        dCornerZone = min(qRect.x, qRect.y);\n    }\n    aaFactor = smoothstep(-transitionPixels - 2.0, -transitionPixels * 0.2, dCornerZone);\n    return rectSdf;\n}\n\nvec4 blendShadowColor(CommonDataRect rectData, vec4 color, float d, vec2 fragCoord) {\n    vec3 fadeColorRgb = vec3(u_shadowArray[0], u_shadowArray[1], u_shadowArray[2]);\n    vec3 fadeAlphaParams = vec3(u_shadowArray[3], u_shadowArray[4], u_shadowArray[5]);\n    float fadeIn = u_shadowArray[6];\n    vec2 fadeOffset = vec2(u_shadowArray[7], u_shadowArray[8]);\n    vec2 fadeScale = vec2(u_shadowArray[9], u_shadowArray[10]);\n    float fadeInPara1 = u_shadowArray[11];\n    float fadeInPara2 = u_shadowArray[12];\n    float fadeAlpha = 0.0;\n    if (any(greaterThan(fadeAlphaParams.xy, vec2(EFFECT_PARAM_THRESHOLD)))) {\n        vec2 posNew = rectData.pos - fadeOffset;\n        float fadeCorner = getQuadrantValue(\n            posNew,\n            vec4(u_commonArray[6], u_commonArray[7], u_commonArray[8], u_commonArray[9])\n        );\n        float fadeLine = -fadeIn;\n        float fadeSdf = fadeLine;\n        vec2 halfSizeFade = rectData.halfSize * fadeScale;\n        fadeCorner = min(min(halfSizeFade.x, halfSizeFade.y), max(fadeIn * 1.2, fadeCorner));\n        if (rectData.weight < 2.0 || any(greaterThan(abs(posNew), halfSizeFade - vec2(fadeCorner)))) {\n            float shadowAaFactor = 1.0;\n            fadeSdf = smoothSDF_D(posNew, halfSizeFade, fadeCorner, rectData.weight, shadowAaFactor);\n            float alpha = smoothstep(fadeLine, 0.0, fadeSdf);\n            if (fadeInPara2 > EFFECT_PARAM_THRESHOLD) {\n                alpha = pow(alpha, fadeInPara1) * fadeInPara2 + (1.0 - fadeInPara2) * alpha;\n            }\n            fadeAlpha = alpha * (fadeAlphaParams.x - fadeAlphaParams.y) + fadeAlphaParams.y;\n        } else {\n            fadeAlpha = fadeAlphaParams.y;\n        }\n    }\n    vec2 uvPos = fragCoord.xy * 0.013;\n    float n = clamp((noise(uvPos) - 0.5) * 0.01 + 0.5, 0.0, 1.0);\n    fadeAlpha = clamp(softLight(n, fadeAlpha), 0.0, 1.0);\n    vec4 fadeColor = vec4(fadeColorRgb, fadeAlpha);\n    fadeColor.rgb *= fadeColor.a;\n    vec4 result = vec4(0.0);\n    result.rgb = color.rgb * (1.0 - fadeColor.a) + fadeColor.rgb;\n    result.a = color.a * (1.0 - fadeColor.a) + fadeColor.a;\n    return result;\n}\n\nfloat getDis(vec2 pos, vec2 halfsize) {\n    vec2 rect = abs(pos - halfsize);\n    return rect.x + rect.y;\n}\n\nvec4 blendEdge(CommonDataRect rectData, vec4 color, float d) {\n    vec3 lineColorRgb = vec3(u_edgeArray[0], u_edgeArray[1], u_edgeArray[2]);\n    vec2 lineNear = vec2(u_edgeArray[3], u_edgeArray[4]);\n    vec2 lineFar = vec2(u_edgeArray[5], u_edgeArray[6]);\n    vec2 lineAlphaParams = vec2(u_edgeArray[7], u_edgeArray[8]);\n    vec4 lineFade = vec4(u_edgeArray[9], u_edgeArray[10], u_edgeArray[11], u_edgeArray[12]);\n    float angle = u_edgeArray[13];\n    float para1 = u_edgeArray[14];\n    float para2 = u_edgeArray[15];\n    if (d < -max(lineNear.y, lineFar.y)) return color;\n    float distanceAll = (rectData.halfSize.x + rectData.halfSize.y) * 2.0;\n    vec2 halfSize = rectData.halfSize;\n    float ratio = mod(angle + rectData.halfSize.x / distanceAll * 0.5 + 0.5, 1.0);\n    vec2 dirPos = normalize(rectData.pos);\n    vec2 dirAbsPos = abs(dirPos);\n    vec2 posN = min(\n        vec2(dirAbsPos.xy * halfSize.yx / max(vec2(EFFECT_PARAM_THRESHOLD), dirAbsPos.yx)),\n        halfSize\n    ) * sign(dirPos);\n    vec2 halfSizeSymbol = vec2(-halfSize.y, halfSize.x);\n    float flag = mix(-1.0, 1.0, step(ratio, 0.5)) * dot(halfSizeSymbol, posN);\n    float disPoint = distanceAll * min(ratio, 1.0 - ratio) * 2.0;\n    float disPos = getDis(posN, halfSize);\n    float distanceNear = mix(disPoint + disPos, abs(disPoint - disPos), step(0.0, flag));\n    distanceNear = min(2.0 * distanceAll - distanceNear, distanceNear);\n    float nearAlpha = lineAlphaParams.x * smoothstep(\n        lineFade.y * distanceAll,\n        lineFade.x * distanceAll,\n        distanceNear\n    );\n    float farAlpha = lineAlphaParams.y * smoothstep(\n        lineFade.w * distanceAll,\n        lineFade.z * distanceAll,\n        distanceAll - distanceNear\n    );\n    float nearSdf = smoothstep(-lineNear.y, -lineNear.x, d);\n    float farSdf = smoothstep(-lineFar.y, -lineFar.x, d);\n    if (para2 > EFFECT_PARAM_THRESHOLD) {\n        nearSdf = pow(nearSdf, para1) * para2 + (1.0 - para2) * nearSdf;\n        farSdf = pow(farSdf, para1) * para2 + (1.0 - para2) * farSdf;\n    }\n    float lineAlpha = clamp(nearAlpha * nearSdf + farAlpha * farSdf, 0.0, 1.0);\n    vec4 lineColor = vec4(lineColorRgb, lineAlpha);\n    lineColor.rgb *= lineColor.a;\n    vec4 result = vec4(0.0);\n    result.rgb = color.rgb * (1.0 - lineColor.a) + lineColor.rgb;\n    result.a = color.a * (1.0 - lineColor.a) + lineColor.a;\n    return result;\n}\n\nvec4 main(vec2 fragCoord) {\n    float antiAliasing = u_commonArray[11];\n    CommonDataRect rectData;\n    rectData.halfResolution = vec2(u_commonArray[0], u_commonArray[1]) * 0.5;\n    rectData.pos = vec2(fragCoord.x, u_commonArray[1] - fragCoord.y)\n        - vec2(u_commonArray[2], u_commonArray[3])\n        - rectData.halfResolution;\n    rectData.halfSize = vec2(u_commonArray[4], u_commonArray[5]) * 0.5;\n    vec2 s = step(vec2(0.0), rectData.pos);\n    float rTop = mix(u_commonArray[6], u_commonArray[7], s.x);\n    float rBot = mix(u_commonArray[9], u_commonArray[8], s.x);\n    rectData.coner = mix(rTop, rBot, s.y);\n    rectData.weight = u_commonArray[10];\n    rectData.preCalcMinC = min(rectData.halfSize.x, rectData.halfSize.y);\n    float aaFactor = 1.0;\n    float d = smoothSDF_D(\n        rectData.pos,\n        rectData.halfSize,\n        rectData.coner,\n        rectData.weight,\n        aaFactor\n    );\n    float aa = mix(EPS, 1.0, aaFactor);\n    float shape = 1.0 - smoothstep(-aa, aa, d);\n    if (shape < EFFECT_PARAM_THRESHOLD) return vec4(0.0);\n    vec4 color = vec4(0.0);\n    if (u_shadow > 0.5) color = blendShadowColor(rectData, color, d, fragCoord);\n    if (u_edge > 0.5) color = blendEdge(rectData, color, d);\n    return color * shape;\n}\n";
    private static final String SHADER_TOUCH_LIGHT = "uniform vec4 u_lightPosAndHeight;\nuniform vec4 u_lightColorAndAmbient;\nuniform vec4 u_lightingParams;\nuniform vec2 resolution;\n\nfloat luminance(vec3 c) {\n    return dot(c, vec3(0.299, 0.587, 0.114));\n}\n\nfloat max3(vec3 v) {\n    return max(max(v.r, v.g), v.b);\n}\n\nfloat noise(vec2 p) {\n    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);\n}\n\nfloat softLight(float A, float B) {\n    float l = B - (1.0 - 2.0 * A) * B * (1.0 - B);\n    float h = B + (2.0 * A - 1.0) * (sqrt(B) - B);\n    return mix(l, h, step(0.5, A));\n}\n\nfloat dither(vec2 coord, float ditherN) {\n    float n1 = fract(sin(dot(coord, vec2(12.9898, 78.233))) * 43758.5453);\n    float n2 = fract(sin(dot(coord + vec2(1.0), vec2(12.9898, 78.233))) * 43758.5453);\n    return (n1 + n2 - 1.0) * ditherN / 255.0;\n}\n\nhalf4 main(float2 fragCoord) {\n    float2 lightP = u_lightPosAndHeight.xy;\n    float radius = u_lightPosAndHeight.z;\n    float intensity = u_lightPosAndHeight.w;\n\n    vec3 lightCol = u_lightColorAndAmbient.rgb;\n    float ambientStr = u_lightColorAndAmbient.w;\n    float diffuseStr = u_lightingParams.x;\n    float lightH = u_lightingParams.y;\n    float noise_exp = u_lightingParams.z;\n    float ditherN = u_lightingParams.w;\n    const float lightIntensity = 1.5;\n\n    vec2 delta = fragCoord - lightP;\n    vec3 L = vec3(delta, lightH);\n    float dist = length(L);\n    L = normalize(L);\n\n    vec3 N = vec3(0.0, 0.0, 1.0);\n    float diff = max(dot(N, L), 0.0);\n    vec3 lighting = (ambientStr + diffuseStr * diff) * lightCol;\n    if (dist >= radius) {\n        return half4(0.0, 0.0, 0.0, 0.0);\n    }\n\n    float att = smoothstep(1.0, 0.0, dist / radius) * step(dist, radius);\n    lighting *= att * lightIntensity * intensity;\n    float alpha = clamp(luminance(lighting), 0.0, 1.0);\n\n    float postOn = max(step(0.001, noise_exp), step(0.001, ditherN));\n    vec3 postLighting = lighting;\n    float postAlpha = alpha;\n\n    float noiseOn = step(0.001, noise_exp);\n    vec2 uv_pos = fragCoord * 9.259e-4;\n    float n = clamp((noise(uv_pos) - 0.5) * noise_exp + 0.5, 0.0, 1.0);\n    float mask = max3(postLighting);\n    float fadeAlpha = clamp(softLight(n, mask), 0.0, 1.0);\n    float noiseDelta = clamp(abs(fadeAlpha - mask), 0.0, 1.0);\n    postLighting += vec3(noiseDelta) * noiseOn;\n\n    float ditherOn = step(0.001, ditherN);\n    float d = dither(fragCoord, ditherN);\n    postLighting += vec3(d) * ditherOn;\n    postAlpha = mix(postAlpha, clamp(postAlpha + d, 0.0, 1.0), ditherOn);\n\n    lighting = mix(lighting, postLighting, postOn);\n    alpha = mix(alpha, postAlpha, postOn);\n    return half4(lighting, alpha);\n}\n";
    private static final String TAG = "ColorOsBlur";
    private static Constructor<?> sCornerCtor;
    private static Constructor<?> sEdgeCtor;
    private static boolean sMatReflectInit = false;
    private static Method sSetCornerParams;
    private static Method sSetEdgeParams;
    private static Method sSetShadowParams;
    private static Constructor<?> sShadowCtor;
    private boolean mBlurApplied;
    private float mBlurRadius;
    private float mCornerRadiusDp;
    private int mCustomColor1;
    private int mCustomColor2;
    private final float mDensity;
    private boolean mEdgeParamsApplied;
    private float mEdgeRecess = 0.0f;
    private final float[] mEdgeUniformArray;

    public void setEdgeHighlightRecess(float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        if (Math.abs(clamped - this.mEdgeRecess) > 0.01f || (clamped == 0.0f && this.mEdgeRecess != 0.0f)) {
            this.mEdgeRecess = clamped;
            if (this.mBlurApplied) {
                applyOplusMaterialParams();
            }
            invalidate();
        }
    }
    private Drawable mExternalBlurDrawable;
    private final Paint mFallbackPaint;
    private boolean mHasCustomBlurColors;
    private final boolean mIsDark;
    private boolean mIsTouching;
    private final Runnable mLightAnimStep;
    private boolean mMetaBallActive;
    private final Paint mSdfPaint;
    private Object mSdfShader;
    private boolean mShadowParamsApplied;
    private final float[] mShadowUniformArray;
    private float mTouchLightIntensity;
    private float mTouchLightTarget;
    private float mTouchLightX;
    private float mTouchLightY;
    private final Paint mTouchPaint;
    private Object mTouchShader;

    static /* synthetic */ float access$416(ColorOsGlassBackgroundView colorOsGlassBackgroundView, float f) {
        float f2 = colorOsGlassBackgroundView.mTouchLightIntensity + f;
        colorOsGlassBackgroundView.mTouchLightIntensity = f2;
        return f2;
    }

    public void setMetaBallActive(boolean z) {
        if (this.mMetaBallActive != z) {
            this.mMetaBallActive = z;
            setClipToOutline((z || this.mEdgeParamsApplied) ? false : true);
        }
    }

    public void setCornerRadiusDp(float f) {
        if (Math.abs(this.mCornerRadiusDp - f) >= 0.25f) {
            this.mCornerRadiusDp = f;
            if (getWidth() > 0 && getHeight() > 0) {
                applyOplusMaterialParams();
                invalidateOutline();
                invalidate();
            }
        }
    }

    public void refreshBlur() {
        if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
            applyColorOsSystemBlur();
        }
    }

    public void setBlurRadius(float f) {
        this.mBlurRadius = f;
        if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
            applyColorOsSystemBlur();
        }
    }

    public void setCustomBlurColors(int i, int i2) {
        this.mHasCustomBlurColors = true;
        this.mCustomColor1 = i;
        this.mCustomColor2 = i2;
        if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
            applyColorOsSystemBlur();
        }
    }

    public ColorOsGlassBackgroundView(Context context) {
        this(context, !SettingsActivity.sIsLightTheme, 31.0f);
    }

    public ColorOsGlassBackgroundView(Context context, boolean z, float f) {
        super(context);
        this.mSdfPaint = new Paint(1);
        this.mTouchPaint = new Paint(1);
        this.mFallbackPaint = new Paint(1);
        this.mEdgeUniformArray = new float[16];
        this.mShadowUniformArray = new float[16];
        this.mBlurApplied = false;
        this.mBlurRadius = 25.0f;
        this.mMetaBallActive = false;
        this.mHasCustomBlurColors = false;
        this.mCustomColor1 = 0;
        this.mCustomColor2 = 0;
        this.mEdgeParamsApplied = false;
        this.mShadowParamsApplied = false;
        this.mTouchLightIntensity = 0.0f;
        this.mTouchLightTarget = 0.0f;
        this.mTouchLightX = 0.0f;
        this.mTouchLightY = 0.0f;
        this.mIsTouching = false;
        this.mExternalBlurDrawable = null;
        this.mLightAnimStep = new Runnable() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView.3
            @Override // java.lang.Runnable
            public void run() {
                ColorOsGlassBackgroundView.access$416(ColorOsGlassBackgroundView.this, Math.min(1.0f, (ColorOsGlassBackgroundView.this.mIsTouching ? 16.0f : 24.0f) * 0.032f) * (ColorOsGlassBackgroundView.this.mTouchLightTarget - ColorOsGlassBackgroundView.this.mTouchLightIntensity));
                if (!ColorOsGlassBackgroundView.this.mIsTouching && ColorOsGlassBackgroundView.this.mTouchLightIntensity < 0.02f) {
                    ColorOsGlassBackgroundView.this.mTouchLightIntensity = 0.0f;
                }
                if (Math.abs(ColorOsGlassBackgroundView.this.mTouchLightTarget - ColorOsGlassBackgroundView.this.mTouchLightIntensity) <= 0.005f) {
                    ColorOsGlassBackgroundView.this.mTouchLightIntensity = ColorOsGlassBackgroundView.this.mTouchLightTarget;
                } else {
                    ColorOsGlassBackgroundView.this.postDelayed(this, 16L);
                }
                ColorOsGlassBackgroundView.this.invalidate();
            }
        };
        this.mIsDark = z;
        this.mCornerRadiusDp = f;
        this.mDensity = context.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                View.class.getMethod("setForceDarkAllowed", Boolean.TYPE).invoke(this, false);
            } catch (Throwable th) {
            }
        }
        setClipToOutline(true);
        setBackground(new ColorDrawable(0));
        if (Build.VERSION.SDK_INT >= 21) {
            setElevation(0.0f);
        }
        initShaders();
        setupOutlineProvider();
    }

    private void initShaders() {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Constructor<?> constructor = Class.forName("android.graphics.RuntimeShader").getConstructor(String.class);
                this.mSdfShader = constructor.newInstance(SHADER_CAPSULE_SDF);
                this.mTouchShader = constructor.newInstance(SHADER_TOUCH_LIGHT);
            } catch (Throwable th) {
                Log.e(TAG, "Shader compilation error: " + th.getMessage(), th);
                this.mSdfShader = null;
                this.mTouchShader = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float resolveCornerRadiusPx(float f, float f2) {
        float fMin = Math.min(f, f2) / 2.0f;
        if (fMin <= 0.0f) {
            return 0.0f;
        }
        return this.mCornerRadiusDp > 0.0f ? Math.min(this.mCornerRadiusDp * this.mDensity, fMin) : fMin;
    }

    private float resolveCornerWeight(float f, float f2, float f3) {
        float fMin = Math.min(f2, f3) / 2.0f;
        return (this.mCornerRadiusDp <= 0.0f || fMin <= 0.0f || f >= fMin - 1.0f) ? 1.0f : 2.0f;
    }

    private void setupOutlineProvider() {
        setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                int width = view.getWidth();
                int height = view.getHeight();
                outline.setRoundRect(0, 0, width, height, ColorOsGlassBackgroundView.this.resolveCornerRadiusPx(width, height));
            }
        });
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        Method method;
        boolean z;
        int i = 4;
        super.onAttachedToWindow();
        Method method2 = null;
        try {
            Class<?> cls = Class.forName("com.oplus.view.OplusView");
            Class<?> cls2 = Integer.TYPE;
            try {
                method2 = cls.getMethod("setClipExpandSize", View.class, cls2, cls2, cls2, cls2);
            } catch (Throwable th) {
            }
            try {
                cls.getMethod("setShadowClippingEnabled", View.class, Boolean.TYPE).invoke(null, this, Boolean.TRUE);
            } catch (Throwable th2) {
            }
            method = method2;
        } catch (Throwable th3) {
            method = null;
        }
        ViewParent parent = getParent();
        boolean z2 = true;
        while (parent instanceof ViewGroup) {
            int i2 = i - 1;
            if (i <= 0) {
                break;
            }
            if (z2) {
                ((ViewGroup) parent).setClipChildren(false);
                z = false;
            } else {
                z = z2;
            }
            ViewGroup viewGroup = (ViewGroup) parent;
            viewGroup.setClipToPadding(false);
            if (method != null) {
                try {
                    method.invoke(null, parent, 120, 120, 120, 120);
                } catch (Throwable th4) {
                }
            }
            if (viewGroup.getId() == 16908290) {
                break;
            }
            parent = viewGroup.getParent();
            z2 = z;
            i = i2;
        }
        post(new Runnable() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView.2
            @Override // java.lang.Runnable
            public void run() {
                ColorOsGlassBackgroundView.this.applyColorOsSystemBlur();
            }
        });
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z && getWidth() > 0 && getHeight() > 0) {
            applyColorOsSystemBlur();
        }
    }

    public void setExternalBlurDrawable(Drawable drawable) {
        this.mExternalBlurDrawable = drawable;
        if (drawable != null) {
            this.mBlurApplied = true;
            setBackground(drawable);
        }
        if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
            applyColorOsSystemBlur();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyColorOsSystemBlur() {
        if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
            if (this.mExternalBlurDrawable != null) {
                this.mBlurApplied = true;
                applyOplusMaterialParams();
                setClipToOutline((this.mMetaBallActive || this.mEdgeParamsApplied) ? false : true);
                if (getBackground() != this.mExternalBlurDrawable) {
                    setBackground(this.mExternalBlurDrawable);
                }
                invalidateOutline();
                invalidate();
                return;
            }
            this.mBlurApplied = applyOplusBackgroundRenderEffect();
            applyOplusMaterialParams();
            setClipToOutline((this.mMetaBallActive || this.mEdgeParamsApplied) ? false : true);
            setBackground(new ColorDrawable(0));
            invalidateOutline();
            invalidate();
        }
    }

    private boolean applyOplusBackgroundRenderEffect() {
        int i;
        int i2;
        boolean z = false;
        if (Build.VERSION.SDK_INT < 31) {
            return false;
        }
        try {
            Class<?> cls = Class.forName("android.graphics.RenderEffect");
            Class<?> cls2 = Class.forName("android.graphics.BlendMode");
            Class<?> cls3 = Class.forName("android.graphics.BlendModeColorFilter");
            Object objInvoke = cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class).invoke(null, Float.valueOf(this.mBlurRadius), Float.valueOf(this.mBlurRadius), Enum.valueOf(Shader.TileMode.class, "MIRROR"));
            Enum enumValueOf = Enum.valueOf((Class) cls2, this.mIsDark ? "OVERLAY" : "COLOR_DODGE");
            Enum enumValueOf2 = Enum.valueOf((Class) cls2, "LUMINOSITY");
            if (this.mHasCustomBlurColors) {
                i = this.mCustomColor1;
            } else {
                i = this.mIsDark ? -2140772762 : -1285134746;
            }
            if (this.mHasCustomBlurColors) {
                i2 = this.mCustomColor2;
            } else {
                i2 = this.mIsDark ? -1289345498 : -1711933963;
            }
            Constructor<?> constructor = cls3.getConstructor(Integer.TYPE, cls2);
            Object objNewInstance = constructor.newInstance(Integer.valueOf(i), enumValueOf);
            Object objNewInstance2 = constructor.newInstance(Integer.valueOf(i2), enumValueOf2);
            Method method = cls.getMethod("createColorFilterEffect", Class.forName("android.graphics.ColorFilter"), cls);
            Class.forName("com.oplus.view.OplusViewBackgroundRenderEffect").getMethod("setBackgroundRenderEffect", cls, View.class).invoke(null, method.invoke(null, objNewInstance2, method.invoke(null, objNewInstance, objInvoke)), this);
            Log.i(TAG, "ColorOS OplusViewBackgroundRenderEffect successfully attached!");
            z = true;
            return true;
        } catch (Throwable th) {
            Log.w(TAG, "OplusViewBackgroundRenderEffect error: " + th.getMessage(), th);
            return z;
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
                Class<?> cls5 = Integer.TYPE;
                Class<?> cls6 = Float.TYPE;
                sSetCornerParams = cls.getMethod("setCornerParams", View.class, cls3);
                sSetEdgeParams = cls.getMethod("setEdgeParams", View.class, cls2);
                sSetShadowParams = cls.getMethod("setShadowParams", View.class, cls4);
                sCornerCtor = cls3.getConstructor(cls6, cls6);
                sEdgeCtor = cls2.getConstructor(cls5, cls6, cls6, cls6);
                sShadowCtor = cls4.getConstructor(cls5, cls6, cls6, cls6);
            } catch (Throwable th) {
            }
        }
    }

    private void applyOplusMaterialParams() {
        float f;
        int i;
        this.mEdgeParamsApplied = false;
        this.mShadowParamsApplied = false;
        ensureMatReflect();
        try {
            Class<?> cls = Class.forName("com.oplus.view.material.OplusMaterialUtil");
            Class<?> cls2 = Integer.TYPE;
            Class<?> cls3 = Float.TYPE;
            float fResolveCornerRadiusPx = resolveCornerRadiusPx(getWidth(), getHeight());
            float fResolveCornerWeight = resolveCornerWeight(fResolveCornerRadiusPx, getWidth(), getHeight());
            if (sSetCornerParams != null && sCornerCtor != null) {
                sSetCornerParams.invoke(null, this, sCornerCtor.newInstance(Float.valueOf(fResolveCornerRadiusPx), Float.valueOf(fResolveCornerWeight)));
            }
            float recess = this.mEdgeRecess;
            float baseEdgeIntensity = this.mIsDark ? 0.8f : 0.25f;
            float edgeWidth = this.mDensity * (2.5f + (5.5f * recess));
            float edgeIntensity = baseEdgeIntensity * (1.0f - (0.72f * recess));
            Object objInvoke = sSetEdgeParams != null ? sSetEdgeParams.invoke(null, this, (!this.mBlurApplied || sEdgeCtor == null) ? null : sEdgeCtor.newInstance(1, Float.valueOf(edgeWidth), Float.valueOf(edgeIntensity), Float.valueOf(0.0f))) : null;
            this.mEdgeParamsApplied = this.mBlurApplied && (!(objInvoke instanceof Boolean) || ((Boolean) objInvoke).booleanValue());
            boolean z = this.mCornerRadiusDp < 25.0f;
            if (this.mIsDark) {
                f = 0.03f;
            } else {
                f = z ? 0.035f : 0.08f;
            }
            Object objInvoke2 = sSetShadowParams != null ? sSetShadowParams.invoke(null, this, (!this.mBlurApplied || sShadowCtor == null) ? null : sShadowCtor.newInstance(1, Float.valueOf(1.0f), Float.valueOf(f), Float.valueOf(1.0f))) : null;
            this.mShadowParamsApplied = this.mBlurApplied && (!(objInvoke2 instanceof Boolean) || ((Boolean) objInvoke2).booleanValue());
            if (Build.VERSION.SDK_INT >= 21) {
                setElevation((z ? 4.0f : 24.0f) * this.mDensity);
            }
            if (Build.VERSION.SDK_INT >= 28) {
                if (this.mIsDark) {
                    i = 45;
                } else {
                    i = z ? 20 : 32;
                }
                int iArgb = Color.argb(i, 0, 0, 0);
                setOutlineAmbientShadowColor(iArgb);
                setOutlineSpotShadowColor(iArgb);
            }
            if (!z) {
                try {
                    cls.getMethod("setOutlineCausticShadowColor", View.class, cls2).invoke(null, this, 1124073471);
                    cls.getMethod("setOutlineCausticShadowLayout", View.class, cls2, cls2, cls2, cls2).invoke(null, this, 0, 0, 0, Integer.valueOf(Math.round(4.899994f * this.mDensity)));
                    cls.getMethod("setOutlineCausticShadowParams", View.class, cls3, cls3, cls3, cls3, cls3, cls3).invoke(null, this, Float.valueOf(10.399994f * this.mDensity), Float.valueOf(0.6f), Float.valueOf(0.6f), Float.valueOf(18.0f), Float.valueOf(0.45f), Float.valueOf(0.6f));
                } catch (Throwable th) {
                }
            }
            try {
                Class<?> cls4 = Class.forName("com.oplus.view.OplusView");
                cls4.getMethod("setOverrideLightSourceGeometry", cls3, cls3, cls3, cls3, cls3).invoke(cls4.getConstructor(View.class).newInstance(this), Float.valueOf(-1.0f), Float.valueOf((-320.0f) * this.mDensity), Float.valueOf(0.0f), Float.valueOf(1600.0f * this.mDensity), Float.valueOf(0.0f));
            } catch (Throwable th2) {
            }
        } catch (Throwable th3) {
        }
    }

    public static float[] f(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = (f6 + f5) * 2.0f;
        float f8 = (f4 + f3) * 2.0f;
        float f9 = f + f2;
        float f10 = f9 * f7;
        if (f10 > f5) {
            float f11 = f7 * f2;
            f = (((f10 - f5) + f3) - f11) / f8;
            f2 = f11 / f8;
        } else if (f9 > 0.0f) {
            float f12 = (f3 - (f5 - f10)) / f8;
            f = (f * f12) / f9;
            f2 = (f12 * f2) / f9;
        }
        return new float[]{f, f + f2};
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        float f = i;
        float f2 = i2;
        if (f > 0.0f && f2 > 0.0f) {
            if (!this.mBlurApplied) {
                this.mBlurApplied = applyOplusBackgroundRenderEffect();
            }
            applyOplusMaterialParams();
            setClipToOutline((this.mMetaBallActive || this.mEdgeParamsApplied) ? false : true);
            if (this.mExternalBlurDrawable != null) {
                if (getBackground() != this.mExternalBlurDrawable) {
                    setBackground(this.mExternalBlurDrawable);
                }
            } else {
                setBackground(new ColorDrawable(0));
            }
            invalidateOutline();
            if (this.mSdfShader != null) {
                try {
                    float fResolveCornerRadiusPx = resolveCornerRadiusPx(f, f2);
                    float fResolveCornerWeight = resolveCornerWeight(fResolveCornerRadiusPx, f, f2);
                    float[] fArr = new float[12];
                    if (NativeEngine.isAvailable()) {
                        NativeEngine.nativeComputeCommonArray(f, f2, 0.0f, 0.0f, f, f2, fResolveCornerRadiusPx, fResolveCornerRadiusPx, fResolveCornerRadiusPx, fResolveCornerRadiusPx, fResolveCornerWeight, 1.0f, fArr);
                    } else {
                        fArr[0] = f;
                        fArr[1] = f2;
                        fArr[4] = f;
                        fArr[5] = f2;
                        fArr[6] = fResolveCornerRadiusPx;
                        fArr[7] = fResolveCornerRadiusPx;
                        fArr[8] = fResolveCornerRadiusPx;
                        fArr[9] = fResolveCornerRadiusPx;
                        fArr[10] = fResolveCornerWeight;
                        fArr[11] = 1.0f;
                    }
                    setFloatUniform(this.mSdfShader, "u_commonArray", fArr);
                    float fMax = Math.max(1.0f, this.mDensity) * 0.34f;
                    float fMax2 = Math.max(1.0f, f) / fMax;
                    float fMax3 = Math.max(1.0f, f2) / fMax;
                    float f3 = (this.mDensity * 2.0f) / 8.0f;
                    float f4 = 2.0f * f3;
                    float fMax4 = Math.max(f4, 2.0f);
                    float fMax5 = Math.max(6.0f * f3, 2.0f) + fMax4;
                    float fMax6 = Math.max(f4, 2.0f);
                    float fMax7 = Math.max(f3 * 3.0f, 2.0f) + fMax6;
                    float[] fArrF = f(0.2f, 0.4f, fMax2, fMax3, 400.0f, 100.0f);
                    float[] fArrF2 = f(0.15f, 0.35f, fMax2, fMax3, 400.0f, 100.0f);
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
            if (this.mTouchShader != null) {
                try {
                    setFloatUniform(this.mTouchShader, "resolution", f, f2);
                } catch (Throwable th2) {
                }
            }
            invalidate();
            invalidateOutline();
        }
    }

    public void onTouchDown(float f, float f2) {
        this.mTouchLightX = f;
        this.mTouchLightY = f2;
        this.mTouchLightTarget = 1.0f;
        this.mIsTouching = true;
        animateTouchLight();
    }

    public void onTouchMove(float f, float f2) {
        this.mTouchLightX = f;
        this.mTouchLightY = f2;
        if (this.mTouchShader != null) {
            invalidate();
        }
    }

    public void onTouchUp() {
        this.mTouchLightTarget = 0.0f;
        this.mIsTouching = false;
        animateTouchLight();
    }

    private void animateTouchLight() {
        removeCallbacks(this.mLightAnimStep);
        post(this.mLightAnimStep);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        removeCallbacks(this.mLightAnimStep);
        if (this.mBlurApplied && Build.VERSION.SDK_INT >= 31) {
            try {
                Class.forName("com.oplus.view.OplusViewBackgroundRenderEffect").getMethod("setBackgroundRenderEffect", Class.forName("android.graphics.RenderEffect"), View.class).invoke(null, null, this);
            } catch (Throwable th) {
            }
            this.mBlurApplied = false;
        }
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width > 0 && height > 0) {
            if (!this.mBlurApplied) {
                float fResolveCornerRadiusPx = resolveCornerRadiusPx(width, height);
                this.mFallbackPaint.setColor(this.mIsDark ? -433970652 : -420285705);
                canvas.drawRoundRect(0.0f, 0.0f, width, height, fResolveCornerRadiusPx, fResolveCornerRadiusPx, this.mFallbackPaint);
            }
            if ((!this.mEdgeParamsApplied || !this.mShadowParamsApplied) && this.mSdfShader != null && canvas.isHardwareAccelerated()) {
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
                    setFloatUniform(this.mTouchShader, "u_lightPosAndHeight", this.mTouchLightX, this.mTouchLightY, 500.0f, 0.15f * this.mTouchLightIntensity);
                    setFloatUniform(this.mTouchShader, "u_lightColorAndAmbient", 1.0f, 1.0f, 1.0f, 0.4f);
                    setFloatUniform(this.mTouchShader, "u_lightingParams", 0.4f, 200.0f, 0.08f, 0.0f);
                    float fResolveCornerRadiusPx2 = resolveCornerRadiusPx(width, height);
                    this.mTouchPaint.setShader((Shader) this.mTouchShader);
                    canvas.drawRoundRect(0.0f, 0.0f, width, height, fResolveCornerRadiusPx2, fResolveCornerRadiusPx2, this.mTouchPaint);
                    this.mTouchPaint.setShader(null);
                } catch (Throwable th) {
                }
            }
        }
    }

    private static void setFloatUniform(Object obj, String str, float... fArr) {
        if (obj != null && fArr != null) {
            try {
                Class<?> cls = obj.getClass();
                if (fArr.length == 1) {
                    cls.getMethod("setFloatUniform", String.class, Float.TYPE).invoke(obj, str, Float.valueOf(fArr[0]));
                } else if (fArr.length == 2) {
                    cls.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE).invoke(obj, str, Float.valueOf(fArr[0]), Float.valueOf(fArr[1]));
                } else if (fArr.length == 4) {
                    cls.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE).invoke(obj, str, Float.valueOf(fArr[0]), Float.valueOf(fArr[1]), Float.valueOf(fArr[2]), Float.valueOf(fArr[3]));
                } else {
                    cls.getMethod("setFloatUniform", String.class, float[].class).invoke(obj, str, fArr);
                }
            } catch (Throwable th) {
            }
        }
    }

    public static void attachToPanel(View view, float f) {
        if (view != null) {
            float f2 = view.getResources().getDisplayMetrics().density;
            final float f3 = f * f2;
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    View.class.getMethod("setForceDarkAllowed", Boolean.TYPE).invoke(view, false);
                } catch (Throwable th) {
                }
            }
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setCornerRadius(f3);
            boolean z = SettingsActivity.sIsLightTheme;
            gradientDrawable.setColor(z ? -218103809 : -870441438);
            gradientDrawable.setStroke(Math.max(1, Math.round(f2)), z ? 369098752 : 536870911);
            view.setBackground(gradientDrawable);
            view.setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView.4
                @Override // android.view.ViewOutlineProvider
                public void getOutline(View view2, Outline outline) {
                    int width = view2.getWidth();
                    int height = view2.getHeight();
                    float fMin = Math.min(width, height) / 2.0f;
                    outline.setRoundRect(0, 0, width, height, fMin > 0.0f ? Math.min(f3, fMin) : 0.0f);
                }
            });
            view.setClipToOutline(true);
        }
    }

    public static void refreshPanelsIn(View view) {
        if (view != null) {
            Object tag = view.getTag(2131427329);
            if (tag instanceof Runnable) {
                ((Runnable) tag).run();
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    refreshPanelsIn(viewGroup.getChildAt(i));
                }
            }
        }
    }
}
