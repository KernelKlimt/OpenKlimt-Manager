package dev.openklimt.launcher;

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
import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class LauncherSettingsHelper {
    public static final String KEY_BETTER_GLOBAL_SEARCH_BOOT_ID = "better_global_search_boot_id";
    public static final String KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY = "better_global_search_reboot_safety";
    public static final String KEY_ENABLE_BETTER_GLOBAL_SEARCH = "enable_better_global_search";
    public static final String KEY_ENABLE_DARK_FOLDER_BG = "enable_dark_folder_bg";
    public static final String KEY_ENABLE_LAUNCHER_PARALLEL_FIX = "enable_launcher_parallel_fix";
    private static SharedPreferences.OnSharedPreferenceChangeListener sSafetyPrefListener;

    public static String getCurrentBootId() throws Throwable {
        Throwable th;
        BufferedReader bufferedReader;
        BufferedReader bufferedReader2 = null;
        try {
            BufferedReader bufferedReader3 = new BufferedReader(new FileReader("/proc/sys/kernel/random/boot_id"));
            try {
                String line = bufferedReader3.readLine();
                if (line != null) {
                    String strTrim = line.trim();
                    if (bufferedReader3 == null) {
                        return strTrim;
                    }
                    try {
                        bufferedReader3.close();
                        return strTrim;
                    } catch (Throwable th2) {
                        return strTrim;
                    }
                }
                if (bufferedReader3 != null) {
                    try {
                        bufferedReader3.close();
                    } catch (Throwable th3) {
                    }
                }
            } catch (Throwable th4) {
                th = th4;
                bufferedReader = bufferedReader3;
                if (bufferedReader == null) {
                    throw th;
                }
                try {
                    bufferedReader.close();
                    throw th;
                } catch (Throwable th5) {
                    throw th;
                }
            }
        } catch (Throwable th6) {
            th = th6;
            bufferedReader = null;
        }
        return "";
    }

    public static void syncBetterGlobalSearchBootSafety(Activity activity, SharedPreferences sharedPreferences) {
        if (sharedPreferences != null) {
            try {
                boolean z = sharedPreferences.getBoolean(KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY, true);
                boolean z2 = sharedPreferences.getBoolean(KEY_ENABLE_BETTER_GLOBAL_SEARCH, false);
                if (z && z2) {
                    String string = sharedPreferences.getString(KEY_BETTER_GLOBAL_SEARCH_BOOT_ID, "");
                    String currentBootId = getCurrentBootId();
                    if (string == null || string.isEmpty() || currentBootId.isEmpty() || !string.equals(currentBootId)) {
                        sharedPreferences.edit().putBoolean(KEY_ENABLE_BETTER_GLOBAL_SEARCH, false).commit();
                        if (activity != null) {
                            Method declaredMethod = activity.getClass().getDeclaredMethod("fixPermissions", new Class[0]);
                            declaredMethod.setAccessible(true);
                            declaredMethod.invoke(activity, new Object[0]);
                        }
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    private static boolean isRu() {
        try {
            String language = Locale.getDefault().getLanguage();
            if (language != null) {
                return language.startsWith(AppStrings.LANG_RU) || language.startsWith(AppStrings.LANG_UK);
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static void addLauncherEntry(final Activity activity, LinearLayout linearLayout) {
        try {
            isRu();
            Method declaredMethod = activity.getClass().getDeclaredMethod("createNavigationEntryRow", String.class, String.class, TextView.class, String.class, View.OnClickListener.class);
            declaredMethod.setAccessible(true);
            linearLayout.addView((View) declaredMethod.invoke(activity, AppStrings.t(activity, "Launcher"), "", null, null, new View.OnClickListener() { // from class: dev.openklimt.launcher.LauncherSettingsHelper.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    LauncherSettingsHelper.showLauncherPage(activity);
                }
            }));
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    public static void showLauncherPage(final Activity activity) {
        try {
            isRu();
            Class<?> cls = activity.getClass();
            ClassLoader classLoader = cls.getClassLoader();
            setIntField(activity, "mCurrentView", getStaticInt(cls, "VIEW_AUDIO"));
            Class<?> cls2 = Class.forName("dev.openklimt.SettingsActivity$PredictiveBackLayout", false, classLoader);
            Constructor<?> declaredConstructor = cls2.getDeclaredConstructor(cls, Context.class, Runnable.class);
            declaredConstructor.setAccessible(true);
            FrameLayout frameLayout = (FrameLayout) declaredConstructor.newInstance(activity, activity, new Runnable() { // from class: dev.openklimt.launcher.LauncherSettingsHelper.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ViewGroup viewGroup = (ViewGroup) LauncherSettingsHelper.getField(activity, "mRootContainer");
                        View view = (View) LauncherSettingsHelper.getField(activity, "mCurrentSubpageLayout");
                        if (viewGroup != null && view != null) {
                            viewGroup.removeView(view);
                        }
                        LauncherSettingsHelper.setField(activity, "mCurrentSubpageLayout", null);
                        LauncherSettingsHelper.setIntField(activity, "mCurrentView", 0);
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
            buildLauncherSection(activity, linearLayout);
            Method declaredMethod = cls.getDeclaredMethod("setupSubpageWithBlur", cls2, cls3, LinearLayout.class, String.class);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(activity, frameLayout, scrollView, linearLayout, AppStrings.t(activity, "Launcher"));
            ((ViewGroup) getField(activity, "mRootContainer")).addView(frameLayout);
            Method declaredMethod2 = cls2.getDeclaredMethod("playOpenAnimation", new Class[0]);
            declaredMethod2.setAccessible(true);
            declaredMethod2.invoke(frameLayout, new Object[0]);
            Method declaredMethod3 = cls.getDeclaredMethod("playCascadedEntrance", ViewGroup.class, Long.TYPE);
            declaredMethod3.setAccessible(true);
            declaredMethod3.invoke(activity, linearLayout, 45L);
        } catch (Throwable th) {
            Toast.makeText(activity, "Launcher page error: " + th.getMessage(), 0).show();
        }
    }

    private static void buildLauncherSection(final Activity activity, LinearLayout linearLayout) throws Throwable {
        isRu();
        Class<?> cls = activity.getClass();
        ClassLoader classLoader = cls.getClassLoader();
        Method declaredMethod = cls.getDeclaredMethod("dp", Float.TYPE);
        declaredMethod.setAccessible(true);
        int iIntValue = ((Integer) declaredMethod.invoke(activity, Float.valueOf(12.0f))).intValue();
        int iIntValue2 = ((Integer) declaredMethod.invoke(activity, Float.valueOf(8.0f))).intValue();
        Float fValueOf = Float.valueOf(16.0f);
        int iIntValue3 = ((Integer) declaredMethod.invoke(activity, fValueOf)).intValue();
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
        SharedPreferences sharedPreferences = (SharedPreferences) declaredMethod2.invoke(activity, new Object[0]);
        if (!sharedPreferences.contains(KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY)) {
            sharedPreferences.edit().putBoolean(KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY, true).commit();
        }
        syncBetterGlobalSearchBootSafety(activity, sharedPreferences);
        if (sSafetyPrefListener == null) {
            sSafetyPrefListener = new SharedPreferences.OnSharedPreferenceChangeListener() { // from class: dev.openklimt.launcher.LauncherSettingsHelper.3
                @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
                public void onSharedPreferenceChanged(SharedPreferences sharedPreferences2, String str) {
                    if ((LauncherSettingsHelper.KEY_ENABLE_BETTER_GLOBAL_SEARCH.equals(str) || LauncherSettingsHelper.KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY.equals(str)) && sharedPreferences2.getBoolean(str, false)) {
                        try {
                            sharedPreferences2.edit().putString(LauncherSettingsHelper.KEY_BETTER_GLOBAL_SEARCH_BOOT_ID, LauncherSettingsHelper.getCurrentBootId()).commit();
                        } catch (Throwable th0) {
                        }
                        try {
                            Method declaredMethod3 = activity.getClass().getDeclaredMethod("fixPermissions", new Class[0]);
                            declaredMethod3.setAccessible(true);
                            declaredMethod3.invoke(activity, new Object[0]);
                        } catch (Throwable th) {
                        }
                    }
                }
            };
        }
        sharedPreferences.registerOnSharedPreferenceChangeListener(sSafetyPrefListener);
        Method declaredMethod3 = cls.getDeclaredMethod("addVibrationToggleCard", LinearLayout.class, SharedPreferences.class, String.class, String.class, String.class);
        declaredMethod3.setAccessible(true);
        declaredMethod3.invoke(activity, linearLayout, sharedPreferences, AppStrings.t(activity, "Dark folder open background"), AppStrings.t(activity, "Replaces the bluish wallpaper blur tint when opening folders with a neutral dark tint."), KEY_ENABLE_DARK_FOLDER_BG);
        declaredMethod3.invoke(activity, linearLayout, sharedPreferences, AppStrings.t(activity, "Better Global Search"), AppStrings.t(activity, "Replaces the launcher search pill with a liquid-glass morphing searchbox when pulled up or tapped."), KEY_ENABLE_BETTER_GLOBAL_SEARCH);
        declaredMethod3.invoke(activity, linearLayout, sharedPreferences, AppStrings.t(activity, "Auto-disable Better Global Search on reboot"), AppStrings.t(activity, "Safety guard: turns off Better Global Search on the next reboot to prevent launcher crash loops."), KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY);
        linearLayout.addView(new View(activity), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        Class<?> cls2 = Class.forName("dev.openklimt.ui.onextbox.ColorOsPillButton", false, classLoader);
        View view = (View) cls2.getConstructor(Context.class, String.class, Integer.TYPE, Float.TYPE).newInstance(activity, AppStrings.t(activity, "Restart Launcher"), 1, Float.valueOf(24.0f));
        cls2.getMethod("setTextSizeSp", Float.TYPE).invoke(view, fValueOf);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = iIntValue;
        layoutParams2.bottomMargin = iIntValue3;
        linearLayout.addView(view, layoutParams2);
        view.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.LauncherSettingsHelper.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                LauncherSettingsHelper.restartLauncherScope(activity);
            }
        });
    }

    public static void restartLauncherScope(Activity activity) {
        try {
            Method declaredMethod = activity.getClass().getDeclaredMethod("fixPermissions", new Class[0]);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(activity, new Object[0]);
        } catch (Throwable th) {
        }
        new Thread(new Runnable() { // from class: dev.openklimt.launcher.LauncherSettingsHelper.5
            @Override // java.lang.Runnable
            public void run() {
                Process processExec;
                try {
                    try {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", "/system/bin/am force-stop com.android.launcher || /system/bin/killall -9 com.android.launcher"});
                    } catch (Throwable th2) {
                        processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "/system/bin/am force-stop com.android.launcher || /system/bin/killall -9 com.android.launcher"});
                    }
                    processExec.waitFor();
                } catch (Throwable th3) {
                }
            }
        }).start();
        Toast.makeText(activity, isRu() ? "Лаунчер перезапущен" : "Launcher restarted", 0).show();
    }

    public static Object getField(Object obj, String str) throws Exception {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField.get(obj);
    }

    public static void setField(Object obj, String str, Object obj2) throws Exception {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        declaredField.set(obj, obj2);
    }

    public static void setIntField(Object obj, String str, int i) throws Exception {
        Field declaredField = obj.getClass().getDeclaredField(str);
        declaredField.setAccessible(true);
        declaredField.setInt(obj, i);
    }

    private static int getStaticInt(Class<?> cls, String str) throws Exception {
        Field declaredField = cls.getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField.getInt(null);
    }
}
