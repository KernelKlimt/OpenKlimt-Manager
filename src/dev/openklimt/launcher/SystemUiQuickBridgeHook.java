package dev.openklimt.launcher;

import android.app.Application;
import android.app.WallpaperColors;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.Rating;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SystemUiQuickBridgeHook {
    public static final String ACTION_MEDIA_CMD = "dev.openklimt.ACTION_MEDIA_CMD";
    public static final String ACTION_MEDIA_STATE = "dev.openklimt.ACTION_MEDIA_STATE";
    public static final String ACTION_QS_QUERY = "dev.openklimt.ACTION_QS_QUERY";
    public static final String ACTION_QS_STATE = "dev.openklimt.ACTION_QS_STATE";
    public static final String ACTION_QS_TOGGLE = "dev.openklimt.ACTION_QS_TOGGLE";
    private static final String TAG = "[OpenKlimtSysUiBridge] ";
    private static volatile boolean sInstalled = false;
    private static volatile boolean sTorchOn = false;
    private static String sTorchCameraId = null;
    private static volatile Context sAppContext = null;
    private static volatile int sLastMediaGlowColor = 0;
    private static volatile String sLastMediaTrackKey = "";
    private static volatile long sWifiPendingUntilMs = 0;
    private static volatile boolean sWifiPendingValue = false;
    private static volatile long sBtPendingUntilMs = 0;
    private static volatile boolean sBtPendingValue = false;
    private static volatile MediaController sObservedMc = null;
    private static volatile MediaController.Callback sObservedCb = null;

    public static void init(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if ("com.android.systemui".equals(loadPackageParam.packageName)) {
            try {
                XposedHelpers.findAndHookMethod(Application.class, "onCreate", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.1
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Context context = (Context) methodHookParam.thisObject;
                        if (context != null) {
                            Context unused = SystemUiQuickBridgeHook.sAppContext = context.getApplicationContext();
                            SystemUiQuickBridgeHook.installBridge(SystemUiQuickBridgeHook.sAppContext);
                        }
                    }
                }});
                try {
                    XposedHelpers.findAndHookMethod("com.oplus.systemui.qs.media.multilight.OplusQsMediaBackgroundDrawable", loadPackageParam.classLoader, "applyShadowAndOutlineLight", new Object[]{Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.2
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            try {
                                int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                                if (iIntValue != 0 && iIntValue != SystemUiQuickBridgeHook.sLastMediaGlowColor) {
                                    int unused = SystemUiQuickBridgeHook.sLastMediaGlowColor = iIntValue;
                                    if (SystemUiQuickBridgeHook.sAppContext != null) {
                                        SystemUiQuickBridgeHook.broadcastMediaState(SystemUiQuickBridgeHook.sAppContext);
                                    }
                                }
                            } catch (Throwable th) {
                            }
                        }
                    }});
                } catch (Throwable th) {
                }
                try {
                    XposedHelpers.findAndHookMethod("com.oplus.systemui.qs.media.multilight.OplusMediaItemBackgroundDrawable", loadPackageParam.classLoader, "applyShadowAndOutlineLight", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.3
                        protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                            try {
                                int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                                if (iIntValue != 0 && iIntValue != SystemUiQuickBridgeHook.sLastMediaGlowColor) {
                                    int unused = SystemUiQuickBridgeHook.sLastMediaGlowColor = iIntValue;
                                    if (SystemUiQuickBridgeHook.sAppContext != null) {
                                        SystemUiQuickBridgeHook.broadcastMediaState(SystemUiQuickBridgeHook.sAppContext);
                                    }
                                }
                            } catch (Throwable th2) {
                            }
                        }
                    }});
                } catch (Throwable th2) {
                }
            } catch (Throwable th3) {
                XposedBridge.log("[OpenKlimtSysUiBridge] hook error: " + th3);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized void installBridge(final Context context) {
        if (!sInstalled && context != null) {
            sInstalled = true;
            final Handler handler = new Handler(Looper.getMainLooper());
            try {
                CameraManager cameraManager = (CameraManager) context.getSystemService("camera");
                if (cameraManager != null) {
                    for (String str : cameraManager.getCameraIdList()) {
                        if (Boolean.TRUE.equals((Boolean) cameraManager.getCameraCharacteristics(str).get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) {
                            sTorchCameraId = str;
                            break;
                        }
                    }
                    cameraManager.registerTorchCallback(new CameraManager.TorchCallback() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.4
                        @Override // android.hardware.camera2.CameraManager.TorchCallback
                        public void onTorchModeChanged(String str2, boolean z) {
                            if (SystemUiQuickBridgeHook.sTorchCameraId == null || SystemUiQuickBridgeHook.sTorchCameraId.equals(str2)) {
                                boolean unused = SystemUiQuickBridgeHook.sTorchOn = z;
                                SystemUiQuickBridgeHook.broadcastQsState(context);
                            }
                        }
                    }, handler);
                }
            } catch (Throwable th) {
            }
            BroadcastReceiver broadcastReceiver = new BroadcastReceiver() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.5
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context2, Intent intent) {
                    if (intent != null && intent.getAction() != null) {
                        String action = intent.getAction();
                        if (SystemUiQuickBridgeHook.ACTION_QS_QUERY.equals(action)) {
                            SystemUiQuickBridgeHook.broadcastQsState(context);
                            SystemUiQuickBridgeHook.broadcastMediaState(context);
                            return;
                        }
                        if (SystemUiQuickBridgeHook.ACTION_QS_TOGGLE.equals(action)) {
                            SystemUiQuickBridgeHook.handleToggle(context, intent.getStringExtra("toggle"), handler);
                            return;
                        }
                        if (SystemUiQuickBridgeHook.ACTION_MEDIA_CMD.equals(action)) {
                            SystemUiQuickBridgeHook.handleMediaCmd(context, intent.getStringExtra("cmd"), intent.getLongExtra("pos", -1L), handler);
                            return;
                        }
                        if ("android.net.wifi.WIFI_STATE_CHANGED".equals(action)) {
                            int intExtra = intent.getIntExtra("wifi_state", 4);
                            if (intExtra == 3 || intExtra == 1) {
                                long unused = SystemUiQuickBridgeHook.sWifiPendingUntilMs = 0L;
                                SystemUiQuickBridgeHook.broadcastQsState(context, Boolean.valueOf(intExtra == 3), null, null, null);
                                return;
                            }
                            return;
                        }
                        if ("android.bluetooth.adapter.action.STATE_CHANGED".equals(action)) {
                            int intExtra2 = intent.getIntExtra("android.bluetooth.adapter.extra.STATE", Integer.MIN_VALUE);
                            if (intExtra2 == 12 || intExtra2 == 10) {
                                long unused2 = SystemUiQuickBridgeHook.sBtPendingUntilMs = 0L;
                                SystemUiQuickBridgeHook.broadcastQsState(context, null, Boolean.valueOf(intExtra2 == 12), null, null);
                                return;
                            }
                            return;
                        }
                        if ("android.media.RINGER_MODE_CHANGED".equals(action)) {
                            SystemUiQuickBridgeHook.broadcastQsState(context);
                        }
                    }
                }
            };
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ACTION_QS_TOGGLE);
            intentFilter.addAction(ACTION_QS_QUERY);
            intentFilter.addAction(ACTION_MEDIA_CMD);
            intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
            intentFilter.addAction("android.bluetooth.adapter.action.STATE_CHANGED");
            intentFilter.addAction("android.media.RINGER_MODE_CHANGED");
            try {
                if (Build.VERSION.SDK_INT >= 33) {
                    XposedHelpers.callMethod(context, "registerReceiver", new Class[]{BroadcastReceiver.class, IntentFilter.class, Integer.TYPE}, new Object[]{broadcastReceiver, intentFilter, 2});
                } else {
                    context.registerReceiver(broadcastReceiver, intentFilter);
                }
                XposedBridge.log("[OpenKlimtSysUiBridge] bridge registered in SystemUI");
            } catch (Throwable th2) {
                XposedBridge.log("[OpenKlimtSysUiBridge] registerReceiver error: " + th2);
            }
        }
    }

    private static boolean isWifiEnabledOrEnabling(Context context) {
        if (SystemClock.elapsedRealtime() < sWifiPendingUntilMs) {
            return sWifiPendingValue;
        }
        WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
        if (wifiManager != null) {
            int wifiState = wifiManager.getWifiState();
            return wifiState == 3 || wifiState == 2;
        }
        return false;
    }

    private static boolean isBluetoothEnabledOrTurningOn() {
        if (SystemClock.elapsedRealtime() < sBtPendingUntilMs) {
            return sBtPendingValue;
        }
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter == null) {
                return false;
            }
            int state = defaultAdapter.getState();
            return state == 12 || state == 11;
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:60:0x0102  */
    public static void handleToggle(final Context context, String str, Handler handler) {
        Integer numValueOf = null;
        Boolean bool = null;
        Boolean bool2 = null;
        Boolean bool3 = null;
        AudioManager audioManager;
        Boolean boolValueOf;
        String[] cameraIdList;
        Boolean boolValueOf2;
        Boolean boolValueOf3;
        int i = 1;
        if (str != null) {
            try {
                if ("wifi".equals(str)) {
                    WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
                    if (wifiManager != null) {
                        boolean z = isWifiEnabledOrEnabling(context) ? false : true;
                        sWifiPendingValue = z;
                        sWifiPendingUntilMs = SystemClock.elapsedRealtime() + 1800;
                        wifiManager.setWifiEnabled(z);
                        boolValueOf3 = Boolean.valueOf(z);
                    } else {
                        boolValueOf3 = null;
                    }
                    numValueOf = null;
                    bool = null;
                    bool2 = null;
                    bool3 = boolValueOf3;
                } else if ("bt".equals(str)) {
                    BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
                    if (defaultAdapter != null) {
                        boolean z2 = isBluetoothEnabledOrTurningOn() ? false : true;
                        sBtPendingValue = z2;
                        sBtPendingUntilMs = SystemClock.elapsedRealtime() + 2000;
                        if (z2) {
                            defaultAdapter.enable();
                        } else {
                            defaultAdapter.disable();
                        }
                        boolValueOf2 = Boolean.valueOf(z2);
                    } else {
                        boolValueOf2 = null;
                    }
                    numValueOf = null;
                    bool = null;
                    bool2 = boolValueOf2;
                    bool3 = null;
                } else if ("torch".equals(str)) {
                    CameraManager cameraManager = (CameraManager) context.getSystemService("camera");
                    if (cameraManager == null) {
                        boolValueOf = null;
                    } else {
                        String str2 = sTorchCameraId;
                        if (str2 == null && (cameraIdList = cameraManager.getCameraIdList()) != null && cameraIdList.length > 0) {
                            str2 = cameraIdList[0];
                        }
                        if (str2 != null) {
                            boolean z3 = sTorchOn ? false : true;
                            cameraManager.setTorchMode(str2, z3);
                            sTorchOn = z3;
                            boolValueOf = Boolean.valueOf(z3);
                        } else {
                            boolValueOf = null;
                        }
                    }
                    numValueOf = null;
                    bool = boolValueOf;
                    bool2 = null;
                    bool3 = null;
                } else if (!"ringer".equals(str) || (audioManager = (AudioManager) context.getSystemService("audio")) == null) {
                    numValueOf = null;
                    bool = null;
                    bool2 = null;
                    bool3 = null;
                } else {
                    int ringerMode = audioManager.getRingerMode();
                    if (ringerMode != 2) {
                        i = ringerMode == 1 ? 0 : 2;
                    }
                    audioManager.setRingerMode(i);
                    numValueOf = Integer.valueOf(i);
                    bool = null;
                    bool2 = null;
                    bool3 = null;
                }
            } catch (Throwable th) {
                XposedBridge.log("[OpenKlimtSysUiBridge] toggle " + str + " error: " + th);
            }
            broadcastQsState(context, bool3, bool2, bool, numValueOf);
            handler.postDelayed(new Runnable() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.6
                @Override // java.lang.Runnable
                public void run() {
                    SystemUiQuickBridgeHook.broadcastQsState(context);
                }
            }, 1200L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void broadcastQsState(Context context) {
        broadcastQsState(context, null, null, null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void broadcastQsState(Context context, Boolean bool, Boolean bool2, Boolean bool3, Integer num) {
        int ringerMode;
        try {
            boolean zBooleanValue = bool != null ? bool.booleanValue() : isWifiEnabledOrEnabling(context);
            boolean zBooleanValue2 = bool2 != null ? bool2.booleanValue() : isBluetoothEnabledOrTurningOn();
            boolean zBooleanValue3 = bool3 != null ? bool3.booleanValue() : sTorchOn;
            if (num != null) {
                ringerMode = num.intValue();
            } else {
                try {
                    AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                    ringerMode = audioManager != null ? audioManager.getRingerMode() : 2;
                } catch (Throwable th) {
                    ringerMode = 2;
                }
            }
            Intent intent = new Intent(ACTION_QS_STATE);
            intent.setPackage("com.android.launcher");
            intent.putExtra("wifi", zBooleanValue);
            intent.putExtra("bt", zBooleanValue2);
            intent.putExtra("torch", zBooleanValue3);
            intent.putExtra("ringer", ringerMode);
            context.sendBroadcast(intent);
        } catch (Throwable th2) {
        }
    }

    private static MediaController getActiveController(Context context) {
        List<MediaController> activeSessions;
        MediaSessionManager mediaSessionManager = (MediaSessionManager) context.getSystemService("media_session");
        if (mediaSessionManager != null && (activeSessions = mediaSessionManager.getActiveSessions(null)) != null && !activeSessions.isEmpty()) {
            for (MediaController mediaController : activeSessions) {
                PlaybackState playbackState = mediaController.getPlaybackState();
                if (playbackState != null && playbackState.getState() == 3) {
                    return mediaController;
                }
            }
            return activeSessions.get(0);
        }
        return null;
    }

    private static void ensureMediaControllerCallback(final Context context, MediaController mediaController) {
        if (mediaController != null && context != null) {
            try {
                if (sObservedMc == null || sObservedMc.getSessionToken() == null || !sObservedMc.getSessionToken().equals(mediaController.getSessionToken())) {
                    if (sObservedMc != null && sObservedCb != null) {
                        try {
                            sObservedMc.unregisterCallback(sObservedCb);
                        } catch (Throwable th) {
                        }
                    }
                    MediaController.Callback callback = new MediaController.Callback() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.7
                        @Override // android.media.session.MediaController.Callback
                        public void onPlaybackStateChanged(PlaybackState playbackState) {
                            SystemUiQuickBridgeHook.broadcastMediaState(context);
                        }

                        @Override // android.media.session.MediaController.Callback
                        public void onMetadataChanged(MediaMetadata mediaMetadata) {
                            SystemUiQuickBridgeHook.broadcastMediaState(context);
                        }
                    };
                    mediaController.registerCallback(callback, new Handler(Looper.getMainLooper()));
                    sObservedMc = mediaController;
                    sObservedCb = callback;
                }
            } catch (Throwable th2) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleMediaCmd(final Context context, String str, long j, Handler handler) {
        boolean z;
        boolean z2;
        int i;
        boolean z3 = false;
        if (str != null) {
            MediaController activeController = getActiveController(context);
            if (activeController != null) {
                ensureMediaControllerCallback(context, activeController);
            }
            if (activeController != null) {
                try {
                    MediaController.TransportControls transportControls = activeController.getTransportControls();
                    if ("prev".equals(str)) {
                        transportControls.skipToPrevious();
                        z = true;
                    } else if ("next".equals(str)) {
                        transportControls.skipToNext();
                        z = true;
                    } else if ("play_pause".equals(str)) {
                        PlaybackState playbackState = activeController.getPlaybackState();
                        if (playbackState != null && playbackState.getState() == 3) {
                            transportControls.pause();
                        } else {
                            transportControls.play();
                        }
                        z = true;
                    } else if ("seek".equals(str) && j >= 0) {
                        transportControls.seekTo(j);
                        z = true;
                    } else if ("like".equals(str) || "shuffle".equals(str)) {
                        boolean zEquals = "like".equals(str);
                        PlaybackState playbackState2 = activeController.getPlaybackState();
                        if (playbackState2 != null && playbackState2.getCustomActions() != null) {
                            Iterator<PlaybackState.CustomAction> it = playbackState2.getCustomActions().iterator();
                            while (true) {
                                if (!it.hasNext()) {
                                    z = false;
                                    break;
                                }
                                PlaybackState.CustomAction next = it.next();
                                String lowerCase = (next.getAction() + " " + ((Object) next.getName())).toLowerCase(Locale.US);
                                if (zEquals) {
                                    z2 = lowerCase.contains("thumb") || lowerCase.contains("like") || lowerCase.contains("heart") || lowerCase.contains("fav") || lowerCase.contains("rating") || lowerCase.contains("love");
                                } else {
                                    z2 = lowerCase.contains("shuffle") || lowerCase.contains("random");
                                }
                                if (z2) {
                                    transportControls.sendCustomAction(next, (Bundle) null);
                                    z = true;
                                    break;
                                }
                            }
                        } else {
                            z = false;
                        }
                        if (!z && zEquals) {
                            try {
                                MediaMetadata metadata = activeController.getMetadata();
                                Rating rating = metadata != null ? metadata.getRating("android.media.metadata.USER_RATING") : null;
                                transportControls.setRating(Rating.newThumbRating(rating != null && (rating.isThumbUp() || rating.hasHeart()) ? false : true));
                                z = true;
                            } catch (Throwable th) {
                            }
                        }
                    } else {
                        z = false;
                    }
                    z3 = z;
                } catch (Throwable th2) {
                }
            }
            if (!z3) {
                try {
                    AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                    if (audioManager != null) {
                        if ("prev".equals(str)) {
                            i = 88;
                        } else if ("next".equals(str)) {
                            i = 87;
                        } else {
                            i = "play_pause".equals(str) ? 85 : -1;
                        }
                        if (i != -1) {
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            audioManager.dispatchMediaKeyEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, 0, i, 0));
                            audioManager.dispatchMediaKeyEvent(new KeyEvent(jUptimeMillis, jUptimeMillis, 1, i, 0));
                        }
                    }
                } catch (Throwable th3) {
                }
            }
            Runnable runnable = new Runnable() { // from class: dev.openklimt.launcher.SystemUiQuickBridgeHook.8
                @Override // java.lang.Runnable
                public void run() {
                    SystemUiQuickBridgeHook.broadcastMediaState(context);
                }
            };
            handler.postDelayed(runnable, 220L);
            handler.postDelayed(runnable, 650L);
            handler.postDelayed(runnable, 1300L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:120:0x02ea  */
    /* JADX WARN: Code duplicated, block: B:148:0x034b  */
    /* JADX WARN: Code duplicated, block: B:151:0x00ed A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:58:0x00f3 A[Catch: Throwable -> 0x033f, TryCatch #1 {Throwable -> 0x033f, blocks: (B:56:0x00ed, B:58:0x00f3, B:60:0x00fb, B:62:0x0101), top: B:151:0x00ed }] */
    public static void broadcastMediaState(Context context) {
        boolean z;
        long position;
        int iIntValue;
        MediaMetadata metadata;
        Rating rating;
        try {
            MediaController activeController = getActiveController(context);
            if (activeController != null) {
                ensureMediaControllerCallback(context, activeController);
            }
            Intent intent = new Intent(ACTION_MEDIA_STATE);
            intent.setPackage("com.android.launcher");
            if (activeController != null) {
                String packageName = activeController.getPackageName();
                intent.putExtra("pkg", packageName != null ? packageName : "");
                if (packageName != null && !packageName.isEmpty()) {
                    try {
                        PackageManager packageManager = context.getPackageManager();
                        CharSequence applicationLabel = packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0));
                        if (applicationLabel != null) {
                            intent.putExtra("appName", applicationLabel.toString());
                        }
                    } catch (Throwable th) {
                    }
                }
                PlaybackState playbackState = activeController.getPlaybackState();
                int state = playbackState != null ? playbackState.getState() : 0;
                boolean z2 = state == 3 || state == 6 || state == 8 || state == 10 || state == 9;
                intent.putExtra("playing", z2);
                if (playbackState != null) {
                    try {
                        if (playbackState.getCustomActions() != null) {
                            Iterator<PlaybackState.CustomAction> it = playbackState.getCustomActions().iterator();
                            while (true) {
                                if (it.hasNext()) {
                                    PlaybackState.CustomAction next = it.next();
                                    String lowerCase = (next.getAction() + " " + ((Object) next.getName())).toLowerCase(Locale.US);
                                    if (lowerCase.contains("thumb_up") || lowerCase.contains("like") || lowerCase.contains("heart")) {
                                        if (lowerCase.contains("unlike") || lowerCase.contains("remove") || lowerCase.contains("selected") || lowerCase.contains("filled") || lowerCase.contains("on")) {
                                            z = true;
                                        }
                                    }
                                } else {
                                    z = false;
                                }
                            }
                        } else {
                            z = false;
                        }
                        if (!z) {
                            try {
                                metadata = activeController.getMetadata();
                                if (metadata != null) {
                                    rating = metadata.getRating("android.media.metadata.USER_RATING");
                                } else {
                                    rating = null;
                                }
                                if (rating != null && (rating.isThumbUp() || rating.hasHeart())) {
                                    z = true;
                                }
                            } catch (Throwable th2) {
                            }
                        }
                    } catch (Throwable th3) {
                        z = false;
                    }
                } else {
                    z = false;
                    if (!z) {
                        metadata = activeController.getMetadata();
                        if (metadata != null) {
                            rating = metadata.getRating("android.media.metadata.USER_RATING");
                        } else {
                            rating = null;
                        }
                        if (rating != null) {
                            z = true;
                        }
                    }
                }
                intent.putExtra("liked", z);
                if (playbackState != null) {
                    position = playbackState.getPosition();
                    if (z2 && playbackState.getLastPositionUpdateTime() > 0) {
                        long jElapsedRealtime = SystemClock.elapsedRealtime() - playbackState.getLastPositionUpdateTime();
                        if (jElapsedRealtime > 0) {
                            position += (long) (jElapsedRealtime * playbackState.getPlaybackSpeed());
                        }
                    }
                } else {
                    position = 0;
                }
                intent.putExtra("position", Math.max(0L, position));
                MediaMetadata metadata2 = activeController.getMetadata();
                if (metadata2 != null) {
                    String string = metadata2.getString("android.media.metadata.TITLE");
                    String string2 = metadata2.getString("android.media.metadata.ARTIST");
                    if (string2 == null || string2.isEmpty()) {
                        string2 = metadata2.getString("android.media.metadata.ALBUM_ARTIST");
                    }
                    long j = metadata2.getLong("android.media.metadata.DURATION");
                    String str = string != null ? string : "";
                    String str2 = string2 != null ? string2 : "";
                    String str3 = (packageName != null ? packageName : "") + "|" + str + "|" + str2;
                    if (!str3.equals(sLastMediaTrackKey)) {
                        sLastMediaTrackKey = str3;
                        sLastMediaGlowColor = 0;
                    }
                    intent.putExtra("title", str);
                    intent.putExtra("artist", str2);
                    intent.putExtra("duration", Math.max(0L, j));
                    Bitmap bitmap = metadata2.getBitmap("android.media.metadata.ALBUM_ART");
                    Bitmap bitmap2 = bitmap == null ? metadata2.getBitmap("android.media.metadata.ART") : bitmap;
                    if (bitmap2 != null && !bitmap2.isRecycled()) {
                        if (sLastMediaGlowColor == 0) {
                            try {
                                WallpaperColors wallpaperColorsFromBitmap = WallpaperColors.fromBitmap(bitmap2);
                                Class<?> cls = Class.forName("com.android.systemui.monet.ColorScheme", false, context.getClassLoader());
                                Object objInvoke = cls.getMethod("getAccent1", new Class[0]).invoke(cls.getConstructor(WallpaperColors.class, Boolean.TYPE, Integer.TYPE).newInstance(wallpaperColorsFromBitmap, Boolean.TRUE, 6), new Object[0]);
                                if (objInvoke != null && (iIntValue = ((Integer) objInvoke.getClass().getMethod("getS200", new Class[0]).invoke(objInvoke, new Object[0])).intValue()) != 0) {
                                    sLastMediaGlowColor = iIntValue;
                                }
                            } catch (Throwable th4) {
                            }
                        }
                        if (sLastMediaGlowColor == 0) {
                            try {
                                Class<?> cls2 = Class.forName("androidx.palette.graphics.Palette", false, context.getClassLoader());
                                Object objInvoke2 = cls2.getMethod("from", Bitmap.class).invoke(null, bitmap2);
                                Object objInvoke3 = objInvoke2.getClass().getMethod("generate", new Class[0]).invoke(objInvoke2, new Object[0]);
                                Object objInvoke4 = cls2.getMethod("getDominantSwatch", new Class[0]).invoke(objInvoke3, new Object[0]);
                                Object objInvoke5 = cls2.getMethod("getVibrantSwatch", new Class[0]).invoke(objInvoke3, new Object[0]);
                                if (objInvoke4 == null) {
                                    objInvoke4 = objInvoke5;
                                }
                                if (objInvoke4 != null) {
                                    sLastMediaGlowColor = ((Integer) objInvoke4.getClass().getMethod("getRgb", new Class[0]).invoke(objInvoke4, new Object[0])).intValue();
                                }
                            } catch (Throwable th5) {
                            }
                        }
                        try {
                            Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap2, 144, 144, true);
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            bitmapCreateScaledBitmap.compress(Bitmap.CompressFormat.JPEG, 82, byteArrayOutputStream);
                            intent.putExtra("art", byteArrayOutputStream.toByteArray());
                            if (bitmapCreateScaledBitmap != bitmap2) {
                                bitmapCreateScaledBitmap.recycle();
                            }
                        } catch (Throwable th6) {
                        }
                    }
                }
            } else {
                AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                intent.putExtra("playing", audioManager != null && audioManager.isMusicActive());
                intent.putExtra("title", "");
                intent.putExtra("artist", "");
                intent.putExtra("duration", 0L);
                intent.putExtra("position", 0L);
            }
            intent.putExtra("glowColor", sLastMediaGlowColor);
            context.sendBroadcast(intent);
        } catch (Throwable th7) {
        }
    }
}
