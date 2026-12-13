package dev.openklimt.abrightness;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import dev.openklimt.SettingsActivity;

/* JADX INFO: loaded from: classes.dex */
public class KlimtSensorAdapterHook implements IXposedHookLoadPackage {
    private static final float FRONT_LUX_FACTOR = 0.0115f;
    private static final float LEAK_SCALE_FACTOR = 1.0f;
    private static final String TAG = "KlimtSensorAdapter";
    private static final int TYPE_RAW_ALS = 33171111;
    private static final int TYPE_REAR_ALS = 33171055;
    private static volatile ClassLoader sClassLoader;
    private static XSharedPreferences sPrefs;
    private static SensorManager sSensorManager;
    private static Handler sWorkerHandler;
    private static final float[][] DATA_R = {new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, new float[]{15.0f, 65.0f, 48.0f, 16.0f, 8.0f}, new float[]{50.0f, 129.0f, 103.0f, 26.0f, 13.0f}, new float[]{100.0f, 206.0f, 169.0f, 39.0f, 19.0f}, new float[]{200.0f, 388.0f, 330.0f, 66.0f, 34.0f}, new float[]{400.0f, 756.0f, 658.0f, 116.0f, 63.0f}, new float[]{600.0f, 1047.0f, 923.0f, 153.0f, 86.0f}, new float[]{800.0f, 1442.0f, 1275.0f, 205.0f, 116.0f}, new float[]{1000.0f, 1790.0f, 1592.0f, 251.0f, 145.0f}, new float[]{1200.0f, 2143.0f, 1910.0f, 296.0f, 173.0f}, new float[]{1400.0f, 2490.0f, 2226.0f, 341.0f, 199.0f}, new float[]{1600.0f, 2805.0f, 2511.0f, 376.0f, 222.0f}, new float[]{1800.0f, 3131.0f, 2822.0f, 414.0f, 248.0f}, new float[]{2000.0f, 3429.0f, 3091.0f, 449.0f, 269.0f}, new float[]{2200.0f, 3732.0f, 3372.0f, 480.0f, 291.0f}, new float[]{2400.0f, 4093.0f, 3702.0f, 516.0f, 316.0f}, new float[]{2600.0f, 4438.0f, 4033.0f, 555.0f, 341.0f}, new float[]{2800.0f, 4735.0f, 4310.0f, 586.0f, 362.0f}, new float[]{3400.0f, 5714.0f, 5215.0f, 698.0f, 437.0f}, new float[]{4000.0f, 6641.0f, 6065.0f, 799.0f, 504.0f}, new float[]{4600.0f, 7581.0f, 6961.0f, 901.0f, 572.0f}, new float[]{5200.0f, 8704.0f, 7985.0f, 1026.0f, 655.0f}, new float[]{5800.0f, 9718.0f, 8928.0f, 1137.0f, 729.0f}, new float[]{6400.0f, 10649.0f, 9798.0f, 1237.0f, 797.0f}, new float[]{7000.0f, 11697.0f, 10777.0f, 1355.0f, 873.0f}, new float[]{7600.0f, 12580.0f, 11597.0f, 1451.0f, 939.0f}, new float[]{8191.0f, 13476.0f, 12420.0f, 1550.0f, 1004.0f}, new float[]{9018.0f, 15014.0f, 13853.0f, 1718.0f, 1115.0f}, new float[]{10000.0f, 16587.0f, 15319.0f, 1884.0f, 1231.0f}, new float[]{11000.0f, 18578.0f, 17180.0f, 2084.0f, 1372.0f}, new float[]{12000.0f, 28221.0f, 26283.0f, 3086.0f, 2070.0f}, new float[]{13000.0f, 38228.0f, 35688.0f, 4097.0f, 2775.0f}};
    private static final float[][] DATA_G = {new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, new float[]{15.0f, 237.0f, 82.0f, 132.0f, 43.0f}, new float[]{50.0f, 428.0f, 146.0f, 240.0f, 79.0f}, new float[]{100.0f, 626.0f, 213.0f, 354.0f, 117.0f}, new float[]{200.0f, 1074.0f, 362.0f, 610.0f, 204.0f}, new float[]{400.0f, 1934.0f, 642.0f, 1107.0f, 373.0f}, new float[]{600.0f, 2599.0f, 854.0f, 1491.0f, 501.0f}, new float[]{800.0f, 3436.0f, 1125.0f, 1974.0f, 668.0f}, new float[]{1000.0f, 4149.0f, 1352.0f, 2386.0f, 812.0f}, new float[]{1200.0f, 4866.0f, 1587.0f, 2804.0f, 956.0f}, new float[]{1400.0f, 5565.0f, 1809.0f, 3213.0f, 1096.0f}, new float[]{1600.0f, 6207.0f, 2014.0f, 3579.0f, 1228.0f}, new float[]{1800.0f, 6854.0f, 2216.0f, 3949.0f, 1358.0f}, new float[]{2000.0f, 7430.0f, 2405.0f, 4284.0f, 1469.0f}, new float[]{2200.0f, 8019.0f, 2599.0f, 4626.0f, 1592.0f}, new float[]{2400.0f, 8707.0f, 2812.0f, 5025.0f, 1733.0f}, new float[]{2600.0f, 9388.0f, 3028.0f, 5413.0f, 1867.0f}, new float[]{2800.0f, 9934.0f, 3200.0f, 5739.0f, 1982.0f}, new float[]{3400.0f, 11718.0f, 3769.0f, 6790.0f, 2350.0f}, new float[]{4000.0f, 13316.0f, 4280.0f, 7732.0f, 2684.0f}, new float[]{4600.0f, 15019.0f, 4814.0f, 8726.0f, 3039.0f}, new float[]{5200.0f, 16898.0f, 5410.0f, 9816.0f, 3427.0f}, new float[]{5800.0f, 18505.0f, 5906.0f, 10738.0f, 3763.0f}, new float[]{6400.0f, 20167.0f, 6446.0f, 11713.0f, 4111.0f}, new float[]{7000.0f, 22011.0f, 7012.0f, 12776.0f, 4490.0f}, new float[]{7600.0f, 23455.0f, 7486.0f, 13630.0f, 4804.0f}, new float[]{8191.0f, 24920.0f, 7953.0f, 14487.0f, 5110.0f}, new float[]{9018.0f, 27362.0f, 8713.0f, 15923.0f, 5627.0f}, new float[]{10000.0f, 29773.0f, 9492.0f, 17338.0f, 6138.0f}, new float[]{11000.0f, 33238.0f, 10531.0f, 19298.0f, 6841.0f}, new float[]{12000.0f, 48772.0f, 15321.0f, 28250.0f, 10096.0f}, new float[]{13000.0f, 63963.0f, 20043.0f, 37308.0f, 13297.0f}};
    private static final float[][] DATA_B = {new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, new float[]{15.0f, 33.0f, 10.0f, 13.0f, 14.0f}, new float[]{50.0f, 62.0f, 19.0f, 22.0f, 28.0f}, new float[]{100.0f, 101.0f, 32.0f, 36.0f, 47.0f}, new float[]{200.0f, 191.0f, 56.0f, 64.0f, 90.0f}, new float[]{400.0f, 359.0f, 99.0f, 115.0f, 180.0f}, new float[]{600.0f, 488.0f, 136.0f, 154.0f, 249.0f}, new float[]{800.0f, 654.0f, 177.0f, 204.0f, 343.0f}, new float[]{1000.0f, 802.0f, 214.0f, 247.0f, 425.0f}, new float[]{1200.0f, 947.0f, 250.0f, 286.0f, 513.0f}, new float[]{1400.0f, 1095.0f, 286.0f, 329.0f, 600.0f}, new float[]{1600.0f, 1222.0f, 316.0f, 362.0f, 674.0f}, new float[]{1800.0f, 1360.0f, 349.0f, 402.0f, 758.0f}, new float[]{2000.0f, 1469.0f, 377.0f, 433.0f, 823.0f}, new float[]{2200.0f, 1612.0f, 411.0f, 470.0f, 906.0f}, new float[]{2400.0f, 1760.0f, 445.0f, 513.0f, 993.0f}, new float[]{2600.0f, 1905.0f, 481.0f, 552.0f, 1083.0f}, new float[]{2800.0f, 2030.0f, 511.0f, 587.0f, 1158.0f}, new float[]{3400.0f, 2438.0f, 608.0f, 697.0f, 1401.0f}, new float[]{4000.0f, 2830.0f, 705.0f, 805.0f, 1634.0f}, new float[]{4600.0f, 3233.0f, 798.0f, 911.0f, 1876.0f}, new float[]{5200.0f, 3676.0f, 902.0f, 1035.0f, 2143.0f}, new float[]{5800.0f, 4066.0f, 993.0f, 1141.0f, 2386.0f}, new float[]{6400.0f, 4469.0f, 1094.0f, 1251.0f, 2630.0f}, new float[]{7000.0f, 4917.0f, 1197.0f, 1367.0f, 2901.0f}, new float[]{7600.0f, 5303.0f, 1285.0f, 1467.0f, 3130.0f}, new float[]{8191.0f, 5661.0f, 1367.0f, 1562.0f, 3348.0f}, new float[]{9018.0f, 6289.0f, 1519.0f, 1729.0f, 3748.0f}, new float[]{10000.0f, 6905.0f, 1664.0f, 1888.0f, 4126.0f}, new float[]{11000.0f, 7709.0f, 1849.0f, 2092.0f, 4623.0f}, new float[]{12000.0f, 11680.0f, 2773.0f, 3118.0f, 7108.0f}, new float[]{13000.0f, 15538.0f, 3699.0f, 4123.0f, 9501.0f}};
    private static volatile float sCurrentCalculatedLux = 0.0f;
    private static volatile float sSmoothedLux = -1.0f;
    private static volatile float sRealBacklight = 1000.0f;
    private static volatile float sRearLux = -1.0f;
    private static volatile long sLastRearTime = 0;
    private static volatile float sLastSentLux = -1.0f;
    private static volatile long sLastSendTime = 0;
    private static volatile long sLastDbgTime = 0;
    private static volatile long sLastDbgTime2 = 0;
    private static final SensorEventListener sRawAlsListener = new SensorEventListener() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent sensorEvent) {
            float fMin;
            float fMin2;
            float fMin3;
            if (sensorEvent.sensor.getType() == KlimtSensorAdapterHook.TYPE_REAR_ALS) {
                float unused = KlimtSensorAdapterHook.sRearLux = sensorEvent.values[0];
                long unused2 = KlimtSensorAdapterHook.sLastRearTime = SystemClock.elapsedRealtime();
                return;
            }
            if (sensorEvent.sensor.getType() == KlimtSensorAdapterHook.TYPE_RAW_ALS) {
                float f = sensorEvent.values[0];
                float f2 = sensorEvent.values[1];
                float f3 = sensorEvent.values[2];
                float f4 = sensorEvent.values[3];
                float f5 = KlimtSensorAdapterHook.sRealBacklight;
                long jElapsedRealtime = SystemClock.elapsedRealtime();
                boolean z = KlimtSensorAdapterHook.sRearLux >= 0.0f;
                float[] fArrInterpolateTable = KlimtSensorAdapterHook.interpolateTable(KlimtSensorAdapterHook.DATA_R, f5);
                float[] fArrInterpolateTable2 = KlimtSensorAdapterHook.interpolateTable(KlimtSensorAdapterHook.DATA_G, f5);
                float[] fArrInterpolateTable3 = KlimtSensorAdapterHook.interpolateTable(KlimtSensorAdapterHook.DATA_B, f5);
                float fMax = Math.max(KlimtSensorAdapterHook.LEAK_SCALE_FACTOR, fArrInterpolateTable[1] * 2.25f);
                float fMax2 = Math.max(KlimtSensorAdapterHook.LEAK_SCALE_FACTOR, fArrInterpolateTable2[2] * 2.25f);
                float fMax3 = Math.max(KlimtSensorAdapterHook.LEAK_SCALE_FACTOR, fArrInterpolateTable3[3] * 2.25f);
                float f6 = (fArrInterpolateTable[0] + fArrInterpolateTable2[0] + fArrInterpolateTable3[0]) * 2.25f;
                float f7 = f > 50.0f ? ((f2 + f3) + f4) / f : 1.15f;
                if ((z && KlimtSensorAdapterHook.sRearLux <= 1.5f && f <= f6) || (KlimtSensorAdapterHook.sRearLux < 0.0f && f7 >= 1.06f && f <= 0.85f * f6)) {
                    fMin = Math.min(2.25f, (f2 / fMax) * 2.25f);
                    fMin2 = Math.min(2.25f, (f3 / fMax2) * 2.25f);
                    fMin3 = Math.min(2.25f, (f4 / fMax3) * 2.25f);
                } else {
                    fMin = Math.min(0.35f, (f2 / fMax) * 0.35f);
                    fMin2 = Math.min(0.35f, (f3 / fMax2) * 0.35f);
                    fMin3 = Math.min(0.35f, (f4 / fMax3) * 0.35f);
                }
                float fMax4 = Math.max(0.0f, ((((Math.max(0.0f, f - ((((fArrInterpolateTable[0] * fMin) + (fArrInterpolateTable2[0] * fMin2)) + (fArrInterpolateTable3[0] * fMin3)) * KlimtSensorAdapterHook.LEAK_SCALE_FACTOR)) * 0.15f) + (Math.max(0.0f, f2 - ((((fArrInterpolateTable[1] * fMin) + (fArrInterpolateTable2[1] * fMin2)) + (fArrInterpolateTable3[1] * fMin3)) * KlimtSensorAdapterHook.LEAK_SCALE_FACTOR)) * 0.11515f)) - (0.071573f * Math.max(0.0f, f3 - ((((fArrInterpolateTable[2] * fMin) + (fArrInterpolateTable2[2] * fMin2)) + (fArrInterpolateTable3[2] * fMin3)) * KlimtSensorAdapterHook.LEAK_SCALE_FACTOR)))) - (Math.max(0.0f, f4 - (((fMin3 * fArrInterpolateTable3[3]) + ((fMin2 * fArrInterpolateTable2[3]) + (fMin * fArrInterpolateTable[3]))) * KlimtSensorAdapterHook.LEAK_SCALE_FACTOR)) * 0.035109f)) * KlimtSensorAdapterHook.FRONT_LUX_FACTOR);
                if ((z && KlimtSensorAdapterHook.sRearLux <= KlimtSensorAdapterHook.LEAK_SCALE_FACTOR && f <= f6 && fMax4 < 25.0f) || fMax4 < KlimtSensorAdapterHook.LEAK_SCALE_FACTOR) {
                    fMax4 = 0.0f;
                }
                float fMax5 = z ? Math.max(KlimtSensorAdapterHook.sRearLux * 1.15f, fMax4) : fMax4;
                if (KlimtSensorAdapterHook.sSmoothedLux < 0.0f) {
                    float unused3 = KlimtSensorAdapterHook.sSmoothedLux = fMax5;
                } else {
                    float unused4 = KlimtSensorAdapterHook.sSmoothedLux = ((fMax5 > KlimtSensorAdapterHook.sSmoothedLux ? 0.35f : 0.18f) * (fMax5 - KlimtSensorAdapterHook.sSmoothedLux)) + KlimtSensorAdapterHook.sSmoothedLux;
                    if (KlimtSensorAdapterHook.sSmoothedLux < 0.8f && fMax5 == 0.0f) {
                        float unused5 = KlimtSensorAdapterHook.sSmoothedLux = 0.0f;
                    }
                }
                float unused6 = KlimtSensorAdapterHook.sCurrentCalculatedLux = KlimtSensorAdapterHook.sSmoothedLux;
                if (jElapsedRealtime - KlimtSensorAdapterHook.sLastDbgTime > 5000) {
                    long unused7 = KlimtSensorAdapterHook.sLastDbgTime = jElapsedRealtime;
                    XposedBridge.log("KlimtSensorAdapter DBG raw C=" + f + " R=" + f2 + " G=" + f3 + " B=" + f4 + " bl=" + f5 + " front=" + fMax4 + " rear=" + KlimtSensorAdapterHook.sRearLux + " fused=" + KlimtSensorAdapterHook.sSmoothedLux);
                }
                KlimtSensorAdapterHook.deliverCalibratedLuxIfAppropriate(KlimtSensorAdapterHook.sSmoothedLux);
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int i) {
        }
    };

    private static boolean isEnabled() {
        try {
            if (sPrefs == null) {
                sPrefs = new XSharedPreferences("dev.openklimt", SettingsActivity.PREF_NAME);
                sPrefs.makeWorldReadable();
            } else {
                sPrefs.reload();
            }
            return sPrefs.getBoolean(SettingsActivity.KEY_ENABLE_AUTO_BRIGHTNESS_FIX, false);
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float[] interpolateTable(float[][] fArr, float f) {
        if (f <= fArr[0][0]) {
            return new float[]{fArr[0][1], fArr[0][2], fArr[0][3], fArr[0][4]};
        }
        int length = fArr.length;
        if (f >= fArr[length - 1][0]) {
            return new float[]{fArr[length - 1][1], fArr[length - 1][2], fArr[length - 1][3], fArr[length - 1][4]};
        }
        for (int i = 0; i < length - 1; i++) {
            if (f >= fArr[i][0] && f <= fArr[i + 1][0]) {
                float f2 = (f - fArr[i][0]) / (fArr[i + 1][0] - fArr[i][0]);
                return new float[]{fArr[i][1] + ((fArr[i + 1][1] - fArr[i][1]) * f2), fArr[i][2] + ((fArr[i + 1][2] - fArr[i][2]) * f2), fArr[i][3] + ((fArr[i + 1][3] - fArr[i][3]) * f2), fArr[i][4] + ((fArr[i + 1][4] - fArr[i][4]) * f2)};
            }
        }
        return new float[]{0.0f, 0.0f, 0.0f, 0.0f};
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:22:0x0098  */
    public static void deliverCalibratedLuxIfAppropriate(float f) {
        boolean z = true;
        if (sClassLoader != null) {
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            if (sLastSentLux >= 0.0f) {
                float f2 = (f + 3.0f) / (sLastSentLux + 3.0f);
                z = f2 > 1.2f || f2 < 0.82f;
            }
            if (z || jElapsedRealtime - sLastSendTime >= 800) {
                sLastSentLux = f;
                sLastSendTime = jElapsedRealtime;
                try {
                    Object objCallStaticMethod = XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.server.display.feature.ambience.events.event.LuxEvent", sClassLoader), "getInstance", new Object[0]);
                    Object objCallMethod = XposedHelpers.callMethod(objCallStaticMethod, "createSimulateLuxEventResult", new Object[]{Float.valueOf(f), XposedHelpers.getStaticObjectField(XposedHelpers.findClass("com.android.server.display.feature.ambience.events.event.LuxEvent$LuxEventResult$LIGHT", sClassLoader), "MAIN_LUX")});
                    XposedHelpers.setBooleanField(objCallMethod, "isDebugResult", true);
                    Handler handler = (Handler) XposedHelpers.getObjectField(objCallStaticMethod, "mWorkHandler");
                    if (handler != null) {
                        handler.obtainMessage(5520, objCallMethod).sendToTarget();
                    } else {
                        XposedHelpers.callMethod(objCallStaticMethod, "sendEventCallBack", new Object[]{objCallMethod});
                    }
                } catch (Throwable th) {
                    Log.e(TAG, "Failed to deliver lux to ColorOS LuxEvent", th);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void startHardwareSensors(SensorManager sensorManager) {
        if (sSensorManager == null && sensorManager != null) {
            sSensorManager = sensorManager;
            HandlerThread handlerThread = new HandlerThread("KlimtSensorAdapterWorker");
            handlerThread.start();
            sWorkerHandler = new Handler(handlerThread.getLooper());
            sWorkerHandler.post(new Runnable() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Sensor sensor = null;
                        Sensor sensor2 = null;
                        for (Sensor sensor3 : KlimtSensorAdapterHook.sSensorManager.getSensorList(-1)) {
                            if (sensor3.getType() == KlimtSensorAdapterHook.TYPE_RAW_ALS) {
                                sensor = sensor3;
                            } else if (sensor3.getType() == KlimtSensorAdapterHook.TYPE_REAR_ALS) {
                                sensor2 = sensor3;
                            }
                        }
                        if (sensor != null) {
                            KlimtSensorAdapterHook.sSensorManager.registerListener(KlimtSensorAdapterHook.sRawAlsListener, sensor, 3, KlimtSensorAdapterHook.sWorkerHandler);
                            Log.i(KlimtSensorAdapterHook.TAG, "Registered raw ALS sensor (type 33171111)");
                        } else {
                            Log.e(KlimtSensorAdapterHook.TAG, "Raw ALS sensor (type 33171111) not found!");
                        }
                        if (sensor2 != null) {
                            KlimtSensorAdapterHook.sSensorManager.registerListener(KlimtSensorAdapterHook.sRawAlsListener, sensor2, 3, KlimtSensorAdapterHook.sWorkerHandler);
                            Log.i(KlimtSensorAdapterHook.TAG, "Registered rear ALS sensor (type 33171055)");
                        }
                    } catch (Throwable th) {
                        Log.e(KlimtSensorAdapterHook.TAG, "Failed to register raw hardware sensors", th);
                    }
                }
            });
        }
    }

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if (isEnabled() && "android".equals(loadPackageParam.packageName)) {
            sClassLoader = loadPackageParam.classLoader;
            XposedBridge.log("KlimtSensorAdapter: Hooking android system_server for Xiaomi 15T Pro sensor adaptation");
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.server.display.feature.ambience.events.delegate.SensorDelegate", loadPackageParam.classLoader), "setSensorManager", new Object[]{SensorManager.class, Sensor.class, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.3
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        SensorManager sensorManager = (SensorManager) methodHookParam.args[0];
                        Log.i(KlimtSensorAdapterHook.TAG, "SensorDelegate.setSensorManager hooked! Initializing hardware sensors");
                        KlimtSensorAdapterHook.startHardwareSensors(sensorManager);
                    }
                }});
            } catch (Throwable th) {
                XposedBridge.log("KlimtSensorAdapter Error hooking SensorDelegate.setSensorManager: " + th.getMessage());
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.server.display.feature.ambience.events.event.LuxEvent$LuxEventResult", loadPackageParam.classLoader), "getLux", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.4
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue = ((Float) methodHookParam.getResult()).floatValue();
                        if (((Boolean) XposedHelpers.callMethod(methodHookParam.thisObject, "isMainSensorData", new Object[0])).booleanValue() || fFloatValue <= 0.0f) {
                            methodHookParam.setResult(Float.valueOf(KlimtSensorAdapterHook.sCurrentCalculatedLux));
                        }
                    }
                }});
            } catch (Throwable th2) {
                XposedBridge.log("KlimtSensorAdapter Error hooking LuxEventResult.getLux: " + th2.getMessage());
            }
            try {
                XposedBridge.hookAllMethods(XposedHelpers.findClass("com.android.server.display.feature.ambience.events.event.LuxEvent$LuxEventResult", loadPackageParam.classLoader), "getOriginalLux", new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.5
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (methodHookParam.getResult() instanceof Float) {
                            methodHookParam.setResult(Float.valueOf(KlimtSensorAdapterHook.sCurrentCalculatedLux));
                        }
                    }
                });
            } catch (Throwable th3) {
                XposedBridge.log("KlimtSensorAdapter Error hooking getOriginalLux: " + th3);
            }
            XposedBridge.log("KlimtSensorAdapter hooks installed");
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.server.display.feature.ambience.events.event.LuxEvent", loadPackageParam.classLoader), "ParseSensorEventResult", new Object[]{SensorEvent.class, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.6
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object result = methodHookParam.getResult();
                        if (result != null) {
                            XposedHelpers.setFloatField(result, "mLux", KlimtSensorAdapterHook.sCurrentCalculatedLux);
                        }
                    }
                }});
            } catch (Throwable th4) {
                XposedBridge.log("KlimtSensorAdapter Error hooking LuxEvent.ParseSensorEventResult: " + th4.getMessage());
            }
            try {
                XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.server.display.feature.ambience.processes.process.LuxQueueProcess", loadPackageParam.classLoader), "isInvalidLuxForTrend", new Object[]{Float.TYPE, Integer.TYPE, Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.7
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (!Float.isNaN(((Float) methodHookParam.args[0]).floatValue())) {
                            methodHookParam.setResult(false);
                        }
                    }
                }});
            } catch (Throwable th5) {
                XposedBridge.log("KlimtSensorAdapter Error hooking LuxQueueProcess.isInvalidLuxForTrend: " + th5.getMessage());
            }
            try {
                Class clsFindClass = XposedHelpers.findClass("com.android.server.display.feature.ambience.OplusBrightnessAmbientAdapter", loadPackageParam.classLoader);
                Class clsFindClass2 = XposedHelpers.findClass("com.android.server.display.feature.ambience.utils.OplusLuxResult", loadPackageParam.classLoader);
                final Enum enumValueOf = Enum.valueOf((Class) XposedHelpers.findClass("com.android.server.display.feature.ambience.utils.OplusLuxResult$REASON", loadPackageParam.classLoader), "LargeChange");
                XposedHelpers.findAndHookMethod(clsFindClass, "handleStabilityProcess", new Object[]{clsFindClass2, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.8
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object obj = methodHookParam.args[0];
                        if (obj != null && KlimtSensorAdapterHook.sCurrentCalculatedLux >= 0.0f) {
                            float fFloatValue = ((Float) XposedHelpers.callMethod(obj, "getAutomaticLux", new Object[0])).floatValue();
                            float fFloatValue2 = ((Float) XposedHelpers.callMethod(obj, "getLastFinalLux", new Object[0])).floatValue();
                            float f = KlimtSensorAdapterHook.sCurrentCalculatedLux;
                            long jElapsedRealtime = SystemClock.elapsedRealtime();
                            if (jElapsedRealtime - KlimtSensorAdapterHook.sLastDbgTime2 > 5000) {
                                long unused = KlimtSensorAdapterHook.sLastDbgTime2 = jElapsedRealtime;
                                XposedBridge.log("KlimtSensorAdapter DBG stability auto=" + fFloatValue + " lastFinal=" + fFloatValue2 + " target=" + f);
                            }
                            if (Float.isNaN(fFloatValue) || Float.isNaN(fFloatValue2) || Math.abs(f - fFloatValue2) > KlimtSensorAdapterHook.LEAK_SCALE_FACTOR) {
                                XposedHelpers.callMethod(obj, "setWeightLux", new Object[]{Float.valueOf(f)});
                                XposedHelpers.callMethod(obj, "setAutomaticLux", new Object[]{Float.valueOf(f)});
                                XposedHelpers.callMethod(obj, "setChangeReason", new Object[]{enumValueOf});
                            }
                        }
                    }
                }});
            } catch (Throwable th6) {
                XposedBridge.log("KlimtSensorAdapter Error hooking OplusBrightnessAmbientAdapter.handleStabilityProcess: " + th6.getMessage());
            }
            try {
                Class clsFindClass3 = XposedHelpers.findClass("com.android.server.display.OplusAutomaticBrightnessController", loadPackageParam.classLoader);
                Class clsFindClass4 = XposedHelpers.findClass("com.android.server.display.feature.ambience.utils.OplusLuxResult", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass3, "validHandleUpdateBrightness", new Object[]{clsFindClass4, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.9
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        methodHookParam.setResult(true);
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass3, "getAmbientLuxValid", new Object[]{new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.10
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        boolean booleanField = XposedHelpers.getBooleanField(methodHookParam.thisObject, "mIsAutomaticMode");
                        boolean booleanField2 = XposedHelpers.getBooleanField(methodHookParam.thisObject, "mAutoStrategyEnable");
                        if (booleanField || booleanField2) {
                            XposedHelpers.setBooleanField(methodHookParam.thisObject, "mAmbientLuxValid", true);
                            methodHookParam.setResult(true);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass3, "handleBrightnessModeChange", new Object[]{Integer.TYPE, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.11
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (((Integer) methodHookParam.args[0]).intValue() == 1) {
                            XposedHelpers.setBooleanField(methodHookParam.thisObject, "mAmbientLuxValid", true);
                            XposedHelpers.callMethod(methodHookParam.thisObject, "resetAutoBrightness", new Object[0]);
                            float unused = KlimtSensorAdapterHook.sLastSentLux = -1.0f;
                            KlimtSensorAdapterHook.deliverCalibratedLuxIfAppropriate(KlimtSensorAdapterHook.sCurrentCalculatedLux);
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass3, "onLuxResultChange", new Object[]{clsFindClass4, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.12
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        Object objectField;
                        Object obj = methodHookParam.args[0];
                        if (obj != null && (objectField = XposedHelpers.getObjectField(methodHookParam.thisObject, "mDragPoint")) != null) {
                            float floatField = XposedHelpers.getFloatField(objectField, "lux");
                            float fFloatValue = ((Float) XposedHelpers.callMethod(obj, "getFinalLux", new Object[0])).floatValue();
                            if (Math.max(fFloatValue + 5.0f, floatField + 5.0f) / Math.min(fFloatValue + 5.0f, 5.0f + floatField) > 3.0f && Math.abs(fFloatValue - floatField) > 25.0f) {
                                XposedHelpers.callMethod(methodHookParam.thisObject, "resetAutoBrightness", new Object[0]);
                            }
                        }
                    }
                }});
                XposedHelpers.findAndHookMethod(clsFindClass3, "onTargetBrightnessChanged", new Object[]{Float.TYPE, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.13
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        float fFloatValue = ((Float) methodHookParam.args[0]).floatValue();
                        if (!Float.isNaN(fFloatValue) && fFloatValue > 0.0f && fFloatValue < 820.0f) {
                            fFloatValue = ((fFloatValue / 820.0f) * 60.0f) + 820.0f;
                            methodHookParam.args[0] = Float.valueOf(fFloatValue);
                        }
                        if (!Float.isNaN(fFloatValue) && fFloatValue > 0.0f) {
                            float unused = KlimtSensorAdapterHook.sRealBacklight = fFloatValue;
                        }
                    }
                }});
            } catch (Throwable th7) {
                XposedBridge.log("KlimtSensorAdapter Error hooking OplusAutomaticBrightnessController: " + th7.getMessage());
            }
            try {
                XposedBridge.hookAllMethods(XposedHelpers.findClass("com.android.server.display.OplusDisplayPowerControllerExtImpl", loadPackageParam.classLoader), "applyBrightnessChange", new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.14
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (methodHookParam.args.length >= 2 && (methodHookParam.args[1] instanceof Float)) {
                            float fFloatValue = ((Float) methodHookParam.args[1]).floatValue();
                            if (!Float.isNaN(fFloatValue) && fFloatValue > 0.0f) {
                                float unused = KlimtSensorAdapterHook.sRealBacklight = fFloatValue;
                            }
                        }
                    }
                });
            } catch (Throwable th8) {
                XposedBridge.log("KlimtSensorAdapter Error hooking OplusDisplayPowerControllerExtImpl: " + th8.getMessage());
            }
            try {
                Class clsFindClass5 = XposedHelpers.findClass("com.android.server.display.feature.ambience.events.OplusBrightnessPhoneStateManager", loadPackageParam.classLoader);
                XposedHelpers.findAndHookMethod(clsFindClass5, "setFastAnimationWithReset", new Object[]{Boolean.TYPE, new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.15
                    protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        methodHookParam.args[0] = false;
                    }

                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        XposedHelpers.setIntField(methodHookParam.thisObject, "mSkipLuxCount", 0);
                    }
                }});
                XposedBridge.hookAllMethods(clsFindClass5, "onScreenEvent", new XC_MethodHook() { // from class: dev.openklimt.abrightness.KlimtSensorAdapterHook.16
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) throws Throwable {
                        if (methodHookParam.args.length >= 2 && Boolean.TRUE.equals(methodHookParam.args[1])) {
                            float unused = KlimtSensorAdapterHook.sSmoothedLux = -1.0f;
                            float unused2 = KlimtSensorAdapterHook.sLastSentLux = -1.0f;
                        }
                    }
                });
            } catch (Throwable th9) {
                XposedBridge.log("KlimtSensorAdapter Error hooking OplusBrightnessPhoneStateManager: " + th9.getMessage());
            }
        }
    }
}
