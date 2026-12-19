package moe.n4tsu.dextop

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeviceMatchTest {
    private val xiaomiAurora = DeviceIdentity(
        "Xiaomi", "Xiaomi", "24030PN60G", "aurora", "aurora_global", "Xiaomi/aurora_global/aurora:16/build", 36,
    )

    @Test fun everyXiaomiDeviceUsesTheHyperosProfileAndStartsOnTheDextopWindowManager() {
        for (identity in listOf(
            xiaomiAurora,
            xiaomiAurora.copy(model = "other", device = "other"),
            xiaomiAurora.copy(sdk = 33), xiaomiAurora.copy(sdk = 37),
            xiaomiAurora.copy(manufacturer = "Redmi", brand = "Redmi"),
            xiaomiAurora.copy(manufacturer = "POCO", brand = "POCO"),
        )) {
            val profile = DesktopEnvironmentRegistry.resolve(identity)
            assertEquals("xiaomi_hyperos", profile.id)
            assertTrue(profile.directPlasmaDisplay)
            assertTrue(profile.untrustedMirrorDisplay)
            assertTrue(profile.fullscreenApplicationDisplays)
            assertFalse(profile.privateApplicationDisplays) // Public displays allow Gboard candidate windows.
            assertTrue(profile.passivePlasmaShellFocus)
            assertEquals("dextop_book", profile.defaultWindowManager)
        }
    }

    @Test fun galaxyStartsOnDeX() {
        val galaxy = DeviceIdentity("samsung", "samsung", "SM-S942Z", "m1q", "m1q", "samsung/m1q/build", 37)
        assertEquals("system", DesktopEnvironmentRegistry.resolve(galaxy).defaultWindowManager)
    }

    @Test fun bookIsTheDefaultOnXperiaAndOtherDevices() {
        val xperia = DeviceIdentity("Sony", "Sony", "A401SO", "A401SO", "A401SO", "Sony/A401SO/build", 36)
        assertEquals("dextop_book", DesktopEnvironmentRegistry.resolve(xperia).defaultWindowManager)
        assertEquals("dextop_book", DesktopEnvironmentRegistry.resolve(pixel).defaultWindowManager)
    }

    private val pixel = DeviceIdentity("Google", "google", "Pixel 9", "tokay", "tokay", "google/tokay/build", 35)

    @Test fun xperiaKeepsHotpluggedMiceOnDesktopAndAllowsGboardWindows() {
        for (sdk in listOf(35, 36)) {
            val identity = DeviceIdentity("Sony", "Sony", "A401SO", "A401SO", "A401SO", "Sony/A401SO/build", sdk)
            val profile = DesktopEnvironmentRegistry.resolve(identity)
            assertTrue(profile.pinPhysicalMouseToDesktop)
            assertFalse(profile.privateApplicationDisplays)
            assertTrue(profile.passivePlasmaShellFocus)
            assertTrue(profile.untrustedMirrorDisplay)
            assertTrue(profile.fullscreenApplicationDisplays)
        }
        assertFalse(DesktopEnvironmentRegistry.resolve(pixel).pinPhysicalMouseToDesktop)
        assertFalse(DesktopEnvironmentRegistry.resolve(xiaomiAurora).pinPhysicalMouseToDesktop)
    }

    @Test fun colorosPinsHotpluggedMiceToDesktopAndOtherVendorsDoNot() {
        for (identity in listOf(
            DeviceIdentity("OnePlus", "OnePlus", "CPH2747", "OP611FL1", "OP611FL1", "OnePlus/OP611FL1/build", 37),
            DeviceIdentity("oppo", "oppo", "PH110", "PH110", "PH110", "oppo/PH110/build", 36),
            DeviceIdentity("realme", "realme", "RMX3852", "RE5893", "RE5893", "realme/RMX3852/build", 35),
        )) {
            assertTrue(DesktopEnvironmentRegistry.resolve(identity).pinPhysicalMouseToDesktop)
        }
        val vivo = DeviceIdentity("vivo", "vivo", "V2309A", "V2309A", "V2309A", "vivo/V2309A/build", 36)
        assertFalse(DesktopEnvironmentRegistry.resolve(vivo).pinPhysicalMouseToDesktop)
    }

    @Test fun normalizesAndMatchesAllSpecifiedFields() {
        val match = DeviceMatch(
            manufacturers = setOf("google"), models = setOf("pixel 9"),
            devices = setOf("tokay"), fingerprintPrefixes = setOf("google/tokay"),
            minSdk = 35, maxSdk = 35
        )
        assertTrue(match.matches(pixel))
    }

    @Test fun modelOverrideDoesNotLeakToOtherModels() {
        val match = DeviceMatch(manufacturers = setOf("google"), models = setOf("pixel 9"))
        assertFalse(match.matches(pixel.copy(model = "Pixel 8")))
        assertFalse(match.matches(pixel.copy(manufacturer = "Samsung", model = "Pixel 9")))
    }

    @Test fun sdkRangeIsIsolated() {
        val match = DeviceMatch(manufacturers = setOf("google"), minSdk = 35, maxSdk = 35)
        assertFalse(match.matches(pixel.copy(sdk = 34)))
        assertFalse(match.matches(pixel.copy(sdk = 36)))
    }

    @Test fun legacyPixelProfileRestoresAospFlagsAndOlderMirrorOrder() {
        val environment = DesktopEnvironmentRegistry.legacyPixelAosp(pixel.copy(sdk = 36))
        assertEquals(DesktopStartupMode.COMPAT_WINDOWING, environment.startupMode)
        assertTrue(environment.configureFreeformWindowing)
        assertEquals("1", environment.temporaryGlobalSettings["enable_freeform_support"])
        assertEquals("1", environment.temporaryGlobalSettings["force_resizable_activities"])
        assertEquals("window_manager", environment.mirrorStrategies.first())
    }

    @Test fun modernPixelProfileForcesWindowingFlagsOnVirtualDisplay() {
        val environment = DesktopEnvironmentRegistry.resolve(pixel.copy(sdk = 37))
        assertEquals(DesktopStartupMode.SYSTEM_MANAGED, environment.startupMode)
        assertFalse(environment.configureFreeformWindowing)
        assertEquals("virtual_display", environment.mirrorStrategies.first())
        assertEquals("1", environment.temporaryGlobalSettings["force_resizable_activities"])
        assertEquals("1", environment.temporaryGlobalSettings["force_desktop_mode_on_external_displays"])
        assertEquals(null, environment.temporaryGlobalSettings["override_desktop_experience_features"])
        assertEquals(null, environment.temporaryGlobalSettings["override_desktop_mode_features"])
        assertEquals(null, environment.temporaryGlobalSettings["enable_non_resizable_multi_window"])
        assertEquals(null, environment.temporaryGlobalSettings["force_desktop_mode_on_secondary_displays"])
        assertEquals(null, environment.temporaryGlobalSettings["enable_freeform_support"])
    }

    @Test fun galaxyTriFoldUsesNarrowAutoResizeProfile() {
        val triFold = DeviceIdentity(
            "samsung", "samsung", "SM-F968N", "q7mq", "q7mqksx",
            "samsung/q7mqksx/q7mq:16/build", 36
        )
        val environment = DesktopEnvironmentRegistry.resolve(triFold)
        assertEquals("samsung_dex", environment.id)
        assertTrue(environment.autoResizeWithHostDisplay)

        val fold7 = triFold.copy(model = "SM-F966Q", device = "q7q", product = "q7qjpnw")
        assertFalse(DesktopEnvironmentRegistry.resolve(fold7).autoResizeWithHostDisplay)
    }

    @Test fun regionalSamsungCarrierModelPrefixesUseSamsungProfile() {
        listOf("SC-56F", "SCG39", "SCV46").forEach { model ->
            val identity = DeviceIdentity(
                "unknown", "unknown", model, model, model,
                "unknown/$model/build", 36
            )
            val environment = DesktopEnvironmentRegistry.resolve(identity)
            assertEquals("samsung_dex", environment.id)
            assertTrue(environment.platformManaged)
        }
    }
}
