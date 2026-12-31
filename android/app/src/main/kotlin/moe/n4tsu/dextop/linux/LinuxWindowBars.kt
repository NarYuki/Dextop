package moe.n4tsu.dextop.linux

import org.json.JSONObject

/** Whether Linux windows leave room for Android's status and navigation bars. */
internal enum class LinuxWindowBars(val id: String) {
    /** Windows stay clear of the bars and the camera. */
    SHOWN("shown"),
    /** The bars are hidden and the window fills the screen, around the camera too. */
    HIDDEN("hidden"),
    /** The bars are hidden, and the window leaves out the strip with the camera. */
    HIDDEN_BELOW_CAMERA("belowCamera");

    val hidden get() = this != SHOWN
    val usesCameraArea get() = this == HIDDEN

    companion object {
        const val GLOBAL_KEY = "windowBars"
        const val APP_KEY = "bars"

        fun of(id: String?): LinuxWindowBars = entries.firstOrNull { it.id == id } ?: SHOWN

        /** What [desktopId] of [container] uses: its own choice, else the global one in [settings]. */
        fun resolve(settings: JSONObject?, container: String, desktopId: String?): LinuxWindowBars {
            val own = desktopId?.let {
                settings?.optJSONObject("containers")?.optJSONObject(container)
                    ?.optJSONObject("apps")?.optJSONObject(it)?.optString(APP_KEY)
            }?.takeIf { it.isNotEmpty() }
            return of(own ?: settings?.optString(GLOBAL_KEY))
        }
    }
}
