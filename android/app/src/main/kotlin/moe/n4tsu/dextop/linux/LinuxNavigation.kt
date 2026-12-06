package moe.n4tsu.dextop.linux

import android.view.InputDevice
import android.view.KeyEvent

/** Android's Back and Forward as the keys a Linux application expects. */
internal object LinuxNavigation {
    /** evdev KEY_BACK and KEY_FORWARD (XF86Back and XF86Forward in X). */
    const val KEY_BACK = 158
    const val KEY_FORWARD = 159
    private const val KEY_ESC = 1
    /** The key repeats a mouse side button Linux already received. */
    const val FROM_MOUSE = -1

    /** The evdev key for [event], [FROM_MOUSE], or null when it is not Back or Forward. */
    fun evdev(event: KeyEvent, dialog: Boolean = false): Int? {
        val back = when (event.keyCode) {
            KeyEvent.KEYCODE_BACK -> true
            KeyEvent.KEYCODE_FORWARD -> false
            else -> return null
        }
        if (event.isFromSource(InputDevice.SOURCE_MOUSE)) return FROM_MOUSE
        return when {
            back && dialog -> KEY_ESC
            back -> KEY_BACK
            else -> KEY_FORWARD
        }
    }
}
