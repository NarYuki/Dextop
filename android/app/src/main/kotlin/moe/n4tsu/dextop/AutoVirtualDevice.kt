package moe.n4tsu.dextop

import android.os.Binder
import android.os.IBinder
import android.util.Log
import java.lang.reflect.Proxy

/**
 * A virtual device that owns Dextop Auto's displays, the way Android Auto owns its own.
 *
 * One UI places every display an app creates in the phone's display group, whatever flags it
 * asks for, so Dextop Auto went to sleep and behind the lock screen with the phone. Displays of
 * a virtual device get the device's own group instead: with its lock state "always unlocked"
 * they stay awake and usable in the car while the phone is locked.
 *
 * The device belongs to the shell (Dextop's privileged identity), through a self-managed
 * companion association of the shell's that Dextop creates once.
 */
internal object AutoVirtualDevice {
    private const val TAG = "DextopAutoDevice"
    /** Identifies Dextop's association among the shell's (locally administered, "DXTOP"). */
    private const val ASSOCIATION_MAC = "02:44:58:54:4f:50"
    private const val SHELL_PACKAGE = "com.android.shell"
    private const val SHELL_UID = 2000
    private const val PROFILE = "android.app.role.COMPANION_DEVICE_APP_STREAMING"
    private const val LOCK_STATE_ALWAYS_UNLOCKED = 1

    /** The open IVirtualDevice, called with the shell's identity; null when none is open. */
    @Volatile var current: Any? = null
        private set
    private val token = Binder()

    /** Opens the device, or returns null where it cannot be (it then is not used). */
    @Synchronized
    fun open(privileged: PrivilegedAccess): Any? {
        current?.let { return it }
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return null
        return runCatching {
            val association = association(privileged)
            val manager = privileged.service("virtualdevice", "android.companion.virtual.IVirtualDeviceManager")
            val params = Class.forName("android.companion.virtual.VirtualDeviceParams\$Builder")
                .getConstructor().newInstance().let { builder ->
                    builder.javaClass.getMethod("setName", String::class.java).invoke(builder, "Dextop Auto")
                    builder.javaClass.getMethod("setLockState", Int::class.javaPrimitiveType)
                        .invoke(builder, LOCK_STATE_ALWAYS_UNLOCKED)
                    builder.javaClass.getMethod("build").invoke(builder)
                }
            val attribution = android.content.AttributionSource.Builder(SHELL_UID)
                .setPackageName(SHELL_PACKAGE).build()
            val create = manager.javaClass.methods.first { it.name == "createVirtualDevice" }
            val arguments = create.parameterTypes.map { type ->
                when {
                    type == IBinder::class.java -> token
                    type == android.content.AttributionSource::class.java -> attribution
                    type == Int::class.javaPrimitiveType -> association
                    type.name == "android.companion.virtual.VirtualDeviceParams" -> params
                    type.isInterface -> silentListener(type)
                    else -> null
                }
            }.toTypedArray()
            val raw = checkNotNull(create.invoke(manager, *arguments)) { "no virtual device" }
            val binder = raw.javaClass.getMethod("asBinder").invoke(raw) as IBinder
            // The device's own binder is called as the shell too: through the bundled runtime
            // where it serves Dextop, otherwise through Shizuku.
            val runtime = moe.n4tsu.dextop.privilege.DistributionPrivilegeRuntime
            val shellBinder = if (runtime.available) checkNotNull(runtime.wrap(binder)) { "runtime gone" }
                else rikka.shizuku.ShizukuBinderWrapper(binder)
            val device = Class.forName("android.companion.virtual.IVirtualDevice\$Stub")
                .getMethod("asInterface", IBinder::class.java)
                .invoke(null, shellBinder)
            // A bundled runtime older than this app cannot forward it; that shows here.
            checkNotNull(runCatching { device.javaClass.getMethod("getDeviceId").invoke(device) }.getOrNull()) {
                "virtual device not reachable as the shell"
            }
            Log.i(TAG, "virtual device opened association=$association")
            current = device
            device
        }.onFailure { Log.w(TAG, "virtual device unavailable; Auto displays sleep with the phone", it) }
            .getOrNull()
    }

    @Synchronized
    fun close() {
        val device = current ?: return
        current = null
        runCatching { device.javaClass.getMethod("close").invoke(device) }
            .onFailure { Log.w(TAG, "virtual device close failed", it) }
    }

    /** Dextop's association of the shell's, created the first time. */
    private fun association(privileged: PrivilegedAccess): Int {
        val user = (android.os.Process.myUid() / 100_000).toString()
        fun find(): Int? = Regex("mId=(\\d+), mUserId=$user, mPackageName='$SHELL_PACKAGE', " +
            "mDeviceMacAddress=$ASSOCIATION_MAC")
            .find(privileged.execute("cmd", "companiondevice", "list", user).output)
            ?.groupValues?.get(1)?.toInt()
        find()?.let { return it }
        val created = privileged.execute("cmd", "companiondevice", "associate", user, SHELL_PACKAGE,
            ASSOCIATION_MAC, PROFILE, "true")
        return checkNotNull(find()) { "companion association failed: ${created.error.ifBlank { created.output }}" }
    }

    /** An AIDL listener of [type] that ignores every call (the device's activity and sound events). */
    private fun silentListener(type: Class<*>): Any {
        val binder = object : Binder() {
            override fun onTransact(code: Int, data: android.os.Parcel, reply: android.os.Parcel?, flags: Int) = true
        }
        return Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, _ ->
            when (method.name) {
                "asBinder" -> binder
                "hashCode" -> binder.hashCode()
                "equals" -> false
                "toString" -> "DextopSilentListener"
                else -> null
            }
        }
    }
}
