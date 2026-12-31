package moe.n4tsu.dextop

import android.content.Context
import android.view.Display
import android.provider.Settings
import android.os.SystemClock
import android.Manifest
import android.content.pm.PackageManager

/** Restores the default display's exact pre-session rotation policy. */
internal class PhoneRotationController(
    private val context: Context,
    private val privilegedAccess: PrivilegedAccess,
    private val sessionJournal: SessionJournal
) {
    private var state: PhoneRotationState? = null

    /** Capture before the activity asks Android to change its orientation. */
    fun capture() {
        if (state == null) {
            state = sessionJournal.phoneRotationState() ?: readState().also {
                sessionJournal.rememberPhoneRotation(it)
                OperationLog.i(context, "PhoneRotation", "captured panel=${it.sourcePanel} " +
                    "mode=${it.accelerometer} angle=${it.userRotation} posture=${it.postureLock}")
            }
        }
    }

    fun force(portrait: Boolean, halfTurn: Boolean = false) {
        capture()
        val baseRotation = rotationFor(portrait)
        val requested = if (halfTurn) (baseRotation + 2) % 4 else baseRotation
        setFrozen(requested)
        val original = state
        if (original != null && !PhoneRotationPolicy.mustWaitForPanel(original, panel())) {
            sessionJournal.rememberForcedPhoneRotation(requested)
            OperationLog.i(context, "PhoneRotation", "forced requested=$requested panel=${panel()} " +
                "storedAngle=${runCatching { readSetting("system", Settings.System.USER_ROTATION) }.getOrNull()}")
        }
    }

    fun restore(clear: Boolean = false, waitForReturn: Boolean = false): Boolean {
        val original = state ?: sessionJournal.phoneRotationState() ?: return true
        if (original.rawSnapshot && original.sourcePanel != null &&
            (waitForReturn || PhoneRotationPolicy.mustWaitForPanel(original, panel()))
        ) {
            OperationLog.i(context, "PhoneRotation", "waiting for original physical panel")
            return false
        }
        restoreState(original)
        if (clear) finishSnapshot()
        return true
    }

    fun hasDeferredRotation(): Boolean = sessionJournal.deferredPhoneRotationDeadline() > 0

    fun deferRotation() {
        if (!hasDeferredRotation()) {
            notePanelDeparture()
            sessionJournal.deferPhoneRotation(SystemClock.elapsedRealtime() + RETURN_TIMEOUT_MS, currentBoot())
            context.getSharedPreferences("dextop_cleanup_state", Context.MODE_PRIVATE).edit()
                .remove("phone_rotation_return_timing")
                .putString("phone_rotation_cover_reaffirm_status", "waiting for settled unlocked cover").apply()
            deferredStatus("waiting for original panel")
        }
    }

    fun cancelDeferredRotation() {
        if (hasDeferredRotation()) {
            deferredStatus("cancelled")
            finishSnapshot()
        }
    }

    fun deferredDeadline(): Long = sessionJournal.deferredPhoneRotationDeadline()

    fun notePanelDeparture() {
        val original = state ?: sessionJournal.phoneRotationState() ?: return
        if (PhoneRotationPolicy.differentPhysicalPanel(original.sourcePanel, panel())) {
            sessionJournal.recordPhoneRotationPanelDeparture()
        }
    }

    private fun currentBoot(): Int = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
    }.getOrDefault(-1)

    private fun deferredStatus(status: String) {
        val original = sessionJournal.phoneRotationState()
        val mode = runCatching { readSetting("system", Settings.System.ACCELEROMETER_ROTATION) }.getOrNull()
        val angle = runCatching { readSetting("system", Settings.System.USER_ROTATION) }.getOrNull()
        context.getSharedPreferences("dextop_cleanup_state", Context.MODE_PRIVATE).edit()
            .putString("phone_rotation_return_status", "$status; panel=${panel()} source=${original?.sourcePanel} " +
                "mode=$mode angle=$angle originalMode=${original?.accelerometer} " +
                "originalAngle=${original?.userRotation} forced=${sessionJournal.forcedPhoneRotation()}")
            .apply()
    }

    fun deferredDecision(openHinge: Boolean, folded: Boolean, otherSession: Boolean):
        PhoneRotationPolicy.ReturnDecision {
        val original = sessionJournal.phoneRotationState() ?: return PhoneRotationPolicy.ReturnDecision.CANCEL
        notePanelDeparture()
        val display = defaultDisplay()
        val boot = currentBoot()
        return PhoneRotationPolicy.onPanelReturn(
            original, panel(display), display?.state == Display.STATE_ON,
            openHinge || sessionJournal.hasPhoneRotationPanelDeparture(),
            folded, boot >= 0 && boot == sessionJournal.deferredPhoneRotationBoot(),
            SystemClock.elapsedRealtime(), sessionJournal.deferredPhoneRotationDeadline(), otherSession,
            readSetting("system", Settings.System.ACCELEROMETER_ROTATION),
            readSetting("system", Settings.System.USER_ROTATION),
            sessionJournal.forcedPhoneRotation()
        )
    }

    fun restoreDeferredRotation(
        clear: Boolean,
        openHinge: Boolean,
        folded: Boolean,
        otherSession: Boolean,
        observedAt: Long
    ): Boolean {
        val original = sessionJournal.phoneRotationState() ?: return false
        if (deferredDecision(openHinge, folded, otherSession) != PhoneRotationPolicy.ReturnDecision.RESTORE) return false
        if (!clear && !sessionJournal.coverReaffirmationChecked()) {
            context.getSharedPreferences("dextop_cleanup_state", Context.MODE_PRIVATE).edit()
                .putString("phone_rotation_cover_reaffirm_status", "skipped: source returned before settled unlocked cover").apply()
        }
        val start = SystemClock.elapsedRealtime()
        val observedDisplay = defaultDisplay()
        val beforePanel = panel(observedDisplay)
        val beforeState = observedDisplay?.state
        val beforeRotation = observedDisplay?.rotation
        val writes = mutableListOf<String>()
        var completed = false
        try {
            // The cover's lock preference may have changed while closed.
            // Never overwrite its posture map when restoring the source.
            val currentPosture = runCatching { readSetting("secure", PhoneRotationPolicy.POSTURE_LOCK) }.getOrNull()
            restoreState(original.copy(postureLock = currentPosture), preferDirect = true, timings = writes)
            completed = true
        } finally {
            val end = SystemClock.elapsedRealtime()
            val display = defaultDisplay()
            val prefs = context.getSharedPreferences("dextop_cleanup_state", Context.MODE_PRIVATE)
            val label = if (clear) "verification" else "initial"
            val timing = "$label observationElapsedMs=$observedAt " +
                "panel=$beforePanel state=$beforeState rotationBefore=$beforeRotation " +
                "startAfterObservationMs=${start - observedAt} totalMs=${end - start} " +
                "writes=${writes.joinToString(",").ifEmpty { "none" }} " +
                "rotationAfter=${display?.rotation} panelAfter=${panel(display)} " +
                "stateAfter=${display?.state} " +
                "angleAfter=${runCatching { readSetting("system", Settings.System.USER_ROTATION) }.getOrNull()} " +
                "modeAfter=${runCatching { readSetting("system", Settings.System.ACCELEROMETER_ROTATION) }.getOrNull()} success=$completed"
            val previous = prefs.getString("phone_rotation_return_timing", "").orEmpty()
            prefs.edit().putString("phone_rotation_return_timing",
                listOf(previous, timing).filter { it.isNotBlank() }.joinToString(" | ").takeLast(2000)).apply()
            deferredStatus(if (!completed) "restore failed" else if (clear) "restored" else "restored; verifying")
        }
        if (clear) finishSnapshot()
        return true
    }

    /** On supported firmware, at the first settled cover unlock, reassert an already identical WMS lock. */
    fun reaffirmSettledCover(trigger: String) {
        if (!hasDeferredRotation() || sessionJournal.coverReaffirmationChecked()) return
        val original = sessionJournal.phoneRotationState() ?: return
        val display = defaultDisplay()
        val currentPanel = panel(display)
        // No write or one-shot consumption until we actually have an awake
        // cover panel. An inner return is handled by the existing recovery.
        if (display?.state != Display.STATE_ON ||
            !PhoneRotationPolicy.differentPhysicalPanel(original.sourcePanel, currentPanel)
        ) return
        fun status(detail: String) {
            val prefs = context.getSharedPreferences("dextop_cleanup_state", Context.MODE_PRIVATE)
            prefs.edit().putString("phone_rotation_cover_reaffirm_status",
                "$trigger elapsedMs=${SystemClock.elapsedRealtime()} panel=$currentPanel " +
                    "source=${original.sourcePanel} $detail").apply()
        }
        // One test per fold-stop session, even if the exact value is not
        // eligible. Don't keep trying as a user changes settings on cover.
        sessionJournal.markCoverReaffirmationChecked()
        val boot = currentBoot()
        if (boot < 0 || boot != sessionJournal.deferredPhoneRotationBoot() ||
            SystemClock.elapsedRealtime() >= deferredDeadline() || original.userId != userId()
        ) { status("skipped: stale or different user"); return }
        val mode = readSetting("system", Settings.System.ACCELEROMETER_ROTATION)
        val angle = readSetting("system", Settings.System.USER_ROTATION)
        val posture = runCatching { readSetting("secure", PhoneRotationPolicy.POSTURE_LOCK) }.getOrNull()
        val skip = PhoneRotationPolicy.coverReaffirmSkipReason(original, currentPanel, mode, angle, display.rotation, posture)
        if (skip != null) { status("skipped: $skip mode=$mode angle=$angle rotation=${display.rotation}"); return }
        val type = runCatching { Class.forName(WINDOW_MANAGER_INTERFACE) }.getOrNull()
        val service = runCatching { privilegedAccess.service("window", WINDOW_MANAGER_INTERFACE) }.getOrNull()
        if (type == null || service == null) { status("skipped: WMS verification unavailable"); return }
        val frozenMethod = type.methods.firstOrNull {
            it.name == "isDisplayRotationFrozen" && it.parameterTypes.size == 1
        }
        val userAngleMethod = type.methods.firstOrNull {
            it.name == "getDisplayUserRotation" && it.parameterTypes.size == 1
        }
        val wmFrozen = runCatching { frozenMethod?.invoke(service, Display.DEFAULT_DISPLAY) as? Boolean }.getOrNull()
        val wmAngle = runCatching { userAngleMethod?.invoke(service, Display.DEFAULT_DISPLAY) as? Int }.getOrNull()
        if (wmFrozen != true || wmAngle != 0) {
            status("skipped: WMS lock not confirmed frozen=$wmFrozen angle=$wmAngle")
            return
        }
        // Reconfirm both physical cover and exact already-selected lock
        // immediately before asking WMS to reassert that very same state.
        val before = defaultDisplay()
        if (before?.state != Display.STATE_ON || panel(before) != currentPanel ||
            PhoneRotationPolicy.coverReaffirmSkipReason(original, panel(before),
                readSetting("system", Settings.System.ACCELEROMETER_ROTATION),
                readSetting("system", Settings.System.USER_ROTATION), before.rotation,
                runCatching { readSetting("secure", PhoneRotationPolicy.POSTURE_LOCK) }.getOrNull()) != null
        ) { status("skipped: changed cover state before reaffirm"); return }
        val start = SystemClock.elapsedRealtime()
        runCatching { setFrozen(0) }.onFailure {
            status("attempt failed: ${it.javaClass.simpleName} durationMs=${SystemClock.elapsedRealtime() - start}")
            return
        }
        val after = defaultDisplay()
        val modeAfter = readSetting("system", Settings.System.ACCELEROMETER_ROTATION)
        val angleAfter = readSetting("system", Settings.System.USER_ROTATION)
        val frozenAfter = runCatching { frozenMethod?.invoke(service, Display.DEFAULT_DISPLAY) as? Boolean }.getOrNull()
        val wmAngleAfter = runCatching { userAngleMethod?.invoke(service, Display.DEFAULT_DISPLAY) as? Int }.getOrNull()
        val unchanged = panel(after) == currentPanel && after?.rotation == 0 && modeAfter == "0" && angleAfter == "0" &&
            frozenAfter == true && wmAngleAfter == 0
        status("attempted WMS same-lock reaffirm durationMs=${SystemClock.elapsedRealtime() - start} " +
            "modeBefore=$mode angleBefore=$angle modeAfter=$modeAfter angleAfter=$angleAfter " +
            "rotationAfter=${after?.rotation} wmFrozenAfter=$frozenAfter wmAngleAfter=$wmAngleAfter " +
            "unchanged=$unchanged; inner fallback retained")
    }

    private fun finishSnapshot() {
        sessionJournal.completePhoneRotation()
        state = null
    }

    /** Follow the host display while retaining the pre-session state for final restoration. */
    fun followSystem() {
        capture()
        thaw()
    }

    private fun defaultDisplay(): Display? =
        context.getSystemService(android.hardware.display.DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY)

    private fun panel(display: Display? = defaultDisplay()): String? =
        display?.mode?.let { "${it.physicalWidth}x${it.physicalHeight}" }

    private fun userId(): Int = android.os.Process.myUid() / 100000

    private fun readState(): PhoneRotationState {
        val resolver = context.contentResolver
        val mode = Settings.System.getString(resolver, Settings.System.ACCELEROMETER_ROTATION)
        val angle = Settings.System.getString(resolver, Settings.System.USER_ROTATION)
        val posture = runCatching {
            Settings.Secure.getString(resolver, PhoneRotationPolicy.POSTURE_LOCK)
        }.getOrNull()?.takeIf(PhoneRotationPolicy::validPostureLock)
        // The displayed rotation may be overridden by an app or a foldable
        // panel's natural orientation. The persisted user setting is the
        // actual rotation-lock preference.
        val frozen = mode?.toIntOrNull()?.let { it == 0 } ?: run {
            val type = Class.forName(WINDOW_MANAGER_INTERFACE)
            val service = privilegedAccess.service("window", WINDOW_MANAGER_INTERFACE)
            type.methods.firstOrNull {
                it.name == "isDisplayRotationFrozen" && it.parameterTypes.size == 1
            }?.invoke(service, Display.DEFAULT_DISPLAY) as? Boolean
                ?: type.methods.firstOrNull {
                    it.name == "isRotationFrozen" && it.parameterTypes.isEmpty()
                }?.invoke(service) as? Boolean
                ?: error(localText("uiUnableToRestoreTheDeviceState"))
        }
        val rotation = angle?.toIntOrNull()?.takeIf { it in 0..3 }
            ?: context.getSystemService(android.hardware.display.DisplayManager::class.java)
                .getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: 0
        return PhoneRotationState(frozen, rotation, true, mode, angle, posture, panel(), userId())
    }

    private fun readSetting(namespace: String, key: String): String? =
        if (namespace == "secure") Settings.Secure.getString(context.contentResolver, key)
        else Settings.System.getString(context.contentResolver, key)

    private fun restoreState(
        original: PhoneRotationState,
        preferDirect: Boolean = false,
        timings: MutableList<String>? = null
    ) {
        if (!original.rawSnapshot) {
            // Backward compatibility for a journal written by an older build.
            if (original.frozen) setFrozen(original.rotation) else thaw()
        } else {
            check(original.userId == userId()) { localText("uiUnableToRestoreTheDeviceState") }
            val modeBefore = readSetting("system", Settings.System.ACCELEROMETER_ROTATION)
            val angleBefore = readSetting("system", Settings.System.USER_ROTATION)
            val postureBefore = runCatching { readSetting("secure", PhoneRotationPolicy.POSTURE_LOCK) }.getOrNull()
            if (preferDirect) {
                check(PhoneRotationPolicy.stillOwned(original, modeBefore, angleBefore, sessionJournal.forcedPhoneRotation())) {
                    localText("uiUnableToRestoreTheDeviceState")
                }
            }
            val writes = PhoneRotationPolicy.restoreWrites(original, panel(), modeBefore, angleBefore, postureBefore)
            for (write in writes) {
                if (readSetting(write.namespace, write.key) == write.value) continue
                // Keep legacy/manual stop unchanged. On a confirmed deferred
                // return, use the already-granted same-user provider directly
                // for the two known system rotation keys; avoid spawning a
                // privileged settings process on the first visible frame.
                fun shell(): Boolean {
                    val args = if (write.value == null) {
                        arrayOf("settings", "--user", userId().toString(), "delete", write.namespace, write.key)
                    } else {
                        arrayOf("settings", "--user", userId().toString(), "put", write.namespace, write.key, write.value)
                    }
                    return privilegedAccess.execute(*args).succeeded
                }
                if (!preferDirect) {
                    check(shell() && readSetting(write.namespace, write.key) == write.value) {
                        InlineStrings.format(localText("uiUnableToRestore0"), write.key)
                    }
                    continue
                }
                val directAllowed = PhoneRotationPolicy.canWriteDirectly(write,
                    context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED)
                var directMs: Long? = null
                var shellMs: Long? = null
                var route: PhoneRotationPolicy.WriteRoute? = null
                try {
                    route = PhoneRotationPolicy.writeVerified(
                        write, directAllowed,
                        expectedBefore = when (write.key) {
                            Settings.System.ACCELEROMETER_ROTATION -> modeBefore
                            Settings.System.USER_ROTATION -> angleBefore
                            else -> postureBefore
                        },
                        read = { readSetting(write.namespace, write.key) },
                        checkPanel = {
                            val display = defaultDisplay()
                            check(display?.state == Display.STATE_ON &&
                                !PhoneRotationPolicy.mustWaitForPanel(original, panel(display))) {
                                localText("uiTheActiveDisplayIsUnavailableForOrientationChange")
                            }
                            check(original.userId == userId())
                        },
                        direct = {
                            val started = SystemClock.elapsedRealtime()
                            try {
                                Settings.System.putString(context.contentResolver, write.key, write.value)
                            } finally {
                                directMs = SystemClock.elapsedRealtime() - started
                            }
                        },
                        shell = {
                            val started = SystemClock.elapsedRealtime()
                            try { shell() } finally { shellMs = SystemClock.elapsedRealtime() - started }
                        }
                    )
                } finally {
                    timings?.add("${write.key}:${route?.name ?: "FAILED"} directMs=$directMs shellMs=$shellMs " +
                        "readback=${runCatching { readSetting(write.namespace, write.key) }.getOrNull()}")
                }
            }
        }
        OperationLog.i(context, "PhoneRotation", "restored pre-session rotation policy")
    }

    private fun setFrozen(rotation: Int) {
        val type = Class.forName(WINDOW_MANAGER_INTERFACE)
        val service = privilegedAccess.service("window", WINDOW_MANAGER_INTERFACE)
        val method = type.methods.first {
            it.name == "freezeDisplayRotation" && it.parameterTypes.size >= 2
        }
        val args: Array<Any?> = method.parameterTypes.mapIndexed { index, parameter ->
            when {
                index == 0 -> Display.DEFAULT_DISPLAY
                index == 1 -> rotation
                parameter == String::class.java -> context.packageName
                parameter == Boolean::class.javaPrimitiveType -> true
                else -> null
            }
        }.toTypedArray()
        method.invoke(service, *args)
    }

    private fun rotationFor(portrait: Boolean): Int {
        val naturalLandscape = runCatching {
            context.getSystemService(android.hardware.display.DisplayManager::class.java)
                .getDisplay(Display.DEFAULT_DISPLAY)
                ?.mode
                ?.let { it.physicalWidth > it.physicalHeight }
        }.getOrNull()
        // If the vendor does not expose Display.Mode, retain the conventional
        // portrait-natural mapping used by AOSP phones.
        return when {
            naturalLandscape == true && portrait -> 1
            naturalLandscape == true && !portrait -> 0
            naturalLandscape == false && portrait -> 0
            else -> 1
        }
    }

    private fun thaw() {
        val type = Class.forName(WINDOW_MANAGER_INTERFACE)
        val service = privilegedAccess.service("window", WINDOW_MANAGER_INTERFACE)
        val method = type.methods.firstOrNull {
            it.name == "thawDisplayRotation" && it.parameterTypes.isNotEmpty()
        } ?: type.methods.firstOrNull {
            it.name == "thawRotation"
        } ?: error(NativeStrings.text("nativeRotationReleaseUnsupported"))
        val args: Array<Any?> = method.parameterTypes.mapIndexed { index, parameter ->
            when {
                index == 0 && method.name == "thawDisplayRotation" -> Display.DEFAULT_DISPLAY
                parameter == String::class.java -> context.packageName
                else -> null
            }
        }.toTypedArray()
        method.invoke(service, *args)
    }

    companion object {
        private const val RETURN_TIMEOUT_MS = 86_400_000L
        private const val WINDOW_MANAGER_INTERFACE = "android.view.IWindowManager"

        fun restoreRecorded(
            context: Context,
            privilegedAccess: PrivilegedAccess,
            sessionJournal: SessionJournal,
            clear: Boolean = true
        ): Boolean {
            return PhoneRotationController(context, privilegedAccess, sessionJournal).restore(clear = clear)
        }
    }
}
