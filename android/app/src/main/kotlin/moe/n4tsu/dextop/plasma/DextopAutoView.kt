package moe.n4tsu.dextop.plasma

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.media.AudioManager
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.roundToInt

internal data class AutoTask(val id: Int, val label: String, val icon: Drawable?, val packageName: String? = null)

/** A game controller on the phone; [linux] when Steam (Linux) takes it instead of Android. */
internal data class AutoController(val key: String, val name: String, val linux: Boolean)

internal interface AutoUiHost {
    val autoPalette: PlasmaPalette
    val workspace: AutoWorkspace
    fun applications(): List<PlasmaApp>
    fun tasks(): List<AutoTask>
    fun launchAuto(packageName: String, pane: Int?)
    fun selectAuto(id: Int)
    fun focusAuto(pane: Int)
    fun resumeAutoInput()
    fun closeAuto(id: Int)
    fun splitAuto()
    fun singleAuto(pane: Int)
    fun swapAuto()
    fun resizeAuto(ratio: Float, final: Boolean)
    fun autoBack()
    fun autoVolume(direction: Int)
    fun autoMedia(key: Int)
    fun autoControl(item: TrayItem)
    fun autoTheme(value: String)
    /** Zoom of the active application, or null when no application is shown. */
    fun autoScale(): Float?
    fun setAutoScale(scale: Float)
    fun relayoutAuto()
    /** System controls for the Auto quick-control pages; their calls block, so use [autoLoad]. */
    val autoControls: PlasmaSystemControls
    /** Runs [work] off the main thread and delivers its result while [owner] is attached. */
    fun <T> autoLoad(owner: View, work: () -> T, done: (T) -> Unit)
    fun autoOpenNotification(item: DextopNotification)
    fun autoDismissNotification(item: DextopNotification)
    /** Opens an Android settings screen in an Auto pane. */
    fun autoOpenSettings(action: String)
    fun autoTrayChanged()
    /** Tasks running on the phone display; blocks, so call it through [autoLoad]. */
    fun autoPhoneTasks(): List<TaskSnapshot>
    fun autoAdoptPhoneTask(task: TaskSnapshot, pane: Int?)
    /** Connected game controllers when Steam's Deck mode is installed, otherwise null. */
    fun autoControllers(): List<AutoController>?
    fun setAutoControllerForLinux(controller: AutoController, linux: Boolean)
}

/** Car colours: the Plasma accent on a darker, higher-contrast surface than the desktop. */
internal class AutoColors(palette: PlasmaPalette) {
    val dark = palette.dark
    val background = if (dark) 0xFF0C0E10.toInt() else 0xFFECEEF1.toInt()
    val rail = if (dark) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
    val card = if (dark) 0xFF1B1F23.toInt() else 0xFFFFFFFF.toInt()
    val raised = if (dark) 0xFF2A2F35.toInt() else 0xFFDDE1E6.toInt()
    val text = if (dark) 0xFFF4F5F6.toInt() else 0xFF14171A.toInt()
    val secondary = if (dark) 0xFF98A1AB.toInt() else 0xFF5B6570.toInt()
    /** A quiet, colourless accent: nothing on the car screen should pull the driver's eye. */
    val accent = if (dark) 0xFFD3D7DC.toInt() else 0xFF30363D.toInt()
    val onAccent = if (dark) 0xFF14171A.toInt() else 0xFFFFFFFF.toInt()
    val accentSoft = (accent and 0x00FFFFFF) or 0x33000000
    val pressed = if (dark) 0x33FFFFFF else 0x22000000
    val separator = if (dark) 0x1FFFFFFF else 0x1A000000
    val scrim = 0xA0000000.toInt()
}

/**
 * Car chrome: one compact rail beside the applications, and pages drawn over the app area.
 *
 * Every hit target is at least [MIN_TOUCH] units even where the drawn shape is smaller, so the
 * chrome stays small without falling below the touch sizes expected on a car display. One unit
 * is 1/360 of the Surface height (or 1/800 of its width, whichever is smaller). Empty areas pass
 * input through to the application panes underneath. The host's floating template buttons are
 * not avoided; in full screen the rail is hidden and the application gets the whole Surface.
 */
@SuppressLint("ViewConstructor")
internal class DextopAutoView(context: Context, private val host: AutoUiHost) : FrameLayout(context) {
    private companion object {
        const val RAIL = 56
        const val TOUCH = 52
        const val MIN_TOUCH = 48
        const val STATUS = 64
        const val INSET = 6
        const val GAP = 8
        const val DIVIDER = 14
        const val DIVIDER_GRAB = 6
        const val RESIZE_SETTLE_MS = 350L
        const val CORNER = 14
        const val PHONE_TASKS_POLL_MS = 2000L
        const val TRANSITION_MS = 220L
        /** Rail widths offered in the settings, in units. */
        val RAIL_WIDTHS = listOf(56, 68, 84)
        // Status pictogram: the battery ring leaves a gap at the bottom for the signal dots.
        // Angles are in degrees, clockwise from three o'clock.
        const val RING_GAP = 90f
        const val RING_START = 90f + RING_GAP / 2f
        const val RING_SWEEP = 360f - RING_GAP
        const val SIGNAL_DOTS = 4
        val BATTERY_CHARGING = 0xFF34C759.toInt()
        val BATTERY_SAVER = 0xFFFFCC00.toInt()
        val BATTERY_LOW = 0xFFFF3B30.toInt()
        /** Entering motion: quick start, long gentle settle. */
        val ENTER = PathInterpolator(.05f, .7f, .1f, 1f)
        /** Leaving motion: slow start, quick finish. */
        val EXIT = PathInterpolator(.3f, 0f, .8f, .15f)
        val SPRING = OvershootInterpolator(1.6f)
        const val STAGGER_MS = 18L
        const val STAGGER_MAX = 24
        const val RECENT_APPS = 24
        const val MEDIA_PAD = 14
        /** Heights of the tall media card besides its artwork: top padding, the three lines, transport, volume, bottom. */
        val MEDIA_REST = listOf(MEDIA_PAD, 72, 56, 44, 8)
        val MAPS_APPS = listOf("com.google.android.apps.maps", "com.waze", "jp.co.yahoo.android.apps.navi")
        val MUSIC_APPS = listOf("com.google.android.apps.youtube.music", "com.spotify.music", "com.amazon.mp3")
        /** Tag of a chrome part fading out; see [appear]. */
        val HIDING = Any()
    }

    private class Geometry(
        val viewport: Rect,
        val rail: Rect,
        val content: Rect,
        val landscape: Boolean,
        val frames: List<Rect>,
        /** Everything beside the rail; pages fill it edge to edge so nothing shows around them. */
        val surface: Rect,
    )

    private val prefs = context.getSharedPreferences("dextop_auto_ui", Context.MODE_PRIVATE)
    private var colors = AutoColors(host.autoPalette)
    private var colorSource: PlasmaPalette? = null
    private val japanese get() = resources.configuration.locales[0].language == "ja"
    private fun tr(key: String) = moe.n4tsu.dextop.InlineStrings.pick(resources.configuration.locales[0], key)

    private val unit: Float get() {
        val area = viewport()
        return if (area.width() > 0 && area.height() > 0)
            minOf(area.width() / 800f, area.height() / 360f).coerceAtLeast(.5f)
        else resources.displayMetrics.density
    }
    private fun dp(n: Int) = (n * unit).roundToInt()
    private fun dpf(n: Float) = n * unit

    private val rail = LinearLayout(context)
    private val status = StatusCell()
    private val focusRing = View(context)
    private val divider = DividerHandle()
    private val emptyPane = FrameLayout(context)
    /** Split ratio while the divider is dragged; the applications are resized only on release. */
    private var previewRatio: Float? = null
    private var previewHoldUntil = 0L
    private val previews = arrayOf(FrameLayout(context), FrameLayout(context))
    /** Covers every pane while resizing, so nothing of the old app frames shows around the cards. */
    private val previewBackdrop = View(context)
    private val previewPercent = arrayOf(TextView(context), TextView(context))
    private var page: View? = null
    val pageDiagnostic get() = if (page == null) "none" else pageKind
    private var pageKind = "home"
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val handled = super.dispatchTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_UP ||
            event.actionMasked == MotionEvent.ACTION_CANCEL) {
            android.util.Log.d("DextopAutoInput", "touch action=${event.actionMasked} page=$pageDiagnostic handled=$handled")
        }
        return handled
    }
    private var pickingPane: Int? = null
    private var filter = "all"
    private var fullscreen = prefs.getBoolean("fullscreen", false)
    private val immersive get() = fullscreen && host.workspace.primary != null
    private val restore = Tap(tr("uiExitFullScreen"), shape = 0, iconPx = 0, action = { setFullscreen(false) })
    private var railSignature = ""
    private var lastTaskSignature = ""
    private var mode = ""
    private var media: PlasmaSystemControls.MediaInfo? = null
    private var tray: TrayState? = null

    // Live parts of the home page, updated without rebuilding it.
    private var mediaTitle: TextView? = null
    private var mediaArtist: TextView? = null
    private var mediaSource: TextView? = null
    private var playButton: Tap? = null
    private var volumeBar: LevelBar? = null
    private var mediaArt: android.widget.ImageView? = null
    private var mediaWash: android.widget.ImageView? = null
    private var artwork: android.graphics.Bitmap? = null

    private val notificationsChanged = {
        if (page != null && pageKind == "qs:notifications") showPage(pageKind)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        NotificationCenter.addListener(notificationsChanged)
        context.getSystemService(android.hardware.input.InputManager::class.java)?.registerInputDeviceListener(controllerWatcher, handler)
    }

    override fun onDetachedFromWindow() {
        NotificationCenter.removeListener(notificationsChanged)
        context.getSystemService(android.hardware.input.InputManager::class.java)?.unregisterInputDeviceListener(controllerWatcher)
        super.onDetachedFromWindow()
    }

    init {
        clipChildren = true
        addView(focusRing)
        addView(emptyPane)
        addView(divider)
        addView(previewBackdrop.apply { visibility = GONE; isClickable = true })
        previews.forEach { addView(it.apply { visibility = GONE }) }
        addView(rail)
        addView(restore)
        focusRing.isClickable = false
        focusRing.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    // region geometry
    private fun viewport(): Rect = Rect(0, 0, width, height)

    private fun geometry(ratio: Float = previewRatio ?: host.workspace.ratio): Geometry {
        val v = viewport()
        val landscape = v.width() >= v.height()
        val size = dp(railWidth).coerceAtMost((if (landscape) v.width() else v.height()) / 4)
        val inset = if (appGaps) dp(INSET) else 0
        val rail: Rect
        val content: Rect
        if (immersive) {
            rail = Rect(v.left, v.top, v.left, v.top)
            content = Rect(v)
        } else if (landscape) {
            rail = Rect(v.left, v.top, v.left + size, v.bottom)
            content = Rect(rail.right + inset, v.top + inset, v.right - inset, v.bottom - inset)
        } else {
            rail = Rect(v.left, v.bottom - size, v.right, v.bottom)
            content = Rect(v.left + inset, v.top + inset, v.right - inset, rail.top - inset)
        }
        if (content.width() < 1) content.right = content.left + 1
        if (content.height() < 1) content.bottom = content.top + 1
        val frames = host.workspace.bounds(content.width(), content.height(), dp(DIVIDER), ratio).map {
            Rect(it.left + content.left, it.top + content.top, it.right + content.left, it.bottom + content.top)
        }
        val surface = when {
            immersive -> Rect(v)
            landscape -> Rect(rail.right, v.top, v.right, v.bottom)
            else -> Rect(v.left, v.top, v.right, rail.top)
        }
        return Geometry(v, rail, content, landscape, frames, surface)
    }

    fun visibleBounds(): Rect = viewport()

    /** Corner radius shared by the panes, cards and pages. */
    fun cornerRadius(): Float = if (appGaps) dpf(CORNER.toFloat()) else 0f
    private val railWidth get() = prefs.getInt("rail_width", RAIL).takeIf { it in RAIL_WIDTHS } ?: RAIL
    /** Space around the application panes and at the screen edges; the divider between panes always stays. */
    private val appGaps get() = prefs.getBoolean("app_gaps", false)

    /** Centre of the open page, or of the focused application pane. */
    fun gestureAnchor(): android.graphics.PointF {
        val g = geometry()
        val area = if (page != null) pageBounds(g) else g.frames.getOrNull(host.workspace.focusedPane) ?: g.content
        return android.graphics.PointF(area.exactCenterX(), area.exactCenterY())
    }
    fun appBounds(): List<Rect> = geometry(host.workspace.ratio).frames

    private fun place(view: View, rect: Rect) {
        val params = view.layoutParams as? LayoutParams ?: LayoutParams(1, 1)
        params.width = rect.width().coerceAtLeast(1)
        params.height = rect.height().coerceAtLeast(1)
        params.leftMargin = rect.left
        params.topMargin = rect.top
        params.gravity = Gravity.TOP or Gravity.START
        view.layoutParams = params
    }

    private fun pageBounds(g: Geometry): Rect {
        val pane = pickingPane
        return if (pane != null && host.workspace.split && pane in g.frames.indices && pageKind == "apps")
            g.frames[pane] else g.surface
    }

    private fun paneName(index: Int, landscape: Boolean) = when {
        landscape && index == 0 -> tr("uiLeftab86e757")
        landscape -> tr("uiRight0a3e1aa7")
        index == 0 -> tr("uiTop")
        else -> tr("uiBottom")
    }
    // endregion

    // region chrome
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        railSignature = ""
        refreshChrome()
        if (page != null || pageKind.isNotEmpty()) showPage(pageKind.ifEmpty { "home" }, pickingPane)
    }

    private fun setFullscreen(value: Boolean) {
        if (fullscreen == value) return
        val landscape = width >= height
        fun commit() {
            fullscreen = value
            prefs.edit().putBoolean("fullscreen", value).apply()
            railSignature = ""
            host.relayoutAuto()
            refreshChrome()
        }
        if (value && rail.visibility == VISIBLE && rail.width > 0) {
            // The rail slides away first, then the panes take the whole Surface.
            rail.animate().translationX(if (landscape) -rail.width.toFloat() else 0f)
                .translationY(if (landscape) 0f else rail.height.toFloat())
                .setDuration(TRANSITION_MS).setInterpolator(PlasmaTheme.inCubic)
                .withEndAction { rail.translationX = 0f; rail.translationY = 0f; commit() }.start()
            return
        }
        commit()
        if (!value) {
            rail.translationX = if (landscape) -dpf(railWidth.toFloat()) else 0f
            rail.translationY = if (landscape) 0f else dpf(railWidth.toFloat())
            rail.animate().translationX(0f).translationY(0f).setDuration(TRANSITION_MS)
                .setInterpolator(PlasmaTheme.outCubic).start()
        } else {
            restore.alpha = 0f
            restore.animate().alpha(1f).setDuration(TRANSITION_MS).start()
        }
    }

    private fun syncColors() {
        val palette = host.autoPalette
        if (palette === colorSource) return
        colorSource = palette
        colors = AutoColors(palette)
        railSignature = ""
    }

    /** Repositions everything; the rail is only rebuilt when what it shows has changed. */
    fun refreshChrome() {
        if (width <= 0 || height <= 0) return
        syncColors()
        val g = geometry()
        val ws = host.workspace
        rail.visibility = if (immersive) GONE else VISIBLE
        restore.visibility = if (immersive) VISIBLE else GONE
        if (immersive) {
            val size = dp(MIN_TOUCH)
            val margin = dp(INSET)
            place(restore, Rect(g.viewport.left + margin, g.viewport.bottom - margin - size,
                g.viewport.left + margin + size, g.viewport.bottom - margin))
            restore.shape = dp(40)
            restore.iconPx = dp(22)
            restore.glyph = Glyph.FULLSCREEN_EXIT
            restore.fill = (colors.rail and 0x00FFFFFF) or 0xB0000000.toInt()
            restore.tint = colors.text
            restore.bringToFront()
        }
        place(rail, g.rail)
        val signature = listOf(
            g.landscape, g.rail.width(), g.rail.height(), host.tasks().joinToString { "${it.id}" },
            ws.primary, ws.secondary, ws.split, ws.focusedPane, if (page != null) pageKind else "", japanese,
        ).joinToString("|")
        if (signature != railSignature) {
            railSignature = signature
            buildRail(g)
        }

        val split = ws.split && g.frames.size > 1
        appear(divider, split)
        if (split) {
            val a = g.frames[0]
            val b = g.frames[1]
            val grab = dp(DIVIDER_GRAB)
            divider.vertical = g.content.width() >= g.content.height()
            place(divider, if (divider.vertical) Rect(a.right - grab, g.content.top, b.left + grab, g.content.bottom)
                else Rect(g.content.left, a.bottom - grab, g.content.right, b.top + grab))
        }

        val previewing = split && (previewRatio != null || SystemClock.uptimeMillis() < previewHoldUntil)
        previewBackdrop.visibility = if (previewing) VISIBLE else GONE
        if (previewing) {
            previewBackdrop.setBackgroundColor(colors.background)
            place(previewBackdrop, g.content)
            previewBackdrop.bringToFront()
        }
        previews.forEachIndexed { index, view ->
            view.visibility = if (previewing && index < g.frames.size) VISIBLE else GONE
            if (view.visibility == VISIBLE) {
                place(view, g.frames[index])
                val total = g.frames.sumOf { if (divider.vertical) it.width() else it.height() }.coerceAtLeast(1)
                val share = (if (divider.vertical) g.frames[index].width() else g.frames[index].height()) * 100f / total
                previewPercent[index].text = "${share.roundToInt()}%"
                view.bringToFront()
            }
        }

        val focused = g.frames.getOrNull(ws.focusedPane)
        val ringShown = split && focused != null && page == null && !previewing
        val ringMoved = ringShown && focusRing.visibility == VISIBLE && lastFocusPane != ws.focusedPane
        appear(focusRing, ringShown)
        lastFocusPane = if (ringShown) ws.focusedPane else -1
        if (ringMoved) {
            // The ring jumps to the other pane and settles onto it.
            focusRing.animate().cancel()
            focusRing.alpha = 0f; focusRing.scaleX = 1.03f; focusRing.scaleY = 1.03f
            focusRing.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(TRANSITION_MS).setInterpolator(ENTER).start()
        }
        if (focusRing.visibility == VISIBLE && focused != null) {
            // In the gap around the pane, or along its inside edge when there is no gap.
            val ring = if (appGaps) dp(3) else 0
            focusRing.background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), this@DextopAutoView.colors.accent)
                cornerRadius = if (appGaps) dpf(CORNER + 3f) else 0f
            }
            place(focusRing, Rect(focused.left - ring, focused.top - ring, focused.right + ring, focused.bottom + ring))
        }

        val showEmpty = split && ws.secondary == null
        val emptyArrives = showEmpty && emptyPane.visibility != VISIBLE
        appear(emptyPane, showEmpty)
        if (showEmpty) {
            place(emptyPane, g.frames[1])
            buildEmptyPane(g)
            if (emptyArrives) {
                emptyPane.scaleX = .96f; emptyPane.scaleY = .96f
                emptyPane.animate().scaleX(1f).scaleY(1f).setDuration(TRANSITION_MS + 80).setInterpolator(ENTER).start()
            }
        }

        page?.let { place(it, pageBounds(g)); it.bringToFront() }
        if (previewing) divider.bringToFront()
        rail.bringToFront()
        if (immersive) restore.bringToFront()
        bubble?.bringToFront()
    }

    private var lastFocusPane = -1

    /** Shows or hides a chrome part with a short fade instead of popping. */
    private fun appear(view: View, shown: Boolean) {
        val visible = view.visibility == VISIBLE && view.tag != HIDING
        if (shown == visible) return
        view.animate().cancel()
        if (shown) {
            view.tag = null
            if (view.visibility != VISIBLE) view.alpha = 0f
            view.visibility = VISIBLE
            view.animate().alpha(1f).setDuration(TRANSITION_MS).setInterpolator(ENTER).start()
        } else {
            view.tag = HIDING
            view.animate().alpha(0f).setDuration(TRANSITION_MS * 2 / 3).setInterpolator(EXIT).withEndAction {
                if (view.tag === HIDING) { view.visibility = GONE; view.alpha = 1f; view.tag = null }
            }.start()
        }
    }

    /** Opaque cards over both panes while resizing, so stretched app frames are never shown. */
    private fun buildPreviews() {
        val ws = host.workspace
        val tasks = host.tasks().associateBy { it.id }
        previews.forEachIndexed { index, view ->
            view.removeAllViews()
            view.background = card(colors.card, 12)
            val task = tasks[if (index == 0) ws.primary else ws.secondary]
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
            }
            box.addView(Tap(task?.label ?: "", shape = dp(48), iconPx = dp(44), circle = false, action = {}).apply {
                drawable = task?.icon?.let(::copyIcon)
                if (drawable == null) glyph = if (task == null) Glyph.PLUS else Glyph.WINDOW
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
            box.addView(label(task?.label ?: tr("uiChooseAnApp"), 14f, bold = true).apply {
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) })
            val percent = previewPercent[index]
            (percent.parent as? LinearLayout)?.removeView(percent)
            percent.setTextSize(TypedValue.COMPLEX_UNIT_PX, 22f * unit)
            percent.setTextColor(colors.accent)
            percent.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            box.addView(percent, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(4) })
            view.addView(box, LayoutParams(-1, -1))
        }
    }

    /** Bumped by every drag and release, so a release's delayed fade cannot hide a newer drag's cards. */
    private var previewGeneration = 0

    private fun previewResize(ratio: Float) {
        if (previewRatio == null) {
            previewGeneration++
            (previews.toList() + previewBackdrop).forEach { it.animate().cancel(); it.alpha = 1f }
            previewHoldUntil = 0L
            buildPreviews()
            previewRatio = ratio.coerceIn(.3f, .7f)
            refreshChrome()
            // The cards come up quickly over the panes as the drag starts.
            (previews.toList() + previewBackdrop).forEach {
                it.alpha = 0f
                it.animate().alpha(1f).setDuration(TRANSITION_MS / 2).setInterpolator(ENTER).start()
            }
            previews.forEach { card ->
                card.scaleX = .97f; card.scaleY = .97f
                card.animate().scaleX(1f).scaleY(1f).setDuration(TRANSITION_MS).setInterpolator(ENTER).start()
            }
            return
        }
        previewRatio = ratio.coerceIn(.3f, .7f)
        refreshChrome()
    }

    /** Applies the dragged ratio once; the cards stay briefly while the applications redraw. */
    private fun commitResize() {
        val ratio = previewRatio ?: return
        previewRatio = null
        previewHoldUntil = SystemClock.uptimeMillis() + RESIZE_SETTLE_MS
        host.resizeAuto(ratio, true)
        val generation = ++previewGeneration
        postDelayed({
            if (generation != previewGeneration) return@postDelayed
            (previews.toList() + previewBackdrop).forEach { it.animate().alpha(0f).setDuration(TRANSITION_MS).setInterpolator(EXIT).start() }
            postDelayed({
                if (generation != previewGeneration) return@postDelayed
                previewHoldUntil = 0L
                refreshChrome()
                (previews.toList() + previewBackdrop).forEach { it.alpha = 1f }
            }, TRANSITION_MS)
        }, RESIZE_SETTLE_MS)
    }

    /** What the rail showed last time, so a rebuild only animates what changed. */
    private var railBuilt = false
    private var railSelectedBefore = emptySet<String>()
    private val railSelectedNow = HashSet<String>()
    private var railTasksBefore = emptySet<Int>()

    /** Rail parts the landing tutorial points at (see [tutorialTarget]). */
    private val tutorialTargets = HashMap<String, View>()

    private fun buildRail(g: Geometry) {
        rail.removeAllViews()
        railSelectedNow.clear()
        tutorialTargets.clear()
        rail.orientation = if (g.landscape) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        rail.gravity = Gravity.CENTER
        rail.setBackgroundColor(colors.rail)
        val pad = dp(4)
        if (g.landscape) rail.setPadding(0, pad, 0, pad) else rail.setPadding(pad, 0, pad, 0)
        val cell = dp(TOUCH)
        fun add(view: View, size: Int = cell, weight: Float = 0f) {
            rail.addView(view, if (g.landscape) LinearLayout.LayoutParams(-1, size, weight)
                else LinearLayout.LayoutParams(size, -1, weight))
        }
        val ws = host.workspace
        val pageOpen = page != null

        status.setOnClickListener { showPage("settings") }
        status.contentDescription = tray?.let(::statusDescription) ?: tr("uiTimeAndStatusOpensSettings")
        (status.parent as? LinearLayout)?.removeView(status)
        add(status, if (g.landscape) dp(STATUS) else dp(STATUS + 16))
        tutorialTargets["status"] = status

        add(railTap(Glyph.HOME, tr("uiHomePressAgainForAllApps"),
            selected = pageOpen && (pageKind == "home" || pageKind == "apps"), key = "home") {
            if (page != null && pageKind == "home") showPage("apps") else showPage("home")
        }.also { tutorialTargets["home"] = it })

        // Applications in a stable order so their places do not move under the driver's finger.
        val length = if (g.landscape) g.rail.height() else g.rail.width()
        val fixed = (if (g.landscape) dp(STATUS) else dp(STATUS + 16)) + cell * 3 + pad * 2
        val slots = ((length - fixed) / cell).coerceAtLeast(0)
        val tasks = host.tasks()
        val chosen = if (tasks.size <= slots) tasks else {
            val keep = (slots - 1).coerceAtLeast(0)
            (tasks.filter { ws.visible(it.id) } + tasks.filterNot { ws.visible(it.id) }).take(keep)
        }
        for (task in chosen.sortedBy { it.id }) {
            val tap = taskTap(task, pageOpen)
            add(tap)
            if ("task" !in tutorialTargets) tutorialTargets["task"] = tap
            if (railBuilt && task.id !in railTasksBefore) {
                // A newly opened application pops into its place.
                tap.alpha = 0f; tap.scaleX = .4f; tap.scaleY = .4f
                tap.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(TRANSITION_MS + 120)
                    .setInterpolator(SPRING).start()
            }
        }
        if (tasks.size > chosen.size && slots > 0) {
            add(Tap(moe.n4tsu.dextop.InlineStrings.format(tr("ui0MoreRunningApps"), tasks.size - chosen.size),
                shape = dp(44), iconPx = dp(18), circle = false, action = { showPage("tasks") }).apply {
                text = "+${tasks.size - chosen.size}"
                tint = colors.secondary
                markSelected(this, "tasks", pageOpen && pageKind == "tasks")
            })
        }
        add(View(context), 0, 1f)

        add(railTap(Glyph.TILE, tr("uiScreenSplitZoomFullScreenAndCloseAll"),
            selected = ws.split || (page != null && pageKind == "display"), key = "display") { showPage("display") }
            .also { tutorialTargets["display"] = it })
        add(railTap(Glyph.BACK, tr("uiBack")) {
            if (page != null && host.workspace.primary != null) hidePage() else host.autoBack()
        }.also { tutorialTargets["back"] = it })
        railSelectedBefore = railSelectedNow.toSet()
        railTasksBefore = tasks.map { it.id }.toSet()
        railBuilt = true
    }

    /** Fills a selected rail item; one that was not selected before fades its highlight in. */
    private fun markSelected(tap: Tap, key: String, selected: Boolean) {
        tap.fill = if (selected) colors.accentSoft else 0
        if (!selected) return
        railSelectedNow += key
        if (railBuilt && key !in railSelectedBefore) tap.fadeFillIn()
    }

    private fun railTap(glyph: Glyph, description: String, selected: Boolean = false, key: String? = null, action: () -> Unit) =
        Tap(description, shape = dp(44), iconPx = dp(24), circle = false, action = action).apply {
            this.glyph = glyph
            tint = if (selected) colors.accent else colors.text
            markSelected(this, key ?: glyph.name, selected)
        }

    private fun taskTap(task: AutoTask, pageOpen: Boolean): Tap {
        val ws = host.workspace
        val visible = ws.visible(task.id)
        val other = if (ws.split && ws.secondary == task.id) 0 else 1
        var tap: Tap? = null
        return Tap(
            if (visible && !pageOpen) moe.n4tsu.dextop.InlineStrings.format(tr("ui0OnScreenOpensItsMenu"), task.label)
            else moe.n4tsu.dextop.InlineStrings.format(tr("ui0LongPressToShowOnTheOtherSide"), task.label),
            shape = dp(44), iconPx = dp(30), circle = false,
            action = {
                val anchor = tap
                if (page == null && ws.visible(task.id) && anchor != null) showAppBubble(task, anchor)
                else {
                    host.selectAuto(task.id)
                    hidePage()
                }
            },
            long = {
                if (!ws.split) host.splitAuto()
                host.focusAuto(other)
                host.selectAuto(task.id)
                hidePage()
            },
        ).apply {
            drawable = task.icon?.let(::copyIcon)
            if (drawable == null) glyph = Glyph.WINDOW
            markSelected(this, "task:${task.id}", !pageOpen && ws.active() == task.id)
            dot = visible
            tap = this
        }
    }

    /** Apps open on the phone, kept current while the page is shown. */
    private fun watchPhoneTasks(phone: LinearLayout, area: Rect, pane: Int?) {
        var shown: String? = null
        fun load() {
            if (!phone.isAttachedToWindow && shown != null) return
            host.autoLoad(phone, { host.autoPhoneTasks() }) { tasks ->
                phone.postDelayed(::load, PHONE_TASKS_POLL_MS)
                val signature = tasks.joinToString { "${it.taskId}:${it.label}" }
                if (signature == shown) return@autoLoad
                shown = signature
                phone.removeAllViews()
                val known = host.applications().associateBy { it.packageName }
                val row = LinearLayout(context)
                val count = ((area.width() - dp(8)) / dp(88)).coerceIn(2, 9)
                for (task in tasks.take(count)) {
                    val app = known[task.packageName] ?: continue
                    row.addView(appCell(app.copy(label = task.label?.takeIf { it.isNotBlank() } ?: app.label), iconSize = 42, textSize = 12f) {
                        host.autoAdoptPhoneTask(task, pane)
                        hidePage()
                    }, LinearLayout.LayoutParams(0, dp(92), 1f))
                }
                if (row.childCount == 0) return@autoLoad
                repeat(count - row.childCount) { row.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f)) }
                phone.addView(label(tr("uiRunningOnThePhone"), 13f, colors.secondary, bold = true).apply {
                    setPadding(dp(6), dp(8), 0, dp(2))
                })
                phone.addView(row, LinearLayout.LayoutParams(-1, -2))
            }
        }
        load()
    }

    private fun buildEmptyPane(g: Geometry) {
        emptyPane.removeAllViews()
        emptyPane.background = card(colors.card, 12)
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        box.addView(Tap(moe.n4tsu.dextop.InlineStrings.format(tr("uiChooseAnAppForThe0Side"), paneName(1, g.landscape)),
            shape = dp(56), iconPx = dp(28), action = { showPage("apps", 1) }).apply {
            glyph = Glyph.PLUS
            fill = colors.accent
            tint = colors.onAccent
        }, LinearLayout.LayoutParams(dp(64), dp(64)))
        box.addView(label(tr("uiChooseAnApp"), 14f, colors.secondary).apply {
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(6) })
        emptyPane.addView(box, LayoutParams(-1, -1))
        pressable(emptyPane, tr("uiChooseAnApp"), 12) { showPage("apps", 1) }
    }

    fun updateStatus(mode: String, media: PlasmaSystemControls.MediaInfo?, artwork: android.graphics.Bitmap? = null) {
        val firstMode = this.mode.isEmpty() && mode.isNotEmpty()
        this.mode = mode
        // The landing tutorial, once per source (Driving and Parking handle touch differently).
        if (firstMode && !prefs.getBoolean(tutorialKey(), false)) post { showTutorial() }
        this.media = media
        this.artwork = artwork
        status.invalidate()
        bindMedia()
    }

    fun updateTray(tray: TrayState) {
        this.tray = tray
        status.contentDescription = statusDescription(tray)
        status.invalidate()
        volumeBar?.animateTo(if (tray.muted) 0f else tray.volume)
    }

    private fun statusDescription(t: TrayState): String {
        val battery = percentText(t.battery) + when {
            t.charging -> tr("uiCharging")
            t.batterySaver -> tr("uiBatterySaver795d0e7b")
            else -> ""
        }
        val network = when {
            t.wifiConnected -> "Wi-Fi"
            t.networkGlyph == Glyph.ETHERNET -> "Ethernet"
            t.cellularVisible && !t.cellularNoService && t.networkConnected -> t.cellularType ?: tr("uiMobile")
            else -> tr("uiOffline4f55ab8d")
        }
        return moe.n4tsu.dextop.InlineStrings.format(tr("uiBattery01OpensSettings"), battery, network)
    }

    fun updateTasks() {
        // Icons count too: Linux windows learn theirs after they open.
        val signature = host.tasks().joinToString { "${it.id}:${it.label}:${System.identityHashCode(it.icon)}" }
        if (signature == lastTaskSignature) return
        lastTaskSignature = signature
        if (bubbleTask != null && host.tasks().none { it.id == bubbleTask }) dismissBubble()
        refreshChrome()
        if (page != null && pageKind == "tasks") showPage("tasks")
    }
    // endregion

    // region pages
    fun hidePage() {
        dismissBubble()
        if (host.workspace.primary == null) {
            if (page == null || pageKind != "home") showHome()
            return
        }
        page?.let { animateOut(it, if (pageKind == "display") Motion.SHEET else Motion.RISE) }
        page = null
        pageKind = ""
        pickingPane = null
        clearLiveViews()
        refreshChrome()
        host.resumeAutoInput()
    }

    fun showHome() = showPage("home")

    private var tutorial: AutoTutorial? = null
    private fun tutorialKey() = "tutorial_seen_" + if (mode.equals("parking", ignoreCase = true)) "parking" else "driving"

    /** Where a part the landing tutorial explains is, in this view's coordinates; null when not shown. */
    private fun tutorialTarget(name: String): Rect? {
        val view = when (name) {
            "page" -> page
            "rail" -> rail.takeIf { it.visibility == VISIBLE }
            else -> tutorialTargets[name]
        } ?: return null
        if (!view.isAttachedToWindow || view.width <= 0 || view.height <= 0 || !view.isShown) return null
        val at = IntArray(2)
        val origin = IntArray(2)
        view.getLocationInWindow(at)
        getLocationInWindow(origin)
        val left = at[0] - origin[0]
        val top = at[1] - origin[1]
        return Rect(left, top, left + view.width, top + view.height)
    }

    /** The tutorial beside the bar, until Start or Skip. */
    fun showTutorial() {
        if (tutorial != null) return
        dismissBubble()
        val view = AutoTutorial(context, colors, unit, !mode.equals("parking", ignoreCase = true),
            target = ::tutorialTarget,
            show = { kind -> if (kind == "home") showHome() else showPage(kind) }) {
            prefs.edit().putBoolean(tutorialKey(), true).apply()
            tutorial?.let(::removeView)
            tutorial = null
            if (host.workspace.primary != null) hidePage()
        }
        tutorial = view
        addView(view, LayoutParams(-1, -1))
    }

    /** Rebuilds the open page, for example after the application list or theme changed. */
    fun refreshPage() {
        if (page != null && pageKind != "display" && !pageKind.startsWith("qs:")) showPage(pageKind, pickingPane) else refreshChrome()
    }

    fun showPage(kind: String, pane: Int? = null) {
        dismissBubble()
        val previous = page
        val previousKind = if (previous != null) pageKind else null
        if (previousKind != kind) android.util.Log.d("DextopAutoInput", "page $previousKind -> $kind size=${width}x$height")
        val motion = if (previous == null) motionFor(null, kind)
            else if (previousKind == kind && pickingPane == pane) Motion.NONE else motionFor(previousKind, kind)
        previous?.let { if (motion == Motion.NONE) removeView(it) else animateOut(it, motion) }
        page = null
        clearLiveViews()
        pageKind = kind
        pickingPane = pane
        if (width <= 0 || height <= 0) return
        if (immersive) {
            // Pages need the rail to leave them again.
            fullscreen = false
            prefs.edit().putBoolean("fullscreen", false).apply()
            railSignature = ""
            host.relayoutAuto()
        }
        syncColors()
        val g = geometry()
        val area = pageBounds(g)
        val view = when (kind) {
            "apps" -> appsPage(area, pane, g.landscape)
            "favorites" -> appsPage(area, null, g.landscape, pickFavorites = true)
            "tasks" -> tasksPage(area)
            "settings" -> settingsPage(area)
            "qs:network" -> networkPage()
            "qs:sound" -> soundPage()
            "qs:battery" -> batteryPage()
            "qs:notifications" -> notificationsPage()
            "qs:controllers" -> controllersPage()
            "display" -> displaySheet(area, g.landscape)
            else -> homePage(area)
        }
        page = view
        addView(view)
        place(view, area)
        refreshChrome()
        animateIn(view, motion)
        if (motion == Motion.RISE || motion == Motion.FORWARD || motion == Motion.BACK) stagger(view)
    }

    private fun clearLiveViews() {
        mediaTitle = null
        mediaArtist = null
        mediaSource = null
        mediaArt = null
        mediaWash = null
        playButton = null
        volumeBar = null
    }

    /** A page covers the whole surface beside the rail in the shell's own background, so it has no edges. */
    private fun pageFrame(content: View, scroll: Boolean): View {
        val inner = if (scroll) ScrollView(context).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            addView(content)
        } else content
        return FrameLayout(context).apply {
            setBackgroundColor(colors.background)
            isClickable = true
            val inset = dp(INSET)
            setPadding(inset, inset, inset, inset)
            clipToPadding = false
            addView(inner, LayoutParams(-1, -1))
        }
    }

    private enum class Motion { RISE, FORWARD, BACK, SHEET, NONE }

    private fun motionFor(from: String?, to: String): Motion = when {
        from == to -> Motion.NONE
        to == "display" -> Motion.SHEET
        to.startsWith("qs:") && (from == "settings" || from?.startsWith("qs:") == true) -> Motion.FORWARD
        from?.startsWith("qs:") == true && to == "settings" -> Motion.BACK
        else -> Motion.RISE
    }

    private fun animateIn(view: View, motion: Motion) {
        val shift = dpf(14f)
        when (motion) {
            Motion.NONE -> return
            Motion.FORWARD -> { view.alpha = 0f; view.translationX = shift * 2 }
            Motion.BACK -> { view.alpha = 0f; view.translationX = -shift * 2 }
            Motion.RISE -> { view.alpha = 0f; view.translationY = shift; view.scaleX = .985f; view.scaleY = .985f }
            Motion.SHEET -> {
                // The scrim fades while the sheet rises from just below and grows into place.
                view.alpha = 0f
                (view as? ViewGroup)?.getChildAt(0)?.let { sheet ->
                    sheet.scaleX = .92f; sheet.scaleY = .92f; sheet.translationY = dpf(28f)
                    sheet.animate().scaleX(1f).scaleY(1f).translationY(0f).setDuration(TRANSITION_MS + 100)
                        .setInterpolator(ENTER).start()
                }
            }
        }
        view.animate().alpha(1f).translationX(0f).translationY(0f).scaleX(1f).scaleY(1f)
            .setDuration(TRANSITION_MS + 60).setInterpolator(ENTER).start()
    }

    /** Fades a page out while the next one comes in; it takes no input meanwhile. */
    private fun animateOut(view: View, motion: Motion) {
        view.isEnabled = false
        view.setOnTouchListener { _, _ -> true }
        val shift = dpf(14f)
        val animator = view.animate().alpha(0f).setDuration(TRANSITION_MS * 2 / 3).setInterpolator(EXIT)
        when (motion) {
            Motion.FORWARD -> animator.translationX(-shift * 2)
            Motion.BACK -> animator.translationX(shift * 2)
            Motion.SHEET -> (view as? ViewGroup)?.getChildAt(0)?.animate()?.scaleX(.94f)?.scaleY(.94f)
                ?.translationY(dpf(16f))?.setDuration(TRANSITION_MS * 2 / 3)?.setInterpolator(EXIT)?.start()
            else -> animator.translationY(shift / 2).scaleX(.99f).scaleY(.99f)
        }
        animator.withEndAction { removeView(view) }.start()
    }

    /** Brings a new page's blocks in one after another, so the eye follows the layout. */
    private fun stagger(page: View) {
        var root = (page as? ViewGroup)?.getChildAt(0)
        if (root is ScrollView) root = root.getChildAt(0)
        val targets = ArrayList<View>()
        fun collect(view: View, depth: Int) {
            if (targets.size >= STAGGER_MAX || view.visibility != VISIBLE) return
            // Plain containers are opened up; cards, controls and text move as one block.
            val container = view is GridLayout || (view is ViewGroup && view !is ScrollView &&
                view.background == null && !view.isClickable && depth < 3)
            if (container && view is ViewGroup) {
                for (index in 0 until view.childCount) collect(view.getChildAt(index), depth + 1)
            } else targets += view
        }
        val group = root as? ViewGroup ?: return
        for (index in 0 until group.childCount) collect(group.getChildAt(index), 1)
        val shift = dpf(10f)
        targets.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = shift
            view.animate().alpha(1f).translationY(0f).setStartDelay(40L + index * STAGGER_MS)
                .setDuration(TRANSITION_MS + 60).setInterpolator(ENTER)
                .withEndAction { view.animate().startDelay = 0L }.start()
        }
    }

    private fun header(title: String, trailing: View? = null): LinearLayout = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(label(title, 18f, bold = true), LinearLayout.LayoutParams(0, -2, 1f))
        trailing?.let { addView(it, LinearLayout.LayoutParams(-2, dp(MIN_TOUCH))) }
    }

    /**
     * Home: the applications as large icons, and what is playing beside them. Favourites come
     * first, then the applications used here lately.
     */
    private fun homePage(area: Rect): View {
        val gap = dp(GAP)
        val width = area.width() - dp(INSET) * 2
        val height = area.height() - dp(INSET) * 2
        val wide = width >= height * 1.3f
        val body = LinearLayout(context).apply {
            orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        }
        if (wide) {
            // As wide as the square artwork that fits its height, so nothing is left over beside it.
            val mediaWidth = (height - MEDIA_REST.sumOf { dp(it) } + dp(MEDIA_PAD) * 2)
                .coerceIn(dp(200), (width * .45f).roundToInt().coerceAtLeast(dp(200))).coerceAtMost(width / 2)
            body.addView(launcher(width - mediaWidth - gap, height), LinearLayout.LayoutParams(0, -1, 1f))
            body.addView(mediaCard(mediaWidth, height), LinearLayout.LayoutParams(mediaWidth, -1).apply { leftMargin = gap })
        } else {
            val mediaHeight = dp(148).coerceAtMost(height / 2)
            body.addView(mediaCard(width, mediaHeight), LinearLayout.LayoutParams(-1, mediaHeight))
            body.addView(launcher(width, height - mediaHeight - gap), LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = gap })
        }
        return pageFrame(body, scroll = false)
    }

    /** Today's date above a grid of applications that fills the space it is given; the last cell opens all of them. */
    private fun launcher(width: Int, height: Int): View {
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val locale = resources.configuration.locales[0]
        val date = java.text.SimpleDateFormat(
            android.text.format.DateFormat.getBestDateTimePattern(locale, "MMMdEEEE"), locale).format(java.util.Date())
        val head = dp(MIN_TOUCH)
        box.addView(header(date, textButton(tr("uiEdit")) { showPage("favorites") }).apply { setPadding(dp(10), 0, 0, 0) },
            LinearLayout.LayoutParams(-1, head))
        val gridHeight = (height - head).coerceAtLeast(1)
        val apps = homeApps((width / dp(104)).coerceIn(3, 8) * (gridHeight / dp(108)).coerceIn(1, 5) - 1)
        // Only as many rows and columns as the applications need, so a few of them get large cells.
        val cells = apps.size + 1
        val rows = ((cells + (width / dp(104)).coerceIn(3, 8) - 1) / (width / dp(104)).coerceIn(3, 8)).coerceAtLeast(1)
        val columns = ((cells + rows - 1) / rows).coerceAtLeast(minOf(3, cells))
        val cellHeight = (gridHeight / rows).coerceAtMost(dp(176))
        // The icon takes most of its cell, leaving room for the name under it.
        val icon = (minOf(width / columns - dp(28), cellHeight - dp(40)) / unit).roundToInt().coerceIn(34, 88)
        val grid = GridLayout(context).apply { columnCount = columns }
        fun add(cell: View) = grid.addView(cell, GridLayout.LayoutParams().apply {
            this.width = 0
            this.height = cellHeight
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        })
        for (app in apps) add(appCell(app, iconSize = icon, textSize = 13f) { open(app.packageName, null) })
        add(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(4), dp(2), dp(4))
            addView(Tap(tr("uiAllApps"), shape = dp(icon), iconPx = dp(icon / 2), circle = false, action = {}).apply {
                glyph = Glyph.APPS
                fill = colors.raised
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(icon + 20), dp(icon)))
            addView(label(tr("uiAllApps"), 13f, colors.secondary).apply { gravity = Gravity.CENTER },
                LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })
            pressable(this, tr("uiAllApps"), 14) { showApps("all") }
        })
        // The grid sits in the middle of the space under the date.
        box.addView(FrameLayout(context).apply { addView(grid, LayoutParams(-1, -2, Gravity.CENTER_VERTICAL)) },
            LinearLayout.LayoutParams(-1, 0, 1f))
        return box
    }

    /**
     * Applications for the home grid: favourites, then the ones opened here lately and one maps
     * and one music application. Both parts are in name order so places stay where they were.
     */
    private fun homeApps(count: Int): List<PlasmaApp> {
        val apps = host.applications().sortedBy { it.label.lowercase() }
        val favorites = favorites()
        val pinned = apps.filter { it.packageName in favorites }.take(count)
        val rest = LinkedHashMap<String, PlasmaApp>()
        fun take(app: PlasmaApp?) {
            if (app != null && app.packageName !in favorites && pinned.size + rest.size < count) rest.putIfAbsent(app.packageName, app)
        }
        val known = apps.associateBy { it.packageName }
        recent().forEach { take(known[it]) }
        take(resolve(apps.filter(::isMaps), MAPS_APPS))
        take(resolve(apps.filter(::isMusic), MUSIC_APPS))
        return pinned + rest.values.sortedBy { it.label.lowercase() }
    }

    /** What is playing with its artwork, transport and volume; tall beside the grid, flat above it. */
    private fun mediaCard(width: Int, height: Int): View {
        val tall = height >= dp(250)
        val pad = dp(MEDIA_PAD)
        val frame = FrameLayout(context).apply {
            background = card(colors.card, CORNER)
            clipToOutline = true
        }
        // The artwork also tints the whole card faintly; the card's rounded outline clips it.
        val wash = android.widget.ImageView(context).apply {
            scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            alpha = 0f
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        frame.addView(wash, LayoutParams(-1, -1))
        val source = label("", 12f, colors.secondary)
        val title = label("", if (tall) 19f else 17f, bold = true)
        val artist = label("", 13f, colors.secondary)
        val transport = dp(56)
        val volumeRow = dp(44)
        val artSize = if (tall) minOf(width - pad * 2, height - MEDIA_REST.sumOf { dp(it) }) else height - pad * 2
        val art = android.widget.ImageView(context).apply {
            scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            alpha = 0f
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val cover = FrameLayout(context).apply {
            background = card(colors.raised, 12)
            clipToOutline = true
            addView(Tap("", shape = 0, iconPx = (artSize * .36f).roundToInt(), action = {}).apply {
                glyph = Glyph.MUSIC
                tint = colors.secondary
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LayoutParams(-1, -1))
            addView(art, LayoutParams(-1, -1))
        }
        val showCover = artSize >= dp(64)
        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(source, LinearLayout.LayoutParams(-1, -2))
            addView(title, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
            addView(artist, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
        }
        fun control(glyph: Glyph, description: String, key: Int, primary: Boolean = false): Tap =
            Tap(description, shape = dp(if (primary) 52 else 44), iconPx = dp(if (primary) 28 else 26),
                action = { host.autoMedia(key) }).apply {
                this.glyph = glyph
                if (primary) { fill = colors.accent; tint = colors.onAccent }
            }
        val play = control(Glyph.PLAY, tr("uiPlayOrPause"), KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, primary = true)
        val buttons = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            addView(control(Glyph.SKIP_PREVIOUS, tr("uiPrevious"), KeyEvent.KEYCODE_MEDIA_PREVIOUS),
                LinearLayout.LayoutParams(dp(60), -1))
            addView(play, LinearLayout.LayoutParams(dp(68), -1))
            addView(control(Glyph.SKIP_NEXT, tr("uiNextaa910114"), KeyEvent.KEYCODE_MEDIA_NEXT),
                LinearLayout.LayoutParams(dp(60), -1))
        }
        fun volume(text: String, description: String, direction: Int) =
            Tap(description, shape = dp(36), iconPx = dp(20), action = { host.autoVolume(direction) }).apply {
                this.text = text
                fill = colors.raised
            }
        val bar = LevelBar().apply { stretch = true }
        val loudness = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(volume("−", tr("uiVolumeDown"), AudioManager.ADJUST_LOWER), LinearLayout.LayoutParams(dp(MIN_TOUCH), -1))
            addView(bar, LinearLayout.LayoutParams(0, -1, 1f))
            addView(volume("+", tr("uiVolumeUp"), AudioManager.ADJUST_RAISE), LinearLayout.LayoutParams(dp(MIN_TOUCH), -1))
        }
        val openPlaying = {
            val target = media?.packageName ?: resolveMusic()?.packageName
            if (target != null) open(target, null) else showApps("audio")
        }
        if (tall) {
            val info = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad, pad, 0)
                if (showCover) addView(cover, LinearLayout.LayoutParams(artSize, artSize))
                addView(texts, LinearLayout.LayoutParams(-1, -2).apply { topMargin = if (showCover) dp(12) else 0 })
            }
            pressable(info, tr("uiOpenThePlayingApp"), CORNER, action = openPlaying)
            frame.addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                // Any height the artwork could not take goes above and below the transport.
                addView(info, LinearLayout.LayoutParams(-1, -2))
                addView(buttons, LinearLayout.LayoutParams(-1, 0, 1f))
                addView(loudness, LinearLayout.LayoutParams(-1, volumeRow).apply {
                    leftMargin = dp(6); rightMargin = dp(6); bottomMargin = dp(8)
                })
            }, LayoutParams(-1, -1))
        } else {
            val info = LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(pad, 0, pad, 0)
                if (showCover) addView(cover, LinearLayout.LayoutParams(artSize, artSize))
                addView(texts, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = if (showCover) dp(14) else 0 })
            }
            pressable(info, tr("uiOpenThePlayingApp"), CORNER, action = openPlaying)
            // Transport above the volume when the card is too narrow for both in a line.
            val side = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(buttons, LinearLayout.LayoutParams(-1, transport))
                addView(loudness, LinearLayout.LayoutParams(-1, volumeRow))
            }
            frame.addView(LinearLayout(context).apply {
                addView(info, LinearLayout.LayoutParams(0, -1, 1f))
                addView(side, LinearLayout.LayoutParams(dp(196).coerceAtMost(width / 2), -1).apply { rightMargin = dp(8) })
            }, LayoutParams(-1, -1))
        }

        mediaTitle = title
        mediaArtist = artist
        mediaSource = source
        playButton = play
        volumeBar = bar
        mediaArt = art
        mediaWash = wash
        bar.level = tray?.let { if (it.muted) 0f else it.volume } ?: 0f
        bindMedia()
        return frame
    }

    private fun bindMedia() {
        val info = media
        val app = info?.let { m -> host.applications().firstOrNull { it.packageName == m.packageName } }
        swapText(mediaSource, app?.label ?: tr("uiMedia"))
        swapText(mediaTitle, info?.title ?: tr("uiNothingPlaying7ebf9b45"))
        swapText(mediaArtist, info?.artist ?: if (info == null) tr("uiTapToOpenAMusicApp") else "", delay = 40L)
        playButton?.let { play ->
            val glyph = if (info?.playing == true) Glyph.PAUSE else Glyph.PLAY
            if (play.glyph != glyph) {
                val first = play.glyph == null
                play.glyph = glyph
                if (!first && play.isAttachedToWindow) {
                    // Play and pause trade places with a small bounce.
                    play.animate().cancel()
                    play.scaleX = .8f; play.scaleY = .8f
                    play.animate().scaleX(1f).scaleY(1f).setStartDelay(0L).setDuration(TRANSITION_MS + 80).setInterpolator(SPRING).start()
                }
            }
        }
        val bitmap = artwork?.takeIf { info != null }
        fun show(view: android.widget.ImageView?, shown: Float) {
            view ?: return
            if (bitmap != null && view.tag !== bitmap) {
                view.tag = bitmap
                view.setImageBitmap(bitmap)
                view.alpha = 0f
            }
            val target = if (bitmap == null) 0f else shown
            if (view.alpha != target) view.animate().alpha(target).setDuration(TRANSITION_MS * 2).start()
        }
        show(mediaArt, 1f)
        show(mediaWash, if (colors.dark) .16f else .12f)
    }

    /** Replaces a text by sliding the old one up and out and the new one up and in. */
    private fun swapText(view: TextView?, value: CharSequence, delay: Long = 0L) {
        view ?: return
        if (view.text.toString() == value.toString()) return
        if (view.text.isNullOrEmpty() || !view.isAttachedToWindow) { view.text = value; return }
        val shift = dpf(6f)
        view.animate().cancel()
        view.animate().alpha(0f).translationY(-shift).setStartDelay(delay).setDuration(TRANSITION_MS / 2)
            .setInterpolator(EXIT).withEndAction {
                view.text = value
                view.translationY = shift
                view.animate().alpha(1f).translationY(0f).setStartDelay(0L).setDuration(TRANSITION_MS + 40)
                    .setInterpolator(ENTER).start()
            }.start()
    }

    /** All applications; with [pickFavorites] a tap adds or removes a favourite instead of opening it. */
    private fun appsPage(area: Rect, pane: Int?, landscape: Boolean, pickFavorites: Boolean = false): View {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(2), dp(4), dp(8))
        }
        val title = when {
            pickFavorites -> tr("uiChooseFavourites")
            pane != null && host.workspace.split -> moe.n4tsu.dextop.InlineStrings.format(tr("uiShowOnThe0"), paneName(pane, landscape))
            else -> tr("uiApps")
        }
        val hasLinux = host.applications().any { it.category == LINUX_APP_CATEGORY }
        if (!hasLinux && filter == "linux") filter = "all"
        val chips = segmented(listOfNotNull(
            "all" to tr("uiAll"), "favorites" to tr("uiFavorites"),
            "maps" to tr("uiMaps"), "audio" to tr("uiMusic"),
            ("linux" to "Linux").takeIf { hasLinux },
        ), filter) { filter = it; showPage(pageKind, pickingPane) }
        // The categories sit in the middle of the page; the title keeps its place on the left.
        val centred = { LinearLayout.LayoutParams(-2, dp(MIN_TOUCH)).apply { gravity = Gravity.CENTER_HORIZONTAL } }
        if (pickFavorites) {
            body.addView(header(title, textButton(tr("uiDone50f8f84a")) { showHome() }), LinearLayout.LayoutParams(-1, dp(56)))
            body.addView(chips, centred())
        } else if (area.width() >= dp(560)) {
            val row = FrameLayout(context)
            row.addView(label(title, 18f, bold = true).apply { gravity = Gravity.CENTER_VERTICAL },
                LayoutParams(-2, -1, Gravity.START or Gravity.CENTER_VERTICAL))
            row.addView(chips, LayoutParams(-2, dp(MIN_TOUCH), Gravity.CENTER))
            body.addView(row, LinearLayout.LayoutParams(-1, dp(56)))
        } else {
            body.addView(header(title), LinearLayout.LayoutParams(-1, dp(36)))
            body.addView(chips, centred())
        }
        val phone = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        body.addView(phone, LinearLayout.LayoutParams(-1, -2))
        if (!pickFavorites) watchPhoneTasks(phone, area, pane)
        val favorites = favorites()
        val apps = host.applications().filter { app ->
            when (filter) {
                "favorites" -> app.packageName in favorites
                "maps" -> isMaps(app)
                "audio" -> isMusic(app)
                "linux" -> app.category == LINUX_APP_CATEGORY
                else -> true
            }
        }.sortedBy { it.label.lowercase() }
        if (apps.isEmpty()) {
            body.addView(label(if (filter == "favorites") tr("uiLongPressAnAppToAddItToFavorites")
                else tr("uiNoMatchingAppsee0aba0d"), 14f, colors.secondary, lines = 2).apply {
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-1, dp(120)))
            return pageFrame(body, scroll = true)
        }
        val columns = ((area.width() - dp(8)) / dp(88)).coerceIn(2, 9)
        val grid = GridLayout(context).apply { columnCount = columns }
        for (app in apps) {
            val cell = if (pickFavorites) appCell(app, iconSize = 42, textSize = 12f, favorite = app.packageName in favorites) {
                toggleFavorite(app.packageName)
            } else appCell(app, iconSize = 42, textSize = 12f, favorite = app.packageName in favorites,
                long = { toggleFavorite(app.packageName) }) { open(app.packageName, pane) }
            grid.addView(cell, GridLayout.LayoutParams().apply {
                width = 0
                height = dp(92)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
        body.addView(grid, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        return pageFrame(body, scroll = true)
    }

    private fun tasksPage(area: Rect): View {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(2), dp(4), dp(8))
        }
        val tasks = host.tasks()
        val rows = ArrayList<View>()
        val closeAll = if (tasks.isEmpty()) null else textButton(tr("uiCloseAll")) {
            rows.forEachIndexed { index, row -> leave(row, index * 40L) }
            postDelayed({ closeAllApps(tasks) }, TRANSITION_MS)
        }
        body.addView(header(tr("uiRunningApps"), closeAll), LinearLayout.LayoutParams(-1, dp(56)))
        if (tasks.isEmpty()) {
            body.addView(label(tr("uiNoAppsAreRunning"), 14f, colors.secondary).apply {
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-1, dp(120)))
            return pageFrame(body, scroll = true)
        }
        val columns = (area.width() / dp(240)).coerceIn(1, 4)
        val grid = GridLayout(context).apply { columnCount = columns }
        for (task in tasks.sortedBy { it.id }) {
            val visible = host.workspace.visible(task.id)
            val row = LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = card(if (visible) colors.raised else colors.card, 14)
                setPadding(dp(12), 0, dp(2), 0)
            }
            val icon = Tap(task.label, shape = dp(36), iconPx = dp(34), circle = false, action = {}).apply {
                drawable = task.icon?.let(::copyIcon)
                if (drawable == null) glyph = Glyph.WINDOW
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            row.addView(icon, LinearLayout.LayoutParams(dp(36), dp(36)))
            val text = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, dp(4), 0)
                addView(label(task.label, 14f, bold = true))
                addView(label(if (visible) tr("uiOnScreen") else tr("uiInBackground"), 11f, colors.secondary))
            }
            row.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Tap(moe.n4tsu.dextop.InlineStrings.format(tr("uiClose0"), task.label), shape = dp(36), iconPx = dp(20),
                action = { leave(row) { host.closeAuto(task.id) } }).apply { glyph = Glyph.CLOSE; fill = colors.background },
                LinearLayout.LayoutParams(dp(TOUCH), dp(TOUCH)))
            rows += row
            pressable(row, task.label, 14) { host.selectAuto(task.id); hidePage() }
            grid.addView(row, GridLayout.LayoutParams().apply {
                width = 0
                height = dp(64)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            })
        }
        body.addView(grid, LinearLayout.LayoutParams(-1, -2))
        return pageFrame(body, scroll = true)
    }

    /** Shrinks and fades a card away, then runs [done]. */
    private fun leave(view: View, delay: Long = 0L, done: (() -> Unit)? = null) {
        view.isEnabled = false
        view.animate().cancel()
        view.animate().alpha(0f).scaleX(.9f).scaleY(.9f).setStartDelay(delay).setDuration(TRANSITION_MS * 3 / 4)
            .setInterpolator(EXIT).withEndAction { done?.invoke() }.start()
    }

    /** Closes [tasks] one shortly after another, so their panes fold away in turn. */
    private fun closeAllApps(tasks: List<AutoTask> = host.tasks()) {
        val visible = tasks.filter { host.workspace.visible(it.id) }
        val order = tasks.filterNot { host.workspace.visible(it.id) } + visible
        order.forEachIndexed { index, task -> postDelayed({ host.closeAuto(task.id) }, index * 70L) }
    }

    // region settings and quick controls
    private fun column(): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(4), dp(2), dp(4), dp(12))
    }

    private fun section(body: LinearLayout, title: String, trailing: View? = null) {
        val row = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL or Gravity.BOTTOM }
        row.addView(label(title, 13f, colors.secondary, bold = true).apply { setPadding(dp(6), 0, 0, dp(6)) },
            LinearLayout.LayoutParams(0, -2, 1f))
        trailing?.let { row.addView(it, LinearLayout.LayoutParams(-2, dp(MIN_TOUCH))) }
        body.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    }

    /** A rounded group of rows separated by hairlines. */
    private fun group(body: LinearLayout, rows: List<View>) {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = card(colors.card, CORNER)
            clipToOutline = true
        }
        rows.forEachIndexed { index, row ->
            if (index > 0) box.addView(View(context).apply { setBackgroundColor(colors.separator) },
                LinearLayout.LayoutParams(-1, 1).apply { leftMargin = dp(16) })
            box.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        body.addView(box, LinearLayout.LayoutParams(-1, -2))
    }

    /** Title and value on the left, a control or a chevron on the right; at least one touch target tall. */
    private fun settingRow(
        title: String,
        value: String? = null,
        glyph: Glyph? = null,
        glyphLevel: Float = 1f,
        control: View? = null,
        enabled: Boolean = true,
        action: (() -> Unit)? = null,
    ): View {
        val row = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(56)
            setPadding(dp(16), dp(6), dp(10), dp(6))
            alpha = if (enabled) 1f else .45f
        }
        if (glyph != null) row.addView(Tap(title, shape = dp(28), iconPx = dp(22), circle = false, action = {}).apply {
            this.glyph = glyph
            tint = colors.accent
            isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            setGlyphLevel(glyphLevel)
        }, LinearLayout.LayoutParams(dp(28), dp(28)).apply { rightMargin = dp(12) })
        val text = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        text.addView(label(title, 15f))
        if (!value.isNullOrEmpty()) text.addView(label(value, 12f, colors.secondary, lines = 2),
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
        row.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
        if (control != null) row.addView(control, LinearLayout.LayoutParams(-2, dp(MIN_TOUCH)).apply { leftMargin = dp(8) })
        else if (action != null) row.addView(Tap("", shape = dp(24), iconPx = dp(18), circle = false, action = {}).apply {
            this.glyph = Glyph.CHEVRON_RIGHT
            tint = colors.secondary
            isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(24), dp(24)))
        if (action != null && enabled) pressable(row, if (value.isNullOrEmpty()) title else "$title, $value", 0, action = action)
        return row
    }

    /** Header of a quick-control page, with a way back to the settings. */
    private fun subHeader(body: LinearLayout, title: String, trailing: View? = null) {
        val row = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(Tap(tr("uiBackToSettings"), shape = dp(40), iconPx = dp(22), action = { showPage("settings") }).apply {
            glyph = Glyph.BACK
            fill = colors.card
        }, LinearLayout.LayoutParams(dp(MIN_TOUCH), dp(MIN_TOUCH)))
        row.addView(label(title, 18f, bold = true).apply { setPadding(dp(8), 0, 0, 0) }, LinearLayout.LayoutParams(0, -2, 1f))
        trailing?.let { row.addView(it, LinearLayout.LayoutParams(-2, dp(MIN_TOUCH))) }
        body.addView(row, LinearLayout.LayoutParams(-1, dp(56)))
    }

    private fun loadingRow() = label(tr("uiLoading"), 13f, colors.secondary).apply {
        gravity = Gravity.CENTER
        setPadding(0, dp(18), 0, dp(18))
    }

    private fun settingsPage(area: Rect): View {
        val gap = dp(GAP)
        val body = column()
        val source = when (mode.lowercase()) {
            "" -> ""
            "driving" -> tr("uiConnectedFromDriving")
            "parking" -> tr("uiConnectedFromParking")
            else -> moe.n4tsu.dextop.InlineStrings.format(tr("uiConnectedFrom0"), mode)
        }
        body.addView(header(tr("uiSettings"), null),
            LinearLayout.LayoutParams(-1, dp(52)))

        val t = tray
        val network = when {
            t == null -> ""
            t.wifiConnected -> "Wi-Fi"
            t.networkGlyph == Glyph.ETHERNET -> "Ethernet"
            !t.networkConnected -> tr("uiOffline4f55ab8d")
            else -> t.cellularType ?: tr("uiMobile")
        }
        val volume = t?.let { if (it.muted) tr("uiMuted") else percentText(it.volume) } ?: ""
        val battery = t?.let { percentText(it.battery) + if (it.charging) tr("uiCharging3c4046de") else "" } ?: ""
        val unread = NotificationCenter.all().size
        val tiles = listOf(
            Triple(tr("uiNetwork"), network, if (t?.wifiConnected == true) Glyph.WIFI else Glyph.NETWORK) to "qs:network",
            Triple(tr("uiSound"), volume, Glyph.VOLUME) to "qs:sound",
            Triple(tr("uiBattery"), battery, if (t?.charging == true) Glyph.BATTERY_CHARGING else Glyph.BATTERY) to "qs:battery",
            Triple(tr("uiNotifications"), if (unread > 0) moe.n4tsu.dextop.InlineStrings.format(tr("ui0822452d9"), unread) else tr("uiNone"), Glyph.NOTIFICATIONS) to "qs:notifications",
        )
        section(body, tr("uiQuickControls"))
        // One card like the groups below: equal cells split by hairlines, icons as in the rows.
        val grid = LinearLayout(context).apply {
            background = card(colors.card, CORNER)
            clipToOutline = true
        }
        tiles.forEachIndexed { index, (info, kind) ->
            if (index > 0) grid.addView(View(context).apply { setBackgroundColor(colors.separator) },
                LinearLayout.LayoutParams(1, -1).apply { topMargin = dp(14); bottomMargin = dp(14) })
            val cell = LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), 0, dp(10), 0)
            }
            cell.addView(Tap(info.first, shape = dp(28), iconPx = dp(22), circle = false, action = {}).apply {
                glyph = info.third
                tint = colors.accent
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(28), dp(28)))
            val text = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
            text.addView(label(info.first, 15f, bold = true))
            if (info.second.isNotEmpty()) text.addView(label(info.second, 12f, colors.secondary),
                LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
            cell.addView(text, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(14) })
            pressable(cell, info.first + ", " + info.second, 0) { showPage(kind) }
            grid.addView(cell, LinearLayout.LayoutParams(0, dp(72), 1f))
        }
        body.addView(grid, LinearLayout.LayoutParams(-1, -2))
        body.addView(View(context), LinearLayout.LayoutParams(-1, dp(GAP)))
        group(body, listOf(
            settingRow(tr("uiPlayTutorial"), tr("uiTheBarAndGesturePractice"), Glyph.PLAY) { hidePage(); showTutorial() },
        ))

        section(body, tr("uiDisplay"))
        group(body, listOf(
            settingRow(tr("uiTheme"), glyph = Glyph.DARK_MODE, control = segmented(listOf(
                "dark" to tr("uiDark"), "light" to tr("uiLight"), "system" to tr("uiSystem9ece8154")),
                prefs.getString("theme", "system") ?: "system") { host.autoTheme(it) }),
            settingRow(tr("uiClock5896d0f3"), glyph = Glyph.SCHEDULE, control = segmented(listOf(
                "system" to tr("uiSystem9ece8154"), "12" to tr("ui12Hour"), "24" to tr("ui24Hour")),
                prefs.getString("clock", "system") ?: "system") {
                prefs.edit().putString("clock", it).apply()
                status.invalidate()
                showPage("settings")
            }),
            settingRow(tr("uiSidebarWidth"), glyph = Glyph.TILE, control = segmented(
                RAIL_WIDTHS.zip(listOf(tr("uiNarrow"), tr("uiStandard"), tr("uiWide"))).map { (w, name) -> "$w" to name },
                "$railWidth") {
                prefs.edit().putInt("rail_width", it.toInt()).apply()
                railSignature = ""
                host.relayoutAuto()
                showPage("settings")
            }),
        ))

        section(body, tr("uiScreen"))
        group(body, listOf(
            settingRow(tr("uiSplitAndZoom"), tr("uiRatioSwapAndPerAppZoom"),
                Glyph.MAXIMIZE) { showPage("display") },
            settingRow(tr("uiSpaceAroundApps"), tr("uiLeaveSpaceAtTheScreenEdgesAndRoundTheCornersTheDividerAlwaysStays"),
                Glyph.TILE, control = Toggle(appGaps, tr("uiSpaceAroundApps")) { on ->
                    prefs.edit().putBoolean("app_gaps", on).apply()
                    host.relayoutAuto()
                    refreshChrome()
                }),
            settingRow(tr("uiFullScreen"), tr("uiHideTheSidebarAndGiveAppsTheWholeScreen"),
                Glyph.MAXIMIZE, control = Toggle(fullscreen, tr("uiFullScreen")) { on ->
                    if (host.workspace.primary == null) {
                        fullscreen = on
                        prefs.edit().putBoolean("fullscreen", on).apply()
                    } else if (on) { hidePage(); setFullscreen(true) } else setFullscreen(false)
                }),
        ))

        section(body, tr("uiAbout"))
        group(body, listOf(
            settingRow(tr("uiConnectedFrom"), mode.ifEmpty { "—" }, Glyph.COMPUTER),
            settingRow("Dextop", moe.n4tsu.dextop.BuildConfig.VERSION_NAME, Glyph.INFO),
            settingRow(tr("uiDevicef42c98f9"), "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}", Glyph.COMPUTER),
        ))
        return pageFrame(body, scroll = true)
    }

    private fun networkPage(): View {
        val body = column()
        subHeader(body, tr("uiNetwork"))
        val toggles = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; addView(loadingRow()) }
        body.addView(toggles, LinearLayout.LayoutParams(-1, -2))
        val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val rescan = textButton(tr("uiScan")) {}
        section(body, tr("uiWiFiNetworks"), rescan)
        body.addView(list, LinearLayout.LayoutParams(-1, -2))
        section(body, "")
        group(body, listOf(settingRow(tr("uiAndroidNetworkSettings"), glyph = Glyph.SETTINGS) {
            host.autoOpenSettings(android.provider.Settings.ACTION_WIRELESS_SETTINGS)
        }))
        val controls = host.autoControls
        fun reloadSoon() = postDelayed({ if (page != null && pageKind == "qs:network") showPage("qs:network") }, 1_500L)
        fun change(work: () -> Unit) = host.autoLoad(body, work) { host.autoTrayChanged(); reloadSoon() }
        fun showNetworks(networks: List<PlasmaSystemControls.WifiNetwork>) {
            list.removeAllViews()
            val rows = networks.sortedWith(compareByDescending<PlasmaSystemControls.WifiNetwork> { it.connected }
                .thenByDescending { it.saved }.thenByDescending { it.level }).take(12).map { network ->
                val joinable = network.connected || network.saved || !network.secured
                val state = when {
                    network.connected -> tr("uiConnected5ae17715")
                    network.saved -> tr("uiSaved")
                    network.secured -> tr("uiEnterThePasswordOnThePhone")
                    else -> tr("uiOpen52ad6e32")
                }
                settingRow(network.ssid, state, Glyph.WIFI, network.level, enabled = joinable) {
                    if (!network.connected) change { controls.connectWifi(network, null) }
                }
            }
            if (rows.isEmpty()) list.addView(label(tr("uiNoNetworksFound444b9cb5"), 13f, colors.secondary).apply {
                gravity = Gravity.CENTER; setPadding(0, dp(14), 0, dp(14))
            }) else group(list, rows)
        }
        list.addView(loadingRow())
        rescan.setOnClickListener {
            list.removeAllViews(); list.addView(loadingRow())
            host.autoLoad(body, { controls.scanWifi(true) }, ::showNetworks)
        }
        host.autoLoad(body, { Triple(controls.networkStatus(), controls.wifiConnection(), controls.scanWifi(false)) }) { (net, wifi, networks) ->
            toggles.removeAllViews()
            group(toggles, listOf(
                settingRow("Wi-Fi", wifi?.ssid ?: if (net.wifiEnabled) tr("uiNotConnected") else tr("uiOffb5dc78ef"),
                    if (net.wifiEnabled) Glyph.WIFI else Glyph.WIFI_OFF, net.wifiLevel ?: 0f,
                    control = Toggle(net.wifiEnabled, "Wi-Fi") { on -> change { controls.setWifiEnabled(on) } }),
                settingRow(tr("uiMobileData"), net.carrierName ?: tray?.cellularType,
                    Glyph.CELLULAR, net.cellularLevel ?: 0f,
                    control = Toggle(net.mobileDataEnabled, tr("uiMobileData")) { on -> change { controls.setMobileData(on) } }),
                settingRow(tr("uiAirplaneMode"), glyph = Glyph.AIRPLANE,
                    control = Toggle(net.airplaneMode, tr("uiAirplaneMode")) { on -> change { controls.setAirplaneMode(on) } }),
                settingRow("Bluetooth", glyph = if (net.bluetoothEnabled) Glyph.BLUETOOTH else Glyph.BLUETOOTH_OFF,
                    control = Toggle(net.bluetoothEnabled, "Bluetooth") { on -> change { controls.setBluetooth(on) } }),
            ))
            showNetworks(networks)
        }
        return pageFrame(body, scroll = true)
    }

    /** Which controllers Steam (Linux) takes; the rest stay with Android and Android Auto. */
    private fun controllersPage(): View {
        val body = column()
        subHeader(body, tr("uiControllers"))
        val pads = host.autoControllers().orEmpty()
        if (pads.isEmpty()) {
            body.addView(label(tr("uiNoControllersConnected"), 15f, colors.secondary).apply {
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-1, dp(160)))
            return pageFrame(body, scroll = true)
        }
        section(body, tr("uiControllersForLinuxSteam"))
        group(body, pads.map { pad ->
            settingRow(pad.name, if (pad.linux) tr("uiUsedBySteamNotSentToAndroid")
                else tr("uiUsedByAndroid"), Glyph.GAMEPAD,
                control = Toggle(pad.linux, pad.name) { on ->
                    host.setAutoControllerForLinux(pad, on)
                    showPage("qs:controllers")
                })
        })
        body.addView(label(tr("uiAChangeAppliesWhenTheControllerReconnectsOrSteamDeckModeOpensAgain"), 12f, colors.secondary, lines = 3).apply {
            setPadding(dp(4), dp(10), dp(4), 0)
        })
        return pageFrame(body, scroll = true)
    }

    private val controllerWatcher = object : android.hardware.input.InputManager.InputDeviceListener {
        private fun reload() {
            if (page != null && (pageKind == "qs:controllers" || pageKind == "settings")) showPage(pageKind)
        }
        override fun onInputDeviceAdded(deviceId: Int) = reload()
        override fun onInputDeviceRemoved(deviceId: Int) = reload()
        override fun onInputDeviceChanged(deviceId: Int) = Unit
    }

    private fun soundPage(): View {
        val body = column()
        subHeader(body, tr("uiSound"))
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; addView(loadingRow()) }
        body.addView(content, LinearLayout.LayoutParams(-1, -2))
        val controls = host.autoControls
        val names = mapOf(
            AudioManager.STREAM_MUSIC to (tr("uiMedia") to Glyph.MUSIC),
            AudioManager.STREAM_RING to (tr("uiRingtone") to Glyph.RINGTONE),
            AudioManager.STREAM_NOTIFICATION to (tr("uiNotifications") to Glyph.NOTIFICATIONS),
            AudioManager.STREAM_ALARM to (tr("uiAlarm") to Glyph.ALARM),
        )
        host.autoLoad(body, { controls.streams.map(controls::streamVolume) to controls.mediaOutput()?.productName?.toString() }) { (streams, output) ->
            content.removeAllViews()
            group(content, streams.mapNotNull { volume ->
                val (name, glyph) = names[volume.stream] ?: return@mapNotNull null
                volumeRow(name, glyph, volume)
            })
            section(content, "")
            group(content, listOf(
                settingRow(tr("uiOutput"), output ?: tr("uiThisPhone"), Glyph.SPEAKER),
                settingRow(tr("uiAndroidSoundSettings"), glyph = Glyph.SETTINGS) {
                    host.autoOpenSettings(android.provider.Settings.ACTION_SOUND_SETTINGS)
                },
            ))
        }
        return pageFrame(body, scroll = true)
    }

    /** One stream: name and level above, then − slider + so it works without dragging too. */
    private fun volumeRow(name: String, glyph: Glyph, volume: PlasmaSystemControls.StreamVolume): View {
        val controls = host.autoControls
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(10), dp(8))
            alpha = if (volume.adjustable) 1f else .45f
        }
        val percent = label(if (volume.muted) tr("uiMuted") else percentText(volume.level), 13f, colors.secondary)
        val top = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(Tap(name, shape = dp(28), iconPx = dp(22), circle = false, action = {}).apply {
            this.glyph = glyph; tint = colors.accent; isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(28), dp(28)).apply { rightMargin = dp(12) })
        top.addView(label(name, 15f), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(percent)
        box.addView(top)
        val slider = Slider(if (volume.muted) 0f else volume.level, name) { level, final ->
            percent.text = percentText(level)
            if (final) host.autoLoad(box, { controls.setStreamVolume(volume.stream, level) }) { host.autoTrayChanged() }
        }
        fun step(by: Float) {
            slider.level = slider.level + by
            percent.text = percentText(slider.level)
            host.autoLoad(box, { controls.setStreamVolume(volume.stream, slider.level) }) { host.autoTrayChanged() }
        }
        val line = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        line.addView(Tap(moe.n4tsu.dextop.InlineStrings.format(tr("uiLower0"), name), shape = dp(40), iconPx = dp(20), action = { step(-1f / 15f) }).apply {
            text = "−"; fill = colors.raised
        }, LinearLayout.LayoutParams(dp(MIN_TOUCH), dp(MIN_TOUCH)))
        line.addView(slider, LinearLayout.LayoutParams(0, dp(MIN_TOUCH), 1f))
        line.addView(Tap(moe.n4tsu.dextop.InlineStrings.format(tr("uiRaise0"), name), shape = dp(40), iconPx = dp(20), action = { step(1f / 15f) }).apply {
            text = "+"; fill = colors.raised
        }, LinearLayout.LayoutParams(dp(MIN_TOUCH), dp(MIN_TOUCH)))
        box.addView(line, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        if (!volume.adjustable) box.isEnabled = false
        return box
    }

    private fun batteryPage(): View {
        val body = column()
        subHeader(body, tr("uiBattery"))
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; addView(loadingRow()) }
        body.addView(content, LinearLayout.LayoutParams(-1, -2))
        val controls = host.autoControls
        host.autoLoad(body, { controls.powerStatus() }) { power ->
            content.removeAllViews()
            val color = when {
                power.charging -> BATTERY_CHARGING
                power.level <= .15f -> BATTERY_LOW
                power.batterySaver -> BATTERY_SAVER
                else -> colors.text
            }
            val hero = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = card(colors.card, CORNER)
                setPadding(dp(18), dp(14), dp(18), dp(14))
            }
            hero.addView(label(percentText(power.level), 40f, color, bold = true))
            val state = when {
                power.full -> tr("uiFullyCharged")
                power.charging -> tr("uiChargingc0afe1c0") + when (power.source) {
                    PlasmaSystemControls.PowerSource.AC -> tr("uiAC")
                    PlasmaSystemControls.PowerSource.USB -> tr("uiUSB")
                    PlasmaSystemControls.PowerSource.WIRELESS -> tr("uiWireless")
                    else -> ""
                }
                else -> tr("uiOnBattery")
            }
            hero.addView(label(state, 14f, colors.secondary), LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
            val bar = LevelBar().apply { level = power.level; fillColor = color }
            hero.addView(bar, LinearLayout.LayoutParams(-1, dp(18)).apply { topMargin = dp(10) })
            content.addView(hero, LinearLayout.LayoutParams(-1, -2))
            val rows = mutableListOf<View>()
            power.chargeTimeRemainingMs?.takeIf { power.charging && it > 0 }?.let { ms ->
                val minutes = (ms / 60_000L).toInt()
                rows += settingRow(tr("uiUntilFull"),
                    if (minutes >= 60) moe.n4tsu.dextop.InlineStrings.format(tr("ui0H1Min"), minutes / 60, minutes % 60) else moe.n4tsu.dextop.InlineStrings.format(tr("ui0Min"), minutes),
                    Glyph.SCHEDULE)
            }
            power.temperatureCelsius?.let { rows += settingRow(tr("uiTemperature"), "%.1f °C".format(it), Glyph.THERMOMETER) }
            rows += settingRow(tr("uiBatterySaver1ab7b204"), tr("uiTheBatteryRingTurnsYellowWhileOn"),
                Glyph.BATTERY_SAVER, control = Toggle(power.batterySaver, tr("uiBatterySaver1ab7b204")) { on ->
                    host.autoLoad(body, { controls.setBatterySaver(on) }) {
                        host.autoTrayChanged()
                        postDelayed({ if (page != null && pageKind == "qs:battery") showPage("qs:battery") }, 800L)
                    }
                })
            rows += settingRow(tr("uiAndroidBatterySettings"), glyph = Glyph.SETTINGS) {
                host.autoOpenSettings(android.content.Intent.ACTION_POWER_USAGE_SUMMARY)
            }
            section(content, "")
            group(content, rows)
        }
        return pageFrame(body, scroll = true)
    }

    private fun notificationsPage(): View {
        val body = column()
        val items = NotificationCenter.all()
        val clearable = items.filter { it.clearable }
        subHeader(body, tr("uiNotifications"), if (clearable.isEmpty()) null
            else textButton(tr("uiClearAll")) { clearable.forEach(host::autoDismissNotification) })
        if (items.isEmpty()) {
            body.addView(label(tr("uiNoNotifications"), 15f, colors.secondary).apply {
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-1, dp(160)))
            return pageFrame(body, scroll = true)
        }
        for (item in items.take(30)) {
            val entry = LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = card(colors.card, CORNER)
                setPadding(dp(14), dp(10), dp(4), dp(10))
            }
            entry.addView(Tap(item.app, shape = dp(36), iconPx = dp(34), circle = false, action = {}).apply {
                drawable = item.icon?.let(::copyIcon)
                if (drawable == null) glyph = Glyph.NOTIFICATIONS
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(36)).apply { rightMargin = dp(12) })
            val text = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
            val time = android.text.format.DateUtils.getRelativeTimeSpanString(item.time).toString()
            text.addView(label("${item.app} · $time", 12f, colors.secondary))
            if (item.title.isNotEmpty()) text.addView(label(item.title, 15f, bold = true), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })
            if (item.text.isNotEmpty()) text.addView(label(item.text, 13f, colors.secondary, lines = 2), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })
            entry.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
            if (item.clearable) entry.addView(Tap(tr("uiDismiss"), shape = dp(36), iconPx = dp(18),
                action = { host.autoDismissNotification(item) }).apply { glyph = Glyph.CLOSE },
                LinearLayout.LayoutParams(dp(TOUCH), dp(TOUCH)))
            pressable(entry, listOf(item.app, item.title, item.text).filter { it.isNotEmpty() }.joinToString(", "), CORNER) {
                host.autoOpenNotification(item)
            }
            body.addView(entry, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(GAP) })
        }
        return pageFrame(body, scroll = true)
    }
    // endregion

    /** Screen controls as one sheet of large buttons: split, zoom of the active app, full screen. */
    private fun displaySheet(area: Rect, landscape: Boolean): View {
        val ws = host.workspace
        val gap = dp(GAP)
        val scrim = FrameLayout(context).apply {
            setBackgroundColor(colors.scrim)
            isClickable = true
            setOnClickListener { hidePage() }
        }
        val sheet = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = card(colors.card, 20)
            setPadding(dp(14), dp(8), dp(14), dp(14))
            isClickable = true
        }
        sheet.addView(header(tr("uiScreen"), Tap(tr("uiClose"), shape = dp(36), iconPx = dp(20),
            action = { hidePage() }).apply { glyph = Glyph.CLOSE; fill = colors.raised }),
            LinearLayout.LayoutParams(-1, dp(MIN_TOUCH)))

        fun caption(text: String) = label(text, 12f, colors.secondary, bold = true).apply { setPadding(dp(4), 0, 0, 0) }
        /** A text button that never truncates: it shrinks its text before it would. */
        fun chip(title: String, color: Int = colors.text, glyph: Glyph? = null, size: Float = 15f, filled: Boolean = true, action: () -> Unit): View =
            LinearLayout(context).apply {
                gravity = Gravity.CENTER
                if (filled) background = card(colors.raised, 24)
                setPadding(dp(10), 0, dp(10), 0)
                if (glyph != null) addView(Tap(title, shape = dp(22), iconPx = dp(20), circle = false, action = {}).apply {
                    this.glyph = glyph
                    tint = colors.accent
                    isClickable = false
                    importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
                }, LinearLayout.LayoutParams(dp(22), dp(22)).apply { rightMargin = dp(8) })
                addView(label(title, size, color, bold = true).apply {
                    gravity = Gravity.CENTER_VERTICAL
                }, LinearLayout.LayoutParams(-2, -1))
                pressable(this, title, 24, action = action)
            }
        fun row(vararg items: View, height: Int = dp(TOUCH), weights: FloatArray? = null) = LinearLayout(context).apply {
            items.forEachIndexed { index, item ->
                addView(item, LinearLayout.LayoutParams(0, height, weights?.get(index) ?: 1f).apply { if (index > 0) leftMargin = gap })
            }
        }
        fun section(title: String, top: Int = dp(14)) = caption(title).also {
            sheet.addView(it, LinearLayout.LayoutParams(-1, -2).apply { topMargin = top; bottomMargin = dp(6) })
        }

        // Layout: one or two apps, and full screen beside it.
        section(tr("uiLayout"), top = dp(4))
        val split = segmented(listOf("single" to tr("uiOneApp"), "split" to tr("uiTwoApps")),
            if (ws.split) "split" else "single", fill = true) {
            if (it == "single") { host.singleAuto(ws.focusedPane); hidePage() } else host.splitAuto()
        }
        if (ws.primary != null) {
            sheet.addView(row(split, chip(tr("uiFullScreen"), glyph = Glyph.MAXIMIZE) { hidePage(); setFullscreen(true) },
                weights = floatArrayOf(2f, 1f)), LinearLayout.LayoutParams(-1, -2))
        } else sheet.addView(split, LinearLayout.LayoutParams(-1, dp(TOUCH)))
        if (ws.split) {
            val ratio = when {
                abs(ws.ratio - .33f) < .05f -> "1:2"
                abs(ws.ratio - .5f) < .05f -> "1:1"
                abs(ws.ratio - .67f) < .05f -> "2:1"
                else -> ""
            }
            sheet.addView(segmented(listOf("1:2" to "1 : 2", "1:1" to "1 : 1", "2:1" to "2 : 1"), ratio, fill = true) {
                host.resizeAuto(when (it) { "1:2" -> .33f; "2:1" -> .67f; else -> .5f }, true)
                showPage("display")
            }, LinearLayout.LayoutParams(-1, dp(TOUCH)).apply { topMargin = gap })
            sheet.addView(row(
                chip(tr("uiSwapa19300a9"), colors.secondary, Glyph.REFRESH, 14f, filled = false) { host.swapAuto(); hidePage() },
                chip(moe.n4tsu.dextop.InlineStrings.format(tr("uiChange0"), paneName(0, landscape)), colors.secondary, Glyph.APPS, 14f, filled = false) { showPage("apps", 0) },
                chip(moe.n4tsu.dextop.InlineStrings.format(tr("uiChange0"), paneName(1, landscape)), colors.secondary, Glyph.APPS, 14f, filled = false) { showPage("apps", 1) },
                height = dp(MIN_TOUCH),
            ), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        }

        // Zoom of the active app: a stepper, so every value is readable.
        val active = host.tasks().firstOrNull { it.id == ws.active() }
        val scale = host.autoScale()
        if (active != null && scale != null) {
            val steps = listOf(.75f, .9f, 1f, 1.15f, 1.3f, 1.5f)
            val index = steps.indices.minByOrNull { abs(steps[it] - scale) } ?: 2
            fun step(to: Int) {
                if (to !in steps.indices || to == index) return
                host.setAutoScale(steps[to])
                showPage("display")
            }
            fun round(text: String, enabled: Boolean, to: Int) = label(text, 22f, if (enabled) colors.text else colors.secondary, bold = true).apply {
                gravity = Gravity.CENTER
                background = card(colors.raised, 24)
                pressable(this, text, 24) { step(to) }
            }
            val zoom = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
            zoom.addView(caption(moe.n4tsu.dextop.InlineStrings.format(tr("uiZoom0"), active.label)),
                LinearLayout.LayoutParams(0, -2, 1f))
            if (index != 2) zoom.addView(textButton(tr("uiReset")) { step(2) }, LinearLayout.LayoutParams(-2, dp(MIN_TOUCH)))
            zoom.addView(round("−", index > 0, index - 1), LinearLayout.LayoutParams(dp(MIN_TOUCH), dp(MIN_TOUCH)))
            zoom.addView(label("${(steps[index] * 100).roundToInt()}%", 17f, bold = true).apply { gravity = Gravity.CENTER },
                LinearLayout.LayoutParams(dp(72), -2))
            zoom.addView(round("+", index < steps.lastIndex, index + 1), LinearLayout.LayoutParams(dp(MIN_TOUCH), dp(MIN_TOUCH)))
            sheet.addView(zoom, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
        }

        // Running apps: both close actions side by side.
        val all = host.tasks()
        val hidden = all.filterNot { ws.visible(it.id) }
        if (all.isNotEmpty()) {
            sheet.addView(View(context).apply { setBackgroundColor(colors.raised) },
                LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(14); bottomMargin = dp(6) })
            // Closing everything takes a second press, so a stray touch while driving cannot do it.
            var armed = false
            lateinit var closeAll: View
            closeAll = chip(tr("uiCloseAllApps"), BATTERY_LOW, size = 14f, filled = false) {
                val title = (closeAll as ViewGroup).getChildAt(0) as TextView
                if (!armed) {
                    armed = true
                    swapText(title, tr("uiPressAgainToClose"))
                    postDelayed({
                        if (armed && closeAll.isAttachedToWindow) {
                            armed = false
                            swapText(title, tr("uiCloseAllApps"))
                        }
                    }, 3_000L)
                } else {
                    armed = false
                    hidePage()
                    closeAllApps()
                }
            }
            val items = buildList {
                if (hidden.isNotEmpty()) add(chip(tr("uiCloseHidden"), colors.secondary, size = 14f, filled = false) { closeAllApps(hidden); hidePage() })
                add(closeAll)
            }
            sheet.addView(row(*items.toTypedArray(), height = dp(MIN_TOUCH)), LinearLayout.LayoutParams(-1, -2))
        }

        val sheetWidth = minOf(area.width() - gap * 2, dp(560))
        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            addView(sheet)
        }
        scrim.addView(scroll, LayoutParams(sheetWidth, -2, Gravity.CENTER))
        return scrim
    }
    // endregion

    // region application bubble
    private var bubble: View? = null
    private var bubbleTask: Int? = null

    private fun dismissBubble(animated: Boolean = true) {
        val view = bubble ?: return
        bubble = null
        bubbleTask = null
        if (!animated) { removeView(view); return }
        view.setOnTouchListener { _, _ -> true }
        val group = view as ViewGroup
        for (index in 0 until group.childCount) {
            group.getChildAt(index).animate().alpha(0f).scaleX(.9f).scaleY(.9f).setStartDelay(0L)
                .setDuration(TRANSITION_MS * 2 / 3).setInterpolator(EXIT).start()
        }
        postDelayed({ removeView(view) }, TRANSITION_MS * 2 / 3)
    }

    /** A speech bubble beside an on-screen application's rail icon with what can be done to it. */
    private fun showAppBubble(task: AutoTask, anchor: View) {
        dismissBubble(animated = false)
        val ws = host.workspace
        val g = geometry()
        val at = Rect(0, 0, anchor.width, anchor.height)
        offsetDescendantRectToMyCoords(anchor, at)
        // Tapping an application on screen also gives it the focus.
        if (ws.active() != task.id) host.selectAuto(task.id)

        val catcher = FrameLayout(context).apply {
            isClickable = true
            setOnClickListener { dismissBubble() }
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = card(colors.card, 18)
            elevation = dpf(12f)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            isClickable = true
        }
        val head = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(8), dp(8))
        }
        head.addView(Tap(task.label, shape = dp(32), iconPx = dp(30), circle = false, action = {}).apply {
            drawable = task.icon?.let(::copyIcon)
            if (drawable == null) glyph = Glyph.WINDOW
            isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(32), dp(32)))
        head.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
            addView(label(task.label, 15f, bold = true))
            addView(label(tr("uiOnScreen"), 12f, colors.secondary), LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(2) })
        }, LinearLayout.LayoutParams(0, -2, 1f))
        panel.addView(head, LinearLayout.LayoutParams(-1, -2))
        panel.addView(View(context).apply { setBackgroundColor(colors.separator) },
            LinearLayout.LayoutParams(-1, maxOf(1, dp(1))).apply { bottomMargin = dp(4) })

        fun item(title: String, glyph: Glyph, color: Int = colors.text, action: () -> Unit) {
            val row = LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), 0, dp(12), 0)
            }
            row.addView(Tap(title, shape = dp(24), iconPx = dp(22), circle = false, action = {}).apply {
                this.glyph = glyph
                tint = color
                isClickable = false
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(24), dp(24)))
            row.addView(label(title, 15f, color), LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(12) })
            pressable(row, title, 12) { action() }
            panel.addView(row, LinearLayout.LayoutParams(-1, dp(TOUCH)))
        }
        val packageName = task.packageName?.takeIf { name -> host.applications().any { it.packageName == name } }
        if (packageName != null) {
            val pinned = packageName in favorites()
            item(if (pinned) tr("uiUnpinFromHome") else tr("uiPinToHome"),
                if (pinned) Glyph.CLOSE else Glyph.PIN) {
                toggleFavorite(packageName, refresh = false)
                dismissBubble()
            }
        }
        val pane = when (task.id) { ws.primary -> 0; ws.secondary -> 1; else -> null }
        if (ws.split && pane != null) item(tr("uiShowOnlyThisApp"), Glyph.MAXIMIZE) {
            dismissBubble()
            host.singleAuto(pane)
        }
        // Full screen hides only the rail, so a split stays as it is.
        if (!immersive) item(tr("uiFullScreen"), Glyph.MAXIMIZE) {
            dismissBubble()
            setFullscreen(true)
        }
        item(tr("uiQuitApp"), Glyph.CLOSE, BATTERY_LOW) {
            dismissBubble()
            host.closeAuto(task.id)
        }

        val width = dp(250)
        panel.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        val height = panel.measuredHeight
        val gap = dp(12)
        val margin = dp(INSET)
        val v = g.viewport
        val box: Rect
        val tip: android.graphics.PointF
        if (g.landscape) {
            val left = g.rail.right + gap
            val top = (at.centerY() - height / 2).coerceIn(v.top + margin, (v.bottom - margin - height).coerceAtLeast(v.top + margin))
            box = Rect(left, top, left + width, top + height)
            tip = android.graphics.PointF(left.toFloat(), at.exactCenterY())
        } else {
            val bottom = g.rail.top - gap
            val left = (at.centerX() - width / 2).coerceIn(v.left + margin, (v.right - margin - width).coerceAtLeast(v.left + margin))
            box = Rect(left, bottom - height, left + width, bottom)
            tip = android.graphics.PointF(at.exactCenterX(), bottom.toFloat())
        }
        // The bubble's tail: a turned square half hidden under the card, pointing at the icon.
        val tail = View(context).apply {
            background = card(colors.card, 3)
            rotation = 45f
            elevation = dpf(12f)
        }
        val tailSize = dp(16)
        catcher.addView(tail, LayoutParams(tailSize, tailSize).apply {
            gravity = Gravity.TOP or Gravity.START
            leftMargin = (tip.x - tailSize / 2f).roundToInt()
            topMargin = (tip.y - tailSize / 2f).roundToInt()
        })
        catcher.addView(panel, LayoutParams(width, height).apply {
            gravity = Gravity.TOP or Gravity.START
            leftMargin = box.left
            topMargin = box.top
        })
        addView(catcher, LayoutParams(-1, -1))
        bubble = catcher
        bubbleTask = task.id

        // It grows out of the icon, then its items follow one by one.
        panel.pivotX = tip.x - box.left
        panel.pivotY = tip.y - box.top
        panel.alpha = 0f; panel.scaleX = .6f; panel.scaleY = .6f
        panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(TRANSITION_MS + 80).setInterpolator(ENTER).start()
        tail.alpha = 0f
        tail.animate().alpha(1f).setStartDelay(TRANSITION_MS / 3).setDuration(TRANSITION_MS).start()
        for (index in 1 until panel.childCount) {
            val child = panel.getChildAt(index)
            child.alpha = 0f
            child.translationX = if (g.landscape) -dpf(8f) else 0f
            child.translationY = if (g.landscape) 0f else dpf(8f)
            child.animate().alpha(1f).translationX(0f).translationY(0f).setStartDelay(60L + index * 30L)
                .setDuration(TRANSITION_MS).setInterpolator(ENTER).start()
        }
        catcher.bringToFront()
    }
    // endregion

    // region applications
    private fun favorites() = prefs.getStringSet("favorites", emptySet()).orEmpty().toSet()

    private fun toggleFavorite(packageName: String, refresh: Boolean = true) {
        val next = favorites().toMutableSet()
        if (!next.add(packageName)) next.remove(packageName)
        prefs.edit().putStringSet("favorites", next).apply()
        if (refresh) showPage(pageKind, pickingPane)
    }

    private fun showApps(filter: String) {
        this.filter = filter
        showPage("apps")
    }

    /** Applications opened here, latest first; they fill the home grid after the favourites. */
    private fun recent() = prefs.getString("recent", "").orEmpty().split('\n').filter { it.isNotEmpty() }

    private fun open(packageName: String, pane: Int?) {
        prefs.edit().putString("recent", (listOf(packageName) + recent().filter { it != packageName })
            .take(RECENT_APPS).joinToString("\n")).apply()
        host.launchAuto(packageName, pane)
        hidePage()
    }

    private fun isMaps(app: PlasmaApp) = app.category == ApplicationInfo.CATEGORY_MAPS ||
        app.packageName.contains("maps", true) || app.packageName.contains("navi", true) ||
        app.packageName == "com.waze"

    private fun isMusic(app: PlasmaApp) = app.category == ApplicationInfo.CATEGORY_AUDIO ||
        app.packageName in setOf("com.spotify.music", "com.google.android.apps.youtube.music",
            "com.amazon.mp3", "com.apple.android.music", "jp.linecorp.linemusic.android")

    /** A favourite wins, then a well-known app, so the shortcut opens one app without a list. */
    private fun resolve(candidates: List<PlasmaApp>, preferred: List<String>): PlasmaApp? {
        val favorites = favorites()
        return candidates.firstOrNull { it.packageName in favorites }
            ?: preferred.firstNotNullOfOrNull { name -> candidates.firstOrNull { it.packageName == name } }
            ?: candidates.minByOrNull { it.label.lowercase() }
    }

    private fun resolveMaps() = resolve(host.applications().filter(::isMaps), MAPS_APPS)

    private fun resolveMusic(): PlasmaApp? {
        val apps = host.applications()
        media?.packageName?.let { name -> apps.firstOrNull { it.packageName == name }?.let { return it } }
        return resolve(apps.filter(::isMusic), MUSIC_APPS)
    }
    // endregion

    // region building blocks
    private fun copyIcon(icon: Drawable): Drawable = (icon.constantState?.newDrawable() ?: icon).mutate()

    private fun card(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun pressable(view: View, description: String, radius: Int, long: (() -> Unit)? = null, action: () -> Unit) {
        view.isClickable = true
        view.isFocusable = true
        view.contentDescription = description
        view.foreground = RippleDrawable(ColorStateList.valueOf(colors.pressed), null, card(Color.WHITE, radius))
        view.setOnClickListener { action() }
        if (long != null) view.setOnLongClickListener { long(); true }
        pressMotion(view, .97f)
    }

    /** A pressed control sinks a little and springs back when it is let go. */
    private fun pressMotion(view: View, depth: Float) {
        fun scale(to: Float, ms: Long, curve: android.animation.TimeInterpolator) = android.animation.AnimatorSet().apply {
            playTogether(android.animation.ObjectAnimator.ofFloat(view, View.SCALE_X, to),
                android.animation.ObjectAnimator.ofFloat(view, View.SCALE_Y, to))
            duration = ms
            interpolator = curve
        }
        view.stateListAnimator = android.animation.StateListAnimator().apply {
            addState(intArrayOf(android.R.attr.state_pressed), scale(depth, 90L, PlasmaTheme.outCubic))
            addState(intArrayOf(), scale(1f, TRANSITION_MS + 60, SPRING))
        }
    }

    private fun label(value: CharSequence, size: Float, color: Int = colors.text, bold: Boolean = false, lines: Int = 1) =
        TextView(context).apply {
            text = value
            setTextSize(TypedValue.COMPLEX_UNIT_PX, size * unit)
            setTextColor(color)
            typeface = if (bold) Typeface.create("sans-serif-medium", Typeface.NORMAL) else Typeface.DEFAULT
            maxLines = lines
            ellipsize = TextUtils.TruncateAt.END
            includeFontPadding = false
        }

    private fun textButton(title: String, action: () -> Unit) = label(title, 14f, colors.accent, bold = true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(14), 0, dp(14), 0)
        minWidth = dp(MIN_TOUCH)
        pressable(this, title, 12, action = action)
    }

    private fun appCell(
        app: PlasmaApp,
        iconSize: Int,
        textSize: Float,
        favorite: Boolean = false,
        long: (() -> Unit)? = null,
        action: () -> Unit,
    ): View {
        val cell = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(4), dp(2), dp(4))
        }
        val icon = Tap(app.label, shape = dp(iconSize), iconPx = dp(iconSize), circle = false, action = {}).apply {
            drawable = copyIcon(app.icon)
            star = favorite
            isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        cell.addView(icon, LinearLayout.LayoutParams(dp(iconSize + 20), dp(iconSize)))
        cell.addView(label(app.label, textSize).apply { gravity = Gravity.CENTER },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })
        val description = if (long == null) app.label
            else app.label + if (favorite) tr("uiLongPressToRemoveFromFavorites")
                else tr("uiLongPressToAddToFavorites")
        pressable(cell, description, 14, long, action)
        return cell
    }

    /** Pill-shaped options; each option keeps a full-height touch target. */
    private fun segmented(options: List<Pair<String, String>>, selected: String, fill: Boolean = false, choose: (String) -> Unit): LinearLayout =
        Segmented(options, selected, fill, choose)

    /** The highlight slides to the chosen option, and the choice is applied once it arrives. */
    private inner class Segmented(
        options: List<Pair<String, String>>,
        selected: String,
        fill: Boolean,
        private val choose: (String) -> Unit,
    ) : LinearLayout(context) {
        private val chips = ArrayList<TextView>()
        private var from = -1
        private var to = options.indexOfFirst { it.first == selected }
        private var progress = 1f
        private var moving = false
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val box = RectF()

        init {
            setWillNotDraw(false)
            gravity = Gravity.CENTER_VERTICAL
            background = card(colors.raised, 24)
            val pad = dp(3)
            setPadding(pad, pad, pad, pad)
            options.forEachIndexed { index, (key, title) ->
                val on = index == to
                val chip = label(title, 13f, if (on) colors.onAccent else colors.text, bold = on).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(14), 0, dp(14), 0)
                    minWidth = dp(MIN_TOUCH)
                }
                pressable(chip, title, 21) { if (index != to && !moving) select(index, key) }
                chips += chip
                addView(chip, if (fill) LayoutParams(0, -1, 1f) else LayoutParams(-2, -1))
            }
        }

        private fun select(index: Int, key: String) {
            moving = true
            from = to
            to = index
            android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                duration = TRANSITION_MS
                interpolator = ENTER
                addUpdateListener {
                    progress = it.animatedValue as Float
                    chips.getOrNull(from)?.setTextColor(blend(colors.onAccent, colors.text, progress))
                    chips.getOrNull(to)?.setTextColor(blend(colors.text, colors.onAccent, progress))
                    invalidate()
                }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        moving = false
                        choose(key)
                    }
                })
                start()
            }
        }

        override fun dispatchDraw(canvas: Canvas) {
            val target = chips.getOrNull(to)
            if (target != null) {
                val start = chips.getOrNull(from)
                val p = if (start == null) 1f else progress
                fun lerp(a: Int, b: Int) = a + (b - a) * p
                box.set(lerp(start?.left ?: target.left, target.left), lerp(start?.top ?: target.top, target.top),
                    lerp(start?.right ?: target.right, target.right), lerp(start?.bottom ?: target.bottom, target.bottom))
                paint.color = colors.accent
                val r = dpf(21f).coerceAtMost(box.height() / 2f)
                canvas.drawRoundRect(box, r, r, paint)
            }
            super.dispatchDraw(canvas)
        }
    }

    /** Draws a round or rounded shape smaller than its bounds; the bounds are the hit target. */
    private inner class Tap(
        description: String,
        var shape: Int,
        var iconPx: Int,
        private val circle: Boolean = true,
        action: () -> Unit,
        long: (() -> Unit)? = null,
    ) : View(context) {
        var glyph: Glyph? = null
            set(value) { field = value; invalidate() }
        var drawable: Drawable? = null
        var text: String? = null
        var fill = 0
        var tint = colors.text
        var dot = false
        var star = false
        /** How much of [fill] is drawn; animated by [fadeFillIn]. */
        private var fillLevel = 1f
        private var glyphLevel = 1f
        fun setGlyphLevel(level: Float) { glyphLevel = level.coerceIn(0f, 1f); invalidate() }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        private val rect = RectF()

        init {
            isClickable = true
            isFocusable = true
            contentDescription = description
            setOnClickListener { action() }
            if (long != null) setOnLongClickListener { long(); true }
            pressMotion(this, .9f)
        }

        fun fadeFillIn() {
            android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                duration = TRANSITION_MS + 60
                interpolator = ENTER
                addUpdateListener { fillLevel = it.animatedValue as Float; invalidate() }
                start()
            }
        }

        override fun drawableStateChanged() {
            super.drawableStateChanged()
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            val cx = width / 2f
            val cy = height / 2f
            val half = minOf(shape.toFloat(), width.toFloat(), height.toFloat()) / 2f
            val radius = if (circle) half else dpf(12f).coerceAtMost(half)
            rect.set(cx - half, cy - half, cx + half, cy + half)
            if (fill != 0 && fillLevel > 0f) {
                paint.color = fill
                paint.alpha = (Color.alpha(fill) * fillLevel).roundToInt()
                if (fillLevel < 1f) {
                    // The highlight grows out from the icon as it fades in.
                    val grow = .7f + .3f * fillLevel
                    canvas.save()
                    canvas.scale(grow, grow, cx, cy)
                    canvas.drawRoundRect(rect, radius, radius, paint)
                    canvas.restore()
                } else canvas.drawRoundRect(rect, radius, radius, paint)
            }
            if (isPressed && isClickable) {
                paint.color = colors.pressed
                canvas.drawRoundRect(rect, radius, radius, paint)
            }
            val s = iconPx / 2f
            val icon = glyph?.let { GlyphDrawable(it, tint).apply { level01 = glyphLevel } } ?: drawable
            if (icon != null) {
                icon.setBounds((cx - s).roundToInt(), (cy - s).roundToInt(), (cx + s).roundToInt(), (cy + s).roundToInt())
                icon.draw(canvas)
            } else text?.let {
                textPaint.color = tint
                textPaint.textSize = iconPx.toFloat()
                canvas.drawText(it, cx, cy - (textPaint.ascent() + textPaint.descent()) / 2f, textPaint)
            }
            if (dot) {
                paint.color = colors.accent
                canvas.drawCircle(cx, rect.bottom - dpf(2f), dpf(2.5f), paint)
            }
            if (star) {
                val size = dpf(16f)
                paint.color = colors.card
                canvas.drawCircle(cx + s, cy - s + dpf(2f), size / 2f + dpf(1f), paint)
                GlyphDrawable(Glyph.STAR, colors.accent, filled = true).apply {
                    setBounds((cx + s - size / 2).roundToInt(), (cy - s + dpf(2f) - size / 2).roundToInt(),
                        (cx + s + size / 2).roundToInt(), (cy - s + dpf(2f) + size / 2).roundToInt())
                    draw(canvas)
                }
            }
        }
    }

    /** Clock with network and battery icons; the whole cell opens the settings page. */
    private inner class StatusCell : View(context) {
        private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val arc = RectF()
        private val tick = object : Runnable {
            override fun run() {
                invalidate()
                postDelayed(this, 10_000L)
            }
        }

        init {
            isClickable = true
            isFocusable = true
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            removeCallbacks(tick)
            post(tick)
        }

        override fun onDetachedFromWindow() {
            removeCallbacks(tick)
            super.onDetachedFromWindow()
        }

        override fun drawableStateChanged() {
            super.drawableStateChanged()
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            if (isPressed) {
                paint.color = colors.pressed
                val r = dpf(12f)
                canvas.drawRoundRect(dpf(4f), dpf(2f), width - dpf(4f), height - dpf(2f), r, r, paint)
            }
            val time = when (prefs.getString("clock", "system")) {
                "24" -> java.text.SimpleDateFormat("H:mm", java.util.Locale.getDefault())
                "12" -> java.text.SimpleDateFormat("h:mm", java.util.Locale.getDefault())
                else -> android.text.format.DateFormat.getTimeFormat(context)
            }.format(java.util.Date())
            textPaint.color = colors.text
            textPaint.textSize = dpf(17f)
            val maxWidth = width - dpf(8f)
            val measured = textPaint.measureText(time)
            if (measured > maxWidth) textPaint.textSize *= maxWidth / measured
            val cx = width / 2f
            canvas.drawText(time, cx, height * .30f, textPaint)
            tray?.let { drawPictogram(canvas, it, cx, height * .68f, dpf(12f)) }
        }

        /**
         * One status pictogram: the open ring is the battery (green while charging, red when low,
         * yellow in battery saver), the centre is Wi-Fi or else the mobile network type, and the
         * dots in the ring's gap are the mobile signal.
         */
        private fun drawPictogram(canvas: Canvas, t: TrayState, cx: Float, cy: Float, radius: Float) {
            val stroke = dpf(2.2f)
            arc.set(cx - radius, cy - radius, cx + radius, cy + radius)
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeWidth = stroke
            paint.color = (colors.secondary and 0x00FFFFFF) or 0x55000000
            canvas.drawArc(arc, RING_START, RING_SWEEP, false, paint)
            paint.color = when {
                t.charging -> BATTERY_CHARGING
                t.battery <= .15f -> BATTERY_LOW
                t.batterySaver -> BATTERY_SAVER
                else -> colors.text
            }
            val level = t.battery.coerceIn(0f, 1f)
            if (level > 0f) canvas.drawArc(arc, RING_START, RING_SWEEP * level, false, paint)
            paint.style = Paint.Style.FILL

            // Centre: Wi-Fi when it carries the connection, otherwise what does.
            val inner = radius * 1.05f
            val cellular = t.cellularVisible && !t.cellularNoService && t.networkConnected
            when {
                t.wifiConnected -> drawGlyph(canvas, Glyph.WIFI, t.networkLevel, colors.text, cx, cy, inner)
                t.networkGlyph == Glyph.ETHERNET -> drawGlyph(canvas, Glyph.ETHERNET, 1f, colors.text, cx, cy, inner)
                // On mobile data the centre reads the battery; the dots beside it show the signal.
                cellular -> {
                    textPaint.color = colors.text
                    textPaint.textSize = radius * .82f
                    val label = "${(t.battery.coerceIn(0f, 1f) * 100).roundToInt()}"
                    val fit = radius * 1.5f
                    val w = textPaint.measureText(label)
                    if (w > fit) textPaint.textSize *= fit / w
                    canvas.drawText(label, cx, cy - (textPaint.ascent() + textPaint.descent()) / 2f, textPaint)
                }
                t.networkGlyph == Glyph.AIRPLANE -> drawGlyph(canvas, Glyph.AIRPLANE, 1f, colors.secondary, cx, cy, inner)
                else -> drawGlyph(canvas, Glyph.WIFI_OFF, 1f, colors.secondary, cx, cy, inner)
            }

            // Mobile signal in the ring's gap, left to right like signal bars.
            if (!t.cellularVisible) return
            val lit = if (t.cellularNoService) 0 else (t.cellularLevel.coerceIn(0f, 1f) * SIGNAL_DOTS).roundToInt()
            val dot = dpf(1.3f)
            for (index in 0 until SIGNAL_DOTS) {
                val angle = Math.toRadians((RING_START - (index + 1) * RING_GAP / (SIGNAL_DOTS + 1)).toDouble())
                paint.color = if (index < lit) colors.text else (colors.secondary and 0x00FFFFFF) or 0x66000000
                canvas.drawCircle(cx + radius * kotlin.math.cos(angle).toFloat(), cy + radius * kotlin.math.sin(angle).toFloat(), dot, paint)
            }
        }

        private fun drawGlyph(canvas: Canvas, glyph: Glyph, level: Float, color: Int, cx: Float, cy: Float, size: Float) {
            val half = size / 2f
            GlyphDrawable(glyph, color).apply {
                level01 = level
                setBounds((cx - half).roundToInt(), (cy - half).roundToInt(), (cx + half).roundToInt(), (cy + half).roundToInt())
                draw(canvas)
            }
        }
    }

    private fun blend(from: Int, to: Int, t: Float): Int {
        fun channel(shift: Int) = (((from shr shift) and 0xFF) + (((to shr shift) and 0xFF) - ((from shr shift) and 0xFF)) * t).roundToInt() shl shift
        return channel(24) or channel(16) or channel(8) or channel(0)
    }

    /** On/off switch whose thumb slides; the whole cell is the touch target. */
    private inner class Toggle(on: Boolean, description: String, private val change: (Boolean) -> Unit) : View(context) {
        var on = on
            private set
        private var position = if (on) 1f else 0f
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            isClickable = true
            isFocusable = true
            contentDescription = description
            setOnClickListener {
                this.on = !this.on
                android.animation.ValueAnimator.ofFloat(position, if (this.on) 1f else 0f).apply {
                    duration = TRANSITION_MS * 3 / 4
                    interpolator = PlasmaTheme.outCubic
                    addUpdateListener { position = it.animatedValue as Float; invalidate() }
                    start()
                }
                change(this.on)
            }
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) =
            setMeasuredDimension(dp(64), View.getDefaultSize(dp(MIN_TOUCH), heightMeasureSpec))

        override fun onDraw(canvas: Canvas) {
            val w = dpf(48f)
            val h = dpf(28f)
            val left = (width - w) / 2f
            val top = (height - h) / 2f
            paint.color = blend(colors.raised, colors.accent, position)
            canvas.drawRoundRect(left, top, left + w, top + h, h / 2, h / 2, paint)
            paint.color = Color.WHITE
            val r = h / 2 - dpf(3f)
            canvas.drawCircle(left + h / 2 + (w - h) * position, top + h / 2, r, paint)
        }
    }

    /** Horizontal level the user can tap or drag; reports live changes and the final value. */
    private inner class Slider(level: Float, description: String, private val change: (Float, Boolean) -> Unit) : View(context) {
        var level = level.coerceIn(0f, 1f)
            set(value) { field = value.coerceIn(0f, 1f); invalidate() }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            isClickable = true
            isFocusable = true
            contentDescription = description
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent): Boolean {
            val pad = dpf(14f)
            val value = ((event.x - pad) / (width - pad * 2).coerceAtLeast(1f)).coerceIn(0f, 1f)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { parent?.requestDisallowInterceptTouchEvent(true); level = value; change(value, false) }
                MotionEvent.ACTION_MOVE -> { level = value; change(value, false) }
                MotionEvent.ACTION_UP -> { level = value; change(value, true) }
                MotionEvent.ACTION_CANCEL -> change(level, true)
            }
            return true
        }

        override fun onDraw(canvas: Canvas) {
            val pad = dpf(14f)
            val h = dpf(6f)
            val cy = height / 2f
            paint.color = colors.raised
            canvas.drawRoundRect(pad, cy - h / 2, width - pad, cy + h / 2, h / 2, h / 2, paint)
            val x = pad + (width - pad * 2) * level
            paint.color = colors.accent
            canvas.drawRoundRect(pad, cy - h / 2, x, cy + h / 2, h / 2, h / 2, paint)
            canvas.drawCircle(x, cy, dpf(10f), paint)
            paint.color = Color.WHITE
            canvas.drawCircle(x, cy, dpf(4f), paint)
        }
    }

    /** A thin level bar, used beside the volume buttons and for the battery. */
    private inner class LevelBar : View(context) {
        var level = 0f
            set(value) { field = value.coerceIn(0f, 1f); invalidate() }
        var fillColor: Int? = null
            set(value) { field = value; invalidate() }
        /** Fills the width it is given instead of drawing a short bar in the middle. */
        var stretch = false
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var animator: android.animation.ValueAnimator? = null

        init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

        /** Glides to [target] instead of jumping, e.g. while the volume keys are held. */
        fun animateTo(target: Float) {
            val to = target.coerceIn(0f, 1f)
            if (abs(to - level) < .001f) return
            animator?.cancel()
            if (!isAttachedToWindow) { level = to; return }
            animator = android.animation.ValueAnimator.ofFloat(level, to).apply {
                duration = TRANSITION_MS
                interpolator = ENTER
                addUpdateListener { level = it.animatedValue as Float }
                start()
            }
        }

        override fun onDraw(canvas: Canvas) {
            val w = if (stretch) width - dpf(12f) else dpf(28f).coerceAtMost(width.toFloat())
            val h = dpf(6f)
            val left = (width - w) / 2f
            val top = (height - h) / 2f
            paint.color = colors.raised
            canvas.drawRoundRect(left, top, left + w, top + h, h / 2, h / 2, paint)
            paint.color = fillColor ?: colors.accent
            if (level > 0f) canvas.drawRoundRect(left, top, left + w * level, top + h, h / 2, h / 2, paint)
        }
    }

    /** The draggable split handle; it reaches a little into both panes so it is easy to grab. */
    private inner class DividerHandle : View(context) {
        var vertical = true
        private var start = 0f
        private var startRatio = .5f
        private var dragging = false
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            isClickable = true
            contentDescription = tr("uiResizeSplitLongPressFor11")
            setOnLongClickListener {
                if (!dragging) host.resizeAuto(.5f, true)
                true
            }
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent): Boolean {
            val coordinate = if (vertical) event.rawX else event.rawY
            val length = (geometry().content.let { if (vertical) it.width() else it.height() }).coerceAtLeast(1)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    start = coordinate
                    startRatio = host.workspace.ratio
                    dragging = false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!dragging && abs(coordinate - start) > dpf(6f)) {
                        dragging = true
                        cancelLongPress()
                        invalidate()
                    }
                    if (dragging) previewResize(startRatio + (coordinate - start) / length)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (dragging) {
                    dragging = false
                    invalidate()
                    commitResize()
                }
            }
            return super.onTouchEvent(event) || true
        }

        override fun onDraw(canvas: Canvas) {
            paint.color = if (dragging) colors.accent else colors.secondary
            val long = dpf(40f)
            val thick = dpf(5f)
            val cx = width / 2f
            val cy = height / 2f
            if (vertical) canvas.drawRoundRect(cx - thick / 2, cy - long / 2, cx + thick / 2, cy + long / 2, thick, thick, paint)
            else canvas.drawRoundRect(cx - long / 2, cy - thick / 2, cx + long / 2, cy + thick / 2, thick, thick, paint)
        }
    }
    // endregion
}
