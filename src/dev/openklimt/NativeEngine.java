package dev.openklimt;

import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final class NativeEngine {
    private static final String TAG = "OpenKlimtNative";
    private static final boolean sLoaded;

    public static native void nativeComputeCommonArray(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float[] fArr);

    public static native String nativeGetEngineInfo();

    public static native String nativeGetMainMetrics();

    public static native String nativeGetTasksSnapshot();

    public static native String nativeRunSu(String str);

    public static native String nativeSaveAndApplyConfig(String str, String str2, boolean z);

    public static native void nativeSpringStep(float[] fArr, float f, float f2, float f3, float f4);

    public static native void nativeStepAurora(float f, float[] fArr, float[] fArr2);

    static {
        boolean z = false;
        try {
            System.loadLibrary("openklimt_engine");
            z = true;
        } catch (Throwable th) {
            Log.e(TAG, "Failed to load libopenklimt_engine.so", th);
        }
        sLoaded = z;
    }

    private NativeEngine() {
    }

    public static boolean isAvailable() {
        return sLoaded;
    }
}
