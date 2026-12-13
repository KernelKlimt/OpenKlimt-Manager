package dev.openklimt.launcher;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.LinearInterpolator;
import android.widget.CompoundButton;
import android.widget.TextView;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class SettingsSearchHighlightHook {
    public static final String EXTRA_HIGHLIGHT_KEYWORDS = "openklimt_search_highlight_keywords";
    public static final String EXTRA_HIGHLIGHT_TITLE = "openklimt_search_highlight_title";
    private static final long PENDING_TTL_MS = 4500;
    private static final String TAG = "[OpenKlimt:SettingsHighlight] ";
    private static volatile String sPendingTitle = null;
    private static volatile String sPendingKeywords = null;
    private static volatile long sPendingTimeMs = 0;
    private static volatile int sHighlightSeq = 0;

    private SettingsSearchHighlightHook() {
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (loadPackageParam != null && "com.android.settings".equals(loadPackageParam.packageName)) {
            try {
                XposedHelpers.findAndHookMethod(Activity.class, "onCreate", new Object[]{Bundle.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.1
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Activity activity = (Activity) methodHookParam.thisObject;
                        SettingsSearchHighlightHook.captureIntentExtras(activity != null ? activity.getIntent() : null);
                    }
                }});
                XposedHelpers.findAndHookMethod(Activity.class, "onNewIntent", new Object[]{Intent.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.2
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        SettingsSearchHighlightHook.captureIntentExtras((Intent) methodHookParam.args[0]);
                    }
                }});
                XposedHelpers.findAndHookMethod(Activity.class, "onResume", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.3
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Activity activity = (Activity) methodHookParam.thisObject;
                        if (activity != null && !activity.isFinishing()) {
                            SettingsSearchHighlightHook.captureIntentExtras(activity.getIntent());
                            if (SettingsSearchHighlightHook.sPendingTitle != null) {
                                if (SystemClock.uptimeMillis() - SettingsSearchHighlightHook.sPendingTimeMs > SettingsSearchHighlightHook.PENDING_TTL_MS) {
                                    String unused = SettingsSearchHighlightHook.sPendingTitle = null;
                                    String unused2 = SettingsSearchHighlightHook.sPendingKeywords = null;
                                } else {
                                    SettingsSearchHighlightHook.scheduleHighlightAttempts(activity, SettingsSearchHighlightHook.sHighlightSeq);
                                }
                            }
                        }
                    }
                }});
                XposedBridge.log("[OpenKlimt:SettingsHighlight] Registered search-to-toggle highlight hook in com.android.settings");
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimt:SettingsHighlight] Hook error: " + th);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void captureIntentExtras(Intent intent) {
        if (intent != null) {
            try {
                String stringExtra = intent.getStringExtra(EXTRA_HIGHLIGHT_TITLE);
                if (stringExtra != null && !stringExtra.trim().isEmpty()) {
                    sPendingTitle = stringExtra.trim();
                    String stringExtra2 = intent.getStringExtra(EXTRA_HIGHLIGHT_KEYWORDS);
                    sPendingKeywords = stringExtra2 != null ? stringExtra2.trim() : "";
                    sPendingTimeMs = SystemClock.uptimeMillis();
                    sHighlightSeq++;
                    intent.removeExtra(EXTRA_HIGHLIGHT_TITLE);
                    intent.removeExtra(EXTRA_HIGHLIGHT_KEYWORDS);
                }
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void scheduleHighlightAttempts(final Activity activity, final int i) {
        Window window = activity.getWindow();
        final View decorView = window != null ? window.getDecorView() : null;
        if (decorView != null) {
            long[] jArr = {40, 95, 160, 240, 350, 500, 700, 950};
            for (int i2 = 0; i2 < jArr.length; i2++) {
                final int attemptIdx = i2;
                decorView.postDelayed(new Runnable() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (i != SettingsSearchHighlightHook.sHighlightSeq || SettingsSearchHighlightHook.sPendingTitle == null || activity.isFinishing()) {
                            return;
                        }
                        if (Build.VERSION.SDK_INT < 17 || !activity.isDestroyed()) {
                            if (SystemClock.uptimeMillis() - SettingsSearchHighlightHook.sPendingTimeMs > SettingsSearchHighlightHook.PENDING_TTL_MS) {
                                String unused = SettingsSearchHighlightHook.sPendingTitle = null;
                                String unused2 = SettingsSearchHighlightHook.sPendingKeywords = null;
                                return;
                            }
                            String str = SettingsSearchHighlightHook.sPendingTitle;
                            String str2 = SettingsSearchHighlightHook.sPendingKeywords;
                            if (SettingsSearchHighlightHook.tryScrollAndFlashInRecyclerView(decorView, str, str2, i)) {
                                String unused3 = SettingsSearchHighlightHook.sPendingTitle = null;
                                String unused4 = SettingsSearchHighlightHook.sPendingKeywords = null;
                                return;
                            }
                            View viewFindBestVisibleRow = SettingsSearchHighlightHook.findBestVisibleRow(decorView, str, str2, attemptIdx >= 5);
                            if (viewFindBestVisibleRow != null) {
                                String unused5 = SettingsSearchHighlightHook.sPendingTitle = null;
                                String unused6 = SettingsSearchHighlightHook.sPendingKeywords = null;
                                SettingsSearchHighlightHook.flashTargetRow(viewFindBestVisibleRow);
                            }
                        }
                    }
                }, jArr[i2]);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean tryScrollAndFlashInRecyclerView(View view, String str, String str2, final int i) {
        boolean z;
        int i2;
        int iIntValue;
        List<?> listExtractPreferencesList;
        int iScorePreferenceObject;
        ArrayList<ViewGroup> arrayList = new ArrayList();
        collectRecyclerViews(view, arrayList);
        if (arrayList.isEmpty()) {
            return false;
        }
        String strTrim = str.toLowerCase(Locale.ROOT).trim();
        List<String> listBuildKeywordTokens = buildKeywordTokens(strTrim, str2);
        ViewGroup bestViewGroup = null;
        int bestIdx = -1;
        int i4 = 0;
        for (ViewGroup viewGroup2 : arrayList) {
            try {
                Object objCallMethod = XposedHelpers.callMethod(viewGroup2, "getAdapter", new Object[0]);
                if (objCallMethod != null && (iIntValue = ((Integer) XposedHelpers.callMethod(objCallMethod, "getItemCount", new Object[0])).intValue()) > 0 && (listExtractPreferencesList = extractPreferencesList(objCallMethod, iIntValue)) != null && !listExtractPreferencesList.isEmpty()) {
                    i2 = i4;
                    for (int i5 = 0; i5 < listExtractPreferencesList.size(); i5++) {
                        try {
                            Object obj = listExtractPreferencesList.get(i5);
                            if (obj != null && (iScorePreferenceObject = scorePreferenceObject(obj, strTrim, listBuildKeywordTokens)) > i2) {
                                i2 = iScorePreferenceObject;
                                bestIdx = i5;
                                bestViewGroup = viewGroup2;
                            }
                        } catch (Throwable th) {
                        }
                    }
                    i4 = i2;
                }
            } catch (Throwable th2) {
                i2 = i4;
            }
        }
        final ViewGroup viewGroup = bestViewGroup;
        final int i3 = bestIdx;
        if (viewGroup == null || i3 < 0 || i4 < 40) {
            return false;
        }
        View viewFindViewHolderItemView = findViewHolderItemView(viewGroup, i3);
        if (viewFindViewHolderItemView != null && viewFindViewHolderItemView.getHeight() > 0 && isViewMostlyVisible(viewGroup, viewFindViewHolderItemView)) {
            flashTargetRow(viewFindViewHolderItemView);
            return true;
        }
        try {
            Object objCallMethod2 = XposedHelpers.callMethod(viewGroup, "getLayoutManager", new Object[0]);
            int iMax = Math.max(0, viewGroup.getHeight() / 3);
            if (objCallMethod2 != null) {
                try {
                    XposedHelpers.callMethod(objCallMethod2, "scrollToPositionWithOffset", new Class[]{Integer.TYPE, Integer.TYPE}, new Object[]{Integer.valueOf(i3), Integer.valueOf(iMax)});
                    z = true;
                } catch (Throwable th3) {
                    z = false;
                }
            } else {
                z = false;
            }
            if (!z) {
                XposedHelpers.callMethod(viewGroup, "scrollToPosition", new Class[]{Integer.TYPE}, new Object[]{Integer.valueOf(i3)});
            }
        } catch (Throwable th4) {
        }
        final boolean[] zArr = {false};
        for (long j : new long[]{16, 65, 140}) {
            viewGroup.postDelayed(new Runnable() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.5
                @Override // java.lang.Runnable
                public void run() {
                    View viewFindViewHolderItemView2;
                    if (!zArr[0] && i == SettingsSearchHighlightHook.sHighlightSeq && (viewFindViewHolderItemView2 = SettingsSearchHighlightHook.findViewHolderItemView(viewGroup, i3)) != null && viewFindViewHolderItemView2.getHeight() > 0) {
                        zArr[0] = true;
                        SettingsSearchHighlightHook.flashTargetRow(viewFindViewHolderItemView2);
                    }
                }
            }, j);
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static View findViewHolderItemView(ViewGroup viewGroup, int i) {
        try {
            Object objCallMethod = XposedHelpers.callMethod(viewGroup, "findViewHolderForAdapterPosition", new Class[]{Integer.TYPE}, new Object[]{Integer.valueOf(i)});
            if (objCallMethod != null) {
                Object objectField = XposedHelpers.getObjectField(objCallMethod, "itemView");
                if (objectField instanceof View) {
                    return (View) objectField;
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    private static boolean isViewMostlyVisible(ViewGroup viewGroup, View view) {
        try {
            return view.getTop() >= 0 && view.getBottom() <= viewGroup.getHeight();
        } catch (Throwable th) {
            return false;
        }
    }

    private static List<?> extractPreferencesList(Object obj, int i) {
        try {
            Method method = obj.getClass().getMethod("getItem", Integer.TYPE);
            ArrayList arrayList = new ArrayList(i);
            for (int i2 = 0; i2 < i; i2++) {
                arrayList.add(method.invoke(obj, Integer.valueOf(i2)));
            }
            return arrayList;
        } catch (Throwable th) {
            for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                for (Field field : superclass.getDeclaredFields()) {
                    if (List.class.isAssignableFrom(field.getType())) {
                        try {
                            field.setAccessible(true);
                            Object obj2 = field.get(obj);
                            if (obj2 instanceof List) {
                                List<?> list = (List) obj2;
                                if (list.size() == i && !list.isEmpty()) {
                                    return list;
                                }
                            } else {
                                continue;
                            }
                        } catch (Throwable th2) {
                        }
                    }
                }
            }
            return null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:81:0x0129  */
    private static int scorePreferenceObject(Object obj, String str, List<String> list) {
        String lowerCase;
        String lowerCase2;
        String lowerCase3;
        int i;
        int iMax;
        try {
            Object objCallMethod = XposedHelpers.callMethod(obj, "getTitle", new Object[0]);
            lowerCase = objCallMethod != null ? objCallMethod.toString().trim().toLowerCase(Locale.ROOT) : null;
        } catch (Throwable th) {
            lowerCase = null;
        }
        try {
            Object objCallMethod2 = XposedHelpers.callMethod(obj, "getKey", new Object[0]);
            lowerCase2 = objCallMethod2 != null ? objCallMethod2.toString().trim().toLowerCase(Locale.ROOT) : null;
        } catch (Throwable th2) {
            lowerCase2 = null;
        }
        try {
            Object objCallMethod3 = XposedHelpers.callMethod(obj, "getSummary", new Object[0]);
            lowerCase3 = objCallMethod3 != null ? objCallMethod3.toString().trim().toLowerCase(Locale.ROOT) : null;
        } catch (Throwable th3) {
            lowerCase3 = null;
        }
        if (lowerCase == null || lowerCase.isEmpty()) {
            i = 0;
        } else if (lowerCase.equals(str)) {
            i = 120;
        } else if (str.length() >= 2 && lowerCase.contains(str)) {
            i = 90;
        } else if (lowerCase.length() >= 3 && str.contains(lowerCase)) {
            i = 72;
        } else {
            Iterator<String> it = list.iterator();
            int i2 = 0;
            while (it.hasNext()) {
                i2 = lowerCase.contains(it.next()) ? i2 + 1 : i2;
            }
            if (i2 >= 2) {
                i = 80;
            } else if (i2 == 1) {
                i = 45;
            } else {
                i = 0;
            }
        }
        if (i < 70 && lowerCase2 != null && !lowerCase2.isEmpty()) {
            Iterator<String> it2 = list.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    iMax = i;
                    break;
                }
                String next = it2.next();
                if (next.length() >= 3 && lowerCase2.contains(next)) {
                    iMax = Math.max(i, 65);
                    break;
                }
            }
        } else {
            iMax = i;
        }
        if (iMax == 0 && lowerCase3 != null && !lowerCase3.isEmpty() && str.length() >= 3 && lowerCase3.contains(str)) {
            iMax = 50;
        }
        if (iMax > 0) {
            String simpleName = obj.getClass().getSimpleName();
            if (simpleName.contains("Switch") || simpleName.contains("TwoState") || simpleName.contains("CheckBox")) {
                return iMax + 18;
            }
            return iMax;
        }
        return iMax;
    }

    private static void collectRecyclerViews(View view, List<ViewGroup> list) {
        if (view != null && view.getVisibility() == 0 && (view instanceof ViewGroup)) {
            if (view.getClass().getName().contains("RecyclerView")) {
                list.add((ViewGroup) view);
            }
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                collectRecyclerViews(viewGroup.getChildAt(i), list);
            }
        }
    }

    private static List<String> buildKeywordTokens(String str, String str2) {
        ArrayList arrayList = new ArrayList();
        for (String str3 : str.split("[\\s&/,-]+")) {
            if (str3.length() >= 3 && !arrayList.contains(str3)) {
                arrayList.add(str3);
            }
        }
        if (str2 != null && !str2.isEmpty()) {
            for (String str4 : str2.toLowerCase(Locale.ROOT).split("[\\s&/,-]+")) {
                if (str4.length() >= 3 && !arrayList.contains(str4)) {
                    arrayList.add(str4);
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:30:0x0084  */
    public static View findBestVisibleRow(View view, String str, String str2, boolean z) {
        int i;
        if (view == null || str == null) {
            return null;
        }
        float f = view.getResources().getDisplayMetrics().density;
        int iRound = Math.round(36.0f * f);
        int iRound2 = Math.round(f * 180.0f);
        int iRound3 = Math.round(view.getWidth() * 0.55f);
        String strTrim = str.toLowerCase(Locale.ROOT).trim();
        List<String> listBuildKeywordTokens = buildKeywordTokens(strTrim, str2);
        ArrayList<View> arrayList = new ArrayList();
        collectCandidateRows(view, iRound, iRound2, iRound3, arrayList);
        View view2 = null;
        int i2 = 0;
        View view3 = null;
        for (View view4 : arrayList) {
            boolean zContainsToggleWidget = containsToggleWidget(view4);
            if (zContainsToggleWidget && view2 == null) {
                view2 = view4;
            }
            int iScoreRowTexts = scoreRowTexts(view4, strTrim, listBuildKeywordTokens);
            if (iScoreRowTexts <= 0) {
                i = i2;
                view4 = view3;
            } else {
                i = (zContainsToggleWidget ? 20 : 0) + iScoreRowTexts;
                if (i <= i2) {
                    i = i2;
                    view4 = view3;
                }
            }
            i2 = i;
            view3 = view4;
        }
        if (view3 == null || i2 < 45) {
            if (!z || arrayList.size() > 5) {
                view2 = null;
            }
            return view2;
        }
        return view3;
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0072  */
    private static void collectCandidateRows(View view, int i, int i2, int i3, List<View> list) {
        boolean z = true;
        if (view != null && view.getVisibility() == 0 && (view instanceof ViewGroup)) {
            ViewGroup viewGroup = (ViewGroup) view;
            int height = viewGroup.getHeight();
            boolean z2 = height >= i && height <= i2 && viewGroup.getWidth() >= i3;
            if (viewGroup.getParent() instanceof ViewGroup) {
                String name = viewGroup.getParent().getClass().getName();
                if (!name.contains("RecyclerView") && !name.contains("ListView") && !name.contains("LinearLayout")) {
                    z = false;
                }
            } else {
                z = false;
            }
            if (z2 && z && (viewGroup.isClickable() || containsToggleWidget(viewGroup))) {
                list.add(viewGroup);
                return;
            }
            for (int i4 = 0; i4 < viewGroup.getChildCount(); i4++) {
                collectCandidateRows(viewGroup.getChildAt(i4), i, i2, i3, list);
            }
        }
    }

    private static boolean containsToggleWidget(View view) {
        if (view == null || view.getVisibility() != 0) {
            return false;
        }
        if (view instanceof CompoundButton) {
            return true;
        }
        String simpleName = view.getClass().getSimpleName();
        if (simpleName.contains("Switch") || simpleName.contains("CheckBox")) {
            return true;
        }
        if (!(view instanceof ViewGroup)) {
            return false;
        }
        ViewGroup viewGroup = (ViewGroup) view;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            if (containsToggleWidget(viewGroup.getChildAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static int scoreRowTexts(View view, String str, List<String> list) {
        int i;
        if (view == null || view.getVisibility() != 0) {
            return 0;
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text == null || text.length() <= 0) {
                return 0;
            }
            String lowerCase = text.toString().trim().toLowerCase(Locale.ROOT);
            if (lowerCase.isEmpty()) {
                return 0;
            }
            if (lowerCase.equals(str)) {
                return 120;
            }
            if (str.length() >= 2 && lowerCase.contains(str)) {
                return Math.max(0, 90);
            }
            if (lowerCase.length() >= 3 && str.contains(lowerCase)) {
                return Math.max(0, 70);
            }
            Iterator<String> it = list.iterator();
            int i2 = 0;
            while (it.hasNext()) {
                i2 = lowerCase.contains(it.next()) ? i2 + 1 : i2;
            }
            if (i2 >= 2) {
                return Math.max(0, 80);
            }
            if (i2 == 1) {
                return Math.max(0, 45);
            }
            return 0;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            i = 0;
            for (int i3 = 0; i3 < viewGroup.getChildCount(); i3++) {
                int iScoreRowTexts = scoreRowTexts(viewGroup.getChildAt(i3), str, list);
                if (iScoreRowTexts > i) {
                    i = iScoreRowTexts;
                }
                if (i >= 120) {
                    return 120;
                }
            }
        } else {
            i = 0;
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void flashTargetRow(final View view) {
        if (view != null && Build.VERSION.SDK_INT >= 23) {
            try {
                float f = view.getResources().getDisplayMetrics().density;
                boolean z = (view.getResources().getConfiguration().uiMode & 48) == 32;
                final Drawable foreground = view.getForeground();
                final GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(f * 14.0f);
                gradientDrawable.setColor(z ? 989855743 : 771783423);
                gradientDrawable.setAlpha(0);
                view.setForeground(gradientDrawable);
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                valueAnimatorOfFloat.setDuration(780L);
                valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.6
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fSin = (float) Math.sin(((double) ((Float) valueAnimator.getAnimatedValue()).floatValue()) * 3.141592653589793d * 2.0d);
                        gradientDrawable.setAlpha(Math.round(fSin * 255.0f * fSin));
                        view.invalidate();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.SettingsSearchHighlightHook.7
                    private void restore() {
                        try {
                            if (view.getForeground() == gradientDrawable) {
                                view.setForeground(foreground);
                            }
                        } catch (Throwable th) {
                        }
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        restore();
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animator) {
                        restore();
                    }
                });
                valueAnimatorOfFloat.start();
            } catch (Throwable th) {
            }
        }
    }
}
