package moe.n4tsu.dextop.plasma

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Puts applications into windows on the Dextop display while the system window manager owns it.
 *
 * Samsung DeX does not manage Dextop's virtual display, so its launcher starts every
 * application fullscreen there (#21). Each new fullscreen task is moved to freeform once;
 * a task the user maximizes afterwards is left alone.
 */
internal class SystemFreeformEnforcer(
    private val bridge: TaskBridge,
    val displayId: Int,
    private val width: Int,
    private val height: Int,
    private val log: (String) -> Unit,
) {
    private val handler = Handler(Looper.getMainLooper())
    private val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, "DextopSystemFreeform") }
    /** Tasks already seen on the display: each is converted at most once. */
    private val handled = HashSet<Int>()
    private var cascade = 0
    @Volatile private var running = false

    private val poll = object : Runnable {
        override fun run() {
            if (!running) return
            executor.execute { scan() }
            handler.postDelayed(this, POLL_INTERVAL_MS)
        }
    }

    fun start() {
        if (running) return
        running = true
        handler.post(poll)
        log("system freeform enforcer started display=$displayId")
    }

    fun stop() {
        if (!running) return
        running = false
        handler.removeCallbacks(poll)
        executor.shutdown()
        log("system freeform enforcer stopped display=$displayId")
    }

    private fun scan() {
        if (!running) return
        val tasks = runCatching { bridge.tasks(displayId) }.getOrElse { return }
        val present = tasks.mapTo(HashSet()) { it.taskId }
        handled.retainAll(present)
        for (task in tasks) {
            if (!handled.add(task.taskId)) continue
            if (task.activityType != TaskBridge.ACTIVITY_TYPE_STANDARD) continue
            if (task.windowingMode != TaskBridge.WINDOWING_MODE_FULLSCREEN) {
                log("system freeform task=${task.taskId} package=${task.packageName} kept mode=${task.windowingMode}")
                continue
            }
            val target = nextBounds()
            val moved = bridge.setWindowingMode(task, TaskBridge.WINDOWING_MODE_FREEFORM)
            val resized = moved && bridge.setBounds(task, target)
            log("system freeform task=${task.taskId} package=${task.packageName} moved=$moved resized=$resized")
        }
    }

    /** About two thirds of the display, cascading so new windows do not cover each other exactly. */
    private fun nextBounds(): Rect {
        val w = (width * 2 / 3).coerceAtLeast(1)
        val h = (height * 2 / 3).coerceAtLeast(1)
        val step = (minOf(width, height) / 20).coerceAtLeast(1)
        val offset = (cascade++ % 5) * step
        val left = ((width - w) / 2 + offset - 2 * step).coerceIn(0, (width - w).coerceAtLeast(0))
        val top = ((height - h) / 2 + offset - 2 * step).coerceIn(0, (height - h).coerceAtLeast(0))
        return Rect(left, top, left + w, top + h)
    }

    private companion object {
        const val POLL_INTERVAL_MS = 700L
    }
}
