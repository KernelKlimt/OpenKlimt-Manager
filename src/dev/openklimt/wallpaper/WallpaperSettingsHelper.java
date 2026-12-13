package dev.openklimt.wallpaper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import dev.openklimt.ui.AppStrings;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class WallpaperSettingsHelper {
    public static final String KEY_LOCK_WALLPAPER_EPOCH = "lock_wallpaper_epoch";
    public static final String KEY_LOCK_WALLPAPER_TIME_WEATHER = "lock_wallpaper_time_weather";

    public static void addWallpaperEntry(final Activity activity, LinearLayout linearLayout) {
        try {
            Method declaredMethod = activity.getClass().getDeclaredMethod("createNavigationEntryRow", String.class, String.class, TextView.class, String.class, View.OnClickListener.class);
            declaredMethod.setAccessible(true);
            linearLayout.addView((View) declaredMethod.invoke(activity, AppStrings.t(activity, "Wallpaper"), AppStrings.t(activity, "Lock dynamic wallpaper time and weather."), null, null, new View.OnClickListener() { // from class: dev.openklimt.wallpaper.WallpaperSettingsHelper.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    WallpaperSettingsHelper.showWallpaperPage(activity);
                }
            }));
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    public static void showWallpaperPage(final Activity activity) {
        try {
            Class<?> cls = activity.getClass();
            ClassLoader classLoader = cls.getClassLoader();
            setIntField(activity, "mCurrentView", getStaticInt(cls, "VIEW_AUDIO"));
            Class<?> cls2 = Class.forName("dev.openklimt.SettingsActivity$PredictiveBackLayout", false, classLoader);
            Constructor<?> declaredConstructor = cls2.getDeclaredConstructor(cls, Context.class, Runnable.class);
            declaredConstructor.setAccessible(true);
            FrameLayout frameLayout = (FrameLayout) declaredConstructor.newInstance(activity, activity, new Runnable() { // from class: dev.openklimt.wallpaper.WallpaperSettingsHelper.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ViewGroup viewGroup = (ViewGroup) WallpaperSettingsHelper.getField(activity, "mRootContainer");
                        View view = (View) WallpaperSettingsHelper.getField(activity, "mCurrentSubpageLayout");
                        if (viewGroup != null && view != null) {
                            viewGroup.removeView(view);
                        }
                        WallpaperSettingsHelper.setField(activity, "mCurrentSubpageLayout", null);
                        WallpaperSettingsHelper.setIntField(activity, "mCurrentView", 0);
                    } catch (Throwable th) {
                    }
                }
            });
            setField(activity, "mCurrentSubpageLayout", frameLayout);
            Class<?> cls3 = Class.forName("dev.openklimt.SettingsActivity$SpringScrollView", false, classLoader);
            Constructor<?> declaredConstructor2 = cls3.getDeclaredConstructor(cls, Context.class);
            declaredConstructor2.setAccessible(true);
            ScrollView scrollView = (ScrollView) declaredConstructor2.newInstance(activity, activity);
            scrollView.setFillViewport(true);
            scrollView.setBackgroundColor(getStaticInt(cls, "COLOR_BG"));
            scrollView.setOverScrollMode(0);
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            buildWallpaperSection(activity, linearLayout);
            Method declaredMethod = cls.getDeclaredMethod("setupSubpageWithBlur", cls2, cls3, LinearLayout.class, String.class);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(activity, frameLayout, scrollView, linearLayout, AppStrings.t(activity, "Wallpaper"));
            ((ViewGroup) getField(activity, "mRootContainer")).addView(frameLayout);
            Method declaredMethod2 = cls2.getDeclaredMethod("playOpenAnimation", new Class[0]);
            declaredMethod2.setAccessible(true);
            declaredMethod2.invoke(frameLayout, new Object[0]);
            Method declaredMethod3 = cls.getDeclaredMethod("playCascadedEntrance", ViewGroup.class, Long.TYPE);
            declaredMethod3.setAccessible(true);
            declaredMethod3.invoke(activity, linearLayout, 45L);
        } catch (Throwable th) {
            Toast.makeText(activity, "Wallpaper page error: " + th.getMessage(), 0).show();
        }
    }

    private static void buildWallpaperSection(final Activity activity, LinearLayout linearLayout) throws Throwable {
        Class<?> cls = activity.getClass();
        ClassLoader classLoader = cls.getClassLoader();
        Method declaredMethod = cls.getDeclaredMethod("dp", Float.TYPE);
        declaredMethod.setAccessible(true);
        int iIntValue = ((Integer) declaredMethod.invoke(activity, Float.valueOf(12.0f))).intValue();
        int iIntValue2 = ((Integer) declaredMethod.invoke(activity, Float.valueOf(8.0f))).intValue();
        int iIntValue3 = ((Integer) declaredMethod.invoke(activity, Float.valueOf(16.0f))).intValue();
        int iIntValue4 = ((Integer) declaredMethod.invoke(activity, Float.valueOf(18.0f))).intValue();
        TextView textView = new TextView(activity);
        textView.setText(AppStrings.t(activity, "SETTINGS"));
        textView.setTextSize(2, 12.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(getStaticInt(cls, "COLOR_SECTION_HEADER"));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = iIntValue;
        layoutParams.bottomMargin = iIntValue2;
        linearLayout.addView(textView, layoutParams);
        Method declaredMethod2 = cls.getDeclaredMethod("getModulePrefs", new Class[0]);
        declaredMethod2.setAccessible(true);
        final SharedPreferences sharedPreferences = (SharedPreferences) declaredMethod2.invoke(activity, new Object[0]);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(iIntValue4, iIntValue2, iIntValue4, iIntValue2);
        Class.forName("dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView", false, classLoader).getMethod("attachToPanel", View.class, Float.TYPE).invoke(null, linearLayout2, Float.valueOf(24.0f));
        boolean z = sharedPreferences.getBoolean("lock_wallpaper_time_weather", false);
        Method declaredMethod3 = cls.getDeclaredMethod("createTweaksToggleRow", LinearLayout.class, String.class, String.class, Boolean.TYPE, Boolean.TYPE, Runnable.class);
        declaredMethod3.setAccessible(true);
        final Object[] objArr = new Object[1];
        objArr[0] = declaredMethod3.invoke(activity, linearLayout2, AppStrings.t(activity, "Lock time & weather"), AppStrings.t(activity, "Keeps dynamic wallpapers locked to your current time and weather without changing."), Boolean.valueOf(z), Boolean.FALSE, new Runnable() { // from class: dev.openklimt.wallpaper.WallpaperSettingsHelper.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    boolean zBooleanValue = ((Boolean) objArr[0].getClass().getMethod("isChecked", new Class[0]).invoke(objArr[0], new Object[0])).booleanValue();
                    SharedPreferences.Editor editorPutBoolean = sharedPreferences.edit().putBoolean("lock_wallpaper_time_weather", zBooleanValue);
                    if (zBooleanValue) {
                        editorPutBoolean.putLong("lock_wallpaper_epoch", System.currentTimeMillis());
                    }
                    editorPutBoolean.commit();
                    Method declaredMethod4 = activity.getClass().getDeclaredMethod("fixPermissions", new Class[0]);
                    declaredMethod4.setAccessible(true);
                    declaredMethod4.invoke(activity, new Object[0]);
                    WallpaperSettingsHelper.restartWallpaperEngineAsync();
                } catch (Throwable th) {
                }
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = iIntValue;
        linearLayout.addView(linearLayout2, layoutParams2);
        linearLayout.addView(new View(activity), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        Class<?> cls2 = Class.forName("dev.openklimt.ui.onextbox.ColorOsPillButton", false, classLoader);
        View view = (View) cls2.getConstructor(Context.class, String.class, Integer.TYPE, Float.TYPE).newInstance(activity, AppStrings.t(activity, "Restart Wallpaper Engine"), 1, Float.valueOf(24.0f));
        cls2.getMethod("setTextSizeSp", Float.TYPE).invoke(view, Float.valueOf(16.0f));
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = iIntValue;
        layoutParams3.bottomMargin = iIntValue3;
        linearLayout.addView(view, layoutParams3);
        view.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.wallpaper.WallpaperSettingsHelper.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                try {
                    Method declaredMethod4 = activity.getClass().getDeclaredMethod("fixPermissions", new Class[0]);
                    declaredMethod4.setAccessible(true);
                    declaredMethod4.invoke(activity, new Object[0]);
                } catch (Throwable th) {
                }
                WallpaperSettingsHelper.restartWallpaperEngineAsync();
                Toast.makeText(activity, AppStrings.t(activity, "Wallpaper engine restarted"), 0).show();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void restartWallpaperEngineAsync() {
        new Thread(new Runnable() { // from class: dev.openklimt.wallpaper.WallpaperSettingsHelper.5
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", "/system/bin/am force-stop com.heytap.colorfulengine"}).waitFor();
                } catch (Throwable th) {
                    try {
                        Runtime.getRuntime().exec(new String[]{"su", "-c", "/system/bin/am force-stop com.heytap.colorfulengine"}).waitFor();
                    } catch (Throwable th2) {
                    }
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Object getField(Object obj, String str) throws Throwable {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField.get(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setField(Object obj, String str, Object obj2) throws Throwable {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        declaredField.set(obj, obj2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setIntField(Object obj, String str, int i) throws Throwable {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        declaredField.setInt(obj, i);
    }

    private static int getStaticInt(Class<?> cls, String str) throws Throwable {
        Field declaredField = cls.getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField.getInt(null);
    }
}
