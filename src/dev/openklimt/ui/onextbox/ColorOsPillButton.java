package dev.openklimt.ui.onextbox;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;
import dev.openklimt.SettingsActivity;

/* JADX INFO: loaded from: classes.dex */
public class ColorOsPillButton extends FrameLayout {
    private static final TimeInterpolator BOUNCE_SPRING_INTERPOLATOR;
    private static final float DRAG_DAMPING = 0.925f;
    private static final float DRAG_STIFFNESS = 1754.22f;
    private static final float RELEASE_DAMPING = 0.675f;
    private static final float RELEASE_STIFFNESS = 194.91f;
    private static final Interpolator SPRING_INTERPOLATOR;
    public static final int STYLE_BLUE = 1;
    public static final int STYLE_NEUTRAL = 0;
    public static final int STYLE_RED = 2;
    public static final int STYLE_TINT_BLUE = 3;
    public static final int STYLE_TINT_RED = 4;
    private final float mCornerRadiusDp;
    private float mDampingRatio;
    private final float mDensity;
    private float mDownRawX;
    private float mDownRawY;
    private final ColorOsGlassBackgroundView mGlassBg;
    private final TextView mLabel;
    private long mLastFrameNs;
    private ValueAnimator mPressAnimator;
    private float mPressScale;
    private float mPressStartScale;
    private float mPressTargetScale;
    private float mPrevRawX;
    private float mPrevRawY;
    private float mScaleX;
    private float mScaleY;
    private final Choreographer.FrameCallback mSpringFrameCallback;
    private boolean mSpringRunning;
    private float mStiffness;
    private float mTargetSX;
    private float mTargetSY;
    private float mTargetTX;
    private float mTargetTY;
    private final View mTintLayer;
    private float mTransX;
    private float mTransY;
    private float mVelSX;
    private float mVelSY;
    private float mVelTX;
    private float mVelTY;
    private float mVirtualDX;
    private float mVirtualDY;

    static {
        PathInterpolator pathInterpolator;
        if (Build.VERSION.SDK_INT >= 21) {
            pathInterpolator = new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f);
        } else {
            pathInterpolator = null;
        }
        SPRING_INTERPOLATOR = pathInterpolator;
        BOUNCE_SPRING_INTERPOLATOR = new TimeInterpolator() { // from class: dev.openklimt.ui.onextbox.ColorOsPillButton.1
            @Override // android.animation.TimeInterpolator
            public float getInterpolation(float f) {
                if (f <= 0.0f) {
                    return 0.0f;
                }
                if (f >= 1.0f) {
                    return 1.0f;
                }
                double dSqrt = Math.sqrt(1.0d - (0.34d * 0.34d)) * 8.4d;
                double dExp = 1.0d - (Math.exp((8.4d * (-0.34d)) * ((double) f)) * (((0.34d / Math.sqrt(1.0d - (0.34d * 0.34d))) * Math.sin(dSqrt * ((double) f))) + Math.cos(((double) f) * dSqrt)));
                return (float) (dExp + (Math.pow(f, 5.0d) * (1.0d - dExp)));
            }
        };
    }

    public ColorOsPillButton(Context context, String str, int i) {
        this(context, str, i, 26.0f);
    }

    public ColorOsPillButton(Context context, String str, int i, float f) {
        super(context);
        this.mPressScale = 1.0f;
        this.mPressStartScale = 1.0f;
        this.mPressTargetScale = 1.0f;
        this.mTransX = 0.0f;
        this.mVelTX = 0.0f;
        this.mTargetTX = 0.0f;
        this.mTransY = 0.0f;
        this.mVelTY = 0.0f;
        this.mTargetTY = 0.0f;
        this.mScaleX = 1.0f;
        this.mVelSX = 0.0f;
        this.mTargetSX = 1.0f;
        this.mScaleY = 1.0f;
        this.mVelSY = 0.0f;
        this.mTargetSY = 1.0f;
        this.mStiffness = RELEASE_STIFFNESS;
        this.mDampingRatio = RELEASE_DAMPING;
        this.mLastFrameNs = 0L;
        this.mSpringRunning = false;
        this.mVirtualDX = 0.0f;
        this.mVirtualDY = 0.0f;
        this.mSpringFrameCallback = new Choreographer.FrameCallback() { // from class: dev.openklimt.ui.onextbox.ColorOsPillButton.2
            @Override // android.view.Choreographer.FrameCallback
            public void doFrame(long j) {
                if (ColorOsPillButton.this.mSpringRunning) {
                    float f2 = ColorOsPillButton.this.mLastFrameNs == 0 ? 0.016f : (j - ColorOsPillButton.this.mLastFrameNs) * 1.0E-9f;
                    ColorOsPillButton.this.mLastFrameNs = j;
                    if (f2 > 0.05f) {
                        f2 = 0.05f;
                    }
                    if (f2 <= 0.0f) {
                        f2 = 0.008f;
                    }
                    float f3 = f2 / 2;
                    for (int i2 = 0; i2 < 2; i2++) {
                        ColorOsPillButton.this.stepSpringTX(f3);
                        ColorOsPillButton.this.stepSpringTY(f3);
                        ColorOsPillButton.this.stepSpringSX(f3);
                        ColorOsPillButton.this.stepSpringSY(f3);
                    }
                    ColorOsPillButton.this.applyCurrentTransforms();
                    if (Math.abs(ColorOsPillButton.this.mTransX - ColorOsPillButton.this.mTargetTX) < 0.05f && Math.abs(ColorOsPillButton.this.mVelTX) < 1.0f && Math.abs(ColorOsPillButton.this.mTransY - ColorOsPillButton.this.mTargetTY) < 0.05f && Math.abs(ColorOsPillButton.this.mVelTY) < 1.0f && Math.abs(ColorOsPillButton.this.mScaleX - ColorOsPillButton.this.mTargetSX) < 5.0E-4f && Math.abs(ColorOsPillButton.this.mVelSX) < 0.01f && Math.abs(ColorOsPillButton.this.mScaleY - ColorOsPillButton.this.mTargetSY) < 5.0E-4f && Math.abs(ColorOsPillButton.this.mVelSY) < 0.01f) {
                        ColorOsPillButton.this.mTransX = ColorOsPillButton.this.mTargetTX;
                        ColorOsPillButton.this.mVelTX = 0.0f;
                        ColorOsPillButton.this.mTransY = ColorOsPillButton.this.mTargetTY;
                        ColorOsPillButton.this.mVelTY = 0.0f;
                        ColorOsPillButton.this.mScaleX = ColorOsPillButton.this.mTargetSX;
                        ColorOsPillButton.this.mVelSX = 0.0f;
                        ColorOsPillButton.this.mScaleY = ColorOsPillButton.this.mTargetSY;
                        ColorOsPillButton.this.mVelSY = 0.0f;
                        ColorOsPillButton.this.applyCurrentTransforms();
                        ColorOsPillButton.this.mSpringRunning = false;
                        return;
                    }
                    Choreographer.getInstance().postFrameCallback(this);
                }
            }
        };
        this.mDensity = context.getResources().getDisplayMetrics().density;
        this.mCornerRadiusDp = f;
        setClickable(true);
        setFocusable(true);
        setClipChildren(false);
        setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            setElevation(this.mDensity * 6.0f);
            if (Build.VERSION.SDK_INT >= 28) {
                setOutlineSpotShadowColor(1140850688);
                setOutlineAmbientShadowColor(570425344);
            }
        }
        this.mGlassBg = new ColorOsGlassBackgroundView(context, !SettingsActivity.sIsLightTheme, f);
        addView(this.mGlassBg, new FrameLayout.LayoutParams(-1, -1));
        this.mTintLayer = new View(context);
        if (Build.VERSION.SDK_INT >= 21) {
            this.mTintLayer.setElevation(this.mDensity * 26.0f);
        }
        addView(this.mTintLayer, new FrameLayout.LayoutParams(-1, -1));
        this.mLabel = new TextView(context);
        this.mLabel.setText(str);
        this.mLabel.setTextSize(2, 15.5f);
        this.mLabel.setTypeface(Typeface.create("sans-serif-medium", 1));
        this.mLabel.setGravity(17);
        this.mLabel.setIncludeFontPadding(false);
        this.mLabel.setMaxLines(1);
        this.mLabel.setEllipsize(null);
        if (Build.VERSION.SDK_INT >= 26) {
            this.mLabel.setAutoSizeTextTypeUniformWithConfiguration(11, 15, 1, 2);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            this.mLabel.setElevation(this.mDensity * 30.0f);
        }
        int iRound = Math.round(10.0f * this.mDensity);
        int iRound2 = Math.round(13.0f * this.mDensity);
        this.mLabel.setPadding(iRound, iRound2, iRound, iRound2);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2);
        layoutParams.gravity = 17;
        addView(this.mLabel, layoutParams);
        setStyle(i);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        int iRound = Math.round(48.0f * this.mDensity);
        int mode = View.MeasureSpec.getMode(i2);
        if (mode == 0) {
            i2 = View.MeasureSpec.makeMeasureSpec(iRound, 1073741824);
        } else if (mode == Integer.MIN_VALUE) {
            i2 = View.MeasureSpec.makeMeasureSpec(Math.min(iRound, View.MeasureSpec.getSize(i2)), 1073741824);
        }
        super.onMeasure(i, i2);
    }

    public void setStyle(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(this.mCornerRadiusDp * this.mDensity);
        switch (i) {
            case 1:
                gradientDrawable.setColor(-401180673);
                gradientDrawable.setStroke(Math.round(this.mDensity * 0.75f), 1166854399);
                this.mLabel.setTextColor(-1);
                break;
            case 2:
                gradientDrawable.setColor(-521848523);
                gradientDrawable.setStroke(Math.round(this.mDensity * 0.75f), 1174375040);
                this.mLabel.setTextColor(-1);
                break;
            case 3:
                gradientDrawable.setColor(840333311);
                gradientDrawable.setStroke(Math.round(this.mDensity * 0.75f), 943365119);
                this.mLabel.setTextColor(-11753729);
                break;
            case 4:
                gradientDrawable.setColor(788478768);
                gradientDrawable.setStroke(Math.round(this.mDensity * 0.75f), 956259927);
                this.mLabel.setTextColor(-44470);
                break;
            default:
                if (SettingsActivity.sIsLightTheme) {
                    gradientDrawable.setColor(335544320);
                    gradientDrawable.setStroke(Math.round(this.mDensity * 0.75f), 570425344);
                    this.mLabel.setTextColor(-14935010);
                } else {
                    gradientDrawable.setColor(922746879);
                    gradientDrawable.setStroke(Math.round(this.mDensity * 0.75f), 1124073471);
                    this.mLabel.setTextColor(-1);
                }
                break;
        }
        this.mTintLayer.setBackground(gradientDrawable);
    }

    public void setCustomColors(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(this.mCornerRadiusDp * this.mDensity);
        gradientDrawable.setColor(i);
        gradientDrawable.setStroke(Math.round(0.75f * this.mDensity), i2);
        this.mTintLayer.setBackground(gradientDrawable);
        this.mLabel.setTextColor(i3);
    }

    public void setText(CharSequence charSequence) {
        this.mLabel.setText(charSequence);
        this.mLabel.requestLayout();
        requestLayout();
    }

    public void setTextSizeSp(float f) {
        if (Build.VERSION.SDK_INT >= 26) {
            this.mLabel.setAutoSizeTextTypeUniformWithConfiguration(10, Math.max(11, Math.round(f)), 1, 2);
        } else {
            this.mLabel.setTextSize(2, f);
        }
    }

    public void setContentPaddingDp(float hDp, float vDp) {
        int h = Math.round(hDp * this.mDensity);
        int v = Math.round(vDp * this.mDensity);
        this.mLabel.setPadding(h, v, h, v);
        requestLayout();
    }

    public void setTextColor(int i) {
        this.mLabel.setTextColor(i);
    }

    public void refreshGlassBlur() {
        this.mGlassBg.refreshBlur();
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        super.setEnabled(z);
        setAlpha(z ? 1.0f : 0.45f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stepSpringTX(float f) {
        this.mVelTX = ((((-this.mStiffness) * (this.mTransX - this.mTargetTX)) - (((2.0f * this.mDampingRatio) * ((float) Math.sqrt(this.mStiffness))) * this.mVelTX)) * f) + this.mVelTX;
        this.mTransX += this.mVelTX * f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stepSpringTY(float f) {
        this.mVelTY = ((((-this.mStiffness) * (this.mTransY - this.mTargetTY)) - (((2.0f * this.mDampingRatio) * ((float) Math.sqrt(this.mStiffness))) * this.mVelTY)) * f) + this.mVelTY;
        this.mTransY += this.mVelTY * f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stepSpringSX(float f) {
        this.mVelSX = ((((-this.mStiffness) * (this.mScaleX - this.mTargetSX)) - (((2.0f * this.mDampingRatio) * ((float) Math.sqrt(this.mStiffness))) * this.mVelSX)) * f) + this.mVelSX;
        this.mScaleX += this.mVelSX * f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stepSpringSY(float f) {
        this.mVelSY = ((((-this.mStiffness) * (this.mScaleY - this.mTargetSY)) - (((2.0f * this.mDampingRatio) * ((float) Math.sqrt(this.mStiffness))) * this.mVelSY)) * f) + this.mVelSY;
        this.mScaleY += this.mVelSY * f;
    }

    private void startSpring() {
        if (!this.mSpringRunning) {
            this.mSpringRunning = true;
            this.mLastFrameNs = 0L;
            Choreographer.getInstance().postFrameCallback(this.mSpringFrameCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyCurrentTransforms() {
        setTranslationX(this.mTransX);
        setTranslationY(this.mTransY);
        setScaleX(this.mPressScale * this.mScaleX);
        setScaleY(this.mPressScale * this.mScaleY);
    }

    public void resetSpringTransforms() {
        if (this.mPressAnimator != null) {
            this.mPressAnimator.cancel();
            this.mPressAnimator = null;
        }
        this.mSpringRunning = false;
        this.mLastFrameNs = 0L;
        this.mTransX = 0.0f;
        this.mTransY = 0.0f;
        this.mVelTX = 0.0f;
        this.mVelTY = 0.0f;
        this.mTargetTX = 0.0f;
        this.mTargetTY = 0.0f;
        this.mScaleX = 1.0f;
        this.mScaleY = 1.0f;
        this.mVelSX = 0.0f;
        this.mVelSY = 0.0f;
        this.mTargetSX = 1.0f;
        this.mTargetSY = 1.0f;
        this.mPressScale = 1.0f;
        this.mVirtualDX = 0.0f;
        this.mVirtualDY = 0.0f;
        applyCurrentTransforms();
    }

    private static float rubberBand(float f, float f2, float f3) {
        if (f == 0.0f || f3 <= 0.0f) {
            return 0.0f;
        }
        return (1.0f - (1.0f / (((Math.abs(f) * f2) / f3) + 1.0f))) * Math.signum(f) * f3;
    }

    private static float inverseRubberBand(float f, float f2) {
        float fAbs = Math.abs(f);
        float f3 = f2 - 0.001f;
        if (fAbs <= f3) {
            f3 = fAbs;
        }
        if (f3 == 0.0f || f2 <= 0.0f) {
            return 0.0f;
        }
        return ((Math.signum(f) * f3) * f2) / ((f2 - f3) * 0.05f);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        float fMax;
        if (!isEnabled()) {
            return super.onTouchEvent(motionEvent);
        }
        switch (motionEvent.getActionMasked()) {
            case 0:
                this.mDownRawX = motionEvent.getRawX();
                this.mDownRawY = motionEvent.getRawY();
                this.mPrevRawX = this.mDownRawX;
                this.mPrevRawY = this.mDownRawY;
                float f = 28.0f * this.mDensity;
                this.mVirtualDX = inverseRubberBand(this.mTransX, f);
                this.mVirtualDY = inverseRubberBand(this.mTransY, f);
                this.mStiffness = DRAG_STIFFNESS;
                this.mDampingRatio = DRAG_DAMPING;
                SettingsActivity.onButtonPullStart(this);
                this.mGlassBg.onTouchDown(motionEvent.getX(), motionEvent.getY());
                this.mTintLayer.animate().cancel();
                this.mTintLayer.animate().alpha(0.76f).setDuration(130L).start();
                animatePressScale(0.95f, 175L, SPRING_INTERPOLATOR);
                break;
            case 1:
            case 3:
                SettingsActivity.onButtonPullEnd(this);
                this.mGlassBg.onTouchUp();
                this.mTintLayer.animate().cancel();
                this.mTintLayer.animate().alpha(1.0f).setDuration(220L).start();
                this.mStiffness = RELEASE_STIFFNESS;
                this.mDampingRatio = RELEASE_DAMPING;
                this.mTargetTX = 0.0f;
                this.mTargetTY = 0.0f;
                this.mTargetSX = 1.0f;
                this.mTargetSY = 1.0f;
                startSpring();
                animatePressScale(1.0f, 520L, BOUNCE_SPRING_INTERPOLATOR);
                break;
            case 2:
                this.mGlassBg.onTouchMove(motionEvent.getX(), motionEvent.getY());
                float rawX = motionEvent.getRawX();
                float rawY = motionEvent.getRawY();
                float f2 = rawX - this.mPrevRawX;
                float f3 = rawY - this.mPrevRawY;
                float f4 = 5.0f * this.mDensity;
                if (Math.abs(rawX - this.mDownRawX) >= f4 || Math.abs(rawY - this.mDownRawY) >= f4 || Math.abs(this.mVirtualDX) > 0.0f || Math.abs(this.mVirtualDY) > 0.0f) {
                    this.mPrevRawX = rawX;
                    this.mPrevRawY = rawY;
                    this.mVirtualDX += f2;
                    this.mVirtualDY += f3;
                    float f5 = 28.0f * this.mDensity;
                    float f6 = 150.0f * this.mDensity;
                    float fMax2 = Math.max(getWidth(), 1);
                    float fMax3 = Math.max(getHeight(), 1);
                    float fRubberBand = rubberBand(this.mVirtualDX, 0.05f, f5);
                    float fRubberBand2 = rubberBand(this.mVirtualDY, 0.05f, f5);
                    float fMin = Math.min(fMax2, fMax3);
                    float f7 = fMax2 * fMax3;
                    if (fMin <= 0.0f || f7 <= 38416.0f) {
                        fMax = 1.2f;
                    } else {
                        fMax = Math.max(((1.0f - Math.min((((Math.max(fMax2, fMax3) / fMin) - 1.0f) * 0.015f) + (((float) Math.log(f7 / 38416.0f)) * 0.35f), 1.0f)) * 0.17000008f) + 1.03f, 1.03f);
                    }
                    float f8 = fMax - 1.0f;
                    float fAbs = ((Math.abs(rubberBand(this.mVirtualDX, 0.55f, f6)) / f6) * f8) + 1.0f;
                    float fAbs2 = (f8 * (Math.abs(rubberBand(this.mVirtualDY, 0.55f, f6)) / f6)) + 1.0f;
                    float fAbs3 = Math.abs(this.mVirtualDY) + Math.abs(this.mVirtualDX);
                    float fExp = 1.0f;
                    float fExp2 = 1.0f;
                    if (fAbs3 > 0.0f) {
                        float fAbs4 = Math.abs(this.mVirtualDX) / fAbs3;
                        float fAbs5 = Math.abs(this.mVirtualDY) / fAbs3;
                        fExp = (float) Math.exp((Math.log(1.0f / fAbs2) * ((double) fAbs5)) + (Math.log(fAbs) * ((double) fAbs4)));
                        fExp2 = (float) Math.exp((Math.log(1.0f / fAbs) * ((double) fAbs4)) + (((double) fAbs5) * Math.log(fAbs2)));
                    }
                    this.mStiffness = DRAG_STIFFNESS;
                    this.mDampingRatio = DRAG_DAMPING;
                    this.mTargetTX = fRubberBand;
                    this.mTargetTY = fRubberBand2;
                    this.mTargetSX = fExp;
                    this.mTargetSY = fExp2;
                    startSpring();
                }
                break;
        }
        return super.onTouchEvent(motionEvent);
    }

    private void animatePressScale(float f, long j, TimeInterpolator timeInterpolator) {
        if (this.mPressAnimator != null) {
            this.mPressAnimator.cancel();
        }
        this.mPressStartScale = this.mPressScale;
        this.mPressTargetScale = f;
        this.mPressAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mPressAnimator.setDuration(j);
        if (timeInterpolator != null) {
            this.mPressAnimator.setInterpolator(timeInterpolator);
        }
        this.mPressAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.ui.onextbox.ColorOsPillButton.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                ColorOsPillButton.this.mPressScale = (fFloatValue * (ColorOsPillButton.this.mPressTargetScale - ColorOsPillButton.this.mPressStartScale)) + ColorOsPillButton.this.mPressStartScale;
                ColorOsPillButton.this.applyCurrentTransforms();
            }
        });
        this.mPressAnimator.start();
    }
}
