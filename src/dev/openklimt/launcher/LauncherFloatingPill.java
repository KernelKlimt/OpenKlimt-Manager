package dev.openklimt.launcher;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class LauncherFloatingPill extends FrameLayout {
    private final LauncherBlurGlassView mBackgroundView;
    private ValueAnimator mContentBlurFadeAnim;
    private final LinearLayout mContentRow;
    private float mCornerRadiusPx;
    private final float mDensity;
    private float mDownRawX;
    private float mDownRawY;
    private long mDownTime;
    private float mDownX;
    private float mDownY;
    private final PillIconView mIconView;
    private final boolean mIsDark;
    private boolean mIsDragging;
    private boolean mIsTouching;
    private boolean mIsVerticalPull;
    private ValueAnimator mLandingBounceAnim;
    private Drawable mLastDrawableRef;
    private int mLastIconGap;
    private int mLastIconSize;
    private float mLastPullPx;
    private String mLastText;
    private int mLastTextColor;
    private int mLastTextSizePx;
    private OnPillSearchListener mListener;
    private boolean mPullUpArmed;
    private boolean mPullUpRipped;
    private ValueAnimator mStretchSnapAnimator;
    private final TextView mTextView;
    private VelocityTracker mVelocityTracker;

    public interface OnPillSearchListener {
        void onPillTap();

        void onPullUpCancel();

        void onPullUpRip(float f);

        void onPullUpUpdate(float f);
    }

    public LauncherFloatingPill(Activity activity, ClassLoader classLoader, boolean z) {
        super(activity);
        this.mIsTouching = false;
        this.mIsDragging = false;
        this.mIsVerticalPull = false;
        this.mPullUpArmed = false;
        this.mPullUpRipped = false;
        this.mLastPullPx = 0.0f;
        this.mLastText = null;
        this.mLastDrawableRef = null;
        this.mLastIconSize = -1;
        this.mLastIconGap = -1;
        this.mLastTextSizePx = -1;
        this.mLastTextColor = 0;
        this.mVelocityTracker = null;
        this.mDensity = activity.getResources().getDisplayMetrics().density;
        this.mIsDark = z;
        this.mCornerRadiusPx = dpF(24.0f);
        setWillNotDraw(false);
        setClipChildren(false);
        setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            setElevation(0.0f);
        }
        this.mBackgroundView = new LauncherBlurGlassView(activity, classLoader, z, this.mCornerRadiusPx);
        addView(this.mBackgroundView, new FrameLayout.LayoutParams(-1, -1));
        this.mContentRow = new LinearLayout(activity);
        this.mContentRow.setOrientation(0);
        this.mContentRow.setGravity(17);
        this.mContentRow.setClipChildren(false);
        this.mContentRow.setClipToPadding(false);
        addView(this.mContentRow, new FrameLayout.LayoutParams(-1, -1));
        int iDp = dp(16.0f);
        this.mIconView = new PillIconView(activity, z);
        this.mContentRow.addView(this.mIconView, new LinearLayout.LayoutParams(iDp, iDp));
        this.mTextView = new TextView(activity);
        this.mTextView.setSingleLine(true);
        this.mTextView.setEllipsize(TextUtils.TruncateAt.END);
        this.mTextView.setIncludeFontPadding(false);
        this.mTextView.setGravity(16);
        this.mTextView.setTypeface(Typeface.create("sans-serif-medium", 0));
        this.mTextView.setTextSize(1, 12.5f);
        this.mTextView.setTextColor(z ? -1 : -14935010);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(5.0f);
        this.mContentRow.addView(this.mTextView, layoutParams);
    }

    public void setOnPillSearchListener(OnPillSearchListener onPillSearchListener) {
        this.mListener = onPillSearchListener;
    }

    public LauncherBlurGlassView getGlassView() {
        return this.mBackgroundView;
    }

    public float getCornerRadiusPx() {
        return this.mCornerRadiusPx;
    }

    String getPillText() {
        return this.mLastText != null ? this.mLastText : "";
    }

    Typeface getPillTypeface() {
        if (this.mTextView != null) {
            return this.mTextView.getTypeface();
        }
        return null;
    }

    int getPillTextSizePx() {
        return this.mLastTextSizePx;
    }

    int getPillTextColor() {
        if (this.mLastTextColor != 0) {
            return this.mLastTextColor;
        }
        return this.mIsDark ? -1 : -14935010;
    }

    Bitmap getPillIconBitmap() {
        if (this.mIconView != null) {
            return this.mIconView.mBitmap;
        }
        return null;
    }

    int getPillIconSizePx() {
        return this.mLastIconSize > 0 ? this.mLastIconSize : dp(16.0f);
    }

    int getPillIconGapPx() {
        return this.mLastIconGap >= 0 ? this.mLastIconGap : dp(5.0f);
    }

    Bitmap captureContentSnapshot() {
        if (this.mContentRow == null) {
            return null;
        }
        int width = this.mContentRow.getWidth();
        int height = this.mContentRow.getHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }
        try {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmapCreateBitmap);
            float alpha = this.mContentRow.getAlpha();
            this.mContentRow.setAlpha(1.0f);
            this.mContentRow.draw(canvas);
            this.mContentRow.setAlpha(alpha);
            return bitmapCreateBitmap;
        } catch (Throwable th) {
            return null;
        }
    }

    public boolean isInteracting() {
        return this.mIsTouching || this.mIsVerticalPull || (this.mStretchSnapAnimator != null && this.mStretchSnapAnimator.isRunning()) || (this.mLandingBounceAnim != null && this.mLandingBounceAnim.isRunning());
    }

    public void setGlassHidden(boolean z) {
        if (this.mBackgroundView != null) {
            this.mBackgroundView.setVisibility(z ? 4 : 0);
            if (!z) {
                this.mBackgroundView.refreshBlur();
            }
        }
    }

    public void setContentAlpha(float f) {
        if (this.mContentBlurFadeAnim != null) {
            this.mContentBlurFadeAnim.cancel();
            this.mContentBlurFadeAnim = null;
        }
        this.mContentRow.setAlpha(f);
    }

    public void setContentStretch(float f, float f2, float f3) {
        if (this.mContentRow.getWidth() > 0 && this.mContentRow.getHeight() > 0) {
            this.mContentRow.setPivotX(this.mContentRow.getWidth() * 0.5f);
            this.mContentRow.setPivotY(this.mContentRow.getHeight() * 0.5f);
        }
        this.mContentRow.setScaleX(f);
        this.mContentRow.setScaleY(f2);
        this.mContentRow.setTranslationY(f3);
    }

    public void fadeInContentWithBlur() {
        if (this.mContentBlurFadeAnim != null) {
            this.mContentBlurFadeAnim.cancel();
        }
        if (this.mContentRow.getWidth() > 0 && this.mContentRow.getHeight() > 0) {
            this.mContentRow.setPivotX(this.mContentRow.getWidth() * 0.5f);
            this.mContentRow.setPivotY(this.mContentRow.getHeight() * 0.5f);
        }
        this.mContentRow.setScaleX(0.94f);
        this.mContentRow.setScaleY(0.94f);
        this.mContentRow.setTranslationY(0.0f);
        this.mContentRow.setAlpha(0.0f);
        this.mContentBlurFadeAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mContentBlurFadeAnim.setDuration(220L);
        this.mContentBlurFadeAnim.setInterpolator(new DecelerateInterpolator(1.6f));
        this.mContentBlurFadeAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.LauncherFloatingPill.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                LauncherFloatingPill.this.mContentRow.setAlpha(fFloatValue);
                float f = (fFloatValue * 0.06f) + 0.94f;
                LauncherFloatingPill.this.mContentRow.setScaleX(f);
                LauncherFloatingPill.this.mContentRow.setScaleY(f);
            }
        });
        this.mContentBlurFadeAnim.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.LauncherFloatingPill.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                LauncherFloatingPill.this.mContentRow.setAlpha(1.0f);
                LauncherFloatingPill.this.mContentRow.setScaleX(1.0f);
                LauncherFloatingPill.this.mContentRow.setScaleY(1.0f);
                LauncherFloatingPill.this.mContentBlurFadeAnim = null;
            }
        });
        this.mContentBlurFadeAnim.start();
    }

    public void syncFromStockPill(View view) {
        int iRound;
        int i;
        if (view != null) {
            this.mBackgroundView.copyBlurParamsFromStockPill(view);
            try {
                Class<?> cls = view.getClass();
                Field fieldFindField = findField(cls, "f0");
                if (fieldFindField != null && (i = fieldFindField.getInt(view)) > 0 && Math.abs(this.mCornerRadiusPx - i) > 0.5f) {
                    this.mCornerRadiusPx = i;
                    this.mBackgroundView.setCornerRadiusPx(this.mCornerRadiusPx);
                }
                Field fieldFindField2 = findField(cls, "T");
                if (fieldFindField2 != null) {
                    Object obj = fieldFindField2.get(view);
                    String string = obj != null ? obj.toString() : "";
                    if (!string.equals(this.mLastText)) {
                        this.mLastText = string;
                        this.mTextView.setText(string);
                    }
                }
                Field fieldFindField3 = findField(cls, "x0");
                TextPaint textPaint = null;
                if (fieldFindField3 != null) {
                    Object obj2 = fieldFindField3.get(view);
                    if (obj2 instanceof TextPaint) {
                        textPaint = (TextPaint) obj2;
                    }
                }
                if (textPaint != null && textPaint.getTextSize() > 0.0f) {
                    iRound = Math.round(textPaint.getTextSize());
                } else {
                    Field fieldFindField4 = findField(cls, "u0");
                    iRound = fieldFindField4 != null ? fieldFindField4.getInt(view) : -1;
                }
                if (iRound > 0 && iRound != this.mLastTextSizePx) {
                    this.mLastTextSizePx = iRound;
                    this.mTextView.setTextSize(0, iRound);
                }
                if (textPaint != null) {
                    int color = textPaint.getColor();
                    int i2 = (color >> 16) & 255;
                    int i3 = (color >> 8) & 255;
                    int i4 = color & 255;
                    int i5 = ((i2 + i3) + i4 <= 0 || i4 + (i2 + i3) >= 260) ? -1 : -14935010;
                    if (i5 != this.mLastTextColor) {
                        this.mLastTextColor = i5;
                        this.mTextView.setTextColor(i5);
                        this.mIconView.setFallbackTint(i5);
                    }
                    if (textPaint.getTypeface() != null) {
                        this.mTextView.setTypeface(textPaint.getTypeface());
                    }
                }
                Field fieldFindField5 = findField(cls, "q");
                int i6 = fieldFindField5 != null ? fieldFindField5.getInt(view) : 0;
                Field fieldFindField6 = findField(cls, "r");
                int i7 = fieldFindField6 != null ? fieldFindField6.getInt(view) : -1;
                if (i6 > 0 && i6 != this.mLastIconSize) {
                    this.mLastIconSize = i6;
                    LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mIconView.getLayoutParams();
                    layoutParams.width = i6;
                    layoutParams.height = i6;
                    this.mIconView.setLayoutParams(layoutParams);
                }
                if (i7 >= 0 && i7 != this.mLastIconGap) {
                    this.mLastIconGap = i7;
                    LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mTextView.getLayoutParams();
                    layoutParams2.leftMargin = i7;
                    this.mTextView.setLayoutParams(layoutParams2);
                }
                Field fieldFindField7 = findField(cls, "U");
                if (fieldFindField7 != null) {
                    Object obj3 = fieldFindField7.get(view);
                    if (obj3 instanceof Drawable) {
                        Drawable drawable = (Drawable) obj3;
                        int iDp = this.mLastIconSize > 0 ? this.mLastIconSize : dp(16.0f);
                        if (drawable != this.mLastDrawableRef || this.mIconView.getCachedSize() != iDp) {
                            this.mLastDrawableRef = drawable;
                            this.mIconView.captureStockIcon(view, drawable, iDp);
                        }
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    public void cancelBounceImmediate() {
        if (this.mLandingBounceAnim != null) {
            this.mLandingBounceAnim.cancel();
            this.mLandingBounceAnim = null;
        }
        if (this.mStretchSnapAnimator != null) {
            this.mStretchSnapAnimator.cancel();
            this.mStretchSnapAnimator = null;
        }
        if (this.mContentBlurFadeAnim != null) {
            this.mContentBlurFadeAnim.cancel();
            this.mContentBlurFadeAnim = null;
        }
        this.mContentRow.setAlpha(1.0f);
        this.mContentRow.setScaleX(1.0f);
        this.mContentRow.setScaleY(1.0f);
        setScaleX(1.0f);
        setScaleY(1.0f);
        setTranslationX(0.0f);
        setTranslationY(0.0f);
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        setPivotX(i * 0.5f);
        setPivotY(i2 * 0.5f);
    }

    private float W(float f, float f2, float f3) {
        if (f == 0.0f || f3 <= 0.0f) {
            return 0.0f;
        }
        return (1.0f - (1.0f / (((Math.abs(f) * f2) / f3) + 1.0f))) * Math.signum(f) * f3;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return true;
    }

    public void resetTouchState() {
        this.mIsTouching = false;
        this.mIsDragging = false;
        this.mIsVerticalPull = false;
        this.mPullUpArmed = false;
        this.mPullUpRipped = false;
        this.mLastPullPx = 0.0f;
        if (this.mVelocityTracker != null) {
            this.mVelocityTracker.recycle();
            this.mVelocityTracker = null;
        }
        resetTransformsImmediate();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        float fMax;
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        float scaledTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        switch (motionEvent.getActionMasked()) {
            case 0:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (this.mVelocityTracker == null) {
                    this.mVelocityTracker = VelocityTracker.obtain();
                } else {
                    this.mVelocityTracker.clear();
                }
                MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                motionEventObtain.setLocation(rawX, rawY);
                this.mVelocityTracker.addMovement(motionEventObtain);
                motionEventObtain.recycle();
                this.mDownX = x;
                this.mDownY = y;
                this.mDownRawX = rawX;
                this.mDownRawY = rawY;
                this.mDownTime = motionEvent.getEventTime();
                this.mIsTouching = true;
                this.mIsDragging = false;
                this.mIsVerticalPull = false;
                this.mPullUpArmed = false;
                this.mPullUpRipped = false;
                this.mLastPullPx = 0.0f;
                if (this.mStretchSnapAnimator != null) {
                    this.mStretchSnapAnimator.cancel();
                }
                if (this.mLandingBounceAnim != null) {
                    this.mLandingBounceAnim.cancel();
                }
                if (this.mContentBlurFadeAnim != null) {
                    this.mContentBlurFadeAnim.cancel();
                    this.mContentBlurFadeAnim = null;
                    this.mContentRow.setAlpha(1.0f);
                    this.mContentRow.setScaleX(1.0f);
                    this.mContentRow.setScaleY(1.0f);
                }
                setPivotX(getWidth() * 0.5f);
                setPivotY(getHeight() * 0.5f);
                this.mBackgroundView.onTouchDown(x, y);
                return true;
            case 1:
            case 3:
                this.mIsTouching = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                float yVelocity = 0.0f;
                if (this.mVelocityTracker != null) {
                    MotionEvent motionEventObtain2 = MotionEvent.obtain(motionEvent);
                    motionEventObtain2.setLocation(rawX, rawY);
                    this.mVelocityTracker.addMovement(motionEventObtain2);
                    motionEventObtain2.recycle();
                    this.mVelocityTracker.computeCurrentVelocity(1000);
                    yVelocity = this.mVelocityTracker.getYVelocity();
                    this.mVelocityTracker.recycle();
                    this.mVelocityTracker = null;
                }
                this.mBackgroundView.onTouchUp();
                if (motionEvent.getActionMasked() == 1) {
                    float f = rawX - this.mDownRawX;
                    float f2 = rawY - this.mDownRawY;
                    if (this.mIsVerticalPull && this.mListener != null) {
                        float fMax2 = Math.max(0.0f, -f2);
                        boolean z = fMax2 >= dpF(42.0f) || (yVelocity < (-dpF(320.0f)) && fMax2 >= dpF(14.0f));
                        this.mIsDragging = false;
                        this.mIsVerticalPull = false;
                        this.mPullUpArmed = false;
                        resetTransformsImmediate();
                        if (z) {
                            this.mListener.onPullUpRip(fMax2);
                        } else {
                            this.mListener.onPullUpCancel();
                        }
                        return true;
                    }
                    if (!this.mIsVerticalPull && Math.hypot(f, f2) < 1.6f * scaledTouchSlop && motionEvent.getEventTime() - this.mDownTime < 450 && this.mListener != null) {
                        this.mIsDragging = false;
                        this.mIsVerticalPull = false;
                        this.mPullUpArmed = false;
                        resetTransformsImmediate();
                        this.mListener.onPillTap();
                        return true;
                    }
                }
                if (this.mIsVerticalPull && this.mListener != null) {
                    float f3 = this.mLastPullPx;
                    this.mIsDragging = false;
                    this.mIsVerticalPull = false;
                    this.mPullUpArmed = false;
                    resetTransformsImmediate();
                    this.mListener.onPullUpRip(Math.max(f3, dpF(24.0f)));
                    return true;
                }
                this.mIsDragging = false;
                this.mIsVerticalPull = false;
                this.mPullUpArmed = false;
                animateSnapBack();
                return true;
            case 2:
                if (this.mPullUpRipped) {
                    return true;
                }
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (this.mVelocityTracker != null) {
                    MotionEvent motionEventObtain3 = MotionEvent.obtain(motionEvent);
                    motionEventObtain3.setLocation(rawX, rawY);
                    this.mVelocityTracker.addMovement(motionEventObtain3);
                    motionEventObtain3.recycle();
                }
                this.mBackgroundView.onTouchMove(x, y);
                float f4 = rawX - this.mDownRawX;
                float f5 = rawY - this.mDownRawY;
                if (!this.mIsDragging && (Math.abs(f4) > dpF(3.0f) || Math.abs(f5) > dpF(3.0f))) {
                    this.mIsDragging = true;
                }
                if (!this.mIsVerticalPull && this.mListener != null && f5 < (-dpF(7.0f)) && Math.abs(f5) > Math.abs(f4) * 0.8f) {
                    this.mIsVerticalPull = true;
                }
                if (this.mIsVerticalPull) {
                    this.mPullUpArmed = (-f5) >= dpF(58.0f);
                    float fMax3 = Math.max(0.0f, -f5);
                    this.mLastPullPx = fMax3;
                    if (fMax3 >= dpF(108.0f)) {
                        this.mPullUpRipped = true;
                        this.mIsDragging = false;
                        this.mIsVerticalPull = false;
                        this.mPullUpArmed = false;
                        this.mIsTouching = false;
                        if (getParent() != null) {
                            getParent().requestDisallowInterceptTouchEvent(false);
                        }
                        if (this.mVelocityTracker != null) {
                            this.mVelocityTracker.recycle();
                            this.mVelocityTracker = null;
                        }
                        this.mBackgroundView.onTouchUp();
                        resetTransformsImmediate();
                        if (this.mListener != null) {
                            this.mListener.onPullUpRip(fMax3);
                        }
                        return true;
                    }
                    if (this.mListener != null) {
                        this.mListener.onPullUpUpdate(fMax3);
                    }
                    return true;
                }
                float fW = W(f4, 0.05f, dpF(26.0f));
                float fW2 = W(f5, 0.05f, dpF(26.0f));
                float width = getWidth();
                float height = getHeight();
                float fMin = Math.min(width, height);
                float f6 = width * height;
                if (fMin <= 0.0f || f6 <= 38416.0f) {
                    fMax = 1.2f;
                } else {
                    fMax = Math.max(((1.0f - Math.min((((Math.max(width, height) / fMin) - 1.0f) * 0.015f) + (((float) Math.log(f6 / 38416.0f)) * 0.35f), 1.0f)) * 0.17f) + 1.03f, 1.03f);
                }
                float f7 = fMax - 1.0f;
                float fDpF = dpF(150.0f);
                float fAbs = ((Math.abs(W(f4, 0.55f, fDpF)) / fDpF) * f7) + 1.0f;
                float fAbs2 = (f7 * (Math.abs(W(f5, 0.55f, fDpF)) / fDpF)) + 1.0f;
                float fAbs3 = Math.abs(f5) + Math.abs(f4);
                float fExp = 1.0f;
                float fExp2 = 1.0f;
                if (fAbs3 > 1.0E-4f) {
                    float fAbs4 = Math.abs(f4) / fAbs3;
                    float fAbs5 = Math.abs(f5) / fAbs3;
                    fExp = (float) Math.exp((Math.log(1.0f / fAbs2) * ((double) fAbs5)) + (Math.log(fAbs) * ((double) fAbs4)));
                    fExp2 = (float) Math.exp((((double) fAbs5) * Math.log(fAbs2)) + (Math.log(1.0f / fAbs) * ((double) fAbs4)));
                }
                setTranslationX(fW);
                setTranslationY(fW2);
                setScaleX(fExp);
                setScaleY(fExp2);
                return true;
            default:
                return super.onTouchEvent(motionEvent);
        }
    }

    public void resetTransformsImmediate() {
        if (this.mStretchSnapAnimator != null) {
            this.mStretchSnapAnimator.cancel();
        }
        setTranslationX(0.0f);
        setTranslationY(0.0f);
        setScaleX(1.0f);
        setScaleY(1.0f);
    }

    public void animateSnapBack() {
        if (this.mStretchSnapAnimator != null) {
            this.mStretchSnapAnimator.cancel();
        }
        final float translationX = getTranslationX();
        final float translationY = getTranslationY();
        final float scaleX = getScaleX();
        final float scaleY = getScaleY();
        this.mStretchSnapAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mStretchSnapAnimator.setDuration(680L);
        this.mStretchSnapAnimator.setInterpolator(new TimeInterpolator() { // from class: dev.openklimt.launcher.LauncherFloatingPill.3
            @Override // android.animation.TimeInterpolator
            public float getInterpolation(float f) {
                if (f <= 0.0f) {
                    return 0.0f;
                }
                if (f >= 1.0f) {
                    return 1.0f;
                }
                double dSqrt = Math.sqrt(1.0d - (0.44d * 0.44d)) * 8.4d;
                double dExp = 1.0d - (Math.exp((8.4d * (-0.44d)) * ((double) f)) * (((0.44d / Math.sqrt(1.0d - (0.44d * 0.44d))) * Math.sin(dSqrt * ((double) f))) + Math.cos(((double) f) * dSqrt)));
                return (float) (dExp + (Math.pow(f, 5.0d) * (1.0d - dExp)));
            }
        });
        this.mStretchSnapAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.LauncherFloatingPill.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                LauncherFloatingPill.this.setTranslationX(translationX * (1.0f - fFloatValue));
                LauncherFloatingPill.this.setTranslationY(translationY * (1.0f - fFloatValue));
                LauncherFloatingPill.this.setScaleX(scaleX + ((1.0f - scaleX) * fFloatValue));
                LauncherFloatingPill.this.setScaleY((fFloatValue * (1.0f - scaleY)) + scaleY);
            }
        });
        this.mStretchSnapAnimator.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.LauncherFloatingPill.5
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                LauncherFloatingPill.this.setTranslationX(0.0f);
                LauncherFloatingPill.this.setTranslationY(0.0f);
                LauncherFloatingPill.this.setScaleX(1.0f);
                LauncherFloatingPill.this.setScaleY(1.0f);
            }
        });
        this.mStretchSnapAnimator.start();
    }

    public void animateLandingBounce() {
        if (this.mLandingBounceAnim != null) {
            this.mLandingBounceAnim.cancel();
        }
        if (this.mStretchSnapAnimator != null) {
            this.mStretchSnapAnimator.cancel();
        }
        setPivotX(getWidth() * 0.5f);
        setPivotY(getHeight() * 0.85f);
        this.mLandingBounceAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mLandingBounceAnim.setDuration(560L);
        this.mLandingBounceAnim.setInterpolator(new LinearInterpolator());
        this.mLandingBounceAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.LauncherFloatingPill.6
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                float fSin = (float) (Math.sin(((double) fFloatValue) * 3.141592653589793d * 2.4d) * Math.exp((-5.2d) * ((double) fFloatValue)));
                LauncherFloatingPill.this.setScaleY((0.07f * fSin) + 1.0f);
                LauncherFloatingPill.this.setScaleX((fSin * 0.025f) + 1.0f);
            }
        });
        this.mLandingBounceAnim.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.LauncherFloatingPill.7
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                LauncherFloatingPill.this.setPivotX(LauncherFloatingPill.this.getWidth() * 0.5f);
                LauncherFloatingPill.this.setPivotY(LauncherFloatingPill.this.getHeight() * 0.5f);
                LauncherFloatingPill.this.setScaleX(1.0f);
                LauncherFloatingPill.this.setScaleY(1.0f);
                LauncherFloatingPill.this.setTranslationX(0.0f);
                LauncherFloatingPill.this.setTranslationY(0.0f);
                LauncherFloatingPill.this.mLandingBounceAnim = null;
            }
        });
        this.mLandingBounceAnim.start();
    }

    private int dp(float f) {
        return Math.round(this.mDensity * f);
    }

    private float dpF(float f) {
        return this.mDensity * f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Field findField(Class<?> cls, String str) {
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

    private static final class PillIconView extends View {
        private Bitmap mBitmap;
        private final Paint mBmpPaint;
        private int mCachedSize;
        private final Paint mFallbackStroke;

        PillIconView(Activity activity, boolean z) {
            super(activity);
            this.mBitmap = null;
            this.mCachedSize = 0;
            this.mBmpPaint = new Paint(3);
            this.mFallbackStroke = new Paint(1);
            int i = z ? -1 : -14935010;
            this.mFallbackStroke.setStyle(Paint.Style.STROKE);
            this.mFallbackStroke.setStrokeCap(Paint.Cap.ROUND);
            this.mFallbackStroke.setStrokeWidth(activity.getResources().getDisplayMetrics().density * 1.6f);
            this.mFallbackStroke.setColor(i);
            this.mBmpPaint.setAlpha(255);
            this.mBmpPaint.setColorFilter(new PorterDuffColorFilter(i, PorterDuff.Mode.SRC_IN));
        }

        void setFallbackTint(int i) {
            int i2 = (16777215 & i) | (-16777216);
            this.mFallbackStroke.setColor(i2);
            this.mBmpPaint.setAlpha(255);
            this.mBmpPaint.setColorFilter(new PorterDuffColorFilter(i2, PorterDuff.Mode.SRC_IN));
            invalidate();
        }

        int getCachedSize() {
            return this.mCachedSize;
        }

        /* JADX WARN: Code duplicated, block: B:46:0x0128  */
        void captureStockIcon(View view, Drawable drawable, int i) {
            boolean z;
            Field fieldFindField;
            float fFloatValue;
            if (drawable != null && i > 0) {
                try {
                    Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(bitmapCreateBitmap);
                    Rect rect = new Rect(drawable.getBounds());
                    int alpha = Build.VERSION.SDK_INT >= 19 ? drawable.getAlpha() : 255;
                    try {
                        Field fieldFindField2 = LauncherFloatingPill.findField(drawable.getClass(), "c");
                        if (fieldFindField2 == null) {
                            z = false;
                        } else {
                            Object obj = fieldFindField2.get(drawable);
                            if (obj == null) {
                                try {
                                    Method declaredMethod = view.getClass().getDeclaredMethod("g", drawable.getClass());
                                    declaredMethod.setAccessible(true);
                                    declaredMethod.invoke(view, drawable);
                                    obj = fieldFindField2.get(drawable);
                                } catch (Throwable th) {
                                }
                            }
                            if (obj == null || (fieldFindField = LauncherFloatingPill.findField(obj.getClass(), "j")) == null) {
                                z = false;
                            } else {
                                Object obj2 = fieldFindField.get(obj);
                                if (!(obj2 instanceof Rect)) {
                                    z = false;
                                } else {
                                    Rect rect2 = (Rect) obj2;
                                    if (rect2.width() <= 0 || rect2.height() <= 0) {
                                        z = false;
                                    } else {
                                        try {
                                            Method declaredMethod2 = view.getClass().getDeclaredMethod("getBreenoLottieDensityCompensation", new Class[0]);
                                            declaredMethod2.setAccessible(true);
                                            fFloatValue = ((Float) declaredMethod2.invoke(view, new Object[0])).floatValue();
                                        } catch (Throwable th2) {
                                            fFloatValue = 1.0f;
                                        }
                                        drawable.setAlpha(255);
                                        canvas.save();
                                        float fWidth = (i / rect2.width()) * fFloatValue;
                                        float fHeight = fFloatValue * (i / rect2.height());
                                        canvas.translate(i * 0.5f, i * 0.5f);
                                        canvas.scale(fWidth, fHeight);
                                        canvas.translate(-rect2.exactCenterX(), -rect2.exactCenterY());
                                        drawable.setBounds(rect2.left, rect2.top, rect2.right, rect2.bottom);
                                        drawable.draw(canvas);
                                        canvas.restore();
                                        z = true;
                                    }
                                }
                            }
                        }
                    } catch (Throwable th3) {
                        z = false;
                    }
                    if (!z) {
                        Drawable drawableMutate = drawable.getConstantState() != null ? drawable.getConstantState().newDrawable().mutate() : drawable;
                        drawableMutate.setBounds(0, 0, i, i);
                        drawableMutate.setAlpha(255);
                        drawableMutate.draw(canvas);
                    }
                    drawable.setBounds(rect);
                    drawable.setAlpha(alpha);
                    this.mBitmap = bitmapCreateBitmap;
                    this.mCachedSize = i;
                    invalidate();
                } catch (Throwable th4) {
                }
            }
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width > 0 && height > 0) {
                if (this.mBitmap != null && !this.mBitmap.isRecycled()) {
                    canvas.drawBitmap(this.mBitmap, (Rect) null, new Rect(0, 0, width, height), this.mBmpPaint);
                } else {
                    float fMin = Math.min(width, height);
                    canvas.drawCircle(fMin * 0.44f, fMin * 0.44f, 0.28f * fMin, this.mFallbackStroke);
                    canvas.drawLine(fMin * 0.65f, fMin * 0.65f, fMin * 0.86f, fMin * 0.86f, this.mFallbackStroke);
                }
            }
        }
    }
}
