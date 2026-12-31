package moe.n4tsu.dextop

import android.app.WallpaperManager
import android.content.Context
import android.provider.Settings
import android.util.Log

internal class SessionJournal(private val context: Context) {
    private val preferences = context.getSharedPreferences("dextop_session_journal", Context.MODE_PRIVATE)

    fun preparing(width: Int, height: Int, density: Int, decorations: Boolean) {
        val editor = preferences.edit()
        if (!preferences.getBoolean("transaction_open", false)) {
            val previousOverlay = Settings.Global.getString(
                context.contentResolver,
                DisplayMirrorBackend.DISPLAY_SPECIFICATION
            )
            editor
                .putBoolean("transaction_open", true)
                .putBoolean("overlay_was_null", previousOverlay == null)
                .putString("overlay_before", previousOverlay.orEmpty())
            val wallpaper = WallpaperManager.getInstance(context)
            val display = context.getSystemService(android.hardware.display.DisplayManager::class.java)
                .getDisplay(android.view.Display.DEFAULT_DISPLAY)
            val mode = display?.mode
            val wallpaperWidth = wallpaper.desiredMinimumWidth.takeIf { it > 0 }
                ?: mode?.physicalWidth ?: context.resources.displayMetrics.widthPixels
            val wallpaperHeight = wallpaper.desiredMinimumHeight.takeIf { it > 0 }
                ?: mode?.physicalHeight ?: context.resources.displayMetrics.heightPixels
            editor
                .putInt("wallpaper_width_before", wallpaperWidth)
                .putInt("wallpaper_height_before", wallpaperHeight)
        }
        check(editor
            .putString("phase", "preparing")
            .putInt("width", width)
            .putInt("height", height)
            .putInt("density", density)
            .putBoolean("decorations", decorations)
            .putLong("updated_at", System.currentTimeMillis())
            .commit()) { moe.n4tsu.dextop.localText("uiUnableToPersistTheDextopRecoveryJournal") }
    }

    fun rememberGlobal(key: String, value: String?) {
        if (preferences.contains("global_present_$key")) return
        check(preferences.edit()
            .putBoolean("global_present_$key", value != null)
            .putString("global_value_$key", value.orEmpty())
            .commit()) { moe.n4tsu.dextop.InlineStrings.format(moe.n4tsu.dextop.localText("uiUnableToPersistTheOriginalValueOf0"), key) }
    }

    fun rememberSystem(key: String, value: String?) {
        if (preferences.contains("system_present_$key")) return
        check(preferences.edit()
            .putBoolean("system_present_$key", value != null)
            .putString("system_value_$key", value.orEmpty())
            .commit()) { moe.n4tsu.dextop.InlineStrings.format(moe.n4tsu.dextop.localText("uiUnableToPersistTheOriginalValueOf0"), key) }
    }

    fun restoreSystemKeys(keys: Collection<String>) {
        val privilegedAccess = PrivilegedAccess("DextopSessionRecovery")
        keys.forEach { key ->
            if (!preferences.contains("system_present_$key")) return@forEach
            check(privilegedAccess.isAvailable()) { NativeStrings.text("nativeShizukuUnavailable") }
            val present = preferences.getBoolean("system_present_$key", false)
            val result = if (present) {
                privilegedAccess.execute(
                    "settings", "put", "system", key,
                    preferences.getString("system_value_$key", "").orEmpty()
                )
            } else {
                privilegedAccess.execute("settings", "delete", "system", key)
            }
            check(result.succeeded) {
                moe.n4tsu.dextop.InlineStrings.format(moe.n4tsu.dextop.localText("uiUnableToRestore01"), key, result.error.ifBlank { result.output })
            }
        }
    }

    fun discardSystemKeys(keys: Collection<String>) {
        val editor = preferences.edit()
        keys.forEach { key ->
            editor.remove("system_present_$key").remove("system_value_$key")
        }
        check(editor.commit()) { moe.n4tsu.dextop.localText("uiUnableToDiscardPersistedSystemSettingSnapshots") }
    }

    fun rememberPhoneRotation(state: PhoneRotationState) {
        if (preferences.contains("phone_rotation_frozen")) return
        check(preferences.edit()
            .putBoolean("phone_rotation_frozen", state.frozen)
            .putInt("phone_rotation_value", state.rotation)
            .putBoolean("phone_rotation_raw", state.rawSnapshot)
            .putString("phone_rotation_accel", state.accelerometer)
            .putString("phone_rotation_user", state.userRotation)
            .putString("phone_rotation_posture", state.postureLock)
            .putString("phone_rotation_panel", state.sourcePanel)
            .putInt("phone_rotation_user_id", state.userId)
            .commit()) { moe.n4tsu.dextop.localText("uiUnableToPersistTheOriginalPhoneRotationState") }
    }

    fun phoneRotationState(): PhoneRotationState? {
        if (!preferences.contains("phone_rotation_frozen")) return null
        return PhoneRotationState(
            preferences.getBoolean("phone_rotation_frozen", false),
            preferences.getInt("phone_rotation_value", 0),
            preferences.getBoolean("phone_rotation_raw", false),
            preferences.getString("phone_rotation_accel", null),
            preferences.getString("phone_rotation_user", null),
            preferences.getString("phone_rotation_posture", null),
            preferences.getString("phone_rotation_panel", null),
            preferences.getInt("phone_rotation_user_id", -1)
        )
    }

    fun rememberForcedPhoneRotation(angle: Int) {
        preferences.edit().putString("phone_rotation_forced", angle.toString()).commit()
    }

    fun forcedPhoneRotation(): String? = preferences.getString("phone_rotation_forced", null)

    fun recordPhoneRotationPanelDeparture() {
        if (!hasPhoneRotationPanelDeparture()) {
            check(preferences.edit().putBoolean("phone_rotation_panel_departed", true).commit())
        }
    }

    fun hasPhoneRotationPanelDeparture(): Boolean =
        preferences.getBoolean("phone_rotation_panel_departed", false)

    fun deferPhoneRotation(deadline: Long, bootCount: Int) {
        check(preferences.edit().putLong("phone_rotation_return_deadline", deadline)
            .putInt("phone_rotation_return_boot", bootCount).commit()) {
            localText("uiUnableToPersistTheDextopRecoveryJournal")
        }
    }

    fun coverReaffirmationChecked(): Boolean =
        preferences.getBoolean("phone_rotation_cover_reaffirm_checked", false)

    fun markCoverReaffirmationChecked() {
        check(preferences.edit().putBoolean("phone_rotation_cover_reaffirm_checked", true).commit())
    }

    fun deferredPhoneRotationDeadline(): Long =
        preferences.getLong("phone_rotation_return_deadline", 0L)

    fun deferredPhoneRotationBoot(): Int =
        preferences.getInt("phone_rotation_return_boot", -1)

    // Desktop teardown is complete. Keep only the bounded rotation recovery,
    // not a recoverable desktop workspace which might restart on unlock.
    fun completeDesktopWithDeferredRotation() {
        check(deferredPhoneRotationDeadline() > 0 && phoneRotationState() != null)
        val editor = preferences.edit()
        preferences.all.keys.filterNot { it.startsWith("phone_rotation_") }.forEach { editor.remove(it) }
        check(editor.putString("phase", "idle").commit())
    }

    fun completePhoneRotation() {
        val editor = preferences.edit()
        preferences.all.keys.filter { it.startsWith("phone_rotation_") }.forEach { editor.remove(it) }
        check(editor.commit()) { localText("uiUnableToDiscardPersistedSystemSettingSnapshots") }
    }

    fun restoreSystemSettings(): Boolean {
        if (!preferences.getBoolean("transaction_open", false)) return true
        val resolver = context.contentResolver
        val keys = listOf(
            "enable_freeform_support",
            "force_resizable_activities",
            "force_desktop_mode_on_external_displays"
        )
        keys.forEach { key ->
            if (preferences.contains("global_present_$key")) {
                val value = if (preferences.getBoolean("global_present_$key", false)) {
                    preferences.getString("global_value_$key", "")
                } else null
                check(Settings.Global.putString(resolver, key, value)) {
                    moe.n4tsu.dextop.InlineStrings.format(moe.n4tsu.dextop.localText("uiUnableToRestore0"), key)
                }
            }
        }
        restoreSystemKeys(listOf("min_refresh_rate", "peak_refresh_rate"))
        val overlay = if (preferences.getBoolean("overlay_was_null", false)) null
            else preferences.getString("overlay_before", "")
        check(Settings.Global.putString(
            resolver,
            DisplayMirrorBackend.DISPLAY_SPECIFICATION,
            overlay
        )) { moe.n4tsu.dextop.localText("uiUnableToRestoreTheOriginalOverlayDisplaySetting") }
        val actual = Settings.Global.getString(resolver, DisplayMirrorBackend.DISPLAY_SPECIFICATION)
        check(actual == overlay) { moe.n4tsu.dextop.localText("uiTheOriginalOverlayDisplaySettingWasNotRestored") }
        restoreWallpaperDimensions()
        return true
    }

    /**
     * Re-sends the pre-session wallpaper dimensions after a temporary pane or
     * virtual-display size has disappeared. OEM launchers do not always issue
     * this hint themselves, leaving the wallpaper cropped after Dextop exits.
     */
    fun restoreWallpaperDimensions(): Boolean {
        val display = context.getSystemService(android.hardware.display.DisplayManager::class.java)
            .getDisplay(android.view.Display.DEFAULT_DISPLAY)
        val mode = display?.mode
        val width = preferences.getInt("wallpaper_width_before", 0).takeIf { it > 0 }
            ?: mode?.physicalWidth ?: context.resources.displayMetrics.widthPixels
        val height = preferences.getInt("wallpaper_height_before", 0).takeIf { it > 0 }
            ?: mode?.physicalHeight ?: context.resources.displayMetrics.heightPixels
        return runCatching {
            WallpaperManager.getInstance(context).suggestDesiredDimensions(width, height)
            Log.i("DextopSessionJournal", "wallpaper dimensions restored to ${width}x$height")
            true
        }.onFailure {
            Log.e("DextopSessionJournal", "wallpaper dimension restoration failed", it)
        }.getOrDefault(false)
    }

    fun running(displayId: Int) {
        preferences.edit()
            .putString("phase", "running")
            .putInt("display_id", displayId)
            .putLong("updated_at", System.currentTimeMillis())
            .apply()
    }

    fun paused() {
        preferences.edit()
            .putString("phase", "paused")
            .putInt("display_id", -1)
            .putLong("updated_at", System.currentTimeMillis())
            .commit()
    }

    fun snapshot(): Map<String, Any> = mapOf(
        "recoverable" to (preferences.getString("phase", "idle") != "idle"),
        "phase" to preferences.getString("phase", "idle").orEmpty(),
        "width" to preferences.getInt("width", 0),
        "height" to preferences.getInt("height", 0),
        "density" to preferences.getInt("density", 0),
        "decorations" to preferences.getBoolean("decorations", false),
        "transactionOpen" to preferences.getBoolean("transaction_open", false),
        "updatedAt" to preferences.getLong("updated_at", 0L)
    )

    fun clear(): Boolean {
        // Auto/cover cleanup shares this journal; a failed phone rotation
        // restore must remain recoverable even if that other session ends.
        if (phoneRotationState() != null) return false
        preferences.edit().clear().putString("phase", "idle").apply()
        return true
    }
}
