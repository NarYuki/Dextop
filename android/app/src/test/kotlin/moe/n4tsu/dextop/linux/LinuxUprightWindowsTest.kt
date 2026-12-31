package moe.n4tsu.dextop.linux

import org.json.JSONObject
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LinuxUprightWindowsTest {
    private val base = createTempDirectory("dextop-settings").toFile()
    private val field = LinuxPaths::class.java.getDeclaredField("androidBase").apply { isAccessible = true }
    private var previous: Any? = null

    @BeforeTest fun useTemporaryStorage() {
        previous = field.get(LinuxPaths)
        field.set(LinuxPaths, base)
    }

    @AfterTest fun restoreStorage() {
        field.set(LinuxPaths, previous)
        base.deleteRecursively()
    }

    @Test fun windowsAreKeptUprightUntilSwitchedOff() {
        assertTrue(LinuxSettings.uprightWindows)
        assertTrue(LinuxSettings.read().getBoolean("uprightWindows"))
        // Reading the default does not store it.
        assertFalse(File(base, "settings.json").exists())
    }

    @Test fun choiceIsStoredAndSurvivesOtherChanges() {
        LinuxSettings.write(JSONObject().put("uprightWindows", false))
        assertFalse(LinuxSettings.uprightWindows)
        LinuxSettings.write(JSONObject().put("uiScale", 150))
        assertFalse(LinuxSettings.uprightWindows)
        LinuxSettings.write(JSONObject().put("uprightWindows", true))
        assertTrue(LinuxSettings.uprightWindows)
    }
}
