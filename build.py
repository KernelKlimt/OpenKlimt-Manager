import os, shutil, subprocess, zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))
HOME = os.environ["HOME"]
ANDROID_JAR = f"{HOME}/usr/share/java/android.jar"
API_JAR = os.path.join(ROOT, "libs", "api-82.jar")
KEYSTORE = f"{HOME}/debug.keystore"
OUT_APK = "/storage/emulated/0/OpenKlimt/Apks/OpenKlimt_5.0.6.apk"
OUT_IDSIG = "/storage/emulated/0/OpenKlimt/OpenKlimt_5.0.6.apk.idsig"

BUILD = os.path.join(ROOT, "build")
GEN = os.path.join(BUILD, "gen")
CLASSES = os.path.join(BUILD, "classes")
DEX_DIR = os.path.join(BUILD, "dex")

def run(cmd):
    print("Running:", " ".join(cmd))
    res = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    if res.returncode != 0:
        print("STDOUT:\n", res.stdout)
        print("STDERR:\n", res.stderr)
        raise RuntimeError(f"Command failed with code {res.returncode}")
    return res

def build():
    for d in [GEN, CLASSES, DEX_DIR]:
        shutil.rmtree(d, ignore_errors=True)
        os.makedirs(d, exist_ok=True)

    unaligned = os.path.join(BUILD, "unaligned.apk")
    aligned = os.path.join(BUILD, "aligned.apk")
    run([
        "aapt", "package", "-f", "-m",
        "-M", os.path.join(ROOT, "AndroidManifest.xml"),
        "-S", os.path.join(ROOT, "res"),
        "-A", os.path.join(ROOT, "assets"),
        "-I", "/system/framework/framework-res.apk",
        "-J", GEN,
        "-F", unaligned,
    ])

    java_files = []
    for base in [os.path.join(ROOT, "src"), GEN]:
        for dp, _, fns in os.walk(base):
            for fn in fns:
                if fn.endswith(".java"):
                    java_files.append(os.path.join(dp, fn))

    run([
        "javac", "-source", "8", "-target", "8",
        "-cp", f"{ANDROID_JAR}:{API_JAR}",
        "-d", CLASSES,
    ] + java_files)
    print("Java compilation succeeded!")

    dex_path = os.path.join(DEX_DIR, "classes.dex")
    class_files = []
    for dp, _, fns in os.walk(CLASSES):
        for fn in fns:
            if fn.endswith(".class"):
                class_files.append(os.path.join(dp, fn))
    run(["d8", "--min-api", "29", "--lib", ANDROID_JAR, "--output", DEX_DIR] + class_files)
    print("DEX generation succeeded!")

    so_path = os.path.join(ROOT, "jni", "arm64-v8a", "libopenklimt_engine.so")
    with zipfile.ZipFile(unaligned, "a", compression=zipfile.ZIP_DEFLATED) as zf:
        zf.write(dex_path, "classes.dex")
        if os.path.exists(so_path):
            zf.write(so_path, "lib/arm64-v8a/libopenklimt_engine.so", compress_type=zipfile.ZIP_STORED)

    run(["zipalign", "-p", "-f", "4", unaligned, aligned])
    os.makedirs(os.path.dirname(OUT_APK), exist_ok=True)
    run([
        "apksigner", "sign",
        "--ks", KEYSTORE,
        "--ks-pass", "pass:android",
        "--ks-key-alias", "androiddebugkey",
        "--out", OUT_APK,
        aligned,
    ])
    idsig_in_apks = OUT_APK + ".idsig"
    if os.path.exists(idsig_in_apks):
        shutil.move(idsig_in_apks, OUT_IDSIG)
    print(f"Success -> {OUT_APK}")

if __name__ == "__main__":
    build()
