package moe.n4tsu.dextop.privilege

import android.os.Binder
import android.os.IBinder
import android.os.Parcel

object DistributionPrivilegeRuntime {
    @Volatile private var runtime: IBinder? = null
    @Volatile var enabled: Boolean = true
    @Volatile var onRuntimeDied: (() -> Unit)? = null

    val available: Boolean get() = enabled && runtime?.isBinderAlive == true

    /** A live runtime other than [binder] already serves the app. */
    internal fun servedByOther(binder: IBinder): Boolean = runtime.let { it != null && it !== binder && it.isBinderAlive }

    internal fun accept(binder: IBinder) {
        runtime = binder
        runCatching {
            binder.linkToDeath({
                if (runtime === binder) {
                    runtime = null
                    onRuntimeDied?.invoke()
                    EmbeddedPrivilegeKeeper.onRuntimeDied()
                }
            }, 0)
        }
    }

    fun serviceBinder(name: String): IBinder? {
        if (!enabled) return null
        val remote = runtime?.takeIf { it.isBinderAlive } ?: return null
        return object : Binder() {
            override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                val request = Parcel.obtain()
                return try {
                    request.writeInterfaceToken(EmbeddedPrivilegeProtocol.descriptor)
                    request.writeString(name)
                    request.writeInt(code)
                    request.writeInt(flags)
                    request.appendFrom(data, 0, data.dataSize())
                    remote.transact(EmbeddedPrivilegeProtocol.transactService, request, reply, flags)
                } finally {
                    request.recycle()
                }
            }
        }
    }

    /**
     * [target] (a binder a privileged call returned) called through the runtime, so with the
     * shell's identity; null without a runtime. A runtime older than this app rejects it.
     */
    fun wrap(target: IBinder): IBinder? {
        if (!enabled) return null
        val remote = runtime?.takeIf { it.isBinderAlive } ?: return null
        return object : Binder() {
            override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                val request = Parcel.obtain()
                return try {
                    request.writeInterfaceToken(EmbeddedPrivilegeProtocol.descriptor)
                    request.writeStrongBinder(target)
                    request.writeInt(code)
                    request.writeInt(flags)
                    request.appendFrom(data, 0, data.dataSize())
                    remote.transact(EmbeddedPrivilegeProtocol.transactBinder, request, reply, flags)
                } finally {
                    request.recycle()
                }
            }
        }
    }

    /**
     * Returns a Binder proxy for Dextop's bundled privileged input service.
     * Unlike a framework service, this endpoint is owned by the embedded shell
     * process and therefore must not be routed through Shizuku's UserService API.
     */
    fun inputServiceBinder(): IBinder? {
        if (!enabled) return null
        val remote = runtime?.takeIf { it.isBinderAlive } ?: return null
        return object : Binder() {
            override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                val request = Parcel.obtain()
                return try {
                    request.writeInterfaceToken(EmbeddedPrivilegeProtocol.descriptor)
                    request.writeInt(code)
                    request.writeInt(flags)
                    request.appendFrom(data, 0, data.dataSize())
                    remote.transact(EmbeddedPrivilegeProtocol.transactInputService, request, reply, flags)
                } finally {
                    request.recycle()
                }
            }
        }
    }

    fun execute(arguments: Array<out String>, input: String? = null): RuntimeCommandResult? {
        if (!enabled) return null
        val remote = runtime?.takeIf { it.isBinderAlive } ?: return null
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(EmbeddedPrivilegeProtocol.descriptor)
            data.writeStringArray(Array(arguments.size) { arguments[it] })
            if (input != null) data.writeString(input)
            val code = if (input != null) EmbeddedPrivilegeProtocol.executeCommandWithInput else EmbeddedPrivilegeProtocol.executeCommand
            check(remote.transact(code, data, reply, 0))
            reply.readException()
            RuntimeCommandResult(reply.readInt(), reply.readString().orEmpty(), reply.readString().orEmpty())
        } finally {
            data.recycle()
            reply.recycle()
        }
    }
}
