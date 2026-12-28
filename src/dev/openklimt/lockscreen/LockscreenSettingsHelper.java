package dev.openklimt.lockscreen;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import dev.openklimt.ui.AppStrings;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class LockscreenSettingsHelper {

    private static Boolean sAppliedIosClockState = null;

    public static void addFunSection(final Activity activity, LinearLayout parent) {
        try {
            final Class<?> cls = activity.getClass();
            ClassLoader cl = cls.getClassLoader();

            Method dpMethod = cls.getDeclaredMethod("dp", Float.TYPE);
            dpMethod.setAccessible(true);
            int dp2 = ((Integer) dpMethod.invoke(activity, 2.0f)).intValue();
            int dp4 = ((Integer) dpMethod.invoke(activity, 4.0f)).intValue();
            int dp8 = ((Integer) dpMethod.invoke(activity, 8.0f)).intValue();
            int dp12 = ((Integer) dpMethod.invoke(activity, 12.0f)).intValue();
            int dp14 = ((Integer) dpMethod.invoke(activity, 14.0f)).intValue();
            int dp16 = ((Integer) dpMethod.invoke(activity, 16.0f)).intValue();
            int dp18 = ((Integer) dpMethod.invoke(activity, 18.0f)).intValue();
            int dp20 = ((Integer) dpMethod.invoke(activity, 20.0f)).intValue();
            int dp24 = ((Integer) dpMethod.invoke(activity, 24.0f)).intValue();
            int dp46 = ((Integer) dpMethod.invoke(activity, 46.0f)).intValue();

            TextView header = new TextView(activity);
            header.setText(AppStrings.t(activity, "Fun"));
            header.setTextSize(2, 13.0f);
            header.setTypeface(Typeface.create("sans-serif-medium", 0));
            header.setTextColor(getStaticInt(cls, "COLOR_SECTION_HEADER"));
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(-1, -2);
            headerLp.leftMargin = dp14;
            headerLp.bottomMargin = dp8;
            parent.addView(header, headerLp);

            Method getPrefsMethod = cls.getDeclaredMethod("getModulePrefs");
            getPrefsMethod.setAccessible(true);
            final SharedPreferences modulePrefs = (SharedPreferences) getPrefsMethod.invoke(activity);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            Class.forName("dev.openklimt.ui.onextbox.ColorOsGlassBackgroundView", false, cl)
                    .getMethod("attachToPanel", View.class, Float.TYPE)
                    .invoke(null, card, 24.0f);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
            cardLp.bottomMargin = dp24;
            parent.addView(card, cardLp);

            final LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            Method rowBgMethod = cls.getDeclaredMethod("createGroupedRowBackground");
            rowBgMethod.setAccessible(true);
            row.setBackground((Drawable) rowBgMethod.invoke(activity));
            row.setPadding(dp20, dp18, dp20, dp18);
            row.setClickable(true);
            row.setFocusable(true);
            Method pressScaleMethod = cls.getDeclaredMethod("attachPressScaleAnimation", View.class);
            pressScaleMethod.setAccessible(true);
            pressScaleMethod.invoke(activity, row);
            card.addView(row);

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textColLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            textColLp.rightMargin = dp16;
            row.addView(textCol, textColLp);

            TextView titleTv = new TextView(activity);
            titleTv.setText(AppStrings.t(activity, "iOS-like clock position"));
            titleTv.setTextSize(2, 16.5f);
            titleTv.setTypeface(Typeface.create("sans-serif-medium", 0));
            titleTv.setTextColor(getStaticInt(cls, "COLOR_TEXT_PRIMARY"));
            textCol.addView(titleTv);

            TextView descTv = new TextView(activity);
            descTv.setText(AppStrings.t(activity, "Shifts the clock a little upward, changes may be not noticeable at first glance. (The clock is literally moved up by few pixels, applied to all clocks)"));
            descTv.setTextSize(2, 13.0f);
            descTv.setTextColor(getStaticInt(cls, "COLOR_TEXT_SECONDARY"));
            descTv.setLineSpacing(dp2, 1.15f);
            LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(-1, -2);
            descLp.topMargin = dp4;
            textCol.addView(descTv, descLp);

            boolean initialChecked = modulePrefs.getBoolean(LockscreenClockHook.PREF_KEY_IOS_CLOCK, false);
            if (sAppliedIosClockState == null) {
                sAppliedIosClockState = Boolean.valueOf(initialChecked);
            }

            Class<?> switchCls = Class.forName("dev.openklimt.SettingsActivity$MiuixSwitch", false, cl);
            Constructor<?> switchCtor = switchCls.getDeclaredConstructor(cls, Context.class, Boolean.TYPE);
            switchCtor.setAccessible(true);
            final View toggleSwitch = (View) switchCtor.newInstance(activity, activity, Boolean.valueOf(initialChecked));
            row.addView(toggleSwitch);

            final LinearLayout restartWrap = new LinearLayout(activity);
            restartWrap.setOrientation(LinearLayout.VERTICAL);
            restartWrap.setVisibility(initialChecked != sAppliedIosClockState.booleanValue() ? View.VISIBLE : View.GONE);

            Method dividerMethod = cls.getDeclaredMethod("createDivider");
            dividerMethod.setAccessible(true);
            restartWrap.addView((View) dividerMethod.invoke(activity));

            LinearLayout btnPad = new LinearLayout(activity);
            btnPad.setOrientation(LinearLayout.VERTICAL);
            btnPad.setPadding(dp18, dp12, dp18, dp14);

            Class<?> pillCls = Class.forName("dev.openklimt.ui.onextbox.ColorOsPillButton", false, cl);
            View restartBtn = (View) pillCls.getConstructor(Context.class, String.class, Integer.TYPE, Float.TYPE)
                    .newInstance(activity, AppStrings.t(activity, "Restart required scopes"), 1, 20.0f);
            btnPad.addView(restartBtn, new LinearLayout.LayoutParams(-1, dp46));
            restartWrap.addView(btnPad, new LinearLayout.LayoutParams(-1, -2));
            card.addView(restartWrap, new LinearLayout.LayoutParams(-1, -2));

            final Method isCheckedMethod = switchCls.getMethod("isChecked");
            final Method setCheckedMethod = switchCls.getMethod("setChecked", Boolean.TYPE, Boolean.TYPE);
            final Method animateAccordionMethod = cls.getMethod("animateAccordion", View.class, Boolean.TYPE);

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        boolean hasLsp = getBooleanField(activity, "mHasLspAccess");
                        if (!hasLsp) {
                            Method shake = cls.getDeclaredMethod("playInvalidShakeAnimation", View.class);
                            shake.setAccessible(true);
                            shake.invoke(activity, row);
                            Toast.makeText(activity, AppStrings.t(activity, "LSPosed access required"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        try {
                            Method subtleShake = cls.getDeclaredMethod("playSubtleToggleShakeAnimation", View.class);
                            subtleShake.setAccessible(true);
                            subtleShake.invoke(activity, row);
                        } catch (Throwable ignored) {
                        }
                        boolean cur = ((Boolean) isCheckedMethod.invoke(toggleSwitch)).booleanValue();
                        boolean next = !cur;
                        setCheckedMethod.invoke(toggleSwitch, Boolean.valueOf(next), Boolean.TRUE);
                        modulePrefs.edit().putBoolean(LockscreenClockHook.PREF_KEY_IOS_CLOCK, next).commit();
                        Method fixPerm = cls.getDeclaredMethod("fixPermissions");
                        fixPerm.setAccessible(true);
                        fixPerm.invoke(activity);
                        syncSystemSettingAsync(LockscreenClockHook.SYS_KEY_IOS_CLOCK, next ? 1 : 0);

                        boolean dirty = (next != sAppliedIosClockState.booleanValue());
                        animateAccordionMethod.invoke(activity, restartWrap, Boolean.valueOf(dirty));
                    } catch (Throwable ignored) {
                    }
                }
            });

            restartBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        boolean cur = ((Boolean) isCheckedMethod.invoke(toggleSwitch)).booleanValue();
                        sAppliedIosClockState = Boolean.valueOf(cur);
                        animateAccordionMethod.invoke(activity, restartWrap, Boolean.FALSE);
                        Toast.makeText(activity, AppStrings.t(activity, "Restarting required scopes..."), Toast.LENGTH_SHORT).show();
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    new ProcessBuilder("su", "-c",
                                            "am force-stop com.oplus.wallpapers; killall com.android.systemui")
                                            .start().waitFor();
                                } catch (Throwable ignored) {
                                }
                            }
                        }).start();
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    private static void syncSystemSettingAsync(final String key, final int value) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    new ProcessBuilder("su", "-c", "settings put system " + key + " " + value)
                            .start().waitFor();
                } catch (Throwable ignored) {
                }
            }
        }).start();
    }

    private static boolean getBooleanField(Object obj, String name) throws Throwable {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.getBoolean(obj);
    }

    private static int getStaticInt(Class<?> cls, String name) throws Throwable {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(null);
    }
}
