import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:free_dextop/l10n/app_localizations.dart';
import 'package:free_dextop/linux_settings_page.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('app.freedextop/linux');
  const display = MethodChannel('app.freedextop/display');
  final saved = <Map<Object?, Object?>>[];
  var settings = <String, Object?>{};

  setUp(() {
    SharedPreferences.setMockInitialValues({});
    saved.clear();
    settings = {'uiScale': 100, 'gpu': 'turnip', 'uprightWindows': true};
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

  // The page shows an endless progress animation, so pumpAndSettle never returns.
  Future<void> settle(WidgetTester tester) async {
    for (var i = 0; i < 10; i++) {
      await tester.pump(const Duration(milliseconds: 100));
    }
  }

  testWidgets('keeping windows upright can be switched off and on', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(1200, 3200);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    await tester.pumpWidget(
      const MaterialApp(
        locale: Locale('en'),
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: LinuxSettingsPage(),
      ),
    );
    await settle(tester);
    await tester.tap(find.text('Display and graphics'));
    await settle(tester);

    await tester.tap(find.text('Keep windows upright'));
    await settle(tester);
    expect(saved.last, {'uprightWindows': false});

    await tester.tap(find.text('Keep windows upright'));
    await settle(tester);
    expect(saved.last, {'uprightWindows': true});
  });
}
