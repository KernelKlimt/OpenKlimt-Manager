package dev.openklimt.ui.onextbox;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import dev.openklimt.SettingsActivity;
import dev.openklimt.ui.AppStrings;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ColorOsFloatingBar extends FrameLayout {
    private static final Typeface ACTIVE_TYPEFACE = Typeface.create("sans-serif-medium", 1);
    private static final Typeface INACTIVE_TYPEFACE = Typeface.create("sans-serif-medium", 0);
    private final ColorOsGlassBackgroundView mBackgroundView;
    private float mCurrentPillPosition;
    private final float mDensity;
    private float mDownRawX;
    private float mDownRawY;
    private float mDownX;
    private float mDownY;
    private float mLastRawX;
    private float mLastRawY;
    private float mPullStartRawY;
    private boolean mIsDragging;
    private boolean mIsVerticalPull;
    private OnTabSelectedListener mListener;
    private boolean mPullUpEnabled;
    private boolean mPullUpRipped;
    private boolean mPullUpSearchArmed;
    private OnPullUpSearchListener mPullUpSearchListener;
    private int mSelectedIndex;
    private ValueAnimator mSpringAnimator;
    private ValueAnimator mStretchSnapAnimator;
    private final List<TabItemHolder> mTabHolders;
    private ValueAnimator mTabsBlurFadeAnim;
    private final LinearLayout mTabsRow;
    private ValueAnimator mWidthAnimator;

    public interface OnPullUpSearchListener {
        void onPullUpCancel();

        void onPullUpRip(float f, float f2, float f3, float f4, float f5);

        void onPullUpUpdate(float f, float f2, float f3, float f4, float f5);
    }

    public interface OnTabSelectedListener {
        void onTabSelected(int i);
    }

    public void setPullUpEnabled(boolean z) {
        this.mPullUpEnabled = z;
    }

    public void setTabsAlpha(float f) {
        if (this.mTabsRow != null) {
            if (this.mTabsBlurFadeAnim != null) {
                this.mTabsBlurFadeAnim.cancel();
                this.mTabsBlurFadeAnim = null;
            }
            this.mTabsRow.setAlpha(f);
        }
    }

    public void applyTabsBlur(float f) {
        if (this.mTabsRow == null || Build.VERSION.SDK_INT < 31) {
            return;
        }
        try {
            if (f <= 0.5f) {
                View.class.getMethod("setRenderEffect", Class.forName("android.graphics.RenderEffect")).invoke(this.mTabsRow, null);
            } else {
                Class<?> cls = Class.forName("android.graphics.RenderEffect");
                View.class.getMethod("setRenderEffect", cls).invoke(this.mTabsRow, cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class).invoke(null, Float.valueOf(f), Float.valueOf(f), Shader.TileMode.CLAMP));
            }
        } catch (Throwable th) {
        }
    }

    public void setGlassRecess(float t) {
        if (this.mBackgroundView != null) {
            this.mBackgroundView.setEdgeHighlightRecess(t);
        }
    }

    public void fadeInTabsWithBlur() {
        if (this.mTabsRow != null) {
            if (this.mTabsBlurFadeAnim != null) {
                this.mTabsBlurFadeAnim.cancel();
            }
            this.mTabsRow.setAlpha(0.0f);
            applyTabsBlur(10.0f);
            this.mTabsBlurFadeAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.mTabsBlurFadeAnim.setDuration(240L);
            this.mTabsBlurFadeAnim.setInterpolator(new DecelerateInterpolator(1.6f));
            this.mTabsBlurFadeAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    ColorOsFloatingBar.this.mTabsRow.setAlpha(fFloatValue);
                    ColorOsFloatingBar.this.applyTabsBlur((1.0f - fFloatValue) * 10.0f);
                }
            });
            this.mTabsBlurFadeAnim.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    ColorOsFloatingBar.this.mTabsRow.setAlpha(1.0f);
                    ColorOsFloatingBar.this.applyTabsBlur(0.0f);
                    ColorOsFloatingBar.this.mTabsBlurFadeAnim = null;
                }
            });
            this.mTabsBlurFadeAnim.start();
        }
    }

    public void setGlassHidden(boolean z) {
        if (this.mBackgroundView != null) {
            this.mBackgroundView.setVisibility(z ? 4 : 0);
            if (!z) {
                this.mBackgroundView.refreshBlur();
            }
        }
    }

    public void setTabsStretch(float f, float f2, float f3) {
        if (this.mTabsRow != null) {
            this.mTabsRow.setPivotX(this.mTabsRow.getWidth() * 0.5f);
            this.mTabsRow.setPivotY(this.mTabsRow.getHeight() * 0.5f);
            this.mTabsRow.setScaleX(f);
            this.mTabsRow.setScaleY(f2);
            this.mTabsRow.setTranslationY(f3);
            float fAbs = Math.abs(f2 - 1.0f) + (Math.abs(1.0f - f) * 0.5f);
            applyTabsBlur(fAbs > 0.02f ? Math.min(4.5f, fAbs * 14.0f) : 0.0f);
        }
    }

    public void setOnPullUpSearchListener(OnPullUpSearchListener onPullUpSearchListener) {
        this.mPullUpSearchListener = onPullUpSearchListener;
    }

    private static final class TabItemHolder {
        int activeState = -1;
        final TabIconView iconView;
        final LinearLayout layout;
        final TextView textView;

        TabItemHolder(LinearLayout linearLayout, TabIconView tabIconView, TextView textView) {
            this.layout = linearLayout;
            this.iconView = tabIconView;
            this.textView = textView;
        }
    }

    public ColorOsFloatingBar(Context context) {
        super(context);
        this.mTabHolders = new ArrayList();
        this.mSelectedIndex = 0;
        this.mCurrentPillPosition = 0.0f;
        this.mPullUpEnabled = true;
        this.mDownX = 0.0f;
        this.mDownY = 0.0f;
        this.mDownRawX = 0.0f;
        this.mDownRawY = 0.0f;
        this.mIsDragging = false;
        this.mIsVerticalPull = false;
        this.mPullUpSearchArmed = false;
        this.mPullUpRipped = false;
        this.mDensity = context.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setClipChildren(false);
        setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            setElevation(this.mDensity * 18.0f);
            if (Build.VERSION.SDK_INT >= 28) {
                setOutlineSpotShadowColor(1711276032);
                setOutlineAmbientShadowColor(855638016);
            }
        }
        this.mBackgroundView = new ColorOsGlassBackgroundView(context, !SettingsActivity.sIsLightTheme, 27.0f);
        addView(this.mBackgroundView, new FrameLayout.LayoutParams(-1, -1));
        this.mTabsRow = new LinearLayout(context);
        this.mTabsRow.setOrientation(0);
        this.mTabsRow.setGravity(17);
        if (Build.VERSION.SDK_INT >= 21) {
            this.mTabsRow.setElevation(this.mDensity * 28.0f);
        }
        addView(this.mTabsRow, new FrameLayout.LayoutParams(-1, -1));
        setTabs(new String[]{AppStrings.t(context, "Main"), AppStrings.t(context, "Modules"), AppStrings.t(context, "About")}, new int[]{0, 2, 1}, 0, 270, false);
    }

    public void setTabs(String[] strArr, int[] iArr, int i, int i2, boolean z) {
        final int width;
        if (strArr != null && iArr != null && strArr.length != 0 && strArr.length == iArr.length) {
            if (this.mSpringAnimator != null) {
                this.mSpringAnimator.cancel();
            }
            this.mTabsRow.animate().cancel();
            this.mTabsRow.setAlpha(1.0f);
            final int size = this.mTabHolders.size();
            final float[] fArr = new float[size];
            for (int i3 = 0; i3 < size; i3++) {
                LinearLayout linearLayout = this.mTabHolders.get(i3).layout;
                fArr[i3] = linearLayout.getTranslationX() + linearLayout.getLeft() + (linearLayout.getWidth() * 0.5f);
            }
            final ViewGroup.LayoutParams layoutParams = getLayoutParams();
            final int iDp = dp(i2);
            if (layoutParams == null || layoutParams.width <= 0) {
                width = getWidth() > 0 ? getWidth() : iDp;
            } else {
                width = layoutParams.width;
            }
            rebuildTabViews(strArr, iArr, i);
            final int size2 = this.mTabHolders.size();
            final float[] fArr2 = new float[size2];
            for (int i4 = 0; i4 < size2; i4++) {
                fArr2[i4] = (i4 + 0.5f) * (iDp / size2);
            }
            if (z && size > 0 && layoutParams != null) {
                for (int i5 = 0; i5 < size2; i5++) {
                    LinearLayout linearLayout2 = this.mTabHolders.get(i5).layout;
                    if (i5 < size) {
                        linearLayout2.setTranslationX(fArr[i5] - ((i5 + 0.5f) * (width / size2)));
                        linearLayout2.setAlpha(1.0f);
                        linearLayout2.setScaleX(1.0f);
                        linearLayout2.setScaleY(1.0f);
                    } else {
                        linearLayout2.setAlpha(0.0f);
                        linearLayout2.setScaleX(0.75f);
                        linearLayout2.setScaleY(0.75f);
                        linearLayout2.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay(50L).setDuration(200L).setInterpolator(new DecelerateInterpolator(1.6f)).start();
                    }
                }
                if (this.mWidthAnimator != null) {
                    this.mWidthAnimator.cancel();
                }
                this.mWidthAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
                this.mWidthAnimator.setDuration(260L);
                this.mWidthAnimator.setInterpolator(new DecelerateInterpolator(1.8f));
                this.mWidthAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.3
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        int iRound = Math.round(width + ((iDp - width) * fFloatValue));
                        layoutParams.width = iRound;
                        ColorOsFloatingBar.this.setLayoutParams(layoutParams);
                        int i6 = 0;
                        while (true) {
                            int i7 = i6;
                            if (i7 < size2 && i7 < ColorOsFloatingBar.this.mTabHolders.size()) {
                                if (i7 < size) {
                                    ((TabItemHolder) ColorOsFloatingBar.this.mTabHolders.get(i7)).layout.setTranslationX((((fArr2[i7] - fArr[i7]) * fFloatValue) + fArr[i7]) - ((iRound / size2) * (i7 + 0.5f)));
                                }
                                i6 = i7 + 1;
                            } else {
                                return;
                            }
                        }
                    }
                });
                this.mWidthAnimator.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.4
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        layoutParams.width = iDp;
                        ColorOsFloatingBar.this.setLayoutParams(layoutParams);
                        int i6 = 0;
                        while (true) {
                            int i7 = i6;
                            if (i7 < ColorOsFloatingBar.this.mTabHolders.size()) {
                                ((TabItemHolder) ColorOsFloatingBar.this.mTabHolders.get(i7)).layout.setTranslationX(0.0f);
                                i6 = i7 + 1;
                            } else {
                                return;
                            }
                        }
                    }
                });
                this.mWidthAnimator.start();
                return;
            }
            if (layoutParams != null) {
                layoutParams.width = iDp;
                setLayoutParams(layoutParams);
            }
        }
    }

    private void rebuildTabViews(String[] strArr, int[] iArr, int i) {
        this.mTabHolders.clear();
        this.mTabsRow.removeAllViews();
        int iMax = Math.max(0, Math.min(strArr.length - 1, i));
        int i2 = 0;
        while (i2 < strArr.length) {
            LinearLayout linearLayout = new LinearLayout(getContext());
            linearLayout.setOrientation(1);
            linearLayout.setGravity(17);
            linearLayout.setClickable(false);
            TabIconView tabIconView = new TabIconView(getContext(), iArr[i2], this.mDensity);
            linearLayout.addView(tabIconView, new LinearLayout.LayoutParams(dp(22.0f), dp(22.0f)));
            TextView textView = new TextView(getContext());
            textView.setText(strArr[i2]);
            textView.setTextSize(2, 10.5f);
            textView.setTypeface(i2 == iMax ? Typeface.create("sans-serif-medium", 1) : Typeface.create("sans-serif-medium", 0));
            boolean z = SettingsActivity.sIsLightTheme;
            int i3 = z ? -434365410 : -419430401;
            int i4 = z ? -1726211042 : -1191182337;
            if (i2 != iMax) {
                i3 = i4;
            }
            textView.setTextColor(i3);
            textView.setGravity(17);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            textView.setPadding(dp(3.0f), 0, dp(3.0f), 0);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(1.5f);
            linearLayout.addView(textView, layoutParams);
            this.mTabsRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -1, 1.0f));
            this.mTabHolders.add(new TabItemHolder(linearLayout, tabIconView, textView));
            i2++;
        }
        this.mSelectedIndex = iMax;
        this.mCurrentPillPosition = iMax;
        updateTabAppearance();
    }

    public void setOnTabSelectedListener(OnTabSelectedListener onTabSelectedListener) {
        this.mListener = onTabSelectedListener;
    }

    public void setSelectedIndex(int i, boolean z) {
        if (i >= 0 && i < this.mTabHolders.size()) {
            boolean z2 = this.mSelectedIndex != i;
            this.mSelectedIndex = i;
            if (z) {
                animatePillTo(i);
            } else {
                if (this.mSpringAnimator != null) {
                    this.mSpringAnimator.cancel();
                }
                this.mCurrentPillPosition = i;
                updateTabAppearance();
            }
            if (z2 && this.mListener != null) {
                this.mListener.onTabSelected(i);
            }
        }
    }

    public int getSelectedIndex() {
        return this.mSelectedIndex;
    }

    public void setPillProgress(float f) {
        if (this.mSpringAnimator != null) {
            this.mSpringAnimator.cancel();
        }
        this.mCurrentPillPosition = Math.max(0.0f, Math.min(Math.max(0.0f, this.mTabHolders.size() - 1), f));
        updateTabAppearance();
        invalidate();
    }

    private void animatePillTo(final float f) {
        if (this.mSpringAnimator != null) {
            this.mSpringAnimator.cancel();
        }
        final float f2 = this.mCurrentPillPosition;
        this.mSpringAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mSpringAnimator.setDuration(680L);
        this.mSpringAnimator.setInterpolator(new TimeInterpolator() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.5
            @Override // android.animation.TimeInterpolator
            public float getInterpolation(float f3) {
                if (f3 <= 0.0f) {
                    return 0.0f;
                }
                if (f3 >= 1.0f) {
                    return 1.0f;
                }
                double dSqrt = Math.sqrt(1.0d - (0.44d * 0.44d)) * 8.4d;
                double dExp = 1.0d - (Math.exp((8.4d * (-0.44d)) * ((double) f3)) * (((0.44d / Math.sqrt(1.0d - (0.44d * 0.44d))) * Math.sin(dSqrt * ((double) f3))) + Math.cos(((double) f3) * dSqrt)));
                return (float) (dExp + (Math.pow(f3, 5.0d) * (1.0d - dExp)));
            }
        });
        this.mSpringAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.6
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                ColorOsFloatingBar.this.mCurrentPillPosition = (fFloatValue * (f - f2)) + f2;
                ColorOsFloatingBar.this.updateTabAppearance();
            }
        });
        this.mSpringAnimator.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.7
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorOsFloatingBar.this.mCurrentPillPosition = f;
                ColorOsFloatingBar.this.updateTabAppearance();
            }
        });
        this.mSpringAnimator.start();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        setPivotX(i * 0.5f);
        setPivotY(i2 * 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTabAppearance() {
        int i;
        for (int i2 = 0; i2 < this.mTabHolders.size(); i2++) {
            TabItemHolder tabItemHolder = this.mTabHolders.get(i2);
            boolean z = Math.abs(this.mCurrentPillPosition - ((float) i2)) < 0.45f;
            int i3 = z ? 1 : 0;
            if (tabItemHolder.activeState != i3) {
                tabItemHolder.activeState = i3;
                boolean z2 = SettingsActivity.sIsLightTheme;
                TextView textView = tabItemHolder.textView;
                if (z) {
                    i = z2 ? -434365410 : -419430401;
                } else {
                    i = z2 ? -1726211042 : -1191182337;
                }
                textView.setTextColor(i);
                tabItemHolder.textView.setTypeface(z ? ACTIVE_TYPEFACE : INACTIVE_TYPEFACE);
                tabItemHolder.iconView.setActive(z);
            }
        }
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

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int iFloor;
        float fMax;
        float fExp;
        float f;
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        switch (motionEvent.getActionMasked()) {
            case 0:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                this.mDownX = x;
                this.mDownY = y;
                this.mDownRawX = rawX;
                this.mDownRawY = rawY;
                this.mLastRawX = rawX;
                this.mLastRawY = rawY;
                this.mPullStartRawY = rawY;
                this.mIsDragging = false;
                this.mIsVerticalPull = false;
                this.mPullUpSearchArmed = false;
                this.mPullUpRipped = false;
                if (this.mStretchSnapAnimator != null) {
                    this.mStretchSnapAnimator.cancel();
                }
                setPivotX(getWidth() * 0.5f);
                setPivotY(getHeight() * 0.5f);
                this.mBackgroundView.onTouchDown(x, y);
                return true;
            case 1:
            case 3:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                if (this.mPullUpRipped) {
                    this.mPullUpRipped = false;
                    this.mIsDragging = false;
                    this.mIsVerticalPull = false;
                    this.mPullUpSearchArmed = false;
                    return true;
                }
                this.mBackgroundView.onTouchUp();
                if (motionEvent.getActionMasked() == 1 && this.mPullUpSearchArmed && this.mPullUpSearchListener != null) {
                    float fMax2 = Math.max(dpF(68.0f), this.mPullStartRawY - rawY);
                    float width = getWidth();
                    float height = getHeight();
                    float left = (0.5f * width) + getLeft() + getTranslationX();
                    float translationY = getTranslationY() + getTop();
                    this.mIsDragging = false;
                    this.mIsVerticalPull = false;
                    this.mPullUpSearchArmed = false;
                    performHapticFeedback(4);
                    setSelectedIndex(this.mSelectedIndex, true);
                    animateSnapBack();
                    this.mPullUpSearchListener.onPullUpRip(fMax2, left, translationY, width * getScaleX(), height * getScaleY());
                    return true;
                }
                if (this.mPullUpSearchListener != null) {
                    this.mPullUpSearchListener.onPullUpCancel();
                }
                int width2 = getWidth();
                int iMax = Math.max(1, this.mTabHolders.size());
                if (this.mIsDragging) {
                    x = this.mDownX + (rawX - this.mDownRawX);
                }
                if (this.mIsVerticalPull) {
                    iFloor = this.mSelectedIndex;
                } else {
                    iFloor = width2 > 0 ? (int) Math.floor((x / width2) * iMax) : 0;
                }
                this.mIsDragging = false;
                this.mIsVerticalPull = false;
                this.mPullUpSearchArmed = false;
                setSelectedIndex(Math.max(0, Math.min(iMax - 1, iFloor)), true);
                animateSnapBack();
                return true;
            case 2:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (this.mPullUpRipped) {
                    return true;
                }
                this.mBackgroundView.onTouchMove(x, y);
                float f2 = rawX - this.mDownRawX;
                float f3 = rawY - this.mDownRawY;
                float stepDx = rawX - this.mLastRawX;
                float stepDy = rawY - this.mLastRawY;
                this.mLastRawX = rawX;
                this.mLastRawY = rawY;
                if (!this.mIsDragging && (Math.abs(f2) > dpF(4.0f) || Math.abs(f3) > dpF(4.0f))) {
                    this.mIsDragging = true;
                    if (this.mSpringAnimator != null) {
                        this.mSpringAnimator.cancel();
                    }
                }
                if (!this.mIsVerticalPull) {
                    if (this.mPullUpEnabled && this.mPullUpSearchListener != null) {
                        boolean pureUp = f3 < (-dpF(12.0f)) && Math.abs(f3) > Math.abs(f2) * 1.15f;
                        boolean slideThenUp = (this.mPullStartRawY - rawY) > dpF(16.0f) && stepDy < 0.0f && Math.abs(stepDy) >= Math.abs(stepDx) * 0.85f;
                        if (pureUp || slideThenUp) {
                            this.mIsVerticalPull = true;
                            this.mPullStartRawY = rawY + dpF(12.0f);
                            this.mPullUpSearchArmed = false;
                        } else if (rawY > this.mPullStartRawY || (Math.abs(stepDx) > Math.abs(stepDy) * 1.35f && Math.abs(stepDx) > dpF(2.0f) && (this.mPullStartRawY - rawY) < dpF(14.0f))) {
                            this.mPullStartRawY = rawY;
                        }
                    }
                } else {
                    float activePull = this.mPullStartRawY - rawY;
                    if (activePull <= dpF(4.0f)) {
                        if (this.mPullUpSearchListener != null) {
                            this.mPullUpSearchListener.onPullUpCancel();
                        }
                        this.mIsVerticalPull = false;
                        this.mPullUpSearchArmed = false;
                        this.mPullStartRawY = rawY;
                    } else {
                        boolean wasArmed = this.mPullUpSearchArmed;
                        this.mPullUpSearchArmed = activePull >= dpF(68.0f);
                        if (!wasArmed && this.mPullUpSearchArmed && SettingsActivity.sAppHaptics) {
                            performHapticFeedback(4);
                        }
                    }
                }
                float fW = W(f2, 0.05f, dpF(28.0f));
                float fW2 = W(this.mIsVerticalPull ? -(this.mPullStartRawY - rawY) : f3, 0.05f, dpF(28.0f));
                if (this.mIsVerticalPull) {
                    float pullDelta = Math.max(0.0f, this.mPullStartRawY - rawY);
                    fW2 -= Math.min(dpF(18.0f), Math.max(0.0f, pullDelta - dpF(12.0f)) * 0.16f);
                }
                float width3 = getWidth();
                float height2 = getHeight();
                float fMin = Math.min(width3, height2);
                float f4 = width3 * height2;
                if (fMin <= 0.0f || f4 <= 38416.0f) {
                    fMax = 1.2f;
                } else {
                    fMax = Math.max(((1.0f - Math.min((((Math.max(width3, height2) / fMin) - 1.0f) * 0.015f) + (((float) Math.log(f4 / 38416.0f)) * 0.35f), 1.0f)) * 0.17000008f) + 1.03f, 1.03f);
                }
                float f5 = fMax - 1.0f;
                float fDpF = dpF(150.0f);
                float fAbs = ((Math.abs(W(f2, 0.55f, fDpF)) / fDpF) * f5) + 1.0f;
                float fAbs2 = (f5 * (Math.abs(W(f3, 0.55f, fDpF)) / fDpF)) + 1.0f;
                float fAbs3 = Math.abs(f3) + Math.abs(f2);
                if (fAbs3 <= 1.0E-4f) {
                    fExp = 1.0f;
                    f = 1.0f;
                } else {
                    float fAbs4 = Math.abs(f2) / fAbs3;
                    float fAbs5 = Math.abs(f3) / fAbs3;
                    float fExp2 = (float) Math.exp((Math.log(1.0f / fAbs2) * ((double) fAbs5)) + (Math.log(fAbs) * ((double) fAbs4)));
                    fExp = (float) Math.exp((Math.log(1.0f / fAbs) * ((double) fAbs4)) + (((double) fAbs5) * Math.log(fAbs2)));
                    f = fExp2;
                }
                setTranslationX(fW);
                setTranslationY(fW2);
                setScaleX(f);
                setScaleY(fExp);
                if (this.mIsVerticalPull && this.mPullUpSearchListener != null) {
                    float f6 = Math.max(dpF(12.0f), this.mPullStartRawY - rawY);
                    float left2 = (0.5f * width3) + getLeft() + getTranslationX();
                    float translationY2 = getTranslationY() + getTop();
                    if (f6 >= dpF(108.0f)) {
                        this.mPullUpRipped = true;
                        performHapticFeedback(4);
                        this.mBackgroundView.onTouchUp();
                        setSelectedIndex(this.mSelectedIndex, true);
                        animateSnapBack();
                        this.mPullUpSearchListener.onPullUpRip(f6, left2, translationY2, f * width3, fExp * height2);
                        return true;
                    }
                    this.mPullUpSearchListener.onPullUpUpdate(f6, left2, translationY2, f * width3, fExp * height2);
                }
                if (this.mIsDragging && !this.mIsVerticalPull && width3 > 0.0f && this.mTabHolders.size() > 0) {
                    int size = this.mTabHolders.size();
                    float f7 = width3 / size;
                    this.mCurrentPillPosition = Math.max(0.0f, Math.min(size - 1, ((this.mDownX + f2) - (0.5f * f7)) / Math.max(1.0f, f7)));
                    updateTabAppearance();
                }
                return true;
            default:
                return super.onTouchEvent(motionEvent);
        }
    }

    private void animateSnapBack() {
        if (this.mStretchSnapAnimator != null) {
            this.mStretchSnapAnimator.cancel();
        }
        final float translationX = getTranslationX();
        final float translationY = getTranslationY();
        final float scaleX = getScaleX();
        final float scaleY = getScaleY();
        this.mStretchSnapAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mStretchSnapAnimator.setDuration(700L);
        this.mStretchSnapAnimator.setInterpolator(new TimeInterpolator() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.8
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
        this.mStretchSnapAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.9
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                ColorOsFloatingBar.this.setTranslationX(translationX * (1.0f - fFloatValue));
                ColorOsFloatingBar.this.setTranslationY(translationY * (1.0f - fFloatValue));
                ColorOsFloatingBar.this.setScaleX(scaleX + ((1.0f - scaleX) * fFloatValue));
                ColorOsFloatingBar.this.setScaleY((fFloatValue * (1.0f - scaleY)) + scaleY);
            }
        });
        this.mStretchSnapAnimator.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.ui.onextbox.ColorOsFloatingBar.10
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorOsFloatingBar.this.setTranslationX(0.0f);
                ColorOsFloatingBar.this.setTranslationY(0.0f);
                ColorOsFloatingBar.this.setScaleX(1.0f);
                ColorOsFloatingBar.this.setScaleY(1.0f);
                if (!ColorOsFloatingBar.this.mPullUpRipped) {
                    ColorOsFloatingBar.this.setTabsStretch(1.0f, 1.0f, 0.0f);
                }
            }
        });
        this.mStretchSnapAnimator.start();
    }

    private int dp(float f) {
        return Math.round(this.mDensity * f);
    }

    private float dpF(float f) {
        return this.mDensity * f;
    }

    public static final class TabIconView extends View {
        public static final int TYPE_FUNCTIONS = 2;
        public static final int TYPE_HOME = 0;
        public static final int TYPE_INFO = 1;
        public static final int TYPE_LOGS = 3;
        public static final int TYPE_TASKS = 4;
        private boolean mActive;
        private final Paint mPaint;
        private final Path mPath;
        private final int mType;

        public TabIconView(Context context, int i, float f) {
            super(context);
            this.mPaint = new Paint(1);
            this.mPath = new Path();
            this.mActive = false;
            this.mType = i;
            this.mPaint.setStrokeCap(Paint.Cap.ROUND);
            this.mPaint.setStrokeJoin(Paint.Join.ROUND);
            updateColor();
        }

        public void setActive(boolean z) {
            if (this.mActive != z) {
                this.mActive = z;
                updateColor();
                invalidate();
            }
        }

        private void updateColor() {
            int i;
            boolean z = SettingsActivity.sIsLightTheme;
            Paint paint = this.mPaint;
            if (this.mActive) {
                i = z ? -434365410 : -419430401;
            } else {
                i = z ? -1726211042 : -1191182337;
            }
            paint.setColor(i);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            if (width > 0.0f && height > 0.0f) {
                float f = width / 24.0f;
                float f2 = height / 24.0f;
                this.mPath.reset();
                if (this.mType == 0) {
                    if (this.mActive) {
                        this.mPath.setFillType(Path.FillType.WINDING);
                        this.mPaint.setStyle(Paint.Style.FILL);
                        this.mPath.moveTo(4.05f * f, 9.85f * f2);
                        this.mPath.cubicTo(4.05f * f, 9.18f * f2, 4.35f * f, 8.54f * f2, 4.87f * f, 8.11f * f2);
                        this.mPath.lineTo(10.47f * f, 3.43f * f2);
                        this.mPath.cubicTo(11.35f * f, 2.69f * f2, 12.65f * f, 2.69f * f2, 13.53f * f, 3.43f * f2);
                        this.mPath.lineTo(19.13f * f, 8.11f * f2);
                        this.mPath.cubicTo(19.65f * f, 8.54f * f2, 19.95f * f, 9.18f * f2, 19.95f * f, 9.85f * f2);
                        this.mPath.lineTo(19.95f * f, 18.18f * f2);
                        this.mPath.cubicTo(19.95f * f, 19.38f * f2, 18.98f * f, 20.35f * f2, 17.78f * f, 20.35f * f2);
                        this.mPath.lineTo(14.28f * f, 20.35f * f2);
                        this.mPath.lineTo(14.28f * f, 13.12f * f2);
                        this.mPath.cubicTo(14.28f * f, 12.57f * f2, 13.83f * f, 12.12f * f2, 13.28f * f, 12.12f * f2);
                        this.mPath.lineTo(10.72f * f, 12.12f * f2);
                        this.mPath.cubicTo(10.17f * f, 12.12f * f2, 9.72f * f, 12.57f * f2, 9.72f * f, 13.12f * f2);
                        this.mPath.lineTo(9.72f * f, 20.35f * f2);
                        this.mPath.lineTo(6.22f * f, 20.35f * f2);
                        this.mPath.cubicTo(5.02f * f, 20.35f * f2, 4.05f * f, 19.38f * f2, 4.05f * f, 18.18f * f2);
                        this.mPath.close();
                        canvas.drawPath(this.mPath, this.mPaint);
                        return;
                    }
                    this.mPaint.setStyle(Paint.Style.STROKE);
                    this.mPaint.setStrokeWidth(1.9f * f);
                    this.mPath.moveTo(9.55f * f, 19.55f * f2);
                    this.mPath.lineTo(6.22f * f, 19.55f * f2);
                    this.mPath.cubicTo(5.02f * f, 19.55f * f2, 4.05f * f, 18.58f * f2, 4.05f * f, 17.38f * f2);
                    this.mPath.lineTo(4.05f * f, 9.85f * f2);
                    this.mPath.cubicTo(4.05f * f, 9.18f * f2, 4.35f * f, 8.54f * f2, 4.87f * f, 8.11f * f2);
                    this.mPath.lineTo(10.47f * f, 3.43f * f2);
                    this.mPath.cubicTo(11.35f * f, 2.69f * f2, 12.65f * f, 2.69f * f2, 13.53f * f, 3.43f * f2);
                    this.mPath.lineTo(19.13f * f, 8.11f * f2);
                    this.mPath.cubicTo(19.65f * f, 8.54f * f2, 19.95f * f, 9.18f * f2, 19.95f * f, 9.85f * f2);
                    this.mPath.lineTo(19.95f * f, 17.38f * f2);
                    this.mPath.cubicTo(19.95f * f, 18.58f * f2, 18.98f * f, 19.55f * f2, 17.78f * f, 19.55f * f2);
                    this.mPath.lineTo(14.45f * f, 19.55f * f2);
                    this.mPath.lineTo(14.45f * f, 13.2f * f2);
                    this.mPath.cubicTo(14.45f * f, 12.65f * f2, 14.0f * f, 12.2f * f2, 13.45f * f, 12.2f * f2);
                    this.mPath.lineTo(10.55f * f, 12.2f * f2);
                    this.mPath.cubicTo(10.0f * f, 12.2f * f2, 9.55f * f, 12.65f * f2, 9.55f * f, 13.2f * f2);
                    this.mPath.close();
                    canvas.drawPath(this.mPath, this.mPaint);
                    return;
                }
                if (this.mType == 2) {
                    if (this.mActive) {
                        this.mPath.setFillType(Path.FillType.WINDING);
                        this.mPaint.setStyle(Paint.Style.FILL);
                        this.mPath.addRoundRect(3.15f * f, 3.15f * f2, 10.85f * f, 10.85f * f2, 2.05f * f, 2.05f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(13.15f * f, 3.15f * f2, 20.85f * f, 10.85f * f2, 2.05f * f, 2.05f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(3.15f * f, 13.15f * f2, 10.85f * f, 20.85f * f2, 2.05f * f, 2.05f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(13.15f * f, 13.15f * f2, 20.85f * f, 20.85f * f2, 2.05f * f, 2.05f * f2, Path.Direction.CW);
                        canvas.drawPath(this.mPath, this.mPaint);
                        return;
                    }
                    this.mPaint.setStyle(Paint.Style.STROKE);
                    this.mPaint.setStrokeWidth(1.85f * f);
                    this.mPath.addRoundRect(3.95f * f, 3.95f * f2, 10.05f * f, 10.05f * f2, 1.25f * f, 1.25f * f2, Path.Direction.CW);
                    this.mPath.addRoundRect(13.95f * f, 3.95f * f2, 20.05f * f, 10.05f * f2, 1.25f * f, 1.25f * f2, Path.Direction.CW);
                    this.mPath.addRoundRect(3.95f * f, 13.95f * f2, 10.05f * f, 20.05f * f2, 1.25f * f, 1.25f * f2, Path.Direction.CW);
                    this.mPath.addRoundRect(13.95f * f, 13.95f * f2, 20.05f * f, 20.05f * f2, 1.25f * f, 1.25f * f2, Path.Direction.CW);
                    canvas.drawPath(this.mPath, this.mPaint);
                    return;
                }
                if (this.mType == 3) {
                    if (this.mActive) {
                        this.mPath.setFillType(Path.FillType.EVEN_ODD);
                        this.mPaint.setStyle(Paint.Style.FILL);
                        this.mPath.addRoundRect(4.2f * f, 3.15f * f2, 19.8f * f, 20.85f * f2, 2.6f * f, 2.6f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(8.0f * f, 7.3f * f2, 16.0f * f, 9.1f * f2, 0.9f * f, 0.9f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(8.0f * f, 11.1f * f2, 16.0f * f, 12.9f * f2, 0.9f * f, 0.9f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(8.0f * f, 14.9f * f2, 13.4f * f, 16.7f * f2, 0.9f * f, 0.9f * f2, Path.Direction.CW);
                        canvas.drawPath(this.mPath, this.mPaint);
                        return;
                    }
                    this.mPaint.setStyle(Paint.Style.STROKE);
                    this.mPaint.setStrokeWidth(1.9f * f);
                    this.mPath.addRoundRect(4.8f * f, 3.8f * f2, 19.2f * f, 20.2f * f2, 2.2f * f, 2.2f * f2, Path.Direction.CW);
                    canvas.drawPath(this.mPath, this.mPaint);
                    canvas.drawLine(8.2f * f, 8.4f * f2, 15.8f * f, 8.4f * f2, this.mPaint);
                    canvas.drawLine(8.2f * f, 12.0f * f2, 15.8f * f, 12.0f * f2, this.mPaint);
                    canvas.drawLine(8.2f * f, 15.6f * f2, 13.2f * f, 15.6f * f2, this.mPaint);
                    return;
                }
                if (this.mType == 4) {
                    if (this.mActive) {
                        this.mPath.setFillType(Path.FillType.WINDING);
                        this.mPaint.setStyle(Paint.Style.FILL);
                        this.mPath.addRoundRect(3.6f * f, 10.2f * f2, 7.8f * f, 20.4f * f2, 1.8f * f, 1.8f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(9.9f * f, 3.6f * f2, 14.1f * f, 20.4f * f2, 1.8f * f, 1.8f * f2, Path.Direction.CW);
                        this.mPath.addRoundRect(16.2f * f, 7.2f * f2, 20.4f * f, 20.4f * f2, 1.8f * f, 1.8f * f2, Path.Direction.CW);
                        canvas.drawPath(this.mPath, this.mPaint);
                        return;
                    }
                    this.mPaint.setStyle(Paint.Style.STROKE);
                    this.mPaint.setStrokeWidth(1.85f * f);
                    this.mPath.addRoundRect(4.0f * f, 10.6f * f2, 7.4f * f, 20.0f * f2, 1.3f * f, 1.3f * f2, Path.Direction.CW);
                    this.mPath.addRoundRect(10.3f * f, 4.0f * f2, 13.7f * f, 20.0f * f2, 1.3f * f, 1.3f * f2, Path.Direction.CW);
                    this.mPath.addRoundRect(16.6f * f, 7.6f * f2, 20.0f * f, 20.0f * f2, 1.3f * f, 1.3f * f2, Path.Direction.CW);
                    canvas.drawPath(this.mPath, this.mPaint);
                    return;
                }
                if (this.mActive) {
                    this.mPath.setFillType(Path.FillType.EVEN_ODD);
                    this.mPaint.setStyle(Paint.Style.FILL);
                    this.mPath.addCircle(12.0f * f, 12.0f * f2, 9.35f * f, Path.Direction.CW);
                    this.mPath.addRoundRect(10.95f * f, 9.1f * f2, 13.05f * f, 17.5f * f2, 1.05f * f, 1.05f * f2, Path.Direction.CW);
                    this.mPath.addCircle(12.0f * f, 7.0f * f2, 1.15f * f, Path.Direction.CW);
                    canvas.drawPath(this.mPath, this.mPaint);
                    return;
                }
                this.mPaint.setStyle(Paint.Style.STROKE);
                this.mPaint.setStrokeWidth(1.9f * f);
                canvas.drawCircle(12.0f * f, 12.0f * f2, 8.85f * f, this.mPaint);
                this.mPaint.setStrokeWidth(2.05f * f);
                canvas.drawLine(12.0f * f, 10.1f * f2, 12.0f * f, 16.25f * f2, this.mPaint);
                this.mPaint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(12.0f * f, 7.3f * f2, 1.15f * f, this.mPaint);
            }
        }
    }
}
