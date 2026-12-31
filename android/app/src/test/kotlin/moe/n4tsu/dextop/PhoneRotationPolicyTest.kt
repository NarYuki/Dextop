package moe.n4tsu.dextop

import org.junit.Assert.*
import org.junit.Test

class PhoneRotationPolicyTest {
    private val inner = "2448x1848"
    private val cover = "904x2316"
    private fun snapshot(mode: String? = "0", angle: String? = "1", posture: String? = null) =
        PhoneRotationState(mode == "0", 0, true, mode, angle, posture, inner, 0)
    private fun writes(original: PhoneRotationState, panel: String? = inner, mode: String? = "0",
                       angle: String? = "0", posture: String? = null) =
        PhoneRotationPolicy.restoreWrites(original, panel, mode, angle, posture)

    @Test fun restoresStoredPortraitAngleNotRenderedLandscapeAngle() {
        assertEquals(listOf(PhoneRotationPolicy.Write("system", "user_rotation", "1")), writes(snapshot()))
    }
    @Test fun restoresLockedLandscapeRatherThanForcingPortrait() {
        assertEquals(listOf(PhoneRotationPolicy.Write("system", "user_rotation", "3")),
            writes(snapshot(angle = "3")))
    }
    @Test fun restoresAutoModeAndLatentUserAngle() {
        assertEquals(listOf(PhoneRotationPolicy.Write("system", "accelerometer_rotation", "1"),
            PhoneRotationPolicy.Write("system", "user_rotation", "2")),
            writes(snapshot(mode = "1", angle = "2")))
    }
    @Test fun foldedStopDoesNotWriteInnerRotationAgainstCover() {
        assertTrue(writes(snapshot(), cover).isEmpty())
    }
    @Test fun foldWithPostureMapDoesNotOverwriteCoverLockSwitch() {
        val before = "0:2:1:0:2:1"
        val after = "0:2:1:0:2:2"
        assertTrue(writes(snapshot(posture = before), cover, mode = "1", posture = after).isEmpty())
    }
    @Test fun samePanelMapIsRestoredBeforeModeRecheck() {
        val before = "0:2:1:0:2:1"
        val after = "0:2:1:0:2:2"
        assertEquals(listOf(PhoneRotationPolicy.Write("secure", PhoneRotationPolicy.POSTURE_LOCK, before),
            PhoneRotationPolicy.Write("system", "user_rotation", "1")),
            writes(snapshot(posture = before), mode = "1", posture = after))
        assertEquals(listOf(PhoneRotationPolicy.Write("system", "accelerometer_rotation", "0")),
            writes(snapshot(posture = before), mode = "1", angle = "1", posture = before))
    }
    @Test fun missingPostureMapIsNotSynthesized() {
        assertTrue(writes(snapshot(), posture = "0:2:2:1").none { it.namespace == "secure" })
    }
    @Test fun originalAbsentValuesAreDeletedNotInvented() {
        assertEquals(listOf(PhoneRotationPolicy.Write("system", "accelerometer_rotation", null),
            PhoneRotationPolicy.Write("system", "user_rotation", null)), writes(snapshot(null, null)))
    }
    @Test fun unchangedSettingsNeedNoWrites() {
        assertTrue(writes(snapshot(), angle = "1").isEmpty())
    }
    @Test fun invalidOrUnknownPostureMapsAreNotWritten() {
        for (bad in listOf("", "0:3", "0", "abc:1")) {
            assertFalse(PhoneRotationPolicy.validPostureLock(bad))
            assertTrue(writes(snapshot(posture = bad), posture = "0:2:2:1").none { it.namespace == "secure" })
        }
    }
    @Test fun lockSuspendResumeUsesSameOriginalSnapshot() {
        val original = snapshot(mode = "1", angle = "2")
        val first = writes(original)
        assertEquals(first, writes(original))
        assertTrue(writes(original, mode = "1", angle = "2").isEmpty())
    }
    @Test fun recoveryRepeatDoesNotRewriteAlreadyRestoredValues() {
        val original = snapshot(posture = "0:2:2:1")
        assertTrue(writes(original, cover, mode = "1", angle = "1", posture = "0:2:2:1").isEmpty())
    }
    private fun returned(
        panel: String? = inner, displayReady: Boolean = true, confirmedReturn: Boolean = true,
        folded: Boolean = false, sameBoot: Boolean = true, now: Long = 500,
        deadline: Long = 86400000, otherSession: Boolean = false,
        mode: String? = "0", angle: String? = "0", forced: String? = "0"
    ) = PhoneRotationPolicy.onPanelReturn(snapshot(), panel, displayReady, confirmedReturn,
        folded, sameBoot, now, deadline, otherSession, mode, angle, forced)

    @Test fun rotatedModeDimensionsAreSamePhysicalPanel() {
        assertTrue(PhoneRotationPolicy.samePhysicalPanel(inner, "1848x2448"))
        assertTrue(PhoneRotationPolicy.samePhysicalPanel(inner, "1224x924"))
        assertFalse(PhoneRotationPolicy.samePhysicalPanel(inner, cover))
    }
    @Test fun foldedStaleInnerPanelDoesNotTriggerRestore() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(folded = true))
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(displayReady = false))
    }
    @Test fun coverAndMissingPanelWaitUntilOriginalReturns() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(panel = cover))
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(panel = null))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned())
    }
    @Test fun delayedReopenBeforeDeadlineRestores() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(panel = cover, now = 60000))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned(now = 86399000))
    }
    @Test fun lateReopenOrNewSessionCancelsOldRestore() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.CANCEL, returned(now = 86400000))
        assertEquals(PhoneRotationPolicy.ReturnDecision.CANCEL, returned(otherSession = true))
    }
    @Test fun changedUserOrientationIsNotOverwritten() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.RECHECK, returned(angle = "3"))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RECHECK, returned(mode = "1"))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RECHECK, returned(forced = null))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned(angle = "1"))
    }
    @Test fun firstConfirmedActiveSourceEventRestoresImmediately() {
        // No arbitrary wait or power-interactivity flag in the policy.
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned(now = 1))
    }
    @Test fun staleSourceModeWithoutPhysicalDepartureOrOpenEvidenceWaits() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(confirmedReturn = false))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned(confirmedReturn = true))
    }
    @Test fun unknownOrScreenOffPanelNeverWrites() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(panel = null))
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(displayReady = false))
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(panel = cover, displayReady = true))
    }
    @Test fun overnightSameBootReopenAndRebootGuard() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned(now = 43200000))
        assertEquals(PhoneRotationPolicy.ReturnDecision.CANCEL, returned(now = 500, sameBoot = false))
        assertEquals(PhoneRotationPolicy.ReturnDecision.CANCEL, returned(now = 86400000, sameBoot = true))
    }
    @Test fun transientCoverSettingIsRecheckedWithoutWriting() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.RECHECK, returned(mode = "1"))
        assertEquals(PhoneRotationPolicy.ReturnDecision.RESTORE, returned(mode = "0"))
    }
    @Test fun timingAppliesFirstConfirmedReturnWithNoScheduledWait() {
        val action = PhoneRotationPolicy.returnAction(
            PhoneRotationPolicy.ReturnStage.FIRST, returned(now = 1))
        assertEquals(PhoneRotationPolicy.ReturnAction.APPLY_NOW, action)
        assertEquals(250L, PhoneRotationPolicy.VERIFY_AFTER_WRITE_MS)
    }
    @Test fun mismatchIsCheckedOnlyOnceWithin50msThenAppliedOrCancelled() {
        val mismatch = returned(mode = "1")
        assertEquals(PhoneRotationPolicy.ReturnAction.CHECK_ONCE,
            PhoneRotationPolicy.returnAction(PhoneRotationPolicy.ReturnStage.FIRST, mismatch))
        assertEquals(50L, PhoneRotationPolicy.HANDOFF_RECHECK_MS)
        assertEquals(PhoneRotationPolicy.ReturnAction.CANCEL,
            PhoneRotationPolicy.returnAction(PhoneRotationPolicy.ReturnStage.HANDOFF_RECHECK, mismatch))
        assertEquals(PhoneRotationPolicy.ReturnAction.APPLY_NOW,
            PhoneRotationPolicy.returnAction(PhoneRotationPolicy.ReturnStage.HANDOFF_RECHECK, returned()))
        assertEquals(PhoneRotationPolicy.ReturnAction.VERIFY_NOW,
            PhoneRotationPolicy.returnAction(PhoneRotationPolicy.ReturnStage.VERIFY, returned()))
    }
    @Test fun directWriteAllowedOnlyForGrantedExactSystemValues() {
        val angle = PhoneRotationPolicy.Write("system", "user_rotation", "0")
        assertTrue(PhoneRotationPolicy.canWriteDirectly(angle, true))
        assertFalse(PhoneRotationPolicy.canWriteDirectly(angle, false))
        assertFalse(PhoneRotationPolicy.canWriteDirectly(angle.copy(value = null), true))
        assertFalse(PhoneRotationPolicy.canWriteDirectly(angle.copy(key = "unrelated"), true))
        assertFalse(PhoneRotationPolicy.canWriteDirectly(
            PhoneRotationPolicy.Write("secure", PhoneRotationPolicy.POSTURE_LOCK, "0:1"), true))
    }

    @Test fun directSuccessfulReadbackAvoidsShell() {
        val write = PhoneRotationPolicy.Write("system", "user_rotation", "0")
        var value = "1"
        var shellCalls = 0
        val route = PhoneRotationPolicy.writeVerified(write, true, "1", { value }, {},
            { value = "0"; true }, { shellCalls++; true })
        assertEquals(PhoneRotationPolicy.WriteRoute.DIRECT, route)
        assertEquals(0, shellCalls)
    }

    @Test fun directDeniedOrUnavailableFallsBackToShellAndVerifies() {
        val write = PhoneRotationPolicy.Write("system", "user_rotation", "0")
        var value = "1"
        var calls = 0
        val route = PhoneRotationPolicy.writeVerified(write, true, "1", { value }, {},
            { throw SecurityException("denied") }, { calls++; value = "0"; true })
        assertEquals(PhoneRotationPolicy.WriteRoute.SHELL, route)
        assertEquals(1, calls)
        value = "1"
        val denied = PhoneRotationPolicy.writeVerified(write, false, "1", { value }, {},
            { fail("must not call provider when denied"); false }, { value = "0"; true })
        assertEquals(PhoneRotationPolicy.WriteRoute.SHELL, denied)
    }

    @Test fun directFalseWithVerifiedReadbackDoesNotRewrite() {
        val write = PhoneRotationPolicy.Write("system", "user_rotation", "0")
        var value = "1"
        val route = PhoneRotationPolicy.writeVerified(write, true, "1", { value }, {},
            { value = "0"; false }, { fail("already restored"); false })
        assertEquals(PhoneRotationPolicy.WriteRoute.DIRECT, route)
    }

    @Test fun changedUserValueNeverGetsFallback() {
        val write = PhoneRotationPolicy.Write("system", "user_rotation", "0")
        var value = "1"
        assertThrows(IllegalStateException::class.java) {
            PhoneRotationPolicy.writeVerified(write, true, "1", { value }, {},
                { value = "3"; false }, { fail("user value must not be overwritten"); false })
        }
        assertThrows(IllegalStateException::class.java) {
            PhoneRotationPolicy.writeVerified(write, true, "1", { value }, {},
                { fail("stale snapshot must not write"); false }, { fail("stale snapshot"); false })
        }
    }

    @Test fun coverHandoffBeforeFallbackBlocksShell() {
        val write = PhoneRotationPolicy.Write("system", "user_rotation", "0")
        var panelChecks = 0
        assertThrows(IllegalStateException::class.java) {
            PhoneRotationPolicy.writeVerified(write, true, "1", { "1" },
                { check(++panelChecks == 1) { "panel changed" } }, { false },
                { fail("wrong panel"); false })
        }
    }

    @Test fun missingValueDeletionUsesExistingShellAndVerifies() {
        val write = PhoneRotationPolicy.Write("system", "user_rotation", null)
        var value: String? = "1"
        val route = PhoneRotationPolicy.writeVerified(write, false, "1", { value }, {},
            { fail("null is deletion, not direct write"); false }, { value = null; true })
        assertEquals(PhoneRotationPolicy.WriteRoute.SHELL, route)
    }

    @Test fun closeThenOpenLockedThenUnlockInnerUsesDisplayReturn() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(panel = cover))
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT, returned(displayReady = false))
        assertEquals(PhoneRotationPolicy.ReturnAction.APPLY_NOW,
            PhoneRotationPolicy.returnAction(PhoneRotationPolicy.ReturnStage.FIRST, returned()))
    }

    @Test fun closeThenUnlockCoverThenOpenAlreadyUnlockedWaitsForInner() {
        assertEquals(PhoneRotationPolicy.ReturnDecision.WAIT,
            returned(panel = cover, displayReady = true, confirmedReturn = true))
        assertEquals(PhoneRotationPolicy.ReturnAction.APPLY_NOW,
            PhoneRotationPolicy.returnAction(PhoneRotationPolicy.ReturnStage.FIRST, returned()))
    }
    private fun coverExperimentSnapshot() =
        PhoneRotationState(true, 0, true, "0", "0", null, "2256x2504", 0)

    @Test fun exactPortraitLockedCoverCanReaffirmWithoutChangingPreference() {
        assertNull(PhoneRotationPolicy.coverReaffirmSkipReason(
            coverExperimentSnapshot(), "904x2316", "0", "0", 0, null))
    }
    @Test fun anyCoverModeAngleOrMappingMismatchSkips() {
        val original = coverExperimentSnapshot()
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original, "904x2316", "1", "0", 0, null))
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original, "904x2316", "0", "1", 1, null))
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original, "904x2316", "0", "0", 1, null))
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original, "2316x904", "0", "0", 0, null))
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original, "2256x2504", "0", "0", 0, null))
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original, "904x2316", "0", "0", 0, "0:1:2:1"))
        assertNotNull(PhoneRotationPolicy.coverReaffirmSkipReason(original.copy(userRotation = "1"), "904x2316", "0", "0", 0, null))
    }
}
