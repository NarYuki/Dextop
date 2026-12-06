# Release builds write nothing to logcat: logcat is readable over ADB and by any app holding
# READ_LOGS (shell-level tools such as Shizuku). Dextop's own diagnostic report keeps its log
# file; only the copy sent to logcat is removed.
-assumenosideeffects class android.util.Log {
    public static int v(...) return 0;
    public static int d(...) return 0;
    public static int i(...) return 0;
    public static int w(...) return 0;
    public static int e(...) return 0;
    public static int wtf(...) return 0;
    public static int println(...) return 0;
}
