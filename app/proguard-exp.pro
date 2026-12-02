# DE2 EXPERIMENT rules: used ONLY with -Pexp=r8s or -Pexp=r8f (see the top of app/build.gradle.kts); a default build never reads this file.
# R8 cannot see how this one class is started: the adb shell runs `app_process ... com.tj.launcher.ShellServer` by NAME
# (ShellProtocol / the Setup screen), nothing in the app's own code calls main().
-keep class com.tj.launcher.ShellServer { public static void main(java.lang.String[]); }
# Reflection in the app only targets FRAMEWORK classes (android.os.ServiceManager, IActivityManager$Stub, SystemProperties ...): R8 never renames those.
# Launcher3's ResourceBasedOverride loads classes named in string resources; this fork configures none (checked 2026-12-02), the default object is used.
