package dev.openklimt.launcher;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.StyleSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Xml;
import android.view.InputEvent;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.OverScroller;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import dev.openklimt.ui.AppStrings;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes.dex */
public class BetterGlobalSearchHook {
    private static final String KEY_ENABLE = "enable_better_global_search";
    private static final String KEY_HISTORY = "search_history_v1";
    private static final String KEY_RECENT_APPS = "recent_apps_v1";
    private static final String LAUNCHER_PREFS = "openklimt_better_search_prefs";
    private static final int MAX_HISTORY = 10;
    private static final int MAX_RECENT_APPS = 6;
    private static final String PREF_NAME = "klimt_camera_prefs";
    private static final String TAG = "[OpenKlimtBetterSearch] ";
    private static boolean sFrameRateReflectInit;
    private static XSharedPreferences sPrefs;
    private static Method sSetRequestedFrameRateMethod;
    private static long sLastReloadMs = 0;
    private static WeakReference<Activity> sLauncherActivity = new WeakReference<>(null);
    private static WeakReference<View> sStockIndicator = new WeakReference<>(null);
    private static WeakReference<LauncherFloatingPill> sFloatingPill = new WeakReference<>(null);
    private static WeakReference<ViewGroup> sPreDrawHost = new WeakReference<>(null);
    private static WeakReference<LauncherSearchMorph> sActiveMorph = new WeakReference<>(null);
    private static boolean sSuppressStockPill = false;
    private static List<AppItem> sCachedApps = null;
    private static boolean sAppsLoading = false;
    private static final ExecutorService sMediaSearchExec = Executors.newSingleThreadExecutor();
    private static volatile boolean sTorchOn = false;
    private static volatile boolean sSysUiStateSynced = false;
    private static volatile boolean sSysUiWifiOn = false;
    private static volatile boolean sSysUiBtOn = false;
    private static volatile int sSysUiRinger = 2;
    private static Context sSysUiCtx = null;
    private static volatile List<NewsItem> sCachedNews = null;
    private static volatile long sNewsLastFetchMs = 0;
    private static volatile boolean sNewsLoading = false;
    private static final Map<String, Bitmap> sNewsThumbCache = Collections.synchronizedMap(new LinkedHashMap<String, Bitmap>(32, 0.75f, true) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.1
        @Override // java.util.LinkedHashMap
        protected boolean removeEldestEntry(Map.Entry<String, Bitmap> entry) {
            return size() > 40;
        }
    });
    private static final ToggleItem[] SYSTEM_TOGGLES = {new ToggleItem("Flashlight", "Фонарик", "Toggle torch", "Переключить фонарик", "", "flashlight torch light lamp фонарик фонарь свет", "TORCH"), new ToggleItem("Wi-Fi", "Wi-Fi", "Wireless networks", "Беспроводные сети", "", "wifi wi-fi wireless internet wlan вайфай интернет сеть", "android.settings.WIFI_SETTINGS"), new ToggleItem("Bluetooth", "Bluetooth", "Connected devices", "Подключённые устройства", "", "bluetooth bt headphones earbuds блютуз наушники устройства", "android.settings.BLUETOOTH_SETTINGS"), new ToggleItem("Sound & Vibration", "Звук и вибрация", "Ringer, volume, haptics", "Режим звука, громкость, вибро", "", "sound volume audio vibration ringtone mute silent haptic звук громкость вибрация рингтон беззвучный", "android.settings.SOUND_SETTINGS"), new ToggleItem("Auto-Rotate", "Автоповорот экрана", "Display & brightness", "Экран и яркость", "", "auto rotate rotation screen orientation portrait landscape автоповорот поворот ориентация", "AUTO_ROTATE"), new ToggleItem("Hotspot & Tethering", "Точка доступа", "Connection & sharing", "Подключение и общий доступ", "", "hotspot tether tethering share modem точка доступа модем раздача", "android.settings.WIRELESS_SETTINGS"), new ToggleItem("Mobile Network", "Мобильная сеть", "SIM & cellular data", "SIM и передача данных", "", "mobile cellular data sim 5g 4g lte сеть мобильная сим интернет трафик", "android.settings.DATA_USAGE_SETTINGS"), new ToggleItem("Airplane Mode", "Режим полёта", "Disable wireless radios", "Отключить беспроводную связь", "", "airplane flight mode plane полёт авиарежим самолёт", "android.settings.AIRPLANE_MODE_SETTINGS"), new ToggleItem("Dark Mode", "Тёмный режим", "Display & brightness", "Экран и яркость", "", "dark mode night theme black тёмный режим тёмная тема ночной", "android.settings.DISPLAY_SETTINGS"), new ToggleItem("Screen Refresh Rate", "Частота обновления экрана", "Display & brightness", "Экран и яркость", "", "refresh rate 120hz 60hz 90hz 144hz hz smoothness частота обновления герцовка плавность", "android.settings.DISPLAY_SETTINGS"), new ToggleItem("Eye Comfort", "Защита зрения", "Display & brightness", "Экран и яркость", "", "eye comfort night light blue filter reading защита зрения фильтр синего ночной свет", "android.settings.NIGHT_DISPLAY_SETTINGS"), new ToggleItem("Display & Brightness", "Экран и яркость", "Brightness, font, auto-off", "Яркость, шрифт, автоотключение", "", "display brightness screen font size timeout экран яркость дисплей шрифт", "android.settings.DISPLAY_SETTINGS"), new ToggleItem("Always-On Display", "Всегда включённый экран", "Wallpaper & style", "Обои и стиль", "", "aod always on display ambient clock всегда включённый экран часы", "android.settings.DISPLAY_SETTINGS"), new ToggleItem("Wallpaper & Style", "Обои и стиль", "Wallpapers, icons & colors", "Обои, значки и цвета", "", "wallpaper theme style icons colors обои тема стиль значки цвета", "android.intent.action.SET_WALLPAPER"), new ToggleItem("Do Not Disturb", "Не беспокоить", "Sound & vibration", "Звук и вибрация", "", "dnd do not disturb silent quiet sleep не беспокоить тихий режим сон", "android.settings.ZEN_MODE_SETTINGS"), new ToggleItem("Battery", "Батарея", "Power usage & charging", "Расход и зарядка", "", "battery power charging health energy батарея аккумулятор заряд питание", "android.intent.action.POWER_USAGE_SUMMARY"), new ToggleItem("Power Saving Mode", "Режим энергосбережения", "Battery", "Батарея", "", "battery saver power saving eco энергосбережение экономия заряда", "android.settings.BATTERY_SAVER_SETTINGS"), new ToggleItem("Storage", "Память", "Space & cleanup", "Хранилище и очистка", "", "storage memory space disk cleanup cache память хранилище место кэш очистка", "android.settings.INTERNAL_STORAGE_SETTINGS"), new ToggleItem("RAM Expansion", "Расширение ОЗУ", "About device", "Об устройстве", "", "ram expansion virtual memory swap озу расширение оперативная память", "android.settings.DEVICE_INFO_SETTINGS"), new ToggleItem("Location (GPS)", "Геолокация (GPS)", "Location services & accuracy", "Службы местоположения", "", "location gps maps navigation геолокация местоположение навигация", "android.settings.LOCATION_SOURCE_SETTINGS"), new ToggleItem("NFC", "NFC", "Connection & sharing", "Подключение и общий доступ", "", "nfc pay contactless tap google pay оплата бесконтактная", "android.settings.NFC_SETTINGS"), new ToggleItem("Private DNS", "Частный DNS", "Connection & sharing", "Подключение и общий доступ", "", "private dns adguard doh tls частный днс", "android.settings.WIRELESS_SETTINGS"), new ToggleItem("Cast & Screencast", "Трансляция экрана", "Connection & sharing", "Подключение и общий доступ", "", "cast mirror screen share tv wireless display трансляция экран телевизор", "android.settings.CAST_SETTINGS"), new ToggleItem("Notifications & Status Bar", "Уведомления и строка состояния", "App alerts & badges", "Оповещения и значки", "", "notifications alerts status bar badge уведомления оповещения строка состояния значки", "android.settings.ALL_APPS_NOTIFICATION_SETTINGS"), new ToggleItem("App Management", "Управление приложениями", "Apps", "Приложения", "", "apps applications permissions uninstall приложения разрешения удалить", "android.settings.APPLICATION_SETTINGS"), new ToggleItem("Default Apps", "Приложения по умолчанию", "Apps", "Приложения", "", "default apps browser launcher sms phone по умолчанию браузер лаунчер", "android.settings.MANAGE_DEFAULT_APPS_SETTINGS"), new ToggleItem("Home Screen & Lock Screen", "Главный экран и экран блокировки", "Launcher & layout", "Лаунчер и сетка", "", "home launcher desktop lock screen рабочий стол главный экран лаунчер блокировка", "android.settings.HOME_SETTINGS"), new ToggleItem("Fingerprint & Face", "Отпечаток пальца и лицо", "Security & privacy", "Безопасность и конфиденциальность", "", "fingerprint face unlock biometrics password pin отпечаток лицо биометрия пароль", "android.settings.SECURITY_SETTINGS"), new ToggleItem("Security & Privacy", "Безопасность и конфиденциальность", "Password, permissions & protection", "Пароль, разрешения и защита", "", "security privacy password permissions безопасность конфиденциальность приватность разрешения", "android.settings.PRIVACY_SETTINGS"), new ToggleItem("VPN", "VPN", "Connection & sharing", "Подключение и общий доступ", "", "vpn proxy tunnel впн прокси", "android.settings.VPN_SETTINGS"), new ToggleItem("Developer Options", "Для разработчиков", "Additional settings", "Дополнительные настройки", "", "developer options adb usb debugging dev разработчиков отладка юсб", "android.settings.APPLICATION_DEVELOPMENT_SETTINGS"), new ToggleItem("USB Debugging", "Отладка по USB", "Developer options", "Для разработчиков", "", "usb debugging adb developer отладка юсб адб", "android.settings.APPLICATION_DEVELOPMENT_SETTINGS"), new ToggleItem("Language & Region", "Язык и регион", "Additional settings", "Дополнительные настройки", "", "language locale region язык регион локаль", "android.settings.LOCALE_SETTINGS"), new ToggleItem("Keyboard & Input", "Клавиатура и ввод", "Additional settings", "Дополнительные настройки", "", "keyboard input gboard typing autofill клавиатура ввод печать", "android.settings.INPUT_METHOD_SETTINGS"), new ToggleItem("Date & Time", "Дата и время", "Additional settings", "Дополнительные настройки", "", "date time clock timezone дата время часы пояс", "android.settings.DATE_SETTINGS"), new ToggleItem("System Navigation & Gestures", "Системная навигация и жесты", "Additional settings", "Дополнительные настройки", "", "navigation gestures buttons swipe back навигация жесты кнопки", "android.settings.SETTINGS"), new ToggleItem("Accessibility", "Спец. возможности", "Additional settings", "Дополнительные настройки", "", "accessibility talkback zoom captions спец возможности доступность", "android.settings.ACCESSIBILITY_SETTINGS"), new ToggleItem("Accounts & Sync", "Аккаунты и синхронизация", "Users & accounts", "Пользователи и аккаунты", "", "accounts sync google user аккаунты синхронизация учётные записи", "android.settings.SYNC_SETTINGS"), new ToggleItem("System Update", "Обновление ПО", "About device", "Об устройстве", "", "update software system ota firmware обновление система прошивка", "android.settings.SYSTEM_UPDATE_SETTINGS"), new ToggleItem("About Device", "Об устройстве", "Device name, ColorOS & version", "Версия ColorOS, модель и характеристики", "", "about phone device version model info specs release о телефоне об устройстве версия модель", "android.settings.DEVICE_INFO_SETTINGS")};
    private static boolean sDragLayerCapturedPill = false;
    private static Object[] sPullBgBlurEffects = null;
    private static Method sPullCreateBlurMethod = null;
    private static Method sPullSetRenderEffectMethod = null;
    private static boolean sPullBlurReflectInit = false;
    private static WeakReference<View> sLastPullBlurredView = new WeakReference<>(null);
    private static volatile boolean sHomePullActive = false;
    private static int sSavedStockD0 = 0;
    private static Object sSavedStockJ0 = null;
    private static boolean sHasSavedStockGlass = false;
    private static long sBreenoFadeInUntilMs = 0;
    private static long sLastPillRipMs = 0;
    private static volatile long sAppsLastLoadMs = 0;
    private static volatile List<AppItem> sCachedSuggestedApps = null;
    private static volatile boolean sPkgReceiverRegistered = false;
    private static volatile Drawable[] sQuickSettingsIcons = null;
    private static volatile Drawable sCachedSettingsAppIcon = null;
    private static volatile List<ToggleItem> sCachedRomSettings = null;
    private static final ConcurrentHashMap<String, Drawable> sPkgIconCache = new ConcurrentHashMap<>();
    private static volatile Drawable sCachedMediaOutputIcon = null;
    private static final Typeface sMediumTypeface = Typeface.create("sans-serif-medium", 0);

    private static final class AppItem {
        final String className;
        final Drawable icon;
        final String label;
        final String labelLower;
        final String packageName;

        AppItem(String str, String str2, String str3, Drawable drawable) {
            this.label = str == null ? str2 : str;
            this.labelLower = this.label.toLowerCase(Locale.ROOT);
            this.packageName = str2;
            this.className = str3;
            this.icon = drawable;
        }
    }

    private static Context getSysUiContext(Context context) {
        if (sSysUiCtx != null) {
            return sSysUiCtx;
        }
        if (context == null) {
            return null;
        }
        try {
            sSysUiCtx = context.getApplicationContext().createPackageContext("com.android.systemui", 2);
        } catch (Throwable th) {
        }
        return sSysUiCtx;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Drawable loadSysUiDrawable(Context context, int i, String... strArr) {
        int identifier;
        Drawable drawable;
        Context sysUiContext = getSysUiContext(context);
        if (sysUiContext == null || strArr == null) {
            return null;
        }
        Resources resources = sysUiContext.getResources();
        for (String str : strArr) {
            if (str != null && !str.isEmpty() && (identifier = resources.getIdentifier(str, "drawable", "com.android.systemui")) != 0 && (drawable = resources.getDrawable(identifier, sysUiContext.getTheme())) != null) {
                Drawable drawableMutate = drawable.mutate();
                if (i != 0) {
                    drawableMutate.setColorFilter(i, PorterDuff.Mode.SRC_IN);
                    return drawableMutate;
                }
                return drawableMutate;
            }
        }
        return null;
    }

    private static final class NewsItem {
        String imageUrl;
        final String link;
        final long pubTimeMs;
        final String source;
        final String title;

        NewsItem(String str, String str2, String str3, long j, String str4) {
            this.title = str;
            this.link = str2;
            this.source = str3;
            this.pubTimeMs = j;
            this.imageUrl = str4;
        }
    }

    /* JADX WARN: Code duplicated, block: B:26:0x0066  */
    /* JADX WARN: Code duplicated, block: B:28:0x006c  */
    private static String resolveNewsRegionCountry(Context ctx, String lang) {
        if (ctx != null) {
            try {
                android.telephony.TelephonyManager tm = (android.telephony.TelephonyManager) ctx.getSystemService("phone");
                if (tm != null) {
                    String netIso = tm.getNetworkCountryIso();
                    if (netIso != null && netIso.trim().length() == 2) {
                        return netIso.trim().toUpperCase(java.util.Locale.US);
                    }
                    String simIso = tm.getSimCountryIso();
                    if (simIso != null && simIso.trim().length() == 2) {
                        return simIso.trim().toUpperCase(java.util.Locale.US);
                    }
                }
            } catch (Throwable ignored) {}
            try {
                String acctCountry = android.provider.Settings.System.getString(
                        ctx.getContentResolver(), "COM.PLATFORM.ACCOUNT.USERCENTER_ACCOUNT_COUNTRY");
                if (acctCountry != null && acctCountry.trim().length() == 2) {
                    return acctCountry.trim().toUpperCase(java.util.Locale.US);
                }
            } catch (Throwable ignored) {}
        }
        java.util.Locale def = java.util.Locale.getDefault();
        if (def != null && def.getCountry() != null && def.getCountry().length() == 2) {
            return def.getCountry().toUpperCase(java.util.Locale.US);
        }
        return "ru".equals(lang) ? "RU" : "US";
    }

    private static String fetchUrlTextSync(String str, int i) throws Throwable {
        Throwable th;
        InputStream inputStream;
        HttpURLConnection httpURLConnection;
        InputStream inputStream2 = null;
        HttpURLConnection httpURLConnection2 = null;
        InputStream inputStream3 = null;
        try {
            httpURLConnection2 = (HttpURLConnection) new URL(str).openConnection();
            try {
                httpURLConnection2.setConnectTimeout(i);
                httpURLConnection2.setReadTimeout(i);
                httpURLConnection2.setInstanceFollowRedirects(true);
                httpURLConnection2.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36");
                if (httpURLConnection2.getResponseCode() != 200) {
                    if (0 != 0) {
                        try {
                            inputStream3.close();
                        } catch (Throwable th2) {
                        }
                    }
                    if (httpURLConnection2 != null) {
                        try {
                            httpURLConnection2.disconnect();
                        } catch (Throwable th3) {
                        }
                    }
                    return null;
                }
                inputStream2 = httpURLConnection2.getInputStream();
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[8192];
                    do {
                        int i2 = inputStream2.read(bArr);
                        if (i2 == -1) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, i2);
                    } while (byteArrayOutputStream.size() <= 4194304);
                    String string = byteArrayOutputStream.toString("UTF-8");
                    if (inputStream2 != null) {
                        try {
                            inputStream2.close();
                        } catch (Throwable th4) {
                        }
                    }
                    if (httpURLConnection2 != null) {
                        try {
                            httpURLConnection2.disconnect();
                        } catch (Throwable th5) {
                        }
                    }
                    return string;
                } catch (Throwable th6) {
                    th = th6;
                    inputStream = inputStream2;
                    httpURLConnection = httpURLConnection2;
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable th7) {
                        }
                    }
                    if (httpURLConnection == null) {
                        throw th;
                    }
                    try {
                        httpURLConnection.disconnect();
                        throw th;
                    } catch (Throwable th8) {
                        throw th;
                    }
                }
            } catch (Throwable th9) {
                th = th9;
                inputStream = null;
                httpURLConnection = httpURLConnection2;
            }
        } catch (Throwable th10) {
            th = th10;
            inputStream = null;
            httpURLConnection = null;
        }
        if (inputStream2 != null) {
            try {
                inputStream2.close();
            } catch (Throwable th11) {
            }
        }
        if (httpURLConnection2 != null) {
            try {
                httpURLConnection2.disconnect();
            } catch (Throwable th12) {
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap fetchNewsBitmapSync(String str) throws Throwable {
        Throwable th;
        InputStream inputStream;
        HttpURLConnection httpURLConnection;
        InputStream inputStream2 = null;
        HttpURLConnection httpURLConnection2 = null;
        if (str == null || str.isEmpty()) {
            return null;
        }
        Bitmap bitmap = sNewsThumbCache.get(str);
        if (bitmap != null && !bitmap.isRecycled()) {
            return bitmap;
        }
        InputStream inputStream3 = null;
        try {
            httpURLConnection2 = (HttpURLConnection) new URL(str).openConnection();
            try {
                httpURLConnection2.setConnectTimeout(4500);
                httpURLConnection2.setReadTimeout(4500);
                httpURLConnection2.setInstanceFollowRedirects(true);
                httpURLConnection2.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36");
                if (httpURLConnection2.getResponseCode() != 200) {
                    if (0 != 0) {
                        try {
                            inputStream3.close();
                        } catch (Throwable th2) {
                        }
                    }
                    if (httpURLConnection2 != null) {
                        try {
                            httpURLConnection2.disconnect();
                        } catch (Throwable th3) {
                        }
                    }
                    return null;
                }
                inputStream = httpURLConnection2.getInputStream();
                try {
                    Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStream);
                    if (bitmapDecodeStream != null) {
                        sNewsThumbCache.put(str, bitmapDecodeStream);
                    }
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable th4) {
                        }
                    }
                    if (httpURLConnection2 != null) {
                        try {
                            httpURLConnection2.disconnect();
                        } catch (Throwable th5) {
                        }
                    }
                    return bitmapDecodeStream;
                } catch (Throwable th6) {
                    th = th6;
                    httpURLConnection = httpURLConnection2;
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable th7) {
                        }
                    }
                    if (httpURLConnection == null) {
                        throw th;
                    }
                    try {
                        httpURLConnection.disconnect();
                        throw th;
                    } catch (Throwable th8) {
                        throw th;
                    }
                }
            } catch (Throwable th9) {
                th = th9;
                inputStream = null;
                httpURLConnection = httpURLConnection2;
            }
        } catch (Throwable th10) {
            th = th10;
            inputStream = null;
            httpURLConnection = null;
        }
        if (inputStream2 != null) {
            try {
                inputStream2.close();
            } catch (Throwable th11) {
            }
        }
        if (httpURLConnection2 != null) {
            try {
                httpURLConnection2.disconnect();
            } catch (Throwable th12) {
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:175:0x03da  */
    public static List<NewsItem> fetchGoogleNewsSync(Context context) throws Throwable {
        InputStream inputStream = null;
        Throwable th = null;
        String strFetchUrlTextSync;
        int iLastIndexOf;
        String str;
        String attributeValue;
        String strNextText;
        String strNextText2;
        String strNextText3;
        ArrayList<NewsItem> arrayList = new ArrayList();
        HttpURLConnection httpURLConnection = null;
        InputStream inputStream2 = null;
        try {
            Locale locale = Locale.getDefault();
            String lowerCase = (locale == null || locale.getLanguage() == null || locale.getLanguage().isEmpty()) ? AppStrings.LANG_EN : locale.getLanguage().toLowerCase(Locale.US);
            String strResolveNewsRegionCountry = resolveNewsRegionCountry(context, lowerCase);
            httpURLConnection = (HttpURLConnection) new URL("https://news.google.com/rss?hl=" + lowerCase + "&gl=" + strResolveNewsRegionCountry + "&ceid=" + strResolveNewsRegionCountry + ":" + lowerCase).openConnection();
            httpURLConnection.setConnectTimeout(6500);
            httpURLConnection.setReadTimeout(6500);
            httpURLConnection.setInstanceFollowRedirects(true);
            httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36");
            if (httpURLConnection.getResponseCode() != 200) {
                if (0 != 0) {
                    try {
                        inputStream2.close();
                    } catch (Throwable th0) {
                    }
                }
                if (httpURLConnection != null) {
                    try {
                        httpURLConnection.disconnect();
                    } catch (Throwable th2) {
                    }
                }
                return arrayList;
            }
            inputStream = httpURLConnection.getInputStream();
            try {
                try {
                    XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
                    xmlPullParserNewPullParser.setFeature("http://xmlpull.org/v1/doc/features.html#process-namespaces", false);
                    xmlPullParserNewPullParser.setInput(inputStream, "UTF-8");
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US);
                    boolean z = false;
                    String str2 = null;
                    String str3 = null;
                    String str4 = null;
                    String str5 = null;
                    String str6 = null;
                    long time = 0;
                    for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1 && arrayList.size() < 20; eventType = xmlPullParserNewPullParser.next()) {
                        if (eventType == 2) {
                            String name = xmlPullParserNewPullParser.getName();
                            if ("item".equalsIgnoreCase(name)) {
                                strNextText3 = null;
                                strNextText2 = null;
                                strNextText = null;
                                attributeValue = null;
                                str6 = null;
                                time = 0;
                                z = true;
                            } else if (!z) {
                                attributeValue = str5;
                                strNextText = str4;
                                strNextText2 = str3;
                                strNextText3 = str2;
                            } else if ("title".equalsIgnoreCase(name)) {
                                strNextText3 = xmlPullParserNewPullParser.nextText();
                                attributeValue = str5;
                                strNextText = str4;
                                strNextText2 = str3;
                            } else if ("link".equalsIgnoreCase(name)) {
                                strNextText2 = xmlPullParserNewPullParser.nextText();
                                attributeValue = str5;
                                strNextText = str4;
                                strNextText3 = str2;
                            } else if ("source".equalsIgnoreCase(name)) {
                                attributeValue = xmlPullParserNewPullParser.getAttributeValue(null, "url");
                                strNextText = xmlPullParserNewPullParser.nextText();
                                strNextText2 = str3;
                                strNextText3 = str2;
                            } else if ("media:content".equalsIgnoreCase(name) || "enclosure".equalsIgnoreCase(name)) {
                                String attributeValue2 = xmlPullParserNewPullParser.getAttributeValue(null, "url");
                                if (attributeValue2 != null && attributeValue2.startsWith("http")) {
                                    str6 = attributeValue2;
                                }
                                attributeValue = str5;
                                strNextText = str4;
                                strNextText2 = str3;
                                strNextText3 = str2;
                            } else if ("pubDate".equalsIgnoreCase(name)) {
                                try {
                                    Date date = simpleDateFormat.parse(xmlPullParserNewPullParser.nextText());
                                    if (date != null) {
                                        time = date.getTime();
                                    }
                                    attributeValue = str5;
                                    strNextText = str4;
                                    strNextText2 = str3;
                                    strNextText3 = str2;
                                } catch (Throwable th3) {
                                    attributeValue = str5;
                                    strNextText = str4;
                                    strNextText2 = str3;
                                    strNextText3 = str2;
                                }
                            } else {
                                attributeValue = str5;
                                strNextText = str4;
                                strNextText2 = str3;
                                strNextText3 = str2;
                            }
                            str5 = attributeValue;
                            str4 = strNextText;
                            str3 = strNextText2;
                            str2 = strNextText3;
                        } else if (eventType == 3 && "item".equalsIgnoreCase(xmlPullParserNewPullParser.getName())) {
                            if (z && str2 != null && !str2.trim().isEmpty() && str3 != null && !str3.trim().isEmpty()) {
                                String strTrim = str2.trim();
                                String strTrim2 = str4 != null ? str4.trim() : "";
                                if (!strTrim2.isEmpty() && strTrim.endsWith(" - " + strTrim2)) {
                                    strTrim = strTrim.substring(0, (strTrim.length() - strTrim2.length()) - 3).trim();
                                } else if (strTrim2.isEmpty() && (iLastIndexOf = strTrim.lastIndexOf(" - ")) > 12 && iLastIndexOf < strTrim.length() - 3) {
                                    strTrim2 = strTrim.substring(iLastIndexOf + 3).trim();
                                    strTrim = strTrim.substring(0, iLastIndexOf).trim();
                                }
                                if (str6 != null || str5 == null || str5.isEmpty()) {
                                    str = str6;
                                } else {
                                    try {
                                        String host = Uri.parse(str5).getHost();
                                        if (host != null && !host.isEmpty()) {
                                            str6 = "https://www.google.com/s2/favicons?domain=" + Uri.encode(host) + "&sz=128";
                                        }
                                        str = str6;
                                    } catch (Throwable th4) {
                                        str = str6;
                                    }
                                }
                                arrayList.add(new NewsItem(strTrim, str3.trim(), strTrim2, time, str));
                                str6 = str;
                            }
                            z = false;
                        }
                    }
                    if (!arrayList.isEmpty() && (strFetchUrlTextSync = fetchUrlTextSync("https://news.google.com/home?hl=" + lowerCase + "&gl=" + strResolveNewsRegionCountry + "&ceid=" + strResolveNewsRegionCountry + ":" + lowerCase, 5000)) != null && !strFetchUrlTextSync.isEmpty()) {
                        Pattern patternCompile = Pattern.compile("/api/attachments/[A-Za-z0-9_=-]+");
                        for (NewsItem newsItem : arrayList) {
                            int iIndexOf = -1;
                            int iIndexOf2 = newsItem.link.indexOf("/articles/");
                            if (iIndexOf2 > 0) {
                                String strSubstring = newsItem.link.substring(iIndexOf2 + MAX_HISTORY);
                                int iIndexOf3 = strSubstring.indexOf(63);
                                if (iIndexOf3 > 0) {
                                    strSubstring = strSubstring.substring(0, iIndexOf3);
                                }
                                if (strSubstring.length() >= 20) {
                                    iIndexOf = strFetchUrlTextSync.indexOf(strSubstring.substring(0, 20));
                                }
                            }
                            if (iIndexOf < 0 && newsItem.title.length() >= 18) {
                                iIndexOf = strFetchUrlTextSync.indexOf(newsItem.title.substring(0, Math.min(26, newsItem.title.length())));
                            }
                            if (iIndexOf >= 0) {
                                Matcher matcher = patternCompile.matcher(strFetchUrlTextSync.substring(Math.max(0, iIndexOf - 2200), Math.min(strFetchUrlTextSync.length(), iIndexOf + 2200)));
                                if (matcher.find()) {
                                    String strGroup = matcher.group();
                                    int iIndexOf4 = strGroup.indexOf("=-w");
                                    if (iIndexOf4 > 0) {
                                        strGroup = strGroup.substring(0, iIndexOf4) + "=-w200-h200-p-df";
                                    }
                                    newsItem.imageUrl = "https://news.google.com" + strGroup;
                                }
                            }
                        }
                    }
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable th5) {
                        }
                    }
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (Throwable th6) {
                        }
                    }
                } catch (Throwable th7) {
                    th = th7;
                    inputStream2 = inputStream;
                    try {
                        XposedBridge.log("[OpenKlimtBetterSearch] fetchGoogleNewsSync error: " + th);
                        if (inputStream2 != null) {
                            try {
                                inputStream2.close();
                            } catch (Throwable th8) {
                            }
                        }
                        if (httpURLConnection != null) {
                            try {
                                httpURLConnection.disconnect();
                            } catch (Throwable th9) {
                            }
                        }
                    } catch (Throwable th10) {
                        th = th10;
                        inputStream = inputStream2;
                    }
                }
                return arrayList;
            } catch (Throwable th11) {
                th = th11;
            }
        } catch (Throwable th12) {
            th = th12;
        }
        if (inputStream != null) {
            try {
                inputStream.close();
            } catch (Throwable th13) {
            }
        }
        if (httpURLConnection == null) {
            throw th;
        }
        try {
            httpURLConnection.disconnect();
            throw th;
        } catch (Throwable th14) {
            throw th;
        }
    }

    private static final class ToggleItem {
        final String action;
        final String glyph;
        final String keywords;
        final String subEn;
        final String subRu;
        final String targetCls;
        final String targetPkg;
        final String titleEn;
        final String titleRu;

        ToggleItem(String str, String str2, String str3, String str4, String str5, String str6, String str7) {
            this(str, str2, str3, str4, str5, str6, str7, null, null);
        }

        ToggleItem(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, String str9) {
            this.titleEn = str;
            this.titleRu = str2;
            this.subEn = str3;
            this.subRu = str4;
            this.glyph = str5;
            this.keywords = str6.toLowerCase(Locale.ROOT);
            this.action = str7;
            this.targetPkg = str8;
            this.targetCls = str9;
        }

        boolean matches(String str) {
            return this.titleEn.toLowerCase(Locale.ROOT).contains(str) || this.titleRu.toLowerCase(Locale.ROOT).contains(str) || this.subEn.toLowerCase(Locale.ROOT).contains(str) || this.subRu.toLowerCase(Locale.ROOT).contains(str) || this.keywords.contains(str);
        }
    }

    private static final class InstantAnswer {
        final String copyValue;
        final String displayValue;
        final String labelEn;
        final String labelRu;

        InstantAnswer(String str, String str2, String str3, String str4) {
            this.displayValue = str;
            this.copyValue = str2;
            this.labelEn = str3;
            this.labelRu = str4;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static InstantAnswer evalInstantAnswer(String str) {
        boolean z;
        if (str == null) {
            return null;
        }
        String strTrim = str.trim();
        if (strTrim.length() < 2 || strTrim.length() > 80) {
            return null;
        }
        InstantAnswer instantAnswerEvalUnitConversion = evalUnitConversion(strTrim);
        if (instantAnswerEvalUnitConversion == null) {
            String strReplaceAll = strTrim.replace(',', '.').replace((char) 215, '*').replace((char) 247, '/').replace((char) 8722, '-').replace((char) 8211, '-').replaceAll("(?i)(\\d+(?:\\.\\d+)?)\\s*%\\s*(?:of|от)\\s*(\\d+(?:\\.\\d+)?)", "(($1/100)*$2)").replaceAll("(\\d+(?:\\.\\d+)?)\\s*([+-])\\s*(\\d+(?:\\.\\d+)?)\\s*%", "($1$2($1*$3/100))");
            int i = 0;
            boolean z2 = false;
            boolean z3 = false;
            while (i < strReplaceAll.length()) {
                char cCharAt = strReplaceAll.charAt(i);
                if (cCharAt < '0' || cCharAt > '9') {
                    z = (cCharAt == '+' || cCharAt == '-' || cCharAt == '*' || cCharAt == '/' || cCharAt == '^' || cCharAt == '%' || cCharAt == '(') ? true : z2;
                } else {
                    z = z2;
                    z3 = true;
                }
                i++;
                z2 = z;
            }
            if (!z3 || !z2) {
                return null;
            }
            try {
                double d = new MathExprParser(strReplaceAll).parse();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    return null;
                }
                String calcNumber = formatCalcNumber(d);
                return new InstantAnswer("= " + calcNumber, calcNumber, "Calculator • Tap to copy", "Калькулятор • Нажмите для копирования");
            } catch (Throwable th) {
                return null;
            }
        }
        return instantAnswerEvalUnitConversion;
    }

    private static String formatCalcNumber(double d) {
        if (Math.abs(d - Math.rint(d)) < 1.0E-9d && Math.abs(d) < 1.0E15d) {
            return String.format(Locale.US, "%,d", Long.valueOf(Math.round(d)));
        }
        String strSubstring = String.format(Locale.US, "%.6f", Double.valueOf(d));
        while (strSubstring.contains(".")) {
            if (strSubstring.endsWith("0") || strSubstring.endsWith(".")) {
                strSubstring = strSubstring.substring(0, strSubstring.length() - 1);
            } else {
                return strSubstring;
            }
        }
        return strSubstring;
    }

    private static InstantAnswer evalUnitConversion(String str) {
        String str2;
        Matcher matcher = Pattern.compile("^(-?\\d+(?:\\.\\d+)?)\\s*([a-zа-я°]+)\\s+(?:to|in|в|->|=)\\s+([a-zа-я°]+)$").matcher(str.toLowerCase(Locale.ROOT).replace(',', '.').trim());
        if (!matcher.matches()) {
            return null;
        }
        try {
            double d = Double.parseDouble(matcher.group(1));
            String strNormalizeUnit = normalizeUnit(matcher.group(2));
            String strNormalizeUnit2 = normalizeUnit(matcher.group(3));
            if (strNormalizeUnit == null || strNormalizeUnit2 == null || strNormalizeUnit.equals(strNormalizeUnit2)) {
                return null;
            }
            if (("c".equals(strNormalizeUnit) || "f".equals(strNormalizeUnit) || "k".equals(strNormalizeUnit)) && ("c".equals(strNormalizeUnit2) || "f".equals(strNormalizeUnit2) || "k".equals(strNormalizeUnit2))) {
                if (!"c".equals(strNormalizeUnit)) {
                    d = "f".equals(strNormalizeUnit) ? ((d - 32.0d) * 5.0d) / 9.0d : d - 273.15d;
                }
                if (!"c".equals(strNormalizeUnit2)) {
                    d = "f".equals(strNormalizeUnit2) ? ((d * 9.0d) / 5.0d) + 32.0d : d + 273.15d;
                }
                String calcNumber = formatCalcNumber(d);
                if ("c".equals(strNormalizeUnit2)) {
                    str2 = "°C";
                } else {
                    str2 = "f".equals(strNormalizeUnit2) ? "°F" : "K";
                }
                return new InstantAnswer("= " + calcNumber + " " + str2, calcNumber, "Unit converter • Tap to copy", "Конвертер • Нажмите для копирования");
            }
            double dLengthToMeters = lengthToMeters(strNormalizeUnit);
            double dLengthToMeters2 = lengthToMeters(strNormalizeUnit2);
            if (dLengthToMeters > 0.0d && dLengthToMeters2 > 0.0d) {
                String calcNumber2 = formatCalcNumber((d * dLengthToMeters) / dLengthToMeters2);
                return new InstantAnswer("= " + calcNumber2 + " " + strNormalizeUnit2, calcNumber2, "Unit converter • Tap to copy", "Конвертер • Нажмите для копирования");
            }
            double dWeightToGrams = weightToGrams(strNormalizeUnit);
            double dWeightToGrams2 = weightToGrams(strNormalizeUnit2);
            if (dWeightToGrams > 0.0d && dWeightToGrams2 > 0.0d) {
                String calcNumber3 = formatCalcNumber((d * dWeightToGrams) / dWeightToGrams2);
                return new InstantAnswer("= " + calcNumber3 + " " + strNormalizeUnit2, calcNumber3, "Unit converter • Tap to copy", "Конвертер • Нажмите для копирования");
            }
            double dDataToBytes = dataToBytes(strNormalizeUnit);
            double dDataToBytes2 = dataToBytes(strNormalizeUnit2);
            if (dDataToBytes <= 0.0d || dDataToBytes2 <= 0.0d) {
                return null;
            }
            String calcNumber4 = formatCalcNumber((d * dDataToBytes) / dDataToBytes2);
            return new InstantAnswer("= " + calcNumber4 + " " + strNormalizeUnit2.toUpperCase(Locale.US), calcNumber4, "Unit converter • Tap to copy", "Конвертер • Нажмите для копирования");
        } catch (Throwable th) {
            return null;
        }
    }

    private static String normalizeUnit(String str) {
        if (str == null) {
            return null;
        }
        switch (str) {
            case "km":
            case "км":
                return "km";
            case "m":
            case "м":
                return "m";
            case "cm":
            case "см":
                return "cm";
            case "mm":
            case "мм":
                return "mm";
            case "mi":
            case "mile":
            case "miles":
            case "миль":
            case "миля":
                return "mi";
            case "ft":
            case "foot":
            case "feet":
            case "фут":
            case "футов":
                return "ft";
            case "in":
            case "inch":
            case "inches":
            case "дюйм":
            case "дюймов":
                return "in";
            case "kg":
            case "кг":
                return "kg";
            case "g":
            case "г":
            case "гр":
                return "g";
            case "lb":
            case "lbs":
            case "фунт":
            case "фунтов":
                return "lb";
            case "oz":
            case "унц":
            case "унций":
                return "oz";
            case "c":
            case "°c":
            case "ц":
            case "с":
                return "c";
            case "f":
            case "°f":
            case "ф":
                return "f";
            case "k":
            case "к":
                return "k";
            case "b":
            case "б":
                return "b";
            case "kb":
            case "кб":
                return "kb";
            case "mb":
            case "мб":
                return "mb";
            case "gb":
            case "гб":
                return "gb";
            case "tb":
            case "тб":
                return "tb";
            default:
                return null;
        }
    }

    private static double lengthToMeters(String str) {
        switch (str) {
            case "km":
                return 1000.0d;
            case "m":
                return 1.0d;
            case "cm":
                return 0.01d;
            case "mm":
                return 0.001d;
            case "mi":
                return 1609.344d;
            case "ft":
                return 0.3048d;
            case "in":
                return 0.0254d;
            default:
                return -1.0d;
        }
    }

    private static double weightToGrams(String str) {
        switch (str) {
            case "kg":
                return 1000.0d;
            case "g":
                return 1.0d;
            case "lb":
                return 453.59237d;
            case "oz":
                return 28.349523125d;
            default:
                return -1.0d;
        }
    }

    private static double dataToBytes(String str) {
        switch (str) {
            case "b":
                return 1.0d;
            case "kb":
                return 1024.0d;
            case "mb":
                return 1048576.0d;
            case "gb":
                return 1.073741824E9d;
            case "tb":
                return 1.099511627776E12d;
            default:
                return -1.0d;
        }
    }

    private static final class MathExprParser {
        private int ch;
        private int pos = -1;
        private final String s;

        MathExprParser(String str) {
            this.s = str;
            nextChar();
        }

        private void nextChar() {
            int i = this.pos + 1;
            this.pos = i;
            this.ch = i < this.s.length() ? this.s.charAt(this.pos) : -1;
        }

        private boolean eat(int i) {
            while (this.ch == 32) {
                nextChar();
            }
            if (this.ch != i) {
                return false;
            }
            nextChar();
            return true;
        }

        double parse() {
            double expression = parseExpression();
            while (this.ch == 32) {
                nextChar();
            }
            if (this.pos < this.s.length()) {
                throw new RuntimeException("Unexpected: " + ((char) this.ch));
            }
            return expression;
        }

        private double parseExpression() {
            double term = parseTerm();
            while (true) {
                if (eat(43)) {
                    term += parseTerm();
                } else {
                    if (!eat(45)) {
                        return term;
                    }
                    term -= parseTerm();
                }
            }
        }

        private double parseTerm() {
            double factor = parseFactor();
            while (true) {
                if (eat(42)) {
                    factor *= parseFactor();
                } else if (eat(47)) {
                    factor /= parseFactor();
                } else {
                    if (!eat(37)) {
                        return factor;
                    }
                    factor %= parseFactor();
                }
            }
        }

        private double parseFactor() {
            double dAbs;
            if (eat(43)) {
                return parseFactor();
            }
            if (eat(45)) {
                return -parseFactor();
            }
            int i = this.pos;
            if (eat(40)) {
                dAbs = parseExpression();
                if (!eat(41)) {
                    throw new RuntimeException("Missing )");
                }
            } else if ((this.ch >= 48 && this.ch <= 57) || this.ch == 46) {
                while (true) {
                    if ((this.ch < 48 || this.ch > 57) && this.ch != 46) {
                        break;
                    }
                    nextChar();
                }
                dAbs = Double.parseDouble(this.s.substring(i, this.pos));
            } else if ((this.ch >= 97 && this.ch <= 122) || (this.ch >= 65 && this.ch <= 90)) {
                while (true) {
                    if ((this.ch < 97 || this.ch > 122) && (this.ch < 65 || this.ch > 90)) {
                        break;
                    }
                    nextChar();
                }
                String lowerCase = this.s.substring(i, this.pos).toLowerCase(Locale.US);
                if ("pi".equals(lowerCase)) {
                    dAbs = 3.141592653589793d;
                } else {
                    double factor = parseFactor();
                    if ("sqrt".equals(lowerCase)) {
                        dAbs = Math.sqrt(factor);
                    } else if ("sin".equals(lowerCase)) {
                        dAbs = Math.sin(Math.toRadians(factor));
                    } else if ("cos".equals(lowerCase)) {
                        dAbs = Math.cos(Math.toRadians(factor));
                    } else if ("tan".equals(lowerCase)) {
                        dAbs = Math.tan(Math.toRadians(factor));
                    } else {
                        if (!"abs".equals(lowerCase)) {
                            throw new RuntimeException("Unknown func: " + lowerCase);
                        }
                        dAbs = Math.abs(factor);
                    }
                }
            } else {
                throw new RuntimeException("Unexpected char");
            }
            return eat(94) ? Math.pow(dAbs, parseFactor()) : dAbs;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean looksLikeUrl(String str) {
        if (str == null || str.contains(" ")) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        if (lowerCase.startsWith("http://") || lowerCase.startsWith("https://")) {
            return lowerCase.length() > MAX_HISTORY;
        }
        int iIndexOf = lowerCase.indexOf(46);
        if (iIndexOf <= 0 || iIndexOf >= lowerCase.length() - 2) {
            return false;
        }
        String strSubstring = lowerCase.substring(lowerCase.lastIndexOf(46) + 1);
        int iIndexOf2 = strSubstring.indexOf(47);
        if (iIndexOf2 > 0) {
            strSubstring = strSubstring.substring(0, iIndexOf2);
        }
        return strSubstring.length() >= 2 && strSubstring.length() <= MAX_RECENT_APPS && strSubstring.matches("[a-z]+");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean looksLikePhoneNumber(String str) {
        if (str == null) {
            return false;
        }
        String strReplaceAll = str.replaceAll("[\\s\\-()]+", "");
        if (strReplaceAll.startsWith("+")) {
            strReplaceAll = strReplaceAll.substring(1);
        }
        return strReplaceAll.length() >= 3 && strReplaceAll.length() <= 15 && strReplaceAll.matches("\\d+");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:90:0x0098 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:92:0x009d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static List<String> fetchGoogleSuggestionsSync(String str) throws Throwable {
        InputStream inputStream;
        HttpURLConnection httpURLConnection;
        Throwable th;
        HttpURLConnection httpURLConnection2;
        ArrayList arrayList = new ArrayList();
        InputStream inputStream2 = null;
        try {
            Locale locale = Locale.getDefault();
            httpURLConnection = (HttpURLConnection) new URL("https://suggestqueries.google.com/complete/search?client=firefox&hl=" + ((locale == null || locale.getLanguage() == null || locale.getLanguage().isEmpty()) ? AppStrings.LANG_EN : locale.getLanguage().toLowerCase(Locale.US)) + "&q=" + Uri.encode(str)).openConnection();
            try {
                httpURLConnection.setConnectTimeout(3500);
                httpURLConnection.setReadTimeout(3500);
                httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)");
                if (httpURLConnection.getResponseCode() != 200) {
                    if (0 != 0) {
                        try {
                            inputStream2.close();
                        } catch (Throwable th2) {
                        }
                    }
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (Throwable th3) {
                        }
                    }
                    return arrayList;
                }
                inputStream = httpURLConnection.getInputStream();
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[2048];
                    while (true) {
                        int i = inputStream.read(bArr);
                        if (i == -1) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, i);
                    }
                    JSONArray jSONArray = new JSONArray(byteArrayOutputStream.toString("UTF-8"));
                    if (jSONArray.length() >= 2) {
                        JSONArray jSONArray2 = jSONArray.getJSONArray(1);
                        for (int i2 = 0; i2 < jSONArray2.length() && arrayList.size() < 4; i2++) {
                            String strTrim = jSONArray2.optString(i2, "").trim();
                            if (!strTrim.isEmpty() && !strTrim.equalsIgnoreCase(str)) {
                                arrayList.add(strTrim);
                            }
                        }
                    }
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable th4) {
                        }
                    }
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (Throwable th5) {
                        }
                    }
                } catch (Throwable th6) {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable th7) {
                        }
                    }
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (Throwable th8) {
                        }
                    }
                }
                return arrayList;
            } catch (Throwable th9) {
                th = th9;
                inputStream = null;
                httpURLConnection2 = httpURLConnection;
            }
        } catch (Throwable th10) {
            inputStream = null;
            httpURLConnection = null;
        }
        if (inputStream != null) {
            inputStream.close();
        }
        if (httpURLConnection != null) {
            httpURLConnection.disconnect();
        }
        return arrayList;
    }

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

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isEnabled(boolean z) {
        try {
            XSharedPreferences prefs = getPrefs(z);
            if (prefs == null || !prefs.getBoolean("enable_better_global_search", false)) {
                return false;
            }
            if (prefs.getBoolean(LauncherSettingsHelper.KEY_BETTER_GLOBAL_SEARCH_REBOOT_SAFETY, true)) {
                String string = prefs.getString(LauncherSettingsHelper.KEY_BETTER_GLOBAL_SEARCH_BOOT_ID, "");
                String currentBootId = LauncherSettingsHelper.getCurrentBootId();
                if (string == null || string.isEmpty() || currentBootId.isEmpty() || !string.equals(currentBootId)) {
                    return false;
                }
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    public static void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if ("com.android.launcher".equals(loadPackageParam.packageName)) {
            hookOplusPageIndicator(loadPackageParam.classLoader);
            hookDragLayerForPill(loadPackageParam.classLoader);
            try {
                XposedHelpers.findAndHookMethod(Activity.class, "onResume", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.2
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (methodHookParam.thisObject instanceof Activity) {
                            Activity activity = (Activity) methodHookParam.thisObject;
                            if ("com.android.launcher".equals(activity.getPackageName())) {
                                WeakReference unused = BetterGlobalSearchHook.sLauncherActivity = new WeakReference(activity);
                                BetterGlobalSearchHook.ensureAppsLoaded(activity.getApplicationContext());
                                View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                                if (view != null) {
                                    view.invalidate();
                                }
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(Activity.class, "onPause", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.3
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        LauncherSearchMorph launcherSearchMorph;
                        if ((methodHookParam.thisObject instanceof Activity) && "com.android.launcher".equals(((Activity) methodHookParam.thisObject).getPackageName()) && (launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get()) != null) {
                            launcherSearchMorph.dismissImmediate();
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(Activity.class, "dispatchKeyEvent", new Object[]{KeyEvent.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.4
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        LauncherSearchMorph launcherSearchMorph;
                        KeyEvent keyEvent = (KeyEvent) methodHookParam.args[0];
                        if (keyEvent != null && keyEvent.getKeyCode() == 4 && (launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get()) != null && launcherSearchMorph.isCommitted() && !launcherSearchMorph.isClosing()) {
                            if (keyEvent.getAction() == 1) {
                                launcherSearchMorph.handleBackPress();
                            }
                            methodHookParam.setResult(Boolean.TRUE);
                        }
                    }
                }});
                try {
                    XposedHelpers.findAndHookMethod(Activity.class, "onBackPressed", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.5
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                            if (launcherSearchMorph != null && launcherSearchMorph.isCommitted() && !launcherSearchMorph.isClosing()) {
                                launcherSearchMorph.handleBackPress();
                                methodHookParam.setResult((Object) null);
                            }
                        }
                    }});
                } catch (Throwable th) {
                }
                try {
                    Class<?> cls = Class.forName("com.android.launcher3.statemanager.StateManager", false, loadPackageParam.classLoader);
                    final ClassLoader classLoader = loadPackageParam.classLoader;
                    XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.6
                        private Object mNormalState = null;

                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            boolean zContains;
                            boolean z = true;
                            if (methodHookParam.args != null && methodHookParam.args.length != 0 && methodHookParam.args[0] != null) {
                                if (this.mNormalState == null) {
                                    try {
                                        this.mNormalState = Class.forName("com.android.launcher3.LauncherState", false, classLoader).getField("NORMAL").get(null);
                                    } catch (Throwable th2) {
                                    }
                                }
                                Object obj = methodHookParam.args[0];
                                String strValueOf = String.valueOf(obj);
                                if (this.mNormalState != null) {
                                    zContains = obj == this.mNormalState;
                                } else {
                                    zContains = strValueOf.contains("NORMAL");
                                }
                                if (zContains) {
                                    final View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                                    final LauncherFloatingPill launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get();
                                    if (view != null) {
                                        view.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.6.2
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                if (!BetterGlobalSearchHook.sDragLayerCapturedPill && launcherFloatingPill != null && BetterGlobalSearchHook.sActiveMorph.get() == null && BetterGlobalSearchHook.isEnabled(false)) {
                                                    launcherFloatingPill.setGlassHidden(false);
                                                    launcherFloatingPill.setVisibility(0);
                                                    launcherFloatingPill.setAlpha(1.0f);
                                                }
                                                view.invalidate();
                                            }
                                        });
                                        return;
                                    }
                                    return;
                                }
                                if (!strValueOf.contains("OVERVIEW") && !strValueOf.contains("ALL_APPS")) {
                                    z = false;
                                }
                                final LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                if (z && launcherSearchMorph != null && launcherSearchMorph.isCommitted() && !launcherSearchMorph.isClosing() && !BetterGlobalSearchHook.sDragLayerCapturedPill) {
                                    launcherSearchMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.6.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            if (!launcherSearchMorph.isClosing()) {
                                                launcherSearchMorph.collapse();
                                            }
                                        }
                                    });
                                }
                            }
                        }
                    };
                    XposedBridge.hookAllMethods(cls, "goToState", xC_MethodHook);
                    XposedBridge.hookAllMethods(cls, "createAnimationToNewWorkspace", xC_MethodHook);
                    XposedBridge.hookAllMethods(cls, "onStateTransitionStart", xC_MethodHook);
                    XposedBridge.hookAllMethods(cls, "onStateTransitionEnd", xC_MethodHook);
                } catch (Throwable th2) {
                }
                try {
                    XposedBridge.hookAllConstructors(Class.forName("com.android.quickstep.AbsSwipeUpHandler", false, loadPackageParam.classLoader), new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.7
                        protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            final LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                            if (launcherSearchMorph != null && launcherSearchMorph.isCommitted() && !launcherSearchMorph.isClosing() && !BetterGlobalSearchHook.sDragLayerCapturedPill) {
                                launcherSearchMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.7.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (!launcherSearchMorph.isClosing()) {
                                            launcherSearchMorph.collapse();
                                        }
                                    }
                                });
                            }
                        }
                    });
                } catch (Throwable th3) {
                }
                try {
                    final float[] fArr = {-1.0f};
                    XC_MethodHook xC_MethodHook2 = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.8
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            if (methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof MotionEvent)) {
                                final LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                if (launcherSearchMorph == null || launcherSearchMorph.isClosing() || !launcherSearchMorph.isCommitted()) {
                                    fArr[0] = -1.0f;
                                    return;
                                }
                                MotionEvent motionEvent = (MotionEvent) methodHookParam.args[0];
                                int actionMasked = motionEvent.getActionMasked();
                                if (actionMasked == 0) {
                                    int i = launcherSearchMorph.getResources().getDisplayMetrics().heightPixels;
                                    float rawY = motionEvent.getRawY();
                                    fArr[0] = rawY >= ((float) (i - BetterGlobalSearchHook.dp(launcherSearchMorph.getContext(), 56.0f))) ? rawY : -1.0f;
                                } else if (actionMasked == 2 && fArr[0] > 0.0f && fArr[0] - motionEvent.getRawY() >= BetterGlobalSearchHook.dp(launcherSearchMorph.getContext(), 8.0f)) {
                                    fArr[0] = -1.0f;
                                    launcherSearchMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.8.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            if (!launcherSearchMorph.isClosing()) {
                                                launcherSearchMorph.collapse();
                                            }
                                        }
                                    });
                                } else if (actionMasked == 1 || actionMasked == 3) {
                                    fArr[0] = -1.0f;
                                }
                            }
                        }
                    };
                    try {
                        XposedBridge.hookAllMethods(Class.forName("jt4", false, loadPackageParam.classLoader), "onInputEvent", xC_MethodHook2);
                    } catch (Throwable th4) {
                    }
                    for (Class<?> cls2 = Class.forName("com.android.quickstep.TouchInteractionService", false, loadPackageParam.classLoader); cls2 != null && cls2 != Object.class; cls2 = cls2.getSuperclass()) {
                        for (Method method : cls2.getDeclaredMethods()) {
                            Class<?>[] parameterTypes = method.getParameterTypes();
                            if (parameterTypes.length == 1 && (parameterTypes[0] == InputEvent.class || parameterTypes[0] == MotionEvent.class)) {
                                XposedBridge.hookMethod(method, xC_MethodHook2);
                            }
                        }
                    }
                } catch (Throwable th5) {
                }
                try {
                    XposedHelpers.findAndHookMethod(Activity.class, "onUserLeaveHint", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.9
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            LauncherSearchMorph launcherSearchMorph;
                            if ((methodHookParam.thisObject instanceof Activity) && "com.android.launcher".equals(((Activity) methodHookParam.thisObject).getPackageName()) && (launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get()) != null && !launcherSearchMorph.isClosing()) {
                                launcherSearchMorph.collapse();
                            }
                        }
                    }});
                } catch (Throwable th6) {
                }
                try {
                    XC_MethodHook xC_MethodHook3 = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.10
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            final LauncherFloatingPill launcherFloatingPill;
                            if ((methodHookParam.thisObject instanceof Context) && "com.android.launcher".equals(((Context) methodHookParam.thisObject).getPackageName()) && BetterGlobalSearchHook.isEnabled(false) && methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof Intent)) {
                                Intent intent = (Intent) methodHookParam.args[0];
                                String action = intent.getAction();
                                String packageName = intent.getPackage();
                                if (packageName == null && intent.getComponent() != null) {
                                    packageName = intent.getComponent().getPackageName();
                                }
                                String className = intent.getComponent() != null ? intent.getComponent().getClassName() : null;
                                String lowerCase = action != null ? action.toLowerCase(Locale.ROOT) : "";
                                String lowerCase2 = packageName != null ? packageName.toLowerCase(Locale.ROOT) : "";
                                String lowerCase3 = className != null ? className.toLowerCase(Locale.ROOT) : "";
                                if (!lowerCase2.contains("google")) {
                                    if ((lowerCase.contains("global_search") || lowerCase.contains("globalsearch") || lowerCase.contains("quicksearchbox") || lowerCase2.contains("globalsearch") || lowerCase2.contains("quicksearchbox") || lowerCase3.contains("globalsearch") || lowerCase3.contains("quicksearchbox")) && (launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get()) != null) {
                                        methodHookParam.setResult((Object) null);
                                        launcherFloatingPill.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.10.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                                if (launcherSearchMorph == null || !launcherSearchMorph.isCommitted()) {
                                                    launcherFloatingPill.animate().cancel();
                                                    launcherFloatingPill.resetTransformsImmediate();
                                                    launcherFloatingPill.setGlassHidden(false);
                                                    launcherFloatingPill.setVisibility(0);
                                                    launcherFloatingPill.setAlpha(1.0f);
                                                    View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                                                    if (view instanceof ViewGroup) {
                                                        BetterGlobalSearchHook.syncFloatingPillInPlace((ViewGroup) view);
                                                    }
                                                    final LauncherSearchMorph orCreateMorph = BetterGlobalSearchHook.getOrCreateMorph(launcherFloatingPill);
                                                    if (orCreateMorph != null) {
                                                        final float fDp = BetterGlobalSearchHook.dp(launcherFloatingPill.getContext(), 60.0f);
                                                        orCreateMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.10.1.1
                                                            @Override // java.lang.Runnable
                                                            public void run() {
                                                                if (!orCreateMorph.isClosing()) {
                                                                    orCreateMorph.commit(fDp);
                                                                }
                                                            }
                                                        });
                                                    }
                                                }
                                            }
                                        });
                                    }
                                }
                            }
                        }
                    };
                    XposedHelpers.findAndHookMethod(Activity.class, "startActivity", new Object[]{Intent.class, xC_MethodHook3});
                    XposedHelpers.findAndHookMethod(Activity.class, "startActivity", new Object[]{Intent.class, Bundle.class, xC_MethodHook3});
                    XposedHelpers.findAndHookMethod(Activity.class, "startActivityForResult", new Object[]{Intent.class, Integer.TYPE, xC_MethodHook3});
                    XposedHelpers.findAndHookMethod(Activity.class, "startActivityForResult", new Object[]{Intent.class, Integer.TYPE, Bundle.class, xC_MethodHook3});
                    XposedHelpers.findAndHookMethod(ContextWrapper.class, "startActivity", new Object[]{Intent.class, xC_MethodHook3});
                    XposedHelpers.findAndHookMethod(ContextWrapper.class, "startActivity", new Object[]{Intent.class, Bundle.class, xC_MethodHook3});
                    try {
                        XposedBridge.hookAllMethods(Class.forName("com.oplus.flexiblewindow.FlexibleTaskView", false, loadPackageParam.classLoader), "init", new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.11
                            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                                Intent intent;
                                if (BetterGlobalSearchHook.isEnabled(false) && methodHookParam.args != null) {
                                    Object[] objArr = methodHookParam.args;
                                    int length = objArr.length;
                                    int i = 0;
                                    while (true) {
                                        if (i >= length) {
                                            intent = null;
                                            break;
                                        }
                                        Object obj = objArr[i];
                                        if (!(obj instanceof Intent)) {
                                            i++;
                                        } else {
                                            intent = (Intent) obj;
                                            break;
                                        }
                                    }
                                    if (intent != null) {
                                        String action = intent.getAction();
                                        String packageName = intent.getPackage();
                                        if (packageName == null && intent.getComponent() != null) {
                                            packageName = intent.getComponent().getPackageName();
                                        }
                                        String className = intent.getComponent() != null ? intent.getComponent().getClassName() : null;
                                        String lowerCase = action != null ? action.toLowerCase(Locale.ROOT) : "";
                                        String lowerCase2 = packageName != null ? packageName.toLowerCase(Locale.ROOT) : "";
                                        String lowerCase3 = className != null ? className.toLowerCase(Locale.ROOT) : "";
                                        if (!lowerCase2.contains("google")) {
                                            if (lowerCase.contains("global_search") || lowerCase.contains("globalsearch") || lowerCase.contains("quicksearchbox") || lowerCase2.contains("globalsearch") || lowerCase2.contains("quicksearchbox") || lowerCase3.contains("globalsearch") || lowerCase3.contains("quicksearchbox")) {
                                                methodHookParam.setResult((Object) null);
                                                if (methodHookParam.thisObject instanceof View) {
                                                    View view = (View) methodHookParam.thisObject;
                                                    view.setVisibility(8);
                                                    if (view.getParent() instanceof View) {
                                                        ((View) view.getParent()).setVisibility(8);
                                                    }
                                                }
                                                final LauncherFloatingPill launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get();
                                                if (launcherFloatingPill != null) {
                                                    launcherFloatingPill.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.11.1
                                                        @Override // java.lang.Runnable
                                                        public void run() {
                                                            LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                                            if (launcherSearchMorph == null || !launcherSearchMorph.isCommitted()) {
                                                                launcherFloatingPill.animate().cancel();
                                                                launcherFloatingPill.resetTransformsImmediate();
                                                                launcherFloatingPill.setGlassHidden(false);
                                                                launcherFloatingPill.setVisibility(0);
                                                                launcherFloatingPill.setAlpha(1.0f);
                                                                View view2 = (View) BetterGlobalSearchHook.sStockIndicator.get();
                                                                if (view2 instanceof ViewGroup) {
                                                                    BetterGlobalSearchHook.syncFloatingPillInPlace((ViewGroup) view2);
                                                                }
                                                                final LauncherSearchMorph orCreateMorph = BetterGlobalSearchHook.getOrCreateMorph(launcherFloatingPill);
                                                                if (orCreateMorph != null) {
                                                                    final float fDp = BetterGlobalSearchHook.dp(launcherFloatingPill.getContext(), 60.0f);
                                                                    orCreateMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.11.1.1
                                                                        @Override // java.lang.Runnable
                                                                        public void run() {
                                                                            if (!orCreateMorph.isClosing()) {
                                                                                orCreateMorph.commit(fDp);
                                                                            }
                                                                        }
                                                                    });
                                                                }
                                                            }
                                                        }
                                                    });
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        });
                    } catch (Throwable th7) {
                    }
                } catch (Throwable th8) {
                }
            } catch (Throwable th9) {
                XposedBridge.log("[OpenKlimtBetterSearch] Hook error: " + th9);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void applyPullBgBlur(View view, int i) {
        Object objInvoke = null;
        if (view != null && Build.VERSION.SDK_INT >= 31) {
            int i2 = i >= 0 ? i : 0;
            int i3 = i2 <= 3 ? i2 : 3;
            try {
                if (!sPullBlurReflectInit) {
                    sPullBlurReflectInit = true;
                    Class<?> cls = Class.forName("android.graphics.RenderEffect");
                    sPullCreateBlurMethod = cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class);
                    sPullSetRenderEffectMethod = View.class.getMethod("setRenderEffect", cls);
                }
                if (sPullSetRenderEffectMethod != null) {
                    if (i3 > 0 && sPullCreateBlurMethod != null) {
                        if (sPullBgBlurEffects == null) {
                            sPullBgBlurEffects = new Object[4];
                        }
                        objInvoke = sPullBgBlurEffects[i3];
                        if (objInvoke == null) {
                            float f = i3 * 2.5f;
                            objInvoke = sPullCreateBlurMethod.invoke(null, Float.valueOf(f), Float.valueOf(f), Shader.TileMode.MIRROR);
                            sPullBgBlurEffects[i3] = objInvoke;
                        }
                        sLastPullBlurredView = new WeakReference<>(view);
                    } else if (sLastPullBlurredView.get() == view) {
                        sLastPullBlurredView = new WeakReference<>(null);
                    }
                    sPullSetRenderEffectMethod.invoke(view, objInvoke);
                }
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isLauncherPullDownGlobalSearchEnabled(Context context) {
        if (context == null) {
            return true;
        }
        try {
            String string = (Build.VERSION.SDK_INT >= 24 ? context.createDeviceProtectedStorageContext() : context).getSharedPreferences(context.getPackageName() + "_preferences", 0).getString("launcher_slide_down", null);
            if (string == null || string.isEmpty()) {
                return true;
            }
            String lowerCase = string.toLowerCase(Locale.ROOT);
            if (lowerCase.contains("notif") || lowerCase.contains("уведом") || lowerCase.contains("сповіщ") || lowerCase.contains("通知") || lowerCase.contains("shelf") || lowerCase.contains("полк") || lowerCase.contains("drawer") || lowerCase.contains("quick") || lowerCase.contains("быстр") || lowerCase.contains("швидк") || lowerCase.contains("none") || lowerCase.contains("нет") || lowerCase.contains("нема") || lowerCase.contains("无") || lowerCase.contains("关闭")) {
                return false;
            }
            return lowerCase.contains("search") || lowerCase.contains("поиск") || lowerCase.contains("пошук") || lowerCase.contains("搜索") || lowerCase.contains("suche") || lowerCase.contains("recherche") || lowerCase.contains("buscar") || lowerCase.contains("cerca") || lowerCase.contains("검색") || lowerCase.contains("検索") || "0".equals(lowerCase) || "global_search".equals(lowerCase);
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isLauncherNormalHomeState(Activity activity, ViewGroup viewGroup) {
        String strValueOf;
        View viewFindViewById;
        View viewFindViewById2;
        if (activity == null) {
            return false;
        }
        int identifier = activity.getResources().getIdentifier("apps_view", "id", "com.android.launcher");
        if (identifier != 0 && (viewFindViewById2 = activity.findViewById(identifier)) != null && viewFindViewById2.getVisibility() == 0 && viewFindViewById2.getAlpha() > 0.05f) {
            int height = viewGroup != null ? viewGroup.getHeight() : 0;
            if (height <= 0 || viewFindViewById2.getTranslationY() < height * 0.85f) {
                return false;
            }
        }
        int identifier2 = activity.getResources().getIdentifier("overview_panel", "id", "com.android.launcher");
        if (identifier2 != 0 && (viewFindViewById = activity.findViewById(identifier2)) != null && viewFindViewById.getVisibility() == 0 && viewFindViewById.getAlpha() > 0.25f) {
            return false;
        }
        try {
            Object objInvoke = activity.getClass().getMethod("getStateManager", new Class[0]).invoke(activity, new Object[0]);
            if (objInvoke == null) {
                return false;
            }
            Object objInvoke2 = null;
            try {
                objInvoke2 = objInvoke.getClass().getMethod("getTargetState", new Class[0]).invoke(objInvoke, new Object[0]);
            } catch (Throwable th) {
            }
            Object objInvoke3 = objInvoke.getClass().getMethod("getState", new Class[0]).invoke(objInvoke, new Object[0]);
            if (objInvoke2 != null) {
                strValueOf = String.valueOf(objInvoke2);
            } else {
                strValueOf = objInvoke3 != null ? String.valueOf(objInvoke3) : "";
            }
            String upperCase = strValueOf.toUpperCase(Locale.ROOT);
            String upperCase2 = (objInvoke3 != null ? String.valueOf(objInvoke3) : "").toUpperCase(Locale.ROOT);
            return (upperCase.contains("ALL_APPS") || upperCase.contains("ALLAPPS") || upperCase.contains("DRAWER") || upperCase.contains("OVERVIEW") || upperCase.contains("RECENTS") || upperCase.contains("SPRING_LOADED") || upperCase.contains("EDIT") || upperCase.contains("WIDGET") || upperCase.contains("FOLDER") || upperCase2.contains("ALL_APPS") || upperCase2.contains("ALLAPPS") || upperCase2.contains("DRAWER")) ? false : true;
        } catch (Throwable th2) {
            return false;
        }
    }

    private static void hookDragLayerForPill(final ClassLoader classLoader) {
        try {
            final boolean[] zArr = {false};
            final float[] fArr = new float[2];
            final boolean[] zArr2 = new boolean[3];
            final int[] iArr = {0};
            XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.launcher3.OplusDragLayer", classLoader), "dispatchTouchEvent", new Object[]{MotionEvent.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.12
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    Class<?> type;
                    boolean z;
                    if (!zArr2[2] && (methodHookParam.thisObject instanceof ViewGroup)) {
                        final ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                        if (!zArr[0]) {
                            zArr[0] = true;
                            try {
                                Object objInvoke = viewGroup.getClass().getMethod("getPageIndicatorTouchHelper", new Class[0]).invoke(viewGroup, new Object[0]);
                                if (objInvoke != null) {
                                    for (Method method : objInvoke.getClass().getDeclaredMethods()) {
                                        Class<?>[] parameterTypes = method.getParameterTypes();
                                        if (parameterTypes.length == 1 && parameterTypes[0] == MotionEvent.class) {
                                            final Boolean bool = method.getReturnType() == Boolean.TYPE ? Boolean.FALSE : null;
                                            XposedBridge.hookMethod(method, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.12.1
                                                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam2) {
                                                    if (BetterGlobalSearchHook.isEnabled(false)) {
                                                        methodHookParam2.setResult(bool);
                                                    }
                                                }
                                            });
                                        }
                                    }
                                }
                            } catch (Throwable th) {
                            }
                            try {
                                Field fieldFindField = BetterGlobalSearchHook.findField(Class.forName("com.android.launcher3.uioverrides.touchcontrollers.StatusBarTouchController", false, classLoader), "mPullDownDialog");
                                type = fieldFindField != null ? fieldFindField.getType() : null;
                            } catch (Throwable th2) {
                                type = null;
                            }
                            try {
                                Field fieldFindField2 = BetterGlobalSearchHook.findField(viewGroup.getClass(), "mControllers");
                                if (fieldFindField2 != null) {
                                    Object obj = fieldFindField2.get(viewGroup);
                                    if (obj instanceof Object[]) {
                                        XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.12.2
                                            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam2) {
                                                if (BetterGlobalSearchHook.isEnabled(false)) {
                                                    methodHookParam2.setResult(Boolean.FALSE);
                                                }
                                            }
                                        };
                                        for (Object obj2 : (Object[]) obj) {
                                            if (obj2 != null) {
                                                String name = obj2.getClass().getName();
                                                if (!name.contains("StatusBarTouchController")) {
                                                    boolean z2 = false;
                                                    if (type != null) {
                                                        for (Field field : obj2.getClass().getDeclaredFields()) {
                                                            if (field.getType() == type) {
                                                                z2 = true;
                                                                break;
                                                            }
                                                        }
                                                    }
                                                    if (!z2) {
                                                        boolean z3 = false;
                                                        Method[] declaredMethods = obj2.getClass().getDeclaredMethods();
                                                        int length = declaredMethods.length;
                                                        int i = 0;
                                                        while (true) {
                                                            if (i >= length) {
                                                                z = false;
                                                                break;
                                                            } else {
                                                                if ("onHomeKeyPressed".equals(declaredMethods[i].getName())) {
                                                                    z = true;
                                                                    break;
                                                                }
                                                                i++;
                                                            }
                                                        }
                                                        if (z) {
                                                            for (Field field2 : obj2.getClass().getDeclaredFields()) {
                                                                if (field2.getType() == VelocityTracker.class) {
                                                                    z3 = true;
                                                                    break;
                                                                }
                                                            }
                                                        }
                                                        if (z && z3) {
                                                            z2 = true;
                                                        }
                                                    }
                                                    if (z2) {
                                                        XposedBridge.hookAllMethods(obj2.getClass(), "onControllerInterceptTouchEvent", xC_MethodHook);
                                                        XposedBridge.hookAllMethods(obj2.getClass(), "onControllerTouchEvent", xC_MethodHook);
                                                        XposedBridge.log("[OpenKlimtBetterSearch] Disabled stock GlobalSearch TouchController: " + name);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } catch (Throwable th3) {
                            }
                        }
                        MotionEvent motionEvent = (MotionEvent) methodHookParam.args[0];
                        if (motionEvent != null) {
                            int actionMasked = motionEvent.getActionMasked();
                            if (actionMasked == 0) {
                                boolean unused = BetterGlobalSearchHook.sDragLayerCapturedPill = false;
                                zArr2[0] = false;
                                zArr2[1] = false;
                                LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                if (launcherSearchMorph != null) {
                                    if (motionEvent.getRawY() >= viewGroup.getHeight() - BetterGlobalSearchHook.dp(viewGroup.getContext(), 44.0f) && !launcherSearchMorph.isClosing()) {
                                        launcherSearchMorph.collapse();
                                        return;
                                    }
                                    return;
                                }
                                if (BetterGlobalSearchHook.isEnabled(true)) {
                                    View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                                    LauncherFloatingPill launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get();
                                    if (view != null && launcherFloatingPill != null) {
                                        Activity activityResolveLauncherActivity = BetterGlobalSearchHook.resolveLauncherActivity(view);
                                        if (BetterGlobalSearchHook.isLauncherPillAllowed(activityResolveLauncherActivity, view)) {
                                            boolean zIsLauncherNormalHomeState = BetterGlobalSearchHook.isLauncherNormalHomeState(activityResolveLauncherActivity, viewGroup);
                                            if (zIsLauncherNormalHomeState || (view.isShown() && view.getAlpha() >= 0.03f)) {
                                                if (zIsLauncherNormalHomeState && BetterGlobalSearchHook.isStockPillInEntryState(view) && launcherFloatingPill.getVisibility() != 0) {
                                                    launcherFloatingPill.setGlassHidden(false);
                                                    launcherFloatingPill.setVisibility(0);
                                                    launcherFloatingPill.setAlpha(1.0f);
                                                    if (view instanceof ViewGroup) {
                                                        BetterGlobalSearchHook.syncFloatingPillInPlace((ViewGroup) view);
                                                    }
                                                }
                                                boolean z4 = zIsLauncherNormalHomeState && launcherFloatingPill.getVisibility() == 0 && launcherFloatingPill.getAlpha() >= 0.15f;
                                                float rawX = motionEvent.getRawX();
                                                float rawY = motionEvent.getRawY();
                                                if (z4) {
                                                    int[] iArr2 = new int[2];
                                                    launcherFloatingPill.getLocationOnScreen(iArr2);
                                                    int iDp = BetterGlobalSearchHook.dp(launcherFloatingPill.getContext(), 16.0f);
                                                    int iDp2 = BetterGlobalSearchHook.dp(launcherFloatingPill.getContext(), 14.0f);
                                                    if (rawX >= iArr2[0] - iDp && rawX <= iDp + iArr2[0] + launcherFloatingPill.getWidth() && rawY >= iArr2[1] - iDp2 && rawY <= iArr2[1] + launcherFloatingPill.getHeight() + iDp2) {
                                                        boolean unused2 = BetterGlobalSearchHook.sDragLayerCapturedPill = true;
                                                        BetterGlobalSearchHook.dispatchLocalTouchToBar(launcherFloatingPill, motionEvent, iArr2);
                                                        methodHookParam.setResult(Boolean.TRUE);
                                                        return;
                                                    }
                                                }
                                                if (zIsLauncherNormalHomeState && BetterGlobalSearchHook.isLauncherPullDownGlobalSearchEnabled(viewGroup.getContext()) && motionEvent.getPointerCount() == 1 && rawY > BetterGlobalSearchHook.dp(viewGroup.getContext(), 56.0f)) {
                                                    fArr[0] = rawX;
                                                    fArr[1] = rawY;
                                                    zArr2[0] = true;
                                                    return;
                                                }
                                                return;
                                            }
                                            return;
                                        }
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            if (BetterGlobalSearchHook.sDragLayerCapturedPill) {
                                LauncherSearchMorph launcherSearchMorph2 = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                if (launcherSearchMorph2 == null || !launcherSearchMorph2.isCommitted()) {
                                    LauncherFloatingPill launcherFloatingPill2 = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get();
                                    if (launcherFloatingPill2 != null) {
                                        int[] iArr3 = new int[2];
                                        launcherFloatingPill2.getLocationOnScreen(iArr3);
                                        BetterGlobalSearchHook.dispatchLocalTouchToBar(launcherFloatingPill2, motionEvent, iArr3);
                                        methodHookParam.setResult(Boolean.TRUE);
                                    }
                                } else {
                                    methodHookParam.setResult(Boolean.TRUE);
                                }
                                if (actionMasked == 1 || actionMasked == 3) {
                                    boolean unused3 = BetterGlobalSearchHook.sDragLayerCapturedPill = false;
                                    return;
                                }
                                return;
                            }
                            if (zArr2[0] && BetterGlobalSearchHook.sActiveMorph.get() == null) {
                                final LauncherFloatingPill launcherFloatingPill3 = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get();
                                if (launcherFloatingPill3 == null) {
                                    zArr2[0] = false;
                                    zArr2[1] = false;
                                    boolean unused4 = BetterGlobalSearchHook.sHomePullActive = false;
                                    if (iArr[0] != 0) {
                                        iArr[0] = 0;
                                        BetterGlobalSearchHook.applyPullBgBlur(viewGroup, 0);
                                        return;
                                    }
                                    return;
                                }
                                if (actionMasked == 2) {
                                    if (motionEvent.getPointerCount() > 1) {
                                        zArr2[0] = false;
                                        if (zArr2[1]) {
                                            zArr2[1] = false;
                                            boolean unused5 = BetterGlobalSearchHook.sHomePullActive = false;
                                            launcherFloatingPill3.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                            viewGroup.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                            if (iArr[0] != 0) {
                                                iArr[0] = 0;
                                                BetterGlobalSearchHook.applyPullBgBlur(viewGroup, 0);
                                                return;
                                            }
                                            return;
                                        }
                                        return;
                                    }
                                    float rawX2 = motionEvent.getRawX() - fArr[0];
                                    float rawY2 = motionEvent.getRawY() - fArr[1];
                                    if (!zArr2[1]) {
                                        if (Math.abs(rawX2) > BetterGlobalSearchHook.dp(viewGroup.getContext(), 18.0f) || rawY2 < (-BetterGlobalSearchHook.dp(viewGroup.getContext(), 12.0f))) {
                                            zArr2[0] = false;
                                            return;
                                        }
                                        if (rawY2 > BetterGlobalSearchHook.dp(viewGroup.getContext(), 7.0f) && rawY2 > Math.abs(rawX2) * 1.35f) {
                                            zArr2[1] = true;
                                            boolean unused6 = BetterGlobalSearchHook.sHomePullActive = true;
                                            launcherFloatingPill3.animate().cancel();
                                            viewGroup.animate().cancel();
                                            if (launcherFloatingPill3.getVisibility() != 0 || launcherFloatingPill3.getAlpha() < 0.9f) {
                                                launcherFloatingPill3.setGlassHidden(false);
                                                launcherFloatingPill3.setVisibility(0);
                                                launcherFloatingPill3.setAlpha(1.0f);
                                                View view2 = (View) BetterGlobalSearchHook.sStockIndicator.get();
                                                if (view2 instanceof ViewGroup) {
                                                    boolean unused7 = BetterGlobalSearchHook.sHomePullActive = false;
                                                    BetterGlobalSearchHook.syncFloatingPillInPlace((ViewGroup) view2);
                                                    boolean unused8 = BetterGlobalSearchHook.sHomePullActive = true;
                                                }
                                            }
                                            launcherFloatingPill3.setPivotX(launcherFloatingPill3.getWidth() * 0.5f);
                                            launcherFloatingPill3.setPivotY(0.0f);
                                            if (viewGroup.getWidth() > 0 && viewGroup.getHeight() > 0) {
                                                viewGroup.setPivotX(viewGroup.getWidth() * 0.5f);
                                                viewGroup.setPivotY(viewGroup.getHeight() * 0.5f);
                                            }
                                            MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                                            motionEventObtain.setAction(3);
                                            zArr2[2] = true;
                                            try {
                                                viewGroup.dispatchTouchEvent(motionEventObtain);
                                            } catch (Throwable th4) {
                                            } finally {
                                                zArr2[2] = false;
                                                motionEventObtain.recycle();
                                            }
                                        }
                                    }
                                    if (zArr2[1]) {
                                        float fMax = Math.max(0.0f, rawY2 - BetterGlobalSearchHook.dp(viewGroup.getContext(), 7.0f));
                                        float fDp = BetterGlobalSearchHook.dp(viewGroup.getContext(), 22.0f);
                                        float fExp = (1.0f - ((float) Math.exp((-fMax) / BetterGlobalSearchHook.dp(viewGroup.getContext(), 85.0f)))) * fDp;
                                        float f = fExp / fDp;
                                        launcherFloatingPill3.setTranslationY(0.0f);
                                        launcherFloatingPill3.setScaleY(1.0f + (0.08f * f));
                                        launcherFloatingPill3.setScaleX(1.0f - (0.02f * f));
                                        viewGroup.setTranslationY(fExp * 0.85f);
                                        float f2 = 1.0f - (0.025f * f);
                                        viewGroup.setScaleX(f2);
                                        viewGroup.setScaleY(f2);
                                        int iMin = Math.min(3, Math.max(0, Math.round(f * 3.0f)));
                                        if (iMin != iArr[0]) {
                                            iArr[0] = iMin;
                                            BetterGlobalSearchHook.applyPullBgBlur(viewGroup, iMin);
                                        }
                                        methodHookParam.setResult(Boolean.TRUE);
                                        return;
                                    }
                                    return;
                                }
                                if (actionMasked == 1 || actionMasked == 3) {
                                    if (zArr2[1]) {
                                        float rawY3 = motionEvent.getRawY() - fArr[1];
                                        if (actionMasked == 1 && rawY3 > BetterGlobalSearchHook.dp(viewGroup.getContext(), 44.0f)) {
                                            launcherFloatingPill3.animate().cancel();
                                            viewGroup.animate().cancel();
                                            float translationY = viewGroup.getTranslationY();
                                            float scaleX = viewGroup.getScaleX();
                                            float scaleY = launcherFloatingPill3.getScaleY();
                                            float scaleX2 = launcherFloatingPill3.getScaleX();
                                            viewGroup.setTranslationY(0.0f);
                                            viewGroup.setScaleX(1.0f);
                                            viewGroup.setScaleY(1.0f);
                                            launcherFloatingPill3.resetTransformsImmediate();
                                            final LauncherSearchMorph orCreateMorph = BetterGlobalSearchHook.getOrCreateMorph(launcherFloatingPill3);
                                            viewGroup.setTranslationY(translationY);
                                            viewGroup.setScaleX(scaleX);
                                            viewGroup.setScaleY(scaleX);
                                            launcherFloatingPill3.setScaleX(scaleX2);
                                            launcherFloatingPill3.setScaleY(scaleY);
                                            if (orCreateMorph != null) {
                                                viewGroup.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                                iArr[0] = 0;
                                                final float fDp2 = BetterGlobalSearchHook.dp(viewGroup.getContext(), 60.0f);
                                                orCreateMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.12.3
                                                    @Override // java.lang.Runnable
                                                    public void run() {
                                                        launcherFloatingPill3.resetTransformsImmediate();
                                                        BetterGlobalSearchHook.applyPullBgBlur(viewGroup, 0);
                                                        if (!orCreateMorph.isClosing()) {
                                                            orCreateMorph.commit(fDp2);
                                                        }
                                                    }
                                                });
                                            } else {
                                                launcherFloatingPill3.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                                viewGroup.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                                if (iArr[0] != 0) {
                                                    iArr[0] = 0;
                                                    BetterGlobalSearchHook.applyPullBgBlur(viewGroup, 0);
                                                }
                                            }
                                        } else {
                                            launcherFloatingPill3.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                            viewGroup.animate().translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)).start();
                                            if (iArr[0] != 0) {
                                                iArr[0] = 0;
                                                BetterGlobalSearchHook.applyPullBgBlur(viewGroup, 0);
                                            }
                                        }
                                        methodHookParam.setResult(Boolean.TRUE);
                                    }
                                    zArr2[0] = false;
                                    zArr2[1] = false;
                                    boolean unused9 = BetterGlobalSearchHook.sHomePullActive = false;
                                }
                            }
                        }
                    }
                }
            }});
            try {
                Class<?> cls = Class.forName("com.android.launcher3.uioverrides.touchcontrollers.StatusBarTouchController", false, classLoader);
                XposedBridge.hookAllMethods(cls, "initPullDownDialog", new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.13
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (BetterGlobalSearchHook.isEnabled(false)) {
                            methodHookParam.setResult((Object) null);
                        }
                    }
                });
                XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.14
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if (BetterGlobalSearchHook.isEnabled(false)) {
                            LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                            if (zArr2[0] || zArr2[1] || BetterGlobalSearchHook.sDragLayerCapturedPill || (launcherSearchMorph != null && !launcherSearchMorph.isClosing())) {
                                methodHookParam.setResult(Boolean.FALSE);
                            }
                        }
                    }
                };
                XposedBridge.hookAllMethods(cls, "canInterceptTouch", xC_MethodHook);
                XposedBridge.hookAllMethods(cls, "onControllerInterceptTouchEvent", xC_MethodHook);
                XposedBridge.hookAllMethods(cls, "onControllerTouchEvent", xC_MethodHook);
            } catch (Throwable th) {
            }
        } catch (Throwable th2) {
            XposedBridge.log("[OpenKlimtBetterSearch] Could not hook OplusDragLayer: " + th2);
        }
        try {
            XC_MethodHook xC_MethodHook2 = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.15
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (BetterGlobalSearchHook.isEnabled(false)) {
                        LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                        if (BetterGlobalSearchHook.sDragLayerCapturedPill || (launcherSearchMorph != null && !launcherSearchMorph.isClosing())) {
                            methodHookParam.setResult(Boolean.FALSE);
                        }
                    }
                }
            };
            for (String str : new String[]{"com.android.launcher3.uioverrides.touchcontrollers.OplusPortraitStatesTouchController", "com.android.launcher3.uioverrides.touchcontrollers.PortraitStatesTouchController"}) {
                try {
                    Class<?> cls2 = Class.forName(str, false, classLoader);
                    XposedBridge.hookAllMethods(cls2, "onControllerInterceptTouchEvent", xC_MethodHook2);
                    XposedBridge.hookAllMethods(cls2, "onControllerTouchEvent", xC_MethodHook2);
                } catch (Throwable th3) {
                }
            }
        } catch (Throwable th4) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dispatchLocalTouchToBar(LauncherFloatingPill launcherFloatingPill, MotionEvent motionEvent, int[] iArr) {
        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
        motionEventObtain.offsetLocation((motionEvent.getRawX() - iArr[0]) - motionEventObtain.getX(), (motionEvent.getRawY() - iArr[1]) - motionEventObtain.getY());
        launcherFloatingPill.onTouchEvent(motionEventObtain);
        motionEventObtain.recycle();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isStockPillInEntryState(View view) {
        if (view == null) {
            return false;
        }
        try {
            Method declaredMethod = view.getClass().getDeclaredMethod("N", new Class[0]);
            declaredMethod.setAccessible(true);
            if (!((Boolean) declaredMethod.invoke(view, new Object[0])).booleanValue()) {
                return false;
            }
        } catch (Throwable th) {
        }
        Field fieldFindField = findField(view.getClass(), "x1");
        if (fieldFindField != null) {
            try {
                return fieldFindField.getInt(view) == 1;
            } catch (Throwable th2) {
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isStockPillSearchMode(View view) {
        Object obj;
        if (view == null) {
            return false;
        }
        try {
            Object objInvoke = view.getClass().getMethod("getIndicatorEntry", new Class[0]).invoke(view, new Object[0]);
            if (objInvoke != null) {
                Object objInvoke2 = objInvoke.getClass().getMethod("getIndicatorEntryType", new Class[0]).invoke(objInvoke, new Object[0]);
                if (objInvoke2 != null) {
                    String upperCase = String.valueOf(objInvoke2).toUpperCase(Locale.ROOT);
                    if (upperCase.contains("BREENO")) {
                        return false;
                    }
                    if (upperCase.contains("SEARCH")) {
                        return true;
                    }
                }
                try {
                    boolean zBooleanValue = ((Boolean) objInvoke.getClass().getMethod("isSearchSwitchEnable", new Class[0]).invoke(objInvoke, new Object[0])).booleanValue();
                    boolean zBooleanValue2 = ((Boolean) objInvoke.getClass().getMethod("isBreenoSwitchEnable", new Class[0]).invoke(objInvoke, new Object[0])).booleanValue();
                    if (zBooleanValue && !zBooleanValue2) {
                        return true;
                    }
                    if (zBooleanValue2) {
                        return false;
                    }
                } catch (Throwable th) {
                }
            }
        } catch (Throwable th2) {
        }
        Context context = view.getContext();
        String string = (Build.VERSION.SDK_INT >= 24 ? context.createDeviceProtectedStorageContext() : context).getSharedPreferences(context.getPackageName() + "_preferences", 0).getString("launcher_indicator_entry", null);
        if (string != null && !string.isEmpty()) {
            String lowerCase = string.toLowerCase(Locale.ROOT);
            if (lowerCase.contains("breeno")) {
                return false;
            }
            if (lowerCase.contains("search") || lowerCase.contains("поиск") || lowerCase.contains("пошук") || lowerCase.contains("搜索")) {
                return true;
            }
        }
        Field fieldFindField = findField(view.getClass(), "T");
        if (fieldFindField != null) {
            try {
                obj = fieldFindField.get(view);
            } catch (Throwable th3) {
                obj = null;
            }
            if (obj != null) {
                String lowerCase2 = obj.toString().toLowerCase(Locale.ROOT);
                if (lowerCase2.contains("breeno") || lowerCase2.contains("бриино") || lowerCase2.contains("брино") || lowerCase2.contains("задать") || lowerCase2.contains("спрос") || lowerCase2.contains("ask") || lowerCase2.contains("小布")) {
                    return false;
                }
                if (lowerCase2.contains("search") || lowerCase2.contains("поиск") || lowerCase2.contains("пошук") || lowerCase2.contains("搜索") || lowerCase2.contains("suche") || lowerCase2.contains("recherche") || lowerCase2.contains("buscar") || lowerCase2.contains("cerca") || lowerCase2.contains("검색") || lowerCase2.contains("検索")) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void launchStockIndicatorApp(View view) {
        if (view != null) {
            try {
                Object objInvoke = view.getClass().getMethod("getIndicatorEntry", new Class[0]).invoke(view, new Object[0]);
                if (objInvoke != null) {
                    for (Method method : objInvoke.getClass().getMethods()) {
                        if ("startIndicatorApp".equals(method.getName()) && method.getParameterTypes().length == 1) {
                            method.invoke(objInvoke, null);
                            return;
                        }
                    }
                }
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtBetterSearch] launchStockIndicatorApp error: " + th);
            }
        }
    }

    private static void hookOplusPageIndicator(final ClassLoader classLoader) {
        try {
            Class clsFindClass = XposedHelpers.findClass("com.android.launcher.pageindicators.OplusPageIndicator", classLoader);
            try {
                XposedHelpers.findAndHookMethod(clsFindClass, "t", new Object[]{Canvas.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.16
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if ((methodHookParam.thisObject instanceof View) && BetterGlobalSearchHook.isPageIndicatorMainId((View) methodHookParam.thisObject) && BetterGlobalSearchHook.isEnabled(false)) {
                            methodHookParam.setResult((Object) null);
                        }
                    }
                }});
            } catch (Throwable th) {
            }
            try {
                XposedHelpers.findAndHookMethod(clsFindClass, "setVisibleForBreeno", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.17
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        LauncherFloatingPill launcherFloatingPill;
                        if (methodHookParam.thisObject instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                            if (BetterGlobalSearchHook.isPageIndicatorMainId(viewGroup) && BetterGlobalSearchHook.isEnabled(false)) {
                                long unused = BetterGlobalSearchHook.sBreenoFadeInUntilMs = 0L;
                                BetterGlobalSearchHook.syncFloatingPillInPlace(viewGroup);
                                if (Boolean.TRUE.equals(methodHookParam.args[0]) && (launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get()) != null) {
                                    launcherFloatingPill.animate().cancel();
                                    launcherFloatingPill.setAlpha(1.0f);
                                    launcherFloatingPill.setVisibility(0);
                                    LauncherBlurGlassView glassView = launcherFloatingPill.getGlassView();
                                    if (glassView != null) {
                                        glassView.fadeInGlassSmoothly(680L);
                                    }
                                }
                            }
                        }
                    }
                }});
            } catch (Throwable th2) {
            }
            try {
                XposedHelpers.findAndHookMethod(clsFindClass, "y", new Object[]{Boolean.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.18
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        LauncherFloatingPill launcherFloatingPill;
                        if (methodHookParam.thisObject instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                            if (BetterGlobalSearchHook.isPageIndicatorMainId(viewGroup) && BetterGlobalSearchHook.isEnabled(false) && (launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get()) != null) {
                                Object result = methodHookParam.getResult();
                                if (result instanceof Drawable) {
                                    try {
                                        Object objInvoke = result.getClass().getMethod("getBitmap", new Class[0]).invoke(result, new Object[0]);
                                        if (objInvoke instanceof Bitmap) {
                                            Bitmap bitmap = (Bitmap) objInvoke;
                                            if (!bitmap.isRecycled()) {
                                                boolean zEquals = Boolean.TRUE.equals(methodHookParam.args[0]);
                                                bitmap.eraseColor(0);
                                                Canvas canvas = new Canvas(bitmap);
                                                if (zEquals) {
                                                    Bitmap bitmapCaptureContentSnapshot = launcherFloatingPill.captureContentSnapshot();
                                                    if (bitmapCaptureContentSnapshot != null && !bitmapCaptureContentSnapshot.isRecycled()) {
                                                        int iMax = Math.max(0, (bitmap.getWidth() - viewGroup.getWidth()) / 2);
                                                        canvas.drawBitmap(bitmapCaptureContentSnapshot, (Rect) null, new RectF(launcherFloatingPill.getLeft() + iMax, launcherFloatingPill.getTop(), iMax + launcherFloatingPill.getRight(), launcherFloatingPill.getBottom()), new Paint(3));
                                                    }
                                                } else {
                                                    canvas.drawColor(1438170308);
                                                }
                                            }
                                        }
                                    } catch (Throwable th3) {
                                    }
                                }
                            }
                        }
                    }
                }});
            } catch (Throwable th3) {
            }
            XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.19
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if ((methodHookParam.thisObject instanceof View) && BetterGlobalSearchHook.isPageIndicatorMainId((View) methodHookParam.thisObject) && BetterGlobalSearchHook.isEnabled(false)) {
                        methodHookParam.setResult((Object) null);
                    }
                }
            };
            try {
                XposedBridge.hookAllMethods(clsFindClass, "deliverSpotLightMotionFromDragLayer", xC_MethodHook);
            } catch (Throwable th4) {
            }
            try {
                XposedHelpers.findAndHookMethod(clsFindClass, "p", new Object[]{MotionEvent.class, xC_MethodHook});
            } catch (Throwable th5) {
            }
            try {
                XposedHelpers.findAndHookMethod(clsFindClass, "onTouchEvent", new Object[]{MotionEvent.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.20
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        if ((methodHookParam.thisObject instanceof View) && BetterGlobalSearchHook.isPageIndicatorMainId((View) methodHookParam.thisObject) && BetterGlobalSearchHook.isEnabled(false)) {
                            methodHookParam.setResult(Boolean.FALSE);
                        }
                    }
                }});
            } catch (Throwable th6) {
            }
            XposedHelpers.findAndHookMethod(clsFindClass, "dispatchDraw", new Object[]{Canvas.class, new XC_MethodHook() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.21
                protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (methodHookParam.thisObject instanceof ViewGroup) {
                        ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                        if (BetterGlobalSearchHook.isPageIndicatorMainId(viewGroup)) {
                            WeakReference unused = BetterGlobalSearchHook.sStockIndicator = new WeakReference(viewGroup);
                            if (!BetterGlobalSearchHook.isEnabled(false)) {
                                boolean unused2 = BetterGlobalSearchHook.sSuppressStockPill = false;
                                BetterGlobalSearchHook.restoreStockIndicatorBlur(viewGroup);
                                LauncherFloatingPill launcherFloatingPill = (LauncherFloatingPill) BetterGlobalSearchHook.sFloatingPill.get();
                                if (launcherFloatingPill != null && launcherFloatingPill.getVisibility() != 8) {
                                    launcherFloatingPill.setVisibility(8);
                                    return;
                                }
                                return;
                            }
                            boolean unused3 = BetterGlobalSearchHook.sSuppressStockPill = true;
                            if (BetterGlobalSearchHook.isStockPillInEntryState(viewGroup)) {
                                BetterGlobalSearchHook.hideStockIndicatorBlur(viewGroup);
                                BetterGlobalSearchHook.zeroStockPillPaintAndGlass(viewGroup);
                            } else {
                                BetterGlobalSearchHook.restoreStockIndicatorBlur(viewGroup);
                            }
                            BetterGlobalSearchHook.ensureFloatingPillAttached(viewGroup, classLoader);
                            BetterGlobalSearchHook.syncFloatingPillInPlace(viewGroup);
                        }
                    }
                }

                protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                    if (methodHookParam.thisObject instanceof ViewGroup) {
                        ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                        if (BetterGlobalSearchHook.isPageIndicatorMainId(viewGroup) && BetterGlobalSearchHook.isEnabled(false) && BetterGlobalSearchHook.isStockPillInEntryState(viewGroup)) {
                            BetterGlobalSearchHook.hideStockIndicatorBlur(viewGroup);
                        }
                    }
                }
            }});
            XposedBridge.log("[OpenKlimtBetterSearch] Hooked OplusPageIndicator for in-place 1:1 LauncherFloatingPill replacement");
        } catch (Throwable th7) {
            XposedBridge.log("[OpenKlimtBetterSearch] Could not hook OplusPageIndicator: " + th7);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isPageIndicatorMainId(View view) {
        try {
            int identifier = view.getResources().getIdentifier("page_indicator", "id", "com.android.launcher");
            return identifier == 0 || view.getId() == identifier;
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void zeroStockPillPaintAndGlass(View view) {
        try {
            Field fieldFindField = findField(view.getClass(), "d0");
            Field fieldFindField2 = findField(view.getClass(), "j0");
            if (!sHasSavedStockGlass) {
                if (fieldFindField != null) {
                    sSavedStockD0 = fieldFindField.getInt(view);
                }
                if (fieldFindField2 != null) {
                    sSavedStockJ0 = fieldFindField2.get(view);
                }
                if (sSavedStockD0 != 0 || sSavedStockJ0 != null) {
                    sHasSavedStockGlass = true;
                }
            }
            if (fieldFindField != null && fieldFindField.getInt(view) != 0) {
                fieldFindField.setInt(view, 0);
            }
            if (fieldFindField2 != null && fieldFindField2.get(view) != null) {
                fieldFindField2.set(view, null);
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hideStockIndicatorBlur(View view) {
        try {
            Field fieldFindField = findField(view.getClass(), "i0");
            if (fieldFindField != null) {
                Object obj = fieldFindField.get(view);
                if (obj instanceof View) {
                    View view2 = (View) obj;
                    view2.setAlpha(0.0f);
                    if (view2.getVisibility() != 8) {
                        view2.setVisibility(8);
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void restoreStockIndicatorBlur(View view) {
        try {
            if (sHasSavedStockGlass) {
                Field fieldFindField = findField(view.getClass(), "d0");
                if (fieldFindField != null && sSavedStockD0 != 0 && fieldFindField.getInt(view) == 0) {
                    fieldFindField.setInt(view, sSavedStockD0);
                }
                Field fieldFindField2 = findField(view.getClass(), "j0");
                if (fieldFindField2 != null && sSavedStockJ0 != null && fieldFindField2.get(view) == null) {
                    fieldFindField2.set(view, sSavedStockJ0);
                }
            }
            Field fieldFindField3 = findField(view.getClass(), "i0");
            Field fieldFindField4 = findField(view.getClass(), "P0");
            if (fieldFindField3 != null && fieldFindField4 != null) {
                Object obj = fieldFindField3.get(view);
                Object obj2 = fieldFindField4.get(view);
                if ((obj instanceof View) && obj2 != null) {
                    View view2 = (View) obj;
                    if (view2.getVisibility() != 0) {
                        view2.setVisibility(0);
                    }
                    Method declaredMethod = obj2.getClass().getDeclaredMethod("a", new Class[0]);
                    declaredMethod.setAccessible(true);
                    view2.setAlpha(((Integer) declaredMethod.invoke(obj2, new Object[0])).intValue() / 255.0f);
                }
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void ensureFloatingPillAttached(final ViewGroup viewGroup, ClassLoader classLoader) {
        Activity activityResolveLauncherActivity = resolveLauncherActivity(viewGroup);
        if (activityResolveLauncherActivity != null) {
            viewGroup.setClipChildren(false);
            viewGroup.setClipToPadding(false);
            LauncherFloatingPill launcherFloatingPill = sFloatingPill.get();
            if (launcherFloatingPill == null || launcherFloatingPill.getParent() != viewGroup) {
                if (launcherFloatingPill != null && (launcherFloatingPill.getParent() instanceof ViewGroup)) {
                    ((ViewGroup) launcherFloatingPill.getParent()).removeView(launcherFloatingPill);
                }
                final LauncherFloatingPill launcherFloatingPill2 = new LauncherFloatingPill(activityResolveLauncherActivity, classLoader, (activityResolveLauncherActivity.getResources().getConfiguration().uiMode & 48) == 32);
                launcherFloatingPill2.setVisibility(0);
                viewGroup.addView(launcherFloatingPill2, new FrameLayout.LayoutParams(1, 1));
                sFloatingPill = new WeakReference<>(launcherFloatingPill2);
                ensureAppsLoaded(activityResolveLauncherActivity.getApplicationContext());
                launcherFloatingPill2.setOnPillSearchListener(new LauncherFloatingPill.OnPillSearchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.22
                    @Override // dev.openklimt.launcher.LauncherFloatingPill.OnPillSearchListener
                    public void onPullUpUpdate(float f) {
                        LauncherSearchMorph orCreateMorph;
                        LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                        if ((launcherSearchMorph == null || !launcherSearchMorph.isCommitted()) && (orCreateMorph = BetterGlobalSearchHook.getOrCreateMorph(launcherFloatingPill2)) != null) {
                            orCreateMorph.setPull(f);
                        }
                    }

                    @Override // dev.openklimt.launcher.LauncherFloatingPill.OnPillSearchListener
                    public void onPullUpRip(float f) {
                        long unused = BetterGlobalSearchHook.sLastPillRipMs = SystemClock.uptimeMillis();
                        LauncherSearchMorph orCreateMorph = BetterGlobalSearchHook.getOrCreateMorph(launcherFloatingPill2);
                        if (orCreateMorph != null) {
                            orCreateMorph.commit(f);
                        }
                    }

                    @Override // dev.openklimt.launcher.LauncherFloatingPill.OnPillSearchListener
                    public void onPullUpCancel() {
                        LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                        if (launcherSearchMorph != null && !launcherSearchMorph.isCommitted()) {
                            launcherSearchMorph.cancelPull();
                        }
                    }

                    @Override // dev.openklimt.launcher.LauncherFloatingPill.OnPillSearchListener
                    public void onPillTap() {
                        if (BetterGlobalSearchHook.sActiveMorph.get() == null) {
                            View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                            if (view == null) {
                                view = viewGroup;
                            }
                            if (!BetterGlobalSearchHook.isStockPillSearchMode(view)) {
                                BetterGlobalSearchHook.launchStockIndicatorApp(view);
                                return;
                            }
                            launcherFloatingPill2.animate().cancel();
                            launcherFloatingPill2.resetTransformsImmediate();
                            final LauncherSearchMorph orCreateMorph = BetterGlobalSearchHook.getOrCreateMorph(launcherFloatingPill2);
                            if (orCreateMorph != null) {
                                final float fDp = BetterGlobalSearchHook.dp(launcherFloatingPill2.getContext(), 60.0f);
                                orCreateMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.22.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (!orCreateMorph.isClosing()) {
                                            orCreateMorph.commit(fDp);
                                        }
                                    }
                                });
                            }
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void syncFloatingPillInPlace(ViewGroup viewGroup) {
        boolean zBooleanValue;
        float f;
        float fMax;
        boolean z = true;
        if (!sHomePullActive) {
            LauncherFloatingPill launcherFloatingPill = sFloatingPill.get();
            if (viewGroup != null && launcherFloatingPill != null && launcherFloatingPill.getParent() == viewGroup) {
                if (!isLauncherPillAllowed(resolveLauncherActivity(viewGroup), viewGroup)) {
                    LauncherSearchMorph launcherSearchMorph = sActiveMorph.get();
                    if (launcherSearchMorph != null) {
                        launcherSearchMorph.dismissImmediate();
                    }
                    if (launcherFloatingPill.getVisibility() != 4) {
                        launcherFloatingPill.setVisibility(4);
                        return;
                    }
                    return;
                }
                if (!launcherFloatingPill.isInteracting()) {
                    launcherFloatingPill.syncFromStockPill(viewGroup);
                }
                boolean zIsStockPillInEntryState = isStockPillInEntryState(viewGroup);
                if (!zIsStockPillInEntryState && launcherFloatingPill.isInteracting()) {
                    launcherFloatingPill.cancelBounceImmediate();
                }
                RectF rectFComputeStockPillLocalRect = computeStockPillLocalRect(viewGroup);
                int iRound = Math.round(rectFComputeStockPillLocalRect.left);
                int iRound2 = Math.round(rectFComputeStockPillLocalRect.top);
                int iMax = Math.max(1, Math.round(rectFComputeStockPillLocalRect.width()));
                int iMax2 = Math.max(1, Math.round(rectFComputeStockPillLocalRect.height()));
                FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) launcherFloatingPill.getLayoutParams();
                if (layoutParams.width != iMax || layoutParams.height != iMax2 || layoutParams.leftMargin != iRound || layoutParams.topMargin != iRound2) {
                    layoutParams.width = iMax;
                    layoutParams.height = iMax2;
                    layoutParams.leftMargin = iRound;
                    layoutParams.topMargin = iRound2;
                    launcherFloatingPill.setLayoutParams(layoutParams);
                }
                if (launcherFloatingPill.getWidth() != iMax || launcherFloatingPill.getHeight() != iMax2 || launcherFloatingPill.getLeft() != iRound || launcherFloatingPill.getTop() != iRound2) {
                    launcherFloatingPill.measure(View.MeasureSpec.makeMeasureSpec(iMax, 1073741824), View.MeasureSpec.makeMeasureSpec(iMax2, 1073741824));
                    launcherFloatingPill.layout(iRound, iRound2, iRound + iMax, iRound2 + iMax2);
                }
                if (sActiveMorph.get() != null) {
                    if (launcherFloatingPill.getVisibility() != 4) {
                        launcherFloatingPill.setVisibility(4);
                        return;
                    }
                    return;
                }
                try {
                    Method declaredMethod = viewGroup.getClass().getDeclaredMethod("N", new Class[0]);
                    declaredMethod.setAccessible(true);
                    zBooleanValue = ((Boolean) declaredMethod.invoke(viewGroup, new Object[0])).booleanValue();
                } catch (Throwable th) {
                    zBooleanValue = true;
                }
                try {
                    Field fieldFindField = findField(viewGroup.getClass(), "e1");
                    f = fieldFindField != null ? fieldFindField.getFloat(viewGroup) : 1.0f;
                } catch (Throwable th2) {
                    f = 1.0f;
                }
                try {
                    Field fieldFindField2 = findField(viewGroup.getClass(), "F1");
                    if (fieldFindField2 != null) {
                        z = fieldFindField2.getBoolean(viewGroup);
                    }
                } catch (Throwable th3) {
                }
                if (zBooleanValue && z) {
                    fMax = zIsStockPillInEntryState ? 1.0f : Math.max(0.0f, Math.min(1.0f, f));
                } else {
                    fMax = 0.0f;
                }
                if (!zIsStockPillInEntryState && fMax < 0.95f) {
                    fMax = 0.0f;
                }
                if (fMax <= 0.01f) {
                    if (launcherFloatingPill.getVisibility() != 4) {
                        launcherFloatingPill.setVisibility(4);
                        return;
                    }
                    return;
                }
                launcherFloatingPill.setGlassHidden(false);
                if (launcherFloatingPill.getVisibility() != 0) {
                    launcherFloatingPill.setVisibility(0);
                    if (launcherFloatingPill.getGlassView() != null) {
                        launcherFloatingPill.getGlassView().refreshBlur();
                    }
                }
                if (SystemClock.uptimeMillis() >= sBreenoFadeInUntilMs && Math.abs(launcherFloatingPill.getAlpha() - fMax) > 0.005f) {
                    launcherFloatingPill.setAlpha(fMax);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isLauncherPillAllowed(Activity activity, View view) {
        Object objInvoke = null;
        if (activity == null) {
            return true;
        }
        Object objInvoke2 = null;
        try {
            objInvoke2 = activity.getClass().getMethod("getStateManager", new Class[0]).invoke(activity, new Object[0]);
        } catch (Throwable th0) {
        }
        if (objInvoke2 != null) {
            Object objInvoke3 = null;
            try {
                objInvoke3 = objInvoke2.getClass().getMethod("getState", new Class[0]).invoke(objInvoke2, new Object[0]);
            } catch (Throwable th1) {
            }
            try {
                objInvoke = objInvoke2.getClass().getMethod("getTargetState", new Class[0]).invoke(objInvoke2, new Object[0]);
            } catch (Throwable th) {
            }
            String strValueOf = objInvoke3 != null ? String.valueOf(objInvoke3) : "";
            String strValueOf2 = objInvoke != null ? String.valueOf(objInvoke) : strValueOf;
            if (sActiveMorph.get() != null && (strValueOf.contains("ALL_APPS") || strValueOf2.contains("ALL_APPS"))) {
                return false;
            }
            if (sActiveMorph.get() != null && strValueOf.contains("OVERVIEW") && strValueOf2.contains("OVERVIEW")) {
                int identifier = activity.getResources().getIdentifier("overview_panel", "id", "com.android.launcher");
                if (identifier == 0) {
                    return false;
                }
                View viewFindViewById = activity.findViewById(identifier);
                if (viewFindViewById != null && viewFindViewById.getVisibility() == 0 && viewFindViewById.getAlpha() > 0.5f) {
                    return false;
                }
            }
        }
        try {
            ClassLoader classLoader = view.getClass().getClassLoader();
            Object objInvoke4 = Class.forName("com.android.launcher3.AbstractFloatingView", false, classLoader).getMethod("getTopOpenView", Class.forName("com.android.launcher3.views.ActivityContext", false, classLoader)).invoke(null, activity);
            if (objInvoke4 == null) {
                return true;
            }
            String name = objInvoke4.getClass().getName();
            return (name.contains("Folder") || name.contains("Popup") || name.contains("Sheet") || name.contains("Menu") || name.contains("Widget") || name.contains("Dialog")) ? false : true;
        } catch (Throwable th2) {
            return true;
        }
    }

    private static RectF computeStockPillLocalRect(View view) {
        Object obj;
        Field fieldFindField;
        float width = view.getWidth();
        float height = view.getHeight();
        try {
            Class<?> cls = view.getClass();
            Field fieldFindField2 = findField(cls, "P0");
            Field fieldFindField3 = findField(cls, "Y0");
            Field fieldFindField4 = findField(cls, "Z0");
            Field fieldFindField5 = findField(cls, "W0");
            int i = (fieldFindField2 == null || (obj = fieldFindField2.get(view)) == null || (fieldFindField = findField(obj.getClass(), "z")) == null) ? 0 : fieldFindField.getInt(obj);
            int i2 = fieldFindField3 != null ? fieldFindField3.getInt(view) : 0;
            int i3 = fieldFindField4 != null ? fieldFindField4.getInt(view) : 0;
            float f = fieldFindField5 != null ? fieldFindField5.getFloat(view) : 0.0f;
            if (i2 == 0 || i3 == 0) {
                return new RectF(i - f, 0.0f, f + (width - i), height);
            }
            float f2 = (width - i2) * 0.5f;
            float f3 = (height - i3) * 0.5f;
            return new RectF((i + f2) - f, f3, f + ((width - i) - f2), height - f3);
        } catch (Throwable th) {
            return new RectF(0.0f, 0.0f, width, height);
        }
    }

    private static float computeEffectiveAlpha(View view, View view2) {
        float alpha = 1.0f;
        while (view != null && view != view2) {
            if (view.getVisibility() != 0) {
                return 0.0f;
            }
            alpha *= view.getAlpha();
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    alpha = ((Float) View.class.getMethod("getTransitionAlpha", new Class[0]).invoke(view, new Object[0])).floatValue() * alpha;
                } catch (Throwable th) {
                }
            }
            Object parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
        return alpha;
    }

    private static float[] computeEffectiveScale(View view, View view2) {
        float scaleY = 1.0f;
        float scaleX = 1.0f;
        while (view != null && view != view2) {
            scaleX *= view.getScaleX();
            scaleY *= view.getScaleY();
            Object parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
        return new float[]{scaleX, scaleY};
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

    private static Activity unwrapActivity(Context context) {
        for (Context baseContext = context; baseContext instanceof ContextWrapper; baseContext = ((ContextWrapper) baseContext).getBaseContext()) {
            if (baseContext instanceof Activity) {
                return (Activity) baseContext;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Activity resolveLauncherActivity(View view) {
        Field fieldFindField = findField(view.getClass(), "c");
        if (fieldFindField != null) {
            try {
                Object obj = fieldFindField.get(view);
                if (obj instanceof Activity) {
                    return (Activity) obj;
                }
            } catch (Throwable th) {
            }
        }
        while (view != null) {
            Activity activityUnwrapActivity = unwrapActivity(view.getContext());
            if (activityUnwrapActivity == null) {
                Object parent = view.getParent();
                view = parent instanceof View ? (View) parent : null;
            } else {
                return activityUnwrapActivity;
            }
        }
        return sLauncherActivity.get();
    }

    private static ViewGroup resolveHostContent(Activity activity, View view) {
        ViewGroup viewGroup = (ViewGroup) activity.findViewById(R.id.content);
        if (viewGroup == null && view != null && view.getRootView() != null) {
            View rootView = view.getRootView();
            View viewFindViewById = rootView.findViewById(R.id.content);
            if (viewFindViewById instanceof ViewGroup) {
                return (ViewGroup) viewFindViewById;
            }
            if (rootView instanceof ViewGroup) {
                return (ViewGroup) rootView;
            }
            return viewGroup;
        }
        return viewGroup;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static LauncherSearchMorph getOrCreateMorph(LauncherFloatingPill launcherFloatingPill) {
        ViewGroup viewGroupResolveHostContent;
        LauncherSearchMorph launcherSearchMorph = sActiveMorph.get();
        if (launcherSearchMorph == null || launcherSearchMorph.getParent() == null) {
            View view = sStockIndicator.get();
            Activity activityResolveLauncherActivity = view != null ? resolveLauncherActivity(view) : unwrapActivity(launcherFloatingPill.getContext());
            Activity activity = activityResolveLauncherActivity == null ? sLauncherActivity.get() : activityResolveLauncherActivity;
            if (activity != null && (viewGroupResolveHostContent = resolveHostContent(activity, launcherFloatingPill)) != null) {
                try {
                    LauncherSearchMorph launcherSearchMorph2 = new LauncherSearchMorph(activity, view != null ? view.getClass().getClassLoader() : activity.getClassLoader(), viewGroupResolveHostContent, launcherFloatingPill);
                    sActiveMorph = new WeakReference<>(launcherSearchMorph2);
                    launcherFloatingPill.setVisibility(4);
                    if (view != null) {
                        view.invalidate();
                    }
                    viewGroupResolveHostContent.addView(launcherSearchMorph2, new FrameLayout.LayoutParams(-1, -1));
                    if (Build.VERSION.SDK_INT >= 21) {
                        launcherSearchMorph2.setElevation(dp(activity, 64.0f));
                        launcherSearchMorph2.setTranslationZ(dp(activity, 64.0f));
                    }
                    launcherSearchMorph2.bringToFront();
                    return launcherSearchMorph2;
                } catch (Throwable th) {
                    XposedBridge.log("[OpenKlimtBetterSearch] LauncherSearchMorph init error: " + th);
                    return null;
                }
            }
            return null;
        }
        return launcherSearchMorph;
    }

    private static void ensurePackageChangeReceiver(final Context context) {
        if (!sPkgReceiverRegistered && context != null) {
            sPkgReceiverRegistered = true;
            try {
                IntentFilter intentFilter = new IntentFilter();
                intentFilter.addAction("android.intent.action.PACKAGE_ADDED");
                intentFilter.addAction("android.intent.action.PACKAGE_REMOVED");
                intentFilter.addAction("android.intent.action.PACKAGE_REPLACED");
                intentFilter.addDataScheme("package");
                context.registerReceiver(new BroadcastReceiver() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.23
                    @Override // android.content.BroadcastReceiver
                    public void onReceive(Context context2, Intent intent) {
                        if (intent != null) {
                            String action = intent.getAction();
                            Uri data = intent.getData();
                            String schemeSpecificPart = data != null ? data.getSchemeSpecificPart() : null;
                            if ("android.intent.action.PACKAGE_REMOVED".equals(action) && schemeSpecificPart != null) {
                                List<AppItem> list = BetterGlobalSearchHook.sCachedApps;
                                if (list != null) {
                                    ArrayList arrayList = new ArrayList(list.size());
                                    for (AppItem appItem : list) {
                                        if (appItem != null && !schemeSpecificPart.equals(appItem.packageName)) {
                                            arrayList.add(appItem);
                                        }
                                    }
                                    List unused = BetterGlobalSearchHook.sCachedApps = arrayList;
                                }
                                List<AppItem> list2 = BetterGlobalSearchHook.sCachedSuggestedApps;
                                if (list2 != null) {
                                    ArrayList arrayList2 = new ArrayList(list2.size());
                                    for (AppItem appItem2 : list2) {
                                        if (appItem2 != null && !schemeSpecificPart.equals(appItem2.packageName)) {
                                            arrayList2.add(appItem2);
                                        }
                                    }
                                    List unused2 = BetterGlobalSearchHook.sCachedSuggestedApps = arrayList2;
                                }
                            }
                            long unused3 = BetterGlobalSearchHook.sAppsLastLoadMs = 0L;
                            BetterGlobalSearchHook.ensureAppsLoaded(context);
                        }
                    }
                }, intentFilter);
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<AppItem> buildRankedSuggestionsBg(Context context, List<AppItem> list) {
        if (context == null || list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashMap<String, AppItem> linkedHashMap = new LinkedHashMap<>();
        for (AppItem appItem : list) {
            if (appItem != null && appItem.packageName != null && !"com.android.launcher".equals(appItem.packageName) && !linkedHashMap.containsKey(appItem.packageName)) {
                linkedHashMap.put(appItem.packageName, appItem);
            }
        }
        ArrayList arrayList = new ArrayList(12);
        HashSet hashSet = new HashSet();
        UsageStatsManager usageStatsManager = (UsageStatsManager) context.getSystemService("usagestats");
        if (usageStatsManager != null) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            List<UsageStats> listQueryUsageStats = usageStatsManager.queryUsageStats(0, jCurrentTimeMillis - 604800000, jCurrentTimeMillis);
            if (listQueryUsageStats != null && !listQueryUsageStats.isEmpty()) {
                Collections.sort(listQueryUsageStats, new Comparator<UsageStats>() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.24
                    @Override // java.util.Comparator
                    public int compare(UsageStats usageStats, UsageStats usageStats2) {
                        return Long.compare(usageStats2.getLastTimeUsed(), usageStats.getLastTimeUsed());
                    }
                });
                for (UsageStats usageStats : listQueryUsageStats) {
                    if (arrayList.size() >= 12) {
                        break;
                    }
                    String packageName = usageStats.getPackageName();
                    if (packageName != null && !hashSet.contains(packageName) && linkedHashMap.containsKey(packageName) && usageStats.getLastTimeUsed() > 0) {
                        hashSet.add(packageName);
                        arrayList.add((AppItem) linkedHashMap.get(packageName));
                    }
                }
            }
        }
        try {
            String string = context.getSharedPreferences(LAUNCHER_PREFS, 0).getString(KEY_RECENT_APPS, "");
            if (string != null && !string.isEmpty()) {
                for (String str : string.split("\n")) {
                    if (arrayList.size() >= 12) {
                        break;
                    }
                    if (str != null && !str.isEmpty() && !hashSet.contains(str) && linkedHashMap.containsKey(str)) {
                        hashSet.add(str);
                        arrayList.add((AppItem) linkedHashMap.get(str));
                    }
                }
            }
        } catch (Throwable th) {
        }
        for (AppItem appItem2 : linkedHashMap.values()) {
            if (arrayList.size() >= 12) {
                break;
            }
            if (!hashSet.contains(appItem2.packageName)) {
                hashSet.add(appItem2.packageName);
                arrayList.add(appItem2);
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void ensureAppsLoaded(Context tmpContext) {
        if (tmpContext != null) {
            final Context context = tmpContext.getApplicationContext() != null ? tmpContext.getApplicationContext() : tmpContext;
            ensurePackageChangeReceiver(context);
            if (!sAppsLoading) {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (sCachedApps == null || sCachedSuggestedApps == null || jCurrentTimeMillis - sAppsLastLoadMs >= 30000) {
                    sAppsLoading = true;
                    new Thread(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.25
                        @Override // java.lang.Runnable
                        public void run() {
                            Context contextCreatePackageContext;
                            CharSequence charSequenceLoadLabel;
                            try {
                                PackageManager packageManager = context.getPackageManager();
                                Intent intent = new Intent("android.intent.action.MAIN");
                                intent.addCategory("android.intent.category.LAUNCHER");
                                List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(intent, 0);
                                ArrayList arrayList = new ArrayList(listQueryIntentActivities.size());
                                for (ResolveInfo resolveInfo : listQueryIntentActivities) {
                                    if (resolveInfo.activityInfo != null) {
                                        String str = resolveInfo.activityInfo.packageName;
                                        String str2 = resolveInfo.activityInfo.name;
                                        CharSequence charSequenceLoadLabel2 = resolveInfo.loadLabel(packageManager);
                                        Drawable drawableLoadIcon = null;
                                        try {
                                            drawableLoadIcon = resolveInfo.loadIcon(packageManager);
                                        } catch (Throwable th) {
                                        }
                                        arrayList.add(new AppItem(charSequenceLoadLabel2 != null ? charSequenceLoadLabel2.toString() : str, str, str2, drawableLoadIcon));
                                    }
                                }
                                Collections.sort(arrayList, new Comparator<AppItem>() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.25.1
                                    @Override // java.util.Comparator
                                    public int compare(AppItem appItem, AppItem appItem2) {
                                        return appItem.label.compareToIgnoreCase(appItem2.label);
                                    }
                                });
                                List listBuildRankedSuggestionsBg = BetterGlobalSearchHook.buildRankedSuggestionsBg(context, arrayList);
                                if (BetterGlobalSearchHook.sQuickSettingsIcons == null) {
                                    try {
                                        String[][] strArr = {new String[]{"settings_wifi_ic", "ic_shortcut_wifi"}, new String[]{"settings_bluetooh_ic", "ic_shortcut_bluetooth"}, new String[]{"settings_brightness_ic", "settings_search_brightness_ic"}, new String[]{"settings_sound_settings_ic", "settings_search_sound_settings_ic"}};
                                        Drawable[] drawableArr = new Drawable[strArr.length];
                                        Context contextCreatePackageContext2 = context.createPackageContext("com.android.settings", 2);
                                        Resources resources = contextCreatePackageContext2.getResources();
                                        int i = 0;
                                        while (true) {
                                            int i2 = i;
                                            if (i2 >= strArr.length) {
                                                break;
                                            }
                                            try {
                                                int identifier = resources.getIdentifier(strArr[i2][0], "drawable", "com.android.settings");
                                                if (identifier == 0) {
                                                    identifier = resources.getIdentifier(strArr[i2][1], "drawable", "com.android.settings");
                                                }
                                                if (identifier != 0) {
                                                    drawableArr[i2] = resources.getDrawable(identifier, contextCreatePackageContext2.getTheme());
                                                }
                                            } catch (Throwable th2) {
                                            }
                                            i = i2 + 1;
                                        }
                                        Drawable[] unused = BetterGlobalSearchHook.sQuickSettingsIcons = drawableArr;
                                    } catch (Throwable th3) {
                                    }
                                }
                                if (BetterGlobalSearchHook.sCachedMediaOutputIcon == null) {
                                    try {
                                        if (BetterGlobalSearchHook.sSysUiCtx != null) {
                                            contextCreatePackageContext = BetterGlobalSearchHook.sSysUiCtx;
                                        } else {
                                            contextCreatePackageContext = context.createPackageContext("com.android.systemui", 2);
                                        }
                                        Drawable drawable = contextCreatePackageContext.getResources().getDrawable(2131237104, null);
                                        if (drawable != null) {
                                            Drawable unused2 = BetterGlobalSearchHook.sCachedMediaOutputIcon = drawable.mutate();
                                        }
                                    } catch (Throwable th4) {
                                    }
                                }
                                if (BetterGlobalSearchHook.sCachedRomSettings == null) {
                                    try {
                                        PackageInfo packageInfo = packageManager.getPackageInfo("com.android.settings", 1);
                                        if (packageInfo != null && packageInfo.activities != null) {
                                            ArrayList arrayList2 = new ArrayList();
                                            HashSet hashSet = new HashSet();
                                            for (ToggleItem toggleItem : BetterGlobalSearchHook.SYSTEM_TOGGLES) {
                                                hashSet.add(toggleItem.titleEn.toLowerCase(Locale.ROOT));
                                                hashSet.add(toggleItem.titleRu.toLowerCase(Locale.ROOT));
                                            }
                                            for (ActivityInfo activityInfo : packageInfo.activities) {
                                                if (activityInfo != null && activityInfo.exported && activityInfo.enabled && activityInfo.labelRes != 0 && (charSequenceLoadLabel = activityInfo.loadLabel(packageManager)) != null) {
                                                    String strTrim = charSequenceLoadLabel.toString().trim();
                                                    if (strTrim.length() >= 2 && strTrim.length() <= 48) {
                                                        String lowerCase = strTrim.toLowerCase(Locale.ROOT);
                                                        if (!"settings".equals(lowerCase) && !"настройки".equals(lowerCase) && !hashSet.contains(lowerCase)) {
                                                            hashSet.add(lowerCase);
                                                            arrayList2.add(new ToggleItem(strTrim, strTrim, "System Settings", "Системные настройки", "", lowerCase + " " + ((activityInfo.name == null || !activityInfo.name.contains(".")) ? "" : activityInfo.name.substring(activityInfo.name.lastIndexOf(46) + 1)).toLowerCase(Locale.ROOT), null, "com.android.settings", activityInfo.name));
                                                        }
                                                    }
                                                }
                                            }
                                            List unused3 = BetterGlobalSearchHook.sCachedRomSettings = arrayList2;
                                        }
                                    } catch (Throwable th5) {
                                    }
                                }
                                List unused4 = BetterGlobalSearchHook.sCachedApps = arrayList;
                                List unused5 = BetterGlobalSearchHook.sCachedSuggestedApps = listBuildRankedSuggestionsBg;
                                long unused6 = BetterGlobalSearchHook.sAppsLastLoadMs = System.currentTimeMillis();
                                LauncherSearchMorph launcherSearchMorph = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                if (launcherSearchMorph != null) {
                                    launcherSearchMorph.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.25.2
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            LauncherSearchMorph launcherSearchMorph2 = (LauncherSearchMorph) BetterGlobalSearchHook.sActiveMorph.get();
                                            if (launcherSearchMorph2 == null) {
                                                return;
                                            }
                                            launcherSearchMorph2.refreshResults();
                                        }
                                    });
                                }
                            } catch (Throwable th6) {
                                XposedBridge.log("[OpenKlimtBetterSearch] App load error: " + th6);
                            } finally {
                                boolean unused7 = BetterGlobalSearchHook.sAppsLoading = false;
                            }
                        }
                    }).start();
                }
            }
        }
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

    /* JADX INFO: Access modifiers changed from: private */
    public static int dp(Context context, float f) {
        return Math.round(context.getResources().getDisplayMetrics().density * f);
    }

    private static final class LauncherSearchMorph extends FrameLayout {
        private static final String MEDIA_GLOW_AGSL = "uniform float2 uSize;\nuniform float uRadius;\nuniform float uDensity;\nuniform float4 uGlowColor;\nfloat sdRoundBox(vec2 p, vec2 b, float r) {\n    vec2 q = abs(p) - b + vec2(r);\n    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n}\nhalf4 main(float2 fragCoord) {\n    vec2 halfSize = uSize * 0.5;\n    float d = sdRoundBox(fragCoord - halfSize, halfSize, uRadius);\n    if (d > 0.0) return half4(0.0);\n    float edgeDist = -d;\n    float yNorm = clamp(fragCoord.y / max(1.0, uSize.y), 0.0, 1.0);\n    float vWeight = smoothstep(0.10, 1.0, yNorm);\n    float vBoost = pow(vWeight, 1.45);\n    float glowWidth = mix(7.0, 24.0, vWeight) * uDensity;\n    float falloff = exp(-edgeDist / glowWidth);\n    float rim = exp(-edgeDist / (3.5 * uDensity)) * 0.48;\n    float a = clamp((falloff * 0.44 + rim) * vBoost, 0.0, 0.85);\n    return half4(uGlowColor.rgb * a, a);\n}\n";
        private static final int PILL_BLUR_STEPS = 16;
        private static final float PILL_BLUR_STEP_PX = 3.0f;
        private static boolean sAquReflectInit;
        private static boolean sBlurBehindReflectInit;
        private static Method sGetRunningAppCloseAnimMethod;
        private static Method sGetStateManagerMethod;
        private static Method sGetStateMethod;
        private static Method sGetTargetStateMethod;
        private static Method sSetBlurBehindRadiusMethod;
        private static boolean sStateReflectInit;
        private final Activity activity;
        private Object backCallbackObj;
        private final float baseDb;
        private final float baseDl;
        private final float baseDr;
        private final float baseDt;
        private final View bgTarget;
        private Bitmap blurredIconsBmp;
        private final LinearLayout breenoBar;
        private final LauncherBlurGlassView breenoGlass;
        private boolean cancelAborted;
        private ValueAnimator cancelAnim;
        private float cardDragStartOffset;
        private boolean closing;
        private final int colorCardBg;
        private final int colorChipBg;
        private final int colorDivider;
        private final int colorTextPrimary;
        private final int colorTextSecondary;
        private ValueAnimator commitAnim;
        private boolean committed;
        private float downX;
        private float downY;
        private boolean dragMode;
        private boolean dragging;
        private boolean draggingCards;
        private boolean draggingNews;
        private boolean draggingUp;
        private final LauncherFloatingPill floatingPill;
        private final LauncherBlurGlassView glass;
        private final int headerH;
        private final LinearLayout histBox;
        private final LauncherBlurGlassView histGlass;
        private final float histH;
        private final FrameLayout histPanel;
        private ValueAnimator histSplitBounceAnim;
        private final ViewGroup hostContent;
        private final View iconBlurOverlay;
        private boolean inHeaderOrHistDown;
        private boolean inHistDown;
        private boolean inSeekBarDown;
        private final EditText input;
        private final boolean isDark;
        private String mActiveMediaPkg;
        private int mAppliedBgBlurStep;
        private int mAppliedWallpaperBlurPx;
        private Object[] mCachedBgBlurs;
        private Object mCachedNormalState;
        private View mCachedOverviewPanel;
        private Method mCachedSetRenderEffect;
        private int mCard0L;
        private int mCard0R;
        private int mCard1L;
        private int mCard1R;
        private float mCardOffset;
        private int mCardPage;
        private ValueAnimator mCardSnapAnim;
        private boolean mCardsBuilt;
        private long mCommitStartMs;
        private int mDisplayedGlowColor;
        private boolean mEdgeBackDown;
        private int mGlassB;
        private int mGlassL;
        private int mGlassR;
        private int mGlassT;
        private float mGlassTouchDownX;
        private float mGlassTouchDownY;
        private boolean mHasRemoteMediaState;
        private boolean mHasRemoteQsState;
        private int mHintT;
        private int mHistB;
        private int mHistL;
        private int mHistR;
        private float mHistSplitBounce;
        private boolean mHistSplitTriggered;
        private int mHistT;
        private boolean mJustClearedHistory;
        private int mLastBreenoBlurStep;
        private String mLastGlowTrackKey;
        private int mLastHistBlurStep;
        private long mLastLiveBgDrawMs;
        private int mLastMediaBlurStep;
        private int mLastPanelBlurStep;
        private int mLastPillBlurStep;
        private long mLastStateCheckMs;
        private ImageView mMediaAppBadgeIv;
        private ImageView mMediaArtIv;
        private ImageView mMediaBigAppBadgeIv;
        private ImageView mMediaBigArtIv;
        private FrameLayout mMediaBigArtWrap;
        private View mMediaBottomGlow;
        private boolean mMediaCardBuilt;
        private LinearLayout mMediaCompactProgRow;
        private LinearLayout mMediaCompactTopRow;
        private TextView mMediaDurTv;
        private long mMediaDurationMs;
        private TextView mMediaExpDurTv;
        private TextView mMediaExpPosTv;
        private LinearLayout mMediaExpProgRow;
        private SeekBar mMediaExpSeekBar;
        private TextView mMediaExpSubTv;
        private TextView mMediaExpTitleTv;
        private FrameLayout mMediaExpandedTopWrap;
        private ValueAnimator mMediaGlowAnim;
        private int mMediaGlowColor;
        private View mMediaHandle;
        private boolean mMediaLastPlaying;
        private ImageView mMediaLikeIv;
        private boolean mMediaLiked;
        private ImageView mMediaNextIv;
        private LinearLayout mMediaOutputBtn;
        private boolean mMediaPlayInit;
        private ImageView mMediaPlayIv;
        private long mMediaPlayOverrideUntilMs;
        private boolean mMediaPlaying;
        private TextView mMediaPosTv;
        private long mMediaPositionMs;
        private ImageView mMediaPrevIv;
        private final AtomicInteger mMediaSearchSeq;
        private SeekBar mMediaSeekBar;
        private ImageView mMediaShuffleIv;
        private TextView mMediaSubTv;
        private final Runnable mMediaTickRunnable;
        private TextView mMediaTitleTv;
        private View mMediaTopGlowOverlay;
        private View mMediaTopSpacer;
        private boolean mMediaUserSeeking;
        private LinearLayout mMediaVolRow;
        private SeekBar mMediaVolSeekBar;
        private boolean mMediaVolUserSeeking;
        private VelocityTracker mMorphVt;
        private ValueAnimator mNewsExpandAnim;
        private float mNewsExpandP;
        private boolean mNewsExpanded;
        private LinearLayout mNewsListBox;
        private TextView mNewsRefreshBtn;
        private ScrollView mNewsScrollView;
        private boolean mOverviewPanelLookedUp;
        private final TextView mPullHintTv;
        private ViewTreeObserver.OnPreDrawListener mRecentsPreDrawListener;
        private boolean mRemoteBtOn;
        private int mRemoteRingerMode;
        private boolean mRemoteTorchOn;
        private boolean mRemoteWifiOn;
        private final Path mScrimCutoutPath;
        private final RectF mScrimTmpRect;
        private final LinearLayout mSearchBottomSuggestBox;
        private boolean mStaticLayersCached;
        private int mSuggestB;
        private int mSuggestBuiltRows;
        private int mSuggestT;
        private BroadcastReceiver mSysUiBridgeReceiver;
        private Drawable mSysUiGlowDrawable;
        private int mSysUiMediaGlowColor;
        private LauncherBlurGlassView mTouchedGlass;
        private final LinearLayout mediaBox;
        private final LauncherBlurGlassView mediaGlass;
        private final FrameLayout mediaPanel;
        private boolean metaBallChainApplied;
        private final ImageView morphPillOverlay;
        private float newsDragStartP;
        private final float openHistB;
        private final float openHistT;
        private boolean outsideDown;
        private final FrameLayout panel;
        private final float pillCornerDp;
        private float progress;
        private float pull;
        private final LinearLayout resList;
        private final View scrimView;
        private final LinearLayout suggestBox;
        private final LauncherBlurGlassView suggestGlass;
        private final FrameLayout suggestPanel;
        private final ScrollView sv;
        private final float tgtB;
        private final float tgtL;
        private final float tgtR;
        private final float tgtT;
        private float upStretch;
        private static boolean sPillBlurReflectInit = false;
        private static Method sPillCreateBlurMethod = null;
        private static Method sPillSetRenderEffectMethod = null;
        private static Object[] sCachedPillBlurEffects = null;
        private static Object[] sCachedBgBlurEffects = null;

        LauncherSearchMorph(final Activity activity, ClassLoader classLoader, ViewGroup viewGroup, LauncherFloatingPill launcherFloatingPill) {
            super(activity);
            View view;
            this.mStaticLayersCached = false;
            this.mMediaCardBuilt = false;
            this.mLastLiveBgDrawMs = 0L;
            this.mCommitStartMs = 0L;
            this.mMediaSearchSeq = new AtomicInteger(0);
            this.mJustClearedHistory = false;
            this.pull = 0.0f;
            this.progress = 0.0f;
            this.upStretch = 0.0f;
            this.committed = false;
            this.closing = false;
            this.cancelAborted = false;
            this.metaBallChainApplied = false;
            this.mHistSplitBounce = 0.0f;
            this.mHistSplitTriggered = false;
            this.mCardOffset = 0.0f;
            this.mCardPage = 0;
            this.cardDragStartOffset = 0.0f;
            this.draggingCards = false;
            this.inHistDown = false;
            this.inSeekBarDown = false;
            this.mNewsExpandP = 0.0f;
            this.mNewsExpanded = false;
            this.draggingNews = false;
            this.newsDragStartP = 0.0f;
            this.mSysUiBridgeReceiver = null;
            this.dragMode = false;
            this.dragging = false;
            this.draggingUp = false;
            this.outsideDown = false;
            this.inHeaderOrHistDown = false;
            this.mMorphVt = null;
            this.backCallbackObj = null;
            this.mAppliedBgBlurStep = 0;
            this.mCachedBgBlurs = null;
            this.mCachedSetRenderEffect = null;
            this.mAppliedWallpaperBlurPx = 0;
            this.mLastPillBlurStep = -1;
            this.mLastPanelBlurStep = -1;
            this.mLastHistBlurStep = -1;
            this.mLastMediaBlurStep = -1;
            this.mLastBreenoBlurStep = -1;
            this.mSuggestBuiltRows = 0;
            this.mScrimCutoutPath = new Path();
            this.mScrimTmpRect = new RectF();
            this.mRecentsPreDrawListener = null;
            this.mCachedOverviewPanel = null;
            this.mOverviewPanelLookedUp = false;
            this.mCachedNormalState = null;
            this.mLastStateCheckMs = 0L;
            this.mEdgeBackDown = false;
            this.mCardsBuilt = false;
            this.mMediaDurationMs = 0L;
            this.mMediaUserSeeking = false;
            this.mMediaVolUserSeeking = false;
            this.mHasRemoteMediaState = false;
            this.mHasRemoteQsState = false;
            this.mRemoteWifiOn = false;
            this.mRemoteBtOn = false;
            this.mRemoteTorchOn = false;
            this.mRemoteRingerMode = 2;
            this.mMediaLiked = false;
            this.mMediaLastPlaying = false;
            this.mMediaPlayInit = false;
            this.mMediaPlayOverrideUntilMs = 0L;
            this.mMediaGlowColor = 0;
            this.mDisplayedGlowColor = 0;
            this.mMediaGlowAnim = null;
            this.mSysUiMediaGlowColor = 0;
            this.mLastGlowTrackKey = "";
            this.mSysUiGlowDrawable = null;
            this.mMediaPlaying = false;
            this.mMediaPositionMs = 0L;
            this.mMediaTickRunnable = new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.59
                @Override // java.lang.Runnable
                public void run() {
                    if (!LauncherSearchMorph.this.closing && LauncherSearchMorph.this.isAttachedToWindow() && LauncherSearchMorph.this.mMediaPlaying && LauncherSearchMorph.this.mMediaDurationMs > 0) {
                        if (!LauncherSearchMorph.this.mMediaUserSeeking && LauncherSearchMorph.this.mMediaSeekBar != null && LauncherSearchMorph.this.mMediaPosTv != null) {
                            LauncherSearchMorph.this.mMediaPositionMs = Math.min(LauncherSearchMorph.this.mMediaDurationMs, LauncherSearchMorph.this.mMediaPositionMs + 1000);
                            int iMax = (int) Math.max(0L, Math.min(1000L, (LauncherSearchMorph.this.mMediaPositionMs * 1000) / LauncherSearchMorph.this.mMediaDurationMs));
                            String durationMs = LauncherSearchMorph.this.formatDurationMs(LauncherSearchMorph.this.mMediaPositionMs);
                            LauncherSearchMorph.this.mMediaSeekBar.setProgress(iMax);
                            LauncherSearchMorph.this.mMediaPosTv.setText(durationMs);
                            if (LauncherSearchMorph.this.mMediaExpSeekBar != null) {
                                LauncherSearchMorph.this.mMediaExpSeekBar.setProgress(iMax);
                            }
                            if (LauncherSearchMorph.this.mMediaExpPosTv != null) {
                                LauncherSearchMorph.this.mMediaExpPosTv.setText(durationMs);
                            }
                        }
                        LauncherSearchMorph.this.postDelayed(this, 1000L);
                    }
                }
            };
            this.activity = activity;
            this.hostContent = viewGroup;
            this.floatingPill = launcherFloatingPill;
            this.isDark = (activity.getResources().getConfiguration().uiMode & 48) == 32;
            this.colorTextPrimary = -657414;
            this.colorTextSecondary = -923733259;
            this.colorCardBg = 620756991;
            this.colorChipBg = 721420287;
            this.colorDivider = 620756991;
            setWillNotDraw(true);
            disableForceDark(this);
            setClipChildren(false);
            setClipToPadding(false);
            if (Build.VERSION.SDK_INT >= 21) {
                setElevation(0.0f);
            }
            int i = 0;
            while (true) {
                if (i >= viewGroup.getChildCount()) {
                    view = null;
                    break;
                }
                View childAt = viewGroup.getChildAt(i);
                if (childAt != this && childAt != launcherFloatingPill && childAt.getVisibility() == 0) {
                    view = childAt;
                    break;
                }
                i++;
            }
            this.bgTarget = view;
            float fMax = Math.max(1.0f, activity.getResources().getDisplayMetrics().density);
            int[] iArr = new int[2];
            viewGroup.getLocationInWindow(iArr);
            if (launcherFloatingPill.getParent() instanceof View) {
                int[] iArr2 = new int[2];
                ((View) launcherFloatingPill.getParent()).getLocationInWindow(iArr2);
                this.baseDl = (iArr2[0] - iArr[0]) + launcherFloatingPill.getLeft();
                this.baseDt = (iArr2[1] - iArr[1]) + launcherFloatingPill.getTop();
            } else {
                int[] iArr3 = new int[2];
                launcherFloatingPill.getLocationInWindow(iArr3);
                this.baseDl = (iArr3[0] - iArr[0]) - launcherFloatingPill.getTranslationX();
                this.baseDt = (iArr3[1] - iArr[1]) - launcherFloatingPill.getTranslationY();
            }
            this.baseDr = this.baseDl + Math.max(1, launcherFloatingPill.getWidth());
            this.baseDb = this.baseDt + Math.max(1, launcherFloatingPill.getHeight());
            this.pillCornerDp = Math.max(14.0f, Math.min(24.0f, Math.min(launcherFloatingPill.getCornerRadiusPx(), Math.min(Math.max(1, launcherFloatingPill.getWidth()), Math.max(1, launcherFloatingPill.getHeight())) * 0.5f) / fMax));
            DisplayMetrics displayMetrics = activity.getResources().getDisplayMetrics();
            float width = viewGroup.getWidth() > 0 ? viewGroup.getWidth() : displayMetrics.widthPixels;
            float height = viewGroup.getHeight() > 0 ? viewGroup.getHeight() : displayMetrics.heightPixels;
            int statusBarHeight = getStatusBarHeight(activity);
            this.tgtL = BetterGlobalSearchHook.dp(activity, 14.0f);
            this.tgtR = width - BetterGlobalSearchHook.dp(activity, 14.0f);
            this.tgtT = BetterGlobalSearchHook.dp(activity, 10.0f) + statusBarHeight;
            this.tgtB = this.tgtT + Math.min(BetterGlobalSearchHook.dp(activity, 400.0f), 0.49f * height);
            this.histH = BetterGlobalSearchHook.dp(activity, 148.0f);
            this.openHistB = height - BetterGlobalSearchHook.dp(activity, 24.0f);
            this.openHistT = this.openHistB - this.histH;
            this.headerH = BetterGlobalSearchHook.dp(activity, 58.0f);
            LauncherBlurGlassView glassView = launcherFloatingPill.getGlassView();
            float cornerRadiusPx = launcherFloatingPill.getCornerRadiusPx();
            this.scrimView = new View(activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.1
                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    LauncherSearchMorph.this.drawScrimOverlay(canvas);
                }
            };
            this.scrimView.setWillNotDraw(false);
            addView(this.scrimView, 0, new FrameLayout.LayoutParams(-1, -1));
            this.glass = new LauncherBlurGlassView(activity, classLoader, this.isDark, cornerRadiusPx, 12);
            if (glassView != null && glassView.hasBlurParams()) {
                this.glass.setBlurParams(glassView.getBlendMode(), glassView.getBlendColor(), glassView.getMixColor());
            }
            addView(this.glass, new FrameLayout.LayoutParams(1, 1));
            this.histGlass = new LauncherBlurGlassView(activity, classLoader, this.isDark, BetterGlobalSearchHook.dp(activity, 30.0f), 12);
            if (glassView != null && glassView.hasBlurParams()) {
                this.histGlass.setBlurParams(glassView.getBlendMode(), glassView.getBlendColor(), glassView.getMixColor());
            }
            addView(this.histGlass, new FrameLayout.LayoutParams(1, 1));
            this.mediaGlass = new LauncherBlurGlassView(activity, classLoader, this.isDark, BetterGlobalSearchHook.dp(activity, 30.0f), 12);
            if (glassView != null && glassView.hasBlurParams()) {
                this.mediaGlass.setBlurParams(glassView.getBlendMode(), glassView.getBlendColor(), glassView.getMixColor());
            }
            this.mediaGlass.setVisibility(4);
            this.mediaGlass.setAlpha(0.0f);
            addView(this.mediaGlass, new FrameLayout.LayoutParams(1, 1));
            this.breenoGlass = new LauncherBlurGlassView(activity, classLoader, this.isDark, BetterGlobalSearchHook.dp(activity, 22.0f), 12);
            if (glassView != null && glassView.hasBlurParams()) {
                this.breenoGlass.setBlurParams(glassView.getBlendMode(), glassView.getBlendColor(), glassView.getMixColor());
            }
            this.breenoGlass.setVisibility(4);
            this.breenoGlass.setAlpha(0.0f);
            addView(this.breenoGlass, new FrameLayout.LayoutParams(1, 1));
            this.suggestGlass = null;
            this.glass.setMetaBallActive(false);
            this.histGlass.setMetaBallActive(false);
            this.mediaGlass.setMetaBallActive(false);
            this.breenoGlass.setMetaBallActive(false);
            this.blurredIconsBmp = null;
            final boolean[] zArr = {false};
            final View view2 = new View(activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.2
                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    if (LauncherSearchMorph.this.bgTarget != null && !zArr[0] && LauncherSearchMorph.this.clamp01(LauncherSearchMorph.this.progress) > 0.005f) {
                        zArr[0] = true;
                        try {
                            canvas.save();
                            float scaleX = LauncherSearchMorph.this.bgTarget.getScaleX();
                            float scaleY = LauncherSearchMorph.this.bgTarget.getScaleY();
                            if (scaleX != 1.0f || scaleY != 1.0f) {
                                canvas.scale(scaleX, scaleY, LauncherSearchMorph.this.bgTarget.getPivotX(), LauncherSearchMorph.this.bgTarget.getPivotY());
                            }
                            canvas.translate(LauncherSearchMorph.this.bgTarget.getLeft() + LauncherSearchMorph.this.bgTarget.getTranslationX(), LauncherSearchMorph.this.bgTarget.getTop() + LauncherSearchMorph.this.bgTarget.getTranslationY());
                            LauncherSearchMorph.this.bgTarget.draw(canvas);
                            canvas.restore();
                            zArr[0] = false;
                        } catch (Throwable th) {
                            zArr[0] = false;
                            throw th;
                        }
                    }
                }
            };
            view2.setWillNotDraw(false);
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    Class<?> cls = Class.forName("android.graphics.RenderEffect");
                    float fDp = BetterGlobalSearchHook.dp(activity, 20.0f);
                    View.class.getMethod("setRenderEffect", cls).invoke(view2, cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class).invoke(null, Float.valueOf(fDp), Float.valueOf(fDp), Shader.TileMode.MIRROR));
                } catch (Throwable th) {
                }
            }
            final Runnable runnable = new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.3
                @Override // java.lang.Runnable
                public void run() {
                    if (!LauncherSearchMorph.this.closing && LauncherSearchMorph.this.isAttachedToWindow()) {
                        if (LauncherSearchMorph.this.progress > 0.005f) {
                            view2.invalidate();
                        }
                        LauncherSearchMorph.this.postDelayed(this, 500L);
                    }
                }
            };
            this.iconBlurOverlay = new FrameLayout(activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.4
                private final Path mClipPath = new Path();
                private final RectF mTmpR = new RectF();

                @Override // android.view.ViewGroup, android.view.View
                protected void onAttachedToWindow() {
                    super.onAttachedToWindow();
                    removeCallbacks(runnable);
                    postDelayed(runnable, 500L);
                }

                @Override // android.view.ViewGroup, android.view.View
                protected void onDetachedFromWindow() {
                    removeCallbacks(runnable);
                    super.onDetachedFromWindow();
                }

                @Override // android.view.ViewGroup, android.view.View
                protected void dispatchDraw(Canvas canvas) {
                    float fClamp01 = LauncherSearchMorph.this.clamp01(LauncherSearchMorph.this.progress);
                    if (fClamp01 > 0.005f) {
                        this.mClipPath.reset();
                        if (LauncherSearchMorph.this.glass != null && LauncherSearchMorph.this.glass.getVisibility() == 0 && LauncherSearchMorph.this.mGlassR > LauncherSearchMorph.this.mGlassL && LauncherSearchMorph.this.mGlassB > LauncherSearchMorph.this.mGlassT) {
                            this.mTmpR.set(LauncherSearchMorph.this.mGlassL, LauncherSearchMorph.this.mGlassT, LauncherSearchMorph.this.mGlassR, LauncherSearchMorph.this.mGlassB);
                            float fMin = Math.min(LauncherSearchMorph.this.glass.getLiveCornerRadiusPx(), Math.min(this.mTmpR.width(), this.mTmpR.height()) * 0.5f);
                            this.mClipPath.addRoundRect(this.mTmpR, fMin, fMin, Path.Direction.CW);
                        }
                        if (LauncherSearchMorph.this.histGlass != null && LauncherSearchMorph.this.histGlass.getVisibility() == 0 && LauncherSearchMorph.this.mCard0R > LauncherSearchMorph.this.mCard0L && LauncherSearchMorph.this.mHistB > LauncherSearchMorph.this.mHistT) {
                            this.mTmpR.set(LauncherSearchMorph.this.mCard0L, LauncherSearchMorph.this.mHistT, LauncherSearchMorph.this.mCard0R, LauncherSearchMorph.this.mHistB);
                            float fMin2 = Math.min(LauncherSearchMorph.this.histGlass.getLiveCornerRadiusPx(), Math.min(this.mTmpR.width(), this.mTmpR.height()) * 0.5f);
                            this.mClipPath.addRoundRect(this.mTmpR, fMin2, fMin2, Path.Direction.CW);
                        }
                        if (LauncherSearchMorph.this.mediaGlass != null && LauncherSearchMorph.this.mediaGlass.getVisibility() == 0 && LauncherSearchMorph.this.mCard1R > LauncherSearchMorph.this.mCard1L && LauncherSearchMorph.this.mHistB > LauncherSearchMorph.this.mHistT) {
                            this.mTmpR.set(LauncherSearchMorph.this.mCard1L, LauncherSearchMorph.this.mHistT, LauncherSearchMorph.this.mCard1R, LauncherSearchMorph.this.mHistB);
                            float fMin3 = Math.min(LauncherSearchMorph.this.mediaGlass.getLiveCornerRadiusPx(), Math.min(this.mTmpR.width(), this.mTmpR.height()) * 0.5f);
                            this.mClipPath.addRoundRect(this.mTmpR, fMin3, fMin3, Path.Direction.CW);
                        }
                        if (LauncherSearchMorph.this.breenoGlass != null && LauncherSearchMorph.this.breenoGlass.getVisibility() == 0 && LauncherSearchMorph.this.mHistR > LauncherSearchMorph.this.mHistL && LauncherSearchMorph.this.mHintT > 0) {
                            this.mTmpR.set(LauncherSearchMorph.this.mHistL, LauncherSearchMorph.this.mHintT, LauncherSearchMorph.this.mHistR, BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 44.0f) + LauncherSearchMorph.this.mHintT);
                            float fMin4 = Math.min(LauncherSearchMorph.this.breenoGlass.getLiveCornerRadiusPx(), Math.min(this.mTmpR.width(), this.mTmpR.height()) * 0.5f);
                            this.mClipPath.addRoundRect(this.mTmpR, fMin4, fMin4, Path.Direction.CW);
                        }
                        if (LauncherSearchMorph.this.suggestGlass != null && LauncherSearchMorph.this.suggestGlass.getVisibility() == 0 && LauncherSearchMorph.this.mHistR > LauncherSearchMorph.this.mHistL && LauncherSearchMorph.this.mSuggestB > LauncherSearchMorph.this.mSuggestT) {
                            this.mTmpR.set(LauncherSearchMorph.this.mHistL, LauncherSearchMorph.this.mSuggestT, LauncherSearchMorph.this.mHistR, LauncherSearchMorph.this.mSuggestB);
                            float fMin5 = Math.min(LauncherSearchMorph.this.suggestGlass.getLiveCornerRadiusPx(), Math.min(this.mTmpR.width(), this.mTmpR.height()) * 0.5f);
                            this.mClipPath.addRoundRect(this.mTmpR, fMin5, fMin5, Path.Direction.CW);
                        }
                        if (!this.mClipPath.isEmpty()) {
                            view2.setAlpha(fClamp01 * 0.5686275f);
                            canvas.save();
                            canvas.clipPath(this.mClipPath);
                            super.dispatchDraw(canvas);
                            canvas.restore();
                        }
                    }
                }
            };
            ((FrameLayout) this.iconBlurOverlay).addView(view2, new FrameLayout.LayoutParams(-1, -1));
            this.iconBlurOverlay.setWillNotDraw(false);
            addView(this.iconBlurOverlay, new FrameLayout.LayoutParams(-1, -1));
            this.morphPillOverlay = new ImageView(activity);
            this.morphPillOverlay.setScaleType(ImageView.ScaleType.FIT_XY);
            Bitmap bitmapCaptureContentSnapshot = launcherFloatingPill.captureContentSnapshot();
            if (bitmapCaptureContentSnapshot != null) {
                this.morphPillOverlay.setImageBitmap(bitmapCaptureContentSnapshot);
            }
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(Math.max(1, (int) (this.baseDr - this.baseDl)), Math.max(1, (int) (this.baseDb - this.baseDt)));
            layoutParams.leftMargin = (int) this.baseDl;
            layoutParams.topMargin = (int) this.baseDt;
            addView(this.morphPillOverlay, layoutParams);
            this.panel = new FrameLayout(activity);
            this.panel.setAlpha(0.0f);
            this.panel.setPivotX(0.0f);
            this.panel.setPivotY(0.0f);
            this.panel.setVisibility(4);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams((int) (this.tgtR - this.tgtL), (int) (this.tgtB - this.tgtT));
            layoutParams2.leftMargin = (int) this.tgtL;
            layoutParams2.topMargin = (int) this.tgtT;
            addView(this.panel, layoutParams2);
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            this.panel.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(PILL_BLUR_STEPS);
            linearLayout2.setPadding(BetterGlobalSearchHook.dp(activity, 18.0f), 0, BetterGlobalSearchHook.dp(activity, 8.0f), 0);
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, this.headerH));
            linearLayout2.addView(new View(activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.5
                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    Paint paint = new Paint(1);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setStrokeWidth(BetterGlobalSearchHook.dp(activity, 2.0f));
                    paint.setColor(LauncherSearchMorph.this.colorTextSecondary);
                    float width2 = getWidth();
                    canvas.drawCircle(width2 * 0.44f, 0.44f * width2, 0.3f * width2, paint);
                    canvas.drawLine(width2 * 0.66f, width2 * 0.66f, width2 * 0.88f, width2 * 0.88f, paint);
                }
            }, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(activity, 22.0f), BetterGlobalSearchHook.dp(activity, 22.0f)));
            this.input = new EditText(activity);
            this.input.setBackground(null);
            this.input.setHint(tr("Search apps, files, music, toggles...", "Приложения, файлы, музыка, настройки..."));
            this.input.setHintTextColor(this.colorTextSecondary);
            this.input.setTextColor(this.colorTextPrimary);
            this.input.setTextSize(2, 16.0f);
            this.input.setTypeface(Typeface.create("sans-serif", 0));
            this.input.setSingleLine(true);
            this.input.setImeOptions(3);
            this.input.setPadding(BetterGlobalSearchHook.dp(activity, 12.0f), 0, BetterGlobalSearchHook.dp(activity, 8.0f), 0);
            this.input.setFocusableInTouchMode(false);
            this.input.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    LauncherSearchMorph.this.input.setFocusableInTouchMode(true);
                    LauncherSearchMorph.this.input.requestFocus();
                    try {
                        InputMethodManager inputMethodManager = (InputMethodManager) LauncherSearchMorph.this.activity.getSystemService("input_method");
                        if (inputMethodManager != null) {
                            inputMethodManager.showSoftInput(LauncherSearchMorph.this.input, 1);
                        }
                    } catch (Throwable th2) {
                    }
                }
            });
            linearLayout2.addView(this.input, new LinearLayout.LayoutParams(0, -1, 1.0f));
            TextView textView = new TextView(activity);
            textView.setText("✕");
            textView.setTextSize(2, 16.0f);
            textView.setTextColor(this.colorTextSecondary);
            textView.setGravity(17);
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(activity, 44.0f), -1));
            textView.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    if (LauncherSearchMorph.this.input.getText().length() > 0) {
                        LauncherSearchMorph.this.input.setText("");
                    } else {
                        LauncherSearchMorph.this.collapse();
                    }
                }
            });
            View view3 = new View(activity);
            view3.setBackgroundColor(this.colorDivider);
            linearLayout.addView(view3, new LinearLayout.LayoutParams(-1, Math.max(1, BetterGlobalSearchHook.dp(activity, 0.7f))));
            this.sv = new ScrollView(activity);
            this.sv.setOverScrollMode(2);
            this.sv.setVerticalScrollBarEnabled(false);
            this.sv.setClipToPadding(false);
            this.sv.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.8
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view4, MotionEvent motionEvent) {
                    if (motionEvent.getActionMasked() == 0) {
                        LauncherSearchMorph.this.hideIme();
                        return false;
                    }
                    return false;
                }
            });
            this.sv.setFillViewport(true);
            this.resList = new LinearLayout(activity);
            this.resList.setOrientation(1);
            this.resList.setClipChildren(false);
            this.resList.setClipToPadding(false);
            this.resList.setPadding(BetterGlobalSearchHook.dp(activity, 10.0f), BetterGlobalSearchHook.dp(activity, 6.0f), BetterGlobalSearchHook.dp(activity, 10.0f), BetterGlobalSearchHook.dp(activity, 6.0f));
            this.sv.addView(this.resList, new ViewGroup.LayoutParams(-1, -2));
            linearLayout.addView(this.sv, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            this.mSearchBottomSuggestBox = new LinearLayout(activity);
            this.mSearchBottomSuggestBox.setOrientation(1);
            this.mSearchBottomSuggestBox.setClipChildren(false);
            this.mSearchBottomSuggestBox.setClipToPadding(false);
            this.mSearchBottomSuggestBox.setPadding(BetterGlobalSearchHook.dp(activity, 10.0f), 0, BetterGlobalSearchHook.dp(activity, 10.0f), BetterGlobalSearchHook.dp(activity, 10.0f));
            linearLayout.addView(this.mSearchBottomSuggestBox, new LinearLayout.LayoutParams(-1, -2));
            this.breenoBar = new LinearLayout(activity);
            this.breenoBar.setOrientation(0);
            this.breenoBar.setGravity(PILL_BLUR_STEPS);
            this.breenoBar.setPadding(BetterGlobalSearchHook.dp(activity, 16.0f), 0, BetterGlobalSearchHook.dp(activity, 14.0f), 0);
            this.breenoBar.setBackground(null);
            this.breenoBar.setAlpha(0.0f);
            this.breenoBar.setVisibility(4);
            ImageView imageView = new ImageView(activity);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Drawable cachedPkgIcon = getCachedPkgIcon("com.heytap.speechassist", "com.coloros.speechassist");
            imageView.setImageDrawable(cachedPkgIcon == null ? buildVectorIcon("ai", -8604929) : cachedPkgIcon);
            this.breenoBar.addView(imageView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(activity, 22.0f), BetterGlobalSearchHook.dp(activity, 22.0f)));
            TextView textView2 = new TextView(activity);
            textView2.setText(tr("Ask Breeno AI", "Спросить Breeno AI"));
            textView2.setTextSize(2, 14.0f);
            textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView2.setTextColor(this.colorTextPrimary);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams3.leftMargin = BetterGlobalSearchHook.dp(activity, 10.0f);
            this.breenoBar.addView(textView2, layoutParams3);
            TextView textView3 = new TextView(activity);
            textView3.setText("›");
            textView3.setTextSize(2, 18.0f);
            textView3.setTextColor(this.colorTextSecondary);
            this.breenoBar.addView(textView3, new LinearLayout.LayoutParams(-2, -2));
            this.breenoBar.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.9
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view4, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        view4.animate().cancel();
                        view4.animate().scaleX(0.965f).scaleY(0.965f).setDuration(100L).start();
                        return false;
                    }
                    if (actionMasked == 1 || actionMasked == 3) {
                        view4.animate().cancel();
                        view4.animate().scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(new OvershootInterpolator(1.6f)).start();
                        return false;
                    }
                    return false;
                }
            });
            this.breenoBar.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.10
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.launchBreenoAi();
                }
            });
            int iDp = BetterGlobalSearchHook.dp(activity, 44.0f);
            FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams((int) (this.tgtR - this.tgtL), iDp);
            layoutParams4.leftMargin = (int) this.tgtL;
            layoutParams4.topMargin = (int) ((this.openHistT - iDp) - BetterGlobalSearchHook.dp(activity, 10.0f));
            addView(this.breenoBar, layoutParams4);
            this.mPullHintTv = new TextView(activity);
            this.mPullHintTv.setText(tr("Pull down to close the search", "Потяните вниз, чтобы закрыть поиск"));
            this.mPullHintTv.setTextSize(2, 12.0f);
            this.mPullHintTv.setTypeface(Typeface.create("sans-serif-medium", 0));
            this.mPullHintTv.setTextColor(-855638017);
            this.mPullHintTv.setGravity(17);
            this.mPullHintTv.setAlpha(0.0f);
            this.mPullHintTv.setVisibility(4);
            FrameLayout.LayoutParams layoutParams5 = new FrameLayout.LayoutParams(-1, -2);
            layoutParams5.topMargin = (int) ((this.openHistT - iDp) - BetterGlobalSearchHook.dp(activity, 34.0f));
            addView(this.mPullHintTv, layoutParams5);
            this.suggestPanel = null;
            this.suggestBox = null;
            this.histPanel = new FrameLayout(activity);
            this.histPanel.setAlpha(0.0f);
            this.histPanel.setPivotX(0.0f);
            this.histPanel.setPivotY(0.0f);
            this.histPanel.setVisibility(4);
            FrameLayout.LayoutParams layoutParams6 = new FrameLayout.LayoutParams((int) (this.tgtR - this.tgtL), (int) this.histH);
            layoutParams6.leftMargin = (int) this.tgtL;
            layoutParams6.topMargin = (int) this.openHistT;
            addView(this.histPanel, layoutParams6);
            this.histPanel.setClipChildren(true);
            this.histPanel.setClipToPadding(true);
            this.histBox = new LinearLayout(activity);
            this.histBox.setOrientation(1);
            this.histBox.setClipChildren(true);
            this.histBox.setClipToPadding(true);
            this.histBox.setPadding(BetterGlobalSearchHook.dp(activity, 14.0f), BetterGlobalSearchHook.dp(activity, 11.0f), BetterGlobalSearchHook.dp(activity, 14.0f), BetterGlobalSearchHook.dp(activity, 11.0f));
            this.histPanel.addView(this.histBox, new FrameLayout.LayoutParams(-1, -1));
            this.mediaPanel = new FrameLayout(activity);
            this.mediaPanel.setAlpha(0.0f);
            this.mediaPanel.setPivotX(0.0f);
            this.mediaPanel.setPivotY(0.0f);
            this.mediaPanel.setVisibility(4);
            this.mediaPanel.setClipChildren(true);
            this.mediaPanel.setClipToPadding(true);
            FrameLayout.LayoutParams layoutParams7 = new FrameLayout.LayoutParams((int) (this.tgtR - this.tgtL), (int) this.histH);
            layoutParams7.leftMargin = (int) this.tgtL;
            layoutParams7.topMargin = (int) this.openHistT;
            addView(this.mediaPanel, layoutParams7);
            this.mMediaBottomGlow = new View(activity);
            this.mMediaBottomGlow.setAlpha(0.0f);
            this.mediaPanel.addView(this.mMediaBottomGlow, new FrameLayout.LayoutParams(-1, -1));
            this.mediaBox = new LinearLayout(activity);
            this.mediaBox.setOrientation(1);
            this.mediaBox.setClipChildren(false);
            this.mediaBox.setClipToPadding(false);
            this.mediaBox.setPadding(BetterGlobalSearchHook.dp(activity, 14.0f), BetterGlobalSearchHook.dp(activity, 11.0f), BetterGlobalSearchHook.dp(activity, 14.0f), BetterGlobalSearchHook.dp(activity, 11.0f));
            this.mediaPanel.addView(this.mediaBox, new FrameLayout.LayoutParams(-1, -1));
            this.input.addTextChangedListener(new TextWatcher() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.11
                @Override // android.text.TextWatcher
                public void beforeTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
                }

                @Override // android.text.TextWatcher
                public void onTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
                }

                @Override // android.text.TextWatcher
                public void afterTextChanged(Editable editable) {
                    LauncherSearchMorph.this.refreshResults();
                }
            });
            this.input.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.12
                @Override // android.widget.TextView.OnEditorActionListener
                public boolean onEditorAction(TextView textView4, int i2, KeyEvent keyEvent) {
                    if (i2 != 3) {
                        return false;
                    }
                    String strTrim = LauncherSearchMorph.this.input.getText().toString().trim();
                    if (!strTrim.isEmpty()) {
                        LauncherSearchMorph.this.openWebSearch(strTrim);
                    }
                    return true;
                }
            });
            BetterGlobalSearchHook.request120Fps(this);
            BetterGlobalSearchHook.request120Fps(launcherFloatingPill);
            BetterGlobalSearchHook.request120Fps(this.panel);
            BetterGlobalSearchHook.request120Fps(this.sv);
            BetterGlobalSearchHook.request120Fps(this.resList);
            BetterGlobalSearchHook.request120Fps(this.mSearchBottomSuggestBox);
            BetterGlobalSearchHook.request120Fps(this.histPanel);
            BetterGlobalSearchHook.request120Fps(this.mediaPanel);
            BetterGlobalSearchHook.request120Fps(this.breenoBar);
            BetterGlobalSearchHook.request120Fps(this.glass);
            BetterGlobalSearchHook.request120Fps(this.histGlass);
            BetterGlobalSearchHook.request120Fps(this.mediaGlass);
            BetterGlobalSearchHook.request120Fps(this.breenoGlass);
            BetterGlobalSearchHook.ensureAppsLoaded(activity.getApplicationContext());
            refreshResults();
            populateBreenoSuggestionsPanel();
            updateGlass();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String tr(String str, String str2) {
            String language = Locale.getDefault().getLanguage();
            if (language != null && (language.startsWith(AppStrings.LANG_RU) || language.startsWith(AppStrings.LANG_UK))) {
                return str2;
            }
            return str;
        }

        private int getStatusBarHeight(Context context) {
            int identifier = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            return identifier > 0 ? context.getResources().getDimensionPixelSize(identifier) : BetterGlobalSearchHook.dp(context, 28.0f);
        }

        private TimeInterpolator getEmphasizedInterpolator() {
            return Build.VERSION.SDK_INT >= 21 ? new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f) : new DecelerateInterpolator(2.0f);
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

        private void applyHardwareMetaBallChain(boolean z) {
            this.metaBallChainApplied = false;
        }

        private void triggerHistSplitBounce() {
            if (!this.mHistSplitTriggered && !this.closing) {
                this.mHistSplitTriggered = true;
                if (this.histSplitBounceAnim != null) {
                    this.histSplitBounceAnim.cancel();
                }
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                this.histSplitBounceAnim = valueAnimatorOfFloat;
                valueAnimatorOfFloat.setDuration(520L);
                valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.13
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        if (LauncherSearchMorph.this.closing) {
                            LauncherSearchMorph.this.mHistSplitBounce = 0.0f;
                            return;
                        }
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        LauncherSearchMorph.this.mHistSplitBounce = (float) (Math.exp((-5.0d) * ((double) fFloatValue)) * Math.sin(((double) fFloatValue) * 3.141592653589793d * 2.4d));
                        LauncherSearchMorph.this.updateGlass();
                        if (LauncherSearchMorph.this.scrimView != null) {
                            LauncherSearchMorph.this.scrimView.invalidate();
                        }
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.14
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        LauncherSearchMorph.this.mHistSplitBounce = 0.0f;
                    }
                });
                valueAnimatorOfFloat.start();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyViewBlur(View view, float f) {
        }

        private int applyViewBlurQuantized(View view, float f, int i) {
            return 0;
        }

        private static int applyPillBlurQuantized(View view, float f, int i) {
            int iMin = 0;
            if (view != null && Build.VERSION.SDK_INT >= 31) {
                iMin = f > 0.75f ? Math.min(PILL_BLUR_STEPS, Math.max(1, Math.round(f / PILL_BLUR_STEP_PX))) : 0;
                if (iMin != i) {
                    if (!sPillBlurReflectInit) {
                        sPillBlurReflectInit = true;
                        try {
                            Class<?> cls = Class.forName("android.graphics.RenderEffect");
                            sPillCreateBlurMethod = cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class);
                            sPillSetRenderEffectMethod = View.class.getMethod("setRenderEffect", cls);
                        } catch (Throwable th) {
                        }
                    }
                    if (sPillSetRenderEffectMethod != null) {
                        Object objInvoke = null;
                        if (iMin > 0) {
                            try {
                                if (sPillCreateBlurMethod != null) {
                                    if (sCachedPillBlurEffects == null) {
                                        sCachedPillBlurEffects = new Object[17];
                                    }
                                    objInvoke = sCachedPillBlurEffects[iMin];
                                    if (objInvoke == null) {
                                        float f2 = iMin * PILL_BLUR_STEP_PX;
                                        objInvoke = sPillCreateBlurMethod.invoke(null, Float.valueOf(f2), Float.valueOf(f2), Shader.TileMode.CLAMP);
                                        sCachedPillBlurEffects[iMin] = objInvoke;
                                    }
                                }
                            } catch (Throwable th2) {
                            }
                        }
                        try {
                            sPillSetRenderEffectMethod.invoke(view, objInvoke);
                        } catch (Throwable th3) {
                        }
                    }
                }
            }
            return iMin;
        }

        private static void setChildBoundsFast(View view, int i, int i2, int i3, int i4) {
            if (view != null) {
                int iMax = Math.max(1, i3 - i);
                int iMax2 = Math.max(1, i4 - i2);
                ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                if (layoutParams instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
                    layoutParams2.leftMargin = i;
                    layoutParams2.topMargin = i2;
                    layoutParams2.width = iMax;
                    layoutParams2.height = iMax2;
                }
                if (view.getWidth() != iMax || view.getHeight() != iMax2) {
                    view.measure(View.MeasureSpec.makeMeasureSpec(iMax, 1073741824), View.MeasureSpec.makeMeasureSpec(iMax2, 1073741824));
                    view.layout(i, i2, i + iMax, i2 + iMax2);
                } else if (view.getLeft() != i || view.getTop() != i2) {
                    view.layout(i, i2, i + iMax, i2 + iMax2);
                }
            }
        }

        @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            super.onLayout(z, i, i2, i3, i4);
            if (this.mGlassR > this.mGlassL && this.mGlassB > this.mGlassT) {
                setChildBoundsFast(this.glass, this.mGlassL, this.mGlassT, this.mGlassR, this.mGlassB);
            }
            if (this.mCard0R > this.mCard0L && this.mHistB > this.mHistT) {
                setChildBoundsFast(this.histGlass, this.mCard0L, this.mHistT, this.mCard0R, this.mHistB);
                if (this.histPanel != null && this.mNewsExpandP > 0.001f && this.mCardPage == 0) {
                    setChildBoundsFast(this.histPanel, this.mCard0L, this.mHistT, this.mCard0R, this.mHistB);
                }
            }
            if (this.mCard1R > this.mCard1L && this.mHistB > this.mHistT) {
                setChildBoundsFast(this.mediaGlass, this.mCard1L, this.mHistT, this.mCard1R, this.mHistB);
                if (this.mediaPanel != null && this.mNewsExpandP > 0.001f && this.mCardPage == 1) {
                    setChildBoundsFast(this.mediaPanel, this.mCard1L, this.mHistT, this.mCard1R, this.mHistB);
                }
            }
            if (this.morphPillOverlay != null) {
                setChildBoundsFast(this.morphPillOverlay, (int) this.baseDl, (int) this.baseDt, Math.max(((int) this.baseDl) + 1, (int) this.baseDr), Math.max(((int) this.baseDt) + 1, (int) this.baseDb));
            }
            if (this.breenoBar != null && this.mHintT > 0 && this.mHistR > this.mHistL) {
                int iDp = BetterGlobalSearchHook.dp(this.activity, 44.0f);
                setChildBoundsFast(this.breenoGlass, this.mHistL, this.mHintT, this.mHistR, this.mHintT + iDp);
                setChildBoundsFast(this.breenoBar, this.mHistL, this.mHintT, this.mHistR, iDp + this.mHintT);
                if (this.mPullHintTv != null) {
                    int iDp2 = BetterGlobalSearchHook.dp(this.activity, 20.0f);
                    int iDp3 = (this.mHintT - iDp2) - BetterGlobalSearchHook.dp(this.activity, 6.0f);
                    setChildBoundsFast(this.mPullHintTv, this.mHistL, iDp3, this.mHistR, iDp2 + iDp3);
                }
            }
            if (this.suggestPanel != null && this.mSuggestB > this.mSuggestT && this.mHistR > this.mHistL) {
                setChildBoundsFast(this.suggestGlass, this.mHistL, this.mSuggestT, this.mHistR, this.mSuggestB);
                setChildBoundsFast(this.suggestPanel, this.mHistL, this.mSuggestT, this.mHistR, this.mSuggestB);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateGlass() {
            float f;
            float f2;
            float f3;
            float f4;
            float f5;
            float f6;
            float fClamp01;
            if (this.glass != null) {
                float f7 = this.progress;
                float fClamp02 = clamp01(f7);
                float f8 = f7 - fClamp02;
                float f9 = this.baseDl;
                float f10 = this.baseDt;
                float f11 = this.baseDr;
                float f12 = this.baseDb;
                float fClamp03 = clamp01((fClamp02 - 0.45f) / (1.0f - 0.45f));
                float fPow = (float) Math.pow(fClamp03, 0.7d);
                if (this.pull >= 0.0f) {
                    float fMin = Math.min(this.pull * 0.1f, (f11 - f9) * 0.18f);
                    f = f9 + fMin;
                    f2 = f11 - fMin;
                    f3 = f10 - (this.pull * 0.9f);
                    f4 = f12;
                } else {
                    float f13 = -this.pull;
                    f = f9 - (0.22f * f13);
                    f2 = f11 + (0.22f * f13);
                    f3 = f10 + (0.42f * f13);
                    f4 = (0.12f * f13) + f12;
                }
                float fPow2 = (((this.tgtT - f3) * f8) + (((this.tgtT - f3) * ((float) Math.pow(fClamp02, 0.7d))) + f3)) - this.upStretch;
                float fPow3 = (((this.tgtB - f4) * f8) + (((this.tgtB - f4) * ((float) Math.pow(fClamp03, 0.55d))) + f4)) - (this.upStretch * 0.6f);
                float f14 = this.closing ? 0.0f : this.mHistSplitBounce;
                float fDp = (BetterGlobalSearchHook.dp(this.activity, 175.0f) * f8) + (BetterGlobalSearchHook.dp(this.activity, 11.0f) * f14);
                float fDp2 = (BetterGlobalSearchHook.dp(this.activity, 165.0f) * f8) + (BetterGlobalSearchHook.dp(this.activity, 14.0f) * f14);
                float fDp3 = (BetterGlobalSearchHook.dp(this.activity, 82.0f) * f8) + (f14 * BetterGlobalSearchHook.dp(this.activity, 5.5f));
                float f15 = ((((this.openHistT - f10) * fPow) + f10) - fDp) - (this.upStretch * 0.85f);
                float f16 = ((((this.openHistB - f12) * fPow) + f12) + fDp2) - (this.upStretch * 0.35f);
                boolean z = fClamp02 <= 0.45f || fPow3 >= f15 - ((float) BetterGlobalSearchHook.dp(this.activity, 8.0f));
                if (this.committed && !this.closing && !z && !this.mHistSplitTriggered) {
                    triggerHistSplitBounce();
                }
                float fClamp04 = clamp01(1.0f - (((BetterGlobalSearchHook.dp(this.activity, 48.0f) + f15) - fPow3) / BetterGlobalSearchHook.dp(this.activity, 88.0f)));
                float f17 = fClamp04 * fClamp04 * (PILL_BLUR_STEP_PX - (fClamp04 * 2.0f));
                float f18 = z ? f16 : fPow3;
                float fDp4 = BetterGlobalSearchHook.dp(this.activity, 26.0f) * ((float) Math.sin(3.141592653589793d * ((double) fClamp02)));
                float f19 = 0.24f * this.upStretch;
                float fDp5 = ((((this.tgtL - f) * fClamp02) + f) - (BetterGlobalSearchHook.dp(this.activity, 36.0f) * f8)) + fDp4 + f19;
                float fDp6 = (((f8 * BetterGlobalSearchHook.dp(this.activity, 36.0f)) + (((this.tgtR - f2) * fClamp02) + f2)) - fDp4) - f19;
                int iMax = Math.max(1, Math.round(fDp6 - fDp5));
                int iMax2 = Math.max(1, Math.round(f18 - fPow2));
                this.mGlassL = Math.round(fDp5);
                this.mGlassT = Math.round(fPow2);
                this.mGlassR = this.mGlassL + iMax;
                this.mGlassB = this.mGlassT + iMax2;
                setChildBoundsFast(this.glass, this.mGlassL, this.mGlassT, this.mGlassR, this.mGlassB);
                float fMax = Math.max(1.0f, this.tgtR - this.tgtL);
                float fMax2 = Math.max(1.0f, this.tgtB - this.tgtT);
                this.glass.setCornerRadiusDp(((30.0f - this.pillCornerDp) * fClamp02) + this.pillCornerDp + (((float) Math.sin(3.141592653589793d * ((double) fClamp02))) * 5.0f));
                this.panel.setScaleX(iMax / fMax);
                this.panel.setScaleY(iMax2 / fMax2);
                this.panel.setTranslationX(fDp5 - this.tgtL);
                this.panel.setTranslationY(fPow2 - this.tgtT);
                if (this.morphPillOverlay != null && !this.closing) {
                    float fMax3 = Math.max(1.0f, this.baseDr - this.baseDl);
                    float fMax4 = Math.max(1.0f, this.baseDb - this.baseDt);
                    float fMax5 = Math.max(0.62f, (fDp6 - fDp5) / fMax3);
                    float fMax6 = Math.max(0.82f, (((iMax2 / fMax4) - 1.0f) * 0.22f) + 1.0f);
                    float f20 = (fDp5 + fDp6) * 0.5f;
                    float f21 = (f18 + fPow2) * 0.5f;
                    float f22 = (this.baseDl + this.baseDr) * 0.5f;
                    float f23 = (this.baseDt + this.baseDb) * 0.5f;
                    this.morphPillOverlay.setPivotX(fMax3 * 0.5f);
                    this.morphPillOverlay.setPivotY(fMax4 * 0.5f);
                    this.morphPillOverlay.setScaleX(fMax5);
                    this.morphPillOverlay.setScaleY(fMax6);
                    this.morphPillOverlay.setTranslationX(f20 - f22);
                    this.morphPillOverlay.setTranslationY((f21 - f23) * 0.5f);
                }
                float fClamp05 = clamp01(this.progress);
                if (this.bgTarget != null) {
                    float f24 = 1.0f - (0.075f * fClamp05);
                    if (this.bgTarget.getWidth() > 0 && this.bgTarget.getHeight() > 0) {
                        this.bgTarget.setPivotX(this.bgTarget.getWidth() * 0.5f);
                        this.bgTarget.setPivotY(this.bgTarget.getHeight() * 0.5f);
                    }
                    this.bgTarget.setScaleX(f24);
                    this.bgTarget.setScaleY(f24);
                    updateBgBlur(Math.round(2.0f * fClamp05) * 3);
                }
                updateWallpaperBlur(Math.round(fClamp05 * 6.0f) * 2);
                if (this.histGlass != null && this.histPanel != null) {
                    float f25 = this.mNewsExpandP;
                    float fClamp06 = clamp01(f25);
                    float f26 = (((((this.tgtL - f) * fClamp02) + f) + fDp4) + f19) - fDp3;
                    float f27 = (((((this.tgtR - f2) * fClamp02) + f2) - fDp4) - f19) + fDp3;
                    float fDp7 = (((this.tgtT + BetterGlobalSearchHook.dp(this.activity, 54.0f)) - f15) * f25) + f15;
                    if (this.mCardPage == 1 && fClamp06 > 0.001f) {
                        float fMin2 = Math.min(getWidth() - BetterGlobalSearchHook.dp(this.activity, 52.0f), BetterGlobalSearchHook.dp(this.activity, 344.0f));
                        float width = (getWidth() - fMin2) * 0.5f;
                        float fMin3 = Math.min(getHeight() - BetterGlobalSearchHook.dp(this.activity, 190.0f), BetterGlobalSearchHook.dp(this.activity, 600.0f));
                        float height = (getHeight() - fMin3) * 0.48f;
                        f26 += (width - f26) * fClamp06;
                        f27 += ((fMin2 + width) - f27) * fClamp06;
                        fDp7 = ((height - f15) * f25) + f15;
                        f16 += f25 * ((fMin3 + height) - f16);
                    }
                    int iMax3 = Math.max(1, Math.round(f27 - f26));
                    int iMax4 = Math.max(1, Math.round(f16 - fDp7));
                    float fClamp07 = clamp01(this.mCardOffset);
                    boolean z2 = (this.committed || this.closing) && !z;
                    boolean z3 = z2 && (this.closing || fClamp02 < 0.99f) && !this.draggingCards && fClamp07 <= 0.005f && fClamp06 <= 0.005f;
                    this.glass.setMetaBallActive(z3);
                    this.histGlass.setMetaBallActive(z3);
                    if (this.mediaGlass != null) {
                        this.mediaGlass.setMetaBallActive(false);
                    }
                    applyHardwareMetaBallChain(z3);
                    float fClamp08 = 1.0f - clamp01(1.65f * fClamp06);
                    float f28 = 1.0f - fClamp06;
                    if (this.committed && !this.closing) {
                        this.glass.setAlpha(f28);
                        this.glass.setVisibility(f28 <= 0.005f ? 4 : 0);
                        this.panel.setAlpha(fClamp08);
                        boolean z4 = fClamp08 > 0.01f;
                        this.panel.setVisibility(z4 ? 0 : 4);
                        this.mLastPanelBlurStep = applyViewBlurQuantized(this.panel, z4 ? (1.0f - fClamp08) * 18.0f : 0.0f, this.mLastPanelBlurStep);
                    } else {
                        this.glass.setAlpha(1.0f);
                        this.glass.setVisibility(0);
                    }
                    float f29 = z2 ? 1.0f : 0.0f;
                    float fSin = this.pillCornerDp + ((30.0f - this.pillCornerDp) * fClamp02) + (((float) Math.sin(((double) fClamp02) * 3.141592653589793d)) * 4.0f);
                    this.histGlass.setCornerRadiusDp(fSin);
                    this.mHistL = Math.round(f26);
                    this.mHistT = Math.round(fDp7);
                    this.mHistR = this.mHistL + iMax3;
                    this.mHistB = this.mHistT + iMax4;
                    float fDp8 = BetterGlobalSearchHook.dp(this.activity, 20.0f) + iMax3;
                    float f30 = (-this.mCardOffset) * fDp8;
                    float f31 = (1.0f - this.mCardOffset) * fDp8;
                    int iRound = Math.round(f30);
                    int iRound2 = Math.round(f31);
                    this.mCard0L = this.mHistL + iRound;
                    this.mCard0R = iRound + this.mHistR;
                    this.mCard1L = this.mHistL + iRound2;
                    this.mCard1R = this.mHistR + iRound2;
                    float fClamp09 = clamp01(Math.abs(this.upStretch) / BetterGlobalSearchHook.dp(this.activity, 32.0f)) * BetterGlobalSearchHook.dp(this.activity, 10.0f);
                    if (this.committed && !this.closing && this.mCommitStartMs > 0) {
                        long jUptimeMillis = SystemClock.uptimeMillis() - this.mCommitStartMs;
                        float fClamp010 = clamp01((jUptimeMillis - 60) / 290.0f);
                        float fClamp011 = clamp01((jUptimeMillis - 90) / 300.0f);
                        float f32 = fClamp010 * fClamp010 * (PILL_BLUR_STEP_PX - (fClamp010 * 2.0f)) * (1.0f - f17);
                        f5 = (PILL_BLUR_STEP_PX - (fClamp011 * 2.0f)) * fClamp011 * fClamp011 * (1.0f - f17);
                        f6 = f32;
                    } else {
                        float fClamp012 = clamp01((fClamp03 - 0.35f) / 0.45f) * (1.0f - f17);
                        f5 = fClamp012;
                        f6 = fClamp012;
                    }
                    boolean z5 = f29 > 0.01f && fClamp07 < 0.995f && (fClamp06 <= 0.05f || this.mCardPage != 1);
                    this.histGlass.setTranslationX(0.0f);
                    setChildBoundsFast(this.histGlass, this.mCard0L, this.mHistT, this.mCard0R, this.mHistB);
                    this.histGlass.setVisibility(z5 ? 0 : 4);
                    this.histGlass.setAlpha(z5 ? f29 : 0.0f);
                    boolean z6 = f6 > 0.01f && fClamp07 < 0.995f && (fClamp06 <= 0.05f || this.mCardPage != 1);
                    this.histPanel.setVisibility(z6 ? 0 : 4);
                    this.histPanel.setAlpha(f6);
                    if (z6) {
                        this.mLastHistBlurStep = applyViewBlurQuantized(this.histPanel, ((1.0f - f6) * 12.0f) + fClamp09, this.mLastHistBlurStep);
                    } else {
                        this.mLastHistBlurStep = applyViewBlurQuantized(this.histPanel, 0.0f, this.mLastHistBlurStep);
                    }
                    float f33 = iMax3 / fMax;
                    float fMax7 = iMax4 / Math.max(1.0f, this.histH);
                    if (fClamp06 > 0.001f && this.mCardPage == 0) {
                        this.histPanel.setScaleX(1.0f);
                        this.histPanel.setScaleY(1.0f);
                        this.histPanel.setTranslationX(0.0f);
                        this.histPanel.setTranslationY(0.0f);
                        setChildBoundsFast(this.histPanel, this.mCard0L, this.mHistT, this.mCard0R, this.mHistB);
                    } else {
                        setChildBoundsFast(this.histPanel, (int) this.tgtL, (int) this.openHistT, (int) this.tgtR, (int) this.openHistB);
                        this.histPanel.setScaleX(f33);
                        this.histPanel.setScaleY(fMax7);
                        this.histPanel.setTranslationX((f26 - this.tgtL) + f30);
                        this.histPanel.setTranslationY(fDp7 - this.openHistT);
                    }
                    if (this.mediaGlass != null && this.mediaPanel != null) {
                        this.mediaGlass.setCornerRadiusDp(fSin);
                        this.mediaGlass.setTranslationX(0.0f);
                        setChildBoundsFast(this.mediaGlass, this.mCard1L, this.mHistT, this.mCard1R, this.mHistB);
                        boolean z7 = f29 > 0.01f && fClamp07 > 0.005f && (fClamp06 <= 0.05f || this.mCardPage != 0);
                        this.mediaGlass.setVisibility(z7 ? 0 : 4);
                        LauncherBlurGlassView launcherBlurGlassView = this.mediaGlass;
                        if (!z7) {
                            f29 = 0.0f;
                        }
                        launcherBlurGlassView.setAlpha(f29);
                        boolean z8 = f6 > 0.01f && fClamp07 > 0.005f && (fClamp06 <= 0.05f || this.mCardPage != 0);
                        this.mediaPanel.setVisibility(z8 ? 0 : 4);
                        this.mediaPanel.setAlpha(f6);
                        if (z8) {
                            this.mLastMediaBlurStep = applyViewBlurQuantized(this.mediaPanel, ((1.0f - f6) * 12.0f) + fClamp09, this.mLastMediaBlurStep);
                        } else {
                            this.mLastMediaBlurStep = applyViewBlurQuantized(this.mediaPanel, 0.0f, this.mLastMediaBlurStep);
                        }
                        if (fClamp06 > 0.001f && this.mCardPage == 1) {
                            this.mediaPanel.setScaleX(1.0f);
                            this.mediaPanel.setScaleY(1.0f);
                            this.mediaPanel.setTranslationX(0.0f);
                            this.mediaPanel.setTranslationY(0.0f);
                            setChildBoundsFast(this.mediaPanel, this.mCard1L, this.mHistT, this.mCard1R, this.mHistB);
                        } else {
                            setChildBoundsFast(this.mediaPanel, (int) this.tgtL, (int) this.openHistT, (int) this.tgtR, (int) this.openHistB);
                            this.mediaPanel.setScaleX(f33);
                            this.mediaPanel.setScaleY(fMax7);
                            this.mediaPanel.setTranslationX((f26 - this.tgtL) + f31);
                            this.mediaPanel.setTranslationY(fDp7 - this.openHistT);
                        }
                        if (z8) {
                            ensureMediaCardBuilt();
                        }
                        updateMediaExpandedLayout(this.mCardPage == 1 ? fClamp06 : 0.0f);
                    }
                    setStaticLayersCached(false);
                    if (this.iconBlurOverlay != null) {
                        this.iconBlurOverlay.invalidate();
                    }
                    if (this.scrimView != null) {
                        this.scrimView.invalidate();
                    }
                    if (this.breenoBar != null) {
                        int iDp = BetterGlobalSearchHook.dp(this.activity, 44.0f);
                        this.mHintT = Math.round((fDp7 - iDp) - BetterGlobalSearchHook.dp(this.activity, 10.0f));
                        if (this.mCardPage == 1) {
                            fClamp01 = 1.0f - clamp01((fClamp06 - 0.72f) / 0.28f);
                        } else {
                            fClamp01 = 1.0f;
                        }
                        float f34 = f5 * fClamp01;
                        boolean z9 = f34 > 0.01f;
                        this.breenoBar.setVisibility(z9 ? 0 : 4);
                        this.breenoBar.setAlpha(f34);
                        if (z9) {
                            this.mLastBreenoBlurStep = applyViewBlurQuantized(this.breenoBar, ((1.0f - f34) * 14.0f) + fClamp09, this.mLastBreenoBlurStep);
                        } else {
                            this.mLastBreenoBlurStep = applyViewBlurQuantized(this.breenoBar, 0.0f, this.mLastBreenoBlurStep);
                        }
                        setChildBoundsFast(this.breenoBar, this.mHistL, this.mHintT, this.mHistR, this.mHintT + iDp);
                        if (this.breenoGlass != null) {
                            this.breenoGlass.setCornerRadiusDp(22.0f);
                            this.breenoGlass.setVisibility(z9 ? 0 : 4);
                            this.breenoGlass.setAlpha(f34);
                            setChildBoundsFast(this.breenoGlass, this.mHistL, this.mHintT, this.mHistR, iDp + this.mHintT);
                        }
                        if (this.mPullHintTv != null) {
                            float fClamp013 = f6 * (1.0f - clamp01(fClamp06 / 0.25f));
                            boolean z10 = fClamp013 > 0.01f && this.mHistR > this.mHistL && this.mHintT > 0;
                            this.mPullHintTv.setVisibility(z10 ? 0 : 4);
                            this.mPullHintTv.setAlpha(z10 ? fClamp013 : 0.0f);
                            if (z10) {
                                int iDp2 = BetterGlobalSearchHook.dp(this.activity, 20.0f);
                                int iDp3 = (this.mHintT - iDp2) - BetterGlobalSearchHook.dp(this.activity, 6.0f);
                                setChildBoundsFast(this.mPullHintTv, this.mHistL, iDp3, this.mHistR, iDp2 + iDp3);
                            }
                        }
                        if (this.suggestPanel != null) {
                            this.mSuggestT = 0;
                            this.mSuggestB = 0;
                            this.suggestPanel.setVisibility(4);
                            this.suggestPanel.setAlpha(0.0f);
                            if (this.suggestGlass != null) {
                                this.suggestGlass.setVisibility(4);
                                this.suggestGlass.setAlpha(0.0f);
                            }
                        }
                    }
                }
            }
        }

        private void updateBgBlur(int i) {
            Object obj;
            int i2 = BetterGlobalSearchHook.MAX_RECENT_APPS;
            if (this.bgTarget != null && Build.VERSION.SDK_INT >= 31) {
                int i3 = i >= 0 ? i : 0;
                if (i3 <= BetterGlobalSearchHook.MAX_RECENT_APPS) {
                    i2 = i3;
                }
                if (i2 != this.mAppliedBgBlurStep) {
                    this.mAppliedBgBlurStep = i2;
                    try {
                        if (!sPillBlurReflectInit) {
                            sPillBlurReflectInit = true;
                            Class<?> cls = Class.forName("android.graphics.RenderEffect");
                            sPillCreateBlurMethod = cls.getMethod("createBlurEffect", Float.TYPE, Float.TYPE, Shader.TileMode.class);
                            sPillSetRenderEffectMethod = View.class.getMethod("setRenderEffect", cls);
                        }
                        if (sPillSetRenderEffectMethod != null) {
                            if (i2 <= 0 || sPillCreateBlurMethod == null) {
                                obj = null;
                            } else {
                                if (sCachedBgBlurEffects == null) {
                                    sCachedBgBlurEffects = new Object[7];
                                }
                                Object objInvoke = sCachedBgBlurEffects[i2];
                                if (objInvoke == null) {
                                    float f = i2 * 2.2f;
                                    objInvoke = sPillCreateBlurMethod.invoke(null, Float.valueOf(f), Float.valueOf(f), Shader.TileMode.MIRROR);
                                    sCachedBgBlurEffects[i2] = objInvoke;
                                }
                                obj = objInvoke;
                            }
                            sPillSetRenderEffectMethod.invoke(this.bgTarget, obj);
                        }
                    } catch (Throwable th) {
                    }
                }
            }
        }

        private void updateWallpaperBlur(int i) {
            if (Build.VERSION.SDK_INT >= 31) {
                int i2 = i >= BetterGlobalSearchHook.MAX_RECENT_APPS ? 12 : 0;
                if (this.mAppliedWallpaperBlurPx != i2) {
                    this.mAppliedWallpaperBlurPx = i2;
                    try {
                        Window window = this.activity.getWindow();
                        if (window != null) {
                            WindowManager.LayoutParams attributes = window.getAttributes();
                            if ((attributes.flags & 4) == 0) {
                                attributes.flags |= 4;
                            }
                            if (!sBlurBehindReflectInit) {
                                sBlurBehindReflectInit = true;
                                sSetBlurBehindRadiusMethod = attributes.getClass().getMethod("setBlurBehindRadius", Integer.TYPE);
                            }
                            if (sSetBlurBehindRadiusMethod != null) {
                                sSetBlurBehindRadiusMethod.invoke(attributes, Integer.valueOf(i2));
                                window.setAttributes(attributes);
                            }
                        }
                    } catch (Throwable th) {
                    }
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStaticLayersCached(boolean z) {
            if (this.mStaticLayersCached != z) {
                this.mStaticLayersCached = z;
                int i = z ? 2 : 0;
                if (this.scrimView != null) {
                    this.scrimView.setLayerType(i, null);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void drawScrimOverlay(Canvas canvas) {
            float fClamp01 = clamp01(this.progress);
            if (fClamp01 > 0.005f) {
                canvas.save();
                if (Build.VERSION.SDK_INT >= 26) {
                    this.mScrimCutoutPath.reset();
                    if (this.glass != null && this.glass.getVisibility() == 0 && this.mGlassR > this.mGlassL && this.mGlassB > this.mGlassT) {
                        this.mScrimTmpRect.set(this.mGlassL, this.mGlassT, this.mGlassR, this.mGlassB);
                        float fMin = Math.min(this.glass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin, fMin, Path.Direction.CW);
                    }
                    if (this.histGlass != null && this.histGlass.getVisibility() == 0 && this.mCard0R > this.mCard0L && this.mHistB > this.mHistT) {
                        this.mScrimTmpRect.set(this.mCard0L, this.mHistT, this.mCard0R, this.mHistB);
                        float fMin2 = Math.min(this.histGlass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin2, fMin2, Path.Direction.CW);
                    }
                    if (this.mediaGlass != null && this.mediaGlass.getVisibility() == 0 && this.mCard1R > this.mCard1L && this.mHistB > this.mHistT) {
                        this.mScrimTmpRect.set(this.mCard1L, this.mHistT, this.mCard1R, this.mHistB);
                        float fMin3 = Math.min(this.mediaGlass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin3, fMin3, Path.Direction.CW);
                    }
                    if (this.breenoGlass != null && this.breenoGlass.getVisibility() == 0 && this.mHistR > this.mHistL && this.mHintT > 0) {
                        this.mScrimTmpRect.set(this.mHistL, this.mHintT, this.mHistR, BetterGlobalSearchHook.dp(this.activity, 44.0f) + this.mHintT);
                        float fMin4 = Math.min(this.breenoGlass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin4, fMin4, Path.Direction.CW);
                    }
                    if (this.suggestGlass != null && this.suggestGlass.getVisibility() == 0 && this.mHistR > this.mHistL && this.mSuggestB > this.mSuggestT) {
                        this.mScrimTmpRect.set(this.mHistL, this.mSuggestT, this.mHistR, this.mSuggestB);
                        float fMin5 = Math.min(this.suggestGlass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin5, fMin5, Path.Direction.CW);
                    }
                    if (!this.mScrimCutoutPath.isEmpty()) {
                        canvas.clipOutPath(this.mScrimCutoutPath);
                    }
                }
                float f = (PILL_BLUR_STEP_PX - (fClamp01 * 2.0f)) * fClamp01 * fClamp01;
                canvas.drawColor(((int) (172.0f * f)) << 24);
                canvas.restore();
                float fClamp02 = clamp01(this.mNewsExpandP);
                if (Build.VERSION.SDK_INT >= 26 && fClamp02 > 0.005f && this.glass != null && this.glass.getVisibility() == 0 && this.mGlassR > this.mGlassL && this.mGlassB > this.mGlassT) {
                    canvas.save();
                    this.mScrimCutoutPath.reset();
                    this.mScrimTmpRect.set(this.mGlassL, this.mGlassT, this.mGlassR, this.mGlassB);
                    float fMin6 = Math.min(this.glass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                    this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin6, fMin6, Path.Direction.CW);
                    canvas.clipPath(this.mScrimCutoutPath);
                    if (this.histGlass != null && this.histGlass.getVisibility() == 0 && this.mCard0R > this.mCard0L && this.mHistB > this.mHistT) {
                        this.mScrimCutoutPath.reset();
                        this.mScrimTmpRect.set(this.mCard0L, this.mHistT, this.mCard0R, this.mHistB);
                        float fMin7 = Math.min(this.histGlass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin7, fMin7, Path.Direction.CW);
                        canvas.clipOutPath(this.mScrimCutoutPath);
                    }
                    if (this.mediaGlass != null && this.mediaGlass.getVisibility() == 0 && this.mCard1R > this.mCard1L && this.mHistB > this.mHistT) {
                        this.mScrimCutoutPath.reset();
                        this.mScrimTmpRect.set(this.mCard1L, this.mHistT, this.mCard1R, this.mHistB);
                        float fMin8 = Math.min(this.mediaGlass.getLiveCornerRadiusPx(), Math.min(this.mScrimTmpRect.width(), this.mScrimTmpRect.height()) * 0.5f);
                        this.mScrimCutoutPath.addRoundRect(this.mScrimTmpRect, fMin8, fMin8, Path.Direction.CW);
                        canvas.clipOutPath(this.mScrimCutoutPath);
                    }
                    canvas.drawColor(((int) ((f * 172.0f) * fClamp02)) << 24);
                    canvas.restore();
                }
            }
        }

        private Bitmap captureAndBlurBgIcons(View view) {
            if (view != null && view.getWidth() > 0 && view.getHeight() > 0) {
                int iMax = Math.max(24, view.getWidth() / 8);
                int iMax2 = Math.max(24, view.getHeight() / 8);
                if (Build.VERSION.SDK_INT >= 26 && this.activity != null && this.activity.getWindow() != null) {
                    try {
                        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iMax, iMax2, Bitmap.Config.ARGB_8888);
                        PixelCopy.request(this.activity.getWindow(), bitmapCreateBitmap, new AnonymousClass15(bitmapCreateBitmap), new Handler(Looper.getMainLooper()));
                    } catch (Throwable th) {
                    }
                }
            }
            return null;
        }

        /* JADX INFO: renamed from: dev.openklimt.launcher.BetterGlobalSearchHook$LauncherSearchMorph$15, reason: invalid class name */
        class AnonymousClass15 implements PixelCopy.OnPixelCopyFinishedListener {
            final /* synthetic */ Bitmap val$copyBmp;

            AnonymousClass15(Bitmap bitmap) {
                this.val$copyBmp = bitmap;
            }

            @Override // android.view.PixelCopy.OnPixelCopyFinishedListener
            public void onPixelCopyFinished(int i) {
                if (i == 0 && !LauncherSearchMorph.this.closing) {
                    BetterGlobalSearchHook.sMediaSearchExec.execute(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.15.1
                        @Override // java.lang.Runnable
                        public void run() {
                            LauncherSearchMorph.blurBitmapInPlace(AnonymousClass15.this.val$copyBmp, 2);
                            LauncherSearchMorph.this.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.15.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (!LauncherSearchMorph.this.closing) {
                                        Bitmap bitmap = LauncherSearchMorph.this.blurredIconsBmp;
                                        LauncherSearchMorph.this.blurredIconsBmp = AnonymousClass15.this.val$copyBmp;
                                        if (bitmap != null && !bitmap.isRecycled()) {
                                            bitmap.recycle();
                                        }
                                        if (LauncherSearchMorph.this.iconBlurOverlay != null) {
                                            LauncherSearchMorph.this.iconBlurOverlay.invalidate();
                                            return;
                                        }
                                        return;
                                    }
                                    if (!AnonymousClass15.this.val$copyBmp.isRecycled()) {
                                        AnonymousClass15.this.val$copyBmp.recycle();
                                    }
                                }
                            });
                        }
                    });
                } else if (!this.val$copyBmp.isRecycled()) {
                    this.val$copyBmp.recycle();
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static void blurBitmapInPlace(Bitmap bitmap, int i) {
            if (bitmap != null && !bitmap.isRecycled()) {
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                int[] iArr = new int[width * height];
                int[] iArr2 = new int[width * height];
                bitmap.getPixels(iArr, 0, width, 0, 0, width, height);
                int i2 = (i * 2) + 1;
                int i3 = 0;
                while (true) {
                    int i4 = i3;
                    if (i4 < 2) {
                        for (int i5 = 0; i5 < height; i5++) {
                            int i6 = i5 * width;
                            for (int i7 = 0; i7 < width; i7++) {
                                int i8 = 0;
                                int i9 = 0;
                                int i10 = 0;
                                int i11 = 0;
                                int i12 = -i;
                                while (true) {
                                    int i13 = i12;
                                    if (i13 <= i) {
                                        int i14 = i7 + i13;
                                        if (i14 < 0) {
                                            i14 = 0;
                                        } else if (i14 >= width) {
                                            i14 = width - 1;
                                        }
                                        int i15 = iArr[i14 + i6];
                                        i8 += (i15 >>> 24) & 255;
                                        i9 += (i15 >>> PILL_BLUR_STEPS) & 255;
                                        i10 += (i15 >>> 8) & 255;
                                        i11 += i15 & 255;
                                        i12 = i13 + 1;
                                    } else {
                                        break;
                                    }
                                }
                                iArr2[i6 + i7] = ((i8 / i2) << 24) | ((i9 / i2) << PILL_BLUR_STEPS) | ((i10 / i2) << 8) | (i11 / i2);
                            }
                        }
                        for (int i16 = 0; i16 < width; i16++) {
                            for (int i17 = 0; i17 < height; i17++) {
                                int i18 = 0;
                                int i19 = 0;
                                int i20 = 0;
                                int i21 = 0;
                                int i22 = -i;
                                while (true) {
                                    int i23 = i22;
                                    if (i23 <= i) {
                                        int i24 = i17 + i23;
                                        if (i24 < 0) {
                                            i24 = 0;
                                        } else if (i24 >= height) {
                                            i24 = height - 1;
                                        }
                                        int i25 = iArr2[(i24 * width) + i16];
                                        i18 += (i25 >>> 24) & 255;
                                        i19 += (i25 >>> PILL_BLUR_STEPS) & 255;
                                        i20 += (i25 >>> 8) & 255;
                                        i21 += i25 & 255;
                                        i22 = i23 + 1;
                                    } else {
                                        break;
                                    }
                                }
                                iArr[(i17 * width) + i16] = ((i18 / i2) << 24) | ((i19 / i2) << PILL_BLUR_STEPS) | ((i20 / i2) << 8) | (i21 / i2);
                            }
                        }
                        i3 = i4 + 1;
                    } else {
                        bitmap.setPixels(iArr, 0, width, 0, 0, width, height);
                        return;
                    }
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyState() {
            float fClamp01;
            updateGlass();
            if (this.iconBlurOverlay != null) {
                this.iconBlurOverlay.invalidate();
                long jUptimeMillis = SystemClock.uptimeMillis();
                if ((jUptimeMillis - this.mLastLiveBgDrawMs >= 120 || this.progress >= 0.999f) && (this.iconBlurOverlay instanceof ViewGroup) && ((ViewGroup) this.iconBlurOverlay).getChildCount() > 0) {
                    this.mLastLiveBgDrawMs = jUptimeMillis;
                    ((ViewGroup) this.iconBlurOverlay).getChildAt(0).invalidate();
                }
            }
            float fClamp02 = clamp01(Math.abs(this.upStretch) / BetterGlobalSearchHook.dp(this.activity, 32.0f)) * BetterGlobalSearchHook.dp(this.activity, 10.0f);
            float fClamp03 = 1.0f - clamp01(clamp01(this.mNewsExpandP) * 1.65f);
            if (this.committed && !this.closing && this.mCommitStartMs > 0) {
                float fClamp04 = clamp01(((SystemClock.uptimeMillis() - this.mCommitStartMs) - 40) / 310.0f);
                fClamp01 = (PILL_BLUR_STEP_PX - (fClamp04 * 2.0f)) * fClamp04 * fClamp04;
            } else {
                fClamp01 = clamp01((this.progress - 0.55f) / 0.45f);
            }
            float f = fClamp01 * fClamp03;
            if (f != this.panel.getAlpha()) {
                this.panel.setAlpha(f);
            }
            boolean z = f > 0.001f;
            this.panel.setVisibility(z ? 0 : 4);
            if (z) {
                this.mLastPanelBlurStep = applyViewBlurQuantized(this.panel, ((1.0f - f) * BetterGlobalSearchHook.dp(this.activity, 9.0f)) + fClamp02, this.mLastPanelBlurStep);
            } else {
                this.mLastPanelBlurStep = applyViewBlurQuantized(this.panel, 0.0f, this.mLastPanelBlurStep);
            }
            if (this.morphPillOverlay != null) {
                if (this.closing) {
                    this.morphPillOverlay.setVisibility(4);
                    this.mLastPillBlurStep = applyPillBlurQuantized(this.morphPillOverlay, 0.0f, this.mLastPillBlurStep);
                } else {
                    float fClamp05 = 1.0f - clamp01((this.progress - 0.14f) / 0.3f);
                    this.morphPillOverlay.setAlpha(fClamp05);
                    boolean z2 = fClamp05 > 0.01f;
                    this.morphPillOverlay.setVisibility(z2 ? 0 : 4);
                    if (z2) {
                        this.mLastPillBlurStep = applyPillBlurQuantized(this.morphPillOverlay, (clamp01(Math.abs(this.pull) / BetterGlobalSearchHook.dp(this.activity, 52.0f)) * BetterGlobalSearchHook.dp(this.activity, 5.0f)) + (clamp01(this.progress / 0.36f) * BetterGlobalSearchHook.dp(this.activity, 8.0f)), this.mLastPillBlurStep);
                    } else {
                        this.mLastPillBlurStep = applyPillBlurQuantized(this.morphPillOverlay, 0.0f, this.mLastPillBlurStep);
                    }
                }
            }
            if (this.scrimView != null) {
                this.scrimView.invalidate();
            }
        }

        void setPull(float f) {
            if (!this.committed) {
                if (this.cancelAnim != null) {
                    this.cancelAborted = true;
                    this.cancelAnim.cancel();
                    this.cancelAnim = null;
                }
                float fMax = Math.max(0.0f, f - BetterGlobalSearchHook.dp(this.activity, 7.0f));
                this.pull = Math.min(BetterGlobalSearchHook.dp(this.activity, 62.0f), 0.72f * fMax);
                this.progress = clamp01((fMax - BetterGlobalSearchHook.dp(this.activity, 50.0f)) / BetterGlobalSearchHook.dp(this.activity, 420.0f));
                if (this.floatingPill != null && this.floatingPill.getVisibility() != 4) {
                    this.floatingPill.setVisibility(4);
                    View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                    if (view != null) {
                        view.invalidate();
                    }
                }
                applyState();
            }
        }

        void cancelPull() {
            if (!this.committed) {
                this.cancelAborted = false;
                final float f = this.progress;
                final float f2 = this.pull;
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                this.cancelAnim = valueAnimatorOfFloat;
                valueAnimatorOfFloat.setDuration(400L);
                valueAnimatorOfFloat.setInterpolator(new OvershootInterpolator(1.8f));
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.16
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        LauncherSearchMorph.this.progress = Math.max(0.0f, f * (1.0f - fFloatValue));
                        LauncherSearchMorph.this.pull = (1.0f - fFloatValue) * f2;
                        LauncherSearchMorph.this.applyState();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.17
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        if (!LauncherSearchMorph.this.committed && !LauncherSearchMorph.this.cancelAborted) {
                            LauncherSearchMorph.this.progress = 0.0f;
                            LauncherSearchMorph.this.pull = 0.0f;
                            LauncherSearchMorph.this.removeSelf();
                            if (LauncherSearchMorph.this.floatingPill != null) {
                                LauncherSearchMorph.this.floatingPill.resetTransformsImmediate();
                                LauncherSearchMorph.this.floatingPill.setGlassHidden(false);
                                LauncherSearchMorph.this.floatingPill.setContentStretch(1.0f, 1.0f, 0.0f);
                                LauncherSearchMorph.this.floatingPill.setContentAlpha(1.0f);
                                LauncherSearchMorph.this.floatingPill.setVisibility(0);
                                LauncherSearchMorph.this.floatingPill.setAlpha(1.0f);
                            }
                            View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                            if (view != null) {
                                view.invalidate();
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

        boolean isClosing() {
            return this.closing;
        }

        private void runOpenCascade(float f) {
            long jMax = Math.max(30L, (long) (110.0f * (1.0f - (0.55f * clamp01(f)))));
            if (this.resList != null) {
                for (int i = 0; i < this.resList.getChildCount(); i++) {
                    View childAt = this.resList.getChildAt(i);
                    childAt.setAlpha(0.0f);
                    childAt.setTranslationY(BetterGlobalSearchHook.dp(this.activity, 12.0f));
                    childAt.setScaleX(0.95f);
                    childAt.setScaleY(0.95f);
                    childAt.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay((((long) i) * 24) + jMax).setDuration(260L).setInterpolator(new OvershootInterpolator(1.25f)).start();
                }
            }
            if (this.histBox != null) {
                long jMax2 = Math.max(45L, (long) (130.0f * (1.0f - (0.55f * clamp01(f)))));
                int i2 = 0;
                while (true) {
                    int i3 = i2;
                    if (i3 < this.histBox.getChildCount()) {
                        View childAt2 = this.histBox.getChildAt(i3);
                        if ("quick_apps_grid".equals(childAt2.getTag()) && (childAt2 instanceof ViewGroup)) {
                            ViewGroup viewGroup = (ViewGroup) childAt2;
                            for (int i4 = 0; i4 < viewGroup.getChildCount(); i4++) {
                                View childAt3 = viewGroup.getChildAt(i4);
                                childAt3.setAlpha(0.0f);
                                childAt3.setTranslationY(BetterGlobalSearchHook.dp(this.activity, 18.0f));
                                childAt3.setScaleX(0.82f);
                                childAt3.setScaleY(0.82f);
                                childAt3.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay(20 + jMax2 + (((long) i4) * 28)).setDuration(320L).setInterpolator(new OvershootInterpolator(1.65f)).start();
                            }
                        } else {
                            childAt2.setAlpha(0.0f);
                            childAt2.setTranslationY(BetterGlobalSearchHook.dp(this.activity, 12.0f));
                            childAt2.setScaleX(0.94f);
                            childAt2.setScaleY(0.94f);
                            childAt2.animate().alpha(1.0f).translationY(0.0f).scaleX(1.0f).scaleY(1.0f).setStartDelay((((long) i3) * 24) + jMax2).setDuration(280L).setInterpolator(new OvershootInterpolator(1.35f)).start();
                        }
                        i2 = i3 + 1;
                    } else {
                        return;
                    }
                }
            }
        }

        void commit(float f) {
            Object objInvoke;
            if (!this.committed) {
                this.committed = true;
                this.mCommitStartMs = SystemClock.uptimeMillis();
                try {
                    if (!sAquReflectInit) {
                        sAquReflectInit = true;
                        for (Method method : Class.forName("com.android.launcher3.anim.engine.helper.AnimationQueryUtil", false, this.activity.getClassLoader()).getDeclaredMethods()) {
                            if ("getRunningAppCloseAnim".equals(method.getName()) && method.getParameterTypes().length == 1) {
                                method.setAccessible(true);
                                sGetRunningAppCloseAnimMethod = method;
                                break;
                            }
                        }
                    }
                    if (sGetRunningAppCloseAnimMethod != null && (objInvoke = sGetRunningAppCloseAnimMethod.invoke(null, this.activity)) != null) {
                        objInvoke.getClass().getMethod("end", Boolean.TYPE).invoke(objInvoke, Boolean.FALSE);
                    }
                } catch (Throwable th) {
                }
                try {
                    performHapticFeedback(BetterGlobalSearchHook.MAX_RECENT_APPS, 1);
                } catch (Throwable th2) {
                }
                registerBackCallback();
                if (this.floatingPill != null) {
                    this.floatingPill.resetTransformsImmediate();
                    this.floatingPill.setVisibility(4);
                    View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                    if (view != null) {
                        view.invalidate();
                    }
                }
                float fMax = Math.max(0.0f, f - BetterGlobalSearchHook.dp(this.activity, 7.0f));
                this.pull = Math.max(this.pull, Math.min(BetterGlobalSearchHook.dp(this.activity, 62.0f), 0.72f * fMax));
                this.progress = Math.max(this.progress, clamp01((fMax - BetterGlobalSearchHook.dp(this.activity, 50.0f)) / BetterGlobalSearchHook.dp(this.activity, 420.0f)));
                final float f2 = this.progress;
                final float f3 = this.pull;
                runOpenCascade(f2);
                if (this.cancelAnim != null) {
                    this.cancelAborted = true;
                    this.cancelAnim.cancel();
                    this.cancelAnim = null;
                }
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                this.commitAnim = valueAnimatorOfFloat;
                valueAnimatorOfFloat.setDuration(Math.max(400L, (long) (650.0f * (1.0f - (0.32f * clamp01(f2))))));
                valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.18
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                        float fExp = 1.0f - ((float) (Math.exp((-7.4d) * ((double) fFloatValue)) * Math.cos((((double) fFloatValue) * 3.141592653589793d) * 1.95d)));
                        LauncherSearchMorph.this.progress = (fExp * (1.0f - f2)) + f2;
                        LauncherSearchMorph.this.pull = (1.0f - LauncherSearchMorph.this.clamp01(fFloatValue * 2.4f)) * f3;
                        LauncherSearchMorph.this.applyState();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.19
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        if (!LauncherSearchMorph.this.closing) {
                            LauncherSearchMorph.this.progress = 1.0f;
                            LauncherSearchMorph.this.pull = 0.0f;
                            LauncherSearchMorph.this.applyState();
                            if (LauncherSearchMorph.this.glass != null) {
                                LauncherSearchMorph.this.glass.flushCornerRadius();
                            }
                            if (LauncherSearchMorph.this.histGlass != null) {
                                LauncherSearchMorph.this.histGlass.flushCornerRadius();
                            }
                            LauncherSearchMorph.this.setStaticLayersCached(true);
                            LauncherSearchMorph.this.ensureMediaCardBuilt();
                            LauncherSearchMorph.this.bringToFront();
                        }
                    }
                });
                valueAnimatorOfFloat.start();
            }
        }

        void dismissImmediate() {
            this.closing = true;
            if (this.commitAnim != null) {
                this.commitAnim.cancel();
            }
            if (this.cancelAnim != null) {
                this.cancelAnim.cancel();
            }
            if (this.histSplitBounceAnim != null) {
                this.histSplitBounceAnim.cancel();
            }
            this.mHistSplitBounce = 0.0f;
            hideIme();
            this.input.clearFocus();
            this.progress = 0.0f;
            this.pull = 0.0f;
            removeSelf();
            if (this.floatingPill != null) {
                this.floatingPill.resetTransformsImmediate();
                this.floatingPill.setGlassHidden(false);
                this.floatingPill.setContentStretch(1.0f, 1.0f, 0.0f);
                this.floatingPill.setContentAlpha(1.0f);
                this.floatingPill.setVisibility(0);
                this.floatingPill.setAlpha(1.0f);
            }
            View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
            if (view != null) {
                view.invalidate();
            }
        }

        void collapse() {
            if (!this.closing) {
                if (this.mNewsExpanded || this.mNewsExpandP > 0.05f) {
                    XposedBridge.log("[OpenKlimtBetterSearch] collapse() while expanded! exp=" + this.mNewsExpanded + " p=" + this.mNewsExpandP + " caller=" + Log.getStackTraceString(new Throwable()));
                }
                this.closing = true;
                try {
                    performHapticFeedback(4, 1);
                } catch (Throwable th) {
                }
                if (this.commitAnim != null) {
                    this.commitAnim.cancel();
                }
                if (this.histSplitBounceAnim != null) {
                    this.histSplitBounceAnim.cancel();
                }
                this.mHistSplitBounce = 0.0f;
                hideIme();
                this.input.clearFocus();
                if (this.floatingPill != null) {
                    this.floatingPill.resetTransformsImmediate();
                    this.floatingPill.setVisibility(4);
                }
                float fClamp01 = clamp01(this.progress);
                long jMax = Math.max(200L, (long) (350.0f * (0.45f + (0.55f * fClamp01))));
                ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(fClamp01, 0.0f);
                valueAnimatorOfFloat.setDuration(jMax);
                valueAnimatorOfFloat.setInterpolator(getEmphasizedInterpolator());
                valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.20
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        LauncherSearchMorph.this.progress = Math.max(0.0f, ((Float) valueAnimator.getAnimatedValue()).floatValue());
                        LauncherSearchMorph.this.pull = ((float) Math.sin(3.141592653589793d * ((double) LauncherSearchMorph.this.clamp01(LauncherSearchMorph.this.progress)))) * BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 56.0f);
                        LauncherSearchMorph.this.upStretch = 0.0f;
                        LauncherSearchMorph.this.applyState();
                    }
                });
                valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.21
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        LauncherSearchMorph.this.progress = 0.0f;
                        LauncherSearchMorph.this.pull = 0.0f;
                        LauncherSearchMorph.this.upStretch = 0.0f;
                        LauncherSearchMorph.this.removeSelf();
                        if (LauncherSearchMorph.this.floatingPill != null) {
                            LauncherSearchMorph.this.floatingPill.setGlassHidden(false);
                            LauncherSearchMorph.this.floatingPill.setVisibility(0);
                            LauncherSearchMorph.this.floatingPill.setAlpha(1.0f);
                            LauncherSearchMorph.this.floatingPill.fadeInContentWithBlur();
                            LauncherSearchMorph.this.floatingPill.animateLandingBounce();
                        }
                        View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
                        if (view != null) {
                            view.invalidate();
                        }
                    }
                });
                valueAnimatorOfFloat.start();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void hideIme() {
            try {
                InputMethodManager inputMethodManager = (InputMethodManager) this.activity.getSystemService("input_method");
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(this.input.getWindowToken(), 0);
                }
            } catch (Throwable th) {
            }
        }

        public void handleBackPress() {
            if (!this.closing) {
                if (this.mNewsExpanded || this.mNewsExpandP > 0.05f) {
                    animateNewsExpand(false);
                } else {
                    collapse();
                }
            }
        }

        private void registerBackCallback() {
            if (Build.VERSION.SDK_INT >= 33 && this.backCallbackObj == null) {
                try {
                    Class<?> cls = Class.forName("android.window.OnBackInvokedCallback");
                    Object objNewProxyInstance = Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, new InvocationHandler() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.22
                        @Override // java.lang.reflect.InvocationHandler
                        public Object invoke(Object obj, Method method, Object[] objArr) {
                            String name = method.getName();
                            if ("onBackInvoked".equals(name)) {
                                if (Looper.myLooper() == Looper.getMainLooper()) {
                                    LauncherSearchMorph.this.handleBackPress();
                                } else {
                                    LauncherSearchMorph.this.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.22.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            LauncherSearchMorph.this.handleBackPress();
                                        }
                                    });
                                }
                                return null;
                            }
                            if ("hashCode".equals(name)) {
                                return Integer.valueOf(System.identityHashCode(obj));
                            }
                            if ("equals".equals(name)) {
                                return Boolean.valueOf(objArr != null && objArr.length == 1 && obj == objArr[0]);
                            }
                            if ("toString".equals(name)) {
                                return "OpenKlimtBackCallback@" + Integer.toHexString(System.identityHashCode(obj));
                            }
                            return null;
                        }
                    });
                    Object objInvoke = Activity.class.getMethod("getOnBackInvokedDispatcher", new Class[0]).invoke(this.activity, new Object[0]);
                    objInvoke.getClass().getMethod("registerOnBackInvokedCallback", Integer.TYPE, cls).invoke(objInvoke, 1000000, objNewProxyInstance);
                    this.backCallbackObj = objNewProxyInstance;
                } catch (Throwable th) {
                    XposedBridge.log("[OpenKlimtBetterSearch] registerBackCallback err: " + th);
                }
            }
        }

        private void unregisterBackCallback() {
            if (Build.VERSION.SDK_INT >= 33 && this.backCallbackObj != null) {
                try {
                    Class<?> cls = Class.forName("android.window.OnBackInvokedCallback");
                    Object objInvoke = Activity.class.getMethod("getOnBackInvokedDispatcher", new Class[0]).invoke(this.activity, new Object[0]);
                    objInvoke.getClass().getMethod("unregisterOnBackInvokedCallback", cls).invoke(objInvoke, this.backCallbackObj);
                } catch (Throwable th) {
                }
                this.backCallbackObj = null;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean shouldCollapseForLauncherState() {
            Object objInvoke;
            String strValueOf;
            if (!this.committed) {
                return false;
            }
            try {
                if (!sStateReflectInit) {
                    sStateReflectInit = true;
                    sGetStateManagerMethod = this.activity.getClass().getMethod("getStateManager", new Class[0]);
                }
                if (sGetStateManagerMethod == null || (objInvoke = sGetStateManagerMethod.invoke(this.activity, new Object[0])) == null) {
                    return false;
                }
                if (sGetStateMethod == null) {
                    sGetStateMethod = objInvoke.getClass().getMethod("getState", new Class[0]);
                    try {
                        sGetTargetStateMethod = objInvoke.getClass().getMethod("getTargetState", new Class[0]);
                    } catch (Throwable th) {
                    }
                }
                Object objInvoke2 = sGetStateMethod != null ? sGetStateMethod.invoke(objInvoke, new Object[0]) : null;
                Object objInvoke3 = sGetTargetStateMethod != null ? sGetTargetStateMethod.invoke(objInvoke, new Object[0]) : null;
                if (objInvoke3 != null) {
                    strValueOf = String.valueOf(objInvoke3);
                } else {
                    strValueOf = objInvoke2 != null ? String.valueOf(objInvoke2) : "";
                }
                return strValueOf.contains("OVERVIEW") || strValueOf.contains("ALL_APPS");
            } catch (Throwable th2) {
                return false;
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            registerSysUiBridgeReceiver();
            requestSysUiSync();
            if (this.mRecentsPreDrawListener == null) {
                this.mRecentsPreDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.23
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        if (!LauncherSearchMorph.this.closing && LauncherSearchMorph.this.committed) {
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if (jUptimeMillis - LauncherSearchMorph.this.mLastStateCheckMs >= 150) {
                                LauncherSearchMorph.this.mLastStateCheckMs = jUptimeMillis;
                                if (LauncherSearchMorph.this.shouldCollapseForLauncherState()) {
                                    LauncherSearchMorph.this.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.23.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            if (!LauncherSearchMorph.this.closing) {
                                                LauncherSearchMorph.this.collapse();
                                            }
                                        }
                                    });
                                    return true;
                                }
                                return true;
                            }
                            return true;
                        }
                        return true;
                    }
                };
                try {
                    getViewTreeObserver().addOnPreDrawListener(this.mRecentsPreDrawListener);
                } catch (Throwable th) {
                }
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void onDetachedFromWindow() {
            unregisterSysUiBridgeReceiver();
            if (this.mRecentsPreDrawListener != null) {
                try {
                    getViewTreeObserver().removeOnPreDrawListener(this.mRecentsPreDrawListener);
                } catch (Throwable th) {
                }
                this.mRecentsPreDrawListener = null;
            }
            super.onDetachedFromWindow();
        }

        private void recycleMorphVelocityTracker() {
            if (this.mMorphVt != null) {
                try {
                    this.mMorphVt.recycle();
                } catch (Throwable th) {
                }
                this.mMorphVt = null;
            }
        }

        void removeSelf() {
            recycleMorphVelocityTracker();
            if (this.histSplitBounceAnim != null) {
                this.histSplitBounceAnim.cancel();
                this.histSplitBounceAnim = null;
            }
            this.mHistSplitBounce = 0.0f;
            if (this.mRecentsPreDrawListener != null) {
                try {
                    getViewTreeObserver().removeOnPreDrawListener(this.mRecentsPreDrawListener);
                } catch (Throwable th) {
                }
                this.mRecentsPreDrawListener = null;
            }
            unregisterBackCallback();
            applyHardwareMetaBallChain(false);
            if (this.glass != null) {
                this.glass.recycleBlur();
            }
            if (this.histGlass != null) {
                this.histGlass.recycleBlur();
            }
            if (this.mediaGlass != null) {
                this.mediaGlass.recycleBlur();
            }
            if (this.breenoGlass != null) {
                this.breenoGlass.recycleBlur();
            }
            if (this.suggestGlass != null) {
                this.suggestGlass.recycleBlur();
            }
            if (this.blurredIconsBmp != null && !this.blurredIconsBmp.isRecycled()) {
                this.blurredIconsBmp.recycle();
            }
            if (this.bgTarget != null) {
                this.bgTarget.setScaleX(1.0f);
                this.bgTarget.setScaleY(1.0f);
                updateBgBlur(0);
            }
            View view = (View) BetterGlobalSearchHook.sLastPullBlurredView.get();
            if (view != null) {
                BetterGlobalSearchHook.applyPullBgBlur(view, 0);
            }
            updateWallpaperBlur(0);
            if (this.hostContent != null) {
                this.hostContent.removeView(this);
            }
            if (BetterGlobalSearchHook.sActiveMorph.get() == this) {
                WeakReference unused = BetterGlobalSearchHook.sActiveMorph = new WeakReference(null);
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        public boolean dispatchTouchEvent(MotionEvent motionEvent) {
            float x = motionEvent.getX();
            float y = motionEvent.getY();
            switch (motionEvent.getActionMasked()) {
                case 0:
                    if (y >= getHeight() - BetterGlobalSearchHook.dp(this.activity, 44.0f) && !this.closing) {
                        collapse();
                        return true;
                    }
                    this.mGlassTouchDownX = x;
                    this.mGlassTouchDownY = y;
                    this.mTouchedGlass = null;
                    if (this.histGlass != null && this.histGlass.getVisibility() == 0 && x >= this.histGlass.getLeft() && x <= this.histGlass.getRight() && y >= this.histGlass.getTop() && y <= this.histGlass.getBottom()) {
                        this.mTouchedGlass = this.histGlass;
                    } else if (this.mediaGlass != null && this.mediaGlass.getVisibility() == 0 && x >= this.mediaGlass.getLeft() && x <= this.mediaGlass.getRight() && y >= this.mediaGlass.getTop() && y <= this.mediaGlass.getBottom()) {
                        this.mTouchedGlass = this.mediaGlass;
                    } else if (this.breenoGlass != null && this.breenoGlass.getVisibility() == 0 && x >= this.breenoGlass.getLeft() && x <= this.breenoGlass.getRight() && y >= this.breenoGlass.getTop() && y <= this.breenoGlass.getBottom()) {
                        this.mTouchedGlass = this.breenoGlass;
                    } else if (this.glass != null && this.glass.getVisibility() == 0 && x >= this.glass.getLeft() && x <= this.glass.getRight() && y >= this.glass.getTop() && y <= this.glass.getBottom()) {
                        this.mTouchedGlass = this.glass;
                    }
                    if (this.mTouchedGlass != null) {
                        this.mTouchedGlass.onTouchDown(x - this.mTouchedGlass.getLeft(), y - this.mTouchedGlass.getTop());
                    }
                    break;
                case 1:
                case 3:
                    if (this.mTouchedGlass != null) {
                        this.mTouchedGlass.onTouchUp();
                        this.mTouchedGlass = null;
                    }
                    break;
                case 2:
                    if (this.mTouchedGlass != null) {
                        this.mTouchedGlass.onTouchMove(x - this.mTouchedGlass.getLeft(), y - this.mTouchedGlass.getTop());
                    }
                    break;
            }
            return super.dispatchTouchEvent(motionEvent);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:10:0x0011 A[RETURN, SYNTHETIC] */
        @Override // android.view.ViewGroup
        public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
            if (!this.committed || this.closing) {
                return false;
            }
            switch (motionEvent.getActionMasked()) {
                case 0:
                    recycleMorphVelocityTracker();
                    this.mMorphVt = VelocityTracker.obtain();
                    this.mMorphVt.addMovement(motionEvent);
                    this.downX = motionEvent.getX();
                    this.downY = motionEvent.getY();
                    this.dragging = false;
                    this.draggingUp = false;
                    this.draggingCards = false;
                    this.draggingNews = false;
                    boolean z = !this.mNewsExpanded && this.mNewsExpandP < 0.5f && this.downX >= this.tgtL && this.downX <= this.tgtR && this.downY >= this.tgtT && this.downY <= this.tgtB;
                    boolean z2 = (this.histPanel != null && this.histPanel.getVisibility() == 0 && this.histPanel.getAlpha() > 0.1f) || (this.mediaPanel != null && this.mediaPanel.getVisibility() == 0 && this.mediaPanel.getAlpha() > 0.1f);
                    boolean z3 = (!this.mNewsExpanded || this.mCardPage == 0) && this.breenoBar != null && this.breenoBar.getVisibility() == 0 && this.breenoBar.getAlpha() > 0.1f && this.downX >= ((float) this.breenoBar.getLeft()) && this.downX <= ((float) this.breenoBar.getRight()) && this.downY >= ((float) this.breenoBar.getTop()) && this.downY <= ((float) this.breenoBar.getBottom());
                    boolean z4 = !this.mNewsExpanded && this.mNewsExpandP < 0.35f && this.suggestPanel != null && this.suggestPanel.getVisibility() == 0 && this.suggestPanel.getAlpha() > 0.1f && this.downX >= ((float) this.suggestPanel.getLeft()) && this.downX <= ((float) this.suggestPanel.getRight()) && this.downY >= ((float) this.suggestPanel.getTop()) && this.downY <= ((float) this.suggestPanel.getBottom());
                    float f = this.mHistT > 0 ? this.mHistT : this.openHistT;
                    boolean z5 = z2 && !z3 && !z4 && this.downX >= (this.mHistR > this.mHistL ? (float) this.mHistL : this.tgtL) && this.downX <= (this.mHistR > this.mHistL ? (float) this.mHistR : this.tgtR) && this.downY >= f - (this.mNewsExpanded ? (float) BetterGlobalSearchHook.dp(this.activity, 6.0f) : (float) BetterGlobalSearchHook.dp(this.activity, 14.0f)) && this.downY <= ((((float) this.mHistB) > f ? 1 : (((float) this.mHistB) == f ? 0 : -1)) > 0 ? (float) this.mHistB : this.openHistB);
                    this.inHistDown = z5;
                    this.inSeekBarDown = false;
                    if (z5 && this.mCardPage == 1) {
                        float rawY = motionEvent.getRawY();
                        float fDp = BetterGlobalSearchHook.dp(this.activity, 16.0f);
                        for (SeekBar seekBar : new SeekBar[]{this.mMediaSeekBar, this.mMediaExpSeekBar, this.mMediaVolSeekBar}) {
                            if (seekBar != null && seekBar.getVisibility() == 0 && seekBar.getAlpha() > 0.2f && seekBar.getHeight() > 0) {
                                int[] iArr = new int[2];
                                seekBar.getLocationOnScreen(iArr);
                                if (rawY >= iArr[1] - fDp && rawY <= seekBar.getHeight() + iArr[1] + fDp) {
                                    this.inSeekBarDown = true;
                                }
                            }
                        }
                    }
                    this.outsideDown = (z || z5 || z3 || z4) ? false : true;
                    float fDp2 = BetterGlobalSearchHook.dp(this.activity, 28.0f);
                    this.mEdgeBackDown = this.downX < fDp2 || this.downX > ((float) getWidth()) - fDp2;
                    this.inHeaderOrHistDown = !this.outsideDown && (this.downY < this.tgtT + ((float) this.headerH) || z5);
                    this.dragMode = !this.outsideDown;
                    return this.outsideDown;
                case 1:
                case 3:
                    this.mEdgeBackDown = false;
                    if (!this.dragging && !this.draggingUp && !this.draggingCards && !this.draggingNews) {
                        recycleMorphVelocityTracker();
                    }
                    return false;
                case 2:
                    if (this.mMorphVt != null) {
                        this.mMorphVt.addMovement(motionEvent);
                    }
                    if (checkEdgeBackSwipe(motionEvent) || tryStartDragFromMove(motionEvent)) {
                        return true;
                    }
                    return false;
                default:
                    return false;
            }
        }

        private boolean checkEdgeBackSwipe(MotionEvent motionEvent) {
            if (!this.mEdgeBackDown || this.closing) {
                return false;
            }
            if (!this.mNewsExpanded && this.mNewsExpandP <= 0.05f && !this.outsideDown) {
                return false;
            }
            float x = motionEvent.getX() - this.downX;
            float y = motionEvent.getY() - this.downY;
            if (!(this.downX < ((float) getWidth()) * 0.5f)) {
                x = -x;
            }
            if (x < BetterGlobalSearchHook.dp(this.activity, 28.0f) || x <= Math.abs(y) * 0.9f) {
                return false;
            }
            this.mEdgeBackDown = false;
            this.outsideDown = false;
            this.dragging = false;
            this.draggingUp = false;
            this.draggingCards = false;
            this.draggingNews = false;
            recycleMorphVelocityTracker();
            try {
                performHapticFeedback(4, 1);
            } catch (Throwable th) {
            }
            handleBackPress();
            return true;
        }

        private boolean tryStartDragFromMove(MotionEvent motionEvent) {
            float f;
            if (!this.dragMode || this.dragging || this.draggingUp || this.draggingCards || this.draggingNews) {
                return false;
            }
            float x = motionEvent.getX() - this.downX;
            float y = motionEvent.getY() - this.downY;
            if (this.inHistDown && !this.inSeekBarDown && !this.mNewsExpanded && this.mNewsExpandP < 0.05f && Math.abs(x) > BetterGlobalSearchHook.dp(this.activity, 5.5f) && Math.abs(x) > Math.abs(y) * 1.15f) {
                this.draggingCards = true;
                this.cardDragStartOffset = this.mCardOffset;
                this.downX = motionEvent.getX();
                if (this.mCardSnapAnim != null) {
                    this.mCardSnapAnim.cancel();
                }
                hideIme();
                return true;
            }
            boolean z = this.mCardPage == 1 || this.mNewsScrollView == null || this.mNewsScrollView.getScrollY() <= 0;
            if (this.mHistT > 0) {
                f = this.mHistT;
            } else {
                f = this.mNewsExpanded ? this.tgtT : this.openHistT;
            }
            boolean z2 = this.inHistDown && this.downY < f + ((float) BetterGlobalSearchHook.dp(this.activity, 130.0f));
            if (this.inHistDown && !this.inSeekBarDown && Math.abs(y) > BetterGlobalSearchHook.dp(this.activity, 5.5f) && Math.abs(y) > Math.abs(x) * 1.1f) {
                if (!this.mNewsExpanded && y < 0.0f) {
                    this.draggingNews = true;
                    this.newsDragStartP = this.mNewsExpandP;
                    this.downY = motionEvent.getY();
                    if (this.mNewsExpandAnim != null) {
                        this.mNewsExpandAnim.cancel();
                    }
                    hideIme();
                    return true;
                }
                if (this.mNewsExpanded && y > 0.0f && (z2 || z)) {
                    this.draggingNews = true;
                    this.newsDragStartP = this.mNewsExpandP;
                    this.downY = motionEvent.getY();
                    if (this.mNewsExpandAnim != null) {
                        this.mNewsExpandAnim.cancel();
                    }
                    hideIme();
                    return true;
                }
            }
            boolean z3 = this.sv == null || this.sv.getScrollY() <= 0;
            if (y > BetterGlobalSearchHook.dp(this.activity, 9.0f) && Math.abs(y) > Math.abs(x) * 1.1f && !this.mNewsExpanded && (this.inHeaderOrHistDown || z3)) {
                this.dragging = true;
                this.downY = motionEvent.getY();
                hideIme();
                return true;
            }
            if (y >= (-BetterGlobalSearchHook.dp(this.activity, 9.0f)) || Math.abs(y) <= Math.abs(x) * 1.1f || this.mNewsExpanded || !this.inHeaderOrHistDown) {
                return false;
            }
            this.draggingUp = true;
            this.downY = motionEvent.getY();
            hideIme();
            return true;
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            float yVelocity;
            float xVelocity;
            boolean z = false;
            int i = 0;
            z = false;
            if (!this.committed || this.closing) {
                return false;
            }
            if (this.mMorphVt == null) {
                this.mMorphVt = VelocityTracker.obtain();
            }
            this.mMorphVt.addMovement(motionEvent);
            switch (motionEvent.getActionMasked()) {
                case 0:
                default:
                    return true;
                case 1:
                    if (this.mMorphVt != null) {
                        this.mMorphVt.computeCurrentVelocity(1000);
                        xVelocity = this.mMorphVt.getXVelocity();
                        yVelocity = this.mMorphVt.getYVelocity();
                    } else {
                        yVelocity = 0.0f;
                        xVelocity = 0.0f;
                    }
                    recycleMorphVelocityTracker();
                    if (this.draggingCards) {
                        this.draggingCards = false;
                        if (xVelocity < (-BetterGlobalSearchHook.dp(this.activity, 260.0f))) {
                            i = 1;
                        } else if (xVelocity <= BetterGlobalSearchHook.dp(this.activity, 260.0f)) {
                            i = this.mCardOffset >= 0.5f ? 1 : 0;
                        }
                        animateCardToPage(i);
                        return true;
                    }
                    if (this.draggingNews) {
                        this.draggingNews = false;
                        if (yVelocity < (-BetterGlobalSearchHook.dp(this.activity, 260.0f))) {
                            z = true;
                        } else if (yVelocity <= BetterGlobalSearchHook.dp(this.activity, 260.0f) && this.mNewsExpandP >= 0.4f) {
                            z = true;
                        }
                        animateNewsExpand(z);
                        return true;
                    }
                    if (this.dragging || this.draggingUp) {
                        boolean z2 = this.dragging;
                        this.dragging = false;
                        this.draggingUp = false;
                        if (z2 && ((this.progress < 0.82f && yVelocity >= (-BetterGlobalSearchHook.dp(this.activity, 320.0f))) || yVelocity > BetterGlobalSearchHook.dp(this.activity, 520.0f))) {
                            collapse();
                            return true;
                        }
                        final float f = this.progress;
                        final float f2 = this.upStretch;
                        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
                        valueAnimatorOfFloat.setDuration(400L);
                        valueAnimatorOfFloat.setInterpolator(new OvershootInterpolator(1.8f));
                        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.24
                            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                LauncherSearchMorph.this.progress = Math.max(0.0f, f + ((1.0f - f) * fFloatValue));
                                LauncherSearchMorph.this.upStretch = (1.0f - fFloatValue) * f2;
                                LauncherSearchMorph.this.applyState();
                            }
                        });
                        valueAnimatorOfFloat.start();
                        return true;
                    }
                    if (!this.outsideDown) {
                        return true;
                    }
                    float fAbs = Math.abs(motionEvent.getX() - this.downX);
                    float fAbs2 = Math.abs(motionEvent.getY() - this.downY);
                    if (fAbs >= BetterGlobalSearchHook.dp(this.activity, 12.0f) || fAbs2 >= BetterGlobalSearchHook.dp(this.activity, 12.0f)) {
                        return true;
                    }
                    handleBackPress();
                    return true;
                case 2:
                    if (checkEdgeBackSwipe(motionEvent)) {
                        return true;
                    }
                    tryStartDragFromMove(motionEvent);
                    if (this.draggingCards) {
                        this.mCardOffset = clamp01(this.cardDragStartOffset - ((motionEvent.getX() - this.downX) / Math.max(1.0f, (this.tgtR - this.tgtL) + BetterGlobalSearchHook.dp(this.activity, 20.0f))));
                        updateGlass();
                        return true;
                    }
                    if (this.draggingNews) {
                        this.mNewsExpandP = clamp01(this.newsDragStartP - ((motionEvent.getY() - this.downY) / Math.max(1.0f, this.openHistT - this.tgtT)));
                        updateGlass();
                        return true;
                    }
                    float y = motionEvent.getY() - this.downY;
                    if (!this.dragging && !this.draggingUp && this.outsideDown && !this.mNewsExpanded && this.mNewsExpandP <= 0.05f) {
                        if (y > BetterGlobalSearchHook.dp(this.activity, 8.0f)) {
                            this.dragging = true;
                            this.downY = motionEvent.getY();
                            hideIme();
                            y = 0.0f;
                        } else if (y < (-BetterGlobalSearchHook.dp(this.activity, 8.0f))) {
                            this.draggingUp = true;
                            this.downY = motionEvent.getY();
                            hideIme();
                            y = 0.0f;
                        }
                    }
                    if (!this.dragging && !this.draggingUp) {
                        return true;
                    }
                    if (y >= 0.0f) {
                        this.dragging = true;
                        this.draggingUp = false;
                        if (y < BetterGlobalSearchHook.dp(this.activity, 72.0f)) {
                            this.progress = clamp01(1.0f - (y / BetterGlobalSearchHook.dp(this.activity, 310.0f)));
                            this.upStretch = 0.0f;
                        } else {
                            this.dragging = false;
                            this.draggingUp = false;
                            recycleMorphVelocityTracker();
                            collapse();
                            return true;
                        }
                    } else {
                        this.draggingUp = true;
                        this.progress = 1.0f;
                        this.upStretch = (1.0f - ((float) Math.exp((-(-y)) / BetterGlobalSearchHook.dp(this.activity, 130.0f)))) * BetterGlobalSearchHook.dp(this.activity, 32.0f);
                    }
                    applyState();
                    return true;
                case 3:
                    recycleMorphVelocityTracker();
                    if (this.draggingCards) {
                        this.draggingCards = false;
                        animateCardToPage(this.mCardOffset >= 0.5f ? 1 : 0);
                    }
                    if (this.draggingNews) {
                        this.draggingNews = false;
                        animateNewsExpand(this.mNewsExpandP >= 0.4f);
                    }
                    this.dragging = false;
                    this.draggingUp = false;
                    this.progress = 1.0f;
                    this.upStretch = 0.0f;
                    applyState();
                    return true;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public SharedPreferences getLauncherSearchPrefs() {
            return this.activity.getSharedPreferences(BetterGlobalSearchHook.LAUNCHER_PREFS, 0);
        }

        private List<String> loadList(String str) {
            ArrayList arrayList = new ArrayList();
            String string = getLauncherSearchPrefs().getString(str, "");
            if (string != null && !string.isEmpty()) {
                String[] strArrSplit = string.split("\n");
                for (String str2 : strArrSplit) {
                    if (!str2.isEmpty() && !arrayList.contains(str2)) {
                        arrayList.add(str2);
                    }
                }
            }
            return arrayList;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void pushToList(String str, String str2, int i) {
            int i2 = 0;
            if (str2 != null && !str2.isEmpty()) {
                List<String> listLoadList = loadList(str);
                listLoadList.remove(str2);
                listLoadList.add(0, str2);
                while (listLoadList.size() > i) {
                    listLoadList.remove(listLoadList.size() - 1);
                }
                StringBuilder sb = new StringBuilder();
                while (true) {
                    int i3 = i2;
                    if (i3 < listLoadList.size()) {
                        if (i3 > 0) {
                            sb.append('\n');
                        }
                        sb.append(listLoadList.get(i3));
                        i2 = i3 + 1;
                    } else {
                        getLauncherSearchPrefs().edit().putString(str, sb.toString()).apply();
                        return;
                    }
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void saveCurrentQueryToHistory() {
            if (this.input != null && this.input.getText() != null) {
                String strTrim = this.input.getText().toString().trim();
                if (!strTrim.isEmpty()) {
                    pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void launchBreenoAi() {
            collapse();
            View view = (View) BetterGlobalSearchHook.sStockIndicator.get();
            if (view != null) {
                BetterGlobalSearchHook.launchStockIndicatorApp(view);
                return;
            }
            try {
                PackageManager packageManager = this.activity.getPackageManager();
                for (String str : new String[]{"com.heytap.speechassist", "com.coloros.speechassist", "com.oplus.aiunit"}) {
                    Intent launchIntentForPackage = packageManager.getLaunchIntentForPackage(str);
                    if (launchIntentForPackage != null) {
                        launchIntentForPackage.addFlags(268435456);
                        this.activity.startActivity(launchIntentForPackage);
                        return;
                    }
                }
            } catch (Throwable th) {
            }
        }

        private List<AppItem> getRecentAppItems(int i) {
            List<String> listLoadList = loadList(BetterGlobalSearchHook.KEY_RECENT_APPS);
            List<AppItem> list = BetterGlobalSearchHook.sCachedApps;
            ArrayList arrayList = new ArrayList();
            if (list != null && !listLoadList.isEmpty()) {
                for (String str : listLoadList) {
                    for (AppItem appItem : list) {
                        if (appItem.packageName.equals(str) && !arrayList.contains(appItem)) {
                            arrayList.add(appItem);
                            break;
                        }
                    }
                    if (arrayList.size() >= i) {
                        break;
                    }
                }
            }
            if (arrayList.size() < i && list != null) {
                int i2 = 0;
                while (true) {
                    int i3 = i2;
                    if (i3 >= list.size() || arrayList.size() >= i) {
                        break;
                    }
                    AppItem appItem2 = (AppItem) list.get(i3);
                    if (!arrayList.contains(appItem2)) {
                        arrayList.add(appItem2);
                    }
                    i2 = i3 + 1;
                }
            }
            return arrayList;
        }

        private LinearLayout buildAppTileRow(List<AppItem> list, boolean z) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            if (z) {
                linearLayout.setTag("quick_apps_grid");
            }
            linearLayout.setClipChildren(false);
            linearLayout.setClipToPadding(false);
            int iMin = Math.min(4, list.size());
            for (int i = 0; i < iMin; i++) {
                final AppItem appItem = list.get(i);
                LinearLayout linearLayout2 = new LinearLayout(this.activity);
                linearLayout2.setOrientation(1);
                linearLayout2.setGravity(1);
                linearLayout2.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 16.0f));
                gradientDrawable.setColor(this.colorCardBg);
                linearLayout2.setBackground(gradientDrawable);
                ImageView imageView = new ImageView(this.activity);
                if (appItem.icon != null) {
                    imageView.setImageDrawable(appItem.icon);
                }
                linearLayout2.addView(imageView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 40.0f), BetterGlobalSearchHook.dp(this.activity, 40.0f)));
                TextView textView = new TextView(this.activity);
                textView.setText(appItem.label);
                textView.setTextSize(2, 11.5f);
                textView.setTextColor(this.colorTextPrimary);
                textView.setMaxLines(1);
                textView.setEllipsize(TextUtils.TruncateAt.END);
                textView.setGravity(17);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = BetterGlobalSearchHook.dp(this.activity, 5.0f);
                linearLayout2.addView(textView, layoutParams);
                linearLayout2.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.25
                    @Override // android.view.View.OnTouchListener
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        int actionMasked = motionEvent.getActionMasked();
                        if (actionMasked == 0) {
                            view.animate().cancel();
                            view.animate().scaleX(0.91f).scaleY(0.91f).setDuration(110L).setInterpolator(new DecelerateInterpolator(1.5f)).start();
                            return false;
                        }
                        if (actionMasked == 1 || actionMasked == 3) {
                            view.animate().cancel();
                            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(260L).setInterpolator(new OvershootInterpolator(2.1f)).start();
                            return false;
                        }
                        return false;
                    }
                });
                linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.26
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        LauncherSearchMorph.this.launchApp(appItem);
                    }
                });
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                if (i > 0) {
                    layoutParams2.leftMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
                }
                linearLayout.addView(linearLayout2, layoutParams2);
            }
            return linearLayout;
        }

        private void registerSysUiBridgeReceiver() {
            if (this.mSysUiBridgeReceiver == null) {
                this.mSysUiBridgeReceiver = new BroadcastReceiver() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.27
                    @Override // android.content.BroadcastReceiver
                    public void onReceive(Context context, Intent intent) {
                        if (intent != null && intent.getAction() != null) {
                            String action = intent.getAction();
                            if (SystemUiQuickBridgeHook.ACTION_MEDIA_STATE.equals(action)) {
                                LauncherSearchMorph.this.mHasRemoteMediaState = true;
                                LauncherSearchMorph.this.applyRemoteMediaState(intent);
                                return;
                            }
                            if (SystemUiQuickBridgeHook.ACTION_QS_STATE.equals(action)) {
                                LauncherSearchMorph.this.mHasRemoteQsState = true;
                                LauncherSearchMorph.this.mRemoteWifiOn = intent.getBooleanExtra("wifi", LauncherSearchMorph.this.mRemoteWifiOn);
                                LauncherSearchMorph.this.mRemoteBtOn = intent.getBooleanExtra("bt", LauncherSearchMorph.this.mRemoteBtOn);
                                LauncherSearchMorph.this.mRemoteTorchOn = intent.getBooleanExtra("torch", LauncherSearchMorph.this.mRemoteTorchOn);
                                LauncherSearchMorph.this.mRemoteRingerMode = intent.getIntExtra("ringer", LauncherSearchMorph.this.mRemoteRingerMode);
                                return;
                            }
                            if ("android.media.VOLUME_CHANGED_ACTION".equals(action) || "android.media.STREAM_MUTE_CHANGED_ACTION".equals(action)) {
                                int intExtra = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1);
                                if (intExtra == -1 || intExtra == 3) {
                                    LauncherSearchMorph.this.syncMediaVolumeSlider();
                                }
                            }
                        }
                    }
                };
                IntentFilter intentFilter = new IntentFilter();
                intentFilter.addAction(SystemUiQuickBridgeHook.ACTION_MEDIA_STATE);
                intentFilter.addAction(SystemUiQuickBridgeHook.ACTION_QS_STATE);
                intentFilter.addAction("android.media.VOLUME_CHANGED_ACTION");
                intentFilter.addAction("android.media.STREAM_MUTE_CHANGED_ACTION");
                try {
                    if (Build.VERSION.SDK_INT >= 33) {
                        XposedHelpers.callMethod(this.activity, "registerReceiver", new Class[]{BroadcastReceiver.class, IntentFilter.class, Integer.TYPE}, new Object[]{this.mSysUiBridgeReceiver, intentFilter, 2});
                    } else {
                        this.activity.registerReceiver(this.mSysUiBridgeReceiver, intentFilter);
                    }
                } catch (Throwable th) {
                }
            }
        }

        private void unregisterSysUiBridgeReceiver() {
            if (this.mSysUiBridgeReceiver != null) {
                try {
                    this.activity.unregisterReceiver(this.mSysUiBridgeReceiver);
                } catch (Throwable th) {
                }
                this.mSysUiBridgeReceiver = null;
            }
        }

        private void requestSysUiSync() {
            try {
                Intent intent = new Intent(SystemUiQuickBridgeHook.ACTION_QS_QUERY);
                intent.setPackage("com.android.systemui");
                this.activity.sendBroadcast(intent);
            } catch (Throwable th) {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void sendSysUiToggle(String str) {
            try {
                Intent intent = new Intent(SystemUiQuickBridgeHook.ACTION_QS_TOGGLE);
                intent.setPackage("com.android.systemui");
                intent.putExtra("which", str);
                this.activity.sendBroadcast(intent);
            } catch (Throwable th) {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void sendSysUiMediaCmd(String str, long j) {
            try {
                Intent intent = new Intent(SystemUiQuickBridgeHook.ACTION_MEDIA_CMD);
                intent.setPackage("com.android.systemui");
                intent.putExtra("cmd", str);
                if (j >= 0) {
                    intent.putExtra("pos", j);
                }
                this.activity.sendBroadcast(intent);
            } catch (Throwable th) {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static TimeInterpolator createSmoothSpringInterpolator(final float f, final float f2) {
            return new TimeInterpolator() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.28
                @Override // android.animation.TimeInterpolator
                public float getInterpolation(float f3) {
                    if (f3 <= 0.0f) {
                        return 0.0f;
                    }
                    if (f3 >= 1.0f) {
                        return 1.0f;
                    }
                    return (float) ((1.0d - (Math.exp((-f) * f3) * Math.cos(f2 * f3))) / (1.0d - (Math.exp(-f) * Math.cos(f2))));
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void animateCardToPage(int i) {
            this.mCardPage = i;
            if (this.mCardSnapAnim != null) {
                this.mCardSnapAnim.cancel();
            }
            final float f = i == 1 ? 1.0f : 0.0f;
            this.mCardSnapAnim = ValueAnimator.ofFloat(this.mCardOffset, f);
            this.mCardSnapAnim.setDuration(460L);
            this.mCardSnapAnim.setInterpolator(createSmoothSpringInterpolator(6.2f, 4.2f));
            this.mCardSnapAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.29
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    LauncherSearchMorph.this.mCardOffset = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    LauncherSearchMorph.this.updateGlass();
                }
            });
            this.mCardSnapAnim.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.30
                private boolean cancelled = false;

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    this.cancelled = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (!this.cancelled) {
                        LauncherSearchMorph.this.mCardOffset = f;
                        LauncherSearchMorph.this.updateGlass();
                        if (!LauncherSearchMorph.this.closing && LauncherSearchMorph.this.committed) {
                            LauncherSearchMorph.this.setStaticLayersCached(true);
                        }
                    }
                }
            });
            this.mCardSnapAnim.start();
            requestSysUiSync();
            if (i == 1) {
                ensureMediaCardBuilt();
                refreshLocalMediaFallback();
            } else {
                loadGoogleNewsAsync(false);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void animateNewsExpand(boolean z) {
            this.mNewsExpanded = z;
            if (this.mNewsExpandAnim != null) {
                this.mNewsExpandAnim.cancel();
            }
            final float f = z ? 1.0f : 0.0f;
            this.mNewsExpandAnim = ValueAnimator.ofFloat(this.mNewsExpandP, f);
            this.mNewsExpandAnim.setDuration(480L);
            this.mNewsExpandAnim.setInterpolator(createSmoothSpringInterpolator(6.2f, 4.2f));
            this.mNewsExpandAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.31
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    LauncherSearchMorph.this.mNewsExpandP = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    LauncherSearchMorph.this.updateGlass();
                }
            });
            this.mNewsExpandAnim.addListener(new AnimatorListenerAdapter() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.32
                private boolean cancelled = false;

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    this.cancelled = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (!this.cancelled) {
                        LauncherSearchMorph.this.mNewsExpandP = f;
                        LauncherSearchMorph.this.updateGlass();
                        if (!LauncherSearchMorph.this.closing && LauncherSearchMorph.this.committed) {
                            LauncherSearchMorph.this.setStaticLayersCached(true);
                        }
                    }
                }
            });
            this.mNewsExpandAnim.start();
            if (this.mNewsScrollView != null && !z) {
                this.mNewsScrollView.smoothScrollTo(0, 0);
            }
            if (z && this.mCardPage == 0) {
                loadGoogleNewsAsync(false);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void ensureMediaCardBuilt() {
            if (!this.mMediaCardBuilt && this.mediaBox != null) {
                this.mMediaCardBuilt = true;
                buildLockscreenMediaCard();
                if (!this.mHasRemoteMediaState) {
                    refreshLocalMediaFallback();
                }
                requestSysUiSync();
            }
        }

        private void populateBreenoSuggestionsPanel() {
            if (this.histBox != null && this.mediaBox != null) {
                if (!this.mCardsBuilt) {
                    buildGoogleNewsCard();
                    this.mCardsBuilt = true;
                }
                loadGoogleNewsAsync(false);
            }
        }

        private LinearLayout buildCardPageDots(final int i) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f));
            View view = new View(this.activity);
            View view2 = new View(this.activity);
            styleCardDot(view, i == 0);
            styleCardDot(view2, i == 1);
            linearLayout.addView(view, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, i == 0 ? 14.0f : 5.0f), BetterGlobalSearchHook.dp(this.activity, 5.0f)));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, i != 1 ? 5.0f : 14.0f), BetterGlobalSearchHook.dp(this.activity, 5.0f));
            layoutParams.leftMargin = BetterGlobalSearchHook.dp(this.activity, 5.0f);
            linearLayout.addView(view2, layoutParams);
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.33
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    if (LauncherSearchMorph.this.mNewsExpanded) {
                        LauncherSearchMorph.this.animateNewsExpand(false);
                    } else {
                        LauncherSearchMorph.this.animateCardToPage(i == 0 ? 1 : 0);
                    }
                }
            });
            return linearLayout;
        }

        private void styleCardDot(View view, boolean z) {
            int i;
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, PILL_BLUR_STEP_PX));
            if (z) {
                i = this.isDark ? -8604929 : -16095489;
            } else {
                i = this.isDark ? 1157627903 : 855638016;
            }
            gradientDrawable.setColor(i);
            view.setBackground(gradientDrawable);
        }

        private void buildGoogleNewsCard() {
            this.histBox.removeAllViews();
            View view = new View(this.activity);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 2.0f));
            gradientDrawable.setColor(1442840575);
            view.setBackground(gradientDrawable);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 34.0f), BetterGlobalSearchHook.dp(this.activity, 3.5f));
            layoutParams.gravity = 1;
            layoutParams.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 6.0f);
            this.histBox.addView(view, layoutParams);
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 2.0f), 0, BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
            TextView textView = new TextView(this.activity);
            textView.setText("G");
            textView.setTextSize(2, 11.5f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView.setGravity(17);
            textView.setTextColor(-1);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setShape(1);
            gradientDrawable2.setColor(-15043608);
            textView.setBackground(gradientDrawable2);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 18.0f), BetterGlobalSearchHook.dp(this.activity, 18.0f));
            layoutParams2.rightMargin = BetterGlobalSearchHook.dp(this.activity, 7.0f);
            linearLayout.addView(textView, layoutParams2);
            TextView textView2 = new TextView(this.activity);
            textView2.setText(tr("Google News", "Google Новости"));
            textView2.setTextSize(2, 13.0f);
            textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView2.setTextColor(this.colorTextPrimary);
            linearLayout.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            this.mNewsRefreshBtn = new TextView(this.activity);
            this.mNewsRefreshBtn.setText("↻");
            this.mNewsRefreshBtn.setTextSize(2, 14.5f);
            this.mNewsRefreshBtn.setTextColor(this.colorTextSecondary);
            this.mNewsRefreshBtn.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f));
            this.mNewsRefreshBtn.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.34
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    LauncherSearchMorph.this.loadGoogleNewsAsync(true);
                }
            });
            linearLayout.addView(this.mNewsRefreshBtn, new LinearLayout.LayoutParams(-2, -2));
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.35
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    LauncherSearchMorph.this.animateNewsExpand(!LauncherSearchMorph.this.mNewsExpanded);
                }
            });
            this.histBox.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
            this.mNewsScrollView = new ScrollView(this.activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.36
                private float mDownY;
                private float mLastY;
                private float mOverScrollDistance = 0.0f;
                private float mScrollWaveLag = 0.0f;
                private final OverScroller mScroller;
                private ValueAnimator mSpringBackAnimator;
                private final Runnable mWaveDecayRunnable;

                {
                    this.mScroller = new OverScroller(LauncherSearchMorph.this.activity);
                    super.setOverScrollMode(2);
                    setClipChildren(false);
                    setClipToPadding(false);
                    this.mScroller.setFriction(ViewConfiguration.getScrollFriction() * 0.68f);
                    if (Build.VERSION.SDK_INT >= 11) {
                        setMotionEventSplittingEnabled(false);
                    }
                    BetterGlobalSearchHook.request120Fps(this);
                    this.mWaveDecayRunnable = new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.36.1
                        @Override // java.lang.Runnable
                        public void run() {
                            View contentChild = getContentChild();
                            if (contentChild == null) {
                                mScrollWaveLag = 0.0f;
                                return;
                            }
                            mScrollWaveLag *= 0.78f;
                            if (Math.abs(mScrollWaveLag) < 0.25f) {
                                mScrollWaveLag = 0.0f;
                                applyVerticalChildSlide(contentChild, contentChild.getTranslationY(), 0.0f);
                                return;
                            }
                            applyVerticalChildSlide(contentChild, contentChild.getTranslationY(), mScrollWaveLag);
                            if (Build.VERSION.SDK_INT >= LauncherSearchMorph.PILL_BLUR_STEPS) {
                                postOnAnimation(this);
                            } else {
                                postDelayed(this, 16L);
                            }
                        }
                    };
                }

                /* JADX INFO: Access modifiers changed from: private */
                public void applyVerticalChildSlide(View view2, float f, float f2) {
                    if (view2 != null) {
                        view2.setTranslationY(f);
                        if (view2 instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) view2;
                            int childCount = viewGroup.getChildCount();
                            boolean z = Math.abs(f) < 0.1f && Math.abs(f2) < 0.1f;
                            for (int i = 0; i < childCount; i++) {
                                View childAt = viewGroup.getChildAt(i);
                                if (childAt != null && childAt.getVisibility() == 0) {
                                    if (z) {
                                        childAt.setTranslationY(0.0f);
                                    } else {
                                        childAt.setTranslationY(((f2 >= 0.0f ? Math.min(i, 7) : Math.min((childCount - 1) - i, 7)) * f2 * 0.1f) + ((f >= 0.0f ? Math.min(i, 8) : Math.min((childCount - 1) - i, 8)) * 0.055f * f));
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
                    this.mScrollWaveLag = (Math.max(-BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 28.0f), Math.min(BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 28.0f), f * Math.min(1.0f, Math.abs(f) / BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 18.0f)))) * 0.45f) + (this.mScrollWaveLag * 0.55f);
                    View contentChild = getContentChild();
                    if (contentChild != null) {
                        applyVerticalChildSlide(contentChild, contentChild.getTranslationY(), this.mScrollWaveLag);
                    }
                    removeCallbacks(this.mWaveDecayRunnable);
                    if (Build.VERSION.SDK_INT >= LauncherSearchMorph.PILL_BLUR_STEPS) {
                        postOnAnimation(this.mWaveDecayRunnable);
                    } else {
                        postDelayed(this.mWaveDecayRunnable, 16L);
                    }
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

                private void animateSpringBack(final View view2, float f, long j) {
                    cancelSpringBack();
                    this.mOverScrollDistance = 0.0f;
                    this.mSpringBackAnimator = ValueAnimator.ofFloat(f, 0.0f);
                    this.mSpringBackAnimator.setDuration(j);
                    this.mSpringBackAnimator.setInterpolator(getSmoothSettleInterpolator());
                    this.mSpringBackAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.36.2
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                            applyVerticalChildSlide(view2, ((Float) valueAnimator.getAnimatedValue()).floatValue(), mScrollWaveLag);
                        }
                    });
                    this.mSpringBackAnimator.start();
                }

                private void playSmoothEdgeGlide(final float f) {
                    final View contentChild = getContentChild();
                    if (contentChild != null && Math.abs(f) >= 40.0f) {
                        cancelSpringBack();
                        this.mOverScrollDistance = 0.0f;
                        final float fMin = Math.min(0.065f, (BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 24.0f) * 2.71828f) / Math.max(1.0f, Math.abs(f)));
                        final float f2 = fMin * 5.0f;
                        long jMax = Math.max(180L, Math.round(1000.0f * f2));
                        this.mSpringBackAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
                        this.mSpringBackAnimator.setDuration(jMax);
                        this.mSpringBackAnimator.setInterpolator(new LinearInterpolator());
                        this.mSpringBackAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.36.3
                            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                float f3 = f2 * fFloatValue;
                                float fExp = ((float) Math.exp((-f3) / fMin)) * f * f3;
                                if (fFloatValue > 0.82f) {
                                    fExp *= Math.max(0.0f, 1.0f - ((fFloatValue - 0.82f) / 0.18f));
                                }
                                applyVerticalChildSlide(contentChild, fExp, mScrollWaveLag);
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
                        if (scrollY < maxScrollY || i <= 0) {
                            this.mScroller.fling(getScrollX(), scrollY, 0, i, 0, 0, -BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 40.0f), maxScrollY + BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 40.0f));
                            if (Build.VERSION.SDK_INT >= LauncherSearchMorph.PILL_BLUR_STEPS) {
                                postInvalidateOnAnimation();
                                return;
                            } else {
                                invalidate();
                                return;
                            }
                        }
                        playSmoothEdgeGlide((-i) * 0.5f);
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
                        if (Build.VERSION.SDK_INT >= LauncherSearchMorph.PILL_BLUR_STEPS) {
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
                    if (!LauncherSearchMorph.this.mNewsExpanded || LauncherSearchMorph.this.mNewsExpandP < 0.92f) {
                        return false;
                    }
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        this.mDownY = motionEvent.getY();
                        this.mLastY = motionEvent.getRawY();
                        if (!this.mScroller.isFinished()) {
                            this.mScroller.abortAnimation();
                        }
                        cancelSpringBack();
                        View contentChild = getContentChild();
                        if (contentChild != null) {
                            this.mOverScrollDistance = contentChild.getTranslationY();
                        }
                    } else if (actionMasked == 2 && getScrollY() <= 0 && motionEvent.getY() - this.mDownY > BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 5.0f)) {
                        return false;
                    }
                    return super.onInterceptTouchEvent(motionEvent);
                }

                @Override // android.widget.ScrollView, android.view.View
                public boolean onTouchEvent(MotionEvent motionEvent) {
                    if (!LauncherSearchMorph.this.mNewsExpanded || LauncherSearchMorph.this.mNewsExpandP < 0.92f) {
                        return false;
                    }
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
                                MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                                motionEventObtain.setAction(3);
                                super.onTouchEvent(motionEventObtain);
                                motionEventObtain.recycle();
                                return true;
                            }
                            break;
                        case 2:
                            float rawY = motionEvent.getRawY();
                            float f = rawY - this.mLastY;
                            this.mLastY = rawY;
                            if ((isAtTop() && f > 0.0f && this.mOverScrollDistance >= 0.0f) || ((isAtBottom() && f < 0.0f && this.mOverScrollDistance <= 0.0f) || Math.abs(this.mOverScrollDistance) > 0.5f)) {
                                float fAbs = ((1.0f / ((Math.abs(this.mOverScrollDistance) / BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 240.0f)) + 1.0f)) * f * 0.42f) + this.mOverScrollDistance;
                                if ((this.mOverScrollDistance > 0.0f && fAbs <= 0.0f) || (this.mOverScrollDistance < 0.0f && fAbs >= 0.0f)) {
                                    this.mOverScrollDistance = 0.0f;
                                    applyVerticalChildSlide(contentChild, 0.0f, this.mScrollWaveLag);
                                } else {
                                    this.mOverScrollDistance = fAbs;
                                    applyVerticalChildSlide(contentChild, this.mOverScrollDistance, this.mScrollWaveLag);
                                    if (Math.abs(this.mOverScrollDistance) > 0.5f) {
                                        return true;
                                    }
                                }
                            }
                            break;
                    }
                    return super.onTouchEvent(motionEvent);
                }
            };
            this.mNewsScrollView.setOverScrollMode(2);
            this.mNewsScrollView.setVerticalScrollBarEnabled(false);
            this.mNewsScrollView.setVerticalFadingEdgeEnabled(true);
            this.mNewsScrollView.setFadingEdgeLength(BetterGlobalSearchHook.dp(this.activity, 28.0f));
            BetterGlobalSearchHook.request120Fps(this.mNewsScrollView);
            this.mNewsListBox = new LinearLayout(this.activity);
            this.mNewsListBox.setOrientation(1);
            this.mNewsListBox.setTag("quick_apps_grid");
            this.mNewsScrollView.addView(this.mNewsListBox, new ViewGroup.LayoutParams(-1, -2));
            this.histBox.addView(this.mNewsScrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void loadGoogleNewsAsync(boolean z) {
            if (this.mNewsListBox != null) {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (z || BetterGlobalSearchHook.sCachedNews == null || BetterGlobalSearchHook.sCachedNews.isEmpty() || jCurrentTimeMillis - BetterGlobalSearchHook.sNewsLastFetchMs >= 600000) {
                    if (BetterGlobalSearchHook.sCachedNews == null || BetterGlobalSearchHook.sCachedNews.isEmpty()) {
                        this.mNewsListBox.removeAllViews();
                        TextView textView = new TextView(this.activity);
                        textView.setText(tr("Loading Google News...", "Загрузка Google Новостей..."));
                        textView.setTextSize(2, 12.5f);
                        textView.setTextColor(this.colorTextSecondary);
                        textView.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f));
                        this.mNewsListBox.addView(textView);
                    }
                    if (!BetterGlobalSearchHook.sNewsLoading) {
                        boolean unused = BetterGlobalSearchHook.sNewsLoading = true;
                        BetterGlobalSearchHook.sMediaSearchExec.execute(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.37
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    List listFetchGoogleNewsSync = BetterGlobalSearchHook.fetchGoogleNewsSync(LauncherSearchMorph.this.activity);
                                    boolean unused2 = BetterGlobalSearchHook.sNewsLoading = false;
                                    if (!listFetchGoogleNewsSync.isEmpty()) {
                                        List unused3 = BetterGlobalSearchHook.sCachedNews = listFetchGoogleNewsSync;
                                        long unused4 = BetterGlobalSearchHook.sNewsLastFetchMs = System.currentTimeMillis();
                                    }
                                    LauncherSearchMorph.this.activity.runOnUiThread(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.37.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            if (!LauncherSearchMorph.this.closing) {
                                                LauncherSearchMorph.this.renderNewsItems();
                                            }
                                        }
                                    });
                                } catch (Throwable th) {
                                    boolean unused5 = BetterGlobalSearchHook.sNewsLoading = false;
                                }
                            }
                        });
                        return;
                    }
                    return;
                }
                renderNewsItems();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void renderNewsItems() {
            String str;
            if (this.mNewsListBox != null) {
                this.mNewsListBox.removeAllViews();
                List list = BetterGlobalSearchHook.sCachedNews;
                if (list == null || list.isEmpty()) {
                    TextView textView = new TextView(this.activity);
                    textView.setText(tr("Could not load headlines • Tap ↻ to retry", "Не удалось загрузить • Нажмите ↻"));
                    textView.setTextSize(2, 12.5f);
                    textView.setTextColor(this.colorTextSecondary);
                    textView.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f));
                    textView.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.38
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            LauncherSearchMorph.this.loadGoogleNewsAsync(true);
                        }
                    });
                    this.mNewsListBox.addView(textView);
                    return;
                }
                long jCurrentTimeMillis = System.currentTimeMillis();
                int iMin = Math.min(20, list.size());
                int iDp = BetterGlobalSearchHook.dp(this.activity, 58.0f);
                final float fDp = BetterGlobalSearchHook.dp(this.activity, 11.0f);
                for (int i = 0; i < iMin; i++) {
                    final NewsItem newsItem = (NewsItem) list.get(i);
                    LinearLayout linearLayout = new LinearLayout(this.activity);
                    linearLayout.setOrientation(0);
                    linearLayout.setGravity(PILL_BLUR_STEPS);
                    linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 10.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 10.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f));
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 14.0f));
                    gradientDrawable.setColor(this.colorCardBg);
                    linearLayout.setBackground(gradientDrawable);
                    LinearLayout linearLayout2 = new LinearLayout(this.activity);
                    linearLayout2.setOrientation(1);
                    TextView textView2 = new TextView(this.activity);
                    textView2.setText(newsItem.title);
                    textView2.setTextSize(2, 13.0f);
                    textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
                    textView2.setTextColor(this.colorTextPrimary);
                    textView2.setMaxLines(2);
                    textView2.setEllipsize(TextUtils.TruncateAt.END);
                    linearLayout2.addView(textView2);
                    String str2 = newsItem.source;
                    if (newsItem.pubTimeMs <= 0 || jCurrentTimeMillis <= newsItem.pubTimeMs) {
                        str = str2;
                    } else {
                        long jMax = Math.max(1L, (jCurrentTimeMillis - newsItem.pubTimeMs) / 60000);
                        str = jMax < 60 ? jMax + tr("m ago", " мин назад") : (jMax / 60) + tr("h ago", " ч назад");
                        if (str2 != null && !str2.isEmpty()) {
                            str = str2 + " • " + str;
                        }
                    }
                    if (str != null && !str.isEmpty()) {
                        TextView textView3 = new TextView(this.activity);
                        textView3.setText(str);
                        textView3.setTextSize(2, 11.0f);
                        textView3.setTextColor(this.colorTextSecondary);
                        textView3.setMaxLines(1);
                        textView3.setEllipsize(TextUtils.TruncateAt.END);
                        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                        layoutParams.topMargin = BetterGlobalSearchHook.dp(this.activity, 4.0f);
                        linearLayout2.addView(textView3, layoutParams);
                    }
                    linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    if (newsItem.imageUrl != null && !newsItem.imageUrl.isEmpty()) {
                        final ImageView imageView = new ImageView(this.activity);
                        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        GradientDrawable gradientDrawable2 = new GradientDrawable();
                        gradientDrawable2.setCornerRadius(fDp);
                        gradientDrawable2.setColor(this.isDark ? 452984831 : 335544320);
                        imageView.setBackground(gradientDrawable2);
                        if (Build.VERSION.SDK_INT >= 21) {
                            imageView.setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.39
                                @Override // android.view.ViewOutlineProvider
                                public void getOutline(View view, Outline outline) {
                                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), fDp);
                                }
                            });
                            imageView.setClipToOutline(true);
                        }
                        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(iDp, iDp);
                        layoutParams2.leftMargin = BetterGlobalSearchHook.dp(this.activity, 10.0f);
                        linearLayout.addView(imageView, layoutParams2);
                        final String str3 = newsItem.imageUrl;
                        Bitmap bitmap = (Bitmap) BetterGlobalSearchHook.sNewsThumbCache.get(str3);
                        if (bitmap == null || bitmap.isRecycled()) {
                            BetterGlobalSearchHook.sMediaSearchExec.execute(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.40
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        final Bitmap bitmapFetchNewsBitmapSync = BetterGlobalSearchHook.fetchNewsBitmapSync(str3);
                                        if (bitmapFetchNewsBitmapSync != null) {
                                            LauncherSearchMorph.this.activity.runOnUiThread(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.40.1
                                                @Override // java.lang.Runnable
                                                public void run() {
                                                    if (!LauncherSearchMorph.this.closing && !bitmapFetchNewsBitmapSync.isRecycled()) {
                                                        imageView.setAlpha(0.0f);
                                                        imageView.setImageBitmap(bitmapFetchNewsBitmapSync);
                                                        imageView.animate().alpha(1.0f).setDuration(180L).start();
                                                    }
                                                }
                                            });
                                        }
                                    } catch (Throwable th) {
                                    }
                                }
                            });
                        } else {
                            imageView.setImageBitmap(bitmap);
                        }
                    }
                    LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
                    layoutParams3.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 6.0f);
                    linearLayout.setLayoutParams(layoutParams3);
                    linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.41
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            LauncherSearchMorph.this.openNewsUrl(newsItem.link);
                        }
                    });
                    this.mNewsListBox.addView(linearLayout);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openNewsUrl(String str) {
            if (str != null && !str.isEmpty()) {
                try {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
                    intent.addFlags(268435456);
                    this.activity.startActivity(intent);
                } catch (Throwable th) {
                }
                collapse();
            }
        }

        private int extractMediaGlowColor(Bitmap bitmap) {
            if (bitmap == null || bitmap.isRecycled() || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) {
                return 0;
            }
            try {
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                int iMax = Math.max(1, width / 14);
                int iMax2 = Math.max(1, height / 14);
                float[] fArr = new float[3];
                float f = -1.0f;
                int i = 0;
                long j = 0;
                long j2 = 0;
                long j3 = 0;
                long j4 = 0;
                for (int i2 = iMax2 / 2; i2 < height; i2 += iMax2) {
                    for (int i3 = iMax / 2; i3 < width; i3 += iMax) {
                        int pixel = bitmap.getPixel(i3, i2);
                        if (((pixel >>> 24) & 255) >= 128) {
                            int i4 = (pixel >> PILL_BLUR_STEPS) & 255;
                            int i5 = (pixel >> 8) & 255;
                            int i6 = pixel & 255;
                            j += (long) i4;
                            j2 += (long) i5;
                            j3 += (long) i6;
                            j4++;
                            Color.RGBToHSV(i4, i5, i6, fArr);
                            float f2 = fArr[1];
                            float f3 = fArr[2];
                            if (f3 >= 0.14f) {
                                float f4 = f2 * f2 * ((f3 * 0.65f) + 0.35f);
                                if (f4 > f) {
                                    i = pixel;
                                    f = f4;
                                }
                            }
                        }
                    }
                }
                int iRgb = (i != 0 || j4 <= 0) ? i : Color.rgb((int) (j / j4), (int) (j2 / j4), (int) (j3 / j4));
                if (iRgb == 0) {
                    return 0;
                }
                Color.colorToHSV(iRgb, fArr);
                fArr[1] = Math.min(0.84f, Math.max(fArr[1], 0.32f));
                fArr[2] = Math.min(0.82f, Math.max(fArr[2], 0.46f));
                return Color.HSVToColor(fArr);
            } catch (Throwable th) {
                return 0;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyMediaCoverGlow(Bitmap bitmap) {
            int iExtractMediaGlowColor = this.mSysUiMediaGlowColor != 0 ? this.mSysUiMediaGlowColor : extractMediaGlowColor(bitmap);
            if (iExtractMediaGlowColor != this.mMediaGlowColor || this.mMediaBottomGlow == null || this.mMediaBottomGlow.getAlpha() <= 0.01f) {
                this.mMediaGlowColor = iExtractMediaGlowColor;
                if (this.mMediaGlowAnim != null) {
                    this.mMediaGlowAnim.cancel();
                    this.mMediaGlowAnim = null;
                }
                if (iExtractMediaGlowColor == 0) {
                    this.mDisplayedGlowColor = 0;
                    if (this.mMediaBottomGlow != null) {
                        this.mMediaBottomGlow.setAlpha(0.0f);
                    }
                    try {
                        if (this.mMediaSeekBar != null) {
                            this.mMediaSeekBar.getProgressDrawable().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                        }
                        if (this.mMediaExpSeekBar != null) {
                            this.mMediaExpSeekBar.getProgressDrawable().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                            return;
                        }
                        return;
                    } catch (Throwable th) {
                        return;
                    }
                }
                this.mMediaGlowAnim = ValueAnimator.ofObject(new ArgbEvaluator(), Integer.valueOf(this.mDisplayedGlowColor != 0 ? this.mDisplayedGlowColor : 16777215 & iExtractMediaGlowColor), Integer.valueOf(iExtractMediaGlowColor));
                this.mMediaGlowAnim.setDuration(460L);
                this.mMediaGlowAnim.setInterpolator(new DecelerateInterpolator(1.5f));
                this.mMediaGlowAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.42
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                        LauncherSearchMorph.this.applyGlowColorFrame(((Integer) valueAnimator.getAnimatedValue()).intValue());
                    }
                });
                this.mMediaGlowAnim.start();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyGlowColorFrame(int i) {
            Drawable drawable;
            this.mDisplayedGlowColor = i;
            if (this.mMediaBottomGlow != null) {
                this.mMediaBottomGlow.setLayerType(0, null);
                final float fDp = BetterGlobalSearchHook.dp(this.activity, 30.0f);
                float f = this.activity.getResources().getDisplayMetrics().density;
                int i2 = i & 16777215;
                float f2 = ((i >> PILL_BLUR_STEPS) & 255) / 255.0f;
                float f3 = ((i >> 8) & 255) / 255.0f;
                float f4 = (i & 255) / 255.0f;
                try {
                    if (this.mSysUiGlowDrawable == null) {
                        Context contextCreatePackageContext = this.activity.createPackageContext("com.android.systemui", 3);
                        this.mSysUiGlowDrawable = (Drawable) Class.forName("com.oplus.systemui.qs.media.multilight.OplusQsMediaBackgroundDrawable", true, contextCreatePackageContext.getClassLoader()).getConstructor(Context.class, Drawable.class, Drawable.class).newInstance(contextCreatePackageContext, new ColorDrawable(0), new ColorDrawable(0));
                    }
                    if (this.mSysUiGlowDrawable == null) {
                        drawable = null;
                    } else {
                        if (this.mMediaBottomGlow.getBackground() != this.mSysUiGlowDrawable) {
                            this.mMediaBottomGlow.setBackground(this.mSysUiGlowDrawable);
                        }
                        Class<?> cls = this.mSysUiGlowDrawable.getClass();
                        cls.getMethod("setCornerParams", Float.TYPE, Float.class).invoke(this.mSysUiGlowDrawable, Float.valueOf(fDp), null);
                        cls.getMethod("applyShadowAndOutlineLight", Integer.TYPE, Boolean.TYPE).invoke(this.mSysUiGlowDrawable, Integer.valueOf(i), false);
                        this.mMediaBottomGlow.invalidate();
                        drawable = this.mSysUiGlowDrawable;
                    }
                } catch (Throwable th) {
                    drawable = null;
                }
                if (drawable == null && Build.VERSION.SDK_INT >= 33) {
                    try {
                        Class<?> cls2 = Class.forName("android.graphics.RuntimeShader");
                        final Object objNewInstance = cls2.getConstructor(String.class).newInstance(MEDIA_GLOW_AGSL);
                        final Method method = cls2.getMethod("setFloatUniform", String.class, Float.TYPE);
                        final Method method2 = cls2.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE);
                        Method method3 = cls2.getMethod("setFloatUniform", String.class, Float.TYPE, Float.TYPE, Float.TYPE, Float.TYPE);
                        method.invoke(objNewInstance, "uRadius", Float.valueOf(fDp));
                        method.invoke(objNewInstance, "uDensity", Float.valueOf(f));
                        method3.invoke(objNewInstance, "uGlowColor", Float.valueOf(f2), Float.valueOf(f3), Float.valueOf(f4), Float.valueOf(1.0f));
                        drawable = new Drawable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.43
                            private final Paint p = new Paint(1);
                            private int lw = -1;
                            private int lh = -1;

                            {
                                this.p.setShader((Shader) objNewInstance);
                            }

                            @Override // android.graphics.drawable.Drawable
                            public void draw(Canvas canvas) {
                                Rect bounds = getBounds();
                                int iWidth = bounds.width();
                                int iHeight = bounds.height();
                                if (iWidth > 0 && iHeight > 0) {
                                    if (iWidth != this.lw || iHeight != this.lh) {
                                        this.lw = iWidth;
                                        this.lh = iHeight;
                                        try {
                                            method2.invoke(objNewInstance, "uSize", Float.valueOf(iWidth), Float.valueOf(iHeight));
                                            method.invoke(objNewInstance, "uRadius", Float.valueOf(Math.min(fDp, Math.min(iWidth, iHeight) * 0.5f)));
                                        } catch (Throwable th2) {
                                        }
                                    }
                                    canvas.save();
                                    canvas.translate(bounds.left, bounds.top);
                                    canvas.drawRect(0.0f, 0.0f, iWidth, iHeight, this.p);
                                    canvas.restore();
                                }
                            }

                            @Override // android.graphics.drawable.Drawable
                            public void setAlpha(int i3) {
                            }

                            @Override // android.graphics.drawable.Drawable
                            public void setColorFilter(ColorFilter colorFilter) {
                            }

                            @Override // android.graphics.drawable.Drawable
                            public int getOpacity() {
                                return -3;
                            }
                        };
                        this.mMediaBottomGlow.setBackground(drawable);
                    } catch (Throwable th2) {
                        drawable = null;
                    }
                }
                if (drawable == null) {
                    GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0, 402653184 | i2, 1426063360 | i2});
                    gradientDrawable.setCornerRadius(fDp);
                    this.mMediaBottomGlow.setBackground(gradientDrawable);
                }
                this.mMediaBottomGlow.setAlpha(1.0f);
            }
            if (this.mMediaTopGlowOverlay != null) {
                final int i3 = 16777215 & i;
                final float fDp2 = BetterGlobalSearchHook.dp(this.activity, 30.0f);
                final float fDp3 = BetterGlobalSearchHook.dp(this.activity, 1.25f);
                this.mMediaTopGlowOverlay.setBackground(new Drawable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.44
                    private final Paint rp = new Paint(1);
                    private final RectF rf = new RectF();
                    private int lw = -1;
                    private int lh = -1;

                    {
                        this.rp.setStyle(Paint.Style.STROKE);
                        this.rp.setStrokeWidth(fDp3);
                    }

                    @Override // android.graphics.drawable.Drawable
                    public void draw(Canvas canvas) {
                        Rect bounds = getBounds();
                        int iWidth = bounds.width();
                        int iHeight = bounds.height();
                        if (iWidth > 0 && iHeight > 0) {
                            if (iWidth != this.lw || iHeight != this.lh) {
                                this.lw = iWidth;
                                this.lh = iHeight;
                                this.rp.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, iHeight * 0.28f, new int[]{i3 | 1644167168, i3 | 570425344, 0}, new float[]{0.0f, 0.45f, 1.0f}, Shader.TileMode.CLAMP));
                            }
                            float fMin = Math.min(fDp2, Math.min(iWidth, iHeight) * 0.5f);
                            this.rf.set(bounds.left + (fDp3 * 0.5f), bounds.top + (fDp3 * 0.5f), bounds.right - (fDp3 * 0.5f), bounds.bottom + fMin);
                            canvas.save();
                            canvas.clipRect(bounds.left, bounds.top, bounds.right, bounds.top + (iHeight * 0.3f));
                            canvas.drawRoundRect(this.rf, fMin, fMin, this.rp);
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
                });
                this.mMediaTopGlowOverlay.setAlpha(1.0f);
            }
            int iBlendArgb = blendArgb(-1, (-16777216) | i, 0.55f);
            try {
                if (this.mMediaSeekBar != null) {
                    this.mMediaSeekBar.getProgressDrawable().setColorFilter(iBlendArgb, PorterDuff.Mode.SRC_IN);
                }
                if (this.mMediaExpSeekBar != null) {
                    this.mMediaExpSeekBar.getProgressDrawable().setColorFilter(iBlendArgb, PorterDuff.Mode.SRC_IN);
                }
            } catch (Throwable th3) {
            }
        }

        private static int blendArgb(int i, int i2, float f) {
            float fMax = Math.max(0.0f, Math.min(1.0f, f));
            return Math.round((fMax * (i2 & 255)) + ((i & 255) * (1.0f - fMax))) | (Math.round((((i >>> 24) & 255) * (1.0f - fMax)) + (((i2 >>> 24) & 255) * fMax)) << 24) | (Math.round((((i >> PILL_BLUR_STEPS) & 255) * (1.0f - fMax)) + (((i2 >> PILL_BLUR_STEPS) & 255) * fMax)) << PILL_BLUR_STEPS) | (Math.round((((i >> 8) & 255) * (1.0f - fMax)) + (((i2 >> 8) & 255) * fMax)) << 8);
        }

        private void updateMediaLikeIcon(boolean z) {
            if (this.mMediaLikeIv != null) {
                this.mMediaLikeIv.setImageDrawable(buildControlCenterExtraDrawable(true, -1, z));
            }
        }

        private Drawable buildMediaOutputWaveIcon(final int i) {
            return new Drawable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.45
                private final Paint p = new Paint(1);

                @Override // android.graphics.drawable.Drawable
                public void draw(Canvas canvas) {
                    Rect bounds = getBounds();
                    float fWidth = bounds.width();
                    float fHeight = bounds.height();
                    if (fWidth > 0.0f && fHeight > 0.0f) {
                        canvas.save();
                        canvas.translate(bounds.left, bounds.top);
                        this.p.setColor(i);
                        float f = fWidth * 0.5f;
                        float f2 = fHeight * 0.5f;
                        this.p.setStyle(Paint.Style.STROKE);
                        this.p.setStrokeWidth(Math.max(1.4f, 0.085f * fWidth));
                        this.p.setStrokeCap(Paint.Cap.ROUND);
                        float f3 = fWidth * 0.22f;
                        float f4 = fWidth * 0.38f;
                        RectF rectF = new RectF(f - f3, f2 - f3, f + f3, f3 + f2);
                        RectF rectF2 = new RectF(f - f4, f2 - f4, f + f4, f2 + f4);
                        canvas.drawArc(rectF, -215.0f, 90.0f, false, this.p);
                        canvas.drawArc(rectF, -45.0f, 90.0f, false, this.p);
                        canvas.drawArc(rectF2, -220.0f, 100.0f, false, this.p);
                        canvas.drawArc(rectF2, -50.0f, 100.0f, false, this.p);
                        this.p.setStyle(Paint.Style.FILL);
                        Path path = new Path();
                        path.moveTo(f, 0.54f * fHeight);
                        path.lineTo(0.3f * fWidth, fHeight * 0.88f);
                        path.lineTo(0.7f * fWidth, fHeight * 0.88f);
                        path.close();
                        canvas.drawPath(path, this.p);
                        canvas.restore();
                    }
                }

                @Override // android.graphics.drawable.Drawable
                public void setAlpha(int i2) {
                }

                @Override // android.graphics.drawable.Drawable
                public void setColorFilter(ColorFilter colorFilter) {
                }

                @Override // android.graphics.drawable.Drawable
                public int getOpacity() {
                    return -3;
                }
            };
        }

        private Drawable buildControlCenterExtraDrawable(boolean z, int i) {
            return buildControlCenterExtraDrawable(z, i, false);
        }

        private Drawable buildControlCenterExtraDrawable(final boolean z, final int i, final boolean z2) {
            return new Drawable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.46
                private final Paint p = new Paint(1);

                @Override // android.graphics.drawable.Drawable
                public void draw(Canvas canvas) {
                    Rect bounds = getBounds();
                    float fWidth = bounds.width();
                    float fHeight = bounds.height();
                    if (fWidth > 0.0f && fHeight > 0.0f) {
                        canvas.save();
                        canvas.translate(bounds.left, bounds.top);
                        this.p.setColor(i);
                        if (z) {
                            this.p.setStyle(z2 ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
                            this.p.setStrokeWidth(Math.max(1.5f, 0.085f * fWidth));
                            this.p.setStrokeCap(Paint.Cap.ROUND);
                            this.p.setStrokeJoin(Paint.Join.ROUND);
                            canvas.drawRoundRect(fWidth * 0.14f, fHeight * 0.44f, fWidth * 0.29f, fHeight * 0.84f, fWidth * 0.05f, fWidth * 0.05f, this.p);
                            Path path = new Path();
                            path.moveTo(0.31f * fWidth, 0.44f * fHeight);
                            path.lineTo(0.47f * fWidth, 0.18f * fHeight);
                            path.quadTo(0.56f * fWidth, fHeight * 0.14f, 0.56f * fWidth, 0.25f * fHeight);
                            path.lineTo(0.53f * fWidth, 0.39f * fHeight);
                            path.lineTo(0.78f * fWidth, 0.39f * fHeight);
                            path.quadTo(0.87f * fWidth, 0.4f * fHeight, fWidth * 0.84f, 0.5f * fHeight);
                            path.lineTo(0.78f * fWidth, 0.77f * fHeight);
                            path.quadTo(0.76f * fWidth, fHeight * 0.84f, 0.67f * fWidth, fHeight * 0.84f);
                            path.lineTo(0.31f * fWidth, fHeight * 0.84f);
                            if (z2) {
                                path.close();
                            }
                            canvas.drawPath(path, this.p);
                        } else {
                            this.p.setStyle(Paint.Style.STROKE);
                            this.p.setStrokeWidth(Math.max(1.5f, 0.09f * fWidth));
                            this.p.setStrokeCap(Paint.Cap.ROUND);
                            this.p.setStrokeJoin(Paint.Join.ROUND);
                            Path path2 = new Path();
                            path2.moveTo(fWidth * 0.14f, fHeight * 0.28f);
                            path2.cubicTo(0.42f * fWidth, fHeight * 0.28f, 0.54f * fWidth, fHeight * 0.72f, fWidth * 0.82f, fHeight * 0.72f);
                            canvas.drawPath(path2, this.p);
                            Path path3 = new Path();
                            path3.moveTo(fWidth * 0.14f, fHeight * 0.72f);
                            path3.cubicTo(0.42f * fWidth, fHeight * 0.72f, 0.54f * fWidth, fHeight * 0.28f, fWidth * 0.82f, fHeight * 0.28f);
                            canvas.drawPath(path3, this.p);
                            Path path4 = new Path();
                            path4.moveTo(fWidth * 0.72f, 0.18f * fHeight);
                            path4.lineTo(0.85f * fWidth, fHeight * 0.28f);
                            path4.lineTo(fWidth * 0.72f, 0.38f * fHeight);
                            canvas.drawPath(path4, this.p);
                            Path path5 = new Path();
                            path5.moveTo(fWidth * 0.72f, 0.62f * fHeight);
                            path5.lineTo(0.85f * fWidth, fHeight * 0.72f);
                            path5.lineTo(fWidth * 0.72f, fHeight * 0.82f);
                            canvas.drawPath(path5, this.p);
                        }
                        canvas.restore();
                    }
                }

                @Override // android.graphics.drawable.Drawable
                public void setAlpha(int i2) {
                }

                @Override // android.graphics.drawable.Drawable
                public void setColorFilter(ColorFilter colorFilter) {
                }

                @Override // android.graphics.drawable.Drawable
                public int getOpacity() {
                    return -3;
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void dispatchMediaCustomAction(boolean z) {
            List<MediaController> activeSessions;
            boolean zContains;
            ImageView imageView = z ? this.mMediaLikeIv : this.mMediaShuffleIv;
            if (imageView != null) {
                imageView.animate().cancel();
                imageView.setScaleX(0.8f);
                imageView.setScaleY(0.8f);
                imageView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new OvershootInterpolator(2.2f)).start();
            }
            if (z) {
                this.mMediaLiked = !this.mMediaLiked;
                updateMediaLikeIcon(this.mMediaLiked);
            }
            sendSysUiMediaCmd(z ? "like" : "shuffle", -1L);
            if (!this.mHasRemoteMediaState) {
                try {
                    MediaSessionManager mediaSessionManager = (MediaSessionManager) this.activity.getSystemService("media_session");
                    if (mediaSessionManager != null && (activeSessions = mediaSessionManager.getActiveSessions(new ComponentName(this.activity.getPackageName(), "com.android.launcher3.notification.NotificationListener"))) != null) {
                        for (MediaController mediaController : activeSessions) {
                            PlaybackState playbackState = mediaController.getPlaybackState();
                            if (playbackState != null && playbackState.getCustomActions() != null) {
                                for (PlaybackState.CustomAction customAction : playbackState.getCustomActions()) {
                                    String lowerCase = (customAction.getAction() + " " + ((Object) customAction.getName())).toLowerCase(Locale.US);
                                    if (z) {
                                        zContains = lowerCase.contains("thumb") || lowerCase.contains("like") || lowerCase.contains("heart") || lowerCase.contains("fav");
                                    } else {
                                        zContains = lowerCase.contains("shuffle");
                                    }
                                    if (zContains) {
                                        mediaController.getTransportControls().sendCustomAction(customAction, (Bundle) null);
                                        return;
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void syncMediaVolumeSlider() {
            if (this.mMediaVolSeekBar != null && !this.mMediaVolUserSeeking) {
                try {
                    AudioManager audioManager = (AudioManager) this.activity.getSystemService("audio");
                    if (audioManager != null) {
                        int iMax = Math.max(1, audioManager.getStreamMaxVolume(3));
                        int streamVolume = audioManager.getStreamVolume(3);
                        if (this.mMediaVolSeekBar.getMax() != iMax) {
                            this.mMediaVolSeekBar.setMax(iMax);
                        }
                        if (this.mMediaVolSeekBar.getProgress() != streamVolume) {
                            if (Build.VERSION.SDK_INT >= 24) {
                                this.mMediaVolSeekBar.setProgress(streamVolume, true);
                            } else {
                                this.mMediaVolSeekBar.setProgress(streamVolume);
                            }
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openMediaOutputDialog() {
            try {
                Intent intent = new Intent("com.android.settings.panel.action.MEDIA_OUTPUT");
                if (this.mActiveMediaPkg != null) {
                    intent.putExtra("com.android.settings.panel.extra.PACKAGE_NAME", this.mActiveMediaPkg);
                }
                intent.addFlags(268435456);
                this.activity.startActivity(intent);
                collapse();
            } catch (Throwable th) {
                try {
                    Intent intent2 = new Intent("android.settings.SOUND_SETTINGS");
                    intent2.addFlags(268435456);
                    this.activity.startActivity(intent2);
                    collapse();
                } catch (Throwable th2) {
                }
            }
        }

        private void updateMediaExpandedLayout(float f) {
            ViewGroup.LayoutParams layoutParams;
            if (this.mMediaExpandedTopWrap != null && this.mMediaCompactTopRow != null && this.mMediaBigArtWrap != null) {
                float fClamp01 = clamp01(f);
                if (fClamp01 <= 0.02f) {
                    if (this.mMediaHandle != null) {
                        if (this.mMediaHandle.getVisibility() != 0) {
                            this.mMediaHandle.setVisibility(0);
                        }
                        this.mMediaHandle.setAlpha(1.0f);
                    }
                    if (this.mMediaExpandedTopWrap.getVisibility() != 8) {
                        this.mMediaExpandedTopWrap.setVisibility(8);
                        if (this.mMediaExpProgRow != null) {
                            this.mMediaExpProgRow.setVisibility(8);
                        }
                        if (this.mMediaLikeIv != null) {
                            this.mMediaLikeIv.setVisibility(8);
                        }
                        if (this.mMediaShuffleIv != null) {
                            this.mMediaShuffleIv.setVisibility(8);
                        }
                        if (this.mMediaVolRow != null) {
                            this.mMediaVolRow.setVisibility(8);
                        }
                        if (this.mMediaOutputBtn != null) {
                            this.mMediaOutputBtn.setVisibility(8);
                        }
                    }
                    if (this.mMediaCompactTopRow.getVisibility() != 0) {
                        this.mMediaCompactTopRow.setVisibility(0);
                    }
                    this.mMediaCompactTopRow.setAlpha(1.0f);
                    if (this.mMediaCompactProgRow != null) {
                        this.mMediaCompactProgRow.setVisibility(0);
                        this.mMediaCompactProgRow.setAlpha(1.0f);
                    }
                    if (this.mediaBox != null) {
                        int iDp = BetterGlobalSearchHook.dp(this.activity, 14.0f);
                        int iDp2 = BetterGlobalSearchHook.dp(this.activity, 11.0f);
                        if (this.mediaBox.getPaddingLeft() != iDp || this.mediaBox.getPaddingTop() != iDp2) {
                            this.mediaBox.setPadding(iDp, iDp2, iDp, iDp2);
                        }
                    }
                    if (this.mMediaPlayIv != null && (layoutParams = this.mMediaPlayIv.getLayoutParams()) != null) {
                        if (layoutParams.width != BetterGlobalSearchHook.dp(this.activity, 56.0f) || layoutParams.height != BetterGlobalSearchHook.dp(this.activity, 36.0f)) {
                            layoutParams.width = BetterGlobalSearchHook.dp(this.activity, 56.0f);
                            layoutParams.height = BetterGlobalSearchHook.dp(this.activity, 36.0f);
                            this.mMediaPlayIv.setLayoutParams(layoutParams);
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (this.mMediaHandle != null) {
                    if (fClamp01 > 0.05f) {
                        if (this.mMediaHandle.getVisibility() != 8) {
                            this.mMediaHandle.setVisibility(8);
                        }
                    } else {
                        if (this.mMediaHandle.getVisibility() != 0) {
                            this.mMediaHandle.setVisibility(0);
                        }
                        this.mMediaHandle.setAlpha(1.0f - (20.0f * fClamp01));
                    }
                }
                if (this.mMediaExpandedTopWrap.getVisibility() != 0) {
                    this.mMediaExpandedTopWrap.setVisibility(0);
                    if (this.mMediaExpProgRow != null) {
                        this.mMediaExpProgRow.setVisibility(0);
                    }
                    if (this.mMediaLikeIv != null) {
                        this.mMediaLikeIv.setVisibility(0);
                    }
                    if (this.mMediaShuffleIv != null) {
                        this.mMediaShuffleIv.setVisibility(0);
                    }
                    if (this.mMediaVolRow != null) {
                        this.mMediaVolRow.setVisibility(0);
                    }
                    if (this.mMediaOutputBtn != null) {
                        this.mMediaOutputBtn.setVisibility(0);
                    }
                    syncMediaVolumeSlider();
                }
                if (this.mediaBox != null) {
                    int iRound = Math.round(BetterGlobalSearchHook.dp(this.activity, 14.0f) * (1.0f - fClamp01));
                    this.mediaBox.setPadding(iRound, Math.round(BetterGlobalSearchHook.dp(this.activity, 11.0f) * (1.0f - fClamp01)), iRound, Math.round(BetterGlobalSearchHook.dp(this.activity, 11.0f) + (BetterGlobalSearchHook.dp(this.activity, 5.0f) * fClamp01)));
                }
                float fClamp02 = 1.0f - clamp01(2.4f * fClamp01);
                this.mMediaCompactTopRow.setAlpha(fClamp02);
                this.mMediaCompactTopRow.setVisibility(fClamp02 <= 0.02f ? 8 : 0);
                if (this.mMediaCompactProgRow != null) {
                    this.mMediaCompactProgRow.setAlpha(fClamp02);
                    this.mMediaCompactProgRow.setVisibility(fClamp02 > 0.02f ? 0 : 8);
                }
                float fClamp03 = clamp01((fClamp01 - 0.1f) / 0.9f);
                this.mMediaExpandedTopWrap.setAlpha(fClamp03);
                if (this.mMediaExpProgRow != null) {
                    this.mMediaExpProgRow.setAlpha(fClamp03);
                }
                if (this.mMediaLikeIv != null) {
                    this.mMediaLikeIv.setAlpha(fClamp03);
                }
                if (this.mMediaShuffleIv != null) {
                    this.mMediaShuffleIv.setAlpha(fClamp03);
                }
                if (this.mMediaVolRow != null) {
                    this.mMediaVolRow.setAlpha(fClamp03);
                }
                if (this.mMediaOutputBtn != null) {
                    this.mMediaOutputBtn.setAlpha(fClamp03);
                }
                int iMax = Math.max(1, Math.round(Math.min(BetterGlobalSearchHook.dp(this.activity, 290.0f), Math.round(Math.max(BetterGlobalSearchHook.dp(this.activity, 360.0f), Math.min(getHeight() - BetterGlobalSearchHook.dp(this.activity, 190.0f), BetterGlobalSearchHook.dp(this.activity, 600.0f))) * 0.48f)) * fClamp01));
                ViewGroup.LayoutParams layoutParams2 = this.mMediaBigArtWrap.getLayoutParams();
                if (layoutParams2 != null && layoutParams2.height != iMax) {
                    layoutParams2.height = iMax;
                    this.mMediaBigArtWrap.setLayoutParams(layoutParams2);
                }
                if (this.mMediaPlayIv != null) {
                    int iRound2 = Math.round(BetterGlobalSearchHook.dp(this.activity, 56.0f) + ((BetterGlobalSearchHook.dp(this.activity, 54.0f) - BetterGlobalSearchHook.dp(this.activity, 56.0f)) * fClamp01));
                    int iRound3 = Math.round(BetterGlobalSearchHook.dp(this.activity, 36.0f) + ((BetterGlobalSearchHook.dp(this.activity, 54.0f) - BetterGlobalSearchHook.dp(this.activity, 36.0f)) * fClamp01));
                    ViewGroup.LayoutParams layoutParams3 = this.mMediaPlayIv.getLayoutParams();
                    if (layoutParams3 != null) {
                        if (layoutParams3.width != iRound2 || layoutParams3.height != iRound3) {
                            layoutParams3.width = iRound2;
                            layoutParams3.height = iRound3;
                            this.mMediaPlayIv.setLayoutParams(layoutParams3);
                            if (this.mMediaPlayIv.getBackground() instanceof GradientDrawable) {
                                ((GradientDrawable) this.mMediaPlayIv.getBackground()).setCornerRadius(iRound3 * 0.5f);
                            }
                        }
                    }
                }
            }
        }

        private void buildLockscreenMediaCard() {
            Context contextCreatePackageContext;
            Drawable drawableBuildMediaOutputWaveIcon;
            this.mediaBox.removeAllViews();
            View view = new View(this.activity);
            this.mMediaHandle = view;
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 2.0f));
            gradientDrawable.setColor(1442840575);
            view.setBackground(gradientDrawable);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 34.0f), BetterGlobalSearchHook.dp(this.activity, 3.5f));
            layoutParams.gravity = 1;
            layoutParams.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 5.0f);
            view.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.47
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    LauncherSearchMorph.this.animateNewsExpand(!LauncherSearchMorph.this.mNewsExpanded);
                }
            });
            this.mediaBox.addView(view, layoutParams);
            this.mMediaExpandedTopWrap = new FrameLayout(this.activity);
            this.mMediaExpandedTopWrap.setVisibility(8);
            this.mMediaBigArtWrap = new FrameLayout(this.activity);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            float fDp = BetterGlobalSearchHook.dp(this.activity, 30.0f);
            gradientDrawable2.setCornerRadii(new float[]{fDp, fDp, fDp, fDp, 0.0f, 0.0f, 0.0f, 0.0f});
            gradientDrawable2.setColor(0);
            this.mMediaBigArtWrap.setBackground(gradientDrawable2);
            this.mMediaBigArtWrap.setClipToOutline(true);
            this.mMediaBigArtIv = new ImageView(this.activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.48
                private final Paint mFadePaint = new Paint(1);
                private int mFadeH = -1;

                {
                    this.mFadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
                }

                @Override // android.widget.ImageView, android.view.View
                protected void onDraw(Canvas canvas) {
                    int width = getWidth();
                    int height = getHeight();
                    if (width <= 0 || height <= 0) {
                        super.onDraw(canvas);
                        return;
                    }
                    if (this.mFadeH != height) {
                        this.mFadeH = height;
                        this.mFadePaint.setShader(new LinearGradient(0.0f, height * 0.56f, 0.0f, height, -1, 16777215, Shader.TileMode.CLAMP));
                    }
                    int iSaveLayer = canvas.saveLayer(0.0f, 0.0f, width, height, null);
                    super.onDraw(canvas);
                    canvas.drawRect(0.0f, 0.54f * height, width, height, this.mFadePaint);
                    canvas.restoreToCount(iSaveLayer);
                }
            };
            this.mMediaBigArtIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Activity activity = this.activity;
            String[] strArr = new String[2];
            strArr[0] = this.isDark ? "ic_oplus_media_panel_cover_default_night" : "ic_oplus_media_panel_cover_default";
            strArr[1] = "ic_oplus_media_panel_cover_default_no_theme";
            Drawable drawableLoadSysUiDrawable = BetterGlobalSearchHook.loadSysUiDrawable(activity, 0, strArr);
            if (drawableLoadSysUiDrawable != null) {
                this.mMediaBigArtIv.setImageDrawable(drawableLoadSysUiDrawable);
            }
            this.mMediaBigArtWrap.addView(this.mMediaBigArtIv, new FrameLayout.LayoutParams(-1, -1));
            View view2 = new View(this.activity);
            view2.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0, 0, 939524096, 1426063360, 0}));
            this.mMediaBigArtWrap.addView(view2, new FrameLayout.LayoutParams(-1, -1));
            View view3 = new View(this.activity);
            GradientDrawable gradientDrawable3 = new GradientDrawable();
            gradientDrawable3.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 2.0f));
            gradientDrawable3.setColor(1728053247);
            view3.setBackground(gradientDrawable3);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 34.0f), BetterGlobalSearchHook.dp(this.activity, 3.5f), 49);
            layoutParams2.topMargin = BetterGlobalSearchHook.dp(this.activity, 10.0f);
            this.mMediaBigArtWrap.addView(view3, layoutParams2);
            this.mMediaBigAppBadgeIv = new ImageView(this.activity);
            this.mMediaBigAppBadgeIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            GradientDrawable gradientDrawable4 = new GradientDrawable();
            gradientDrawable4.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 8.0f));
            gradientDrawable4.setColor(855638016);
            this.mMediaBigAppBadgeIv.setBackground(gradientDrawable4);
            this.mMediaBigAppBadgeIv.setClipToOutline(true);
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 28.0f), BetterGlobalSearchHook.dp(this.activity, 28.0f), 8388661);
            layoutParams3.topMargin = BetterGlobalSearchHook.dp(this.activity, 12.0f);
            layoutParams3.rightMargin = BetterGlobalSearchHook.dp(this.activity, 12.0f);
            this.mMediaBigArtWrap.addView(this.mMediaBigAppBadgeIv, layoutParams3);
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(1);
            FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams(-1, -2, 81);
            layoutParams4.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 14.0f);
            layoutParams4.leftMargin = BetterGlobalSearchHook.dp(this.activity, 16.0f);
            layoutParams4.rightMargin = BetterGlobalSearchHook.dp(this.activity, 16.0f);
            this.mMediaExpTitleTv = new TextView(this.activity);
            this.mMediaExpTitleTv.setText(tr("No media playing", "Музыка не играет"));
            this.mMediaExpTitleTv.setTextSize(2, 23.0f);
            this.mMediaExpTitleTv.setTypeface(Typeface.create("sans-serif-medium", 1));
            this.mMediaExpTitleTv.setTextColor(-1);
            this.mMediaExpTitleTv.setShadowLayer(10.0f, 0.0f, 1.0f, Integer.MIN_VALUE);
            this.mMediaExpTitleTv.setGravity(17);
            this.mMediaExpTitleTv.setSingleLine(true);
            this.mMediaExpTitleTv.setEllipsize(TextUtils.TruncateAt.MARQUEE);
            linearLayout.addView(this.mMediaExpTitleTv, new LinearLayout.LayoutParams(-1, -2));
            this.mMediaExpSubTv = new TextView(this.activity);
            this.mMediaExpSubTv.setText(tr("Tap Play to resume", "Нажмите Play для запуска"));
            this.mMediaExpSubTv.setTextSize(2, 15.0f);
            this.mMediaExpSubTv.setTextColor(-1493172225);
            this.mMediaExpSubTv.setShadowLayer(10.0f, 0.0f, 1.0f, Integer.MIN_VALUE);
            this.mMediaExpSubTv.setGravity(17);
            this.mMediaExpSubTv.setSingleLine(true);
            this.mMediaExpSubTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams5.topMargin = BetterGlobalSearchHook.dp(this.activity, PILL_BLUR_STEP_PX);
            linearLayout.addView(this.mMediaExpSubTv, layoutParams5);
            this.mMediaBigArtWrap.addView(linearLayout, layoutParams4);
            this.mMediaTopGlowOverlay = new View(this.activity);
            this.mMediaTopGlowOverlay.setAlpha(0.0f);
            this.mMediaBigArtWrap.addView(this.mMediaTopGlowOverlay, new FrameLayout.LayoutParams(-1, -1));
            View.OnClickListener onClickListener = new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.49
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.openActiveMediaApp();
                }
            };
            this.mMediaBigArtWrap.setOnClickListener(onClickListener);
            this.mMediaExpandedTopWrap.addView(this.mMediaBigArtWrap, new FrameLayout.LayoutParams(-1, BetterGlobalSearchHook.dp(this.activity, 280.0f)));
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams6.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
            this.mediaBox.addView(this.mMediaExpandedTopWrap, layoutParams6);
            this.mMediaTopSpacer = new View(this.activity);
            this.mMediaTopSpacer.setVisibility(8);
            this.mediaBox.addView(this.mMediaTopSpacer, new LinearLayout.LayoutParams(-1, 0));
            this.mMediaCompactTopRow = new LinearLayout(this.activity);
            this.mMediaCompactTopRow.setOrientation(0);
            this.mMediaCompactTopRow.setGravity(PILL_BLUR_STEPS);
            FrameLayout frameLayout = new FrameLayout(this.activity);
            GradientDrawable gradientDrawable5 = new GradientDrawable();
            gradientDrawable5.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 13.0f));
            gradientDrawable5.setColor(this.isDark ? 721420287 : 436207616);
            frameLayout.setBackground(gradientDrawable5);
            frameLayout.setClipToOutline(true);
            this.mMediaArtIv = new ImageView(this.activity);
            this.mMediaArtIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Activity activity2 = this.activity;
            String[] strArr2 = new String[2];
            strArr2[0] = this.isDark ? "ic_oplus_media_panel_cover_default_night" : "ic_oplus_media_panel_cover_default";
            strArr2[1] = "ic_oplus_media_panel_cover_default_no_theme";
            Drawable drawableLoadSysUiDrawable2 = BetterGlobalSearchHook.loadSysUiDrawable(activity2, 0, strArr2);
            if (drawableLoadSysUiDrawable2 != null) {
                this.mMediaArtIv.setImageDrawable(drawableLoadSysUiDrawable2);
            }
            frameLayout.addView(this.mMediaArtIv, new FrameLayout.LayoutParams(-1, -1));
            this.mMediaCompactTopRow.addView(frameLayout, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 48.0f), BetterGlobalSearchHook.dp(this.activity, 48.0f)));
            LinearLayout linearLayout2 = new LinearLayout(this.activity);
            linearLayout2.setOrientation(1);
            linearLayout2.setGravity(PILL_BLUR_STEPS);
            LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams7.leftMargin = BetterGlobalSearchHook.dp(this.activity, 12.0f);
            layoutParams7.rightMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
            this.mMediaTitleTv = new TextView(this.activity);
            this.mMediaTitleTv.setText(tr("No media playing", "Музыка не играет"));
            this.mMediaTitleTv.setTextSize(2, 14.5f);
            this.mMediaTitleTv.setTypeface(Typeface.create("sans-serif-medium", 0));
            this.mMediaTitleTv.setTextColor(this.colorTextPrimary);
            this.mMediaTitleTv.setMaxLines(1);
            this.mMediaTitleTv.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(this.mMediaTitleTv);
            this.mMediaSubTv = new TextView(this.activity);
            this.mMediaSubTv.setText(tr("Tap Play to resume", "Нажмите Play для запуска"));
            this.mMediaSubTv.setTextSize(2, 12.0f);
            this.mMediaSubTv.setTextColor(this.colorTextSecondary);
            this.mMediaSubTv.setMaxLines(1);
            this.mMediaSubTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams8.topMargin = BetterGlobalSearchHook.dp(this.activity, 2.0f);
            linearLayout2.addView(this.mMediaSubTv, layoutParams8);
            this.mMediaCompactTopRow.addView(linearLayout2, layoutParams7);
            LinearLayout linearLayout3 = new LinearLayout(this.activity);
            linearLayout3.setOrientation(1);
            linearLayout3.setGravity(8388629);
            this.mMediaAppBadgeIv = new ImageView(this.activity);
            this.mMediaAppBadgeIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Drawable drawableLoadSysUiDrawable3 = BetterGlobalSearchHook.loadSysUiDrawable(this.activity, this.colorTextSecondary, "ic_media_display_device", "media_output_icon_wired_connected");
            if (drawableLoadSysUiDrawable3 != null) {
                this.mMediaAppBadgeIv.setImageDrawable(drawableLoadSysUiDrawable3);
            }
            linearLayout3.addView(this.mMediaAppBadgeIv, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 18.0f), BetterGlobalSearchHook.dp(this.activity, 18.0f)));
            this.mMediaCompactTopRow.addView(linearLayout3, new LinearLayout.LayoutParams(-2, -2));
            frameLayout.setOnClickListener(onClickListener);
            linearLayout2.setOnClickListener(onClickListener);
            this.mediaBox.addView(this.mMediaCompactTopRow, new LinearLayout.LayoutParams(-1, -2));
            this.mMediaCompactProgRow = new LinearLayout(this.activity);
            this.mMediaCompactProgRow.setOrientation(0);
            this.mMediaCompactProgRow.setGravity(PILL_BLUR_STEPS);
            LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams9.topMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
            this.mMediaPosTv = new TextView(this.activity);
            this.mMediaPosTv.setText("0:00");
            this.mMediaPosTv.setTextSize(2, 11.0f);
            this.mMediaPosTv.setTextColor(this.colorTextSecondary);
            this.mMediaCompactProgRow.addView(this.mMediaPosTv, new LinearLayout.LayoutParams(-2, -2));
            SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.50
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
                    if (z && LauncherSearchMorph.this.mMediaDurationMs > 0) {
                        String durationMs = LauncherSearchMorph.this.formatDurationMs((LauncherSearchMorph.this.mMediaDurationMs * ((long) i)) / 1000);
                        if (LauncherSearchMorph.this.mMediaPosTv != null) {
                            LauncherSearchMorph.this.mMediaPosTv.setText(durationMs);
                        }
                        if (LauncherSearchMorph.this.mMediaExpPosTv != null) {
                            LauncherSearchMorph.this.mMediaExpPosTv.setText(durationMs);
                        }
                    }
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar) {
                    LauncherSearchMorph.this.mMediaUserSeeking = true;
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar) {
                    LauncherSearchMorph.this.mMediaUserSeeking = false;
                    if (LauncherSearchMorph.this.mMediaDurationMs > 0) {
                        LauncherSearchMorph.this.sendSysUiMediaCmd("seek", (LauncherSearchMorph.this.mMediaDurationMs * ((long) seekBar.getProgress())) / 1000);
                    }
                }
            };
            this.mMediaSeekBar = new SeekBar(this.activity);
            this.mMediaSeekBar.setMax(1000);
            this.mMediaSeekBar.setProgress(0);
            this.mMediaSeekBar.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), 0, BetterGlobalSearchHook.dp(this.activity, 8.0f), 0);
            try {
                this.mMediaSeekBar.getProgressDrawable().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                this.mMediaSeekBar.getThumb().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
            } catch (Throwable th) {
            }
            this.mMediaSeekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
            this.mMediaCompactProgRow.addView(this.mMediaSeekBar, new LinearLayout.LayoutParams(0, BetterGlobalSearchHook.dp(this.activity, 20.0f), 1.0f));
            this.mMediaDurTv = new TextView(this.activity);
            this.mMediaDurTv.setText("0:00");
            this.mMediaDurTv.setTextSize(2, 11.0f);
            this.mMediaDurTv.setTextColor(this.colorTextSecondary);
            this.mMediaCompactProgRow.addView(this.mMediaDurTv, new LinearLayout.LayoutParams(-2, -2));
            this.mediaBox.addView(this.mMediaCompactProgRow, layoutParams9);
            this.mMediaExpProgRow = new LinearLayout(this.activity);
            this.mMediaExpProgRow.setOrientation(1);
            this.mMediaExpProgRow.setVisibility(8);
            LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams10.topMargin = BetterGlobalSearchHook.dp(this.activity, 4.0f);
            layoutParams10.leftMargin = BetterGlobalSearchHook.dp(this.activity, 20.0f);
            layoutParams10.rightMargin = BetterGlobalSearchHook.dp(this.activity, 20.0f);
            this.mMediaExpSeekBar = new SeekBar(this.activity);
            this.mMediaExpSeekBar.setMax(1000);
            this.mMediaExpSeekBar.setProgress(0);
            this.mMediaExpSeekBar.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), 0, BetterGlobalSearchHook.dp(this.activity, 4.0f), 0);
            try {
                this.mMediaExpSeekBar.getProgressDrawable().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                this.mMediaExpSeekBar.getThumb().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
            } catch (Throwable th2) {
            }
            this.mMediaExpSeekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
            this.mMediaExpProgRow.addView(this.mMediaExpSeekBar, new LinearLayout.LayoutParams(-1, BetterGlobalSearchHook.dp(this.activity, 22.0f)));
            LinearLayout linearLayout4 = new LinearLayout(this.activity);
            linearLayout4.setOrientation(0);
            this.mMediaExpPosTv = new TextView(this.activity);
            this.mMediaExpPosTv.setText("0:00");
            this.mMediaExpPosTv.setTextSize(2, 11.5f);
            this.mMediaExpPosTv.setTextColor(this.colorTextSecondary);
            linearLayout4.addView(this.mMediaExpPosTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
            this.mMediaExpDurTv = new TextView(this.activity);
            this.mMediaExpDurTv.setText("0:00");
            this.mMediaExpDurTv.setTextSize(2, 11.5f);
            this.mMediaExpDurTv.setTextColor(this.colorTextSecondary);
            this.mMediaExpDurTv.setGravity(8388613);
            linearLayout4.addView(this.mMediaExpDurTv, new LinearLayout.LayoutParams(-2, -2));
            this.mMediaExpProgRow.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
            this.mediaBox.addView(this.mMediaExpProgRow, layoutParams10);
            LinearLayout linearLayout5 = new LinearLayout(this.activity);
            linearLayout5.setOrientation(0);
            linearLayout5.setGravity(17);
            LinearLayout.LayoutParams layoutParams11 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
            layoutParams11.topMargin = BetterGlobalSearchHook.dp(this.activity, 4.0f);
            this.mMediaPrevIv = buildSysUiMediaButton("ic_oplus_media_panel_action_pre", "ic_oplus_media_panel_action_pre_no_theme", BetterGlobalSearchHook.dp(this.activity, 24.0f), false, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.51
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.triggerMediaAction("prev", 88);
                }
            });
            this.mMediaPlayIv = buildSysUiMediaButton("ic_oplus_media_panel_action_play", "ic_oplus_media_panel_action_play_no_theme", BetterGlobalSearchHook.dp(this.activity, 26.0f), true, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.52
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.triggerMediaAction("play_pause", 85);
                }
            });
            this.mMediaNextIv = buildSysUiMediaButton("ic_oplus_media_panel_action_next", "ic_oplus_media_panel_action_next_no_theme", BetterGlobalSearchHook.dp(this.activity, 24.0f), false, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.53
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.triggerMediaAction("next", 87);
                }
            });
            this.mMediaLikeIv = new ImageView(this.activity);
            this.mMediaLikeIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            this.mMediaLikeIv.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f));
            this.mMediaLikeIv.setImageDrawable(buildControlCenterExtraDrawable(true, -1));
            this.mMediaLikeIv.setVisibility(8);
            this.mMediaLikeIv.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.54
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.dispatchMediaCustomAction(true);
                }
            });
            this.mMediaShuffleIv = new ImageView(this.activity);
            this.mMediaShuffleIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            this.mMediaShuffleIv.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f));
            this.mMediaShuffleIv.setImageDrawable(buildControlCenterExtraDrawable(false, -1));
            this.mMediaShuffleIv.setVisibility(8);
            this.mMediaShuffleIv.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.55
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.dispatchMediaCustomAction(false);
                }
            });
            LinearLayout.LayoutParams layoutParams12 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 40.0f), BetterGlobalSearchHook.dp(this.activity, 38.0f));
            layoutParams12.rightMargin = BetterGlobalSearchHook.dp(this.activity, 12.0f);
            linearLayout5.addView(this.mMediaLikeIv, layoutParams12);
            linearLayout5.addView(this.mMediaPrevIv, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 46.0f), BetterGlobalSearchHook.dp(this.activity, 38.0f)));
            LinearLayout.LayoutParams layoutParams13 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 56.0f), BetterGlobalSearchHook.dp(this.activity, 36.0f));
            layoutParams13.leftMargin = BetterGlobalSearchHook.dp(this.activity, 20.0f);
            layoutParams13.rightMargin = BetterGlobalSearchHook.dp(this.activity, 20.0f);
            linearLayout5.addView(this.mMediaPlayIv, layoutParams13);
            linearLayout5.addView(this.mMediaNextIv, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 46.0f), BetterGlobalSearchHook.dp(this.activity, 38.0f)));
            LinearLayout.LayoutParams layoutParams14 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 40.0f), BetterGlobalSearchHook.dp(this.activity, 38.0f));
            layoutParams14.leftMargin = BetterGlobalSearchHook.dp(this.activity, 12.0f);
            linearLayout5.addView(this.mMediaShuffleIv, layoutParams14);
            this.mediaBox.addView(linearLayout5, layoutParams11);
            this.mMediaVolRow = new LinearLayout(this.activity);
            this.mMediaVolRow.setOrientation(0);
            this.mMediaVolRow.setGravity(PILL_BLUR_STEPS);
            this.mMediaVolRow.setVisibility(8);
            LinearLayout.LayoutParams layoutParams15 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams15.topMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
            layoutParams15.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 10.0f);
            layoutParams15.leftMargin = BetterGlobalSearchHook.dp(this.activity, 22.0f);
            layoutParams15.rightMargin = BetterGlobalSearchHook.dp(this.activity, 22.0f);
            ImageView imageView = new ImageView(this.activity);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Drawable drawableLoadSysUiDrawable4 = BetterGlobalSearchHook.loadSysUiDrawable(this.activity, this.colorTextSecondary, "media_volume_min_icon", "ic_volume_media_mute", "ic_volume_media_low");
            if (drawableLoadSysUiDrawable4 != null) {
                imageView.setImageDrawable(drawableLoadSysUiDrawable4);
            }
            this.mMediaVolRow.addView(imageView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 20.0f), BetterGlobalSearchHook.dp(this.activity, 20.0f)));
            this.mMediaVolSeekBar = new SeekBar(this.activity);
            this.mMediaVolSeekBar.setPadding(BetterGlobalSearchHook.dp(this.activity, 10.0f), 0, BetterGlobalSearchHook.dp(this.activity, 10.0f), 0);
            try {
                this.mMediaVolSeekBar.getProgressDrawable().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                this.mMediaVolSeekBar.getThumb().setColorFilter(-1, PorterDuff.Mode.SRC_IN);
            } catch (Throwable th3) {
            }
            syncMediaVolumeSlider();
            this.mMediaVolSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.56
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
                    if (z) {
                        try {
                            AudioManager audioManager = (AudioManager) LauncherSearchMorph.this.activity.getSystemService("audio");
                            if (audioManager != null) {
                                audioManager.setStreamVolume(3, i, 0);
                            }
                        } catch (Throwable th4) {
                        }
                    }
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar) {
                    LauncherSearchMorph.this.mMediaVolUserSeeking = true;
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar) {
                    LauncherSearchMorph.this.mMediaVolUserSeeking = false;
                }
            });
            this.mMediaVolRow.addView(this.mMediaVolSeekBar, new LinearLayout.LayoutParams(0, BetterGlobalSearchHook.dp(this.activity, 22.0f), 1.0f));
            ImageView imageView2 = new ImageView(this.activity);
            imageView2.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Drawable drawableLoadSysUiDrawable5 = BetterGlobalSearchHook.loadSysUiDrawable(this.activity, this.colorTextSecondary, "media_volume_max_icon", "ic_volume_media", "ic_qs_volume_media");
            if (drawableLoadSysUiDrawable5 != null) {
                imageView2.setImageDrawable(drawableLoadSysUiDrawable5);
            }
            this.mMediaVolRow.addView(imageView2, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 20.0f), BetterGlobalSearchHook.dp(this.activity, 20.0f)));
            this.mediaBox.addView(this.mMediaVolRow, layoutParams15);
            this.mMediaOutputBtn = new LinearLayout(this.activity);
            this.mMediaOutputBtn.setOrientation(0);
            this.mMediaOutputBtn.setGravity(17);
            this.mMediaOutputBtn.setVisibility(8);
            GradientDrawable gradientDrawable6 = new GradientDrawable();
            gradientDrawable6.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 20.0f));
            gradientDrawable6.setColor(587202559);
            this.mMediaOutputBtn.setBackground(gradientDrawable6);
            this.mMediaOutputBtn.setPadding(BetterGlobalSearchHook.dp(this.activity, 18.0f), BetterGlobalSearchHook.dp(this.activity, 9.0f), BetterGlobalSearchHook.dp(this.activity, 18.0f), BetterGlobalSearchHook.dp(this.activity, 9.0f));
            ImageView imageView3 = new ImageView(this.activity);
            imageView3.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Drawable drawableMutate = BetterGlobalSearchHook.sCachedMediaOutputIcon;
            if (drawableMutate == null) {
                try {
                    if (BetterGlobalSearchHook.sSysUiCtx != null) {
                        contextCreatePackageContext = BetterGlobalSearchHook.sSysUiCtx;
                    } else {
                        contextCreatePackageContext = this.activity.createPackageContext("com.android.systemui", 2);
                    }
                    Drawable drawable = contextCreatePackageContext.getResources().getDrawable(2131237104, null);
                    if (drawable != null) {
                        drawableMutate = drawable.mutate();
                        Drawable unused = BetterGlobalSearchHook.sCachedMediaOutputIcon = drawableMutate;
                    }
                } catch (Throwable th4) {
                }
            }
            if (drawableMutate != null) {
                drawableBuildMediaOutputWaveIcon = drawableMutate.getConstantState() != null ? drawableMutate.getConstantState().newDrawable().mutate() : drawableMutate.mutate();
                drawableBuildMediaOutputWaveIcon.setTint(this.colorTextPrimary);
            } else {
                drawableBuildMediaOutputWaveIcon = buildMediaOutputWaveIcon(this.colorTextPrimary);
            }
            imageView3.setImageDrawable(drawableBuildMediaOutputWaveIcon);
            LinearLayout.LayoutParams layoutParams16 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 18.0f), BetterGlobalSearchHook.dp(this.activity, 18.0f));
            layoutParams16.rightMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
            this.mMediaOutputBtn.addView(imageView3, layoutParams16);
            TextView textView = new TextView(this.activity);
            textView.setText(tr("Media output", "Выход мультимедиа"));
            textView.setTextSize(2, 13.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setTextColor(this.colorTextPrimary);
            this.mMediaOutputBtn.addView(textView, new LinearLayout.LayoutParams(-2, -2));
            this.mMediaOutputBtn.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.57
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    LauncherSearchMorph.this.openMediaOutputDialog();
                }
            });
            LinearLayout.LayoutParams layoutParams17 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams17.gravity = 1;
            layoutParams17.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 6.0f);
            this.mediaBox.addView(this.mMediaOutputBtn, layoutParams17);
        }

        private ImageView buildSysUiMediaButton(String str, String str2, int i, boolean z, View.OnClickListener onClickListener) {
            ImageView imageView = new ImageView(this.activity);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int iDp = BetterGlobalSearchHook.dp(this.activity, z ? 5.0f : 6.0f);
            int iDp2 = BetterGlobalSearchHook.dp(this.activity, z ? 12.0f : 10.0f);
            imageView.setPadding(iDp2, iDp, iDp2, iDp);
            Drawable drawableLoadSysUiDrawable = BetterGlobalSearchHook.loadSysUiDrawable(this.activity, -1, str, str2);
            if (drawableLoadSysUiDrawable != null) {
                imageView.setImageDrawable(drawableLoadSysUiDrawable);
            }
            if (z) {
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 18.0f));
                gradientDrawable.setColor(721420287);
                imageView.setBackground(gradientDrawable);
            }
            imageView.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.58
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        view.animate().cancel();
                        view.animate().scaleX(0.86f).scaleY(0.86f).setDuration(90L).start();
                        return false;
                    }
                    if (actionMasked == 1 || actionMasked == 3) {
                        view.animate().cancel();
                        view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200L).setInterpolator(new OvershootInterpolator(2.0f)).start();
                        return false;
                    }
                    return false;
                }
            });
            imageView.setOnClickListener(onClickListener);
            return imageView;
        }

        private static void disableForceDark(View view) {
            if (view != null && Build.VERSION.SDK_INT >= 29) {
                try {
                    View.class.getMethod("setForceDarkAllowed", Boolean.TYPE).invoke(view, false);
                } catch (Throwable th) {
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void applyRemoteMediaState(Intent intent) {
            boolean z;
            boolean booleanExtra;
            if (this.mMediaTitleTv != null && this.mMediaSubTv != null && this.mMediaPlayIv != null) {
                String stringExtra = intent.getStringExtra("pkg");
                String stringExtra2 = intent.getStringExtra("appName");
                String stringExtra3 = intent.getStringExtra("title");
                String stringExtra4 = intent.getStringExtra("artist");
                boolean booleanExtra2 = intent.getBooleanExtra("playing", false);
                long longExtra = intent.getLongExtra("duration", 0L);
                long longExtra2 = intent.getLongExtra("position", 0L);
                byte[] byteArrayExtra = intent.getByteArrayExtra("art");
                int intExtra = intent.getIntExtra("glowColor", 0);
                String str = (stringExtra != null ? stringExtra : "") + "|" + (stringExtra3 != null ? stringExtra3 : "") + "|" + (stringExtra4 != null ? stringExtra4 : "");
                if (!str.equals(this.mLastGlowTrackKey)) {
                    this.mLastGlowTrackKey = str;
                    this.mSysUiMediaGlowColor = intExtra != this.mSysUiMediaGlowColor ? intExtra : 0;
                } else if (intExtra != 0) {
                    this.mSysUiMediaGlowColor = intExtra;
                }
                if (stringExtra == null || stringExtra.isEmpty()) {
                    stringExtra = null;
                }
                this.mActiveMediaPkg = stringExtra;
                this.mMediaDurationMs = Math.max(0L, longExtra);
                if (SystemClock.uptimeMillis() >= this.mMediaPlayOverrideUntilMs) {
                    z = booleanExtra2;
                } else if (booleanExtra2 == this.mMediaLastPlaying) {
                    this.mMediaPlayOverrideUntilMs = 0L;
                    z = booleanExtra2;
                } else {
                    z = this.mMediaLastPlaying;
                }
                if (stringExtra3 != null && !stringExtra3.isEmpty()) {
                    this.mMediaTitleTv.setText(stringExtra3);
                    if (stringExtra4 != null && !stringExtra4.isEmpty()) {
                        this.mMediaSubTv.setText(stringExtra4);
                    } else if (stringExtra2 != null && !stringExtra2.isEmpty()) {
                        this.mMediaSubTv.setText(stringExtra2);
                    } else {
                        this.mMediaSubTv.setText(z ? tr("Playing", "Воспроизводится") : tr("Paused", "Пауза"));
                    }
                } else if (z) {
                    this.mMediaTitleTv.setText(tr("Now Playing", "Сейчас играет"));
                    this.mMediaSubTv.setText((stringExtra2 == null || stringExtra2.isEmpty()) ? tr("Media playback active", "Воспроизведение активно") : stringExtra2);
                } else {
                    this.mMediaTitleTv.setText(tr("No media playing", "Музыка не играет"));
                    this.mMediaSubTv.setText(tr("Tap Play to resume", "Нажмите Play для запуска"));
                }
                if (this.mMediaExpTitleTv != null) {
                    this.mMediaExpTitleTv.setText(this.mMediaTitleTv.getText());
                }
                if (this.mMediaExpSubTv != null) {
                    this.mMediaExpSubTv.setText(this.mMediaSubTv.getText());
                }
                updateMediaPlayIcon(z);
                if (intent.hasExtra("liked") && (booleanExtra = intent.getBooleanExtra("liked", false)) != this.mMediaLiked) {
                    this.mMediaLiked = booleanExtra;
                    updateMediaLikeIcon(booleanExtra);
                }
                if (this.mMediaArtIv != null) {
                    Bitmap bitmapDecodeByteArray = null;
                    if (byteArrayExtra != null && byteArrayExtra.length > 0) {
                        try {
                            bitmapDecodeByteArray = BitmapFactory.decodeByteArray(byteArrayExtra, 0, byteArrayExtra.length);
                        } catch (Throwable th) {
                        }
                    }
                    if (bitmapDecodeByteArray != null) {
                        this.mMediaArtIv.setImageBitmap(bitmapDecodeByteArray);
                        if (this.mMediaBigArtIv != null) {
                            this.mMediaBigArtIv.setImageBitmap(bitmapDecodeByteArray);
                        }
                        applyMediaCoverGlow(bitmapDecodeByteArray);
                    } else {
                        Activity activity = this.activity;
                        String[] strArr = new String[2];
                        strArr[0] = this.isDark ? "ic_oplus_media_panel_cover_default_night" : "ic_oplus_media_panel_cover_default";
                        strArr[1] = "ic_oplus_media_panel_cover_default_no_theme";
                        Drawable drawableLoadSysUiDrawable = BetterGlobalSearchHook.loadSysUiDrawable(activity, 0, strArr);
                        if (drawableLoadSysUiDrawable != null) {
                            this.mMediaArtIv.setImageDrawable(drawableLoadSysUiDrawable);
                            if (this.mMediaBigArtIv != null) {
                                this.mMediaBigArtIv.setImageDrawable(drawableLoadSysUiDrawable);
                            }
                        }
                        if ((!z && (stringExtra3 == null || stringExtra3.isEmpty())) || this.mSysUiMediaGlowColor != 0) {
                            applyMediaCoverGlow(null);
                        }
                    }
                }
                if (this.mMediaAppBadgeIv != null || this.mMediaBigAppBadgeIv != null) {
                    Drawable applicationIcon = null;
                    if (this.mActiveMediaPkg != null) {
                        try {
                            applicationIcon = this.activity.getPackageManager().getApplicationIcon(this.mActiveMediaPkg);
                        } catch (Throwable th2) {
                        }
                    }
                    if (applicationIcon == null) {
                        Drawable drawableLoadSysUiDrawable2 = BetterGlobalSearchHook.loadSysUiDrawable(this.activity, this.colorTextSecondary, "ic_media_display_device", "media_output_icon_wired_connected");
                        if (drawableLoadSysUiDrawable2 != null) {
                            if (this.mMediaAppBadgeIv != null) {
                                this.mMediaAppBadgeIv.setImageDrawable(drawableLoadSysUiDrawable2);
                            }
                            if (this.mMediaBigAppBadgeIv != null) {
                                this.mMediaBigAppBadgeIv.setImageDrawable(drawableLoadSysUiDrawable2);
                            }
                        }
                    } else {
                        if (this.mMediaAppBadgeIv != null) {
                            this.mMediaAppBadgeIv.setImageDrawable(applicationIcon);
                        }
                        if (this.mMediaBigAppBadgeIv != null) {
                            this.mMediaBigAppBadgeIv.setImageDrawable(applicationIcon);
                        }
                    }
                }
                this.mMediaPlaying = z;
                this.mMediaPositionMs = Math.max(0L, longExtra2);
                if (this.mMediaSeekBar != null && !this.mMediaUserSeeking) {
                    if (longExtra > 0) {
                        int iMax = (int) Math.max(0L, Math.min(1000L, (1000 * longExtra2) / longExtra));
                        String durationMs = formatDurationMs(longExtra2);
                        String durationMs2 = formatDurationMs(longExtra);
                        this.mMediaSeekBar.setProgress(iMax);
                        this.mMediaPosTv.setText(durationMs);
                        this.mMediaDurTv.setText(durationMs2);
                        if (this.mMediaExpSeekBar != null) {
                            this.mMediaExpSeekBar.setProgress(iMax);
                        }
                        if (this.mMediaExpPosTv != null) {
                            this.mMediaExpPosTv.setText(durationMs);
                        }
                        if (this.mMediaExpDurTv != null) {
                            this.mMediaExpDurTv.setText(durationMs2);
                        }
                    } else {
                        this.mMediaSeekBar.setProgress(0);
                        this.mMediaPosTv.setText("0:00");
                        this.mMediaDurTv.setText("0:00");
                        if (this.mMediaExpSeekBar != null) {
                            this.mMediaExpSeekBar.setProgress(0);
                        }
                        if (this.mMediaExpPosTv != null) {
                            this.mMediaExpPosTv.setText("0:00");
                        }
                        if (this.mMediaExpDurTv != null) {
                            this.mMediaExpDurTv.setText("0:00");
                        }
                    }
                }
                scheduleMediaTick();
            }
        }

        private void scheduleMediaTick() {
            removeCallbacks(this.mMediaTickRunnable);
            if (!this.closing && isAttachedToWindow() && this.mMediaPlaying && this.mMediaDurationMs > 0) {
                postDelayed(this.mMediaTickRunnable, 1000L);
            }
        }

        /* JADX WARN: Multi-variable type inference failed */
        private void startMediaAvd(Drawable drawable) {
            if (drawable instanceof Animatable) {
                try {
                    ((Animatable) drawable).start();
                } catch (Throwable th) {
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateMediaPlayIcon(boolean z) {
            if (this.mMediaPlayIv != null) {
                boolean z2 = this.mMediaPlayInit && this.mMediaLastPlaying != z;
                this.mMediaPlayInit = true;
                this.mMediaLastPlaying = z;
                Drawable drawableLoadSysUiDrawable = z ? BetterGlobalSearchHook.loadSysUiDrawable(this.activity, -1, "ic_oplus_media_panel_action_pause", "ic_oplus_media_panel_action_pause_no_theme") : BetterGlobalSearchHook.loadSysUiDrawable(this.activity, -1, "ic_oplus_media_panel_action_play", "ic_oplus_media_panel_action_play_no_theme");
                if (drawableLoadSysUiDrawable != null) {
                    this.mMediaPlayIv.setImageDrawable(drawableLoadSysUiDrawable);
                }
                if (z2) {
                    this.mMediaPlayIv.animate().cancel();
                    this.mMediaPlayIv.setScaleX(0.78f);
                    this.mMediaPlayIv.setScaleY(0.78f);
                    this.mMediaPlayIv.setAlpha(0.65f);
                    this.mMediaPlayIv.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(240L).setInterpolator(new OvershootInterpolator(1.8f)).start();
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void refreshLocalMediaFallback() {
            if (this.mMediaTitleTv != null && this.mMediaSubTv != null) {
                BetterGlobalSearchHook.sMediaSearchExec.execute(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.60
                    @Override // java.lang.Runnable
                    public void run() {
                        MediaController mediaController;
                        MediaController mediaController2;
                        List<MediaController> activeSessions;
                        boolean z = true;
                        if (!LauncherSearchMorph.this.closing) {
                            try {
                                MediaSessionManager mediaSessionManager = (MediaSessionManager) LauncherSearchMorph.this.activity.getSystemService("media_session");
                                if (mediaSessionManager == null || (activeSessions = mediaSessionManager.getActiveSessions(new ComponentName(LauncherSearchMorph.this.activity.getPackageName(), "com.android.launcher3.notification.NotificationListener"))) == null || activeSessions.isEmpty()) {
                                    mediaController2 = null;
                                } else {
                                    Iterator<MediaController> it = activeSessions.iterator();
                                    while (true) {
                                        if (!it.hasNext()) {
                                            mediaController = null;
                                            break;
                                        }
                                        MediaController next = it.next();
                                        PlaybackState playbackState = next.getPlaybackState();
                                        if (playbackState != null && playbackState.getState() == 3) {
                                            mediaController = next;
                                            break;
                                        }
                                    }
                                    if (mediaController == null) {
                                        try {
                                            mediaController2 = activeSessions.get(0);
                                        } catch (Throwable th) {
                                            mediaController2 = mediaController;
                                        }
                                    } else {
                                        mediaController2 = mediaController;
                                    }
                                }
                            } catch (Throwable th2) {
                                mediaController = null;
                                mediaController2 = null;
                            }
                            if (mediaController2 == null) {
                                try {
                                    AudioManager audioManager = (AudioManager) LauncherSearchMorph.this.activity.getSystemService("audio");
                                    if (audioManager == null || !audioManager.isMusicActive()) {
                                        z = false;
                                    }
                                } catch (Throwable th3) {
                                    z = false;
                                }
                                final boolean finalZ = z;
                                LauncherSearchMorph.this.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.60.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (!LauncherSearchMorph.this.closing && !LauncherSearchMorph.this.mHasRemoteMediaState) {
                                            boolean z2 = finalZ;
                                            if (SystemClock.uptimeMillis() < LauncherSearchMorph.this.mMediaPlayOverrideUntilMs) {
                                                z2 = LauncherSearchMorph.this.mMediaLastPlaying;
                                            }
                                            LauncherSearchMorph.this.updateMediaPlayIcon(z2);
                                        }
                                    }
                                });
                                return;
                            }
                            final String packageName = mediaController2.getPackageName();
                            PlaybackState playbackState2 = mediaController2.getPlaybackState();
                            z = playbackState2 != null && playbackState2.getState() == 3;
                            MediaMetadata metadata = mediaController2.getMetadata();
                            final String string = metadata != null ? metadata.getString("android.media.metadata.TITLE") : null;
                            final String string2 = metadata != null ? metadata.getString("android.media.metadata.ARTIST") : null;
                            final long j = metadata != null ? metadata.getLong("android.media.metadata.DURATION") : 0L;
                            final long position = playbackState2 != null ? playbackState2.getPosition() : 0L;
                            Bitmap bitmapTmp = metadata != null ? metadata.getBitmap("android.media.metadata.ALBUM_ART") : null;
                            if (bitmapTmp == null && metadata != null) {
                                bitmapTmp = metadata.getBitmap("android.media.metadata.ART");
                            }
                            final Bitmap bitmap = bitmapTmp;
                            final boolean finalZ2 = z;
                            LauncherSearchMorph.this.post(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.60.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    String strTr;
                                    if (!LauncherSearchMorph.this.closing && !LauncherSearchMorph.this.mHasRemoteMediaState && LauncherSearchMorph.this.mMediaTitleTv != null) {
                                        LauncherSearchMorph.this.mActiveMediaPkg = packageName;
                                        boolean z2 = finalZ2;
                                        if (SystemClock.uptimeMillis() < LauncherSearchMorph.this.mMediaPlayOverrideUntilMs) {
                                            if (z2 == LauncherSearchMorph.this.mMediaLastPlaying) {
                                                LauncherSearchMorph.this.mMediaPlayOverrideUntilMs = 0L;
                                            } else {
                                                z2 = LauncherSearchMorph.this.mMediaLastPlaying;
                                            }
                                        }
                                        LauncherSearchMorph.this.mMediaDurationMs = Math.max(0L, j);
                                        if (string != null && !string.isEmpty()) {
                                            LauncherSearchMorph.this.mMediaTitleTv.setText(string);
                                            TextView textView = LauncherSearchMorph.this.mMediaSubTv;
                                            if (string2 == null || string2.isEmpty()) {
                                                strTr = z2 ? LauncherSearchMorph.this.tr("Playing", "Воспроизводится") : LauncherSearchMorph.this.tr("Paused", "Пауза");
                                            } else {
                                                strTr = string2;
                                            }
                                            textView.setText(strTr);
                                            if (LauncherSearchMorph.this.mMediaExpTitleTv != null) {
                                                LauncherSearchMorph.this.mMediaExpTitleTv.setText(LauncherSearchMorph.this.mMediaTitleTv.getText());
                                            }
                                            if (LauncherSearchMorph.this.mMediaExpSubTv != null) {
                                                LauncherSearchMorph.this.mMediaExpSubTv.setText(LauncherSearchMorph.this.mMediaSubTv.getText());
                                            }
                                        }
                                        LauncherSearchMorph.this.updateMediaPlayIcon(z2);
                                        if (bitmap != null) {
                                            if (LauncherSearchMorph.this.mMediaArtIv != null) {
                                                LauncherSearchMorph.this.mMediaArtIv.setImageBitmap(bitmap);
                                            }
                                            if (LauncherSearchMorph.this.mMediaBigArtIv != null) {
                                                LauncherSearchMorph.this.mMediaBigArtIv.setImageBitmap(bitmap);
                                            }
                                            LauncherSearchMorph.this.applyMediaCoverGlow(bitmap);
                                        }
                                        if (j > 0 && LauncherSearchMorph.this.mMediaSeekBar != null && !LauncherSearchMorph.this.mMediaUserSeeking) {
                                            int iMax = (int) Math.max(0L, Math.min(1000L, (position * 1000) / j));
                                            String durationMs = LauncherSearchMorph.this.formatDurationMs(position);
                                            String durationMs2 = LauncherSearchMorph.this.formatDurationMs(j);
                                            LauncherSearchMorph.this.mMediaSeekBar.setProgress(iMax);
                                            LauncherSearchMorph.this.mMediaPosTv.setText(durationMs);
                                            LauncherSearchMorph.this.mMediaDurTv.setText(durationMs2);
                                            if (LauncherSearchMorph.this.mMediaExpSeekBar != null) {
                                                LauncherSearchMorph.this.mMediaExpSeekBar.setProgress(iMax);
                                            }
                                            if (LauncherSearchMorph.this.mMediaExpPosTv != null) {
                                                LauncherSearchMorph.this.mMediaExpPosTv.setText(durationMs);
                                            }
                                            if (LauncherSearchMorph.this.mMediaExpDurTv != null) {
                                                LauncherSearchMorph.this.mMediaExpDurTv.setText(durationMs2);
                                            }
                                        }
                                    }
                                }
                            });
                        }
                    }
                });
            }
        }

        private void animateSkipIcon(final ImageView imageView, boolean z) {
            if (imageView != null) {
                float fDp = BetterGlobalSearchHook.dp(this.activity, z ? 8.0f : -8.0f);
                imageView.animate().cancel();
                applyViewBlur(imageView, 2.5f);
                imageView.animate().translationX(fDp).scaleX(0.9f).scaleY(0.9f).setDuration(110L).setInterpolator(new DecelerateInterpolator(1.5f)).withEndAction(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.61
                    @Override // java.lang.Runnable
                    public void run() {
                        LauncherSearchMorph.this.applyViewBlur(imageView, 0.0f);
                        imageView.animate().translationX(0.0f).scaleX(1.0f).scaleY(1.0f).setDuration(260L).setInterpolator(new OvershootInterpolator(2.2f)).start();
                    }
                }).start();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void triggerMediaAction(String str, int i) {
            if ("prev".equals(str)) {
                animateSkipIcon(this.mMediaPrevIv, false);
                if (this.mMediaLastPlaying) {
                    this.mMediaPlayOverrideUntilMs = SystemClock.uptimeMillis() + 700;
                }
            } else if ("next".equals(str)) {
                animateSkipIcon(this.mMediaNextIv, true);
                if (this.mMediaLastPlaying) {
                    this.mMediaPlayOverrideUntilMs = SystemClock.uptimeMillis() + 700;
                }
            } else if ("play_pause".equals(str)) {
                boolean z = this.mMediaLastPlaying ? false : true;
                this.mMediaPlayOverrideUntilMs = SystemClock.uptimeMillis() + 650;
                this.mMediaPlaying = z;
                updateMediaPlayIcon(z);
            }
            sendSysUiMediaCmd(str, -1L);
            if (!this.mHasRemoteMediaState) {
                try {
                    AudioManager audioManager = (AudioManager) this.activity.getSystemService("audio");
                    if (audioManager != null) {
                        long jUptimeMillis = SystemClock.uptimeMillis();
                        audioManager.dispatchMediaKeyEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, 0, i, 0));
                        audioManager.dispatchMediaKeyEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, 1, i, 0));
                    }
                } catch (Throwable th) {
                }
                postDelayed(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.62
                    @Override // java.lang.Runnable
                    public void run() {
                        LauncherSearchMorph.this.refreshLocalMediaFallback();
                    }
                }, 260L);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String formatDurationMs(long j) {
            long jMax = Math.max(0L, j / 1000);
            return String.format(Locale.US, "%d:%02d", Long.valueOf(jMax / 60), Long.valueOf(jMax % 60));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openActiveMediaApp() {
            Intent launchIntentForPackage;
            try {
                if (this.mActiveMediaPkg != null && !this.mActiveMediaPkg.isEmpty() && (launchIntentForPackage = this.activity.getPackageManager().getLaunchIntentForPackage(this.mActiveMediaPkg)) != null) {
                    launchIntentForPackage.addFlags(268435456);
                    this.activity.startActivity(launchIntentForPackage);
                    collapse();
                } else {
                    Intent intent = new Intent("android.intent.action.MAIN");
                    intent.addCategory("android.intent.category.APP_MUSIC");
                    intent.addFlags(268435456);
                    this.activity.startActivity(intent);
                    collapse();
                }
            } catch (Throwable th) {
            }
        }

        private void populateAppSuggestionsCard(LinearLayout linearLayout, int i) {
            if (linearLayout != null) {
                int i2 = i * 5;
                List<AppItem> list = BetterGlobalSearchHook.sCachedApps;
                if (list != null && !list.isEmpty()) {
                    LinearLayout linearLayout2 = new LinearLayout(this.activity);
                    linearLayout2.setOrientation(1);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                    layoutParams.topMargin = BetterGlobalSearchHook.dp(this.activity, 2.0f);
                    TextView textView = new TextView(this.activity);
                    textView.setText(tr("App suggestions", "Рекомендации"));
                    textView.setTextSize(2, 12.5f);
                    textView.setTypeface(Typeface.create("sans-serif-medium", 0));
                    textView.setTextColor(this.colorTextSecondary);
                    textView.setPadding(BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 5.0f));
                    linearLayout2.addView(textView, new LinearLayout.LayoutParams(-1, -2));
                    LinearLayout linearLayout3 = new LinearLayout(this.activity);
                    linearLayout3.setOrientation(1);
                    linearLayout3.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f));
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 21.0f));
                    gradientDrawable.setColor(this.colorCardBg);
                    linearLayout3.setBackground(gradientDrawable);
                    ArrayList arrayList = new ArrayList(i2);
                    List list2 = BetterGlobalSearchHook.sCachedSuggestedApps;
                    if (list2 != null && !list2.isEmpty()) {
                        int i3 = 0;
                        while (true) {
                            int i4 = i3;
                            if (i4 >= list2.size() || arrayList.size() >= i2) {
                                break;
                            }
                            AppItem appItem = (AppItem) list2.get(i4);
                            if (appItem != null) {
                                arrayList.add(appItem);
                            }
                            i3 = i4 + 1;
                        }
                    } else {
                        for (AppItem appItem2 : list) {
                            if (arrayList.size() >= i2) {
                                break;
                            }
                            if (appItem2 != null && appItem2.packageName != null && !"com.android.launcher".equals(appItem2.packageName)) {
                                arrayList.add(appItem2);
                            }
                        }
                    }
                    int iDp = BetterGlobalSearchHook.dp(this.activity, 40.0f);
                    int i5 = 0;
                    while (true) {
                        int i6 = i5;
                        if (i6 < i) {
                            LinearLayout linearLayout4 = new LinearLayout(this.activity);
                            linearLayout4.setOrientation(0);
                            linearLayout4.setGravity(PILL_BLUR_STEPS);
                            for (int i7 = 0; i7 < 5; i7++) {
                                int i8 = (i6 * 5) + i7;
                                if (i8 >= arrayList.size()) {
                                    linearLayout4.addView(new View(this.activity), new LinearLayout.LayoutParams(0, 1, 1.0f));
                                } else {
                                    final AppItem appItem3 = (AppItem) arrayList.get(i8);
                                    LinearLayout linearLayout5 = new LinearLayout(this.activity);
                                    linearLayout5.setOrientation(1);
                                    linearLayout5.setGravity(1);
                                    linearLayout5.setPadding(BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 1.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 1.0f));
                                    ImageView imageView = new ImageView(this.activity);
                                    imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                    if (appItem3.icon != null) {
                                        imageView.setImageDrawable(appItem3.icon);
                                    }
                                    linearLayout5.addView(imageView, new LinearLayout.LayoutParams(iDp, iDp));
                                    TextView textView2 = new TextView(this.activity);
                                    textView2.setText(appItem3.label);
                                    textView2.setTextSize(2, 10.5f);
                                    textView2.setTextColor(this.colorTextPrimary);
                                    textView2.setGravity(17);
                                    textView2.setSingleLine(true);
                                    textView2.setEllipsize(TextUtils.TruncateAt.END);
                                    LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                                    layoutParams2.topMargin = BetterGlobalSearchHook.dp(this.activity, PILL_BLUR_STEP_PX);
                                    linearLayout5.addView(textView2, layoutParams2);
                                    linearLayout5.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.63
                                        @Override // android.view.View.OnTouchListener
                                        public boolean onTouch(View view, MotionEvent motionEvent) {
                                            int actionMasked = motionEvent.getActionMasked();
                                            if (actionMasked == 0) {
                                                view.animate().cancel();
                                                view.animate().scaleX(0.88f).scaleY(0.88f).setDuration(90L).start();
                                                return false;
                                            }
                                            if (actionMasked == 1 || actionMasked == 3) {
                                                view.animate().cancel();
                                                view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(new OvershootInterpolator(2.0f)).start();
                                                return false;
                                            }
                                            return false;
                                        }
                                    });
                                    linearLayout5.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.64
                                        @Override // android.view.View.OnClickListener
                                        public void onClick(View view) {
                                            LauncherSearchMorph.this.launchApp(appItem3);
                                        }
                                    });
                                    linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(0, -2, 1.0f));
                                }
                            }
                            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
                            if (i6 > 0) {
                                layoutParams3.topMargin = BetterGlobalSearchHook.dp(this.activity, 6.0f);
                            }
                            linearLayout3.addView(linearLayout4, layoutParams3);
                            i5 = i6 + 1;
                        } else {
                            linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
                            linearLayout.addView(linearLayout2, layoutParams);
                            return;
                        }
                    }
                }
            }
        }

        private void addRecentAppsSection(LinearLayout linearLayout) {
            List<AppItem> recentAppItems = getRecentAppItems(4);
            if (!recentAppItems.isEmpty()) {
                linearLayout.addView(buildSectionHeader(tr("Recent Apps", "Недавние приложения")));
                View viewBuildAppTileRow = buildAppTileRow(recentAppItems, false);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 10.0f);
                linearLayout.addView(viewBuildAppTileRow, layoutParams);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public TextView buildSectionHeader(String str) {
            TextView textView = new TextView(this.activity);
            textView.setText(str);
            textView.setTextSize(2, 12.5f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setTextColor(this.colorTextSecondary);
            textView.setPadding(BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
            return textView;
        }

        private void attachPillPullPhysics(View view) {
            if (view != null) {
                view.setOnTouchListener(new View.OnTouchListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.65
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
                                view2.animate().scaleX(0.955f).scaleY(0.955f).setDuration(175L).setInterpolator(new DecelerateInterpolator(1.8f)).start();
                                return false;
                            case 1:
                            case 3:
                                view2.animate().cancel();
                                view2.animate().scaleX(1.0f).scaleY(1.0f).translationX(0.0f).translationY(0.0f).setDuration(720L).setInterpolator(new TimeInterpolator() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.65.1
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
                                float fDp = BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 96.0f);
                                float fAbs = Math.abs(softCurve(rawX, 0.088f, fDp));
                                float fAbs2 = Math.abs(softCurve(rawY, 0.088f, fDp));
                                float fSoftCurve = softCurve(rawX, BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 5.5f), fDp);
                                float fSoftCurve2 = softCurve(rawY, BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 5.5f), fDp);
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
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void refreshResults() {
            boolean z;
            boolean z2;
            LinearLayout.LayoutParams layoutParams;
            View view;
            if (this.resList != null) {
                this.resList.removeAllViews();
                int iIncrementAndGet = this.mMediaSearchSeq.incrementAndGet();
                final String strTrim = this.input.getText().toString().trim();
                final String lowerCase = strTrim.toLowerCase(Locale.ROOT);
                if (lowerCase.isEmpty()) {
                    List<String> listLoadList = loadList(BetterGlobalSearchHook.KEY_HISTORY);
                    LinearLayout linearLayout = new LinearLayout(this.activity);
                    linearLayout.setOrientation(0);
                    linearLayout.setGravity(PILL_BLUR_STEPS);
                    linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
                    TextView textView = new TextView(this.activity);
                    textView.setText(tr("Search History", "История поиска"));
                    textView.setTextSize(2, 12.5f);
                    textView.setTypeface(Typeface.create("sans-serif-medium", 0));
                    textView.setTextColor(this.colorTextSecondary);
                    linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    if (!listLoadList.isEmpty()) {
                        Drawable drawable = null;
                        try {
                            Context contextCreatePackageContext = this.activity.createPackageContext("dev.openklimt", 2);
                            int identifier = contextCreatePackageContext.getResources().getIdentifier("ic_coloros_search_history_delete", "drawable", "dev.openklimt");
                            if (identifier != 0) {
                                drawable = contextCreatePackageContext.getResources().getDrawable(identifier, contextCreatePackageContext.getTheme());
                            }
                        } catch (Throwable th) {
                        }
                        if (drawable != null) {
                            ImageView imageView = new ImageView(this.activity);
                            imageView.setImageDrawable(drawable);
                            imageView.setColorFilter(this.colorTextSecondary, PorterDuff.Mode.SRC_IN);
                            imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                            imageView.setPadding(BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
                            layoutParams = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 32.0f), BetterGlobalSearchHook.dp(this.activity, 32.0f));
                            view = imageView;
                        } else {
                            TextView textView2 = new TextView(this.activity);
                            textView2.setText("✕");
                            textView2.setTextSize(2, 13.0f);
                            textView2.setTextColor(this.colorTextSecondary);
                            textView2.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f));
                            layoutParams = new LinearLayout.LayoutParams(-2, -2);
                            view = textView2;
                        }
                        attachPillPullPhysics(view);
                        view.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.66
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view2) {
                                View viewFindViewWithTag;
                                long jMin;
                                View viewFindViewWithTag2;
                                try {
                                    view2.performHapticFeedback(4, 1);
                                } catch (Throwable th2) {
                                }
                                view2.setEnabled(false);
                                view2.animate().alpha(0.0f).scaleX(0.72f).scaleY(0.72f).setDuration(180L).start();
                                if (LauncherSearchMorph.this.resList != null) {
                                    viewFindViewWithTag = LauncherSearchMorph.this.resList.findViewWithTag("history_flow");
                                } else {
                                    viewFindViewWithTag = null;
                                }
                                if (viewFindViewWithTag instanceof ViewGroup) {
                                    ViewGroup viewGroup = (ViewGroup) viewFindViewWithTag;
                                    int childCount = viewGroup.getChildCount();
                                    for (int i = 0; i < childCount; i++) {
                                        viewGroup.getChildAt(i).animate().alpha(0.0f).scaleX(0.78f).scaleY(0.78f).translationY(-BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 6.0f)).setStartDelay(((long) i) * 18).setDuration(190L).setInterpolator(new AccelerateInterpolator(1.3f)).start();
                                    }
                                    jMin = 200 + (((long) Math.min(childCount, BetterGlobalSearchHook.MAX_RECENT_APPS)) * 18);
                                } else {
                                    jMin = 180;
                                }
                                if (LauncherSearchMorph.this.resList != null) {
                                    viewFindViewWithTag2 = LauncherSearchMorph.this.resList.findViewWithTag("quick_fill_wrap");
                                } else {
                                    viewFindViewWithTag2 = null;
                                }
                                if (viewFindViewWithTag2 != null) {
                                    viewFindViewWithTag2.animate().alpha(0.0f).scaleX(0.95f).scaleY(0.95f).setDuration(180L).setInterpolator(new AccelerateInterpolator(1.2f)).start();
                                }
                                if (LauncherSearchMorph.this.resList != null) {
                                    LauncherSearchMorph.this.resList.postDelayed(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.66.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            LauncherSearchMorph.this.mJustClearedHistory = true;
                                            LauncherSearchMorph.this.getLauncherSearchPrefs().edit().remove(BetterGlobalSearchHook.KEY_HISTORY).apply();
                                            LauncherSearchMorph.this.refreshResults();
                                            LauncherSearchMorph.this.mJustClearedHistory = false;
                                        }
                                    }, jMin);
                                } else {
                                    LauncherSearchMorph.this.getLauncherSearchPrefs().edit().remove(BetterGlobalSearchHook.KEY_HISTORY).apply();
                                    LauncherSearchMorph.this.refreshResults();
                                }
                            }
                        });
                        linearLayout.addView(view, layoutParams);
                    }
                    this.resList.addView(linearLayout);
                    if (listLoadList.isEmpty()) {
                        LinearLayout linearLayout2 = new LinearLayout(this.activity);
                        linearLayout2.setOrientation(1);
                        linearLayout2.setGravity(17);
                        linearLayout2.setPadding(BetterGlobalSearchHook.dp(this.activity, 16.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 16.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f));
                        View view2 = new View(this.activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.67
                            @Override // android.view.View
                            protected void onDraw(Canvas canvas) {
                                Paint paint = new Paint(1);
                                paint.setStyle(Paint.Style.STROKE);
                                paint.setStrokeCap(Paint.Cap.ROUND);
                                paint.setStrokeWidth(BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 2.4f));
                                paint.setColor(LauncherSearchMorph.this.colorTextSecondary);
                                paint.setAlpha(150);
                                float fMin = Math.min(getWidth(), getHeight());
                                canvas.drawCircle(fMin * 0.43f, 0.43f * fMin, 0.28f * fMin, paint);
                                canvas.drawLine(fMin * 0.64f, fMin * 0.64f, fMin * 0.86f, fMin * 0.86f, paint);
                            }
                        };
                        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 36.0f), BetterGlobalSearchHook.dp(this.activity, 36.0f));
                        layoutParams2.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
                        linearLayout2.addView(view2, layoutParams2);
                        TextView textView3 = new TextView(this.activity);
                        textView3.setText(tr("No search history yet", "История поиска пуста"));
                        textView3.setTextSize(2, 14.0f);
                        textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
                        textView3.setTextColor(this.colorTextPrimary);
                        textView3.setGravity(17);
                        linearLayout2.addView(textView3);
                        TextView textView4 = new TextView(this.activity);
                        textView4.setText(tr("Search apps, files, music, settings & the web", "Поиск приложений, файлов, музыки, настроек и веба"));
                        textView4.setTextSize(2, 11.5f);
                        textView4.setTextColor(this.colorTextSecondary);
                        textView4.setGravity(17);
                        textView4.setPadding(BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, PILL_BLUR_STEP_PX), BetterGlobalSearchHook.dp(this.activity, 12.0f), 0);
                        linearLayout2.addView(textView4);
                        this.resList.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
                        if (this.mJustClearedHistory) {
                            linearLayout2.setAlpha(0.0f);
                            linearLayout2.setScaleX(0.94f);
                            linearLayout2.setScaleY(0.94f);
                            linearLayout2.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(240L).setInterpolator(new DecelerateInterpolator(1.6f)).start();
                        }
                    } else {
                        final float scaledTouchSlop = ViewConfiguration.get(this.activity).getScaledTouchSlop();
                        final float fDp = BetterGlobalSearchHook.dp(this.activity, 64.0f);
                        final float fDp2 = BetterGlobalSearchHook.dp(this.activity, 110.0f);
                        final float fDp3 = BetterGlobalSearchHook.dp(this.activity, 30.0f);
                        final float fDp4 = BetterGlobalSearchHook.dp(this.activity, 900.0f);
                        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this.activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.68
                            private ValueAnimator mBounceAnim;
                            private float mDownX;
                            private float mDownY;
                            private float mLastX;
                            private float mOverPull = 0.0f;
                            private int mOverDir = 0;
                            private boolean mIsOverDragging = false;
                            private float mLastFlingVel = 0.0f;
                            private long mFlingStartMs = 0;
                            private boolean mFlingBounceArmed = false;

                            private int getMaxScrollX() {
                                if (getChildCount() == 0) {
                                    return 0;
                                }
                                return Math.max(0, getChildAt(0).getWidth() - ((getWidth() - getPaddingLeft()) - getPaddingRight()));
                            }

                            private float softCurve(float f, float f2, float f3) {
                                if (f2 <= 0.0f || f == 0.0f) {
                                    return 0.0f;
                                }
                                float fAbs = Math.abs(f);
                                float f4 = (fAbs / (fAbs + f3)) * f2;
                                return f <= 0.0f ? -f4 : f4;
                            }

                            /* JADX INFO: Access modifiers changed from: private */
                            public void setContentTx(float f) {
                                if (getChildCount() > 0) {
                                    getChildAt(0).setTranslationX(f);
                                }
                            }

                            private float getContentTx() {
                                if (getChildCount() > 0) {
                                    return getChildAt(0).getTranslationX();
                                }
                                return 0.0f;
                            }

                            private void cancelBounceAnim() {
                                if (this.mBounceAnim != null) {
                                    this.mBounceAnim.cancel();
                                    this.mBounceAnim = null;
                                }
                            }

                            private void animateSpringBack() {
                                cancelBounceAnim();
                                final float contentTx = getContentTx();
                                if (Math.abs(contentTx) < 0.5f) {
                                    setContentTx(0.0f);
                                    return;
                                }
                                this.mBounceAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
                                this.mBounceAnim.setDuration(520L);
                                this.mBounceAnim.setInterpolator(LauncherSearchMorph.createSmoothSpringInterpolator(6.0f, 4.4f));
                                this.mBounceAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.68.1
                                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                                    public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                        setContentTx((1.0f - ((Float) valueAnimator.getAnimatedValue()).floatValue()) * contentTx);
                                    }
                                });
                                this.mBounceAnim.start();
                            }

                            private void animateFlingBounce(final float f) {
                                cancelBounceAnim();
                                if (Math.abs(f) >= 1.0f) {
                                    this.mBounceAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
                                    this.mBounceAnim.setDuration(520L);
                                    this.mBounceAnim.setInterpolator(new LinearInterpolator());
                                    this.mBounceAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.68.2
                                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                                        public void onAnimationUpdate(ValueAnimator valueAnimator) {
                                            float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                                            if (fFloatValue >= 1.0f) {
                                                setContentTx(0.0f);
                                                return;
                                            }
                                            double d = ((double) fFloatValue) * 0.52d;
                                            setContentTx((float) ((fFloatValue > 0.85f ? 1.0d - ((((double) fFloatValue) - 0.85d) / 0.15d) : 1.0d) * ((Math.sin(d * (Math.sqrt(1.0d - (0.62d * 0.62d)) * 10.5d)) * Math.exp((10.5d * (-0.62d)) * d)) / 0.384d) * ((double) f)));
                                        }
                                    });
                                    this.mBounceAnim.start();
                                }
                            }

                            @Override // android.widget.HorizontalScrollView
                            public void fling(int i) {
                                this.mLastFlingVel = i;
                                this.mFlingStartMs = SystemClock.uptimeMillis();
                                this.mFlingBounceArmed = true;
                                super.fling(i);
                            }

                            @Override // android.widget.HorizontalScrollView, android.view.View
                            protected void onOverScrolled(int i, int i2, boolean z3, boolean z4) {
                                super.onOverScrolled(i, i2, z3, z4);
                                if (z3 && this.mFlingBounceArmed && !this.mIsOverDragging) {
                                    this.mFlingBounceArmed = false;
                                    float fExp = this.mLastFlingVel * ((float) Math.exp((-2.3d) * ((double) Math.max(0.0f, (SystemClock.uptimeMillis() - this.mFlingStartMs) / 1000.0f))));
                                    if (Math.abs(fExp) > 200.0f) {
                                        float fAbs = Math.abs(fExp);
                                        float f = (fAbs / (fDp4 + fAbs)) * fDp3;
                                        if (fExp > 0.0f) {
                                            f = -f;
                                        }
                                        animateFlingBounce(f);
                                    }
                                }
                            }

                            @Override // android.widget.HorizontalScrollView, android.view.ViewGroup
                            public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
                                int actionMasked = motionEvent.getActionMasked();
                                if (actionMasked == 0) {
                                    cancelBounceAnim();
                                    this.mDownX = motionEvent.getX();
                                    this.mDownY = motionEvent.getY();
                                    this.mLastX = this.mDownX;
                                    this.mOverPull = 0.0f;
                                    this.mOverDir = 0;
                                    this.mIsOverDragging = false;
                                    this.mFlingBounceArmed = false;
                                } else if (actionMasked == 2) {
                                    float x = motionEvent.getX() - this.mDownX;
                                    float y = motionEvent.getY() - this.mDownY;
                                    if (Math.abs(x) > scaledTouchSlop && Math.abs(x) > Math.abs(y) * 1.1f) {
                                        if (getParent() != null) {
                                            getParent().requestDisallowInterceptTouchEvent(true);
                                        }
                                        int maxScrollX = getMaxScrollX();
                                        int scrollX = getScrollX();
                                        if ((scrollX <= 0 && x > 0.0f) || (scrollX >= maxScrollX && x < 0.0f)) {
                                            this.mIsOverDragging = true;
                                            this.mOverDir = x > 0.0f ? 1 : -1;
                                            this.mOverPull = 0.0f;
                                            this.mLastX = motionEvent.getX();
                                            return true;
                                        }
                                    }
                                }
                                return super.onInterceptTouchEvent(motionEvent);
                            }

                            @Override // android.widget.HorizontalScrollView, android.view.View
                            public boolean onTouchEvent(MotionEvent motionEvent) {
                                boolean z3 = false;
                                int actionMasked = motionEvent.getActionMasked();
                                if (actionMasked == 0) {
                                    cancelBounceAnim();
                                    this.mDownX = motionEvent.getX();
                                    this.mDownY = motionEvent.getY();
                                    this.mLastX = this.mDownX;
                                    this.mOverPull = 0.0f;
                                    this.mOverDir = 0;
                                    this.mIsOverDragging = false;
                                    this.mFlingBounceArmed = false;
                                    return super.onTouchEvent(motionEvent);
                                }
                                if (actionMasked == 2) {
                                    float x = motionEvent.getX();
                                    float f = x - this.mLastX;
                                    this.mLastX = x;
                                    int maxScrollX = getMaxScrollX();
                                    int scrollX = getScrollX();
                                    if (this.mIsOverDragging) {
                                        this.mOverPull += f;
                                        if ((this.mOverDir > 0 && this.mOverPull <= 0.0f) || (this.mOverDir < 0 && this.mOverPull >= 0.0f)) {
                                            float f2 = this.mOverPull;
                                            this.mOverPull = 0.0f;
                                            this.mOverDir = 0;
                                            this.mIsOverDragging = false;
                                            setContentTx(0.0f);
                                            if (maxScrollX <= 0) {
                                                return true;
                                            }
                                            scrollBy(Math.round(-f2), 0);
                                            return true;
                                        }
                                        setContentTx(softCurve(this.mOverPull, fDp, fDp2));
                                        if (getParent() == null) {
                                            return true;
                                        }
                                        getParent().requestDisallowInterceptTouchEvent(true);
                                        return true;
                                    }
                                    boolean z4 = scrollX <= 0 && f > 0.5f;
                                    if (scrollX >= maxScrollX && f < -0.5f) {
                                        z3 = true;
                                    }
                                    if (z4 || z3) {
                                        this.mIsOverDragging = true;
                                        this.mOverDir = z4 ? 1 : -1;
                                        this.mOverPull = f;
                                        setContentTx(softCurve(this.mOverPull, fDp, fDp2));
                                        if (getParent() == null) {
                                            return true;
                                        }
                                        getParent().requestDisallowInterceptTouchEvent(true);
                                        return true;
                                    }
                                    return super.onTouchEvent(motionEvent);
                                }
                                if (actionMasked == 1 || actionMasked == 3) {
                                    boolean z5 = this.mIsOverDragging || Math.abs(getContentTx()) > 0.5f;
                                    this.mIsOverDragging = false;
                                    this.mOverPull = 0.0f;
                                    this.mOverDir = 0;
                                    if (z5) {
                                        animateSpringBack();
                                        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                                        motionEventObtain.setAction(3);
                                        super.onTouchEvent(motionEventObtain);
                                        motionEventObtain.recycle();
                                        return true;
                                    }
                                    return super.onTouchEvent(motionEvent);
                                }
                                return super.onTouchEvent(motionEvent);
                            }
                        };
                        horizontalScrollView.setHorizontalScrollBarEnabled(false);
                        horizontalScrollView.setOverScrollMode(2);
                        BetterGlobalSearchHook.request120Fps(horizontalScrollView);
                        horizontalScrollView.setHorizontalFadingEdgeEnabled(true);
                        horizontalScrollView.setFadingEdgeLength(BetterGlobalSearchHook.dp(this.activity, 26.0f));
                        horizontalScrollView.setClipChildren(true);
                        horizontalScrollView.setClipToPadding(true);
                        if (Build.VERSION.SDK_INT >= 21) {
                            horizontalScrollView.setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.69
                                @Override // android.view.ViewOutlineProvider
                                public void getOutline(View view3, Outline outline) {
                                    outline.setRect(0, 0, view3.getWidth(), view3.getHeight());
                                }
                            });
                            horizontalScrollView.setClipToOutline(true);
                        }
                        LinearLayout linearLayout3 = new LinearLayout(this.activity);
                        linearLayout3.setTag("history_flow");
                        linearLayout3.setOrientation(0);
                        linearLayout3.setGravity(PILL_BLUR_STEPS);
                        linearLayout3.setClipChildren(false);
                        linearLayout3.setClipToPadding(false);
                        linearLayout3.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 5.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
                        int i = 0;
                        Iterator<String> it = listLoadList.iterator();
                        while (true) {
                            int i2 = i;
                            if (!it.hasNext()) {
                                break;
                            }
                            final String next = it.next();
                            if (i2 >= 12) {
                                break;
                            }
                            TextView textView5 = new TextView(this.activity);
                            textView5.setText(next);
                            textView5.setTextSize(2, 12.5f);
                            textView5.setTextColor(this.colorTextPrimary);
                            textView5.setMaxLines(1);
                            textView5.setEllipsize(TextUtils.TruncateAt.END);
                            textView5.setMaxWidth(BetterGlobalSearchHook.dp(this.activity, 180.0f));
                            textView5.setPadding(BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
                            GradientDrawable gradientDrawable = new GradientDrawable();
                            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 14.0f));
                            gradientDrawable.setColor(this.colorChipBg);
                            textView5.setBackground(gradientDrawable);
                            attachPillPullPhysics(textView5);
                            textView5.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.70
                                @Override // android.view.View.OnClickListener
                                public void onClick(View view3) {
                                    LauncherSearchMorph.this.input.setText(next);
                                    LauncherSearchMorph.this.input.setSelection(next.length());
                                }
                            });
                            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
                            if (i2 > 0) {
                                layoutParams3.leftMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
                            }
                            linearLayout3.addView(textView5, layoutParams3);
                            i = i2 + 1;
                        }
                        horizontalScrollView.addView(linearLayout3, new ViewGroup.LayoutParams(-2, -2));
                        this.resList.addView(horizontalScrollView, new LinearLayout.LayoutParams(-1, -2));
                        LinearLayout linearLayout4 = new LinearLayout(this.activity);
                        linearLayout4.setTag("quick_fill_wrap");
                        linearLayout4.setOrientation(1);
                        linearLayout4.setClipChildren(false);
                        linearLayout4.setClipToPadding(false);
                        linearLayout4.setVisibility(0);
                        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
                        layoutParams4.topMargin = BetterGlobalSearchHook.dp(this.activity, 10.0f);
                        TextView textView6 = new TextView(this.activity);
                        textView6.setText(tr("Quick settings", "Быстрые настройки"));
                        textView6.setTextSize(2, 12.0f);
                        textView6.setTypeface(Typeface.create("sans-serif-medium", 0));
                        textView6.setTextColor(this.colorTextSecondary);
                        textView6.setPadding(BetterGlobalSearchHook.dp(this.activity, 6.0f), 0, BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
                        linearLayout4.addView(textView6);
                        LinearLayout linearLayout5 = new LinearLayout(this.activity);
                        linearLayout5.setOrientation(0);
                        linearLayout5.setClipChildren(false);
                        linearLayout5.setClipToPadding(false);
                        linearLayout5.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), 0, BetterGlobalSearchHook.dp(this.activity, 4.0f), 0);
                        String[][] strArr = {new String[]{"settings_wifi_ic", "ic_shortcut_wifi", "Wi-Fi", "android.settings.WIFI_SETTINGS"}, new String[]{"settings_bluetooh_ic", "ic_shortcut_bluetooth", "Bluetooth", "android.settings.BLUETOOTH_SETTINGS"}, new String[]{"settings_brightness_ic", "settings_search_brightness_ic", tr("Display", "Экран"), "android.settings.DISPLAY_SETTINGS"}, new String[]{"settings_sound_settings_ic", "settings_search_sound_settings_ic", tr("Sound", "Звук"), "android.settings.SOUND_SETTINGS"}};
                        Drawable[] drawableArr = BetterGlobalSearchHook.sQuickSettingsIcons;
                        if (drawableArr == null) {
                            drawableArr = new Drawable[strArr.length];
                            try {
                                Context contextCreatePackageContext2 = this.activity.createPackageContext("com.android.settings", 2);
                                Resources resources = contextCreatePackageContext2.getResources();
                                int i3 = 0;
                                while (true) {
                                    int i4 = i3;
                                    if (i4 >= strArr.length) {
                                        break;
                                    }
                                    try {
                                        int identifier2 = resources.getIdentifier(strArr[i4][0], "drawable", "com.android.settings");
                                        if (identifier2 == 0) {
                                            identifier2 = resources.getIdentifier(strArr[i4][1], "drawable", "com.android.settings");
                                        }
                                        if (identifier2 != 0) {
                                            drawableArr[i4] = resources.getDrawable(identifier2, contextCreatePackageContext2.getTheme());
                                        }
                                    } catch (Throwable th2) {
                                    }
                                    i3 = i4 + 1;
                                }
                            } catch (Throwable th3) {
                            }
                            Drawable[] unused = BetterGlobalSearchHook.sQuickSettingsIcons = drawableArr;
                        }
                        for (int i5 = 0; i5 < strArr.length; i5++) {
                            String str = strArr[i5][2];
                            final String str2 = strArr[i5][3];
                            LinearLayout linearLayout6 = new LinearLayout(this.activity);
                            linearLayout6.setOrientation(0);
                            linearLayout6.setGravity(17);
                            linearLayout6.setPadding(BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f));
                            GradientDrawable gradientDrawable2 = new GradientDrawable();
                            gradientDrawable2.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 14.0f));
                            gradientDrawable2.setColor(this.colorCardBg);
                            linearLayout6.setBackground(gradientDrawable2);
                            Drawable drawableNewDrawable = drawableArr[i5];
                            if (drawableNewDrawable != null && drawableNewDrawable.getConstantState() != null) {
                                drawableNewDrawable = drawableNewDrawable.getConstantState().newDrawable();
                            }
                            if (drawableNewDrawable != null) {
                                ImageView imageView2 = new ImageView(this.activity);
                                imageView2.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                imageView2.setImageDrawable(drawableNewDrawable);
                                LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 18.0f), BetterGlobalSearchHook.dp(this.activity, 18.0f));
                                layoutParams5.rightMargin = BetterGlobalSearchHook.dp(this.activity, 5.0f);
                                linearLayout6.addView(imageView2, layoutParams5);
                            }
                            TextView textView7 = new TextView(this.activity);
                            textView7.setText(str);
                            textView7.setTextSize(2, 11.5f);
                            textView7.setTypeface(Typeface.create("sans-serif-medium", 0));
                            textView7.setTextColor(this.colorTextPrimary);
                            textView7.setSingleLine(true);
                            textView7.setEllipsize(TextUtils.TruncateAt.END);
                            linearLayout6.addView(textView7, new LinearLayout.LayoutParams(-2, -2));
                            attachPillPullPhysics(linearLayout6);
                            linearLayout6.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.71
                                @Override // android.view.View.OnClickListener
                                public void onClick(View view3) {
                                    try {
                                        Intent intent = new Intent(str2);
                                        intent.addFlags(268435456);
                                        LauncherSearchMorph.this.activity.startActivity(intent);
                                    } catch (Throwable th4) {
                                    }
                                    LauncherSearchMorph.this.collapse();
                                }
                            });
                            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                            if (i5 > 0) {
                                layoutParams6.leftMargin = BetterGlobalSearchHook.dp(this.activity, 6.0f);
                            }
                            linearLayout5.addView(linearLayout6, layoutParams6);
                        }
                        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(-1, -2));
                        this.resList.addView(linearLayout4, layoutParams4);
                    }
                    if (this.mSearchBottomSuggestBox != null) {
                        this.mSearchBottomSuggestBox.removeAllViews();
                        populateAppSuggestionsCard(this.mSearchBottomSuggestBox, 2);
                        this.mSearchBottomSuggestBox.setVisibility(this.mSearchBottomSuggestBox.getChildCount() > 0 ? 0 : 8);
                    }
                    populateBreenoSuggestionsPanel();
                    return;
                }
                if (this.mSearchBottomSuggestBox != null) {
                    this.mSearchBottomSuggestBox.setVisibility(8);
                }
                List<AppItem> list = BetterGlobalSearchHook.sCachedApps;
                final ArrayList arrayList = new ArrayList();
                if (list != null) {
                    ArrayList arrayList2 = new ArrayList();
                    for (AppItem appItem : list) {
                        if (appItem.labelLower.startsWith(lowerCase)) {
                            arrayList.add(appItem);
                        } else if (appItem.labelLower.contains(lowerCase) || appItem.packageName.toLowerCase(Locale.ROOT).contains(lowerCase)) {
                            arrayList2.add(appItem);
                        }
                    }
                    arrayList.addAll(arrayList2);
                }
                final ArrayList arrayList3 = new ArrayList();
                ArrayList arrayList4 = new ArrayList();
                for (ToggleItem toggleItem : BetterGlobalSearchHook.SYSTEM_TOGGLES) {
                    if (toggleItem.matches(lowerCase)) {
                        if (tr(toggleItem.titleEn, toggleItem.titleRu).toLowerCase(Locale.ROOT).startsWith(lowerCase)) {
                            arrayList3.add(toggleItem);
                        } else {
                            arrayList4.add(toggleItem);
                        }
                    }
                }
                List<ToggleItem> list2 = BetterGlobalSearchHook.sCachedRomSettings;
                if (list2 != null) {
                    for (ToggleItem toggleItem2 : list2) {
                        if (toggleItem2.matches(lowerCase)) {
                            if (tr(toggleItem2.titleEn, toggleItem2.titleRu).toLowerCase(Locale.ROOT).startsWith(lowerCase)) {
                                arrayList3.add(toggleItem2);
                            } else {
                                arrayList4.add(toggleItem2);
                            }
                        }
                    }
                }
                arrayList3.addAll(arrayList4);
                final InstantAnswer instantAnswerEvalInstantAnswer = BetterGlobalSearchHook.evalInstantAnswer(strTrim);
                boolean zLooksLikeUrl = BetterGlobalSearchHook.looksLikeUrl(strTrim);
                boolean zLooksLikePhoneNumber = BetterGlobalSearchHook.looksLikePhoneNumber(strTrim);
                if (instantAnswerEvalInstantAnswer != null) {
                    this.resList.addView(buildColorOsSectionHeader(tr("Best matches", "Лучшее совпадение"), false, null));
                    LinearLayout linearLayoutBuildColorOsResultCard = buildColorOsResultCard();
                    Drawable cachedPkgIcon = getCachedPkgIcon("com.coloros.calculator", "com.oneplus.calculator", "com.google.android.calculator");
                    linearLayoutBuildColorOsResultCard.addView(buildColorOsActionRow(cachedPkgIcon != null ? cachedPkgIcon : buildVectorIcon("calc", -9508974), cachedPkgIcon == null, 859096921, instantAnswerEvalInstantAnswer.displayValue, tr(instantAnswerEvalInstantAnswer.labelEn, instantAnswerEvalInstantAnswer.labelRu), null, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.72
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view3) {
                            LauncherSearchMorph.this.saveCurrentQueryToHistory();
                            try {
                                ClipboardManager clipboardManager = (ClipboardManager) LauncherSearchMorph.this.activity.getSystemService("clipboard");
                                if (clipboardManager != null) {
                                    clipboardManager.setPrimaryClip(ClipData.newPlainText("calc", instantAnswerEvalInstantAnswer.copyValue));
                                    Toast.makeText(LauncherSearchMorph.this.activity, LauncherSearchMorph.this.tr("Copied: ", "Скопировано: ") + instantAnswerEvalInstantAnswer.copyValue, 0).show();
                                }
                            } catch (Throwable th4) {
                            }
                        }
                    }));
                    this.resList.addView(linearLayoutBuildColorOsResultCard);
                    z = false;
                    z2 = false;
                } else if (zLooksLikeUrl) {
                    final String str3 = (strTrim.toLowerCase(Locale.US).startsWith("http://") || strTrim.toLowerCase(Locale.US).startsWith("https://")) ? strTrim : "https://" + strTrim;
                    this.resList.addView(buildColorOsSectionHeader(tr("Best matches", "Лучшее совпадение"), false, null));
                    LinearLayout linearLayoutBuildColorOsResultCard2 = buildColorOsResultCard();
                    Drawable cachedPkgIcon2 = getCachedPkgIcon("com.android.chrome", "com.heytap.browser");
                    linearLayoutBuildColorOsResultCard2.addView(buildColorOsActionRow(cachedPkgIcon2 != null ? cachedPkgIcon2 : buildVectorIcon("globe", -7686913), cachedPkgIcon2 == null, 858750198, tr("Open ", "Открыть ") + strTrim, str3, null, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.73
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view3) {
                            LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                            LauncherSearchMorph.this.openPlatformUrl(str3);
                        }
                    }));
                    this.resList.addView(linearLayoutBuildColorOsResultCard2);
                    z = false;
                    z2 = false;
                } else if (zLooksLikePhoneNumber) {
                    final String strReplaceAll = strTrim.replaceAll("[\\s\\-()]+", "");
                    this.resList.addView(buildColorOsSectionHeader(tr("Best matches", "Лучшее совпадение"), false, null));
                    LinearLayout linearLayoutBuildColorOsResultCard3 = buildColorOsResultCard();
                    Drawable cachedPkgIcon3 = getCachedPkgIcon("com.android.contacts", "com.google.android.dialer", "com.android.dialer");
                    linearLayoutBuildColorOsResultCard3.addView(buildColorOsActionRow(cachedPkgIcon3 != null ? cachedPkgIcon3 : buildVectorIcon("phone", -9508974), cachedPkgIcon3 == null, 859096921, tr("Call ", "Позвонить: ") + strTrim, tr("Open dialer", "Открыть номеронабиратель"), null, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.74
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view3) {
                            LauncherSearchMorph.this.saveCurrentQueryToHistory();
                            LauncherSearchMorph.this.openPlatformUrl("tel:" + Uri.encode(strReplaceAll));
                        }
                    }));
                    Drawable cachedPkgIcon4 = getCachedPkgIcon("com.android.mms", "com.google.android.apps.messaging");
                    linearLayoutBuildColorOsResultCard3.addView(buildColorOsActionRow(cachedPkgIcon4 != null ? cachedPkgIcon4 : buildVectorIcon("sms", this.colorTextPrimary), cachedPkgIcon4 == null, 721420287, tr("Send SMS to ", "Написать SMS: ") + strTrim, tr("Open Messages", "Открыть Сообщения"), null, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.75
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view3) {
                            LauncherSearchMorph.this.saveCurrentQueryToHistory();
                            LauncherSearchMorph.this.openPlatformUrl("smsto:" + Uri.encode(strReplaceAll));
                        }
                    }));
                    this.resList.addView(linearLayoutBuildColorOsResultCard3);
                    z = false;
                    z2 = false;
                } else if (!arrayList.isEmpty()) {
                    this.resList.addView(buildColorOsSectionHeader(tr("Best matches", "Лучшее совпадение"), false, null));
                    LinearLayout linearLayoutBuildColorOsResultCard4 = buildColorOsResultCard();
                    linearLayoutBuildColorOsResultCard4.addView(buildColorOsAppRow((AppItem) arrayList.get(0), lowerCase, true));
                    this.resList.addView(linearLayoutBuildColorOsResultCard4);
                    z = false;
                    z2 = true;
                } else if (arrayList3.isEmpty()) {
                    z = false;
                    z2 = false;
                } else {
                    this.resList.addView(buildColorOsSectionHeader(tr("Best matches", "Лучшее совпадение"), false, null));
                    LinearLayout linearLayoutBuildColorOsResultCard5 = buildColorOsResultCard();
                    linearLayoutBuildColorOsResultCard5.addView(buildColorOsSettingsRow((ToggleItem) arrayList3.get(0), lowerCase));
                    this.resList.addView(linearLayoutBuildColorOsResultCard5);
                    z = true;
                    z2 = false;
                }
                final int i6 = z2 ? 1 : 0;
                final int size = arrayList.size() - i6;
                if (size > 0) {
                    final LinearLayout linearLayoutBuildColorOsResultCard6 = buildColorOsResultCard();
                    final int iMin = Math.min(3, size);
                    int i7 = 0;
                    while (i7 < iMin) {
                        linearLayoutBuildColorOsResultCard6.addView(buildColorOsAppRow((AppItem) arrayList.get(i6 + i7), lowerCase, i7 == 0));
                        i7++;
                    }
                    boolean z3 = size > iMin;
                    this.resList.addView(buildColorOsSectionHeader(tr("Installed apps", "Установленные приложения"), z3, z3 ? new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.76
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view3) {
                            view3.setVisibility(8);
                            int i8 = iMin;
                            while (true) {
                                int i9 = i8;
                                if (i9 < size) {
                                    linearLayoutBuildColorOsResultCard6.addView(LauncherSearchMorph.this.buildColorOsAppRow((AppItem) arrayList.get(i6 + i9), lowerCase, false));
                                    i8 = i9 + 1;
                                } else {
                                    return;
                                }
                            }
                        }
                    } : null));
                    this.resList.addView(linearLayoutBuildColorOsResultCard6);
                }
                final int i8 = z ? 1 : 0;
                final int size2 = arrayList3.size() - i8;
                if (size2 > 0) {
                    final LinearLayout linearLayoutBuildColorOsResultCard7 = buildColorOsResultCard();
                    final int iMin2 = Math.min(3, size2);
                    for (int i9 = 0; i9 < iMin2; i9++) {
                        linearLayoutBuildColorOsResultCard7.addView(buildColorOsSettingsRow((ToggleItem) arrayList3.get(i8 + i9), lowerCase));
                    }
                    boolean z4 = size2 > iMin2;
                    this.resList.addView(buildColorOsSectionHeader(tr("Settings", "Настройки"), z4, z4 ? new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.77
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view3) {
                            view3.setVisibility(8);
                            int i10 = iMin2;
                            while (true) {
                                int i11 = i10;
                                if (i11 < size2) {
                                    linearLayoutBuildColorOsResultCard7.addView(LauncherSearchMorph.this.buildColorOsSettingsRow((ToggleItem) arrayList3.get(i8 + i11), lowerCase));
                                    i10 = i11 + 1;
                                } else {
                                    return;
                                }
                            }
                        }
                    } : null));
                    this.resList.addView(linearLayoutBuildColorOsResultCard7);
                }
                LinearLayout linearLayout7 = new LinearLayout(this.activity);
                linearLayout7.setOrientation(1);
                this.resList.addView(linearLayout7, new LinearLayout.LayoutParams(-1, -2));
                if (lowerCase.length() >= 2) {
                    startAsyncShortcutsSearch(lowerCase, iIncrementAndGet, linearLayout7);
                }
                LinearLayout linearLayout8 = new LinearLayout(this.activity);
                linearLayout8.setOrientation(1);
                this.resList.addView(linearLayout8, new LinearLayout.LayoutParams(-1, -2));
                if (lowerCase.length() >= 2) {
                    startAsyncMediaAndFilesSearch(lowerCase, iIncrementAndGet, linearLayout8);
                }
                this.resList.addView(buildColorOsSectionHeader(tr("Web & AI", "Интернет и AI"), false, null));
                LinearLayout linearLayoutBuildColorOsResultCard8 = buildColorOsResultCard();
                Drawable cachedPkgIcon5 = getCachedPkgIcon("com.google.android.googlequicksearchbox", "com.android.chrome");
                linearLayoutBuildColorOsResultCard8.addView(buildColorOsActionRow(cachedPkgIcon5 != null ? cachedPkgIcon5 : buildVectorIcon("search", -7686913), cachedPkgIcon5 == null, 774864118, tr("Search web for \"", "Искать в сети «") + strTrim + tr("\"", "»"), "Google", strTrim, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.78
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        LauncherSearchMorph.this.openWebSearch(strTrim);
                    }
                }));
                LinearLayout linearLayout9 = new LinearLayout(this.activity);
                linearLayout9.setOrientation(1);
                linearLayoutBuildColorOsResultCard8.addView(linearLayout9, new LinearLayout.LayoutParams(-1, -2));
                this.resList.addView(linearLayoutBuildColorOsResultCard8);
                if (strTrim.length() >= 2 && !zLooksLikePhoneNumber) {
                    startAsyncWebSuggestions(strTrim, iIncrementAndGet, linearLayout9);
                }
                HorizontalScrollView horizontalScrollView2 = new HorizontalScrollView(this.activity);
                horizontalScrollView2.setHorizontalScrollBarEnabled(false);
                horizontalScrollView2.setOverScrollMode(2);
                horizontalScrollView2.setHorizontalFadingEdgeEnabled(true);
                horizontalScrollView2.setFadingEdgeLength(BetterGlobalSearchHook.dp(this.activity, 22.0f));
                horizontalScrollView2.setClipChildren(true);
                horizontalScrollView2.setClipToPadding(true);
                if (Build.VERSION.SDK_INT >= 21) {
                    horizontalScrollView2.setOutlineProvider(new ViewOutlineProvider() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.79
                        @Override // android.view.ViewOutlineProvider
                        public void getOutline(View view3, Outline outline) {
                            outline.setRect(0, 0, view3.getWidth(), view3.getHeight());
                        }
                    });
                    horizontalScrollView2.setClipToOutline(true);
                }
                BetterGlobalSearchHook.request120Fps(horizontalScrollView2);
                LinearLayout linearLayout10 = new LinearLayout(this.activity);
                linearLayout10.setOrientation(0);
                linearLayout10.setGravity(PILL_BLUR_STEPS);
                linearLayout10.setPadding(BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 10.0f), BetterGlobalSearchHook.dp(this.activity, 8.0f));
                final String lowerCase2 = (Locale.getDefault() == null || Locale.getDefault().getLanguage() == null || Locale.getDefault().getLanguage().isEmpty()) ? AppStrings.LANG_EN : Locale.getDefault().getLanguage().toLowerCase(Locale.US);
                Drawable cachedPkgIcon6 = getCachedPkgIcon("com.google.android.youtube");
                if (cachedPkgIcon6 == null) {
                    cachedPkgIcon6 = buildVectorIcon("play", -50384);
                }
                linearLayout10.addView(buildQuickSearchChip(cachedPkgIcon6, "YouTube", new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.80
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                        LauncherSearchMorph.this.openPlatformUrl("https://www.youtube.com/results?search_query=" + Uri.encode(strTrim));
                    }
                }), new LinearLayout.LayoutParams(-2, -2));
                Drawable cachedPkgIcon7 = getCachedPkgIcon("com.google.android.apps.maps");
                if (cachedPkgIcon7 == null) {
                    cachedPkgIcon7 = buildVectorIcon("pin", -13318311);
                }
                linearLayout10.addView(buildQuickSearchChip(cachedPkgIcon7, tr("Maps", "Карты"), new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.81
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                        LauncherSearchMorph.this.openPlatformUrl("geo:0,0?q=" + Uri.encode(strTrim));
                    }
                }), createChipLp());
                Drawable cachedPkgIcon8 = getCachedPkgIcon("org.wikipedia");
                if (cachedPkgIcon8 == null) {
                    cachedPkgIcon8 = buildVectorIcon("globe", this.colorTextPrimary);
                }
                linearLayout10.addView(buildQuickSearchChip(cachedPkgIcon8, tr("Wiki", "Вики"), new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.82
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                        LauncherSearchMorph.this.openPlatformUrl("https://" + lowerCase2 + ".wikipedia.org/wiki/Special:Search?search=" + Uri.encode(strTrim));
                    }
                }), createChipLp());
                Drawable cachedPkgIcon9 = getCachedPkgIcon("com.android.vending");
                if (cachedPkgIcon9 == null) {
                    cachedPkgIcon9 = buildVectorIcon("play", -13326253);
                }
                linearLayout10.addView(buildQuickSearchChip(cachedPkgIcon9, "Play", new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.83
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        LauncherSearchMorph.this.openPlayStoreSearch(strTrim);
                    }
                }), createChipLp());
                Drawable cachedPkgIcon10 = getCachedPkgIcon("com.heytap.speechassist", "com.coloros.speechassist");
                if (cachedPkgIcon10 == null) {
                    cachedPkgIcon10 = buildVectorIcon("ai", -8604929);
                }
                linearLayout10.addView(buildQuickSearchChip(cachedPkgIcon10, "Breeno AI", new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.84
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                        LauncherSearchMorph.this.launchBreenoAi();
                    }
                }), createChipLp());
                horizontalScrollView2.addView(linearLayout10);
                this.resList.addView(horizontalScrollView2, new LinearLayout.LayoutParams(-1, -2));
                populateBreenoSuggestionsPanel();
            }
        }

        private CharSequence highlightMatch(String str, String str2) {
            if (str == null || str2 == null || str2.isEmpty()) {
                if (str == null) {
                    return "";
                }
                return str;
            }
            int iIndexOf = str.toLowerCase(Locale.ROOT).indexOf(str2);
            if (iIndexOf >= 0) {
                SpannableString spannableString = new SpannableString(str);
                int iMin = Math.min(str.length(), str2.length() + iIndexOf);
                spannableString.setSpan(new BackgroundColorSpan(1023410175), iIndexOf, iMin, 33);
                spannableString.setSpan(new StyleSpan(1), iIndexOf, iMin, 33);
                return spannableString;
            }
            return str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public LinearLayout buildColorOsSectionHeader(String str, boolean z, View.OnClickListener onClickListener) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 10.0f), BetterGlobalSearchHook.dp(this.activity, 4.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f));
            TextView textView = new TextView(this.activity);
            textView.setText(str);
            textView.setTextSize(2, 13.5f);
            textView.setTypeface(BetterGlobalSearchHook.sMediumTypeface);
            textView.setTextColor(-657414);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (z && onClickListener != null) {
                TextView textView2 = new TextView(this.activity);
                textView2.setText(tr("MORE ›", "ЕЩЁ ›"));
                textView2.setTextSize(2, 11.5f);
                textView2.setTypeface(BetterGlobalSearchHook.sMediumTypeface);
                textView2.setTextColor(-1275068417);
                textView2.setPadding(BetterGlobalSearchHook.dp(this.activity, 8.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f));
                textView2.setOnClickListener(onClickListener);
                linearLayout.addView(textView2, new LinearLayout.LayoutParams(-2, -2));
            }
            return linearLayout;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public LinearLayout buildColorOsResultCard() {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 6.0f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 20.0f));
            gradientDrawable.setColor(587202559);
            gradientDrawable.setStroke(Math.max(1, BetterGlobalSearchHook.dp(this.activity, 0.7f)), 587202559);
            linearLayout.setBackground(gradientDrawable);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 4.0f);
            linearLayout.setLayoutParams(layoutParams);
            return linearLayout;
        }

        private View buildColorOsLocateGlyph() {
            return new View(this.activity) { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.85
                private final Paint mP = new Paint(1);

                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    float width = getWidth();
                    float height = getHeight();
                    float fDp = BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 2.0f);
                    float fDp2 = BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 4.2f);
                    this.mP.setColor(-1711276033);
                    this.mP.setStyle(Paint.Style.STROKE);
                    this.mP.setStrokeWidth(BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 1.5f));
                    this.mP.setStrokeCap(Paint.Cap.ROUND);
                    canvas.drawLine(fDp, fDp + fDp2, fDp, fDp, this.mP);
                    canvas.drawLine(fDp, fDp, fDp + fDp2, fDp, this.mP);
                    canvas.drawLine((width - fDp) - fDp2, fDp, width - fDp, fDp, this.mP);
                    canvas.drawLine(width - fDp, fDp, width - fDp, fDp + fDp2, this.mP);
                    canvas.drawLine(fDp, (height - fDp) - fDp2, fDp, height - fDp, this.mP);
                    canvas.drawLine(fDp, height - fDp, fDp + fDp2, height - fDp, this.mP);
                    canvas.drawLine((width - fDp) - fDp2, height - fDp, width - fDp, height - fDp, this.mP);
                    canvas.drawLine(width - fDp, height - fDp, width - fDp, (height - fDp) - fDp2, this.mP);
                    canvas.drawCircle(width * 0.5f, height * 0.48f, BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, LauncherSearchMorph.PILL_BLUR_STEP_PX), this.mP);
                    this.mP.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(width * 0.5f, height * 0.48f, BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 1.1f), this.mP);
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: private */
        public View buildColorOsAppRow(final AppItem appItem, String str, boolean z) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f));
            ImageView imageView = new ImageView(this.activity);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (appItem.icon != null) {
                imageView.setImageDrawable(appItem.icon);
            }
            int iDp = BetterGlobalSearchHook.dp(this.activity, 44.0f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iDp, iDp);
            layoutParams.rightMargin = BetterGlobalSearchHook.dp(this.activity, 13.0f);
            linearLayout.addView(imageView, layoutParams);
            TextView textView = new TextView(this.activity);
            textView.setText(highlightMatch(appItem.label, str));
            textView.setTextSize(2, 15.0f);
            textView.setTypeface(BetterGlobalSearchHook.sMediumTypeface);
            textView.setTextColor(this.colorTextPrimary);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (z) {
                View viewBuildColorOsLocateGlyph = buildColorOsLocateGlyph();
                int iDp2 = BetterGlobalSearchHook.dp(this.activity, 20.0f);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(iDp2, iDp2);
                layoutParams2.leftMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
                linearLayout.addView(viewBuildColorOsLocateGlyph, layoutParams2);
            }
            attachPillPullPhysics(linearLayout);
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.86
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    LauncherSearchMorph.this.saveCurrentQueryToHistory();
                    LauncherSearchMorph.this.launchApp(appItem);
                }
            });
            return linearLayout;
        }

        private Drawable getSettingsAppIcon() {
            Drawable applicationIcon = BetterGlobalSearchHook.sCachedSettingsAppIcon;
            if (applicationIcon == null) {
                try {
                    applicationIcon = this.activity.getPackageManager().getApplicationIcon("com.android.settings");
                    Drawable unused = BetterGlobalSearchHook.sCachedSettingsAppIcon = applicationIcon;
                } catch (Throwable th) {
                }
            }
            if (applicationIcon != null && applicationIcon.getConstantState() != null) {
                return applicationIcon.getConstantState().newDrawable();
            }
            return applicationIcon;
        }

        private String getInlineToggleKey(ToggleItem toggleItem) {
            if (toggleItem == null || toggleItem.action == null) {
                return null;
            }
            if ("android.settings.WIFI_SETTINGS".equals(toggleItem.action)) {
                return "wifi";
            }
            if ("android.settings.BLUETOOTH_SETTINGS".equals(toggleItem.action)) {
                return "bt";
            }
            if ("TORCH".equals(toggleItem.action)) {
                return "torch";
            }
            if ("android.settings.SOUND_SETTINGS".equals(toggleItem.action)) {
                return "ringer";
            }
            if ("AUTO_ROTATE".equals(toggleItem.action)) {
                return "autorotate";
            }
            return null;
        }

        private boolean readInlineToggleState(String str) {
            AudioManager audioManager;
            if ("wifi".equals(str)) {
                if (this.mHasRemoteQsState) {
                    return this.mRemoteWifiOn;
                }
                WifiManager wifiManager = (WifiManager) this.activity.getApplicationContext().getSystemService("wifi");
                return wifiManager != null && wifiManager.isWifiEnabled();
            }
            if ("bt".equals(str)) {
                if (this.mHasRemoteQsState) {
                    return this.mRemoteBtOn;
                }
                BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
                return defaultAdapter != null && defaultAdapter.isEnabled();
            }
            if ("torch".equals(str)) {
                return this.mRemoteTorchOn;
            }
            if ("ringer".equals(str)) {
                return ((this.mHasRemoteQsState || (audioManager = (AudioManager) this.activity.getSystemService("audio")) == null) ? this.mRemoteRingerMode : audioManager.getRingerMode()) == 2;
            }
            if ("autorotate".equals(str)) {
                return Settings.System.getInt(this.activity.getContentResolver(), "accelerometer_rotation", 0) == 1;
            }
            return false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String formatRingerSubtitle(int i) {
            if (i == 1) {
                return tr("Vibrate", "Вибрация");
            }
            return i == 0 ? tr("Silent", "Без звука") : tr("Sound", "Звук");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public View buildColorOsSettingsRow(final ToggleItem toggleItem, String str) {
            final String strTr;
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f));
            Drawable settingsAppIcon = getSettingsAppIcon();
            int iDp = BetterGlobalSearchHook.dp(this.activity, 42.0f);
            ImageView imageView = new ImageView(this.activity);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (settingsAppIcon != null) {
                imageView.setImageDrawable(settingsAppIcon);
            } else {
                imageView.setImageDrawable(buildVectorIcon("search", -3090720));
                int iDp2 = BetterGlobalSearchHook.dp(this.activity, 10.0f);
                imageView.setPadding(iDp2, iDp2, iDp2, iDp2);
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 12.0f));
                gradientDrawable.setColor(721420287);
                imageView.setBackground(gradientDrawable);
            }
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iDp, iDp);
            layoutParams.rightMargin = BetterGlobalSearchHook.dp(this.activity, 13.0f);
            linearLayout.addView(imageView, layoutParams);
            LinearLayout linearLayout2 = new LinearLayout(this.activity);
            linearLayout2.setOrientation(1);
            TextView textView = new TextView(this.activity);
            textView.setText(highlightMatch(tr(toggleItem.titleEn, toggleItem.titleRu), str));
            textView.setTextSize(2, 14.5f);
            textView.setTypeface(BetterGlobalSearchHook.sMediumTypeface);
            textView.setTextColor(this.colorTextPrimary);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView);
            final String inlineToggleKey = getInlineToggleKey(toggleItem);
            if (toggleItem.subEn != null && !toggleItem.subEn.isEmpty()) {
                strTr = tr(toggleItem.subEn, toggleItem.subRu);
            } else {
                strTr = tr("System Settings", "Системные настройки");
            }
            final TextView textView2 = new TextView(this.activity);
            if ("ringer".equals(inlineToggleKey)) {
                int ringerMode = this.mRemoteRingerMode;
                if (!this.mHasRemoteQsState) {
                    try {
                        AudioManager audioManager = (AudioManager) this.activity.getSystemService("audio");
                        ringerMode = audioManager != null ? audioManager.getRingerMode() : ringerMode;
                    } catch (Throwable th) {
                    }
                }
                textView2.setText(strTr + " · " + formatRingerSubtitle(ringerMode));
            } else {
                textView2.setText(strTr);
            }
            textView2.setTextSize(2, 12.0f);
            textView2.setTextColor(-1711276033);
            textView2.setSingleLine(true);
            textView2.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = BetterGlobalSearchHook.dp(this.activity, 2.0f);
            linearLayout2.addView(textView2, layoutParams2);
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (inlineToggleKey != null) {
                final boolean[] zArr = {readInlineToggleState(inlineToggleKey)};
                final int[] iArr = {this.mRemoteRingerMode};
                if ("ringer".equals(inlineToggleKey) && !this.mHasRemoteQsState) {
                    try {
                        AudioManager audioManager2 = (AudioManager) this.activity.getSystemService("audio");
                        if (audioManager2 != null) {
                            iArr[0] = audioManager2.getRingerMode();
                        }
                    } catch (Throwable th2) {
                    }
                }
                int iDp3 = BetterGlobalSearchHook.dp(this.activity, 44.0f);
                int iDp4 = BetterGlobalSearchHook.dp(this.activity, 24.0f);
                int iDp5 = BetterGlobalSearchHook.dp(this.activity, 18.0f);
                int iDp6 = BetterGlobalSearchHook.dp(this.activity, PILL_BLUR_STEP_PX);
                final float f = (iDp3 - iDp5) - (iDp6 * 2);
                FrameLayout frameLayout = new FrameLayout(this.activity);
                final GradientDrawable gradientDrawable2 = new GradientDrawable();
                gradientDrawable2.setCornerRadius(iDp4 * 0.5f);
                gradientDrawable2.setColor(zArr[0] ? -16090369 : 956301311);
                frameLayout.setBackground(gradientDrawable2);
                final View view = new View(this.activity);
                GradientDrawable gradientDrawable3 = new GradientDrawable();
                gradientDrawable3.setShape(1);
                gradientDrawable3.setColor(-1);
                view.setBackground(gradientDrawable3);
                view.setTranslationX(zArr[0] ? f : 0.0f);
                FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(iDp5, iDp5);
                layoutParams3.gravity = 8388627;
                layoutParams3.leftMargin = iDp6;
                frameLayout.addView(view, layoutParams3);
                LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(iDp3, iDp4);
                layoutParams4.leftMargin = BetterGlobalSearchHook.dp(this.activity, 10.0f);
                linearLayout.addView(frameLayout, layoutParams4);
                final Runnable runnable = new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.87
                    @Override // java.lang.Runnable
                    public void run() {
                        boolean z = zArr[0];
                        gradientDrawable2.setColor(z ? -16090369 : 956301311);
                        view.animate().cancel();
                        view.animate().translationX(z ? f : 0.0f).setDuration(180L).setInterpolator(new DecelerateInterpolator(2.0f)).start();
                    }
                };
                frameLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.88
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        int i;
                        LauncherSearchMorph.this.saveCurrentQueryToHistory();
                        try {
                            view2.performHapticFeedback(3);
                        } catch (Throwable th3) {
                        }
                        if ("autorotate".equals(inlineToggleKey)) {
                            boolean z = !zArr[0];
                            try {
                                if (!Settings.System.putInt(LauncherSearchMorph.this.activity.getContentResolver(), "accelerometer_rotation", z ? 1 : 0)) {
                                    LauncherSearchMorph.this.openSystemSetting("android.settings.DISPLAY_SETTINGS");
                                } else {
                                    zArr[0] = z;
                                    runnable.run();
                                }
                                return;
                            } catch (Throwable th4) {
                                LauncherSearchMorph.this.openSystemSetting("android.settings.DISPLAY_SETTINGS");
                                return;
                            }
                        }
                        if ("ringer".equals(inlineToggleKey)) {
                            int i2 = iArr[0];
                            if (i2 == 2) {
                                i = 1;
                            } else {
                                i = i2 == 1 ? 0 : 2;
                            }
                            iArr[0] = i;
                            LauncherSearchMorph.this.mRemoteRingerMode = i;
                            zArr[0] = i == 2;
                            textView2.setText(strTr + " · " + LauncherSearchMorph.this.formatRingerSubtitle(i));
                            runnable.run();
                            LauncherSearchMorph.this.sendSysUiToggle("ringer");
                            return;
                        }
                        boolean z2 = zArr[0] ? false : true;
                        zArr[0] = z2;
                        if ("wifi".equals(inlineToggleKey)) {
                            LauncherSearchMorph.this.mRemoteWifiOn = z2;
                        } else if ("bt".equals(inlineToggleKey)) {
                            LauncherSearchMorph.this.mRemoteBtOn = z2;
                        } else if ("torch".equals(inlineToggleKey)) {
                            LauncherSearchMorph.this.mRemoteTorchOn = z2;
                        }
                        runnable.run();
                        LauncherSearchMorph.this.sendSysUiToggle(inlineToggleKey);
                    }
                });
            }
            attachPillPullPhysics(linearLayout);
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.89
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    LauncherSearchMorph.this.saveCurrentQueryToHistory();
                    if (!"TORCH".equals(toggleItem.action)) {
                        String strTr2 = LauncherSearchMorph.this.tr(toggleItem.titleEn, toggleItem.titleRu);
                        String str2 = (toggleItem.titleEn != null ? toggleItem.titleEn : "") + " " + (toggleItem.titleRu != null ? toggleItem.titleRu : "");
                        if ("AUTO_ROTATE".equals(toggleItem.action)) {
                            LauncherSearchMorph.this.openSystemSettingWithHighlight("android.settings.DISPLAY_SETTINGS", strTr2, str2);
                            return;
                        }
                        if (toggleItem.targetPkg != null && toggleItem.targetCls != null) {
                            try {
                                Intent intent = new Intent();
                                intent.setClassName(toggleItem.targetPkg, toggleItem.targetCls);
                                intent.putExtra(SettingsSearchHighlightHook.EXTRA_HIGHLIGHT_TITLE, strTr2);
                                intent.putExtra(SettingsSearchHighlightHook.EXTRA_HIGHLIGHT_KEYWORDS, str2);
                                intent.addFlags(268435456);
                                LauncherSearchMorph.this.activity.startActivity(intent);
                                LauncherSearchMorph.this.collapse();
                                return;
                            } catch (Throwable th3) {
                            }
                        }
                        LauncherSearchMorph.this.openSystemSettingWithHighlight(toggleItem.action, strTr2, str2);
                        return;
                    }
                    try {
                        view2.performHapticFeedback(3);
                    } catch (Throwable th4) {
                    }
                    LauncherSearchMorph.this.sendSysUiToggle("torch");
                }
            });
            return linearLayout;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openSystemSettingWithHighlight(String str, String str2, String str3) {
            try {
                Intent intent = new Intent(str);
                if (str2 != null) {
                    intent.putExtra(SettingsSearchHighlightHook.EXTRA_HIGHLIGHT_TITLE, str2);
                }
                if (str3 != null) {
                    intent.putExtra(SettingsSearchHighlightHook.EXTRA_HIGHLIGHT_KEYWORDS, str3);
                }
                intent.addFlags(268435456);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
                try {
                    Intent intent2 = new Intent("android.settings.SETTINGS");
                    if (str2 != null) {
                        intent2.putExtra(SettingsSearchHighlightHook.EXTRA_HIGHLIGHT_TITLE, str2);
                    }
                    if (str3 != null) {
                        intent2.putExtra(SettingsSearchHighlightHook.EXTRA_HIGHLIGHT_KEYWORDS, str3);
                    }
                    intent2.addFlags(268435456);
                    this.activity.startActivity(intent2);
                } catch (Throwable th2) {
                }
            }
            collapse();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Drawable getCachedPkgIcon(String... strArr) {
            if (strArr == null) {
                return null;
            }
            PackageManager packageManager = this.activity.getPackageManager();
            for (String str : strArr) {
                if (str != null) {
                    Drawable drawable = (Drawable) BetterGlobalSearchHook.sPkgIconCache.get(str);
                    if (drawable != null) {
                        return drawable.getConstantState() != null ? drawable.getConstantState().newDrawable() : drawable;
                    }
                    try {
                        Drawable applicationIcon = packageManager.getApplicationIcon(str);
                        if (applicationIcon != null) {
                            BetterGlobalSearchHook.sPkgIconCache.put(str, applicationIcon);
                            return applicationIcon.getConstantState() != null ? applicationIcon.getConstantState().newDrawable() : applicationIcon;
                        }
                        continue;
                    } catch (Throwable th) {
                    }
                }
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Drawable buildVectorIcon(final String str, final int i) {
            return new Drawable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.90
                private final Paint mP = new Paint(1);

                @Override // android.graphics.drawable.Drawable
                public void draw(Canvas canvas) {
                    Rect bounds = getBounds();
                    float fWidth = bounds.width();
                    float fHeight = bounds.height();
                    if (fWidth > 0.0f && fHeight > 0.0f) {
                        float f = bounds.left + (0.5f * fWidth);
                        float f2 = bounds.top + (0.5f * fHeight);
                        float fMin = Math.min(fWidth, fHeight);
                        this.mP.setColor(i);
                        this.mP.setStrokeCap(Paint.Cap.ROUND);
                        this.mP.setStrokeJoin(Paint.Join.ROUND);
                        this.mP.setStyle(Paint.Style.STROKE);
                        this.mP.setStrokeWidth(Math.max(1.8f, 0.105f * fMin));
                        if ("search".equals(str)) {
                            canvas.drawCircle(bounds.left + (0.44f * fWidth), bounds.top + (0.44f * fHeight), 0.27f * fMin, this.mP);
                            canvas.drawLine((0.64f * fWidth) + bounds.left, (0.64f * fHeight) + bounds.top, (0.84f * fWidth) + bounds.left, (0.84f * fHeight) + bounds.top, this.mP);
                            return;
                        }
                        if ("arrow_ne".equals(str)) {
                            canvas.drawLine((0.28f * fWidth) + bounds.left, (0.72f * fHeight) + bounds.top, (0.72f * fWidth) + bounds.left, (0.28f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine((0.42f * fWidth) + bounds.left, (0.28f * fHeight) + bounds.top, (0.72f * fWidth) + bounds.left, (0.28f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine((0.72f * fWidth) + bounds.left, (0.28f * fHeight) + bounds.top, (0.72f * fWidth) + bounds.left, (0.58f * fHeight) + bounds.top, this.mP);
                            return;
                        }
                        if ("globe".equals(str)) {
                            float f3 = 0.36f * fMin;
                            canvas.drawCircle(f, f2, f3, this.mP);
                            canvas.drawOval(new RectF(f - (0.48f * f3), f2 - f3, (0.48f * f3) + f, f2 + f3), this.mP);
                            canvas.drawLine(f - f3, f2, f + f3, f2, this.mP);
                            return;
                        }
                        if ("play".equals(str)) {
                            this.mP.setStyle(Paint.Style.FILL);
                            Path path = new Path();
                            path.moveTo(bounds.left + (0.34f * fWidth), bounds.top + (0.24f * fHeight));
                            path.lineTo(bounds.left + (0.78f * fWidth), f2);
                            path.lineTo(bounds.left + (0.34f * fWidth), bounds.top + (0.76f * fHeight));
                            path.close();
                            canvas.drawPath(path, this.mP);
                            return;
                        }
                        if ("pin".equals(str)) {
                            float f4 = fMin * 0.22f;
                            canvas.drawCircle(f, bounds.top + (0.38f * fHeight), f4, this.mP);
                            canvas.drawLine(f - (0.75f * f4), (0.5f * fHeight) + bounds.top, f, (0.84f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine(f + (0.75f * f4), (0.5f * fHeight) + bounds.top, f, (0.84f * fHeight) + bounds.top, this.mP);
                            return;
                        }
                        if ("ai".equals(str)) {
                            this.mP.setStyle(Paint.Style.FILL);
                            Path path2 = new Path();
                            float f5 = 0.4f * fMin;
                            float f6 = 0.12f * fMin;
                            path2.moveTo(f, f2 - f5);
                            path2.quadTo(f, f2, f + f5, f2);
                            path2.quadTo(f, f2, f, f2 + f5);
                            path2.quadTo(f, f2, f - f5, f2);
                            path2.quadTo(f, f2, f, f2 - f5);
                            path2.close();
                            canvas.drawPath(path2, this.mP);
                            return;
                        }
                        if ("calc".equals(str)) {
                            canvas.drawLine((0.24f * fWidth) + bounds.left, (0.38f * fHeight) + bounds.top, (0.76f * fWidth) + bounds.left, (0.38f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine((0.24f * fWidth) + bounds.left, (0.62f * fHeight) + bounds.top, (0.76f * fWidth) + bounds.left, (0.62f * fHeight) + bounds.top, this.mP);
                            return;
                        }
                        if ("phone".equals(str)) {
                            canvas.drawArc(new RectF(bounds.left + (0.24f * fWidth), bounds.top + (0.24f * fHeight), bounds.left + (0.76f * fWidth), bounds.top + (0.76f * fHeight)), 115.0f, 130.0f, false, this.mP);
                            return;
                        }
                        if ("sms".equals(str)) {
                            canvas.drawRoundRect(new RectF(bounds.left + (0.18f * fWidth), bounds.top + (0.22f * fHeight), bounds.left + (0.82f * fWidth), bounds.top + (0.7f * fHeight)), 0.14f * fMin, 0.14f * fMin, this.mP);
                            canvas.drawLine((0.32f * fWidth) + bounds.left, (0.7f * fHeight) + bounds.top, (0.24f * fWidth) + bounds.left, (0.84f * fHeight) + bounds.top, this.mP);
                            return;
                        }
                        if ("music".equals(str)) {
                            canvas.drawLine((0.42f * fWidth) + bounds.left, (0.66f * fHeight) + bounds.top, (0.42f * fWidth) + bounds.left, (0.24f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine((0.42f * fWidth) + bounds.left, (0.24f * fHeight) + bounds.top, (0.74f * fWidth) + bounds.left, (0.18f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine((0.74f * fWidth) + bounds.left, (0.18f * fHeight) + bounds.top, (0.74f * fWidth) + bounds.left, (0.58f * fHeight) + bounds.top, this.mP);
                            this.mP.setStyle(Paint.Style.FILL);
                            canvas.drawCircle(bounds.left + (0.34f * fWidth), bounds.top + (0.68f * fHeight), 0.12f * fMin, this.mP);
                            canvas.drawCircle(bounds.left + (0.66f * fWidth), bounds.top + (0.6f * fHeight), 0.12f * fMin, this.mP);
                            return;
                        }
                        if ("file".equals(str)) {
                            canvas.drawRoundRect(new RectF(bounds.left + (0.24f * fWidth), bounds.top + (0.16f * fHeight), bounds.left + (0.76f * fWidth), bounds.top + (0.84f * fHeight)), 0.1f * fMin, 0.1f * fMin, this.mP);
                            canvas.drawLine((0.36f * fWidth) + bounds.left, (0.44f * fHeight) + bounds.top, (0.64f * fWidth) + bounds.left, (0.44f * fHeight) + bounds.top, this.mP);
                            canvas.drawLine((0.36f * fWidth) + bounds.left, (0.6f * fHeight) + bounds.top, (0.58f * fWidth) + bounds.left, (0.6f * fHeight) + bounds.top, this.mP);
                            return;
                        }
                        canvas.drawCircle(f, f2, 0.28f * fMin, this.mP);
                    }
                }

                @Override // android.graphics.drawable.Drawable
                public void setAlpha(int i2) {
                    this.mP.setAlpha(i2);
                }

                @Override // android.graphics.drawable.Drawable
                public void setColorFilter(ColorFilter colorFilter) {
                    this.mP.setColorFilter(colorFilter);
                }

                @Override // android.graphics.drawable.Drawable
                public int getOpacity() {
                    return -3;
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: private */
        public View buildColorOsActionRow(Drawable drawable, boolean z, int i, String str, String str2, String str3, View.OnClickListener onClickListener) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f), BetterGlobalSearchHook.dp(this.activity, 2.0f), BetterGlobalSearchHook.dp(this.activity, 7.0f));
            int iDp = BetterGlobalSearchHook.dp(this.activity, 40.0f);
            ImageView imageView = new ImageView(this.activity);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (drawable != null) {
                imageView.setImageDrawable(drawable);
            }
            if (z) {
                int iDp2 = BetterGlobalSearchHook.dp(this.activity, 9.0f);
                imageView.setPadding(iDp2, iDp2, iDp2, iDp2);
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 12.0f));
                gradientDrawable.setColor(i);
                imageView.setBackground(gradientDrawable);
            }
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iDp, iDp);
            layoutParams.rightMargin = BetterGlobalSearchHook.dp(this.activity, 13.0f);
            linearLayout.addView(imageView, layoutParams);
            LinearLayout linearLayout2 = new LinearLayout(this.activity);
            linearLayout2.setOrientation(1);
            TextView textView = new TextView(this.activity);
            CharSequence charSequenceHighlightMatch = str;
            if (str3 != null) {
                charSequenceHighlightMatch = highlightMatch(str, str3.toLowerCase(Locale.ROOT));
            }
            textView.setText(charSequenceHighlightMatch);
            textView.setTextSize(2, 14.5f);
            textView.setTypeface(BetterGlobalSearchHook.sMediumTypeface);
            textView.setTextColor(this.colorTextPrimary);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView);
            if (str2 != null && !str2.isEmpty()) {
                TextView textView2 = new TextView(this.activity);
                textView2.setText(str2);
                textView2.setTextSize(2, 12.0f);
                textView2.setTextColor(-1711276033);
                textView2.setSingleLine(true);
                textView2.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams2.topMargin = BetterGlobalSearchHook.dp(this.activity, 2.0f);
                linearLayout2.addView(textView2, layoutParams2);
            }
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            attachPillPullPhysics(linearLayout);
            linearLayout.setOnClickListener(onClickListener);
            return linearLayout;
        }

        private LinearLayout.LayoutParams createChipLp() {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = BetterGlobalSearchHook.dp(this.activity, 8.0f);
            return layoutParams;
        }

        private View buildQuickSearchChip(Drawable drawable, String str, View.OnClickListener onClickListener) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 10.0f), BetterGlobalSearchHook.dp(this.activity, 6.5f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 6.5f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 16.0f));
            gradientDrawable.setColor(this.colorChipBg);
            linearLayout.setBackground(gradientDrawable);
            if (drawable != null) {
                ImageView imageView = new ImageView(this.activity);
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                imageView.setImageDrawable(drawable);
                int iDp = BetterGlobalSearchHook.dp(this.activity, 18.0f);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iDp, iDp);
                layoutParams.rightMargin = BetterGlobalSearchHook.dp(this.activity, 6.0f);
                linearLayout.addView(imageView, layoutParams);
            }
            TextView textView = new TextView(this.activity);
            textView.setText(str);
            textView.setTextSize(2, 12.5f);
            textView.setTypeface(BetterGlobalSearchHook.sMediumTypeface);
            textView.setTextColor(this.colorTextPrimary);
            textView.setSingleLine(true);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(-2, -2));
            attachPillPullPhysics(linearLayout);
            linearLayout.setOnClickListener(onClickListener);
            return linearLayout;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openPlatformUrl(String str) {
            try {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
                intent.addFlags(268435456);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
            }
            collapse();
        }

        /* JADX INFO: renamed from: dev.openklimt.launcher.BetterGlobalSearchHook$LauncherSearchMorph$91, reason: invalid class name */
        class AnonymousClass91 implements Runnable {
            final /* synthetic */ String val$rawQuery;
            final /* synthetic */ int val$seq;
            final /* synthetic */ LinearLayout val$targetBox;

            AnonymousClass91(int i, String str, LinearLayout linearLayout) {
                this.val$seq = i;
                this.val$rawQuery = str;
                this.val$targetBox = linearLayout;
            }

            /* JADX INFO: renamed from: dev.openklimt.launcher.BetterGlobalSearchHook$LauncherSearchMorph$91$1, reason: invalid class name */
            class AnonymousClass1 implements Runnable {
                AnonymousClass1() {
                }

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (LauncherSearchMorph.this.mMediaSearchSeq.get() == AnonymousClass91.this.val$seq) {
                            final List<String> listFetchGoogleSuggestionsSync = BetterGlobalSearchHook.fetchGoogleSuggestionsSync(AnonymousClass91.this.val$rawQuery);
                            if (!listFetchGoogleSuggestionsSync.isEmpty() && LauncherSearchMorph.this.mMediaSearchSeq.get() == AnonymousClass91.this.val$seq) {
                                LauncherSearchMorph.this.activity.runOnUiThread(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.91.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (LauncherSearchMorph.this.mMediaSearchSeq.get() == AnonymousClass91.this.val$seq && !LauncherSearchMorph.this.closing) {
                                            AnonymousClass91.this.val$targetBox.removeAllViews();
                                            for (final String str : listFetchGoogleSuggestionsSync) {
                                                AnonymousClass91.this.val$targetBox.addView(LauncherSearchMorph.this.buildColorOsActionRow(LauncherSearchMorph.this.buildVectorIcon("arrow_ne", -855638017), true, 520093695, str, LauncherSearchMorph.this.tr("Google suggestion", "Подсказка Google"), AnonymousClass91.this.val$rawQuery, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.91.1.1.1
                                                    @Override // android.view.View.OnClickListener
                                                    public void onClick(View view) {
                                                        LauncherSearchMorph.this.openWebSearch(str);
                                                    }
                                                }));
                                            }
                                        }
                                    }
                                });
                            }
                        }
                    } catch (Throwable th) {
                    }
                }
            }

            @Override // java.lang.Runnable
            public void run() {
                if (LauncherSearchMorph.this.mMediaSearchSeq.get() == this.val$seq && !LauncherSearchMorph.this.closing) {
                    BetterGlobalSearchHook.sMediaSearchExec.execute(new AnonymousClass1());
                }
            }
        }

        private void startAsyncWebSuggestions(String str, int i, LinearLayout linearLayout) {
            postDelayed(new AnonymousClass91(i, str, linearLayout), 160L);
        }

        /* JADX INFO: renamed from: dev.openklimt.launcher.BetterGlobalSearchHook$LauncherSearchMorph$92, reason: invalid class name */
        class AnonymousClass92 implements Runnable {
            final /* synthetic */ String val$queryLower;
            final /* synthetic */ int val$seq;
            final /* synthetic */ LinearLayout val$targetBox;

            AnonymousClass92(int i, String str, LinearLayout linearLayout) {
                this.val$seq = i;
                this.val$queryLower = str;
                this.val$targetBox = linearLayout;
            }

            @Override // java.lang.Runnable
            public void run() {
                String string;
                if (LauncherSearchMorph.this.mMediaSearchSeq.get() == this.val$seq) {
                    final ArrayList arrayList = new ArrayList();
                    final ArrayList arrayList2 = new ArrayList();
                    final ArrayList arrayList3 = new ArrayList();
                    try {
                        LauncherApps launcherApps = (LauncherApps) LauncherSearchMorph.this.activity.getSystemService("launcherapps");
                        if (launcherApps != null && launcherApps.hasShortcutHostPermission()) {
                            LauncherApps.ShortcutQuery shortcutQuery = new LauncherApps.ShortcutQuery();
                            shortcutQuery.setQueryFlags(11);
                            List<ShortcutInfo> shortcuts = launcherApps.getShortcuts(shortcutQuery, Process.myUserHandle());
                            if (shortcuts != null) {
                                PackageManager packageManager = LauncherSearchMorph.this.activity.getPackageManager();
                                for (ShortcutInfo shortcutInfo : shortcuts) {
                                    if (LauncherSearchMorph.this.mMediaSearchSeq.get() == this.val$seq) {
                                        if (shortcutInfo != null && shortcutInfo.isEnabled()) {
                                            CharSequence shortLabel = shortcutInfo.getShortLabel();
                                            CharSequence longLabel = shortcutInfo.getLongLabel();
                                            if (shortLabel == null || shortLabel.length() <= 0) {
                                                string = longLabel != null ? longLabel.toString() : "";
                                            } else {
                                                string = shortLabel.toString();
                                            }
                                            if (!string.isEmpty() && string.toLowerCase(Locale.ROOT).contains(this.val$queryLower)) {
                                                String string2 = shortcutInfo.getPackage();
                                                try {
                                                    string2 = packageManager.getApplicationLabel(packageManager.getApplicationInfo(shortcutInfo.getPackage(), 0)).toString();
                                                } catch (Throwable th) {
                                                }
                                                Drawable applicationIcon = null;
                                                try {
                                                    applicationIcon = launcherApps.getShortcutIconDrawable(shortcutInfo, 480);
                                                } catch (Throwable th2) {
                                                }
                                                if (applicationIcon == null) {
                                                    try {
                                                        applicationIcon = packageManager.getApplicationIcon(shortcutInfo.getPackage());
                                                    } catch (Throwable th3) {
                                                    }
                                                }
                                                arrayList.add(shortcutInfo);
                                                arrayList2.add(string2);
                                                arrayList3.add(applicationIcon);
                                                if (arrayList.size() >= 4) {
                                                    break;
                                                }
                                            }
                                        }
                                    } else {
                                        return;
                                    }
                                }
                            } else {
                                return;
                            }
                        } else {
                            return;
                        }
                    } catch (Throwable th4) {
                    }
                    if (!arrayList.isEmpty() && LauncherSearchMorph.this.mMediaSearchSeq.get() == this.val$seq) {
                        LauncherSearchMorph.this.activity.runOnUiThread(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.92.1
                            @Override // java.lang.Runnable
                            public void run() {
                                String string3;
                                if (LauncherSearchMorph.this.mMediaSearchSeq.get() == AnonymousClass92.this.val$seq && !LauncherSearchMorph.this.closing) {
                                    AnonymousClass92.this.val$targetBox.removeAllViews();
                                    AnonymousClass92.this.val$targetBox.addView(LauncherSearchMorph.this.buildSectionHeader(LauncherSearchMorph.this.tr("App Shortcuts", "Быстрые действия")));
                                    final LauncherApps launcherApps2 = (LauncherApps) LauncherSearchMorph.this.activity.getSystemService("launcherapps");
                                    int i = 0;
                                    while (true) {
                                        int i2 = i;
                                        if (i2 < arrayList.size()) {
                                            final ShortcutInfo shortcutInfo2 = (ShortcutInfo) arrayList.get(i2);
                                            CharSequence shortLabel2 = shortcutInfo2.getShortLabel();
                                            CharSequence longLabel2 = shortcutInfo2.getLongLabel();
                                            if (shortLabel2 == null || shortLabel2.length() <= 0) {
                                                string3 = longLabel2 != null ? longLabel2.toString() : "";
                                            } else {
                                                string3 = shortLabel2.toString();
                                            }
                                            String str = (String) arrayList2.get(i2);
                                            Drawable drawable = (Drawable) arrayList3.get(i2);
                                            LinearLayout linearLayout = new LinearLayout(LauncherSearchMorph.this.activity);
                                            linearLayout.setOrientation(0);
                                            linearLayout.setGravity(LauncherSearchMorph.PILL_BLUR_STEPS);
                                            linearLayout.setPadding(BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 10.0f), BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 8.0f), BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 10.0f), BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 8.0f));
                                            GradientDrawable gradientDrawable = new GradientDrawable();
                                            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 14.0f));
                                            gradientDrawable.setColor(LauncherSearchMorph.this.colorCardBg);
                                            linearLayout.setBackground(gradientDrawable);
                                            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                                            layoutParams.bottomMargin = BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 6.0f);
                                            linearLayout.setLayoutParams(layoutParams);
                                            ImageView imageView = new ImageView(LauncherSearchMorph.this.activity);
                                            if (drawable != null) {
                                                imageView.setImageDrawable(drawable);
                                            }
                                            linearLayout.addView(imageView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 34.0f), BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 34.0f)));
                                            LinearLayout linearLayout2 = new LinearLayout(LauncherSearchMorph.this.activity);
                                            linearLayout2.setOrientation(1);
                                            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                                            layoutParams2.leftMargin = BetterGlobalSearchHook.dp(LauncherSearchMorph.this.activity, 12.0f);
                                            TextView textView = new TextView(LauncherSearchMorph.this.activity);
                                            textView.setText(string3);
                                            textView.setTextSize(2, 14.5f);
                                            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
                                            textView.setTextColor(LauncherSearchMorph.this.colorTextPrimary);
                                            textView.setSingleLine(true);
                                            textView.setEllipsize(TextUtils.TruncateAt.END);
                                            linearLayout2.addView(textView);
                                            TextView textView2 = new TextView(LauncherSearchMorph.this.activity);
                                            textView2.setText(str);
                                            textView2.setTextSize(2, 12.0f);
                                            textView2.setTextColor(LauncherSearchMorph.this.colorTextSecondary);
                                            textView2.setSingleLine(true);
                                            textView2.setEllipsize(TextUtils.TruncateAt.END);
                                            linearLayout2.addView(textView2);
                                            linearLayout.addView(linearLayout2, layoutParams2);
                                            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.92.1.1
                                                @Override // android.view.View.OnClickListener
                                                public void onClick(View view) {
                                                    LauncherSearchMorph.this.saveCurrentQueryToHistory();
                                                    try {
                                                        if (launcherApps2 != null) {
                                                            launcherApps2.startShortcut(shortcutInfo2, null, null);
                                                        }
                                                    } catch (Throwable th5) {
                                                    }
                                                    LauncherSearchMorph.this.collapse();
                                                }
                                            });
                                            AnonymousClass92.this.val$targetBox.addView(linearLayout);
                                            i = i2 + 1;
                                        } else {
                                            return;
                                        }
                                    }
                                }
                            }
                        });
                    }
                }
            }
        }

        private void startAsyncShortcutsSearch(String str, int i, LinearLayout linearLayout) {
            if (Build.VERSION.SDK_INT >= 25) {
                BetterGlobalSearchHook.sMediaSearchExec.execute(new AnonymousClass92(i, str, linearLayout));
            }
        }

        /* JADX INFO: renamed from: dev.openklimt.launcher.BetterGlobalSearchHook$LauncherSearchMorph$93, reason: invalid class name */
        class AnonymousClass93 implements Runnable {
            final /* synthetic */ String val$queryLower;
            final /* synthetic */ int val$seq;
            final /* synthetic */ LinearLayout val$targetBox;

            AnonymousClass93(int i, String str, LinearLayout linearLayout) {
                this.val$seq = i;
                this.val$queryLower = str;
                this.val$targetBox = linearLayout;
            }

            @Override // java.lang.Runnable
            public void run() {
                Cursor cursor;
                Cursor cursor2;
                if (LauncherSearchMorph.this.mMediaSearchSeq.get() != this.val$seq) {
                    return;
                }
                final ArrayList arrayList = new ArrayList();
                final ArrayList arrayList2 = new ArrayList();
                String str = "%" + this.val$queryLower + "%";
                Cursor cursor3 = null;
                try {
                    try {
                        Cursor cursorQuery = LauncherSearchMorph.this.activity.getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, new String[]{"_id", "title", "artist", "mime_type"}, "LOWER(title) LIKE ? OR LOWER(artist) LIKE ? OR LOWER(_display_name) LIKE ?", new String[]{str, str, str}, "date_modified DESC");
                        if (cursorQuery != null) {
                            while (cursorQuery.moveToNext() && arrayList.size() < 4) {
                                try {
                                    if (LauncherSearchMorph.this.mMediaSearchSeq.get() != this.val$seq) {
                                        if (cursorQuery != null) {
                                            try {
                                                cursorQuery.close();
                                                return;
                                            } catch (Throwable th) {
                                                return;
                                            }
                                        }
                                        return;
                                    }
                                    long j = cursorQuery.getLong(0);
                                    String string = cursorQuery.getString(1);
                                    String string2 = cursorQuery.getString(2);
                                    String string3 = cursorQuery.getString(3);
                                    if (string != null && !string.isEmpty()) {
                                        Uri uriWithAppendedId = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, j);
                                        if (string2 == null || string2.isEmpty() || "<unknown>".equals(string2)) {
                                            string2 = LauncherSearchMorph.this.tr("Audio track", "Аудиозапись");
                                        }
                                        if (string3 == null) {
                                            string3 = "audio/*";
                                        }
                                        arrayList.add(new MediaResult("♪", string, string2, uriWithAppendedId, string3));
                                    }
                                } catch (Throwable th2) {
                                    cursor = cursorQuery;
                                    if (cursor != null) {
                                        try {
                                            cursor.close();
                                        } catch (Throwable th3) {
                                        }
                                    }
                                }
                            }
                        }
                        if (cursorQuery != null) {
                            try {
                                cursorQuery.close();
                            } catch (Throwable th4) {
                            }
                        }
                    } catch (Throwable th5) {
                        if (0 != 0) {
                            try {
                                cursor3.close();
                            } catch (Throwable th6) {
                            }
                        }
                        throw th5;
                    }
                } catch (Throwable th7) {
                    cursor = null;
                }
                if (LauncherSearchMorph.this.mMediaSearchSeq.get() == this.val$seq) {
                    Cursor cursor4 = null;
                    try {
                        try {
                            Cursor cursorQuery2 = LauncherSearchMorph.this.activity.getContentResolver().query(MediaStore.Files.getContentUri("external"), new String[]{"_id", "_display_name", "mime_type", "_size", "media_type"}, "LOWER(_display_name) LIKE ? AND _size > 0 AND media_type != 2", new String[]{str}, "date_modified DESC");
                            if (cursorQuery2 != null) {
                                while (cursorQuery2.moveToNext() && arrayList2.size() < 5) {
                                    try {
                                        if (LauncherSearchMorph.this.mMediaSearchSeq.get() != this.val$seq) {
                                            if (cursorQuery2 != null) {
                                                try {
                                                    cursorQuery2.close();
                                                    return;
                                                } catch (Throwable th8) {
                                                    return;
                                                }
                                            }
                                            return;
                                        }
                                        long j2 = cursorQuery2.getLong(0);
                                        String string4 = cursorQuery2.getString(1);
                                        String string5 = cursorQuery2.getString(2);
                                        long j3 = cursorQuery2.getLong(3);
                                        int i = cursorQuery2.getInt(4);
                                        if (string4 != null && !string4.isEmpty()) {
                                            Uri contentUri = MediaStore.Files.getContentUri("external");
                                            if (i == 1) {
                                                contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                                            } else if (i == 3) {
                                                contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                                            }
                                            Uri uriWithAppendedId2 = ContentUris.withAppendedId(contentUri, j2);
                                            String str2 = "📄";
                                            String lowerCase = string4.toLowerCase(Locale.ROOT);
                                            if (i == 1 || lowerCase.endsWith(".jpg") || lowerCase.endsWith(".png") || lowerCase.endsWith(".webp")) {
                                                str2 = "🖼";
                                            } else if (i == 3 || lowerCase.endsWith(".mp4") || lowerCase.endsWith(".mkv")) {
                                                str2 = "🎬";
                                            } else if (lowerCase.endsWith(".apk") || lowerCase.endsWith(".zip") || lowerCase.endsWith(".rar") || lowerCase.endsWith(".7z")) {
                                                str2 = "📦";
                                            }
                                            String fileSize = LauncherSearchMorph.this.formatFileSize(j3);
                                            if (string5 == null || string5.isEmpty()) {
                                                string5 = "*/*";
                                            }
                                            arrayList2.add(new MediaResult(str2, string4, fileSize, uriWithAppendedId2, string5));
                                        }
                                    } catch (Throwable th9) {
                                        cursor2 = cursorQuery2;
                                        if (cursor2 != null) {
                                            try {
                                                cursor2.close();
                                            } catch (Throwable th10) {
                                            }
                                        }
                                    }
                                }
                            }
                            if (cursorQuery2 != null) {
                                try {
                                    cursorQuery2.close();
                                } catch (Throwable th11) {
                                }
                            }
                        } catch (Throwable th12) {
                            cursor2 = null;
                        }
                        if (LauncherSearchMorph.this.mMediaSearchSeq.get() == this.val$seq) {
                            if (arrayList.isEmpty() && arrayList2.isEmpty()) {
                                return;
                            }
                            LauncherSearchMorph.this.activity.runOnUiThread(new Runnable() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.93.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Drawable drawableBuildVectorIcon;
                                    Drawable drawableBuildVectorIcon2;
                                    if (LauncherSearchMorph.this.mMediaSearchSeq.get() == AnonymousClass93.this.val$seq && !LauncherSearchMorph.this.closing) {
                                        AnonymousClass93.this.val$targetBox.removeAllViews();
                                        if (!arrayList.isEmpty()) {
                                            AnonymousClass93.this.val$targetBox.addView(LauncherSearchMorph.this.buildColorOsSectionHeader(LauncherSearchMorph.this.tr("Music", "Музыка"), false, null));
                                            LinearLayout linearLayoutBuildColorOsResultCard = LauncherSearchMorph.this.buildColorOsResultCard();
                                            Drawable cachedPkgIcon = LauncherSearchMorph.this.getCachedPkgIcon("com.google.android.apps.youtube.music", "com.heytap.music", "com.oplus.music");
                                            for (Object objMedia : arrayList) {
                                                final MediaResult mediaResult = (MediaResult) objMedia;
                                                if (cachedPkgIcon == null || cachedPkgIcon.getConstantState() == null) {
                                                    drawableBuildVectorIcon2 = LauncherSearchMorph.this.buildVectorIcon("music", -38006);
                                                } else {
                                                    drawableBuildVectorIcon2 = cachedPkgIcon.getConstantState().newDrawable();
                                                }
                                                linearLayoutBuildColorOsResultCard.addView(LauncherSearchMorph.this.buildColorOsActionRow(drawableBuildVectorIcon2, cachedPkgIcon == null, 654260063, mediaResult.title, mediaResult.subtitle, AnonymousClass93.this.val$queryLower, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.93.1.1
                                                    @Override // android.view.View.OnClickListener
                                                    public void onClick(View view) {
                                                        LauncherSearchMorph.this.openMediaUri(mediaResult.uri, mediaResult.mimeType);
                                                    }
                                                }));
                                            }
                                            AnonymousClass93.this.val$targetBox.addView(linearLayoutBuildColorOsResultCard);
                                        }
                                        if (!arrayList2.isEmpty()) {
                                            AnonymousClass93.this.val$targetBox.addView(LauncherSearchMorph.this.buildColorOsSectionHeader(LauncherSearchMorph.this.tr("Files", "Файлы"), false, null));
                                            LinearLayout linearLayoutBuildColorOsResultCard2 = LauncherSearchMorph.this.buildColorOsResultCard();
                                            Drawable cachedPkgIcon2 = LauncherSearchMorph.this.getCachedPkgIcon("com.coloros.filemanager", "com.oneplus.filemanager");
                                            for (Object objMedia2 : arrayList2) {
                                                final MediaResult mediaResult2 = (MediaResult) objMedia2;
                                                if (cachedPkgIcon2 == null || cachedPkgIcon2.getConstantState() == null) {
                                                    drawableBuildVectorIcon = LauncherSearchMorph.this.buildVectorIcon("file", -7686913);
                                                } else {
                                                    drawableBuildVectorIcon = cachedPkgIcon2.getConstantState().newDrawable();
                                                }
                                                linearLayoutBuildColorOsResultCard2.addView(LauncherSearchMorph.this.buildColorOsActionRow(drawableBuildVectorIcon, cachedPkgIcon2 == null, 640646390, mediaResult2.title, mediaResult2.subtitle, AnonymousClass93.this.val$queryLower, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.93.1.2
                                                    @Override // android.view.View.OnClickListener
                                                    public void onClick(View view) {
                                                        LauncherSearchMorph.this.openMediaUri(mediaResult2.uri, mediaResult2.mimeType);
                                                    }
                                                }));
                                            }
                                            AnonymousClass93.this.val$targetBox.addView(linearLayoutBuildColorOsResultCard2);
                                        }
                                    }
                                }
                            });
                        }
                    } catch (Throwable th13) {
                        if (0 != 0) {
                            try {
                                cursor4.close();
                            } catch (Throwable th14) {
                            }
                        }
                        throw th13;
                    }
                }
            }
        }

        private void startAsyncMediaAndFilesSearch(String str, int i, LinearLayout linearLayout) {
            BetterGlobalSearchHook.sMediaSearchExec.execute(new AnonymousClass93(i, str, linearLayout));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String formatFileSize(long j) {
            if (j < 1024) {
                return j + " B";
            }
            if (j < 1048576) {
                return String.format(Locale.US, "%.1f KB", Double.valueOf(j / 1024.0d));
            }
            return j < 1073741824 ? String.format(Locale.US, "%.1f MB", Double.valueOf(j / 1048576.0d)) : String.format(Locale.US, "%.2f GB", Double.valueOf(j / 1.073741824E9d));
        }

        private View buildToggleRow(final ToggleItem toggleItem) {
            String strTr;
            final boolean zEquals = "TORCH".equals(toggleItem.action);
            String strTr2 = tr(toggleItem.titleEn, toggleItem.titleRu);
            if (zEquals) {
                strTr = BetterGlobalSearchHook.sTorchOn ? tr("On • Tap to turn off", "Вкл • Нажмите чтобы выключить") : tr("Off • Tap to turn on", "Выкл • Нажмите чтобы включить");
            } else {
                strTr = tr(toggleItem.subEn, toggleItem.subRu);
            }
            return buildActionRow(toggleItem.glyph, strTr2, strTr, this.colorCardBg, this.colorTextPrimary, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.94
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String strTrim = LauncherSearchMorph.this.input.getText().toString().trim();
                    if (!strTrim.isEmpty()) {
                        LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                    }
                    if (zEquals) {
                        LauncherSearchMorph.this.toggleFlashlight();
                        LauncherSearchMorph.this.refreshResults();
                    } else {
                        LauncherSearchMorph.this.openSystemSetting(toggleItem.action);
                    }
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void toggleFlashlight() {
            String[] cameraIdList;
            try {
                CameraManager cameraManager = (CameraManager) this.activity.getSystemService("camera");
                if (cameraManager != null && (cameraIdList = cameraManager.getCameraIdList()) != null && cameraIdList.length > 0) {
                    boolean z = !BetterGlobalSearchHook.sTorchOn;
                    cameraManager.setTorchMode(cameraIdList[0], z);
                    boolean unused = BetterGlobalSearchHook.sTorchOn = z;
                    Toast.makeText(this.activity, z ? tr("Flashlight ON", "Фонарик ВКЛ") : tr("Flashlight OFF", "Фонарик ВЫКЛ"), 0).show();
                }
            } catch (Throwable th) {
                Toast.makeText(this.activity, tr("Cannot toggle flashlight", "Не удалось переключить фонарик"), 0).show();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openSystemSetting(String str) {
            try {
                Intent intent = new Intent(str);
                intent.addFlags(268435456);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
                try {
                    Intent intent2 = new Intent("android.settings.SETTINGS");
                    intent2.addFlags(268435456);
                    this.activity.startActivity(intent2);
                } catch (Throwable th2) {
                }
            }
            collapse();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openMediaUri(Uri uri, String str) {
            String strTrim = this.input.getText().toString().trim();
            if (!strTrim.isEmpty()) {
                pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
            }
            try {
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setDataAndType(uri, str);
                intent.addFlags(268435457);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
                try {
                    Intent intent2 = new Intent("android.intent.action.VIEW", uri);
                    intent2.addFlags(268435457);
                    this.activity.startActivity(intent2);
                } catch (Throwable th2) {
                }
            }
            collapse();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openPlayStoreSearch(String str) {
            pushToList(BetterGlobalSearchHook.KEY_HISTORY, str, BetterGlobalSearchHook.MAX_HISTORY);
            try {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("market://search?q=" + Uri.encode(str)));
                intent.addFlags(268435456);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
                try {
                    Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse("https://play.google.com/store/search?q=" + Uri.encode(str)));
                    intent2.addFlags(268435456);
                    this.activity.startActivity(intent2);
                } catch (Throwable th2) {
                }
            }
            collapse();
        }

        private View buildActionRow(String str, String str2, String str3, int i, int i2, View.OnClickListener onClickListener) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 9.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 9.0f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 18.0f));
            gradientDrawable.setColor(i);
            linearLayout.setBackground(gradientDrawable);
            TextView textView = new TextView(this.activity);
            textView.setText(str);
            textView.setTextSize(2, 16.0f);
            textView.setGravity(17);
            textView.setTextColor(i2);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 11.0f));
            gradientDrawable2.setColor(this.isDark ? 587202559 : 335544320);
            textView.setBackground(gradientDrawable2);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 34.0f), BetterGlobalSearchHook.dp(this.activity, 34.0f)));
            LinearLayout linearLayout2 = new LinearLayout(this.activity);
            linearLayout2.setOrientation(1);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.leftMargin = BetterGlobalSearchHook.dp(this.activity, 11.0f);
            TextView textView2 = new TextView(this.activity);
            textView2.setText(str2);
            textView2.setTextSize(2, 14.5f);
            textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView2.setTextColor(i2);
            textView2.setMaxLines(1);
            textView2.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView2);
            if (str3 != null && !str3.isEmpty()) {
                TextView textView3 = new TextView(this.activity);
                textView3.setText(str3);
                textView3.setTextSize(2, 11.5f);
                textView3.setTextColor(this.colorTextSecondary);
                textView3.setMaxLines(1);
                textView3.setEllipsize(TextUtils.TruncateAt.END);
                linearLayout2.addView(textView3);
            }
            linearLayout.addView(linearLayout2, layoutParams);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 7.0f);
            linearLayout.setLayoutParams(layoutParams2);
            linearLayout.setOnClickListener(onClickListener);
            return linearLayout;
        }

        private View buildAppRow(final AppItem appItem) {
            LinearLayout linearLayout = new LinearLayout(this.activity);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(PILL_BLUR_STEPS);
            linearLayout.setPadding(BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 9.0f), BetterGlobalSearchHook.dp(this.activity, 12.0f), BetterGlobalSearchHook.dp(this.activity, 9.0f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(BetterGlobalSearchHook.dp(this.activity, 18.0f));
            gradientDrawable.setColor(this.colorCardBg);
            linearLayout.setBackground(gradientDrawable);
            ImageView imageView = new ImageView(this.activity);
            if (appItem.icon != null) {
                imageView.setImageDrawable(appItem.icon);
            }
            linearLayout.addView(imageView, new LinearLayout.LayoutParams(BetterGlobalSearchHook.dp(this.activity, 36.0f), BetterGlobalSearchHook.dp(this.activity, 36.0f)));
            TextView textView = new TextView(this.activity);
            textView.setText(appItem.label);
            textView.setTextSize(2, 15.0f);
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView.setTextColor(this.colorTextPrimary);
            textView.setMaxLines(1);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.leftMargin = BetterGlobalSearchHook.dp(this.activity, 12.0f);
            linearLayout.addView(textView, layoutParams);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.bottomMargin = BetterGlobalSearchHook.dp(this.activity, 7.0f);
            linearLayout.setLayoutParams(layoutParams2);
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.95
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String strTrim = LauncherSearchMorph.this.input.getText().toString().trim();
                    if (!strTrim.isEmpty()) {
                        LauncherSearchMorph.this.pushToList(BetterGlobalSearchHook.KEY_HISTORY, strTrim, BetterGlobalSearchHook.MAX_HISTORY);
                    }
                    LauncherSearchMorph.this.launchApp(appItem);
                }
            });
            return linearLayout;
        }

        private View buildWebSearchRow(final String str) {
            return buildActionRow("🔍", tr("Search Google for \"", "Искать в Google: \"") + str + "\"", "google.com", this.isDark ? 858750198 : 571107071, this.isDark ? -7686913 : -16095489, new View.OnClickListener() { // from class: dev.openklimt.launcher.BetterGlobalSearchHook.LauncherSearchMorph.96
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    LauncherSearchMorph.this.openWebSearch(str);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void launchApp(AppItem appItem) {
            pushToList(BetterGlobalSearchHook.KEY_RECENT_APPS, appItem.packageName, BetterGlobalSearchHook.MAX_RECENT_APPS);
            try {
                Intent intent = new Intent("android.intent.action.MAIN");
                intent.addCategory("android.intent.category.LAUNCHER");
                intent.setClassName(appItem.packageName, appItem.className);
                intent.addFlags(270532608);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
                try {
                    Intent launchIntentForPackage = this.activity.getPackageManager().getLaunchIntentForPackage(appItem.packageName);
                    if (launchIntentForPackage != null) {
                        this.activity.startActivity(launchIntentForPackage);
                    }
                } catch (Throwable th2) {
                }
            }
            collapse();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void openWebSearch(String str) {
            pushToList(BetterGlobalSearchHook.KEY_HISTORY, str, BetterGlobalSearchHook.MAX_HISTORY);
            try {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("https://www.google.com/search?q=" + Uri.encode(str)));
                intent.addFlags(268435456);
                this.activity.startActivity(intent);
            } catch (Throwable th) {
            }
            collapse();
        }
    }

    private static final class MediaResult {
        final String glyph;
        final String mimeType;
        final String subtitle;
        final String title;
        final Uri uri;

        MediaResult(String str, String str2, String str3, Uri uri, String str4) {
            this.glyph = str;
            this.title = str2;
            this.subtitle = str3;
            this.uri = uri;
            this.mimeType = str4;
        }
    }
}
