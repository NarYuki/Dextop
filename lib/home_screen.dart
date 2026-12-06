part of 'main.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({
    required this.themeMode,
    required this.onThemeModeChanged,
    this.desktopWindow = false,
    this.linuxOnly = false,
    this.onStartSetup,
    super.key,
  });

  final ThemeMode themeMode;
  final ValueChanged<ThemeMode> onThemeModeChanged;
  final bool desktopWindow;

  /// Dextop's setup was skipped for Linux only: the desktop features stay locked.
  final bool linuxOnly;

  /// Opens Dextop's full setup from the Linux-only home.
  final VoidCallback? onStartSetup;

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _MultiTouchUpgradeFlow extends StatefulWidget {
  const _MultiTouchUpgradeFlow();

  @override
  State<_MultiTouchUpgradeFlow> createState() => _MultiTouchUpgradeFlowState();
}

class _MultiTouchUpgradeFlowState extends State<_MultiTouchUpgradeFlow> {
  static const channel = MethodChannel('app.freedextop/display');
  var step = 0;
  final gesturePointers = <int, Offset>{};
  var gestureTriggered = false;

  ({String title, String body, String landscape, String portrait, String close})
  _copy(BuildContext context) {
    final l = AppLocalizations.of(context);
    return (
      title: l.multiTouchUpgradeTitle,
      body: l.multiTouchUpgradeBody,
      landscape: l.multiTouchUpgradeLandscape,
      portrait: l.multiTouchUpgradePortrait,
      close: l.multiTouchUpgradeClose,
    );
  }

  Future<void> applyOrientation() => SystemChrome.setPreferredOrientations(
    step == 0
        ? const [
            DeviceOrientation.landscapeLeft,
            DeviceOrientation.landscapeRight,
          ]
        : const [DeviceOrientation.portraitUp],
  );

  @override
  void initState() {
    super.initState();
    SystemChrome.setEnabledSystemUIMode(SystemUiMode.immersiveSticky);
    applyOrientation();
  }

  void handlePointerDown(PointerDownEvent event) {
    gesturePointers[event.pointer] = event.position;
    // Touch hardware can report an extra contact while three fingers are
    // already on the glass.  The real overlay accepts the gesture in that
    // situation, so the tutorial must not require an exact pointer count.
    if (gesturePointers.length >= 3) gestureTriggered = false;
  }

  void handlePointerMove(PointerMoveEvent event) {
    if (gestureTriggered || gesturePointers.length < 3) return;
    final origin = gesturePointers[event.pointer];
    if (origin == null) return;
    final delta = event.position - origin;
    final valid = step == 0
        ? origin.dx <= 140 && delta.dx >= 90 && delta.dx.abs() > delta.dy.abs()
        : origin.dy <= 140 && delta.dy >= 90 && delta.dy.abs() > delta.dx.abs();
    if (!valid) return;
    gestureTriggered = true;
    unawaited(channel.invokeMethod<void>('showOverlayDemo'));
  }

  void handlePointerEnd(PointerEvent event) {
    gesturePointers.remove(event.pointer);
  }

  Future<void> finish() async {
    await channel.invokeMethod<void>('hideOverlayDemo');
    await SystemChrome.setPreferredOrientations(DeviceOrientation.values);
    await SystemChrome.setEnabledSystemUIMode(SystemUiMode.edgeToEdge);
    if (mounted) Navigator.pop(context);
  }

  @override
  void dispose() {
    channel.invokeMethod<void>('hideOverlayDemo');
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final copy = _copy(context);
    final horizontal = step == 0;
    return PopScope(
      canPop: false,
      child: Scaffold(
        body: Listener(
          behavior: HitTestBehavior.opaque,
          onPointerDown: handlePointerDown,
          onPointerMove: handlePointerMove,
          onPointerUp: handlePointerEnd,
          onPointerCancel: handlePointerEnd,
          child: SafeArea(
            child: Padding(
              padding: const EdgeInsets.all(28),
              child: Column(
                children: [
                  Text(
                    copy.title,
                    textAlign: TextAlign.center,
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  if (copy.body.isNotEmpty) ...[
                    const SizedBox(height: 6),
                    Text(copy.body, textAlign: TextAlign.center),
                  ],
                  const SizedBox(height: 12),
                  Expanded(
                    child: _ThreeFingerGestureDemo(
                      label: horizontal ? copy.landscape : copy.portrait,
                      direction: horizontal ? Axis.horizontal : Axis.vertical,
                    ),
                  ),
                  const SizedBox(height: 10),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      if (step > 0) ...[
                        M3EButton.outlined(
                          onPressed: () async {
                            await channel.invokeMethod<void>('hideOverlayDemo');
                            gesturePointers.clear();
                            gestureTriggered = false;
                            setState(() => step = 0);
                            await applyOrientation();
                          },
                          icon: const Icon(M3EIcons.arrow_back_rounded),
                          label: Text(localText(context, 'uiBack')),
                        ),
                        const SizedBox(width: 16),
                      ],
                      Text('${step + 1} / 2'),
                      const SizedBox(width: 24),
                      M3EButton.filled(
                        onPressed: () async {
                          if (step == 0) {
                            await channel.invokeMethod<void>('hideOverlayDemo');
                            gesturePointers.clear();
                            gestureTriggered = false;
                            setState(() => step = 1);
                            await applyOrientation();
                          } else {
                            await finish();
                          }
                        },
                        icon: Icon(
                          horizontal
                              ? M3EIcons.arrow_forward_rounded
                              : M3EIcons.check_rounded,
                        ),
                        label: Text(
                          horizontal
                              ? (localText(context, 'uiNext'))
                              : copy.close,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _ThreeFingerGestureDemo extends StatefulWidget {
  const _ThreeFingerGestureDemo({required this.label, required this.direction});
  final String label;
  final Axis direction;

  @override
  State<_ThreeFingerGestureDemo> createState() =>
      _ThreeFingerGestureDemoState();
}

class _ThreeFingerGestureDemoState extends State<_ThreeFingerGestureDemo>
    with SingleTickerProviderStateMixin {
  late final AnimationController controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 1500),
  )..repeat();
  late final Animation<double> progress = CurvedAnimation(
    parent: controller,
    curve: const Interval(0.08, 0.68, curve: Curves.easeInOutCubic),
  );
  late final Animation<double> opacity = TweenSequence<double>([
    TweenSequenceItem(
      tween: Tween(
        begin: 0.0,
        end: 0.72,
      ).chain(CurveTween(curve: Curves.easeOut)),
      weight: 8,
    ),
    TweenSequenceItem(tween: ConstantTween(0.72), weight: 62),
    TweenSequenceItem(
      tween: Tween(
        begin: 0.72,
        end: 0.0,
      ).chain(CurveTween(curve: Curves.easeInOut)),
      weight: 22,
    ),
    TweenSequenceItem(tween: ConstantTween(0.0), weight: 8),
  ]).animate(controller);

  @override
  void dispose() {
    controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 4),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text(
            widget.label,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.titleLarge,
          ),
          const SizedBox(height: 18),
          Expanded(
            child: AnimatedBuilder(
              animation: progress,
              builder: (context, _) => LayoutBuilder(
                builder: (context, constraints) {
                  const fingerSize = 64.0;
                  const fingerGap = 18.0;
                  const groupSize = fingerSize * 3 + fingerGap * 2;
                  const edgeInset = 20.0;
                  final travel = widget.direction == Axis.horizontal
                      ? (constraints.maxWidth - fingerSize - edgeInset * 2)
                            .clamp(0.0, double.infinity)
                      : (constraints.maxHeight - fingerSize - edgeInset * 2)
                            .clamp(0.0, double.infinity);
                  final offset = travel * progress.value;
                  return Stack(
                    children: List.generate(3, (index) {
                      final left = widget.direction == Axis.horizontal
                          ? edgeInset + offset
                          : constraints.maxWidth / 2 -
                                groupSize / 2 +
                                index * (fingerSize + fingerGap);
                      final top = widget.direction == Axis.vertical
                          ? edgeInset + offset
                          : constraints.maxHeight / 2 -
                                groupSize / 2 +
                                index * (fingerSize + fingerGap);
                      return Positioned(
                        left: left,
                        top: top,
                        child: Opacity(
                          opacity: opacity.value,
                          child: Container(
                            width: fingerSize,
                            height: fingerSize,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              border: Border.all(
                                color: colors.primary,
                                width: 3,
                              ),
                              color: colors.primaryContainer.withValues(
                                alpha: .5,
                              ),
                            ),
                          ),
                        ),
                      );
                    }),
                  );
                },
              ),
            ),
          ),
        ],
      ),
    );
  }
}

enum _HomeOrientationMode { automatic, landscape, portrait }

class _HomeScreenState extends State<HomeScreen> with WidgetsBindingObserver {
  void mutate(VoidCallback change) => setState(change);
  final bridge = NativeBridge();
  var page = 0;
  var profiles = <DisplayProfile>[];
  var profile = DisplayProfile(
    currentLocalizations().uiTerminalResolution,
    '240 dpi',
    1920,
    1080,
    240,
    M3EIcons.smartphone_rounded,
    id: 'device',
    isDevice: true,
  );
  var deviceProfileInitialized = false;
  // Kept independent from saved resolution profiles: this is a workspace
  // presentation preference, applied only after a profile has been resolved.
  var workspaceMagnificationPercent = 100;
  var magnifyWindowsWithDisplay = false;
  var orientationMode = _HomeOrientationMode.landscape;
  var secure = false;
  String mirrorBackend = 'virtual_display';
  String castMode = 'simple';
  String windowManager = 'dextop_book';
  bool experimentalWindowManagerEnabled = false;
  var loading = true;
  var active = false;
  var inputDegraded = false;
  var autoConnected = false;
  var autoActive = false;
  var autoMode = '';
  var stopping = false;
  Timer? sessionStateTimer;
  var stopStatusPollActive = false;
  var shizukuInstalled = false;
  var shizukuRunning = false;
  var embeddedReconnecting = false;
  var shizukuGranted = false;
  var privilegeTransitionDialogVisible = false;
  String privilegeProvider = 'stellar';
  String privilegeProviderName = 'Stellar';
  var releaseCheckStarted = false;
  var releaseChecking = false;
  var releaseCheckSucceeded = false;
  String? fetchedReleaseVersion;
  String? latestReleaseVersion;
  String? latestReleaseUrl;
  String? releaseCheckError;
  DateTime? releaseCheckedAt;

  /// GitHub builds only: also offer pre-releases (betas) as updates.
  var receivePreReleases = false;
  AppUpdateInfo? playUpdateInfo;
  // Product flavors live on the Android side. A Gradle BuildConfig field is
  // not a Dart --define, so String.fromEnvironment would always fall back to
  // GitHub in normal Play builds. Populate this from the native status map.
  String distributionChannel = 'github';
  bool get isPlayDistribution => distributionChannel == 'play';
  bool get updateAvailable => latestReleaseVersion != null;
  var secureSettingsGranted = false;
  String? error;
  String manufacturer = '';
  String model = '';
  String androidVersion = '';
  String appVersion = '';
  String desktopMode = '';
  var recovery = <String, dynamic>{};
  var androidRepair = <String, dynamic>{};
  var androidRepairCompleted = false;
  var workspaceExpanded = false;
  var carCompanionInstalled = false;
  var homeWorkspaces = <Map<String, dynamic>>[];
  var homeApps = <String, Map<String, dynamic>>{};
  var homeAppsLoading = false;
  String desktopSettingsSection = 'display';
  StreamSubscription<bool?>? pinResultSubscription;
  StreamSubscription<void>? shortcutActionSubscription;
  bool homeInitialized = false;
  bool shortcutActionPending = false;
  bool shortcutActionRunning = false;
  Map<String, dynamic>? pendingShortcutRequest;

  @override
  void initState() {
    super.initState();
    if (widget.linuxOnly) {
      page = 1;
      desktopSettingsSection = 'about';
    }
    WidgetsBinding.instance.addObserver(this);
    WidgetsBinding.instance.addPostFrameCallback(
      (_) => _initializeDeviceProfile(),
    );
    _initializeHome();
    // Android Auto is a separate Activity, so Flutter does not receive a
    // lifecycle callback when its source/session changes. Poll only the
    // lightweight native session state to keep the hero card authoritative.
    sessionStateTimer = Timer.periodic(
      const Duration(milliseconds: 700),
      (_) => _refreshSessionState(),
    );
    _loadHomeSelections();
    pinResultSubscription = NativeBridge.pinResults.listen(_showPinResult);
    shortcutActionSubscription = NativeBridge.shortcutActions.listen(
      (_) => _consumeShortcutAction(),
    );
    AppAnalytics.screen('home');
  }

  Future<void> _loadHomeSelections() async {
    final preferences = await SharedPreferences.getInstance();
    if (mounted) {
      setState(() {
        secure = preferences.getBool('secure_display') ?? false;
        receivePreReleases = preferences.getBool(_preReleasesKey) ?? false;
        final savedOrientation = preferences.getString('home_orientation_mode');
        orientationMode = switch (savedOrientation) {
          'automatic' => _HomeOrientationMode.automatic,
          'portrait' => _HomeOrientationMode.portrait,
          'landscape' => _HomeOrientationMode.landscape,
          // Preserve the setting used by builds before automatic orientation
          // was introduced.
          _ =>
            (preferences.getBool('home_portrait') ?? false)
                ? _HomeOrientationMode.portrait
                : _HomeOrientationMode.landscape,
        };
        mirrorBackend =
            preferences.getString('mirror_backend') ?? 'virtual_display';
        castMode = preferences.getString('cast_mode') ?? 'simple';
        experimentalWindowManagerEnabled =
            preferences.getBool('experimental_dextop_window_manager') ?? false;
        windowManager = effectiveWindowManager(
          preferences.getString('window_manager') ?? 'dextop_book',
          experimentalWindowManagerEnabled,
        );
        workspaceMagnificationPercent =
            (preferences.getInt('desktop_workspace_magnification_percent') ??
                    100)
                .clamp(100, 200);
        magnifyWindowsWithDisplay =
            preferences.getBool('desktop_magnify_windows_with_display') ??
            false;
      });
    }
  }

  Future<void> setHomeOrientation(_HomeOrientationMode value) async {
    mutate(() => orientationMode = value);
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString('home_orientation_mode', value.name);
    if (value != _HomeOrientationMode.automatic) {
      await preferences.setBool(
        'home_portrait',
        value == _HomeOrientationMode.portrait,
      );
    }
  }

  bool resolveHomePortrait() => switch (orientationMode) {
    _HomeOrientationMode.automatic =>
      MediaQuery.orientationOf(context) == Orientation.portrait,
    _HomeOrientationMode.landscape => false,
    _HomeOrientationMode.portrait => true,
  };

  Future<void> setSecureDisplay(bool value) async {
    mutate(() => secure = value);
    final preferences = await SharedPreferences.getInstance();
    await preferences.setBool('secure_display', value);
  }

  Future<void> setMirrorBackend(String value) async {
    mutate(() => mirrorBackend = value);
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString('mirror_backend', value);
  }

  /// Retired Plasma choices use Book. Preserve an explicitly selected Android desktop.
  static String effectiveWindowManager(
    String value,
    bool experimentalEnabled,
  ) => value == 'system' ? 'system' : 'dextop_book';

  Future<void> setWindowManager(String value) async {
    final preferences = await SharedPreferences.getInstance();
    final experimentalEnabled =
        preferences.getBool('experimental_dextop_window_manager') ?? false;
    final effectiveValue = effectiveWindowManager(value, experimentalEnabled);
    mutate(() {
      experimentalWindowManagerEnabled = experimentalEnabled;
      windowManager = effectiveValue;
    });
    await preferences.setString('window_manager', effectiveValue);
    // The running desktop switches immediately; otherwise the choice is
    // picked up when the next session attaches its display.
    await bridge.setWindowManager();
  }

  Future<void> setCastMode(String value) async {
    mutate(() => castMode = value);
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString('cast_mode', value);
  }

  Future<void> setWorkspaceMagnification(int value) async {
    final normalized = value.clamp(100, 200);
    mutate(() => workspaceMagnificationPercent = normalized);
    final preferences = await SharedPreferences.getInstance();
    await preferences.setInt(
      'desktop_workspace_magnification_percent',
      normalized,
    );
    await _applyMagnificationLive();
  }

  Future<void> setMagnifyWindowsWithDisplay(bool value) async {
    mutate(() => magnifyWindowsWithDisplay = value);
    final preferences = await SharedPreferences.getInstance();
    await preferences.setBool('desktop_magnify_windows_with_display', value);
    await _applyMagnificationLive();
  }

  /// A running desktop takes a new magnification in place: starting it again
  /// with the same settings resizes its display instead of rebuilding it.
  Future<void> _applyMagnificationLive() async {
    if (!active || autoActive) return;
    try {
      await bridge.start(
        profile,
        resolveHomePortrait(),
        secure,
        decorations: effectiveDecorations,
        workspaceMagnificationPercent: workspaceMagnificationPercent,
        magnifyWindowsWithDisplay: magnifyWindowsWithDisplay,
      );
    } on PlatformException catch (e) {
      if (mounted) setState(() => error = e.message);
    }
  }

  bool get effectiveDecorations => manufacturer.toLowerCase() != 'samsung';

  Future<void> _initializeHome() async {
    await Future.wait([refresh(), loadHomeWorkspaces(loadIcons: false)]);
    if (mounted) await _showAppUpdatedDialogIfNeeded();
    if (mounted && !releaseCheckStarted) {
      releaseCheckStarted = true;
      unawaited(_checkForUpdates());
    }
    if (mounted) {
      WidgetsBinding.instance.addPostFrameCallback((_) => loadHomeAppIcons());
    }
    // The desktop cannot start before Dextop's setup: tiles and shortcuts wait for it.
    if (mounted && !widget.linuxOnly) await _consumeTileAction();
    if (mounted) {
      homeInitialized = true;
      if (!widget.linuxOnly) await _consumeShortcutAction();
    }
    if (mounted) await _showMultiTouchUpgradeNoticeIfNeeded();
  }

  Future<void> _showAppUpdatedDialogIfNeeded() async {
    const previousVersionKey = 'last_launched_app_version';
    final currentVersion = appVersion.trim().split('+').first;
    if (currentVersion.isEmpty) return;
    final preferences = await SharedPreferences.getInstance();
    final previousVersion = (preferences.getString(previousVersionKey) ?? '')
        .trim()
        .split('+')
        .first;
    // First launch establishes a baseline. Only an actual version change
    // after that baseline shows the update acknowledgement.
    await preferences.setString(previousVersionKey, currentVersion);
    if (previousVersion.isEmpty ||
        previousVersion == currentVersion ||
        !mounted) {
      return;
    }
    final l = AppLocalizations.of(context);
    final title = l.appUpdatedTitle(currentVersion);
    final message = l.appUpdatedMessage;
    await M3EDialog.show<void>(
      context,
      dialog: Builder(
        builder: (dialogContext) => M3EDialog(
          icon: const Icon(M3EIcons.system_update_rounded),
          title: title,
          content: Text(message),
          actions: [
            M3EButton.filled(
              onPressed: () => Navigator.pop(dialogContext),
              child: Text(AppLocalizations.of(context).close),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _showMultiTouchUpgradeNoticeIfNeeded() async {
    const installedVersionKey = 'last_launched_app_version';
    const noticeAcknowledgedKey = 'multi_touch_upgrade_notice_acknowledged';
    final preferences = await SharedPreferences.getInstance();
    final currentVersion = appVersion.trim();
    if (currentVersion.isEmpty) return;
    final noticeAcknowledged =
        preferences.getBool(noticeAcknowledgedKey) ?? false;
    final setupCompleted = preferences.getBool('setup_completed') ?? false;
    final upgradedAcrossGestureChange =
        setupCompleted && _compareVersions(currentVersion, '1.1.0') >= 0;
    await preferences.setString(installedVersionKey, currentVersion);
    if (noticeAcknowledged || !upgradedAcrossGestureChange) return;
    if (!mounted) return;
    await Navigator.of(context).push<void>(
      MaterialPageRoute(
        fullscreenDialog: true,
        builder: (_) => const _MultiTouchUpgradeFlow(),
      ),
    );
    await preferences.setBool(noticeAcknowledgedKey, true);
  }

  int _compareVersions(String left, String right) {
    List<int> parts(String value) => value
        .split('+')
        .first
        .split('.')
        .map((part) => int.tryParse(part) ?? 0)
        .toList(growable: false);
    final leftParts = parts(left);
    final rightParts = parts(right);
    final length = max(leftParts.length, rightParts.length);
    for (var index = 0; index < length; index++) {
      final leftPart = index < leftParts.length ? leftParts[index] : 0;
      final rightPart = index < rightParts.length ? rightParts[index] : 0;
      if (leftPart != rightPart) return leftPart.compareTo(rightPart);
    }
    return 0;
  }

  Future<void> _checkLatestGitHubRelease({bool manual = false}) async {
    if (releaseChecking) {
      return;
    }
    if (mounted) {
      mutate(() {
        releaseChecking = true;
        releaseCheckSucceeded = false;
        releaseCheckError = null;
      });
    }
    HttpClient? client;
    try {
      final status = await bridge.status();
      final current = '${status['appVersion'] ?? ''}'.trim();
      if (current.isEmpty) {
        throw FormatException(currentUiText('uiMissingAppVersion'));
      }
      final preferences = await SharedPreferences.getInstance();
      final preReleases = preferences.getBool(_preReleasesKey) ?? false;
      client = HttpClient()..connectionTimeout = const Duration(seconds: 5);
      // releases/latest never returns pre-releases; the list does.
      final request = await client.getUrl(
        Uri.parse(
          preReleases
              ? 'https://api.github.com/repos/NarYuki/Dextop/releases?per_page=30'
              : 'https://api.github.com/repos/NarYuki/Dextop/releases/latest',
        ),
      );
      request.headers
        ..set(HttpHeaders.acceptHeader, 'application/vnd.github+json')
        ..set(HttpHeaders.userAgentHeader, 'Dextop/$current')
        ..set('X-GitHub-Api-Version', '2022-11-28');
      final response = await request.close().timeout(
        const Duration(seconds: 8),
      );
      if (response.statusCode != HttpStatus.ok) {
        throw HttpException(
          inlineFormat(currentUiText('uiGitHubAPIReturned0'), [
            response.statusCode,
          ]),
        );
      }
      final decoded = jsonDecode(await response.transform(utf8.decoder).join());
      final Map? payload = decoded is List
          ? _newestRelease(decoded)
          : decoded is Map
          ? decoded
          : null;
      if (payload == null) {
        throw FormatException(currentUiText('uiInvalidGitHubResponse'));
      }
      final latest = '${payload['tag_name'] ?? ''}'.replaceFirst(
        RegExp(r'^[vV]'),
        '',
      );
      if (latest.isEmpty) {
        throw FormatException(currentUiText('uiMissingReleaseVersion'));
      }
      final url = '${payload['html_url'] ?? ''}';
      final newer = isNewerRelease(latest, current);
      if (!mounted) return;
      mutate(() {
        fetchedReleaseVersion = latest;
        latestReleaseVersion = newer ? latest : null;
        latestReleaseUrl =
            latestReleaseVersion != null &&
                url.startsWith('https://github.com/')
            ? url
            : null;
        releaseCheckedAt = DateTime.now();
        releaseCheckSucceeded = true;
      });
      if (manual && updateAvailable) await _showUpdateDialog();
    } catch (error) {
      if (mounted) {
        mutate(() {
          releaseCheckSucceeded = false;
          releaseCheckError = '$error';
          releaseCheckedAt = DateTime.now();
        });
      }
    } finally {
      client?.close(force: true);
      if (mounted) mutate(() => releaseChecking = false);
    }
  }

  Future<void> _checkForUpdates({bool manual = false}) => isPlayDistribution
      ? _checkPlayStoreUpdate(manual: manual)
      : _checkLatestGitHubRelease(manual: manual);

  Future<void> _checkPlayStoreUpdate({bool manual = false}) async {
    if (releaseChecking) return;
    mutate(() {
      releaseChecking = true;
      releaseCheckSucceeded = false;
      releaseCheckError = null;
    });
    try {
      final info = await InAppUpdate.checkForUpdate();
      final available =
          info.updateAvailability == UpdateAvailability.updateAvailable;
      if (!mounted) return;
      mutate(() {
        playUpdateInfo = available ? info : null;
        latestReleaseVersion = available
            ? info.availableVersionCode.toString()
            : null;
        latestReleaseUrl = null;
        fetchedReleaseVersion = latestReleaseVersion;
        releaseCheckedAt = DateTime.now();
        releaseCheckSucceeded = true;
      });
      if (manual && updateAvailable) await _showUpdateDialog();
    } catch (error) {
      if (!mounted) return;
      mutate(() {
        playUpdateInfo = null;
        latestReleaseVersion = null;
        releaseCheckSucceeded = false;
        releaseCheckError = '$error';
        releaseCheckedAt = DateTime.now();
      });
    } finally {
      if (mounted) mutate(() => releaseChecking = false);
    }
  }

  Future<void> _showUpdateDialog() async {
    if (!updateAvailable) return;
    final l = AppLocalizations.of(context);
    await M3EDialog.show<void>(
      context,
      dialog: Builder(
        builder: (dialogContext) => M3EDialog(
          icon: const Icon(M3EIcons.system_update_alt_rounded),
          title: isPlayDistribution
              ? currentLocalizations().playUpdateAvailableTitle
              : l.updateAvailableTitle,
          content: Text(
            isPlayDistribution
                ? currentLocalizations().playUpdateAvailableDescription
                : '${l.currentVersion}: $appVersion\n${l.latestVersion}: $latestReleaseVersion',
          ),
          actions: [
            M3EButton.text(
              onPressed: () => Navigator.pop(dialogContext),
              child: Text(l.close),
            ),
            if (latestReleaseUrl != null)
              M3EButton.filled(
                onPressed: () {
                  Navigator.pop(dialogContext);
                  bridge.openUrl(latestReleaseUrl!);
                },
                child: Text(l.openOnGitHub),
              ),
            if (isPlayDistribution && playUpdateInfo != null)
              M3EButton.filled(
                onPressed: () async {
                  Navigator.pop(dialogContext);
                  await _startPlayStoreUpdate();
                },
                child: Text(currentLocalizations().updateNow),
              ),
          ],
        ),
      ),
    );
  }

  Future<void> _startPlayStoreUpdate() async {
    final info = playUpdateInfo;
    if (info == null) return;
    try {
      if (info.immediateUpdateAllowed) {
        await InAppUpdate.performImmediateUpdate();
      } else if (info.flexibleUpdateAllowed) {
        await InAppUpdate.startFlexibleUpdate();
        await InAppUpdate.completeFlexibleUpdate();
      }
    } catch (error) {
      if (!mounted) return;
      mutate(() => releaseCheckError = '$error');
    }
  }

  static const _preReleasesKey = 'update_receive_prereleases';

  /// The newest published release in a GitHub release list, pre-releases included.
  Map? _newestRelease(List releases) {
    Map? newest;
    for (final release in releases) {
      if (release is! Map || release['draft'] == true) continue;
      final tag = '${release['tag_name'] ?? ''}';
      if (tag.isEmpty) continue;
      if (newest == null || isNewerRelease(tag, '${newest['tag_name']}')) {
        newest = release;
      }
    }
    return newest;
  }

  Future<void> _setReceivePreReleases(bool value) async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.setBool(_preReleasesKey, value);
    if (!mounted) return;
    mutate(() => receivePreReleases = value);
    await _checkForUpdates();
  }

  Future<void> _consumeTileAction() async {
    if (!mounted || !await bridge.consumeTileAction()) return;
    await loadHomeWorkspaces();
    final preferences = await SharedPreferences.getInstance();
    final lastId = preferences.getString('last_workspace_id');
    final matches = homeWorkspaces.where((item) => '${item['id']}' == lastId);
    if (matches.isNotEmpty) {
      await launchHomeWorkspace(matches.first);
    } else if (mounted) {
      setState(() => workspaceExpanded = true);
    }
  }

  /// Applies a launcher shortcut or display tile tap. Both toggle the
  /// session: start the display with the saved settings, or stop a running one.
  Future<void> _consumeShortcutAction() async {
    shortcutActionPending = true;
    await _drainShortcutActions();
  }

  Future<void> _drainShortcutActions() async {
    if (!mounted ||
        widget.linuxOnly ||
        !homeInitialized ||
        loading ||
        stopping ||
        shortcutActionRunning) {
      return;
    }
    shortcutActionRunning = true;
    try {
      while (mounted && shortcutActionPending && !loading && !stopping) {
        // A resume may race native startup or shutdown. Use fresh state before toggling.
        await refresh();
        if (!mounted || loading || stopping) break;
        shortcutActionPending = false;
        final request =
            pendingShortcutRequest ?? await bridge.consumeShortcutAction();
        if (!mounted) return;
        if (request == null) continue;
        // Another operation may begin while the native action is being consumed.
        // Keep its payload until we can actually perform the toggle.
        pendingShortcutRequest = request;
        if (loading || stopping) {
          shortcutActionPending = true;
          break;
        }
        pendingShortcutRequest = null;
        await toggleDisplay();
        if (mounted &&
            request['closeAfterStart'] == true &&
            active &&
            !widget.desktopWindow) {
          await bridge.finishActivity();
        }
      }
    } on PlatformException catch (e) {
      if (mounted) setState(() => error = e.message ?? e.code);
    } finally {
      shortcutActionRunning = false;
    }
  }

  void _showPinResult(bool? pinned) {
    if (!mounted || pinned == null) return;
    final l = AppLocalizations.of(context);
    _showShortcutMessage(pinned ? l.uiShortcutAdded : l.uiShortcutDismissed);
  }

  Future<void> addHomeScreenShortcut() async {
    final l = AppLocalizations.of(context);
    try {
      await bridge.pinShortcut();
    } on PlatformException catch (e) {
      if (!mounted) return;
      _showShortcutMessage(
        e.code == 'shortcut_unsupported'
            ? l.uiShortcutUnsupported
            : l.uiShortcutFailed(e.message ?? e.code),
      );
    }
  }

  void _showShortcutMessage(String message) {
    M3ESnackbar.show(context, message: message);
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    _initializeDeviceProfile();
  }

  void _initializeDeviceProfile() {
    if (deviceProfileInitialized) return;
    final views = WidgetsBinding.instance.platformDispatcher.views;
    if (views.isEmpty) return;
    final physical = views.first.physicalSize;
    final width = physical.width.round();
    final height = physical.height.round();
    if (width < 480 || height < 480) {
      Future<void>.delayed(Duration(milliseconds: 100), () {
        if (mounted) _initializeDeviceProfile();
      });
      return;
    }
    final landscapeWidth = width > height ? width : height;
    final landscapeHeight = width > height ? height : width;
    // Choose a readable density for the initial device profile. A density
    // saved by the user takes precedence on subsequent launches.
    final deviceDensity = (160 + (views.first.devicePixelRatio * 24))
        .round()
        .clamp(160, 320);
    final deviceProfile = DisplayProfile(
      '${currentLocalizations().automaticResolution} ($landscapeWidth × $landscapeHeight)',
      '$deviceDensity dpi',
      landscapeWidth,
      landscapeHeight,
      deviceDensity,
      M3EIcons.smartphone_rounded,
      id: 'device',
      isDevice: true,
    );
    profiles = [deviceProfile];
    profile = deviceProfile;
    deviceProfileInitialized = true;
    _loadProfiles(deviceProfile, deviceDensity);
  }

  Future<void> _loadProfiles(
    DisplayProfile deviceProfile,
    int defaultDeviceDensity,
  ) async {
    final prefs = await SharedPreferences.getInstance();
    final deviceDpi = defaultDeviceDensity;
    final device = DisplayProfile(
      deviceProfile.name,
      '$deviceDpi dpi',
      deviceProfile.width,
      deviceProfile.height,
      deviceDpi,
      deviceProfile.icon,
      id: 'device',
      isDevice: true,
    );
    final custom = <DisplayProfile>[];
    try {
      final decoded = jsonDecode(
        prefs.getString('custom_resolution_profiles') ?? '[]',
      ) as List<dynamic>;
      custom.addAll(
        decoded.map(
          (item) =>
              DisplayProfile.fromJson(Map<String, dynamic>.from(item as Map)),
        ),
      );
    } catch (_) {
      await prefs.remove('custom_resolution_profiles');
    }
    final selectedId = prefs.getString('selected_resolution_id') ?? 'device';
    if (!mounted) return;
    setState(() {
      profiles = [device, ...custom];
      profile =
          profiles.where((item) => item.id == selectedId).firstOrNull ?? device;
    });
  }

  Future<void> _saveProfiles() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('device_resolution_dpi');
    await prefs.setString(
      'custom_resolution_profiles',
      jsonEncode(
        profiles
            .where((item) => !item.isDevice)
            .map((item) => item.toJson())
            .toList(),
      ),
    );
    await prefs.setString('selected_resolution_id', profile.id);
  }

  @override
  void dispose() {
    sessionStateTimer?.cancel();
    pinResultSubscription?.cancel();
    shortcutActionSubscription?.cancel();
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      refresh();
      _consumeTileAction();
      _consumeShortcutAction();
      if (profiles.isNotEmpty) {
        _loadProfiles(profiles.first, profiles.first.density);
      }
    }
  }

  @override
  void didChangeMetrics() {
    // Foldables and tri-folds can replace the app view with a different
    // physical size without restarting Flutter. Rebuild the device profile so
    // Home reflects the current panel's resolution and calculated DPI.
    deviceProfileInitialized = false;
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) _initializeDeviceProfile();
    });
  }

  Future<void> refresh() async {
    try {
      var value = await bridge.status();
      for (
        var attempt = 0;
        attempt < 8 && value['shizukuRunning'] != true;
        attempt++
      ) {
        await Future<void>.delayed(Duration(milliseconds: 250));
        value = await bridge.status();
      }
      if (value['shizukuGranted'] == true && value['privileged'] != true) {
        await bridge.requestShizuku();
        value = await bridge.status();
      }
      final recoveryValue = await bridge.recovery();
      final repairValue = await bridge.repairState();
      if (recoveryValue['phase'] == 'paused') {
        repairValue['required'] = false;
        repairValue['pausedByUser'] = true;
      }
      if (!mounted) return;
      setState(() {
        active = value['active'] == true;
        inputDegraded = value['inputDegraded'] == true;
        autoConnected = value['autoConnected'] == true;
        autoActive = value['autoActive'] == true;
        autoMode = value['autoMode'] as String? ?? '';
        carCompanionInstalled = value['carCompanionInstalled'] == true;
        if (!carCompanionInstalled && desktopSettingsSection == 'auto') {
          desktopSettingsSection = widget.linuxOnly ? 'about' : 'display';
        }
        stopping = value['stopping'] == true;
        // Keyboard theme editing changes the native laptop overlay while it
        // is being rendered. Leave that page when a session becomes active;
        // the settings entry is also disabled below for the whole session.
        shizukuInstalled = value['shizukuInstalled'] == true;
        shizukuRunning = value['shizukuRunning'] == true;
        embeddedReconnecting = value['embeddedReconnecting'] == true;
        shizukuGranted = value['shizukuGranted'] == true;
        privilegeProvider = '${value['privilegeProvider'] ?? 'stellar'}';
        privilegeProviderName =
            '${value['privilegeProviderName'] ?? 'Stellar'}';
        distributionChannel = '${value['distributionChannel'] ?? 'github'}';
        secureSettingsGranted = value['privileged'] == true;
        manufacturer = '${value['manufacturer'] ?? ''}';
        model = '${value['model'] ?? ''}';
        androidVersion = '${value['androidVersion'] ?? ''}';
        appVersion = '${value['appVersion'] ?? ''}';
        desktopMode = '${value['desktopMode'] ?? ''}';
        recovery = recoveryValue;
        androidRepair = repairValue;
        loading = false;
        error = null;
      });
      _schedulePrivilegeTransition(value);
      if (stopping) unawaited(_pollStopCompletion());
    } on PlatformException catch (e) {
      if (!mounted) return;
      setState(() {
        loading = false;
        error = e.message;
      });
    } finally {
      if (shortcutActionPending) unawaited(_drainShortcutActions());
    }
  }

  void _schedulePrivilegeTransition(Map<String, dynamic> value) {
    // Linux only runs with app permissions: nothing asks for privilege until setup.
    if (widget.linuxOnly) return;
    if (privilegeTransitionDialogVisible || !mounted) return;
    final required =
        value['externalPrivilegeAuthorizationRequired'] == true ||
        value['embeddedPrivilegeSetupRequired'] == true ||
        value['privilegeProviderSelectionRequired'] == true;
    if (!required) return;
    privilegeTransitionDialogVisible = true;
    WidgetsBinding.instance.addPostFrameCallback((_) async {
      if (!mounted) return;
      try {
        if (value['embeddedPrivilegeSetupRequired'] == true) {
          await _showEmbeddedPrivilegeSetup();
        } else {
          await _showExternalPrivilegeAuthorization(value);
        }
      } finally {
        privilegeTransitionDialogVisible = false;
      }
    });
  }

  Future<void> _showExternalPrivilegeAuthorization(
    Map<String, dynamic> value,
  ) async {
    final l = AppLocalizations.of(context);
    final providers = (value['privilegeProviders'] as List? ?? const [])
        .whereType<Map>()
        .map((item) => Map<String, dynamic>.from(item))
        .toList();
    if (providers.isEmpty) return;
    final needsChoice = value['privilegeProviderSelectionRequired'] == true;
    final selectedId = needsChoice
        ? await M3EDialog.show<String>(
            context,
            barrierDismissible: false,
            dialog: PopScope(
              canPop: false,
              child: Builder(
                builder: (dialogContext) => M3EDialog(
                  icon: const Icon(M3EIcons.admin_panel_settings_rounded),
                  title: l.setupProviderChoiceTitle,
                  content: Column(
                    mainAxisSize: MainAxisSize.min,
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Text(l.setupProviderChoiceDescription),
                      const SizedBox(height: 18),
                      for (var i = 0; i < providers.length; i++) ...[
                        if (i > 0) const SizedBox(height: 10),
                        M3EButton.filled(
                          size: M3EButtonSize.md,
                          onPressed: () => Navigator.pop(
                            dialogContext,
                            '${providers[i]['id']}',
                          ),
                          child: Text('${providers[i]['name']}'),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
            ),
          )
        : '${value['privilegeProviderId']}';
    if (selectedId == null || !mounted) return;
    if (needsChoice) await bridge.selectPrivilegeProvider(selectedId);
    var current = await bridge.status();
    if (current['shizukuRunning'] == true) {
      await bridge.requestShizuku();
    } else {
      await bridge.openShizuku();
    }
    current = await bridge.status();
    if (mounted && current['shizukuGranted'] == true) await refresh();
  }

  Future<void> _showEmbeddedPrivilegeSetup() async {
    await Navigator.of(context).push<void>(
      MaterialPageRoute(
        builder: (_) => EmbeddedBinderSetupPage(onConnected: refresh),
      ),
    );
    if (mounted) await refresh();
  }

  Future<void> _refreshSessionState() async {
    if (!mounted || loading) return;
    try {
      final value = await bridge.sessionState();
      if (!mounted) return;
      final nextActive = value['active'] == true;
      final nextInputDegraded = value['inputDegraded'] == true;
      final nextAutoActive = value['autoActive'] == true;
      final nextAutoMode = value['autoMode'] as String? ?? '';
      final nextAutoConnected = value['autoConnected'] == true;
      final nextStopping = value['stopping'] == true;
      if (active == nextActive &&
          inputDegraded == nextInputDegraded &&
          autoActive == nextAutoActive &&
          autoMode == nextAutoMode &&
          autoConnected == nextAutoConnected &&
          stopping == nextStopping) {
        return;
      }
      setState(() {
        active = nextActive;
        inputDegraded = nextInputDegraded;
        autoActive = nextAutoActive;
        autoMode = nextAutoMode;
        autoConnected = nextAutoConnected;
        stopping = nextStopping;
      });
    } catch (_) {
      // A transient binder loss must not make the UI invent a stopped or
      // Auto-only session; the full refresh path remains authoritative.
    }
  }

  Future<void> loadHomeWorkspaces({bool loadIcons = true}) async {
    final preferences = await SharedPreferences.getInstance();
    var decoded = <dynamic>[];
    try {
      decoded = jsonDecode(preferences.getString('workspaces') ?? '[]') as List;
    } catch (_) {
      decoded = [];
    }
    if (!mounted) return;
    setState(() {
      homeWorkspaces = decoded
          .map((item) => Map<String, dynamic>.from(item as Map))
          .toList();
    });
    if (loadIcons) await loadHomeAppIcons();
  }

  Future<void> loadHomeAppIcons() async {
    if (homeAppsLoading) return;
    setState(() => homeAppsLoading = true);
    try {
      final rawApps = await bridge.apps();
      if (!mounted) return;
      setState(() {
        homeApps = {
          for (final item in rawApps)
            '${(item as Map)['package']}': Map<String, dynamic>.from(item),
        };
        homeAppsLoading = false;
      });
    } catch (_) {
      if (mounted) setState(() => homeAppsLoading = false);
    }
  }

  Future<void> launchHomeWorkspace(Map<String, dynamic> workspace) async {
    final packages = (workspace['apps'] as List).cast<String>();
    final positions = workspace['positions'] is Map
        ? Map<String, dynamic>.from(workspace['positions'] as Map)
        : <String, dynamic>{};
    final savedBounds = workspace['bounds'] is Map
        ? Map<String, dynamic>.from(workspace['bounds'] as Map)
        : <String, dynamic>{};
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString('last_workspace_id', '${workspace['id']}');
    if (!await ensureDesktopRunning()) return;
    // The decorated Android Auto mode owns a real freeform display. Let the
    // native workspace engine launch and resize the complete layout there;
    // launching packages one by one from Flutter only supplies ActivityOptions
    // bounds and cannot reliably reposition an existing DeX task.
    if (await bridge.launchAutoWorkspace('${workspace['id']}')) return;
    for (var index = 0; index < packages.length; index++) {
      final position = positions[packages[index]] as String?;
      final exactBounds = savedBounds[packages[index]];
      final column = index % 2;
      final row = (index ~/ 2).clamp(0, 1);
      await bridge.launchApp(
        packages[index],
        position: exactBounds is List ? null : position,
        bounds: exactBounds is List && exactBounds.length == 4
            ? exactBounds.cast<int>()
            : position == null
            ? [column * 960, row * 540, (column + 1) * 960, (row + 1) * 540]
            : null,
      );
      await Future<void>.delayed(Duration(milliseconds: 350));
    }
  }

  Future<void> connect() async {
    if (privilegeProvider == 'embedded') {
      if (!shizukuRunning) {
        await _showEmbeddedPrivilegeSetup();
        return;
      }
      setState(() => loading = true);
      try {
        await bridge.requestShizuku();
        await refresh();
      } finally {
        if (mounted) setState(() => loading = false);
      }
      return;
    }
    if (!shizukuInstalled || !shizukuRunning) {
      await bridge.openShizuku();
      return;
    }
    setState(() => loading = true);
    try {
      await bridge.requestShizuku();
      await refresh();
    } on PlatformException catch (e) {
      if (!mounted) return;
      setState(() {
        loading = false;
        error = e.message;
      });
    }
  }

  Future<void> toggleDisplay() async {
    if (loading || stopping) return;
    // Do not create a second phone-side session while Android Auto owns its
    // independent virtual display. Auto-only can still be stopped through the
    // dedicated Auto stop action in the hero card.
    if (autoActive && !active) return;
    if (!active && !autoActive && recovery['recoverable'] == true) return;
    setState(() {
      loading = true;
      error = null;
    });
    try {
      if (active) {
        await bridge.stop();
        // Refresh once after the native stop request so the user immediately
        // sees the cleanup state before the polling loop waits for readiness.
        await Future<void>.delayed(const Duration(milliseconds: 350));
        await refresh();
        if (stopping) await _pollStopCompletion();
      } else {
        await bridge.start(
          profile,
          resolveHomePortrait(),
          secure,
          decorations: effectiveDecorations,
          workspaceMagnificationPercent: workspaceMagnificationPercent,
          magnifyWindowsWithDisplay: magnifyWindowsWithDisplay,
        );
        await Future<void>.delayed(const Duration(milliseconds: 350));
        await refresh();
      }
    } on PlatformException catch (e) {
      if (!mounted) return;
      setState(() {
        loading = false;
        error = e.message;
      });
    }
  }

  Future<void> _pollStopCompletion() async {
    if (stopStatusPollActive) return;
    stopStatusPollActive = true;
    try {
      // Display removal and vendor SystemUI restoration are asynchronous.
      // Keep the home action disabled and refresh until native cleanup clears
      // its stopping latch, or until a bounded timeout requires a manual
      // refresh/retry.
      for (var attempt = 0; attempt < 36 && mounted; attempt++) {
        if (!stopping) return;
        await Future<void>.delayed(const Duration(milliseconds: 250));
        await refresh();
      }
    } finally {
      stopStatusPollActive = false;
    }
  }

  Future<bool> ensureDesktopRunning() async {
    if (active) return true;
    // Android Auto sessions are intentionally independent, but the phone-side
    // companion session is temporarily disabled to avoid two owners racing on
    // the shared display specification.
    if (autoActive) return false;
    if (loading ||
        !secureSettingsGranted ||
        !shizukuRunning ||
        !shizukuGranted ||
        recovery['recoverable'] == true) {
      return false;
    }
    setState(() {
      loading = true;
      error = null;
    });
    try {
      await bridge.start(
        profile,
        resolveHomePortrait(),
        secure,
        decorations: effectiveDecorations,
        workspaceMagnificationPercent: workspaceMagnificationPercent,
        magnifyWindowsWithDisplay: magnifyWindowsWithDisplay,
      );
      await Future<void>.delayed(Duration(milliseconds: 450));
      await refresh();
      return active;
    } on PlatformException catch (e) {
      if (mounted) {
        setState(() {
          loading = false;
          error = e.message;
        });
      }
      return false;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.colorScheme;
    if (wideLayout) {
      final extended = MediaQuery.sizeOf(context).width >= 1200;
      return Scaffold(
        backgroundColor: colors.surface,
        body: MediaQuery.removePadding(
          context: context,
          removeTop: widget.desktopWindow,
          child: Row(
            children: [
              NavigationRail(
                backgroundColor: colors.surfaceContainerLow,
                extended: extended,
                minWidth: 76,
                minExtendedWidth: 184,
                labelType: extended
                    ? NavigationRailLabelType.none
                    : NavigationRailLabelType.all,
                useIndicator: true,
                indicatorColor: colors.secondaryContainer,
                indicatorShape: const StadiumBorder(),
                selectedIconTheme: IconThemeData(
                  color: colors.onSecondaryContainer,
                ),
                unselectedIconTheme: IconThemeData(
                  color: colors.onSurfaceVariant,
                ),
                selectedLabelTextStyle: theme.textTheme.labelMedium?.copyWith(
                  color: colors.onSurface,
                  fontWeight: FontWeight.w700,
                ),
                unselectedLabelTextStyle: theme.textTheme.labelMedium?.copyWith(
                  color: colors.onSurfaceVariant,
                ),
                selectedIndex: page,
                onDestinationSelected: selectPage,
                leading: Padding(
                  padding: const EdgeInsets.symmetric(vertical: 16),
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(11),
                    child: Image.asset(
                      'assets/dextop_icon.png',
                      width: 34,
                      height: 34,
                      fit: BoxFit.cover,
                    ),
                  ),
                ),
                destinations: [
                  NavigationRailDestination(
                    icon: const Icon(M3EIcons.space_dashboard_outlined),
                    selectedIcon: const Icon(M3EIcons.space_dashboard_rounded),
                    label: Text(currentLocalizations().home),
                  ),
                  NavigationRailDestination(
                    icon: const PenguinIcon(),
                    selectedIcon: const PenguinIcon(filled: true),
                    label: Text(
                      currentLocalizations().nativePlasmaCategoryLinux,
                    ),
                  ),
                  NavigationRailDestination(
                    icon: _settingsNavigationIcon(M3EIcons.tune_outlined),
                    selectedIcon: _settingsNavigationIcon(
                      M3EIcons.tune_rounded,
                    ),
                    label: Text(currentLocalizations().settings),
                  ),
                ],
              ),
              const M3EDivider(axis: M3EDividerAxis.vertical),
              Expanded(child: pageContent()),
            ],
          ),
        ),
      );
    }
    return Scaffold(
      backgroundColor: colors.surface,
      body: pageContent(),
      bottomNavigationBar: M3ENavigationBar(
        selectedIndex: page,
        onDestinationSelected: selectPage,
        autoLayout: true,
        destinations: [
          M3ENavigationBarDestination(
            icon: const Icon(M3EIcons.home_outlined),
            selectedIcon: const Icon(M3EIcons.home_rounded),
            label: currentLocalizations().home,
          ),
          M3ENavigationBarDestination(
            icon: const PenguinIcon(),
            selectedIcon: const PenguinIcon(filled: true),
            label: currentLocalizations().nativePlasmaCategoryLinux,
          ),
          M3ENavigationBarDestination(
            icon: const Icon(M3EIcons.tune_outlined),
            selectedIcon: const Icon(M3EIcons.tune_rounded),
            badgeDot: updateAvailable,
            label: currentLocalizations().settings,
          ),
        ],
      ),
    );
  }

  /// A tablet-sized window (DeX, a tablet, an unfolded phone, or Dextop's own desktop
  /// in landscape): navigation moves to a rail and pages use the width.
  bool get wideLayout =>
      MediaQuery.sizeOf(context).width >= 840 ||
      (widget.desktopWindow &&
          MediaQuery.orientationOf(context) == Orientation.landscape);

  Widget pageContent() => AnimatedSwitcher(
    duration: const Duration(milliseconds: 350),
    switchInCurve: Curves.easeOutCubic,
    switchOutCurve: Curves.easeInCubic,
    child: switch (page) {
      0 => overview(),
      1 => LinuxPage(
        key: const ValueKey('linux'),
        onSwitchToPlasmaV2: () => setWindowManager('dextop_book'),
        // Linux only: privilege comes with Dextop's full setup, started from Home.
        onSetupPrivilege: widget.linuxOnly ? null : connect,
        privilegeConnectionLabel: privilegeConnectionLabel,
      ),
      _ => settings(),
    },
  );

  void selectPage(int value) {
    setState(() => page = value);
    AppAnalytics.screen(switch (value) {
      0 => 'home',
      1 => 'linux',
      _ => 'settings',
    });
  }

  Widget _settingsNavigationIcon(IconData icon) =>
      M3EBadge(showDot: updateAvailable, child: Icon(icon));
}
