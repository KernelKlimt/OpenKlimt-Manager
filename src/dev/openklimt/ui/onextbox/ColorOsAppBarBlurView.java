package dev.openklimt.ui.onextbox;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class ColorOsAppBarBlurView extends View {
    private static final String TAG = "OpenKlimtAppBarBlur";
    private static Method sCreateGradientBlurEffect;
    private static Method sSetBackgroundRenderEffect;
    private int mBaseColor;
    private float mBlurFraction;
    private boolean mDarkTheme;
    private boolean mNativeApplied;
    private GradientScrimDrawable mScrimDrawable;
    private boolean mWarnedOnce;
    private static boolean sNativeChecked = false;
    private static boolean sNativeAvailable = false;

    public ColorOsAppBarBlurView(Context context) {
        this(context, -16777216, true, 1.0f);
    }

    public ColorOsAppBarBlurView(Context context, int i, boolean z, float f) {
        super(context);
        this.mDarkTheme = true;
        this.mBaseColor = -16777216;
        this.mBlurFraction = 1.0f;
        this.mNativeApplied = false;
        this.mWarnedOnce = false;
        this.mBaseColor = i;
        this.mDarkTheme = z;
        this.mBlurFraction = clamp01(f);
        this.mScrimDrawable = createScrimDrawable();
        setClickable(false);
        setFocusable(false);
        if (Build.VERSION.SDK_INT >= 16) {
            setImportantForAccessibility(2);
        }
        setBackground(this.mScrimDrawable);
        this.mScrimDrawable.setAlpha(clamp255((int) (this.mBlurFraction * 255.0f)));
    }

    private static void ensureNativeApi() {
        if (!sNativeChecked) {
            sNativeChecked = true;
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    Class<?> cls = Class.forName("com.oplus.graphics.OplusRenderEffect");
                    Class<?> cls2 = Class.forName("com.oplus.view.OplusViewBackgroundRenderEffect");
                    Class<?> cls3 = Class.forName("android.graphics.RenderEffect");
                    sCreateGradientBlurEffect = cls.getMethod("createGradientBlurEffect", Float.TYPE, Float.TYPE, Boolean.TYPE, Float.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
                    sSetBackgroundRenderEffect = cls2.getMethod("setBackgroundRenderEffect", cls3, View.class);
                    sNativeAvailable = (sCreateGradientBlurEffect == null || sSetBackgroundRenderEffect == null) ? false : true;
                } catch (Throwable th) {
                    Log.w(TAG, "Native ColorOS gradient blur API unavailable, using scrim fallback", th);
                    sNativeAvailable = false;
                }
            }
        }
    }

    private GradientScrimDrawable createScrimDrawable() {
        return this.mDarkTheme ? new GradientScrimDrawable(this.mBaseColor, new float[]{0.0f, 1.0f}, new float[]{0.0f, 0.42f}) : new GradientScrimDrawable(this.mBaseColor, new float[]{0.0f, 0.25f, 0.65f, 1.0f}, new float[]{0.0f, 0.25f, 0.78f, 0.96f});
    }

    public void setBlurFraction(float f) {
        float fClamp01 = clamp01(f);
        if (Math.abs(this.mBlurFraction - fClamp01) > 0.002f) {
            this.mBlurFraction = fClamp01;
            if (this.mScrimDrawable != null) {
                this.mScrimDrawable.setAlpha(clamp255((int) (this.mBlurFraction * 255.0f)));
            }
            if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
                applyNativeBlur();
            }
        }
    }

    public void setThemeColors(int i, boolean z) {
        if (this.mBaseColor != i || this.mDarkTheme != z) {
            this.mBaseColor = i;
            this.mDarkTheme = z;
            this.mScrimDrawable = createScrimDrawable();
            setBackground(this.mScrimDrawable);
            this.mScrimDrawable.setAlpha(clamp255((int) (this.mBlurFraction * 255.0f)));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyNativeBlur() {
        if (isAttachedToWindow() && getWidth() > 0 && getHeight() > 0) {
            ensureNativeApi();
            if (sNativeAvailable) {
                try {
                    Object objInvoke = sCreateGradientBlurEffect.invoke(null, Float.valueOf(this.mBlurFraction * 30.0f), Float.valueOf(0.0f), Boolean.TRUE, Float.valueOf(3.0f), 0, 0, 0);
                    if (objInvoke != null) {
                        sSetBackgroundRenderEffect.invoke(null, objInvoke, this);
                        this.mNativeApplied = true;
                    }
                } catch (Throwable th) {
                    if (!this.mWarnedOnce) {
                        this.mWarnedOnce = true;
                        Log.w(TAG, "Unable to apply native ColorOS app-bar blur", th);
                    }
                    this.mNativeApplied = false;
                }
            }
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        if (i > 0 && i2 > 0 && isAttachedToWindow()) {
            applyNativeBlur();
        }
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(new Runnable() { // from class: dev.openklimt.ui.onextbox.ColorOsAppBarBlurView.1
            @Override // java.lang.Runnable
            public void run() {
                ColorOsAppBarBlurView.this.applyNativeBlur();
            }
        });
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        if (sNativeAvailable && this.mNativeApplied) {
            try {
                sSetBackgroundRenderEffect.invoke(null, null, this);
            } catch (Throwable th) {
            }
            this.mNativeApplied = false;
        }
        super.onDetachedFromWindow();
    }

    private static float clamp01(float f) {
        if (Float.isNaN(f)) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clamp255(int i) {
        return Math.max(0, Math.min(255, i));
    }

    private static final class GradientScrimDrawable extends Drawable {
        private final float[] mAlphas;
        private final int mColor;
        private final Paint mPaint = new Paint(1);
        private final float[] mStops;

        GradientScrimDrawable(int i, float[] fArr, float[] fArr2) {
            this.mColor = i;
            this.mStops = fArr;
            this.mAlphas = fArr2;
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (!bounds.isEmpty()) {
                canvas.drawRect(bounds, this.mPaint);
            }
        }

        @Override // android.graphics.drawable.Drawable
        protected void onBoundsChange(Rect rect) {
            super.onBoundsChange(rect);
            if (!rect.isEmpty()) {
                int[] iArr = new int[this.mStops.length];
                int iRed = Color.red(this.mColor);
                int iGreen = Color.green(this.mColor);
                int iBlue = Color.blue(this.mColor);
                for (int i = 0; i < this.mStops.length; i++) {
                    iArr[i] = Color.argb(ColorOsAppBarBlurView.clamp255((int) (this.mAlphas[i] * 255.0f)), iRed, iGreen, iBlue);
                }
                this.mPaint.setShader(new LinearGradient(0.0f, rect.height(), 0.0f, 0.0f, iArr, this.mStops, Shader.TileMode.CLAMP));
            }
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
            int iClamp255 = ColorOsAppBarBlurView.clamp255(i);
            if (this.mPaint.getAlpha() != iClamp255) {
                this.mPaint.setAlpha(iClamp255);
                invalidateSelf();
            }
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
            this.mPaint.setColorFilter(colorFilter);
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }
    }
}
