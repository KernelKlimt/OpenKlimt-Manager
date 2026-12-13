package dev.openklimt.searchbar;

import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetProviderInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/* JADX INFO: loaded from: classes.dex */
public class SearchBarHook implements IXposedHookLoadPackage {
    private static final String GOOGLE_PKG = "com.google.android.googlequicksearchbox";
    private static final String KEY_ALPHA = "search_bar_alpha";
    private static final String KEY_COLOR = "search_bar_color";
    private static final String KEY_ENABLE = "enable_search_bar_style";
    private static final String KEY_MONO_ICONS = "search_bar_mono_icons";
    private static final String PREF_NAME = "klimt_camera_prefs";
    private static final String TAG = "[OpenKlimtSearchBar] ";
    private static long sLastReloadMs = 0;
    private static XSharedPreferences sPrefs;

    private static synchronized XSharedPreferences getPrefs(boolean z) {
        try {
            if (sPrefs == null) {
                sPrefs = new XSharedPreferences("dev.openklimt", "klimt_camera_prefs");
                sPrefs.makeWorldReadable();
                sLastReloadMs = System.currentTimeMillis();
            } else {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (z || jCurrentTimeMillis - sLastReloadMs > 1000) {
                    sPrefs.reload();
                    sLastReloadMs = jCurrentTimeMillis;
                }
            }
        } catch (Throwable th) {
        }
        return sPrefs;
    }

    private static int parseColorWithAlpha(String str, int i) {
        int color = -16777216;
        if (str != null) {
            try {
                if (!str.trim().isEmpty()) {
                    String strTrim = str.trim();
                    if (!strTrim.startsWith("#")) {
                        strTrim = "#" + strTrim;
                    }
                    color = Color.parseColor(strTrim);
                }
            } catch (Throwable th) {
            }
        }
        return Color.argb(Math.round((Math.max(0, Math.min(100, i)) / 100.0f) * 255.0f), Color.red(color), Color.green(color), Color.blue(color));
    }

    /* JADX WARN: Code duplicated, block: B:86:0x0141  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v1 */
    /* JADX WARN: Type inference failed for: r1v10 */
    /* JADX WARN: Type inference failed for: r1v13 */
    /* JADX WARN: Type inference failed for: r1v14, types: [int] */
    /* JADX WARN: Type inference failed for: r1v15 */
    /* JADX WARN: Type inference failed for: r1v2 */
    /* JADX WARN: Type inference failed for: r1v21 */
    /* JADX WARN: Type inference failed for: r1v22 */
    /* JADX WARN: Type inference failed for: r1v25 */
    /* JADX WARN: Type inference failed for: r1v27 */
    /* JADX WARN: Type inference failed for: r1v3 */
    /* JADX WARN: Type inference failed for: r1v32, types: [int] */
    /* JADX WARN: Type inference failed for: r1v33, types: [int] */
    /* JADX WARN: Type inference failed for: r1v37 */
    /* JADX WARN: Type inference failed for: r1v38 */
    /* JADX WARN: Type inference failed for: r1v39 */
    /* JADX WARN: Type inference failed for: r1v4, types: [int] */
    /* JADX WARN: Type inference failed for: r1v40 */
    /* JADX WARN: Type inference failed for: r1v7 */
    /* JADX WARN: Type inference failed for: r1v8, types: [java.lang.Object, java.lang.String] */
    /* JADX WARN: Type inference failed for: r3v1 */
    private static int styleTree(View view, int i, float f, boolean z) {
        if (view == null) {
            return 0;
        }
        int count = 0;
        int id = view.getId();
        if (id != -1 && id != 0) {
            try {
                String entryName = view.getResources().getResourceEntryName(id);
                if (entryName != null) {
                    if (entryName.startsWith("googleapp_search_widget_background_protection")) {
                        if (view.getAlpha() != 0.0f) {
                            view.setAlpha(0.0f);
                            count++;
                        }
                        if (view.getVisibility() != 4) {
                            view.setVisibility(4);
                            count++;
                        }
                        if (view.getBackground() != null) {
                            view.setBackground(null);
                            count++;
                        }
                    } else if (entryName.startsWith("googleapp_search_widget_background")) {
                        if (view.getVisibility() == 0) {
                            if (view instanceof ImageView) {
                                ImageView imageView = (ImageView) view;
                                Drawable drawable = imageView.getDrawable();
                                if (!(drawable instanceof StyledPillDrawable) || !((StyledPillDrawable) drawable).matches(i, f)) {
                                    imageView.clearColorFilter();
                                    imageView.setImageTintList(null);
                                    imageView.setBackground(null);
                                    imageView.setScaleType(ImageView.ScaleType.FIT_XY);
                                    imageView.setImageDrawable(new StyledPillDrawable(i, f));
                                    count++;
                                }
                                if (imageView.getAlpha() != 1.0f) {
                                    imageView.setAlpha(1.0f);
                                }
                            } else {
                                Drawable background = view.getBackground();
                                if (!(background instanceof StyledPillDrawable) || !((StyledPillDrawable) background).matches(i, f)) {
                                    view.setBackground(new StyledPillDrawable(i, f));
                                    count++;
                                }
                                if (view.getAlpha() != 1.0f) {
                                    view.setAlpha(1.0f);
                                }
                            }
                        }
                    } else if (("googleapp_search_widget_google_logo".equals(entryName)
                            || "googleapp_search_widget_voice_btn".equals(entryName)
                            || "googleapp_search_widget_lens_btn".equals(entryName)) && (view instanceof ImageView)) {
                        ImageView imageView2 = (ImageView) view;
                        if (z) {
                            ColorStateList imageTintList = imageView2.getImageTintList();
                            if (imageTintList == null || imageTintList.getDefaultColor() != -1) {
                                imageView2.setImageTintList(ColorStateList.valueOf(-1));
                                imageView2.setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                                count++;
                            }
                        } else {
                            if (imageView2.getImageTintList() != null) {
                                imageView2.setImageTintList(null);
                                count++;
                            }
                            if (imageView2.getColorFilter() != null) {
                                imageView2.clearColorFilter();
                                count++;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int idx = 0; idx < childCount; idx++) {
                count += styleTree(viewGroup.getChildAt(idx), i, f, z);
            }
        }
        return count;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void applyStyleIfGoogleWidget(AppWidgetHostView appWidgetHostView, boolean z) {
        XSharedPreferences prefs;
        if (appWidgetHostView != null) {
            try {
                AppWidgetProviderInfo appWidgetInfo = appWidgetHostView.getAppWidgetInfo();
                if (appWidgetInfo != null && appWidgetInfo.provider != null && GOOGLE_PKG.equals(appWidgetInfo.provider.getPackageName()) && (prefs = getPrefs(z)) != null && prefs.getBoolean("enable_search_bar_style", false)) {
                    String string = prefs.getString("search_bar_color", "#000000");
                    int i = prefs.getInt("search_bar_alpha", 100);
                    boolean z2 = prefs.getBoolean("search_bar_mono_icons", false);
                    int colorWithAlpha = parseColorWithAlpha(string, i);
                    int height = appWidgetHostView.getHeight();
                    if (appWidgetHostView.getChildCount() != 0) {
                        int iStyleTree = styleTree(appWidgetHostView, colorWithAlpha, (height > 0 ? height : 168) / 2.0f, z2);
                        if (iStyleTree > 0) {
                            XposedBridge.log("[OpenKlimtSearchBar] Applied Google widget style (matched=" + iStyleTree + ", height=" + height + ")");
                        }
                    }
                }
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtSearchBar] applyStyle error: " + th);
            }
        }
    }

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if ("com.android.launcher".equals(loadPackageParam.packageName)) {
            try {
                XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.searchbar.SearchBarHook.1
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (methodHookParam.thisObject instanceof AppWidgetHostView) {
                            SearchBarHook.applyStyleIfGoogleWidget((AppWidgetHostView) methodHookParam.thisObject, false);
                        }
                    }
                };
                XC_MethodHook xC_MethodHook2 = new XC_MethodHook() { // from class: dev.openklimt.searchbar.SearchBarHook.2
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (methodHookParam.thisObject instanceof AppWidgetHostView) {
                            SearchBarHook.applyStyleIfGoogleWidget((AppWidgetHostView) methodHookParam.thisObject, false);
                        }
                    }
                };
                XC_MethodHook xC_MethodHook3 = new XC_MethodHook() { // from class: dev.openklimt.searchbar.SearchBarHook.3
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (methodHookParam.thisObject instanceof AppWidgetHostView) {
                            final AppWidgetHostView appWidgetHostView = (AppWidgetHostView) methodHookParam.thisObject;
                            SearchBarHook.applyStyleIfGoogleWidget(appWidgetHostView, true);
                            appWidgetHostView.post(new Runnable() { // from class: dev.openklimt.searchbar.SearchBarHook.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    SearchBarHook.applyStyleIfGoogleWidget(appWidgetHostView, false);
                                }
                            });
                        }
                    }
                };
                XposedBridge.hookAllMethods(AppWidgetHostView.class, "updateAppWidget", xC_MethodHook3);
                XposedBridge.hookAllMethods(AppWidgetHostView.class, "applyRemoteViews", xC_MethodHook3);
                XposedBridge.hookAllMethods(AppWidgetHostView.class, "onAttachedToWindow", xC_MethodHook3);
                XposedBridge.hookAllMethods(AppWidgetHostView.class, "onWindowFocusChanged", xC_MethodHook);
                XposedBridge.hookAllMethods(AppWidgetHostView.class, "onLayout", xC_MethodHook);
                XposedBridge.hookAllMethods(AppWidgetHostView.class, "dispatchDraw", xC_MethodHook2);
                XposedBridge.log("[OpenKlimtSearchBar] Hooked AppWidgetHostView in com.android.launcher");
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtSearchBar] Hook error: " + th);
            }
        }
    }

    private static final class StyledPillDrawable extends GradientDrawable {
        private final int mArgb;
        private final float mRadius;

        StyledPillDrawable(int i, float f) {
            this.mArgb = i;
            this.mRadius = f;
            setShape(0);
            setColor(i);
            setCornerRadius(f);
        }

        boolean matches(int i, float f) {
            return this.mArgb == i && Math.abs(this.mRadius - f) < 0.5f;
        }
    }
}
