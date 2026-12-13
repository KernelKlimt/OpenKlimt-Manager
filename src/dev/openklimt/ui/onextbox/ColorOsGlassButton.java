package dev.openklimt.ui.onextbox;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import dev.openklimt.SettingsActivity;

/* JADX INFO: loaded from: classes.dex */
public class ColorOsGlassButton extends FrameLayout {
    private static final TimeInterpolator BOUNCE_SPRING_INTERPOLATOR;
    private static final float DRAG_DAMPING = 0.925f;
    private static final float DRAG_STIFFNESS = 1754.22f;
    public static final int ICON_BACK = 0;
    public static final int ICON_CHEVRON_RIGHT = 2;
    public static final int ICON_EARTH = 3;
    public static final int ICON_REBOOT = 1;
    private static final float RELEASE_DAMPING = 0.675f;
    private static final float RELEASE_STIFFNESS = 194.91f;
    private static final Interpolator SPRING_INTERPOLATOR;
    private final ColorOsGlassBackgroundView mBackgroundView;
    private float mDampingRatio;
    private final float mDensity;
    private float mDownRawX;
    private float mDownRawY;
    private final VectorIconView mIconView;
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
        BOUNCE_SPRING_INTERPOLATOR = new TimeInterpolator() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassButton.1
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

    public ColorOsGlassButton(Context context, int i, float f, int i2) {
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
        this.mSpringFrameCallback = new Choreographer.FrameCallback() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassButton.2
            @Override // android.view.Choreographer.FrameCallback
            public void doFrame(long j) {
                if (ColorOsGlassButton.this.mSpringRunning) {
                    float f2 = ColorOsGlassButton.this.mLastFrameNs == 0 ? 0.016f : (j - ColorOsGlassButton.this.mLastFrameNs) * 1.0E-9f;
                    ColorOsGlassButton.this.mLastFrameNs = j;
                    if (f2 > 0.05f) {
                        f2 = 0.05f;
                    }
                    if (f2 <= 0.0f) {
                        f2 = 0.008f;
                    }
                    float f3 = f2 / 2;
                    for (int i3 = 0; i3 < 2; i3++) {
                        ColorOsGlassButton.this.stepSpringTX(f3);
                        ColorOsGlassButton.this.stepSpringTY(f3);
                        ColorOsGlassButton.this.stepSpringSX(f3);
                        ColorOsGlassButton.this.stepSpringSY(f3);
                    }
                    ColorOsGlassButton.this.applyCurrentTransforms();
                    if (Math.abs(ColorOsGlassButton.this.mTransX - ColorOsGlassButton.this.mTargetTX) < 0.05f && Math.abs(ColorOsGlassButton.this.mVelTX) < 1.0f && Math.abs(ColorOsGlassButton.this.mTransY - ColorOsGlassButton.this.mTargetTY) < 0.05f && Math.abs(ColorOsGlassButton.this.mVelTY) < 1.0f && Math.abs(ColorOsGlassButton.this.mScaleX - ColorOsGlassButton.this.mTargetSX) < 5.0E-4f && Math.abs(ColorOsGlassButton.this.mVelSX) < 0.01f && Math.abs(ColorOsGlassButton.this.mScaleY - ColorOsGlassButton.this.mTargetSY) < 5.0E-4f && Math.abs(ColorOsGlassButton.this.mVelSY) < 0.01f) {
                        ColorOsGlassButton.this.mTransX = ColorOsGlassButton.this.mTargetTX;
                        ColorOsGlassButton.this.mVelTX = 0.0f;
                        ColorOsGlassButton.this.mTransY = ColorOsGlassButton.this.mTargetTY;
                        ColorOsGlassButton.this.mVelTY = 0.0f;
                        ColorOsGlassButton.this.mScaleX = ColorOsGlassButton.this.mTargetSX;
                        ColorOsGlassButton.this.mVelSX = 0.0f;
                        ColorOsGlassButton.this.mScaleY = ColorOsGlassButton.this.mTargetSY;
                        ColorOsGlassButton.this.mVelSY = 0.0f;
                        ColorOsGlassButton.this.applyCurrentTransforms();
                        ColorOsGlassButton.this.mSpringRunning = false;
                        return;
                    }
                    Choreographer.getInstance().postFrameCallback(this);
                }
            }
        };
        this.mDensity = context.getResources().getDisplayMetrics().density;
        setClickable(true);
        setFocusable(true);
        setClipChildren(false);
        setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            setElevation(this.mDensity * 5.0f);
            if (Build.VERSION.SDK_INT >= 28) {
                boolean z = SettingsActivity.sIsLightTheme;
                setOutlineSpotShadowColor(z ? 671088640 : 1426063360);
                setOutlineAmbientShadowColor(z ? 335544320 : 704643072);
            }
        }
        this.mBackgroundView = new ColorOsGlassBackgroundView(context, !SettingsActivity.sIsLightTheme, f);
        addView(this.mBackgroundView, new FrameLayout.LayoutParams(-1, -1));
        int iRound = Math.round(i2 * this.mDensity);
        this.mIconView = new VectorIconView(context, i);
        if (Build.VERSION.SDK_INT >= 21) {
            this.mIconView.setElevation(this.mDensity * 24.0f);
        }
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(iRound, iRound);
        layoutParams.gravity = 17;
        addView(this.mIconView, layoutParams);
    }

    public ColorOsGlassButton(Context context, int i) {
        this(context, i, 22.0f, 22);
    }

    public void setIconTint(int i) {
        this.mIconView.setTint(i);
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
        int actionMasked = motionEvent.getActionMasked();
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        switch (actionMasked) {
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
                this.mBackgroundView.onTouchDown(x, y);
                animatePressScale(0.94f, 175L, SPRING_INTERPOLATOR);
                break;
            case 1:
            case 3:
                SettingsActivity.onButtonPullEnd(this);
                this.mBackgroundView.onTouchUp();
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
                float fMax4 = Math.max(getWidth(), 1);
                float fMax5 = Math.max(getHeight(), 1);
                if (x >= (-fMax4) * 0.35f && x <= fMax4 * 1.35f && y >= (-fMax5) * 0.35f && y <= 1.35f * fMax5) {
                    this.mBackgroundView.onTouchMove(x, y);
                } else {
                    this.mBackgroundView.onTouchUp();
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
        this.mPressAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.ui.onextbox.ColorOsGlassButton.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                ColorOsGlassButton.this.mPressScale = (fFloatValue * (ColorOsGlassButton.this.mPressTargetScale - ColorOsGlassButton.this.mPressStartScale)) + ColorOsGlassButton.this.mPressStartScale;
                ColorOsGlassButton.this.applyCurrentTransforms();
            }
        });
        this.mPressAnimator.start();
    }

    private static final class VectorIconView extends View {
        private final Path mBasePath;
        private final RectF mDstRect;
        private final int mIconType;
        private final Matrix mMatrix;
        private final Paint mPaint;
        private final Path mScaledPath;
        private final RectF mSrcRect;
        private int mTint;

        VectorIconView(Context context, int i) {
            super(context);
            this.mPaint = new Paint(1);
            this.mBasePath = new Path();
            this.mScaledPath = new Path();
            this.mMatrix = new Matrix();
            this.mSrcRect = new RectF(0.0f, 0.0f, 24.0f, 24.0f);
            this.mDstRect = new RectF();
            this.mTint = SettingsActivity.sIsLightTheme ? -14935010 : -1;
            this.mIconType = i;
            this.mPaint.setColor(this.mTint);
            buildPath();
        }

        void setTint(int i) {
            this.mTint = i;
            this.mPaint.setColor(i);
            invalidate();
        }

        private void buildPath() {
            this.mBasePath.reset();
            if (this.mIconType == 0) {
                this.mSrcRect.set(0.0f, 0.0f, 1330.8f, 1330.8f);
                this.mPaint.setStyle(Paint.Style.FILL);
                this.mBasePath.moveTo(255.9f, 622.4f);
                this.mBasePath.lineTo(1187.9f, 622.4f);
                this.mBasePath.quadTo(1203.9f, 622.4f, 1211.9f, 630.4f);
                this.mBasePath.quadTo(1219.9f, 638.4f, 1219.9f, 653.4f);
                this.mBasePath.lineTo(1219.9f, 680.4f);
                this.mBasePath.quadTo(1219.9f, 693.4f, 1211.4f, 700.9f);
                this.mBasePath.quadTo(1202.9f, 708.4f, 1187.9f, 708.4f);
                this.mBasePath.lineTo(255.9f, 708.4f);
                this.mBasePath.lineTo(539.9f, 992.4f);
                this.mBasePath.quadTo(549.9f, 1002.4f, 549.9f, 1012.4f);
                this.mBasePath.quadTo(549.9f, 1022.4f, 537.9f, 1034.4f);
                this.mBasePath.lineTo(520.9f, 1051.4f);
                this.mBasePath.quadTo(508.9f, 1063.4f, 498.9f, 1063.4f);
                this.mBasePath.quadTo(488.9f, 1063.4f, 476.9f, 1051.4f);
                this.mBasePath.lineTo(129.9f, 703.4f);
                this.mBasePath.quadTo(111.9f, 685.4f, 111.4f, 665.9f);
                this.mBasePath.quadTo(110.9f, 646.4f, 130.9f, 626.4f);
                this.mBasePath.lineTo(476.9f, 280.4f);
                this.mBasePath.quadTo(488.9f, 268.4f, 498.4f, 267.9f);
                this.mBasePath.quadTo(507.9f, 267.4f, 520.9f, 280.4f);
                this.mBasePath.lineTo(539.9f, 299.4f);
                this.mBasePath.quadTo(550.9f, 310.4f, 550.9f, 318.9f);
                this.mBasePath.quadTo(550.9f, 327.4f, 538.9f, 339.4f);
                this.mBasePath.close();
                return;
            }
            if (this.mIconType == 1) {
                this.mSrcRect.set(0.0f, 0.0f, 1225.2f, 1225.2f);
                this.mPaint.setStyle(Paint.Style.FILL);
                this.mBasePath.moveTo(1025.1f, 245.1f);
                this.mBasePath.lineTo(1004.1f, 272.1f);
                this.mBasePath.quadTo(998.1f, 280.1f, 998.1f, 287.6f);
                this.mBasePath.quadTo(998.1f, 295.1f, 1005.1f, 304.1f);
                this.mBasePath.quadTo(1066.1f, 385.1f, 1092.6f, 481.1f);
                this.mBasePath.quadTo(1119.1f, 577.1f, 1107.6f, 675.6f);
                this.mBasePath.quadTo(1096.1f, 774.1f, 1044.1f, 862.1f);
                this.mBasePath.quadTo(988.1f, 958.1f, 899.1f, 1020.6f);
                this.mBasePath.quadTo(810.1f, 1083.1f, 702.6f, 1103.1f);
                this.mBasePath.quadTo(595.1f, 1123.1f, 485.1f, 1095.1f);
                this.mBasePath.quadTo(471.1f, 1091.1f, 466.1f, 1079.6f);
                this.mBasePath.quadTo(461.1f, 1068.1f, 467.1f, 1057.1f);
                this.mBasePath.lineTo(483.1f, 1030.1f);
                this.mBasePath.quadTo(489.1f, 1018.1f, 496.1f, 1015.6f);
                this.mBasePath.quadTo(503.1f, 1013.1f, 515.1f, 1015.1f);
                this.mBasePath.quadTo(605.1f, 1035.1f, 692.6f, 1017.6f);
                this.mBasePath.quadTo(780.1f, 1000.1f, 852.6f, 949.1f);
                this.mBasePath.quadTo(925.1f, 898.1f, 970.1f, 819.1f);
                this.mBasePath.quadTo(1012.1f, 747.1f, 1022.6f, 666.6f);
                this.mBasePath.quadTo(1033.1f, 586.1f, 1012.6f, 508.6f);
                this.mBasePath.quadTo(992.1f, 431.1f, 945.1f, 367.1f);
                this.mBasePath.quadTo(942.1f, 363.1f, 937.6f, 363.1f);
                this.mBasePath.quadTo(933.1f, 363.1f, 929.1f, 368.1f);
                this.mBasePath.lineTo(913.1f, 388.1f);
                this.mBasePath.quadTo(907.1f, 395.1f, 898.1f, 397.1f);
                this.mBasePath.quadTo(889.1f, 399.1f, 881.1f, 394.1f);
                this.mBasePath.quadTo(873.1f, 389.1f, 869.1f, 375.1f);
                this.mBasePath.lineTo(831.1f, 232.1f);
                this.mBasePath.quadTo(828.1f, 220.1f, 834.6f, 211.1f);
                this.mBasePath.quadTo(841.1f, 202.1f, 854.1f, 202.1f);
                this.mBasePath.lineTo(1008.1f, 206.1f);
                this.mBasePath.quadTo(1019.1f, 206.1f, 1025.1f, 212.6f);
                this.mBasePath.quadTo(1031.1f, 219.1f, 1031.1f, 228.6f);
                this.mBasePath.quadTo(1031.1f, 238.1f, 1025.1f, 245.1f);
                this.mBasePath.close();
                this.mBasePath.moveTo(744.1f, 166.1f);
                this.mBasePath.lineTo(728.1f, 194.1f);
                this.mBasePath.quadTo(720.1f, 212.1f, 693.1f, 207.1f);
                this.mBasePath.quadTo(606.1f, 191.1f, 522.1f, 210.1f);
                this.mBasePath.quadTo(438.1f, 229.1f, 368.6f, 279.6f);
                this.mBasePath.quadTo(299.1f, 330.1f, 255.1f, 406.1f);
                this.mBasePath.quadTo(214.1f, 477.1f, 203.1f, 556.6f);
                this.mBasePath.quadTo(192.1f, 636.1f, 211.6f, 713.1f);
                this.mBasePath.quadTo(231.1f, 790.1f, 277.1f, 854.1f);
                this.mBasePath.quadTo(281.1f, 859.1f, 287.6f, 859.1f);
                this.mBasePath.quadTo(294.1f, 859.1f, 298.1f, 854.1f);
                this.mBasePath.lineTo(317.1f, 831.1f);
                this.mBasePath.quadTo(327.1f, 820.1f, 340.1f, 823.1f);
                this.mBasePath.quadTo(353.1f, 826.1f, 357.1f, 840.1f);
                this.mBasePath.lineTo(396.1f, 982.1f);
                this.mBasePath.quadTo(401.1f, 999.1f, 395.1f, 1009.6f);
                this.mBasePath.quadTo(389.1f, 1020.1f, 374.1f, 1019.1f);
                this.mBasePath.lineTo(219.1f, 1015.1f);
                this.mBasePath.quadTo(209.1f, 1015.1f, 203.6f, 1008.6f);
                this.mBasePath.quadTo(198.1f, 1002.1f, 197.6f, 993.6f);
                this.mBasePath.quadTo(197.1f, 985.1f, 201.1f, 979.1f);
                this.mBasePath.lineTo(219.1f, 954.1f);
                this.mBasePath.quadTo(226.1f, 945.1f, 226.6f, 937.6f);
                this.mBasePath.quadTo(227.1f, 930.1f, 222.1f, 923.1f);
                this.mBasePath.quadTo(160.1f, 843.1f, 133.1f, 747.1f);
                this.mBasePath.quadTo(106.1f, 651.1f, 117.6f, 551.6f);
                this.mBasePath.quadTo(129.1f, 452.1f, 181.1f, 363.1f);
                this.mBasePath.quadTo(235.1f, 269.1f, 322.1f, 207.6f);
                this.mBasePath.quadTo(409.1f, 146.1f, 513.6f, 124.1f);
                this.mBasePath.quadTo(618.1f, 102.1f, 724.1f, 126.1f);
                this.mBasePath.quadTo(740.1f, 130.1f, 745.6f, 142.6f);
                this.mBasePath.quadTo(751.1f, 155.1f, 744.1f, 166.1f);
                this.mBasePath.close();
                return;
            }
            if (this.mIconType == 3) {
                this.mSrcRect.set(0.0f, 0.0f, 24.0f, 24.0f);
                this.mPaint.setStyle(Paint.Style.STROKE);
                this.mPaint.setStrokeCap(Paint.Cap.ROUND);
                this.mPaint.setStrokeJoin(Paint.Join.ROUND);
                this.mBasePath.addCircle(12.0f, 12.0f, 9.2f, Path.Direction.CW);
                this.mBasePath.moveTo(2.8f, 12.0f);
                this.mBasePath.lineTo(21.2f, 12.0f);
                this.mBasePath.addOval(7.6f, 2.8f, 16.4f, 21.2f, Path.Direction.CW);
                this.mBasePath.moveTo(4.3f, 7.2f);
                this.mBasePath.quadTo(12.0f, 9.6f, 19.7f, 7.2f);
                this.mBasePath.moveTo(4.3f, 16.8f);
                this.mBasePath.quadTo(12.0f, 14.4f, 19.7f, 16.8f);
                return;
            }
            this.mSrcRect.set(0.0f, 0.0f, 24.0f, 24.0f);
            this.mPaint.setStyle(Paint.Style.FILL);
            this.mBasePath.moveTo(9.29f, 6.71f);
            this.mBasePath.lineTo(10.7f, 5.3f);
            this.mBasePath.lineTo(16.7f, 11.3f);
            this.mBasePath.cubicTo(17.09f, 11.69f, 17.09f, 12.32f, 16.7f, 12.71f);
            this.mBasePath.lineTo(10.7f, 18.71f);
            this.mBasePath.lineTo(9.29f, 17.3f);
            this.mBasePath.lineTo(14.58f, 12.0f);
            this.mBasePath.close();
        }

        @Override // android.view.View
        protected void onSizeChanged(int i, int i2, int i3, int i4) {
            super.onSizeChanged(i, i2, i3, i4);
            this.mDstRect.set(0.0f, 0.0f, i, i2);
            this.mMatrix.setRectToRect(this.mSrcRect, this.mDstRect, Matrix.ScaleToFit.CENTER);
            if (this.mIconType == 1) {
                this.mMatrix.preScale(1.0f, -1.0f, 612.6f, 612.6f);
            } else if (this.mIconType == 3) {
                this.mPaint.setStrokeWidth(Math.max(1.5f, Math.min(i, i2) * 0.082f));
            }
            this.mScaledPath.reset();
            this.mBasePath.transform(this.mMatrix, this.mScaledPath);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawPath(this.mScaledPath, this.mPaint);
        }
    }
}
