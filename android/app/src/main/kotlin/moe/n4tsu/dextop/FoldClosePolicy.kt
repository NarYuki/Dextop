package moe.n4tsu.dextop

/**
 * Distinguishes an actual inner-to-cover fold from an ordinary screen lock.
 * Android may publish an inactive/temporary panel during the hand-off, and
 * some Samsung software does not expose a hinge sensor. Only positive
 * physical evidence arms/triggers the policy; an absent signal is not a fold.
 */
internal class FoldClosePolicy {
    data class Panel(val width: Int, val height: Int) {
        val shortSide = minOf(width, height)
        val longSide = maxOf(width, height)
        val area = shortSide.toLong() * longSide.toLong()
        val aspect = if (longSide > 0) shortSide.toFloat() / longSide else 0f
        val valid = shortSide > 0 && longSide > 0

        fun isCoverOf(inner: Panel): Boolean =
            valid && inner.valid &&
                shortSide < inner.shortSide * 0.78f && area < inner.area * 0.72 &&
                kotlin.math.abs(aspect - inner.aspect) > 0.12f
    }

    enum class Decision { KEEP, WAIT, STOP }

    private var innerPanel: Panel? = null
    private var armed = false
    private var closedSince: Long? = null

    fun reset() {
        innerPanel = null
        armed = false
        closedSince = null
    }

    fun observe(
        eligible: Boolean,
        now: Long,
        hingeAngle: Float?,
        panel: Panel?,
        largestPhysicalPanel: Panel?,
        innerPosture: Boolean,
        knownBookFold: Boolean,
    ): Decision {
        if (!eligible) {
            closedSince = null
            return Decision.KEEP
        }

        val current = panel?.takeIf { it.valid }
        val angle = hingeAngle?.takeIf { it.isFinite() && it in 0f..180f }
        val hasLargerPanel = current != null &&
            largestPhysicalPanel?.let { current.isCoverOf(it) } == true
        // A changed logical resolution or rotation is not a different physical panel.
        // The Samsung book-fold fallback is limited to hardware with a broad inner display.
        val knownNarrowCover = knownBookFold && current != null && current.aspect < 0.62f
        val definitelyInner = current != null && !hasLargerPanel && !knownNarrowCover &&
            (innerPosture || angle?.let { it >= 30f } == true ||
                (knownBookFold && current.shortSide >= 1_000 && current.aspect >= 0.68f))
        if (!armed && definitelyInner) {
            armed = true
            innerPanel = current
        }
        // Once armed, remember the largest genuine inner size across lock/unlock
        // and noisy display events, rather than replacing it with a cover panel.
        if (definitelyInner &&
            (innerPanel?.area ?: 0L) <= current.area
        ) {
            innerPanel = current
        }
        if (!armed) return Decision.KEEP

        val closedByPanel = current != null &&
            (hasLargerPanel || innerPanel?.let { current.isCoverOf(it) } == true)
        val closedByHinge = angle?.let { it <= CLOSED_ANGLE_DEGREES } == true
        if (!closedByPanel && !closedByHinge) {
            closedSince = null
            return Decision.KEEP
        }
        val since = closedSince ?: now.also { closedSince = it }
        return if (now - since >= DEBOUNCE_MS) Decision.STOP else Decision.WAIT
    }

    companion object {
        const val DEBOUNCE_MS = 300L
        private const val CLOSED_ANGLE_DEGREES = 12f
    }
}
