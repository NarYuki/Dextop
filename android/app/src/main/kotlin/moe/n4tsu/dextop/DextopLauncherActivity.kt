package moe.n4tsu.dextop

import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Display

/** Routes launcher opens to display-specific activity components. */
class DextopLauncherActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var pending: Intent? = null
    private var pendingOptions: Bundle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val launchDisplayId = display?.displayId ?: Display.DEFAULT_DISPLAY
        val desktopLaunch = MirrorService.isActive() && launchDisplayId != Display.DEFAULT_DISPLAY
        val destination = if (desktopLaunch) DesktopActivity::class.java else MainActivity::class.java
        val flags = if (desktopLaunch) {
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT
        } else {
            // Its own task (the ".phone" affinity), never this trampoline's: DeX decorates a
            // window from its task's root, and this translucent, untitled one left the first
            // open without a proper window frame until Dextop was opened a second time.
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val intent = Intent(this, destination).addFlags(flags)
        val options = ActivityOptions.makeBasic().setLaunchDisplayId(launchDisplayId).toBundle()
        if (!desktopLaunch) {
            launch(intent, options)
            return
        }
        // DeX's desktop shell registers (and frames) only the task that triggers a
        // transition. Started from onCreate, the desktop task joined this trampoline's
        // open transition and was never registered, so it sometimes had no window frame.
        // Start it once that transition has finished, as a transition of its own.
        pending = intent
        pendingOptions = options
        handler.postDelayed(::launchPending, FALLBACK_DELAY_MS)
    }

    override fun onEnterAnimationComplete() {
        super.onEnterAnimationComplete()
        handler.post(::launchPending)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun launchPending() {
        val intent = pending ?: return
        pending = null
        handler.removeCallbacksAndMessages(null)
        launch(intent, pendingOptions)
    }

    private fun launch(intent: Intent, options: Bundle?) {
        startActivity(intent, options)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    private companion object {
        /** In case the system never reports the end of the opening transition. */
        const val FALLBACK_DELAY_MS = 400L
    }
}
