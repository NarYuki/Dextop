package moe.n4tsu.dextop.privilege

internal object EmbeddedPrivilegeProtocol {
    const val descriptor = "moe.n4tsu.dextop.privilege.RUNTIME"
    const val transactService = 0x44585001
    const val executeCommand = 0x44585002
    /** Forwards Dextop's private privileged-input AIDL service through the bundled runtime. */
    const val transactInputService = 0x44585003
    /** [executeCommand] with a string written to the command's standard input. */
    const val executeCommandWithInput = 0x44585004
    /**
     * Forwards a transaction to a binder the app hands over (one a privileged call returned,
     * such as a virtual device), so it too is called with the shell's identity.
     */
    const val transactBinder = 0x44585005
    const val providerMethod = "publishRuntime"
    /** The runtime of an older APK reports the launch of its replacement (the launcher output). */
    const val upgradedMethod = "runtimeUpgraded"
    const val providerBinder = "runtimeBinder"
    const val providerLifecycleBinder = "providerLifecycleBinder"
}
