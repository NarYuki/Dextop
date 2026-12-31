import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:free_dextop/l10n/app_localizations.dart';
import 'package:free_dextop/linux/linux_app_mode.dart';
import 'package:free_dextop/linux_settings_page.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('app.freedextop/linux');
  const display = MethodChannel('app.freedextop/display');
  final saved = <Map<Object?, Object?>>[];

  setUp(() {
    SharedPreferences.setMockInitialValues({});
    saved.clear();
    var settings = <String, Object?>{'uiScale': 100, 'windowBars': 'shown'};
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (call) async {
          switch (call.method) {
            case 'settings':
              return settings;
            case 'setSettings':
              final update =
                  (call.arguments as Map)['settings'] as Map<Object?, Object?>;
              saved.add(update);
              return settings = {...settings, ...update.cast()};
            case 'list':
              return <Object?>[];
            case 'executionMode':
              return 'privileged';
            default:
              return null;
          }
        });
    // Without an answer here the settings page would keep loading.
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(display, (_) async => <String, Object?>{});
  });
  tearDown(() {
    for (final c in [channel, display]) {
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
          .setMockMethodCallHandler(c, null);
    }
  });

  // The settings page shows an endless progress animation, so pumpAndSettle never returns.
  Future<void> settle(WidgetTester tester) async {
    for (var i = 0; i < 10; i++) {
      await tester.pump(const Duration(milliseconds: 100));
    }
  }

  Future<void> open(WidgetTester tester, Widget page) async {
    tester.view.physicalSize = const Size(1200, 4000);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    await tester.pumpWidget(
      MaterialApp(
        locale: const Locale('en'),
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: page,
      ),
    );
    await settle(tester);
  }

  testWidgets('the bars can be hidden for all windows and shown again', (
    tester,
  ) async {
    await open(tester, const LinuxSettingsPage());
    await tester.tap(find.text('Display and graphics'));
    await settle(tester);

    for (final (title, value) in [
      ('Hide the bars', 'hidden'),
      ('Hide the bars, avoid the camera', 'belowCamera'),
      ('Show the bars', 'shown'),
    ]) {
      await tester.tap(find.text(title));
      await settle(tester);
      expect(saved.last, {'windowBars': value});
    }
  });

  testWidgets('an application can choose its own and follow the global one', (
    tester,
  ) async {
    await open(
      tester,
      const LinuxAppModePage(
        container: 'c1',
        desktopId: 'code.desktop',
        name: 'Code',
      ),
    );

    await tester.tap(find.text('Hide the bars'));
    await settle(tester);
    expect(saved.last, {
      'container': 'c1',
      'app': 'code.desktop',
      'appSettings': {'bars': 'hidden'},
    });

    // The display scale above has the same choice; the bars' one comes second.
    await tester.tap(find.text('Use global setting').last);
    await settle(tester);
    expect(saved.last['appSettings'], isEmpty);
  });
}
