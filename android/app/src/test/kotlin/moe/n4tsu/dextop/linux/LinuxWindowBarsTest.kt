package moe.n4tsu.dextop.linux

import org.json.JSONObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LinuxWindowBarsTest {
    private val settings = JSONObject("""
        {"windowBars": "hidden", "containers": {"c1": {"apps": {
            "code.desktop": {"bars": "belowCamera"},
            "xterm.desktop": {"bars": "shown"},
            "firefox.desktop": {"uiScale": 150}
        }}}}
    """)

    @Test fun barsAreShownUnlessChosenOtherwise() {
        assertEquals(LinuxWindowBars.SHOWN, LinuxWindowBars.resolve(null, "c1", "code.desktop"))
        assertEquals(LinuxWindowBars.SHOWN, LinuxWindowBars.resolve(JSONObject(), "c1", "code.desktop"))
        assertEquals(LinuxWindowBars.SHOWN, LinuxWindowBars.of("unknown"))
    }

    @Test fun applicationChoiceComesBeforeTheGlobalOne() {
        assertEquals(LinuxWindowBars.HIDDEN_BELOW_CAMERA, LinuxWindowBars.resolve(settings, "c1", "code.desktop"))
        assertEquals(LinuxWindowBars.SHOWN, LinuxWindowBars.resolve(settings, "c1", "xterm.desktop"))
    }

    @Test fun otherApplicationsFollowTheGlobalChoice() {
        assertEquals(LinuxWindowBars.HIDDEN, LinuxWindowBars.resolve(settings, "c1", "firefox.desktop"))
        assertEquals(LinuxWindowBars.HIDDEN, LinuxWindowBars.resolve(settings, "c2", "code.desktop"))
        assertEquals(LinuxWindowBars.HIDDEN, LinuxWindowBars.resolve(settings, "c1", null))
    }

    @Test fun onlyFullScreenUsesTheCameraArea() {
        assertTrue(LinuxWindowBars.HIDDEN.usesCameraArea)
        assertFalse(LinuxWindowBars.HIDDEN_BELOW_CAMERA.usesCameraArea)
        assertFalse(LinuxWindowBars.SHOWN.usesCameraArea)
        assertTrue(LinuxWindowBars.HIDDEN_BELOW_CAMERA.hidden)
    }
}
