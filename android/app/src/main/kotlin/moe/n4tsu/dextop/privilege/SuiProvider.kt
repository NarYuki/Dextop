package moe.n4tsu.dextop.privilege

import android.content.Context
import android.os.SystemClock
import rikka.sui.Sui

/**
 * Sui, the Zygisk module, serves the Shizuku API from the system itself: no manager
 * application is installed, so nothing can be found by package name (#32).
 */
internal object SuiProvider {
    /** Stands in for a package name in the provider list; no such package exists. */
    const val ID = "rikka.sui"
    const val NAME = "Sui"

    @Volatile private var present = false
    @Volatile private var nextCheckAt = 0L

    /** Asks Sui for its binder; once received, the Shizuku API uses it for this process. */
    fun available(context: Context): Boolean {
        if (present) return true
        val now = SystemClock.elapsedRealtime()
        if (now < nextCheckAt) return false
        nextCheckAt = now + RETRY_INTERVAL_MS
        present = runCatching { Sui.init(context.packageName) }.getOrDefault(false)
        return present
    }

    private const val RETRY_INTERVAL_MS = 5_000L
}
