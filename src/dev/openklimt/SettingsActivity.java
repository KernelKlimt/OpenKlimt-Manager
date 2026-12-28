package dev.openklimt;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.transition.ChangeBounds;
import android.transition.TransitionManager;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewOverlay;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.OverScroller;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import dev.openklimt.launcher.LauncherSettingsHelper;
import dev.openklimt.ui.AppStrings;
import dev.openklimt.ui.onextbox.ColorOsAppBarBlurView;
import dev.openklimt.ui.onextbox.ColorOsAuroraBackgroundView;
import dev.openklimt.ui.onextbox.ColorOsFloatingBar;
import dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView;
import dev.openklimt.ui.onextbox.ColorOsGlassButton;
import dev.openklimt.ui.onextbox.ColorOsPillButton;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class SettingsActivity extends Activity {
    public static final String ACTION_RESTART_CAMERA = "dev.openklimt.ACTION_RESTART_CAMERA";
    private static final String ASSET_FLASHLIGHT_ZIP = "KlimtTFix.zip";
    private static final String ASSET_RING_MODE_ZIP = "ring_mode_sync_v1.0.zip";
    private static final String ASSET_TWEAKS_ZIP = "klimt-port-tweaks-v2.0.zip";
    private static final String ASSET_VOLUME_FIX_ZIP = "KlimtVFix.zip";
    private static final String ASSET_VIBRO_PATCH_ZIP = "Klimt_Vibration_patch_v1.0.zip";
    public static final String KEY_10X_SHARPNESS_BOOST = "enable_10x_sharpness_boost";
    public static final String KEY_ADD_10X_ZOOM_BUTTON = "add_10x_zoom_button";
    public static final String KEY_APP_HAPTICS = "app_haptics";
    public static final String KEY_APP_THEME = "app_theme";
    public static final String KEY_DEFAULT_TAB = "default_tab";
    public static final String KEY_DISABLE_AUTO_FRAMERATE = "disable_auto_framerate";
    private static final String KEY_DOCK_SEARCH_HISTORY = "dock_search_history";
    public static final String KEY_ENABLE_ACTION_BUTTON = "enable_action_button";
    public static final String KEY_ENABLE_AUTO_BRIGHTNESS_FIX = "enable_auto_brightness_fix";
    public static final String KEY_ENABLE_BREENO_AI = "enable_breeno_ai";
    public static final String KEY_ENABLE_CAMERA_PORT_FIX = "enable_camera_port_fix";
    public static final String KEY_ENABLE_CUSTOM_PHOTO_ZOOM = "enable_custom_photo_zoom";
    public static final String KEY_ENABLE_CUSTOM_VIDEO_ZOOM = "enable_custom_video_zoom";
    public static final String KEY_ENABLE_CUSTOM_WATERMARK_MODEL = "enable_custom_watermark_model";
    public static final String KEY_ENABLE_GALLERY_RETOUCH_FIX = "enable_gallery_retouch_fix";
    public static final String KEY_KEEP_GALLERY_FILTER = "keep_gallery_filter";
    public static final String KEY_ENABLE_HDR_BRIGHTNESS_FIX = "enable_hdr_brightness_fix";
    public static final String KEY_ENABLE_OREALITY_FIX = "enable_oreality_fix";
    public static final String KEY_ENABLE_PORT_CLEANUP = "enable_port_cleanup";
    public static final String KEY_ENABLE_SEARCH_BAR_STYLE = "enable_search_bar_style";
    public static final String KEY_ENABLE_WATERMARK = "enable_watermark";
    public static final String KEY_FORCE_THERMAL_OFF = "force_thermal_off";
    public static final String KEY_IMPROVE_ACTION_VIBRATION = "improve_action_button_vibration";
    public static final String KEY_MAX_PHOTO_ZOOM = "max_photo_zoom";
    public static final String KEY_MAX_VIDEO_ZOOM = "max_video_zoom";
    public static final String KEY_SEARCH_BAR_ALPHA = "search_bar_alpha";
    public static final String KEY_SEARCH_BAR_BLUR_ENABLE = "search_bar_blur_enable";
    public static final String KEY_SEARCH_BAR_BLUR_RADIUS = "search_bar_blur_radius";
    public static final String KEY_SEARCH_BAR_BORDER_WIDTH = "search_bar_border_width";
    public static final String KEY_SEARCH_BAR_COLOR = "search_bar_color";
    public static final String KEY_SEARCH_BAR_HIGHLIGHT_ENABLE = "search_bar_highlight_enable";
    public static final String KEY_SEARCH_BAR_HIGHLIGHT_INTENSITY = "search_bar_highlight_intensity";
    public static final String KEY_SEARCH_BAR_MONO_ICONS = "search_bar_mono_icons";
    public static final String KEY_SMOOTH_PREVIEW_ZOOM = "smooth_preview_zoom";
    public static final String KEY_SMOOTH_ZOOM_SPEED_MS = "smooth_zoom_speed_ms";
    public static final String KEY_UNLOCK_FULL_SHOTSTEADY = "unlock_full_shotsteady";
    public static final String KEY_UNLOCK_SELFIE_RES_FPS = "unlock_selfie_res_fps";
    public static final String KEY_VIB_CAMERA = "vib_camera";
    public static final String KEY_VIB_CHARGER_PULSE = "vib_charger_pulse";
    public static final String KEY_VIB_FINGERPRINT = "vib_fingerprint";
    public static final String KEY_VIB_QS_SLIDERS = "vib_qs_sliders";
    public static final String KEY_WATERMARK_CUSTOM_TEXT = "watermark_custom_text";
    public static final String KEY_WATERMARK_MODEL_MODE = "watermark_model_mode";
    private static final String MODULE_DIR_FLASHLIGHT = "/data/adb/modules/KlimtTFix";
    private static final String MODULE_DIR_RING_MODE = "/data/adb/modules/ring_mode_sync";
    private static final String MODULE_DIR_TWEAKS = "/data/adb/modules/klimt-port-tweaks";
    private static final String MODULE_DIR_VOLUME_FIX = "/data/adb/modules/KlimtVFix";
    private static final String MODULE_DIR_VIBRO_PATCH = "/data/adb/modules/klimt_vibration_patch";
    private static final String MODULE_ID_FLASHLIGHT = "KlimtTFix";
    private static final String MODULE_ID_RING_MODE = "ring_mode_sync";
    private static final String MODULE_ID_TWEAKS = "klimt-port-tweaks";
    private static final String MODULE_ID_VOLUME_FIX = "KlimtVFix";
    private static final String MODULE_ID_VIBRO_PATCH = "klimt_vibration_patch";
    public static final String PREF_NAME = "klimt_camera_prefs";
    private static final int VIEW_ACTION_BUTTON = 3;
    private static final int VIEW_APP_SETTINGS = 6;
    private static final int VIEW_AUDIO = 7;
    private static final int VIEW_BRIGHTNESS = 2;
    private static final int VIEW_CAMERA = 1;
    private static final int VIEW_FLASHLIGHT = 4;
    private static final int VIEW_MAIN = 0;
    private static final int VIEW_SEARCH_BAR = 8;
    private static final int VIEW_TWEAKS_WEBUI = 5;
    private static final int VIEW_OTA_UPDATES = 9;
    private static boolean sFrameRateReflectInit;
    private static Method sSetRequestedFrameRateMethod;
    private View mAboutScrollView;
    private ColorOsPillButton mAboutOtaBtn;
    private Runnable mRefreshAboutOtaBtn;
    private SharedPreferences.OnSharedPreferenceChangeListener mOtaPrefListener;
    private View mActionButtonEntryRow;
    private TextView mActionButtonLockHintView;
    private Runnable mActivePopupDismiss;
    private Runnable mActiveOtaReopen;
    private View mAudioEntryRow;
    private TextView mAudioLockHintView;
    private View mBrightnessEntryRow;
    private TextView mBrightnessLockHintView;
    private View mCameraEntryRow;
    private TextView mCameraLockHintView;
    private PredictiveBackLayout mCurrentSubpageLayout;
    private DockSearchMorph mDockSearchMorph;
    private ColorOsPillButton mFirstSetupCompleteBtn;
    private Runnable mFirstSetupGreetingRunnable;
    private Handler mFirstSetupHandler;
    private TextView mFirstSetupLspBadge;
    private ViewGroup mFirstSetupMainContent;
    private View mFirstSetupOverlay;
    private Runnable mFirstSetupPollRunnable;
    private ValueAnimator mFirstSetupPulseAnimator;
    private TextView mFirstSetupRootBadge;
    private View mFlashlightEntryRow;
    private TextView mFlashlightLockHintView;
    private View mVibroPatchEntryRow;
    private TextView mVibroPatchLockHintView;
    private Runnable mRefreshVibroPatchState;
    private ColorOsFloatingBar mFloatingBottomBar;
    private ColorOsAuroraBackgroundView mMainAuroraBg;
    private ValueAnimator mMainPageSettleAnimator;
    private View mMainScrollView;
    private ColorOsFloatingBar.OnTabSelectedListener mMainTabListener;
    private float[] mMainTabProgress;
    private View[] mMainTabViews;
    private View mModulesScrollView;
    private String mPendingSearchHighlightTitle;
    private File mPreloadedTweaksIndexFile;
    private PredictiveBackLayout mPreloadedTweaksPage;
    private Runnable mPreloadedTweaksRestoreBar;
    private WebView mPreloadedTweaksWebView;
    private View mRebootFab;
    private Runnable mRefreshFlashlightState;
    private Runnable mRefreshRingModeState;
    private Runnable mRefreshTweaksState;
    private Runnable mRefreshVolumeFixState;
    private View mRingModeEntryRow;
    private TextView mRingModeLockHintView;
    private FrameLayout mRootContainer;
    private View mSearchBarEntryRow;
    private TextView mSearchBarLockHintView;
    private TextView mStatusLineTextView;
    private float mSwipeDownX;
    private float mSwipeDownY;
    private VelocityTracker mSwipeVelocityTracker;
    private View mTweaksEntryRow;
    private TextView mTweaksLockHintView;
    private Runnable mTweaksRefreshLogs;
    private Runnable mTweaksRefreshMain;
    private Runnable mTweaksRefreshTasks;
    private View[] mTweaksTabViews;
    private WebView mTweaksWebView;
    private View mVibrationEntryRow;
    private TextView mVibrationLockHintView;
    private View mVolumeFixEntryRow;
    private TextView mVolumeFixLockHintView;
    public static boolean sIsLightTheme = false;
    public static boolean sAppHaptics = true;
    private static boolean sPendingReopenAppSettings = false;
    private static boolean sPendingSkipAppSettingsAnim = false;
    private static int sPendingAppSettingsScrollY = 0;
    private static int sPendingMainTabIndex = -1;
    private static Bitmap sThemeTransitionBitmap = null;
    private static boolean sThemeTransitionToDark = false;
    private static float sThemeTransitionOriginX = -1.0f;
    private static float sThemeTransitionOriginY = -1.0f;
    private static Bitmap sLightLogoBitmap = null;
    private static int COLOR_BG = Color.parseColor("#000000");
    private static int COLOR_CARD = Color.parseColor("#19191B");
    private static int COLOR_CARD_PRESSED = Color.parseColor("#232326");
    private static int COLOR_CARD_STROKE = Color.parseColor("#12FFFFFF");
    private static int COLOR_TEXT_PRIMARY = Color.parseColor("#FFFFFF");
    private static int COLOR_TEXT_SECONDARY = Color.parseColor("#8E8E93");
    private static final int COLOR_TEXT_WARNING = Color.parseColor("#FF9F0A");
    private static final int COLOR_TEXT_ACTIVE = Color.parseColor("#34C759");
    private static final int COLOR_TEXT_INACTIVE = Color.parseColor("#FF3B30");
    private static int COLOR_SECTION_HEADER = Color.parseColor("#8E8E93");
    private static final int COLOR_COLOROS_BLUE = Color.parseColor("#007AFF");
    private static final int COLOR_COLOROS_PRIMARY_PRESSED = Color.parseColor("#0056B3");
    private static final int COLOR_COLOROS_BG_TINT = Color.parseColor("#26007AFF");
    private static int COLOR_SWITCH_OFF = Color.parseColor("#39393D");
    private static int COLOR_DIVIDER = Color.parseColor("#14FFFFFF");
    private static volatile int sActiveButtonPulls = 0;
    private float mPageDragTouchRawY = -1.0f;
    private float mPageDragLastX = 0.0f;
    private float mPageDragVelLag = 0.0f;
    private MiuixSwitch mActiveSlidingSwitch = null;
    private int mMainTabIndex = 0;
    private int mTweaksTabIndex = 0;
    private boolean mPreloadedTweaksLoaded = false;
    private boolean mPreloadingTweaks = false;
    private boolean mSwipeTracking = false;
    private boolean mSwipeConsumed = false;
    private boolean mPageDragging = false;
    private float mPageDragStartX = 0.0f;
    private boolean mSettlingFromDrag = false;
    private int mCurrentView = 0;
    private boolean mHasFlashedAnyModule = false;
    private volatile boolean mHasRootAccess = false;
    private volatile boolean mHasLspAccess = false;
    private boolean mIsKlimtDevice = false;
    private static final String REQUIRED_CAMERA_VERSION = "6.7.000790.0";
    private boolean mIsCameraVersionValid = true;
    private boolean mTweaksFlashedThisBoot = false;

    private void applyThemePalette() {
        boolean z;
        SharedPreferences modulePrefs = getModulePrefs();
        String string = modulePrefs.getString(KEY_APP_THEME, AppStrings.LANG_SYSTEM);
        if ("light".equals(string)) {
            z = false;
        } else {
            z = "dark".equals(string) || (getResources().getConfiguration().uiMode & 48) == 32;
        }
        sIsLightTheme = z ? false : true;
        sAppHaptics = modulePrefs.getBoolean(KEY_APP_HAPTICS, true);
        if (sIsLightTheme) {
            COLOR_BG = Color.parseColor("#F5F5F7");
            COLOR_CARD = Color.parseColor("#FFFFFF");
            COLOR_CARD_PRESSED = Color.parseColor("#EAEAEF");
            COLOR_CARD_STROKE = Color.parseColor("#14000000");
            COLOR_TEXT_PRIMARY = Color.parseColor("#1C1C1E");
            COLOR_TEXT_SECONDARY = Color.parseColor("#6E6E73");
            COLOR_SECTION_HEADER = Color.parseColor("#6E6E73");
            COLOR_SWITCH_OFF = Color.parseColor("#D1D1D6");
            COLOR_DIVIDER = Color.parseColor("#14000000");
            return;
        }
        COLOR_BG = Color.parseColor("#000000");
        COLOR_CARD = Color.parseColor("#19191B");
        COLOR_CARD_PRESSED = Color.parseColor("#232326");
        COLOR_CARD_STROKE = Color.parseColor("#12FFFFFF");
        COLOR_TEXT_PRIMARY = Color.parseColor("#FFFFFF");
        COLOR_TEXT_SECONDARY = Color.parseColor("#8E8E93");
        COLOR_SECTION_HEADER = Color.parseColor("#8E8E93");
        COLOR_SWITCH_OFF = Color.parseColor("#39393D");
        COLOR_DIVIDER = Color.parseColor("#14FFFFFF");
    }

    private String getSysProp(String str) {
        try {
            Object objInvoke = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, "");
            return objInvoke != null ? objInvoke.toString().trim() : "";
        } catch (Throwable th) {
            return "";
        }
    }

    private boolean checkIsCameraVersionValid() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo("com.android.camera", 0);
            return pi != null && REQUIRED_CAMERA_VERSION.equals(pi.versionName);
        } catch (Throwable th) {
            return false;
        }
    }

    private boolean checkIsKlimtDevice() {
        for (String str : new String[]{Build.DEVICE, Build.PRODUCT, Build.BOARD, Build.MODEL, Build.HARDWARE, getSysProp("ro.product.device"), getSysProp("ro.product.vendor.device"), getSysProp("ro.product.odm.device"), getSysProp("ro.product.system.device"), getSysProp("ro.product.model"), getSysProp("ro.product.vendor.model")}) {
            if (str != null) {
                String lowerCase = str.toLowerCase(Locale.US);
                if (lowerCase.contains("klimt") || lowerCase.contains("15t pro") || lowerCase.contains("2506bpn68g")) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openExternalUrl(String str) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
        } catch (Throwable th) {
            Toast.makeText(this, AppStrings.t(this, "Unable to open link"), 0).show();
        }
    }

    public static boolean isHookActive() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Interpolator getSpringInterpolator() {
        return Build.VERSION.SDK_INT >= 21 ? new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f) : new DecelerateInterpolator(1.8f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Interpolator getEmphasizedInterpolator() {
        return Build.VERSION.SDK_INT >= 21 ? new PathInterpolator(0.18f, 0.88f, 0.22f, 1.0f) : new DecelerateInterpolator(2.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public FrameLayout createColorOsDialogContainer(final LinearLayout linearLayout) {
        final ColorOsGlassBackgroundView colorOsGlassBackgroundView = new ColorOsGlassBackgroundView(this, !sIsLightTheme, 30.0f);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(30.0f));
        gradientDrawable.setColor(sIsLightTheme ? -419430401 : -2011291611);
        gradientDrawable.setStroke(Math.max(1, dp(0.8f)), sIsLightTheme ? 436207616 : 536870911);
        final View view = new View(this);
        view.setBackground(gradientDrawable);
        if (Build.VERSION.SDK_INT >= 21) {
            view.setElevation(dp(20.0f));
        }
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(22.0f), dp(22.0f), dp(22.0f), dp(20.0f));
        linearLayout.setClipChildren(false);
        linearLayout.setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            linearLayout.setElevation(dp(30.0f));
        }
        FrameLayout frameLayout = new FrameLayout(this) { // from class: dev.openklimt.SettingsActivity.1
            @Override // android.widget.FrameLayout, android.view.View
            protected void onMeasure(int i, int i2) {
                linearLayout.measure(i, i2);
                int measuredWidth = linearLayout.getMeasuredWidth();
                int measuredHeight = linearLayout.getMeasuredHeight();
                int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(measuredWidth, 1073741824);
                int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(measuredHeight, 1073741824);
                colorOsGlassBackgroundView.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
                view.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
                setMeasuredDimension(measuredWidth, measuredHeight);
            }
        };
        frameLayout.setClipChildren(false);
        frameLayout.setClipToPadding(false);
        frameLayout.setClickable(true);
        frameLayout.addView(colorOsGlassBackgroundView, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(view, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    private int getTabletHorizontalPaddingPx(int basePaddingDp) {
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int maxContentW = dp(680.0f);
        int basePx = dp((float) basePaddingDp);
        if (screenW - (basePx * 2) > maxContentW) {
            return (screenW - maxContentW) / 2;
        }
        return basePx;
    }

    public Runnable showColorOsOverlayDialog(FrameLayout frameLayout) {
        return showColorOsOverlayDialog(frameLayout, false);
    }

    private Runnable showColorOsOverlayDialog(final FrameLayout frameLayout, final boolean z) {
        if (this.mRootContainer == null) {
            return new Runnable() { // from class: dev.openklimt.SettingsActivity.2
                @Override // java.lang.Runnable
                public void run() {
                }
            };
        }
        if (this.mActivePopupDismiss != null) {
            this.mActivePopupDismiss.run();
        }
        final FrameLayout frameLayout2 = new FrameLayout(this);
        frameLayout2.setClickable(true);
        frameLayout2.setFocusable(true);
        frameLayout2.setClipChildren(false);
        frameLayout2.setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            frameLayout2.setElevation(dp(60.0f));
            frameLayout2.setZ(300.0f);
        }
        final View view = new View(this);
        view.setBackgroundColor(1375731712);
        view.setAlpha(0.0f);
        frameLayout2.addView(view, new FrameLayout.LayoutParams(-1, -1));
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int maxDialogW = dp(480.0f);
        int sideMargin = dp(z ? 16.0f : 10.0f);
        int dialogW = (screenW - (sideMargin * 2) > maxDialogW) ? maxDialogW : -1;
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(dialogW, -2);
        if (z) {
            layoutParams.gravity = 17;
            if (dialogW < 0) {
                layoutParams.leftMargin = sideMargin;
                layoutParams.rightMargin = sideMargin;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                frameLayout2.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: dev.openklimt.SettingsActivity.3
                    @Override // android.view.View.OnApplyWindowInsetsListener
                    public WindowInsets onApplyWindowInsets(View view2, WindowInsets windowInsets) {
                        int systemWindowInsetBottom;
                        try {
                            Object objInvoke = WindowInsets.class.getMethod("getInsets", Integer.TYPE).invoke(windowInsets, Integer.valueOf(((Integer) Class.forName("android.view.WindowInsets$Type").getMethod("ime", new Class[0]).invoke(null, new Object[0])).intValue()));
                            systemWindowInsetBottom = objInvoke != null ? objInvoke.getClass().getField("bottom").getInt(objInvoke) : 0;
                        } catch (Throwable th) {
                            systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
                        }
                        view2.setPadding(0, 0, 0, systemWindowInsetBottom);
                        return windowInsets;
                    }
                });
            }
        } else {
            layoutParams.gravity = 81;
            if (dialogW < 0) {
                layoutParams.leftMargin = sideMargin;
                layoutParams.rightMargin = sideMargin;
            }
            layoutParams.bottomMargin = dp(18.0f);
        }
        frameLayout2.addView(frameLayout, layoutParams);
        final boolean[] zArr = {false};
        final Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.4
            @Override // java.lang.Runnable
            public void run() {
                if (!zArr[0]) {
                    zArr[0] = true;
                    if (SettingsActivity.this.mActivePopupDismiss == this) {
                        SettingsActivity.this.mActivePopupDismiss = null;
                    }
                    frameLayout2.setClickable(false);
                    frameLayout2.setFocusable(false);
                    view.setOnClickListener(null);
                    view.setClickable(false);
                    frameLayout.setClickable(false);
                    try {
                        InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                        if (inputMethodManager != null) {
                            inputMethodManager.hideSoftInputFromWindow(frameLayout2.getWindowToken(), 0);
                        }
                    } catch (Throwable th) {
                    }
                    view.animate().cancel();
                    view.animate().alpha(0.0f).setDuration(220L).start();
                    frameLayout.animate().cancel();
                    if (z) {
                        frameLayout.animate().alpha(0.0f).scaleX(0.94f).scaleY(0.94f).setDuration(200L).setInterpolator(SettingsActivity.this.getEmphasizedInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.4.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (SettingsActivity.this.mRootContainer != null && frameLayout2.getParent() == SettingsActivity.this.mRootContainer) {
                                    SettingsActivity.this.mRootContainer.removeView(frameLayout2);
                                }
                            }
                        }).start();
                    } else {
                        frameLayout.animate().translationY(frameLayout.getHeight() > 0 ? frameLayout.getHeight() + SettingsActivity.this.dp(32.0f) : SettingsActivity.this.dp(300.0f)).setDuration(230L).setInterpolator(SettingsActivity.this.getEmphasizedInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.4.2
                            @Override // java.lang.Runnable
                            public void run() {
                                if (SettingsActivity.this.mRootContainer != null && frameLayout2.getParent() == SettingsActivity.this.mRootContainer) {
                                    SettingsActivity.this.mRootContainer.removeView(frameLayout2);
                                }
                            }
                        }).start();
                    }
                }
            }
        };
        view.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                runnable.run();
            }
        });
        this.mActivePopupDismiss = runnable;
        this.mRootContainer.addView(frameLayout2, new FrameLayout.LayoutParams(-1, -1));
        if (z && Build.VERSION.SDK_INT >= 20) {
            frameLayout2.requestApplyInsets();
        }
        frameLayout.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: dev.openklimt.SettingsActivity.6
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                frameLayout.getViewTreeObserver().removeOnPreDrawListener(this);
                if (z) {
                    frameLayout.setAlpha(0.0f);
                    frameLayout.setScaleX(0.94f);
                    frameLayout.setScaleY(0.94f);
                    frameLayout.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(SettingsActivity.this.getEmphasizedInterpolator()).start();
                } else {
                    frameLayout.setTranslationY(frameLayout.getHeight() > 0 ? frameLayout.getHeight() + SettingsActivity.this.dp(32.0f) : SettingsActivity.this.dp(300.0f));
                    frameLayout.animate().translationY(0.0f).setDuration(280L).setInterpolator(SettingsActivity.this.getEmphasizedInterpolator()).start();
                }
                view.animate().alpha(1.0f).setDuration(240L).setInterpolator(SettingsActivity.this.getEmphasizedInterpolator()).start();
                return true;
            }
        });
        return runnable;
    }

    private static final class DockSearchItem {
        final Runnable action;
        final String keywords;
        final String subtitle;
        final String title;

        DockSearchItem(String str, String str2, String str3, Runnable runnable) {
            this.title = str;
            this.subtitle = str2;
            this.keywords = str3;
            this.action = runnable;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<String> loadDockSearchHistory() {
        ArrayList arrayList = new ArrayList();
        String string = getModulePrefs().getString(KEY_DOCK_SEARCH_HISTORY, "");
        if (string == null || string.isEmpty()) {
            return arrayList;
        }
        String[] strArrSplit = string.split("\n");
        for (String str : strArrSplit) {
            String strTrim = str.trim();
            if (!strTrim.isEmpty() && !arrayList.contains(strTrim)) {
                arrayList.add(strTrim);
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveDockSearchHistory(String str) {
        int i = 0;
        if (str != null) {
            String strTrim = str.replace("\n", " ").trim();
            if (!strTrim.isEmpty()) {
                List<String> listLoadDockSearchHistory = loadDockSearchHistory();
                listLoadDockSearchHistory.remove(strTrim);
                listLoadDockSearchHistory.add(0, strTrim);
                while (listLoadDockSearchHistory.size() > VIEW_SEARCH_BAR) {
                    listLoadDockSearchHistory.remove(listLoadDockSearchHistory.size() - 1);
                }
                StringBuilder sb = new StringBuilder();
                while (true) {
                    int i2 = i;
                    if (i2 < listLoadDockSearchHistory.size()) {
                        if (i2 > 0) {
                            sb.append("\n");
                        }
                        sb.append(listLoadDockSearchHistory.get(i2));
                        i = i2 + 1;
                    } else {
                        getModulePrefs().edit().putString(KEY_DOCK_SEARCH_HISTORY, sb.toString()).apply();
                        return;
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearDockSearchHistory() {
        getModulePrefs().edit().remove(KEY_DOCK_SEARCH_HISTORY).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<DockSearchItem> buildDockSearchItems() {
        String str;
        ArrayList arrayList = new ArrayList();
        Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.7
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showCameraPage();
            }
        };
        Runnable runnable2 = new Runnable() { // from class: dev.openklimt.SettingsActivity.8
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showBrightnessPage();
            }
        };
        Runnable runnable3 = new Runnable() { // from class: dev.openklimt.SettingsActivity.9
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showActionButtonPage();
            }
        };
        Runnable runnable4 = new Runnable() { // from class: dev.openklimt.SettingsActivity.10
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showAudioPage();
            }
        };
        Runnable runnable5 = new Runnable() { // from class: dev.openklimt.SettingsActivity.11
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showVibrationPage();
            }
        };
        Runnable runnable6 = new Runnable() { // from class: dev.openklimt.SettingsActivity.12
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showSearchBarPage();
            }
        };
        Runnable runnable7 = new Runnable() { // from class: dev.openklimt.SettingsActivity.13
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showTweaksWebUiPage();
            }
        };
        Runnable runnable8 = new Runnable() { // from class: dev.openklimt.SettingsActivity.14
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.showAppSettingsPage();
            }
        };
        Runnable runnable9 = new Runnable() { // from class: dev.openklimt.SettingsActivity.15
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.settleMainPageTo(1, 280L);
                if (SettingsActivity.this.mFloatingBottomBar != null) {
                    SettingsActivity.this.mFloatingBottomBar.setSelectedIndex(1, true);
                }
            }
        };
        Runnable runnable10 = new Runnable() { // from class: dev.openklimt.SettingsActivity.16
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.settleMainPageTo(2, 280L);
                if (SettingsActivity.this.mFloatingBottomBar != null) {
                    SettingsActivity.this.mFloatingBottomBar.setSelectedIndex(2, true);
                }
            }
        };
        String strT = AppStrings.t(this, "Camera");
        String strT2 = AppStrings.t(this, "Brightness (Sensor Adapter)");
        String strT3 = AppStrings.t(this, "Action button");
        String strT4 = AppStrings.t(this, "Audio");
        String strT5 = AppStrings.t(this, "Other vibration stuff");
        String strT6 = AppStrings.t(this, "Launcher");
        String strT7 = AppStrings.t(this, "COS Tweaks");
        String strT8 = AppStrings.t(this, "Modules");
        String strT9 = AppStrings.t(this, "Settings");
        String strT10 = AppStrings.t(this, "About");
        if (this.mIsKlimtDevice) {
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Turn on Watermark"), strT, "camera watermark toggle photo " + AppStrings.allTerms("Turn on Watermark"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Custom Watermark Device Model"), strT, "camera watermark model phone toggle " + AppStrings.allTerms("Custom Watermark Device Model"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Custom Model Text"), strT, "camera watermark text name " + AppStrings.allTerms("Custom Model Text"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Unlock Full ShootSteady"), strT, "camera stabilization eis supereis 60fps 4k toggle " + AppStrings.allTerms("Unlock Full ShootSteady"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Turn Off Auto Framerate"), strT, "camera fps framerate drop 60fps toggle " + AppStrings.allTerms("Turn Off Auto Framerate"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Enhanced zoom buttons"), strT, "camera zoom 2.5x 10x buttons toggle " + AppStrings.allTerms("Enhanced zoom buttons"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Smooth Zooming"), strT, "camera zoom smooth animate toggle " + AppStrings.allTerms("Smooth Zooming"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Smooth Zoom Speed"), strT, "camera zoom speed slider 150ms 400ms 700ms " + AppStrings.allTerms("Smooth Zoom Speed"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Adjust Maximum Photo Zoom"), strT, "camera max photo zoom toggle 100x 200x " + AppStrings.allTerms("Adjust Maximum Photo Zoom"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Maximum Photo Zoom"), strT, "camera max photo zoom slider 10x 200x " + AppStrings.allTerms("Maximum Photo Zoom"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Adjust Maximum Video Zoom"), strT, "camera max video zoom toggle 15x 125x " + AppStrings.allTerms("Adjust Maximum Video Zoom"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Maximum Video Zoom"), strT, "camera max video zoom slider 15x 125x " + AppStrings.allTerms("Maximum Video Zoom"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Auto Stuck Detect"), strT, "camera watchdog recovery unstuck crash freeze " + AppStrings.allTerms("Auto Stuck Detect"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Unstuck (if the camera got bugged)"), strT, "camera unstuck restart recovery " + AppStrings.allTerms("Unstuck (if the camera got bugged)"), runnable));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Auto Brightness Fix"), strT2, "brightness sensor adapter lux auto " + AppStrings.allTerms("Auto Brightness Fix"), runnable2));
        }
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Enable power button as action button"), strT3, "action button power hold toggle " + AppStrings.allTerms("Enable power button as action button"), runnable3));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Breeno AI"), strT3, "action button breeno ai voice hold toggle " + AppStrings.allTerms("Breeno AI"), runnable3));
        if (this.mIsKlimtDevice) {
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Improve start vibration"), strT3, "action button haptic vibration thud toggle " + AppStrings.allTerms("Improve start vibration"), runnable3));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Fix OReality Sound Effects"), strT4, "audio sound oreality spatial eq dolby toggle " + AppStrings.allTerms("Fix OReality Sound Effects"), runnable4));
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Open Sound Effects Settings"), strT4, "audio sound oreality eq settings " + AppStrings.allTerms("Open Sound Effects Settings"), runnable4));
        }
        arrayList.add(new DockSearchItem(AppStrings.t(this, "QS brightness & torch sliders"), strT5, "vibration haptic qs brightness torch slider toggle " + AppStrings.allTerms("QS brightness & torch sliders"), runnable5));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Charger plug-in pulse"), strT5, "vibration haptic charger pulse toggle " + AppStrings.allTerms("Charger plug-in pulse"), runnable5));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Fingerprint unlock & error"), strT5, "vibration haptic fingerprint unlock error toggle " + AppStrings.allTerms("Fingerprint unlock & error"), runnable5));
        if (this.mIsKlimtDevice) {
            arrayList.add(new DockSearchItem(AppStrings.t(this, "Camera haptics"), strT5, "vibration haptic camera shutter zoom toggle " + AppStrings.allTerms("Camera haptics"), runnable5));
        }
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Dark folder open background"), strT6, "launcher folder dark background blur toggle " + AppStrings.allTerms("Dark folder open background"), runnable6));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Better Global Search"), strT6, "launcher global search pill morph liquid glass toggle " + AppStrings.allTerms("Better Global Search"), runnable6));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Disable BG Scanning"), strT7, "tweaks wifi bluetooth background scanning toggle " + AppStrings.allTerms("Disable BG Scanning"), runnable7));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Force Doze"), strT7, "tweaks battery doze sleep toggle " + AppStrings.allTerms("Force Doze"), runnable7));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Trim Doze Whitelist"), strT7, "tweaks battery doze whitelist oplus toggle " + AppStrings.allTerms("Trim Doze Whitelist"), runnable7));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Task Manager"), strT7, "tweaks cpu ram processes task manager " + AppStrings.allTerms("Task Manager"), runnable7));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Module Logs"), strT7, "tweaks logs debug " + AppStrings.allTerms("Module Logs"), runnable7));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Theme"), strT9, "app settings theme light dark system " + AppStrings.allTerms("Theme"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Haptic Feedback"), strT9, "app settings haptic vibration switch toggle " + AppStrings.allTerms("Haptic Feedback"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Default Tab on Launch"), strT9, "app settings default tab home modules about " + AppStrings.allTerms("Default Tab on Launch"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Language"), strT9, "app settings language english russian ukrainian vietnamese " + AppStrings.allTerms("Language"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Save Hook Logs"), strT9, "app settings logs diagnostics toggle " + AppStrings.allTerms("Save Hook Logs"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Export Settings"), strT9, "app settings backup export " + AppStrings.allTerms("Export Settings"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Import Settings"), strT9, "app settings backup import restore " + AppStrings.allTerms("Import Settings"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Reset All Settings"), strT9, "app settings reset defaults " + AppStrings.allTerms("Reset All Settings"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "Clear WebUI Cache"), strT9, "app settings webui cache clear " + AppStrings.allTerms("Clear WebUI Cache"), runnable8));
        if (this.mIsKlimtDevice) {
            arrayList.add(new DockSearchItem(strT, AppStrings.t(this, "Home"), "camera page " + AppStrings.allTerms("Home"), runnable));
            arrayList.add(new DockSearchItem(strT2, AppStrings.t(this, "Home"), "brightness page " + AppStrings.allTerms("Home"), runnable2));
        }
        arrayList.add(new DockSearchItem(strT3, AppStrings.t(this, "Home"), "action button page " + AppStrings.allTerms("Home"), runnable3));
        if (this.mIsKlimtDevice) {
            arrayList.add(new DockSearchItem(strT4, AppStrings.t(this, "Home"), "audio page " + AppStrings.allTerms("Home"), runnable4));
        }
        arrayList.add(new DockSearchItem(strT5, AppStrings.t(this, "Home"), "vibration page " + AppStrings.allTerms("Home"), runnable5));
        arrayList.add(new DockSearchItem(strT6, AppStrings.t(this, "Home"), "launcher page " + AppStrings.allTerms("Home"), runnable6));
        arrayList.add(new DockSearchItem(strT7, AppStrings.t(this, "Home"), "tweaks page " + AppStrings.allTerms("Home"), runnable7));
        if (this.mIsKlimtDevice) {
            str = "Fix The Low Volume, KlimtTFix, Ring Mode Vibration Sync, Vibration Patch";
        } else {
            str = "Fix The Low Volume, Ring Mode Vibration Sync";
        }
        arrayList.add(new DockSearchItem(strT8, str, "modules page " + str.toLowerCase() + " " + AppStrings.allTerms(str), runnable9));
        arrayList.add(new DockSearchItem(strT9, AppStrings.t(this, "About"), "app settings page " + AppStrings.allTerms("About"), runnable8));
        arrayList.add(new DockSearchItem(AppStrings.t(this, "OTA Updates"), AppStrings.t(this, "Settings"), "ota update notification check " + AppStrings.allTerms("OTA Updates"), new Runnable() {
            @Override
            public void run() {
                SettingsActivity.this.showOtaUpdatePage();
            }
        }));
        arrayList.add(new DockSearchItem(strT10, "OpenKlimt, Xiaomi 15T Pro", "about device credits " + AppStrings.allTerms("OpenKlimt, Xiaomi 15T Pro"), runnable10));
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void request120Fps(View view) {
        if (view != null && Build.VERSION.SDK_INT >= 35) {
            try {
                if (!sFrameRateReflectInit) {
                    sFrameRateReflectInit = true;
                    sSetRequestedFrameRateMethod = View.class.getMethod("setRequestedFrameRate", Float.TYPE);
                }
                if (sSetRequestedFrameRateMethod != null) {
                    sSetRequestedFrameRateMethod.invoke(view, Float.valueOf(120.0f));
                }
            } catch (Throwable th) {
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:45:0x009b  */
    private void applyWindow120Fps(Window window) {
        float refreshRate;
        Display defaultDisplay;
        Display.Mode mode;
        WindowManager windowManager;
        if (window != null) {
            try {
                WindowManager.LayoutParams attributes = window.getAttributes();
                if (Build.VERSION.SDK_INT < 23) {
                    refreshRate = 120.0f;
                } else {
                    if (Build.VERSION.SDK_INT >= 30) {
                        try {
                            defaultDisplay = (Display) Activity.class.getMethod("getDisplay", new Class[0]).invoke(this, new Object[0]);
                        } catch (Throwable th) {
                            defaultDisplay = null;
                        }
                    } else {
                        defaultDisplay = null;
                    }
                    if (defaultDisplay == null && (windowManager = getWindowManager()) != null) {
                        defaultDisplay = windowManager.getDefaultDisplay();
                    }
                    if (defaultDisplay == null) {
                        refreshRate = 120.0f;
                    } else {
                        Display.Mode mode2 = defaultDisplay.getMode();
                        Display.Mode[] supportedModes = defaultDisplay.getSupportedModes();
                        if (supportedModes != null) {
                            mode = null;
                            for (Display.Mode mode3 : supportedModes) {
                                if (mode2 != null && mode3.getPhysicalWidth() == mode2.getPhysicalWidth() && mode3.getPhysicalHeight() == mode2.getPhysicalHeight()) {
                                    float refreshRate2 = mode3.getRefreshRate();
                                    if (refreshRate2 <= 121.5f && (mode == null || refreshRate2 > mode.getRefreshRate())) {
                                        mode = mode3;
                                    }
                                }
                            }
                        } else {
                            mode = null;
                        }
                        if (mode == null) {
                            refreshRate = 120.0f;
                        } else {
                            attributes.preferredDisplayModeId = mode.getModeId();
                            refreshRate = mode.getRefreshRate();
                        }
                    }
                }
                attributes.preferredRefreshRate = refreshRate;
                window.setAttributes(attributes);
            } catch (Throwable th2) {
            }
            try {
                request120Fps(window.getDecorView());
            } catch (Throwable th3) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public DockSearchMorph ensureDockSearchMorph() {
        if (this.mDockSearchMorph == null && this.mRootContainer != null && this.mFloatingBottomBar != null) {
            this.mDockSearchMorph = new DockSearchMorph(this);
            this.mRootContainer.addView(this.mDockSearchMorph, Math.max(0, this.mRootContainer.indexOfChild(this.mFloatingBottomBar)), new FrameLayout.LayoutParams(-1, -1));
        }
        return this.mDockSearchMorph;
    }

    private final class DockSearchMorph extends FrameLayout {
        private final int PTS;
        private final List<DockSearchItem> allItems;
        private final Path base;
        private boolean bounced;
        private boolean cancelAborted;
        private ValueAnimator cancelAnim;
        private boolean closing;
        private ValueAnimator commitAnim;
        private boolean committed;
        private float currentCornerDp;
        private final View div;
        private float downX;
        private float downY;
        private boolean dragMode;
        private boolean dragging;
        private boolean draggingUp;
        private ValueAnimator expandAnim;
        private final Paint fillPaint;
        private ColorOsGlassBackgroundView glass;
        private final int headerH;
        private float histB;
        private final LinearLayout histBox;
        private ColorOsGlassBackgroundView histGlass;
        private final float histH;
        private GradientDrawable histLightTintBg;
        private View histLightTintView;
        private final FrameLayout histPanel;
        private float histT;
        private final EditText input;
        private boolean justClearedHistory;
        private GradientDrawable lightTintBg;
        private View lightTintView;
        private boolean metaBallChainApplied;
        private boolean outsideDown;
        private final FrameLayout panel;
        private final Path path;
        private float phase;
        private final float[] pos;
        private float progress;
        private float pull;
        private final TextView pullHint;
        private final float[] px;
        private final float[] py;
        private final RectF rect;
        private final LinearLayout resList;
        private float resultsExpand;
        private boolean resultsExpandedTarget;
        private List<Runnable> sessionActiveActions;
        private List<String> sessionActiveEntries;
        private List<String> sessionActiveKeys;
        private List<String> sessionActiveLabels;
        private List<Boolean> sessionHasSliders;
        private final Paint strokePaint;
        private final ScrollView sv;
        private final float[] tan;
        private final float tgtB;
        private final float tgtL;
        private final float tgtR;
        private final float tgtT;
        private float upStretch;
        private float wobble;

        DockSearchMorph(Context context) {
            super(context);
            this.PTS = 72;
            this.px = new float[72];
            this.py = new float[72];
            this.fillPaint = new Paint(1);
            this.strokePaint = new Paint(1);
            this.path = new Path();
            this.base = new Path();
            this.rect = new RectF();
            this.pos = new float[2];
            this.tan = new float[2];
            this.pull = 0.0f;
            this.progress = 0.0f;
            this.wobble = 0.0f;
            this.phase = 0.0f;
            this.committed = false;
            this.closing = false;
            this.cancelAborted = false;
            this.bounced = false;
            this.resultsExpand = 0.0f;
            this.resultsExpandedTarget = false;
            this.justClearedHistory = false;
            this.headerH = SettingsActivity.this.dp(58.0f);
            this.currentCornerDp = 30.0f;
            this.dragMode = false;
            this.dragging = false;
            this.draggingUp = false;
            this.outsideDown = false;
            this.upStretch = 0.0f;
            this.metaBallChainApplied = false;
            setWillNotDraw(false);
            if (Build.VERSION.SDK_INT >= 21) {
                setElevation(SettingsActivity.this.dp(12.0f));
            }
            DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
            float f = displayMetrics.widthPixels;
            float f2 = displayMetrics.heightPixels;
            float searchW = Math.min(f - (SettingsActivity.this.dp(14.0f) * 2.0f), SettingsActivity.this.dp(600.0f));
            this.tgtL = (f - searchW) * 0.5f;
            this.tgtR = this.tgtL + searchW;
            this.tgtT = SettingsActivity.this.dp(52.0f);
            this.tgtB = this.tgtT + Math.min(SettingsActivity.this.dp(430.0f), 0.54f * f2);
            this.histH = Math.min(SettingsActivity.this.dp(232.0f), 0.26f * f2);
            this.histB = f2 - SettingsActivity.this.dp(16.0f);
            this.histT = this.histB - this.histH;
            this.fillPaint.setStyle(Paint.Style.FILL);
            this.fillPaint.setColor(SettingsActivity.sIsLightTheme ? -922746881 : -1138744792);
            this.strokePaint.setStyle(Paint.Style.STROKE);
            this.strokePaint.setStrokeWidth(Math.max(1, SettingsActivity.this.dp(0.9f)));
            this.strokePaint.setColor(SettingsActivity.sIsLightTheme ? 436207616 : 654311423);
            this.allItems = SettingsActivity.this.buildDockSearchItems();
            this.glass = new ColorOsGlassBackgroundView(context, !SettingsActivity.sIsLightTheme, 30.0f);
            addView(this.glass, 0, new FrameLayout.LayoutParams(1, 1));
            this.glass.setBlurRadius(25.0f);
            this.histGlass = new ColorOsGlassBackgroundView(context, !SettingsActivity.sIsLightTheme, 28.0f);
            addView(this.histGlass, new FrameLayout.LayoutParams(1, 1));
            this.histGlass.setBlurRadius(25.0f);
            this.glass.setMetaBallActive(true);
            this.histGlass.setMetaBallActive(true);
            applyHardwareMetaBallChain(true);
            this.panel = new FrameLayout(context);
            this.panel.setAlpha(0.0f);
            this.panel.setElevation(SettingsActivity.this.dp(26.0f));
            this.panel.setPivotX(0.0f);
            this.panel.setPivotY(0.0f);
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    View.class.getMethod("setDefaultFocusHighlightEnabled", Boolean.TYPE).invoke(this.panel, false);
                } catch (Throwable th) {
                }
            }
            this.panel.setVisibility(4);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams((int) (this.tgtR - this.tgtL), (int) (this.tgtB - this.tgtT));
            layoutParams.leftMargin = (int) this.tgtL;
            layoutParams.topMargin = (int) this.tgtT;
            addView(this.panel, layoutParams);
            LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(1);
            this.panel.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
            LinearLayout linearLayout2 = new LinearLayout(context);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(SettingsActivity.this.dp(18.0f), 0, SettingsActivity.this.dp(8.0f), 0);
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, this.headerH));
            linearLayout2.addView(new View(context) { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.1
                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    Paint paint = new Paint(1);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setStrokeWidth(SettingsActivity.this.dp(2.0f));
                    paint.setColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                    float width = getWidth();
                    canvas.drawCircle(width * 0.44f, 0.44f * width, 0.3f * width, paint);
                    canvas.drawLine(width * 0.66f, width * 0.66f, width * 0.88f, width * 0.88f, paint);
                }
            }, new LinearLayout.LayoutParams(SettingsActivity.this.dp(22.0f), SettingsActivity.this.dp(22.0f)));
            this.input = new EditText(context);
            this.input.setBackground(null);
            this.input.setHint(AppStrings.t(context, "Search settings & modules..."));
            this.input.setHintTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
            this.input.setTextColor(SettingsActivity.COLOR_TEXT_PRIMARY);
            this.input.setTextSize(2, 16.0f);
            this.input.setTypeface(Typeface.create("sans-serif", 0));
            this.input.setSingleLine(true);
            this.input.setImeOptions(3);
            this.input.setPadding(SettingsActivity.this.dp(12.0f), 0, SettingsActivity.this.dp(8.0f), 0);
            linearLayout2.addView(this.input, new LinearLayout.LayoutParams(0, -1, 1.0f));
            TextView textView = new TextView(context);
            textView.setText("✕");
            textView.setTextSize(2, 16.0f);
            textView.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
            textView.setGravity(17);
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(SettingsActivity.this.dp(44.0f), -1));
            textView.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (DockSearchMorph.this.input.getText().length() > 0) {
                        DockSearchMorph.this.input.setText("");
                    } else {
                        DockSearchMorph.this.collapse();
                    }
                }
            });
            this.div = new View(context);
            this.div.setBackgroundColor(SettingsActivity.sIsLightTheme ? 335544320 : 536870911);
            linearLayout.addView(this.div, new LinearLayout.LayoutParams(-1, Math.max(1, SettingsActivity.this.dp(0.7f))));
            this.sv = SettingsActivity.this.new SpringScrollView(context);
            ((SpringScrollView) this.sv).setAllowShortOverscroll(true);
            this.sv.setOverScrollMode(2);
            this.sv.setVerticalScrollBarEnabled(false);
            this.sv.setClipToPadding(false);
            this.resList = new LinearLayout(context);
            this.resList.setOrientation(1);
            this.resList.setClipChildren(false);
            this.resList.setClipToPadding(false);
            this.resList.setPadding(SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(6.0f), SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(10.0f));
            this.sv.addView(this.resList, new ViewGroup.LayoutParams(-1, -2));
            linearLayout.addView(this.sv, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            this.histPanel = new FrameLayout(context);
            this.histPanel.setAlpha(0.0f);
            this.histPanel.setElevation(SettingsActivity.this.dp(26.0f));
            this.histPanel.setPivotX(0.0f);
            this.histPanel.setPivotY(0.0f);
            this.histPanel.setVisibility(4);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams((int) (this.tgtR - this.tgtL), (int) this.histH);
            layoutParams2.leftMargin = (int) this.tgtL;
            layoutParams2.topMargin = (int) this.histT;
            addView(this.histPanel, layoutParams2);
            this.pullHint = new TextView(context);
            this.pullHint.setText(AppStrings.t(context, "Pull down to close the search"));
            this.pullHint.setTextSize(2, 12.0f);
            this.pullHint.setTypeface(Typeface.create("sans-serif-medium", 0));
            this.pullHint.setTextColor(-855638017);
            this.pullHint.setGravity(17);
            this.pullHint.setAlpha(0.0f);
            this.pullHint.setVisibility(4);
            this.pullHint.setElevation(SettingsActivity.this.dp(26.0f));
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(-1, -2);
            layoutParams3.topMargin = (int) (this.histT - SettingsActivity.this.dp(24.0f));
            addView(this.pullHint, layoutParams3);
            SpringScrollView springScrollView = SettingsActivity.this.new SpringScrollView(context);
            springScrollView.setAllowShortOverscroll(true);
            springScrollView.setOverScrollMode(2);
            springScrollView.setVerticalScrollBarEnabled(false);
            this.histBox = new LinearLayout(context);
            this.histBox.setOrientation(1);
            this.histBox.setPadding(SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(10.0f));
            springScrollView.addView(this.histBox, new ViewGroup.LayoutParams(-1, -2));
            this.histPanel.addView(springScrollView, new FrameLayout.LayoutParams(-1, -1));
            this.input.addTextChangedListener(new TextWatcher() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.3
                @Override // android.text.TextWatcher
                public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                }

                @Override // android.text.TextWatcher
                public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                }

                @Override // android.text.TextWatcher
                public void afterTextChanged(Editable editable) {
                    DockSearchMorph.this.refreshResults();
                }
            });
            this.input.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.4
                @Override // android.widget.TextView.OnEditorActionListener
                public boolean onEditorAction(TextView textView2, int i, KeyEvent keyEvent) {
                    if (i != 3) {
                        return false;
                    }
                    String strTrim = DockSearchMorph.this.input.getText().toString().trim();
                    if (!strTrim.isEmpty()) {
                        SettingsActivity.this.saveDockSearchHistory(strTrim);
                    }
                    return true;
                }
            });
            SettingsActivity.request120Fps(this);
            SettingsActivity.request120Fps(this.glass);
            SettingsActivity.request120Fps(this.histGlass);
            SettingsActivity.request120Fps(this.panel);
            SettingsActivity.request120Fps(this.histPanel);
            SettingsActivity.request120Fps(this.sv);
            SettingsActivity.request120Fps(this.resList);
            SettingsActivity.request120Fps(springScrollView);
            SettingsActivity.request120Fps(this.histBox);
            SettingsActivity.request120Fps(this.pullHint);
            refreshResults();
            updateGlass();
        }

        private void applyHardwareMetaBallChain(boolean z) {
            if (this.glass != null && this.histGlass != null && this.metaBallChainApplied != z) {
                this.metaBallChainApplied = z;
                try {
                    Class<?> cls = Class.forName("com.oplus.view.material.OplusMaterialUtil");
                    Class<?> cls2 = Class.forName("com.oplus.view.material.OplusMaterialMetaBallParams");
                    if (z) {
                        int iMax = Math.max(1, SettingsActivity.this.dp(10.0f));
                        Object objNewInstance = cls2.getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE, Float.TYPE, Float.TYPE).newInstance(1, 1, Integer.valueOf(iMax), Float.valueOf(1.5f), Float.valueOf(2.0f));
                        Object objNewInstance2 = cls2.getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE, Float.TYPE, Float.TYPE).newInstance(2, 1, Integer.valueOf(iMax), Float.valueOf(1.5f), Float.valueOf(2.0f));
                        cls.getMethod("setMetaBallParams", View.class, cls2).invoke(null, this.glass, objNewInstance);
                        cls.getMethod("setMetaBallParams", View.class, cls2).invoke(null, this.histGlass, objNewInstance2);
                        LinkedHashSet linkedHashSet = new LinkedHashSet();
                        linkedHashSet.add(this.glass);
                        linkedHashSet.add(this.histGlass);
                        cls.getMethod("setMetaBallChain", Set.class).invoke(null, linkedHashSet);
                    } else {
                        cls.getMethod("setMetaBallParams", View.class, cls2).invoke(null, this.glass, null);
                        cls.getMethod("setMetaBallParams", View.class, cls2).invoke(null, this.histGlass, null);
                        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
                        linkedHashSet2.add(this.glass);
                        cls.getMethod("setMetaBallChain", Set.class).invoke(null, linkedHashSet2);
                    }
                } catch (Throwable th) {
                    Log.w("ColorOsBlur", "MetaBall chain error: " + th.getMessage());
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public float clamp01(float f) {
            if (f < 0.0f) {
                return 0.0f;
            }
            if (f > 1.0f) {
                return 1.0f;
            }
            return f;
        }

        private void applyViewBlur(View view, float f) {
            if (view == null || Build.VERSION.SDK_INT < 31) {
                return;
            }
            try {
                if (f <= 0.5f) {
                    View.class.getMethod("setRenderEffect", Class.forName("android.graphics.RenderEffect")).invoke(view, null);
                } else {
                    Class<?> cls = Class.forName("android.graphics.RenderEffect");
                    View.class.getMethod("setRenderEffect", cls).invoke(view, cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class).invoke(null, Float.valueOf(f), Float.valueOf(f), Shader.TileMode.CLAMP));
                }
            } catch (Throwable th) {
            }
        }

        private void animateResultsExpand(boolean z) {
            if (this.resultsExpandedTarget != z) {
                this.resultsExpandedTarget = z;
                if (this.expandAnim != null) {
                    this.expandAnim.cancel();
                }
                float[] fArr = new float[2];
                fArr[0] = this.resultsExpand;
                fArr[1] = z ? 1.0f : 0.0f;
                this.expandAnim = ValueAnimator.ofFloat(fArr);
                this.expandAnim.setDuration(260L);
                this.expandAnim.setInterpolator(SettingsActivity.this.getEmphasizedInterpolator());
                this.expandAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.5
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        DockSearchMorph.this.resultsExpand = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        DockSearchMorph.this.applyState();
                    }
                });
                this.expandAnim.start();
            }
        }

        private void populateHistoryInto(LinearLayout linearLayout) {
            List listLoadDockSearchHistory = SettingsActivity.this.loadDockSearchHistory();
            LinearLayout linearLayout2 = new LinearLayout(SettingsActivity.this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(SettingsActivity.this.dp(8.0f), SettingsActivity.this.dp(4.0f), SettingsActivity.this.dp(8.0f), SettingsActivity.this.dp(8.0f));
            TextView textView = new TextView(SettingsActivity.this);
            textView.setText(AppStrings.t(SettingsActivity.this, "Search History"));
            textView.setTextSize(2, 13.5f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (!listLoadDockSearchHistory.isEmpty()) {
                ImageView imageView = new ImageView(SettingsActivity.this);
                int identifier = getResources().getIdentifier("ic_coloros_search_history_delete", "drawable", SettingsActivity.this.getPackageName());
                if (identifier != 0) {
                    imageView.setImageResource(identifier);
                }
                imageView.setColorFilter(SettingsActivity.COLOR_TEXT_SECONDARY, PorterDuff.Mode.SRC_IN);
                imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                imageView.setPadding(SettingsActivity.this.dp(6.0f), SettingsActivity.this.dp(6.0f), SettingsActivity.this.dp(6.0f), SettingsActivity.this.dp(6.0f));
                SettingsActivity.this.attachPressScaleAnimation(imageView);
                imageView.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        View viewFindViewWithTag;
                        long jMin;
                        SettingsActivity.this.triggerAppHaptic(view, 4);
                        view.setEnabled(false);
                        view.animate().alpha(0.0f).scaleX(0.72f).scaleY(0.72f).setDuration(180L).start();
                        if (DockSearchMorph.this.resList != null) {
                            viewFindViewWithTag = DockSearchMorph.this.resList.findViewWithTag("history_flow");
                        } else {
                            viewFindViewWithTag = null;
                        }
                        if (!(viewFindViewWithTag instanceof ViewGroup)) {
                            jMin = 180;
                        } else {
                            ViewGroup viewGroup = (ViewGroup) viewFindViewWithTag;
                            int childCount = viewGroup.getChildCount();
                            for (int i = 0; i < childCount; i++) {
                                viewGroup.getChildAt(i).animate().alpha(0.0f).scaleX(0.78f).scaleY(0.78f).translationY(-SettingsActivity.this.dp(6.0f)).setStartDelay(((long) i) * 18).setDuration(190L).setInterpolator(new AccelerateInterpolator(1.3f)).start();
                            }
                            jMin = 200 + (((long) Math.min(childCount, SettingsActivity.VIEW_APP_SETTINGS)) * 18);
                        }
                        if (DockSearchMorph.this.resList == null) {
                            SettingsActivity.this.clearDockSearchHistory();
                            DockSearchMorph.this.refreshResults();
                        } else {
                            DockSearchMorph.this.resList.postDelayed(new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.6.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    DockSearchMorph.this.justClearedHistory = true;
                                    SettingsActivity.this.clearDockSearchHistory();
                                    DockSearchMorph.this.refreshResults();
                                    DockSearchMorph.this.justClearedHistory = false;
                                }
                            }, jMin);
                        }
                    }
                });
                linearLayout2.addView(imageView, new LinearLayout.LayoutParams(SettingsActivity.this.dp(32.0f), SettingsActivity.this.dp(32.0f)));
            }
            linearLayout.addView(linearLayout2);
            if (listLoadDockSearchHistory.isEmpty()) {
                LinearLayout linearLayout3 = new LinearLayout(SettingsActivity.this);
                linearLayout3.setOrientation(1);
                linearLayout3.setGravity(17);
                linearLayout3.setPadding(SettingsActivity.this.dp(16.0f), SettingsActivity.this.dp(64.0f), SettingsActivity.this.dp(16.0f), SettingsActivity.this.dp(24.0f));
                View view = new View(SettingsActivity.this) { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.7
                    @Override // android.view.View
                    protected void onDraw(Canvas canvas) {
                        Paint paint = new Paint(1);
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeCap(Paint.Cap.ROUND);
                        paint.setStrokeWidth(SettingsActivity.this.dp(2.6f));
                        paint.setColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                        paint.setAlpha(150);
                        float fMin = Math.min(getWidth(), getHeight());
                        canvas.drawCircle(fMin * 0.43f, 0.43f * fMin, 0.28f * fMin, paint);
                        canvas.drawLine(fMin * 0.64f, fMin * 0.64f, fMin * 0.86f, fMin * 0.86f, paint);
                    }
                };
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(SettingsActivity.this.dp(44.0f), SettingsActivity.this.dp(44.0f));
                layoutParams.bottomMargin = SettingsActivity.this.dp(10.0f);
                linearLayout3.addView(view, layoutParams);
                TextView textView2 = new TextView(SettingsActivity.this);
                textView2.setText(AppStrings.t(SettingsActivity.this, "No search history yet"));
                textView2.setTextSize(2, 14.5f);
                textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
                textView2.setTextColor(SettingsActivity.COLOR_TEXT_PRIMARY);
                textView2.setGravity(17);
                linearLayout3.addView(textView2);
                TextView textView3 = new TextView(SettingsActivity.this);
                textView3.setText(AppStrings.t(SettingsActivity.this, "Search toggles, sliders & settings"));
                textView3.setTextSize(2, 12.0f);
                textView3.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                textView3.setGravity(17);
                textView3.setPadding(SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(4.0f), SettingsActivity.this.dp(12.0f), 0);
                linearLayout3.addView(textView3);
                linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
                if (this.justClearedHistory) {
                    linearLayout3.setAlpha(0.0f);
                    linearLayout3.setScaleX(0.94f);
                    linearLayout3.setScaleY(0.94f);
                    linearLayout3.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new DecelerateInterpolator(1.6f)).start();
                    return;
                }
                return;
            }
            final int iDp = SettingsActivity.this.dp(8.0f);
            final int iDp2 = SettingsActivity.this.dp(8.0f);
            ViewGroup viewGroup = new ViewGroup(SettingsActivity.this) { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.8
                @Override // android.view.View
                protected void onMeasure(int i, int i2) {
                    int size = (View.MeasureSpec.getSize(i) - getPaddingLeft()) - getPaddingRight();
                    int childCount = getChildCount();
                    int i3 = 0;
                    int i4 = 0;
                    int i5 = 0;
                    for (int i6 = 0; i6 < childCount; i6++) {
                        View childAt = getChildAt(i6);
                        measureChild(childAt, View.MeasureSpec.makeMeasureSpec(size, Integer.MIN_VALUE), View.MeasureSpec.makeMeasureSpec(0, 0));
                        int measuredWidth = childAt.getMeasuredWidth();
                        int measuredHeight = childAt.getMeasuredHeight();
                        if (i5 > 0 && i5 + measuredWidth > size) {
                            i4 += i3 + iDp2;
                            i3 = 0;
                            i5 = 0;
                        }
                        i5 += measuredWidth + iDp;
                        if (measuredHeight > i3) {
                            i3 = measuredHeight;
                        }
                    }
                    setMeasuredDimension(View.MeasureSpec.getSize(i), i3 + i4 + getPaddingTop() + getPaddingBottom());
                }

                @Override // android.view.ViewGroup, android.view.View
                protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
                    int paddingLeft = ((i3 - i) - getPaddingLeft()) - getPaddingRight();
                    int paddingLeft2 = getPaddingLeft();
                    int paddingTop = getPaddingTop();
                    int i5 = 0;
                    int childCount = getChildCount();
                    for (int i6 = 0; i6 < childCount; i6++) {
                        View childAt = getChildAt(i6);
                        int measuredWidth = childAt.getMeasuredWidth();
                        int measuredHeight = childAt.getMeasuredHeight();
                        if (paddingLeft2 > getPaddingLeft() && (paddingLeft2 - getPaddingLeft()) + measuredWidth > paddingLeft) {
                            paddingLeft2 = getPaddingLeft();
                            paddingTop += i5 + iDp2;
                            i5 = 0;
                        }
                        childAt.layout(paddingLeft2, paddingTop, paddingLeft2 + measuredWidth, paddingTop + measuredHeight);
                        paddingLeft2 += iDp + measuredWidth;
                        if (measuredHeight > i5) {
                            i5 = measuredHeight;
                        }
                    }
                }
            };
            viewGroup.setClipChildren(false);
            viewGroup.setClipToPadding(false);
            viewGroup.setTag("history_flow");
            viewGroup.setPadding(SettingsActivity.this.dp(6.0f), SettingsActivity.this.dp(2.0f), SettingsActivity.this.dp(6.0f), SettingsActivity.this.dp(6.0f));
            for (int i = 0; i < listLoadDockSearchHistory.size(); i++) {
                final String str = (String) listLoadDockSearchHistory.get(i);
                TextView textView4 = new TextView(SettingsActivity.this);
                textView4.setText(str);
                textView4.setTextSize(2, 13.5f);
                textView4.setTypeface(Typeface.create("sans-serif", 0));
                textView4.setTextColor(SettingsActivity.COLOR_TEXT_PRIMARY);
                textView4.setSingleLine(true);
                textView4.setIncludeFontPadding(false);
                textView4.setGravity(17);
                textView4.setEllipsize(TextUtils.TruncateAt.END);
                textView4.setPadding(SettingsActivity.this.dp(15.0f), SettingsActivity.this.dp(6.5f), SettingsActivity.this.dp(15.0f), SettingsActivity.this.dp(9.0f));
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(SettingsActivity.this.dp(20.0f));
                gradientDrawable.setColor(SettingsActivity.sIsLightTheme ? -167772161 : 587202559);
                gradientDrawable.setStroke(Math.max(1, SettingsActivity.this.dp(0.6f)), SettingsActivity.sIsLightTheme ? 268435456 : 452984831);
                textView4.setBackground(gradientDrawable);
                SettingsActivity.this.attachPressScaleAnimation(textView4);
                textView4.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.9
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        SettingsActivity.this.triggerAppHaptic(view2, 4);
                        DockSearchMorph.this.input.setText(str);
                        DockSearchMorph.this.input.setSelection(str.length());
                    }
                });
                viewGroup.addView(textView4, new ViewGroup.LayoutParams(-2, -2));
            }
            linearLayout.addView(viewGroup, new LinearLayout.LayoutParams(-1, -2));
        }

        private void initSessionActiveToggles() {
            if (this.sessionActiveKeys == null) {
                this.sessionActiveKeys = new ArrayList();
                this.sessionActiveLabels = new ArrayList();
                this.sessionActiveEntries = new ArrayList();
                this.sessionHasSliders = new ArrayList();
                this.sessionActiveActions = new ArrayList();
                SharedPreferences modulePrefs = SettingsActivity.this.getModulePrefs();
                String strT = AppStrings.t(SettingsActivity.this, "Camera");
                String strT2 = AppStrings.t(SettingsActivity.this, "Brightness (Sensor Adapter)");
                String strT3 = AppStrings.t(SettingsActivity.this, "Action button");
                String strT4 = AppStrings.t(SettingsActivity.this, "Audio");
                String strT5 = AppStrings.t(SettingsActivity.this, "Other vibration stuff");
                Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.10
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.showCameraPage();
                    }
                };
                Runnable runnable2 = new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.11
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.showBrightnessPage();
                    }
                };
                Runnable runnable3 = new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.12
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.showActionButtonPage();
                    }
                };
                Runnable runnable4 = new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.13
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.showAudioPage();
                    }
                };
                Runnable runnable5 = new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.14
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.showVibrationPage();
                    }
                };
                String[] strArr = {SettingsActivity.KEY_ENABLE_WATERMARK, SettingsActivity.KEY_ENABLE_CUSTOM_WATERMARK_MODEL, SettingsActivity.KEY_UNLOCK_FULL_SHOTSTEADY, SettingsActivity.KEY_DISABLE_AUTO_FRAMERATE, SettingsActivity.KEY_ADD_10X_ZOOM_BUTTON, SettingsActivity.KEY_SMOOTH_PREVIEW_ZOOM, SettingsActivity.KEY_ENABLE_CUSTOM_PHOTO_ZOOM, SettingsActivity.KEY_ENABLE_CUSTOM_VIDEO_ZOOM, SettingsActivity.KEY_ENABLE_AUTO_BRIGHTNESS_FIX, SettingsActivity.KEY_ENABLE_ACTION_BUTTON, SettingsActivity.KEY_ENABLE_BREENO_AI, SettingsActivity.KEY_IMPROVE_ACTION_VIBRATION, SettingsActivity.KEY_ENABLE_OREALITY_FIX, "vib_qs_sliders", "vib_charger_pulse", "vib_fingerprint", "vib_camera"};
                String[] strArr2 = {AppStrings.t(SettingsActivity.this, "Turn on Watermark"), AppStrings.t(SettingsActivity.this, "Custom Watermark Device Model"), AppStrings.t(SettingsActivity.this, "Unlock Full ShootSteady"), AppStrings.t(SettingsActivity.this, "Turn Off Auto Framerate"), AppStrings.t(SettingsActivity.this, "Enhanced zoom buttons"), AppStrings.t(SettingsActivity.this, "Smooth Zooming"), AppStrings.t(SettingsActivity.this, "Adjust Maximum Photo Zoom"), AppStrings.t(SettingsActivity.this, "Adjust Maximum Video Zoom"), AppStrings.t(SettingsActivity.this, "Auto Brightness Fix"), AppStrings.t(SettingsActivity.this, "Enable power button as action button"), AppStrings.t(SettingsActivity.this, "Breeno AI"), AppStrings.t(SettingsActivity.this, "Improve start vibration"), AppStrings.t(SettingsActivity.this, "Fix OReality Sound Effects"), AppStrings.t(SettingsActivity.this, "QS brightness & torch sliders"), AppStrings.t(SettingsActivity.this, "Charger plug-in pulse"), AppStrings.t(SettingsActivity.this, "Fingerprint unlock & error"), AppStrings.t(SettingsActivity.this, "Camera haptics")};
                String[] strArr3 = {strT, strT, strT, strT, strT, strT, strT, strT, strT2, strT3, strT3, strT3, strT4, strT5, strT5, strT5, strT5};
                boolean[] zArr = {false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false};
                Runnable[] runnableArr = {runnable, runnable, runnable, runnable, runnable, runnable, runnable, runnable, runnable2, runnable3, runnable3, runnable3, runnable4, runnable5, runnable5, runnable5, runnable5};
                boolean[] zArr2 = {true, true, true, true, true, true, true, true, true, false, false, true, true, false, false, false, true};
                for (int i = 0; i < strArr.length; i++) {
                    if ((!zArr2[i] || SettingsActivity.this.mIsKlimtDevice) && modulePrefs.getBoolean(strArr[i], false)) {
                        this.sessionActiveKeys.add(strArr[i]);
                        this.sessionActiveLabels.add(strArr2[i]);
                        this.sessionActiveEntries.add(strArr3[i]);
                        this.sessionHasSliders.add(Boolean.valueOf(zArr[i]));
                        this.sessionActiveActions.add(runnableArr[i]);
                    }
                }
            }
        }

        private void refreshQuickJumpPanel() {
            this.histBox.removeAllViews();
            initSessionActiveToggles();
            TextView textView = new TextView(SettingsActivity.this);
            textView.setText(AppStrings.t(SettingsActivity.this, "Active Toggles"));
            textView.setTextSize(2, 13.5f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
            textView.setPadding(SettingsActivity.this.dp(8.0f), SettingsActivity.this.dp(2.0f), SettingsActivity.this.dp(8.0f), SettingsActivity.this.dp(6.0f));
            this.histBox.addView(textView);
            int size = this.sessionActiveKeys.size();
            if (size != 0) {
                final SharedPreferences modulePrefs = SettingsActivity.this.getModulePrefs();
                for (int i = 0; i < size; i++) {
                    final String str = this.sessionActiveKeys.get(i);
                    final boolean[] zArr = {modulePrefs.getBoolean(str, false)};
                    this.sessionHasSliders.get(i).booleanValue();
                    this.sessionActiveActions.get(i);
                    final LinearLayout linearLayout = new LinearLayout(SettingsActivity.this);
                    linearLayout.setOrientation(0);
                    linearLayout.setGravity(16);
                    linearLayout.setPadding(SettingsActivity.this.dp(8.0f), SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(8.0f), SettingsActivity.this.dp(10.0f));
                    LinearLayout linearLayout2 = new LinearLayout(SettingsActivity.this);
                    linearLayout2.setOrientation(1);
                    TextView textView2 = new TextView(SettingsActivity.this);
                    textView2.setText(this.sessionActiveLabels.get(i));
                    textView2.setTextSize(2, 14.5f);
                    textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
                    textView2.setTextColor(SettingsActivity.COLOR_TEXT_PRIMARY);
                    textView2.setMaxLines(1);
                    textView2.setEllipsize(TextUtils.TruncateAt.END);
                    linearLayout2.addView(textView2);
                    TextView textView3 = new TextView(SettingsActivity.this);
                    textView3.setText(this.sessionActiveEntries.get(i));
                    textView3.setTextSize(2, 11.5f);
                    textView3.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                    textView3.setMaxLines(1);
                    textView3.setEllipsize(TextUtils.TruncateAt.END);
                    textView3.setPadding(0, SettingsActivity.this.dp(1.5f), 0, 0);
                    linearLayout2.addView(textView3);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                    layoutParams.rightMargin = SettingsActivity.this.dp(12.0f);
                    linearLayout.addView(linearLayout2, layoutParams);
                    final MiuixSwitch miuixSwitch = SettingsActivity.this.new MiuixSwitch(SettingsActivity.this, zArr[0]);
                    linearLayout.addView(miuixSwitch);
                    linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.15
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout);
                            zArr[0] = !zArr[0];
                            miuixSwitch.setChecked(zArr[0], true);
                            modulePrefs.edit().putBoolean(str, zArr[0]).commit();
                            SettingsActivity.this.fixPermissions();
                        }
                    });
                    this.histBox.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
                    if (i + 1 < size) {
                        this.histBox.addView(SettingsActivity.this.createDivider());
                    }
                }
                return;
            }
            TextView textView4 = new TextView(SettingsActivity.this);
            textView4.setText(AppStrings.t(SettingsActivity.this, "No active toggles"));
            textView4.setTextSize(2, 14.0f);
            textView4.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
            textView4.setGravity(17);
            textView4.setPadding(SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(36.0f), SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(36.0f));
            this.histBox.addView(textView4, new LinearLayout.LayoutParams(-1, -2));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void refreshResults() {
            this.resList.removeAllViews();
            final String strTrim = this.input.getText().toString().trim();
            String lowerCase = strTrim.toLowerCase(Locale.ROOT);
            if (lowerCase.isEmpty()) {
                populateHistoryInto(this.resList);
                refreshQuickJumpPanel();
                animateResultsExpand(false);
                return;
            }
            if (this.resList != null) {
                this.resList.setAlpha(0.65f);
                this.resList.setTranslationY(SettingsActivity.this.dp(6.0f));
                this.resList.animate().alpha(1.0f).translationY(0.0f).setDuration(140L).setInterpolator(new DecelerateInterpolator(1.5f)).start();
            }
            animateResultsExpand(true);
            ArrayList arrayList = new ArrayList();
            for (int i = 0; i < this.allItems.size(); i++) {
                DockSearchItem dockSearchItem = this.allItems.get(i);
                if ((dockSearchItem.title + " " + dockSearchItem.subtitle + " " + dockSearchItem.keywords).toLowerCase(Locale.ROOT).contains(lowerCase)) {
                    arrayList.add(dockSearchItem);
                }
            }
            if (arrayList.isEmpty()) {
                TextView textView = new TextView(SettingsActivity.this);
                textView.setText(AppStrings.t(SettingsActivity.this, "No matching settings"));
                textView.setTextSize(2, 14.0f);
                textView.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                textView.setGravity(17);
                textView.setPadding(SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(18.0f), SettingsActivity.this.dp(12.0f), SettingsActivity.this.dp(18.0f));
                this.resList.addView(textView);
                return;
            }
            int iMin = Math.min(arrayList.size(), 10);
            for (int i2 = 0; i2 < iMin; i2++) {
                final DockSearchItem dockSearchItem2 = (DockSearchItem) arrayList.get(i2);
                LinearLayout linearLayout = new LinearLayout(SettingsActivity.this);
                linearLayout.setOrientation(1);
                linearLayout.setPadding(SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(10.0f), SettingsActivity.this.dp(10.0f));
                linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.16
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (!strTrim.isEmpty()) {
                            SettingsActivity.this.saveDockSearchHistory(strTrim);
                        }
                        SettingsActivity.this.mPendingSearchHighlightTitle = dockSearchItem2.title;
                        DockSearchMorph.this.collapse();
                        dockSearchItem2.action.run();
                    }
                });
                TextView textView2 = new TextView(SettingsActivity.this);
                textView2.setText(dockSearchItem2.title);
                textView2.setTextSize(2, 15.0f);
                textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
                textView2.setTextColor(SettingsActivity.COLOR_TEXT_PRIMARY);
                linearLayout.addView(textView2);
                TextView textView3 = new TextView(SettingsActivity.this);
                textView3.setText(dockSearchItem2.subtitle);
                textView3.setTextSize(2, 12.0f);
                textView3.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                textView3.setMaxLines(1);
                textView3.setEllipsize(TextUtils.TruncateAt.END);
                linearLayout.addView(textView3);
                this.resList.addView(linearLayout);
                if (i2 + 1 < iMin) {
                    this.resList.addView(SettingsActivity.this.createDivider());
                }
            }
        }

        private float currentTopB() {
            return this.tgtB;
        }

        private void updateGlass() {
            View view;
            ColorOsFloatingBar colorOsFloatingBar = SettingsActivity.this.mFloatingBottomBar;
            if (colorOsFloatingBar != null && this.glass != null) {
                float f = this.progress;
                float fClamp01 = clamp01(f);
                float width = colorOsFloatingBar.getWidth() * colorOsFloatingBar.getScaleX();
                float height = colorOsFloatingBar.getHeight() * colorOsFloatingBar.getScaleY();
                float left = colorOsFloatingBar.getLeft() + colorOsFloatingBar.getTranslationX() + (colorOsFloatingBar.getWidth() / 2.0f);
                float top = colorOsFloatingBar.getTop() + colorOsFloatingBar.getTranslationY() + (colorOsFloatingBar.getHeight() / 2.0f);
                float f2 = left - (width / 2.0f);
                float f3 = (width / 2.0f) + left;
                float f4 = top - (height / 2.0f);
                float f5 = top + (height / 2.0f);
                this.histB = f5;
                this.histT = this.histB - this.histH;
                float fCurrentTopB = currentTopB();
                float fClamp02 = clamp01((fClamp01 - 0.45f) / (1.0f - 0.45f));
                float fMin = Math.min(this.pull * 0.1f, (f3 - f2) * 0.18f);
                float f6 = f2 + fMin;
                float f7 = f3 - fMin;
                float f8 = f4 - (this.pull * 0.9f);
                float fPow = (((this.tgtT - f8) * (f - fClamp01)) + (((this.tgtT - f8) * ((float) Math.pow(fClamp01, 0.7d))) + f8)) - this.upStretch;
                float fPow2 = ((((fCurrentTopB - f5) * ((float) Math.pow(fClamp02, 0.55d))) + f5) + ((f - fClamp01) * (fCurrentTopB - f5))) - (this.upStretch * 0.6f);
                float f9 = this.histT - (this.upStretch * 0.85f);
                float f10 = f5 - (this.upStretch * 0.35f);
                boolean z = fPow2 >= ((float) SettingsActivity.this.dp(68.0f)) + f9 || !(this.committed || this.closing);
                float fClamp03 = clamp01(1.0f - (((f9 + SettingsActivity.this.dp(68.0f)) - fPow2) / SettingsActivity.this.dp(96.0f)));
                float f11 = fClamp03 * fClamp03 * (3.0f - (fClamp03 * 2.0f));
                if (!z) {
                    f10 = fPow2;
                }
                float fSin = ((float) Math.sin(3.141592653589793d * ((double) fClamp01))) * SettingsActivity.this.dp(26.0f);
                float f12 = this.upStretch * 0.24f;
                float f13 = f6 + ((this.tgtL - f6) * fClamp01) + fSin + f12;
                float f14 = ((f7 + ((this.tgtR - f7) * fClamp01)) - fSin) - f12;
                FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.glass.getLayoutParams();
                int iMax = Math.max(1, (int) (f14 - f13));
                int iMax2 = Math.max(1, (int) (f10 - fPow));
                if (layoutParams.width != iMax || layoutParams.height != iMax2 || layoutParams.leftMargin != ((int) f13) || layoutParams.topMargin != ((int) fPow)) {
                    layoutParams.width = iMax;
                    layoutParams.height = iMax2;
                    layoutParams.leftMargin = (int) f13;
                    layoutParams.topMargin = (int) fPow;
                    this.glass.setLayoutParams(layoutParams);
                }
                float fMax = Math.max(1.0f, this.tgtR - this.tgtL);
                float fMax2 = Math.max(1.0f, fCurrentTopB - this.tgtT);
                this.currentCornerDp = ((30.0f + (((float) Math.sin(3.141592653589793d * ((double) fClamp01))) * 26.0f)) * (1.0f - (0.6f * f11))) + (28.0f * 0.6f * f11);
                this.glass.setCornerRadiusDp(this.currentCornerDp);
                if (this.lightTintView != null && this.lightTintBg != null) {
                    this.lightTintBg.setCornerRadius(Math.min(SettingsActivity.this.dp(this.currentCornerDp), Math.min(iMax, iMax2) / 2.0f));
                    FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.lightTintView.getLayoutParams();
                    if (layoutParams2.width != iMax || layoutParams2.height != iMax2 || layoutParams2.leftMargin != ((int) f13) || layoutParams2.topMargin != ((int) fPow)) {
                        layoutParams2.width = iMax;
                        layoutParams2.height = iMax2;
                        layoutParams2.leftMargin = (int) f13;
                        layoutParams2.topMargin = (int) fPow;
                        this.lightTintView.setLayoutParams(layoutParams2);
                    }
                    this.lightTintView.setAlpha(1.0f);
                }
                FrameLayout.LayoutParams layoutParams3 = (FrameLayout.LayoutParams) this.panel.getLayoutParams();
                int iMax3 = Math.max(1, (int) fMax2);
                if (layoutParams3.height != iMax3) {
                    layoutParams3.height = iMax3;
                    this.panel.setLayoutParams(layoutParams3);
                }
                float f15 = iMax / fMax;
                float f16 = iMax2 / fMax2;
                this.panel.setScaleX(f15);
                this.panel.setScaleY(f16);
                this.panel.setTranslationX(f13 - this.tgtL);
                this.panel.setTranslationY(fPow - this.tgtT);
                float fAbs = Math.abs(f15 - 1.0f) + ((this.upStretch / Math.max(1.0f, SettingsActivity.this.dp(24.0f))) * 0.35f) + (Math.abs(f16 - 1.0f) * 0.4f);
                applyViewBlur(this.panel, fAbs > 0.06f ? Math.min(6.0f, fAbs * 8.0f) : 0.0f);
                if (SettingsActivity.this.mMainTabViews != null && SettingsActivity.this.mMainTabIndex >= 0 && SettingsActivity.this.mMainTabIndex < SettingsActivity.this.mMainTabViews.length && (view = SettingsActivity.this.mMainTabViews[SettingsActivity.this.mMainTabIndex]) != null) {
                    float fClamp04 = clamp01(this.progress);
                    float f17 = 1.0f - (0.04f * fClamp04);
                    if (view.getWidth() > 0 && view.getHeight() > 0) {
                        view.setPivotX(view.getWidth() * 0.5f);
                        view.setPivotY(view.getHeight() * 0.5f);
                    }
                    view.setScaleX(f17);
                    view.setScaleY(f17);
                    applyViewBlur(view, fClamp04 > 0.02f ? fClamp04 * 6.0f : 0.0f);
                }
                if (!this.committed && !this.closing && SettingsActivity.this.mFloatingBottomBar != null && SettingsActivity.this.mFloatingBottomBar.getWidth() > 0 && SettingsActivity.this.mFloatingBottomBar.getHeight() > 0) {
                    if (this.pull > SettingsActivity.this.dp(2.0f)) {
                        float barScaleX = Math.max(0.5f, SettingsActivity.this.mFloatingBottomBar.getScaleX());
                        float barScaleY = Math.max(0.5f, SettingsActivity.this.mFloatingBottomBar.getScaleY());
                        float targetSx = Math.max(0.72f, Math.min(1.0f, ((f14 - f13) / SettingsActivity.this.mFloatingBottomBar.getWidth()) / barScaleX));
                        float targetSy = (1.0f + (((iMax2 / SettingsActivity.this.mFloatingBottomBar.getHeight()) - 1.0f) * 0.16f)) / barScaleY;
                        targetSy = Math.max(0.92f, Math.min(1.12f, targetSy));
                        SettingsActivity.this.mFloatingBottomBar.setTabsStretch(targetSx, targetSy, (((f10 + fPow) * 0.5f) - top) * 0.25f);
                    } else {
                        SettingsActivity.this.mFloatingBottomBar.setTabsStretch(1.0f, 1.0f, 0.0f);
                    }
                }
                if (this.histGlass != null && this.histPanel != null) {
                    float f18 = this.histT - (this.upStretch * 0.85f);
                    float f19 = f5 - (this.upStretch * 0.35f);
                    int iMax4 = Math.max(1, (int) (f14 - f13));
                    int iMax5 = Math.max(1, (int) (f19 - f18));
                    boolean z2 = (this.committed || this.closing) && !z;
                    applyHardwareMetaBallChain(z2);
                    float f20 = z2 ? 1.0f : 0.0f;
                    this.histGlass.setVisibility(f20 <= 0.01f ? 4 : 0);
                    this.histGlass.setAlpha(f20);
                    this.histGlass.setCornerRadiusDp(this.currentCornerDp);
                    FrameLayout.LayoutParams layoutParams4 = (FrameLayout.LayoutParams) this.histGlass.getLayoutParams();
                    if (layoutParams4.width != iMax4 || layoutParams4.height != iMax5 || layoutParams4.leftMargin != ((int) f13) || layoutParams4.topMargin != ((int) f18)) {
                        layoutParams4.width = iMax4;
                        layoutParams4.height = iMax5;
                        layoutParams4.leftMargin = (int) f13;
                        layoutParams4.topMargin = (int) f18;
                        this.histGlass.setLayoutParams(layoutParams4);
                    }
                    if (this.histLightTintView != null && this.histLightTintBg != null) {
                        this.histLightTintView.setVisibility(f20 <= 0.01f ? 4 : 0);
                        this.histLightTintView.setAlpha(f20);
                        this.histLightTintBg.setCornerRadius(Math.min(SettingsActivity.this.dp(28.0f), Math.min(iMax4, iMax5) / 2.0f));
                        FrameLayout.LayoutParams layoutParams5 = (FrameLayout.LayoutParams) this.histLightTintView.getLayoutParams();
                        if (layoutParams5.width != iMax4 || layoutParams5.height != iMax5 || layoutParams5.leftMargin != ((int) f13) || layoutParams5.topMargin != ((int) f18)) {
                            layoutParams5.width = iMax4;
                            layoutParams5.height = iMax5;
                            layoutParams5.leftMargin = (int) f13;
                            layoutParams5.topMargin = (int) f18;
                            this.histLightTintView.setLayoutParams(layoutParams5);
                        }
                    }
                    float fClamp05 = (1.0f - f11) * clamp01((fClamp02 - 0.35f) / 0.45f);
                    this.histPanel.setVisibility(fClamp05 <= 0.01f ? 4 : 0);
                    this.histPanel.setAlpha(fClamp05);
                    if (this.pullHint != null) {
                        this.pullHint.setVisibility(fClamp05 <= 0.01f ? 4 : 0);
                        this.pullHint.setAlpha(fClamp05);
                        FrameLayout.LayoutParams layoutParams6 = (FrameLayout.LayoutParams) this.pullHint.getLayoutParams();
                        int iDp = (int) (f18 - SettingsActivity.this.dp(24.0f));
                        if (layoutParams6.topMargin != iDp) {
                            layoutParams6.topMargin = iDp;
                            this.pullHint.setLayoutParams(layoutParams6);
                        }
                    }
                    FrameLayout.LayoutParams layoutParams7 = (FrameLayout.LayoutParams) this.histPanel.getLayoutParams();
                    if (layoutParams7.topMargin != ((int) this.histT)) {
                        layoutParams7.topMargin = (int) this.histT;
                        this.histPanel.setLayoutParams(layoutParams7);
                    }
                    float f21 = iMax4 / fMax;
                    float fMax3 = iMax5 / Math.max(1.0f, this.histH);
                    this.histPanel.setScaleX(f21);
                    this.histPanel.setScaleY(fMax3);
                    this.histPanel.setTranslationX(f13 - this.tgtL);
                    this.histPanel.setTranslationY(f18 - this.histT);
                    float fAbs2 = Math.abs(f21 - 1.0f) + ((this.upStretch / Math.max(1.0f, SettingsActivity.this.dp(24.0f))) * 0.35f) + (Math.abs(fMax3 - 1.0f) * 0.4f);
                    applyViewBlur(this.histPanel, fAbs2 > 0.06f ? Math.min(6.0f, fAbs2 * 8.0f) : 0.0f);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyState() {
            updateGlass();
            float alpha = this.panel.getAlpha();
            float fClamp01 = clamp01((this.progress - 0.55f) / 0.45f);
            if (fClamp01 != alpha) {
                this.panel.setAlpha(fClamp01);
            }
            this.panel.setVisibility(fClamp01 <= 0.001f ? 4 : 0);
            ColorOsFloatingBar colorOsFloatingBar = SettingsActivity.this.mFloatingBottomBar;
            if (colorOsFloatingBar != null && colorOsFloatingBar.getVisibility() == 0) {
                colorOsFloatingBar.setAlpha(Math.min(1.0f, 1.0f - clamp01((this.progress - 0.25f) / 0.35f)));
            }
            invalidate();
        }

        void setPull(float f) {
            if (!this.committed) {
                if (this.cancelAnim != null) {
                    this.cancelAborted = true;
                    this.cancelAnim.cancel();
                    this.cancelAnim = null;
                }
                this.pull = Math.max(0.0f, f - SettingsActivity.this.dp(12.0f));
                if (SettingsActivity.this.mFloatingBottomBar != null) {
                    SettingsActivity.this.mFloatingBottomBar.setGlassHidden(true);
                }
                this.phase = this.pull / SettingsActivity.this.dp(24.0f);
                applyState();
            }
        }

        void cancelPull() {
            if (!this.committed) {
                if (this.cancelAnim != null) {
                    this.cancelAborted = true;
                    this.cancelAnim.cancel();
                    this.cancelAnim = null;
                }
                if (this.pull <= 0.5f) {
                    this.pull = 0.0f;
                    removeSelf();
                    if (SettingsActivity.this.mFloatingBottomBar != null) {
                        SettingsActivity.this.mFloatingBottomBar.setAlpha(1.0f);
                        SettingsActivity.this.mFloatingBottomBar.setTabsStretch(1.0f, 1.0f, 0.0f);
                    }
                    return;
                }
                this.cancelAborted = false;
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.pull, 0.0f);
                this.cancelAnim = valueAnimatorOfFloat;
                valueAnimatorOfFloat.setDuration(320L);
                valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator(1.8f));
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.17
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        DockSearchMorph.this.pull = Math.max(0.0f, ((Float) valueAnimator.getAnimatedValue()).floatValue());
                        DockSearchMorph.this.wobble = Math.min(1.0f, DockSearchMorph.this.pull / SettingsActivity.this.dp(40.0f)) * 0.4f;
                        DockSearchMorph.this.applyState();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.18
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        if (!DockSearchMorph.this.committed && !DockSearchMorph.this.cancelAborted) {
                            DockSearchMorph.this.cancelAnim = null;
                            DockSearchMorph.this.removeSelf();
                            if (SettingsActivity.this.mFloatingBottomBar != null) {
                                SettingsActivity.this.mFloatingBottomBar.setAlpha(1.0f);
                                SettingsActivity.this.mFloatingBottomBar.setTabsStretch(1.0f, 1.0f, 0.0f);
                            }
                        }
                    }
                });
                valueAnimatorOfFloat.start();
            }
        }

        boolean isCommitted() {
            return this.committed;
        }

        void removeSelf() {
            if (SettingsActivity.this.mMainTabViews != null) {
                for (int i = 0; i < SettingsActivity.this.mMainTabViews.length; i++) {
                    View view = SettingsActivity.this.mMainTabViews[i];
                    if (view != null) {
                        view.setScaleX(1.0f);
                        view.setScaleY(1.0f);
                        applyViewBlur(view, 0.0f);
                    }
                }
            }
            if (SettingsActivity.this.mFloatingBottomBar != null) {
                SettingsActivity.this.mFloatingBottomBar.setGlassHidden(false);
                SettingsActivity.this.mFloatingBottomBar.setTabsStretch(1.0f, 1.0f, 0.0f);
            }
            if (SettingsActivity.this.mRootContainer != null) {
                SettingsActivity.this.mRootContainer.removeView(this);
            }
            if (SettingsActivity.this.mDockSearchMorph == this) {
                SettingsActivity.this.mDockSearchMorph = null;
            }
        }

        private void runOpenCascade() {
            View viewFindViewWithTag = this.resList != null ? this.resList.findViewWithTag("history_flow") : null;
            if (viewFindViewWithTag instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) viewFindViewWithTag;
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    View childAt = viewGroup.getChildAt(i);
                    childAt.setAlpha(0.0f);
                    childAt.setTranslationY(SettingsActivity.this.dp(12.0f));
                    childAt.setScaleX(0.93f);
                    childAt.setScaleY(0.93f);
                    childAt.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay(120 + (((long) i) * 24)).setDuration(260L).setInterpolator(new OvershootInterpolator(1.2f)).start();
                }
            }
            if (this.histBox != null) {
                int i2 = 0;
                for (int i3 = 0; i3 < this.histBox.getChildCount(); i3++) {
                    View childAt2 = this.histBox.getChildAt(i3);
                    if (childAt2 instanceof LinearLayout) {
                        childAt2.setAlpha(0.0f);
                        childAt2.setTranslationY(SettingsActivity.this.dp(14.0f));
                        childAt2.setScaleX(0.96f);
                        childAt2.setScaleY(0.96f);
                        childAt2.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay(150 + (((long) i2) * 28)).setDuration(280L).setInterpolator(new DecelerateInterpolator(1.8f)).start();
                        i2++;
                    }
                }
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        public boolean dispatchTouchEvent(MotionEvent motionEvent) {
            float x = motionEvent.getX();
            float y = motionEvent.getY();
            switch (motionEvent.getActionMasked()) {
                case 0:
                    if (this.glass != null && x >= this.glass.getLeft() && x <= this.glass.getRight() && y >= this.glass.getTop() && y <= this.glass.getBottom()) {
                        this.glass.onTouchDown(x - this.glass.getLeft(), y - this.glass.getTop());
                    }
                    if (this.histGlass != null && this.histGlass.getVisibility() == 0 && x >= this.histGlass.getLeft() && x <= this.histGlass.getRight() && y >= this.histGlass.getTop() && y <= this.histGlass.getBottom()) {
                        this.histGlass.onTouchDown(x - this.histGlass.getLeft(), y - this.histGlass.getTop());
                    }
                    break;
                case 1:
                case 3:
                    if (this.glass != null) {
                        this.glass.onTouchUp();
                    }
                    if (this.histGlass != null) {
                        this.histGlass.onTouchUp();
                    }
                    break;
                case 2:
                    if (this.glass != null) {
                        this.glass.onTouchMove(x - this.glass.getLeft(), y - this.glass.getTop());
                    }
                    if (this.histGlass != null && this.histGlass.getVisibility() == 0) {
                        this.histGlass.onTouchMove(x - this.histGlass.getLeft(), y - this.histGlass.getTop());
                    }
                    break;
            }
            return super.dispatchTouchEvent(motionEvent);
        }

        void commit(float f) {
            if (!this.committed) {
                this.committed = true;
                if (this.cancelAnim != null) {
                    this.cancelAborted = true;
                    this.cancelAnim.cancel();
                    this.cancelAnim = null;
                }
                SettingsActivity settingsActivity = SettingsActivity.this;
                if (Build.VERSION.SDK_INT >= 30) {
                }
                settingsActivity.triggerAppHaptic(this, SettingsActivity.VIEW_APP_SETTINGS);
                if (SettingsActivity.this.mMainAuroraBg != null) {
                    SettingsActivity.this.mMainAuroraBg.pulse(1.4f);
                }
                runOpenCascade();
                this.pull = Math.max(this.pull, Math.max(0.0f, f - SettingsActivity.this.dp(12.0f)));
                final float f2 = this.pull;
                if (SettingsActivity.this.mFloatingBottomBar != null) {
                    final ColorOsFloatingBar colorOsFloatingBar = SettingsActivity.this.mFloatingBottomBar;
                    colorOsFloatingBar.setGlassHidden(true);
                    colorOsFloatingBar.setPivotX(colorOsFloatingBar.getWidth() / 2.0f);
                    colorOsFloatingBar.setPivotY(colorOsFloatingBar.getHeight() / 2.0f);
                    ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                    valueAnimatorOfFloat.setDuration(500L);
                    valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
                    valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.19
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                            float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                            float fSin = (float) (Math.sin(((double) fFloatValue) * 3.141592653589793d * 2.5d) * Math.exp((-5.5d) * ((double) fFloatValue)));
                            colorOsFloatingBar.setScaleY(1.0f - (0.08f * fSin));
                            colorOsFloatingBar.setScaleX((fSin * 0.03f) + 1.0f);
                        }
                    });
                    valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.20
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            colorOsFloatingBar.setScaleX(1.0f);
                            colorOsFloatingBar.setScaleY(1.0f);
                        }
                    });
                    valueAnimatorOfFloat.start();
                }
                if (SettingsActivity.this.mActivePopupDismiss != null) {
                }
                SettingsActivity.this.mActivePopupDismiss = new Runnable() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.21
                    @Override // java.lang.Runnable
                    public void run() {
                        DockSearchMorph.this.collapse();
                    }
                };
                if (this.cancelAnim != null) {
                    this.cancelAborted = true;
                    this.cancelAnim.cancel();
                    this.cancelAnim = null;
                }
                ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(0.0f, 1.0f);
                this.commitAnim = valueAnimatorOfFloat2;
                valueAnimatorOfFloat2.setDuration(660L);
                valueAnimatorOfFloat2.setInterpolator(new LinearInterpolator());
                valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.22
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        DockSearchMorph.this.progress = 1.0f - ((float) (Math.exp((-7.6d) * ((double) fFloatValue)) * Math.cos((((double) fFloatValue) * 3.141592653589793d) * 1.9d)));
                        DockSearchMorph.this.pull = f2 * (1.0f - DockSearchMorph.this.clamp01(2.2f * fFloatValue));
                        DockSearchMorph.this.phase = fFloatValue * 9.0f;
                        DockSearchMorph.this.wobble = 0.0f;
                        DockSearchMorph.this.applyState();
                    }
                });
                valueAnimatorOfFloat2.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.23
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        if (!DockSearchMorph.this.closing) {
                            DockSearchMorph.this.progress = 1.0f;
                            DockSearchMorph.this.pull = 0.0f;
                            DockSearchMorph.this.applyState();
                            if (SettingsActivity.this.mFloatingBottomBar != null) {
                                SettingsActivity.this.mFloatingBottomBar.setVisibility(4);
                                SettingsActivity.this.mFloatingBottomBar.setTabsStretch(1.0f, 1.0f, 0.0f);
                                SettingsActivity.this.mFloatingBottomBar.setGlassHidden(false);
                            }
                        }
                    }
                });
                valueAnimatorOfFloat2.start();
            }
        }

        private void settleWobble() {
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, 0.0f);
            valueAnimatorOfFloat.setDuration(520L);
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.24
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    DockSearchMorph.this.phase += 0.25f;
                    DockSearchMorph.this.wobble = ((float) Math.cos((1.0f - fFloatValue) * 14.0f)) * 0.35f * fFloatValue;
                    DockSearchMorph.this.invalidate();
                }
            });
            valueAnimatorOfFloat.start();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void startBounce() {
            if (!this.bounced) {
                this.bounced = true;
                final ColorOsFloatingBar colorOsFloatingBar = SettingsActivity.this.mFloatingBottomBar;
                if (colorOsFloatingBar != null) {
                    colorOsFloatingBar.animate().cancel();
                    colorOsFloatingBar.setPivotX(colorOsFloatingBar.getWidth() / 2.0f);
                    colorOsFloatingBar.setPivotY(colorOsFloatingBar.getHeight() * 0.85f);
                    ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                    valueAnimatorOfFloat.setDuration(560L);
                    valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
                    valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.25
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                            float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                            float fSin = (float) (Math.sin(((double) fFloatValue) * 3.141592653589793d * 2.4d) * Math.exp((-5.2d) * ((double) fFloatValue)));
                            colorOsFloatingBar.setScaleY((0.07f * fSin) + 1.0f);
                            colorOsFloatingBar.setScaleX((fSin * 0.025f) + 1.0f);
                        }
                    });
                    valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.26
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            colorOsFloatingBar.setPivotX(colorOsFloatingBar.getWidth() / 2.0f);
                            colorOsFloatingBar.setPivotY(colorOsFloatingBar.getHeight() / 2.0f);
                            colorOsFloatingBar.setScaleX(1.0f);
                            colorOsFloatingBar.setScaleY(1.0f);
                            colorOsFloatingBar.setTranslationX(0.0f);
                            colorOsFloatingBar.setTranslationY(0.0f);
                        }
                    });
                    valueAnimatorOfFloat.start();
                }
            }
        }

        void collapse() {
            if (!this.closing) {
                this.closing = true;
                SettingsActivity.this.triggerAppHaptic(this, 4);
                if (this.commitAnim != null) {
                    this.commitAnim.cancel();
                }
                try {
                    InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                    if (inputMethodManager != null) {
                        inputMethodManager.hideSoftInputFromWindow(this.input.getWindowToken(), 0);
                    }
                } catch (Throwable th) {
                }
                this.input.clearFocus();
                SettingsActivity.this.mActivePopupDismiss = null;
                final ColorOsFloatingBar colorOsFloatingBar = SettingsActivity.this.mFloatingBottomBar;
                if (colorOsFloatingBar != null) {
                    colorOsFloatingBar.setGlassHidden(true);
                    colorOsFloatingBar.setTabsAlpha(0.0f);
                    colorOsFloatingBar.setVisibility(0);
                }
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.progress, 0.0f);
                valueAnimatorOfFloat.setDuration(340L);
                valueAnimatorOfFloat.setInterpolator(SettingsActivity.this.getEmphasizedInterpolator());
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.27
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        DockSearchMorph.this.progress = Math.max(0.0f, ((Float) valueAnimator.getAnimatedValue()).floatValue());
                        DockSearchMorph.this.phase = DockSearchMorph.this.progress * (-9.0f);
                        DockSearchMorph.this.wobble = 0.0f;
                        DockSearchMorph.this.pull = ((float) Math.sin(3.141592653589793d * ((double) DockSearchMorph.this.clamp01(DockSearchMorph.this.progress)))) * SettingsActivity.this.dp(56.0f);
                        DockSearchMorph.this.applyState();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.28
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        DockSearchMorph.this.progress = 0.0f;
                        DockSearchMorph.this.pull = 0.0f;
                        DockSearchMorph.this.removeSelf();
                        if (colorOsFloatingBar != null) {
                            colorOsFloatingBar.setGlassHidden(false);
                            colorOsFloatingBar.setVisibility(0);
                            colorOsFloatingBar.setAlpha(1.0f);
                            colorOsFloatingBar.fadeInTabsWithBlur();
                        }
                        DockSearchMorph.this.startBounce();
                    }
                });
                valueAnimatorOfFloat.start();
            }
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float fClamp01 = clamp01(this.progress);
            if (!SettingsActivity.sIsLightTheme) {
                canvas.drawColor(((int) (fClamp01 * 82.0f)) << 24);
            } else {
                canvas.drawColor(((int) (fClamp01 * 46.0f)) << 24);
            }
        }

        @Override // android.view.ViewGroup
        public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
            if (!this.committed || this.closing) {
                return false;
            }
            switch (motionEvent.getActionMasked()) {
                case 0:
                    this.downX = motionEvent.getX();
                    this.downY = motionEvent.getY();
                    this.dragging = false;
                    this.draggingUp = false;
                    this.outsideDown = (((this.downX > this.tgtL ? 1 : (this.downX == this.tgtL ? 0 : -1)) >= 0 && (this.downX > this.tgtR ? 1 : (this.downX == this.tgtR ? 0 : -1)) <= 0 && (this.downY > this.tgtT ? 1 : (this.downY == this.tgtT ? 0 : -1)) >= 0 && (this.downY > currentTopB() ? 1 : (this.downY == currentTopB() ? 0 : -1)) <= 0) || (this.histPanel != null && this.histPanel.getVisibility() == 0 && (this.histPanel.getAlpha() > 0.1f ? 1 : (this.histPanel.getAlpha() == 0.1f ? 0 : -1)) > 0 && (this.downX > this.tgtL ? 1 : (this.downX == this.tgtL ? 0 : -1)) >= 0 && (this.downX > this.tgtR ? 1 : (this.downX == this.tgtR ? 0 : -1)) <= 0 && (this.downY > this.histT ? 1 : (this.downY == this.histT ? 0 : -1)) >= 0 && (this.downY > this.histB ? 1 : (this.downY == this.histB ? 0 : -1)) <= 0)) ? false : true;
                    this.dragMode = !this.outsideDown && this.downY < this.tgtT + ((float) this.headerH);
                    return this.outsideDown;
                case 1:
                default:
                    return false;
                case 2:
                    if (!this.dragMode || this.dragging || this.draggingUp) {
                        return false;
                    }
                    float y = motionEvent.getY() - this.downY;
                    if (y > SettingsActivity.this.dp(10.0f)) {
                        this.dragging = true;
                        return true;
                    }
                    if (y >= (-SettingsActivity.this.dp(10.0f))) {
                        return false;
                    }
                    this.draggingUp = true;
                    return true;
            }
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (!this.committed || this.closing) {
                return false;
            }
            switch (motionEvent.getActionMasked()) {
                case 0:
                    return true;
                case 1:
                    if (this.dragging) {
                        this.dragging = false;
                        if (this.progress < 0.85f) {
                            collapse();
                        } else {
                            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.progress, 1.0f);
                            valueAnimatorOfFloat.setDuration(320L);
                            valueAnimatorOfFloat.setInterpolator(SettingsActivity.this.getEmphasizedInterpolator());
                            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.29
                                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                    DockSearchMorph.this.progress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                    DockSearchMorph.this.applyState();
                                }
                            });
                            valueAnimatorOfFloat.start();
                        }
                    } else if (this.draggingUp) {
                        this.draggingUp = false;
                        ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(this.upStretch, 0.0f);
                        valueAnimatorOfFloat2.setDuration(420L);
                        valueAnimatorOfFloat2.setInterpolator(new OvershootInterpolator(1.8f));
                        valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.DockSearchMorph.30
                            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                DockSearchMorph.this.upStretch = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                DockSearchMorph.this.applyState();
                            }
                        });
                        valueAnimatorOfFloat2.start();
                    } else if (this.outsideDown) {
                        float fAbs = Math.abs(motionEvent.getX() - this.downX);
                        float fAbs2 = Math.abs(motionEvent.getY() - this.downY);
                        if (fAbs < SettingsActivity.this.dp(12.0f) && fAbs2 < SettingsActivity.this.dp(12.0f)) {
                            collapse();
                        }
                    }
                    return true;
                case 2:
                    float y = motionEvent.getY() - this.downY;
                    if (!this.dragging && !this.draggingUp && this.outsideDown) {
                        if (y > SettingsActivity.this.dp(10.0f)) {
                            this.dragging = true;
                            this.downY = motionEvent.getY();
                            y = 0.0f;
                        } else if (y < (-SettingsActivity.this.dp(10.0f))) {
                            this.draggingUp = true;
                            this.downY = motionEvent.getY();
                            y = 0.0f;
                        }
                    }
                    if (this.dragging) {
                        float fMax = Math.max(0.0f, y);
                        if (fMax >= SettingsActivity.this.dp(72.0f)) {
                            this.dragging = false;
                            collapse();
                            return true;
                        }
                        this.progress = clamp01(1.0f - ((fMax / SettingsActivity.this.dp(430.0f)) * 1.1f));
                        this.upStretch = 0.0f;
                        this.phase = fMax / SettingsActivity.this.dp(30.0f);
                        this.wobble = 0.0f;
                        applyState();
                    } else if (this.draggingUp) {
                        this.upStretch = (1.0f - ((float) Math.exp((-Math.max(0.0f, -y)) / SettingsActivity.this.dp(130.0f)))) * SettingsActivity.this.dp(32.0f);
                        applyState();
                    }
                    return true;
                case 3:
                    this.dragging = false;
                    if (this.draggingUp) {
                        this.draggingUp = false;
                        this.upStretch = 0.0f;
                        applyState();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playInvalidShakeAnimation(final View view) {
        if (view != null) {
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, -dp(9.0f), dp(9.0f), -dp(6.0f), dp(6.0f), -dp(3.0f), dp(3.0f), 0.0f);
            valueAnimatorOfFloat.setDuration(380L);
            valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator());
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.17
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    view.setTranslationX(((Float) valueAnimator.getAnimatedValue()).floatValue());
                }
            });
            valueAnimatorOfFloat.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void triggerAppHaptic(View view, int i) {
        if (sAppHaptics && view != null) {
            try {
                view.performHapticFeedback(i, 1);
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playSubtleToggleShakeAnimation(final View view) {
        int i;
        if (view != null) {
            if (Build.VERSION.SDK_INT >= 23) {
                i = VIEW_APP_SETTINGS;
            } else {
                i = 4;
            }
            triggerAppHaptic(view, i);
            view.animate().cancel();
            view.setAlpha(1.0f);
            view.setTranslationX(0.0f);
            view.setTranslationY(0.0f);
            view.setScaleX(0.985f);
            view.setScaleY(0.985f);
            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new OvershootInterpolator(1.25f)).start();
            if (Build.VERSION.SDK_INT >= 18 && view.getWidth() > 0 && view.getHeight() > 0) {
                final int width = view.getWidth();
                final int height = view.getHeight();
                final float fHypot = ((float) Math.hypot(width, height)) * 0.95f;
                final float f = width * 0.86f;
                final float f2 = height * 0.5f;
                final float fDp = dp(14.0f);
                final int i2 = sIsLightTheme ? 607335224 : 687865855;
                final int i3 = sIsLightTheme ? 3355448 : 16777215;
                final float[] fArr = {0.0f, 1.0f};
                final Drawable drawable = new Drawable() { // from class: dev.openklimt.SettingsActivity.18
                    private final Paint p = new Paint(1);
                    private final Path clipPath = new Path();
                    private final RectF boundsF = new RectF();

                    @Override // android.graphics.drawable.Drawable
                    public void draw(Canvas canvas) {
                        float fMax = Math.max(1.0f, fArr[0] * fHypot);
                        float f3 = fArr[1];
                        if (f3 > 0.01f) {
                            this.boundsF.set(0.0f, 0.0f, width, height);
                            this.clipPath.reset();
                            this.clipPath.addRoundRect(this.boundsF, fDp, fDp, Path.Direction.CW);
                            canvas.save();
                            canvas.clipPath(this.clipPath);
                            this.p.setShader(new RadialGradient(f, f2, fMax, new int[]{i3, i2, i3}, new float[]{0.0f, 0.65f, 1.0f}, Shader.TileMode.CLAMP));
                            this.p.setAlpha(Math.round(255.0f * f3));
                            canvas.drawRect(this.boundsF, this.p);
                            canvas.restore();
                        }
                    }

                    @Override // android.graphics.drawable.Drawable
                    public void setAlpha(int i4) {
                    }

                    @Override // android.graphics.drawable.Drawable
                    public void setColorFilter(ColorFilter colorFilter) {
                    }

                    @Override // android.graphics.drawable.Drawable
                    public int getOpacity() {
                        return -3;
                    }
                };
                drawable.setBounds(0, 0, width, height);
                final ViewOverlay overlay = view.getOverlay();
                overlay.add(drawable);
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                valueAnimatorOfFloat.setDuration(440L);
                valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator(1.7f));
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.19
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        fArr[0] = 0.08f + (0.92f * fFloatValue);
                        fArr[1] = (1.0f - (fFloatValue * 0.35f)) * (1.0f - fFloatValue);
                        view.invalidate();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.20
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        overlay.remove(drawable);
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animator) {
                        overlay.remove(drawable);
                    }
                });
                valueAnimatorOfFloat.start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playModuleButtonMorphAnimation(final ColorOsPillButton colorOsPillButton, final TextView textView, boolean z, Runnable runnable) {
        if (colorOsPillButton == null) {
            if (runnable != null) {
                runnable.run();
                return;
            }
            return;
        }
        colorOsPillButton.animate().cancel();
        Object tag = colorOsPillButton.getTag();
        if (tag instanceof ValueAnimator) {
            ((ValueAnimator) tag).cancel();
        }
        try {
            for (ViewParent parent = colorOsPillButton.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
                ((ViewGroup) parent).setClipChildren(false);
                ((ViewGroup) parent).setClipToPadding(false);
            }
        } catch (Throwable th) {
        }
        colorOsPillButton.bringToFront();
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton.setElevation(dp(12.0f));
            colorOsPillButton.setZ(100.0f);
        }
        final int i = z ? 840333311 : 788478768;
        final int i2 = z ? 788478768 : 840333311;
        final int i3 = z ? 943365119 : 956259927;
        final int i4 = z ? 956259927 : 943365119;
        final int i5 = z ? -11753729 : -44470;
        final int i6 = z ? -44470 : -11753729;
        final int color = z ? Color.parseColor("#1AFF3B30") : Color.parseColor("#1A34C759");
        final int color2 = z ? Color.parseColor("#1A34C759") : Color.parseColor("#1AFF3B30");
        final int color3 = z ? Color.parseColor("#4DFF3B30") : Color.parseColor("#4D34C759");
        final int color4 = z ? Color.parseColor("#4D34C759") : Color.parseColor("#4DFF3B30");
        final int color5 = z ? Color.parseColor("#FF3B30") : Color.parseColor("#34C759");
        final int color6 = z ? Color.parseColor("#34C759") : Color.parseColor("#FF3B30");
        colorOsPillButton.setCustomColors(i, i3, i5);
        final GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(12.0f));
        if (textView != null) {
            gradientDrawable.setColor(color);
            gradientDrawable.setStroke(dp(1.0f), color3);
            textView.setBackground(gradientDrawable);
            textView.setTextColor(color5);
        }
        final ArgbEvaluator argbEvaluator = new ArgbEvaluator();
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(480L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.21
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                colorOsPillButton.setCustomColors(((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i), Integer.valueOf(i2))).intValue(), ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i3), Integer.valueOf(i4))).intValue(), ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i5), Integer.valueOf(i6))).intValue());
                if (textView != null) {
                    int iIntValue = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(color), Integer.valueOf(color2))).intValue();
                    int iIntValue2 = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(color3), Integer.valueOf(color4))).intValue();
                    int iIntValue3 = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(color5), Integer.valueOf(color6))).intValue();
                    gradientDrawable.setColor(iIntValue);
                    gradientDrawable.setStroke(SettingsActivity.this.dp(1.0f), iIntValue2);
                    textView.setTextColor(iIntValue3);
                }
            }
        });
        colorOsPillButton.setTag(valueAnimatorOfFloat);
        valueAnimatorOfFloat.start();
        colorOsPillButton.setPivotX(0.0f);
        colorOsPillButton.animate().scaleX((dp(9.0f) / (colorOsPillButton.getWidth() > 0 ? colorOsPillButton.getWidth() : dp(320.0f))) + 1.0f).scaleY(1.0f).translationX(dp(2.0f)).setDuration(160L).setInterpolator(new DecelerateInterpolator()).withEndAction(new AnonymousClass22(runnable, colorOsPillButton, z, textView)).start();
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$22, reason: invalid class name */
    class AnonymousClass22 implements Runnable {
        final /* synthetic */ ColorOsPillButton val$button;
        final /* synthetic */ Runnable val$onMorphed;
        final /* synthetic */ TextView val$statusBadge;
        final /* synthetic */ boolean val$toDelete;

        AnonymousClass22(Runnable runnable, ColorOsPillButton colorOsPillButton, boolean z, TextView textView) {
            this.val$onMorphed = runnable;
            this.val$button = colorOsPillButton;
            this.val$toDelete = z;
            this.val$statusBadge = textView;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.val$onMorphed != null) {
                if (Build.VERSION.SDK_INT >= 19 && (this.val$button.getParent() instanceof ViewGroup)) {
                    ViewGroup viewGroup = (ViewGroup) this.val$button.getParent();
                    ChangeBounds changeBounds = new ChangeBounds();
                    changeBounds.setDuration(300L);
                    changeBounds.setInterpolator(SettingsActivity.this.getSpringInterpolator());
                    TransitionManager.beginDelayedTransition(viewGroup, changeBounds);
                    if (viewGroup.getParent() instanceof ViewGroup) {
                        TransitionManager.beginDelayedTransition((ViewGroup) viewGroup.getParent(), changeBounds);
                    }
                }
                this.val$onMorphed.run();
            }
            float width = this.val$button.getWidth();
            this.val$button.setPivotX(width > 0.0f ? width * 0.5f : 0.0f);
            this.val$button.animate().scaleX(1.0f).translationX(-SettingsActivity.this.dp(3.5f)).setDuration(150L).setInterpolator(new DecelerateInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.22.1
                @Override // java.lang.Runnable
                public void run() {
                    AnonymousClass22.this.val$button.animate().translationX(0.0f).setDuration(220L).setInterpolator(new OvershootInterpolator(1.8f)).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.22.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass22.this.val$button.setTranslationX(0.0f);
                            AnonymousClass22.this.val$button.setScaleX(1.0f);
                            AnonymousClass22.this.val$button.setScaleY(1.0f);
                            if (AnonymousClass22.this.val$toDelete) {
                                AnonymousClass22.this.val$button.setStyle(4);
                                if (AnonymousClass22.this.val$statusBadge != null) {
                                    AnonymousClass22.this.val$statusBadge.setBackground(SettingsActivity.this.createGreenBadgeBackground());
                                    AnonymousClass22.this.val$statusBadge.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                                    return;
                                }
                                return;
                            }
                            AnonymousClass22.this.val$button.setStyle(3);
                            if (AnonymousClass22.this.val$statusBadge != null) {
                                GradientDrawable gradientDrawable = new GradientDrawable();
                                gradientDrawable.setColor(Color.parseColor("#1AFF3B30"));
                                gradientDrawable.setCornerRadius(SettingsActivity.this.dp(12.0f));
                                gradientDrawable.setStroke(SettingsActivity.this.dp(1.0f), Color.parseColor("#4DFF3B30"));
                                AnonymousClass22.this.val$statusBadge.setBackground(gradientDrawable);
                                AnonymousClass22.this.val$statusBadge.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                            }
                        }
                    }).start();
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playTweaksSplitMorphAnimation(FrameLayout frameLayout, final ColorOsPillButton colorOsPillButton, final ColorOsPillButton colorOsPillButton2, final TextView textView, boolean z, final Runnable runnable) {
        if (frameLayout == null || colorOsPillButton == null || colorOsPillButton2 == null) {
            if (runnable != null) {
                runnable.run();
                return;
            }
            return;
        }
        colorOsPillButton.animate().cancel();
        colorOsPillButton2.animate().cancel();
        Object tag = colorOsPillButton.getTag();
        if (tag instanceof ValueAnimator) {
            ((ValueAnimator) tag).cancel();
        }
        int tmpWidth = frameLayout.getWidth();
        if (tmpWidth <= 0) {
            tmpWidth = frameLayout.getMeasuredWidth();
        }
        if (tmpWidth <= 0) {
            tmpWidth = getResources().getDisplayMetrics().widthPixels - dp(68.0f);
        }
        final int width = tmpWidth;
        int iDp = dp(10.0f);
        final int iRound = Math.round((width - iDp) * 0.58f);
        int i = (width - iDp) - iRound;
        int i2 = iRound + iDp;
        final int color = z ? Color.parseColor("#1AFF3B30") : Color.parseColor("#1A34C759");
        final int color2 = z ? Color.parseColor("#1A34C759") : Color.parseColor("#1AFF3B30");
        final int color3 = z ? Color.parseColor("#4DFF3B30") : Color.parseColor("#4D34C759");
        final int color4 = z ? Color.parseColor("#4D34C759") : Color.parseColor("#4DFF3B30");
        final int color5 = z ? Color.parseColor("#FF3B30") : Color.parseColor("#34C759");
        final int color6 = z ? Color.parseColor("#34C759") : Color.parseColor("#FF3B30");
        final GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(12.0f));
        if (textView != null) {
            gradientDrawable.setColor(color);
            gradientDrawable.setStroke(dp(1.0f), color3);
            textView.setBackground(gradientDrawable);
            textView.setTextColor(color5);
        }
        final ArgbEvaluator argbEvaluator = new ArgbEvaluator();
        if (z) {
            colorOsPillButton2.setEnabled(false);
            colorOsPillButton.setAlpha(1.0f);
            if (Build.VERSION.SDK_INT >= 21) {
                colorOsPillButton.setElevation(dp(6.0f));
                colorOsPillButton.setZ(12.0f);
                colorOsPillButton2.setElevation(dp(2.0f));
                colorOsPillButton2.setZ(2.0f);
            }
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) colorOsPillButton2.getLayoutParams();
            if (layoutParams != null) {
                layoutParams.width = i;
                layoutParams.leftMargin = i2;
                colorOsPillButton2.setLayoutParams(layoutParams);
            }
            colorOsPillButton2.setVisibility(0);
            final float f = -(i2 - (iRound * 0.45f));
            colorOsPillButton2.setTranslationX(f);
            colorOsPillButton2.setAlpha(0.0f);
            colorOsPillButton2.setScaleX(0.85f);
            colorOsPillButton2.setScaleY(0.92f);
            final FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) colorOsPillButton.getLayoutParams();
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.setDuration(400L);
            valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator(1.4f));
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.23
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    if (layoutParams2 != null) {
                        layoutParams2.width = Math.round(width - ((width - iRound) * fFloatValue));
                        colorOsPillButton.setLayoutParams(layoutParams2);
                    }
                    colorOsPillButton.setText(fFloatValue < 0.35f ? AppStrings.t(SettingsActivity.this, "Flash") : AppStrings.t(SettingsActivity.this, "Reboot"));
                    float fSin = fFloatValue < 0.8f ? fFloatValue / 0.8f : (((float) Math.sin(((double) ((fFloatValue - 0.8f) / 0.2f)) * 3.141592653589793d)) * 0.08f) + 1.0f;
                    colorOsPillButton2.setTranslationX((fSin > 1.0f ? (fSin - 1.0f) * SettingsActivity.this.dp(18.0f) : 0.0f) + (f * (1.0f - Math.min(1.0f, fSin))));
                    colorOsPillButton2.setAlpha(Math.min(1.0f, 2.2f * fFloatValue));
                    colorOsPillButton2.setScaleX(0.85f + (0.15f * Math.min(1.0f, fFloatValue * 1.3f)));
                    colorOsPillButton2.setScaleY(0.92f + (Math.min(1.0f, fFloatValue * 1.3f) * 0.08f));
                    if (textView != null) {
                        int iIntValue = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(color), Integer.valueOf(color2))).intValue();
                        int iIntValue2 = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(color3), Integer.valueOf(color4))).intValue();
                        int iIntValue3 = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(color5), Integer.valueOf(color6))).intValue();
                        gradientDrawable.setColor(iIntValue);
                        gradientDrawable.setStroke(SettingsActivity.this.dp(1.0f), iIntValue2);
                        textView.setTextColor(iIntValue3);
                    }
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.24
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (layoutParams2 != null) {
                        layoutParams2.width = iRound;
                        colorOsPillButton.setLayoutParams(layoutParams2);
                    }
                    if (Build.VERSION.SDK_INT >= 21) {
                        colorOsPillButton.setElevation(SettingsActivity.this.dp(6.0f));
                        colorOsPillButton.setZ(0.0f);
                        colorOsPillButton2.setElevation(SettingsActivity.this.dp(6.0f));
                        colorOsPillButton2.setZ(0.0f);
                    }
                    colorOsPillButton.setText(AppStrings.t(SettingsActivity.this, "Reboot"));
                    colorOsPillButton.setAlpha(1.0f);
                    colorOsPillButton.setEnabled(true);
                    colorOsPillButton2.setTranslationX(0.0f);
                    colorOsPillButton2.setScaleX(1.0f);
                    colorOsPillButton2.setScaleY(1.0f);
                    colorOsPillButton2.setAlpha(1.0f);
                    colorOsPillButton2.setEnabled(true);
                    if (textView != null) {
                        textView.setText(AppStrings.t(SettingsActivity.this, "Active"));
                        textView.setBackground(SettingsActivity.this.createGreenBadgeBackground());
                        textView.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                    }
                    if (runnable != null) {
                        runnable.run();
                    }
                }
            });
            colorOsPillButton.setTag(valueAnimatorOfFloat);
            valueAnimatorOfFloat.start();
            return;
        }
        colorOsPillButton2.setEnabled(false);
        colorOsPillButton.setAlpha(1.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton.setElevation(dp(6.0f));
            colorOsPillButton.setZ(12.0f);
            colorOsPillButton2.setElevation(dp(2.0f));
            colorOsPillButton2.setZ(2.0f);
        }
        final float f2 = -(i2 - (iRound * 0.45f));
        final FrameLayout.LayoutParams layoutParams3 = (FrameLayout.LayoutParams) colorOsPillButton.getLayoutParams();
        ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat2.setDuration(320L);
        valueAnimatorOfFloat2.setInterpolator(new DecelerateInterpolator(1.3f));
        final int i3 = width;
        final int i4 = color;
        final int i5 = color2;
        final int i6 = color3;
        final int i7 = color4;
        final int i8 = color5;
        final int i9 = color6;
        valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.25
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                String strT;
                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                if (layoutParams3 != null) {
                    layoutParams3.width = Math.round(iRound + ((i3 - iRound) * fFloatValue));
                    colorOsPillButton.setLayoutParams(layoutParams3);
                }
                ColorOsPillButton colorOsPillButton3 = colorOsPillButton;
                if (fFloatValue > 0.4f) {
                    strT = AppStrings.t(SettingsActivity.this, "Flash");
                } else {
                    strT = SettingsActivity.this.isTweaksRebootPending() ? AppStrings.t(SettingsActivity.this, "Reboot") : AppStrings.t(SettingsActivity.this, "Open");
                }
                colorOsPillButton3.setText(strT);
                colorOsPillButton2.setTranslationX(f2 * fFloatValue);
                colorOsPillButton2.setAlpha(Math.max(0.0f, 1.0f - (1.8f * fFloatValue)));
                colorOsPillButton2.setScaleX(1.0f - (0.15f * fFloatValue));
                colorOsPillButton2.setScaleY(1.0f - (0.08f * fFloatValue));
                if (textView != null) {
                    int iIntValue = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i4), Integer.valueOf(i5))).intValue();
                    int iIntValue2 = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i6), Integer.valueOf(i7))).intValue();
                    int iIntValue3 = ((Integer) argbEvaluator.evaluate(fFloatValue, Integer.valueOf(i8), Integer.valueOf(i9))).intValue();
                    gradientDrawable.setColor(iIntValue);
                    gradientDrawable.setStroke(SettingsActivity.this.dp(1.0f), iIntValue2);
                    textView.setTextColor(iIntValue3);
                }
            }
        });
        valueAnimatorOfFloat2.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.26
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                colorOsPillButton2.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                colorOsPillButton2.setTranslationX(0.0f);
                colorOsPillButton2.setScaleX(1.0f);
                colorOsPillButton2.setScaleY(1.0f);
                colorOsPillButton2.setAlpha(1.0f);
                if (layoutParams3 != null) {
                    layoutParams3.width = -1;
                    colorOsPillButton.setLayoutParams(layoutParams3);
                }
                if (Build.VERSION.SDK_INT >= 21) {
                    colorOsPillButton.setElevation(SettingsActivity.this.dp(6.0f));
                    colorOsPillButton.setZ(0.0f);
                    colorOsPillButton2.setElevation(SettingsActivity.this.dp(6.0f));
                    colorOsPillButton2.setZ(0.0f);
                }
                colorOsPillButton.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                colorOsPillButton.setAlpha(1.0f);
                colorOsPillButton.setEnabled(true);
                if (textView != null) {
                    textView.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                    textView.setBackground(SettingsActivity.this.createRedBadgeBackground());
                    textView.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                }
                if (runnable != null) {
                    runnable.run();
                }
            }
        });
        colorOsPillButton.setTag(valueAnimatorOfFloat2);
        valueAnimatorOfFloat2.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playBadgePulseAnimation(final View view) {
        if (view != null) {
            view.animate().cancel();
            view.setScaleX(0.9f);
            view.setScaleY(0.9f);
            view.animate().scaleX(1.06f).scaleY(1.06f).setDuration(110L).setInterpolator(getSpringInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.27
                @Override // java.lang.Runnable
                public void run() {
                    view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180L).setInterpolator(new OvershootInterpolator(1.6f)).start();
                }
            }).start();
        }
    }

    private void playCascadedEntrance(ViewGroup viewGroup, long j) {
        long j2;
        float f;
        if (viewGroup != null) {
            int childCount = viewGroup.getChildCount();
            int i = 0;
            long j3 = j;
            while (i < childCount) {
                final View childAt = viewGroup.getChildAt(i);
                if (childAt == null) {
                    j2 = j3;
                } else if (childAt.getVisibility() != 0) {
                    j2 = j3;
                } else if (childAt.getClass() == View.class && (childAt.getLayoutParams() instanceof LinearLayout.LayoutParams) && ((LinearLayout.LayoutParams) childAt.getLayoutParams()).weight > 0.0f) {
                    j2 = j3;
                } else {
                    final boolean z = childAt.getTag(2131427329) != null;
                    if (Boolean.TRUE.equals(childAt.getTag(2131427413))) {
                        f = 0.42f;
                    } else if (childAt == this.mCameraEntryRow) {
                        f = (this.mHasRootAccess && this.mIsKlimtDevice && this.mIsCameraVersionValid) ? 1.0f : 0.42f;
                    } else {
                        f = 1.0f;
                    }
                    if (!z) {
                        childAt.setAlpha(0.0f);
                    }
                    childAt.setTranslationY(dp(18.0f));
                    childAt.setScaleX(0.97f);
                    childAt.setScaleY(0.97f);
                    childAt.animate().alpha(f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay(j3).setDuration(340L).setInterpolator(getSpringInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.28
                        @Override // java.lang.Runnable
                        public void run() {
                            if (z) {
                                ColorOsGlassBackgroundView.refreshPanelsIn(childAt);
                            }
                        }
                    }).start();
                    j2 = 26 + j3;
                }
                i++;
                j3 = j2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyStatusViews(boolean z, boolean z2) {
        boolean z3 = (this.mHasLspAccess == z && this.mHasRootAccess == z2) ? false : true;
        this.mHasLspAccess = z;
        this.mHasRootAccess = z2;
        if (this.mStatusLineTextView != null) {
            String strT = AppStrings.t(this, "Lsposed: ");
            String strT2 = AppStrings.t(this, z ? "active" : "inactive");
            String strT3 = AppStrings.t(this, "Root: ");
            String strT4 = AppStrings.t(this, z2 ? "active" : "inactive");
            final SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            spannableStringBuilder.append((CharSequence) strT);
            int length = spannableStringBuilder.length();
            spannableStringBuilder.append((CharSequence) strT2);
            int length2 = spannableStringBuilder.length();
            spannableStringBuilder.setSpan(new ForegroundColorSpan(z ? COLOR_TEXT_ACTIVE : COLOR_TEXT_INACTIVE), length, length2, 33);
            spannableStringBuilder.append((CharSequence) " | ");
            spannableStringBuilder.setSpan(new ForegroundColorSpan(COLOR_SECTION_HEADER), length2, spannableStringBuilder.length(), 33);
            spannableStringBuilder.append((CharSequence) strT3);
            int length3 = spannableStringBuilder.length();
            spannableStringBuilder.append((CharSequence) strT4);
            spannableStringBuilder.setSpan(new ForegroundColorSpan(z2 ? COLOR_TEXT_ACTIVE : COLOR_TEXT_INACTIVE), length3, spannableStringBuilder.length(), 33);
            this.mStatusLineTextView.setTextColor(COLOR_TEXT_SECONDARY);
            if (z3 && this.mStatusLineTextView.getText() != null && this.mStatusLineTextView.getText().length() > 0) {
                this.mStatusLineTextView.animate().alpha(0.35f).setDuration(110L).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.29
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.mStatusLineTextView.setText(spannableStringBuilder);
                        SettingsActivity.this.mStatusLineTextView.animate().alpha(1.0f).setDuration(220L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                    }
                }).start();
            } else {
                this.mStatusLineTextView.setText(spannableStringBuilder);
            }
        }
        updateRootLockedEntries(z2);
        updateLspLockedEntries(z);
        updateFirstSetupVerificationState(z, z2);
    }

    private void updateRootLockedEntries(boolean z) {
        int i = VIEW_SEARCH_BAR;
        boolean z2 = z && this.mIsKlimtDevice && this.mIsCameraVersionValid;
        float f = z ? 1.0f : 0.42f;
        float f2 = z2 ? 1.0f : 0.42f;
        if (this.mCameraEntryRow != null) {
            this.mCameraEntryRow.animate().alpha(f2).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
            if (!this.mIsKlimtDevice || !this.mIsCameraVersionValid) {
                this.mCameraEntryRow.setEnabled(false);
                this.mCameraEntryRow.setClickable(false);
                this.mCameraEntryRow.setFocusable(false);
            } else {
                this.mCameraEntryRow.setEnabled(true);
                this.mCameraEntryRow.setClickable(true);
                this.mCameraEntryRow.setFocusable(true);
            }
        }
        if (this.mTweaksEntryRow != null) {
            this.mTweaksEntryRow.animate().alpha(f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mFlashlightEntryRow != null) {
            this.mFlashlightEntryRow.animate().alpha(z && this.mIsKlimtDevice ? 1.0f : 0.42f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mVibroPatchEntryRow != null) {
            this.mVibroPatchEntryRow.animate().alpha(z && this.mIsKlimtDevice ? 1.0f : 0.42f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mVolumeFixEntryRow != null) {
            this.mVolumeFixEntryRow.animate().alpha(f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mRingModeEntryRow != null) {
            this.mRingModeEntryRow.animate().alpha(f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        String strT = AppStrings.t(this, "Cant check installed modules without root access");
        String strT2 = AppStrings.t(this, "Only available for Xiaomi 15T Pro");
        if (this.mCameraLockHintView != null) {
            String camHintText = !this.mIsKlimtDevice ? strT2 : (!this.mIsCameraVersionValid ? AppStrings.t(this, "Camera version is inappropriate, install the working version from github release 5.0.2") : AppStrings.t(this, "Root access required"));
            this.mCameraLockHintView.setText(camHintText);
            this.mCameraLockHintView.setVisibility(z2 ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mFlashlightLockHintView != null) {
            boolean z3 = z && this.mIsKlimtDevice;
            TextView textView = this.mFlashlightLockHintView;
            if (this.mIsKlimtDevice) {
                strT2 = strT;
            }
            textView.setText(strT2);
            this.mFlashlightLockHintView.setVisibility(z3 ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mVibroPatchLockHintView != null) {
            boolean zVib = z && this.mIsKlimtDevice;
            this.mVibroPatchLockHintView.setText(this.mIsKlimtDevice ? strT : AppStrings.t(this, "Only available for Xiaomi 15T Pro"));
            this.mVibroPatchLockHintView.setVisibility(zVib ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mVolumeFixLockHintView != null) {
            this.mVolumeFixLockHintView.setText(strT);
            this.mVolumeFixLockHintView.setVisibility(z ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mTweaksLockHintView != null) {
            this.mTweaksLockHintView.setText(strT);
            this.mTweaksLockHintView.setVisibility(z ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mRingModeLockHintView != null) {
            this.mRingModeLockHintView.setText(strT);
            TextView textView2 = this.mRingModeLockHintView;
            if (!z) {
                i = 0;
            }
            textView2.setVisibility(i);
        }
        if (this.mRefreshFlashlightState != null) {
            this.mRefreshFlashlightState.run();
        }
        if (this.mRefreshVibroPatchState != null) {
            this.mRefreshVibroPatchState.run();
        }
        if (this.mRefreshVolumeFixState != null) {
            this.mRefreshVolumeFixState.run();
        }
        if (this.mRefreshTweaksState != null) {
            this.mRefreshTweaksState.run();
        }
        if (this.mRefreshRingModeState != null) {
            this.mRefreshRingModeState.run();
        }
    }

    private void updateLspLockedEntries(boolean z) {
        int i = VIEW_SEARCH_BAR;
        boolean z2 = z && this.mIsKlimtDevice;
        float f = z ? 1.0f : 0.42f;
        float f2 = z2 ? 1.0f : 0.42f;
        String strT = AppStrings.t(this, "LSPosed access required");
        String strT2 = AppStrings.t(this, "Only available for Xiaomi 15T Pro");
        if (this.mBrightnessEntryRow != null) {
            this.mBrightnessEntryRow.animate().alpha(f2).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
            if (!this.mIsKlimtDevice) {
                this.mBrightnessEntryRow.setEnabled(false);
                this.mBrightnessEntryRow.setClickable(false);
                this.mBrightnessEntryRow.setFocusable(false);
            }
        }
        if (this.mBrightnessLockHintView != null) {
            this.mBrightnessLockHintView.setText(this.mIsKlimtDevice ? strT : strT2);
            this.mBrightnessLockHintView.setVisibility(z2 ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mActionButtonEntryRow != null) {
            this.mActionButtonEntryRow.animate().alpha(f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mActionButtonLockHintView != null) {
            this.mActionButtonLockHintView.setText(strT);
            this.mActionButtonLockHintView.setVisibility(z ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mAudioEntryRow != null) {
            this.mAudioEntryRow.animate().alpha(f2).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
            if (!this.mIsKlimtDevice) {
                this.mAudioEntryRow.setEnabled(false);
                this.mAudioEntryRow.setClickable(false);
                this.mAudioEntryRow.setFocusable(false);
            }
        }
        if (this.mVibrationEntryRow != null) {
            this.mVibrationEntryRow.animate().alpha(f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mAudioLockHintView != null) {
            TextView textView = this.mAudioLockHintView;
            if (this.mIsKlimtDevice) {
                strT2 = strT;
            }
            textView.setText(strT2);
            this.mAudioLockHintView.setVisibility(z2 ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mVibrationLockHintView != null) {
            this.mVibrationLockHintView.setText(strT);
            this.mVibrationLockHintView.setVisibility(z ? VIEW_SEARCH_BAR : 0);
        }
        if (this.mSearchBarEntryRow != null) {
            this.mSearchBarEntryRow.animate().alpha(f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
        }
        if (this.mSearchBarLockHintView != null) {
            this.mSearchBarLockHintView.setText(strT);
            TextView textView2 = this.mSearchBarLockHintView;
            if (!z) {
                i = 0;
            }
            textView2.setVisibility(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateStatus() {
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.30
            /* JADX WARN: Code duplicated, block: B:110:? A[RETURN, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:36:0x0124  */
            /* JADX WARN: Code duplicated, block: B:86:0x0107 A[EXC_TOP_SPLITTER, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:88:0x010c A[EXC_TOP_SPLITTER, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:98:0x00f7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
            /* JADX WARN: Multi-variable type inference failed */
            /* JADX WARN: Type inference failed for: r1v31 */
            /* JADX WARN: Type inference failed for: r1v32 */
            /* JADX WARN: Type inference failed for: r1v33 */
            /* JADX WARN: Type inference failed for: r1v34 */
            /* JADX WARN: Type inference failed for: r1v7 */
            /* JADX WARN: Type inference failed for: r1v8 */
            /* JADX WARN: Type inference failed for: r2v0 */
            /* JADX WARN: Type inference failed for: r2v12 */
            /* JADX WARN: Type inference failed for: r2v13 */
            /* JADX WARN: Type inference failed for: r2v14 */
            /* JADX WARN: Type inference failed for: r2v15 */
            /* JADX WARN: Type inference failed for: r2v8 */
            /* JADX WARN: Type inference failed for: r3v10 */
            /* JADX WARN: Type inference failed for: r3v12 */
            /* JADX WARN: Type inference failed for: r3v14, types: [boolean] */
            /* JADX WARN: Type inference failed for: r3v15 */
            /* JADX WARN: Type inference failed for: r3v3 */
            /* JADX WARN: Type inference failed for: r3v4, types: [boolean] */
            /* JADX WARN: Type inference failed for: r3v7, types: [java.io.InputStream] */
            /* JADX WARN: Type inference failed for: r3v8 */
            /* JADX WARN: Type inference failed for: r3v9 */
            @Override // java.lang.Runnable
            public void run() {
                boolean hookActive = SettingsActivity.isHookActive();
                boolean rootOk = false;
                boolean lspdRunning = false;
                File file = new File(SettingsActivity.this.getCacheDir(), "lsp_check.db");
                File file2 = new File(SettingsActivity.this.getCacheDir(), "lsp_check.db-wal");
                File file3 = new File(SettingsActivity.this.getCacheDir(), "lsp_check.db-shm");
                try {
                    String absolutePath = file.getAbsolutePath();
                    Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", hookActive ? "echo ROOT_OK && (pidof lspd >/dev/null && echo LSPD_RUNNING)" : "echo ROOT_OK && (pidof lspd >/dev/null && echo LSPD_RUNNING) && cp /data/adb/lspd/config/modules_config.db \"" + absolutePath + "\" 2>/dev/null && cp /data/adb/lspd/config/modules_config.db-wal \"" + absolutePath + "-wal\" 2>/dev/null || true && cp /data/adb/lspd/config/modules_config.db-shm \"" + absolutePath + "-shm\" 2>/dev/null || true && chmod 644 \"" + absolutePath + "\" \"" + absolutePath + "-wal\" \"" + absolutePath + "-shm\" 2>/dev/null || true"});
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()));
                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        if (line.contains("ROOT_OK")) rootOk = true;
                        if (line.contains("LSPD_RUNNING")) lspdRunning = true;
                    }
                    bufferedReader.close();
                    processExec.waitFor();
                } catch (Throwable ignored) {}
                if (!hookActive && rootOk && lspdRunning && file.exists()) {
                    SQLiteDatabase db = null;
                    Cursor cursor = null;
                    try {
                        db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, 1);
                        cursor = db.rawQuery("SELECT enabled FROM modules_state WHERE module_pkg_name=? LIMIT 1", new String[]{SettingsActivity.this.getPackageName()});
                        if (cursor != null && cursor.moveToFirst() && cursor.getInt(0) == 1) {
                            hookActive = true;
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        if (cursor != null) { try { cursor.close(); } catch (Throwable ignored) {} }
                        if (db != null) { try { db.close(); } catch (Throwable ignored) {} }
                    }
                }
                file.delete();
                file2.delete();
                file3.delete();
                final boolean finalHookActive = hookActive;
                final boolean finalRootOk = rootOk;
                SettingsActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        SettingsActivity.this.applyStatusViews(finalHookActive, finalRootOk);
                    }
                });
                if (finalRootOk) {
                    SettingsActivity.this.ensureTweaksWatchdogInstalled();
                }
            }
        }).start();
    }

    private boolean isSingleModuleInstalledSync(String str) {
        String str2 = "/data/adb/modules_update/" + new File(str).getName();
        File file = new File(str);
        File file2 = new File(str2);
        File file3 = new File(file, "module.prop");
        File file4 = new File(file2, "module.prop");
        if (!new File(file, "remove").exists()) {
            if (file.exists() && file3.exists()) {
                return true;
            }
            if (file2.exists() && file4.exists()) {
                return true;
            }
        }
        try {
            Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "([ -f \"" + str + "/module.prop\" ] || [ -f \"" + str2 + "/module.prop\" ]) && [ ! -f \"" + str + "/remove\" ] && echo 1"});
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()));
            String line = bufferedReader.readLine();
            bufferedReader.close();
            processExec.waitFor();
            return line != null && line.trim().equals("1");
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isModuleInstalledSync(String str) {
        String name = new File(str).getName();
        if (MODULE_ID_TWEAKS.equals(name) || "klimt-aio-fixes".equals(name)) {
            return isSingleModuleInstalledSync(MODULE_DIR_TWEAKS) || isSingleModuleInstalledSync("/data/adb/modules/klimt-aio-fixes");
        }
        return isSingleModuleInstalledSync(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensureTweaksWatchdogInstalled() {
        if (this.mHasRootAccess) {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.31
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Runtime.getRuntime().exec(new String[]{"su", "-c", "PIDFILE=\"/data/local/tmp/klimt_tweaks_watchdog.pid\"; NEED_START=1; if [ -f \"$PIDFILE\" ]; then   PID=$(cat \"$PIDFILE\" 2>/dev/null);   if [ -n \"$PID\" ] && [ -d \"/proc/$PID\" ]; then NEED_START=0; fi; fi; if [ ! -f /data/adb/service.d/klimt_tweaks_watchdog.sh ]; then   mkdir -p /data/adb/service.d;   cat << 'EOF' > /data/adb/service.d/klimt_tweaks_watchdog.sh\n#!/system/bin/sh\nPIDFILE=\"/data/local/tmp/klimt_tweaks_watchdog.pid\"\nif [ -f \"$PIDFILE\" ]; then\n    OLDPID=$(cat \"$PIDFILE\" 2>/dev/null)\n    if [ -n \"$OLDPID\" ] && [ -d \"/proc/$OLDPID\" ]; then\n        exit 0\n    fi\nfi\necho \"$$\" > \"$PIDFILE\"\ni=0\nwhile [ \"$(getprop sys.boot_completed)\" != \"1\" ] && [ $i -lt 120 ]; do sleep 2; i=$((i+1)); done\nwhile true; do\n    MOD=0\n    if [ -d /data/adb/modules/klimt-port-tweaks ] || [ -d /data/adb/modules_update/klimt-port-tweaks ]; then\n        MOD=1\n    fi\n    FILES=0\n    if [ -d /data/adb/klimt-port-tweaks ] || [ -f /data/local/tmp/klimt-port-tweaks.log ] || [ -f /data/adb/post-fs-data.d/klimt-port-tweaks-revert.sh ] || [ -d /data/user/0/dev.openklimt/cache/tweaks_webui ]; then\n        FILES=1\n    fi\n    if [ \"$MOD\" -eq 0 ] && [ \"$FILES\" -eq 1 ]; then\n        for prev in /data/adb/klimt-port-tweaks/state/scanning.prev; do\n            if [ -f \"$prev\" ]; then\n                BLE=$(sed -n \"s/^ble=//p\" \"$prev\" 2>/dev/null | head -1)\n                WIFI=$(sed -n \"s/^wifi=//p\" \"$prev\" 2>/dev/null | head -1)\n                if [ \"$BLE\" = \"null\" ] || [ -z \"$BLE\" ]; then settings delete global ble_scan_always_enabled >/dev/null 2>&1; else settings put global ble_scan_always_enabled \"$BLE\" >/dev/null 2>&1; fi\n                if [ \"$WIFI\" = \"null\" ] || [ -z \"$WIFI\" ]; then settings delete global wifi_scan_always_enabled >/dev/null 2>&1; else settings put global wifi_scan_always_enabled \"$WIFI\" >/dev/null 2>&1; fi\n            fi\n        done\n        rm -rf /data/adb/klimt-port-tweaks\n        rm -f /data/local/tmp/klimt-port-tweaks.log\n        rm -f /data/adb/post-fs-data.d/klimt-port-tweaks-revert.sh\n        rm -rf /data/user/0/dev.openklimt/cache/tweaks_webui\n    fi\n    sleep 60\ndone\nEOF\n  chmod 755 /data/adb/service.d/klimt_tweaks_watchdog.sh;   NEED_START=1; fi; if [ \"$NEED_START\" -eq 1 ]; then   nohup /system/bin/sh /data/adb/service.d/klimt_tweaks_watchdog.sh >/dev/null 2>&1 & fi"}).waitFor();
                    } catch (Throwable th) {
                    }
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAndCleanupTweaksLeftoversSync() {
        if (this.mHasRootAccess) {
            try {
                if (!isModuleInstalledSync(MODULE_DIR_TWEAKS)) {
                    Runtime.getRuntime().exec(new String[]{"su", "-c", "if [ -d /data/adb/klimt-port-tweaks ] || [ -f /data/local/tmp/klimt-port-tweaks.log ] || [ -f /data/adb/post-fs-data.d/klimt-port-tweaks-revert.sh ] || [ -d /data/user/0/dev.openklimt/cache/tweaks_webui ]; then   for prev in /data/adb/klimt-port-tweaks/state/scanning.prev; do     if [ -f \"$prev\" ]; then       BLE=$(sed -n \"s/^ble=//p\" \"$prev\" 2>/dev/null | head -1);       WIFI=$(sed -n \"s/^wifi=//p\" \"$prev\" 2>/dev/null | head -1);       if [ \"$BLE\" = \"null\" ] || [ -z \"$BLE\" ]; then settings delete global ble_scan_always_enabled >/dev/null 2>&1; else settings put global ble_scan_always_enabled \"$BLE\" >/dev/null 2>&1; fi;       if [ \"$WIFI\" = \"null\" ] || [ -z \"$WIFI\" ]; then settings delete global wifi_scan_always_enabled >/dev/null 2>&1; else settings put global wifi_scan_always_enabled \"$WIFI\" >/dev/null 2>&1; fi;     fi;   done;   rm -rf /data/adb/klimt-port-tweaks;   rm -f /data/local/tmp/klimt-port-tweaks.log;   rm -f /data/adb/post-fs-data.d/klimt-port-tweaks-revert.sh;   rm -rf /data/user/0/dev.openklimt/cache/tweaks_webui; fi"}).waitFor();
                }
            } catch (Throwable th) {
            }
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.mIsCameraVersionValid = checkIsCameraVersionValid();
        if (this.mMainAuroraBg != null && this.mCurrentView == 0) {
            this.mMainAuroraBg.setPaused(false);
        }
        if (this.mTweaksWebView != null) {
            this.mTweaksWebView.onResume();
        }
        if (this.mFirstSetupOverlay != null) {
            updateStatus();
            startFirstSetupPolling();
        }
        if (this.mRefreshAboutOtaBtn != null) {
            this.mRefreshAboutOtaBtn.run();
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        if (this.mMainAuroraBg != null) {
            this.mMainAuroraBg.setPaused(true);
        }
        if (this.mTweaksWebView != null) {
            this.mTweaksWebView.onPause();
        }
        stopFirstSetupPolling();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        stopFirstSetupAnimations();
        destroyWebViewSafely(this.mPreloadedTweaksWebView);
        this.mPreloadedTweaksWebView = null;
        this.mPreloadedTweaksPage = null;
        destroyWebViewSafely(this.mTweaksWebView);
        this.mTweaksWebView = null;
        super.onDestroy();
    }

    private static void destroyWebViewSafely(WebView webView) {
        if (webView != null) {
            try {
                webView.stopLoading();
                if (webView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) webView.getParent()).removeView(webView);
                }
                webView.removeAllViews();
                webView.destroy();
            } catch (Throwable th) {
            }
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.mFirstSetupOverlay == null) {
            if (this.mActivePopupDismiss != null) {
                Runnable runnable = this.mActivePopupDismiss;
                this.mActivePopupDismiss = null;
                runnable.run();
            } else {
                if (this.mCurrentView != 0) {
                    if (this.mCurrentSubpageLayout != null) {
                        this.mCurrentSubpageLayout.closeWithAnimation();
                        return;
                    } else {
                        showMainView();
                        return;
                    }
                }
                super.onBackPressed();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchTweaksWebUiTab(int i) {
        if (!this.mSettlingFromDrag) {
            int i2 = this.mTweaksTabIndex;
            this.mTweaksTabIndex = i;
            if (this.mTweaksTabViews != null && i >= 0 && i < this.mTweaksTabViews.length) {
                View view = this.mTweaksTabViews[i];
                final View view2 = (i2 < 0 || i2 >= this.mTweaksTabViews.length || i2 == i) ? null : this.mTweaksTabViews[i2];
                int i3 = i > i2 ? 1 : -1;
                int iDp = dp(36.0f);
                if (view2 != null) {
                    view2.animate().cancel();
                    view2.animate().alpha(0.0f).translationX((-i3) * iDp).setDuration(200L).setInterpolator(getSpringInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.32
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SettingsActivity.this.mTweaksTabViews != null && SettingsActivity.this.mTweaksTabIndex < SettingsActivity.this.mTweaksTabViews.length && SettingsActivity.this.mTweaksTabViews[SettingsActivity.this.mTweaksTabIndex] != view2) {
                                view2.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                            }
                        }
                    }).start();
                }
                if (view != null) {
                    view.animate().cancel();
                    view.setVisibility(0);
                    view.setAlpha(0.0f);
                    view.setTranslationX(i3 * iDp);
                    view.animate().alpha(1.0f).translationX(0.0f).setDuration(260L).setInterpolator(getSpringInterpolator()).start();
                }
                if (i == 0 && this.mTweaksRefreshMain != null) {
                    this.mTweaksRefreshMain.run();
                }
                if (i == 2 && this.mTweaksRefreshTasks != null) {
                    this.mTweaksRefreshTasks.run();
                }
                if (i != 3 || this.mTweaksRefreshLogs == null) {
                    return;
                }
                this.mTweaksRefreshLogs.run();
            }
        }
    }

    public static void onButtonPullStart(View view) {
        sActiveButtonPulls++;
        if (view != null && view.getParent() != null) {
            view.getParent().requestDisallowInterceptTouchEvent(true);
        }
    }

    public static void onButtonPullEnd(View view) {
        if (sActiveButtonPulls > 0) {
            sActiveButtonPulls--;
        }
        if (view != null && view.getParent() != null) {
            view.getParent().requestDisallowInterceptTouchEvent(false);
        }
    }

    private void ensureMainTabProgress(int i) {
        float f;
        if (this.mMainTabProgress == null || this.mMainTabProgress.length != i) {
            this.mMainTabProgress = new float[i];
            int i2 = 0;
            while (i2 < i) {
                float[] fArr = this.mMainTabProgress;
                if (i2 == this.mMainTabIndex) {
                    f = 0.0f;
                } else {
                    f = i2 < this.mMainTabIndex ? -1.0f : 1.0f;
                }
                fArr[i2] = f;
                i2++;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyFingerBendSlide(View view, float f, float f2, float f3, float f4) {
        ViewGroup viewGroup;
        ViewGroup viewGroup2;
        if (view != null) {
            view.setTranslationX(f);
            if ((view instanceof ScrollView) && ((ScrollView) view).getChildCount() > 0) {
                View childAt = ((ScrollView) view).getChildAt(0);
                if (!(childAt instanceof ViewGroup)) {
                    viewGroup2 = null;
                } else {
                    viewGroup2 = (ViewGroup) childAt;
                }
                viewGroup = viewGroup2;
            } else if (!(view instanceof ViewGroup)) {
                viewGroup = null;
            } else {
                viewGroup = (ViewGroup) view;
            }
            if (viewGroup != null) {
                viewGroup.setClipChildren(false);
                viewGroup.setClipToPadding(false);
                int childCount = viewGroup.getChildCount();
                if (Math.abs(f3) < 0.25f) {
                    for (int i = 0; i < childCount; i++) {
                        View childAt2 = viewGroup.getChildAt(i);
                        if (childAt2 != null && childAt2.getVisibility() == 0) {
                            childAt2.setTranslationX(0.0f);
                            childAt2.setAlpha(Boolean.TRUE.equals(childAt2.getTag(2131427413)) ? 0.42f : 1.0f);
                        }
                    }
                    return;
                }
                int[] iArr = new int[2];
                viewGroup.getLocationOnScreen(iArr);
                if (f4 < 0.0f) {
                    f4 = iArr[1] + (view.getHeight() * 0.5f);
                }
                float fMax = Math.max(dp(260.0f), view.getHeight() * 0.34f);
                for (int i2 = 0; i2 < childCount; i2++) {
                    View childAt3 = viewGroup.getChildAt(i2);
                    if (childAt3 != null && childAt3.getVisibility() == 0) {
                        float fMin = Math.min(1.0f, Math.abs(((iArr[1] + childAt3.getTop()) + (childAt3.getHeight() * 0.5f)) - f4) / fMax);
                        childAt3.setTranslationX((3.0f - (fMin * 2.0f)) * fMin * fMin * f3);
                        childAt3.setAlpha(Boolean.TRUE.equals(childAt3.getTag(2131427413)) ? 0.42f : 1.0f);
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void settleMainPageTo(int i, long j) {
        if (this.mMainTabViews != null && this.mRootContainer != null) {
            final int length = this.mMainTabViews.length;
            if (i >= 0 && i < length) {
                if (this.mMainPageSettleAnimator != null) {
                    this.mMainPageSettleAnimator.cancel();
                    this.mMainPageSettleAnimator = null;
                }
                int width = this.mRootContainer.getWidth();
                if (width <= 0) {
                    width = getResources().getDisplayMetrics().widthPixels;
                }
                final float f = width;
                int i2 = this.mMainTabIndex;
                ensureMainTabProgress(length);
                this.mMainTabIndex = i;
                final float[] fArr = new float[length];
                final float[] fArr2 = new float[length];
                final boolean[] zArr = new boolean[length];
                int i3 = 0;
                while (i3 < length) {
                    View view = this.mMainTabViews[i3];
                    if (view != null) {
                        view.animate().cancel();
                        if (i3 == i) {
                            boolean z = view.getVisibility() == 0;
                            view.setVisibility(0);
                            view.setAlpha(1.0f);
                            if (j <= 0) {
                                fArr[i3] = 0.0f;
                            } else if ((!z || Math.abs(view.getTranslationX()) >= 1.1f * f) && i != i2) {
                                fArr[i3] = i < i2 ? -f : f;
                                view.setTranslationX(fArr[i3]);
                            } else {
                                fArr[i3] = view.getTranslationX();
                            }
                            fArr2[i3] = 0.0f;
                            zArr[i3] = j > 0;
                        } else if (view.getVisibility() == 0) {
                            view.setAlpha(1.0f);
                            fArr[i3] = view.getTranslationX();
                            fArr2[i3] = i3 < i ? -f : f;
                            zArr[i3] = j > 0;
                        } else {
                            float f2 = i3 < i ? 1.25f * (-f) : f * 1.25f;
                            this.mMainTabProgress[i3] = i3 < i ? -1.0f : 1.0f;
                            applyFingerBendSlide(view, f2, f, 0.0f, this.mPageDragTouchRawY);
                        }
                    }
                    i3++;
                }
                if (j <= 0) {
                    this.mPageDragVelLag = 0.0f;
                    int i4 = 0;
                    while (i4 < length) {
                        View view2 = this.mMainTabViews[i4];
                        if (view2 != null) {
                            if (i4 == i) {
                                this.mMainTabProgress[i4] = 0.0f;
                                view2.setVisibility(0);
                                applyFingerBendSlide(view2, 0.0f, f, 0.0f, this.mPageDragTouchRawY);
                                ColorOsGlassBackgroundView.refreshPanelsIn(view2);
                            } else {
                                float f3 = i4 < i ? 1.25f * (-f) : f * 1.25f;
                                this.mMainTabProgress[i4] = i4 < i ? -1.0f : 1.0f;
                                applyFingerBendSlide(view2, f3, f, 0.0f, this.mPageDragTouchRawY);
                            }
                        }
                        i4++;
                    }
                } else {
                    final float f4 = this.mPageDragVelLag;
                    final float f5 = fArr2[i] - fArr[i];
                    final float f6 = this.mPageDragTouchRawY;
                    this.mPageDragVelLag = 0.0f;
                    final float fMin = f > 0.0f ? Math.min(1.0f, Math.abs(f5) / (0.45f * f)) : 0.0f;
                    ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                    valueAnimatorOfFloat.setDuration(Math.max(j, 330L));
                    valueAnimatorOfFloat.setInterpolator(getEmphasizedInterpolator());
                    valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.33
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                            float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                            float fMax = Math.max(-SettingsActivity.this.dp(68.0f), Math.min(SettingsActivity.this.dp(68.0f), (Math.abs(f5) > 1.0f ? ((float) Math.sin(3.141592653589793d * ((double) fFloatValue))) * (-Math.signum(f5)) * SettingsActivity.this.dp(48.0f) * fMin : 0.0f) + (f4 * (1.0f - fFloatValue))));
                            int i5 = 0;
                            while (true) {
                                int i6 = i5;
                                if (i6 < length) {
                                    if (zArr[i6] && SettingsActivity.this.mMainTabViews != null && SettingsActivity.this.mMainTabViews[i6] != null) {
                                        float f7 = fArr[i6] + ((fArr2[i6] - fArr[i6]) * fFloatValue);
                                        SettingsActivity.this.mMainTabProgress[i6] = f > 0.0f ? f7 / f : 0.0f;
                                        SettingsActivity.this.applyFingerBendSlide(SettingsActivity.this.mMainTabViews[i6], f7, f, fMax, f6);
                                    }
                                    i5 = i6 + 1;
                                } else {
                                    return;
                                }
                            }
                        }
                    });
                    valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.34
                        private boolean mCanceled = false;

                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationCancel(Animator animator) {
                            this.mCanceled = true;
                        }

                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            if (!this.mCanceled && SettingsActivity.this.mMainTabViews != null) {
                                int i5 = 0;
                                while (true) {
                                    int i6 = i5;
                                    if (i6 < length) {
                                        View view3 = SettingsActivity.this.mMainTabViews[i6];
                                        if (view3 != null) {
                                            if (i6 == SettingsActivity.this.mMainTabIndex) {
                                                SettingsActivity.this.mMainTabProgress[i6] = 0.0f;
                                                SettingsActivity.this.applyFingerBendSlide(view3, 0.0f, f, 0.0f, f6);
                                                ColorOsGlassBackgroundView.refreshPanelsIn(view3);
                                            } else if (view3.getVisibility() == 0) {
                                                float f7 = i6 < SettingsActivity.this.mMainTabIndex ? (-f) * 1.25f : f * 1.25f;
                                                SettingsActivity.this.mMainTabProgress[i6] = i6 < SettingsActivity.this.mMainTabIndex ? -1.0f : 1.0f;
                                                SettingsActivity.this.applyFingerBendSlide(view3, f7, f, 0.0f, f6);
                                            }
                                        }
                                        i5 = i6 + 1;
                                    } else {
                                        return;
                                    }
                                }
                            }
                        }
                    });
                    this.mMainPageSettleAnimator = valueAnimatorOfFloat;
                    valueAnimatorOfFloat.start();
                }
                if (this.mRebootFab != null) {
                    this.mRebootFab.setVisibility(((i == 0 || i == 1) && isRebootFabPending()) ? 0 : VIEW_SEARCH_BAR);
                }
            }
        }
    }

    private void settleTweaksPageTo(int i, long j) {
        if (this.mTweaksTabViews != null && this.mRootContainer != null) {
            int length = this.mTweaksTabViews.length;
            if (i >= 0 && i < length) {
                int width = this.mRootContainer.getWidth();
                if (width <= 0) {
                    width = getResources().getDisplayMetrics().widthPixels;
                }
                float f = width;
                this.mTweaksTabIndex = i;
                int i2 = 0;
                while (i2 < length) {
                    final View view = this.mTweaksTabViews[i2];
                    if (view != null) {
                        view.animate().cancel();
                        if (i2 == i) {
                            view.setVisibility(0);
                            view.setAlpha(1.0f);
                            view.animate().translationX(0.0f).setDuration(j).setInterpolator(getEmphasizedInterpolator()).start();
                        } else if (view.getVisibility() == 0) {
                            float f2 = i2 < i ? -f : f;
                            view.setAlpha(1.0f);
                            view.animate().translationX(f2).setDuration(j).setInterpolator(getEmphasizedInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.35
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (SettingsActivity.this.mTweaksTabViews != null && SettingsActivity.this.mTweaksTabIndex >= 0 && SettingsActivity.this.mTweaksTabIndex < SettingsActivity.this.mTweaksTabViews.length && SettingsActivity.this.mTweaksTabViews[SettingsActivity.this.mTweaksTabIndex] != view) {
                                        view.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                        view.setTranslationX(0.0f);
                                    }
                                }
                            }).start();
                        } else {
                            view.setTranslationX(0.0f);
                        }
                    }
                    i2++;
                }
                if (i == 0 && this.mTweaksRefreshMain != null) {
                    this.mTweaksRefreshMain.run();
                }
                if (i == 2 && this.mTweaksRefreshTasks != null) {
                    this.mTweaksRefreshTasks.run();
                }
                if (i != 3 || this.mTweaksRefreshLogs == null) {
                    return;
                }
                this.mTweaksRefreshLogs.run();
            }
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        float fMax;
        float fMax2;
        boolean z;
        float fMin;
        View view;
        float fSin;
        float fMax3;
        if (motionEvent.getActionMasked() == 0) {
            sActiveButtonPulls = 0;
        }
        if (sActiveButtonPulls > 0) {
            this.mSwipeTracking = false;
            this.mSwipeConsumed = false;
            this.mPageDragging = false;
            if (this.mSwipeVelocityTracker != null) {
                this.mSwipeVelocityTracker.recycle();
                this.mSwipeVelocityTracker = null;
            }
            return super.dispatchTouchEvent(motionEvent);
        }
        if (this.mActivePopupDismiss == null && this.mFirstSetupOverlay == null && ((this.mCurrentView == 0 || this.mCurrentView == VIEW_TWEAKS_WEBUI) && this.mFloatingBottomBar != null)) {
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                this.mSwipeDownX = motionEvent.getX();
                this.mSwipeDownY = motionEvent.getY();
                this.mSwipeConsumed = false;
                this.mPageDragging = false;
                if (this.mSwipeVelocityTracker != null) {
                    this.mSwipeVelocityTracker.recycle();
                }
                this.mSwipeVelocityTracker = VelocityTracker.obtain();
                this.mSwipeVelocityTracker.addMovement(motionEvent);
                boolean z2 = false;
                if (this.mFloatingBottomBar.getVisibility() == 0) {
                    int[] iArr = new int[2];
                    this.mFloatingBottomBar.getLocationOnScreen(iArr);
                    float rawX = motionEvent.getRawX();
                    float rawY = motionEvent.getRawY();
                    if (rawX >= iArr[0] && rawX <= iArr[0] + this.mFloatingBottomBar.getWidth() && rawY >= iArr[1] && rawY <= iArr[1] + this.mFloatingBottomBar.getHeight()) {
                        z2 = true;
                    }
                }
                this.mSwipeTracking = !z2 && (this.mCurrentView != VIEW_TWEAKS_WEBUI || this.mSwipeDownX >= ((float) dp(32.0f)));
            } else if (actionMasked == VIEW_TWEAKS_WEBUI) {
                if (!this.mPageDragging) {
                    this.mSwipeTracking = false;
                }
            } else if (actionMasked == 2 && this.mSwipeTracking && !this.mSwipeConsumed && this.mActiveSlidingSwitch == null) {
                if (this.mSwipeVelocityTracker != null) {
                    this.mSwipeVelocityTracker.addMovement(motionEvent);
                }
                float x = motionEvent.getX() - this.mSwipeDownX;
                float y = motionEvent.getY() - this.mSwipeDownY;
                float fAbs = Math.abs(x);
                float fAbs2 = Math.abs(y);
                if (this.mPageDragging && this.mCurrentView == 0 && this.mMainTabViews != null && this.mMainTabViews.length > 0) {
                    float width = this.mRootContainer.getWidth() > 0 ? this.mRootContainer.getWidth() : getResources().getDisplayMetrics().widthPixels;
                    float x2 = motionEvent.getX() - this.mPageDragStartX;
                    int length = this.mMainTabViews.length;
                    int iMax = Math.max(0, Math.min(length - 1, this.mMainTabIndex));
                    View view2 = this.mMainTabViews[iMax];
                    if (iMax == 0 && x2 > 0.0f) {
                        fMax2 = x2 * 0.22f;
                        z = true;
                    } else if (iMax == length - 1 && x2 < 0.0f) {
                        fMax2 = x2 * 0.22f;
                        z = true;
                    } else {
                        fMax2 = Math.max(-width, Math.min(width, x2));
                        z = false;
                    }
                    float f = 0.0f;
                    float f2 = iMax;
                    if (fMax2 < 0.0f && iMax + 1 < length) {
                        View view3 = this.mMainTabViews[iMax + 1];
                        f = width + fMax2;
                        fMin = iMax + Math.min(1.0f, (-fMax2) / width);
                        view = view3;
                    } else if (fMax2 <= 0.0f || iMax - 1 < 0) {
                        fMin = f2;
                        view = null;
                    } else {
                        View view4 = this.mMainTabViews[iMax - 1];
                        f = (-width) + fMax2;
                        fMin = iMax - Math.min(1.0f, fMax2 / width);
                        view = view4;
                    }
                    ensureMainTabProgress(length);
                    this.mPageDragTouchRawY = motionEvent.getRawY();
                    float x3 = motionEvent.getX() - this.mPageDragLastX;
                    this.mPageDragLastX = motionEvent.getX();
                    if (z) {
                        this.mPageDragVelLag = 0.0f;
                        fMax3 = 0.0f;
                    } else {
                        this.mPageDragVelLag = (Math.max(-dp(54.0f), Math.min(dp(54.0f), (-x3) * 2.2f)) * 0.3f) + (this.mPageDragVelLag * 0.7f);
                        float fMin2 = Math.min(1.0f, Math.abs(fMax2) / Math.max(1.0f, width));
                        if (Math.abs(fMax2) > 1.0f) {
                            fSin = ((float) Math.sin(3.141592653589793d * ((double) fMin2))) * (-Math.signum(fMax2)) * dp(34.0f);
                        } else {
                            fSin = 0.0f;
                        }
                        fMax3 = Math.max(-dp(72.0f), Math.min(dp(72.0f), fSin + this.mPageDragVelLag));
                    }
                    float f3 = width > 0.0f ? fMax2 / width : 0.0f;
                    float f4 = width > 0.0f ? f / width : 0.0f;
                    int i = 0;
                    while (true) {
                        int i2 = i;
                        if (i2 < length) {
                            View view5 = this.mMainTabViews[i2];
                            if (view5 != null) {
                                if (view5 == view2) {
                                    view5.setVisibility(0);
                                    view5.setAlpha(1.0f);
                                    this.mMainTabProgress[i2] = f3;
                                    applyFingerBendSlide(view5, fMax2, width, fMax3, this.mPageDragTouchRawY);
                                } else if (view5 == view) {
                                    view5.setVisibility(0);
                                    view5.setAlpha(1.0f);
                                    this.mMainTabProgress[i2] = f4;
                                    applyFingerBendSlide(view5, f, width, fMax3, this.mPageDragTouchRawY);
                                } else if (view5.getVisibility() == 0) {
                                    float f5 = i2 < iMax ? (-width) * 1.25f : width * 1.25f;
                                    this.mMainTabProgress[i2] = i2 < iMax ? -1.0f : 1.0f;
                                    applyFingerBendSlide(view5, f5, width, 0.0f, this.mPageDragTouchRawY);
                                }
                            }
                            i = i2 + 1;
                        } else {
                            this.mFloatingBottomBar.setPillProgress(fMin);
                            return true;
                        }
                    }
                } else {
                    if (this.mPageDragging && this.mCurrentView == VIEW_TWEAKS_WEBUI && this.mTweaksTabViews != null && this.mTweaksTabViews.length > 0) {
                        float width2 = this.mRootContainer.getWidth() > 0 ? this.mRootContainer.getWidth() : getResources().getDisplayMetrics().widthPixels;
                        float x4 = motionEvent.getX() - this.mPageDragStartX;
                        int length2 = this.mTweaksTabViews.length;
                        int iMax2 = Math.max(0, Math.min(length2 - 1, this.mTweaksTabIndex));
                        View view6 = this.mTweaksTabViews[iMax2];
                        if (iMax2 == 0 && x4 > 0.0f) {
                            fMax = x4 * 0.22f;
                        } else if (iMax2 == length2 - 1 && x4 < 0.0f) {
                            fMax = x4 * 0.22f;
                        } else {
                            fMax = Math.max(-width2, Math.min(width2, x4));
                        }
                        View view7 = null;
                        float f6 = 0.0f;
                        float fMin3 = iMax2;
                        if (fMax < 0.0f && iMax2 + 1 < length2) {
                            view7 = this.mTweaksTabViews[iMax2 + 1];
                            f6 = width2 + fMax;
                            fMin3 = iMax2 + Math.min(1.0f, (-fMax) / width2);
                        } else if (fMax > 0.0f && iMax2 - 1 >= 0) {
                            view7 = this.mTweaksTabViews[iMax2 - 1];
                            f6 = (-width2) + fMax;
                            fMin3 = iMax2 - Math.min(1.0f, fMax / width2);
                        }
                        for (int i3 = 0; i3 < length2; i3++) {
                            View view8 = this.mTweaksTabViews[i3];
                            if (view8 != null) {
                                if (view8 == view6) {
                                    view8.setVisibility(0);
                                    view8.setAlpha(1.0f);
                                    view8.setTranslationX(fMax);
                                } else if (view8 == view7) {
                                    view8.setVisibility(0);
                                    view8.setAlpha(1.0f);
                                    view8.setTranslationX(f6);
                                } else if (view8.getVisibility() == 0) {
                                    view8.setVisibility(VIEW_SEARCH_BAR);
                                }
                            }
                        }
                        this.mFloatingBottomBar.setPillProgress(fMin3);
                        return true;
                    }
                    float fMax4 = Math.max(dp(10.0f), ViewConfiguration.get(this).getScaledTouchSlop());
                    if (fAbs2 > 1.4f * fMax4 && fAbs2 > 1.15f * fAbs) {
                        this.mSwipeTracking = false;
                    } else {
                        if (this.mCurrentView == 0 && this.mMainTabViews != null && fAbs > fMax4 && fAbs > 1.15f * fAbs2) {
                            this.mPageDragging = true;
                            this.mPageDragStartX = motionEvent.getX();
                            this.mPageDragLastX = motionEvent.getX();
                            this.mPageDragTouchRawY = motionEvent.getRawY();
                            this.mPageDragVelLag = 0.0f;
                            if (this.mMainPageSettleAnimator != null) {
                                this.mMainPageSettleAnimator.cancel();
                                this.mMainPageSettleAnimator = null;
                            }
                            for (int i4 = 0; i4 < this.mMainTabViews.length; i4++) {
                                if (this.mMainTabViews[i4] != null) {
                                    this.mMainTabViews[i4].animate().cancel();
                                }
                            }
                            MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                            motionEventObtain.setAction(3);
                            super.dispatchTouchEvent(motionEventObtain);
                            motionEventObtain.recycle();
                            return true;
                        }
                        if (this.mCurrentView == VIEW_TWEAKS_WEBUI && this.mTweaksTabViews != null && fAbs > fMax4 && fAbs > fAbs2 * 1.15f) {
                            this.mPageDragging = true;
                            this.mPageDragStartX = motionEvent.getX();
                            for (int i5 = 0; i5 < this.mTweaksTabViews.length; i5++) {
                                if (this.mTweaksTabViews[i5] != null) {
                                    this.mTweaksTabViews[i5].animate().cancel();
                                }
                            }
                            MotionEvent motionEventObtain2 = MotionEvent.obtain(motionEvent);
                            motionEventObtain2.setAction(3);
                            super.dispatchTouchEvent(motionEventObtain2);
                            motionEventObtain2.recycle();
                            return true;
                        }
                    }
                }
            } else if (actionMasked == 1 || actionMasked == 3) {
                float xVelocity = 0.0f;
                if (this.mSwipeVelocityTracker != null) {
                    this.mSwipeVelocityTracker.addMovement(motionEvent);
                    this.mSwipeVelocityTracker.computeCurrentVelocity(1000);
                    xVelocity = this.mSwipeVelocityTracker.getXVelocity();
                    this.mSwipeVelocityTracker.recycle();
                    this.mSwipeVelocityTracker = null;
                }
                this.mSwipeTracking = false;
                if (this.mPageDragging && this.mCurrentView == 0 && this.mMainTabViews != null && this.mMainTabViews.length > 0) {
                    this.mPageDragging = false;
                    float width3 = this.mRootContainer.getWidth() > 0 ? this.mRootContainer.getWidth() : getResources().getDisplayMetrics().widthPixels;
                    float x5 = motionEvent.getX() - this.mPageDragStartX;
                    int length3 = this.mMainTabViews.length;
                    int iMax3 = Math.max(0, Math.min(length3 - 1, this.mMainTabIndex));
                    if (actionMasked == 1) {
                        if ((x5 < (-width3) * 0.25f || (x5 < (-dp(20.0f)) && xVelocity < -280.0f)) && iMax3 + 1 < length3) {
                            iMax3++;
                        } else if ((x5 > 0.25f * width3 || (x5 > dp(20.0f) && xVelocity > 280.0f)) && iMax3 - 1 >= 0) {
                            iMax3--;
                        }
                    }
                    long jRound = Math.round(330.0f - (Math.min(1.0f, Math.abs(xVelocity) / 2800.0f) * 90.0f));
                    this.mSettlingFromDrag = true;
                    settleMainPageTo(iMax3, jRound);
                    this.mFloatingBottomBar.setSelectedIndex(iMax3, true);
                    this.mSettlingFromDrag = false;
                    return true;
                }
                if (this.mPageDragging && this.mCurrentView == VIEW_TWEAKS_WEBUI && this.mTweaksTabViews != null && this.mTweaksTabViews.length > 0) {
                    this.mPageDragging = false;
                    float width4 = this.mRootContainer.getWidth() > 0 ? this.mRootContainer.getWidth() : getResources().getDisplayMetrics().widthPixels;
                    float x6 = motionEvent.getX() - this.mPageDragStartX;
                    int length4 = this.mTweaksTabViews.length;
                    int iMax4 = Math.max(0, Math.min(length4 - 1, this.mTweaksTabIndex));
                    if (actionMasked == 1) {
                        if ((x6 < (-width4) * 0.25f || (x6 < (-dp(20.0f)) && xVelocity < -280.0f)) && iMax4 + 1 < length4) {
                            iMax4++;
                        } else if ((x6 > 0.25f * width4 || (x6 > dp(20.0f) && xVelocity > 280.0f)) && iMax4 - 1 >= 0) {
                            iMax4--;
                        }
                    }
                    long jRound2 = Math.round(330.0f - (Math.min(1.0f, Math.abs(xVelocity) / 2800.0f) * 90.0f));
                    this.mSettlingFromDrag = true;
                    settleTweaksPageTo(iMax4, jRound2);
                    this.mFloatingBottomBar.setSelectedIndex(iMax4, true);
                    this.mSettlingFromDrag = false;
                    return true;
                }
                if (this.mSwipeConsumed) {
                    this.mSwipeConsumed = false;
                    return true;
                }
            }
        } else {
            this.mSwipeTracking = false;
            this.mSwipeConsumed = false;
            this.mPageDragging = false;
            if (this.mSwipeVelocityTracker != null) {
                this.mSwipeVelocityTracker.recycle();
                this.mSwipeVelocityTracker = null;
            }
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    public int dp(float f) {
        return (int) TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void attachPressScaleAnimation(View view) {
        view.setHapticFeedbackEnabled(sAppHaptics);
        view.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.SettingsActivity.36
            private float downRawX;
            private float downRawY;

            private float softCurve(float f, float f2, float f3) {
                if (f2 <= 0.0f || f == 0.0f) {
                    return 0.0f;
                }
                float fAbs = Math.abs(f);
                float f4 = (fAbs / (fAbs + f3)) * f2;
                return f <= 0.0f ? -f4 : f4;
            }

            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                if (!view2.isEnabled()) {
                    return false;
                }
                switch (motionEvent.getActionMasked()) {
                    case 0:
                        this.downRawX = motionEvent.getRawX();
                        this.downRawY = motionEvent.getRawY();
                        view2.animate().cancel();
                        view2.animate().scaleX(0.955f).scaleY(0.955f).setDuration(175L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                        return false;
                    case 1:
                    case 3:
                        view2.animate().cancel();
                        view2.animate().scaleX(1.0f).scaleY(1.0f).translationX(0.0f).translationY(0.0f).setDuration(720L).setInterpolator(new TimeInterpolator() { // from class: dev.openklimt.SettingsActivity.36.1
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
                        }).start();
                        return false;
                    case 2:
                        float rawX = motionEvent.getRawX() - this.downRawX;
                        float rawY = motionEvent.getRawY() - this.downRawY;
                        float fDp = SettingsActivity.this.dp(96.0f);
                        float fAbs = Math.abs(softCurve(rawX, 0.088f, fDp));
                        float fAbs2 = Math.abs(softCurve(rawY, 0.088f, fDp));
                        float fSoftCurve = softCurve(rawX, SettingsActivity.this.dp(5.5f), fDp);
                        float fSoftCurve2 = softCurve(rawY, SettingsActivity.this.dp(5.5f), fDp);
                        view2.animate().cancel();
                        view2.setScaleX(0.955f * ((1.0f + fAbs) / ((fAbs2 * 0.78f) + 1.0f)));
                        view2.setScaleY(0.955f * ((fAbs2 + 1.0f) / ((fAbs * 0.78f) + 1.0f)));
                        view2.setTranslationX(fSoftCurve);
                        view2.setTranslationY(fSoftCurve2);
                        return false;
                    default:
                        return false;
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateAccordion(final View view, boolean z) {
        if (z) {
            if (view.getVisibility() != 0 || view.getAlpha() != 1.0f || view.getLayoutParams().height != -2) {
                view.setVisibility(0);
                view.setAlpha(0.0f);
                int width = ((View) view.getParent()).getWidth();
                if (width <= 0) {
                    width = getResources().getDisplayMetrics().widthPixels - dp(36.0f);
                }
                view.measure(View.MeasureSpec.makeMeasureSpec(width, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
                final int measuredHeight = view.getMeasuredHeight();
                view.getLayoutParams().height = 0;
                view.setTranslationY(-dp(14.0f));
                view.setScaleX(0.965f);
                view.setScaleY(0.965f);
                view.requestLayout();
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                valueAnimatorOfFloat.setDuration(340L);
                valueAnimatorOfFloat.setInterpolator(getEmphasizedInterpolator());
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.37
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        view.getLayoutParams().height = (int) (measuredHeight * fFloatValue);
                        view.setAlpha(Math.min(1.0f, 1.15f * fFloatValue));
                        view.setTranslationY((-SettingsActivity.this.dp(14.0f)) * (1.0f - fFloatValue));
                        float f = (fFloatValue * 0.035f) + 0.965f;
                        view.setScaleX(f);
                        view.setScaleY(f);
                        view.requestLayout();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.38
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        view.getLayoutParams().height = -2;
                        view.setAlpha(1.0f);
                        view.setTranslationY(0.0f);
                        view.setScaleX(1.0f);
                        view.setScaleY(1.0f);
                        view.requestLayout();
                    }
                });
                valueAnimatorOfFloat.start();
                return;
            }
            return;
        }
        if (view.getVisibility() != VIEW_SEARCH_BAR) {
            final int height = view.getHeight();
            if (height <= 0) {
                view.setVisibility(VIEW_SEARCH_BAR);
                return;
            }
            ValueAnimator valueAnimatorOfFloat2 = ValueAnimator.ofFloat(1.0f, 0.0f);
            valueAnimatorOfFloat2.setDuration(270L);
            valueAnimatorOfFloat2.setInterpolator(getSpringInterpolator());
            valueAnimatorOfFloat2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.39
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    view.getLayoutParams().height = (int) (height * fFloatValue);
                    view.setAlpha(fFloatValue);
                    view.setTranslationY((-SettingsActivity.this.dp(12.0f)) * (1.0f - fFloatValue));
                    float f = (fFloatValue * 0.035f) + 0.965f;
                    view.setScaleX(f);
                    view.setScaleY(f);
                    view.requestLayout();
                }
            });
            valueAnimatorOfFloat2.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.40
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    view.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                    view.getLayoutParams().height = -2;
                    view.setAlpha(1.0f);
                    view.setTranslationY(0.0f);
                    view.setScaleX(1.0f);
                    view.setScaleY(1.0f);
                }
            });
            valueAnimatorOfFloat2.start();
        }
    }

    private class SpringScrollView extends ScrollView {
        private boolean mAllowShortOverscroll;
        private int mFlingDir;
        private boolean mIsBeingDragged;
        private float mLastY;
        private float mOverScrollDistance;
        private float mScrollWaveLag;
        private final OverScroller mScroller;
        private ValueAnimator mSpringBackAnimator;
        private final Runnable mWaveDecayRunnable;

        public void setAllowShortOverscroll(boolean z) {
            this.mAllowShortOverscroll = z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyVerticalChildSlide(View view, float f, float f2) {
            if (view != null) {
                view.setTranslationY(f);
                if (view instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) view;
                    int childCount = viewGroup.getChildCount();
                    boolean z = Math.abs(f) < 0.1f && Math.abs(f2) < 0.1f;
                    for (int i = 0; i < childCount; i++) {
                        View childAt = viewGroup.getChildAt(i);
                        if (childAt != null && childAt.getVisibility() == 0 && !(childAt instanceof ColorOsPillButton)) {
                            if (z) {
                                childAt.setTranslationY(0.0f);
                            } else {
                                childAt.setTranslationY(((f2 >= 0.0f ? Math.min(i, SettingsActivity.VIEW_AUDIO) : Math.min((childCount - 1) - i, SettingsActivity.VIEW_AUDIO)) * f2 * 0.1f) + ((f >= 0.0f ? Math.min(i, SettingsActivity.VIEW_SEARCH_BAR) : Math.min((childCount - 1) - i, SettingsActivity.VIEW_SEARCH_BAR)) * 0.055f * f));
                            }
                        }
                    }
                }
            }
        }

        @Override // android.view.View
        protected void onScrollChanged(int i, int i2, int i3, int i4) {
            super.onScrollChanged(i, i2, i3, i4);
            float f = i4 - i2;
            this.mScrollWaveLag = (Math.max(-SettingsActivity.this.dp(28.0f), Math.min(SettingsActivity.this.dp(28.0f), f * Math.min(1.0f, Math.abs(f) / SettingsActivity.this.dp(18.0f)))) * 0.45f) + (this.mScrollWaveLag * 0.55f);
            View contentChild = getContentChild();
            if (contentChild != null) {
                applyVerticalChildSlide(contentChild, contentChild.getTranslationY(), this.mScrollWaveLag);
            }
            removeCallbacks(this.mWaveDecayRunnable);
            if (Build.VERSION.SDK_INT >= 16) {
                postOnAnimation(this.mWaveDecayRunnable);
            } else {
                postDelayed(this.mWaveDecayRunnable, 16L);
            }
        }

        public SpringScrollView(Context context) {
            super(context);
            this.mOverScrollDistance = 0.0f;
            this.mScrollWaveLag = 0.0f;
            this.mIsBeingDragged = false;
            this.mFlingDir = 0;
            this.mAllowShortOverscroll = false;
            this.mWaveDecayRunnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.SpringScrollView.1
                @Override // java.lang.Runnable
                public void run() {
                    View contentChild = SpringScrollView.this.getContentChild();
                    if (contentChild == null) {
                        SpringScrollView.this.mScrollWaveLag = 0.0f;
                        return;
                    }
                    SpringScrollView.this.mScrollWaveLag *= 0.78f;
                    if (Math.abs(SpringScrollView.this.mScrollWaveLag) < 0.25f) {
                        SpringScrollView.this.mScrollWaveLag = 0.0f;
                        SpringScrollView.this.applyVerticalChildSlide(contentChild, contentChild.getTranslationY(), 0.0f);
                        return;
                    }
                    SpringScrollView.this.applyVerticalChildSlide(contentChild, contentChild.getTranslationY(), SpringScrollView.this.mScrollWaveLag);
                    if (Build.VERSION.SDK_INT >= 16) {
                        SpringScrollView.this.postOnAnimation(this);
                    } else {
                        SpringScrollView.this.postDelayed(this, 16L);
                    }
                }
            };
            super.setOverScrollMode(2);
            setClipChildren(false);
            setClipToPadding(false);
            this.mScroller = new OverScroller(context);
            this.mScroller.setFriction(ViewConfiguration.getScrollFriction() * 0.68f);
            if (Build.VERSION.SDK_INT >= 11) {
                setMotionEventSplittingEnabled(false);
            }
            SettingsActivity.request120Fps(this);
        }

        @Override // android.view.View
        public void setOverScrollMode(int i) {
            super.setOverScrollMode(2);
        }

        @Override // android.widget.ScrollView, android.widget.FrameLayout, android.view.ViewGroup
        public boolean shouldDelayChildPressedState() {
            return false;
        }

        @Override // android.view.View
        public boolean hasOverlappingRendering() {
            return false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public View getContentChild() {
            if (getChildCount() > 0) {
                return getChildAt(0);
            }
            return null;
        }

        private int getMaxScrollY() {
            View contentChild = getContentChild();
            if (contentChild == null) {
                return 0;
            }
            return Math.max(0, contentChild.getHeight() - ((getHeight() - getPaddingTop()) - getPaddingBottom()));
        }

        private boolean isAtTop() {
            return getScrollY() <= 0;
        }

        private boolean isAtBottom() {
            return getScrollY() >= getMaxScrollY();
        }

        private void cancelSpringBack() {
            if (this.mSpringBackAnimator != null && this.mSpringBackAnimator.isRunning()) {
                this.mSpringBackAnimator.cancel();
            }
        }

        private Interpolator getSmoothSettleInterpolator() {
            return Build.VERSION.SDK_INT >= 21 ? new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f) : new DecelerateInterpolator(2.2f);
        }

        private void animateSpringBack(final View view, float f, long j) {
            cancelSpringBack();
            this.mOverScrollDistance = 0.0f;
            this.mSpringBackAnimator = ValueAnimator.ofFloat(f, 0.0f);
            this.mSpringBackAnimator.setDuration(j);
            this.mSpringBackAnimator.setInterpolator(getSmoothSettleInterpolator());
            this.mSpringBackAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.SpringScrollView.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    SpringScrollView.this.applyVerticalChildSlide(view, ((Float) valueAnimator.getAnimatedValue()).floatValue(), SpringScrollView.this.mScrollWaveLag);
                }
            });
            this.mSpringBackAnimator.start();
        }

        private void playSmoothEdgeGlide(final float f) {
            final View contentChild = getContentChild();
            if (contentChild != null && Math.abs(f) >= 40.0f) {
                cancelSpringBack();
                this.mOverScrollDistance = 0.0f;
                final float fMin = Math.min(0.065f, (SettingsActivity.this.dp(24.0f) * 2.71828f) / Math.max(1.0f, Math.abs(f)));
                final float f2 = fMin * 5.0f;
                long jMax = Math.max(180L, Math.round(1000.0f * f2));
                this.mSpringBackAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
                this.mSpringBackAnimator.setDuration(jMax);
                this.mSpringBackAnimator.setInterpolator(new LinearInterpolator());
                this.mSpringBackAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.SpringScrollView.3
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        float f3 = f2 * fFloatValue;
                        float fExp = ((float) Math.exp((-f3) / fMin)) * f * f3;
                        if (fFloatValue > 0.82f) {
                            fExp *= Math.max(0.0f, 1.0f - ((fFloatValue - 0.82f) / 0.18f));
                        }
                        SpringScrollView.this.applyVerticalChildSlide(contentChild, fExp, SpringScrollView.this.mScrollWaveLag);
                    }
                });
                this.mSpringBackAnimator.start();
            }
        }

        @Override // android.widget.ScrollView
        public void fling(int i) {
            if (getChildCount() > 0) {
                cancelSpringBack();
                this.mOverScrollDistance = 0.0f;
                int maxScrollY = getMaxScrollY();
                int scrollY = getScrollY();
                if (scrollY <= 0 && i < 0) {
                    playSmoothEdgeGlide((-i) * 0.5f);
                    return;
                }
                if (scrollY >= maxScrollY && i > 0) {
                    playSmoothEdgeGlide((-i) * 0.5f);
                    return;
                }
                this.mScroller.fling(getScrollX(), scrollY, 0, i, 0, 0, -SettingsActivity.this.dp(40.0f), maxScrollY + SettingsActivity.this.dp(40.0f));
                if (Build.VERSION.SDK_INT >= 16) {
                    postInvalidateOnAnimation();
                } else {
                    invalidate();
                }
            }
        }

        @Override // android.widget.ScrollView, android.view.View
        public void computeScroll() {
            if (this.mScroller.computeScrollOffset()) {
                int currY = this.mScroller.getCurrY();
                int maxScrollY = getMaxScrollY();
                if (currY < 0) {
                    float currVelocity = this.mScroller.getCurrVelocity();
                    this.mScroller.abortAnimation();
                    if (getScrollY() != 0) {
                        scrollTo(getScrollX(), 0);
                    }
                    playSmoothEdgeGlide(currVelocity);
                    return;
                }
                if (currY > maxScrollY) {
                    float currVelocity2 = this.mScroller.getCurrVelocity();
                    this.mScroller.abortAnimation();
                    if (getScrollY() != maxScrollY) {
                        scrollTo(getScrollX(), maxScrollY);
                    }
                    playSmoothEdgeGlide(-currVelocity2);
                    return;
                }
                if (getScrollY() != currY) {
                    scrollTo(getScrollX(), currY);
                }
                awakenScrollBars();
                if (Build.VERSION.SDK_INT >= 16) {
                    postInvalidateOnAnimation();
                    return;
                } else {
                    invalidate();
                    return;
                }
            }
            super.computeScroll();
        }

        @Override // android.widget.ScrollView, android.view.ViewGroup
        public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                this.mLastY = motionEvent.getRawY();
                this.mIsBeingDragged = false;
                if (!this.mScroller.isFinished()) {
                    this.mScroller.abortAnimation();
                }
                cancelSpringBack();
                View contentChild = getContentChild();
                if (contentChild != null) {
                    this.mOverScrollDistance = contentChild.getTranslationY();
                }
            } else if (actionMasked == 2 && this.mAllowShortOverscroll) {
                float rawY = motionEvent.getRawY() - this.mLastY;
                if (Math.abs(rawY) > ViewConfiguration.get(getContext()).getScaledTouchSlop() && ((isAtTop() && rawY > 0.0f) || (isAtBottom() && rawY < 0.0f))) {
                    this.mLastY = motionEvent.getRawY();
                    this.mIsBeingDragged = true;
                    return true;
                }
            }
            return super.onInterceptTouchEvent(motionEvent);
        }

        @Override // android.widget.ScrollView, android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            View contentChild = getContentChild();
            if (contentChild == null) {
                return super.onTouchEvent(motionEvent);
            }
            switch (motionEvent.getActionMasked()) {
                case 0:
                    this.mLastY = motionEvent.getRawY();
                    if (!this.mScroller.isFinished()) {
                        this.mScroller.abortAnimation();
                    }
                    cancelSpringBack();
                    this.mOverScrollDistance = contentChild.getTranslationY();
                    break;
                case 1:
                case 3:
                    if (Math.abs(this.mOverScrollDistance) > 0.5f) {
                        animateSpringBack(contentChild, this.mOverScrollDistance, 540L);
                        this.mIsBeingDragged = false;
                        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                        motionEventObtain.setAction(3);
                        super.onTouchEvent(motionEventObtain);
                        motionEventObtain.recycle();
                        return true;
                    }
                    this.mIsBeingDragged = false;
                    break;
                case 2:
                    float rawY = motionEvent.getRawY();
                    float f = rawY - this.mLastY;
                    this.mLastY = rawY;
                    if ((isAtTop() && f > 0.0f && this.mOverScrollDistance >= 0.0f) || ((isAtBottom() && f < 0.0f && this.mOverScrollDistance <= 0.0f) || Math.abs(this.mOverScrollDistance) > 0.5f)) {
                        float fAbs = ((1.0f / ((Math.abs(this.mOverScrollDistance) / SettingsActivity.this.dp(240.0f)) + 1.0f)) * f * 0.42f) + this.mOverScrollDistance;
                        if ((this.mOverScrollDistance > 0.0f && fAbs <= 0.0f) || (this.mOverScrollDistance < 0.0f && fAbs >= 0.0f)) {
                            this.mOverScrollDistance = 0.0f;
                            applyVerticalChildSlide(contentChild, 0.0f, this.mScrollWaveLag);
                        } else {
                            this.mOverScrollDistance = fAbs;
                            applyVerticalChildSlide(contentChild, this.mOverScrollDistance, this.mScrollWaveLag);
                            this.mIsBeingDragged = true;
                            if (Math.abs(this.mOverScrollDistance) > 0.5f) {
                                return true;
                            }
                        }
                    }
                    break;
            }
            return super.onTouchEvent(motionEvent);
        }
    }

    private class MiuixSwitch extends View {
        private ValueAnimator animator;
        private float dragStartProgress;
        private float dragStartX;
        private boolean isChecked;
        private boolean isDraggingThumb;
        private float progress;
        private final Paint thumbPaint;
        private final RectF thumbRect;
        private final Paint trackPaint;
        private final RectF trackRect;

        public MiuixSwitch(Context context, boolean z) {
            super(context);
            this.trackPaint = new Paint(1);
            this.thumbPaint = new Paint(1);
            this.trackRect = new RectF();
            this.thumbRect = new RectF();
            this.isChecked = z;
            this.progress = z ? 1.0f : 0.0f;
            this.thumbPaint.setColor(-1);
            this.thumbPaint.setShadowLayer(SettingsActivity.this.dp(2.5f), 0.0f, SettingsActivity.this.dp(1.2f), 855638016);
        }

        public boolean isChecked() {
            return this.isChecked;
        }

        private void animateProgressTo(float f) {
            if (this.animator != null && this.animator.isRunning()) {
                this.animator.cancel();
            }
            this.animator = ValueAnimator.ofFloat(this.progress, f);
            this.animator.setDuration(260L);
            this.animator.setInterpolator(new OvershootInterpolator(1.15f));
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.MiuixSwitch.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    MiuixSwitch.this.progress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    MiuixSwitch.this.invalidate();
                }
            });
            this.animator.start();
        }

        private void triggerToggleAction() {
            if (hasOnClickListeners()) {
                performClick();
            } else if ((getParent() instanceof View) && ((View) getParent()).hasOnClickListeners()) {
                ((View) getParent()).performClick();
            }
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (!isEnabled()) {
                return super.onTouchEvent(motionEvent);
            }
            switch (motionEvent.getActionMasked()) {
                case 0:
                    if (this.animator != null && this.animator.isRunning()) {
                        this.animator.cancel();
                    }
                    this.dragStartX = motionEvent.getX();
                    this.dragStartProgress = this.progress;
                    this.isDraggingThumb = false;
                    SettingsActivity.this.mActiveSlidingSwitch = this;
                    if (getParent() == null) {
                        return true;
                    }
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                case 1:
                case 3:
                    if (SettingsActivity.this.mActiveSlidingSwitch == this) {
                        SettingsActivity.this.mActiveSlidingSwitch = null;
                    }
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(false);
                    }
                    if (motionEvent.getActionMasked() == 1) {
                        if (this.isDraggingThumb) {
                            if ((this.progress >= 0.5f) != this.isChecked) {
                                triggerToggleAction();
                            } else {
                                animateProgressTo(this.isChecked ? 1.0f : 0.0f);
                            }
                        } else {
                            triggerToggleAction();
                        }
                    } else {
                        animateProgressTo(this.isChecked ? 1.0f : 0.0f);
                    }
                    this.isDraggingThumb = false;
                    return true;
                case 2:
                    float x = motionEvent.getX() - this.dragStartX;
                    if (!this.isDraggingThumb && Math.abs(x) > SettingsActivity.this.dp(4.0f)) {
                        this.isDraggingThumb = true;
                    }
                    if (!this.isDraggingThumb) {
                        return true;
                    }
                    this.progress = Math.max(0.0f, Math.min(1.0f, (x / Math.max(1.0f, getWidth() - getHeight())) + this.dragStartProgress));
                    invalidate();
                    return true;
                default:
                    return super.onTouchEvent(motionEvent);
            }
        }

        public void setChecked(boolean z, boolean z2) {
            if (this.isChecked != z) {
                this.isChecked = z;
                if (this.animator != null && this.animator.isRunning()) {
                    this.animator.cancel();
                }
                if (z2) {
                    float[] fArr = new float[2];
                    fArr[0] = this.progress;
                    fArr[1] = z ? 1.0f : 0.0f;
                    this.animator = ValueAnimator.ofFloat(fArr);
                    this.animator.setDuration(320L);
                    this.animator.setInterpolator(new OvershootInterpolator(1.25f));
                    this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.MiuixSwitch.2
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                            MiuixSwitch.this.progress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                            MiuixSwitch.this.invalidate();
                        }
                    });
                    this.animator.start();
                    return;
                }
                this.progress = z ? 1.0f : 0.0f;
                invalidate();
            }
        }

        private int blendColors(int i, int i2, float f) {
            float fMax = Math.max(0.0f, Math.min(1.0f, f));
            float f2 = 1.0f - fMax;
            return Color.rgb((int) ((Color.red(i) * f2) + (Color.red(i2) * fMax)), (int) ((Color.green(i) * f2) + (Color.green(i2) * fMax)), (int) ((fMax * Color.blue(i2)) + (f2 * Color.blue(i))));
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(SettingsActivity.this.dp(50.0f), SettingsActivity.this.dp(27.0f));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            float f = height / 2.0f;
            this.trackRect.set(0.0f, 0.0f, width, height);
            this.trackPaint.setColor(blendColors(SettingsActivity.COLOR_SWITCH_OFF, SettingsActivity.COLOR_COLOROS_BLUE, this.progress));
            canvas.drawRoundRect(this.trackRect, f, f, this.trackPaint);
            float fDp = SettingsActivity.this.dp(3.5f);
            float f2 = (height - (fDp * 2.0f)) / 2.0f;
            float f3 = fDp + f2;
            float f4 = ((((width - fDp) - f2) - f3) * this.progress) + f3;
            float f5 = height / 2.0f;
            float fSin = ((float) Math.sin(((double) Math.max(0.0f, Math.min(1.0f, this.progress))) * 3.141592653589793d)) * SettingsActivity.this.dp(3.6f);
            this.thumbRect.set((f4 - f2) - fSin, f5 - f2, f4 + f2 + fSin, f5 + f2);
            canvas.drawRoundRect(this.thumbRect, f2, f2, this.thumbPaint);
        }
    }

    private class MiuixRadioButton extends View {
        private ValueAnimator animator;
        private boolean isChecked;
        private final Paint paint;
        private float progress;

        public MiuixRadioButton(Context context, boolean z) {
            super(context);
            this.paint = new Paint(1);
            this.isChecked = z;
            this.progress = z ? 1.0f : 0.0f;
        }

        public boolean isChecked() {
            return this.isChecked;
        }

        public void setChecked(boolean z) {
            if (this.isChecked != z) {
                this.isChecked = z;
                if (this.animator != null && this.animator.isRunning()) {
                    this.animator.cancel();
                }
                float[] fArr = new float[2];
                fArr[0] = this.progress;
                fArr[1] = z ? 1.0f : 0.0f;
                this.animator = ValueAnimator.ofFloat(fArr);
                this.animator.setDuration(260L);
                this.animator.setInterpolator(new OvershootInterpolator(1.5f));
                this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.MiuixRadioButton.1
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        MiuixRadioButton.this.progress = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        MiuixRadioButton.this.invalidate();
                    }
                });
                this.animator.start();
            }
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(SettingsActivity.this.dp(22.0f), SettingsActivity.this.dp(22.0f));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth() / 2.0f;
            float height = getHeight() / 2.0f;
            float fDp = SettingsActivity.this.dp(10.0f);
            float fMax = Math.max(0.0f, Math.min(1.0f, this.progress));
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(SettingsActivity.this.dp(1.8f));
            this.paint.setColor(SettingsActivity.COLOR_SWITCH_OFF);
            canvas.drawCircle(width, height, fDp - SettingsActivity.this.dp(0.9f), this.paint);
            if (this.progress > 0.01f) {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(SettingsActivity.COLOR_COLOROS_BLUE);
                this.paint.setAlpha((int) (255.0f * fMax));
                canvas.drawCircle(width, height, fDp * Math.min(1.0f, this.progress), this.paint);
                this.paint.setColor(-1);
                this.paint.setAlpha((int) (fMax * 255.0f));
                canvas.drawCircle(width, height, SettingsActivity.this.dp(4.5f) * this.progress, this.paint);
            }
        }
    }

    private class PredictiveBackLayout extends FrameLayout {
        private final Path mClipPath;
        private final RectF mClipRect;
        private float mCornerRadius;
        private final float mEdgeZone;
        private boolean mIsDraggingEdge;
        private final Runnable mOnCloseAction;
        private Runnable mOnCloseStartAction;
        private float mStartX;
        private float mStartY;
        private final int mTouchSlop;

        public PredictiveBackLayout(Context context, Runnable runnable) {
            super(context);
            this.mIsDraggingEdge = false;
            this.mClipPath = new Path();
            this.mClipRect = new RectF();
            this.mCornerRadius = 0.0f;
            this.mOnCloseAction = runnable;
            this.mEdgeZone = SettingsActivity.this.dp(44.0f);
            this.mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            setBackgroundColor(SettingsActivity.COLOR_BG);
            if (Build.VERSION.SDK_INT >= 21) {
                setZ(200.0f);
                setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.SettingsActivity.PredictiveBackLayout.1
                    @Override // android.view.ViewOutlineProvider
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), PredictiveBackLayout.this.mCornerRadius);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateCornerOutline(float f) {
            this.mCornerRadius = f;
            if (Build.VERSION.SDK_INT >= 21) {
                setClipToOutline(this.mCornerRadius > 0.5f);
                invalidateOutline();
            } else {
                invalidate();
            }
        }

        public void setOnCloseStartAction(Runnable runnable) {
            this.mOnCloseStartAction = runnable;
        }

        public void playOpenAnimation() {
            int i = getResources().getDisplayMetrics().widthPixels;
            int i2 = getResources().getDisplayMetrics().heightPixels;
            setPivotX(i * 0.5f);
            setPivotY(i2 * 0.52f);
            setScaleX(0.86f);
            setScaleY(0.86f);
            setTranslationY(SettingsActivity.this.dp(34.0f));
            setAlpha(0.0f);
            updateCornerOutline(0.0f);
            animate().scaleX(1.0f).scaleY(1.0f).translationY(0.0f).alpha(1.0f).setDuration(380L).setInterpolator(SettingsActivity.this.getEmphasizedInterpolator()).start();
        }

        public void closeWithAnimation() {
            if (this.mOnCloseStartAction != null) {
                Runnable runnable = this.mOnCloseStartAction;
                this.mOnCloseStartAction = null;
                runnable.run();
            }
            if (SettingsActivity.this.mMainAuroraBg != null) {
                SettingsActivity.this.mMainAuroraBg.setPaused(false);
            }
            if (SettingsActivity.this.mMainScrollView != null) {
                SettingsActivity.this.mMainScrollView.setVisibility(0);
                SettingsActivity.this.mMainScrollView.animate().scaleX(1.0f).scaleY(1.0f).translationY(0.0f).alpha(1.0f).setDuration(260L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                ColorOsGlassBackgroundView.refreshPanelsIn(SettingsActivity.this.mMainScrollView);
            }
            if (SettingsActivity.this.mAboutScrollView != null) {
                ColorOsGlassBackgroundView.refreshPanelsIn(SettingsActivity.this.mAboutScrollView);
            }
            int width = getWidth();
            int height = getHeight();
            if (width <= 0) {
                width = getResources().getDisplayMetrics().widthPixels;
            }
            if (height <= 0) {
                height = getResources().getDisplayMetrics().heightPixels;
            }
            setPivotX(width * 0.5f);
            setPivotY(height * 0.52f);
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mCornerRadius, SettingsActivity.this.dp(32.0f));
            valueAnimatorOfFloat.setDuration(290L);
            valueAnimatorOfFloat.setInterpolator(SettingsActivity.this.getSpringInterpolator());
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.PredictiveBackLayout.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    PredictiveBackLayout.this.updateCornerOutline(((Float) valueAnimator.getAnimatedValue()).floatValue());
                }
            });
            valueAnimatorOfFloat.start();
            animate().scaleX(0.84f).scaleY(0.84f).translationY(SettingsActivity.this.dp(32.0f)).alpha(0.0f).setDuration(290L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.PredictiveBackLayout.3
                @Override // java.lang.Runnable
                public void run() {
                    if (PredictiveBackLayout.this.mOnCloseAction != null) {
                        PredictiveBackLayout.this.mOnCloseAction.run();
                    }
                }
            }).start();
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (SettingsActivity.this.mMainAuroraBg != null) {
                SettingsActivity.this.mMainAuroraBg.setPaused(false);
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void dispatchDraw(Canvas canvas) {
            if (Build.VERSION.SDK_INT < 21 && this.mCornerRadius > 0.5f) {
                int iSave = canvas.save();
                this.mClipRect.set(0.0f, 0.0f, getWidth(), getHeight());
                this.mClipPath.reset();
                this.mClipPath.addRoundRect(this.mClipRect, this.mCornerRadius, this.mCornerRadius, Path.Direction.CW);
                canvas.clipPath(this.mClipPath);
                super.dispatchDraw(canvas);
                canvas.restoreToCount(iSave);
                return;
            }
            super.dispatchDraw(canvas);
        }

        @Override // android.view.ViewGroup
        public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
            switch (motionEvent.getActionMasked()) {
                case 0:
                    this.mStartX = motionEvent.getRawX();
                    this.mStartY = motionEvent.getRawY();
                    this.mIsDraggingEdge = this.mStartX <= this.mEdgeZone;
                    break;
                case 1:
                case 3:
                    this.mIsDraggingEdge = false;
                    break;
                case 2:
                    if (this.mIsDraggingEdge) {
                        float rawX = motionEvent.getRawX() - this.mStartX;
                        float fAbs = Math.abs(motionEvent.getRawY() - this.mStartY);
                        if (rawX > this.mTouchSlop && rawX > fAbs * 1.25f) {
                            if (getParent() == null) {
                                return true;
                            }
                            getParent().requestDisallowInterceptTouchEvent(true);
                            return true;
                        }
                    }
                    break;
            }
            return super.onInterceptTouchEvent(motionEvent);
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (!this.mIsDraggingEdge) {
                return super.onTouchEvent(motionEvent);
            }
            int width = getWidth();
            if (width <= 0) {
                width = getResources().getDisplayMetrics().widthPixels;
            }
            switch (motionEvent.getActionMasked()) {
                case 1:
                    if (motionEvent.getRawX() - this.mStartX <= width * 0.22f) {
                        if (SettingsActivity.this.mMainScrollView != null) {
                            SettingsActivity.this.mMainScrollView.animate().scaleX(1.0f).scaleY(1.0f).translationY(0.0f).setDuration(260L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                        }
                        animate().translationX(0.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(260L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                        this.mCornerRadius = 0.0f;
                        invalidate();
                    } else {
                        closeWithAnimation();
                    }
                    this.mIsDraggingEdge = false;
                    return true;
                case 2:
                    float fMax = Math.max(0.0f, motionEvent.getRawX() - this.mStartX);
                    float rawY = (motionEvent.getRawY() - this.mStartY) * 0.18f;
                    float fMin = Math.min(1.0f, fMax / width);
                    setTranslationX(fMax * 0.58f);
                    setTranslationY(rawY);
                    float f = 1.0f - (0.16f * fMin);
                    setScaleX(f);
                    setScaleY(f);
                    setAlpha(1.0f - (0.35f * fMin));
                    this.mCornerRadius = SettingsActivity.this.dp(32.0f) * Math.min(1.0f, 2.0f * fMin);
                    if (SettingsActivity.this.mMainScrollView != null) {
                        SettingsActivity.this.mMainScrollView.setScaleX((0.05f * fMin) + 0.95f);
                        SettingsActivity.this.mMainScrollView.setScaleY((0.05f * fMin) + 0.95f);
                        SettingsActivity.this.mMainScrollView.setTranslationY((1.0f - fMin) * (-SettingsActivity.this.dp(8.0f)));
                    }
                    invalidate();
                    return true;
                case 3:
                    if (SettingsActivity.this.mMainScrollView != null) {
                        SettingsActivity.this.mMainScrollView.setScaleX(1.0f);
                        SettingsActivity.this.mMainScrollView.setScaleY(1.0f);
                        SettingsActivity.this.mMainScrollView.setTranslationY(0.0f);
                    }
                    animate().translationX(0.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(220L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                    this.mCornerRadius = 0.0f;
                    invalidate();
                    this.mIsDraggingEdge = false;
                    return true;
                default:
                    return super.onTouchEvent(motionEvent);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public SharedPreferences getModulePrefs() {
        try {
            return getSharedPreferences(PREF_NAME, 1);
        } catch (Throwable th) {
            return getSharedPreferences(PREF_NAME, 0);
        }
    }

    public void fixPermissions() {
        try {
            File file = new File(getApplicationInfo().dataDir);
            file.setExecutable(true, false);
            file.setReadable(true, false);
            File file2 = new File(file, "shared_prefs");
            if (file2.exists()) {
                file2.setExecutable(true, false);
                file2.setReadable(true, false);
                File file3 = new File(file2, "klimt_camera_prefs.xml");
                if (file3.exists()) {
                    file3.setReadable(true, false);
                }
            }
        } catch (Throwable th) {
        }
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.41
            @Override // java.lang.Runnable
            public void run() {
                try {
                    String packageName = SettingsActivity.this.getPackageName();
                    Runtime.getRuntime().exec(new String[]{"su", "-c", "chmod 755 /data/data/" + packageName + " /data/data/" + packageName + "/shared_prefs /data/user/0/" + packageName + " /data/user/0/" + packageName + "/shared_prefs 2>/dev/null; chmod 666 /data/data/" + packageName + "/shared_prefs/* /data/user/0/" + packageName + "/shared_prefs/* 2>/dev/null; mkdir -p /data/user/0/dev.openklimt/shared_prefs 2>/dev/null; cp -f /data/user/0/" + packageName + "/shared_prefs/klimt_camera_prefs.xml /data/user/0/dev.openklimt/shared_prefs/klimt_camera_prefs.xml 2>/dev/null; chmod 755 /data/user/0/dev.openklimt /data/user/0/dev.openklimt/shared_prefs 2>/dev/null; chmod 666 /data/user/0/dev.openklimt/shared_prefs/klimt_camera_prefs.xml 2>/dev/null; CAM_UID=$(stat -c '%u' /data/user/0/com.android.camera 2>/dev/null || echo 10187); mkdir -p /data/user/0/com.android.camera/shared_prefs 2>/dev/null; cp -f /data/user/0/" + packageName + "/shared_prefs/klimt_camera_prefs.xml /data/user/0/com.android.camera/shared_prefs/klimt_camera_prefs.xml 2>/dev/null; chown $CAM_UID:$CAM_UID /data/user/0/com.android.camera/shared_prefs/klimt_camera_prefs.xml 2>/dev/null; chmod 666 /data/user/0/com.android.camera/shared_prefs/klimt_camera_prefs.xml 2>/dev/null; chmod 777 /data/vendor/camera 2>/dev/null; chmod -R 777 /data/vendor/camera/watermarks 2>/dev/null; cp -rf /data/user/0/com.android.camera/files/watermarks/* /data/vendor/camera/watermarks/ 2>/dev/null; chmod -R 777 /data/vendor/camera/watermarks 2>/dev/null"}).waitFor();
                } catch (Throwable th2) {
                }
            }
        }).start();
    }

    private GradientDrawable createMiuixCardDrawable(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(24.0f));
        gradientDrawable.setStroke(Math.max(1, dp(0.6f)), COLOR_CARD_STROKE);
        return gradientDrawable;
    }

    private StateListDrawable createInteractiveCardBackground() {
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, createMiuixCardDrawable(COLOR_CARD_PRESSED));
        stateListDrawable.addState(new int[0], createMiuixCardDrawable(COLOR_CARD));
        return stateListDrawable;
    }

    private StateListDrawable createGroupedRowBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(385875967);
        gradientDrawable.setCornerRadius(dp(24.0f));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(0);
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable);
        stateListDrawable.addState(new int[0], gradientDrawable2);
        return stateListDrawable;
    }

    private StateListDrawable createMiuixButtonBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(COLOR_COLOROS_BLUE);
        gradientDrawable.setCornerRadius(dp(20.0f));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(COLOR_COLOROS_PRIMARY_PRESSED);
        gradientDrawable2.setCornerRadius(dp(20.0f));
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable2);
        stateListDrawable.addState(new int[0], gradientDrawable);
        return stateListDrawable;
    }

    private StateListDrawable createCustomButtonBackground(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(20.0f));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(i2);
        gradientDrawable2.setCornerRadius(dp(20.0f));
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable2);
        stateListDrawable.addState(new int[0], gradientDrawable);
        return stateListDrawable;
    }

    private StateListDrawable createOutlinedButtonBackground(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(20.0f));
        gradientDrawable.setStroke(dp(1.5f), i3);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(i2);
        gradientDrawable2.setCornerRadius(dp(20.0f));
        gradientDrawable2.setStroke(dp(1.5f), i3);
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable2);
        stateListDrawable.addState(new int[0], gradientDrawable);
        return stateListDrawable;
    }

    private GradientDrawable createBadgeBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(COLOR_COLOROS_BG_TINT);
        gradientDrawable.setCornerRadius(dp(10.0f));
        gradientDrawable.setStroke(dp(1.0f), Color.parseColor("#4D007AFF"));
        return gradientDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public GradientDrawable createGreenBadgeBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#1A34C759"));
        gradientDrawable.setCornerRadius(dp(10.0f));
        gradientDrawable.setStroke(dp(1.0f), Color.parseColor("#4D34C759"));
        return gradientDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public GradientDrawable createRedBadgeBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#1AFF3B30"));
        gradientDrawable.setCornerRadius(dp(10.0f));
        gradientDrawable.setStroke(dp(1.0f), Color.parseColor("#4DFF3B30"));
        return gradientDrawable;
    }

    private StateListDrawable createMiuixDarkBlueButtonBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#22007AFF"));
        gradientDrawable.setCornerRadius(dp(22.0f));
        gradientDrawable.setStroke(Math.max(1, dp(0.75f)), Color.parseColor("#45007AFF"));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(Color.parseColor("#36007AFF"));
        gradientDrawable2.setCornerRadius(dp(22.0f));
        gradientDrawable2.setStroke(Math.max(1, dp(0.75f)), Color.parseColor("#66007AFF"));
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable2);
        stateListDrawable.addState(new int[0], gradientDrawable);
        return stateListDrawable;
    }

    private StateListDrawable createMiuixDarkRedButtonBackground() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#22FF3B30"));
        gradientDrawable.setCornerRadius(dp(22.0f));
        gradientDrawable.setStroke(Math.max(1, dp(0.75f)), Color.parseColor("#45FF3B30"));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(Color.parseColor("#36FF3B30"));
        gradientDrawable2.setCornerRadius(dp(22.0f));
        gradientDrawable2.setStroke(Math.max(1, dp(0.75f)), Color.parseColor("#66FF3B30"));
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable2);
        stateListDrawable.addState(new int[0], gradientDrawable);
        return stateListDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View createDivider() {
        View view = new View(this);
        view.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(0.8f));
        layoutParams.leftMargin = dp(20.0f);
        layoutParams.rightMargin = dp(20.0f);
        view.setLayoutParams(layoutParams);
        return view;
    }

    private class ColorOsDotThumbDrawable extends Drawable {
        private final Paint dotPaint = new Paint(1);
        private final Paint glowPaint = new Paint(1);
        private float scale = 1.0f;
        private ValueAnimator scaleAnimator;

        public ColorOsDotThumbDrawable() {
            this.dotPaint.setColor(-1);
            this.glowPaint.setColor(Color.parseColor("#33007AFF"));
        }

        public void setRaised(boolean z) {
            if (this.scaleAnimator != null) {
                this.scaleAnimator.cancel();
            }
            this.scaleAnimator = ValueAnimator.ofFloat(this.scale, z ? 1.45f : 1.0f);
            this.scaleAnimator.setDuration(z ? 180L : 220L);
            this.scaleAnimator.setInterpolator(SettingsActivity.this.getSpringInterpolator());
            this.scaleAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.ColorOsDotThumbDrawable.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    ColorOsDotThumbDrawable.this.scale = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    ColorOsDotThumbDrawable.this.invalidateSelf();
                }
            });
            this.scaleAnimator.start();
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float fExactCenterX = bounds.exactCenterX();
            float fExactCenterY = bounds.exactCenterY();
            float fDp = SettingsActivity.this.dp(9.0f) * this.scale;
            if (this.scale > 1.05f) {
                canvas.drawCircle(fExactCenterX, fExactCenterY, (SettingsActivity.this.dp(3.5f) * ((this.scale - 1.0f) / 0.45f)) + fDp, this.glowPaint);
            }
            canvas.drawCircle(fExactCenterX, fExactCenterY, fDp, this.dotPaint);
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
            this.dotPaint.setAlpha(i);
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
            this.dotPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return SettingsActivity.this.dp(32.0f);
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return SettingsActivity.this.dp(32.0f);
        }
    }

    private void applyColorOsSeekBarStyling(SeekBar seekBar) {
        if (seekBar != null) {
            try {
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor(COLOR_SWITCH_OFF);
                gradientDrawable.setCornerRadius(dp(10.0f));
                GradientDrawable gradientDrawable2 = new GradientDrawable();
                gradientDrawable2.setColor(COLOR_COLOROS_BLUE);
                gradientDrawable2.setCornerRadius(dp(10.0f));
                LayerDrawable layerDrawable = new LayerDrawable(new Drawable[]{gradientDrawable, new ClipDrawable(gradientDrawable2, 3, 1)});
                layerDrawable.setId(0, android.R.id.background);
                layerDrawable.setId(1, android.R.id.progress);
                seekBar.setProgressDrawable(layerDrawable);
                seekBar.setThumb(new ColorOsDotThumbDrawable());
                seekBar.setSplitTrack(false);
            } catch (Throwable th) {
            }
        }
    }

    private View createTopBar(String str, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, dp(4.0f), 0, dp(24.0f));
        linearLayout.setClipChildren(false);
        linearLayout.setClipToPadding(false);
        ColorOsGlassButton colorOsGlassButton = new ColorOsGlassButton(this, 0, 21.0f, 22);
        colorOsGlassButton.setOnClickListener(onClickListener);
        int iDp = dp(42.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iDp, iDp);
        layoutParams.rightMargin = dp(14.0f);
        linearLayout.addView(colorOsGlassButton, layoutParams);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 20.5f);
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        linearLayout.addView(textView);
        return linearLayout;
    }

    private View createNavigationEntryRow(String str, String str2, TextView textView, String str3, final View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout.setBackground(createGroupedRowBackground());
        if (onClickListener != null) {
            linearLayout.setClickable(true);
            linearLayout.setFocusable(true);
            attachPressScaleAnimation(linearLayout);
        } else {
            linearLayout.setClickable(false);
            linearLayout.setFocusable(false);
            linearLayout.setEnabled(false);
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.rightMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(str);
        textView2.setTextSize(2, 16.5f);
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        linearLayout2.addView(textView2);
        if (str2 != null && !str2.isEmpty()) {
            TextView textView3 = new TextView(this);
            textView3.setText(str2);
            textView3.setTextSize(2, 13.0f);
            textView3.setTextColor(COLOR_TEXT_SECONDARY);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = dp(4.0f);
            linearLayout2.addView(textView3, layoutParams2);
        }
        if (textView != null) {
            if (str3 == null) {
                str3 = AppStrings.t(this, "Root access required");
            }
            textView.setText(str3);
            textView.setTextSize(2, 12.0f);
            textView.setTextColor(COLOR_TEXT_WARNING);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.topMargin = dp(4.0f);
            linearLayout2.addView(textView, layoutParams3);
        }
        final TextView textView4 = new TextView(this);
        textView4.setText("›");
        textView4.setTextSize(2, 22.0f);
        textView4.setTextColor(COLOR_SECTION_HEADER);
        textView4.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(textView4);
        if (onClickListener != null) {
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.42
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    textView4.animate().translationX(SettingsActivity.this.dp(4.0f)).setDuration(120L).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.42.1
                        @Override // java.lang.Runnable
                        public void run() {
                            textView4.animate().translationX(0.0f).setDuration(160L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                        }
                    }).start();
                    onClickListener.onClick(view);
                }
            });
        }
        return linearLayout;
    }

    public void unstickCamera() {
        fixPermissions();
        try {
            Intent intent = new Intent(ACTION_RESTART_CAMERA);
            intent.setPackage("com.android.camera");
            sendBroadcast(intent);
        } catch (Throwable th) {
        }
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.43
            @Override // java.lang.Runnable
            public void run() {
                Process processExec;
                BufferedReader bufferedReader;
                BufferedReader bufferedReader2;
                final boolean[] zArr = {true};
                try {
                    Log.i("OpenKlimt", "unstickCamera: Starting unstick process...");
                    File file = new File(SettingsActivity.this.getFilesDir(), "unstick.sh");
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(file);
                        fileOutputStream.write("#!/system/bin/sh\nset -x\n/system/bin/am force-stop com.android.camera\n/system/bin/killall -9 com.android.camera 2>/dev/null\nCAM_DIR=/data/user/0/com.android.camera\nCAM_UID=$(stat -c '%u' \"$CAM_DIR\" 2>/dev/null)\nCAM_CTX=$(ls -dZ \"$CAM_DIR\" 2>/dev/null | awk '{print $1}')\nfor f in \"$CAM_DIR\"/shared_prefs/camera_settings*.xml; do\n    [ -f \"$f\" ] || continue\n    sed -i 's|<string name=\"pref_camera_pro_video_quality\">.*</string>|<string name=\"pref_camera_pro_video_quality\">6,60</string>|g' \"$f\"\n    sed -i 's|<string name=\"pref_video_quality_key\">.*</string>|<string name=\"pref_video_quality_key\">6,60</string>|g' \"$f\"\n    sed -i 's|<string name=\"pref_camera_hsr_value_key\">.*</string>|<string name=\"pref_camera_hsr_value_key\">60</string>|g' \"$f\"\n    sed -i 's|<string name=\"pref_camera_hsr_value_key_u\">.*</string>|<string name=\"pref_camera_hsr_value_key_u\">60</string>|g' \"$f\"\n    sed -i 's|<string name=\"pref_camera_super_night_video_quality\">.*</string>|<string name=\"pref_camera_super_night_video_quality\">6,30</string>|g' \"$f\"\n    sed -i 's|<boolean name=\"pref_camera_pro_mode_movie_solid_key\" value=\"[^\"]*\" */>|<boolean name=\"pref_camera_pro_mode_movie_solid_key\" value=\"false\" />|g' \"$f\"\n    sed -i 's|<string name=\"pref_camera_pro_video_lens\">.*</string>|<string name=\"pref_camera_pro_video_lens\">wide</string>|g' \"$f\"\ndone\nif [ -n \"$CAM_UID\" ]; then chown -R \"$CAM_UID:$CAM_UID\" \"$CAM_DIR/shared_prefs/\"; fi\nif [ -n \"$CAM_CTX\" ]; then chcon -R \"$CAM_CTX\" \"$CAM_DIR/shared_prefs/\"; fi\nchmod -R 660 \"$CAM_DIR\"/shared_prefs/*\nchmod 771 \"$CAM_DIR/shared_prefs\"\nexit 0\n".getBytes("UTF-8"));
                        fileOutputStream.flush();
                        fileOutputStream.close();
                        file.setReadable(true, false);
                        file.setExecutable(true, false);
                        Log.i("OpenKlimt", "unstickCamera: Script written to " + file.getAbsolutePath());
                    } catch (Throwable th2) {
                        Log.e("OpenKlimt", "unstickCamera: Failed to write script file", th2);
                    }
                    try {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", "/system/bin/sh " + file.getAbsolutePath()});
                    } catch (Throwable th3) {
                        try {
                            processExec = Runtime.getRuntime().exec(new String[]{"/system/bin/su", "-M", "-c", "/system/bin/sh " + file.getAbsolutePath()});
                        } catch (Throwable th4) {
                            processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "/system/bin/sh " + file.getAbsolutePath()});
                        }
                    }
                    bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()));
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        } else {
                            Log.i("OpenKlimt", "STDOUT: " + line);
                        }
                    }
                    bufferedReader.close();
                    bufferedReader2 = new BufferedReader(new InputStreamReader(processExec.getErrorStream()));
                    while (true) {
                        String line2 = bufferedReader2.readLine();
                        if (line2 == null) {
                            break;
                        } else {
                            Log.e("OpenKlimt", "STDERR: " + line2);
                        }
                    }
                    bufferedReader2.close();
                    int iWaitFor = processExec.waitFor();
                    Log.i("OpenKlimt", "unstickCamera: su process finished with exit code: " + iWaitFor);
                    if (iWaitFor != 0) {
                        zArr[0] = false;
                    }
                } catch (Throwable th5) {
                    Log.e("OpenKlimt", "unstickCamera: Exception during execution", th5);
                    zArr[0] = false;
                }
                SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.43.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (zArr[0]) {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Camera unstuck (reset to 1080p 60fps)"), 0).show();
                        } else {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Failed to unstuck camera (root required)"), 0).show();
                        }
                    }
                });
            }
        }).start();
    }

    public void restartCameraScope() {
        fixPermissions();
        try {
            Intent intent = new Intent(ACTION_RESTART_CAMERA);
            intent.setPackage("com.android.camera");
            sendBroadcast(intent);
        } catch (Throwable th) {
        }
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.44
            @Override // java.lang.Runnable
            public void run() {
                Process processExec;
                try {
                    try {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", "/system/bin/am force-stop com.android.camera || /system/bin/killall -9 com.android.camera"});
                    } catch (Throwable th2) {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "/system/bin/am force-stop com.android.camera || /system/bin/killall -9 com.android.camera"});
                    }
                    processExec.waitFor();
                } catch (Throwable th3) {
                }
            }
        }).start();
        Toast.makeText(this, AppStrings.t(this, "Camera scope restarted"), 0).show();
    }

    public void restartVibrationScopes() {
        fixPermissions();
        try {
            Intent intent = new Intent(ACTION_RESTART_CAMERA);
            intent.setPackage("com.android.camera");
            sendBroadcast(intent);
        } catch (Throwable th) {
        }
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.45
            @Override // java.lang.Runnable
            public void run() {
                Process processExec;
                try {
                    try {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", "/system/bin/am force-stop com.android.camera 2>/dev/null; /system/bin/killall -9 com.android.camera 2>/dev/null; /system/bin/am force-stop com.oplus.gesture 2>/dev/null; /system/bin/killall -9 com.oplus.gesture 2>/dev/null; /system/bin/killall -9 com.android.systemui 2>/dev/null || /system/bin/pkill -9 -f com.android.systemui 2>/dev/null || true"});
                    } catch (Throwable th2) {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "/system/bin/am force-stop com.android.camera 2>/dev/null; /system/bin/killall -9 com.android.camera 2>/dev/null; /system/bin/am force-stop com.oplus.gesture 2>/dev/null; /system/bin/killall -9 com.oplus.gesture 2>/dev/null; /system/bin/killall -9 com.android.systemui 2>/dev/null || /system/bin/pkill -9 -f com.android.systemui 2>/dev/null || true"});
                    }
                    processExec.waitFor();
                } catch (Throwable th3) {
                }
            }
        }).start();
        Toast.makeText(this, AppStrings.t(this, "Vibration scopes restarted (System UI, Oplus Gesture, Camera)"), 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRebootConfirmationDialog(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this);
        FrameLayout frameLayoutCreateColorOsDialogContainer = createColorOsDialogContainer(linearLayout);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 19.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(10.0f);
        linearLayout.addView(textView, layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(str2);
        textView2.setTextSize(2, 14.5f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        textView2.setLineSpacing(dp(3.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(24.0f);
        linearLayout.addView(textView2, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        final Runnable[] runnableArr = new Runnable[1];
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Cancel"), 0, 26.0f);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.46
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Reboot"), 1, 26.0f);
        colorOsPillButton2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.47
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
                SettingsActivity.this.fixPermissions();
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.47.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Runtime.getRuntime().exec(new String[]{"su", "-c", "svc power reboot || reboot"}).waitFor();
                        } catch (Throwable th) {
                        }
                    }
                }).start();
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams3.rightMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.leftMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton2, layoutParams4);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        runnableArr[0] = showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmAndRebootScope(String str) {
        showRebootConfirmationDialog(AppStrings.t(this, "Restart Required Scopes"), String.format(AppStrings.t(this, "Restarting the system scope required for %s will reboot your device. Reboot now?"), AppStrings.t(this, str)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteModuleConfirmation(Runnable runnable) {
        showDeleteModuleConfirmation(AppStrings.t(this, "Delete Flashlight Module?"), AppStrings.t(this, "Are you sure you want to delete the KlimtTFix module? This will remove it from system modules."), runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteModuleConfirmation(String str, String str2, final Runnable runnable) {
        LinearLayout linearLayout = new LinearLayout(this);
        FrameLayout frameLayoutCreateColorOsDialogContainer = createColorOsDialogContainer(linearLayout);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 19.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(10.0f);
        linearLayout.addView(textView, layoutParams);
        TextView textView2 = new TextView(this);
        textView2.setText(str2);
        textView2.setTextSize(2, 14.5f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        textView2.setLineSpacing(dp(3.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(24.0f);
        linearLayout.addView(textView2, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        final Runnable[] runnableArr = new Runnable[1];
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Cancel"), 0, 26.0f);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.48
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Delete"), 2, 26.0f);
        colorOsPillButton2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.49
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
                if (runnable != null) {
                    runnable.run();
                }
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams3.rightMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.leftMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton2, layoutParams4);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        runnableArr[0] = showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer);
    }

    public void applyWatermarkPreference(final boolean z) {
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.50
            @Override // java.lang.Runnable
            public void run() {
                String str;
                try {
                    if (z) {
                        str = "su -M -c 'sed -i \"s|<boolean name=\\\"watermark_enable\\\" value=\\\"[^\\\"]*\\\" */>|<boolean name=\\\"watermark_enable\\\" value=\\\"true\\\" />|g\" /data/data/com.android.camera/shared_prefs/watermark_setting.xml; sed -i \"s|<string name=\\\"pref_watermark_switch_key\\\">.*</string>|<string name=\\\"pref_watermark_switch_key\\\">true</string>|g\" /data/data/com.android.camera/shared_prefs/camera_settings_live.xml; sed -i \"s|<boolean name=\\\"pref_dualcamera_watermark_key\\\" value=\\\"[^\\\"]*\\\" */>|<boolean name=\\\"pref_dualcamera_watermark_key\\\" value=\\\"true\\\" />|g\" /data/data/com.android.camera/shared_prefs/camera_settings_global.xml'";
                    } else {
                        str = "su -M -c 'sed -i \"s|<boolean name=\\\"watermark_enable\\\" value=\\\"[^\\\"]*\\\" */>|<boolean name=\\\"watermark_enable\\\" value=\\\"false\\\" />|g\" /data/data/com.android.camera/shared_prefs/watermark_setting.xml; sed -i \"s|<string name=\\\"pref_watermark_switch_key\\\">.*</string>|<string name=\\\"pref_watermark_switch_key\\\">false</string>|g\" /data/data/com.android.camera/shared_prefs/camera_settings_live.xml; sed -i \"s|<boolean name=\\\"pref_dualcamera_watermark_key\\\" value=\\\"[^\\\"]*\\\" */>|<boolean name=\\\"pref_dualcamera_watermark_key\\\" value=\\\"false\\\" />|g\" /data/data/com.android.camera/shared_prefs/camera_settings_global.xml'";
                    }
                    Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", str}).waitFor();
                } catch (Throwable th) {
                }
            }
        }).start();
    }

    public void showZoomInputDialog(String str, final String str2, final int i, final int i2, final SharedPreferences sharedPreferences, final SeekBar seekBar, final TextView textView) {
        int progress = seekBar.getProgress() + i;
        LinearLayout linearLayout = new LinearLayout(this);
        FrameLayout frameLayoutCreateColorOsDialogContainer = createColorOsDialogContainer(linearLayout);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, str));
        textView2.setTextSize(2, 19.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView2, layoutParams);
        TextView textView3 = new TextView(this);
        textView3.setText(String.format(AppStrings.t(this, "Enter custom maximum zoom between %d and %d:"), Integer.valueOf(i), Integer.valueOf(i2)));
        textView3.setTextSize(2, 14.5f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout.addView(textView3);
        final EditText editText = new EditText(this);
        editText.setInputType(2);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        editText.setText(String.valueOf(progress));
        editText.setSelection(editText.getText().length());
        editText.setTextSize(2, 18.0f);
        editText.setTextColor(COLOR_TEXT_PRIMARY);
        editText.setImportantForAutofill(2);
        editText.setPrivateImeOptions("com.oplus.ime.safeKeyboard=false,com.coloros.ime.safeKeyboard=false,com.oppo.ime.safeKeyboard=false,disableSafeKeyboard=true");
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(14.0f));
        gradientDrawable.setColor(587202559);
        gradientDrawable.setStroke(Math.round(0.75f * getResources().getDisplayMetrics().density), 872415231);
        editText.setBackground(gradientDrawable);
        editText.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        layoutParams2.bottomMargin = dp(22.0f);
        linearLayout.addView(editText, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        final Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.51
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                }
            }
        };
        final Runnable[] runnableArr = new Runnable[1];
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Cancel"), 0, 26.0f);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.52
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Apply"), 1, 26.0f);
        colorOsPillButton2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.53
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim = editText.getText().toString().trim();
                if (!strTrim.isEmpty()) {
                    try {
                        int i3 = Integer.parseInt(strTrim);
                        if (i3 < i) {
                            i3 = i;
                        }
                        if (i3 > i2) {
                            i3 = i2;
                        }
                        seekBar.setProgress(i3 - i);
                        textView.setText(i3 + "x");
                        SettingsActivity.this.playBadgePulseAnimation(textView);
                        sharedPreferences.edit().putInt(str2, i3).commit();
                        SettingsActivity.this.fixPermissions();
                    } catch (Throwable th) {
                    }
                }
                runnable.run();
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams3.rightMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.leftMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton2, layoutParams4);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        runnableArr[0] = showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer, true);
        editText.post(new Runnable() { // from class: dev.openklimt.SettingsActivity.54
            @Override // java.lang.Runnable
            public void run() {
                editText.requestFocus();
                InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.showSoftInput(editText, 1);
                }
            }
        });
    }

    public void showSmoothZoomSpeedInputDialog(final SharedPreferences sharedPreferences, final SeekBar seekBar, final TextView textView) {
        int progress = seekBar.getProgress() + 150;
        LinearLayout linearLayout = new LinearLayout(this);
        FrameLayout frameLayoutCreateColorOsDialogContainer = createColorOsDialogContainer(linearLayout);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Smooth Zoom Speed"));
        textView2.setTextSize(2, 19.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView2, layoutParams);
        TextView textView3 = new TextView(this);
        textView3.setText(String.format(AppStrings.t(this, "Enter custom smooth zoom speed in ms between %d and %d:"), 150, 700));
        textView3.setTextSize(2, 14.5f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout.addView(textView3);
        final EditText editText = new EditText(this);
        editText.setInputType(2);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        editText.setText(String.valueOf(progress));
        editText.setSelection(editText.getText().length());
        editText.setTextSize(2, 18.0f);
        editText.setTextColor(COLOR_TEXT_PRIMARY);
        editText.setImportantForAutofill(2);
        editText.setPrivateImeOptions("com.oplus.ime.safeKeyboard=false,com.coloros.ime.safeKeyboard=false,com.oppo.ime.safeKeyboard=false,disableSafeKeyboard=true");
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(14.0f));
        gradientDrawable.setColor(587202559);
        gradientDrawable.setStroke(Math.round(0.75f * getResources().getDisplayMetrics().density), 872415231);
        editText.setBackground(gradientDrawable);
        editText.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        layoutParams2.bottomMargin = dp(22.0f);
        linearLayout.addView(editText, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        final Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.55
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                }
            }
        };
        final Runnable[] runnableArr = new Runnable[1];
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Cancel"), 0, 26.0f);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.56
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Apply"), 1, 26.0f);
        colorOsPillButton2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.57
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim = editText.getText().toString().trim();
                if (!strTrim.isEmpty()) {
                    try {
                        int i = Integer.parseInt(strTrim);
                        int i2 = i >= 150 ? i : 150;
                        int i3 = i2 <= 700 ? i2 : 700;
                        seekBar.setProgress(i3 - 150);
                        textView.setText(i3 + "ms");
                        SettingsActivity.this.playBadgePulseAnimation(textView);
                        sharedPreferences.edit().putInt(SettingsActivity.KEY_SMOOTH_ZOOM_SPEED_MS, i3).commit();
                        SettingsActivity.this.fixPermissions();
                    } catch (Throwable th) {
                    }
                }
                runnable.run();
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams3.rightMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.leftMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton2, layoutParams4);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        runnableArr[0] = showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer, true);
        editText.post(new Runnable() { // from class: dev.openklimt.SettingsActivity.58
            @Override // java.lang.Runnable
            public void run() {
                editText.requestFocus();
                InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.showSoftInput(editText, 1);
                }
            }
        });
    }

    public void showCustomModelInputDialog(final SharedPreferences sharedPreferences, final TextView textView) {
        LinearLayout linearLayout = new LinearLayout(this);
        FrameLayout frameLayoutCreateColorOsDialogContainer = createColorOsDialogContainer(linearLayout);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Custom Model Text"));
        textView2.setTextSize(2, 19.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView2, layoutParams);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Write only the series/model name without \"Xiaomi\":\n(e.g. 15T Pro, 15 Ultra, Pad 6)"));
        textView3.setTextSize(2, 14.5f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout.addView(textView3);
        final EditText editText = new EditText(this);
        editText.setSingleLine(true);
        editText.setTextColor(COLOR_TEXT_PRIMARY);
        editText.setTextSize(2, 16.0f);
        editText.setHint(AppStrings.t(this, "e.g. 15T Pro"));
        editText.setHintTextColor(COLOR_TEXT_SECONDARY);
        editText.setText(sharedPreferences.getString(KEY_WATERMARK_CUSTOM_TEXT, "15T Pro"));
        editText.setSelection(editText.getText().length());
        editText.setImportantForAutofill(2);
        editText.setPrivateImeOptions("com.oplus.ime.safeKeyboard=false,com.coloros.ime.safeKeyboard=false,com.oppo.ime.safeKeyboard=false,disableSafeKeyboard=true");
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(14.0f));
        gradientDrawable.setColor(587202559);
        gradientDrawable.setStroke(Math.round(0.75f * getResources().getDisplayMetrics().density), 872415231);
        editText.setBackground(gradientDrawable);
        editText.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        layoutParams2.bottomMargin = dp(22.0f);
        linearLayout.addView(editText, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        final Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.59
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                }
            }
        };
        final Runnable[] runnableArr = new Runnable[1];
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Cancel"), 0, 26.0f);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.60
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Save"), 1, 26.0f);
        colorOsPillButton2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.61
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim = editText.getText().toString().trim();
                if (strTrim.isEmpty()) {
                    strTrim = "15T Pro";
                }
                sharedPreferences.edit().putString(SettingsActivity.KEY_WATERMARK_CUSTOM_TEXT, strTrim).commit();
                SettingsActivity.this.fixPermissions();
                if (textView != null) {
                    textView.setText(strTrim);
                    SettingsActivity.this.playBadgePulseAnimation(textView);
                }
                Toast.makeText(SettingsActivity.this, "Model text saved: " + strTrim, 0).show();
                runnable.run();
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams3.rightMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.leftMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton2, layoutParams4);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        runnableArr[0] = showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer, true);
        editText.post(new Runnable() { // from class: dev.openklimt.SettingsActivity.62
            @Override // java.lang.Runnable
            public void run() {
                editText.requestFocus();
                InputMethodManager inputMethodManager = (InputMethodManager) SettingsActivity.this.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.showSoftInput(editText, 1);
                }
            }
        });
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        int i;
        super.onCreate(bundle);
        applyThemePalette();
        Window window = getWindow();
        if (window != null) {
            window.clearFlags(67108864);
            window.addFlags(Integer.MIN_VALUE);
            window.setStatusBarColor(COLOR_BG);
            window.setNavigationBarColor(COLOR_BG);
            if (Build.VERSION.SDK_INT >= 26) {
                View decorView = window.getDecorView();
                int systemUiVisibility = decorView.getSystemUiVisibility();
                if (sIsLightTheme) {
                    i = systemUiVisibility | 8208;
                } else {
                    i = systemUiVisibility & (-8209);
                }
                decorView.setSystemUiVisibility(i);
            }
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams attributes = window.getAttributes();
                attributes.layoutInDisplayCutoutMode = 1;
                window.setAttributes(attributes);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    Window.class.getMethod("setDecorFitsSystemWindows", Boolean.TYPE).invoke(window, false);
                } catch (Throwable th) {
                }
            }
            if (Build.VERSION.SDK_INT >= 31) {
                window.addFlags(4);
            }
            applyWindow120Fps(window);
        }
        this.mIsKlimtDevice = checkIsKlimtDevice();
        this.mIsCameraVersionValid = checkIsCameraVersionValid();
        SharedPreferences modulePrefs = getModulePrefs();
        if (!modulePrefs.contains(KEY_UNLOCK_FULL_SHOTSTEADY)) {
            modulePrefs.edit().putBoolean(KEY_UNLOCK_FULL_SHOTSTEADY, false).putBoolean(KEY_DISABLE_AUTO_FRAMERATE, false).putBoolean(KEY_ENABLE_CUSTOM_WATERMARK_MODEL, false).putInt(KEY_WATERMARK_MODEL_MODE, 0).putString(KEY_WATERMARK_CUSTOM_TEXT, "15T Pro").putBoolean(KEY_ENABLE_CUSTOM_PHOTO_ZOOM, false).putInt(KEY_MAX_PHOTO_ZOOM, 100).putBoolean(KEY_ENABLE_CUSTOM_VIDEO_ZOOM, false).putInt(KEY_MAX_VIDEO_ZOOM, 15).putBoolean(KEY_ENABLE_AUTO_BRIGHTNESS_FIX, this.mIsKlimtDevice).putBoolean(KEY_ENABLE_ACTION_BUTTON, true).putBoolean(KEY_ENABLE_OREALITY_FIX, this.mIsKlimtDevice).commit();
        }
        fixPermissions();
        ensureNotificationPermission();
        if (getIntent() != null && getIntent().getBooleanExtra("trigger_unstick", false)) {
            unstickCamera();
        }
        this.mRootContainer = new FrameLayout(this);
        this.mRootContainer.setBackgroundColor(COLOR_BG);
        this.mRootContainer.setClipChildren(false);
        this.mRootContainer.setClipToPadding(false);
        request120Fps(this.mRootContainer);
        setContentView(this.mRootContainer);
        showMainView();
        if (getIntent() != null && getIntent().getBooleanExtra("open_ota_page", false)) {
            showOtaUpdatePage();
        }
        this.mRootContainer.postDelayed(new Runnable() { // from class: dev.openklimt.SettingsActivity.63
            @Override // java.lang.Runnable
            public void run() {
                if (!SettingsActivity.this.isFinishing()) {
                    SettingsActivity.this.preloadTweaksWebUi(true);
                    SettingsActivity.this.checkOtaUpdatesOnLaunch();
                }
            }
        }, 650L);
    }

    private static boolean isVersionNewer(String remoteVer, String currentVer) {
        if (remoteVer == null || remoteVer.trim().isEmpty()) {
            return false;
        }
        String r = remoteVer.trim();
        if (r.startsWith("v") || r.startsWith("V")) {
            r = r.substring(1);
        }
        String c = (currentVer == null) ? "0" : currentVer.trim();
        if (c.startsWith("v") || c.startsWith("V")) {
            c = c.substring(1);
        }
        int rDash = r.indexOf('-');
        int cDash = c.indexOf('-');
        String rNum = rDash >= 0 ? r.substring(0, rDash) : r;
        String cNum = cDash >= 0 ? c.substring(0, cDash) : c;
        String[] rp = rNum.split("\\.");
        String[] cp = cNum.split("\\.");
        int len = Math.max(rp.length, cp.length);
        for (int i = 0; i < len; i++) {
            int rv = 0;
            int cv = 0;
            if (i < rp.length) {
                try {
                    rv = Integer.parseInt(rp[i].replaceAll("[^0-9]", ""));
                } catch (Throwable th) {
                }
            }
            if (i < cp.length) {
                try {
                    cv = Integer.parseInt(cp[i].replaceAll("[^0-9]", ""));
                } catch (Throwable th) {
                }
            }
            if (rv != cv) {
                return rv > cv;
            }
        }
        return false;
    }

    private void cleanupInstalledOtaApks(final String currentVer) {
        try {
            java.io.File internalOta = new java.io.File(getFilesDir(), "ota");
            java.io.File pubDl = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
            java.io.File appDl = getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS);
            java.io.File[] dirs = new java.io.File[]{internalOta, pubDl, appDl};
            for (java.io.File d : dirs) {
                if (d == null || !d.exists()) {
                    continue;
                }
                java.io.File[] files = d.listFiles();
                if (files == null) {
                    continue;
                }
                for (java.io.File f : files) {
                    String name = f.getName();
                    if (name.startsWith("OpenKlimt_") && name.endsWith(".apk")) {
                        String ver = name.substring("OpenKlimt_".length(), name.length() - 4);
                        if (!isVersionNewer(ver, currentVer)) {
                            String safePath = f.getAbsolutePath().replace("'", "'\\''");
                            try {
                                Runtime.getRuntime().exec(new String[]{"su", "-c", "rm -f '" + safePath + "'"}).waitFor();
                            } catch (Throwable th) {
                            }
                            try {
                                if (f.exists()) {
                                    f.delete();
                                }
                            } catch (Throwable th2) {
                            }
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private void checkOtaUpdatesOnLaunch() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String currentVer = "0";
                try {
                    android.content.pm.PackageInfo pi = SettingsActivity.this.getPackageManager().getPackageInfo(SettingsActivity.this.getPackageName(), 0);
                    if (pi.versionName != null) {
                        currentVer = pi.versionName;
                    }
                } catch (Throwable th) {
                }
                // Clear stale OTA state if we already updated to or past it
                SharedPreferences existingPrefs = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0);
                if (existingPrefs.getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false)) {
                    String savedVer = existingPrefs.getString(OtaUpdateReceiver.KEY_OTA_VERSION, "");
                    if (!isVersionNewer(savedVer, currentVer)) {
                        SettingsActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                OtaUpdateReceiver.clearOtaState(SettingsActivity.this);
                                if (SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                                    SettingsActivity.this.mRefreshAboutOtaBtn.run();
                                }
                            }
                        });
                    }
                }
                SettingsActivity.this.cleanupInstalledOtaApks(currentVer);

                String foundVer = null;
                String foundLog = null;
                String foundUrl = null;
                try {
                    java.net.URL url = new java.net.URL("https://api.github.com/repos/KernelKlimt/OpenKlimt-Manager/releases");
                    javax.net.ssl.HttpsURLConnection conn = (javax.net.ssl.HttpsURLConnection) url.openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("Accept", "application/vnd.github+json");
                    conn.setRequestProperty("User-Agent", "OpenKlimt-OTA");
                    if (conn.getResponseCode() == 200) {
                        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line);
                        }
                        br.close();
                        org.json.JSONArray arr = new org.json.JSONArray(sb.toString());
                        for (int idx = 0; idx < arr.length(); idx++) {
                            org.json.JSONObject rel = arr.getJSONObject(idx);
                            if (rel.optBoolean("draft", false)) {
                                continue;
                            }
                            org.json.JSONArray assets = rel.optJSONArray("assets");
                            if (assets == null) {
                                continue;
                            }
                            for (int a = 0; a < assets.length(); a++) {
                                org.json.JSONObject asset = assets.getJSONObject(a);
                                String name = asset.optString("name", "");
                                if (name.endsWith(".apk")) {
                                    String tag = rel.optString("tag_name", "");
                                    foundVer = tag.startsWith("v") ? tag.substring(1) : tag;
                                    foundLog = rel.optString("body", "");
                                    foundUrl = asset.optString("browser_download_url", "");
                                    break;
                                }
                            }
                            if (foundUrl != null && !foundUrl.isEmpty()) {
                                break;
                            }
                        }
                    }
                } catch (Throwable th) {
                }
                final String finalFoundVer = foundVer;
                final String finalFoundUrl = foundUrl;
                final String finalFoundLog = foundLog;
                if (finalFoundVer != null && !finalFoundVer.isEmpty() && finalFoundUrl != null && !finalFoundUrl.isEmpty() && isVersionNewer(finalFoundVer, currentVer)) {
                    final String log = (finalFoundLog != null && !finalFoundLog.trim().isEmpty())
                            ? finalFoundLog.trim()
                            : "• Test OTA update package\n• ColorOS 17 compatibility improvements\n• Smoother glass shaders & spring physics";
                    SettingsActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (SettingsActivity.this.isFinishing()) {
                                return;
                            }
                            SharedPreferences prefs = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0);
                            String prevVer = prefs.getString(OtaUpdateReceiver.KEY_OTA_VERSION, "");
                            boolean wasAvail = prefs.getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
                            OtaUpdateReceiver.saveOtaState(SettingsActivity.this, finalFoundVer, log, finalFoundUrl);
                            if (!wasAvail || !finalFoundVer.equals(prevVer)) {
                                OtaUpdateReceiver.showOtaNotification(SettingsActivity.this, finalFoundVer, log);
                            }
                            if (SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                                SettingsActivity.this.mRefreshAboutOtaBtn.run();
                            }
                        }
                    });
                } else if (finalFoundVer != null && !finalFoundVer.isEmpty()) {
                    SettingsActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (SettingsActivity.this.isFinishing()) {
                                return;
                            }
                            OtaUpdateReceiver.clearOtaState(SettingsActivity.this);
                            if (SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                                SettingsActivity.this.mRefreshAboutOtaBtn.run();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("open_ota_page", false)) {
            showOtaUpdatePage();
        }
    }

    private void showMainView() {
        this.mCurrentView = 0;
        this.mCurrentSubpageLayout = null;
        this.mRootContainer.removeAllViews();
        this.mRootContainer.setBackgroundColor(COLOR_BG);
        this.mRootContainer.setClipChildren(false);
        this.mRootContainer.setClipToPadding(false);
        ColorOsAuroraBackgroundView colorOsAuroraBackgroundView = new ColorOsAuroraBackgroundView(this);
        this.mMainAuroraBg = colorOsAuroraBackgroundView;
        this.mRootContainer.addView(colorOsAuroraBackgroundView, new FrameLayout.LayoutParams(-1, -1));
        SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setBackgroundColor(0);
        springScrollView.setOverScrollMode(0);
        this.mMainScrollView = springScrollView;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int mainPadH = getTabletHorizontalPaddingPx(18);
        linearLayout.setPadding(mainPadH, dp(40.0f), mainPadH, dp(96.0f));
        springScrollView.addView(linearLayout);
        TextView textView = new TextView(this);
        textView.setText("OpenKlimt Manager");
        textView.setTextSize(2, 32.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(4.0f);
        layoutParams.topMargin = dp(6.0f);
        linearLayout.addView(textView, layoutParams);
        this.mStatusLineTextView = new TextView(this);
        this.mStatusLineTextView.setTextSize(2, 13.0f);
        this.mStatusLineTextView.setTypeface(Typeface.create("sans-serif-medium", 0));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.leftMargin = dp(5.5f);
        layoutParams2.topMargin = dp(6.0f);
        layoutParams2.bottomMargin = dp(20.0f);
        linearLayout.addView(this.mStatusLineTextView, layoutParams2);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Settings"));
        textView2.setTextSize(2, 13.0f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.leftMargin = dp(14.0f);
        layoutParams3.bottomMargin = dp(8.0f);
        linearLayout.addView(textView2, layoutParams3);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout2, 24.0f);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.bottomMargin = dp(24.0f);
        linearLayout.addView(linearLayout2, layoutParams4);
        this.mCameraLockHintView = new TextView(this);
        String strT = AppStrings.t(this, "Only available for Xiaomi 15T Pro");
        String camInitHint = !this.mIsKlimtDevice ? strT : (!this.mIsCameraVersionValid ? AppStrings.t(this, "Camera version is inappropriate, install the working version from github release 5.0.2") : AppStrings.t(this, "Root access required"));
        this.mCameraEntryRow = createNavigationEntryRow(AppStrings.t(this, "Camera"), AppStrings.t(this, "Full shotsteady, auto fps drop, zoom adjustment and some always active features."), this.mCameraLockHintView, camInitHint, (this.mIsKlimtDevice && this.mIsCameraVersionValid) ? new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.64
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SettingsActivity.this.mIsCameraVersionValid) {
                    return;
                }
                if (!SettingsActivity.this.mHasRootAccess) {
                    SettingsActivity.this.playInvalidShakeAnimation(SettingsActivity.this.mCameraEntryRow);
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to unlock Camera scope"), 0).show();
                } else {
                    SettingsActivity.this.showCameraPage();
                }
            }
        } : null);
        this.mCameraEntryRow.setAlpha((this.mHasRootAccess && this.mIsKlimtDevice && this.mIsCameraVersionValid) ? 1.0f : 0.42f);
        if (!this.mIsKlimtDevice || !this.mIsCameraVersionValid) {
            this.mCameraEntryRow.setEnabled(false);
            this.mCameraEntryRow.setClickable(false);
            this.mCameraEntryRow.setFocusable(false);
        }
        this.mBrightnessLockHintView = new TextView(this);
        this.mBrightnessEntryRow = createNavigationEntryRow(AppStrings.t(this, "Brightness (Sensor Adapter)"), AppStrings.t(this, "Auto Brightness."), this.mBrightnessLockHintView, this.mIsKlimtDevice ? AppStrings.t(this, "LSPosed access required") : strT, this.mIsKlimtDevice ? new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.65
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SettingsActivity.this.mHasLspAccess) {
                    SettingsActivity.this.playInvalidShakeAnimation(SettingsActivity.this.mBrightnessEntryRow);
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "LSPosed access required to unlock Brightness scope"), 0).show();
                } else {
                    SettingsActivity.this.showBrightnessPage();
                }
            }
        } : null);
        if (!this.mIsKlimtDevice) {
            this.mBrightnessEntryRow.setAlpha(0.42f);
            this.mBrightnessEntryRow.setEnabled(false);
            this.mBrightnessEntryRow.setClickable(false);
            this.mBrightnessEntryRow.setFocusable(false);
        }
        this.mActionButtonLockHintView = new TextView(this);
        this.mActionButtonEntryRow = createNavigationEntryRow(AppStrings.t(this, "Action button"), AppStrings.t(this, "Switches Action Button functionality to Power Button (Hold)."), this.mActionButtonLockHintView, AppStrings.t(this, "LSPosed access required"), new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.66
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SettingsActivity.this.mHasLspAccess) {
                    SettingsActivity.this.playInvalidShakeAnimation(SettingsActivity.this.mActionButtonEntryRow);
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "LSPosed access required to unlock Action button scope"), 0).show();
                } else {
                    SettingsActivity.this.showActionButtonPage();
                }
            }
        });
        this.mAudioLockHintView = new TextView(this);
        this.mAudioEntryRow = createNavigationEntryRow(AppStrings.t(this, "Audio"), AppStrings.t(this, "OReality sound effects and audio UI fixes."), this.mAudioLockHintView, this.mIsKlimtDevice ? AppStrings.t(this, "LSPosed access required") : strT, this.mIsKlimtDevice ? new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.67
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SettingsActivity.this.mHasLspAccess) {
                    SettingsActivity.this.playInvalidShakeAnimation(SettingsActivity.this.mAudioEntryRow);
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "LSPosed access required to unlock Audio scope"), 0).show();
                } else {
                    SettingsActivity.this.showAudioPage();
                }
            }
        } : null);
        if (!this.mIsKlimtDevice) {
            this.mAudioEntryRow.setAlpha(0.42f);
            this.mAudioEntryRow.setEnabled(false);
            this.mAudioEntryRow.setClickable(false);
            this.mAudioEntryRow.setFocusable(false);
        }
        this.mVibrationLockHintView = new TextView(this);
        this.mVibrationEntryRow = createNavigationEntryRow(AppStrings.t(this, "Other vibration stuff"), AppStrings.t(this, "Linear-motor haptics for Action Button, sliders, charging, and fingerprint."), this.mVibrationLockHintView, AppStrings.t(this, "LSPosed access required"), new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.68
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SettingsActivity.this.mHasLspAccess) {
                    SettingsActivity.this.playInvalidShakeAnimation(SettingsActivity.this.mVibrationEntryRow);
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "LSPosed access required to unlock Vibration scope"), 0).show();
                } else {
                    SettingsActivity.this.showVibrationPage();
                }
            }
        });
        if (this.mIsKlimtDevice) {
            linearLayout2.addView(this.mCameraEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mBrightnessEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mActionButtonEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mAudioEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mVibrationEntryRow);
            linearLayout2.addView(createDivider());
            LauncherSettingsHelper.addLauncherEntry(this, linearLayout2);
        } else {
            linearLayout2.addView(this.mActionButtonEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mVibrationEntryRow);
            linearLayout2.addView(createDivider());
            LauncherSettingsHelper.addLauncherEntry(this, linearLayout2);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mCameraEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mBrightnessEntryRow);
            linearLayout2.addView(createDivider());
            linearLayout2.addView(this.mAudioEntryRow);
        }
        dev.openklimt.lockscreen.LockscreenSettingsHelper.addFunSection(this, linearLayout);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Misc"));
        textView3.setTextSize(2, 13.0f);
        textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView3.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.leftMargin = dp(14.0f);
        layoutParams5.bottomMargin = dp(8.0f);
        linearLayout.addView(textView3, layoutParams5);
        final SharedPreferences modulePrefs = getModulePrefs();
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout3, 24.0f);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.bottomMargin = dp(24.0f);
        linearLayout.addView(linearLayout3, layoutParams6);
        final LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setBackground(createGroupedRowBackground());
        linearLayout4.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout4.setClickable(true);
        linearLayout4.setFocusable(true);
        attachPressScaleAnimation(linearLayout4);
        linearLayout3.addView(linearLayout4);
        linearLayout3.addView(createDivider());
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams7.rightMargin = dp(16.0f);
        linearLayout4.addView(linearLayout5, layoutParams7);
        TextView textView4 = new TextView(this);
        textView4.setText(AppStrings.t(this, "Gallery AI Retouch fix"));
        textView4.setTextSize(2, 16.5f);
        textView4.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView4.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout5.addView(textView4);
        TextView textView5 = new TextView(this);
        textView5.setText(AppStrings.t(this, "Fixes third gallery page \"Create\""));
        textView5.setTextSize(2, 13.0f);
        textView5.setTextColor(COLOR_TEXT_SECONDARY);
        textView5.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.topMargin = dp(4.0f);
        linearLayout5.addView(textView5, layoutParams8);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, modulePrefs.getBoolean(KEY_ENABLE_GALLERY_RETOUCH_FIX, false));
        linearLayout4.addView(miuixSwitch);
        linearLayout4.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.69
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SettingsActivity.this.mHasLspAccess) {
                    SettingsActivity.this.playInvalidShakeAnimation(linearLayout4);
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "LSPosed access required"), 0).show();
                    return;
                }
                boolean z = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z, true);
                modulePrefs.edit().putBoolean(SettingsActivity.KEY_ENABLE_GALLERY_RETOUCH_FIX, z).commit();
                SettingsActivity.this.fixPermissions();
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.69.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            new ProcessBuilder("su", "-c", "am force-stop com.coloros.gallery3d").start().waitFor();
                        } catch (Throwable th) {
                        }
                    }
                }).start();
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, z ? "Gallery AI Retouch fix enabled" : "Gallery AI Retouch fix disabled"), 0).show();
            }
        });
        boolean fpsMaxBlocked = !this.mIsKlimtDevice;
        final LinearLayout unlock144Row = new LinearLayout(this);
        unlock144Row.setOrientation(0);
        unlock144Row.setGravity(16);
        unlock144Row.setBackground(createGroupedRowBackground());
        unlock144Row.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        unlock144Row.setClickable(!fpsMaxBlocked);
        unlock144Row.setFocusable(!fpsMaxBlocked);
        unlock144Row.setEnabled(!fpsMaxBlocked);
        if (fpsMaxBlocked) {
            unlock144Row.setAlpha(0.42f);
            unlock144Row.setTag(2131427413, Boolean.TRUE);
        } else {
            attachPressScaleAnimation(unlock144Row);
        }
        linearLayout3.addView(unlock144Row);
        linearLayout3.addView(createDivider());
        LinearLayout unlock144TextCol = new LinearLayout(this);
        unlock144TextCol.setOrientation(1);
        LinearLayout.LayoutParams unlock144TextLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        unlock144TextLp.rightMargin = dp(16.0f);
        unlock144Row.addView(unlock144TextCol, unlock144TextLp);
        TextView unlock144Title = new TextView(this);
        unlock144Title.setText(AppStrings.t(this, "FPS Max unlock"));
        unlock144Title.setTextSize(2, 16.5f);
        unlock144Title.setTypeface(Typeface.create("sans-serif-medium", 0));
        unlock144Title.setTextColor(COLOR_TEXT_PRIMARY);
        unlock144TextCol.addView(unlock144Title);
        TextView unlock144Sub = new TextView(this);
        unlock144Sub.setText(AppStrings.t(this, "Unlocks 144 Hz choice when high refresh rate is set. Requires a reboot if you haven't rebooted at least once since installing the app."));
        unlock144Sub.setTextSize(2, 13.0f);
        unlock144Sub.setTextColor(COLOR_TEXT_SECONDARY);
        unlock144Sub.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams unlock144SubLp = new LinearLayout.LayoutParams(-1, -2);
        unlock144SubLp.topMargin = dp(4.0f);
        unlock144TextCol.addView(unlock144Sub, unlock144SubLp);
        if (fpsMaxBlocked) {
            TextView fpsMaxWarn = new TextView(this);
            fpsMaxWarn.setText(strT);
            fpsMaxWarn.setTextSize(2, 12.0f);
            fpsMaxWarn.setTextColor(COLOR_TEXT_WARNING);
            LinearLayout.LayoutParams fpsMaxWarnLp = new LinearLayout.LayoutParams(-1, -2);
            fpsMaxWarnLp.topMargin = dp(4.0f);
            unlock144TextCol.addView(fpsMaxWarn, fpsMaxWarnLp);
        }
        final MiuixSwitch unlock144Switch = new MiuixSwitch(this, !fpsMaxBlocked && modulePrefs.getBoolean(dev.openklimt.settings.RefreshRate144Hook.KEY_UNLOCK_144HZ, false));
        unlock144Switch.setEnabled(!fpsMaxBlocked);
        unlock144Switch.setClickable(!fpsMaxBlocked);
        unlock144Row.addView(unlock144Switch);
        if (!fpsMaxBlocked) {
            unlock144Row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (!SettingsActivity.this.mHasLspAccess) {
                        SettingsActivity.this.playInvalidShakeAnimation(unlock144Row);
                        Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "LSPosed access required"), 0).show();
                        return;
                    }
                    boolean enabled = !unlock144Switch.isChecked();
                    unlock144Switch.setChecked(enabled, true);
                    modulePrefs.edit().putBoolean(dev.openklimt.settings.RefreshRate144Hook.KEY_UNLOCK_144HZ, enabled).commit();
                    SettingsActivity.this.fixPermissions();
                    final boolean finalEnabled = enabled;
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                new ProcessBuilder("su", "-c",
                                        "settings put global " + dev.openklimt.settings.RefreshRate144Hook.GLOBAL_KEY_UNLOCK_144HZ
                                                + " " + (finalEnabled ? "1" : "0")
                                                + " && am force-stop com.android.settings")
                                        .start().waitFor();
                            } catch (Throwable th) {
                            }
                        }
                    }).start();
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, enabled ? "FPS Max unlock enabled" : "FPS Max unlock disabled"), 0).show();
                }
            });
        }
        boolean z = !this.mIsKlimtDevice;
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(0);
        linearLayout6.setGravity(16);
        linearLayout6.setBackground(createGroupedRowBackground());
        linearLayout6.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout6.setClickable(!z);
        linearLayout6.setFocusable(!z);
        linearLayout6.setEnabled(!z);
        if (z) {
            linearLayout6.setAlpha(0.42f);
            linearLayout6.setTag(2131427413, Boolean.TRUE);
        } else {
            attachPressScaleAnimation(linearLayout6);
        }
        linearLayout3.addView(linearLayout6);
        linearLayout3.addView(createDivider());
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams9.rightMargin = dp(16.0f);
        linearLayout6.addView(linearLayout7, layoutParams9);
        TextView textView6 = new TextView(this);
        textView6.setText(AppStrings.t(this, "Camera port fixes"));
        textView6.setTextSize(2, 16.5f);
        textView6.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView6.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout7.addView(textView6);
        TextView textView7 = new TextView(this);
        textView7.setText(AppStrings.t(this, "Patches camera/HAL SELinux denials and enables in-sensor zoom (2x-4.9x) for testing."));
        textView7.setTextSize(2, 13.0f);
        textView7.setTextColor(COLOR_TEXT_SECONDARY);
        textView7.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams10.topMargin = dp(4.0f);
        linearLayout7.addView(textView7, layoutParams10);
        if (z) {
            TextView textView8 = new TextView(this);
            textView8.setText(strT);
            textView8.setTextSize(2, 12.0f);
            textView8.setTextColor(COLOR_TEXT_WARNING);
            LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams11.topMargin = dp(4.0f);
            linearLayout7.addView(textView8, layoutParams11);
        }
        MiuixSwitch miuixSwitch2 = new MiuixSwitch(this, !z && modulePrefs.getBoolean(KEY_ENABLE_CAMERA_PORT_FIX, false));
        miuixSwitch2.setEnabled(!z);
        miuixSwitch2.setClickable(!z);
        linearLayout6.addView(miuixSwitch2);
        if (!z) {
            linearLayout6.setOnClickListener(new AnonymousClass70(linearLayout6, miuixSwitch2, modulePrefs));
        }
        boolean z2 = !this.mIsKlimtDevice;
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(0);
        linearLayout8.setGravity(16);
        linearLayout8.setBackground(createGroupedRowBackground());
        linearLayout8.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout8.setClickable(!z2);
        linearLayout8.setFocusable(!z2);
        linearLayout8.setEnabled(!z2);
        if (z2) {
            linearLayout8.setAlpha(0.42f);
            linearLayout8.setTag(2131427413, Boolean.TRUE);
        } else {
            attachPressScaleAnimation(linearLayout8);
        }
        linearLayout3.addView(linearLayout8);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams12.rightMargin = dp(16.0f);
        linearLayout8.addView(linearLayout9, layoutParams12);
        TextView textView9 = new TextView(this);
        textView9.setText(AppStrings.t(this, "Port cleanup"));
        textView9.setTextSize(2, 16.5f);
        textView9.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView9.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout9.addView(textView9);
        TextView textView10 = new TextView(this);
        textView10.setText(AppStrings.t(this, "Patches battery/audio/logd SELinux denials and silences vendor_touch_helper & IUrcc audit spam."));
        textView10.setTextSize(2, 13.0f);
        textView10.setTextColor(COLOR_TEXT_SECONDARY);
        textView10.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams13.topMargin = dp(4.0f);
        linearLayout9.addView(textView10, layoutParams13);
        if (z2) {
            TextView textView11 = new TextView(this);
            textView11.setText(strT);
            textView11.setTextSize(2, 12.0f);
            textView11.setTextColor(COLOR_TEXT_WARNING);
            LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams14.topMargin = dp(4.0f);
            linearLayout9.addView(textView11, layoutParams14);
        }
        MiuixSwitch miuixSwitch3 = new MiuixSwitch(this, !z2 && modulePrefs.getBoolean(KEY_ENABLE_PORT_CLEANUP, false));
        miuixSwitch3.setEnabled(!z2);
        miuixSwitch3.setClickable(!z2);
        linearLayout8.addView(miuixSwitch3);
        if (!z2) {
            linearLayout8.setOnClickListener(new AnonymousClass71(linearLayout8, miuixSwitch3, modulePrefs));
        }
        TextView textView12 = new TextView(this);
        textView12.setText(AppStrings.t(this, "Tip: Swipe up on the dockbar to open search"));
        textView12.setTextSize(2, 12.0f);
        textView12.setTextColor(COLOR_TEXT_SECONDARY);
        textView12.setGravity(17);
        LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams15.topMargin = dp(6.0f);
        layoutParams15.bottomMargin = dp(8.0f);
        layoutParams15.leftMargin = dp(16.0f);
        layoutParams15.rightMargin = dp(16.0f);
        linearLayout.addView(textView12, layoutParams15);
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        springScrollView.setClipChildren(false);
        springScrollView.setClipToPadding(false);
        this.mRootContainer.addView(springScrollView);
        SpringScrollView springScrollView2 = new SpringScrollView(this);
        springScrollView2.setFillViewport(true);
        springScrollView2.setBackgroundColor(0);
        springScrollView2.setOverScrollMode(0);
        springScrollView2.setClipChildren(false);
        springScrollView2.setClipToPadding(false);
        this.mModulesScrollView = springScrollView2;
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setOrientation(1);
        int modPadH = getTabletHorizontalPaddingPx(18);
        linearLayout10.setPadding(modPadH, dp(46.0f), modPadH, dp(100.0f));
        linearLayout10.setClipChildren(false);
        linearLayout10.setClipToPadding(false);
        springScrollView2.addView(linearLayout10);
        TextView textView13 = new TextView(this);
        textView13.setText(AppStrings.t(this, "Modules"));
        textView13.setTextSize(2, 28.0f);
        textView13.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView13.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams16 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams16.leftMargin = dp(6.0f);
        layoutParams16.bottomMargin = dp(18.0f);
        linearLayout10.addView(textView13, layoutParams16);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#1A34C759"));
        gradientDrawable.setCornerRadius(dp(12.0f));
        gradientDrawable.setStroke(dp(1.0f), Color.parseColor("#4D34C759"));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(Color.parseColor("#1AFF3B30"));
        gradientDrawable2.setCornerRadius(dp(12.0f));
        gradientDrawable2.setStroke(dp(1.0f), Color.parseColor("#4DFF3B30"));
        GradientDrawable gradientDrawable3 = new GradientDrawable();
        gradientDrawable3.setColor(Color.parseColor("#1AFF9500"));
        gradientDrawable3.setCornerRadius(dp(12.0f));
        gradientDrawable3.setStroke(dp(1.0f), Color.parseColor("#4DFF9500"));
        LinearLayout linearLayout11 = new LinearLayout(this);
        linearLayout11.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout11, 24.0f);
        linearLayout11.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(16.0f));
        linearLayout11.setClipChildren(false);
        linearLayout11.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams17 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams17.bottomMargin = dp(14.0f);
        linearLayout10.addView(linearLayout11, layoutParams17);
        LinearLayout linearLayout12 = new LinearLayout(this);
        linearLayout12.setOrientation(1);
        linearLayout12.setClipChildren(false);
        linearLayout12.setClipToPadding(false);
        linearLayout12.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        linearLayout11.addView(linearLayout12);
        this.mTweaksEntryRow = linearLayout12;
        linearLayout12.setAlpha(this.mHasRootAccess ? 1.0f : 0.42f);
        LinearLayout linearLayout13 = new LinearLayout(this);
        linearLayout13.setOrientation(0);
        linearLayout13.setGravity(16);
        linearLayout12.addView(linearLayout13, new LinearLayout.LayoutParams(-1, -2));
        TextView textView14 = new TextView(this);
        textView14.setText(AppStrings.t(this, "COS Tweaks"));
        textView14.setTextSize(2, 16.5f);
        textView14.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView14.setTextColor(COLOR_TEXT_PRIMARY);
        textView14.setSingleLine(false);
        textView14.setEllipsize(null);
        LinearLayout.LayoutParams layoutParams18 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams18.rightMargin = dp(12.0f);
        linearLayout13.addView(textView14, layoutParams18);
        TextView textView15 = new TextView(this);
        textView15.setTextSize(2, 11.5f);
        textView15.setTypeface(Typeface.DEFAULT_BOLD);
        textView15.setGravity(17);
        textView15.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 17) {
            textView15.setTextAlignment(4);
        }
        textView15.setIncludeFontPadding(false);
        textView15.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        textView15.setMinWidth(dp(76.0f));
        linearLayout13.addView(textView15, new LinearLayout.LayoutParams(-2, -2));
        TextView textView16 = new TextView(this);
        textView16.setText(AppStrings.t(this, "Additional tweaks for ColorOS 17+."));
        textView16.setTextSize(2, 13.0f);
        textView16.setTextColor(COLOR_TEXT_SECONDARY);
        textView16.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams19 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams19.topMargin = dp(4.0f);
        linearLayout12.addView(textView16, layoutParams19);
        TextView textView17 = new TextView(this);
        textView17.setText(AppStrings.t(this, "Original by: @x32db"));
        textView17.setTextSize(2, 12.0f);
        textView17.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams20 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams20.topMargin = dp(2.0f);
        linearLayout12.addView(textView17, layoutParams20);
        this.mTweaksLockHintView = new TextView(this);
        this.mTweaksLockHintView.setText(AppStrings.t(this, "Cant check installed modules without root access"));
        this.mTweaksLockHintView.setTextSize(2, 12.0f);
        this.mTweaksLockHintView.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams layoutParams21 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams21.topMargin = dp(4.0f);
        linearLayout12.addView(this.mTweaksLockHintView, layoutParams21);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setClipChildren(false);
        frameLayout.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams22 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams22.topMargin = dp(14.0f);
        linearLayout12.addView(frameLayout, layoutParams22);
        final ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Delete"), 4, 22.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton.setElevation(dp(2.0f));
            colorOsPillButton.setZ(2.0f);
        }
        colorOsPillButton.setVisibility(VIEW_SEARCH_BAR);
        FrameLayout.LayoutParams layoutParams23 = new FrameLayout.LayoutParams(-2, -2);
        layoutParams23.gravity = 19;
        frameLayout.addView(colorOsPillButton, layoutParams23);
        final ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Flash"), 3, 22.0f);
        colorOsPillButton2.setTextSizeSp(16.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton2.setElevation(dp(8.0f));
            colorOsPillButton2.setZ(12.0f);
        }
        FrameLayout.LayoutParams layoutParams24 = new FrameLayout.LayoutParams(-1, -2);
        layoutParams24.gravity = 19;
        frameLayout.addView(colorOsPillButton2, layoutParams24);
        final boolean[] zArr = {false};
        final boolean[] zArr2 = {false};
        frameLayout.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: dev.openklimt.SettingsActivity.72
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                int i9 = i3 - i;
                if (i9 > 0 && i9 != i7 - i5 && !zArr2[0]) {
                    int iDp = SettingsActivity.this.dp(10.0f);
                    int iRound = Math.round((i9 - iDp) * 0.58f);
                    int i10 = (i9 - iDp) - iRound;
                    int i11 = iDp + iRound;
                    FrameLayout.LayoutParams layoutParams25 = (FrameLayout.LayoutParams) colorOsPillButton2.getLayoutParams();
                    if (zArr[0]) {
                        if (layoutParams25 != null) {
                            layoutParams25.width = iRound;
                            colorOsPillButton2.setLayoutParams(layoutParams25);
                        }
                        FrameLayout.LayoutParams layoutParams26 = (FrameLayout.LayoutParams) colorOsPillButton.getLayoutParams();
                        if (layoutParams26 != null) {
                            layoutParams26.width = i10;
                            layoutParams26.leftMargin = i11;
                            colorOsPillButton.setLayoutParams(layoutParams26);
                            return;
                        }
                        return;
                    }
                    if (layoutParams25 != null && layoutParams25.width != -1) {
                        layoutParams25.width = -1;
                        colorOsPillButton2.setLayoutParams(layoutParams25);
                    }
                }
            }
        });
        AnonymousClass73 anonymousClass73 = new AnonymousClass73(frameLayout, colorOsPillButton2, colorOsPillButton, linearLayout11, textView15, new boolean[]{false}, zArr, new int[]{-1}, zArr2, gradientDrawable, gradientDrawable2);
        this.mRefreshTweaksState = anonymousClass73;
        colorOsPillButton2.setOnClickListener(new AnonymousClass74(linearLayout11, zArr2, zArr, frameLayout, colorOsPillButton2, colorOsPillButton, textView15, anonymousClass73));
        colorOsPillButton.setOnClickListener(new AnonymousClass75(linearLayout11, zArr2, frameLayout, colorOsPillButton2, colorOsPillButton, textView15, zArr, anonymousClass73));
        anonymousClass73.run();
        LinearLayout linearLayout14 = new LinearLayout(this);
        linearLayout14.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout14, 24.0f);
        linearLayout14.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(16.0f));
        linearLayout14.setClipChildren(false);
        linearLayout14.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams25 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams25.bottomMargin = dp(14.0f);
        linearLayout10.addView(linearLayout14, layoutParams25);
        LinearLayout linearLayout15 = new LinearLayout(this);
        linearLayout15.setOrientation(1);
        linearLayout15.setClipChildren(false);
        linearLayout15.setClipToPadding(false);
        linearLayout15.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        linearLayout14.addView(linearLayout15);
        this.mVolumeFixEntryRow = linearLayout15;
        linearLayout15.setAlpha(this.mHasRootAccess ? 1.0f : 0.42f);
        LinearLayout linearLayout16 = new LinearLayout(this);
        linearLayout16.setOrientation(0);
        linearLayout16.setGravity(16);
        linearLayout15.addView(linearLayout16, new LinearLayout.LayoutParams(-1, -2));
        TextView textView18 = new TextView(this);
        textView18.setText(AppStrings.t(this, "Fix The Low Volume"));
        textView18.setTextSize(2, 16.5f);
        textView18.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView18.setTextColor(COLOR_TEXT_PRIMARY);
        textView18.setSingleLine(false);
        textView18.setEllipsize(null);
        LinearLayout.LayoutParams layoutParams26 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams26.rightMargin = dp(12.0f);
        linearLayout16.addView(textView18, layoutParams26);
        TextView textView19 = new TextView(this);
        textView19.setTextSize(2, 11.5f);
        textView19.setTypeface(Typeface.DEFAULT_BOLD);
        textView19.setGravity(17);
        textView19.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 17) {
            textView19.setTextAlignment(4);
        }
        textView19.setIncludeFontPadding(false);
        textView19.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        textView19.setMinWidth(dp(76.0f));
        linearLayout16.addView(textView19, new LinearLayout.LayoutParams(-2, -2));
        TextView textView20 = new TextView(this);
        textView20.setText(AppStrings.t(this, "Fix low volume being too loud"));
        textView20.setTextSize(2, 13.0f);
        textView20.setTextColor(COLOR_TEXT_SECONDARY);
        textView20.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams27 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams27.topMargin = dp(4.0f);
        linearLayout15.addView(textView20, layoutParams27);
        this.mVolumeFixLockHintView = new TextView(this);
        this.mVolumeFixLockHintView.setText(AppStrings.t(this, "Cant check installed modules without root access"));
        this.mVolumeFixLockHintView.setTextSize(2, 12.0f);
        this.mVolumeFixLockHintView.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams layoutParams28 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams28.topMargin = dp(4.0f);
        linearLayout15.addView(this.mVolumeFixLockHintView, layoutParams28);
        ColorOsPillButton colorOsPillButton3 = new ColorOsPillButton(this, AppStrings.t(this, "Flash"), 3, 22.0f);
        colorOsPillButton3.setTextSizeSp(16.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton3.setElevation(dp(12.0f));
            colorOsPillButton3.setZ(100.0f);
        }
        colorOsPillButton3.bringToFront();
        LinearLayout.LayoutParams layoutParams29 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams29.topMargin = dp(14.0f);
        linearLayout15.addView(colorOsPillButton3, layoutParams29);
        boolean[] zArr3 = {false};
        AnonymousClass76 anonymousClass76 = new AnonymousClass76(textView19, colorOsPillButton3, zArr3, gradientDrawable, gradientDrawable2);
        this.mRefreshVolumeFixState = anonymousClass76;
        colorOsPillButton3.setOnClickListener(new AnonymousClass77(linearLayout14, new boolean[]{false}, zArr3, colorOsPillButton3, textView19, anonymousClass76));
        anonymousClass76.run();
        LinearLayout linearLayout17 = new LinearLayout(this);
        linearLayout17.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout17, 24.0f);
        linearLayout17.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(16.0f));
        linearLayout17.setClipChildren(false);
        linearLayout17.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams30 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams30.bottomMargin = dp(14.0f);
        linearLayout10.addView(linearLayout17, layoutParams30);
        LinearLayout linearLayout18 = new LinearLayout(this);
        linearLayout18.setOrientation(1);
        linearLayout18.setClipChildren(false);
        linearLayout18.setClipToPadding(false);
        linearLayout18.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        linearLayout17.addView(linearLayout18);
        boolean z3 = !this.mIsKlimtDevice;
        this.mFlashlightEntryRow = linearLayout18;
        linearLayout18.setAlpha((!this.mHasRootAccess || z3) ? 0.42f : 1.0f);
        LinearLayout linearLayout19 = new LinearLayout(this);
        linearLayout19.setOrientation(0);
        linearLayout19.setGravity(16);
        linearLayout18.addView(linearLayout19, new LinearLayout.LayoutParams(-1, -2));
        TextView textView21 = new TextView(this);
        textView21.setText(AppStrings.t(this, "Flashlight Module (KlimtTFix)"));
        textView21.setTextSize(2, 16.5f);
        textView21.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView21.setTextColor(COLOR_TEXT_PRIMARY);
        textView21.setSingleLine(false);
        textView21.setEllipsize(null);
        LinearLayout.LayoutParams layoutParams31 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams31.rightMargin = dp(12.0f);
        linearLayout19.addView(textView21, layoutParams31);
        TextView textView22 = new TextView(this);
        textView22.setTextSize(2, 11.5f);
        textView22.setTypeface(Typeface.DEFAULT_BOLD);
        textView22.setGravity(17);
        textView22.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 17) {
            textView22.setTextAlignment(4);
        }
        textView22.setIncludeFontPadding(false);
        textView22.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        textView22.setMinWidth(dp(76.0f));
        linearLayout19.addView(textView22, new LinearLayout.LayoutParams(-2, -2));
        TextView textView23 = new TextView(this);
        textView23.setText(AppStrings.t(this, "Flash a module to make Torch brightness work correctly!"));
        textView23.setTextSize(2, 13.0f);
        textView23.setTextColor(COLOR_TEXT_SECONDARY);
        textView23.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams32 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams32.topMargin = dp(4.0f);
        linearLayout18.addView(textView23, layoutParams32);
        this.mFlashlightLockHintView = new TextView(this);
        this.mFlashlightLockHintView.setText(AppStrings.t(this, z3 ? "Only available for Xiaomi 15T Pro" : "Cant check installed modules without root access"));
        this.mFlashlightLockHintView.setTextSize(2, 12.0f);
        this.mFlashlightLockHintView.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams layoutParams33 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams33.topMargin = dp(4.0f);
        linearLayout18.addView(this.mFlashlightLockHintView, layoutParams33);
        ColorOsPillButton colorOsPillButton4 = new ColorOsPillButton(this, AppStrings.t(this, "Flash"), 3, 22.0f);
        colorOsPillButton4.setTextSizeSp(16.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton4.setElevation(dp(12.0f));
            colorOsPillButton4.setZ(100.0f);
        }
        colorOsPillButton4.bringToFront();
        if (z3) {
            colorOsPillButton4.setEnabled(false);
            colorOsPillButton4.setClickable(false);
            colorOsPillButton4.setFocusable(false);
        }
        LinearLayout.LayoutParams layoutParams34 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams34.topMargin = dp(14.0f);
        linearLayout18.addView(colorOsPillButton4, layoutParams34);
        boolean[] zArr4 = {false};
        boolean[] zArr5 = {false};
        AnonymousClass78 anonymousClass78 = new AnonymousClass78(z3, textView22, colorOsPillButton4, zArr4, gradientDrawable, gradientDrawable2);
        this.mRefreshFlashlightState = anonymousClass78;
        if (!z3) {
            colorOsPillButton4.setOnClickListener(new AnonymousClass79(linearLayout17, zArr5, zArr4, colorOsPillButton4, textView22, anonymousClass78));
        }
        anonymousClass78.run();
        LinearLayout linearLayout20 = new LinearLayout(this);
        linearLayout20.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout20, 24.0f);
        linearLayout20.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(16.0f));
        linearLayout20.setClipChildren(false);
        linearLayout20.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams35 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams35.bottomMargin = z3 ? dp(14.0f) : dp(26.0f);
        linearLayout10.addView(linearLayout20, layoutParams35);
        if (z3) {
            linearLayout10.removeView(linearLayout17);
            layoutParams30.bottomMargin = dp(26.0f);
            linearLayout10.addView(linearLayout17, layoutParams30);
        }
        LinearLayout linearLayout21 = new LinearLayout(this);
        linearLayout21.setOrientation(1);
        linearLayout21.setClipChildren(false);
        linearLayout21.setClipToPadding(false);
        linearLayout21.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        linearLayout20.addView(linearLayout21);
        this.mRingModeEntryRow = linearLayout21;
        linearLayout21.setAlpha(this.mHasRootAccess ? 1.0f : 0.42f);
        LinearLayout linearLayout22 = new LinearLayout(this);
        linearLayout22.setOrientation(0);
        linearLayout22.setGravity(16);
        linearLayout21.addView(linearLayout22, new LinearLayout.LayoutParams(-1, -2));
        TextView textView24 = new TextView(this);
        textView24.setText(AppStrings.t(this, "Ringing Mode Vibration Sync"));
        textView24.setTextSize(2, 16.5f);
        textView24.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView24.setTextColor(COLOR_TEXT_PRIMARY);
        textView24.setSingleLine(false);
        textView24.setEllipsize(null);
        LinearLayout.LayoutParams layoutParams36 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams36.rightMargin = dp(12.0f);
        linearLayout22.addView(textView24, layoutParams36);
        TextView textView25 = new TextView(this);
        textView25.setTextSize(2, 11.5f);
        textView25.setTypeface(Typeface.DEFAULT_BOLD);
        textView25.setGravity(17);
        textView25.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 17) {
            textView25.setTextAlignment(4);
        }
        textView25.setIncludeFontPadding(false);
        textView25.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        textView25.setMinWidth(dp(76.0f));
        linearLayout22.addView(textView25, new LinearLayout.LayoutParams(-2, -2));
        TextView textView26 = new TextView(this);
        textView26.setText(AppStrings.t(this, "Fixes the problem where notifications randomly start vibrating with vibrate mode off."));
        textView26.setTextSize(2, 13.0f);
        textView26.setTextColor(COLOR_TEXT_SECONDARY);
        textView26.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams37 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams37.topMargin = dp(4.0f);
        linearLayout21.addView(textView26, layoutParams37);
        this.mRingModeLockHintView = new TextView(this);
        this.mRingModeLockHintView.setText(AppStrings.t(this, "Cant check installed modules without root access"));
        this.mRingModeLockHintView.setTextSize(2, 12.0f);
        this.mRingModeLockHintView.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams layoutParams38 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams38.topMargin = dp(4.0f);
        linearLayout21.addView(this.mRingModeLockHintView, layoutParams38);
        ColorOsPillButton colorOsPillButton5 = new ColorOsPillButton(this, AppStrings.t(this, "Flash"), 3, 22.0f);
        colorOsPillButton5.setTextSizeSp(16.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsPillButton5.setElevation(dp(12.0f));
            colorOsPillButton5.setZ(100.0f);
        }
        colorOsPillButton5.bringToFront();
        LinearLayout.LayoutParams layoutParams39 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams39.topMargin = dp(14.0f);
        linearLayout21.addView(colorOsPillButton5, layoutParams39);
        boolean[] zArr6 = {false};
        AnonymousClass80 anonymousClass80 = new AnonymousClass80(textView25, colorOsPillButton5, zArr6, gradientDrawable, gradientDrawable2);
        this.mRefreshRingModeState = anonymousClass80;
        colorOsPillButton5.setOnClickListener(new AnonymousClass81(linearLayout20, new boolean[]{false}, zArr6, colorOsPillButton5, textView25, anonymousClass80));
        anonymousClass80.run();
        final LinearLayout vibroPanelCard = new LinearLayout(this);
        vibroPanelCard.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(vibroPanelCard, 24.0f);
        vibroPanelCard.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(16.0f));
        vibroPanelCard.setClipChildren(false);
        vibroPanelCard.setClipToPadding(false);
        LinearLayout.LayoutParams vibroCardLp = new LinearLayout.LayoutParams(-1, -2);
        vibroCardLp.bottomMargin = dp(26.0f);
        linearLayout10.addView(vibroPanelCard, vibroCardLp);
        LinearLayout vibroInner = new LinearLayout(this);
        vibroInner.setOrientation(1);
        vibroInner.setClipChildren(false);
        vibroInner.setClipToPadding(false);
        vibroInner.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        vibroPanelCard.addView(vibroInner);
        final boolean vibroRestricted = !this.mIsKlimtDevice;
        this.mVibroPatchEntryRow = vibroInner;
        vibroInner.setAlpha((!this.mHasRootAccess || vibroRestricted) ? 0.42f : 1.0f);
        LinearLayout vibroHeader = new LinearLayout(this);
        vibroHeader.setOrientation(0);
        vibroHeader.setGravity(16);
        vibroInner.addView(vibroHeader, new LinearLayout.LayoutParams(-1, -2));
        TextView vibroTitle = new TextView(this);
        vibroTitle.setText(AppStrings.t(this, "Vibration Patch (Klimt Vibration patch)"));
        vibroTitle.setTextSize(2, 16.5f);
        vibroTitle.setTypeface(Typeface.create("sans-serif-medium", 0));
        vibroTitle.setTextColor(COLOR_TEXT_PRIMARY);
        vibroTitle.setSingleLine(false);
        vibroTitle.setEllipsize(null);
        LinearLayout.LayoutParams vibroTitleLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        vibroTitleLp.rightMargin = dp(12.0f);
        vibroHeader.addView(vibroTitle, vibroTitleLp);
        final TextView vibroBadge = new TextView(this);
        vibroBadge.setTextSize(2, 11.5f);
        vibroBadge.setTypeface(Typeface.DEFAULT_BOLD);
        vibroBadge.setGravity(17);
        vibroBadge.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 17) {
            vibroBadge.setTextAlignment(4);
        }
        vibroBadge.setIncludeFontPadding(false);
        vibroBadge.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        vibroBadge.setMinWidth(dp(76.0f));
        vibroHeader.addView(vibroBadge, new LinearLayout.LayoutParams(-2, -2));
        TextView vibroDesc = new TextView(this);
        vibroDesc.setText(AppStrings.t(this, "Triggers SiH688x continuous buzz on incoming notification, ringtone, and alarm vibrations when ColorOS RTP waveforms are dropped."));
        vibroDesc.setTextSize(2, 13.0f);
        vibroDesc.setTextColor(COLOR_TEXT_SECONDARY);
        vibroDesc.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams vibroDescLp = new LinearLayout.LayoutParams(-1, -2);
        vibroDescLp.topMargin = dp(4.0f);
        vibroInner.addView(vibroDesc, vibroDescLp);
        this.mVibroPatchLockHintView = new TextView(this);
        this.mVibroPatchLockHintView.setText(AppStrings.t(this, vibroRestricted ? "Only available for Xiaomi 15T Pro" : "Cant check installed modules without root access"));
        this.mVibroPatchLockHintView.setTextSize(2, 12.0f);
        this.mVibroPatchLockHintView.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams vibroHintLp = new LinearLayout.LayoutParams(-1, -2);
        vibroHintLp.topMargin = dp(4.0f);
        vibroInner.addView(this.mVibroPatchLockHintView, vibroHintLp);
        final ColorOsPillButton vibroBtn = new ColorOsPillButton(this, AppStrings.t(this, "Flash"), 3, 22.0f);
        vibroBtn.setTextSizeSp(16.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            vibroBtn.setElevation(dp(12.0f));
            vibroBtn.setZ(100.0f);
        }
        vibroBtn.bringToFront();
        if (vibroRestricted) {
            vibroBtn.setEnabled(false);
            vibroBtn.setClickable(false);
            vibroBtn.setFocusable(false);
        }
        LinearLayout.LayoutParams vibroBtnLp = new LinearLayout.LayoutParams(-1, -2);
        vibroBtnLp.topMargin = dp(14.0f);
        vibroInner.addView(vibroBtn, vibroBtnLp);
        final boolean[] vibroInstalled = {false};
        final boolean[] vibroBusy = {false};
        final GradientDrawable vibroGreenBg = gradientDrawable;
        final GradientDrawable vibroRedBg = gradientDrawable2;
        final Runnable refreshVibro = new Runnable() {
            @Override
            public void run() {
                if (vibroRestricted) {
                    SettingsActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            SettingsActivity.this.mVibroPatchLockHintView.setText(AppStrings.t(SettingsActivity.this, "Only available for Xiaomi 15T Pro"));
                            SettingsActivity.this.mVibroPatchLockHintView.setVisibility(0);
                            vibroBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                            vibroBtn.setEnabled(false);
                            vibroBtn.setClickable(false);
                            vibroBtn.setFocusable(false);
                            vibroBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                            vibroBtn.setStyle(3);
                        }
                    });
                    return;
                }
                if (!SettingsActivity.this.mHasRootAccess) {
                    SettingsActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            SettingsActivity.this.mVibroPatchLockHintView.setVisibility(0);
                            vibroBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                            vibroBtn.setEnabled(true);
                            vibroBtn.setAlpha(1.0f);
                            vibroBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                            vibroBtn.setStyle(3);
                        }
                    });
                    return;
                }
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final boolean installed = SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_VIBRO_PATCH);
                        SettingsActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                vibroInstalled[0] = installed;
                                SettingsActivity.this.mVibroPatchLockHintView.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                vibroBtn.setEnabled(true);
                                vibroBtn.setAlpha(1.0f);
                                vibroBadge.setVisibility(0);
                                if (installed) {
                                    vibroBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                                    vibroBadge.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                                    vibroBadge.setBackground(vibroGreenBg);
                                    vibroBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                                    vibroBtn.setStyle(4);
                                } else {
                                    vibroBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                                    vibroBadge.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                                    vibroBadge.setBackground(vibroRedBg);
                                    vibroBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                                    vibroBtn.setStyle(3);
                                }
                                vibroBadge.requestLayout();
                            }
                        });
                    }
                }).start();
            }
        };
        this.mRefreshVibroPatchState = refreshVibro;
        if (!vibroRestricted) {
            vibroBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!SettingsActivity.this.mHasRootAccess) {
                        SettingsActivity.this.playInvalidShakeAnimation(vibroPanelCard);
                        Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to manage modules"), 0).show();
                    } else if (!vibroBusy[0]) {
                        if (vibroInstalled[0]) {
                            SettingsActivity.this.showDeleteModuleConfirmation(AppStrings.t(SettingsActivity.this, "Delete Vibration Patch?"), AppStrings.t(SettingsActivity.this, "Are you sure you want to delete the Klimt Vibration patch module? A reboot will be required to revert changes."), new Runnable() {
                                @Override
                                public void run() {
                                    if (!vibroBusy[0]) {
                                        vibroBusy[0] = true;
                                        SettingsActivity.this.playModuleButtonMorphAnimation(vibroBtn, vibroBadge, false, new Runnable() {
                                            @Override
                                            public void run() {
                                                vibroBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                                                vibroBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                                            }
                                        });
                                        new Thread(new Runnable() {
                                            @Override
                                            public void run() {
                                                final boolean uninst = SettingsActivity.this.uninstallBundledVibroPatchModule();
                                                final boolean gone = !SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_VIBRO_PATCH);
                                                SettingsActivity.this.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        vibroBusy[0] = false;
                                                        if (uninst || gone) {
                                                            vibroInstalled[0] = false;
                                                        }
                                                        refreshVibro.run();
                                                    }
                                                });
                                            }
                                        }).start();
                                    }
                                }
                            });
                            return;
                        }
                        vibroBusy[0] = true;
                        SettingsActivity.this.playModuleButtonMorphAnimation(vibroBtn, vibroBadge, true, new Runnable() {
                            @Override
                            public void run() {
                                vibroBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                                vibroBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                            }
                        });
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                final boolean ok = SettingsActivity.this.installBundledVibroPatchModule() || SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_VIBRO_PATCH);
                                SettingsActivity.this.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        vibroBusy[0] = false;
                                        if (ok) {
                                            vibroInstalled[0] = true;
                                            SettingsActivity.this.showRebootFab();
                                        }
                                        refreshVibro.run();
                                    }
                                });
                            }
                        }).start();
                    }
                }
            });
        }
        refreshVibro.run();
        linearLayout10.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        final ColorOsGlassButton colorOsGlassButton = new ColorOsGlassButton(this, 1, 27.0f, 28);
        colorOsGlassButton.setIconTint(-1);
        this.mRebootFab = colorOsGlassButton;
        FrameLayout.LayoutParams layoutParams40 = new FrameLayout.LayoutParams(dp(54.0f), dp(54.0f));
        layoutParams40.gravity = 85;
        layoutParams40.rightMargin = dp(24.0f);
        layoutParams40.bottomMargin = dp(84.0f);
        colorOsGlassButton.setLayoutParams(layoutParams40);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsGlassButton.setZ(100.0f);
        }
        colorOsGlassButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.82
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.showRebootConfirmationDialog(AppStrings.t(SettingsActivity.this, "Reboot Device?"), AppStrings.t(SettingsActivity.this, "A reboot is required to apply the installed module changes. Do you want to reboot now?"));
            }
        });
        colorOsGlassButton.setVisibility(isRebootFabPending() ? 0 : VIEW_SEARCH_BAR);
        this.mRootContainer.addView(colorOsGlassButton);
        int i = getResources().getDisplayMetrics().widthPixels;
        springScrollView2.setVisibility(0);
        springScrollView2.setTranslationX(i * 1.25f);
        this.mRootContainer.addView(springScrollView2, 2);
        View viewBuildAboutPageView = buildAboutPageView();
        viewBuildAboutPageView.setVisibility(0);
        viewBuildAboutPageView.setTranslationX(i * 1.25f);
        this.mAboutScrollView = viewBuildAboutPageView;
        this.mRootContainer.addView(viewBuildAboutPageView, 3);
        this.mMainTabViews = new View[]{springScrollView, springScrollView2, viewBuildAboutPageView};
        final ColorOsAppBarBlurView colorOsAppBarBlurView = new ColorOsAppBarBlurView(this, COLOR_BG, !sIsLightTheme, 0.0f);
        FrameLayout.LayoutParams layoutParams41 = new FrameLayout.LayoutParams(-1, dp(72.0f));
        layoutParams41.gravity = 48;
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsAppBarBlurView.setElevation(dp(4.0f));
        }
        this.mRootContainer.addView(colorOsAppBarBlurView, 4, layoutParams41);
        if (Build.VERSION.SDK_INT >= 23) {
            final float fDp = dp(36.0f);
            springScrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: dev.openklimt.SettingsActivity.83
                @Override // android.view.View.OnScrollChangeListener
                public void onScrollChange(View view, int i2, int i3, int i4, int i5) {
                    if (SettingsActivity.this.mMainTabIndex == 0) {
                        colorOsAppBarBlurView.setBlurFraction(Math.min(1.0f, Math.max(0.0f, i3 / fDp)));
                    }
                }
            });
            springScrollView2.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: dev.openklimt.SettingsActivity.84
                @Override // android.view.View.OnScrollChangeListener
                public void onScrollChange(View view, int i2, int i3, int i4, int i5) {
                    if (SettingsActivity.this.mMainTabIndex == 1) {
                        colorOsAppBarBlurView.setBlurFraction(Math.min(1.0f, Math.max(0.0f, i3 / fDp)));
                    }
                }
            });
            viewBuildAboutPageView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: dev.openklimt.SettingsActivity.85
                @Override // android.view.View.OnScrollChangeListener
                public void onScrollChange(View view, int i2, int i3, int i4, int i5) {
                    if (SettingsActivity.this.mMainTabIndex == 2) {
                        colorOsAppBarBlurView.setBlurFraction(Math.min(1.0f, Math.max(0.0f, i3 / fDp)));
                    }
                }
            });
        }
        ColorOsFloatingBar colorOsFloatingBar = new ColorOsFloatingBar(this);
        int barW = i >= dp(600.0f) ? dp(320.0f) : dp(286.0f);
        FrameLayout.LayoutParams layoutParams42 = new FrameLayout.LayoutParams(barW, dp(54.0f));
        layoutParams42.gravity = 81;
        layoutParams42.bottomMargin = dp(16.0f);
        colorOsFloatingBar.setLayoutParams(layoutParams42);
        int i2 = getModulePrefs().getInt(KEY_DEFAULT_TAB, 0);
        if (i2 < 0 || i2 > 2) {
            i2 = 0;
        }
        colorOsFloatingBar.setSelectedIndex(i2, false);
        this.mMainTabIndex = i2;
        settleMainPageTo(i2, 0L);
        this.mMainTabListener = new ColorOsFloatingBar.OnTabSelectedListener() { // from class: dev.openklimt.SettingsActivity.86
            @Override // dev.openklimt.ui.onextbox.ColorOsFloatingBar.OnTabSelectedListener
            public void onTabSelected(int i3) {
                int i4 = SettingsActivity.this.mMainTabIndex;
                SettingsActivity.this.mMainTabIndex = i3;
                if (i4 != i3 && SettingsActivity.this.mMainTabViews != null && i3 >= 0 && i3 < SettingsActivity.this.mMainTabViews.length) {
                    colorOsAppBarBlurView.setBlurFraction(Math.min(1.0f, Math.max(0.0f, SettingsActivity.this.mMainTabViews[i3].getScrollY() / SettingsActivity.this.dp(36.0f))));
                    if (!SettingsActivity.this.mSettlingFromDrag) {
                        SettingsActivity.this.settleMainPageTo(i3, 280L);
                    } else {
                        colorOsGlassButton.setVisibility(((i3 == 0 || i3 == 1) && SettingsActivity.this.isRebootFabPending()) ? 0 : SettingsActivity.VIEW_SEARCH_BAR);
                    }
                }
            }
        };
        colorOsFloatingBar.setOnTabSelectedListener(this.mMainTabListener);
        colorOsFloatingBar.setOnPullUpSearchListener(new ColorOsFloatingBar.OnPullUpSearchListener() { // from class: dev.openklimt.SettingsActivity.87
            @Override // dev.openklimt.ui.onextbox.ColorOsFloatingBar.OnPullUpSearchListener
            public void onPullUpUpdate(float f, float f2, float f3, float f4, float f5) {
                DockSearchMorph dockSearchMorphEnsureDockSearchMorph;
                if (SettingsActivity.this.mCurrentView == 0) {
                    if ((SettingsActivity.this.mDockSearchMorph == null || !SettingsActivity.this.mDockSearchMorph.isCommitted()) && (dockSearchMorphEnsureDockSearchMorph = SettingsActivity.this.ensureDockSearchMorph()) != null) {
                        dockSearchMorphEnsureDockSearchMorph.setPull(f);
                    }
                }
            }

            @Override // dev.openklimt.ui.onextbox.ColorOsFloatingBar.OnPullUpSearchListener
            public void onPullUpRip(float f, float f2, float f3, float f4, float f5) {
                DockSearchMorph dockSearchMorphEnsureDockSearchMorph;
                if (SettingsActivity.this.mCurrentView == 0 && (dockSearchMorphEnsureDockSearchMorph = SettingsActivity.this.ensureDockSearchMorph()) != null) {
                    dockSearchMorphEnsureDockSearchMorph.commit(f);
                }
            }

            @Override // dev.openklimt.ui.onextbox.ColorOsFloatingBar.OnPullUpSearchListener
            public void onPullUpCancel() {
                if (SettingsActivity.this.mDockSearchMorph != null && !SettingsActivity.this.mDockSearchMorph.isCommitted()) {
                    SettingsActivity.this.mDockSearchMorph.cancelPull();
                }
            }
        });
        this.mFloatingBottomBar = colorOsFloatingBar;
        request120Fps(colorOsFloatingBar);
        this.mRootContainer.addView(colorOsFloatingBar);
        updateStatus();
        if (sPendingReopenAppSettings) {
            sPendingReopenAppSettings = false;
            sPendingSkipAppSettingsAnim = true;
            if (sPendingMainTabIndex >= 0 && sPendingMainTabIndex <= 2) {
                int i3 = sPendingMainTabIndex;
                sPendingMainTabIndex = -1;
                colorOsFloatingBar.setSelectedIndex(i3, false);
                this.mMainTabIndex = i3;
                settleMainPageTo(i3, 0L);
            }
            showAppSettingsPage();
            if (sThemeTransitionBitmap != null && !sThemeTransitionBitmap.isRecycled()) {
                final Bitmap bitmap = sThemeTransitionBitmap;
                final boolean z4 = sThemeTransitionToDark;
                sThemeTransitionBitmap = null;
                View view = new View(this) { // from class: dev.openklimt.SettingsActivity.88
                    private Object distortShader;
                    private Method mCreateRuntimeEff;
                    private Method mSetFloat1;
                    private Method mSetFloat2;
                    private Method mSetRenderEff;
                    private final View selfView = this;
                    private float wipeT = 0.0f;
                    private final Paint bmpPaint = new Paint(3);
                    private final Paint maskPaint = new Paint(1);
                    private final Paint haloPaint = new Paint(1);
                    private final PorterDuffXfermode dstOut = new PorterDuffXfermode(PorterDuff.Mode.DST_OUT);
                    private final String DISTORT_AGSL = "uniform shader content;\nuniform float2 uCenter;\nuniform float uRadius;\nuniform float uBandWidth;\nuniform float uStrength;\nhalf4 main(float2 coord) {\n    float2 delta = coord - uCenter;\n    float dist = length(delta);\n    float diff = dist - uRadius;\n    float t = clamp(abs(diff) / max(uBandWidth, 1.0), 0.0, 1.0);\n    float bell = (1.0 - t * t);\n    bell = bell * bell;\n    float2 dir = dist > 1.0 ? (delta / dist) : float2(0.0, 0.0);\n    float shift = sin((diff / max(uBandWidth, 1.0)) * 3.1415926) * bell * uStrength;\n    return content.eval(coord - dir * shift);\n}\n";

                    {
                        if (Build.VERSION.SDK_INT >= 33) {
                            try {
                                Class<?> cls = Class.forName("android.graphics.RuntimeShader");
                                Class<?> cls2 = Class.forName("android.graphics.RenderEffect");
                                this.distortShader = cls.getConstructor(String.class).newInstance("uniform shader content;\nuniform float2 uCenter;\nuniform float uRadius;\nuniform float uBandWidth;\nuniform float uStrength;\nhalf4 main(float2 coord) {\n    float2 delta = coord - uCenter;\n    float dist = length(delta);\n    float diff = dist - uRadius;\n    float t = clamp(abs(diff) / max(uBandWidth, 1.0), 0.0, 1.0);\n    float bell = (1.0 - t * t);\n    bell = bell * bell;\n    float2 dir = dist > 1.0 ? (delta / dist) : float2(0.0, 0.0);\n    float shift = sin((diff / max(uBandWidth, 1.0)) * 3.1415926) * bell * uStrength;\n    return content.eval(coord - dir * shift);\n}\n");
                                this.mSetFloat2 = cls.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE);
                                this.mSetFloat1 = cls.getMethod("setFloatUniform", String.class, Float.TYPE);
                                this.mCreateRuntimeEff = cls2.getMethod("createRuntimeShaderEffect", cls, String.class);
                                this.mSetRenderEff = View.class.getMethod("setRenderEffect", cls2);
                            } catch (Throwable th) {
                                this.distortShader = null;
                            }
                        }
                        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                        valueAnimatorOfFloat.setDuration(1650L);
                        if (Build.VERSION.SDK_INT >= 21) {
                            valueAnimatorOfFloat.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
                        } else {
                            valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator(1.8f));
                        }
                        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.88.1
                            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                wipeT = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                invalidate();
                            }
                        });
                        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.88.2
                            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                            public void onAnimationEnd(Animator animator) {
                                if (mSetRenderEff != null && SettingsActivity.this.mRootContainer != null) {
                                    try {
                                        mSetRenderEff.invoke(SettingsActivity.this.mRootContainer, null);
                                    } catch (Throwable th2) {
                                    }
                                }
                                if (getParent() instanceof ViewGroup) {
                                    ((ViewGroup) getParent()).removeView(selfView);
                                }
                                if (!bitmap.isRecycled()) {
                                    bitmap.recycle();
                                }
                            }
                        });
                        valueAnimatorOfFloat.start();
                    }

                    /* JADX INFO: Access modifiers changed from: private */
                    public View haloOverlayThis() {
                        return this;
                    }

                    @Override // android.view.View
                    protected void onDraw(Canvas canvas) {
                        float f;
                        float f2;
                        int width = getWidth();
                        int height = getHeight();
                        if (width > 0 && height > 0) {
                            if (SettingsActivity.sThemeTransitionOriginX >= 0.0f) {
                                f = SettingsActivity.sThemeTransitionOriginX;
                            } else {
                                f = width;
                            }
                            if (SettingsActivity.sThemeTransitionOriginY >= 0.0f) {
                                f2 = SettingsActivity.sThemeTransitionOriginY;
                            } else {
                                f2 = 0.0f;
                            }
                            float fDp2 = SettingsActivity.this.dp(110.0f);
                            float fMax = Math.max(Math.max((float) Math.hypot(f, f2), (float) Math.hypot(width - f, f2)), Math.max((float) Math.hypot(f, height - f2), (float) Math.hypot(width - f, height - f2))) + (1.2f * fDp2);
                            float f3 = fMax * this.wipeT;
                            if (f3 < fMax && !bitmap.isRecycled()) {
                                int iSaveLayer = canvas.saveLayer(0.0f, 0.0f, width, height, null);
                                canvas.drawBitmap(bitmap, 0.0f, 0.0f, this.bmpPaint);
                                float fMax2 = Math.max(2.0f, f3 + fDp2);
                                float fMax3 = Math.max(0.0f, (f3 - fDp2) / fMax2);
                                this.maskPaint.setXfermode(this.dstOut);
                                this.maskPaint.setShader(new RadialGradient(f, f2, fMax2, new int[]{-1, -1, 16777215}, new float[]{0.0f, fMax3, 1.0f}, Shader.TileMode.CLAMP));
                                canvas.drawCircle(f, f2, fMax2, this.maskPaint);
                                this.maskPaint.setShader(null);
                                this.maskPaint.setXfermode(null);
                                canvas.restoreToCount(iSaveLayer);
                            }
                            float fDp3 = SettingsActivity.this.dp(130.0f);
                            float fMax4 = Math.max(2.0f, f3 + fDp3);
                            float fMax5 = Math.max(0.0f, (f3 - fDp3) / fMax4);
                            float fMax6 = Math.max(0.001f + fMax5, Math.min(0.998f, f3 / fMax4));
                            float f4 = fMax5 + ((fMax6 - fMax5) * 0.5f);
                            float f5 = fMax6 + ((1.0f - fMax6) * 0.5f);
                            float fSin = ((float) Math.sin(((double) Math.min(1.0f, this.wipeT * 1.15f)) * 3.141592653589793d * 0.5d)) * (1.0f - Math.max(0.0f, (this.wipeT - 0.78f) / 0.22f));
                            int i4 = z4 ? 395277 : 16777215;
                            int i5 = 939524096 | i4;
                            this.haloPaint.setShader(new RadialGradient(f, f2, fMax4, new int[]{0, i5, (-2013265920) | i4, i5, 0}, new float[]{fMax5, f4, fMax6, f5, 1.0f}, Shader.TileMode.CLAMP));
                            this.haloPaint.setAlpha(Math.round(255.0f * fSin));
                            canvas.drawCircle(f, f2, fMax4, this.haloPaint);
                            if (this.distortShader != null && SettingsActivity.this.mRootContainer != null) {
                                try {
                                    this.mSetFloat2.invoke(this.distortShader, "uCenter", Float.valueOf(f), Float.valueOf(f2));
                                    this.mSetFloat1.invoke(this.distortShader, "uRadius", Float.valueOf(f3));
                                    this.mSetFloat1.invoke(this.distortShader, "uBandWidth", Float.valueOf(SettingsActivity.this.dp(115.0f)));
                                    this.mSetFloat1.invoke(this.distortShader, "uStrength", Float.valueOf(SettingsActivity.this.dp(28.0f) * fSin));
                                    this.mSetRenderEff.invoke(SettingsActivity.this.mRootContainer, this.mCreateRuntimeEff.invoke(null, this.distortShader, "content"));
                                } catch (Throwable th) {
                                }
                            }
                        }
                    }
                };
                if (Build.VERSION.SDK_INT >= 21) {
                    view.setElevation(dp(120.0f));
                }
                this.mRootContainer.addView(view, new FrameLayout.LayoutParams(-1, -1));
                return;
            }
            return;
        }
        if (!getModulePrefs().getBoolean("first_setup_completed", false)) {
            showFirstTimeVerificationOverlay(linearLayout);
        } else {
            playCascadedEntrance(linearLayout, 20L);
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$70, reason: invalid class name */
    class AnonymousClass70 implements View.OnClickListener {
        final /* synthetic */ LinearLayout val$cameraFixCard;
        final /* synthetic */ MiuixSwitch val$cameraFixSwitch;
        final /* synthetic */ SharedPreferences val$thermalPrefs;

        AnonymousClass70(LinearLayout linearLayout, MiuixSwitch miuixSwitch, SharedPreferences sharedPreferences) {
            this.val$cameraFixCard = linearLayout;
            this.val$cameraFixSwitch = miuixSwitch;
            this.val$thermalPrefs = sharedPreferences;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$cameraFixCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required"), 0).show();
                return;
            }
            final boolean z = this.val$cameraFixSwitch.isChecked() ? false : true;
            this.val$cameraFixSwitch.setChecked(z, true);
            this.val$thermalPrefs.edit().putBoolean(SettingsActivity.KEY_ENABLE_CAMERA_PORT_FIX, z).commit();
            SettingsActivity.this.fixPermissions();
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.70.1
                @Override // java.lang.Runnable
                public void run() {
                    String str;
                    if (z) {
                        str = "mkdir -p /data/adb/service.d; cat << 'EOF' > /data/adb/service.d/openklimt_camera_fix.sh\n#!/system/bin/sh\ni=0\nwhile [ \"$(getprop sys.boot_completed)\" != \"1\" ] && [ $i -lt 30 ]; do sleep 1; i=$((i+1)); done\nSEPOL=$(command -v ksud || ls /data/adb/ksu/bin/ksud 2>/dev/null)\nif [ -n \"$SEPOL\" ]; then\n  \"$SEPOL\" sepolicy patch \"allow platform_app_36 vendor_data_file dir { read open getattr search }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow platform_app_36 vendor_data_file file { read write open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow platform_app_36 unlabeled filesystem { getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera default_prop file { read open getattr map }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera system_mtk_audio_prop file { read open getattr map }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera hal_graphics_allocator_default_tmpfs file { ioctl getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allowxperm mtk_hal_camera hal_graphics_allocator_default_tmpfs file ioctl 0x6201\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera graphics_config_prop file { read open getattr map }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera unlabeled filesystem { getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera camera_config_prop file { read open getattr map }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera procfs_memory file { read open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera sysfs dir { read open getattr search }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow mtk_hal_camera sys_thermal_torch_real_level file { write open getattr }\" >/dev/null 2>&1\nfi\nRPROP=$(command -v resetprop || ls /data/adb/ksu/bin/resetprop 2>/dev/null)\nif [ -n \"$RPROP\" ]; then\n  \"$RPROP\" ro.vendor.camera.insensorzoom.support 1 >/dev/null 2>&1\n  \"$RPROP\" vendor.camera.mdp.dre.enable 1 >/dev/null 2>&1\n  \"$RPROP\" vendor.camera.mdp.cz.enable 1 >/dev/null 2>&1\nfi\nEOF\nchmod 755 /data/adb/service.d/openklimt_camera_fix.sh; /system/bin/sh /data/adb/service.d/openklimt_camera_fix.sh; am force-stop com.android.camera";
                    } else {
                        str = "rm -f /data/adb/service.d/openklimt_camera_fix.sh; RPROP=$(command -v resetprop || ls /data/adb/ksu/bin/resetprop 2>/dev/null); [ -n \"$RPROP\" ] && \"$RPROP\" ro.vendor.camera.insensorzoom.support 0 >/dev/null 2>&1; [ -n \"$RPROP\" ] && \"$RPROP\" vendor.camera.mdp.dre.enable 0 >/dev/null 2>&1; [ -n \"$RPROP\" ] && \"$RPROP\" vendor.camera.mdp.cz.enable 0 >/dev/null 2>&1; am force-stop com.android.camera";
                    }
                    try {
                        new ProcessBuilder("su", "-c", str).start().waitFor();
                    } catch (Throwable th) {
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.70.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, z ? "Camera port fixes enabled" : "Camera port fixes disabled"), 0).show();
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$71, reason: invalid class name */
    class AnonymousClass71 implements View.OnClickListener {
        final /* synthetic */ LinearLayout val$portCleanupCard;
        final /* synthetic */ MiuixSwitch val$portCleanupSwitch;
        final /* synthetic */ SharedPreferences val$thermalPrefs;

        AnonymousClass71(LinearLayout linearLayout, MiuixSwitch miuixSwitch, SharedPreferences sharedPreferences) {
            this.val$portCleanupCard = linearLayout;
            this.val$portCleanupSwitch = miuixSwitch;
            this.val$thermalPrefs = sharedPreferences;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$portCleanupCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required"), 0).show();
                return;
            }
            final boolean z = this.val$portCleanupSwitch.isChecked() ? false : true;
            this.val$portCleanupSwitch.setChecked(z, true);
            this.val$thermalPrefs.edit().putBoolean(SettingsActivity.KEY_ENABLE_PORT_CLEANUP, z).commit();
            SettingsActivity.this.fixPermissions();
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.71.1
                @Override // java.lang.Runnable
                public void run() {
                    String str;
                    if (z) {
                        str = "mkdir -p /data/adb/service.d; cat << 'EOF' > /data/adb/service.d/openklimt_port_cleanup.sh\n#!/system/bin/sh\ni=0\nwhile [ \"$(getprop sys.boot_completed)\" != \"1\" ] && [ $i -lt 30 ]; do sleep 1; i=$((i+1)); done\nSEPOL=$(command -v ksud || ls /data/adb/ksu/bin/ksud 2>/dev/null)\nif [ -n \"$SEPOL\" ]; then\n  \"$SEPOL\" sepolicy patch \"allow system_server sysfs_battery_supply file { read open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow hal_batteryantiaging_default sysfs_ti_battery dir { search read open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow hal_batteryantiaging_default sysfs_wireless_supply dir { search read open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow audioserver debug_data_file dir { search getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"allow logd bluetooth_prop file { read open getattr map }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"dontaudit vendor_touch_helper vendor_sysfs_displayfeature dir { search }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"dontaudit vendor_touch_helper vendor_sysfs_displayfeature file { read open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"dontaudit vendor_touch_helper system_data_file file { read open getattr }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"dontaudit vendor_touch_helper vendor_touch_helper capability { dac_read_search }\" >/dev/null 2>&1\n  \"$SEPOL\" sepolicy patch \"dontaudit system_server default_android_service service_manager { find }\" >/dev/null 2>&1\nfi\nEOF\nchmod 755 /data/adb/service.d/openklimt_port_cleanup.sh; /system/bin/sh /data/adb/service.d/openklimt_port_cleanup.sh";
                    } else {
                        str = "rm -f /data/adb/service.d/openklimt_port_cleanup.sh";
                    }
                    try {
                        new ProcessBuilder("su", "-c", str).start().waitFor();
                    } catch (Throwable th) {
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.71.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, z ? "Port cleanup enabled" : "Port cleanup disabled (reboot to revert SELinux)"), 0).show();
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$73, reason: invalid class name */
    class AnonymousClass73 implements Runnable {
        final /* synthetic */ GradientDrawable val$greenBadgeBg;
        final /* synthetic */ boolean[] val$isTweaksBusyHolder;
        final /* synthetic */ boolean[] val$isTweaksInstalledHolder;
        final /* synthetic */ boolean[] val$isTweaksRefreshingHolder;
        final /* synthetic */ GradientDrawable val$redBadgeBg;
        final /* synthetic */ FrameLayout val$tweaksBtnContainer;
        final /* synthetic */ ColorOsPillButton val$tweaksDeleteBtn;
        final /* synthetic */ int[] val$tweaksInitialStateHolder;
        final /* synthetic */ ColorOsPillButton val$tweaksOpenBtn;
        final /* synthetic */ LinearLayout val$tweaksPanelCard;
        final /* synthetic */ TextView val$tweaksStatusBadge;

        AnonymousClass73(FrameLayout frameLayout, ColorOsPillButton colorOsPillButton, ColorOsPillButton colorOsPillButton2, LinearLayout linearLayout, TextView textView, boolean[] zArr, boolean[] zArr2, int[] iArr, boolean[] zArr3, GradientDrawable gradientDrawable, GradientDrawable gradientDrawable2) {
            this.val$tweaksBtnContainer = frameLayout;
            this.val$tweaksOpenBtn = colorOsPillButton;
            this.val$tweaksDeleteBtn = colorOsPillButton2;
            this.val$tweaksPanelCard = linearLayout;
            this.val$tweaksStatusBadge = textView;
            this.val$isTweaksRefreshingHolder = zArr;
            this.val$isTweaksInstalledHolder = zArr2;
            this.val$tweaksInitialStateHolder = iArr;
            this.val$isTweaksBusyHolder = zArr3;
            this.val$greenBadgeBg = gradientDrawable;
            this.val$redBadgeBg = gradientDrawable2;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.73.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Build.VERSION.SDK_INT >= 19) {
                            ChangeBounds changeBounds = new ChangeBounds();
                            changeBounds.setDuration(300L);
                            changeBounds.setInterpolator(SettingsActivity.this.getSpringInterpolator());
                            changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksBtnContainer, true);
                            changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksOpenBtn, true);
                            changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksDeleteBtn, true);
                            TransitionManager.beginDelayedTransition(AnonymousClass73.this.val$tweaksPanelCard, changeBounds);
                        }
                        SettingsActivity.this.mTweaksLockHintView.setVisibility(0);
                        AnonymousClass73.this.val$tweaksStatusBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                        AnonymousClass73.this.val$tweaksOpenBtn.animate().cancel();
                        AnonymousClass73.this.val$tweaksDeleteBtn.animate().cancel();
                        AnonymousClass73.this.val$tweaksOpenBtn.setTranslationX(0.0f);
                        AnonymousClass73.this.val$tweaksDeleteBtn.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) AnonymousClass73.this.val$tweaksOpenBtn.getLayoutParams();
                        if (layoutParams != null) {
                            layoutParams.width = -1;
                            AnonymousClass73.this.val$tweaksOpenBtn.setLayoutParams(layoutParams);
                        }
                        AnonymousClass73.this.val$tweaksOpenBtn.setEnabled(true);
                        AnonymousClass73.this.val$tweaksOpenBtn.setAlpha(1.0f);
                        AnonymousClass73.this.val$tweaksOpenBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                        AnonymousClass73.this.val$tweaksOpenBtn.setStyle(3);
                    }
                });
            } else if (!this.val$isTweaksRefreshingHolder[0]) {
                this.val$isTweaksRefreshingHolder[0] = true;
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.73.2
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.checkAndCleanupTweaksLeftoversSync();
                        final boolean zIsModuleInstalledSync = SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_TWEAKS);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.73.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass73.this.val$isTweaksRefreshingHolder[0] = false;
                                boolean z = AnonymousClass73.this.val$isTweaksInstalledHolder[0];
                                boolean z2 = AnonymousClass73.this.val$tweaksInitialStateHolder[0] == -1;
                                AnonymousClass73.this.val$tweaksInitialStateHolder[0] = zIsModuleInstalledSync ? 1 : 0;
                                AnonymousClass73.this.val$isTweaksInstalledHolder[0] = zIsModuleInstalledSync;
                                if (Build.VERSION.SDK_INT >= 19) {
                                    ChangeBounds changeBounds = new ChangeBounds();
                                    changeBounds.setDuration(300L);
                                    changeBounds.setInterpolator(SettingsActivity.this.getSpringInterpolator());
                                    changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksBtnContainer, true);
                                    changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksOpenBtn, true);
                                    changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksDeleteBtn, true);
                                    changeBounds.excludeTarget((View) AnonymousClass73.this.val$tweaksStatusBadge, true);
                                    TransitionManager.beginDelayedTransition(AnonymousClass73.this.val$tweaksPanelCard, changeBounds);
                                    if (AnonymousClass73.this.val$tweaksPanelCard.getParent() instanceof ViewGroup) {
                                        TransitionManager.beginDelayedTransition((ViewGroup) AnonymousClass73.this.val$tweaksPanelCard.getParent(), changeBounds);
                                    }
                                }
                                SettingsActivity.this.mTweaksLockHintView.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                AnonymousClass73.this.val$tweaksStatusBadge.setVisibility(0);
                                if (!z2 && z != zIsModuleInstalledSync && !AnonymousClass73.this.val$isTweaksBusyHolder[0]) {
                                    SettingsActivity.this.playTweaksSplitMorphAnimation(AnonymousClass73.this.val$tweaksBtnContainer, AnonymousClass73.this.val$tweaksOpenBtn, AnonymousClass73.this.val$tweaksDeleteBtn, AnonymousClass73.this.val$tweaksStatusBadge, zIsModuleInstalledSync, null);
                                    return;
                                }
                                int width = AnonymousClass73.this.val$tweaksBtnContainer.getWidth() > 0 ? AnonymousClass73.this.val$tweaksBtnContainer.getWidth() : SettingsActivity.this.getResources().getDisplayMetrics().widthPixels - SettingsActivity.this.dp(76.0f);
                                int iDp = SettingsActivity.this.dp(10.0f);
                                int iRound = Math.round((width - iDp) * 0.58f);
                                int i = (width - iDp) - iRound;
                                int i2 = iDp + iRound;
                                AnonymousClass73.this.val$tweaksOpenBtn.animate().cancel();
                                AnonymousClass73.this.val$tweaksDeleteBtn.animate().cancel();
                                AnonymousClass73.this.val$tweaksOpenBtn.setTranslationX(0.0f);
                                AnonymousClass73.this.val$tweaksOpenBtn.setScaleX(1.0f);
                                AnonymousClass73.this.val$tweaksOpenBtn.setScaleY(1.0f);
                                if (zIsModuleInstalledSync) {
                                    AnonymousClass73.this.val$tweaksStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                                    AnonymousClass73.this.val$tweaksStatusBadge.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                                    AnonymousClass73.this.val$tweaksStatusBadge.setBackground(AnonymousClass73.this.val$greenBadgeBg);
                                    FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) AnonymousClass73.this.val$tweaksOpenBtn.getLayoutParams();
                                    if (layoutParams != null) {
                                        layoutParams.width = iRound;
                                        AnonymousClass73.this.val$tweaksOpenBtn.setLayoutParams(layoutParams);
                                    }
                                    AnonymousClass73.this.val$tweaksOpenBtn.setEnabled(true);
                                    AnonymousClass73.this.val$tweaksOpenBtn.setAlpha(1.0f);
                                    AnonymousClass73.this.val$tweaksOpenBtn.setText(SettingsActivity.this.isTweaksRebootPending() ? AppStrings.t(SettingsActivity.this, "Reboot") : AppStrings.t(SettingsActivity.this, "Open"));
                                    AnonymousClass73.this.val$tweaksOpenBtn.setStyle(3);
                                    FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) AnonymousClass73.this.val$tweaksDeleteBtn.getLayoutParams();
                                    if (layoutParams2 != null) {
                                        layoutParams2.width = i;
                                        layoutParams2.leftMargin = i2;
                                        AnonymousClass73.this.val$tweaksDeleteBtn.setLayoutParams(layoutParams2);
                                    }
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setTranslationX(0.0f);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setScaleX(1.0f);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setScaleY(1.0f);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setAlpha(1.0f);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setVisibility(0);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setEnabled(true);
                                } else {
                                    AnonymousClass73.this.val$tweaksStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                                    AnonymousClass73.this.val$tweaksStatusBadge.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                                    AnonymousClass73.this.val$tweaksStatusBadge.setBackground(AnonymousClass73.this.val$redBadgeBg);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setTranslationX(0.0f);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setScaleX(1.0f);
                                    AnonymousClass73.this.val$tweaksDeleteBtn.setScaleY(1.0f);
                                    FrameLayout.LayoutParams layoutParams3 = (FrameLayout.LayoutParams) AnonymousClass73.this.val$tweaksOpenBtn.getLayoutParams();
                                    if (layoutParams3 != null) {
                                        layoutParams3.width = -1;
                                        AnonymousClass73.this.val$tweaksOpenBtn.setLayoutParams(layoutParams3);
                                    }
                                    AnonymousClass73.this.val$tweaksOpenBtn.setEnabled(true);
                                    AnonymousClass73.this.val$tweaksOpenBtn.setAlpha(1.0f);
                                    AnonymousClass73.this.val$tweaksOpenBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                                    AnonymousClass73.this.val$tweaksOpenBtn.setStyle(3);
                                }
                                AnonymousClass73.this.val$tweaksOpenBtn.requestLayout();
                                AnonymousClass73.this.val$tweaksBtnContainer.requestLayout();
                            }
                        });
                    }
                }).start();
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$74, reason: invalid class name */
    class AnonymousClass74 implements View.OnClickListener {
        final /* synthetic */ boolean[] val$isTweaksBusyHolder;
        final /* synthetic */ boolean[] val$isTweaksInstalledHolder;
        final /* synthetic */ Runnable val$refreshTweaksState;
        final /* synthetic */ FrameLayout val$tweaksBtnContainer;
        final /* synthetic */ ColorOsPillButton val$tweaksDeleteBtn;
        final /* synthetic */ ColorOsPillButton val$tweaksOpenBtn;
        final /* synthetic */ LinearLayout val$tweaksPanelCard;
        final /* synthetic */ TextView val$tweaksStatusBadge;

        AnonymousClass74(LinearLayout linearLayout, boolean[] zArr, boolean[] zArr2, FrameLayout frameLayout, ColorOsPillButton colorOsPillButton, ColorOsPillButton colorOsPillButton2, TextView textView, Runnable runnable) {
            this.val$tweaksPanelCard = linearLayout;
            this.val$isTweaksBusyHolder = zArr;
            this.val$isTweaksInstalledHolder = zArr2;
            this.val$tweaksBtnContainer = frameLayout;
            this.val$tweaksOpenBtn = colorOsPillButton;
            this.val$tweaksDeleteBtn = colorOsPillButton2;
            this.val$tweaksStatusBadge = textView;
            this.val$refreshTweaksState = runnable;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$tweaksPanelCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to manage modules"), 0).show();
                return;
            }
            if (!this.val$isTweaksBusyHolder[0]) {
                if (this.val$isTweaksInstalledHolder[0]) {
                    if (SettingsActivity.this.isTweaksRebootPending()) {
                        SettingsActivity.this.showRebootConfirmationDialog(AppStrings.t(SettingsActivity.this, "Reboot Device?"), AppStrings.t(SettingsActivity.this, "COS Tweaks was installed. Reboot your device to activate the module and open Tweaks settings."));
                        return;
                    } else {
                        SettingsActivity.this.showTweaksWebUiPage();
                        return;
                    }
                }
                this.val$isTweaksBusyHolder[0] = true;
                SettingsActivity.this.markTweaksRebootPending();
                SettingsActivity.this.playTweaksSplitMorphAnimation(this.val$tweaksBtnContainer, this.val$tweaksOpenBtn, this.val$tweaksDeleteBtn, this.val$tweaksStatusBadge, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.74.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AnonymousClass74.this.val$tweaksStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                    }
                });
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.74.2
                    @Override // java.lang.Runnable
                    public void run() {
                        final boolean z = SettingsActivity.this.installBundledModule(SettingsActivity.ASSET_TWEAKS_ZIP, SettingsActivity.MODULE_ID_TWEAKS) || SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_TWEAKS);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.74.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass74.this.val$isTweaksBusyHolder[0] = false;
                                if (!z) {
                                    SettingsActivity.this.clearTweaksRebootPending();
                                } else {
                                    AnonymousClass74.this.val$isTweaksInstalledHolder[0] = true;
                                    SettingsActivity.this.markTweaksRebootPending();
                                    SettingsActivity.this.showRebootFab();
                                }
                                AnonymousClass74.this.val$refreshTweaksState.run();
                            }
                        });
                    }
                }).start();
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$75, reason: invalid class name */
    class AnonymousClass75 implements View.OnClickListener {
        final /* synthetic */ boolean[] val$isTweaksBusyHolder;
        final /* synthetic */ boolean[] val$isTweaksInstalledHolder;
        final /* synthetic */ Runnable val$refreshTweaksState;
        final /* synthetic */ FrameLayout val$tweaksBtnContainer;
        final /* synthetic */ ColorOsPillButton val$tweaksDeleteBtn;
        final /* synthetic */ ColorOsPillButton val$tweaksOpenBtn;
        final /* synthetic */ LinearLayout val$tweaksPanelCard;
        final /* synthetic */ TextView val$tweaksStatusBadge;

        AnonymousClass75(LinearLayout linearLayout, boolean[] zArr, FrameLayout frameLayout, ColorOsPillButton colorOsPillButton, ColorOsPillButton colorOsPillButton2, TextView textView, boolean[] zArr2, Runnable runnable) {
            this.val$tweaksPanelCard = linearLayout;
            this.val$isTweaksBusyHolder = zArr;
            this.val$tweaksBtnContainer = frameLayout;
            this.val$tweaksOpenBtn = colorOsPillButton;
            this.val$tweaksDeleteBtn = colorOsPillButton2;
            this.val$tweaksStatusBadge = textView;
            this.val$isTweaksInstalledHolder = zArr2;
            this.val$refreshTweaksState = runnable;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$tweaksPanelCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to manage modules"), 0).show();
            } else if (!this.val$isTweaksBusyHolder[0]) {
                SettingsActivity.this.showDeleteModuleConfirmation(AppStrings.t(SettingsActivity.this, "Delete COS Tweaks?"), AppStrings.t(SettingsActivity.this, "Are you sure you want to delete the COS Tweaks module? This will remove it from system modules."), new AnonymousClass1());
            }
        }

        /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$75$1, reason: invalid class name */
        class AnonymousClass1 implements Runnable {
            AnonymousClass1() {
            }

            @Override // java.lang.Runnable
            public void run() {
                if (!AnonymousClass75.this.val$isTweaksBusyHolder[0]) {
                    AnonymousClass75.this.val$isTweaksBusyHolder[0] = true;
                    SettingsActivity.this.playTweaksSplitMorphAnimation(AnonymousClass75.this.val$tweaksBtnContainer, AnonymousClass75.this.val$tweaksOpenBtn, AnonymousClass75.this.val$tweaksDeleteBtn, AnonymousClass75.this.val$tweaksStatusBadge, false, new Runnable() { // from class: dev.openklimt.SettingsActivity.75.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass75.this.val$tweaksStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                        }
                    });
                    new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.75.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            final boolean zUninstallBundledModule = SettingsActivity.this.uninstallBundledModule(SettingsActivity.MODULE_ID_TWEAKS);
                            final boolean z = !SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_TWEAKS);
                            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.75.1.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AnonymousClass75.this.val$isTweaksBusyHolder[0] = false;
                                    if (zUninstallBundledModule || z) {
                                        AnonymousClass75.this.val$isTweaksInstalledHolder[0] = false;
                                        SettingsActivity.this.clearTweaksRebootPending();
                                    }
                                    AnonymousClass75.this.val$refreshTweaksState.run();
                                }
                            });
                        }
                    }).start();
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$76, reason: invalid class name */
    class AnonymousClass76 implements Runnable {
        final /* synthetic */ GradientDrawable val$greenBadgeBg;
        final /* synthetic */ boolean[] val$isVolumeFixInstalledHolder;
        final /* synthetic */ GradientDrawable val$redBadgeBg;
        final /* synthetic */ ColorOsPillButton val$volumeFixActionBtn;
        final /* synthetic */ TextView val$volumeFixStatusBadge;

        AnonymousClass76(TextView textView, ColorOsPillButton colorOsPillButton, boolean[] zArr, GradientDrawable gradientDrawable, GradientDrawable gradientDrawable2) {
            this.val$volumeFixStatusBadge = textView;
            this.val$volumeFixActionBtn = colorOsPillButton;
            this.val$isVolumeFixInstalledHolder = zArr;
            this.val$greenBadgeBg = gradientDrawable;
            this.val$redBadgeBg = gradientDrawable2;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.76.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.mVolumeFixLockHintView.setVisibility(0);
                        AnonymousClass76.this.val$volumeFixStatusBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                        AnonymousClass76.this.val$volumeFixActionBtn.setEnabled(true);
                        AnonymousClass76.this.val$volumeFixActionBtn.setAlpha(1.0f);
                        AnonymousClass76.this.val$volumeFixActionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                        AnonymousClass76.this.val$volumeFixActionBtn.setStyle(3);
                    }
                });
            } else {
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.76.2
                    @Override // java.lang.Runnable
                    public void run() {
                        final boolean zIsModuleInstalledSync = SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_VOLUME_FIX);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.76.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass76.this.val$isVolumeFixInstalledHolder[0] = zIsModuleInstalledSync;
                                SettingsActivity.this.mVolumeFixLockHintView.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                AnonymousClass76.this.val$volumeFixActionBtn.setEnabled(true);
                                AnonymousClass76.this.val$volumeFixActionBtn.setAlpha(1.0f);
                                AnonymousClass76.this.val$volumeFixStatusBadge.setVisibility(0);
                                if (zIsModuleInstalledSync) {
                                    AnonymousClass76.this.val$volumeFixStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                                    AnonymousClass76.this.val$volumeFixStatusBadge.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                                    AnonymousClass76.this.val$volumeFixStatusBadge.setBackground(AnonymousClass76.this.val$greenBadgeBg);
                                    AnonymousClass76.this.val$volumeFixActionBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                                    AnonymousClass76.this.val$volumeFixActionBtn.setStyle(4);
                                } else {
                                    AnonymousClass76.this.val$volumeFixStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                                    AnonymousClass76.this.val$volumeFixStatusBadge.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                                    AnonymousClass76.this.val$volumeFixStatusBadge.setBackground(AnonymousClass76.this.val$redBadgeBg);
                                    AnonymousClass76.this.val$volumeFixActionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                                    AnonymousClass76.this.val$volumeFixActionBtn.setStyle(3);
                                }
                                AnonymousClass76.this.val$volumeFixStatusBadge.requestLayout();
                            }
                        });
                    }
                }).start();
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$77, reason: invalid class name */
    class AnonymousClass77 implements View.OnClickListener {
        final /* synthetic */ boolean[] val$isVolumeFixBusyHolder;
        final /* synthetic */ boolean[] val$isVolumeFixInstalledHolder;
        final /* synthetic */ Runnable val$refreshVolumeFixState;
        final /* synthetic */ ColorOsPillButton val$volumeFixActionBtn;
        final /* synthetic */ LinearLayout val$volumeFixPanelCard;
        final /* synthetic */ TextView val$volumeFixStatusBadge;

        AnonymousClass77(LinearLayout linearLayout, boolean[] zArr, boolean[] zArr2, ColorOsPillButton colorOsPillButton, TextView textView, Runnable runnable) {
            this.val$volumeFixPanelCard = linearLayout;
            this.val$isVolumeFixBusyHolder = zArr;
            this.val$isVolumeFixInstalledHolder = zArr2;
            this.val$volumeFixActionBtn = colorOsPillButton;
            this.val$volumeFixStatusBadge = textView;
            this.val$refreshVolumeFixState = runnable;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$volumeFixPanelCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to manage modules"), 0).show();
            } else if (!this.val$isVolumeFixBusyHolder[0]) {
                if (this.val$isVolumeFixInstalledHolder[0]) {
                    SettingsActivity.this.showDeleteModuleConfirmation(new AnonymousClass3());
                    return;
                }
                this.val$isVolumeFixBusyHolder[0] = true;
                SettingsActivity.this.playModuleButtonMorphAnimation(this.val$volumeFixActionBtn, this.val$volumeFixStatusBadge, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.77.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AnonymousClass77.this.val$volumeFixActionBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                        AnonymousClass77.this.val$volumeFixStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                    }
                });
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.77.2
                    @Override // java.lang.Runnable
                    public void run() {
                        final boolean z = SettingsActivity.this.installBundledVolumeFixModule() || SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_VOLUME_FIX);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.77.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass77.this.val$isVolumeFixBusyHolder[0] = false;
                                if (z) {
                                    AnonymousClass77.this.val$isVolumeFixInstalledHolder[0] = true;
                                    SettingsActivity.this.showRebootFab();
                                }
                                AnonymousClass77.this.val$refreshVolumeFixState.run();
                            }
                        });
                    }
                }).start();
            }
        }

        /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$77$3, reason: invalid class name */
        class AnonymousClass3 implements Runnable {
            AnonymousClass3() {
            }

            @Override // java.lang.Runnable
            public void run() {
                if (!AnonymousClass77.this.val$isVolumeFixBusyHolder[0]) {
                    AnonymousClass77.this.val$isVolumeFixBusyHolder[0] = true;
                    SettingsActivity.this.playModuleButtonMorphAnimation(AnonymousClass77.this.val$volumeFixActionBtn, AnonymousClass77.this.val$volumeFixStatusBadge, false, new Runnable() { // from class: dev.openklimt.SettingsActivity.77.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass77.this.val$volumeFixActionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                            AnonymousClass77.this.val$volumeFixStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                        }
                    });
                    new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.77.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            final boolean zUninstallBundledVolumeFixModule = SettingsActivity.this.uninstallBundledVolumeFixModule();
                            final boolean z = !SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_VOLUME_FIX);
                            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.77.3.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AnonymousClass77.this.val$isVolumeFixBusyHolder[0] = false;
                                    if (zUninstallBundledVolumeFixModule || z) {
                                        AnonymousClass77.this.val$isVolumeFixInstalledHolder[0] = false;
                                    }
                                    AnonymousClass77.this.val$refreshVolumeFixState.run();
                                }
                            });
                        }
                    }).start();
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$78, reason: invalid class name */
    class AnonymousClass78 implements Runnable {
        final /* synthetic */ ColorOsPillButton val$actionBtn;
        final /* synthetic */ boolean val$flashlightRestricted;
        final /* synthetic */ GradientDrawable val$greenBadgeBg;
        final /* synthetic */ boolean[] val$isInstalledHolder;
        final /* synthetic */ GradientDrawable val$redBadgeBg;
        final /* synthetic */ TextView val$statusBadge;

        AnonymousClass78(boolean z, TextView textView, ColorOsPillButton colorOsPillButton, boolean[] zArr, GradientDrawable gradientDrawable, GradientDrawable gradientDrawable2) {
            this.val$flashlightRestricted = z;
            this.val$statusBadge = textView;
            this.val$actionBtn = colorOsPillButton;
            this.val$isInstalledHolder = zArr;
            this.val$greenBadgeBg = gradientDrawable;
            this.val$redBadgeBg = gradientDrawable2;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (!this.val$flashlightRestricted) {
                if (!SettingsActivity.this.mHasRootAccess) {
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.78.2
                        @Override // java.lang.Runnable
                        public void run() {
                            SettingsActivity.this.mFlashlightLockHintView.setVisibility(0);
                            AnonymousClass78.this.val$statusBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                            AnonymousClass78.this.val$actionBtn.setEnabled(true);
                            AnonymousClass78.this.val$actionBtn.setAlpha(1.0f);
                            AnonymousClass78.this.val$actionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                            AnonymousClass78.this.val$actionBtn.setStyle(3);
                        }
                    });
                    return;
                } else {
                    new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.78.3
                        @Override // java.lang.Runnable
                        public void run() {
                            final boolean zIsModuleInstalledSync = SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_FLASHLIGHT);
                            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.78.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AnonymousClass78.this.val$isInstalledHolder[0] = zIsModuleInstalledSync;
                                    SettingsActivity.this.mFlashlightLockHintView.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                    AnonymousClass78.this.val$actionBtn.setEnabled(true);
                                    AnonymousClass78.this.val$actionBtn.setAlpha(1.0f);
                                    AnonymousClass78.this.val$statusBadge.setVisibility(0);
                                    if (zIsModuleInstalledSync) {
                                        AnonymousClass78.this.val$statusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                                        AnonymousClass78.this.val$statusBadge.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                                        AnonymousClass78.this.val$statusBadge.setBackground(AnonymousClass78.this.val$greenBadgeBg);
                                        AnonymousClass78.this.val$actionBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                                        AnonymousClass78.this.val$actionBtn.setStyle(4);
                                    } else {
                                        AnonymousClass78.this.val$statusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                                        AnonymousClass78.this.val$statusBadge.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                                        AnonymousClass78.this.val$statusBadge.setBackground(AnonymousClass78.this.val$redBadgeBg);
                                        AnonymousClass78.this.val$actionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                                        AnonymousClass78.this.val$actionBtn.setStyle(3);
                                    }
                                    AnonymousClass78.this.val$statusBadge.requestLayout();
                                }
                            });
                        }
                    }).start();
                    return;
                }
            }
            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.78.1
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.this.mFlashlightLockHintView.setText(AppStrings.t(SettingsActivity.this, "Only available for Xiaomi 15T Pro"));
                    SettingsActivity.this.mFlashlightLockHintView.setVisibility(0);
                    AnonymousClass78.this.val$statusBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                    AnonymousClass78.this.val$actionBtn.setEnabled(false);
                    AnonymousClass78.this.val$actionBtn.setClickable(false);
                    AnonymousClass78.this.val$actionBtn.setFocusable(false);
                    AnonymousClass78.this.val$actionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                    AnonymousClass78.this.val$actionBtn.setStyle(3);
                }
            });
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$79, reason: invalid class name */
    class AnonymousClass79 implements View.OnClickListener {
        final /* synthetic */ ColorOsPillButton val$actionBtn;
        final /* synthetic */ LinearLayout val$flashlightPanelCard;
        final /* synthetic */ boolean[] val$isBusyHolder;
        final /* synthetic */ boolean[] val$isInstalledHolder;
        final /* synthetic */ Runnable val$refreshModuleState;
        final /* synthetic */ TextView val$statusBadge;

        AnonymousClass79(LinearLayout linearLayout, boolean[] zArr, boolean[] zArr2, ColorOsPillButton colorOsPillButton, TextView textView, Runnable runnable) {
            this.val$flashlightPanelCard = linearLayout;
            this.val$isBusyHolder = zArr;
            this.val$isInstalledHolder = zArr2;
            this.val$actionBtn = colorOsPillButton;
            this.val$statusBadge = textView;
            this.val$refreshModuleState = runnable;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$flashlightPanelCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to manage modules"), 0).show();
            } else if (!this.val$isBusyHolder[0]) {
                if (this.val$isInstalledHolder[0]) {
                    SettingsActivity.this.showDeleteModuleConfirmation(new AnonymousClass3());
                    return;
                }
                this.val$isBusyHolder[0] = true;
                SettingsActivity.this.playModuleButtonMorphAnimation(this.val$actionBtn, this.val$statusBadge, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.79.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AnonymousClass79.this.val$actionBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                        AnonymousClass79.this.val$statusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                    }
                });
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.79.2
                    @Override // java.lang.Runnable
                    public void run() {
                        final boolean z = SettingsActivity.this.installBundledTorchFixModule() || SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_FLASHLIGHT);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.79.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass79.this.val$isBusyHolder[0] = false;
                                if (z) {
                                    AnonymousClass79.this.val$isInstalledHolder[0] = true;
                                    SettingsActivity.this.showRebootFab();
                                }
                                AnonymousClass79.this.val$refreshModuleState.run();
                            }
                        });
                    }
                }).start();
            }
        }

        /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$79$3, reason: invalid class name */
        class AnonymousClass3 implements Runnable {
            AnonymousClass3() {
            }

            @Override // java.lang.Runnable
            public void run() {
                if (!AnonymousClass79.this.val$isBusyHolder[0]) {
                    AnonymousClass79.this.val$isBusyHolder[0] = true;
                    SettingsActivity.this.playModuleButtonMorphAnimation(AnonymousClass79.this.val$actionBtn, AnonymousClass79.this.val$statusBadge, false, new Runnable() { // from class: dev.openklimt.SettingsActivity.79.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass79.this.val$actionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                            AnonymousClass79.this.val$statusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                        }
                    });
                    new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.79.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            final boolean zUninstallBundledTorchFixModule = SettingsActivity.this.uninstallBundledTorchFixModule();
                            final boolean z = !SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_FLASHLIGHT);
                            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.79.3.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AnonymousClass79.this.val$isBusyHolder[0] = false;
                                    if (zUninstallBundledTorchFixModule || z) {
                                        AnonymousClass79.this.val$isInstalledHolder[0] = false;
                                    }
                                    AnonymousClass79.this.val$refreshModuleState.run();
                                }
                            });
                        }
                    }).start();
                }
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$80, reason: invalid class name */
    class AnonymousClass80 implements Runnable {
        final /* synthetic */ GradientDrawable val$greenBadgeBg;
        final /* synthetic */ boolean[] val$isRingModeInstalledHolder;
        final /* synthetic */ GradientDrawable val$redBadgeBg;
        final /* synthetic */ ColorOsPillButton val$ringModeActionBtn;
        final /* synthetic */ TextView val$ringModeStatusBadge;

        AnonymousClass80(TextView textView, ColorOsPillButton colorOsPillButton, boolean[] zArr, GradientDrawable gradientDrawable, GradientDrawable gradientDrawable2) {
            this.val$ringModeStatusBadge = textView;
            this.val$ringModeActionBtn = colorOsPillButton;
            this.val$isRingModeInstalledHolder = zArr;
            this.val$greenBadgeBg = gradientDrawable;
            this.val$redBadgeBg = gradientDrawable2;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.80.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.mRingModeLockHintView.setVisibility(0);
                        AnonymousClass80.this.val$ringModeStatusBadge.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                        AnonymousClass80.this.val$ringModeActionBtn.setEnabled(true);
                        AnonymousClass80.this.val$ringModeActionBtn.setAlpha(1.0f);
                        AnonymousClass80.this.val$ringModeActionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                        AnonymousClass80.this.val$ringModeActionBtn.setStyle(3);
                    }
                });
            } else {
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.80.2
                    @Override // java.lang.Runnable
                    public void run() {
                        final boolean zIsModuleInstalledSync = SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_RING_MODE);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.80.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass80.this.val$isRingModeInstalledHolder[0] = zIsModuleInstalledSync;
                                SettingsActivity.this.mRingModeLockHintView.setVisibility(SettingsActivity.VIEW_SEARCH_BAR);
                                AnonymousClass80.this.val$ringModeActionBtn.setEnabled(true);
                                AnonymousClass80.this.val$ringModeActionBtn.setAlpha(1.0f);
                                AnonymousClass80.this.val$ringModeStatusBadge.setVisibility(0);
                                if (zIsModuleInstalledSync) {
                                    AnonymousClass80.this.val$ringModeStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                                    AnonymousClass80.this.val$ringModeStatusBadge.setTextColor(SettingsActivity.COLOR_TEXT_ACTIVE);
                                    AnonymousClass80.this.val$ringModeStatusBadge.setBackground(AnonymousClass80.this.val$greenBadgeBg);
                                    AnonymousClass80.this.val$ringModeActionBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                                    AnonymousClass80.this.val$ringModeActionBtn.setStyle(4);
                                } else {
                                    AnonymousClass80.this.val$ringModeStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                                    AnonymousClass80.this.val$ringModeStatusBadge.setTextColor(SettingsActivity.COLOR_TEXT_INACTIVE);
                                    AnonymousClass80.this.val$ringModeStatusBadge.setBackground(AnonymousClass80.this.val$redBadgeBg);
                                    AnonymousClass80.this.val$ringModeActionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                                    AnonymousClass80.this.val$ringModeActionBtn.setStyle(3);
                                }
                                AnonymousClass80.this.val$ringModeStatusBadge.requestLayout();
                            }
                        });
                    }
                }).start();
            }
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$81, reason: invalid class name */
    class AnonymousClass81 implements View.OnClickListener {
        final /* synthetic */ boolean[] val$isRingModeBusyHolder;
        final /* synthetic */ boolean[] val$isRingModeInstalledHolder;
        final /* synthetic */ Runnable val$refreshRingModeState;
        final /* synthetic */ ColorOsPillButton val$ringModeActionBtn;
        final /* synthetic */ LinearLayout val$ringModePanelCard;
        final /* synthetic */ TextView val$ringModeStatusBadge;

        AnonymousClass81(LinearLayout linearLayout, boolean[] zArr, boolean[] zArr2, ColorOsPillButton colorOsPillButton, TextView textView, Runnable runnable) {
            this.val$ringModePanelCard = linearLayout;
            this.val$isRingModeBusyHolder = zArr;
            this.val$isRingModeInstalledHolder = zArr2;
            this.val$ringModeActionBtn = colorOsPillButton;
            this.val$ringModeStatusBadge = textView;
            this.val$refreshRingModeState = runnable;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SettingsActivity.this.mHasRootAccess) {
                SettingsActivity.this.playInvalidShakeAnimation(this.val$ringModePanelCard);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Root access required to manage modules"), 0).show();
            } else if (!this.val$isRingModeBusyHolder[0]) {
                if (this.val$isRingModeInstalledHolder[0]) {
                    SettingsActivity.this.showDeleteModuleConfirmation("Delete Ringing Mode Fix?", AppStrings.t(SettingsActivity.this, "Are you sure you want to delete the Ring Mode Vibration Sync module? This will remove it from system modules."), new AnonymousClass3());
                    return;
                }
                this.val$isRingModeBusyHolder[0] = true;
                SettingsActivity.this.playModuleButtonMorphAnimation(this.val$ringModeActionBtn, this.val$ringModeStatusBadge, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.81.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AnonymousClass81.this.val$ringModeActionBtn.setText(AppStrings.t(SettingsActivity.this, "Delete"));
                        AnonymousClass81.this.val$ringModeStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Active"));
                    }
                });
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.81.2
                    @Override // java.lang.Runnable
                    public void run() {
                        final boolean z = SettingsActivity.this.installBundledRingModeModule() || SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_RING_MODE);
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.81.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass81.this.val$isRingModeBusyHolder[0] = false;
                                if (z) {
                                    AnonymousClass81.this.val$isRingModeInstalledHolder[0] = true;
                                    SettingsActivity.this.showRebootFab();
                                }
                                AnonymousClass81.this.val$refreshRingModeState.run();
                            }
                        });
                    }
                }).start();
            }
        }

        /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$81$3, reason: invalid class name */
        class AnonymousClass3 implements Runnable {
            AnonymousClass3() {
            }

            @Override // java.lang.Runnable
            public void run() {
                if (!AnonymousClass81.this.val$isRingModeBusyHolder[0]) {
                    AnonymousClass81.this.val$isRingModeBusyHolder[0] = true;
                    SettingsActivity.this.playModuleButtonMorphAnimation(AnonymousClass81.this.val$ringModeActionBtn, AnonymousClass81.this.val$ringModeStatusBadge, false, new Runnable() { // from class: dev.openklimt.SettingsActivity.81.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass81.this.val$ringModeActionBtn.setText(AppStrings.t(SettingsActivity.this, "Flash"));
                            AnonymousClass81.this.val$ringModeStatusBadge.setText(AppStrings.t(SettingsActivity.this, "Inactive"));
                        }
                    });
                    new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.81.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            final boolean zUninstallBundledRingModeModule = SettingsActivity.this.uninstallBundledRingModeModule();
                            final boolean z = !SettingsActivity.this.isModuleInstalledSync(SettingsActivity.MODULE_DIR_RING_MODE);
                            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.81.3.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AnonymousClass81.this.val$isRingModeBusyHolder[0] = false;
                                    if (zUninstallBundledRingModeModule || z) {
                                        AnonymousClass81.this.val$isRingModeInstalledHolder[0] = false;
                                    }
                                    AnonymousClass81.this.val$refreshRingModeState.run();
                                }
                            });
                        }
                    }).start();
                }
            }
        }
    }

    private void showFirstTimeVerificationOverlay(ViewGroup viewGroup) {
        if (this.mFirstSetupOverlay == null && this.mRootContainer != null) {
            this.mFirstSetupMainContent = viewGroup;
            if (this.mFirstSetupMainContent != null) {
                this.mFirstSetupMainContent.setVisibility(4);
            }
            if (this.mFloatingBottomBar != null) {
                this.mFloatingBottomBar.setVisibility(VIEW_SEARCH_BAR);
            }
            if (this.mRebootFab != null) {
                this.mRebootFab.setVisibility(VIEW_SEARCH_BAR);
            }
            FrameLayout frameLayout = new FrameLayout(this);
            frameLayout.setClickable(true);
            frameLayout.setFocusable(true);
            frameLayout.setBackgroundColor(-1207564273);
            if (Build.VERSION.SDK_INT >= 21) {
                frameLayout.setZ(320.0f);
            }
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(1);
            linearLayout.setClipChildren(false);
            linearLayout.setClipToPadding(false);
            linearLayout.setPadding(dp(24.0f), dp(48.0f), dp(24.0f), dp(36.0f));
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
            FrameLayout frameLayout2 = new FrameLayout(this);
            frameLayout2.setClipChildren(false);
            frameLayout2.setClipToPadding(false);
            final View view = new View(this);
            GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-1996526787, 721382205, 16739133});
            gradientDrawable.setGradientType(1);
            gradientDrawable.setGradientRadius(dp(118.0f));
            view.setBackground(gradientDrawable);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(dp(236.0f), dp(236.0f));
            layoutParams.gravity = 17;
            frameLayout2.addView(view, layoutParams);
            final ImageView imageView = new ImageView(this);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setAdjustViewBounds(true);
            int identifier = getResources().getIdentifier("big_logo", "drawable", getPackageName());
            if (identifier != 0) {
                applyThemedBigLogo(imageView, identifier);
            }
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(dp(156.0f), dp(156.0f));
            layoutParams2.gravity = 17;
            frameLayout2.addView(imageView, layoutParams2);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(dp(236.0f), dp(236.0f));
            layoutParams3.gravity = 1;
            layoutParams3.bottomMargin = dp(8.0f);
            linearLayout.addView(frameLayout2, layoutParams3);
            this.mFirstSetupPulseAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.mFirstSetupPulseAnimator.setDuration(2000L);
            this.mFirstSetupPulseAnimator.setRepeatCount(-1);
            this.mFirstSetupPulseAnimator.setRepeatMode(2);
            this.mFirstSetupPulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            this.mFirstSetupPulseAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.89
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    float f = 0.88f + (0.28f * fFloatValue);
                    view.setScaleX(f);
                    view.setScaleY(f);
                    view.setAlpha(0.55f + (0.45f * fFloatValue));
                    float f2 = (fFloatValue * 0.055f) + 0.97f;
                    imageView.setScaleX(f2);
                    imageView.setScaleY(f2);
                }
            });
            this.mFirstSetupPulseAnimator.start();
            final String[] strArr = {"Welcome!", "Здравствуйте!", "Xin chào!"};
            final int[] iArr = {0};
            final TextView textView = new TextView(this);
            textView.setText(strArr[0]);
            textView.setTextSize(2, 28.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView.setTextColor(-1);
            textView.setGravity(17);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams4.bottomMargin = dp(28.0f);
            linearLayout.addView(textView, layoutParams4);
            this.mFirstSetupHandler = new Handler(Looper.getMainLooper());
            this.mFirstSetupGreetingRunnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.90
                @Override // java.lang.Runnable
                public void run() {
                    if (SettingsActivity.this.mFirstSetupOverlay != null) {
                        iArr[0] = (iArr[0] + 1) % strArr.length;
                        final String str = strArr[iArr[0]];
                        textView.animate().alpha(0.0f).translationY(-SettingsActivity.this.dp(8.0f)).setDuration(220L).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.90.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (SettingsActivity.this.mFirstSetupOverlay != null) {
                                    textView.setText(str);
                                    textView.setTranslationY(SettingsActivity.this.dp(10.0f));
                                    textView.animate().alpha(1.0f).translationY(0.0f).setDuration(280L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                                }
                            }
                        }).start();
                        if (SettingsActivity.this.mFirstSetupHandler != null) {
                            SettingsActivity.this.mFirstSetupHandler.postDelayed(this, 2400L);
                        }
                    }
                }
            };
            this.mFirstSetupHandler.postDelayed(this.mFirstSetupGreetingRunnable, 2400L);
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.setPadding(dp(18.0f), dp(14.0f), dp(18.0f), dp(14.0f));
            linearLayout2.setClipChildren(false);
            linearLayout2.setClipToPadding(false);
            ColorOsGlassBackgroundView.attachToPanel(linearLayout2, 24.0f);
            this.mFirstSetupLspBadge = createFirstSetupBadge();
            this.mFirstSetupRootBadge = createFirstSetupBadge();
            linearLayout2.addView(createFirstSetupCheckRow(AppStrings.t(this, "LSPosed"), this.mFirstSetupLspBadge));
            View viewCreateDivider = createDivider();
            LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, 1);
            layoutParams5.topMargin = dp(10.0f);
            layoutParams5.bottomMargin = dp(10.0f);
            linearLayout2.addView(viewCreateDivider, layoutParams5);
            linearLayout2.addView(createFirstSetupCheckRow(AppStrings.t(this, "Root"), this.mFirstSetupRootBadge));
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams6.bottomMargin = dp(12.0f);
            linearLayout.addView(linearLayout2, layoutParams6);
            ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Check Status"), 0, 26.0f);
            colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.91
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    SettingsActivity.this.updateStatus();
                }
            });
            LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams7.bottomMargin = dp(14.0f);
            linearLayout.addView(colorOsPillButton, layoutParams7);
            TextView textView2 = new TextView(this);
            textView2.setText(AppStrings.t(this, "If any of access didn't appear even after turning them on, try re-entering the app"));
            textView2.setTextSize(2, 12.0f);
            textView2.setTextColor(-1713840407);
            textView2.setGravity(17);
            textView2.setLineSpacing(dp(2.0f), 1.15f);
            LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams8.leftMargin = dp(8.0f);
            layoutParams8.rightMargin = dp(8.0f);
            layoutParams8.bottomMargin = dp(24.0f);
            linearLayout.addView(textView2, layoutParams8);
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
            this.mFirstSetupCompleteBtn = new ColorOsPillButton(this, AppStrings.t(this, "Complete"), 0, 26.0f);
            this.mFirstSetupCompleteBtn.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.92
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    if (SettingsActivity.this.mHasLspAccess && SettingsActivity.this.mHasRootAccess) {
                        SettingsActivity.this.completeFirstTimeVerification();
                    }
                }
            });
            linearLayout.addView(this.mFirstSetupCompleteBtn, new LinearLayout.LayoutParams(-1, -2));
            frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
            this.mFirstSetupOverlay = frameLayout;
            this.mRootContainer.addView(frameLayout, new FrameLayout.LayoutParams(-1, -1));
            updateFirstSetupVerificationState(this.mHasLspAccess, this.mHasRootAccess);
            this.mFirstSetupPollRunnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.93
                @Override // java.lang.Runnable
                public void run() {
                    if (SettingsActivity.this.mFirstSetupOverlay != null) {
                        SettingsActivity.this.updateStatus();
                        if (SettingsActivity.this.mFirstSetupHandler != null) {
                            SettingsActivity.this.mFirstSetupHandler.postDelayed(this, 1200L);
                        }
                    }
                }
            };
            startFirstSetupPolling();
        }
    }

    private TextView createFirstSetupBadge() {
        TextView textView = new TextView(this);
        textView.setTextSize(2, 11.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 17) {
            textView.setTextAlignment(4);
        }
        textView.setIncludeFontPadding(false);
        textView.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        textView.setMinWidth(dp(76.0f));
        return textView;
    }

    private LinearLayout createFirstSetupCheckRow(String str, TextView textView) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        TextView textView2 = new TextView(this);
        textView2.setText(str);
        textView2.setTextSize(2, 15.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setTextColor(-1);
        linearLayout.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(textView, new LinearLayout.LayoutParams(-2, -2));
        return linearLayout;
    }

    private void updateFirstSetupVerificationState(boolean z, boolean z2) {
        if (this.mFirstSetupOverlay != null) {
            if (this.mFirstSetupLspBadge != null) {
                this.mFirstSetupLspBadge.setBackground(z ? createGreenBadgeBackground() : createRedBadgeBackground());
                this.mFirstSetupLspBadge.setTextColor(z ? COLOR_TEXT_ACTIVE : COLOR_TEXT_INACTIVE);
                this.mFirstSetupLspBadge.setText(AppStrings.t(this, z ? "Active" : "Inactive"));
                this.mFirstSetupLspBadge.requestLayout();
            }
            if (this.mFirstSetupRootBadge != null) {
                this.mFirstSetupRootBadge.setBackground(z2 ? createGreenBadgeBackground() : createRedBadgeBackground());
                this.mFirstSetupRootBadge.setTextColor(z2 ? COLOR_TEXT_ACTIVE : COLOR_TEXT_INACTIVE);
                this.mFirstSetupRootBadge.setText(AppStrings.t(this, z2 ? "Active" : "Inactive"));
                this.mFirstSetupRootBadge.requestLayout();
            }
            if (this.mFirstSetupCompleteBtn != null) {
                boolean z3 = z && z2;
                this.mFirstSetupCompleteBtn.setEnabled(z3);
                this.mFirstSetupCompleteBtn.setClickable(z3);
                this.mFirstSetupCompleteBtn.setFocusable(z3);
                this.mFirstSetupCompleteBtn.setAlpha(1.0f);
                if (z3) {
                    this.mFirstSetupCompleteBtn.setStyle(3);
                } else {
                    this.mFirstSetupCompleteBtn.setCustomColors(1516529778, 1224736767, -1711276033);
                }
            }
        }
    }

    private void startFirstSetupPolling() {
        if (this.mFirstSetupHandler != null && this.mFirstSetupPollRunnable != null && this.mFirstSetupOverlay != null) {
            this.mFirstSetupHandler.removeCallbacks(this.mFirstSetupPollRunnable);
            this.mFirstSetupHandler.postDelayed(this.mFirstSetupPollRunnable, 1200L);
        }
    }

    private void stopFirstSetupPolling() {
        if (this.mFirstSetupHandler != null && this.mFirstSetupPollRunnable != null) {
            this.mFirstSetupHandler.removeCallbacks(this.mFirstSetupPollRunnable);
        }
    }

    private void stopFirstSetupAnimations() {
        stopFirstSetupPolling();
        if (this.mFirstSetupHandler != null && this.mFirstSetupGreetingRunnable != null) {
            this.mFirstSetupHandler.removeCallbacks(this.mFirstSetupGreetingRunnable);
        }
        if (this.mFirstSetupPulseAnimator != null) {
            this.mFirstSetupPulseAnimator.cancel();
            this.mFirstSetupPulseAnimator = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeFirstTimeVerification() {
        final View view = this.mFirstSetupOverlay;
        if (view != null) {
            getModulePrefs().edit().putBoolean("first_setup_completed", true).apply();
            stopFirstSetupAnimations();
            this.mFirstSetupOverlay = null;
            this.mFirstSetupPollRunnable = null;
            this.mFirstSetupGreetingRunnable = null;
            this.mFirstSetupLspBadge = null;
            this.mFirstSetupRootBadge = null;
            this.mFirstSetupCompleteBtn = null;
            if (this.mFloatingBottomBar != null) {
                this.mFloatingBottomBar.setVisibility(0);
            }
            if (this.mRebootFab != null && this.mMainTabIndex == 0 && isRebootFabPending()) {
                this.mRebootFab.setVisibility(0);
            }
            if (this.mFirstSetupMainContent != null) {
                this.mFirstSetupMainContent.setVisibility(0);
                playCascadedEntrance(this.mFirstSetupMainContent, 40L);
                this.mFirstSetupMainContent = null;
            }
            preloadTweaksWebUi(true);
            view.animate().alpha(0.0f).scaleX(0.96f).scaleY(0.96f).setDuration(260L).setInterpolator(getSpringInterpolator()).withEndAction(new Runnable() { // from class: dev.openklimt.SettingsActivity.94
                @Override // java.lang.Runnable
                public void run() {
                    if (SettingsActivity.this.mRootContainer != null && view.getParent() == SettingsActivity.this.mRootContainer) {
                        SettingsActivity.this.mRootContainer.removeView(view);
                    }
                }
            }).start();
        }
    }

    private View buildAboutPageView() {
        String str;
        String str2;
        SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setBackgroundColor(0);
        springScrollView.setOverScrollMode(0);
        springScrollView.setClipChildren(false);
        springScrollView.setClipToPadding(false);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int aboutPadH = getTabletHorizontalPaddingPx(18);
        linearLayout.setPadding(aboutPadH, dp(42.0f), aboutPadH, dp(96.0f));
        linearLayout.setClipChildren(false);
        linearLayout.setClipToPadding(false);
        springScrollView.addView(linearLayout);
        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setAdjustViewBounds(true);
        int identifier = getResources().getIdentifier("big_logo", "drawable", getPackageName());
        if (identifier != 0) {
            applyThemedBigLogo(imageView, identifier);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(104.0f));
        layoutParams.gravity = 1;
        layoutParams.topMargin = dp(20.0f);
        linearLayout.addView(imageView, layoutParams);
        String str3 = "5.0.5";
        long longVersionCode = 10;
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            str3 = packageInfo.versionName != null ? packageInfo.versionName : "5.0.5";
            longVersionCode = Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode;
        } catch (Throwable th) {
        }
        TextView textView = new TextView(this);
        textView.setText("v" + str3 + " (Build " + longVersionCode + " | 28.12.2026)");
        textView.setTextSize(2, 13.0f);
        textView.setTextColor(COLOR_TEXT_SECONDARY);
        textView.setGravity(17);
        textView.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(4.0f));
        attachPressScaleAnimation(textView);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.gravity = 1;
        layoutParams2.topMargin = dp(6.0f);
        layoutParams2.bottomMargin = dp(4.0f);
        linearLayout.addView(textView, layoutParams2);

        final TextView noUpdatesText = new TextView(this);
        noUpdatesText.setText(AppStrings.t(this, "No updates available"));
        noUpdatesText.setTextSize(2, 12.5f);
        noUpdatesText.setTextColor(COLOR_TEXT_SECONDARY);
        noUpdatesText.setGravity(17);
        noUpdatesText.setVisibility(8);
        LinearLayout.LayoutParams noUpdatesLp = new LinearLayout.LayoutParams(-2, -2);
        noUpdatesLp.gravity = 1;
        noUpdatesLp.bottomMargin = dp(8.0f);
        linearLayout.addView(noUpdatesText, noUpdatesLp);

        int i = Calendar.getInstance().get(11);
        if (i >= VIEW_TWEAKS_WEBUI && i <= 10) {
            str = "Good morning.";
        } else if (i >= 11 && i <= 12) {
            str = "Good day.";
        } else if (i >= 13 && i <= 15) {
            str = "Good afternoon.";
        } else if (i >= 16 && i <= 20) {
            str = "Good evening.";
        } else {
            str = "Good night.";
        }
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, str));
        textView2.setTextSize(2, 14.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        textView2.setGravity(17);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.gravity = 1;
        layoutParams3.topMargin = dp(4.0f);
        layoutParams3.bottomMargin = dp(12.0f);
        linearLayout.addView(textView2, layoutParams3);

        final ColorOsPillButton otaUpdateBtn = new ColorOsPillButton(this, AppStrings.t(this, "Update"), 0, 22.0f);
        otaUpdateBtn.setTextSizeSp(16.0f);
        otaUpdateBtn.setCustomColors(0, 0, COLOR_TEXT_PRIMARY);
        this.mAboutOtaBtn = otaUpdateBtn;
        otaUpdateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                if (SettingsActivity.this.mActiveOtaReopen != null) {
                    SettingsActivity.this.mActiveOtaReopen.run();
                } else {
                    SettingsActivity.this.expandOtaOverlay(otaUpdateBtn);
                }
            }
        });
        LinearLayout.LayoutParams otaBtnLp = new LinearLayout.LayoutParams(dp(128.0f), -2);
        otaBtnLp.gravity = 1;
        otaBtnLp.bottomMargin = dp(16.0f);
        boolean otaInitiallyAvailable = getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0).getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
        otaUpdateBtn.setVisibility(otaInitiallyAvailable ? 0 : 8);
        linearLayout.addView(otaUpdateBtn, otaBtnLp);

        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view2) {
                boolean available = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0).getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
                if (available) {
                    SettingsActivity.this.expandOtaOverlay(otaUpdateBtn);
                    return;
                }
                if (noUpdatesText.getVisibility() != 0) {
                    noUpdatesText.animate().cancel();
                    noUpdatesText.setAlpha(0.0f);
                    noUpdatesText.setTranslationY(-SettingsActivity.this.dp(4.0f));
                    noUpdatesText.setVisibility(0);
                    noUpdatesText.animate()
                            .alpha(1.0f)
                            .translationY(0.0f)
                            .setDuration(320L)
                            .setInterpolator(SettingsActivity.this.getSpringInterpolator())
                            .withLayer()
                            .start();
                } else {
                    noUpdatesText.animate().cancel();
                    noUpdatesText.setScaleX(0.96f);
                    noUpdatesText.setScaleY(0.96f);
                    noUpdatesText.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(260L)
                            .setInterpolator(SettingsActivity.this.getSpringInterpolator())
                            .withLayer()
                            .start();
                }
            }
        });

        this.mRefreshAboutOtaBtn = new Runnable() {
            @Override
            public void run() {
                boolean available = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0).getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
                if (available) {
                    if (noUpdatesText.getVisibility() == 0) {
                        noUpdatesText.animate().cancel();
                        noUpdatesText.setVisibility(8);
                    }
                    if (otaUpdateBtn.getVisibility() != 0) {
                        otaUpdateBtn.animate().cancel();
                        otaUpdateBtn.setAlpha(0.0f);
                        otaUpdateBtn.setScaleX(0.90f);
                        otaUpdateBtn.setScaleY(0.90f);
                        otaUpdateBtn.setTranslationY(-SettingsActivity.this.dp(6.0f));
                        otaUpdateBtn.setVisibility(0);
                        otaUpdateBtn.post(new Runnable() {
                            @Override
                            public void run() {
                                otaUpdateBtn.refreshGlassBlur();
                            }
                        });
                        otaUpdateBtn.animate()
                                .alpha(1.0f)
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .translationY(0.0f)
                                .setDuration(420L)
                                .setInterpolator(SettingsActivity.this.getSpringInterpolator())
                                .start();
                    }
                } else if (otaUpdateBtn.getVisibility() == 0) {
                    otaUpdateBtn.animate().cancel();
                    otaUpdateBtn.animate()
                            .alpha(0.0f)
                            .scaleX(0.90f)
                            .scaleY(0.90f)
                            .translationY(-SettingsActivity.this.dp(4.0f))
                            .setDuration(260L)
                            .setInterpolator(SettingsActivity.this.getSpringInterpolator())
                            .withLayer()
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    otaUpdateBtn.setVisibility(8);
                                    otaUpdateBtn.setAlpha(1.0f);
                                    otaUpdateBtn.setScaleX(1.0f);
                                    otaUpdateBtn.setScaleY(1.0f);
                                    otaUpdateBtn.setTranslationY(0.0f);
                                }
                            })
                            .start();
                }
            }
        };
        SharedPreferences otaPrefs = getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0);
        if (this.mOtaPrefListener != null) {
            otaPrefs.unregisterOnSharedPreferenceChangeListener(this.mOtaPrefListener);
        }
        this.mOtaPrefListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            @Override
            public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
                if (OtaUpdateReceiver.KEY_OTA_AVAILABLE.equals(key) && SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                    otaUpdateBtn.post(SettingsActivity.this.mRefreshAboutOtaBtn);
                }
            }
        };
        otaPrefs.registerOnSharedPreferenceChangeListener(this.mOtaPrefListener);
        View view = new View(this);
        view.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, Math.max(1, dp(0.8f)));
        layoutParams4.bottomMargin = dp(22.0f);
        linearLayout.addView(view, layoutParams4);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setClipChildren(false);
        frameLayout.setClipToPadding(false);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout2, 24.0f);
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        if (this.mIsKlimtDevice) {
            str2 = "Xiaomi 15T Pro";
        } else {
            str2 = (Build.MODEL == null || Build.MODEL.isEmpty()) ? Build.DEVICE : Build.MODEL;
        }
        TextView textView3 = new TextView(this);
        textView3.setText(str2);
        textView3.setTextSize(2, 22.0f);
        textView3.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView3.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView3, new LinearLayout.LayoutParams(-2, -2));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
        String sysProp = getSysProp("ro.build.display.id.show");
        if (sysProp.isEmpty()) {
            sysProp = getSysProp("ro.build.display.id");
        }
        if (sysProp.isEmpty()) {
            sysProp = getSysProp("ro.build.version.oplusrom.display");
        }
        if (sysProp.isEmpty() && Build.DISPLAY != null) {
            sysProp = Build.DISPLAY.trim();
        }
        if (sysProp.isEmpty()) {
            sysProp = "Unknown";
        }
        TextView textView4 = new TextView(this);
        textView4.setText(sysProp);
        textView4.setTextSize(2, 13.0f);
        textView4.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.topMargin = dp(2.0f);
        linearLayout2.addView(textView4, layoutParams5);
        if (!this.mIsKlimtDevice) {
            TextView textView5 = new TextView(this);
            textView5.setText(AppStrings.t(this, "The device is not klimt (Xiaomi 15T Pro), some features will be restricted"));
            textView5.setTextSize(2, 12.5f);
            textView5.setTextColor(COLOR_TEXT_SECONDARY);
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams6.topMargin = dp(6.0f);
            linearLayout2.addView(textView5, layoutParams6);
        }
        View view2 = new View(this);
        view2.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, Math.max(1, dp(0.6f)));
        layoutParams7.topMargin = dp(16.0f);
        layoutParams7.bottomMargin = dp(16.0f);
        linearLayout2.addView(view2, layoutParams7);
        TextView textView6 = new TextView(this);
        textView6.setText(AppStrings.t(this, "Creators & Contributors"));
        textView6.setTextSize(2, 16.0f);
        textView6.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView6.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout2.addView(textView6, new LinearLayout.LayoutParams(-1, -2));
        TextView textView7 = new TextView(this);
        textView7.setText(AppStrings.t(this, "Creators: @kernelklimt"));
        textView7.setTextSize(2, 14.0f);
        textView7.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.topMargin = dp(8.0f);
        linearLayout2.addView(textView7, layoutParams8);
        String[][] strArr = {new String[]{"Telegram", "https://t.me/openklimt"}, new String[]{"TikTok", "https://www.tiktok.com/@kernelklimt?"}};
        for (int i2 = 0; i2 < strArr.length; i2++) {
            String str4 = strArr[i2][0];
            final String str5 = strArr[i2][1];
            LinearLayout linearLayout4 = new LinearLayout(this);
            linearLayout4.setOrientation(0);
            linearLayout4.setGravity(16);
            linearLayout4.setPadding(dp(14.0f), dp(10.0f), dp(14.0f), dp(10.0f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(Color.parseColor("#18FFFFFF"));
            gradientDrawable.setCornerRadius(dp(12.0f));
            gradientDrawable.setStroke(Math.max(1, dp(0.7f)), Color.parseColor("#24FFFFFF"));
            linearLayout4.setBackground(gradientDrawable);
            if (Build.VERSION.SDK_INT >= 21) {
                linearLayout4.setZ(30.0f);
            }
            attachPressScaleAnimation(linearLayout4);
            linearLayout4.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.95
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    SettingsActivity.this.openExternalUrl(str5);
                }
            });
            TextView textView8 = new TextView(this);
            textView8.setText(str4);
            textView8.setTextSize(2, 14.0f);
            textView8.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView8.setTextColor(COLOR_TEXT_PRIMARY);
            linearLayout4.addView(textView8, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView9 = new TextView(this);
            textView9.setText(str5.replace("https://", ""));
            textView9.setTextSize(2, 12.5f);
            textView9.setTextColor(Color.parseColor("#4DA3FF"));
            linearLayout4.addView(textView9, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams9.topMargin = dp(8.0f);
            linearLayout2.addView(linearLayout4, layoutParams9);
        }
        TextView textView10 = new TextView(this);
        textView10.setText(AppStrings.t(this, "Special thanks to"));
        textView10.setTextSize(2, 15.0f);
        textView10.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView10.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams10.topMargin = dp(16.0f);
        linearLayout2.addView(textView10, layoutParams10);
        TextView textView11 = new TextView(this);
        textView11.setText(AppStrings.t(this, "@x32db — WebUI & Tweaks Module Developer"));
        textView11.setTextSize(2, 13.5f);
        textView11.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams11.topMargin = dp(4.0f);
        linearLayout2.addView(textView11, layoutParams11);
        frameLayout.addView(linearLayout2, new FrameLayout.LayoutParams(-1, -2));
        View view3 = new View(this) { // from class: dev.openklimt.SettingsActivity.96
            private final Paint pinePaint = new Paint(1);
            private final Paint needlePaint = new Paint(1);
            private final Paint tinselPaint = new Paint(1);
            private final Paint socketPaint = new Paint(1);
            private final Paint glowPaint = new Paint(1);
            private final Paint bulbPaint = new Paint(1);
            private final Path cordPath = new Path();
            private final Path tinselPath = new Path();
            private final int[] bulbColors = {-16051, -42401, -11088654, -9449577};

            private float swagY(float f, int i3, float f2, float f3) {
                float f4 = (i3 * f) % 1.0f;
                if (f >= 0.9999f) {
                    f4 = 1.0f;
                }
                return ((1.0f - f4) * 4.0f * f4 * 0.5f * f3) + f2;
            }

            @Override // android.view.View
            protected void onDraw(Canvas canvas) {
                int i3;
                int width = getWidth();
                int height = getHeight();
                if (width > 0 && height > 0) {
                    float fDp = SettingsActivity.this.dp(20.0f);
                    float f = width - (2.0f * fDp);
                    float fDp2 = SettingsActivity.this.dp(10.0f);
                    float fDp3 = SettingsActivity.this.dp(12.0f);
                    this.pinePaint.setStyle(Paint.Style.STROKE);
                    this.pinePaint.setStrokeCap(Paint.Cap.ROUND);
                    this.pinePaint.setStrokeJoin(Paint.Join.ROUND);
                    this.cordPath.reset();
                    for (int i4 = 0; i4 < 4; i4++) {
                        float f2 = ((f / 4) * i4) + fDp;
                        float f3 = ((f / 4) * (i4 + 1)) + fDp;
                        float f4 = (f2 + f3) * 0.5f;
                        if (i4 == 0) {
                            this.cordPath.moveTo(f2, fDp2);
                        }
                        this.cordPath.quadTo(f4, fDp2 + fDp3, f3, fDp2);
                    }
                    this.pinePaint.setStrokeWidth(SettingsActivity.this.dp(5.5f));
                    this.pinePaint.setColor(SettingsActivity.sIsLightTheme ? 503316480 : 1073741824);
                    canvas.save();
                    canvas.translate(0.0f, SettingsActivity.this.dp(1.8f));
                    canvas.drawPath(this.cordPath, this.pinePaint);
                    canvas.restore();
                    this.needlePaint.setStyle(Paint.Style.STROKE);
                    this.needlePaint.setStrokeCap(Paint.Cap.ROUND);
                    this.needlePaint.setStrokeWidth(SettingsActivity.this.dp(1.25f));
                    for (int i5 = 0; i5 <= 84; i5++) {
                        float f5 = i5 / 84.0f;
                        float f6 = (f * f5) + fDp;
                        float fSwagY = swagY(f5, 4, fDp2, fDp3);
                        float fDp4 = SettingsActivity.this.dp(4.2f + ((i5 % 3) * 1.1f));
                        float f7 = (float) ((i5 % 2 == 0 ? 0.55d : -0.55d) - 1.5707963267948966d);
                        float f8 = (float) ((i5 % 2 == 0 ? -0.55d : 0.55d) + 1.5707963267948966d);
                        Paint paint = this.needlePaint;
                        if (i5 % 2 == 0) {
                            i3 = SettingsActivity.sIsLightTheme ? -870427087 : -584619202;
                        } else {
                            i3 = SettingsActivity.sIsLightTheme ? -1154581177 : -868510633;
                        }
                        paint.setColor(i3);
                        canvas.drawLine(f6, fSwagY, f6 + (((float) Math.cos(f7)) * fDp4), fSwagY + (((float) Math.sin(f7)) * fDp4 * 0.78f), this.needlePaint);
                        canvas.drawLine(f6, fSwagY, f6 + (((float) Math.cos(f8)) * fDp4), fSwagY + (((float) Math.sin(f8)) * fDp4 * 0.78f), this.needlePaint);
                    }
                    this.pinePaint.setStrokeWidth(SettingsActivity.this.dp(3.2f));
                    this.pinePaint.setColor(SettingsActivity.sIsLightTheme ? -14724046 : -14128834);
                    canvas.drawPath(this.cordPath, this.pinePaint);
                    this.tinselPaint.setStyle(Paint.Style.STROKE);
                    this.tinselPaint.setStrokeCap(Paint.Cap.ROUND);
                    this.tinselPaint.setStrokeWidth(SettingsActivity.this.dp(1.1f));
                    this.tinselPaint.setColor(SettingsActivity.sIsLightTheme ? -1713002181 : -1426075019);
                    this.tinselPath.reset();
                    for (int i6 = 0; i6 <= 72; i6++) {
                        float f9 = i6 / 72.0f;
                        float f10 = (f * f9) + fDp;
                        float fSin = (((float) Math.sin(((double) f9) * 3.141592653589793d * 16.0d)) * SettingsActivity.this.dp(2.2f)) + swagY(f9, 4, fDp2, fDp3);
                        if (i6 == 0) {
                            this.tinselPath.moveTo(f10, fSin);
                        } else {
                            this.tinselPath.lineTo(f10, fSin);
                        }
                    }
                    canvas.drawPath(this.tinselPath, this.tinselPaint);
                    this.socketPaint.setStyle(Paint.Style.STROKE);
                    this.socketPaint.setStrokeCap(Paint.Cap.ROUND);
                    this.socketPaint.setStrokeWidth(SettingsActivity.this.dp(1.8f));
                    this.socketPaint.setColor(SettingsActivity.sIsLightTheme ? -13814482 : -15064548);
                    this.bulbPaint.setStyle(Paint.Style.FILL);
                    for (int i7 = 0; i7 <= 12; i7++) {
                        float f11 = i7 / 12.0f;
                        float f12 = (f * f11) + fDp;
                        float fSwagY2 = swagY(f11, 4, fDp2, fDp3) + SettingsActivity.this.dp(4.5f);
                        canvas.drawLine(f12, fSwagY2 - SettingsActivity.this.dp(4.0f), f12, fSwagY2 - SettingsActivity.this.dp(1.5f), this.socketPaint);
                        int i8 = this.bulbColors[i7 % this.bulbColors.length];
                        float fDp5 = SettingsActivity.this.dp(11.5f);
                        this.glowPaint.setShader(new RadialGradient(f12, fSwagY2, fDp5, new int[]{(-1442840576) | (16777215 & i8), 939524096 | (16777215 & i8), 0}, new float[]{0.0f, 0.42f, 1.0f}, Shader.TileMode.CLAMP));
                        canvas.drawCircle(f12, fSwagY2, fDp5, this.glowPaint);
                        this.bulbPaint.setColor(i8);
                        this.bulbPaint.setAlpha(245);
                        canvas.drawOval(new RectF(f12 - SettingsActivity.this.dp(2.4f), fSwagY2 - SettingsActivity.this.dp(2.8f), SettingsActivity.this.dp(2.4f) + f12, SettingsActivity.this.dp(3.0f) + fSwagY2), this.bulbPaint);
                        this.bulbPaint.setColor(-1);
                        this.bulbPaint.setAlpha(220);
                        canvas.drawCircle(f12 - SettingsActivity.this.dp(0.6f), fSwagY2 - SettingsActivity.this.dp(0.8f), SettingsActivity.this.dp(0.95f), this.bulbPaint);
                    }
                }
            }
        };
        if (Build.VERSION.SDK_INT >= 21) {
            view3.setElevation(dp(4.0f));
        }
        FrameLayout.LayoutParams layoutParams12 = new FrameLayout.LayoutParams(-1, dp(34.0f));
        layoutParams12.topMargin = -dp(11.0f);
        frameLayout.addView(view3, layoutParams12);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams13.bottomMargin = dp(14.0f);
        linearLayout.addView(frameLayout, layoutParams13);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout5, 24.0f);
        linearLayout5.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        TextView textView12 = new TextView(this);
        textView12.setText(AppStrings.t(this, "About"));
        textView12.setTextSize(2, 16.0f);
        textView12.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView12.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams14.bottomMargin = dp(8.0f);
        linearLayout5.addView(textView12, layoutParams14);
        TextView textView13 = new TextView(this);
        textView13.setText(AppStrings.t(this, "A universal manager that was made for bug fixes, new features, and mostly for fun and testing.\n\nThis app is adapted for universal use across all devices with ColorOS 17 and higher. Originally it was made only for Xiaomi 15T Pro with ColorOS 17 port, so expect most of features to be buggy / unavailable."));
        textView13.setTextSize(2, 13.5f);
        textView13.setTextColor(COLOR_TEXT_SECONDARY);
        textView13.setLineSpacing(dp(3.0f), 1.0f);
        linearLayout5.addView(textView13, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams15.bottomMargin = dp(14.0f);
        linearLayout.addView(linearLayout5, layoutParams15);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout6, 24.0f);
        linearLayout6.addView(createNavigationEntryRow(AppStrings.t(this, "Settings"), AppStrings.t(this, "Language, appearance, scopes, and backup."), null, "", new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.97
            @Override // android.view.View.OnClickListener
            public void onClick(View view4) {
                SettingsActivity.this.showAppSettingsPage();
            }
        }));
        linearLayout.addView(linearLayout6, new LinearLayout.LayoutParams(-1, -2));
        return springScrollView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAppSettingsPage() {
        int color;
        int color2;
        int color3;
        int color4;
        int color5;
        int color6;
        this.mCurrentView = VIEW_APP_SETTINGS;
        PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.98
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                SettingsActivity.this.mCurrentSubpageLayout = null;
                SettingsActivity.this.mCurrentView = 0;
            }
        });
        this.mCurrentSubpageLayout = predictiveBackLayout;
        final SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setBackgroundColor(0);
        springScrollView.setOverScrollMode(0);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        final SharedPreferences modulePrefs = getModulePrefs();
        linearLayout.addView(createTweaksSectionHeader(AppStrings.t(this, "Theme")));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(createMiuixCardDrawable(COLOR_CARD));
        linearLayout2.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(14.0f));
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        String string = modulePrefs.getString(KEY_APP_THEME, AppStrings.LANG_SYSTEM);
        final String[][] strArr = {new String[]{AppStrings.LANG_SYSTEM, AppStrings.t(this, "System Default")}, new String[]{"light", AppStrings.t(this, "Light")}, new String[]{"dark", AppStrings.t(this, "Dark")}};
        final GradientDrawable[] gradientDrawableArr = new GradientDrawable[strArr.length];
        final TextView[] textViewArr = new TextView[strArr.length];
        final TextView[] textViewArr2 = new TextView[strArr.length];
        for (int iLoop = 0; iLoop < strArr.length; iLoop++) {
            final int i = iLoop;
            final String str = strArr[i][0];
            String str2 = strArr[i][1];
            boolean zEquals = str.equals(string);
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(0);
            linearLayout3.setGravity(16);
            linearLayout3.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            if (zEquals) {
                color5 = Color.parseColor("#2A1677FF");
            } else {
                color5 = sIsLightTheme ? 167772160 : 352321535;
            }
            gradientDrawable.setColor(color5);
            gradientDrawable.setCornerRadius(dp(14.0f));
            int iMax = Math.max(1, dp(0.8f));
            if (zEquals) {
                color6 = Color.parseColor("#663A9BFF");
            } else {
                color6 = sIsLightTheme ? 369098752 : 553648127;
            }
            gradientDrawable.setStroke(iMax, color6);
            linearLayout3.setBackground(gradientDrawable);
            gradientDrawableArr[i] = gradientDrawable;
            final float[] fArr = {-1.0f, -1.0f};
            linearLayout3.setHapticFeedbackEnabled(sAppHaptics);
            linearLayout3.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.SettingsActivity.99
                private float downRawX;
                private float downRawY;

                private float softCurve(float f, float f2, float f3) {
                    if (f2 <= 0.0f || f == 0.0f) {
                        return 0.0f;
                    }
                    float fAbs = Math.abs(f);
                    float f4 = (fAbs / (fAbs + f3)) * f2;
                    return f <= 0.0f ? -f4 : f4;
                }

                /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    fArr[0] = motionEvent.getRawX();
                    fArr[1] = motionEvent.getRawY();
                    if (view.isEnabled()) {
                        switch (motionEvent.getActionMasked()) {
                            case 0:
                                this.downRawX = motionEvent.getRawX();
                                this.downRawY = motionEvent.getRawY();
                                view.animate().cancel();
                                view.animate().scaleX(0.955f).scaleY(0.955f).setDuration(175L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                                break;
                            case 1:
                            case 3:
                                view.animate().cancel();
                                view.animate().scaleX(1.0f).scaleY(1.0f).translationX(0.0f).translationY(0.0f).setDuration(260L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                                break;
                            case 2:
                                float rawX = motionEvent.getRawX() - this.downRawX;
                                float rawY = motionEvent.getRawY() - this.downRawY;
                                float fDp = SettingsActivity.this.dp(96.0f);
                                float fAbs = Math.abs(softCurve(rawX, 0.088f, fDp));
                                float fAbs2 = Math.abs(softCurve(rawY, 0.088f, fDp));
                                view.animate().cancel();
                                view.setScaleX(((1.0f + fAbs) / ((0.78f * fAbs2) + 1.0f)) * 0.955f);
                                view.setScaleY(((fAbs2 + 1.0f) / ((fAbs * 0.78f) + 1.0f)) * 0.955f);
                                view.setTranslationX(softCurve(rawX, SettingsActivity.this.dp(5.5f), fDp));
                                view.setTranslationY(softCurve(rawY, SettingsActivity.this.dp(5.5f), fDp));
                                break;
                        }
                    }
                    return false;
                }
            });
            linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.100
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int color7;
                    int color8;
                    if (!str.equals(modulePrefs.getString(SettingsActivity.KEY_APP_THEME, AppStrings.LANG_SYSTEM))) {
                        modulePrefs.edit().putString(SettingsActivity.KEY_APP_THEME, str).commit();
                        SettingsActivity.this.fixPermissions();
                        boolean z = "light".equals(str) || (AppStrings.LANG_SYSTEM.equals(str) && (SettingsActivity.this.getResources().getConfiguration().uiMode & 48) != 32);
                        if (z == SettingsActivity.sIsLightTheme) {
                            int i2 = 0;
                            while (i2 < strArr.length) {
                                boolean z2 = i2 == i;
                                GradientDrawable gradientDrawable2 = gradientDrawableArr[i2];
                                if (z2) {
                                    color7 = Color.parseColor("#2A1677FF");
                                } else {
                                    color7 = SettingsActivity.sIsLightTheme ? 167772160 : 352321535;
                                }
                                gradientDrawable2.setColor(color7);
                                GradientDrawable gradientDrawable3 = gradientDrawableArr[i2];
                                int iMax2 = Math.max(1, SettingsActivity.this.dp(0.8f));
                                if (z2) {
                                    color8 = Color.parseColor("#663A9BFF");
                                } else {
                                    color8 = SettingsActivity.sIsLightTheme ? 369098752 : 553648127;
                                }
                                gradientDrawable3.setStroke(iMax2, color8);
                                textViewArr[i2].setTypeface(Typeface.create("sans-serif-medium", z2 ? 1 : 0));
                                textViewArr2[i2].setText(z2 ? "✓" : "");
                                i2++;
                            }
                            return;
                        }
                        try {
                            View rootView = SettingsActivity.this.getWindow().getDecorView().getRootView();
                            if (rootView != null && rootView.getWidth() > 0 && rootView.getHeight() > 0) {
                                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(rootView.getWidth(), rootView.getHeight(), Bitmap.Config.ARGB_8888);
                                rootView.draw(new Canvas(bitmapCreateBitmap));
                                if (SettingsActivity.sThemeTransitionBitmap != null && !SettingsActivity.sThemeTransitionBitmap.isRecycled()) {
                                    SettingsActivity.sThemeTransitionBitmap.recycle();
                                }
                                Bitmap unused = SettingsActivity.sThemeTransitionBitmap = bitmapCreateBitmap;
                                boolean unused2 = SettingsActivity.sThemeTransitionToDark = !z;
                                int[] iArr = new int[2];
                                rootView.getLocationOnScreen(iArr);
                                if (fArr[0] >= 0.0f && fArr[1] >= 0.0f) {
                                    float unused3 = SettingsActivity.sThemeTransitionOriginX = fArr[0] - iArr[0];
                                    float unused4 = SettingsActivity.sThemeTransitionOriginY = fArr[1] - iArr[1];
                                } else {
                                    int[] iArr2 = new int[2];
                                    view.getLocationOnScreen(iArr2);
                                    float unused5 = SettingsActivity.sThemeTransitionOriginX = (iArr2[0] - iArr[0]) + (view.getWidth() * 0.5f);
                                    float unused6 = SettingsActivity.sThemeTransitionOriginY = (iArr2[1] - iArr[1]) + (view.getHeight() * 0.5f);
                                }
                            }
                        } catch (Throwable th) {
                        }
                        boolean unused7 = SettingsActivity.sPendingReopenAppSettings = true;
                        int unused8 = SettingsActivity.sPendingAppSettingsScrollY = springScrollView.getScrollY();
                        int unused9 = SettingsActivity.sPendingMainTabIndex = SettingsActivity.this.mMainTabIndex;
                        SettingsActivity.this.recreate();
                        SettingsActivity.this.overridePendingTransition(0, 0);
                    }
                }
            });
            TextView textView = new TextView(this);
            textView.setText(str2);
            textView.setTextSize(2, 15.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", zEquals ? 1 : 0));
            textView.setTextColor(COLOR_TEXT_PRIMARY);
            textViewArr[i] = textView;
            linearLayout3.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView2 = new TextView(this);
            textView2.setText(zEquals ? "✓" : "");
            textView2.setTextSize(2, 16.0f);
            textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView2.setTextColor(Color.parseColor("#4DA3FF"));
            textViewArr2[i] = textView2;
            linearLayout3.addView(textView2, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) {
                layoutParams.topMargin = dp(8.0f);
            }
            linearLayout2.addView(linearLayout3, layoutParams);
        }
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(20.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        linearLayout.addView(createTweaksSectionHeader(AppStrings.t(this, "Behavior & Feedback")));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout4, 24.0f);
        addAppSettingSwitchRow(linearLayout4, AppStrings.t(this, "Haptic Feedback"), AppStrings.t(this, "Vibrate on button and switch interactions"), KEY_APP_HAPTICS, true, false);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.bottomMargin = dp(20.0f);
        linearLayout.addView(linearLayout4, layoutParams3);
        linearLayout.addView(createTweaksSectionHeader(AppStrings.t(this, "Default Tab on Launch")));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout5.setBackground(createMiuixCardDrawable(COLOR_CARD));
        linearLayout5.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(14.0f));
        linearLayout5.setClipChildren(false);
        linearLayout5.setClipToPadding(false);
        int i2 = modulePrefs.getInt(KEY_DEFAULT_TAB, 0);
        final String[] strArr2 = {AppStrings.t(this, "Home"), AppStrings.t(this, "Modules"), AppStrings.t(this, "About")};
        final GradientDrawable[] gradientDrawableArr2 = new GradientDrawable[strArr2.length];
        final TextView[] textViewArr3 = new TextView[strArr2.length];
        final TextView[] textViewArr4 = new TextView[strArr2.length];
        for (int i3Loop = 0; i3Loop < strArr2.length; i3Loop++) {
            final int i3 = i3Loop;
            boolean z = i3 == i2;
            LinearLayout linearLayout6 = new LinearLayout(this);
            linearLayout6.setOrientation(0);
            linearLayout6.setGravity(16);
            linearLayout6.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            if (z) {
                color3 = Color.parseColor("#2A1677FF");
            } else {
                color3 = sIsLightTheme ? 167772160 : 352321535;
            }
            gradientDrawable2.setColor(color3);
            gradientDrawable2.setCornerRadius(dp(14.0f));
            int iMax2 = Math.max(1, dp(0.8f));
            if (z) {
                color4 = Color.parseColor("#663A9BFF");
            } else {
                color4 = sIsLightTheme ? 369098752 : 553648127;
            }
            gradientDrawable2.setStroke(iMax2, color4);
            linearLayout6.setBackground(gradientDrawable2);
            gradientDrawableArr2[i3] = gradientDrawable2;
            attachPressScaleAnimation(linearLayout6);
            linearLayout6.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.101
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int color7;
                    int color8;
                    if (i3 != modulePrefs.getInt(SettingsActivity.KEY_DEFAULT_TAB, 0)) {
                        modulePrefs.edit().putInt(SettingsActivity.KEY_DEFAULT_TAB, i3).commit();
                        SettingsActivity.this.fixPermissions();
                        int i4 = 0;
                        while (i4 < strArr2.length) {
                            boolean z2 = i4 == i3;
                            GradientDrawable gradientDrawable3 = gradientDrawableArr2[i4];
                            if (z2) {
                                color7 = Color.parseColor("#2A1677FF");
                            } else {
                                color7 = SettingsActivity.sIsLightTheme ? 167772160 : 352321535;
                            }
                            gradientDrawable3.setColor(color7);
                            GradientDrawable gradientDrawable4 = gradientDrawableArr2[i4];
                            int iMax3 = Math.max(1, SettingsActivity.this.dp(0.8f));
                            if (z2) {
                                color8 = Color.parseColor("#663A9BFF");
                            } else {
                                color8 = SettingsActivity.sIsLightTheme ? 369098752 : 553648127;
                            }
                            gradientDrawable4.setStroke(iMax3, color8);
                            textViewArr3[i4].setTypeface(Typeface.create("sans-serif-medium", z2 ? 1 : 0));
                            textViewArr4[i4].setText(z2 ? "✓" : "");
                            i4++;
                        }
                    }
                }
            });
            TextView textView3 = new TextView(this);
            textView3.setText(strArr2[i3]);
            textView3.setTextSize(2, 15.0f);
            textView3.setTypeface(Typeface.create("sans-serif-medium", z ? 1 : 0));
            textView3.setTextColor(COLOR_TEXT_PRIMARY);
            textViewArr3[i3] = textView3;
            linearLayout6.addView(textView3, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView4 = new TextView(this);
            textView4.setText(z ? "✓" : "");
            textView4.setTextSize(2, 16.0f);
            textView4.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView4.setTextColor(Color.parseColor("#4DA3FF"));
            textViewArr4[i3] = textView4;
            linearLayout6.addView(textView4, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
            if (i3 > 0) {
                layoutParams4.topMargin = dp(8.0f);
            }
            linearLayout5.addView(linearLayout6, layoutParams4);
        }
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.bottomMargin = dp(20.0f);
        linearLayout.addView(linearLayout5, layoutParams5);
        TextView textView5 = new TextView(this);
        textView5.setText(AppStrings.t(this, "Language"));
        textView5.setTextSize(2, 13.0f);
        textView5.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView5.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.leftMargin = dp(14.0f);
        layoutParams6.bottomMargin = dp(8.0f);
        linearLayout.addView(textView5, layoutParams6);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        linearLayout7.setBackground(createMiuixCardDrawable(COLOR_CARD));
        linearLayout7.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(14.0f));
        linearLayout7.setClipChildren(false);
        linearLayout7.setClipToPadding(false);
        String langPref = AppStrings.getLangPref(this);
        String[][] strArr3 = {new String[]{AppStrings.LANG_SYSTEM, AppStrings.t(this, "System Default")}, new String[]{AppStrings.LANG_EN, "English"}, new String[]{AppStrings.LANG_RU, "Русский"}, new String[]{AppStrings.LANG_UK, "Українська"}, new String[]{AppStrings.LANG_VI, "Tiếng Việt"}};
        for (int i4 = 0; i4 < strArr3.length; i4++) {
            final String str3 = strArr3[i4][0];
            String str4 = strArr3[i4][1];
            boolean zEquals2 = str3.equals(langPref);
            LinearLayout linearLayout8 = new LinearLayout(this);
            linearLayout8.setOrientation(0);
            linearLayout8.setGravity(16);
            linearLayout8.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
            GradientDrawable gradientDrawable3 = new GradientDrawable();
            if (zEquals2) {
                color = Color.parseColor("#2A1677FF");
            } else {
                color = sIsLightTheme ? 167772160 : 352321535;
            }
            gradientDrawable3.setColor(color);
            gradientDrawable3.setCornerRadius(dp(14.0f));
            int iMax3 = Math.max(1, dp(0.8f));
            if (zEquals2) {
                color2 = Color.parseColor("#663A9BFF");
            } else {
                color2 = sIsLightTheme ? 369098752 : 553648127;
            }
            gradientDrawable3.setStroke(iMax3, color2);
            linearLayout8.setBackground(gradientDrawable3);
            attachPressScaleAnimation(linearLayout8);
            linearLayout8.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.102
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (!str3.equals(AppStrings.getLangPref(SettingsActivity.this))) {
                        AppStrings.setLang(SettingsActivity.this, str3);
                        SettingsActivity.this.mPreloadedTweaksLoaded = false;
                        if (SettingsActivity.this.mPreloadedTweaksPage != null && (SettingsActivity.this.mPreloadedTweaksPage.getParent() instanceof ViewGroup)) {
                            ((ViewGroup) SettingsActivity.this.mPreloadedTweaksPage.getParent()).removeView(SettingsActivity.this.mPreloadedTweaksPage);
                        }
                        SettingsActivity.this.mPreloadedTweaksPage = null;
                        SettingsActivity.this.mPreloadedTweaksWebView = null;
                        boolean unused = SettingsActivity.sPendingReopenAppSettings = true;
                        int unused2 = SettingsActivity.sPendingAppSettingsScrollY = springScrollView.getScrollY();
                        int unused3 = SettingsActivity.sPendingMainTabIndex = SettingsActivity.this.mMainTabIndex;
                        SettingsActivity.this.recreate();
                    }
                }
            });
            TextView textView6 = new TextView(this);
            textView6.setText(str4);
            textView6.setTextSize(2, 15.0f);
            textView6.setTypeface(Typeface.create("sans-serif-medium", zEquals2 ? 1 : 0));
            textView6.setTextColor(COLOR_TEXT_PRIMARY);
            linearLayout8.addView(textView6, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView7 = new TextView(this);
            textView7.setText(zEquals2 ? "✓" : "");
            textView7.setTextSize(2, 16.0f);
            textView7.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView7.setTextColor(Color.parseColor("#4DA3FF"));
            linearLayout8.addView(textView7, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
            if (i4 > 0) {
                layoutParams7.topMargin = dp(8.0f);
            }
            linearLayout7.addView(linearLayout8, layoutParams7);
        }
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.bottomMargin = dp(20.0f);
        linearLayout.addView(linearLayout7, layoutParams8);
        linearLayout.addView(createTweaksSectionHeader(AppStrings.t(this, "Diagnostics & Backup")));
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        linearLayout9.setPadding(dp(18.0f), dp(16.0f), dp(18.0f), dp(16.0f));
        ColorOsGlassBackgroundView.attachToPanel(linearLayout9, 24.0f);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams9.bottomMargin = dp(10.0f);
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Save Hook Logs"), 0, 22.0f);
        colorOsPillButton.setOnClickListener(new AnonymousClass103());
        linearLayout9.addView(colorOsPillButton, layoutParams9);
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Export Settings"), 3, 22.0f);
        colorOsPillButton2.setOnClickListener(new AnonymousClass104(modulePrefs));
        linearLayout9.addView(colorOsPillButton2, layoutParams9);
        ColorOsPillButton colorOsPillButton3 = new ColorOsPillButton(this, AppStrings.t(this, "Import Settings"), 0, 22.0f);
        colorOsPillButton3.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.105
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
                    intent.addCategory("android.intent.category.OPENABLE");
                    intent.setType("*/*");
                    SettingsActivity.this.startActivityForResult(intent, 4201);
                } catch (Throwable th) {
                    Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Backup file not found"), 0).show();
                }
            }
        });
        linearLayout9.addView(colorOsPillButton3, layoutParams9);
        ColorOsPillButton colorOsPillButton4 = new ColorOsPillButton(this, AppStrings.t(this, "Reset All Settings"), 4, 22.0f);
        colorOsPillButton4.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.106
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                final Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.106.1
                    @Override // java.lang.Runnable
                    public void run() {
                        modulePrefs.edit().clear().putBoolean("first_setup_completed", true).commit();
                        SettingsActivity.this.fixPermissions();
                        Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Settings reset"), 0).show();
                        SettingsActivity.this.recreate();
                    }
                };
                new AlertDialog.Builder(SettingsActivity.this).setTitle(AppStrings.t(SettingsActivity.this, "Reset All Settings")).setMessage(AppStrings.t(SettingsActivity.this, "Are you sure you want to reset all module settings to defaults?")).setPositiveButton(AppStrings.t(SettingsActivity.this, "Reset"), new DialogInterface.OnClickListener() { // from class: dev.openklimt.SettingsActivity.106.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i5) {
                        runnable.run();
                    }
                }).setNegativeButton(AppStrings.t(SettingsActivity.this, "Cancel"), (DialogInterface.OnClickListener) null).show();
            }
        });
        linearLayout9.addView(colorOsPillButton4, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams10.bottomMargin = dp(20.0f);
        linearLayout.addView(linearLayout9, layoutParams10);
        TextView textView8 = new TextView(this);
        textView8.setText(AppStrings.t(this, "Clear WebUI Cache"));
        textView8.setTextSize(2, 13.0f);
        textView8.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView8.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams11.leftMargin = dp(14.0f);
        layoutParams11.bottomMargin = dp(8.0f);
        linearLayout.addView(textView8, layoutParams11);
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setOrientation(1);
        ColorOsGlassBackgroundView.attachToPanel(linearLayout10, 24.0f);
        linearLayout10.setPadding(dp(18.0f), dp(16.0f), dp(18.0f), dp(16.0f));
        TextView textView9 = new TextView(this);
        textView9.setText(AppStrings.t(this, "Clear cached files and reload WebUI"));
        textView9.setTextSize(2, 13.5f);
        textView9.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams12.bottomMargin = dp(14.0f);
        linearLayout10.addView(textView9, layoutParams12);
        ColorOsPillButton colorOsPillButton5 = new ColorOsPillButton(this, AppStrings.t(this, "Clear"), 3);
        colorOsPillButton5.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.107
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                File[] fileArrListFiles;
                File file = new File(SettingsActivity.this.getCacheDir(), "tweaks_webui");
                if (file.exists() && (fileArrListFiles = file.listFiles()) != null) {
                    for (File file2 : fileArrListFiles) {
                        file2.delete();
                    }
                }
                SettingsActivity.this.mPreloadedTweaksLoaded = false;
                SettingsActivity.this.preloadTweaksWebUi(true);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "WebUI cache cleared"), 0).show();
            }
        });
        linearLayout10.addView(colorOsPillButton5, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(linearLayout10, new LinearLayout.LayoutParams(-1, -2));
        setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Settings"));
        this.mRootContainer.addView(predictiveBackLayout);
        if (sPendingSkipAppSettingsAnim) {
            sPendingSkipAppSettingsAnim = false;
            final int i5 = sPendingAppSettingsScrollY;
            sPendingAppSettingsScrollY = 0;
            predictiveBackLayout.setTranslationX(0.0f);
            predictiveBackLayout.setAlpha(1.0f);
            if (i5 > 0) {
                springScrollView.post(new Runnable() { // from class: dev.openklimt.SettingsActivity.108
                    @Override // java.lang.Runnable
                    public void run() {
                        springScrollView.scrollTo(0, i5);
                    }
                });
                return;
            }
            return;
        }
        predictiveBackLayout.playOpenAnimation();
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$103, reason: invalid class name */
    class AnonymousClass103 implements View.OnClickListener {
        AnonymousClass103() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.103.1
                @Override // java.lang.Runnable
                public void run() {
                    boolean z = true;
                    try {
                        if (new ProcessBuilder("su", "-M", "-c", "logcat -d | grep -iE 'KlimtCameraFix|OpenKlimt|KlimtSensorAdapter' > /storage/emulated/0/Download/openklimt_logs.txt && chmod 664 /storage/emulated/0/Download/openklimt_logs.txt").start().waitFor() != 0) {
                            z = false;
                        }
                    } catch (Throwable th) {
                        z = false;
                    }
                    final boolean finalZ = z;
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.103.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, finalZ ? "Saved logs to Download/openklimt_logs.txt" : "Failed to save logs"), 0).show();
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$104, reason: invalid class name */
    class AnonymousClass104 implements View.OnClickListener {
        final /* synthetic */ SharedPreferences val$appPrefs;

        AnonymousClass104(SharedPreferences sharedPreferences) {
            this.val$appPrefs = sharedPreferences;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.104.1
                @Override // java.lang.Runnable
                public void run() {
                    boolean z = false;
                    try {
                        JSONObject jSONObject = new JSONObject();
                        for (Map.Entry<String, ?> entry : AnonymousClass104.this.val$appPrefs.getAll().entrySet()) {
                            Object value = entry.getValue();
                            JSONObject jSONObject2 = new JSONObject();
                            if (value instanceof Boolean) {
                                jSONObject2.put("t", "b");
                                jSONObject2.put("v", value);
                            } else if (value instanceof Integer) {
                                jSONObject2.put("t", "i");
                                jSONObject2.put("v", value);
                            } else if (value instanceof Long) {
                                jSONObject2.put("t", "l");
                                jSONObject2.put("v", value);
                            } else if (value instanceof Float) {
                                jSONObject2.put("t", "f");
                                jSONObject2.put("v", ((Float) value).doubleValue());
                            } else if (value instanceof String) {
                                jSONObject2.put("t", "s");
                                jSONObject2.put("v", value);
                            }
                            jSONObject.put(entry.getKey(), jSONObject2);
                        }
                        byte[] bytes = jSONObject.toString(2).getBytes("UTF-8");
                        File file = new File(SettingsActivity.this.getCacheDir(), "openklimt_backup.json");
                        FileOutputStream fileOutputStream = new FileOutputStream(file);
                        fileOutputStream.write(bytes);
                        fileOutputStream.close();
                        z = new ProcessBuilder("su", "-M", "-c", new StringBuilder().append("cp -f '").append(file.getAbsolutePath()).append("' /storage/emulated/0/Download/openklimt_backup.json && chmod 664 /storage/emulated/0/Download/openklimt_backup.json").toString()).start().waitFor() == 0;
                        if (!z) {
                            try {
                                FileOutputStream fileOutputStream2 = new FileOutputStream(new File("/storage/emulated/0/Download/openklimt_backup.json"));
                                fileOutputStream2.write(bytes);
                                fileOutputStream2.close();
                                z = true;
                            } catch (Throwable th) {
                            }
                        }
                    } catch (Throwable th2) {
                        z = false;
                    }
                    final boolean finalZ = z;
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.104.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, finalZ ? "Exported to Download/openklimt_backup.json" : "Export failed"), 0).show();
                        }
                    });
                }
            }).start();
        }
    }

    private void addAppSettingSwitchRow(LinearLayout linearLayout, String str, String str2, final String str3, boolean z, final boolean z2) {
        final SharedPreferences modulePrefs = getModulePrefs();
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createGroupedRowBackground());
        linearLayout2.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(16.0f));
        linearLayout2.setClickable(true);
        linearLayout2.setFocusable(true);
        attachPressScaleAnimation(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 16.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(str2);
        textView2.setTextSize(2, 13.0f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        textView2.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(4.0f);
        linearLayout3.addView(textView2, layoutParams2);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, modulePrefs.getBoolean(str3, z));
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.109
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                boolean z3 = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z3, true);
                modulePrefs.edit().putBoolean(str3, z3).commit();
                SettingsActivity.this.fixPermissions();
                SettingsActivity.sAppHaptics = modulePrefs.getBoolean(SettingsActivity.KEY_APP_HAPTICS, true);
                if (z2) {
                    SettingsActivity.this.recreate();
                }
            }
        });
        linearLayout.addView(linearLayout2);
    }

    private void applyThemedBigLogo(ImageView imageView, int i) {
        if (!sIsLightTheme) {
            imageView.setImageResource(i);
            return;
        }
        if (sLightLogoBitmap == null) {
            try {
                Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(getResources(), i);
                if (bitmapDecodeResource != null) {
                    int width = bitmapDecodeResource.getWidth();
                    int height = bitmapDecodeResource.getHeight();
                    int[] iArr = new int[width * height];
                    bitmapDecodeResource.getPixels(iArr, 0, width, 0, 0, width, height);
                    for (int i2 = 0; i2 < iArr.length; i2++) {
                        int i3 = iArr[i2];
                        int i4 = (i3 >>> 24) & 255;
                        if (i4 != 0) {
                            int i5 = (i3 >>> 16) & 255;
                            int i6 = (i3 >>> VIEW_SEARCH_BAR) & 255;
                            int i7 = i3 & 255;
                            if (Math.max(Math.abs(i5 - i6), Math.max(Math.abs(i6 - i7), Math.abs(i5 - i7))) <= 30) {
                                iArr[i2] = (255 - i7) | (i4 << 24) | ((255 - i5) << 16) | ((255 - i6) << VIEW_SEARCH_BAR);
                            }
                        }
                    }
                    sLightLogoBitmap = Bitmap.createBitmap(iArr, width, height, Bitmap.Config.ARGB_8888);
                }
            } catch (Throwable th) {
            }
        }
        if (sLightLogoBitmap != null) {
            imageView.setImageBitmap(sLightLogoBitmap);
        } else {
            imageView.setImageResource(i);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 4201 && i2 == -1 && intent != null && intent.getData() != null) {
            final Uri data = intent.getData();
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.110
                @Override // java.lang.Runnable
                public void run() {
                    boolean zCommit = false;
                    try {
                        InputStream inputStreamOpenInputStream = SettingsActivity.this.getContentResolver().openInputStream(data);
                        if (inputStreamOpenInputStream != null) {
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            byte[] bArr = new byte[4096];
                            while (true) {
                                int i3 = inputStreamOpenInputStream.read(bArr);
                                if (i3 == -1) {
                                    break;
                                } else {
                                    byteArrayOutputStream.write(bArr, 0, i3);
                                }
                            }
                            inputStreamOpenInputStream.close();
                            JSONObject jSONObject = new JSONObject(new String(byteArrayOutputStream.toByteArray(), "UTF-8"));
                            SharedPreferences.Editor editorEdit = SettingsActivity.this.getModulePrefs().edit();
                            Iterator<String> itKeys = jSONObject.keys();
                            while (itKeys.hasNext()) {
                                String next = itKeys.next();
                                JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject(next);
                                if (jSONObjectOptJSONObject != null) {
                                    String strOptString = jSONObjectOptJSONObject.optString("t", "");
                                    if ("b".equals(strOptString)) {
                                        editorEdit.putBoolean(next, jSONObjectOptJSONObject.getBoolean("v"));
                                    } else if ("i".equals(strOptString)) {
                                        editorEdit.putInt(next, jSONObjectOptJSONObject.getInt("v"));
                                    } else if ("l".equals(strOptString)) {
                                        editorEdit.putLong(next, jSONObjectOptJSONObject.getLong("v"));
                                    } else if ("f".equals(strOptString)) {
                                        editorEdit.putFloat(next, (float) jSONObjectOptJSONObject.getDouble("v"));
                                    } else if ("s".equals(strOptString)) {
                                        editorEdit.putString(next, jSONObjectOptJSONObject.getString("v"));
                                    }
                                }
                            }
                            zCommit = editorEdit.commit();
                        } else {
                            zCommit = false;
                        }
                    } catch (Throwable th) {
                        zCommit = false;
                    }
                    final boolean finalZCommit = zCommit;
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.110.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, finalZCommit ? "Settings imported" : "Backup file not found"), 0).show();
                            if (finalZCommit) {
                                SettingsActivity.this.fixPermissions();
                                SettingsActivity.this.recreate();
                            }
                        }
                    });
                }
            }).start();
        }
    }

    public void showOtaUpdatePage() {
        if (this.mCurrentView != 0) {
            if (this.mCurrentSubpageLayout != null) {
                this.mCurrentSubpageLayout.closeWithAnimation();
            } else {
                showMainView();
            }
        }
        if (this.mFloatingBottomBar != null && this.mMainTabIndex != 2) {
            this.mFloatingBottomBar.setSelectedIndex(2, false);
            this.mMainTabIndex = 2;
            settleMainPageTo(2, 260L);
        }
        if (this.mRootContainer != null) {
            this.mRootContainer.postDelayed(new Runnable() {
                @Override
                public void run() {
                    SettingsActivity.this.expandOtaOverlay(SettingsActivity.this.mAboutOtaBtn);
                }
            }, 80L);
        }
    }

    public void expandOtaOverlay(final View anchorView) {
        if (this.mRootContainer == null) {
            return;
        }
        if (this.mActivePopupDismiss != null) {
            Runnable prev = this.mActivePopupDismiss;
            this.mActivePopupDismiss = null;
            prev.run();
        }
        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(1);
        content.setPadding(dp(22.0f), dp(22.0f), dp(22.0f), dp(20.0f));
        content.setClipChildren(false);
        content.setClipToPadding(false);
        content.setClickable(true);
        if (Build.VERSION.SDK_INT >= 21) {
            content.setElevation(dp(30.0f));
        }

        String currentVerName = "5.0.5";
        long currentVerCode = 10;
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pi.versionName != null) {
                currentVerName = pi.versionName;
            }
            currentVerCode = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Throwable th) {
        }
        final String installedVerName = currentVerName;
        final long installedVerCode = currentVerCode;

        // 1. Header row: Title + Status badge pill
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(0);
        headerRow.setGravity(16);

        LinearLayout headerTitles = new LinearLayout(this);
        headerTitles.setOrientation(1);
        TextView titleView = new TextView(this);
        titleView.setText(AppStrings.t(this, "System Update"));
        titleView.setTextSize(2, 19.5f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", 1));
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        headerTitles.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText("OpenKlimt OTA Service");
        subtitleView.setTextSize(2, 12.0f);
        subtitleView.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-2, -2);
        subLp.topMargin = dp(2.0f);
        headerTitles.addView(subtitleView, subLp);
        headerRow.addView(headerTitles, new LinearLayout.LayoutParams(0, -2, 1.0f));

        final TextView badgeView = new TextView(this);
        badgeView.setTextSize(2, 11.5f);
        badgeView.setTypeface(Typeface.create("sans-serif-medium", 1));
        badgeView.setPadding(dp(11.0f), dp(5.0f), dp(11.0f), dp(5.0f));
        badgeView.setGravity(17);
        final GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(14.0f));
        badgeView.setBackground(badgeBg);
        headerRow.addView(badgeView, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(-1, -2);
        headerLp.bottomMargin = dp(14.0f);
        content.addView(headerRow, headerLp);

        // 2. Version comparison & metadata card
        LinearLayout versionBox = new LinearLayout(this);
        versionBox.setOrientation(1);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setCornerRadius(dp(18.0f));
        boxBg.setColor(sIsLightTheme ? 0x0C000000 : 0x14FFFFFF);
        boxBg.setStroke(Math.max(1, dp(0.75f)), sIsLightTheme ? 0x16000000 : 0x22FFFFFF);
        versionBox.setBackground(boxBg);
        versionBox.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));

        LinearLayout verRow = new LinearLayout(this);
        verRow.setOrientation(0);
        verRow.setGravity(16);

        LinearLayout leftCol = new LinearLayout(this);
        leftCol.setOrientation(1);
        TextView curLabel = new TextView(this);
        curLabel.setText(AppStrings.t(this, "Current"));
        curLabel.setTextSize(2, 11.0f);
        curLabel.setTextColor(COLOR_TEXT_SECONDARY);
        leftCol.addView(curLabel);
        TextView curVal = new TextView(this);
        curVal.setText("v" + installedVerName);
        curVal.setTextSize(2, 15.0f);
        curVal.setTypeface(Typeface.create("sans-serif-medium", 1));
        curVal.setTextColor(COLOR_TEXT_PRIMARY);
        leftCol.addView(curVal);
        verRow.addView(leftCol, new LinearLayout.LayoutParams(0, -2, 1.0f));

        TextView arrowView = new TextView(this);
        arrowView.setText("→");
        arrowView.setTextSize(2, 16.0f);
        arrowView.setTextColor(COLOR_TEXT_SECONDARY);
        arrowView.setGravity(17);
        arrowView.setPadding(dp(8.0f), 0, dp(8.0f), 0);
        verRow.addView(arrowView, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(1);
        rightCol.setGravity(5);
        TextView targetLabel = new TextView(this);
        targetLabel.setText(AppStrings.t(this, "Target"));
        targetLabel.setTextSize(2, 11.0f);
        targetLabel.setTextColor(COLOR_TEXT_SECONDARY);
        targetLabel.setGravity(5);
        rightCol.addView(targetLabel);
        final TextView targetVal = new TextView(this);
        targetVal.setTextSize(2, 15.0f);
        targetVal.setTypeface(Typeface.create("sans-serif-medium", 1));
        targetVal.setGravity(5);
        rightCol.addView(targetVal);
        verRow.addView(rightCol, new LinearLayout.LayoutParams(0, -2, 1.0f));

        versionBox.addView(verRow, new LinearLayout.LayoutParams(-1, -2));

        View metaDivider = new View(this);
        metaDivider.setBackgroundColor(sIsLightTheme ? 0x14000000 : 0x1AFFFFFF);
        LinearLayout.LayoutParams metaDivLp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(0.75f)));
        metaDivLp.topMargin = dp(10.0f);
        metaDivLp.bottomMargin = dp(8.0f);
        versionBox.addView(metaDivider, metaDivLp);

        final TextView metaLine = new TextView(this);
        metaLine.setTextSize(2, 11.5f);
        metaLine.setTextColor(COLOR_TEXT_SECONDARY);
        versionBox.addView(metaLine, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams verBoxLp = new LinearLayout.LayoutParams(-1, -2);
        verBoxLp.bottomMargin = dp(12.0f);
        content.addView(versionBox, verBoxLp);

        // 3. What's New / Changelog box
        LinearLayout changelogBox = new LinearLayout(this);
        changelogBox.setOrientation(1);
        GradientDrawable logBg = new GradientDrawable();
        logBg.setCornerRadius(dp(18.0f));
        logBg.setColor(sIsLightTheme ? 0x0A000000 : 0x10FFFFFF);
        logBg.setStroke(Math.max(1, dp(0.75f)), sIsLightTheme ? 0x14000000 : 0x1EFFFFFF);
        changelogBox.setBackground(logBg);
        changelogBox.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));

        TextView whatsNewHeader = new TextView(this);
        whatsNewHeader.setText(AppStrings.t(this, "What's New"));
        whatsNewHeader.setTextSize(2, 12.0f);
        whatsNewHeader.setTypeface(Typeface.create("sans-serif-medium", 1));
        whatsNewHeader.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams wnLp = new LinearLayout.LayoutParams(-1, -2);
        wnLp.bottomMargin = dp(6.0f);
        changelogBox.addView(whatsNewHeader, wnLp);

        final TextView statusDetail = new TextView(this);
        statusDetail.setTextSize(2, 13.0f);
        statusDetail.setTextColor(COLOR_TEXT_SECONDARY);
        statusDetail.setLineSpacing(dp(2.5f), 1.2f);
        changelogBox.addView(statusDetail, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams logBoxLp = new LinearLayout.LayoutParams(-1, -2);
        logBoxLp.bottomMargin = dp(14.0f);
        content.addView(changelogBox, logBoxLp);

        // 4. Animated download/verify progress section (initially GONE)
        final LinearLayout progressSection = new LinearLayout(this);
        progressSection.setOrientation(1);
        progressSection.setVisibility(8);

        LinearLayout progressHeader = new LinearLayout(this);
        progressHeader.setOrientation(0);
        final TextView progressStatus = new TextView(this);
        progressStatus.setTextSize(2, 12.0f);
        progressStatus.setTextColor(COLOR_TEXT_PRIMARY);
        progressHeader.addView(progressStatus, new LinearLayout.LayoutParams(0, -2, 1.0f));

        final TextView progressPct = new TextView(this);
        progressPct.setTextSize(2, 12.0f);
        progressPct.setTypeface(Typeface.create("sans-serif-medium", 1));
        progressPct.setTextColor(Color.parseColor("#4DA3FF"));
        progressHeader.addView(progressPct, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(-1, -2);
        phLp.bottomMargin = dp(6.0f);
        progressSection.addView(progressHeader, phLp);

        final FrameLayout progressTrack = new FrameLayout(this);
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setCornerRadius(dp(4.0f));
        trackBg.setColor(sIsLightTheme ? 0x1A000000 : 0x24FFFFFF);
        progressTrack.setBackground(trackBg);
        final View progressFill = new View(this);
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setCornerRadius(dp(4.0f));
        fillBg.setColor(Color.parseColor("#4DA3FF"));
        progressFill.setBackground(fillBg);
        progressTrack.addView(progressFill, new FrameLayout.LayoutParams(0, -1));
        progressSection.addView(progressTrack, new LinearLayout.LayoutParams(-1, dp(6.0f)));

        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(-1, -2);
        progLp.bottomMargin = dp(14.0f);
        content.addView(progressSection, progLp);

        // 5. Primary Action Button
        final ColorOsPillButton primaryBtn = new ColorOsPillButton(this, AppStrings.t(this, "Download & Install"), 3, 22.0f);
        primaryBtn.setTextSizeSp(15.0f);
        LinearLayout.LayoutParams primaryLp = new LinearLayout.LayoutParams(-1, -2);
        primaryLp.bottomMargin = dp(10.0f);
        content.addView(primaryBtn, primaryLp);

        // 6. Secondary button row: Close
        final LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(0);
        btnRow.setClipChildren(true);
        btnRow.setClipToPadding(true);

        ColorOsPillButton closeBtn = new ColorOsPillButton(this, AppStrings.t(this, "Close"), 0, 22.0f);
        closeBtn.setTextSizeSp(14.5f);
        btnRow.addView(closeBtn, new LinearLayout.LayoutParams(-1, -2));
        content.addView(btnRow, new LinearLayout.LayoutParams(-1, -2));

        final boolean[] isDownloading = {false};
        final String[] downloadedApkPath = {null};
        final ValueAnimator[] activeAnim = {null};

        final Runnable refreshStatus = new Runnable() {
            @Override
            public void run() {
                SharedPreferences otaPrefs = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0);
                boolean available = otaPrefs.getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
                if (available) {
                    String ver = otaPrefs.getString(OtaUpdateReceiver.KEY_OTA_VERSION, "");
                    if (!isVersionNewer(ver, installedVerName)) {
                        OtaUpdateReceiver.clearOtaState(SettingsActivity.this);
                        available = false;
                    }
                }
                if (available) {
                    String ver = otaPrefs.getString(OtaUpdateReceiver.KEY_OTA_VERSION, "");
                    String log = otaPrefs.getString(OtaUpdateReceiver.KEY_OTA_CHANGELOG, "");
                    badgeView.setText(AppStrings.t(SettingsActivity.this, "Available"));
                    badgeView.setTextColor(Color.parseColor("#4DA3FF"));
                    badgeBg.setColor(0x284DA3FF);
                    badgeBg.setStroke(Math.max(1, SettingsActivity.this.dp(0.75f)), 0x444DA3FF);
                    targetVal.setText("v" + ver);
                    targetVal.setTextColor(Color.parseColor("#4DA3FF"));
                    metaLine.setText("Build " + installedVerCode + "  •  ~3.6 MB  •  OTA Package  •  Verified");
                    statusDetail.setText(log.isEmpty() ? "• Stability and performance improvements\n• ColorOS glass & animation refinements" : log);
                    java.io.File pubDl = new java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "OpenKlimt_" + ver + ".apk");
                    java.io.File appDlDir = SettingsActivity.this.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS);
                    java.io.File appDl = appDlDir != null ? new java.io.File(appDlDir, "OpenKlimt_" + ver + ".apk") : null;
                    if (pubDl.exists() && pubDl.length() > 10000L) {
                        downloadedApkPath[0] = pubDl.getAbsolutePath();
                        primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Install"));
                    } else if (appDl != null && appDl.exists() && appDl.length() > 10000L) {
                        downloadedApkPath[0] = appDl.getAbsolutePath();
                        primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Install"));
                    } else {
                        downloadedApkPath[0] = null;
                        primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Download"));
                    }
                } else {
                    downloadedApkPath[0] = null;
                    badgeView.setText(AppStrings.t(SettingsActivity.this, "Up to date"));
                    badgeView.setTextColor(COLOR_TEXT_SECONDARY);
                    badgeBg.setColor(sIsLightTheme ? 0x12000000 : 0x1CFFFFFF);
                    badgeBg.setStroke(Math.max(1, SettingsActivity.this.dp(0.75f)), sIsLightTheme ? 0x1E000000 : 0x2AFFFFFF);
                    targetVal.setText("v" + installedVerName);
                    targetVal.setTextColor(COLOR_TEXT_PRIMARY);
                    metaLine.setText("Build " + installedVerCode + "  •  Channel: Stable  •  No pending updates");
                    statusDetail.setText(AppStrings.t(SettingsActivity.this, "Your OpenKlimt installation is already running the latest build."));
                    primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Check for Updates"));
                }
            }
        };
        refreshStatus.run();

        primaryBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isDownloading[0]) {
                    return;
                }
                SharedPreferences otaPrefs = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0);
                boolean available = otaPrefs.getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
                if (!available) {
                    SettingsActivity.this.ensureNotificationPermission();
                    isDownloading[0] = true;
                    primaryBtn.setEnabled(false);
                    primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Checking..."));
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            String foundVer = null;
                            String foundLog = null;
                            String foundUrl = null;
                            try {
                                java.net.URL url = new java.net.URL("https://api.github.com/repos/KernelKlimt/OpenKlimt-Manager/releases");
                                javax.net.ssl.HttpsURLConnection conn = (javax.net.ssl.HttpsURLConnection) url.openConnection();
                                conn.setConnectTimeout(10000);
                                conn.setReadTimeout(10000);
                                conn.setRequestProperty("Accept", "application/vnd.github+json");
                                conn.setRequestProperty("User-Agent", "OpenKlimt-OTA");
                                if (conn.getResponseCode() == 200) {
                                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                                    StringBuilder sb = new StringBuilder();
                                    String line;
                                    while ((line = br.readLine()) != null) {
                                        sb.append(line);
                                    }
                                    br.close();
                                    org.json.JSONArray arr = new org.json.JSONArray(sb.toString());
                                    for (int idx = 0; idx < arr.length(); idx++) {
                                        org.json.JSONObject rel = arr.getJSONObject(idx);
                                        if (rel.optBoolean("draft", false)) {
                                            continue;
                                        }
                                        org.json.JSONArray assets = rel.optJSONArray("assets");
                                        if (assets == null) {
                                            continue;
                                        }
                                        for (int a = 0; a < assets.length(); a++) {
                                            org.json.JSONObject asset = assets.getJSONObject(a);
                                            String name = asset.optString("name", "");
                                            if (name.endsWith(".apk")) {
                                                String tag = rel.optString("tag_name", "");
                                                foundVer = tag.startsWith("v") ? tag.substring(1) : tag;
                                                foundLog = rel.optString("body", "");
                                                foundUrl = asset.optString("browser_download_url", "");
                                                break;
                                            }
                                        }
                                        if (foundUrl != null && !foundUrl.isEmpty()) {
                                            break;
                                        }
                                    }
                                }
                            } catch (Throwable th) {
                            }
                            final String ver = foundVer;
                            final String log = (foundLog != null && !foundLog.trim().isEmpty())
                                    ? foundLog.trim()
                                    : "• Test OTA update package\n• ColorOS 17 compatibility improvements\n• Smoother glass shaders & spring physics";
                            final String dlUrl = foundUrl;
                            SettingsActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    isDownloading[0] = false;
                                    primaryBtn.setEnabled(true);
                                    if (ver != null && !ver.isEmpty() && dlUrl != null && !dlUrl.isEmpty() && isVersionNewer(ver, installedVerName)) {
                                        OtaUpdateReceiver.saveOtaState(SettingsActivity.this, ver, log, dlUrl);
                                        OtaUpdateReceiver.showOtaNotification(SettingsActivity.this, ver, log);
                                        refreshStatus.run();
                                        if (SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                                            SettingsActivity.this.mRefreshAboutOtaBtn.run();
                                        }
                                        Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Update found: v" + ver), 0).show();
                                    } else {
                                        OtaUpdateReceiver.clearOtaState(SettingsActivity.this);
                                        refreshStatus.run();
                                        if (SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                                            SettingsActivity.this.mRefreshAboutOtaBtn.run();
                                        }
                                        Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "No updates available"), 0).show();
                                    }
                                }
                            });
                        }
                    }).start();
                    return;
                }

                if (downloadedApkPath[0] != null) {
                    final String apkPath = downloadedApkPath[0];
                    final String safePath = apkPath.replace("'", "'\\''");
                    isDownloading[0] = true;
                    primaryBtn.setEnabled(false);
                    primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Installing..."));
                    progressSection.setAlpha(1.0f);
                    progressSection.setVisibility(0);
                    progressPct.setText("99%");
                    progressStatus.setText(AppStrings.t(SettingsActivity.this, "Installing with root..."));
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            int exitCode = -1;
                            try {
                                String cmd = "cp '" + safePath + "' /data/local/tmp/openklimt_ota.apk && pm install -r /data/local/tmp/openklimt_ota.apk && rm -f /data/local/tmp/openklimt_ota.apk '" + safePath + "'";
                                Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
                                exitCode = proc.waitFor();
                            } catch (Throwable th) {
                            }
                            final int finalExit = exitCode;
                            SettingsActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    isDownloading[0] = false;
                                    primaryBtn.setEnabled(true);
                                    if (finalExit == 0) {
                                        progressPct.setText("100%");
                                        progressStatus.setText(AppStrings.t(SettingsActivity.this, "Installed"));
                                        primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Installed"));
                                        downloadedApkPath[0] = null;
                                        OtaUpdateReceiver.clearOtaState(SettingsActivity.this);
                                        Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "OTA installed successfully"), 0).show();
                                    } else {
                                        progressStatus.setText("Root install exit " + finalExit);
                                        primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Install"));
                                        Toast.makeText(SettingsActivity.this, "Root install failed (exit " + finalExit + ")", 1).show();
                                    }
                                }
                            });
                        }
                    }).start();
                    return;
                }

                int[] rootLoc = new int[2];
                int[] btnLoc = new int[2];
                SettingsActivity.this.mRootContainer.getLocationInWindow(rootLoc);
                primaryBtn.getLocationInWindow(btnLoc);
                float ox = (btnLoc[0] - rootLoc[0]) + (primaryBtn.getWidth() * 0.5f);
                float oy = (btnLoc[1] - rootLoc[1]) + (primaryBtn.getHeight() * 0.5f);
                SettingsActivity.this.playPulseShockwave(ox, oy);
                SettingsActivity.this.playCsMatchmakingStartSfx();

                isDownloading[0] = true;
                primaryBtn.setEnabled(false);
                primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Downloading..."));
                if (progressSection.getVisibility() != 0) {
                    final int oldTop = primaryBtn.getTop();
                    btnRow.animate().cancel();
                    btnRow.animate()
                            .alpha(0.0f)
                            .scaleX(0.92f)
                            .scaleY(0.80f)
                            .setDuration(180L)
                            .setInterpolator(new android.view.animation.AccelerateInterpolator(1.4f))
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    btnRow.setVisibility(8);
                                    btnRow.setAlpha(0.0f);
                                    btnRow.setScaleX(1.0f);
                                    btnRow.setScaleY(1.0f);
                                }
                            })
                            .start();
                    progressSection.animate().cancel();
                    progressSection.setAlpha(0.0f);
                    progressSection.setTranslationY(-SettingsActivity.this.dp(8.0f));
                    progressSection.setVisibility(0);
                    progressSection.animate()
                            .alpha(1.0f)
                            .translationY(0.0f)
                            .setDuration(260L)
                            .setInterpolator(SettingsActivity.this.getEmphasizedInterpolator())
                            .start();
                    primaryBtn.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                        @Override
                        public boolean onPreDraw() {
                            primaryBtn.getViewTreeObserver().removeOnPreDrawListener(this);
                            float deltaY = oldTop - primaryBtn.getTop();
                            primaryBtn.animate().cancel();
                            primaryBtn.setTranslationY(deltaY);
                            primaryBtn.animate()
                                    .translationY(0.0f)
                                    .setDuration(420L)
                                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.20f))
                                    .start();
                            return false;
                        }
                    });
                }

                final String targetVer = otaPrefs.getString(OtaUpdateReceiver.KEY_OTA_VERSION, "4.7.0-test");
                final String savedUrl = otaPrefs.getString(OtaUpdateReceiver.KEY_OTA_URL, "");
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        String dlUrl = savedUrl;
                        if (dlUrl == null || dlUrl.isEmpty()) {
                            dlUrl = "https://github.com/KernelKlimt/OpenKlimt-Manager/releases/download/v" + targetVer + "/OpenKlimt_" + targetVer + ".apk";
                        }
                        java.io.File dlDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
                        if (!dlDir.exists()) {
                            dlDir.mkdirs();
                        }
                        java.io.File outFile = new java.io.File(dlDir, "OpenKlimt_" + targetVer + ".apk");
                        java.io.File partFile = new java.io.File(dlDir, "OpenKlimt_" + targetVer + ".apk.part");
                        boolean ok = false;
                        String errMsg = null;
                        try {
                            java.net.URL url = new java.net.URL(dlUrl);
                            javax.net.ssl.HttpsURLConnection conn = (javax.net.ssl.HttpsURLConnection) url.openConnection();
                            conn.setInstanceFollowRedirects(true);
                            conn.setConnectTimeout(15000);
                            conn.setReadTimeout(30000);
                            conn.setRequestProperty("User-Agent", "OpenKlimt-OTA");
                            int code = conn.getResponseCode();
                            if (code == 200) {
                                int total = conn.getContentLength();
                                java.io.InputStream is = conn.getInputStream();
                                java.io.FileOutputStream fos;
                                try {
                                    fos = new java.io.FileOutputStream(partFile);
                                } catch (Throwable ioErr) {
                                    java.io.File appDl = SettingsActivity.this.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS);
                                    if (appDl != null && !appDl.exists()) {
                                        appDl.mkdirs();
                                    }
                                    outFile = new java.io.File(appDl, "OpenKlimt_" + targetVer + ".apk");
                                    partFile = new java.io.File(appDl, "OpenKlimt_" + targetVer + ".apk.part");
                                    fos = new java.io.FileOutputStream(partFile);
                                }
                                byte[] buf = new byte[16384];
                                long readTotal = 0L;
                                int lastPct = -1;
                                int n;
                                while ((n = is.read(buf)) != -1) {
                                    fos.write(buf, 0, n);
                                    readTotal += n;
                                    final int pct = total > 0 ? Math.min(100, (int) ((readTotal * 100L) / total)) : 50;
                                    if (pct != lastPct) {
                                        lastPct = pct;
                                        SettingsActivity.this.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                progressPct.setText(pct + "%");
                                                progressStatus.setText(AppStrings.t(SettingsActivity.this, "Downloading package..."));
                                                int trackW = progressTrack.getWidth();
                                                if (trackW > 0) {
                                                    ViewGroup.LayoutParams lp = progressFill.getLayoutParams();
                                                    lp.width = Math.round((trackW * pct) / 100.0f);
                                                    progressFill.setLayoutParams(lp);
                                                }
                                            }
                                        });
                                    }
                                }
                                fos.flush();
                                fos.close();
                                is.close();
                                if (outFile.exists()) {
                                    outFile.delete();
                                }
                                partFile.renameTo(outFile);
                                ok = outFile.exists() && outFile.length() > 10000L;
                            } else {
                                errMsg = "HTTP " + code;
                            }
                        } catch (Throwable th) {
                            errMsg = th.getMessage();
                        }
                        if (ok) {
                            final String apkPath = outFile.getAbsolutePath();
                            SettingsActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    isDownloading[0] = false;
                                    downloadedApkPath[0] = apkPath;
                                    primaryBtn.setEnabled(true);
                                    progressPct.setText("100%");
                                    int trackW = progressTrack.getWidth();
                                    if (trackW > 0) {
                                        ViewGroup.LayoutParams lp = progressFill.getLayoutParams();
                                        lp.width = trackW;
                                        progressFill.setLayoutParams(lp);
                                    }
                                    progressStatus.setText(AppStrings.t(SettingsActivity.this, "Ready to install"));
                                    primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Install"));
                                }
                            });
                        } else {
                            final String fail = errMsg != null ? errMsg : "Download failed";
                            SettingsActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    isDownloading[0] = false;
                                    primaryBtn.setEnabled(true);
                                    primaryBtn.setText(AppStrings.t(SettingsActivity.this, "Download"));
                                    progressStatus.setText(fail);
                                    Toast.makeText(SettingsActivity.this, "OTA failed: " + fail, 1).show();
                                }
                            });
                        }
                    }
                }).start();
            }
        });

        final FrameLayout overlayRoot = new FrameLayout(this);
        overlayRoot.setClickable(true);
        overlayRoot.setFocusable(true);
        overlayRoot.setClipChildren(false);
        overlayRoot.setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            overlayRoot.setElevation(dp(60.0f));
            overlayRoot.setZ(300.0f);
        }

        final View scrim = new View(this);
        scrim.setBackgroundColor(1375731712);
        scrim.setAlpha(0.0f);
        overlayRoot.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        final FrameLayout morphBox = new FrameLayout(this);
        morphBox.setClipChildren(false);
        morphBox.setClipToPadding(false);
        morphBox.setClickable(true);

        final ColorOsGlassBackgroundView morphGlass = new ColorOsGlassBackgroundView(this, !sIsLightTheme, 22.0f);
        morphBox.addView(morphGlass, new FrameLayout.LayoutParams(-1, -1));

        final GradientDrawable tintDrawable = new GradientDrawable();
        tintDrawable.setCornerRadius(dp(22.0f));
        tintDrawable.setColor(sIsLightTheme ? -419430401 : -2011291611);
        tintDrawable.setStroke(Math.max(1, dp(0.8f)), sIsLightTheme ? 436207616 : 536870911);
        final View tintLayer = new View(this);
        tintLayer.setBackground(tintDrawable);
        tintLayer.setAlpha(0.0f);
        if (Build.VERSION.SDK_INT >= 21) {
            tintLayer.setElevation(dp(20.0f));
        }
        morphBox.addView(tintLayer, new FrameLayout.LayoutParams(-1, -1));
        morphBox.setVisibility(4);
        overlayRoot.addView(morphBox, new FrameLayout.LayoutParams(dp(128.0f), dp(48.0f)));

        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        final int targetW = Math.min(dp(500.0f), Math.max(dp(240.0f), screenW - dp(32.0f)));
        content.measure(
                View.MeasureSpec.makeMeasureSpec(targetW, 1073741824),
                View.MeasureSpec.makeMeasureSpec(screenH, Integer.MIN_VALUE)
        );
        final int targetH = Math.max(dp(180.0f), content.getMeasuredHeight());
        final int targetL = (screenW - targetW) / 2;
        final int targetT = Math.max(dp(40.0f), (screenH - targetH) / 2);

        FrameLayout.LayoutParams contentLp = new FrameLayout.LayoutParams(targetW, targetH);
        contentLp.leftMargin = targetL;
        contentLp.topMargin = targetT;
        content.setAlpha(0.0f);
        content.setVisibility(4);
        overlayRoot.addView(content, contentLp);

        // Fixed-size ghostLabel moved purely via GPU translationX/Y, matching ColorOsPillButton.mLabel 1-to-1
        final TextView ghostLabel = new TextView(this);
        ghostLabel.setText(AppStrings.t(this, "Update"));
        ghostLabel.setTextSize(2, 15.5f);
        ghostLabel.setTypeface(Typeface.create("sans-serif-medium", 1));
        ghostLabel.setTextColor(COLOR_TEXT_PRIMARY);
        ghostLabel.setGravity(17);
        ghostLabel.setIncludeFontPadding(false);
        ghostLabel.setMaxLines(1);
        ghostLabel.setEllipsize(null);
        if (Build.VERSION.SDK_INT >= 26) {
            ghostLabel.setAutoSizeTextTypeUniformWithConfiguration(11, 15, 1, 2);
        }
        ghostLabel.setPadding(dp(10.0f), dp(13.0f), dp(10.0f), dp(13.0f));
        ghostLabel.setAlpha(0.0f);
        ghostLabel.setVisibility(4);
        if (Build.VERSION.SDK_INT >= 21) {
            ghostLabel.setElevation(dp(30.0f));
        }
        overlayRoot.addView(ghostLabel, new FrameLayout.LayoutParams(dp(128.0f), dp(48.0f)));

        request120Fps(overlayRoot);
        request120Fps(morphBox);
        request120Fps(morphGlass);
        request120Fps(content);
        request120Fps(ghostLabel);

        final View bgTabView = (this.mMainTabViews != null && this.mMainTabIndex >= 0 && this.mMainTabIndex < this.mMainTabViews.length)
                ? this.mMainTabViews[this.mMainTabIndex] : null;
        final View bgDockView = this.mFloatingBottomBar;

        final float[] srcRect = new float[]{
                (screenW - dp(128.0f)) * 0.5f,
                targetT + (targetH * 0.5f) - dp(24.0f),
                dp(128.0f),
                dp(48.0f)
        };
        final boolean[] hasAnchor = {false};
        // Two independent 120Hz springs: [0]=pos, [1]=size
        final float[] spVal = {0.0f, 0.0f};
        final float[] spVel = {0.0f, 0.0f};
        final float[] spTarget = {1.0f, 0.0f};
        final float[] spK = {520.0f, 440.0f};
        final float[] spZ = {0.78f, 0.68f};
        final long[] lastFrameNs = {0L};
        final boolean[] springRunning = {false};
        final boolean[] morphDismissed = {false};
        final int[] lastBoxSize = {-1, -1};
        final float[] lastCenter = {0.0f, 0.0f};
        final float[] lastBgBlur = {-1.0f};

        // Keep morphBox pixel-centered on lastCenter even on the exact frame its layout width/height updates
        morphBox.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int w = right - left;
                int h = bottom - top;
                if (w > 0 && h > 0 && (lastCenter[0] != 0.0f || lastCenter[1] != 0.0f)) {
                    v.setPivotX(w * 0.5f);
                    v.setPivotY(h * 0.5f);
                    v.setTranslationX(lastCenter[0] - (w * 0.5f));
                    v.setTranslationY(lastCenter[1] - (h * 0.5f));
                }
            }
        });

        final Runnable applyMorphFrame = new Runnable() {
            @Override
            public void run() {
                float posRaw = spVal[0];
                float sizeRaw = spVal[1];
                float posClamped = Math.max(0.0f, Math.min(1.0f, posRaw));
                float sizeClamped = Math.max(0.0f, Math.min(1.0f, sizeRaw));

                float srcW = srcRect[2];
                float srcH = srcRect[3];
                float srcCX = srcRect[0] + (srcW * 0.5f);
                float srcCY = srcRect[1] + (srcH * 0.5f);
                float tgtCX = targetL + (targetW * 0.5f);
                float tgtCY = targetT + (targetH * 0.5f);

                // Keep position landing tight (at most tiny ~2% overshoot) so button never jumps above its slot
                float posForPos = posRaw < -0.02f ? -0.02f : posRaw;
                float curCX = srcCX + ((tgtCX - srcCX) * posForPos);
                float curCY = srcCY + ((tgtCY - srcCY) * posForPos);
                lastCenter[0] = curCX;
                lastCenter[1] = curCY;

                // Size spring: expands smoothly from srcW/H to targetW/H (with gentle open overshoot)
                float sizeForDims = sizeRaw < 0.0f ? 0.0f : sizeRaw;
                float curW = Math.max(dp(40.0f), srcW + ((targetW - srcW) * sizeForDims));
                float curH = Math.max(dp(24.0f), srcH + ((targetH - srcH) * sizeForDims));

                // Soft elastic scale bounce on close landing when posRaw overshoots below 0 (GPU scale, zero displacement)
                float landOver = posRaw < 0.0f ? -posRaw : 0.0f;
                float landScale = 1.0f + (landOver * 1.4f);

                float curL = curCX - (curW * 0.5f);
                float curT = curCY - (curH * 0.5f);
                float curRadiusDp = 22.0f + (8.0f * sizeClamped);

                int wInt = Math.max(1, Math.round(curW));
                int hInt = Math.max(1, Math.round(curH));
                if (wInt != lastBoxSize[0] || hInt != lastBoxSize[1]) {
                    lastBoxSize[0] = wInt;
                    lastBoxSize[1] = hInt;
                    FrameLayout.LayoutParams bLp = (FrameLayout.LayoutParams) morphBox.getLayoutParams();
                    bLp.width = wInt;
                    bLp.height = hInt;
                    morphBox.setLayoutParams(bLp);
                }
                float actualW = morphBox.getWidth() > 0 ? morphBox.getWidth() : wInt;
                float actualH = morphBox.getHeight() > 0 ? morphBox.getHeight() : hInt;
                morphBox.setPivotX(actualW * 0.5f);
                morphBox.setPivotY(actualH * 0.5f);
                morphBox.setTranslationX(curCX - (actualW * 0.5f));
                morphBox.setTranslationY(curCY - (actualH * 0.5f));
                morphBox.setScaleX(landScale);
                morphBox.setScaleY(landScale);

                morphGlass.setCornerRadiusDp(curRadiusDp);
                tintDrawable.setCornerRadius(SettingsActivity.this.dp(curRadiusDp));
                tintLayer.setAlpha(sizeClamped);

                // Ghost label stays pixel-locked to pill center via pure GPU transforms
                float ghostAlpha = 1.0f - Math.max(0.0f, Math.min(1.0f, (sizeClamped - 0.04f) / 0.24f));
                float ghW = ghostLabel.getWidth() > 0 ? ghostLabel.getWidth() : srcW;
                float ghH = ghostLabel.getHeight() > 0 ? ghostLabel.getHeight() : srcH;
                ghostLabel.setPivotX(ghW * 0.5f);
                ghostLabel.setPivotY(ghH * 0.5f);
                ghostLabel.setTranslationX(curCX - (ghW * 0.5f));
                ghostLabel.setTranslationY(curCY - (ghH * 0.5f));
                ghostLabel.setScaleX(landScale);
                ghostLabel.setScaleY(landScale);
                if (hasAnchor[0] && ghostAlpha > 0.004f) {
                    if (ghostLabel.getVisibility() != 0) {
                        ghostLabel.setVisibility(0);
                    }
                    ghostLabel.setAlpha(ghostAlpha);
                } else {
                    ghostLabel.setAlpha(0.0f);
                    if (ghostLabel.getVisibility() != 4) {
                        ghostLabel.setVisibility(4);
                    }
                }

                // Content panel expands cleanly from center as the box opens
                float panelAlpha = Math.max(0.0f, Math.min(1.0f, (sizeClamped - 0.30f) / 0.45f));
                if (panelAlpha > 0.004f) {
                    if (content.getVisibility() != 0) {
                        content.setVisibility(0);
                    }
                    float sx = curW / Math.max(1.0f, (float) targetW);
                    float sy = curH / Math.max(1.0f, (float) targetH);
                    content.setPivotX(0.0f);
                    content.setPivotY(0.0f);
                    content.setScaleX(sx);
                    content.setScaleY(sy);
                    content.setTranslationX(curL - targetL);
                    content.setTranslationY(curT - targetT);
                    content.setAlpha(panelAlpha);
                } else {
                    content.setAlpha(0.0f);
                    if (content.getVisibility() != 4) {
                        content.setVisibility(4);
                    }
                }

                float overallP = Math.max(0.0f, Math.min(1.0f, (posClamped * 0.45f) + (sizeClamped * 0.55f)));
                scrim.setAlpha(overallP);

                // Background depth recess & blur (exact DockSearchMorph values)
                float bgScale = 1.0f - (0.04f * overallP);
                float bgBlur = overallP > 0.04f ? overallP * 6.0f : 0.0f;
                boolean updateBgBlur = Math.abs(bgBlur - lastBgBlur[0]) >= 0.5f || (bgBlur == 0.0f && lastBgBlur[0] > 0.0f);
                if (updateBgBlur) {
                    lastBgBlur[0] = bgBlur;
                }
                View[] targets = new View[]{bgTabView, bgDockView};
                for (int idx = 0; idx < targets.length; idx++) {
                    View v = targets[idx];
                    if (v != null) {
                        if (v.getWidth() > 0 && v.getHeight() > 0) {
                            v.setPivotX(v.getWidth() * 0.5f);
                            v.setPivotY(v.getHeight() * 0.5f);
                        }
                        v.setScaleX(bgScale);
                        v.setScaleY(bgScale);
                        if (idx == 1 && (v instanceof ColorOsFloatingBar)) {
                            ((ColorOsFloatingBar) v).setTabsAlpha(1.0f - (0.15f * overallP));
                        }
                        if (updateBgBlur) {
                            if (idx == 0) {
                                SettingsActivity.this.applyOtaViewBlur(v, bgBlur);
                            } else if (v instanceof ColorOsFloatingBar) {
                                ((ColorOsFloatingBar) v).applyTabsBlur(bgBlur > 0.5f ? bgBlur * 1.6f : 0.0f);
                                ((ColorOsFloatingBar) v).setGlassRecess(overallP);
                            }
                        }
                    }
                }
            }
        };

        final Runnable finishClose = new Runnable() {
            @Override
            public void run() {
                spVal[0] = 0.0f;
                spVal[1] = 0.0f;
                applyMorphFrame.run();
                if (SettingsActivity.this.mActiveOtaReopen != null) {
                    SettingsActivity.this.mActiveOtaReopen = null;
                }
                boolean available = SettingsActivity.this.getSharedPreferences(OtaUpdateReceiver.PREFS_NAME, 0).getBoolean(OtaUpdateReceiver.KEY_OTA_AVAILABLE, false);
                if (anchorView != null) {
                    if (anchorView instanceof ColorOsPillButton) {
                        ((ColorOsPillButton) anchorView).resetSpringTransforms();
                    } else {
                        anchorView.setTranslationX(0.0f);
                        anchorView.setTranslationY(0.0f);
                        anchorView.setScaleX(1.0f);
                        anchorView.setScaleY(1.0f);
                    }
                    anchorView.setAlpha(1.0f);
                    anchorView.setVisibility(available ? 0 : 8);
                    if (available && (anchorView instanceof ColorOsPillButton)) {
                        ((ColorOsPillButton) anchorView).refreshGlassBlur();
                    }
                }
                if (overlayRoot.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlayRoot.getParent()).removeView(overlayRoot);
                }
                if (SettingsActivity.this.mRefreshAboutOtaBtn != null) {
                    SettingsActivity.this.mRefreshAboutOtaBtn.run();
                }
            }
        };

        final android.view.Choreographer.FrameCallback[] springCb = new android.view.Choreographer.FrameCallback[1];
        springCb[0] = new android.view.Choreographer.FrameCallback() {
            @Override
            public void doFrame(long frameTimeNanos) {
                if (!springRunning[0]) {
                    return;
                }
                float dt = lastFrameNs[0] == 0L ? 0.008f : (frameTimeNanos - lastFrameNs[0]) * 1.0E-9f;
                lastFrameNs[0] = frameTimeNanos;
                if (dt > 0.04f) {
                    dt = 0.04f;
                }
                if (dt <= 0.0f) {
                    dt = 0.008f;
                }

                // Two-phase choreography:
                // Open: move pill to center first, then expand into card once pos >= 0.16
                if (!morphDismissed[0] && spTarget[1] < 0.5f && spVal[0] >= 0.16f) {
                    spTarget[1] = 1.0f;
                }
                // Close: shrink card toward pill first, then glide back to button & bounce out once size <= 0.78
                if (morphDismissed[0] && spTarget[0] > 0.5f && spVal[1] <= 0.78f) {
                    spTarget[0] = 0.0f;
                }
                if (morphDismissed[0] && hasAnchor[0] && anchorView != null && anchorView.isShown() && SettingsActivity.this.mRootContainer != null) {
                    int[] rLoc = new int[2];
                    int[] aLoc = new int[2];
                    SettingsActivity.this.mRootContainer.getLocationInWindow(rLoc);
                    anchorView.getLocationInWindow(aLoc);
                    srcRect[0] = aLoc[0] - rLoc[0];
                    srcRect[1] = aLoc[1] - rLoc[1];
                }

                float subDt = dt * 0.5f;
                for (int step = 0; step < 2; step++) {
                    for (int i = 0; i < 2; i++) {
                        float k = spK[i];
                        float c = 2.0f * spZ[i] * ((float) Math.sqrt(k));
                        float force = (-k * (spVal[i] - spTarget[i])) - (c * spVel[i]);
                        spVel[i] += force * subDt;
                        spVal[i] += spVel[i] * subDt;
                    }
                }
                applyMorphFrame.run();

                boolean posDone = Math.abs(spVal[0] - spTarget[0]) < 0.0015f && Math.abs(spVel[0]) < 0.015f;
                boolean sizeDone = Math.abs(spVal[1] - spTarget[1]) < 0.0015f && Math.abs(spVel[1]) < 0.015f;
                boolean targetsReady = morphDismissed[0]
                        ? (spTarget[0] < 0.5f && spTarget[1] < 0.5f)
                        : (spTarget[0] > 0.5f && spTarget[1] > 0.5f);

                if (targetsReady && posDone && sizeDone) {
                    spVal[0] = spTarget[0];
                    spVal[1] = spTarget[1];
                    spVel[0] = 0.0f;
                    spVel[1] = 0.0f;
                    springRunning[0] = false;
                    applyMorphFrame.run();
                    if (morphDismissed[0]) {
                        finishClose.run();
                    }
                    return;
                }
                android.view.Choreographer.getInstance().postFrameCallback(this);
            }
        };

        final Runnable startSpring = new Runnable() {
            @Override
            public void run() {
                if (!springRunning[0]) {
                    springRunning[0] = true;
                    lastFrameNs[0] = 0L;
                    android.view.Choreographer.getInstance().postFrameCallback(springCb[0]);
                }
            }
        };

        final Runnable fullDismiss = new Runnable() {
            @Override
            public void run() {
                if (morphDismissed[0]) {
                    return;
                }
                morphDismissed[0] = true;
                if (SettingsActivity.this.mActivePopupDismiss == this) {
                    SettingsActivity.this.mActivePopupDismiss = null;
                }
                if (activeAnim[0] != null) {
                    activeAnim[0].cancel();
                    activeAnim[0] = null;
                }
                overlayRoot.setClickable(false);
                overlayRoot.setFocusable(false);
                scrim.setClickable(false);

                // Phase 1 of close: shrink card crisply toward pill
                spTarget[1] = 0.0f;
                spK[1] = 540.0f;
                spZ[1] = 0.80f;
                // Phase 2 of close (triggered at size <= 0.78): glide back & gentle scale bounce-out
                spK[0] = 480.0f;
                spZ[0] = 0.74f;
                if (spVal[1] <= 0.78f) {
                    spTarget[0] = 0.0f;
                }
                startSpring.run();
            }
        };

        final Runnable reopenFromClose = new Runnable() {
            @Override
            public void run() {
                if (!morphDismissed[0]) {
                    return;
                }
                morphDismissed[0] = false;
                SettingsActivity.this.mActivePopupDismiss = fullDismiss;
                overlayRoot.setClickable(true);
                overlayRoot.setFocusable(true);
                scrim.setClickable(true);
                if (anchorView instanceof ColorOsPillButton) {
                    ((ColorOsPillButton) anchorView).resetSpringTransforms();
                }
                spTarget[0] = 1.0f;
                spTarget[1] = spVal[0] >= 0.16f ? 1.0f : 0.0f;
                spK[0] = 680.0f;
                spZ[0] = 0.78f;
                spK[1] = 580.0f;
                spZ[1] = 0.70f;
                startSpring.run();
            }
        };

        this.mActivePopupDismiss = fullDismiss;
        this.mActiveOtaReopen = reopenFromClose;
        morphBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (morphDismissed[0]) {
                    reopenFromClose.run();
                }
            }
        });
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fullDismiss.run();
            }
        });
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fullDismiss.run();
            }
        });

        this.mRootContainer.addView(overlayRoot, new FrameLayout.LayoutParams(-1, -1));

        overlayRoot.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                overlayRoot.getViewTreeObserver().removeOnPreDrawListener(this);
                if (anchorView != null && anchorView.isShown() && anchorView.getWidth() > 0 && anchorView.getHeight() > 0) {
                    if (anchorView instanceof ColorOsPillButton) {
                        ((ColorOsPillButton) anchorView).resetSpringTransforms();
                    }
                    float restX = 0.0f;
                    float restY = 0.0f;
                    View cur = anchorView;
                    boolean reachedRoot = false;
                    while (cur != null) {
                        if (cur == SettingsActivity.this.mRootContainer) {
                            reachedRoot = true;
                            break;
                        }
                        restX += cur.getLeft() - cur.getScrollX();
                        restY += cur.getTop() - cur.getScrollY();
                        ViewParent vp = cur.getParent();
                        cur = (vp instanceof View) ? (View) vp : null;
                    }
                    if (reachedRoot) {
                        srcRect[0] = restX - overlayRoot.getLeft();
                        srcRect[1] = restY - overlayRoot.getTop();
                    } else {
                        int[] rootLoc = new int[2];
                        int[] anchorLoc = new int[2];
                        overlayRoot.getLocationInWindow(rootLoc);
                        anchorView.getLocationInWindow(anchorLoc);
                        srcRect[0] = (anchorLoc[0] - rootLoc[0]) - anchorView.getTranslationX();
                        srcRect[1] = (anchorLoc[1] - rootLoc[1]) - anchorView.getTranslationY();
                    }
                    srcRect[2] = anchorView.getWidth();
                    srcRect[3] = anchorView.getHeight();
                    FrameLayout.LayoutParams ghLp = (FrameLayout.LayoutParams) ghostLabel.getLayoutParams();
                    ghLp.width = Math.round(srcRect[2]);
                    ghLp.height = Math.round(srcRect[3]);
                    ghostLabel.setLayoutParams(ghLp);
                    hasAnchor[0] = true;
                    anchorView.setAlpha(0.0f);
                }
                spVal[0] = 0.0f;
                spVal[1] = 0.0f;
                spVel[0] = 0.0f;
                spVel[1] = 0.0f;
                spTarget[0] = 1.0f;
                spTarget[1] = 0.0f;
                spK[0] = 680.0f;
                spZ[0] = 0.78f;
                spK[1] = 580.0f;
                spZ[1] = 0.70f;
                morphBox.setVisibility(0);
                applyMorphFrame.run();
                startSpring.run();
                return false;
            }
        });
    }

    private void applyOtaViewBlur(View view, float f) {
        if (view == null || Build.VERSION.SDK_INT < 31) {
            return;
        }
        try {
            if (f <= 0.5f) {
                View.class.getMethod("setRenderEffect", Class.forName("android.graphics.RenderEffect")).invoke(view, new Object[]{null});
            } else {
                Class<?> cls = Class.forName("android.graphics.RenderEffect");
                View.class.getMethod("setRenderEffect", cls).invoke(view, cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class).invoke(null, Float.valueOf(f), Float.valueOf(f), Shader.TileMode.CLAMP));
            }
        } catch (Throwable th) {
        }
    }

    private void playPulseShockwave(final float originX, final float originY) {
        if (this.mRootContainer == null) {
            return;
        }
        final View pulseView = new View(this) {
            private Object distortShader;
            private Method mCreateRuntimeEff;
            private Method mSetFloat1;
            private Method mSetFloat2;
            private Method mSetRenderEff;
            private final View selfView = this;
            private float wipeT = 0.0f;
            private final Paint haloPaint = new Paint(1);

            {
                setClickable(false);
                setFocusable(false);
                if (Build.VERSION.SDK_INT >= 33) {
                    try {
                        Class<?> cls = Class.forName("android.graphics.RuntimeShader");
                        Class<?> cls2 = Class.forName("android.graphics.RenderEffect");
                        this.distortShader = cls.getConstructor(String.class).newInstance("uniform shader content;\nuniform float2 uCenter;\nuniform float uRadius;\nuniform float uBandWidth;\nuniform float uStrength;\nhalf4 main(float2 coord) {\n    float2 delta = coord - uCenter;\n    float dist = length(delta);\n    float diff = dist - uRadius;\n    float t = clamp(abs(diff) / max(uBandWidth, 1.0), 0.0, 1.0);\n    float bell = (1.0 - t * t);\n    bell = bell * bell;\n    float2 dir = dist > 1.0 ? (delta / dist) : float2(0.0, 0.0);\n    float shift = sin((diff / max(uBandWidth, 1.0)) * 3.1415926) * bell * uStrength;\n    return content.eval(coord - dir * shift);\n}\n");
                        this.mSetFloat2 = cls.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE);
                        this.mSetFloat1 = cls.getMethod("setFloatUniform", String.class, Float.TYPE);
                        this.mCreateRuntimeEff = cls2.getMethod("createRuntimeShaderEffect", cls, String.class);
                        this.mSetRenderEff = View.class.getMethod("setRenderEffect", cls2);
                    } catch (Throwable th) {
                        this.distortShader = null;
                    }
                }
                ValueAnimator va = ValueAnimator.ofFloat(0.0f, 1.0f);
                va.setDuration(1150L);
                if (Build.VERSION.SDK_INT >= 21) {
                    va.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
                } else {
                    va.setInterpolator(new DecelerateInterpolator(1.8f));
                }
                va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animator) {
                        wipeT = ((Float) animator.getAnimatedValue()).floatValue();
                        invalidate();
                    }
                });
                va.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animator) {
                        if (mSetRenderEff != null && SettingsActivity.this.mRootContainer != null) {
                            try {
                                mSetRenderEff.invoke(SettingsActivity.this.mRootContainer, new Object[]{null});
                            } catch (Throwable th2) {
                            }
                        }
                        if (getParent() instanceof ViewGroup) {
                            ((ViewGroup) getParent()).removeView(selfView);
                        }
                    }
                });
                va.start();
            }

            @Override
            protected void onDraw(Canvas canvas) {
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) {
                    return;
                }
                float fDp2 = SettingsActivity.this.dp(110.0f);
                float fMax = Math.max(
                        Math.max((float) Math.hypot(originX, originY), (float) Math.hypot(width - originX, originY)),
                        Math.max((float) Math.hypot(originX, height - originY), (float) Math.hypot(width - originX, height - originY))
                ) + (1.2f * fDp2);
                float f3 = fMax * this.wipeT;
                float fDp3 = SettingsActivity.this.dp(85.0f);
                float fMax4 = Math.max(2.0f, f3 + fDp3);
                float fMax5 = Math.max(0.0f, (f3 - fDp3) / fMax4);
                float fMax6 = Math.max(0.001f + fMax5, Math.min(0.998f, f3 / fMax4));
                float f4 = fMax5 + ((fMax6 - fMax5) * 0.5f);
                float f5 = fMax6 + ((1.0f - fMax6) * 0.5f);
                float fSin = ((float) Math.sin(Math.min(1.0f, this.wipeT * 1.15f) * 3.141592653589793d * 0.5d))
                        * (1.0f - Math.max(0.0f, (this.wipeT - 0.78f) / 0.22f));
                int tintRgb = sIsLightTheme ? 0x4DA3FF : 0xFFFFFF;
                int softRgb = 0x16000000 | tintRgb;
                int coreRgb = 0x3A000000 | tintRgb;
                this.haloPaint.setShader(new RadialGradient(
                        originX, originY, fMax4,
                        new int[]{0, softRgb, coreRgb, softRgb, 0},
                        new float[]{fMax5, f4, fMax6, f5, 1.0f},
                        Shader.TileMode.CLAMP
                ));
                this.haloPaint.setAlpha(Math.round(95.0f * fSin));
                canvas.drawCircle(originX, originY, fMax4, this.haloPaint);
                if (this.distortShader != null && SettingsActivity.this.mRootContainer != null) {
                    try {
                        this.mSetFloat2.invoke(this.distortShader, "uCenter", Float.valueOf(originX), Float.valueOf(originY));
                        this.mSetFloat1.invoke(this.distortShader, "uRadius", Float.valueOf(f3));
                        this.mSetFloat1.invoke(this.distortShader, "uBandWidth", Float.valueOf(SettingsActivity.this.dp(85.0f)));
                        this.mSetFloat1.invoke(this.distortShader, "uStrength", Float.valueOf(SettingsActivity.this.dp(11.0f) * fSin));
                        this.mSetRenderEff.invoke(SettingsActivity.this.mRootContainer, this.mCreateRuntimeEff.invoke(null, this.distortShader, "content"));
                    } catch (Throwable th) {
                    }
                }
            }
        };
        if (Build.VERSION.SDK_INT >= 21) {
            pulseView.setElevation(dp(120.0f));
            pulseView.setZ(400.0f);
        }
        this.mRootContainer.addView(pulseView, new FrameLayout.LayoutParams(-1, -1));
    }

    private void playCsMatchmakingStartSfx() {
        android.content.res.AssetFileDescriptor afd = null;
        android.media.MediaPlayer mp = null;
        try {
            afd = getAssets().openFd("csgo_matchmaking_start.wav");
            mp = new android.media.MediaPlayer();
            if (Build.VERSION.SDK_INT >= 21) {
                mp.setAudioAttributes(new android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
            }
            mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            afd = null;
            final android.media.MediaPlayer player = mp;
            mp.setOnCompletionListener(new android.media.MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(android.media.MediaPlayer p) {
                    try {
                        p.release();
                    } catch (Throwable th) {
                    }
                }
            });
            mp.setOnErrorListener(new android.media.MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(android.media.MediaPlayer p, int what, int extra) {
                    try {
                        p.release();
                    } catch (Throwable th) {
                    }
                    return true;
                }
            });
            mp.setOnPreparedListener(new android.media.MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(android.media.MediaPlayer p) {
                    try {
                        p.setVolume(0.22f, 0.22f);
                        p.start();
                    } catch (Throwable th) {
                        try {
                            player.release();
                        } catch (Throwable th2) {
                        }
                    }
                }
            });
            mp.prepareAsync();
        } catch (Throwable th) {
            if (afd != null) {
                try {
                    afd.close();
                } catch (Throwable th2) {
                }
            }
            if (mp != null) {
                try {
                    mp.release();
                } catch (Throwable th3) {
                }
            }
        }
    }

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9001);
                }
            } catch (Throwable th) {
            }
        }
    }

    private void setupSubpageWithBlur(final PredictiveBackLayout predictiveBackLayout, final SpringScrollView springScrollView, final LinearLayout linearLayout, String str) {
        int subPadH = getTabletHorizontalPaddingPx(18);
        linearLayout.setPadding(subPadH, dp(96.0f), subPadH, dp(36.0f));
        springScrollView.addView(linearLayout);
        predictiveBackLayout.addView(springScrollView, new FrameLayout.LayoutParams(-1, -1));
        final ColorOsAppBarBlurView colorOsAppBarBlurView = new ColorOsAppBarBlurView(this, COLOR_BG, !sIsLightTheme, 0.0f);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, dp(96.0f));
        layoutParams.gravity = 48;
        predictiveBackLayout.addView(colorOsAppBarBlurView, layoutParams);
        if (Build.VERSION.SDK_INT >= 23) {
            final float fDp = dp(36.0f);
            springScrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: dev.openklimt.SettingsActivity.111
                @Override // android.view.View.OnScrollChangeListener
                public void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    colorOsAppBarBlurView.setBlurFraction(Math.min(1.0f, Math.max(0.0f, i2 / fDp)));
                }
            });
        }
        View viewCreateTopBar = createTopBar(str, new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.112
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                predictiveBackLayout.closeWithAnimation();
            }
        });
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -2);
        layoutParams2.gravity = 48;
        layoutParams2.leftMargin = dp(18.0f);
        layoutParams2.rightMargin = dp(18.0f);
        layoutParams2.topMargin = dp(36.0f);
        predictiveBackLayout.addView(viewCreateTopBar, layoutParams2);
        if (this.mPendingSearchHighlightTitle != null) {
            final String str2 = this.mPendingSearchHighlightTitle;
            this.mPendingSearchHighlightTitle = null;
            springScrollView.postDelayed(new Runnable() { // from class: dev.openklimt.SettingsActivity.113
                @Override // java.lang.Runnable
                public void run() {
                    View viewFindRowByTitle = SettingsActivity.this.findRowByTitle(linearLayout, str2);
                    if (viewFindRowByTitle != null) {
                        int[] iArr = new int[2];
                        int[] iArr2 = new int[2];
                        springScrollView.getLocationInWindow(iArr);
                        viewFindRowByTitle.getLocationInWindow(iArr2);
                        springScrollView.smoothScrollTo(0, Math.max(0, ((iArr2[1] - iArr[1]) + springScrollView.getScrollY()) - (springScrollView.getHeight() / 3)));
                        SettingsActivity.this.flashSearchTargetRow(viewFindRowByTitle);
                    }
                }
            }, 340L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View findRowByTitle(View view, String str) {
        CharSequence text;
        if (view == null || str == null) {
            return null;
        }
        if ((view instanceof TextView) && (text = ((TextView) view).getText()) != null && text.toString().trim().equalsIgnoreCase(str.trim())) {
            View view2 = view;
            while (view2 != null && (view2.getParent() instanceof View)) {
                View view3 = (View) view2.getParent();
                if ((view3 instanceof LinearLayout) && view2.getHeight() > 0 && view2.getHeight() <= dp(140.0f) && view3.getHeight() > view2.getHeight() + dp(12.0f)) {
                    return view2;
                }
                view2 = view3;
            }
            return view.getParent() instanceof View ? (View) view.getParent() : view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View viewFindRowByTitle = findRowByTitle(viewGroup.getChildAt(i), str);
                if (viewFindRowByTitle != null) {
                    return viewFindRowByTitle;
                }
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void flashSearchTargetRow(final View view) {
        if (view != null && Build.VERSION.SDK_INT >= 23) {
            final GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(dp(12.0f));
            gradientDrawable.setColor(sIsLightTheme ? 771783423 : 922746879);
            gradientDrawable.setAlpha(0);
            view.setForeground(gradientDrawable);
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.setDuration(780L);
            valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.SettingsActivity.114
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float fSin = (float) Math.sin(((double) ((Float) valueAnimator.getAnimatedValue()).floatValue()) * 3.141592653589793d * 2.0d);
                    gradientDrawable.setAlpha(Math.round(fSin * 255.0f * fSin));
                    view.invalidate();
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.SettingsActivity.115
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    view.setForeground(null);
                }
            });
            valueAnimatorOfFloat.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCameraPage() {
        if (this.mIsKlimtDevice && this.mIsCameraVersionValid) {
            this.mCurrentView = 1;
            PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.116
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                    SettingsActivity.this.mCurrentSubpageLayout = null;
                    SettingsActivity.this.mCurrentView = 0;
                }
            });
            this.mCurrentSubpageLayout = predictiveBackLayout;
            SpringScrollView springScrollView = new SpringScrollView(this);
            springScrollView.setFillViewport(true);
            springScrollView.setBackgroundColor(COLOR_BG);
            springScrollView.setOverScrollMode(0);
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            buildCameraSettingsSection(linearLayout, getModulePrefs());
            setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Camera"));
            this.mRootContainer.addView(predictiveBackLayout);
            predictiveBackLayout.playOpenAnimation();
            playCascadedEntrance(linearLayout, 45L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBrightnessPage() {
        if (this.mIsKlimtDevice) {
            this.mCurrentView = 2;
            PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.117
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                    SettingsActivity.this.mCurrentSubpageLayout = null;
                    SettingsActivity.this.mCurrentView = 0;
                }
            });
            this.mCurrentSubpageLayout = predictiveBackLayout;
            SpringScrollView springScrollView = new SpringScrollView(this);
            springScrollView.setFillViewport(true);
            springScrollView.setBackgroundColor(COLOR_BG);
            springScrollView.setOverScrollMode(0);
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            buildBrightnessSection(linearLayout, getModulePrefs());
            setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Brightness (Sensor Adapter)"));
            this.mRootContainer.addView(predictiveBackLayout);
            predictiveBackLayout.playOpenAnimation();
            playCascadedEntrance(linearLayout, 45L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showActionButtonPage() {
        this.mCurrentView = 3;
        PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.118
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                SettingsActivity.this.mCurrentSubpageLayout = null;
                SettingsActivity.this.mCurrentView = 0;
            }
        });
        this.mCurrentSubpageLayout = predictiveBackLayout;
        SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setBackgroundColor(COLOR_BG);
        springScrollView.setOverScrollMode(0);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        buildActionButtonSection(linearLayout, getModulePrefs());
        setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Action button"));
        this.mRootContainer.addView(predictiveBackLayout);
        predictiveBackLayout.playOpenAnimation();
        playCascadedEntrance(linearLayout, 45L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAudioPage() {
        if (this.mIsKlimtDevice) {
            this.mCurrentView = VIEW_AUDIO;
            PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.119
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                    SettingsActivity.this.mCurrentSubpageLayout = null;
                    SettingsActivity.this.mCurrentView = 0;
                }
            });
            this.mCurrentSubpageLayout = predictiveBackLayout;
            SpringScrollView springScrollView = new SpringScrollView(this);
            springScrollView.setFillViewport(true);
            springScrollView.setBackgroundColor(COLOR_BG);
            springScrollView.setOverScrollMode(0);
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            buildAudioSection(linearLayout, getModulePrefs());
            setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Audio"));
            this.mRootContainer.addView(predictiveBackLayout);
            predictiveBackLayout.playOpenAnimation();
            playCascadedEntrance(linearLayout, 45L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSearchBarPage() {
        this.mCurrentView = VIEW_SEARCH_BAR;
        PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.120
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                SettingsActivity.this.mCurrentSubpageLayout = null;
                SettingsActivity.this.mCurrentView = 0;
            }
        });
        this.mCurrentSubpageLayout = predictiveBackLayout;
        SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setBackgroundColor(COLOR_BG);
        springScrollView.setOverScrollMode(0);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        buildSearchBarSection(linearLayout, getModulePrefs());
        setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Google Search Bar"));
        this.mRootContainer.addView(predictiveBackLayout);
        predictiveBackLayout.playOpenAnimation();
        playCascadedEntrance(linearLayout, 45L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showVibrationPage() {
        this.mCurrentView = VIEW_AUDIO;
        PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.121
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mRootContainer.removeView(SettingsActivity.this.mCurrentSubpageLayout);
                SettingsActivity.this.mCurrentSubpageLayout = null;
                SettingsActivity.this.mCurrentView = 0;
            }
        });
        this.mCurrentSubpageLayout = predictiveBackLayout;
        SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setBackgroundColor(COLOR_BG);
        springScrollView.setOverScrollMode(0);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        buildVibrationSection(linearLayout, getModulePrefs());
        setupSubpageWithBlur(predictiveBackLayout, springScrollView, linearLayout, AppStrings.t(this, "Other vibration stuff"));
        this.mRootContainer.addView(predictiveBackLayout);
        predictiveBackLayout.playOpenAnimation();
        playCascadedEntrance(linearLayout, 45L);
    }

    private void showFlashlightPage() {
        showMainView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean installBundledTorchFixModule() {
        return installBundledModule(ASSET_FLASHLIGHT_ZIP, MODULE_ID_FLASHLIGHT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean uninstallBundledTorchFixModule() {
        return uninstallBundledModule(MODULE_ID_FLASHLIGHT);
    }

    public boolean installBundledVibroPatchModule() {
        return installBundledModule(ASSET_VIBRO_PATCH_ZIP, MODULE_ID_VIBRO_PATCH);
    }

    public boolean uninstallBundledVibroPatchModule() {
        return uninstallBundledModule(MODULE_ID_VIBRO_PATCH);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean installBundledVolumeFixModule() {
        return installBundledModule(ASSET_VOLUME_FIX_ZIP, MODULE_ID_VOLUME_FIX);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean uninstallBundledVolumeFixModule() {
        return uninstallBundledModule(MODULE_ID_VOLUME_FIX);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean installBundledRingModeModule() {
        return installBundledModule(ASSET_RING_MODE_ZIP, MODULE_ID_RING_MODE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean uninstallBundledRingModeModule() {
        return uninstallBundledModule(MODULE_ID_RING_MODE);
    }

    private int getCurrentBootCount() {
        if (Build.VERSION.SDK_INT < 24) {
            return -1;
        }
        try {
            return Settings.Global.getInt(getContentResolver(), "boot_count", -1);
        } catch (Throwable th) {
            return -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isRebootFabPending() {
        if (this.mHasFlashedAnyModule) {
            return true;
        }
        int i = getModulePrefs().getInt("reboot_fab_boot_count", -1);
        int currentBootCount = getCurrentBootCount();
        if (i >= 0 && currentBootCount >= 0 && i == currentBootCount) {
            return true;
        }
        if (i >= 0 || getModulePrefs().contains("reboot_fab_pending")) {
            getModulePrefs().edit().remove("reboot_fab_boot_count").remove("reboot_fab_pending").apply();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTweaksRebootPending() {
        if (this.mTweaksFlashedThisBoot) {
            return true;
        }
        int i = getModulePrefs().getInt("tweaks_reboot_pending_boot_count", -1);
        int currentBootCount = getCurrentBootCount();
        if (i >= 0 && currentBootCount >= 0 && i == currentBootCount) {
            return true;
        }
        if (i >= 0) {
            getModulePrefs().edit().remove("tweaks_reboot_pending_boot_count").apply();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void markTweaksRebootPending() {
        this.mTweaksFlashedThisBoot = true;
        int currentBootCount = getCurrentBootCount();
        if (currentBootCount >= 0) {
            getModulePrefs().edit().putInt("tweaks_reboot_pending_boot_count", currentBootCount).apply();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearTweaksRebootPending() {
        this.mTweaksFlashedThisBoot = false;
        getModulePrefs().edit().remove("tweaks_reboot_pending_boot_count").apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRebootFab() {
        this.mHasFlashedAnyModule = true;
        int currentBootCount = getCurrentBootCount();
        SharedPreferences.Editor editorRemove = getModulePrefs().edit().remove("reboot_fab_pending");
        if (currentBootCount >= 0) {
            editorRemove.putInt("reboot_fab_boot_count", currentBootCount);
        }
        editorRemove.apply();
        runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.122
            @Override // java.lang.Runnable
            public void run() {
                if (SettingsActivity.this.mRebootFab != null && SettingsActivity.this.mRebootFab.getVisibility() != 0) {
                    SettingsActivity.this.mRebootFab.setVisibility(0);
                    SettingsActivity.this.mRebootFab.setScaleX(0.0f);
                    SettingsActivity.this.mRebootFab.setScaleY(0.0f);
                    SettingsActivity.this.mRebootFab.setAlpha(0.0f);
                    SettingsActivity.this.mRebootFab.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(320L).setInterpolator(SettingsActivity.this.getSpringInterpolator()).start();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean installBundledModule(String str, String str2) {
        try {
            File file = new File(getCacheDir(), str);
            InputStream inputStreamOpen = getAssets().open(str);
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] bArr = new byte[8192];
            while (true) {
                int i = inputStreamOpen.read(bArr);
                if (i <= 0) {
                    break;
                }
                fileOutputStream.write(bArr, 0, i);
            }
            fileOutputStream.flush();
            fileOutputStream.close();
            inputStreamOpen.close();
            file.setReadable(true, false);
            String str3 = "/data/local/tmp/" + str;
            String str4 = "/data/adb/modules/" + str2;
            return Runtime.getRuntime().exec(new String[]{"su", "-c", new StringBuilder().append("cp -f \"").append(file.getAbsolutePath()).append("\" \"").append(str3).append("\" && chmod 644 \"").append(str3).append("\" && (/data/adb/ksud module install \"").append(str3).append("\" || /data/adb/ksu/bin/ksud module install \"").append(str3).append("\" || ksud module install \"").append(str3).append("\" || magisk --install-module \"").append(str3).append("\" || /data/adb/ap/bin/apd module install \"").append(str3).append("\" || (mkdir -p \"").append(str4).append("\" && unzip -o \"").append(str3).append("\" -d \"").append(str4).append("\" && chmod -R 755 \"").append(str4).append("\"/*.sh 2>/dev/null; chmod -R 755 \"").append(str4).append("/tools/bin\" 2>/dev/null; [ -f \"").append(str4).append("/post-fs-data.sh\" ] && MODPATH=\"").append(str4).append("\" /system/bin/sh \"").append(str4).append("/post-fs-data.sh\" || true)); rm -f \"").append(str3).append("\"").toString()}).waitFor() == 0;
        } catch (Throwable th) {
            Log.e("OpenKlimt", "installBundledModule failed for " + str2, th);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean uninstallBundledModule(String str) {
        try {
            StringBuilder sb = new StringBuilder();
            if (MODULE_ID_TWEAKS.equals(str) || "klimt-aio-fixes".equals(str)) {
                sb.append("for mod in klimt-port-tweaks; do ");
                sb.append("  [ -f \"/data/adb/modules/$mod/uninstall.sh\" ] && /system/bin/sh \"/data/adb/modules/$mod/uninstall.sh\" 2>/dev/null; ");
                sb.append("  (/data/adb/ksud module uninstall \"$mod\" 2>/dev/null || /data/adb/ksu/bin/ksud module uninstall \"$mod\" 2>/dev/null || ksud module uninstall \"$mod\" 2>/dev/null || true); ");
                sb.append("done; ");
                sb.append("for prev in /data/adb/klimt-port-tweaks/state/scanning.prev; do ");
                sb.append("  if [ -f \"$prev\" ]; then ");
                sb.append("    BLE=$(sed -n \"s/^ble=//p\" \"$prev\" 2>/dev/null | head -1); ");
                sb.append("    WIFI=$(sed -n \"s/^wifi=//p\" \"$prev\" 2>/dev/null | head -1); ");
                sb.append("    if [ \"$BLE\" = \"null\" ] || [ -z \"$BLE\" ]; then settings delete global ble_scan_always_enabled >/dev/null 2>&1; else settings put global ble_scan_always_enabled \"$BLE\" >/dev/null 2>&1; fi; ");
                sb.append("    if [ \"$WIFI\" = \"null\" ] || [ -z \"$WIFI\" ]; then settings delete global wifi_scan_always_enabled >/dev/null 2>&1; else settings put global wifi_scan_always_enabled \"$WIFI\" >/dev/null 2>&1; fi; ");
                sb.append("  fi; ");
                sb.append("done; ");
                sb.append("nsenter -t 1 -m -- /system/bin/sh -c '");
                sb.append("for m in $(grep -E \"klimt-port-tweaks\" /proc/self/mounts 2>/dev/null | awk \"{print \\$2}\" | sort -r); do umount -l \"$m\" 2>/dev/null; done; ");
                sb.append("rm -rf /data/adb/modules/klimt-port-tweaks /data/adb/modules_update/klimt-port-tweaks ");
                sb.append("/data/adb/klimt-port-tweaks /data/local/tmp/klimt-port-tweaks.log ");
                sb.append("/data/adb/post-fs-data.d/klimt-port-tweaks-revert.sh /data/user/0/dev.openklimt/cache/tweaks_webui");
                sb.append("' 2>/dev/null; ");
                sb.append("for m in $(grep -E \"klimt-port-tweaks\" /proc/mounts 2>/dev/null | awk \"{print \\$2}\" | sort -r); do umount -l \"$m\" 2>/dev/null; done; ");
                sb.append("rm -rf /data/adb/modules/klimt-port-tweaks /data/adb/modules_update/klimt-port-tweaks ");
                sb.append("/data/adb/klimt-port-tweaks /data/local/tmp/klimt-port-tweaks.log ");
                sb.append("/data/adb/post-fs-data.d/klimt-port-tweaks-revert.sh /data/user/0/dev.openklimt/cache/tweaks_webui 2>/dev/null; ");
                sb.append("[ ! -d \"/data/adb/modules/klimt-port-tweaks\" ] && exit 0 || exit 1");
            } else {
                String str2 = "/data/adb/modules/" + str;
                String str3 = "/data/adb/modules_update/" + str;
                sb.append("([ -f \"" + str2 + "/uninstall.sh\" ] && /system/bin/sh \"" + str2 + "/uninstall.sh\" 2>/dev/null || true); ");
                sb.append("nsenter -t 1 -m -- /system/bin/sh -c '");
                sb.append("for m in $(grep \"" + str + "\" /proc/self/mounts 2>/dev/null | awk \"{print \\$2}\" | sort -r); do umount -l \"$m\" 2>/dev/null; done; ");
                sb.append("rm -rf \"" + str2 + "\" \"" + str3 + "\"");
                sb.append("' 2>/dev/null; ");
                sb.append("for m in $(grep \"" + str + "\" /proc/mounts 2>/dev/null | awk '{print $2}' | sort -r); do umount -l \"$m\" 2>/dev/null; done; ");
                sb.append("(/data/adb/ksud module uninstall \"" + str + "\" 2>/dev/null || /data/adb/ksu/bin/ksud module uninstall \"" + str + "\" 2>/dev/null || ksud module uninstall \"" + str + "\" 2>/dev/null || true); ");
                sb.append("rm -rf \"" + str2 + "\" \"" + str3 + "\" 2>/dev/null; ");
                sb.append("[ ! -d \"" + str2 + "\" ] && [ ! -d \"" + str3 + "\" ] && exit 0 || exit 1");
            }
            return Runtime.getRuntime().exec(new String[]{"su", "-c", sb.toString()}).waitFor() == 0;
        } catch (Throwable th) {
            Log.e("OpenKlimt", "uninstallBundledModule failed for " + str, th);
            return false;
        }
    }

    private WebView createConfiguredTweaksWebView() {
        WebView webView = new WebView(this);
        webView.setBackgroundColor(COLOR_BG);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setVerticalScrollBarEnabled(false);
        webView.setOverScrollMode(2);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        if (Build.VERSION.SDK_INT >= 16) {
            settings.setAllowFileAccessFromFileURLs(true);
            settings.setAllowUniversalAccessFromFileURLs(true);
        }
        webView.setWebViewClient(new WebViewClient() { // from class: dev.openklimt.SettingsActivity.123
            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView webView2, String str) {
                super.onPageFinished(webView2, str);
                if (webView2 == SettingsActivity.this.mPreloadedTweaksWebView || webView2 == SettingsActivity.this.mTweaksWebView) {
                    SettingsActivity.this.mPreloadedTweaksLoaded = true;
                }
                webView2.evaluateJavascript("(function(){var s=document.getElementById('ok-hide-nav');if(!s){s=document.createElement('style');s.id='ok-hide-nav';s.textContent='nav{display:none!important;}#b-reboot{display:none!important;}'+'html{overflow-x:clip!important;overflow-y:auto!important;scroll-behavior:smooth!important;-webkit-overflow-scrolling:touch!important;touch-action:pan-y!important;}'+'body{overflow-x:clip!important;overflow-y:visible!important;max-width:100%!important;touch-action:pan-y!important;overscroll-behavior-y:contain!important;}'+'main,section,.card,.btns,.tm-list,.tm-item,.tm-filters,.tm-metrics{overflow:visible!important;max-width:100%!important;touch-action:pan-y!important;}'+'.btns{position:relative!important;z-index:80!important;}'+'#b-refresh,#b-apply,.btn{position:relative!important;z-index:100!important;touch-action:none!important;}'+'body{padding-bottom:96px!important;}#snack{bottom:92px!important;}'+'pre.log{overflow-x:hidden!important;touch-action:pan-y!important;user-select:none!important;-webkit-user-select:none!important;}'+'.btn{border-radius:999px!important;min-height:44px;padding:11px 18px!important;font-size:14.5px!important;font-weight:600!important;'+'background:rgba(255,255,255,0.14)!important;border:1px solid rgba(255,255,255,0.22)!important;color:#fff!important;'+'backdrop-filter:blur(16px);-webkit-backdrop-filter:blur(16px);'+'box-shadow:0 4px 14px rgba(0,0,0,0.28),inset 0 1px 0 rgba(255,255,255,0.16)!important;'+'transition:transform 720ms cubic-bezier(0.22,1.48,0.36,1),filter 180ms ease,opacity 180ms ease!important;'+'will-change:transform;-webkit-tap-highlight-color:transparent;}'+'.btn.pri{background:rgba(22,119,255,0.92)!important;border:1px solid rgba(140,200,255,0.32)!important;color:#fff!important;}'+'.btn.warn{background:rgba(255,59,48,0.18)!important;border:1px solid rgba(255,94,87,0.28)!important;color:#FF524A!important;}'+'.btn:active{filter:brightness(0.86)!important;}';document.head.appendChild(s);}var verEl=document.getElementById('ver');if(verEl){verEl.textContent='v2.1';if(!verEl.__okObs){verEl.__okObs=new MutationObserver(function(){if(verEl.textContent!=='v2.1')verEl.textContent='v2.1';});verEl.__okObs.observe(verEl,{childList:true,characterData:true,subtree:true});}}window.__okZTop=window.__okZTop||100;document.querySelectorAll('.btn').forEach(function(b){if(b.__okPhysics)return;b.__okPhysics=true;var dx0=0,dy0=0,down=false,tid=null;function sc(d,m,h){if(!d)return 0;var a=Math.abs(d),o=m*(a/(a+h));return d>0?o:-o;}function findTouch(list,id){if(!list)return null;for(var i=0;i<list.length;i++){if(list[i].identifier===id)return list[i];}return null;}b.addEventListener('touchstart',function(e){var t=(e.changedTouches&&e.changedTouches[0])||(e.touches&&e.touches[0]);if(b.disabled||!t||down)return;down=true;tid=t.identifier;dx0=t.clientX;dy0=t.clientY;if(window.ksu&&ksu.setButtonPulling)ksu.setButtonPulling(true);b.style.zIndex=String(++window.__okZTop);b.style.transition='transform 175ms cubic-bezier(0.22,1,0.36,1),filter 130ms ease';b.style.transform='scale(0.95)';b.style.filter='brightness(0.86)';},{passive:true});b.addEventListener('touchmove',function(e){if(!down||tid===null)return;var t=findTouch(e.touches,tid)||findTouch(e.changedTouches,tid);if(!t)return;if(e.cancelable)e.preventDefault();var dx=t.clientX-dx0,dy=t.clientY-dy0;var tx=sc(dx,6.5,96),ty=sc(dy,6.5,96);var sxp=sc(Math.abs(dx),0.098,96),syp=sc(Math.abs(dy),0.098,96);var fsx=(1+sxp)/(1+syp*0.78),fsy=(1+syp)/(1+sxp*0.78);b.style.transition='none';b.style.transform='translate3d('+tx.toFixed(2)+'px,'+ty.toFixed(2)+'px,0) scale('+(0.95*fsx).toFixed(4)+','+(0.95*fsy).toFixed(4)+')';},{passive:false});function up(e){if(!down)return;if(e&&e.changedTouches&&tid!==null&&!findTouch(e.changedTouches,tid))return;down=false;tid=null;if(window.ksu&&ksu.setButtonPulling)ksu.setButtonPulling(false);b.style.zIndex='100';b.style.transition='transform 720ms cubic-bezier(0.22,1.48,0.36,1),filter 220ms ease';b.style.transform='translate3d(0,0,0) scale(1)';b.style.filter='';}b.addEventListener('touchend',up,{passive:true});b.addEventListener('touchcancel',up,{passive:true});});document.querySelectorAll('#p-status .card').forEach(function(c){var h=c.querySelector('h2');if(h&&/tweaks\\s*&\\s*fixes/i.test(h.textContent)){c.style.display='none';}});window.__okCurIdx=0;window.okSwitchPage=function(idx,page){var prev=window.__okCurIdx||0;window.__okCurIdx=idx;var b=document.querySelector('nav button[data-page=\"'+page+'\"]');if(b)b.click();var el=document.getElementById('p-'+page);if(el&&prev!==idx){var dir=(idx>prev)?1:-1;el.style.transition='none';el.style.opacity='0';el.style.transform='translateX('+(dir*42)+'px)';el.offsetWidth;el.style.transition='transform 260ms cubic-bezier(0.22,1,0.36,1),opacity 220ms ease-out';el.style.opacity='1';el.style.transform='translateX(0)';}};})();" + AppStrings.getWebUiI18nJs(SettingsActivity.this), null);
            }
        });
        webView.addJavascriptInterface(new KsuWebUiBridge(webView), "ksu");
        return webView;
    }

    private File prepareTweaksWebUiFilesSync(boolean z) {
        boolean z2 = true;
        File file = new File(getCacheDir(), "tweaks_webui");
        File file2 = new File(file, "index.html");
        try {
            if (!file.exists()) {
                file.mkdirs();
            }
            if (z || !file2.exists() || file2.length() <= 0) {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "SRC=''; if [ -d \"/data/adb/modules/klimt-port-tweaks/openklimt_webroot\" ]; then SRC=\"/data/adb/modules/klimt-port-tweaks/openklimt_webroot\"; elif [ -d \"/data/adb/modules_update/klimt-port-tweaks/openklimt_webroot\" ]; then SRC=\"/data/adb/modules_update/klimt-port-tweaks/openklimt_webroot\"; elif [ -d \"/data/adb/modules/klimt-port-tweaks/webroot\" ]; then SRC=\"/data/adb/modules/klimt-port-tweaks/webroot\"; fi; if [ -n \"$SRC\" ]; then cp -rf \"$SRC\"/* \"" + file.getAbsolutePath() + "/\" && chmod -R 755 \"" + file.getAbsolutePath() + "\"; fi"}).waitFor();
                File file3 = new File(file, "service.sh");
                File file4 = new File(file, "post-fs-data.sh");
                if (file2.exists() && file2.length() != 0) {
                    z2 = false;
                }
                ZipInputStream zipInputStream = new ZipInputStream(getAssets().open(ASSET_TWEAKS_ZIP));
                byte[] bArr = new byte[8192];
                while (true) {
                    ZipEntry nextEntry = zipInputStream.getNextEntry();
                    if (nextEntry == null) {
                        break;
                    }
                    String name = nextEntry.getName();
                    File file5 = null;
                    if (z2 && ("openklimt_webroot/index.html".equals(name) || "webroot/index.html".equals(name))) {
                        file5 = file2;
                    } else if ("service.sh".equals(name)) {
                        file5 = file3;
                    } else if ("post-fs-data.sh".equals(name)) {
                        file5 = file4;
                    }
                    if (file5 != null) {
                        FileOutputStream fileOutputStream = new FileOutputStream(file5);
                        while (true) {
                            int i = zipInputStream.read(bArr);
                            if (i <= 0) {
                                break;
                            }
                            fileOutputStream.write(bArr, 0, i);
                        }
                        fileOutputStream.flush();
                        fileOutputStream.close();
                    }
                }
                zipInputStream.close();
                if (file3.exists() && file4.exists()) {
                    Runtime.getRuntime().exec(new String[]{"su", "-c", "if [ -d \"/data/adb/modules/klimt-port-tweaks\" ]; then cp -f \"" + file3.getAbsolutePath() + "\" \"" + MODULE_DIR_TWEAKS + "/service.sh\" && cp -f \"" + file4.getAbsolutePath() + "\" \"" + MODULE_DIR_TWEAKS + "/post-fs-data.sh\" && chmod 0755 \"" + MODULE_DIR_TWEAKS + "/service.sh\" \"" + MODULE_DIR_TWEAKS + "/post-fs-data.sh\"; fi"}).waitFor();
                }
            }
        } catch (Throwable th) {
            Log.e("OpenKlimt", "Failed to prepare tweaks WebUI", th);
        }
        return file2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preloadTweaksWebUi(boolean z) {
        this.mPreloadingTweaks = false;
        this.mPreloadedTweaksLoaded = false;
        if (this.mPreloadedTweaksWebView != null) {
            destroyWebViewSafely(this.mPreloadedTweaksWebView);
            this.mPreloadedTweaksWebView = null;
        }
        if (this.mPreloadedTweaksPage != null && (this.mPreloadedTweaksPage.getParent() instanceof ViewGroup)) {
            ((ViewGroup) this.mPreloadedTweaksPage.getParent()).removeView(this.mPreloadedTweaksPage);
        }
        this.mPreloadedTweaksPage = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void parkPreloadedTweaksPageOffscreen(PredictiveBackLayout predictiveBackLayout) {
        if (predictiveBackLayout != null) {
            int i = getResources().getDisplayMetrics().widthPixels;
            predictiveBackLayout.animate().cancel();
            predictiveBackLayout.setTranslationX(i * 2.0f);
            predictiveBackLayout.setTranslationY(0.0f);
            predictiveBackLayout.setScaleX(1.0f);
            predictiveBackLayout.setScaleY(1.0f);
            predictiveBackLayout.setAlpha(1.0f);
            predictiveBackLayout.setClickable(false);
            predictiveBackLayout.setFocusable(false);
        }
    }

    private void ensurePreloadedTweaksPage() {
        if (this.mPreloadedTweaksWebView == null) {
            this.mPreloadedTweaksWebView = createConfiguredTweaksWebView();
        }
        if (this.mPreloadedTweaksPage == null) {
            final WebView webView = this.mPreloadedTweaksWebView;
            final PredictiveBackLayout[] predictiveBackLayoutArr = new PredictiveBackLayout[1];
            final PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.124
                @Override // java.lang.Runnable
                public void run() {
                    if (SettingsActivity.this.mPreloadedTweaksRestoreBar != null) {
                        SettingsActivity.this.mPreloadedTweaksRestoreBar.run();
                    }
                    webView.evaluateJavascript("if(window.okSwitchPage)okSwitchPage(0,'status');window.scrollTo(0,0);", null);
                    SettingsActivity.this.parkPreloadedTweaksPageOffscreen(predictiveBackLayoutArr[0]);
                    SettingsActivity.this.mCurrentSubpageLayout = null;
                    SettingsActivity.this.mCurrentView = 0;
                }
            });
            predictiveBackLayoutArr[0] = predictiveBackLayout;
            predictiveBackLayout.setBackgroundColor(COLOR_BG);
            if (Build.VERSION.SDK_INT >= 21) {
                predictiveBackLayout.setElevation(0.0f);
                predictiveBackLayout.setZ(50.0f);
            }
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
            View viewCreateTopBar = createTopBar(AppStrings.t(this, "COS Tweaks"), new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.125
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    predictiveBackLayout.closeWithAnimation();
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.leftMargin = dp(18.0f);
            layoutParams.rightMargin = dp(18.0f);
            layoutParams.topMargin = dp(32.0f);
            linearLayout.addView(viewCreateTopBar, layoutParams);
            linearLayout.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            predictiveBackLayout.addView(linearLayout);
            this.mPreloadedTweaksPage = predictiveBackLayout;
            if (this.mRootContainer != null) {
                int iIndexOfChild = this.mFloatingBottomBar != null ? this.mRootContainer.indexOfChild(this.mFloatingBottomBar) : -1;
                if (iIndexOfChild >= 0) {
                    this.mRootContainer.addView(predictiveBackLayout, iIndexOfChild);
                } else {
                    this.mRootContainer.addView(predictiveBackLayout);
                }
            }
            parkPreloadedTweaksPageOffscreen(predictiveBackLayout);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTweaksWebUiPage() {
        this.mCurrentView = VIEW_TWEAKS_WEBUI;
        this.mTweaksTabIndex = 0;
        final boolean[] zArr = {false};
        final Runnable runnable = new Runnable() { // from class: dev.openklimt.SettingsActivity.126
            @Override // java.lang.Runnable
            public void run() {
                if (!zArr[0]) {
                    zArr[0] = true;
                    SettingsActivity.this.mTweaksTabViews = null;
                    SettingsActivity.this.mTweaksRefreshMain = null;
                    SettingsActivity.this.mTweaksRefreshTasks = null;
                    SettingsActivity.this.mTweaksRefreshLogs = null;
                    if (SettingsActivity.this.mFloatingBottomBar != null) {
                        if (Build.VERSION.SDK_INT >= 21) {
                            SettingsActivity.this.mFloatingBottomBar.setTranslationZ(0.0f);
                        }
                        SettingsActivity.this.mFloatingBottomBar.setPullUpEnabled(true);
                        SettingsActivity.this.mFloatingBottomBar.setOnTabSelectedListener(SettingsActivity.this.mMainTabListener);
                        SettingsActivity.this.mFloatingBottomBar.setTabs(new String[]{AppStrings.t(SettingsActivity.this, "Main"), AppStrings.t(SettingsActivity.this, "Modules"), AppStrings.t(SettingsActivity.this, "About")}, new int[]{0, 2, 1}, SettingsActivity.this.mMainTabIndex, 270, true);
                    }
                }
            }
        };
        final PredictiveBackLayout[] predictiveBackLayoutArr = new PredictiveBackLayout[1];
        final PredictiveBackLayout predictiveBackLayout = new PredictiveBackLayout(this, new Runnable() { // from class: dev.openklimt.SettingsActivity.127
            @Override // java.lang.Runnable
            public void run() {
                runnable.run();
                if (SettingsActivity.this.mRootContainer != null && predictiveBackLayoutArr[0] != null && predictiveBackLayoutArr[0].getParent() == SettingsActivity.this.mRootContainer) {
                    SettingsActivity.this.mRootContainer.removeView(predictiveBackLayoutArr[0]);
                }
                SettingsActivity.this.mCurrentSubpageLayout = null;
                SettingsActivity.this.mCurrentView = 0;
            }
        });
        predictiveBackLayoutArr[0] = predictiveBackLayout;
        predictiveBackLayout.setOnCloseStartAction(runnable);
        predictiveBackLayout.setBackgroundColor(COLOR_BG);
        if (Build.VERSION.SDK_INT >= 21) {
            predictiveBackLayout.setZ(50.0f);
        }
        FrameLayout frameLayout = new FrameLayout(this);
        predictiveBackLayout.addView(frameLayout, new FrameLayout.LayoutParams(-1, -1));
        final ColorOsAppBarBlurView colorOsAppBarBlurView = new ColorOsAppBarBlurView(this, COLOR_BG, !sIsLightTheme, 0.85f);
        if (Build.VERSION.SDK_INT >= 21) {
            colorOsAppBarBlurView.setZ(10.0f);
        }
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, dp(96.0f));
        layoutParams.gravity = 48;
        predictiveBackLayout.addView(colorOsAppBarBlurView, layoutParams);
        View viewCreateTopBar = createTopBar(AppStrings.t(this, "COS Tweaks"), new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.128
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                predictiveBackLayout.closeWithAnimation();
            }
        });
        if (Build.VERSION.SDK_INT >= 21) {
            viewCreateTopBar.setZ(20.0f);
        }
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -2);
        layoutParams2.gravity = 48;
        layoutParams2.leftMargin = dp(18.0f);
        layoutParams2.rightMargin = dp(18.0f);
        layoutParams2.topMargin = dp(36.0f);
        predictiveBackLayout.addView(viewCreateTopBar, layoutParams2);
        SpringScrollView springScrollView = new SpringScrollView(this);
        springScrollView.setFillViewport(true);
        springScrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18.0f), dp(96.0f), dp(18.0f), dp(104.0f));
        springScrollView.addView(linearLayout);
        linearLayout.addView(createTweaksSectionHeader(AppStrings.t(this, "Battery & Load")));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(18.0f), dp(14.0f), dp(18.0f), dp(14.0f));
        ColorOsGlassBackgroundView.attachToPanel(linearLayout2, 24.0f);
        TextView textViewCreateTweaksStatusRow = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "Level"), true);
        TextView textViewCreateTweaksStatusRow2 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "CPU temperature"), true);
        TextView textViewCreateTweaksStatusRow3 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "Battery temperature"), true);
        TextView textViewCreateTweaksStatusRow4 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "CPU usage"), true);
        TextView textViewCreateTweaksStatusRow5 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "RAM usage"), true);
        TextView textViewCreateTweaksStatusRow6 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "Current (kernel)"), true);
        TextView textViewCreateTweaksStatusRow7 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "Load average"), true);
        TextView textViewCreateTweaksStatusRow8 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "Uptime"), true);
        TextView textViewCreateTweaksStatusRow9 = createTweaksStatusRow(linearLayout2, AppStrings.t(this, "Last Applied"), false);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.bottomMargin = dp(18.0f);
        linearLayout.addView(linearLayout2, layoutParams3);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setClipChildren(false);
        linearLayout3.setClipToPadding(false);
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Refresh"), 0, 26.0f);
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Apply Now"), 3, 26.0f);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.rightMargin = dp(6.0f);
        linearLayout3.addView(colorOsPillButton, layoutParams4);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams5.leftMargin = dp(6.0f);
        linearLayout3.addView(colorOsPillButton2, layoutParams5);
        linearLayout.addView(linearLayout3);
        SpringScrollView springScrollView2 = new SpringScrollView(this);
        springScrollView2.setFillViewport(true);
        springScrollView2.setVerticalScrollBarEnabled(false);
        springScrollView2.setVisibility(VIEW_SEARCH_BAR);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(dp(18.0f), dp(96.0f), dp(18.0f), dp(104.0f));
        springScrollView2.addView(linearLayout4);
        final LinkedHashMap linkedHashMap = new LinkedHashMap();
        final String[] strArr = {""};
        final MiuixSwitch[] miuixSwitchArr = new MiuixSwitch[1];
        final MiuixSwitch[] miuixSwitchArr2 = new MiuixSwitch[1];
        final MiuixSwitch[] miuixSwitchArr3 = new MiuixSwitch[1];
        final EditText editText = new EditText(this);
        final Runnable runnable2 = new Runnable() { // from class: dev.openklimt.SettingsActivity.129
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.saveTweaksConfigAsync(strArr, linkedHashMap, editText.getText().toString().trim(), false);
            }
        };
        linearLayout4.addView(createTweaksSectionHeader(AppStrings.t(this, "Battery / Background")));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout5.setPadding(dp(18.0f), dp(8.0f), dp(18.0f), dp(8.0f));
        ColorOsGlassBackgroundView.attachToPanel(linearLayout5, 24.0f);
        miuixSwitchArr[0] = createTweaksToggleRow(linearLayout5, AppStrings.t(this, "Disable BG Scanning"), AppStrings.t(this, "Wi-Fi & Bluetooth always-available scanning"), false, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.130
            @Override // java.lang.Runnable
            public void run() {
                linkedHashMap.put("DISABLE_SCANNING", miuixSwitchArr[0].isChecked() ? "1" : "0");
                runnable2.run();
            }
        });
        miuixSwitchArr2[0] = createTweaksToggleRow(linearLayout5, AppStrings.t(this, "Force Doze"), AppStrings.t(this, "Enforce light and deep doze every boot"), false, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.131
            @Override // java.lang.Runnable
            public void run() {
                linkedHashMap.put("FORCE_DOZE", miuixSwitchArr2[0].isChecked() ? "1" : "0");
                runnable2.run();
            }
        });
        miuixSwitchArr3[0] = createTweaksToggleRow(linearLayout5, AppStrings.t(this, "Trim Doze Whitelist"), AppStrings.t(this, "Removes OPLUS bloat & updaters from power exceptions"), false, true, new Runnable() { // from class: dev.openklimt.SettingsActivity.132
            @Override // java.lang.Runnable
            public void run() {
                linkedHashMap.put("TRIM_WHITELIST", miuixSwitchArr3[0].isChecked() ? "1" : "0");
                runnable2.run();
            }
        });
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.bottomMargin = dp(20.0f);
        linearLayout4.addView(linearLayout5, layoutParams6);
        linearLayout4.addView(createTweaksSectionHeader(AppStrings.t(this, "Extra Tweaks")));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setPadding(dp(18.0f), dp(14.0f), dp(18.0f), dp(14.0f));
        ColorOsGlassBackgroundView.attachToPanel(linearLayout6, 24.0f);
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "Restricted Standby Bucket (space-separated package names)"));
        textView.setTextSize(2, 13.0f);
        textView.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams7.bottomMargin = dp(8.0f);
        linearLayout6.addView(textView, layoutParams7);
        editText.setHint("com.example.app");
        editText.setHintTextColor(1720618643);
        editText.setTextColor(COLOR_TEXT_PRIMARY);
        editText.setTextSize(2, 14.0f);
        editText.setSingleLine(true);
        editText.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(536870911);
        gradientDrawable.setCornerRadius(dp(14.0f));
        gradientDrawable.setStroke(Math.max(1, dp(0.75f)), 788529151);
        editText.setBackground(gradientDrawable);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.bottomMargin = dp(14.0f);
        linearLayout6.addView(editText, layoutParams8);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(0);
        linearLayout7.setClipChildren(false);
        linearLayout7.setClipToPadding(false);
        ColorOsPillButton colorOsPillButton3 = new ColorOsPillButton(this, AppStrings.t(this, "Save"), 3, 26.0f);
        ColorOsPillButton colorOsPillButton4 = new ColorOsPillButton(this, AppStrings.t(this, "Save & Apply"), 0, 26.0f);
        colorOsPillButton3.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.133
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.saveTweaksConfigAsync(strArr, linkedHashMap, editText.getText().toString().trim(), false);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Saved! Will apply after reboot"), 0).show();
            }
        });
        colorOsPillButton4.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.134
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.saveTweaksConfigAsync(strArr, linkedHashMap, editText.getText().toString().trim(), true);
                Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Applying tweaks…"), 0).show();
            }
        });
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams9.rightMargin = dp(6.0f);
        linearLayout7.addView(colorOsPillButton3, layoutParams9);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams10.leftMargin = dp(6.0f);
        linearLayout7.addView(colorOsPillButton4, layoutParams10);
        linearLayout6.addView(linearLayout7);
        linearLayout4.addView(linearLayout6);
        SpringScrollView springScrollView3 = new SpringScrollView(this);
        springScrollView3.setFillViewport(true);
        springScrollView3.setVerticalScrollBarEnabled(false);
        springScrollView3.setVisibility(VIEW_SEARCH_BAR);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(1);
        linearLayout8.setPadding(dp(18.0f), dp(96.0f), dp(18.0f), dp(104.0f));
        springScrollView3.addView(linearLayout8);
        TextView textViewCreateTweaksSectionHeader = createTweaksSectionHeader(AppStrings.t(this, "Task Manager"));
        linearLayout8.addView(textViewCreateTweaksSectionHeader);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(0);
        linearLayout9.setClipChildren(false);
        linearLayout9.setClipToPadding(false);
        final int[] iArr = {0};
        final ColorOsPillButton colorOsPillButton5 = new ColorOsPillButton(this, AppStrings.t(this, "Sort by CPU"), 3, 22.0f);
        final ColorOsPillButton colorOsPillButton6 = new ColorOsPillButton(this, AppStrings.t(this, "Sort by RAM"), 0, 22.0f);
        ColorOsPillButton colorOsPillButton7 = new ColorOsPillButton(this, AppStrings.t(this, "Refresh"), 0, 22.0f);
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f);
        layoutParams11.rightMargin = dp(5.0f);
        linearLayout9.addView(colorOsPillButton5, layoutParams11);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f);
        layoutParams12.leftMargin = dp(5.0f);
        layoutParams12.rightMargin = dp(5.0f);
        linearLayout9.addView(colorOsPillButton6, layoutParams12);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(0, dp(42.0f), 0.9f);
        layoutParams13.leftMargin = dp(5.0f);
        linearLayout9.addView(colorOsPillButton7, layoutParams13);
        LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams14.bottomMargin = dp(12.0f);
        linearLayout8.addView(linearLayout9, layoutParams14);
        final LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setOrientation(1);
        linearLayout10.setPadding(dp(14.0f), dp(10.0f), dp(14.0f), dp(10.0f));
        ColorOsGlassBackgroundView.attachToPanel(linearLayout10, 24.0f);
        linearLayout8.addView(linearLayout10);
        SpringScrollView springScrollView4 = new SpringScrollView(this);
        springScrollView4.setFillViewport(true);
        springScrollView4.setVerticalScrollBarEnabled(false);
        springScrollView4.setVisibility(VIEW_SEARCH_BAR);
        LinearLayout linearLayout11 = new LinearLayout(this);
        linearLayout11.setOrientation(1);
        linearLayout11.setPadding(dp(18.0f), dp(96.0f), dp(18.0f), dp(104.0f));
        springScrollView4.addView(linearLayout11);
        linearLayout11.addView(createTweaksSectionHeader(AppStrings.t(this, "Module Logs")));
        LinearLayout linearLayout12 = new LinearLayout(this);
        linearLayout12.setOrientation(1);
        linearLayout12.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(14.0f));
        ColorOsGlassBackgroundView.attachToPanel(linearLayout12, 24.0f);
        TextView textView2 = new TextView(this);
        textView2.setTextSize(2, 11.5f);
        textView2.setTypeface(Typeface.MONOSPACE);
        textView2.setTextColor(-3091236);
        textView2.setTextIsSelectable(false);
        textView2.setText("…");
        linearLayout12.addView(textView2);
        LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams15.bottomMargin = dp(14.0f);
        linearLayout11.addView(linearLayout12, layoutParams15);
        LinearLayout linearLayout13 = new LinearLayout(this);
        linearLayout13.setOrientation(0);
        linearLayout13.setClipChildren(false);
        linearLayout13.setClipToPadding(false);
        ColorOsPillButton colorOsPillButton8 = new ColorOsPillButton(this, AppStrings.t(this, "Refresh"), 0, 26.0f);
        ColorOsPillButton colorOsPillButton9 = new ColorOsPillButton(this, AppStrings.t(this, "Clear"), 4, 26.0f);
        LinearLayout.LayoutParams layoutParams16 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams16.rightMargin = dp(6.0f);
        linearLayout13.addView(colorOsPillButton8, layoutParams16);
        LinearLayout.LayoutParams layoutParams17 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams17.leftMargin = dp(6.0f);
        linearLayout13.addView(colorOsPillButton9, layoutParams17);
        linearLayout11.addView(linearLayout13);
        frameLayout.addView(springScrollView, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(springScrollView2, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(springScrollView3, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(springScrollView4, new FrameLayout.LayoutParams(-1, -1));
        this.mTweaksTabViews = new View[]{springScrollView, springScrollView2, springScrollView3, springScrollView4};
        if (Build.VERSION.SDK_INT >= 23) {
            final float fDp = dp(32.0f);
            View.OnScrollChangeListener onScrollChangeListener = new View.OnScrollChangeListener() { // from class: dev.openklimt.SettingsActivity.135
                @Override // android.view.View.OnScrollChangeListener
                public void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    colorOsAppBarBlurView.setBlurFraction((Math.min(1.0f, Math.max(0.0f, i2 / fDp)) * 0.15f) + 0.85f);
                }
            };
            springScrollView.setOnScrollChangeListener(onScrollChangeListener);
            springScrollView2.setOnScrollChangeListener(onScrollChangeListener);
            springScrollView3.setOnScrollChangeListener(onScrollChangeListener);
            springScrollView4.setOnScrollChangeListener(onScrollChangeListener);
        }
        this.mTweaksRefreshMain = new AnonymousClass136(textViewCreateTweaksStatusRow, textViewCreateTweaksStatusRow2, textViewCreateTweaksStatusRow3, textViewCreateTweaksStatusRow4, textViewCreateTweaksStatusRow5, textViewCreateTweaksStatusRow6, textViewCreateTweaksStatusRow7, textViewCreateTweaksStatusRow8, textViewCreateTweaksStatusRow9);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.137
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SettingsActivity.this.mTweaksRefreshMain != null) {
                    SettingsActivity.this.mTweaksRefreshMain.run();
                }
            }
        });
        colorOsPillButton2.setOnClickListener(new AnonymousClass138());
        final ArrayList arrayList = new ArrayList();
        final Runnable runnable3 = new Runnable() { // from class: dev.openklimt.SettingsActivity.139
            @Override // java.lang.Runnable
            public void run() {
                ArrayList arrayList2 = new ArrayList(arrayList);
                Collections.sort(arrayList2, new Comparator<TaskEntry>() { // from class: dev.openklimt.SettingsActivity.139.1
                    @Override // java.util.Comparator
                    public int compare(TaskEntry taskEntry, TaskEntry taskEntry2) {
                        if (iArr[0] == 1) {
                            int iCompare = Float.compare(taskEntry2.ramMb, taskEntry.ramMb);
                            if (iCompare == 0) {
                                return Float.compare(taskEntry2.cpu, taskEntry.cpu);
                            }
                            return iCompare;
                        }
                        int iCompare2 = Float.compare(taskEntry2.cpu, taskEntry.cpu);
                        return iCompare2 == 0 ? Float.compare(taskEntry2.ramMb, taskEntry.ramMb) : iCompare2;
                    }
                });
                linearLayout10.removeAllViews();
                int iMin = Math.min(30, arrayList2.size());
                PackageManager packageManager = SettingsActivity.this.getPackageManager();
                for (int i = 0; i < iMin; i++) {
                    linearLayout10.addView(SettingsActivity.this.createNativeTaskManagerRow((TaskEntry) arrayList2.get(i), packageManager, iArr[0], new Runnable() { // from class: dev.openklimt.SettingsActivity.139.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SettingsActivity.this.mTweaksRefreshTasks != null) {
                                SettingsActivity.this.mTweaksRefreshTasks.run();
                            }
                        }
                    }));
                    if (i < iMin - 1) {
                        linearLayout10.addView(SettingsActivity.this.createDivider());
                    }
                }
            }
        };
        this.mTweaksRefreshTasks = new AnonymousClass140(arrayList, textViewCreateTweaksSectionHeader, runnable3);
        colorOsPillButton5.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.141
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                iArr[0] = 0;
                colorOsPillButton5.setStyle(3);
                colorOsPillButton6.setStyle(0);
                runnable3.run();
            }
        });
        colorOsPillButton6.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.142
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                iArr[0] = 1;
                colorOsPillButton5.setStyle(0);
                colorOsPillButton6.setStyle(3);
                runnable3.run();
            }
        });
        colorOsPillButton7.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.143
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SettingsActivity.this.mTweaksRefreshTasks != null) {
                    SettingsActivity.this.mTweaksRefreshTasks.run();
                }
            }
        });
        this.mTweaksRefreshLogs = new AnonymousClass144(textView2);
        colorOsPillButton8.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.145
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SettingsActivity.this.mTweaksRefreshLogs != null) {
                    SettingsActivity.this.mTweaksRefreshLogs.run();
                }
            }
        });
        colorOsPillButton9.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.146
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.146.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.runSuCapture(": > /data/local/tmp/klimt-port-tweaks.log 2>/dev/null");
                        if (SettingsActivity.this.mTweaksRefreshLogs != null) {
                            SettingsActivity.this.mTweaksRefreshLogs.run();
                        }
                    }
                }).start();
            }
        });
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.147
            @Override // java.lang.Runnable
            public void run() {
                int iIndexOf;
                String strRunSuCapture = SettingsActivity.this.runSuCapture("CFG=/data/adb/klimt-port-tweaks/config.conf; if [ ! -f \"$CFG\" ]; then M=/data/adb/modules/klimt-port-tweaks; [ -f \"$M/config.conf\" ] || M=/data/adb/modules_update/klimt-port-tweaks; CFG=\"$M/config.conf\"; fi; cat \"$CFG\" 2>/dev/null");
                strArr[0] = strRunSuCapture;
                for (String str : strRunSuCapture.split("\n")) {
                    String strTrim = str.trim();
                    if (!strTrim.isEmpty() && !strTrim.startsWith("#") && (iIndexOf = strTrim.indexOf(61)) > 0) {
                        String strTrim2 = strTrim.substring(0, iIndexOf).trim();
                        String strTrim3 = strTrim.substring(iIndexOf + 1).trim();
                        if (strTrim3.startsWith("\"") && strTrim3.endsWith("\"") && strTrim3.length() >= 2) {
                            strTrim3 = strTrim3.substring(1, strTrim3.length() - 1);
                        }
                        linkedHashMap.put(strTrim2, strTrim3);
                    }
                }
                SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.147.1
                    @Override // java.lang.Runnable
                    public void run() {
                        miuixSwitchArr[0].setChecked("1".equals(linkedHashMap.get("DISABLE_SCANNING")), false);
                        miuixSwitchArr2[0].setChecked("1".equals(linkedHashMap.get("FORCE_DOZE")), false);
                        miuixSwitchArr3[0].setChecked("1".equals(linkedHashMap.get("TRIM_WHITELIST")), false);
                        String str2 = (String) linkedHashMap.get("BG_RESTRICT_PKGS");
                        if (str2 != null) {
                            editText.setText(str2);
                        }
                    }
                });
            }
        }).start();
        this.mCurrentSubpageLayout = predictiveBackLayout;
        if (this.mRootContainer != null) {
            int iIndexOfChild = this.mFloatingBottomBar != null ? this.mRootContainer.indexOfChild(this.mFloatingBottomBar) : -1;
            if (iIndexOfChild >= 0) {
                this.mRootContainer.addView(predictiveBackLayout, iIndexOfChild);
            } else {
                this.mRootContainer.addView(predictiveBackLayout);
            }
        }
        predictiveBackLayout.playOpenAnimation();
        if (this.mFloatingBottomBar != null) {
            this.mFloatingBottomBar.setVisibility(0);
            if (Build.VERSION.SDK_INT >= 21) {
                this.mFloatingBottomBar.setZ(260.0f);
            }
            this.mFloatingBottomBar.bringToFront();
            this.mFloatingBottomBar.setTabs(new String[]{AppStrings.t(this, "Main"), AppStrings.t(this, "Settings"), AppStrings.t(this, "Task Manager"), AppStrings.t(this, "Logs")}, new int[]{0, 2, 4, 3}, 0, 326, true);
            this.mFloatingBottomBar.setPullUpEnabled(false);
            this.mFloatingBottomBar.setOnTabSelectedListener(new ColorOsFloatingBar.OnTabSelectedListener() { // from class: dev.openklimt.SettingsActivity.148
                @Override // dev.openklimt.ui.onextbox.ColorOsFloatingBar.OnTabSelectedListener
                public void onTabSelected(int i) {
                    SettingsActivity.this.switchTweaksWebUiTab(i);
                }
            });
        }
        this.mTweaksRefreshMain.run();
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$136, reason: invalid class name */
    class AnonymousClass136 implements Runnable {
        final /* synthetic */ TextView val$tvBat;
        final /* synthetic */ TextView val$tvBatTmp;
        final /* synthetic */ TextView val$tvCpuTmp;
        final /* synthetic */ TextView val$tvCpuUsage;
        final /* synthetic */ TextView val$tvCur;
        final /* synthetic */ TextView val$tvLast;
        final /* synthetic */ TextView val$tvLoad;
        final /* synthetic */ TextView val$tvRamUsage;
        final /* synthetic */ TextView val$tvUp;

        AnonymousClass136(TextView textView, TextView textView2, TextView textView3, TextView textView4, TextView textView5, TextView textView6, TextView textView7, TextView textView8, TextView textView9) {
            this.val$tvBat = textView;
            this.val$tvCpuTmp = textView2;
            this.val$tvBatTmp = textView3;
            this.val$tvCpuUsage = textView4;
            this.val$tvRamUsage = textView5;
            this.val$tvCur = textView6;
            this.val$tvLoad = textView7;
            this.val$tvUp = textView8;
            this.val$tvLast = textView9;
        }

        @Override // java.lang.Runnable
        public void run() {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.136.1
                @Override // java.lang.Runnable
                public void run() {
                    String strRunSuCapture;
                    if (!NativeEngine.isAvailable()) {
                        strRunSuCapture = SettingsActivity.this.runSuCapture("M=/data/adb/modules/klimt-port-tweaks; [ -f \"$M/module.prop\" ] || M=/data/adb/modules_update/klimt-port-tweaks; if [ -f \"$M/webui-status.sh\" ]; then sh \"$M/webui-status.sh\"; fi; s1=$(head -n1 /proc/stat 2>/dev/null); sleep 0.25; s2=$(head -n1 /proc/stat 2>/dev/null); awk -v a=\"$s1\" -v b=\"$s2\" 'BEGIN{split(a,x,\" \"); split(b,y,\" \"); b1=x[2]+x[3]+x[4]+x[7]+x[8]+x[9]; b2=y[2]+y[3]+y[4]+y[7]+y[8]+y[9]; t=(b2-b1)+(y[5]+y[6]-x[5]-x[6]); if(t>0) printf \"cpu=%.1f\\n\",(b2-b1)*100.0/t}'; awk '/MemTotal:/{t=$2} /MemAvailable:/{a=$2} END{if(t>0){u=t-a; printf \"ram=%.1f|%.1f|%d\\n\",u/1048576.0,t/1048576.0,u*100/t}}' /proc/meminfo 2>/dev/null; for z in /sys/class/thermal/thermal_zone*; do tp=$(cat \"$z/type\" 2>/dev/null); case \"$tp\" in *soc*|*cpu*|*mtktscpu*|*tsens*|*ap_ntc*) tv=$(cat \"$z/temp\" 2>/dev/null); if [ -n \"$tv\" ] && [ \"$tv\" -gt 0 ] 2>/dev/null; then echo \"cputmp=$tv\"; break; fi ;; esac; done");
                    } else {
                        strRunSuCapture = NativeEngine.nativeGetMainMetrics();
                    }
                    final HashMap map = new HashMap();
                    String[] strArrSplit = strRunSuCapture.split("\n");
                    for (String str : strArrSplit) {
                        int iIndexOf = str.indexOf(61);
                        if (iIndexOf > 0) {
                            map.put(str.substring(0, iIndexOf).trim(), str.substring(iIndexOf + 1).trim());
                        }
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.136.1.1
                        /* JADX WARN: Code duplicated, block: B:57:0x01d8 A[Catch: Throwable -> 0x01e5, TRY_ENTER, TRY_LEAVE, TryCatch #1 {Throwable -> 0x01e5, blocks: (B:9:0x0040, B:11:0x0046, B:13:0x004e, B:14:0x004f, B:57:0x01d8), top: B:78:0x0040 }] */
                        @Override // java.lang.Runnable
                        public void run() {
                            String str2 = (String) map.get("bat");
                            AnonymousClass136.this.val$tvBat.setText((str2 == null || str2.isEmpty()) ? "–" : str2 + "%");
                            String str3 = (String) map.get("cputmp");
                            if (str3 != null) {
                                try {
                                    if (!str3.isEmpty()) {
                                        float f = Float.parseFloat(str3);
                                        if (f > 1000.0f) {
                                            f /= 1000.0f;
                                        } else if (f > 150.0f) {
                                            f /= 10.0f;
                                        }
                                        AnonymousClass136.this.val$tvCpuTmp.setText(String.format(Locale.US, "%.1f °C", Float.valueOf(f)));
                                    } else {
                                        AnonymousClass136.this.val$tvCpuTmp.setText("–");
                                    }
                                } catch (Throwable th) {
                                    AnonymousClass136.this.val$tvCpuTmp.setText("–");
                                }
                            } else {
                                AnonymousClass136.this.val$tvCpuTmp.setText("–");
                            }
                            String str4 = (String) map.get("tmp");
                            try {
                                AnonymousClass136.this.val$tvBatTmp.setText((str4 == null || str4.isEmpty()) ? "–" : String.format(Locale.US, "%.1f °C", Float.valueOf(Integer.parseInt(str4) / 10.0f)));
                            } catch (Throwable th2) {
                                AnonymousClass136.this.val$tvBatTmp.setText("–");
                            }
                            String str5 = (String) map.get("cpu");
                            AnonymousClass136.this.val$tvCpuUsage.setText((str5 == null || str5.isEmpty()) ? "–" : str5 + "%");
                            String str6 = (String) map.get("ram");
                            if (str6 != null && !str6.isEmpty()) {
                                String[] strArrSplit2 = str6.split("\\|");
                                if (strArrSplit2.length >= 3) {
                                    AnonymousClass136.this.val$tvRamUsage.setText(strArrSplit2[0] + " / " + strArrSplit2[1] + " GB (" + strArrSplit2[2] + "%)");
                                } else {
                                    AnonymousClass136.this.val$tvRamUsage.setText(str6);
                                }
                            } else {
                                AnonymousClass136.this.val$tvRamUsage.setText("–");
                            }
                            String str7 = (String) map.get("cur");
                            try {
                                AnonymousClass136.this.val$tvCur.setText((str7 == null || str7.isEmpty()) ? "–" : Math.round(Long.parseLong(str7) / 1000.0f) + " mA");
                            } catch (Throwable th3) {
                                AnonymousClass136.this.val$tvCur.setText("–");
                            }
                            String str8 = (String) map.get("load");
                            TextView textView = AnonymousClass136.this.val$tvLoad;
                            if (str8 == null || str8.isEmpty()) {
                                str8 = "–";
                            }
                            textView.setText(str8);
                            try {
                                long j = Long.parseLong((String) map.get("up"));
                                AnonymousClass136.this.val$tvUp.setText((j / 3600) + "h " + ((j % 3600) / 60) + "m");
                            } catch (Throwable th4) {
                                AnonymousClass136.this.val$tvUp.setText("–");
                            }
                            String str9 = (String) map.get("lastapply");
                            TextView textView2 = AnonymousClass136.this.val$tvLast;
                            if (str9 == null || str9.isEmpty()) {
                                str9 = "–";
                            }
                            textView2.setText(str9);
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$138, reason: invalid class name */
    class AnonymousClass138 implements View.OnClickListener {
        AnonymousClass138() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Toast.makeText(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Applying tweaks…"), 0).show();
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.138.1
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.this.runSuCapture("M=/data/adb/modules/klimt-port-tweaks; [ -f \"$M/service.sh\" ] || M=/data/adb/modules_update/klimt-port-tweaks; FORCE_APPLY=1 setsid sh \"$M/service.sh\" >/dev/null 2>&1 &");
                    try {
                        Thread.sleep(800L);
                    } catch (InterruptedException e) {
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.138.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SettingsActivity.this.mTweaksRefreshMain != null) {
                                SettingsActivity.this.mTweaksRefreshMain.run();
                            }
                            if (SettingsActivity.this.mTweaksRefreshLogs != null) {
                                SettingsActivity.this.mTweaksRefreshLogs.run();
                            }
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$140, reason: invalid class name */
    class AnonymousClass140 implements Runnable {
        final /* synthetic */ Runnable val$renderTasksNative;
        final /* synthetic */ List val$tmEntries;
        final /* synthetic */ TextView val$tmSummaryView;

        AnonymousClass140(List list, TextView textView, Runnable runnable) {
            this.val$tmEntries = list;
            this.val$tmSummaryView = textView;
            this.val$renderTasksNative = runnable;
        }

        @Override // java.lang.Runnable
        public void run() {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.140.1
                /* JADX WARN: Code duplicated, block: B:47:0x00cf  */
                @Override // java.lang.Runnable
                public void run() {
                    String strRunSuCapture;
                    final String str;
                    String str2;
                    float f;
                    float f2;
                    boolean zIsAvailable = NativeEngine.isAvailable();
                    if (!zIsAvailable) {
                        strRunSuCapture = SettingsActivity.this.runSuCapture("ps -A -o PID,PCPU,RSS,NAME 2>/dev/null | awk 'NR>1 && $3>0 {print \"P|\"$1\"|\"$2\"|\"$3\"|\"$4}'; awk '/MemTotal:/{t=$2} /MemAvailable:/{a=$2} END{if(t>0){printf \"M|%.1f|%.1f\\n\",(t-a)/1048576.0,t/1048576.0}}' /proc/meminfo 2>/dev/null");
                    } else {
                        strRunSuCapture = NativeEngine.nativeGetTasksSnapshot();
                    }
                    final LinkedHashMap linkedHashMap = new LinkedHashMap();
                    String str3 = "";
                    String str4 = "";
                    String[] strArrSplit = strRunSuCapture.split("\n");
                    int length = strArrSplit.length;
                    int i = 0;
                    while (i < length) {
                        String[] strArrSplit2 = strArrSplit[i].trim().split("\\|");
                        if (strArrSplit2.length >= 3 && "M".equals(strArrSplit2[0])) {
                            String str5 = strArrSplit2[1];
                            str2 = strArrSplit2[2];
                            str3 = str5;
                        } else if (strArrSplit2.length < SettingsActivity.VIEW_TWEAKS_WEBUI || !"P".equals(strArrSplit2[0])) {
                            str2 = str4;
                        } else {
                            String str6 = strArrSplit2[4];
                            if (str6.isEmpty() || str6.startsWith("[") || "ps".equals(str6) || "awk".equals(str6) || "sh".equals(str6)) {
                                str2 = str4;
                            } else if ("su".equals(str6)) {
                                str2 = str4;
                            } else {
                                try {
                                    f = Float.parseFloat(strArrSplit2[2]);
                                } catch (Throwable th) {
                                    f = 0.0f;
                                }
                                try {
                                    float f3 = Float.parseFloat(strArrSplit2[3]);
                                    if (!zIsAvailable) {
                                        f3 /= 1024.0f;
                                    }
                                    f2 = f3;
                                } catch (Throwable th2) {
                                    f2 = 0.0f;
                                }
                                TaskEntry taskEntry = (TaskEntry) linkedHashMap.get(str6);
                                if (taskEntry == null) {
                                    linkedHashMap.put(str6, new TaskEntry(strArrSplit2[1], str6, f, f2));
                                    str2 = str4;
                                } else {
                                    taskEntry.cpu = f + taskEntry.cpu;
                                    taskEntry.ramMb = f2 + taskEntry.ramMb;
                                    str2 = str4;
                                }
                            }
                        }
                        i++;
                        str4 = str2;
                    }
                    if (!str3.isEmpty() && !str4.isEmpty()) {
                        str = "RAM: " + str3 + " / " + str4 + " GB · " + linkedHashMap.size() + " apps";
                    } else {
                        str = linkedHashMap.size() + " apps";
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.140.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass140.this.val$tmEntries.clear();
                            AnonymousClass140.this.val$tmEntries.addAll(linkedHashMap.values());
                            AnonymousClass140.this.val$tmSummaryView.setText(AppStrings.t(SettingsActivity.this, "Task Manager") + "  ·  " + str);
                            AnonymousClass140.this.val$renderTasksNative.run();
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$144, reason: invalid class name */
    class AnonymousClass144 implements Runnable {
        final /* synthetic */ TextView val$logTextView;

        AnonymousClass144(TextView textView) {
            this.val$logTextView = textView;
        }

        @Override // java.lang.Runnable
        public void run() {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.144.1
                @Override // java.lang.Runnable
                public void run() {
                    final String strRunSuCapture = SettingsActivity.this.runSuCapture("tail -n 200 /data/local/tmp/klimt-port-tweaks.log 2>/dev/null || echo '(empty)'");
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.144.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass144.this.val$logTextView.setText(strRunSuCapture.trim().isEmpty() ? "(empty)" : strRunSuCapture);
                        }
                    });
                }
            }).start();
        }
    }

    private static final class TaskEntry {
        float cpu;
        final String name;
        final String pid;
        float ramMb;

        TaskEntry(String str, String str2, float f, float f2) {
            this.pid = str;
            this.name = str2;
            this.cpu = f;
            this.ramMb = f2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String runSuCapture(String str) {
        if (NativeEngine.isAvailable()) {
            String strNativeRunSu = NativeEngine.nativeRunSu(str);
            if (strNativeRunSu == null) {
                return "";
            }
            return strNativeRunSu;
        }
        StringBuilder sb = new StringBuilder();
        try {
            Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", str});
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()));
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(line);
            }
            bufferedReader.close();
            processExec.waitFor();
        } catch (Throwable th) {
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveTweaksConfigAsync(final String[] strArr, final Map<String, String> map, String str, final boolean z) {
        if (str == null) {
            str = "";
        }
        map.put("BG_RESTRICT_PKGS", str);
        new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.149
            /* JADX WARN: Code duplicated, block: B:48:0x011b  */
            @Override // java.lang.Runnable
            public void run() {
                if (NativeEngine.isAvailable()) {
                    StringBuilder sb = new StringBuilder();
                    for (Map.Entry entry : map.entrySet()) {
                        sb.append((String) entry.getKey()).append('=').append(entry.getValue() != null ? (String) entry.getValue() : "").append('\n');
                    }
                    String strNativeSaveAndApplyConfig = NativeEngine.nativeSaveAndApplyConfig(strArr[0] != null ? strArr[0] : "", sb.toString(), z);
                    if (strNativeSaveAndApplyConfig != null && !strNativeSaveAndApplyConfig.isEmpty()) {
                        strArr[0] = strNativeSaveAndApplyConfig;
                    }
                    if (z) {
                        try {
                            Thread.sleep(800L);
                        } catch (InterruptedException e) {
                        }
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.149.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (SettingsActivity.this.mTweaksRefreshMain != null) {
                                    SettingsActivity.this.mTweaksRefreshMain.run();
                                }
                                if (SettingsActivity.this.mTweaksRefreshLogs != null) {
                                    SettingsActivity.this.mTweaksRefreshLogs.run();
                                }
                            }
                        });
                        return;
                    }
                    return;
                }
                String str2 = strArr[0];
                if (str2 == null || str2.trim().isEmpty()) {
                    str2 = "DISABLE_SCANNING=0\nFORCE_DOZE=0\nTRIM_WHITELIST=0\nWHITELIST_PKGS=\"com.oplus.ota com.oplus.sau com.oplus.romupdate com.oplus.upgradeguide com.oplus.ocar\"\nBG_RESTRICT_PKGS=\"\"\n";
                }
                StringBuilder sb2 = new StringBuilder();
                HashSet hashSet = new HashSet();
                for (String str3 : str2.split("\n")) {
                    String strTrim = str3.trim();
                    int iIndexOf = (strTrim.isEmpty() || strTrim.startsWith("#")) ? -1 : strTrim.indexOf(61);
                    if (iIndexOf > 0) {
                        String strTrim2 = strTrim.substring(0, iIndexOf).trim();
                        hashSet.add(strTrim2);
                        if (map.containsKey(strTrim2)) {
                            String str4 = (String) map.get(strTrim2);
                            if ("BG_RESTRICT_PKGS".equals(strTrim2)) {
                                str4 = "\"" + str4.replace("\"", "") + "\"";
                            }
                            sb2.append(strTrim2).append('=').append(str4).append('\n');
                        } else {
                            sb2.append(str3).append('\n');
                        }
                    } else {
                        sb2.append(str3).append('\n');
                    }
                }
                for (Map.Entry entry2 : map.entrySet()) {
                    if (!hashSet.contains(entry2.getKey())) {
                        sb2.append((String) entry2.getKey()).append('=').append("BG_RESTRICT_PKGS".equals(entry2.getKey()) ? "\"" + ((String) entry2.getValue()).replace("\"", "") + "\"" : (String) entry2.getValue()).append('\n');
                        hashSet.add((String) entry2.getKey());
                    }
                }
                if (!hashSet.contains("WHITELIST_PKGS")) {
                    sb2.append("WHITELIST_PKGS=\"com.oplus.ota com.oplus.sau com.oplus.romupdate com.oplus.upgradeguide com.oplus.ocar\"\n");
                }
                strArr[0] = sb2.toString();
                String strEncodeToString = Base64.encodeToString(sb2.toString().getBytes(StandardCharsets.UTF_8), 2);
                String str5 = "mkdir -p /data/adb/klimt-port-tweaks 2>/dev/null; echo " + strEncodeToString + " | base64 -d > /data/adb/klimt-port-tweaks/config.conf; M=/data/adb/modules/klimt-port-tweaks; [ -d \"$M\" ] || M=/data/adb/modules_update/klimt-port-tweaks; [ -d \"$M\" ] && echo " + strEncodeToString + " | base64 -d > \"$M/config.conf\" 2>/dev/null; ";
                if (z) {
                    str5 = str5 + "FORCE_APPLY=1 setsid sh \"$M/service.sh\" >/dev/null 2>&1 &";
                }
                SettingsActivity.this.runSuCapture(str5);
                if (z) {
                    try {
                        Thread.sleep(800L);
                    } catch (InterruptedException e2) {
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.149.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SettingsActivity.this.mTweaksRefreshMain != null) {
                                SettingsActivity.this.mTweaksRefreshMain.run();
                            }
                            if (SettingsActivity.this.mTweaksRefreshLogs != null) {
                                SettingsActivity.this.mTweaksRefreshLogs.run();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private TextView createTweaksSectionHeader(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 13.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private TextView createTweaksStatusRow(LinearLayout linearLayout, String str, boolean z) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(0, dp(8.0f), 0, dp(8.0f));
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 14.5f);
        textView.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView2 = new TextView(this);
        textView2.setText("–");
        textView2.setTextSize(2, 14.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout2.addView(textView2, new LinearLayout.LayoutParams(-2, -2));
        linearLayout.addView(linearLayout2);
        if (z) {
            linearLayout.addView(createDivider());
        }
        return textView2;
    }

    private MiuixSwitch createTweaksToggleRow(LinearLayout linearLayout, String str, String str2, boolean z, boolean z2, final Runnable runnable) {
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(0, dp(10.0f), 0, dp(10.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, 15.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(str2);
        textView2.setTextSize(2, 12.5f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout3.addView(textView2);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, z);
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.150
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                miuixSwitch.setChecked(!miuixSwitch.isChecked(), true);
                if (runnable != null) {
                    runnable.run();
                }
            }
        });
        linearLayout.addView(linearLayout2);
        if (z2) {
            linearLayout.addView(createDivider());
        }
        return miuixSwitch;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public LinearLayout createNativeTaskManagerRow(final TaskEntry taskEntry, PackageManager packageManager, int i, final Runnable runnable) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(2.0f), dp(10.0f), dp(2.0f), dp(10.0f));
        attachPressScaleAnimation(linearLayout);
        String tmpStr = taskEntry.name;
        int iIndexOf = tmpStr.indexOf(58);
        if (iIndexOf > 0) {
            tmpStr = tmpStr.substring(0, iIndexOf);
        }
        final String strSubstring = tmpStr;
        String string = taskEntry.name;
        Drawable applicationIcon = null;
        try {
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(strSubstring, 0);
            CharSequence applicationLabel = packageManager.getApplicationLabel(applicationInfo);
            if (applicationLabel != null && applicationLabel.length() > 0) {
                string = applicationLabel.toString();
            }
            applicationIcon = packageManager.getApplicationIcon(applicationInfo);
        } catch (Throwable th) {
        }
        final String str = string;
        if (applicationIcon != null) {
            ImageView imageView = new ImageView(this);
            imageView.setImageDrawable(applicationIcon);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f));
            layoutParams.rightMargin = dp(12.0f);
            linearLayout.addView(imageView, layoutParams);
        } else {
            TextView textView = new TextView(this);
            textView.setText(taskEntry.name.substring(0, 1).toUpperCase(Locale.US));
            textView.setTextSize(2, 14.0f);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            textView.setTextColor(COLOR_TEXT_SECONDARY);
            textView.setGravity(17);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(419430399);
            gradientDrawable.setCornerRadius(dp(10.0f));
            textView.setBackground(gradientDrawable);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f));
            layoutParams2.rightMargin = dp(12.0f);
            linearLayout.addView(textView, layoutParams2);
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        TextView textView2 = new TextView(this);
        textView2.setText(str);
        textView2.setTextSize(2, 14.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        textView2.setSingleLine(true);
        linearLayout2.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(String.format(Locale.US, "CPU %.1f%%  ·  RAM %d MB", Float.valueOf(taskEntry.cpu), Integer.valueOf(Math.round(taskEntry.ramMb))));
        textView3.setTextSize(2, 12.0f);
        textView3.setTextColor(i == 0 ? -10439937 : COLOR_TEXT_SECONDARY);
        linearLayout2.addView(textView3);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView4 = new TextView(this);
        textView4.setText("PID " + taskEntry.pid);
        textView4.setTextSize(2, 11.0f);
        textView4.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout.addView(textView4, new LinearLayout.LayoutParams(-2, -2));
        linearLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: dev.openklimt.SettingsActivity.151
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                SettingsActivity.this.showConfirmKillDialog(taskEntry.name, strSubstring, str, taskEntry.pid, runnable);
                return true;
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showConfirmKillDialog(String str, String str2, String str3, String str4, Runnable runnable) {
        final Runnable[] runnableArr = new Runnable[1];
        LinearLayout linearLayout = new LinearLayout(this);
        FrameLayout frameLayoutCreateColorOsDialogContainer = createColorOsDialogContainer(linearLayout);
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "You sure want to kill the app?"));
        textView.setTextSize(2, 19.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(10.0f);
        linearLayout.addView(textView, layoutParams);
        if (!str3.equals(str)) {
            str3 = str3 + " (" + str + ")";
        }
        TextView textView2 = new TextView(this);
        textView2.setText(str3);
        textView2.setTextSize(2, 14.5f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        textView2.setLineSpacing(dp(3.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(24.0f);
        linearLayout.addView(textView2, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setClipChildren(false);
        linearLayout2.setClipToPadding(false);
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "No"), 0, 26.0f);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.152
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (runnableArr[0] != null) {
                    runnableArr[0].run();
                }
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Yes"), 2, 26.0f);
        colorOsPillButton2.setOnClickListener(new AnonymousClass153(runnableArr, str2, str4, str, runnable));
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams3.rightMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams4.leftMargin = dp(7.0f);
        linearLayout2.addView(colorOsPillButton2, layoutParams4);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        runnableArr[0] = showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer);
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$153, reason: invalid class name */
    class AnonymousClass153 implements View.OnClickListener {
        final /* synthetic */ String val$basePkg;
        final /* synthetic */ Runnable[] val$dismissHolder;
        final /* synthetic */ Runnable val$onKilled;
        final /* synthetic */ String val$pid;
        final /* synthetic */ String val$procName;

        AnonymousClass153(Runnable[] runnableArr, String str, String str2, String str3, Runnable runnable) {
            this.val$dismissHolder = runnableArr;
            this.val$basePkg = str;
            this.val$pid = str2;
            this.val$procName = str3;
            this.val$onKilled = runnable;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (this.val$dismissHolder[0] != null) {
                this.val$dismissHolder[0].run();
            }
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.153.1
                @Override // java.lang.Runnable
                public void run() {
                    StringBuilder sb = new StringBuilder();
                    if (AnonymousClass153.this.val$basePkg.contains(".")) {
                        sb.append("am force-stop ").append(AnonymousClass153.this.val$basePkg).append(" 2>/dev/null; ");
                    }
                    if (AnonymousClass153.this.val$pid != null && !AnonymousClass153.this.val$pid.isEmpty()) {
                        sb.append("kill -9 ").append(AnonymousClass153.this.val$pid).append(" 2>/dev/null; ");
                    }
                    sb.append("pkill -9 -x ").append(AnonymousClass153.this.val$procName).append(" 2>/dev/null || true");
                    SettingsActivity.this.runSuCapture(sb.toString());
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.153.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (AnonymousClass153.this.val$onKilled != null) {
                                AnonymousClass153.this.val$onKilled.run();
                            }
                        }
                    });
                }
            }).start();
        }
    }

    private class KsuWebUiBridge {
        private final ConcurrentHashMap<String, String[]> mAppMetaCache = new ConcurrentHashMap<>();
        private final WebView mWebView;

        KsuWebUiBridge(WebView webView) {
            this.mWebView = webView;
        }

        @JavascriptInterface
        public void setButtonPulling(boolean z) {
            if (z) {
                SettingsActivity.onButtonPullStart(this.mWebView);
            } else {
                SettingsActivity.onButtonPullEnd(this.mWebView);
            }
        }

        @JavascriptInterface
        public void exec(final String str, String str2, final String str3) {
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.KsuWebUiBridge.1
                @Override // java.lang.Runnable
                public void run() {
                    int iWaitFor;
                    StringBuilder sb = new StringBuilder();
                    StringBuilder sb2 = new StringBuilder();
                    try {
                        Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", str});
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()));
                        BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(processExec.getErrorStream()));
                        while (true) {
                            String line = bufferedReader.readLine();
                            if (line == null) {
                                break;
                            }
                            if (sb.length() > 0) {
                                sb.append("\n");
                            }
                            sb.append(line);
                        }
                        while (true) {
                            String line2 = bufferedReader2.readLine();
                            if (line2 == null) {
                                break;
                            }
                            if (sb2.length() > 0) {
                                sb2.append("\n");
                            }
                            sb2.append(line2);
                        }
                        bufferedReader.close();
                        bufferedReader2.close();
                        iWaitFor = processExec.waitFor();
                    } catch (Throwable th) {
                        sb2.append(th.getMessage() != null ? th.getMessage() : "exec error");
                        iWaitFor = -1;
                    }
                    final String str4 = "if (typeof window[" + JSONObject.quote(str3) + "] === 'function') { window[" + JSONObject.quote(str3) + "](" + iWaitFor + ", " + JSONObject.quote(sb.toString()) + ", " + JSONObject.quote(sb2.toString()) + "); }";
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.KsuWebUiBridge.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (Build.VERSION.SDK_INT >= 19) {
                                KsuWebUiBridge.this.mWebView.evaluateJavascript(str4, null);
                            } else {
                                KsuWebUiBridge.this.mWebView.loadUrl("javascript:" + str4);
                            }
                        }
                    });
                }
            }).start();
        }

        @JavascriptInterface
        public void toast(final String str) {
            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.KsuWebUiBridge.2
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(SettingsActivity.this, str, 0).show();
                }
            });
        }

        @JavascriptInterface
        public String getAppMetaBatch(String str) {
            if (str == null || str.trim().isEmpty()) {
                return "{}";
            }
            JSONObject jSONObject = new JSONObject();
            PackageManager packageManager = SettingsActivity.this.getPackageManager();
            String[] strArrSplit = str.split(",");
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 < strArrSplit.length) {
                    String strTrim = strArrSplit[i2].trim();
                    if (!strTrim.isEmpty()) {
                        int iIndexOf = strTrim.indexOf(58);
                        String strSubstring = iIndexOf > 0 ? strTrim.substring(0, iIndexOf) : strTrim;
                        String[] strArr = this.mAppMetaCache.get(strSubstring);
                        if (strArr == null) {
                            try {
                                ApplicationInfo applicationInfo = packageManager.getApplicationInfo(strSubstring, 0);
                                CharSequence applicationLabel = packageManager.getApplicationLabel(applicationInfo);
                                String string = applicationLabel != null ? applicationLabel.toString() : strSubstring;
                                Drawable applicationIcon = packageManager.getApplicationIcon(applicationInfo);
                                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
                                Canvas canvas = new Canvas(bitmapCreateBitmap);
                                applicationIcon.setBounds(0, 0, 48, 48);
                                applicationIcon.draw(canvas);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                bitmapCreateBitmap.compress(Bitmap.CompressFormat.PNG, 90, byteArrayOutputStream);
                                bitmapCreateBitmap.recycle();
                                strArr = new String[]{string, "data:image/png;base64," + Base64.encodeToString(byteArrayOutputStream.toByteArray(), 2)};
                            } catch (Throwable th) {
                                strArr = new String[]{"", ""};
                            }
                            this.mAppMetaCache.put(strSubstring, strArr);
                        }
                        if (!strArr[0].isEmpty() || !strArr[1].isEmpty()) {
                            try {
                                JSONObject jSONObject2 = new JSONObject();
                                jSONObject2.put("l", strArr[0]);
                                jSONObject2.put("i", strArr[1]);
                                jSONObject.put(strTrim, jSONObject2);
                            } catch (Throwable th2) {
                            }
                        }
                    }
                    i = i2 + 1;
                } else {
                    return jSONObject.toString();
                }
            }
        }

        @JavascriptInterface
        public void confirmKillTask(String str, String str2, String str3) {
            if (str != null && !str.trim().isEmpty()) {
                SettingsActivity.this.runOnUiThread(new AnonymousClass3(str2, str, str3));
            }
        }

        /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$KsuWebUiBridge$3, reason: invalid class name */
        class AnonymousClass3 implements Runnable {
            final /* synthetic */ String val$displayName;
            final /* synthetic */ String val$pid;
            final /* synthetic */ String val$procName;

            AnonymousClass3(String str, String str2, String str3) {
                this.val$displayName = str;
                this.val$procName = str2;
                this.val$pid = str3;
            }

            @Override // java.lang.Runnable
            public void run() {
                final Runnable[] runnableArr = new Runnable[1];
                LinearLayout linearLayout = new LinearLayout(SettingsActivity.this);
                FrameLayout frameLayoutCreateColorOsDialogContainer = SettingsActivity.this.createColorOsDialogContainer(linearLayout);
                TextView textView = new TextView(SettingsActivity.this);
                textView.setText(AppStrings.t(SettingsActivity.this, "You sure want to kill the app?"));
                textView.setTextSize(2, 19.5f);
                textView.setTypeface(Typeface.create("sans-serif-medium", 1));
                textView.setTextColor(SettingsActivity.COLOR_TEXT_PRIMARY);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.bottomMargin = SettingsActivity.this.dp(10.0f);
                linearLayout.addView(textView, layoutParams);
                String strTrim = (this.val$displayName == null || this.val$displayName.trim().isEmpty()) ? this.val$procName.trim() : this.val$displayName.trim();
                if (!strTrim.equals(this.val$procName.trim())) {
                    strTrim = strTrim + " (" + this.val$procName.trim() + ")";
                }
                TextView textView2 = new TextView(SettingsActivity.this);
                textView2.setText(strTrim);
                textView2.setTextSize(2, 14.5f);
                textView2.setTextColor(SettingsActivity.COLOR_TEXT_SECONDARY);
                textView2.setLineSpacing(SettingsActivity.this.dp(3.0f), 1.15f);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams2.bottomMargin = SettingsActivity.this.dp(24.0f);
                linearLayout.addView(textView2, layoutParams2);
                LinearLayout linearLayout2 = new LinearLayout(SettingsActivity.this);
                linearLayout2.setOrientation(0);
                linearLayout2.setGravity(16);
                linearLayout2.setClipChildren(false);
                linearLayout2.setClipToPadding(false);
                ColorOsPillButton colorOsPillButton = new ColorOsPillButton(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "No"), 0, 26.0f);
                colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.KsuWebUiBridge.3.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (runnableArr[0] != null) {
                            runnableArr[0].run();
                        }
                    }
                });
                ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(SettingsActivity.this, AppStrings.t(SettingsActivity.this, "Yes"), 2, 26.0f);
                colorOsPillButton2.setOnClickListener(new AnonymousClass2(runnableArr));
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, SettingsActivity.this.dp(48.0f), 1.0f);
                layoutParams3.rightMargin = SettingsActivity.this.dp(7.0f);
                linearLayout2.addView(colorOsPillButton, layoutParams3);
                LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, SettingsActivity.this.dp(48.0f), 1.0f);
                layoutParams4.leftMargin = SettingsActivity.this.dp(7.0f);
                linearLayout2.addView(colorOsPillButton2, layoutParams4);
                linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
                runnableArr[0] = SettingsActivity.this.showColorOsOverlayDialog(frameLayoutCreateColorOsDialogContainer);
            }

            /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$KsuWebUiBridge$3$2, reason: invalid class name */
            class AnonymousClass2 implements View.OnClickListener {
                final /* synthetic */ Runnable[] val$dismissHolder;

                AnonymousClass2(Runnable[] runnableArr) {
                    this.val$dismissHolder = runnableArr;
                }

                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (this.val$dismissHolder[0] != null) {
                        this.val$dismissHolder[0].run();
                    }
                    new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.KsuWebUiBridge.3.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                String strReplaceAll = AnonymousClass3.this.val$procName.trim().replaceAll("[^A-Za-z0-9._:\\-]", "");
                                int iIndexOf = strReplaceAll.indexOf(58);
                                String strSubstring = iIndexOf > 0 ? strReplaceAll.substring(0, iIndexOf) : strReplaceAll;
                                String strReplaceAll2 = AnonymousClass3.this.val$pid != null ? AnonymousClass3.this.val$pid.replaceAll("[^0-9]", "") : "";
                                StringBuilder sb = new StringBuilder();
                                if (strSubstring.contains(".")) {
                                    sb.append("am force-stop ").append(strSubstring).append(" 2>/dev/null; ");
                                }
                                if (!strReplaceAll2.isEmpty()) {
                                    sb.append("kill -9 ").append(strReplaceAll2).append(" 2>/dev/null; ");
                                }
                                if (!strReplaceAll.isEmpty()) {
                                    sb.append("pkill -9 -x ").append(strReplaceAll).append(" 2>/dev/null || true");
                                }
                                Runtime.getRuntime().exec(new String[]{"su", "-c", sb.toString()}).waitFor();
                            } catch (Throwable th) {
                            }
                            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.KsuWebUiBridge.3.2.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (KsuWebUiBridge.this.mWebView != null) {
                                        KsuWebUiBridge.this.mWebView.evaluateJavascript("if(typeof loadTasks==='function')loadTasks();", null);
                                    }
                                }
                            });
                        }
                    }).start();
                }
            }
        }

        @JavascriptInterface
        public void fullScreen(boolean z) {
        }
    }

    private void buildCameraSettingsSection(LinearLayout linearLayout, final SharedPreferences sharedPreferences) {
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "IMAGE AND WATERMARKS"));
        textView.setTextSize(2, 12.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView, layoutParams);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClickable(true);
        linearLayout2.setFocusable(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams3);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Turn on Watermark"));
        textView2.setTextSize(2, 16.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Keep photo watermark always enabled and prevent it from turning off when closing the camera."));
        textView3.setTextSize(2, 13.0f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(4.0f);
        linearLayout3.addView(textView3, layoutParams4);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ENABLE_WATERMARK, false));
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.154
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                boolean z = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_WATERMARK, z).commit();
                SettingsActivity.this.fixPermissions();
                SettingsActivity.this.applyWatermarkPreference(z);
            }
        });
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setBackground(createMiuixCardDrawable(COLOR_CARD));
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.bottomMargin = dp(22.0f);
        linearLayout.addView(linearLayout4, layoutParams5);
        final LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        linearLayout5.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout5.setClickable(true);
        linearLayout5.setFocusable(true);
        linearLayout4.addView(linearLayout5);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams6.rightMargin = dp(16.0f);
        linearLayout5.addView(linearLayout6, layoutParams6);
        TextView textView4 = new TextView(this);
        textView4.setText(AppStrings.t(this, "Custom Watermark Device Model"));
        textView4.setTextSize(2, 16.5f);
        textView4.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView4.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout6.addView(textView4);
        TextView textView5 = new TextView(this);
        textView5.setText(AppStrings.t(this, "Replaces 'PHONE' in the photo watermark with your chosen model name."));
        textView5.setTextSize(2, 13.0f);
        textView5.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams7.topMargin = dp(4.0f);
        linearLayout6.addView(textView5, layoutParams7);
        boolean z = sharedPreferences.getBoolean(KEY_ENABLE_CUSTOM_WATERMARK_MODEL, false);
        final MiuixSwitch miuixSwitch2 = new MiuixSwitch(this, z);
        linearLayout5.addView(miuixSwitch2);
        final LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        linearLayout4.addView(linearLayout7);
        View view = new View(this);
        view.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, dp(0.8f));
        layoutParams8.leftMargin = dp(20.0f);
        layoutParams8.rightMargin = dp(20.0f);
        linearLayout7.addView(view, layoutParams8);
        int i = sharedPreferences.getInt(KEY_WATERMARK_MODEL_MODE, 0);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(0);
        linearLayout8.setGravity(16);
        linearLayout8.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(16.0f));
        linearLayout8.setClickable(true);
        linearLayout8.setFocusable(true);
        attachPressScaleAnimation(linearLayout8);
        linearLayout7.addView(linearLayout8);
        TextView textView6 = new TextView(this);
        textView6.setText("Xiaomi 15T Pro");
        textView6.setTextSize(2, 15.0f);
        textView6.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout8.addView(textView6, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final MiuixRadioButton miuixRadioButton = new MiuixRadioButton(this, i == 0);
        linearLayout8.addView(miuixRadioButton);
        View view2 = new View(this);
        view2.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, dp(0.8f));
        layoutParams9.leftMargin = dp(20.0f);
        layoutParams9.rightMargin = dp(20.0f);
        linearLayout7.addView(view2, layoutParams9);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(0);
        linearLayout9.setGravity(16);
        linearLayout9.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(16.0f));
        linearLayout9.setClickable(true);
        linearLayout9.setFocusable(true);
        attachPressScaleAnimation(linearLayout9);
        linearLayout7.addView(linearLayout9);
        TextView textView7 = new TextView(this);
        textView7.setText(AppStrings.t(this, "Custom Model Text"));
        textView7.setTextSize(2, 15.0f);
        textView7.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout9.addView(textView7, new LinearLayout.LayoutParams(0, -2, 1.0f));
        String string = sharedPreferences.getString(KEY_WATERMARK_CUSTOM_TEXT, "15T Pro");
        final TextView textView8 = new TextView(this);
        textView8.setText(string);
        textView8.setTextSize(2, 14.0f);
        textView8.setTypeface(Typeface.DEFAULT_BOLD);
        textView8.setTextColor(COLOR_COLOROS_BLUE);
        textView8.setBackground(createBadgeBackground());
        textView8.setPadding(dp(12.0f), dp(5.0f), dp(12.0f), dp(5.0f));
        attachPressScaleAnimation(textView8);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams10.rightMargin = dp(12.0f);
        linearLayout9.addView(textView8, layoutParams10);
        final MiuixRadioButton miuixRadioButton2 = new MiuixRadioButton(this, i == 1);
        linearLayout9.addView(miuixRadioButton2);
        linearLayout7.setVisibility(z ? 0 : VIEW_SEARCH_BAR);
        linearLayout5.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.155
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout5);
                boolean z2 = !miuixSwitch2.isChecked();
                miuixSwitch2.setChecked(z2, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_CUSTOM_WATERMARK_MODEL, z2).commit();
                SettingsActivity.this.fixPermissions();
                SettingsActivity.this.animateAccordion(linearLayout7, z2);
            }
        });
        linearLayout8.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.156
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                if (miuixSwitch2.isChecked()) {
                    miuixRadioButton.setChecked(true);
                    miuixRadioButton2.setChecked(false);
                    sharedPreferences.edit().putInt(SettingsActivity.KEY_WATERMARK_MODEL_MODE, 0).commit();
                    SettingsActivity.this.fixPermissions();
                }
            }
        });
        linearLayout9.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.157
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                if (miuixSwitch2.isChecked()) {
                    miuixRadioButton.setChecked(false);
                    miuixRadioButton2.setChecked(true);
                    sharedPreferences.edit().putInt(SettingsActivity.KEY_WATERMARK_MODEL_MODE, 1).commit();
                    SettingsActivity.this.fixPermissions();
                    SettingsActivity.this.showCustomModelInputDialog(sharedPreferences, textView8);
                }
            }
        });
        textView8.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.158
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                if (miuixSwitch2.isChecked()) {
                    SettingsActivity.this.playBadgePulseAnimation(textView8);
                    miuixRadioButton.setChecked(false);
                    miuixRadioButton2.setChecked(true);
                    sharedPreferences.edit().putInt(SettingsActivity.KEY_WATERMARK_MODEL_MODE, 1).commit();
                    SettingsActivity.this.fixPermissions();
                    SettingsActivity.this.showCustomModelInputDialog(sharedPreferences, textView8);
                }
            }
        });
        TextView textView9 = new TextView(this);
        textView9.setText(AppStrings.t(this, "VIDEO STABILIZATION"));
        textView9.setTextSize(2, 12.0f);
        textView9.setTypeface(Typeface.DEFAULT_BOLD);
        textView9.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams11.leftMargin = dp(12.0f);
        layoutParams11.bottomMargin = dp(8.0f);
        linearLayout.addView(textView9, layoutParams11);
        final LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setOrientation(0);
        linearLayout10.setGravity(16);
        linearLayout10.setBackground(createInteractiveCardBackground());
        linearLayout10.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout10.setClickable(true);
        linearLayout10.setFocusable(true);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams12.bottomMargin = dp(22.0f);
        linearLayout.addView(linearLayout10, layoutParams12);
        LinearLayout linearLayout11 = new LinearLayout(this);
        linearLayout11.setOrientation(1);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams13.rightMargin = dp(16.0f);
        linearLayout10.addView(linearLayout11, layoutParams13);
        TextView textView10 = new TextView(this);
        textView10.setText(AppStrings.t(this, "Unlock Full ShootSteady"));
        textView10.setTextSize(2, 16.5f);
        textView10.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView10.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout11.addView(textView10);
        TextView textView11 = new TextView(this);
        textView11.setText(AppStrings.t(this, "Enable ShootSteady (SuperEIS) & EIS in 1080p 60fps, 4K 30fps, and 4K 60fps (Video & Pro Video)."));
        textView11.setTextSize(2, 13.0f);
        textView11.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams14.topMargin = dp(4.0f);
        linearLayout11.addView(textView11, layoutParams14);
        TextView textView12 = new TextView(this);
        textView12.setText(AppStrings.t(this, "Using ShootSteady with ultrawide on 1080/60 makes video look like drunk lol"));
        textView12.setTextSize(2, 12.5f);
        textView12.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams15.topMargin = dp(5.0f);
        linearLayout11.addView(textView12, layoutParams15);
        TextView textView13 = new TextView(this);
        textView13.setText(AppStrings.t(this, "Stabilization may not work correctly in pro mode"));
        textView13.setTextSize(2, 12.5f);
        textView13.setTextColor(COLOR_TEXT_WARNING);
        LinearLayout.LayoutParams layoutParams16 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams16.topMargin = dp(4.0f);
        linearLayout11.addView(textView13, layoutParams16);
        final MiuixSwitch miuixSwitch3 = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_UNLOCK_FULL_SHOTSTEADY, false));
        linearLayout10.addView(miuixSwitch3);
        linearLayout10.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.159
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout10);
                boolean z2 = !miuixSwitch3.isChecked();
                miuixSwitch3.setChecked(z2, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_UNLOCK_FULL_SHOTSTEADY, z2).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        TextView textView14 = new TextView(this);
        textView14.setText(AppStrings.t(this, "VIDEO CAPTURE"));
        textView14.setTextSize(2, 12.0f);
        textView14.setTypeface(Typeface.DEFAULT_BOLD);
        textView14.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams17 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams17.leftMargin = dp(12.0f);
        layoutParams17.bottomMargin = dp(8.0f);
        linearLayout.addView(textView14, layoutParams17);
        final LinearLayout linearLayout12 = new LinearLayout(this);
        linearLayout12.setOrientation(0);
        linearLayout12.setGravity(16);
        linearLayout12.setBackground(createInteractiveCardBackground());
        linearLayout12.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout12.setClickable(true);
        linearLayout12.setFocusable(true);
        LinearLayout.LayoutParams layoutParams18 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams18.bottomMargin = dp(22.0f);
        linearLayout.addView(linearLayout12, layoutParams18);
        LinearLayout linearLayout13 = new LinearLayout(this);
        linearLayout13.setOrientation(1);
        LinearLayout.LayoutParams layoutParams19 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams19.rightMargin = dp(16.0f);
        linearLayout12.addView(linearLayout13, layoutParams19);
        TextView textView15 = new TextView(this);
        textView15.setText(AppStrings.t(this, "Turn Off Auto Framerate"));
        textView15.setTextSize(2, 16.5f);
        textView15.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView15.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout13.addView(textView15);
        TextView textView16 = new TextView(this);
        textView16.setText(AppStrings.t(this, "Disables automatic framerate drop in low light or heat, locking constant frame rate (e.g. steady 60 FPS)."));
        textView16.setTextSize(2, 13.0f);
        textView16.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams20 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams20.topMargin = dp(4.0f);
        linearLayout13.addView(textView16, layoutParams20);
        final MiuixSwitch miuixSwitch4 = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_DISABLE_AUTO_FRAMERATE, false));
        linearLayout12.addView(miuixSwitch4);
        linearLayout12.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.160
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout12);
                boolean z2 = !miuixSwitch4.isChecked();
                miuixSwitch4.setChecked(z2, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_DISABLE_AUTO_FRAMERATE, z2).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        TextView textView17 = new TextView(this);
        textView17.setText(AppStrings.t(this, "ZOOMING"));
        textView17.setTextSize(2, 12.0f);
        textView17.setTypeface(Typeface.DEFAULT_BOLD);
        textView17.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams21 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams21.leftMargin = dp(12.0f);
        layoutParams21.bottomMargin = dp(8.0f);
        linearLayout.addView(textView17, layoutParams21);
        final LinearLayout linearLayout14 = new LinearLayout(this);
        linearLayout14.setOrientation(0);
        linearLayout14.setGravity(16);
        linearLayout14.setBackground(createInteractiveCardBackground());
        linearLayout14.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout14.setClickable(true);
        linearLayout14.setFocusable(true);
        LinearLayout.LayoutParams layoutParams22 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams22.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout14, layoutParams22);
        LinearLayout linearLayout15 = new LinearLayout(this);
        linearLayout15.setOrientation(1);
        LinearLayout.LayoutParams layoutParams23 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams23.rightMargin = dp(16.0f);
        linearLayout14.addView(linearLayout15, layoutParams23);
        TextView textView18 = new TextView(this);
        textView18.setText(AppStrings.t(this, "Enhanced zoom buttons"));
        textView18.setTextSize(2, 16.5f);
        textView18.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView18.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout15.addView(textView18);
        TextView textView19 = new TextView(this);
        textView19.setText(AppStrings.t(this, "Replaces the 2x zoom button with 2.5x and adds a dedicated 10x zoom button in Photo and Video modes."));
        textView19.setTextSize(2, 13.0f);
        textView19.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams24 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams24.topMargin = dp(4.0f);
        linearLayout15.addView(textView19, layoutParams24);
        final MiuixSwitch miuixSwitch5 = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ADD_10X_ZOOM_BUTTON, false));
        linearLayout14.addView(miuixSwitch5);
        linearLayout14.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.161
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout14);
                boolean z2 = !miuixSwitch5.isChecked();
                miuixSwitch5.setChecked(z2, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ADD_10X_ZOOM_BUTTON, z2).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        LinearLayout linearLayout16 = new LinearLayout(this);
        linearLayout16.setOrientation(1);
        linearLayout16.setBackground(createMiuixCardDrawable(COLOR_CARD));
        LinearLayout.LayoutParams layoutParams25 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams25.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout16, layoutParams25);
        final LinearLayout linearLayout17 = new LinearLayout(this);
        linearLayout17.setOrientation(0);
        linearLayout17.setGravity(16);
        linearLayout17.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout17.setClickable(true);
        linearLayout17.setFocusable(true);
        linearLayout16.addView(linearLayout17);
        LinearLayout linearLayout18 = new LinearLayout(this);
        linearLayout18.setOrientation(1);
        LinearLayout.LayoutParams layoutParams26 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams26.rightMargin = dp(16.0f);
        linearLayout17.addView(linearLayout18, layoutParams26);
        TextView textView20 = new TextView(this);
        textView20.setText(AppStrings.t(this, "Smooth Zooming"));
        textView20.setTextSize(2, 16.5f);
        textView20.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView20.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout18.addView(textView20);
        TextView textView21 = new TextView(this);
        textView21.setText(AppStrings.t(this, "Smoothly animate preview zoom across all Photo and Video modes."));
        textView21.setTextSize(2, 13.0f);
        textView21.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams27 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams27.topMargin = dp(4.0f);
        linearLayout18.addView(textView21, layoutParams27);
        boolean z2 = sharedPreferences.getBoolean(KEY_SMOOTH_PREVIEW_ZOOM, false);
        final MiuixSwitch miuixSwitch6 = new MiuixSwitch(this, z2);
        linearLayout17.addView(miuixSwitch6);
        final LinearLayout linearLayout19 = new LinearLayout(this);
        linearLayout19.setOrientation(1);
        linearLayout16.addView(linearLayout19);
        View view3 = new View(this);
        view3.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams28 = new LinearLayout.LayoutParams(-1, dp(0.8f));
        layoutParams28.leftMargin = dp(20.0f);
        layoutParams28.rightMargin = dp(20.0f);
        linearLayout19.addView(view3, layoutParams28);
        LinearLayout linearLayout20 = new LinearLayout(this);
        linearLayout20.setOrientation(1);
        linearLayout20.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(20.0f));
        linearLayout19.addView(linearLayout20);
        LinearLayout linearLayout21 = new LinearLayout(this);
        linearLayout21.setOrientation(0);
        linearLayout21.setGravity(16);
        linearLayout20.addView(linearLayout21);
        TextView textView22 = new TextView(this);
        textView22.setText(AppStrings.t(this, "Smooth Zoom Speed"));
        textView22.setTextSize(2, 14.5f);
        textView22.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout21.addView(textView22, new LinearLayout.LayoutParams(0, -2, 1.0f));
        int i2 = sharedPreferences.getInt(KEY_SMOOTH_ZOOM_SPEED_MS, 400);
        if (i2 < 150) {
            i2 = 150;
        }
        if (i2 > 700) {
            i2 = 700;
        }
        final TextView textView23 = new TextView(this);
        textView23.setText(i2 + "ms");
        textView23.setTextSize(2, 15.0f);
        textView23.setTypeface(Typeface.DEFAULT_BOLD);
        textView23.setTextColor(COLOR_COLOROS_BLUE);
        textView23.setBackground(createBadgeBackground());
        textView23.setPadding(dp(12.0f), dp(5.0f), dp(12.0f), dp(5.0f));
        attachPressScaleAnimation(textView23);
        linearLayout21.addView(textView23);
        final SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(550);
        seekBar.setProgress(i2 - 150);
        applyColorOsSeekBarStyling(seekBar);
        LinearLayout.LayoutParams layoutParams29 = new LinearLayout.LayoutParams(-1, dp(32.0f));
        layoutParams29.topMargin = dp(12.0f);
        linearLayout20.addView(seekBar, layoutParams29);
        textView23.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.162
            @Override // android.view.View.OnClickListener
            public void onClick(View view4) {
                SettingsActivity.this.playBadgePulseAnimation(textView23);
                SettingsActivity.this.showSmoothZoomSpeedInputDialog(sharedPreferences, seekBar, textView23);
            }
        });
        seekBar.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.SettingsActivity.163
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view4, MotionEvent motionEvent) {
                if (view4.isEnabled() && view4.getParent() != null) {
                    view4.getParent().requestDisallowInterceptTouchEvent(true);
                }
                return false;
            }
        });
        LinearLayout linearLayout22 = new LinearLayout(this);
        linearLayout22.setOrientation(0);
        LinearLayout.LayoutParams layoutParams30 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams30.topMargin = dp(4.0f);
        linearLayout20.addView(linearLayout22, layoutParams30);
        TextView textView24 = new TextView(this);
        textView24.setText(AppStrings.t(this, "150ms (Fast)"));
        textView24.setTextSize(2, 12.0f);
        textView24.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout22.addView(textView24, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView25 = new TextView(this);
        textView25.setText(AppStrings.t(this, "400ms (Default)"));
        textView25.setTextSize(2, 12.0f);
        textView25.setGravity(1);
        textView25.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout22.addView(textView25, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView26 = new TextView(this);
        textView26.setText(AppStrings.t(this, "700ms (Slow)"));
        textView26.setTextSize(2, 12.0f);
        textView26.setGravity(8388613);
        textView26.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout22.addView(textView26, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout19.setVisibility(z2 ? 0 : VIEW_SEARCH_BAR);
        linearLayout17.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.164
            @Override // android.view.View.OnClickListener
            public void onClick(View view4) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout17);
                boolean z3 = !miuixSwitch6.isChecked();
                miuixSwitch6.setChecked(z3, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_SMOOTH_PREVIEW_ZOOM, z3).commit();
                SettingsActivity.this.fixPermissions();
                SettingsActivity.this.animateAccordion(linearLayout19, z3);
            }
        });
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.SettingsActivity.165
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i3, boolean z3) {
                int i4 = i3 + 150;
                textView23.setText(i4 + "ms");
                if (z3) {
                    sharedPreferences.edit().putInt(SettingsActivity.KEY_SMOOTH_ZOOM_SPEED_MS, i4).commit();
                    SettingsActivity.this.fixPermissions();
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
                SettingsActivity.this.playBadgePulseAnimation(textView23);
                Drawable thumb = seekBar2.getThumb();
                if (thumb instanceof ColorOsDotThumbDrawable) {
                    ((ColorOsDotThumbDrawable) thumb).setRaised(true);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
                SettingsActivity.this.playBadgePulseAnimation(textView23);
                Drawable thumb = seekBar2.getThumb();
                if (thumb instanceof ColorOsDotThumbDrawable) {
                    ((ColorOsDotThumbDrawable) thumb).setRaised(false);
                }
                sharedPreferences.edit().putInt(SettingsActivity.KEY_SMOOTH_ZOOM_SPEED_MS, seekBar2.getProgress() + 150).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        LinearLayout linearLayout23 = new LinearLayout(this);
        linearLayout23.setOrientation(1);
        linearLayout23.setBackground(createMiuixCardDrawable(COLOR_CARD));
        LinearLayout.LayoutParams layoutParams31 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams31.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout23, layoutParams31);
        final LinearLayout linearLayout24 = new LinearLayout(this);
        linearLayout24.setOrientation(0);
        linearLayout24.setGravity(16);
        linearLayout24.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout24.setClickable(true);
        linearLayout24.setFocusable(true);
        linearLayout23.addView(linearLayout24);
        LinearLayout linearLayout25 = new LinearLayout(this);
        linearLayout25.setOrientation(1);
        LinearLayout.LayoutParams layoutParams32 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams32.rightMargin = dp(16.0f);
        linearLayout24.addView(linearLayout25, layoutParams32);
        TextView textView27 = new TextView(this);
        textView27.setText(AppStrings.t(this, "Adjust Maximum Photo Zoom"));
        textView27.setTextSize(2, 16.5f);
        textView27.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView27.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout25.addView(textView27);
        TextView textView28 = new TextView(this);
        textView28.setText(AppStrings.t(this, "Override default 100x maximum zoom in Photo mode (10x – 200x)."));
        textView28.setTextSize(2, 13.0f);
        textView28.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams33 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams33.topMargin = dp(4.0f);
        linearLayout25.addView(textView28, layoutParams33);
        boolean z3 = sharedPreferences.getBoolean(KEY_ENABLE_CUSTOM_PHOTO_ZOOM, false);
        final MiuixSwitch miuixSwitch7 = new MiuixSwitch(this, z3);
        linearLayout24.addView(miuixSwitch7);
        final LinearLayout linearLayout26 = new LinearLayout(this);
        linearLayout26.setOrientation(1);
        linearLayout23.addView(linearLayout26);
        View view4 = new View(this);
        view4.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams34 = new LinearLayout.LayoutParams(-1, dp(0.8f));
        layoutParams34.leftMargin = dp(20.0f);
        layoutParams34.rightMargin = dp(20.0f);
        linearLayout26.addView(view4, layoutParams34);
        LinearLayout linearLayout27 = new LinearLayout(this);
        linearLayout27.setOrientation(1);
        linearLayout27.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(20.0f));
        linearLayout26.addView(linearLayout27);
        LinearLayout linearLayout28 = new LinearLayout(this);
        linearLayout28.setOrientation(0);
        linearLayout28.setGravity(16);
        linearLayout27.addView(linearLayout28);
        TextView textView29 = new TextView(this);
        textView29.setText(AppStrings.t(this, "Maximum Photo Zoom"));
        textView29.setTextSize(2, 14.5f);
        textView29.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout28.addView(textView29, new LinearLayout.LayoutParams(0, -2, 1.0f));
        int i3 = sharedPreferences.getInt(KEY_MAX_PHOTO_ZOOM, 100);
        if (i3 < 10) {
            i3 = 10;
        }
        if (i3 > 200) {
            i3 = 200;
        }
        final TextView textView30 = new TextView(this);
        textView30.setText(i3 + "x");
        textView30.setTextSize(2, 15.0f);
        textView30.setTypeface(Typeface.DEFAULT_BOLD);
        textView30.setTextColor(COLOR_COLOROS_BLUE);
        textView30.setBackground(createBadgeBackground());
        textView30.setPadding(dp(12.0f), dp(5.0f), dp(12.0f), dp(5.0f));
        attachPressScaleAnimation(textView30);
        linearLayout28.addView(textView30);
        final SeekBar seekBar2 = new SeekBar(this);
        seekBar2.setMax(190);
        seekBar2.setProgress(i3 - 10);
        applyColorOsSeekBarStyling(seekBar2);
        LinearLayout.LayoutParams layoutParams35 = new LinearLayout.LayoutParams(-1, dp(32.0f));
        layoutParams35.topMargin = dp(12.0f);
        linearLayout27.addView(seekBar2, layoutParams35);
        seekBar2.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.SettingsActivity.166
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view5, MotionEvent motionEvent) {
                if (view5.isEnabled() && view5.getParent() != null) {
                    view5.getParent().requestDisallowInterceptTouchEvent(true);
                }
                return false;
            }
        });
        LinearLayout linearLayout29 = new LinearLayout(this);
        linearLayout29.setOrientation(0);
        LinearLayout.LayoutParams layoutParams36 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams36.topMargin = dp(4.0f);
        linearLayout27.addView(linearLayout29, layoutParams36);
        TextView textView31 = new TextView(this);
        textView31.setText("10x");
        textView31.setTextSize(2, 12.0f);
        textView31.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout29.addView(textView31, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView32 = new TextView(this);
        textView32.setText(AppStrings.t(this, "100x (Original)"));
        textView32.setTextSize(2, 12.0f);
        textView32.setGravity(1);
        textView32.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout29.addView(textView32, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView33 = new TextView(this);
        textView33.setText("200x");
        textView33.setTextSize(2, 12.0f);
        textView33.setGravity(8388613);
        textView33.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout29.addView(textView33, new LinearLayout.LayoutParams(0, -2, 1.0f));
        textView30.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.167
            @Override // android.view.View.OnClickListener
            public void onClick(View view5) {
                if (miuixSwitch7.isChecked()) {
                    SettingsActivity.this.showZoomInputDialog(AppStrings.t(SettingsActivity.this, "Maximum Photo Zoom"), SettingsActivity.KEY_MAX_PHOTO_ZOOM, 10, 200, sharedPreferences, seekBar2, textView30);
                }
            }
        });
        linearLayout26.setVisibility(z3 ? 0 : VIEW_SEARCH_BAR);
        linearLayout24.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.168
            @Override // android.view.View.OnClickListener
            public void onClick(View view5) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout24);
                boolean z4 = !miuixSwitch7.isChecked();
                miuixSwitch7.setChecked(z4, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_CUSTOM_PHOTO_ZOOM, z4).commit();
                SettingsActivity.this.fixPermissions();
                SettingsActivity.this.animateAccordion(linearLayout26, z4);
            }
        });
        seekBar2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.SettingsActivity.169
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar3, int i4, boolean z4) {
                int i5 = i4 + 10;
                textView30.setText(i5 + "x");
                if (z4) {
                    sharedPreferences.edit().putInt(SettingsActivity.KEY_MAX_PHOTO_ZOOM, i5).commit();
                    SettingsActivity.this.fixPermissions();
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar3) {
                SettingsActivity.this.playBadgePulseAnimation(textView30);
                Drawable thumb = seekBar3.getThumb();
                if (thumb instanceof ColorOsDotThumbDrawable) {
                    ((ColorOsDotThumbDrawable) thumb).setRaised(true);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar3) {
                SettingsActivity.this.playBadgePulseAnimation(textView30);
                Drawable thumb = seekBar3.getThumb();
                if (thumb instanceof ColorOsDotThumbDrawable) {
                    ((ColorOsDotThumbDrawable) thumb).setRaised(false);
                }
                sharedPreferences.edit().putInt(SettingsActivity.KEY_MAX_PHOTO_ZOOM, seekBar3.getProgress() + 10).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        LinearLayout linearLayout30 = new LinearLayout(this);
        linearLayout30.setOrientation(1);
        linearLayout30.setBackground(createMiuixCardDrawable(COLOR_CARD));
        LinearLayout.LayoutParams layoutParams37 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams37.bottomMargin = dp(28.0f);
        linearLayout.addView(linearLayout30, layoutParams37);
        final LinearLayout linearLayout31 = new LinearLayout(this);
        linearLayout31.setOrientation(0);
        linearLayout31.setGravity(16);
        linearLayout31.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout31.setClickable(true);
        linearLayout31.setFocusable(true);
        linearLayout30.addView(linearLayout31);
        LinearLayout linearLayout32 = new LinearLayout(this);
        linearLayout32.setOrientation(1);
        LinearLayout.LayoutParams layoutParams38 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams38.rightMargin = dp(16.0f);
        linearLayout31.addView(linearLayout32, layoutParams38);
        TextView textView34 = new TextView(this);
        textView34.setText(AppStrings.t(this, "Adjust Maximum Video Zoom"));
        textView34.setTextSize(2, 16.5f);
        textView34.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView34.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout32.addView(textView34);
        TextView textView35 = new TextView(this);
        textView35.setText(AppStrings.t(this, "Override default 15x maximum zoom in Video mode (15x – 125x)."));
        textView35.setTextSize(2, 13.0f);
        textView35.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams39 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams39.topMargin = dp(4.0f);
        linearLayout32.addView(textView35, layoutParams39);
        boolean z4 = sharedPreferences.getBoolean(KEY_ENABLE_CUSTOM_VIDEO_ZOOM, false);
        final MiuixSwitch miuixSwitch8 = new MiuixSwitch(this, z4);
        linearLayout31.addView(miuixSwitch8);
        final LinearLayout linearLayout33 = new LinearLayout(this);
        linearLayout33.setOrientation(1);
        linearLayout30.addView(linearLayout33);
        View view5 = new View(this);
        view5.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams layoutParams40 = new LinearLayout.LayoutParams(-1, dp(0.8f));
        layoutParams40.leftMargin = dp(20.0f);
        layoutParams40.rightMargin = dp(20.0f);
        linearLayout33.addView(view5, layoutParams40);
        LinearLayout linearLayout34 = new LinearLayout(this);
        linearLayout34.setOrientation(1);
        linearLayout34.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(20.0f));
        linearLayout33.addView(linearLayout34);
        LinearLayout linearLayout35 = new LinearLayout(this);
        linearLayout35.setOrientation(0);
        linearLayout35.setGravity(16);
        linearLayout34.addView(linearLayout35);
        TextView textView36 = new TextView(this);
        textView36.setText(AppStrings.t(this, "Maximum Video Zoom"));
        textView36.setTextSize(2, 14.5f);
        textView36.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout35.addView(textView36, new LinearLayout.LayoutParams(0, -2, 1.0f));
        int i4 = sharedPreferences.getInt(KEY_MAX_VIDEO_ZOOM, 15);
        if (i4 < 15) {
            i4 = 15;
        }
        if (i4 > 125) {
            i4 = 125;
        }
        final TextView textView37 = new TextView(this);
        textView37.setText(i4 + "x");
        textView37.setTextSize(2, 15.0f);
        textView37.setTypeface(Typeface.DEFAULT_BOLD);
        textView37.setTextColor(COLOR_COLOROS_BLUE);
        textView37.setBackground(createBadgeBackground());
        textView37.setPadding(dp(12.0f), dp(5.0f), dp(12.0f), dp(5.0f));
        attachPressScaleAnimation(textView37);
        linearLayout35.addView(textView37);
        final SeekBar seekBar3 = new SeekBar(this);
        seekBar3.setMax(110);
        seekBar3.setProgress(i4 - 15);
        applyColorOsSeekBarStyling(seekBar3);
        LinearLayout.LayoutParams layoutParams41 = new LinearLayout.LayoutParams(-1, dp(32.0f));
        layoutParams41.topMargin = dp(12.0f);
        linearLayout34.addView(seekBar3, layoutParams41);
        seekBar3.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.SettingsActivity.170
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view6, MotionEvent motionEvent) {
                if (view6.isEnabled() && view6.getParent() != null) {
                    view6.getParent().requestDisallowInterceptTouchEvent(true);
                }
                return false;
            }
        });
        LinearLayout linearLayout36 = new LinearLayout(this);
        linearLayout36.setOrientation(0);
        LinearLayout.LayoutParams layoutParams42 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams42.topMargin = dp(4.0f);
        linearLayout34.addView(linearLayout36, layoutParams42);
        TextView textView38 = new TextView(this);
        textView38.setText(AppStrings.t(this, "15x (Original)"));
        textView38.setTextSize(2, 12.0f);
        textView38.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout36.addView(textView38, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView39 = new TextView(this);
        textView39.setText("125x");
        textView39.setTextSize(2, 12.0f);
        textView39.setGravity(8388613);
        textView39.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout36.addView(textView39, new LinearLayout.LayoutParams(0, -2, 1.0f));
        textView37.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.171
            @Override // android.view.View.OnClickListener
            public void onClick(View view6) {
                if (miuixSwitch8.isChecked()) {
                    SettingsActivity.this.showZoomInputDialog(AppStrings.t(SettingsActivity.this, "Maximum Video Zoom"), SettingsActivity.KEY_MAX_VIDEO_ZOOM, 15, 125, sharedPreferences, seekBar3, textView37);
                }
            }
        });
        linearLayout33.setVisibility(z4 ? 0 : VIEW_SEARCH_BAR);
        linearLayout31.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.172
            @Override // android.view.View.OnClickListener
            public void onClick(View view6) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout31);
                boolean z5 = !miuixSwitch8.isChecked();
                miuixSwitch8.setChecked(z5, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_CUSTOM_VIDEO_ZOOM, z5).commit();
                SettingsActivity.this.fixPermissions();
                SettingsActivity.this.animateAccordion(linearLayout33, z5);
            }
        });
        seekBar3.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.SettingsActivity.173
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar4, int i5, boolean z5) {
                int i6 = i5 + 15;
                textView37.setText(i6 + "x");
                if (z5) {
                    sharedPreferences.edit().putInt(SettingsActivity.KEY_MAX_VIDEO_ZOOM, i6).commit();
                    SettingsActivity.this.fixPermissions();
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar4) {
                SettingsActivity.this.playBadgePulseAnimation(textView37);
                Drawable thumb = seekBar4.getThumb();
                if (thumb instanceof ColorOsDotThumbDrawable) {
                    ((ColorOsDotThumbDrawable) thumb).setRaised(true);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar4) {
                SettingsActivity.this.playBadgePulseAnimation(textView37);
                Drawable thumb = seekBar4.getThumb();
                if (thumb instanceof ColorOsDotThumbDrawable) {
                    ((ColorOsDotThumbDrawable) thumb).setRaised(false);
                }
                sharedPreferences.edit().putInt(SettingsActivity.KEY_MAX_VIDEO_ZOOM, seekBar4.getProgress() + 15).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        TextView textView40 = new TextView(this);
        textView40.setText(AppStrings.t(this, "CAMERA RECOVERY & WATCHDOG"));
        textView40.setTextSize(2, 12.0f);
        textView40.setTypeface(Typeface.DEFAULT_BOLD);
        textView40.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams43 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams43.leftMargin = dp(12.0f);
        layoutParams43.bottomMargin = dp(8.0f);
        linearLayout.addView(textView40, layoutParams43);
        LinearLayout linearLayout37 = new LinearLayout(this);
        linearLayout37.setOrientation(1);
        linearLayout37.setBackground(createMiuixCardDrawable(COLOR_CARD));
        linearLayout37.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        LinearLayout.LayoutParams layoutParams44 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams44.bottomMargin = dp(14.0f);
        linearLayout.addView(linearLayout37, layoutParams44);
        LinearLayout linearLayout38 = new LinearLayout(this);
        linearLayout38.setOrientation(0);
        linearLayout38.setGravity(16);
        linearLayout37.addView(linearLayout38);
        TextView textView41 = new TextView(this);
        textView41.setText(AppStrings.t(this, "Auto Stuck Detect"));
        textView41.setTextSize(2, 16.5f);
        textView41.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView41.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout38.addView(textView41, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView42 = new TextView(this);
        textView42.setText(AppStrings.t(this, "ACTIVE"));
        textView42.setTextSize(2, 11.5f);
        textView42.setTypeface(Typeface.DEFAULT_BOLD);
        textView42.setTextColor(COLOR_COLOROS_BLUE);
        textView42.setBackground(createBadgeBackground());
        textView42.setIncludeFontPadding(false);
        textView42.setGravity(17);
        textView42.setPadding(dp(10.0f), dp(2.0f), dp(10.0f), dp(4.5f));
        linearLayout38.addView(textView42);
        TextView textView43 = new TextView(this);
        textView43.setText(AppStrings.t(this, "Continuous real-time background watchdog detects camera crashes, preview freezes, and launch errors, automatically running the unstuck routine."));
        textView43.setTextSize(2, 13.0f);
        textView43.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams45 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams45.topMargin = dp(6.0f);
        linearLayout37.addView(textView43, layoutParams45);
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Restart Camera Scope"), 1, 24.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams46 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams46.topMargin = dp(6.0f);
        layoutParams46.bottomMargin = dp(12.0f);
        linearLayout.addView(colorOsPillButton, layoutParams46);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.174
            @Override // android.view.View.OnClickListener
            public void onClick(View view6) {
                SettingsActivity.this.restartCameraScope();
            }
        });
        ColorOsPillButton colorOsPillButton2 = new ColorOsPillButton(this, AppStrings.t(this, "Unstuck (if the camera got bugged)"), 3, 24.0f);
        colorOsPillButton2.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams47 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams47.topMargin = dp(0.0f);
        layoutParams47.bottomMargin = dp(28.0f);
        linearLayout.addView(colorOsPillButton2, layoutParams47);
        colorOsPillButton2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.175
            @Override // android.view.View.OnClickListener
            public void onClick(View view6) {
                SettingsActivity.this.unstickCamera();
            }
        });
    }

    private void addShortActiveFeatureRow(LinearLayout linearLayout, String str, String str2, boolean z) {
        if (z) {
            linearLayout.addView(createDivider());
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(20.0f), dp(14.0f), dp(20.0f), dp(14.0f));
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout2.addView(linearLayout3);
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, str));
        textView.setTextSize(2, 15.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "ACTIVE"));
        textView2.setTextSize(2, 11.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setTextColor(COLOR_COLOROS_BLUE);
        textView2.setBackground(createBadgeBackground());
        textView2.setPadding(dp(9.0f), dp(2.5f), dp(9.0f), dp(2.5f));
        linearLayout3.addView(textView2);
        if (str2 != null && !str2.isEmpty()) {
            TextView textView3 = new TextView(this);
            textView3.setText(AppStrings.t(this, str2));
            textView3.setTextSize(2, 12.5f);
            textView3.setTextColor(COLOR_TEXT_SECONDARY);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(3.0f);
            linearLayout2.addView(textView3, layoutParams);
        }
    }

    private void buildBrightnessSection(LinearLayout linearLayout, final SharedPreferences sharedPreferences) {
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "SETTINGS"));
        textView.setTextSize(2, 12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView, layoutParams);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClickable(true);
        linearLayout2.setFocusable(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(22.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams3);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Auto Brightness Fix"));
        textView2.setTextSize(2, 16.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Adapts Xiaomi 15T Pro light sensors to the ColorOS ambience engine."));
        textView3.setTextSize(2, 13.0f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(4.0f);
        linearLayout3.addView(textView3, layoutParams4);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ENABLE_AUTO_BRIGHTNESS_FIX, false));
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.176
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                boolean z = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_AUTO_BRIGHTNESS_FIX, z).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        TextView textView4 = new TextView(this);
        textView4.setText(AppStrings.t(this, "ALWAYS ACTIVE FEATURES"));
        textView4.setTextSize(2, 12.0f);
        textView4.setTypeface(Typeface.DEFAULT_BOLD);
        textView4.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.leftMargin = dp(12.0f);
        layoutParams5.bottomMargin = dp(8.0f);
        linearLayout.addView(textView4, layoutParams5);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setBackground(createMiuixCardDrawable(COLOR_CARD));
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.bottomMargin = dp(24.0f);
        linearLayout.addView(linearLayout4, layoutParams6);
        addShortActiveFeatureRow(linearLayout4, "Dual-ALS Sensor Fusion", "Combines front RGBC and rear ambient light sensors.", false);
        addShortActiveFeatureRow(linearLayout4, "OLED Screen Glow Subtraction", "Removes display light leakage in dark rooms.", true);
        addShortActiveFeatureRow(linearLayout4, "Dark Room Brightness Floor", "Keeps minimum auto-brightness comfortable in the dark.", true);
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Restart Required Scopes (Reboot)"), 1, 24.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams7.topMargin = dp(12.0f);
        layoutParams7.bottomMargin = dp(16.0f);
        linearLayout.addView(colorOsPillButton, layoutParams7);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.177
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.confirmAndRebootScope(AppStrings.t(SettingsActivity.this, "Auto Brightness Fix"));
            }
        });
    }

    private void buildActionButtonSection(LinearLayout linearLayout, final SharedPreferences sharedPreferences) {
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "SETTINGS"));
        textView.setTextSize(2, 12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView, layoutParams);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClickable(true);
        linearLayout2.setFocusable(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams3);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Enable power button as action button"));
        textView2.setTextSize(2, 16.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Switches Action Button functionality to Power Button (Hold)."));
        textView3.setTextSize(2, 13.0f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(4.0f);
        linearLayout3.addView(textView3, layoutParams4);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ENABLE_ACTION_BUTTON, false));
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.178
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                boolean z = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_ACTION_BUTTON, z).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        TextView textView4 = new TextView(this);
        textView4.setText(AppStrings.t(this, "You can easily turn off the Action Button by selecting its behavior to nothing in the settings, but I still have added the toggle, whatever."));
        textView4.setTextSize(2, 13.0f);
        textView4.setTextColor(COLOR_TEXT_SECONDARY);
        textView4.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.leftMargin = dp(12.0f);
        layoutParams5.rightMargin = dp(12.0f);
        layoutParams5.bottomMargin = dp(14.0f);
        linearLayout.addView(textView4, layoutParams5);
        try {
            InputStream inputStreamOpen = getAssets().open("action_button_guide.png");
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
            inputStreamOpen.close();
            if (bitmapDecodeStream != null) {
                LinearLayout linearLayout4 = new LinearLayout(this);
                linearLayout4.setOrientation(1);
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor(COLOR_CARD);
                gradientDrawable.setCornerRadius(dp(20.0f));
                gradientDrawable.setStroke(dp(1.0f), COLOR_DIVIDER);
                linearLayout4.setBackground(gradientDrawable);
                linearLayout4.setPadding(dp(12.0f), dp(12.0f), dp(12.0f), dp(12.0f));
                LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams6.bottomMargin = dp(22.0f);
                linearLayout.addView(linearLayout4, layoutParams6);
                FrameLayout frameLayout = new FrameLayout(this) { // from class: dev.openklimt.SettingsActivity.179
                    private final Path clipPath = new Path();
                    private final RectF rect = new RectF();
                    private final Paint vignettePaint = new Paint(1);

                    @Override // android.view.ViewGroup, android.view.View
                    protected void dispatchDraw(Canvas canvas) {
                        int iSave = canvas.save();
                        this.rect.set(0.0f, 0.0f, getWidth(), getHeight());
                        this.clipPath.reset();
                        float fDp = SettingsActivity.this.dp(14.0f);
                        this.clipPath.addRoundRect(this.rect, fDp, fDp, Path.Direction.CW);
                        canvas.clipPath(this.clipPath);
                        super.dispatchDraw(canvas);
                        this.vignettePaint.setStyle(Paint.Style.STROKE);
                        this.vignettePaint.setStrokeWidth(SettingsActivity.this.dp(1.2f));
                        this.vignettePaint.setColor(Color.parseColor("#26FFFFFF"));
                        canvas.drawRoundRect(this.rect, fDp, fDp, this.vignettePaint);
                        canvas.restoreToCount(iSave);
                    }
                };
                frameLayout.setWillNotDraw(false);
                linearLayout4.addView(frameLayout, new LinearLayout.LayoutParams(-1, -2));
                ImageView imageView = new ImageView(this);
                imageView.setImageBitmap(bitmapDecodeStream);
                imageView.setAdjustViewBounds(true);
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -2));
            }
        } catch (Throwable th) {
        }
        TextView textView5 = new TextView(this);
        textView5.setText(AppStrings.t(this, "How it works:\n• You hold a power button for 5 seconds — Power Menu opens.\n• Double press and hold — Action starts."));
        textView5.setTextSize(2, 13.0f);
        textView5.setTextColor(COLOR_TEXT_SECONDARY);
        textView5.setLineSpacing(dp(3.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams7.leftMargin = dp(12.0f);
        layoutParams7.rightMargin = dp(12.0f);
        layoutParams7.bottomMargin = dp(16.0f);
        linearLayout.addView(textView5, layoutParams7);
        final LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        linearLayout5.setBackground(createInteractiveCardBackground());
        linearLayout5.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout5.setClickable(true);
        linearLayout5.setFocusable(true);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.bottomMargin = dp(22.0f);
        linearLayout.addView(linearLayout5, layoutParams8);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams9.rightMargin = dp(16.0f);
        linearLayout5.addView(linearLayout6, layoutParams9);
        TextView textView6 = new TextView(this);
        textView6.setText(AppStrings.t(this, "Breeno AI"));
        textView6.setTextSize(2, 16.5f);
        textView6.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView6.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout6.addView(textView6);
        TextView textView7 = new TextView(this);
        textView7.setText(AppStrings.t(this, "Enable Breeno AI with Action Button, activates on holding power button for one second."));
        textView7.setTextSize(2, 13.0f);
        textView7.setTextColor(COLOR_TEXT_SECONDARY);
        textView7.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams10.topMargin = dp(4.0f);
        linearLayout6.addView(textView7, layoutParams10);
        final MiuixSwitch miuixSwitch2 = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ENABLE_BREENO_AI, false));
        linearLayout5.addView(miuixSwitch2);
        linearLayout5.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.180
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout5);
                boolean z = !miuixSwitch2.isChecked();
                miuixSwitch2.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_BREENO_AI, z).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        boolean z = !this.mIsKlimtDevice;
        final LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(0);
        linearLayout7.setGravity(16);
        linearLayout7.setBackground(createInteractiveCardBackground());
        linearLayout7.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout7.setClickable(!z);
        linearLayout7.setFocusable(!z);
        linearLayout7.setEnabled(!z);
        if (z) {
            linearLayout7.setAlpha(0.42f);
            linearLayout7.setTag(2131427413, Boolean.TRUE);
        }
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams11.bottomMargin = dp(22.0f);
        linearLayout.addView(linearLayout7, layoutParams11);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(1);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams12.rightMargin = dp(16.0f);
        linearLayout7.addView(linearLayout8, layoutParams12);
        TextView textView8 = new TextView(this);
        textView8.setText(AppStrings.t(this, "Improve start vibration"));
        textView8.setTextSize(2, 16.5f);
        textView8.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView8.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout8.addView(textView8);
        TextView textView9 = new TextView(this);
        textView9.setText(AppStrings.t(this, "Plays three crisp, strong linear-motor thuds when an Action Button shortcut starts."));
        textView9.setTextSize(2, 13.0f);
        textView9.setTextColor(COLOR_TEXT_SECONDARY);
        textView9.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams13.topMargin = dp(4.0f);
        linearLayout8.addView(textView9, layoutParams13);
        if (z) {
            TextView textView10 = new TextView(this);
            textView10.setText(AppStrings.t(this, "Only available for Xiaomi 15T Pro"));
            textView10.setTextSize(2, 12.0f);
            textView10.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView10.setTextColor(COLOR_TEXT_WARNING);
            LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams14.topMargin = dp(4.0f);
            linearLayout8.addView(textView10, layoutParams14);
        }
        final MiuixSwitch miuixSwitch3 = new MiuixSwitch(this, !z && sharedPreferences.getBoolean(KEY_IMPROVE_ACTION_VIBRATION, false));
        miuixSwitch3.setEnabled(!z);
        miuixSwitch3.setClickable(!z);
        linearLayout7.addView(miuixSwitch3);
        if (!z) {
            linearLayout7.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.181
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout7);
                    boolean z2 = !miuixSwitch3.isChecked();
                    miuixSwitch3.setChecked(z2, true);
                    sharedPreferences.edit().putBoolean(SettingsActivity.KEY_IMPROVE_ACTION_VIBRATION, z2).commit();
                    SettingsActivity.this.fixPermissions();
                }
            });
        }
        TextView textView11 = new TextView(this);
        textView11.setText(AppStrings.t(this, "ALWAYS ACTIVE FEATURES"));
        textView11.setTextSize(2, 12.0f);
        textView11.setTypeface(Typeface.DEFAULT_BOLD);
        textView11.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams15.leftMargin = dp(12.0f);
        layoutParams15.bottomMargin = dp(8.0f);
        linearLayout.addView(textView11, layoutParams15);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        linearLayout9.setBackground(createMiuixCardDrawable(COLOR_CARD));
        LinearLayout.LayoutParams layoutParams16 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams16.bottomMargin = dp(24.0f);
        linearLayout.addView(linearLayout9, layoutParams16);
        addShortActiveFeatureRow(linearLayout9, "Unlock Action Button Settings", "Enables Action Button menu in ColorOS Settings.", false);
        addShortActiveFeatureRow(linearLayout9, "Power Hold Remapping", "Triggers your chosen Action Button shortcut on hold.", true);
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Restart Required Scopes (Reboot)"), 1, 24.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams17 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams17.topMargin = dp(12.0f);
        layoutParams17.bottomMargin = dp(16.0f);
        linearLayout.addView(colorOsPillButton, layoutParams17);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.182
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.confirmAndRebootScope("Action button");
            }
        });
    }

    private void buildAudioSection(LinearLayout linearLayout, final SharedPreferences sharedPreferences) {
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "SETTINGS"));
        textView.setTextSize(2, 12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView, layoutParams);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClickable(true);
        linearLayout2.setFocusable(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams3);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Fix OReality Sound Effects"));
        textView2.setTextSize(2, 16.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Unlocks Sound Effects selector and restores OReality mode cards by separating Spatial Audio from combined effect mode."));
        textView3.setTextSize(2, 13.0f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(4.0f);
        linearLayout3.addView(textView3, layoutParams4);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ENABLE_OREALITY_FIX, false));
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.183
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                boolean z = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_OREALITY_FIX, z).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        TextView textView4 = new TextView(this);
        textView4.setText(AppStrings.t(this, "After enabling, open Sound Effects and select OReality to edit Smart, Realistic, Fidelity, and Custom EQ modes."));
        textView4.setTextSize(2, 13.0f);
        textView4.setTextColor(COLOR_TEXT_SECONDARY);
        textView4.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.leftMargin = dp(12.0f);
        layoutParams5.rightMargin = dp(12.0f);
        layoutParams5.bottomMargin = dp(14.0f);
        linearLayout.addView(textView4, layoutParams5);
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Open Sound Effects Settings"), 1, 24.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.topMargin = dp(12.0f);
        layoutParams6.bottomMargin = dp(16.0f);
        linearLayout.addView(colorOsPillButton, layoutParams6);
        colorOsPillButton.setOnClickListener(new AnonymousClass184());
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$184, reason: invalid class name */
    class AnonymousClass184 implements View.OnClickListener {
        AnonymousClass184() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            try {
                Intent intent = new Intent("oplus.intent.action.settings.SOUND_EFFECTS_MAIN");
                intent.setPackage("com.android.settings");
                SettingsActivity.this.startActivity(intent);
            } catch (Throwable th) {
                new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.184.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (Runtime.getRuntime().exec(new String[]{"su", "-c", "am start -a oplus.intent.action.settings.SOUND_EFFECTS_MAIN"}).waitFor() == 0) {
                                return;
                            }
                        } catch (Throwable th2) {
                        }
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.184.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    SettingsActivity.this.startActivity(new Intent("android.settings.SOUND_SETTINGS"));
                                } catch (Throwable th3) {
                                    Toast.makeText(SettingsActivity.this, "Failed: " + th3.getMessage(), 0).show();
                                }
                            }
                        });
                    }
                }).start();
            }
        }
    }

    private void buildSearchBarSection(LinearLayout linearLayout, final SharedPreferences sharedPreferences) {
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "SETTINGS"));
        textView.setTextSize(2, 12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView, layoutParams);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClickable(true);
        linearLayout2.setFocusable(true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams3);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, "Enable custom search bar"));
        textView2.setTextSize(2, 16.5f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView2);
        TextView textView3 = new TextView(this);
        textView3.setText(AppStrings.t(this, "Overrides the Google Search widget background color and transparency in Launcher."));
        textView3.setTextSize(2, 13.0f);
        textView3.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(4.0f);
        linearLayout3.addView(textView3, layoutParams4);
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_ENABLE_SEARCH_BAR_STYLE, false));
        linearLayout2.addView(miuixSwitch);
        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.185
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                boolean z = !miuixSwitch.isChecked();
                miuixSwitch.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_ENABLE_SEARCH_BAR_STYLE, z).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        final LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setBackground(createInteractiveCardBackground());
        linearLayout4.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout4.setClickable(true);
        linearLayout4.setFocusable(true);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout4, layoutParams5);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams6.rightMargin = dp(16.0f);
        linearLayout4.addView(linearLayout5, layoutParams6);
        TextView textView4 = new TextView(this);
        textView4.setText(AppStrings.t(this, "Monochrome white icons"));
        textView4.setTextSize(2, 16.5f);
        textView4.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView4.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout5.addView(textView4);
        TextView textView5 = new TextView(this);
        textView5.setText(AppStrings.t(this, "Tints the Google G logo, mic, and Lens icons white to match a black/monochrome setup."));
        textView5.setTextSize(2, 13.0f);
        textView5.setTextColor(COLOR_TEXT_SECONDARY);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams7.topMargin = dp(4.0f);
        linearLayout5.addView(textView5, layoutParams7);
        final MiuixSwitch miuixSwitch2 = new MiuixSwitch(this, sharedPreferences.getBoolean(KEY_SEARCH_BAR_MONO_ICONS, false));
        linearLayout4.addView(miuixSwitch2);
        linearLayout4.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.186
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout4);
                boolean z = !miuixSwitch2.isChecked();
                miuixSwitch2.setChecked(z, true);
                sharedPreferences.edit().putBoolean(SettingsActivity.KEY_SEARCH_BAR_MONO_ICONS, z).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setBackground(createInteractiveCardBackground());
        linearLayout6.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout6, layoutParams8);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(0);
        linearLayout7.setGravity(16);
        linearLayout6.addView(linearLayout7, new LinearLayout.LayoutParams(-1, -2));
        TextView textView6 = new TextView(this);
        textView6.setText(AppStrings.t(this, "Background color"));
        textView6.setTextSize(2, 16.5f);
        textView6.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView6.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout7.addView(textView6, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView textView7 = new TextView(this);
        textView7.setText(sharedPreferences.getString(KEY_SEARCH_BAR_COLOR, "#000000"));
        textView7.setTextSize(2, 13.5f);
        textView7.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout7.addView(textView7);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(0);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams9.topMargin = dp(14.0f);
        linearLayout6.addView(linearLayout8, layoutParams9);
        String[] strArr = {"Black", "AMOLED", "Dark", "Custom"};
        final String[] strArr2 = {"#000000", "#0D0D0F", "#1C1C1E", ""};
        for (int iLoop = 0; iLoop < strArr.length; iLoop++) {
            final int i = iLoop;
            TextView textView8 = new TextView(this);
            textView8.setText(strArr[i]);
            textView8.setTextSize(2, 13.0f);
            textView8.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView8.setTextColor(COLOR_TEXT_PRIMARY);
            textView8.setGravity(17);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(dp(12.0f));
            gradientDrawable.setColor(Color.parseColor("#2C2C2E"));
            textView8.setBackground(gradientDrawable);
            textView8.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
            LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            if (i < strArr.length - 1) {
                layoutParams10.rightMargin = dp(8.0f);
            }
            linearLayout8.addView(textView8, layoutParams10);
            textView8.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.187
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (!strArr2[i].isEmpty()) {
                        sharedPreferences.edit().putString(SettingsActivity.KEY_SEARCH_BAR_COLOR, strArr2[i]).commit();
                        SettingsActivity.this.fixPermissions();
                        textView7.setText(strArr2[i]);
                        Toast.makeText(SettingsActivity.this, "Color: " + strArr2[i], 0).show();
                        return;
                    }
                    final EditText editText = new EditText(SettingsActivity.this);
                    editText.setHint("#000000");
                    editText.setText(sharedPreferences.getString(SettingsActivity.KEY_SEARCH_BAR_COLOR, "#000000"));
                    new AlertDialog.Builder(SettingsActivity.this).setTitle("Custom Hex Color").setView(editText).setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: dev.openklimt.SettingsActivity.187.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i2) {
                            String strTrim = editText.getText().toString().trim();
                            if (!strTrim.startsWith("#")) {
                                strTrim = "#" + strTrim;
                            }
                            try {
                                Color.parseColor(strTrim);
                                sharedPreferences.edit().putString(SettingsActivity.KEY_SEARCH_BAR_COLOR, strTrim).commit();
                                SettingsActivity.this.fixPermissions();
                                textView7.setText(strTrim);
                            } catch (Throwable th) {
                                Toast.makeText(SettingsActivity.this, "Invalid hex color", 0).show();
                            }
                        }
                    }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
                }
            });
        }
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        linearLayout9.setBackground(createInteractiveCardBackground());
        linearLayout9.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams11.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout9, layoutParams11);
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setOrientation(0);
        linearLayout10.setGravity(16);
        linearLayout9.addView(linearLayout10, new LinearLayout.LayoutParams(-1, -2));
        TextView textView9 = new TextView(this);
        textView9.setText(AppStrings.t(this, "Opacity"));
        textView9.setTextSize(2, 16.5f);
        textView9.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView9.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout10.addView(textView9, new LinearLayout.LayoutParams(0, -2, 1.0f));
        int i2 = sharedPreferences.getInt(KEY_SEARCH_BAR_ALPHA, 100);
        final TextView textView10 = new TextView(this);
        textView10.setText(i2 + "%");
        textView10.setTextSize(2, 13.5f);
        textView10.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout10.addView(textView10);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(i2);
        LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams12.topMargin = dp(12.0f);
        linearLayout9.addView(seekBar, layoutParams12);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.SettingsActivity.188
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i3, boolean z) {
                textView10.setText(i3 + "%");
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
                sharedPreferences.edit().putInt(SettingsActivity.KEY_SEARCH_BAR_ALPHA, seekBar2.getProgress()).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Apply & Restart Launcher"), 1, 24.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams13.topMargin = dp(12.0f);
        layoutParams13.bottomMargin = dp(16.0f);
        linearLayout.addView(colorOsPillButton, layoutParams13);
        colorOsPillButton.setOnClickListener(new AnonymousClass189());
    }

    /* JADX INFO: renamed from: dev.openklimt.SettingsActivity$189, reason: invalid class name */
    class AnonymousClass189 implements View.OnClickListener {
        AnonymousClass189() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            SettingsActivity.this.fixPermissions();
            new Thread(new Runnable() { // from class: dev.openklimt.SettingsActivity.189.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        new ProcessBuilder("su", "-c", "am force-stop com.android.launcher").start().waitFor();
                    } catch (Throwable th) {
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: dev.openklimt.SettingsActivity.189.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SettingsActivity.this, "Launcher restarted", 0).show();
                        }
                    });
                }
            }).start();
        }
    }

    private void addSearchBarSliderCard(LinearLayout linearLayout, final SharedPreferences sharedPreferences, String str, final String str2, int i, int i2, final String str3) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, str));
        textView.setTextSize(2, 16.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        int i3 = sharedPreferences.getInt(str2, i2);
        final TextView textView2 = new TextView(this);
        textView2.setText(i3 + str3);
        textView2.setTextSize(2, 13.5f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        linearLayout3.addView(textView2);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(i);
        seekBar.setProgress(i3);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        linearLayout2.addView(seekBar, layoutParams2);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.SettingsActivity.190
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i4, boolean z) {
                textView2.setText(i4 + str3);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
                sharedPreferences.edit().putInt(str2, seekBar2.getProgress()).commit();
                SettingsActivity.this.fixPermissions();
            }
        });
    }

    private void addVibrationToggleCard(LinearLayout linearLayout, SharedPreferences sharedPreferences, String str, String str2, String str3) {
        addVibrationToggleCard(linearLayout, sharedPreferences, str, str2, str3, false);
    }

    private void addVibrationToggleCard(LinearLayout linearLayout, final SharedPreferences sharedPreferences, String str, String str2, final String str3, boolean z) {
        boolean z2 = z && !this.mIsKlimtDevice;
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(createInteractiveCardBackground());
        linearLayout2.setPadding(dp(20.0f), dp(18.0f), dp(20.0f), dp(18.0f));
        linearLayout2.setClickable(!z2);
        linearLayout2.setFocusable(!z2);
        linearLayout2.setEnabled(!z2);
        if (z2) {
            linearLayout2.setAlpha(0.42f);
            linearLayout2.setTag(2131427413, Boolean.TRUE);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.rightMargin = dp(16.0f);
        linearLayout2.addView(linearLayout3, layoutParams2);
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, str));
        textView.setTextSize(2, 16.5f);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setTextColor(COLOR_TEXT_PRIMARY);
        linearLayout3.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(AppStrings.t(this, str2));
        textView2.setTextSize(2, 13.0f);
        textView2.setTextColor(COLOR_TEXT_SECONDARY);
        textView2.setLineSpacing(dp(2.0f), 1.15f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(4.0f);
        linearLayout3.addView(textView2, layoutParams3);
        if (z2) {
            TextView textView3 = new TextView(this);
            textView3.setText(AppStrings.t(this, "Only available for Xiaomi 15T Pro"));
            textView3.setTextSize(2, 12.0f);
            textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView3.setTextColor(COLOR_TEXT_WARNING);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams4.topMargin = dp(4.0f);
            linearLayout3.addView(textView3, layoutParams4);
        }
        final MiuixSwitch miuixSwitch = new MiuixSwitch(this, !z2 && sharedPreferences.getBoolean(str3, false));
        miuixSwitch.setEnabled(!z2);
        miuixSwitch.setClickable(!z2);
        linearLayout2.addView(miuixSwitch);
        if (!z2) {
            linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.191
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.playSubtleToggleShakeAnimation(linearLayout2);
                    boolean z3 = !miuixSwitch.isChecked();
                    miuixSwitch.setChecked(z3, true);
                    sharedPreferences.edit().putBoolean(str3, z3).commit();
                    SettingsActivity.this.fixPermissions();
                }
            });
        }
    }

    private void buildVibrationSection(LinearLayout linearLayout, SharedPreferences sharedPreferences) {
        TextView textView = new TextView(this);
        textView.setText(AppStrings.t(this, "SETTINGS"));
        textView.setTextSize(2, 12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(COLOR_SECTION_HEADER);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = dp(12.0f);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.addView(textView, layoutParams);
        addVibrationToggleCard(linearLayout, sharedPreferences, "QS brightness & torch sliders", "Adds subtle linear-motor detents while dragging Quick Settings brightness and torch sliders.", "vib_qs_sliders");
        addVibrationToggleCard(linearLayout, sharedPreferences, "Charger plug-in pulse", "Plays a two-stage linear-motor pulse when connecting a charger.", "vib_charger_pulse");
        addVibrationToggleCard(linearLayout, sharedPreferences, "Fingerprint unlock & error", "Uses a crisp tick on unlock and two strong thuds on fingerprint error.", "vib_fingerprint");
        addVibrationToggleCard(linearLayout, sharedPreferences, "Camera haptics", "Restores shutter, zoom dial, mode switch, and slider haptics in Xiaomi Camera.", "vib_camera", true);
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ColorOsPillButton colorOsPillButton = new ColorOsPillButton(this, AppStrings.t(this, "Restart Vibration Scopes"), 1, 24.0f);
        colorOsPillButton.setTextSizeSp(16.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        layoutParams2.bottomMargin = dp(16.0f);
        linearLayout.addView(colorOsPillButton, layoutParams2);
        colorOsPillButton.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.SettingsActivity.192
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.restartVibrationScopes();
            }
        });
    }
}
