package moe.n4tsu.dextop.linux

import android.os.SystemClock
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** How Linux applications render OpenGL. */
internal enum class LinuxGpuMode(val id: String) {
    /** Turnip (Vulkan on the Adreno GPU through KGSL) with Zink for OpenGL; built by the container setup. */
    TURNIP("turnip"),

    /** VirGL: Mesa's virpipe driver in the container, the device GPU through virgl_server. */
    HARDWARE("virgl"),

    /** llvmpipe: Mesa's CPU renderer. */
    SOFTWARE("software");

    companion object {
        fun of(id: String?) = entries.firstOrNull { it.id == id } ?: TURNIP
    }
}

/** How a container's windows reach Plasma. */
internal enum class LinuxWindowManager(val id: String) {
    /** Xvfb with Dextop's X window manager (per-app windows) and IceWM for the desktop. */
    DEXTOP("dextop");

    companion object {
        fun of(id: String?) = entries.firstOrNull { it.id == id } ?: DEXTOP
    }
}

/**
 * Linux settings, kept by the shell-side service next to the containers:
 * global defaults ({"gpu", "defaultContainer"}, "" meaning every container)
 * and per-container overrides ({"gpu"}) in each container's settings.json,
 * apart from config.json, which the installer rewrites.
 */
internal object LinuxSettings {
    private val file get() = File(LinuxPaths.base, "settings.json")
    private fun containerFile(id: String) = File(LinuxPaths.container(id), "settings.json")

    private fun load(file: File) = runCatching { JSONObject(file.readText()) }.getOrDefault(JSONObject())

    private fun save(file: File, json: JSONObject) {
        file.parentFile?.mkdirs()
        val temp = File(file.path + ".tmp")
        temp.writeText(json.toString(2))
        temp.renameTo(file)
    }

    @Synchronized fun reset() { file.delete() }

    /**
     * The global settings. "gpu" saved in the file is the user's own choice; without one it is
     * the device test's recommendation ([LinuxGpuProbe]) once there is one, and until then Turnip
     * on Adreno 6xx–8xx and VirGL, which runs on any GPU, elsewhere. "gpuChosen" says which.
     */
    @Synchronized
    fun read(): JSONObject = load(file).also {
        val chosen = it.has("gpu")
        it.put("gpuChosen", chosen)
        // A result of an older test (an earlier rule) recommends nothing until the device is tested again.
        if (!chosen) it.put("gpu", it.optJSONObject("gpuProbe")?.takeIf { probe -> probe.optInt("version") >= LinuxGpuProbe.VERSION }
            ?.optString("recommended")?.takeIf { id -> id.isNotEmpty() }
            ?: (if (LinuxGraphics.turnipCapable) LinuxGpuMode.TURNIP else LinuxGpuMode.HARDWARE).id)
        it.put(LinuxWindowBars.GLOBAL_KEY, LinuxWindowBars.of(it.optString(LinuxWindowBars.GLOBAL_KEY)).id)
        if (!it.has("landlockFastPath")) it.put("landlockFastPath", true)
        it.put("fastPathMode", LinuxFastMode.from(it.optString("fastPathMode")).id)
        if (!it.has("uiScale")) it.put("uiScale", 100)
        if (!it.has("dnsServers")) it.put("dnsServers", org.json.JSONArray())
        if (!it.has("defaultContainer")) it.put("defaultContainer", "")
    }

    /** Records the device test's result; its recommendation applies while the user has not chosen. */
    @Synchronized
    fun writeProbe(result: JSONObject) {
        val raw = load(file)
        save(file, raw.put("gpuProbe", result))
    }

    @Synchronized
    fun probe(): JSONObject? = load(file).optJSONObject("gpuProbe")

    @Synchronized
    fun write(update: JSONObject): JSONObject {
        // Only what was asked for is saved: a renderer is stored once the user picks one.
        val merged = load(file)
        if (update.has("uiScale")) merged.put("uiScale", LinuxUiScale.validate(update.getInt("uiScale")))
        if (update.has("dnsServers")) {
            val servers = update.getJSONArray("dnsServers")
            require(servers.length() <= 3) { moe.n4tsu.dextop.localText("uiUseUpToThreeDNSServers") }
            val values = (0 until servers.length()).map { servers.getString(it) }
            values.forEach(LinuxNetworkLink::validateDnsAddress)
            LinuxNetworkLink.resolver(values)
            merged.put("dnsServers", org.json.JSONArray(values.distinct()))
        }
        update.optString("gpu").takeIf { it.isNotEmpty() }?.let { merged.put("gpu", LinuxGpuMode.of(it).id) }
        // Back to the device test's recommendation.
        if (update.optBoolean("gpuRecommended")) merged.remove("gpu")
        if (update.has(LinuxWindowBars.GLOBAL_KEY)) {
            merged.put(LinuxWindowBars.GLOBAL_KEY, LinuxWindowBars.of(update.getString(LinuxWindowBars.GLOBAL_KEY)).id)
        }
        if (update.has("landlockFastPath")) merged.put("landlockFastPath", update.getBoolean("landlockFastPath"))
        if (update.has("fastPathMode")) merged.put("fastPathMode", LinuxFastMode.from(update.getString("fastPathMode")).id)
        if (update.has("flatpakCompatibility")) merged.put("flatpakCompatibility", update.getBoolean("flatpakCompatibility"))
        if (update.has("hardLinks")) merged.put("hardLinks", update.getBoolean("hardLinks"))
        if (update.has("defaultContainer")) {
            val id = update.optString("defaultContainer")
            merged.put("defaultContainer", id.takeIf { runCatching { LinuxPaths.container(it).isDirectory }.getOrDefault(false) } ?: "")
        }
        save(file, merged)
        return read()
    }

    /** [id]'s own settings; a missing "gpu" follows the global default. */
    @Synchronized
    fun readContainer(id: String): JSONObject = load(containerFile(id))

    private val APP_MODES = mapOf(
        "display" to setOf("x11", "wayland", LinuxGpuWindow.MODE),
        "renderer" to setOf("software"),
        "gl" to setOf("override"),
        LinuxWindowBars.APP_KEY to LinuxWindowBars.entries.map { it.id }.toSet(),
    )

    /** How [desktopId] of [id] is to run, as chosen in its app menu; empty for automatic. */
    fun appMode(id: String, desktopId: String): JSONObject =
        readContainer(id).optJSONObject("apps")?.optJSONObject(desktopId) ?: JSONObject()

    /** Merges [update] into [id]'s settings; "gpu": "" returns it to the global default. */
    @Synchronized
    fun writeContainer(id: String, update: JSONObject): JSONObject {
        val merged = readContainer(id)
        if (update.has("gpu")) {
            val gpu = update.optString("gpu")
            if (gpu.isEmpty()) merged.remove("gpu") else merged.put("gpu", LinuxGpuMode.of(gpu).id)
        }
        // The full desktop's session: a preset id, or "custom" with "desktopCommand"; "" is IceWM.
        if (update.has("desktop")) {
            val desktop = update.optString("desktop")
            if (desktop.isEmpty()) merged.remove("desktop") else merged.put("desktop", LinuxDesktopSessions.of(desktop).id)
        }
        if (update.has("desktopCommand")) {
            val command = update.optString("desktopCommand").trim()
            require(LinuxDesktopSessions.validCommand(command)) {
                moe.n4tsu.dextop.InlineStrings.format(moe.n4tsu.dextop.localText("uiUseOneLineOfUpTo0Characters"), LinuxDesktopSessions.MAX_COMMAND)
            }
            if (command.isEmpty()) merged.remove("desktopCommand") else merged.put("desktopCommand", command)
        }
        if (update.has("wm")) {
            val wm = update.optString("wm")
            if (wm.isEmpty()) merged.remove("wm") else merged.put("wm", LinuxWindowManager.of(wm).id)
        }
        // One application's way of running ({"app": desktop id, "appSettings": {...}}); see [appMode].
        val app = update.optString("app")
        if (app.isNotEmpty() && '/' !in app && update.has("appSettings")) {
            val choices = JSONObject()
            update.optJSONObject("appSettings")?.let { given ->
                if (given.has("uiScale")) choices.put("uiScale", LinuxUiScale.validate(given.getInt("uiScale")))
                for ((key, allowed) in APP_MODES) given.optString(key).takeIf { it in allowed }?.let { choices.put(key, it) }
            }
            val apps = merged.optJSONObject("apps") ?: JSONObject()
            if (choices.length() == 0) apps.remove(app) else apps.put(app, choices)
            if (apps.length() == 0) merged.remove("apps") else merged.put("apps", apps)
        }
        save(containerFile(id), merged)
        return merged
    }

    fun uiScale(id: String, desktopId: String): Int =
        LinuxUiScale.resolve(read().optInt("uiScale", 100), appMode(id, desktopId).let {
            if (it.has("uiScale")) it.getInt("uiScale") else null
        })

    fun customResolver(): String? {
        val servers = read().getJSONArray("dnsServers")
        return LinuxNetworkLink.resolver((0 until servers.length()).map { servers.getString(it) })
    }

    fun desktopSession(id: String): LinuxDesktopChoice = readContainer(id).let {
        LinuxDesktopChoice(LinuxDesktopSessions.of(it.optString("desktop")), it.optString("desktopCommand"))
    }

    fun windowManager(id: String): LinuxWindowManager =
        LinuxWindowManager.of(readContainer(id).optString("wm"))

    val gpuMode: LinuxGpuMode get() = supported(LinuxGpuMode.of(read().optString("gpu")))

    fun gpuMode(id: String): LinuxGpuMode =
        readContainer(id).optString("gpu").takeIf { it.isNotEmpty() }?.let { supported(LinuxGpuMode.of(it)) } ?: gpuMode

    /** Turnip, the default, on a GPU other than Adreno 6xx–8xx is VirGL instead. */
    private fun supported(mode: LinuxGpuMode) =
        if (mode == LinuxGpuMode.TURNIP && !LinuxGraphics.turnipCapable) LinuxGpuMode.HARDWARE else mode
}

/**
 * One VirGL renderer per container: virglrenderer's vtest server, run by
 * the shell user with the device's OpenGL ES driver. It listens on the
 * abstract socket "@dextop-<id>/tmp/.virgl_test"; Mesa in the container
 * connects to /tmp/.virgl_test, which the socket shim maps to that name.
 */
internal class LinuxGraphics(private val nativeLibraryDir: String) {
    companion object {
        private const val TAG = "DextopLinuxGpu"
        const val GUEST_SOCKET = "/tmp/.virgl_test"
        private const val START_TIMEOUT_MS = 4_000L

        private fun adrenoModel(): String? =
            runCatching { File("/sys/class/kgsl/kgsl-3d0/gpu_model").readText().trim() }.getOrNull()

        /** The packaged KGSL Turnip driver supports Adreno 6xx through 8xx; nothing else can select it. */
        val turnipCapable: Boolean by lazy { LinuxCatalog.turnipSupports(adrenoModel()) }
    }

    private val servers = ConcurrentHashMap<String, Process>()
    private val server = File(nativeLibraryDir, "libvirgl_server.so")

    val available: Boolean get() = server.canExecute()

    val turnipSupported: Boolean get() = turnipCapable

    private fun socketName(containerId: String) = "${LinuxProot.socketNamespace(containerId)}$GUEST_SOCKET"

    private fun listening(containerId: String): Boolean = runCatching {
        if (android.system.Os.getuid() in setOf(0, 2000)) {
            File("/proc/net/unix").readText().contains("@${socketName(containerId)}")
        } else android.net.LocalSocket().use { socket ->
            socket.connect(android.net.LocalSocketAddress(socketName(containerId), android.net.LocalSocketAddress.Namespace.ABSTRACT))
            true
        }
    }.getOrDefault(false)

    fun running(containerId: String): Boolean = servers[containerId]?.isAlive == true && listening(containerId)

    fun turnipInstalled(containerId: String) = turnipSupported &&
        File(LinuxPaths.rootfs(containerId), LinuxCatalog.TURNIP_ICD.removePrefix("/")).isFile

    fun turnipWaylandInstalled(containerId: String) = turnipInstalled(containerId) &&
        (LinuxGpuRuntime.installed(LinuxPaths.rootfs(containerId)) ||
            File(LinuxPaths.rootfs(containerId), LinuxCatalog.TURNIP_WAYLAND_READY.removePrefix("/")).isFile)

    /** Turnip is selected and built for [containerId]. */
    private fun usesTurnip(containerId: String) =
        LinuxSettings.gpuMode(containerId) == LinuxGpuMode.TURNIP && turnipInstalled(containerId)

    /**
     * Starts the renderer of [containerId] when hardware rendering is
     * selected. Returns whether VirGL is in use; on failure applications
     * fall back to llvmpipe.
     */
    @Synchronized
    fun ensure(containerId: String, log: (String) -> Unit): Boolean {
        val mode = LinuxSettings.gpuMode(containerId)
        if (usesTurnip(containerId)) {
            // Applications drive the GPU themselves; no renderer process.
            stop(containerId)
            return true
        }
        // Turnip not built for this container: VirGL is the next best.
        if (mode == LinuxGpuMode.SOFTWARE) {
            stop(containerId)
            return false
        }
        if (running(containerId)) return true
        stop(containerId)
        if (!available) {
            log("VirGL renderer is not packaged; using software rendering")
            return false
        }
        return startServer(containerId, log)
    }

    private fun startServer(containerId: String, log: (String) -> Unit): Boolean {
        val logFile = File(LinuxPaths.container(containerId), "virgl.log")
        val process = runCatching {
            ProcessBuilder(
                server.absolutePath,
                "--use-egl-surfaceless", "--use-gles",
                "--socket-path", "@${socketName(containerId)}",
            ).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.appendTo(logFile)).start()
        }.onFailure { Log.w(TAG, "VirGL renderer did not start", it) }.getOrNull() ?: return false
        process.outputStream.close()
        val deadline = SystemClock.uptimeMillis() + START_TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline && process.isAlive && !listening(containerId)) SystemClock.sleep(50)
        if (!process.isAlive || !listening(containerId)) {
            LinuxRuntime.terminate(process)
            log("VirGL renderer failed to start; using software rendering\n${logFile.takeIf { it.isFile }?.readText()?.takeLast(2000).orEmpty()}")
            return false
        }
        servers[containerId] = process
        log("VirGL renderer started for $containerId")
        return true
    }

    fun stop(containerId: String) {
        servers.remove(containerId)?.let(LinuxRuntime::terminate)
    }

    fun stopAll() = servers.keys.toList().forEach(::stop)

    /** Environment of container processes: Turnip + Zink, virpipe while the renderer runs, otherwise llvmpipe. */
    fun environment(containerId: String): List<String> = environmentFor(containerId, when {
        usesTurnip(containerId) -> LinuxGpuMode.TURNIP
        running(containerId) -> LinuxGpuMode.HARDWARE
        else -> LinuxGpuMode.SOFTWARE
    })

    /** The environment that draws with [mode]; VirGL needs its renderer running ([ensureFor]). */
    fun environmentFor(containerId: String, mode: LinuxGpuMode): List<String> = (when (mode) {
        LinuxGpuMode.TURNIP -> listOf(
            "VK_ICD_FILENAMES=${LinuxCatalog.TURNIP_ICD}",
            "GALLIUM_DRIVER=zink",
            // Xvfb has no DRI3; present through CPU-visible images (XPutImage).
            "MESA_VK_WSI_DEBUG=sw",
            "LIBGL_KOPPER_DRI2=true",
        )
        LinuxGpuMode.HARDWARE -> listOf(
            "GALLIUM_DRIVER=virpipe",
            // virgl on a GLES host offers a compatibility profile below what
            // desktop applications ask for; the core features are there.
            "MESA_GL_VERSION_OVERRIDE=4.3COMPAT",
            "MESA_GLSL_VERSION_OVERRIDE=430",
            "MESA_GLES_VERSION_OVERRIDE=3.2",
        )
        LinuxGpuMode.SOFTWARE -> listOf("GALLIUM_DRIVER=llvmpipe")
    }) + (if (mode != LinuxGpuMode.SOFTWARE) listOf(
        "MOZ_WEBRENDER=1", "MOZ_ACCELERATED=1", "GSK_RENDERER=gl",
        "QSG_RHI_BACKEND=opengl", "QSG_RHI_PREFER_SOFTWARE_RENDERER=0",
        "QT_WIDGETS_RHI=1", "QT_WIDGETS_RHI_BACKEND=opengl",
    ) else emptyList()) +
        (if (mode == LinuxGpuMode.TURNIP) LinuxGpuRuntime.environment(LinuxPaths.rootfs(containerId)) else emptyList())

    /** The GPU path this device and [containerId] can use, before any setting: Turnip where built, else VirGL. */
    fun candidate(containerId: String): LinuxGpuMode? = when {
        turnipInstalled(containerId) -> LinuxGpuMode.TURNIP
        available -> LinuxGpuMode.HARDWARE
        else -> null
    }

    /** Starts the VirGL renderer of [containerId] for a test, whatever the setting; false when it cannot run. */
    @Synchronized
    fun ensureFor(containerId: String, log: (String) -> Unit): Boolean {
        if (running(containerId)) return true
        stop(containerId)
        if (!available) return false
        return startServer(containerId, log)
    }

    /**
     * Settings plus the live renderer state, for the Linux settings screens:
     * "containers" maps each container id to its own settings and its
     * effective "gpuEffective".
     */
    fun status(): JSONObject = LinuxSettings.read()
        .put("containers", JSONObject().apply {
            LinuxPaths.containers.listFiles().orEmpty().filter { it.isDirectory }.forEach { dir ->
                runCatching {
                    val effective = when {
                        usesTurnip(dir.name) -> LinuxGpuMode.TURNIP
                        running(dir.name) -> LinuxGpuMode.HARDWARE
                        else -> LinuxGpuMode.SOFTWARE
                    }
                    put(dir.name, LinuxSettings.readContainer(dir.name).put("gpuEffective", effective.id)
                        .put("wmEffective", LinuxSettings.windowManager(dir.name).id)
                        // The experimental KDE Plasma desktop session (LinuxDesktopSessions.PLASMA).
                        .put("plasmaInstalled", File(LinuxPaths.rootfs(dir.name), "usr/bin/startplasma-x11").isFile)
                        .put("plasmaPackages", org.json.JSONArray(LinuxDesktopSessions.PLASMA_PACKAGES)))
                }
            }
        })
        .put("hardwareAvailable", available)
        .put("turnipSupported", turnipSupported)
        .put("rendererRunning", org.json.JSONArray(servers.keys.filter(::running)))
        .put("turnipInstalled", org.json.JSONArray(
            LinuxPaths.containers.listFiles().orEmpty().map { it.name }.filter { runCatching { turnipInstalled(it) }.getOrDefault(false) }))
}
