package moe.n4tsu.dextop.plasma

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.os.SystemClock
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dextop Auto's tutorial: a few pages that cover everything beside the bar. One half of a page
 * is a picture or a practice area, the other half a title, a sentence and the buttons.
 *
 * The bar page leaves the real bar visible and writes next to each of its buttons what it does,
 * so there is nothing to press through. The practice pages exist only for Driving: it gets no
 * touch stream from Android Auto, only taps, scrolls, flings and pinches without a starting
 * point, so Dextop uses the last tap as the point a following gesture acts on (see
 * MirrorService.carGestureStart: within 1.5 s of a tap, renewed while gestures follow each
 * other). Parking receives ordinary touch and skips them.
 *
 * [target] gives the bounds of a named part of DextopAutoView ("rail", "status", "home", "task",
 * "display", "back"); [show] opens one of its pages.
 */
@SuppressLint("ViewConstructor")
internal class AutoTutorial(
    context: Context,
    private val colors: AutoColors,
    private val unit: Float,
    driving: Boolean,
    private val target: (String) -> Rect?,
    private val show: (String) -> Unit,
    private val onDone: () -> Unit,
) : FrameLayout(context) {
    private enum class Kind { WELCOME, BAR, SCROLL, PINCH, DONE }

    private class Step(val kind: Kind, val title: String, val text: String, val tip: String = "")

    /** A bar button named by its [target], with what the page writes next to it. */
    private class BarItem(val target: String, val title: String, val text: String)

    private fun tr(key: String) = moe.n4tsu.dextop.InlineStrings.pick(resources.configuration.locales[0], key)
    private fun dp(n: Int) = (n * unit).roundToInt()
    private fun dpf(n: Float) = n * unit

    private val steps = listOfNotNull(
        Step(Kind.WELCOME, tr("uiWelcomeToDextopAuto"), tr("uiYourPhoneSAppsOnTheCarScreen")),
        Step(Kind.BAR, tr("uiTheBar"), tr("uiEverythingIsDoneFromTheButtonsOnTheBar")),
        Step(Kind.SCROLL, tr("uiPracticeScroll"), tr("uiTapInsideTheFrameOnceThenSwipeUpWithin15Seconds"),
            tr("uiTheTappedSpotIsWhereTheScrollHappensATapAlsoPressesButtonsSoInAppsPickASpotThatDoesNothingWhenPresse"))
            .takeIf { driving },
        Step(Kind.PINCH, tr("uiPracticePinch"), tr("uiTapTheSquareThenSpreadTwoFingersToEnlargeIt")).takeIf { driving },
        Step(Kind.DONE, tr("uiYouReAllSet"), tr("uiFindThisAgainAnyTimeInTheButtonUnderQuickControlsInSettings")),
    )

    private val barItems = listOf(
        BarItem("status", tr("uiSettings"), tr("uiPressTheClockToOpenThem")),
        BarItem("home", tr("uiHome"), tr("uiPressAgainForAllApps")),
        BarItem("task", tr("uiOpenApps"), tr("uiPressToSwitchHoldForSplitScreen")),
        BarItem("display", tr("uiScreen"), tr("uiSplitZoomAndFullScreen")),
        BarItem("back", tr("uiBack"), tr("uiClosesThePageOrGoesBackInAnApp")),
    )

    private var index = 0
    private var stepStarted = SystemClock.uptimeMillis()
    private var leaving = false
    /** The practice of this page is done; the next page follows shortly. */
    private var completed = false

    // Practice state: whether the area was touched, the list's offset and the square's size.
    private var touched = false
    private var scrolled = 0f
    private var scrollStartY = 0f
    private var lastY = Float.NaN
    private var pinchSpan = 0f
    private var pinchBase = 1f
    private var square = 1f

    /** Everything beside the bar; the tutorial covers it. */
    private val stage = Rect()
    /** The half for the picture or practice; it touches the bar. */
    private val art = RectF()
    private val panelBounds = Rect()
    private var landscape = true
    private var railSeen: Rect? = null
    /** How dark the bar is: lit on its own page, dimmed on the others. */
    private var railDim = 1f
    private var lastFrame = 0L

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = PlasmaTheme.sansMedium }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = PlasmaTheme.sans }
    private val path = Path()
    private val box = RectF()
    private val decelerate = DecelerateInterpolator(1.6f)
    private val overshoot = OvershootInterpolator(1.8f)

    private val count = text(12f, colors.secondary, bold = true)
    private val title = text(24f, colors.text, bold = true, lines = 2)
    private val body = text(15f, colors.secondary, lines = 4)
    private val tip = text(12f, colors.secondary, lines = 4)
    private val back = button(tr("uiBack"), filled = false) { go(index - 1) }
    private val next = button("", filled = true) { if (index == steps.lastIndex) finish() else go(index + 1) }
    private val skip = button(tr("uiSkip"), filled = false) { finish() }
    private val panel = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
    }

    init {
        setWillNotDraw(false)
        // Nothing under the tutorial is pressed while it is open.
        isClickable = true
        // Above the rail and the pages DextopAutoView brings to the front as they open.
        translationZ = 100_000f
        outlineProvider = null
        // Home is what is there when the tutorial leaves; opening it also brings the bar back from full screen.
        show("home")
        panel.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
        panel.addView(count, LinearLayout.LayoutParams(-1, -2))
        panel.addView(title, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        panel.addView(body, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        panel.addView(tip, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        panel.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
        val buttons = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        buttons.addView(skip, LinearLayout.LayoutParams(-2, dp(BUTTON)))
        buttons.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        buttons.addView(back, LinearLayout.LayoutParams(-2, dp(BUTTON)))
        buttons.addView(next, LinearLayout.LayoutParams(-2, dp(BUTTON)).apply { leftMargin = dp(8) })
        panel.addView(buttons, LinearLayout.LayoutParams(-1, -2))
        addView(panel)
        alpha = 0f
        animate().alpha(1f).setDuration(260L).start()
        go(0)
    }

    // region layout

    /** Splits the area beside the bar into the picture half and the text half. */
    private fun arrange() {
        val rail = target("rail")
        railSeen = rail
        landscape = width >= height
        stage.set(0, 0, width, height)
        if (rail != null && landscape) stage.left = rail.right.coerceIn(0, width / 2)
        else if (rail != null) stage.bottom = rail.top.coerceIn(height / 2, height)
        val pad = dp(24)
        if (landscape) {
            val text = (stage.width() * .44f).roundToInt().coerceIn(dp(220), dp(400)).coerceAtMost(stage.width() - pad)
            panelBounds.set(stage.right - text, stage.top + pad, stage.right - pad, stage.bottom - pad)
            art.set(stage.left.toFloat(), stage.top.toFloat(), (stage.right - text - pad).toFloat(), stage.bottom.toFloat())
        } else {
            val text = (stage.height() * .42f).roundToInt().coerceIn(dp(200), dp(300)).coerceAtMost(stage.height() - pad)
            panelBounds.set(stage.left + pad, stage.top + pad, stage.right - pad, stage.top + text)
            art.set(stage.left.toFloat(), (stage.top + text + pad).toFloat(), stage.right.toFloat(), stage.bottom.toFloat())
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        arrange()
        panel.measure(MeasureSpec.makeMeasureSpec(panelBounds.width().coerceAtLeast(1), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(panelBounds.height().coerceAtLeast(1), MeasureSpec.EXACTLY))
        panel.layout(panelBounds.left, panelBounds.top, panelBounds.right, panelBounds.bottom)
    }
    // endregion

    // region pages

    private fun go(to: Int) {
        index = to.coerceIn(0, steps.lastIndex)
        val step = steps[index]
        stepStarted = SystemClock.uptimeMillis()
        count.text = "${index + 1} / ${steps.size}"
        title.text = step.title
        body.text = step.text
        tip.text = step.tip
        tip.visibility = if (step.tip.isEmpty()) GONE else VISIBLE
        back.visibility = if (index == 0) INVISIBLE else VISIBLE
        skip.visibility = if (index == steps.lastIndex) INVISIBLE else VISIBLE
        next.text = if (index == steps.lastIndex) tr("uiStart2b94f9b0") else tr("uiNext")
        completed = false
        touched = false
        scrolled = 0f
        lastY = Float.NaN
        pinchSpan = 0f
        square = 1f
        // The words come in from the side the picture is on.
        listOf(count, title, body, tip).forEachIndexed { i, view ->
            view.animate().cancel()
            view.alpha = 0f
            view.translationX = -dpf(12f)
            view.animate().alpha(1f).translationX(0f).setStartDelay(i * 40L).setDuration(280L)
                .setInterpolator(decelerate).start()
        }
        invalidate()
    }

    /** The practice is done: say so, then move on. */
    private fun complete() {
        if (completed || leaving) return
        completed = true
        title.text = tr("uiNice")
        val shown = index
        postDelayed({ if (index == shown && !leaving) go(index + 1) }, DONE_MS)
        invalidate()
    }

    private fun finish() {
        if (leaving) return
        leaving = true
        show("home")
        animate().alpha(0f).setDuration(240L).withEndAction(onDone).start()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (leaving) return true
        val kind = steps[index].kind
        if ((kind == Kind.SCROLL || kind == Kind.PINCH) && practice(event, kind)) return true
        return super.dispatchTouchEvent(event)
    }

    /** The practice area's gestures; false for touches elsewhere (the buttons). */
    private fun practice(event: MotionEvent, kind: Kind): Boolean {
        val area = practiceArea()
        val x = event.getX(0)
        val y = event.getY(0)
        if (event.actionMasked == MotionEvent.ACTION_DOWN && !area.contains(x, y)) return false
        if (completed) return true
        touched = true
        if (kind == Kind.SCROLL) when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { lastY = y; scrollStartY = scrolled }
            MotionEvent.ACTION_MOVE -> if (!lastY.isNaN()) {
                scrolled = (scrolled + lastY - y).coerceAtLeast(0f)
                lastY = y
                if (scrolled - scrollStartY > area.height() * .5f || scrolled > area.height() * .9f) complete()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> lastY = Float.NaN
        } else if (event.pointerCount >= 2) {
            val span = hypot(event.getX(0) - event.getX(1), event.getY(0) - event.getY(1))
            if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || pinchSpan <= 0f) {
                pinchSpan = span.coerceAtLeast(1f)
                pinchBase = square
            } else {
                square = (pinchBase * span / pinchSpan).coerceIn(.5f, 2.4f)
                if (square >= PINCH_GOAL) complete()
            }
        } else if (event.actionMasked == MotionEvent.ACTION_UP) pinchSpan = 0f
        invalidate()
        return true
    }

    /** Where the practice happens: in the middle of the picture half. */
    private fun practiceArea(): RectF {
        val w = min(art.width() - dpf(40f), dpf(380f)).coerceAtLeast(dpf(120f))
        val h = min(art.height() - dpf(40f), dpf(300f)).coerceAtLeast(dpf(120f))
        return RectF(art.centerX() - w / 2f, art.centerY() - h / 2f, art.centerX() + w / 2f, art.centerY() + h / 2f)
    }
    // endregion

    // region drawing

    override fun dispatchDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        val dt = if (lastFrame == 0L) 16f else (now - lastFrame).coerceIn(1, 64).toFloat()
        lastFrame = now
        // The bar is rebuilt as applications open and close; follow it.
        if (target("rail") != railSeen) post { requestLayout() }
        val step = steps[index]
        val t = (now - stepStarted).toFloat()

        paint.style = Paint.Style.FILL
        paint.color = colors.background
        canvas.drawRect(stage, paint)
        railDim += ((if (step.kind == Kind.BAR) 0f else 1f) - railDim) * min(1f, dt / 120f)
        paint.color = withAlpha(colors.scrim, ((colors.scrim ushr 24) * railDim).roundToInt())
        if (landscape) canvas.drawRect(0f, 0f, stage.left.toFloat(), height.toFloat(), paint)
        else canvas.drawRect(0f, stage.bottom.toFloat(), width.toFloat(), height.toFloat(), paint)

        when (step.kind) {
            Kind.WELCOME -> drawWelcome(canvas, t)
            Kind.BAR -> drawBar(canvas, t)
            Kind.SCROLL, Kind.PINCH -> drawPractice(canvas, step.kind, t)
            Kind.DONE -> drawDone(canvas, t)
        }
        super.dispatchDraw(canvas)
        if (isAttachedToWindow) postInvalidateOnAnimation()
    }

    /** 0 to 1 for a part that starts [delay] ms into the page and takes [ms]. */
    private fun ramp(t: Float, delay: Float, ms: Float) = ((t - delay) / ms).coerceIn(0f, 1f)

    /** Draws [draw] grown from its centre with a little overshoot as [p] goes from 0 to 1. */
    private inline fun pop(canvas: Canvas, cx: Float, cy: Float, p: Float, draw: (alpha: Int) -> Unit) {
        if (p <= 0f) return
        val scale = .6f + .4f * overshoot.getInterpolation(p)
        canvas.save()
        canvas.scale(scale, scale, cx, cy)
        draw((min(1f, p * 2f) * 255).roundToInt())
        canvas.restore()
    }

    /** A small picture of the interface: the bar, the applications and what is playing, arriving one by one. */
    private fun drawWelcome(canvas: Canvas, t: Float) {
        val w = min(art.width() - dpf(56f), (art.height() - dpf(56f)) * 1.8f).coerceAtLeast(dpf(120f))
        val h = w / 1.8f
        val left = art.centerX() - w / 2f
        val top = art.centerY() - h / 2f
        val screen = ramp(t, 60f, 380f)
        paint.style = Paint.Style.FILL
        pop(canvas, art.centerX(), art.centerY(), screen) { a ->
            paint.color = withAlpha(colors.card, a)
            canvas.drawRoundRect(left, top, left + w, top + h, dpf(18f), dpf(18f), paint)
        }
        if (screen < 1f) return
        val bar = w * .11f
        val cell = bar * .56f
        var order = 0
        fun block(x: Float, y: Float, bw: Float, bh: Float, color: Int, round: Float = bw * .26f) {
            val p = ramp(t, 380f + order++ * 55f, 340f)
            pop(canvas, x + bw / 2f, y + bh / 2f, p) { a ->
                paint.color = withAlpha(color, (a * (color ushr 24) / 255f).roundToInt())
                canvas.drawRoundRect(x, y, x + bw, y + bh, round, round, paint)
            }
        }
        // The bar: the clock, Home, and the two buttons at its end.
        for (at in floatArrayOf(.1f, .3f, .7f, .9f)) {
            block(left + (bar - cell) / 2f + dpf(4f), top + h * at - cell / 2f, cell, cell,
                if (at == .3f) colors.accent else colors.raised)
        }
        // Applications.
        val gridLeft = left + bar + dpf(14f)
        val gridWidth = w * .5f
        val icon = min(gridWidth / 3f, (h - dpf(28f)) / 2f) * .62f
        for (row in 0 until 2) for (column in 0 until 3) {
            block(gridLeft + gridWidth / 3f * (column + .5f) - icon / 2f, top + h / 2f * (row + .5f) - icon / 2f, icon, icon,
                if (row == 0 && column == 0) colors.accent else colors.raised)
        }
        // What is playing: the artwork, two lines and the play button.
        val mediaLeft = gridLeft + gridWidth + dpf(8f)
        val mediaWidth = left + w - mediaLeft - dpf(14f)
        val mediaTop = top + dpf(14f)
        block(mediaLeft, mediaTop, mediaWidth, h - dpf(28f), colors.background, dpf(12f))
        val inner = mediaWidth - dpf(20f)
        val cover = min(inner, h * .4f)
        block(mediaLeft + dpf(10f), mediaTop + dpf(10f), cover, cover, colors.raised, dpf(8f))
        block(mediaLeft + dpf(10f), mediaTop + cover + dpf(20f), inner * .8f, dpf(7f), colors.secondary, dpf(3.5f))
        val play = dpf(22f)
        block(mediaLeft + mediaWidth / 2f - play / 2f, top + h - dpf(24f) - play, play, play, colors.accent, play / 2f)
    }

    /** Each bar button gets a ring, and its name and use written beside it. */
    private fun drawBar(canvas: Canvas, t: Float) {
        val shown = barItems.mapNotNull { item -> target(item.target)?.takeIf { !it.isEmpty }?.let { item to it } }
            .sortedBy { if (landscape) it.second.centerY() else it.second.centerX() }
        titlePaint.textSize = dpf(16f)
        textPaint.textSize = dpf(12.5f)
        textPaint.color = colors.secondary
        val row = dpf(46f)
        var floor = art.top + dpf(6f)
        shown.forEachIndexed { i, (item, bounds) ->
            val a = ramp(t, 120f + i * 110f, 300f)
            if (a <= 0f) return@forEachIndexed
            val eased = decelerate.getInterpolation(a)
            val alpha = (eased * 255).roundToInt()
            // The ring on the real button.
            val gap = dpf(3f)
            box.set(bounds.left + gap, bounds.top + gap, bounds.right - gap, bounds.bottom - gap)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dpf(2f)
            paint.color = withAlpha(colors.accent, alpha)
            canvas.drawRoundRect(box, dpf(12f), dpf(12f), paint)
            val textLeft: Float
            val y: Float
            if (landscape) {
                // Beside its button; pushed down only where two would touch.
                y = max(bounds.exactCenterY(), floor + row / 2f)
                textLeft = art.left + dpf(34f) - (1f - eased) * dpf(10f)
                paint.strokeWidth = dpf(1.5f)
                paint.color = withAlpha(colors.accent, alpha * 160 / 255)
                canvas.drawLine(box.right, bounds.exactCenterY(), textLeft - dpf(10f), y, paint)
                paint.style = Paint.Style.FILL
                paint.color = withAlpha(colors.accent, alpha)
                canvas.drawCircle(textLeft - dpf(10f), y, dpf(3f), paint)
            } else {
                // The bar lies under the page: numbers tie the list to the buttons.
                y = floor + row / 2f
                textLeft = art.left + dpf(58f)
                badge(canvas, bounds.exactCenterX(), stage.bottom - dpf(16f), i + 1, alpha)
                badge(canvas, art.left + dpf(34f), y, i + 1, alpha)
            }
            floor = y + row / 2f
            val room = art.right - textLeft - dpf(8f)
            titlePaint.color = withAlpha(colors.text, alpha)
            textPaint.alpha = alpha * (colors.secondary ushr 24) / 255
            canvas.drawText(TextUtils.ellipsize(item.title, titlePaint, room, TextUtils.TruncateAt.END).toString(),
                textLeft, y - dpf(3f), titlePaint)
            canvas.drawText(TextUtils.ellipsize(item.text, textPaint, room, TextUtils.TruncateAt.END).toString(),
                textLeft, y + dpf(14f), textPaint)
        }
    }

    private fun badge(canvas: Canvas, cx: Float, cy: Float, number: Int, alpha: Int) {
        paint.style = Paint.Style.FILL
        paint.color = withAlpha(colors.accent, alpha)
        canvas.drawCircle(cx, cy, dpf(11f), paint)
        titlePaint.textSize = dpf(13f)
        titlePaint.color = withAlpha(colors.onAccent, alpha)
        titlePaint.textAlign = Paint.Align.CENTER
        canvas.drawText(number.toString(), cx, cy - (titlePaint.ascent() + titlePaint.descent()) / 2f, titlePaint)
        titlePaint.textAlign = Paint.Align.LEFT
        titlePaint.textSize = dpf(16f)
    }

    private fun drawPractice(canvas: Canvas, kind: Kind, t: Float) {
        val area = practiceArea()
        val radius = dpf(18f)
        val enter = ramp(t, 0f, 260f)
        canvas.save()
        path.reset()
        path.addRoundRect(area, radius, radius, Path.Direction.CW)
        canvas.clipPath(path)
        paint.style = Paint.Style.FILL
        paint.color = withAlpha(colors.card, (enter * 255).roundToInt())
        canvas.drawRect(area, paint)
        if (kind == Kind.SCROLL) {
            // A list of rows that moves with the swipe, and how far there is to go.
            val row = dpf(44f)
            val gap = dpf(8f)
            var y = area.top + gap - scrolled % (row + gap)
            var i = (scrolled / (row + gap)).toInt()
            while (y < area.bottom) {
                paint.color = withAlpha(if (i % 4 == 0) colors.accentSoft else colors.raised,
                    (enter * ((if (i % 4 == 0) colors.accentSoft else colors.raised) ushr 24)).roundToInt())
                canvas.drawRoundRect(area.left + gap * 2, y, area.right - gap * 2, y + row, dpf(10f), dpf(10f), paint)
                y += row + gap
                i++
            }
            val progress = ((scrolled - scrollStartY) / (area.height() * .5f)).coerceIn(0f, 1f)
            paint.color = colors.accent
            canvas.drawRect(area.left, area.bottom - dpf(4f), area.left + area.width() * if (completed) 1f else progress, area.bottom, paint)
        } else {
            val size = dpf(34f)
            val goal = size * PINCH_GOAL
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dpf(2f)
            paint.color = withAlpha(colors.accent, (enter * 120).roundToInt())
            canvas.drawRoundRect(area.centerX() - goal, area.centerY() - goal, area.centerX() + goal, area.centerY() + goal,
                dpf(12f), dpf(12f), paint)
            paint.style = Paint.Style.FILL
            paint.color = withAlpha(colors.accent, (enter * 210).roundToInt())
            val s = size * square
            canvas.drawRoundRect(area.centerX() - s, area.centerY() - s, area.centerX() + s, area.centerY() + s,
                dpf(10f), dpf(10f), paint)
        }
        canvas.restore()
        // A slow pulse around the area asks for the gesture.
        val pulse = (sin(t / 520.0) * .5 + .5).toFloat()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dpf(2f)
        paint.color = withAlpha(colors.accent, (enter * (120 + 100 * pulse)).roundToInt())
        canvas.drawRoundRect(area, radius, radius, paint)
        if (completed) check(canvas, area.centerX(), area.centerY(), dpf(26f), 1f)
        else if (!touched) hint(canvas, kind, area, t)
    }

    private fun drawDone(canvas: Canvas, t: Float) {
        val p = ramp(t, 80f, 420f)
        val radius = min(dpf(52f), min(art.width(), art.height()) * .3f)
        pop(canvas, art.centerX(), art.centerY(), p) { _ -> check(canvas, art.centerX(), art.centerY(), radius, ramp(t, 260f, 320f)) }
        // A ring leaves the mark once, like a tap that landed.
        val ring = ramp(t, 300f, 700f)
        if (ring > 0f && ring < 1f) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dpf(2.5f)
            paint.color = withAlpha(colors.accent, ((1f - ring) * 200).roundToInt())
            canvas.drawCircle(art.centerX(), art.centerY(), radius + decelerate.getInterpolation(ring) * radius, paint)
        }
    }

    /** A filled circle with a check mark of which [drawn] (0 to 1) is stroked so far. */
    private fun check(canvas: Canvas, cx: Float, cy: Float, r: Float, drawn: Float) {
        paint.style = Paint.Style.FILL
        paint.color = colors.accent
        canvas.drawCircle(cx, cy, r, paint)
        if (drawn <= 0f) return
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = r * .16f
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = colors.onAccent
        val x1 = cx - r * .42f; val y1 = cy + r * .02f
        val x2 = cx - r * .1f; val y2 = cy + r * .34f
        val x3 = cx + r * .44f; val y3 = cy - r * .3f
        // The short stroke is the first third of the mark.
        val first = (drawn / .35f).coerceIn(0f, 1f)
        val second = ((drawn - .35f) / .65f).coerceIn(0f, 1f)
        path.reset()
        path.moveTo(x1, y1)
        path.lineTo(x1 + (x2 - x1) * first, y1 + (y2 - y1) * first)
        if (second > 0f) path.lineTo(x2 + (x3 - x2) * second, y2 + (y3 - y2) * second)
        canvas.drawPath(path, paint)
        paint.strokeCap = Paint.Cap.BUTT
    }
    // endregion

    // region gesture hints

    /** A finger showing the gesture on the practice area until the user touches it; it loops. */
    private fun hint(canvas: Canvas, kind: Kind, area: RectF, ms: Float) {
        val cx = area.centerX()
        val cy = area.centerY()
        if (kind == Kind.SCROLL) {
            // Tap, lift, then swipe up twice.
            val t = (ms % 3600f) / 3600f
            val startY = area.top + area.height() * .72f
            val travel = area.height() * .38f
            val swipe = when {
                t < .3f -> 0f
                t < .6f -> (t - .3f) / .3f
                t < .65f -> 0f
                t < .95f -> (t - .65f) / .3f
                else -> 0f
            }
            ripple(canvas, cx, startY, t / .25f)
            if (swipe > 0f) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dpf(6f)
                paint.strokeCap = Paint.Cap.ROUND
                paint.color = withAlpha(colors.accent, 110)
                canvas.drawLine(cx, startY, cx, startY - swipe * travel, paint)
                paint.strokeCap = Paint.Cap.BUTT
            }
            finger(canvas, cx, startY - swipe * travel, t < .2f || swipe > 0f)
        } else {
            // Tap the square, then two fingers spread.
            val t = (ms % 3200f) / 3200f
            ripple(canvas, cx, cy, t / .25f)
            if (t < .25f) finger(canvas, cx, cy, t < .15f) else if (t < .9f) {
                val spread = dpf(14f) + ((t - .3f) / .4f).coerceIn(0f, 1f) * dpf(40f)
                finger(canvas, cx - spread, cy + spread * .6f, true)
                finger(canvas, cx + spread, cy - spread * .6f, true)
            }
        }
    }

    private fun finger(canvas: Canvas, x: Float, y: Float, pressed: Boolean) {
        val r = dpf(if (pressed) 11f else 13f)
        paint.style = Paint.Style.FILL
        paint.color = withAlpha(colors.text, if (pressed) 235 else 150)
        canvas.drawCircle(x, y, r, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dpf(2f)
        paint.color = colors.background
        canvas.drawCircle(x, y, r, paint)
    }

    private fun ripple(canvas: Canvas, x: Float, y: Float, t: Float) {
        if (t !in 0f..1f) return
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dpf(2.5f)
        paint.color = withAlpha(colors.accent, ((1f - t) * 220).roundToInt())
        canvas.drawCircle(x, y, dpf(12f) + t * dpf(22f), paint)
    }
    // endregion

    private fun withAlpha(color: Int, alpha: Int) = (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)

    private fun text(size: Float, color: Int, bold: Boolean = false, lines: Int = 1) = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_PX, size * unit)
        setTextColor(color)
        maxLines = lines
        ellipsize = TextUtils.TruncateAt.END
        typeface = if (bold) PlasmaTheme.sansMedium else PlasmaTheme.sans
        setLineSpacing(0f, 1.15f)
    }

    private fun button(label: String, filled: Boolean, action: () -> Unit) = TextView(context).apply {
        text = label
        setTextSize(TypedValue.COMPLEX_UNIT_PX, 15f * unit)
        gravity = Gravity.CENTER
        typeface = PlasmaTheme.sansMedium
        setTextColor(if (filled) colors.onAccent else colors.text)
        minWidth = dp(if (filled) 112 else 72)
        setPadding(dp(18), 0, dp(18), 0)
        background = GradientDrawable().apply {
            setColor(if (filled) this@AutoTutorial.colors.accent else this@AutoTutorial.colors.raised)
            cornerRadius = dp(BUTTON).toFloat()
        }
        isClickable = true
        isFocusable = true
        contentDescription = label
        setOnClickListener { action() }
    }

    private companion object {
        /** Height of the buttons in units; DextopAutoView keeps hit targets at least this tall. */
        const val BUTTON = 48
        const val DONE_MS = 900L
        /** How much larger the square has to get. */
        const val PINCH_GOAL = 1.7f
    }
}
