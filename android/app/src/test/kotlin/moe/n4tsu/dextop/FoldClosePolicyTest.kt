package moe.n4tsu.dextop

import kotlin.test.Test
import kotlin.test.assertEquals

class FoldClosePolicyTest {
    private val inner = FoldClosePolicy.Panel(2504, 2256)
    private val outer = FoldClosePolicy.Panel(2520, 1080)
    private val policy = FoldClosePolicy()

    private fun observe(
        now: Long,
        panel: FoldClosePolicy.Panel? = inner,
        hinge: Float? = null,
        largest: FoldClosePolicy.Panel? = null,
        eligible: Boolean = true,
        innerPosture: Boolean = false,
        book: Boolean = true,
    ) = policy.observe(eligible, now, hinge, panel, largest, innerPosture, book)

    @Test fun ignoresFoldWhenDisabled() {
        observe(0, hinge = 180f)
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(100, outer, 0f, eligible = false))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900, outer, 0f, eligible = false))
    }

    @Test fun hingeClosesOnlyAfterDebounce() {
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(0, hinge = 180f))
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(100, hinge = 8f))
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(399, hinge = 8f))
        assertEquals(FoldClosePolicy.Decision.STOP, observe(400, hinge = 8f))
    }

    @Test fun sensorlessSamsungFold8UltraClosesOnCoverPanel() {
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(0))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(100, panel = null))
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(150, outer))
        assertEquals(FoldClosePolicy.Decision.STOP, observe(450, outer))
    }

    @Test fun coverHandoffMayFinishAfterScreenOff() {
        observe(0, hinge = 180f)
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(100, panel = null))
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(1_100, outer))
        assertEquals(FoldClosePolicy.Decision.STOP, observe(1_400, outer))
    }

    @Test fun ordinaryLockAndUnlockDoesNotStop() {
        observe(0, hinge = 180f)
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(400, panel = null))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900, panel = inner))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(1_500, panel = inner))
    }

    @Test fun partialFoldAndRotationDoNotStop() {
        observe(0)
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(300, hinge = 90f))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(800, FoldClosePolicy.Panel(2256, 2504), 90f))
    }

    @Test fun lowerResolutionWithSameAspectIsNotCoverPanel() {
        observe(0)
        val downscaled = FoldClosePolicy.Panel(1252, 1128)
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(300, downscaled))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900, downscaled))
    }

    @Test fun temporaryCoverSampleDuringUnfoldDoesNotStop() {
        observe(0)
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(100, outer))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(200))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900))
    }

    @Test fun intentionalCoverStartIsNotAnInnerToCoverFold() {
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(0, outer, 0f, inner))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900, outer, 0f, inner))
    }

    @Test fun staleOpenPostureCannotArmSamsungNarrowCover() {
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(0, outer, 180f, innerPosture = true))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900, outer, 0f))
    }

    @Test fun independentOutputSuspendsCandidateUntilPhoneDesktopIsEligibleAgain() {
        observe(0)
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(200, outer))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(500, outer, eligible = false))
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(600, outer))
        assertEquals(FoldClosePolicy.Decision.STOP, observe(900, outer))
    }

    @Test fun genericFoldableCanArmFromWindowPostureAndUsePhysicalPanelFallback() {
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(0, innerPosture = true, book = false))
        assertEquals(FoldClosePolicy.Decision.WAIT, observe(100, outer, largest = inner, book = false))
        assertEquals(FoldClosePolicy.Decision.STOP, observe(400, outer, largest = inner, book = false))
    }

    @Test fun invalidHingeAnglesCannotTriggerStop() {
        observe(0)
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(100, hinge = Float.NaN))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(900, hinge = -1f))
    }

    @Test fun stoppingClearsEvidenceBeforeNextManualStart() {
        observe(0)
        observe(100, outer)
        policy.reset()
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(400, outer, 0f, inner))
        assertEquals(FoldClosePolicy.Decision.KEEP, observe(800, outer, 0f, inner))
    }
}
