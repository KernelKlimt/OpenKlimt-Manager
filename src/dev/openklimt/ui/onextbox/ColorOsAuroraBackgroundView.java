package dev.openklimt.ui.onextbox;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import dev.openklimt.NativeEngine;
import dev.openklimt.SettingsActivity;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public class ColorOsAuroraBackgroundView extends View {
    private static final String AURORA_AGSL = "uniform vec2 uResolution;\nuniform float uAnimTime;\nuniform vec4 uBound;\nuniform float uTranslateY;\nuniform vec3 uPoints[4];\nuniform vec2 uPointsAnim[4];\nuniform vec4 uColors[4];\nuniform float uAlphaMulti;\nuniform float uNoiseScale;\nuniform float uPointRadiusMulti;\nuniform float uSaturateOffset;\nuniform float uLightOffset;\n\nvec3 rgb2hsv(vec3 c) {\n    vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);\n    vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));\n    vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));\n    float d = q.x - min(q.w, q.y);\n    float e = 1.0e-10;\n    return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);\n}\n\nvec3 hsv2rgb(vec3 c) {\n    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);\n    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);\n    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);\n}\n\nfloat hash(vec2 p) {\n    vec3 p3 = fract(vec3(p.xyx) * 0.13);\n    p3 += dot(p3, p3.yzx + 3.333);\n    return fract((p3.x + p3.y) * p3.z);\n}\n\nfloat perlin(vec2 x) {\n    vec2 i = floor(x);\n    vec2 f = fract(x);\n    float a = hash(i);\n    float b = hash(i + vec2(1.0, 0.0));\n    float c = hash(i + vec2(0.0, 1.0));\n    float d = hash(i + vec2(1.0, 1.0));\n    vec2 u = f * f * (3.0 - 2.0 * f);\n    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;\n}\n\nfloat gradientNoise(vec2 uv) {\n    return fract(52.9829189 * fract(dot(uv, vec2(0.06711056, 0.00583715))));\n}\n\nvec4 main(vec2 fragCoord) {\n    vec2 vUv = fragCoord / uResolution;\n    vUv.y = 1.0 - vUv.y;\n    vec2 uv = vUv;\n    uv -= vec2(0.0, uTranslateY);\n    uv.xy -= uBound.xy;\n    uv.xy /= uBound.zw;\n\n    vec4 color = vec4(0.0);\n    float noiseValue = perlin(vUv * uNoiseScale + vec2(-uAnimTime));\n    for (int i = 0; i < 4; i++) {\n        vec4 pointColor = uColors[i];\n        pointColor.rgb *= pointColor.a;\n        vec2 point = uPointsAnim[i];\n        float radius = uPoints[i].z * uPointRadiusMulti;\n        float distanceToPoint = distance(uv, point);\n        float amount = smoothstep(radius, 0.0, distanceToPoint);\n        color.rgb = mix(color.rgb, pointColor.rgb, amount);\n        color.a = mix(color.a, pointColor.a, amount);\n    }\n\n    float oppositeNoise = smoothstep(0.0, 1.0, noiseValue);\n    color.rgb /= max(color.a, 0.0001);\n    vec3 hsv = rgb2hsv(color.rgb);\n    hsv.y = mix(hsv.y, 0.0, oppositeNoise * uSaturateOffset);\n    color.rgb = hsv2rgb(hsv);\n    color.rgb += oppositeNoise * uLightOffset;\n    color.a = clamp(color.a, 0.0, 1.0) * uAlphaMulti;\n    color += (10.0 / 255.0) * gradientNoise(fragCoord) - (5.0 / 255.0);\n    return vec4(color.rgb * color.a, color.a);\n}\n";
    private static final float DURATION_HOLD = 8.0f;
    private static final long FRAME_INTERVAL_MS = 33;
    private static final float SATURATE_OFFSET = 0.12f;
    private static final int SNOW_COUNT = 36;
    private static final float WOBBLE_AMPLITUDE = 0.4f;
    private final float[] mAnimColors;
    private final float[] mAnimPoints;
    private float mAnimTime;
    private boolean mAnimating;
    private final float[] mBounds;
    private final Runnable mFrameRunnable;
    private long mLastFrameNs;
    private final Paint mPaint;
    private boolean mPaused;
    private final float[] mResolution;
    private Method mSetFloatArrayUniform;
    private Method mSetFloatUniform;
    private Object mShaderObj;
    private final float[] mSnowAlpha;
    private final boolean[] mSnowCrystal;
    private final float[] mSnowFall;
    private boolean mSnowInit;
    private final Paint mSnowPaint;
    private final float[] mSnowPhase;
    private final float[] mSnowR;
    private final float[] mSnowSwayAmp;
    private final float[] mSnowSwayFreq;
    private final float[] mSnowX;
    private final float[] mSnowY;
    private float mSpeedBoost;
    private static final float[] POINTS = {0.8f, 0.2f, 1.0f, 0.8f, 0.9f, 1.0f, 0.2f, 0.9f, 1.0f, 0.2f, 0.2f, 1.0f};
    private static final float LIGHT_OFFSET = 0.0f;
    private static final float[][] KEYFRAMES = {new float[]{1.0f, 0.68f, 0.26f, 0.34f, LIGHT_OFFSET, LIGHT_OFFSET, LIGHT_OFFSET, 0.14f, 0.82f, 0.93f, 1.0f, 0.24f, 0.95f, 0.3f, 0.3f, 0.22f}, new float[]{LIGHT_OFFSET, LIGHT_OFFSET, LIGHT_OFFSET, 0.14f, 0.84f, 0.94f, 1.0f, 0.25f, 1.0f, 0.66f, 0.24f, 0.32f, LIGHT_OFFSET, LIGHT_OFFSET, LIGHT_OFFSET, 0.14f}, new float[]{0.95f, 0.32f, 0.3f, 0.24f, 1.0f, 0.7f, 0.28f, 0.33f, LIGHT_OFFSET, LIGHT_OFFSET, LIGHT_OFFSET, 0.14f, 0.82f, 0.93f, 1.0f, 0.24f}};

    static /* synthetic */ float access$316(ColorOsAuroraBackgroundView colorOsAuroraBackgroundView, float f) {
        float f2 = colorOsAuroraBackgroundView.mAnimTime + f;
        colorOsAuroraBackgroundView.mAnimTime = f2;
        return f2;
    }

    static /* synthetic */ float access$432(ColorOsAuroraBackgroundView colorOsAuroraBackgroundView, float f) {
        float f2 = colorOsAuroraBackgroundView.mSpeedBoost * f;
        colorOsAuroraBackgroundView.mSpeedBoost = f2;
        return f2;
    }

    private void ensureSnow(float f) {
        float f2;
        float fNextFloat;
        float f3;
        if (!this.mSnowInit) {
            this.mSnowInit = true;
            Random random = new Random(20261225L);
            for (int i = 0; i < SNOW_COUNT; i++) {
                this.mSnowX[i] = random.nextFloat();
                this.mSnowY[i] = random.nextFloat();
                this.mSnowFall[i] = (0.45f + (random.nextFloat() * 0.95f)) * 0.018f;
                this.mSnowSwayFreq[i] = 0.7f + (random.nextFloat() * 1.1f);
                this.mSnowSwayAmp[i] = 0.01f + (random.nextFloat() * 0.016f);
                this.mSnowPhase[i] = random.nextFloat() * 6.2831855f;
                boolean z = i % 5 == 0;
                this.mSnowCrystal[i] = z;
                this.mSnowR[i] = (z ? 2.4f + (random.nextFloat() * 1.5f) : 0.9f + (random.nextFloat() * 1.7f)) * f;
                float[] fArr = this.mSnowAlpha;
                if (z) {
                    f2 = 0.42f;
                    fNextFloat = random.nextFloat();
                    f3 = 0.3f;
                } else {
                    f2 = 0.22f;
                    fNextFloat = random.nextFloat();
                    f3 = WOBBLE_AMPLITUDE;
                }
                fArr[i] = f2 + (fNextFloat * f3);
            }
        }
    }

    private void drawSnow(Canvas canvas, int i, int i2, boolean z) {
        int i3;
        float f = getResources().getDisplayMetrics().density;
        ensureSnow(f);
        int i4 = 0;
        while (true) {
            int i5 = i4;
            if (i5 < SNOW_COUNT) {
                float f2 = (this.mSnowY[i5] + (this.mAnimTime * this.mSnowFall[i5])) % 1.0f;
                if (f2 < LIGHT_OFFSET) {
                    f2 += 1.0f;
                }
                float fSin = (((((float) Math.sin((this.mAnimTime * this.mSnowSwayFreq[i5]) + this.mSnowPhase[i5])) * this.mSnowSwayAmp[i5]) + this.mSnowX[i5]) + 1.0f) % 1.0f;
                int iMax = Math.max(0, Math.min(255, Math.round((z ? 0.85f : 1.0f) * this.mSnowAlpha[i5] * Math.min(1.0f, Math.min(f2, 1.0f - f2) / 0.08f) * 255.0f)));
                if (iMax > 4) {
                    float f3 = fSin * i;
                    float f4 = f2 * i2;
                    float f5 = this.mSnowR[i5];
                    if (z) {
                        i3 = i5 % 2 == 0 ? -9785621 : -7356440;
                    } else {
                        i3 = i5 % 2 == 0 ? -1 : -2560257;
                    }
                    if (this.mSnowCrystal[i5]) {
                        this.mSnowPaint.setStyle(Paint.Style.STROKE);
                        this.mSnowPaint.setStrokeCap(Paint.Cap.ROUND);
                        this.mSnowPaint.setStrokeWidth(Math.max(1.0f, 0.9f * f));
                        this.mSnowPaint.setColor(i3);
                        this.mSnowPaint.setAlpha(iMax);
                        float f6 = (this.mAnimTime * 0.35f) + this.mSnowPhase[i5];
                        int i6 = 0;
                        while (true) {
                            int i7 = i6;
                            if (i7 >= 3) {
                                break;
                            }
                            double d = ((double) f6) + (((double) i7) * 1.0471975511965976d);
                            float fCos = ((float) Math.cos(d)) * f5;
                            float fSin2 = ((float) Math.sin(d)) * f5;
                            canvas.drawLine(f3 - fCos, f4 - fSin2, fCos + f3, f4 + fSin2, this.mSnowPaint);
                            i6 = i7 + 1;
                        }
                        this.mSnowPaint.setStyle(Paint.Style.FILL);
                        this.mSnowPaint.setAlpha(Math.round(iMax * 0.45f));
                        canvas.drawCircle(f3, f4, 0.35f * f5, this.mSnowPaint);
                    } else {
                        this.mSnowPaint.setStyle(Paint.Style.FILL);
                        this.mSnowPaint.setColor(i3);
                        this.mSnowPaint.setAlpha(Math.round(iMax * 0.25f));
                        canvas.drawCircle(f3, f4, 2.0f * f5, this.mSnowPaint);
                        this.mSnowPaint.setAlpha(iMax);
                        canvas.drawCircle(f3, f4, f5, this.mSnowPaint);
                    }
                }
                i4 = i5 + 1;
            } else {
                return;
            }
        }
    }

    public void pulse(float f) {
        if (f > this.mSpeedBoost) {
            this.mSpeedBoost = f;
        }
    }

    public ColorOsAuroraBackgroundView(Context context) {
        super(context);
        this.mPaint = new Paint(1);
        this.mSnowPaint = new Paint(1);
        this.mSnowX = new float[SNOW_COUNT];
        this.mSnowY = new float[SNOW_COUNT];
        this.mSnowFall = new float[SNOW_COUNT];
        this.mSnowSwayFreq = new float[SNOW_COUNT];
        this.mSnowSwayAmp = new float[SNOW_COUNT];
        this.mSnowPhase = new float[SNOW_COUNT];
        this.mSnowR = new float[SNOW_COUNT];
        this.mSnowAlpha = new float[SNOW_COUNT];
        this.mSnowCrystal = new boolean[SNOW_COUNT];
        this.mSnowInit = false;
        this.mResolution = new float[2];
        this.mBounds = new float[4];
        this.mAnimColors = new float[16];
        this.mAnimPoints = new float[8];
        this.mAnimating = false;
        this.mLastFrameNs = 0L;
        this.mAnimTime = LIGHT_OFFSET;
        this.mSpeedBoost = LIGHT_OFFSET;
        this.mPaused = false;
        this.mFrameRunnable = new Runnable() { // from class: dev.openklimt.ui.onextbox.ColorOsAuroraBackgroundView.1
            @Override // java.lang.Runnable
            public void run() {
                float f;
                if (ColorOsAuroraBackgroundView.this.mAnimating && !ColorOsAuroraBackgroundView.this.mPaused) {
                    long jNanoTime = System.nanoTime();
                    if (ColorOsAuroraBackgroundView.this.mLastFrameNs > 0) {
                        f = (jNanoTime - ColorOsAuroraBackgroundView.this.mLastFrameNs) / 1.0E9f;
                    } else {
                        f = 0.033f;
                    }
                    ColorOsAuroraBackgroundView.this.mLastFrameNs = jNanoTime;
                    ColorOsAuroraBackgroundView.access$316(ColorOsAuroraBackgroundView.this, Math.min(0.05f, Math.max(ColorOsAuroraBackgroundView.LIGHT_OFFSET, f)) * (0.65f + ColorOsAuroraBackgroundView.this.mSpeedBoost));
                    if (ColorOsAuroraBackgroundView.this.mSpeedBoost <= 0.02f) {
                        ColorOsAuroraBackgroundView.this.mSpeedBoost = ColorOsAuroraBackgroundView.LIGHT_OFFSET;
                    } else {
                        ColorOsAuroraBackgroundView.access$432(ColorOsAuroraBackgroundView.this, 0.92f);
                    }
                    ColorOsAuroraBackgroundView.this.invalidate();
                    ColorOsAuroraBackgroundView.this.postDelayed(this, ColorOsAuroraBackgroundView.FRAME_INTERVAL_MS);
                }
            }
        };
        setWillNotDraw(false);
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Class<?> cls = Class.forName("android.graphics.RuntimeShader");
                Constructor<?> constructor = cls.getConstructor(String.class);
                this.mSetFloatUniform = cls.getMethod("setFloatUniform", String.class, Float.TYPE);
                this.mSetFloatArrayUniform = cls.getMethod("setFloatUniform", String.class, float[].class);
                Object objNewInstance = constructor.newInstance(AURORA_AGSL);
                this.mSetFloatUniform.invoke(objNewInstance, "uTranslateY", Float.valueOf(LIGHT_OFFSET));
                this.mSetFloatUniform.invoke(objNewInstance, "uNoiseScale", Float.valueOf(1.5f));
                this.mSetFloatUniform.invoke(objNewInstance, "uPointRadiusMulti", Float.valueOf(1.0f));
                this.mSetFloatUniform.invoke(objNewInstance, "uAlphaMulti", Float.valueOf(0.8f));
                this.mSetFloatArrayUniform.invoke(objNewInstance, "uPoints", POINTS);
                this.mSetFloatUniform.invoke(objNewInstance, "uLightOffset", Float.valueOf(LIGHT_OFFSET));
                this.mSetFloatUniform.invoke(objNewInstance, "uSaturateOffset", Float.valueOf(SATURATE_OFFSET));
                this.mShaderObj = objNewInstance;
            } catch (Throwable th) {
                this.mShaderObj = null;
            }
        }
    }

    public void setPaused(boolean z) {
        if (this.mPaused != z) {
            this.mPaused = z;
            if (z) {
                stopAnimation();
            } else if (getVisibility() == 0 && isAttachedToWindow()) {
                startAnimation();
            }
        }
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.mPaused && getVisibility() == 0) {
            startAnimation();
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        stopAnimation();
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        if (i == 0 && isAttachedToWindow() && !this.mPaused) {
            startAnimation();
        } else {
            stopAnimation();
        }
    }

    private void startAnimation() {
        if (!this.mAnimating && !this.mPaused) {
            this.mAnimating = true;
            this.mLastFrameNs = System.nanoTime();
            removeCallbacks(this.mFrameRunnable);
            post(this.mFrameRunnable);
        }
    }

    private void stopAnimation() {
        this.mAnimating = false;
        removeCallbacks(this.mFrameRunnable);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width > 0 && height > 0) {
            boolean z = SettingsActivity.sIsLightTheme;
            canvas.drawColor(z ? -657929 : -16777216);
            if (Build.VERSION.SDK_INT >= 33 && (this.mShaderObj instanceof Shader) && canvas.isHardwareAccelerated()) {
                try {
                    if (this.mResolution[0] != width || this.mResolution[1] != height) {
                        this.mResolution[0] = width;
                        this.mResolution[1] = height;
                        this.mSetFloatArrayUniform.invoke(this.mShaderObj, "uResolution", this.mResolution);
                        float f = (height * 0.8f) / height;
                        if (width <= height) {
                            this.mBounds[0] = 0.0f;
                            this.mBounds[1] = 1.0f - f;
                            this.mBounds[2] = 1.0f;
                            this.mBounds[3] = f;
                        } else {
                            float f2 = width / height;
                            this.mBounds[0] = 0.0f;
                            this.mBounds[1] = (1.0f - (f * 0.5f)) - (0.5f * f2);
                            this.mBounds[2] = 1.0f;
                            this.mBounds[3] = f2;
                        }
                        this.mSetFloatArrayUniform.invoke(this.mShaderObj, "uBound", this.mBounds);
                    }
                    if (NativeEngine.isAvailable()) {
                        NativeEngine.nativeStepAurora(this.mAnimTime, this.mAnimColors, this.mAnimPoints);
                    } else {
                        float f3 = 1.15f + 4.0f;
                        float fFloor = (float) Math.floor(this.mAnimTime / f3);
                        float fMax = Math.max(LIGHT_OFFSET, Math.min(1.0f, ((this.mAnimTime - (f3 * fFloor)) - 4.0f) / 1.15f));
                        float f4 = (fMax * (3.0f - (2.0f * fMax)) * fMax) + fFloor;
                        int length = ((int) f4) % KEYFRAMES.length;
                        if (length < 0) {
                            length += KEYFRAMES.length;
                        }
                        int length2 = (length + 1) % KEYFRAMES.length;
                        float fFloor2 = f4 - ((float) Math.floor(f4));
                        float[] fArr = KEYFRAMES[length];
                        float[] fArr2 = KEYFRAMES[length2];
                        for (int i = 0; i < 16; i++) {
                            this.mAnimColors[i] = fArr[i] + ((fArr2[i] - fArr[i]) * fFloor2);
                        }
                        for (int i2 = 0; i2 < 4; i2++) {
                            int i3 = i2 * 3;
                            float f5 = POINTS[i3];
                            float f6 = POINTS[i3 + 1];
                            float fSin = f5 + (((float) Math.sin(this.mAnimTime + f6)) * WOBBLE_AMPLITUDE);
                            float fCos = f6 + (((float) Math.cos(this.mAnimTime + fSin)) * WOBBLE_AMPLITUDE);
                            this.mAnimPoints[i2 * 2] = fSin;
                            this.mAnimPoints[(i2 * 2) + 1] = fCos;
                        }
                    }
                    if (z) {
                        for (int i4 = 0; i4 < 4; i4++) {
                            int i5 = i4 * 4;
                            float f7 = this.mAnimColors[i5];
                            float f8 = this.mAnimColors[i5 + 1];
                            float f9 = this.mAnimColors[i5 + 2];
                            float f10 = this.mAnimColors[i5 + 3];
                            float fMax2 = Math.max(LIGHT_OFFSET, Math.min(1.0f, (f7 - f9) / 0.76f));
                            float fMax3 = Math.max(LIGHT_OFFSET, Math.min(1.0f, (f9 - (0.24f * fMax2)) / 0.76f));
                            float fMax4 = Math.max(LIGHT_OFFSET, (1.0f - fMax2) - fMax3);
                            this.mAnimColors[i5] = (f7 * fMax2) + (0.94f * fMax3) + (0.24f * fMax4);
                            this.mAnimColors[i5 + 1] = (f8 * fMax2) + (0.97f * fMax3) + (0.58f * fMax4);
                            this.mAnimColors[i5 + 2] = (f9 * fMax2) + (1.0f * fMax3) + (0.98f * fMax4);
                            this.mAnimColors[i5 + 3] = (0.65f * f10 * fMax2) + (0.22f * fMax3) + (0.16f * fMax4);
                        }
                    }
                    this.mSetFloatUniform.invoke(this.mShaderObj, "uAlphaMulti", Float.valueOf(0.8f + Math.min(0.18f, this.mSpeedBoost * 0.1f)));
                    this.mSetFloatArrayUniform.invoke(this.mShaderObj, "uColors", this.mAnimColors);
                    this.mSetFloatUniform.invoke(this.mShaderObj, "uAnimTime", Float.valueOf(this.mAnimTime));
                    this.mSetFloatArrayUniform.invoke(this.mShaderObj, "uPointsAnim", this.mAnimPoints);
                    this.mPaint.setShader((Shader) this.mShaderObj);
                    canvas.drawRect(LIGHT_OFFSET, LIGHT_OFFSET, width, height, this.mPaint);
                    this.mPaint.setShader(null);
                    drawSnow(canvas, width, height, z);
                    return;
                } catch (Throwable th) {
                    this.mPaint.setShader(null);
                }
            }
            this.mPaint.setShader(new RadialGradient((0.5f + (0.25f * ((float) Math.sin(this.mAnimTime)))) * width, (0.28f + (0.1f * ((float) Math.cos(this.mAnimTime * 0.8f)))) * height, width * 0.9f, z ? new int[]{956263229, 536902399, 16119287} : new int[]{1728015165, 620756991, 0}, new float[]{LIGHT_OFFSET, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(LIGHT_OFFSET, LIGHT_OFFSET, width, height, this.mPaint);
            this.mPaint.setShader(null);
            drawSnow(canvas, width, height, z);
        }
    }
}
