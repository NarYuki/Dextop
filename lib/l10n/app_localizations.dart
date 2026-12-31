import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:intl/intl.dart' as intl;

import 'app_localizations_en.dart';
import 'app_localizations_ja.dart';
import 'app_localizations_ko.dart';
import 'app_localizations_pt.dart';
import 'app_localizations_ru.dart';
import 'app_localizations_zh.dart';

// ignore_for_file: type=lint

/// Callers can lookup localized strings with an instance of AppLocalizations
/// returned by `AppLocalizations.of(context)`.
///
/// Applications need to include `AppLocalizations.delegate()` in their app's
/// `localizationDelegates` list, and the locales they support in the app's
/// `supportedLocales` list. For example:
///
/// ```dart
/// import 'l10n/app_localizations.dart';
///
/// return MaterialApp(
///   localizationsDelegates: AppLocalizations.localizationsDelegates,
///   supportedLocales: AppLocalizations.supportedLocales,
///   home: MyApplicationHome(),
/// );
/// ```
///
/// ## Update pubspec.yaml
///
/// Please make sure to update your pubspec.yaml to include the following
/// packages:
///
/// ```yaml
/// dependencies:
///   # Internationalization support.
///   flutter_localizations:
///     sdk: flutter
///   intl: any # Use the pinned version from flutter_localizations
///
///   # Rest of dependencies
/// ```
///
/// ## iOS Applications
///
/// iOS applications define key application metadata, including supported
/// locales, in an Info.plist file that is built into the application bundle.
/// To configure the locales supported by your app, you’ll need to edit this
/// file.
///
/// First, open your project’s ios/Runner.xcworkspace Xcode workspace file.
/// Then, in the Project Navigator, open the Info.plist file under the Runner
/// project’s Runner folder.
///
/// Next, select the Information Property List item, select Add Item from the
/// Editor menu, then select Localizations from the pop-up menu.
///
/// Select and expand the newly-created Localizations item then, for each
/// locale your application supports, add a new item and select the locale
/// you wish to add from the pop-up menu in the Value field. This list should
/// be consistent with the languages listed in the AppLocalizations.supportedLocales
/// property.
abstract class AppLocalizations {
  AppLocalizations(String locale)
    : localeName = intl.Intl.canonicalizedLocale(locale.toString());

  final String localeName;

  static AppLocalizations of(BuildContext context) {
    return Localizations.of<AppLocalizations>(context, AppLocalizations)!;
  }

  static const LocalizationsDelegate<AppLocalizations> delegate =
      _AppLocalizationsDelegate();

  /// A list of this localizations delegate along with the default localizations
  /// delegates.
  ///
  /// Returns a list of localizations delegates containing this delegate along with
  /// GlobalMaterialLocalizations.delegate, GlobalCupertinoLocalizations.delegate,
  /// and GlobalWidgetsLocalizations.delegate.
  ///
  /// Additional delegates can be added by appending to this list in
  /// MaterialApp. This list does not have to be used at all if a custom list
  /// of delegates is preferred or required.
  static const List<LocalizationsDelegate<dynamic>> localizationsDelegates =
      <LocalizationsDelegate<dynamic>>[
        delegate,
        GlobalMaterialLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
      ];

  /// A list of this localizations delegate's supported locales.
  static const List<Locale> supportedLocales = <Locale>[
    Locale('en'),
    Locale('ja'),
    Locale('ko'),
    Locale('pt'),
    Locale('pt', 'BR'),
    Locale('ru'),
    Locale('zh'),
  ];

  /// No description provided for @home.
  ///
  /// In ja, this message translates to:
  /// **'ホーム'**
  String get home;

  /// No description provided for @settings.
  ///
  /// In ja, this message translates to:
  /// **'設定'**
  String get settings;

  /// No description provided for @resolution.
  ///
  /// In ja, this message translates to:
  /// **'解像度'**
  String get resolution;

  /// No description provided for @displayMagnification.
  ///
  /// In ja, this message translates to:
  /// **'表示倍率'**
  String get displayMagnification;

  /// No description provided for @displayMagnificationDescription.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ全体を見やすく拡大します。倍率を上げるほど作業領域は小さくなります。'**
  String get displayMagnificationDescription;

  /// No description provided for @magnifyWindowsWithDisplay.
  ///
  /// In ja, this message translates to:
  /// **'ウィンドウにも倍率を適用'**
  String get magnifyWindowsWithDisplay;

  /// No description provided for @magnifyWindowsWithDisplayDescription.
  ///
  /// In ja, this message translates to:
  /// **'ウィンドウ、文字、操作部品も表示倍率に合わせて大きくします。'**
  String get magnifyWindowsWithDisplayDescription;

  /// No description provided for @theme.
  ///
  /// In ja, this message translates to:
  /// **'テーマ'**
  String get theme;

  /// No description provided for @system.
  ///
  /// In ja, this message translates to:
  /// **'システム'**
  String get system;

  /// No description provided for @light.
  ///
  /// In ja, this message translates to:
  /// **'ライト'**
  String get light;

  /// No description provided for @dark.
  ///
  /// In ja, this message translates to:
  /// **'ダーク'**
  String get dark;

  /// No description provided for @display.
  ///
  /// In ja, this message translates to:
  /// **'表示'**
  String get display;

  /// No description provided for @secureDisplay.
  ///
  /// In ja, this message translates to:
  /// **'セキュア表示'**
  String get secureDisplay;

  /// No description provided for @secureDisplayDescription.
  ///
  /// In ja, this message translates to:
  /// **'保護されたコンテンツの表示を許可します'**
  String get secureDisplayDescription;

  /// No description provided for @mirrorBackend.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイのミラーリング方式'**
  String get mirrorBackend;

  /// No description provided for @mirrorBackendAuto.
  ///
  /// In ja, this message translates to:
  /// **'自動（互換性優先）'**
  String get mirrorBackendAuto;

  /// No description provided for @mirrorBackendAutoDescription.
  ///
  /// In ja, this message translates to:
  /// **'この端末で利用可能な最適な方式を使用します'**
  String get mirrorBackendAutoDescription;

  /// No description provided for @mirrorBackendWindowManager.
  ///
  /// In ja, this message translates to:
  /// **'WindowManager'**
  String get mirrorBackendWindowManager;

  /// No description provided for @mirrorBackendSurfaceControl.
  ///
  /// In ja, this message translates to:
  /// **'SurfaceControl'**
  String get mirrorBackendSurfaceControl;

  /// No description provided for @mirrorBackendVirtualDisplay.
  ///
  /// In ja, this message translates to:
  /// **'VirtualDisplay'**
  String get mirrorBackendVirtualDisplay;

  /// No description provided for @castMode.
  ///
  /// In ja, this message translates to:
  /// **'Google Cast方式'**
  String get castMode;

  /// No description provided for @castModeSimple.
  ///
  /// In ja, this message translates to:
  /// **'互換モード'**
  String get castModeSimple;

  /// No description provided for @castModeSimpleDescription.
  ///
  /// In ja, this message translates to:
  /// **'接続の安定性と幅広い表示機器との互換性を優先します'**
  String get castModeSimpleDescription;

  /// No description provided for @castModeReceiver.
  ///
  /// In ja, this message translates to:
  /// **'低遅延モード'**
  String get castModeReceiver;

  /// No description provided for @castModeReceiverDescription.
  ///
  /// In ja, this message translates to:
  /// **'操作の応答性を優先して映像を転送します'**
  String get castModeReceiverDescription;

  /// No description provided for @updateAvailable.
  ///
  /// In ja, this message translates to:
  /// **'アップデートがあります'**
  String get updateAvailable;

  /// No description provided for @updateAvailableTitle.
  ///
  /// In ja, this message translates to:
  /// **'GitHubに最新リリースが公開されています！'**
  String get updateAvailableTitle;

  /// No description provided for @playUpdateAvailableTitle.
  ///
  /// In ja, this message translates to:
  /// **'Google Playにアップデートがあります'**
  String get playUpdateAvailableTitle;

  /// No description provided for @playUpdateAvailableDescription.
  ///
  /// In ja, this message translates to:
  /// **'Google Playから最新バージョンに更新できます。'**
  String get playUpdateAvailableDescription;

  /// No description provided for @updateNow.
  ///
  /// In ja, this message translates to:
  /// **'今すぐ更新'**
  String get updateNow;

  /// No description provided for @checkForUpdates.
  ///
  /// In ja, this message translates to:
  /// **'更新を確認'**
  String get checkForUpdates;

  /// No description provided for @checkingForUpdates.
  ///
  /// In ja, this message translates to:
  /// **'更新情報を取得しています'**
  String get checkingForUpdates;

  /// No description provided for @updateNotChecked.
  ///
  /// In ja, this message translates to:
  /// **'更新情報をまだ取得していません'**
  String get updateNotChecked;

  /// No description provided for @upToDate.
  ///
  /// In ja, this message translates to:
  /// **'最新バージョンです'**
  String get upToDate;

  /// No description provided for @updateCheckFailed.
  ///
  /// In ja, this message translates to:
  /// **'更新情報を取得できませんでした'**
  String get updateCheckFailed;

  /// No description provided for @currentVersion.
  ///
  /// In ja, this message translates to:
  /// **'現在のバージョン'**
  String get currentVersion;

  /// No description provided for @latestVersion.
  ///
  /// In ja, this message translates to:
  /// **'最新バージョン'**
  String get latestVersion;

  /// No description provided for @openOnGitHub.
  ///
  /// In ja, this message translates to:
  /// **'GitHubを開く'**
  String get openOnGitHub;

  /// No description provided for @close.
  ///
  /// In ja, this message translates to:
  /// **'閉じる'**
  String get close;

  /// No description provided for @deviceInfo.
  ///
  /// In ja, this message translates to:
  /// **'端末情報'**
  String get deviceInfo;

  /// No description provided for @desktopMode.
  ///
  /// In ja, this message translates to:
  /// **'使用するデスクトップモード'**
  String get desktopMode;

  /// No description provided for @accessibilitySettings.
  ///
  /// In ja, this message translates to:
  /// **'アクセシビリティ設定'**
  String get accessibilitySettings;

  /// No description provided for @accessibilityDescription.
  ///
  /// In ja, this message translates to:
  /// **'Dextopのサービス設定を開きます'**
  String get accessibilityDescription;

  /// No description provided for @appInfo.
  ///
  /// In ja, this message translates to:
  /// **'アプリ情報'**
  String get appInfo;

  /// No description provided for @appInfoEmbeddedBinder.
  ///
  /// In ja, this message translates to:
  /// **'内蔵Binder'**
  String get appInfoEmbeddedBinder;

  /// No description provided for @appInfoEmbeddedBinderIncluded.
  ///
  /// In ja, this message translates to:
  /// **'このビルドに内蔵されています'**
  String get appInfoEmbeddedBinderIncluded;

  /// No description provided for @appInfoEmbeddedBinderNotIncluded.
  ///
  /// In ja, this message translates to:
  /// **'このビルドには内蔵されていません'**
  String get appInfoEmbeddedBinderNotIncluded;

  /// No description provided for @appInfoEmbeddedBinderProvider.
  ///
  /// In ja, this message translates to:
  /// **'使用状態'**
  String get appInfoEmbeddedBinderProvider;

  /// No description provided for @appInfoEmbeddedBinderSelected.
  ///
  /// In ja, this message translates to:
  /// **'使用中'**
  String get appInfoEmbeddedBinderSelected;

  /// No description provided for @appInfoEmbeddedBinderStandby.
  ///
  /// In ja, this message translates to:
  /// **'外部プロバイダーを使用中'**
  String get appInfoEmbeddedBinderStandby;

  /// No description provided for @appInfoEmbeddedBinderConnection.
  ///
  /// In ja, this message translates to:
  /// **'Binder接続'**
  String get appInfoEmbeddedBinderConnection;

  /// No description provided for @appInfoEmbeddedBinderPermission.
  ///
  /// In ja, this message translates to:
  /// **'Dextop権限'**
  String get appInfoEmbeddedBinderPermission;

  /// No description provided for @appInfoEmbeddedBinderNotifications.
  ///
  /// In ja, this message translates to:
  /// **'通知権限'**
  String get appInfoEmbeddedBinderNotifications;

  /// No description provided for @appInfoStatusConnected.
  ///
  /// In ja, this message translates to:
  /// **'接続済み'**
  String get appInfoStatusConnected;

  /// No description provided for @appInfoStatusDisconnected.
  ///
  /// In ja, this message translates to:
  /// **'未接続'**
  String get appInfoStatusDisconnected;

  /// No description provided for @appInfoStatusGranted.
  ///
  /// In ja, this message translates to:
  /// **'許可済み'**
  String get appInfoStatusGranted;

  /// No description provided for @appInfoStatusNotGranted.
  ///
  /// In ja, this message translates to:
  /// **'未許可'**
  String get appInfoStatusNotGranted;

  /// No description provided for @licenses.
  ///
  /// In ja, this message translates to:
  /// **'オープンソースライセンス'**
  String get licenses;

  /// No description provided for @licensesDescription.
  ///
  /// In ja, this message translates to:
  /// **'Flutterと使用ライブラリのライセンスを表示'**
  String get licensesDescription;

  /// No description provided for @landscape.
  ///
  /// In ja, this message translates to:
  /// **'横向き'**
  String get landscape;

  /// No description provided for @portrait.
  ///
  /// In ja, this message translates to:
  /// **'縦向き'**
  String get portrait;

  /// No description provided for @stopped.
  ///
  /// In ja, this message translates to:
  /// **'停止中'**
  String get stopped;

  /// No description provided for @running.
  ///
  /// In ja, this message translates to:
  /// **'起動中'**
  String get running;

  /// No description provided for @start.
  ///
  /// In ja, this message translates to:
  /// **'起動'**
  String get start;

  /// No description provided for @stop.
  ///
  /// In ja, this message translates to:
  /// **'停止'**
  String get stop;

  /// No description provided for @customAdd.
  ///
  /// In ja, this message translates to:
  /// **'カスタム解像度を追加'**
  String get customAdd;

  /// No description provided for @editResolution.
  ///
  /// In ja, this message translates to:
  /// **'解像度を編集'**
  String get editResolution;

  /// No description provided for @add.
  ///
  /// In ja, this message translates to:
  /// **'追加'**
  String get add;

  /// No description provided for @save.
  ///
  /// In ja, this message translates to:
  /// **'保存'**
  String get save;

  /// No description provided for @deleteResolution.
  ///
  /// In ja, this message translates to:
  /// **'この解像度を削除'**
  String get deleteResolution;

  /// No description provided for @width.
  ///
  /// In ja, this message translates to:
  /// **'幅'**
  String get width;

  /// No description provided for @height.
  ///
  /// In ja, this message translates to:
  /// **'高さ'**
  String get height;

  /// No description provided for @protectedContent.
  ///
  /// In ja, this message translates to:
  /// **'保護されたコンテンツの表示を許可します'**
  String get protectedContent;

  /// No description provided for @version.
  ///
  /// In ja, this message translates to:
  /// **'バージョン 1.0.0'**
  String get version;

  /// No description provided for @setupWelcome.
  ///
  /// In ja, this message translates to:
  /// **'Dextopへようこそ。'**
  String get setupWelcome;

  /// No description provided for @setupTagline.
  ///
  /// In ja, this message translates to:
  /// **'スマホ単体で、完璧なデスクトップ環境を。'**
  String get setupTagline;

  /// No description provided for @setupBegin.
  ///
  /// In ja, this message translates to:
  /// **'はじめる'**
  String get setupBegin;

  /// No description provided for @setupPhaseTerms.
  ///
  /// In ja, this message translates to:
  /// **'ご利用にあたって'**
  String get setupPhaseTerms;

  /// No description provided for @setupPhaseDriver.
  ///
  /// In ja, this message translates to:
  /// **'Dextopを接続'**
  String get setupPhaseDriver;

  /// No description provided for @setupTutorialTitle.
  ///
  /// In ja, this message translates to:
  /// **'セットアップの流れ'**
  String get setupTutorialTitle;

  /// No description provided for @setupPhaseAccessibility.
  ///
  /// In ja, this message translates to:
  /// **'ユーザー補助'**
  String get setupPhaseAccessibility;

  /// No description provided for @setupPhaseReady.
  ///
  /// In ja, this message translates to:
  /// **'準備完了'**
  String get setupPhaseReady;

  /// No description provided for @setupPhaseShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizuku'**
  String get setupPhaseShizuku;

  /// No description provided for @setupPhaseDevice.
  ///
  /// In ja, this message translates to:
  /// **'端末の確認'**
  String get setupPhaseDevice;

  /// No description provided for @setupPhaseDemo.
  ///
  /// In ja, this message translates to:
  /// **'操作を体験'**
  String get setupPhaseDemo;

  /// No description provided for @back.
  ///
  /// In ja, this message translates to:
  /// **'戻る'**
  String get back;

  /// No description provided for @review.
  ///
  /// In ja, this message translates to:
  /// **'再確認'**
  String get review;

  /// No description provided for @reviewThreeFingerGesture.
  ///
  /// In ja, this message translates to:
  /// **'3本指ジェスチャーを再確認'**
  String get reviewThreeFingerGesture;

  /// No description provided for @continueLabel.
  ///
  /// In ja, this message translates to:
  /// **'続ける'**
  String get continueLabel;

  /// No description provided for @done.
  ///
  /// In ja, this message translates to:
  /// **'完了'**
  String get done;

  /// No description provided for @incomplete.
  ///
  /// In ja, this message translates to:
  /// **'未完了'**
  String get incomplete;

  /// No description provided for @setupSystemTitle.
  ///
  /// In ja, this message translates to:
  /// **'システム機能を利用します'**
  String get setupSystemTitle;

  /// No description provided for @setupSystemDescription.
  ///
  /// In ja, this message translates to:
  /// **'DextopはShizukuとADBを使用し、仮想ディスプレイ、画面方向、入力、システムUIを制御します。また、AccessibilityService API（ユーザー補助）をデスクトップオーバーレイの表示と操作、ユーザーが行ったタッチ・ポインター・ナビゲーション入力の転送、セッション終了時の端末UI復元に使用します。ユーザー補助のデータを収集、保存、共有することはありません。'**
  String get setupSystemDescription;

  /// No description provided for @setupTutorialDriverTitle.
  ///
  /// In ja, this message translates to:
  /// **'Dextopをドライバに接続します'**
  String get setupTutorialDriverTitle;

  /// No description provided for @setupTutorialDriverDescription.
  ///
  /// In ja, this message translates to:
  /// **'ペアリングが必要なのは初回のみです。必要な作業を案内します。'**
  String get setupTutorialDriverDescription;

  /// No description provided for @setupTutorialAccessibilityTitle.
  ///
  /// In ja, this message translates to:
  /// **'ユーザー補助をON'**
  String get setupTutorialAccessibilityTitle;

  /// No description provided for @setupTutorialAccessibilityDescription.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ環境の表示や操作にユーザー補助を利用します。設定画面が開きますので、「インストール済みアプリ」からDextopをオンにしてください。'**
  String get setupTutorialAccessibilityDescription;

  /// No description provided for @setupTutorialAccessibilityButton.
  ///
  /// In ja, this message translates to:
  /// **'ユーザー補助設定を開く'**
  String get setupTutorialAccessibilityButton;

  /// No description provided for @setupTutorialAccessibilityEnabled.
  ///
  /// In ja, this message translates to:
  /// **'ユーザー補助権限'**
  String get setupTutorialAccessibilityEnabled;

  /// No description provided for @accessibilityDisclosureTitle.
  ///
  /// In ja, this message translates to:
  /// **'ユーザー補助サービスに関する開示'**
  String get accessibilityDisclosureTitle;

  /// No description provided for @accessibilityDisclosureBody.
  ///
  /// In ja, this message translates to:
  /// **'Dextopは、デスクトップ画面の表示と操作、入力先の検出、通知から開いたアプリの移動、キーボードとマウスによる操作を提供するために、ユーザー補助サービスを使用します。\n\nこのサービスにより、画面上のアプリとウィンドウ、操作イベント、フォーカス中の入力欄とその入力内容、キーボードとマウスの入力にアクセスする場合があります。これらの情報は、Dextopの機能を端末上で提供するためだけに処理されます。Dextopが収集、保存、外部送信、第三者への共有を行うことはありません。'**
  String get accessibilityDisclosureBody;

  /// No description provided for @accessibilityDisclosureAgree.
  ///
  /// In ja, this message translates to:
  /// **'同意して設定を開く'**
  String get accessibilityDisclosureAgree;

  /// No description provided for @accessibilityDisclosureDecline.
  ///
  /// In ja, this message translates to:
  /// **'同意しない'**
  String get accessibilityDisclosureDecline;

  /// No description provided for @setupTutorialReadyTitle.
  ///
  /// In ja, this message translates to:
  /// **'これで準備は完了です'**
  String get setupTutorialReadyTitle;

  /// No description provided for @setupTutorialReadyDescription.
  ///
  /// In ja, this message translates to:
  /// **'この二つが完了すれば、あとは利用を開始するだけです。'**
  String get setupTutorialReadyDescription;

  /// No description provided for @setupDisclaimer.
  ///
  /// In ja, this message translates to:
  /// **'端末やOSの実装差、システム更新、他のアプリとの競合などにより生じた不具合、データ損失、端末機能への影響について、開発者は責任を負いません。内容を理解したうえで使用してください。'**
  String get setupDisclaimer;

  /// No description provided for @setupShizukuTitle.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを準備'**
  String get setupShizukuTitle;

  /// No description provided for @setupShizukuDescription.
  ///
  /// In ja, this message translates to:
  /// **'Dextopがシステム機能へ安全にアクセスするためにShizukuを使用します。'**
  String get setupShizukuDescription;

  /// No description provided for @setupInstallShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuをインストール'**
  String get setupInstallShizuku;

  /// No description provided for @setupConfigureShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを設定'**
  String get setupConfigureShizuku;

  /// No description provided for @setupShizukuHint.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを開き、「ペアリング」に表示される順序に従って設定し、Shizukuを開始してください。'**
  String get setupShizukuHint;

  /// No description provided for @setupOpenShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを開く'**
  String get setupOpenShizuku;

  /// No description provided for @setupValidate.
  ///
  /// In ja, this message translates to:
  /// **'設定が完了しましたか？ 有効性をチェック'**
  String get setupValidate;

  /// No description provided for @setupDextopPermission.
  ///
  /// In ja, this message translates to:
  /// **'Dextopへの権限'**
  String get setupDextopPermission;

  /// No description provided for @setupInstallPlay.
  ///
  /// In ja, this message translates to:
  /// **'Google Playからインストール'**
  String get setupInstallPlay;

  /// No description provided for @setupAllowPermission.
  ///
  /// In ja, this message translates to:
  /// **'権限を許可'**
  String get setupAllowPermission;

  /// No description provided for @setupProviderChoiceTitle.
  ///
  /// In ja, this message translates to:
  /// **'特権サービスを選択'**
  String get setupProviderChoiceTitle;

  /// No description provided for @setupProviderChoiceDescription.
  ///
  /// In ja, this message translates to:
  /// **'複数のShizuku互換サービスがインストールされています。Dextopで使用するサービスを選択してください。'**
  String get setupProviderChoiceDescription;

  /// No description provided for @setupUseStellar.
  ///
  /// In ja, this message translates to:
  /// **'Stellar（推奨）'**
  String get setupUseStellar;

  /// No description provided for @setupUseShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizuku'**
  String get setupUseShizuku;

  /// No description provided for @setupRunningAsRoot.
  ///
  /// In ja, this message translates to:
  /// **'rootでサービスを実行中です'**
  String get setupRunningAsRoot;

  /// No description provided for @setupRootVerified.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuがrootで実行中であることを確認しました。Dextopへの権限を付与してください。'**
  String get setupRootVerified;

  /// No description provided for @setupRootNotRunning.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuがrootで実行中であることを確認できませんでした。rootで起動してから、もう一度確認してください。'**
  String get setupRootNotRunning;

  /// No description provided for @setupQuestionOpen.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを開きましたか？'**
  String get setupQuestionOpen;

  /// No description provided for @setupQuestionPair.
  ///
  /// In ja, this message translates to:
  /// **'「ペアリング」に表示された手順をすべて完了しましたか？'**
  String get setupQuestionPair;

  /// No description provided for @setupQuestionStart.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuで「開始」を押し、「Shizukuは実行中です」と表示されていますか？'**
  String get setupQuestionStart;

  /// No description provided for @yes.
  ///
  /// In ja, this message translates to:
  /// **'はい'**
  String get yes;

  /// No description provided for @no.
  ///
  /// In ja, this message translates to:
  /// **'いいえ'**
  String get no;

  /// No description provided for @setupVerified.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuの設定を確認しました'**
  String get setupVerified;

  /// No description provided for @setupAccessVerified.
  ///
  /// In ja, this message translates to:
  /// **'アクセス権限の設定を確認しました'**
  String get setupAccessVerified;

  /// No description provided for @setupVerificationFailed.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuの設定または開始を確認できません。Shizuku内の手順を完了してから、もう一度確認してください。'**
  String get setupVerificationFailed;

  /// No description provided for @setupPermissionCheckFailed.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuの権限を確認できませんでした'**
  String get setupPermissionCheckFailed;

  /// No description provided for @setupDeviceTitle.
  ///
  /// In ja, this message translates to:
  /// **'この端末での構成'**
  String get setupDeviceTitle;

  /// No description provided for @model.
  ///
  /// In ja, this message translates to:
  /// **'機種'**
  String get model;

  /// No description provided for @vendor.
  ///
  /// In ja, this message translates to:
  /// **'ベンダー'**
  String get vendor;

  /// No description provided for @desktopUi.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップUI'**
  String get desktopUi;

  /// No description provided for @detectedResolution.
  ///
  /// In ja, this message translates to:
  /// **'自動検出解像度'**
  String get detectedResolution;

  /// No description provided for @automaticResolution.
  ///
  /// In ja, this message translates to:
  /// **'自動'**
  String get automaticResolution;

  /// No description provided for @loadingLabel.
  ///
  /// In ja, this message translates to:
  /// **'取得中…'**
  String get loadingLabel;

  /// No description provided for @setupDeviceDescription.
  ///
  /// In ja, this message translates to:
  /// **'この情報をもとに、初回の解像度と端末固有のデスクトップ制御を設定します。'**
  String get setupDeviceDescription;

  /// No description provided for @setupGestureTitle.
  ///
  /// In ja, this message translates to:
  /// **'ジェスチャーで操作パネルを呼び出しましょう'**
  String get setupGestureTitle;

  /// No description provided for @setupGestureDescription.
  ///
  /// In ja, this message translates to:
  /// **'下の3つの円へ、3本の指を同時に置いてください。'**
  String get setupGestureDescription;

  /// No description provided for @setupInstallGitHub.
  ///
  /// In ja, this message translates to:
  /// **'GitHubからダウンロード'**
  String get setupInstallGitHub;

  /// No description provided for @setupGestureReviewed.
  ///
  /// In ja, this message translates to:
  /// **'新しいジェスチャーの確認が完了しました。'**
  String get setupGestureReviewed;

  /// No description provided for @setupGestureReview.
  ///
  /// In ja, this message translates to:
  /// **'デモを再確認'**
  String get setupGestureReview;

  /// No description provided for @setupGestureStart.
  ///
  /// In ja, this message translates to:
  /// **'デモを開始'**
  String get setupGestureStart;

  /// No description provided for @setupGestureLandscape.
  ///
  /// In ja, this message translates to:
  /// **'横向きの場合\n画面左から右に3本指でスワイプ'**
  String get setupGestureLandscape;

  /// No description provided for @setupGesturePortrait.
  ///
  /// In ja, this message translates to:
  /// **'縦持ちの場合\n画面上から下に3本指でスワイプ'**
  String get setupGesturePortrait;

  /// No description provided for @setupGestureNext.
  ///
  /// In ja, this message translates to:
  /// **'次へ'**
  String get setupGestureNext;

  /// No description provided for @uiTwoFingerTap.
  ///
  /// In ja, this message translates to:
  /// **'2本指タップ'**
  String get uiTwoFingerTap;

  /// No description provided for @ui3FingerTap.
  ///
  /// In ja, this message translates to:
  /// **'3本指タップ'**
  String get ui3FingerTap;

  /// No description provided for @ui4Divisions.
  ///
  /// In ja, this message translates to:
  /// **'4分割'**
  String get ui4Divisions;

  /// No description provided for @uiDextopIsReady.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの準備ができました'**
  String get uiDextopIsReady;

  /// No description provided for @uiDextopStopping.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの終了処理中'**
  String get uiDextopStopping;

  /// No description provided for @uiStopDextop.
  ///
  /// In ja, this message translates to:
  /// **'Dextopを停止'**
  String get uiStopDextop;

  /// No description provided for @uiDextopCanBeRestarted.
  ///
  /// In ja, this message translates to:
  /// **'Dextopを再開できます'**
  String get uiDextopCanBeRestarted;

  /// No description provided for @uiOpenDextop.
  ///
  /// In ja, this message translates to:
  /// **'Dextopを開く'**
  String get uiOpenDextop;

  /// No description provided for @uiCreateADextopSession.
  ///
  /// In ja, this message translates to:
  /// **'Dextopセッション作成'**
  String get uiCreateADextopSession;

  /// No description provided for @uiDextopWorkspaceJson.
  ///
  /// In ja, this message translates to:
  /// **'DextopワークスペースJSON'**
  String get uiDextopWorkspaceJson;

  /// No description provided for @uiPerformanceDisplayOnDextop.
  ///
  /// In ja, this message translates to:
  /// **'Dextop上にパフォーマンス表示'**
  String get uiPerformanceDisplayOnDextop;

  /// No description provided for @uiDoNotSleepWhileRunningDextop.
  ///
  /// In ja, this message translates to:
  /// **'Dextop実行中はスリープしない'**
  String get uiDoNotSleepWhileRunningDextop;

  /// No description provided for @uiRealTimeDisplayOfFpsMemoryPower.
  ///
  /// In ja, this message translates to:
  /// **'FPS、メモリ、消費電力、バッテリーをリアルタイム表示'**
  String get uiRealTimeDisplayOfFpsMemoryPower;

  /// No description provided for @uiCouldNotLoadJson.
  ///
  /// In ja, this message translates to:
  /// **'JSONを読み込めませんでした'**
  String get uiCouldNotLoadJson;

  /// No description provided for @uiSecureSettingsPermission.
  ///
  /// In ja, this message translates to:
  /// **'Secure Settings権限'**
  String get uiSecureSettingsPermission;

  /// No description provided for @uiAllowShizukuPermissions.
  ///
  /// In ja, this message translates to:
  /// **'Shizuku の権限を許可'**
  String get uiAllowShizukuPermissions;

  /// No description provided for @uiInstallShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizuku をインストール'**
  String get uiInstallShizuku;

  /// No description provided for @uiCheckingShizukuConnection.
  ///
  /// In ja, this message translates to:
  /// **'Shizuku 接続確認中'**
  String get uiCheckingShizukuConnection;

  /// No description provided for @uiShizukuConnection.
  ///
  /// In ja, this message translates to:
  /// **'Shizuku接続'**
  String get uiShizukuConnection;

  /// No description provided for @uiCopy.
  ///
  /// In ja, this message translates to:
  /// **'のコピー'**
  String get uiCopy;

  /// No description provided for @uiOthers.
  ///
  /// In ja, this message translates to:
  /// **'その他'**
  String get uiOthers;

  /// No description provided for @uiAccessibilityOverlay.
  ///
  /// In ja, this message translates to:
  /// **'アクセシビリティオーバーレイ'**
  String get uiAccessibilityOverlay;

  /// No description provided for @uiAccessibilityServices.
  ///
  /// In ja, this message translates to:
  /// **'アクセシビリティサービス'**
  String get uiAccessibilityServices;

  /// No description provided for @uiAppNotFound.
  ///
  /// In ja, this message translates to:
  /// **'アプリが見つかりません'**
  String get uiAppNotFound;

  /// No description provided for @uiAppsAndWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'アプリとワークスペース'**
  String get uiAppsAndWorkspace;

  /// No description provided for @uiLaunchTheAppAndConfigureYourWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'アプリの起動とワークスペースの構成'**
  String get uiLaunchTheAppAndConfigureYourWorkspace;

  /// No description provided for @uiRestartTheApp.
  ///
  /// In ja, this message translates to:
  /// **'アプリを再起動'**
  String get uiRestartTheApp;

  /// No description provided for @uiSearchApp.
  ///
  /// In ja, this message translates to:
  /// **'アプリを検索'**
  String get uiSearchApp;

  /// No description provided for @uiAppMemory.
  ///
  /// In ja, this message translates to:
  /// **'アプリメモリ'**
  String get uiAppMemory;

  /// No description provided for @uiAppLauncher.
  ///
  /// In ja, this message translates to:
  /// **'アプリランチャー'**
  String get uiAppLauncher;

  /// No description provided for @uiAppLauncherSettings.
  ///
  /// In ja, this message translates to:
  /// **'アプリランチャー設定'**
  String get uiAppLauncherSettings;

  /// No description provided for @uiAppLaunchFunction.
  ///
  /// In ja, this message translates to:
  /// **'アプリ起動機能'**
  String get uiAppLaunchFunction;

  /// No description provided for @uiImport.
  ///
  /// In ja, this message translates to:
  /// **'インポート'**
  String get uiImport;

  /// No description provided for @uiExport.
  ///
  /// In ja, this message translates to:
  /// **'エクスポート'**
  String get uiExport;

  /// No description provided for @uiCursor.
  ///
  /// In ja, this message translates to:
  /// **'カーソル'**
  String get uiCursor;

  /// No description provided for @uiCancel.
  ///
  /// In ja, this message translates to:
  /// **'キャンセル'**
  String get uiCancel;

  /// No description provided for @uiQuickSettingsTile.
  ///
  /// In ja, this message translates to:
  /// **'クイック設定タイル'**
  String get uiQuickSettingsTile;

  /// No description provided for @uiGesture.
  ///
  /// In ja, this message translates to:
  /// **'ジェスチャー'**
  String get uiGesture;

  /// No description provided for @uiSecondaryIme.
  ///
  /// In ja, this message translates to:
  /// **'セカンダリIME'**
  String get uiSecondaryIme;

  /// No description provided for @uiSecureDisplayFoldable.
  ///
  /// In ja, this message translates to:
  /// **'セキュア表示、ミラーリング方式、Foldable'**
  String get uiSecureDisplayFoldable;

  /// No description provided for @uiSecurity.
  ///
  /// In ja, this message translates to:
  /// **'セキュリティ'**
  String get uiSecurity;

  /// No description provided for @topologyTitle.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイ配置'**
  String get topologyTitle;

  /// No description provided for @topologyArrangeDisplays.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイの配置'**
  String get topologyArrangeDisplays;

  /// No description provided for @topologySummary.
  ///
  /// In ja, this message translates to:
  /// **'実際のモニター配置に最適化することができます'**
  String get topologySummary;

  /// No description provided for @topologyDescription.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイをドラッグして再配置します。画面間のポインター移動が実際の設置位置と一致するように並べてください。'**
  String get topologyDescription;

  /// No description provided for @topologyApply.
  ///
  /// In ja, this message translates to:
  /// **'適用'**
  String get topologyApply;

  /// No description provided for @topologyApplied.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイ配置を適用しました'**
  String get topologyApplied;

  /// No description provided for @topologyIdentify.
  ///
  /// In ja, this message translates to:
  /// **'識別'**
  String get topologyIdentify;

  /// No description provided for @topologyRefresh.
  ///
  /// In ja, this message translates to:
  /// **'再読み込み'**
  String get topologyRefresh;

  /// No description provided for @topologyReset.
  ///
  /// In ja, this message translates to:
  /// **'リセット'**
  String get topologyReset;

  /// No description provided for @topologyBuiltInScreen.
  ///
  /// In ja, this message translates to:
  /// **'内蔵スクリーン'**
  String get topologyBuiltInScreen;

  /// No description provided for @displayIncludePhoneSummary.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると、ディスプレイ間でアプリやマウスポインタを跨いで移動できるようになります'**
  String get displayIncludePhoneSummary;

  /// No description provided for @displayAutoHideTaskbarSummary.
  ///
  /// In ja, this message translates to:
  /// **'未使用時にデスクトップのタスクバーを自動的に隠します'**
  String get displayAutoHideTaskbarSummary;

  /// No description provided for @displayForceInternal120Hz.
  ///
  /// In ja, this message translates to:
  /// **'最高リフレッシュレートで出力'**
  String get displayForceInternal120Hz;

  /// No description provided for @displayForceInternal120HzSummary.
  ///
  /// In ja, this message translates to:
  /// **'OSが提供する最高のリフレッシュレートでミラーを作成します'**
  String get displayForceInternal120HzSummary;

  /// No description provided for @displaySoftwareCursorFallback.
  ///
  /// In ja, this message translates to:
  /// **'ソフトウェアカーソルに戻す'**
  String get displaySoftwareCursorFallback;

  /// No description provided for @displaySoftwareCursorFallbackSummary.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると従来のソフトウェアカーソルを使用します'**
  String get displaySoftwareCursorFallbackSummary;

  /// No description provided for @mouseSettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'マウス'**
  String get mouseSettingsTitle;

  /// No description provided for @mouseSettingsDescription.
  ///
  /// In ja, this message translates to:
  /// **'仮想マウスの入力とカーソルを設定'**
  String get mouseSettingsDescription;

  /// No description provided for @virtualPointerProfile.
  ///
  /// In ja, this message translates to:
  /// **'入力デバイス'**
  String get virtualPointerProfile;

  /// No description provided for @virtualTouchpad.
  ///
  /// In ja, this message translates to:
  /// **'タッチパッド'**
  String get virtualTouchpad;

  /// No description provided for @virtualTouchpadDescription.
  ///
  /// In ja, this message translates to:
  /// **'仮想タッチパッドとして登録します'**
  String get virtualTouchpadDescription;

  /// No description provided for @virtualPointerMouse.
  ///
  /// In ja, this message translates to:
  /// **'仮想マウス'**
  String get virtualPointerMouse;

  /// No description provided for @virtualPointerMouseDescription.
  ///
  /// In ja, this message translates to:
  /// **'相対マウスデバイスとして登録します'**
  String get virtualPointerMouseDescription;

  /// No description provided for @virtualPointerSoftware.
  ///
  /// In ja, this message translates to:
  /// **'ソフトウェアカーソル'**
  String get virtualPointerSoftware;

  /// No description provided for @virtualPointerSoftwareDescription.
  ///
  /// In ja, this message translates to:
  /// **'Dextop内の従来のカーソルを使用します'**
  String get virtualPointerSoftwareDescription;

  /// No description provided for @virtualMouseScrollDirection.
  ///
  /// In ja, this message translates to:
  /// **'スクロール方向'**
  String get virtualMouseScrollDirection;

  /// No description provided for @virtualMouseNaturalScroll.
  ///
  /// In ja, this message translates to:
  /// **'ナチュラル（Mac）'**
  String get virtualMouseNaturalScroll;

  /// No description provided for @virtualMouseStandardScroll.
  ///
  /// In ja, this message translates to:
  /// **'標準（Windows）'**
  String get virtualMouseStandardScroll;

  /// No description provided for @uiConvenience.
  ///
  /// In ja, this message translates to:
  /// **'便利機能'**
  String get uiConvenience;

  /// No description provided for @uiDisplayCategory.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイ'**
  String get uiDisplayCategory;

  /// No description provided for @foldableLaptopMode.
  ///
  /// In ja, this message translates to:
  /// **'ラップトップモードを自動で検知'**
  String get foldableLaptopMode;

  /// No description provided for @foldableLaptopModeDescription.
  ///
  /// In ja, this message translates to:
  /// **'折りたたみ角度を検知して、ラップトップモードを自動で有効にします'**
  String get foldableLaptopModeDescription;

  /// No description provided for @foldableStopOnClose.
  ///
  /// In ja, this message translates to:
  /// **'端末を完全に閉じたらデスクトップを終了'**
  String get foldableStopOnClose;

  /// No description provided for @foldableStopOnCloseDescription.
  ///
  /// In ja, this message translates to:
  /// **'完全に閉じるとデスクトップセッションを終了します。開いたまま画面をロックした場合はセッションを再開します。'**
  String get foldableStopOnCloseDescription;

  /// No description provided for @topologyNoDisplays.
  ///
  /// In ja, this message translates to:
  /// **'配置できるディスプレイがありません'**
  String get topologyNoDisplays;

  /// No description provided for @topologyUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'この端末ではディスプレイトポロジーを利用できません'**
  String get topologyUnavailable;

  /// No description provided for @displaySettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイ設定'**
  String get displaySettingsTitle;

  /// No description provided for @displaySettingsSummary.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイの配置と解像度を管理します'**
  String get displaySettingsSummary;

  /// No description provided for @displayResolutionListTitle.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイの解像度'**
  String get displayResolutionListTitle;

  /// No description provided for @displayResolutionListSummary.
  ///
  /// In ja, this message translates to:
  /// **'接続されているディスプレイの情報と対応モードを確認します'**
  String get displayResolutionListSummary;

  /// No description provided for @displayDetailsTitle.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイ情報'**
  String get displayDetailsTitle;

  /// No description provided for @displayNoLongerAvailable.
  ///
  /// In ja, this message translates to:
  /// **'選択したディスプレイは利用できなくなりました'**
  String get displayNoLongerAvailable;

  /// No description provided for @displaySupportedResolutions.
  ///
  /// In ja, this message translates to:
  /// **'対応する解像度'**
  String get displaySupportedResolutions;

  /// No description provided for @displayDextopResolutionTitle.
  ///
  /// In ja, this message translates to:
  /// **'Dextopセッションの解像度'**
  String get displayDextopResolutionTitle;

  /// No description provided for @displayDextopResolutionSummary.
  ///
  /// In ja, this message translates to:
  /// **'ホーム画面の解像度から変更できます'**
  String get displayDextopResolutionSummary;

  /// No description provided for @displayCurrentMode.
  ///
  /// In ja, this message translates to:
  /// **'現在使用中'**
  String get displayCurrentMode;

  /// No description provided for @displayModeApplied.
  ///
  /// In ja, this message translates to:
  /// **'ディスプレイの解像度を変更しました'**
  String get displayModeApplied;

  /// No description provided for @uiTap.
  ///
  /// In ja, this message translates to:
  /// **'タップ'**
  String get uiTap;

  /// No description provided for @uiTapPressAndHoldMultiFingerOperation.
  ///
  /// In ja, this message translates to:
  /// **'タップ、長押し、複数指操作'**
  String get uiTapPressAndHoldMultiFingerOperation;

  /// No description provided for @uiOpenAppOnDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップでアプリを開く'**
  String get uiOpenAppOnDesktop;

  /// No description provided for @uiDesktopMode.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップモード'**
  String get uiDesktopMode;

  /// No description provided for @uiDesktopFeatures.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ機能'**
  String get uiDesktopFeatures;

  /// No description provided for @uiTrackpad.
  ///
  /// In ja, this message translates to:
  /// **'トラックパッド'**
  String get uiTrackpad;

  /// No description provided for @uiDrag.
  ///
  /// In ja, this message translates to:
  /// **'ドラッグ'**
  String get uiDrag;

  /// No description provided for @uiBattery.
  ///
  /// In ja, this message translates to:
  /// **'バッテリー'**
  String get uiBattery;

  /// No description provided for @uiPerformance.
  ///
  /// In ja, this message translates to:
  /// **'パフォーマンス'**
  String get uiPerformance;

  /// No description provided for @uiPerformanceCompatibility.
  ///
  /// In ja, this message translates to:
  /// **'パフォーマンス、互換性'**
  String get uiPerformanceCompatibility;

  /// No description provided for @uiItSupportsMultiTouchAndTheThree.
  ///
  /// In ja, this message translates to:
  /// **'マルチタッチに対応し、3本指ジェスチャーは画面左からに変更されます。'**
  String get uiItSupportsMultiTouchAndTheThree;

  /// No description provided for @uiMainLarge2Sub.
  ///
  /// In ja, this message translates to:
  /// **'メイン大・サブ2枚'**
  String get uiMainLarge2Sub;

  /// No description provided for @uiMainLeft.
  ///
  /// In ja, this message translates to:
  /// **'メイン（左）'**
  String get uiMainLeft;

  /// No description provided for @uiLayout.
  ///
  /// In ja, this message translates to:
  /// **'レイアウト'**
  String get uiLayout;

  /// No description provided for @uiWorkSpace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペース'**
  String get uiWorkSpace;

  /// No description provided for @uiCopiedWorkspaceJsonToClipboard.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースJSONをクリップボードへコピーしました'**
  String get uiCopiedWorkspaceJsonToClipboard;

  /// No description provided for @uiImportWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースをインポート'**
  String get uiImportWorkspace;

  /// No description provided for @uiSaveWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースを保存'**
  String get uiSaveWorkspace;

  /// No description provided for @uiDeleteWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースを削除'**
  String get uiDeleteWorkspace;

  /// No description provided for @uiEditWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースを編集'**
  String get uiEditWorkspace;

  /// No description provided for @uiUp.
  ///
  /// In ja, this message translates to:
  /// **'上へ'**
  String get uiUp;

  /// No description provided for @uiDividedIntoUpperAndLowerParts.
  ///
  /// In ja, this message translates to:
  /// **'上下2分割'**
  String get uiDividedIntoUpperAndLowerParts;

  /// No description provided for @uiUpperHalf.
  ///
  /// In ja, this message translates to:
  /// **'上半分'**
  String get uiUpperHalf;

  /// No description provided for @uiMoveDown.
  ///
  /// In ja, this message translates to:
  /// **'下へ移動'**
  String get uiMoveDown;

  /// No description provided for @uiLowerHalf.
  ///
  /// In ja, this message translates to:
  /// **'下半分'**
  String get uiLowerHalf;

  /// No description provided for @uiCenter.
  ///
  /// In ja, this message translates to:
  /// **'中央'**
  String get uiCenter;

  /// No description provided for @uiCompatibilityDiagnosis.
  ///
  /// In ja, this message translates to:
  /// **'互換性診断'**
  String get uiCompatibilityDiagnosis;

  /// No description provided for @uiVirtualDisplayCreation.
  ///
  /// In ja, this message translates to:
  /// **'仮想ディスプレイ作成'**
  String get uiVirtualDisplayCreation;

  /// No description provided for @uiOpenASavedAppConfiguration.
  ///
  /// In ja, this message translates to:
  /// **'保存したアプリ構成を開く'**
  String get uiOpenASavedAppConfiguration;

  /// No description provided for @uiNoSavedWorkspaces.
  ///
  /// In ja, this message translates to:
  /// **'保存済みワークスペースはありません'**
  String get uiNoSavedWorkspaces;

  /// No description provided for @uiInputAndGestures.
  ///
  /// In ja, this message translates to:
  /// **'入力とジェスチャー'**
  String get uiInputAndGestures;

  /// No description provided for @uiInputMode.
  ///
  /// In ja, this message translates to:
  /// **'入力モード'**
  String get uiInputMode;

  /// No description provided for @uiCancelFullScreen.
  ///
  /// In ja, this message translates to:
  /// **'全画面を解除'**
  String get uiCancelFullScreen;

  /// No description provided for @uiReDiagnosis.
  ///
  /// In ja, this message translates to:
  /// **'再診断'**
  String get uiReDiagnosis;

  /// No description provided for @uiRestart.
  ///
  /// In ja, this message translates to:
  /// **'再開'**
  String get uiRestart;

  /// No description provided for @uiAvailableMemory.
  ///
  /// In ja, this message translates to:
  /// **'利用可能メモリ'**
  String get uiAvailableMemory;

  /// No description provided for @uiDelete.
  ///
  /// In ja, this message translates to:
  /// **'削除'**
  String get uiDelete;

  /// No description provided for @uiYouCanRestoreYourPreviousSession.
  ///
  /// In ja, this message translates to:
  /// **'前回のセッションを復旧できます'**
  String get uiYouCanRestoreYourPreviousSession;

  /// No description provided for @uiRight.
  ///
  /// In ja, this message translates to:
  /// **'右'**
  String get uiRight;

  /// No description provided for @uiRight13.
  ///
  /// In ja, this message translates to:
  /// **'右1/3'**
  String get uiRight13;

  /// No description provided for @uiRight23.
  ///
  /// In ja, this message translates to:
  /// **'右2/3'**
  String get uiRight23;

  /// No description provided for @uiRightClick.
  ///
  /// In ja, this message translates to:
  /// **'右クリック'**
  String get uiRightClick;

  /// No description provided for @uiUpperRight.
  ///
  /// In ja, this message translates to:
  /// **'右上'**
  String get uiUpperRight;

  /// No description provided for @uiLowerRight.
  ///
  /// In ja, this message translates to:
  /// **'右下'**
  String get uiLowerRight;

  /// No description provided for @uiRightHalf.
  ///
  /// In ja, this message translates to:
  /// **'右半分'**
  String get uiRightHalf;

  /// No description provided for @uiName.
  ///
  /// In ja, this message translates to:
  /// **'名前'**
  String get uiName;

  /// No description provided for @uiLargeScreenFoldable.
  ///
  /// In ja, this message translates to:
  /// **'大画面・Foldable'**
  String get uiLargeScreenFoldable;

  /// No description provided for @uiActualFps.
  ///
  /// In ja, this message translates to:
  /// **'実測FPS'**
  String get uiActualFps;

  /// No description provided for @uiExperimentalMultiTouch.
  ///
  /// In ja, this message translates to:
  /// **'実験的なマルチタッチ'**
  String get uiExperimentalMultiTouch;

  /// No description provided for @uiExperimentalFeatures.
  ///
  /// In ja, this message translates to:
  /// **'実験的な機能'**
  String get uiExperimentalFeatures;

  /// No description provided for @uiLeft.
  ///
  /// In ja, this message translates to:
  /// **'左'**
  String get uiLeft;

  /// No description provided for @uiLeft13.
  ///
  /// In ja, this message translates to:
  /// **'左1/3'**
  String get uiLeft13;

  /// No description provided for @uiLeft13Right23.
  ///
  /// In ja, this message translates to:
  /// **'左1/3・右2/3'**
  String get uiLeft13Right23;

  /// No description provided for @uiLeft23.
  ///
  /// In ja, this message translates to:
  /// **'左2/3'**
  String get uiLeft23;

  /// No description provided for @uiLeft23Right13.
  ///
  /// In ja, this message translates to:
  /// **'左2/3・右1/3'**
  String get uiLeft23Right13;

  /// No description provided for @uiLeftCenterRight.
  ///
  /// In ja, this message translates to:
  /// **'左・中央・右'**
  String get uiLeftCenterRight;

  /// No description provided for @uiUpperLeft.
  ///
  /// In ja, this message translates to:
  /// **'左上'**
  String get uiUpperLeft;

  /// No description provided for @uiUpperLeftUpperRightLowerHalf.
  ///
  /// In ja, this message translates to:
  /// **'左上・右上・下半分'**
  String get uiUpperLeftUpperRightLowerHalf;

  /// No description provided for @uiLowerLeft.
  ///
  /// In ja, this message translates to:
  /// **'左下'**
  String get uiLowerLeft;

  /// No description provided for @uiLeftHalf.
  ///
  /// In ja, this message translates to:
  /// **'左半分'**
  String get uiLeftHalf;

  /// No description provided for @uiDividedIntoLeftAndRight.
  ///
  /// In ja, this message translates to:
  /// **'左右2分割'**
  String get uiDividedIntoLeftAndRight;

  /// No description provided for @uiSwipeRightWithThreeFingersFromThe.
  ///
  /// In ja, this message translates to:
  /// **'左端から3本指で右へスワイプ'**
  String get uiSwipeRightWithThreeFingersFromThe;

  /// No description provided for @uiRecoverySession.
  ///
  /// In ja, this message translates to:
  /// **'復旧セッション'**
  String get uiRecoverySession;

  /// No description provided for @uiEstimatedPowerConsumption.
  ///
  /// In ja, this message translates to:
  /// **'推定消費電力'**
  String get uiEstimatedPowerConsumption;

  /// No description provided for @uiOperationOverlay.
  ///
  /// In ja, this message translates to:
  /// **'操作オーバーレイ'**
  String get uiOperationOverlay;

  /// No description provided for @uiShowActionOverlay.
  ///
  /// In ja, this message translates to:
  /// **'操作オーバーレイを表示'**
  String get uiShowActionOverlay;

  /// No description provided for @uiOperationMenu.
  ///
  /// In ja, this message translates to:
  /// **'操作メニュー'**
  String get uiOperationMenu;

  /// No description provided for @uiThereIsAnExistingSession.
  ///
  /// In ja, this message translates to:
  /// **'既存のセッションがあります'**
  String get uiThereIsAnExistingSession;

  /// No description provided for @uiSaveConfiguration.
  ///
  /// In ja, this message translates to:
  /// **'構成を保存'**
  String get uiSaveConfiguration;

  /// No description provided for @uiRestorePrivileges.
  ///
  /// In ja, this message translates to:
  /// **'権限を復旧'**
  String get uiRestorePrivileges;

  /// No description provided for @uiChangeToHorizontalHold.
  ///
  /// In ja, this message translates to:
  /// **'横持ちに変更'**
  String get uiChangeToHorizontalHold;

  /// No description provided for @uiPreparationIsRequired.
  ///
  /// In ja, this message translates to:
  /// **'準備が必要です'**
  String get uiPreparationIsRequired;

  /// No description provided for @uiPhysicalKeyboard.
  ///
  /// In ja, this message translates to:
  /// **'物理キーボード'**
  String get uiPhysicalKeyboard;

  /// No description provided for @uiPhysicalMouse.
  ///
  /// In ja, this message translates to:
  /// **'物理マウス'**
  String get uiPhysicalMouse;

  /// No description provided for @uiConditionAndDiagnosis.
  ///
  /// In ja, this message translates to:
  /// **'状態と診断'**
  String get uiConditionAndDiagnosis;

  /// No description provided for @uiPreventsTheScreenFromTurningOffAutomatically.
  ///
  /// In ja, this message translates to:
  /// **'画面の自動消灯を防止します'**
  String get uiPreventsTheScreenFromTurningOffAutomatically;

  /// No description provided for @uiDestruction.
  ///
  /// In ja, this message translates to:
  /// **'破棄'**
  String get uiDestruction;

  /// No description provided for @uiTerminalAndPermissions.
  ///
  /// In ja, this message translates to:
  /// **'端末と権限'**
  String get uiTerminalAndPermissions;

  /// No description provided for @uiDeviceInformationDesktopModeAccessibility.
  ///
  /// In ja, this message translates to:
  /// **'端末情報、デスクトップモード、アクセシビリティ'**
  String get uiDeviceInformationDesktopModeAccessibility;

  /// No description provided for @uiTerminalResolution.
  ///
  /// In ja, this message translates to:
  /// **'端末解像度'**
  String get uiTerminalResolution;

  /// No description provided for @uiEnd.
  ///
  /// In ja, this message translates to:
  /// **'終了'**
  String get uiEnd;

  /// No description provided for @uiTerminationProcessingCompletedSuccessfully.
  ///
  /// In ja, this message translates to:
  /// **'終了処理は正常に完了しました。'**
  String get uiTerminationProcessingCompletedSuccessfully;

  /// No description provided for @uiEdit.
  ///
  /// In ja, this message translates to:
  /// **'編集'**
  String get uiEdit;

  /// No description provided for @uiChangeToPortraitOrientation.
  ///
  /// In ja, this message translates to:
  /// **'縦持ちに変更'**
  String get uiChangeToPortraitOrientation;

  /// No description provided for @uiVerticalHorizontalSwitching.
  ///
  /// In ja, this message translates to:
  /// **'縦横切り替え'**
  String get uiVerticalHorizontalSwitching;

  /// No description provided for @uiDisplayOptimization.
  ///
  /// In ja, this message translates to:
  /// **'表示の最適化'**
  String get uiDisplayOptimization;

  /// No description provided for @uiDisplayRefreshRate.
  ///
  /// In ja, this message translates to:
  /// **'表示リフレッシュレート'**
  String get uiDisplayRefreshRate;

  /// No description provided for @uiReproduction.
  ///
  /// In ja, this message translates to:
  /// **'複製'**
  String get uiReproduction;

  /// No description provided for @uiManageLaunchedAppsAndConfigurations.
  ///
  /// In ja, this message translates to:
  /// **'起動するアプリと構成の管理'**
  String get uiManageLaunchedAppsAndConfigurations;

  /// No description provided for @uiCouldNotStart.
  ///
  /// In ja, this message translates to:
  /// **'起動できませんでした'**
  String get uiCouldNotStart;

  /// No description provided for @uiLongPress.
  ///
  /// In ja, this message translates to:
  /// **'長押し'**
  String get uiLongPress;

  /// No description provided for @uiAutomaticallyUsesMeasuredResolutionForOpenAnd.
  ///
  /// In ja, this message translates to:
  /// **'開いた状態と閉じた状態の実測解像度を自動使用'**
  String get uiAutomaticallyUsesMeasuredResolutionForOpenAnd;

  /// No description provided for @uiStart.
  ///
  /// In ja, this message translates to:
  /// **'開始'**
  String get uiStart;

  /// No description provided for @uiRunningAuto.
  ///
  /// In ja, this message translates to:
  /// **'起動中（Auto）'**
  String get uiRunningAuto;

  /// No description provided for @uiRunningAutoPlus.
  ///
  /// In ja, this message translates to:
  /// **'起動中（Auto+）'**
  String get uiRunningAutoPlus;

  /// No description provided for @uiStartPhoneDextop.
  ///
  /// In ja, this message translates to:
  /// **'この端末でDextopを開始'**
  String get uiStartPhoneDextop;

  /// No description provided for @uiStopAndroidAuto.
  ///
  /// In ja, this message translates to:
  /// **'停止（Android Auto）'**
  String get uiStopAndroidAuto;

  /// No description provided for @uiAutomaticSwitchingAccordingToOpenClosedState.
  ///
  /// In ja, this message translates to:
  /// **'開閉状態に合わせて自動切り替え'**
  String get uiAutomaticSwitchingAccordingToOpenClosedState;

  /// No description provided for @uiOpeningQuote.
  ///
  /// In ja, this message translates to:
  /// **'「'**
  String get uiOpeningQuote;

  /// No description provided for @uiDeleteWorkspaceQuestionSuffix.
  ///
  /// In ja, this message translates to:
  /// **'」を削除しますか？'**
  String get uiDeleteWorkspaceQuestionSuffix;

  /// No description provided for @uiAbnormalSessionWarning.
  ///
  /// In ja, this message translates to:
  /// **'不正な状態でセッションが終了されたため、\n一部のAndroid側の機能が無効化されている可能性があります。'**
  String get uiAbnormalSessionWarning;

  /// No description provided for @uiChecking.
  ///
  /// In ja, this message translates to:
  /// **'確認中'**
  String get uiChecking;

  /// No description provided for @uiIdle.
  ///
  /// In ja, this message translates to:
  /// **'待機中'**
  String get uiIdle;

  /// No description provided for @uiAvailable.
  ///
  /// In ja, this message translates to:
  /// **'利用可能'**
  String get uiAvailable;

  /// No description provided for @uiUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'利用不可'**
  String get uiUnavailable;

  /// No description provided for @appName.
  ///
  /// In ja, this message translates to:
  /// **'Dextop'**
  String get appName;

  /// No description provided for @uiAndroid.
  ///
  /// In ja, this message translates to:
  /// **'Android'**
  String get uiAndroid;

  /// No description provided for @uiGitHub.
  ///
  /// In ja, this message translates to:
  /// **'GitHub'**
  String get uiGitHub;

  /// No description provided for @uiGitHubRepository.
  ///
  /// In ja, this message translates to:
  /// **'NarYuki/Dextop'**
  String get uiGitHubRepository;

  /// No description provided for @diagnosticLog.
  ///
  /// In ja, this message translates to:
  /// **'動作ログと端末診断'**
  String get diagnosticLog;

  /// No description provided for @diagnosticLogDescription.
  ///
  /// In ja, this message translates to:
  /// **'アプリのログ、能力判定、端末の詳細スペックを表示します'**
  String get diagnosticLogDescription;

  /// No description provided for @loadDiagnosticLog.
  ///
  /// In ja, this message translates to:
  /// **'診断レポートを読み込む'**
  String get loadDiagnosticLog;

  /// No description provided for @copyDiagnosticLog.
  ///
  /// In ja, this message translates to:
  /// **'コピー'**
  String get copyDiagnosticLog;

  /// No description provided for @shareDiagnosticLog.
  ///
  /// In ja, this message translates to:
  /// **'共有'**
  String get shareDiagnosticLog;

  /// No description provided for @clearDiagnosticLog.
  ///
  /// In ja, this message translates to:
  /// **'ログを消去'**
  String get clearDiagnosticLog;

  /// No description provided for @deviceReport.
  ///
  /// In ja, this message translates to:
  /// **'動作報告'**
  String get deviceReport;

  /// No description provided for @uiCpuTemperature.
  ///
  /// In ja, this message translates to:
  /// **'CPU温度'**
  String get uiCpuTemperature;

  /// No description provided for @deviceReportDescription.
  ///
  /// In ja, this message translates to:
  /// **'端末情報と機能の対応状況をメールで報告'**
  String get deviceReportDescription;

  /// No description provided for @deviceReportIntro.
  ///
  /// In ja, this message translates to:
  /// **'端末情報は自動収集されます。各機能の動作状況を選択してください。'**
  String get deviceReportIntro;

  /// No description provided for @reportWorking.
  ///
  /// In ja, this message translates to:
  /// **'動作した'**
  String get reportWorking;

  /// No description provided for @reportNotWorking.
  ///
  /// In ja, this message translates to:
  /// **'動作しない'**
  String get reportNotWorking;

  /// No description provided for @reportUntested.
  ///
  /// In ja, this message translates to:
  /// **'未確認'**
  String get reportUntested;

  /// No description provided for @reportOverall.
  ///
  /// In ja, this message translates to:
  /// **'総合的な動作状況'**
  String get reportOverall;

  /// No description provided for @reportNotes.
  ///
  /// In ja, this message translates to:
  /// **'その他・特記事項'**
  String get reportNotes;

  /// No description provided for @sendDeviceReport.
  ///
  /// In ja, this message translates to:
  /// **'メールで動作報告を送る'**
  String get sendDeviceReport;

  /// No description provided for @reportEmailUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'メールアプリを開けませんでした'**
  String get reportEmailUnavailable;

  /// No description provided for @reportTemplateTitle.
  ///
  /// In ja, this message translates to:
  /// **'Dextop端末動作報告'**
  String get reportTemplateTitle;

  /// No description provided for @reportNoNotes.
  ///
  /// In ja, this message translates to:
  /// **'なし'**
  String get reportNoNotes;

  /// No description provided for @reportNoSessionLog.
  ///
  /// In ja, this message translates to:
  /// **'完了したDextopセッションのログはまだありません。'**
  String get reportNoSessionLog;

  /// No description provided for @reportFeatureStartup.
  ///
  /// In ja, this message translates to:
  /// **'アプリ起動と端末検出'**
  String get reportFeatureStartup;

  /// No description provided for @reportFeatureSession.
  ///
  /// In ja, this message translates to:
  /// **'Dextopセッションの起動'**
  String get reportFeatureSession;

  /// No description provided for @reportFeatureVirtualDisplay.
  ///
  /// In ja, this message translates to:
  /// **'VirtualDisplayミラーリング'**
  String get reportFeatureVirtualDisplay;

  /// No description provided for @reportFeatureWindowManager.
  ///
  /// In ja, this message translates to:
  /// **'WindowManagerミラーリング'**
  String get reportFeatureWindowManager;

  /// No description provided for @reportFeatureSurfaceControl.
  ///
  /// In ja, this message translates to:
  /// **'SurfaceControlミラーリング'**
  String get reportFeatureSurfaceControl;

  /// No description provided for @reportFeatureLandscape.
  ///
  /// In ja, this message translates to:
  /// **'横向きモード'**
  String get reportFeatureLandscape;

  /// No description provided for @reportFeaturePortrait.
  ///
  /// In ja, this message translates to:
  /// **'縦向きモード'**
  String get reportFeaturePortrait;

  /// No description provided for @reportFeatureSecureDisplay.
  ///
  /// In ja, this message translates to:
  /// **'セキュア表示'**
  String get reportFeatureSecureDisplay;

  /// No description provided for @reportFeatureLauncher.
  ///
  /// In ja, this message translates to:
  /// **'アプリランチャーとフリーフォームウィンドウ'**
  String get reportFeatureLauncher;

  /// No description provided for @reportFeatureWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースの保存と復元'**
  String get reportFeatureWorkspace;

  /// No description provided for @reportFeatureCursor.
  ///
  /// In ja, this message translates to:
  /// **'カーソル・タッチパッド入力'**
  String get reportFeatureCursor;

  /// No description provided for @reportFeatureDirectTouch.
  ///
  /// In ja, this message translates to:
  /// **'ダイレクトタッチ入力'**
  String get reportFeatureDirectTouch;

  /// No description provided for @reportFeatureMultiTouch.
  ///
  /// In ja, this message translates to:
  /// **'マルチタッチのスクロールとピンチズーム'**
  String get reportFeatureMultiTouch;

  /// No description provided for @reportFeatureGesture.
  ///
  /// In ja, this message translates to:
  /// **'3本指オーバーレイジェスチャー'**
  String get reportFeatureGesture;

  /// No description provided for @reportFeatureMouse.
  ///
  /// In ja, this message translates to:
  /// **'物理マウス'**
  String get reportFeatureMouse;

  /// No description provided for @reportFeatureKeyboard.
  ///
  /// In ja, this message translates to:
  /// **'物理キーボード'**
  String get reportFeatureKeyboard;

  /// No description provided for @reportFeatureRouting.
  ///
  /// In ja, this message translates to:
  /// **'物理マウス・キーボードのディスプレイルーティング'**
  String get reportFeatureRouting;

  /// No description provided for @reportFeatureFoldable.
  ///
  /// In ja, this message translates to:
  /// **'折りたたみ端末の自動解像度'**
  String get reportFeatureFoldable;

  /// No description provided for @reportFeaturePerformance.
  ///
  /// In ja, this message translates to:
  /// **'パフォーマンスオーバーレイ'**
  String get reportFeaturePerformance;

  /// No description provided for @reportFeatureCleanup.
  ///
  /// In ja, this message translates to:
  /// **'セッション終了処理とAndroid状態の復元'**
  String get reportFeatureCleanup;

  /// No description provided for @samsungExperimentalTitle.
  ///
  /// In ja, this message translates to:
  /// **'実験的なSamsungデスクトップ設定'**
  String get samsungExperimentalTitle;

  /// No description provided for @samsungUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'Samsung端末でのみ利用できます'**
  String get samsungUnavailable;

  /// No description provided for @samsungExperimentalDescription.
  ///
  /// In ja, this message translates to:
  /// **'純正DeX設定で非表示になる項目をDextopから変更します'**
  String get samsungExperimentalDescription;

  /// No description provided for @samsungSettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップ設定'**
  String get samsungSettingsTitle;

  /// No description provided for @samsungSettingsSummary.
  ///
  /// In ja, this message translates to:
  /// **'表示・入力・タスクバー設定'**
  String get samsungSettingsSummary;

  /// No description provided for @samsungRestoreSuccess.
  ///
  /// In ja, this message translates to:
  /// **'Samsung設定を元の環境へ復元しました'**
  String get samsungRestoreSuccess;

  /// No description provided for @samsungConfirmTitle.
  ///
  /// In ja, this message translates to:
  /// **'設定変更の確認'**
  String get samsungConfirmTitle;

  /// No description provided for @samsungPermanentWarning.
  ///
  /// In ja, this message translates to:
  /// **'この項目はDextopの体験と通常使用時のデスクトップ環境に恒久的（初期化されるまで）な影響を及ぼす可能性があります。'**
  String get samsungPermanentWarning;

  /// No description provided for @samsungAcceptEnable.
  ///
  /// In ja, this message translates to:
  /// **'同意して有効化'**
  String get samsungAcceptEnable;

  /// No description provided for @samsungAboutSetting.
  ///
  /// In ja, this message translates to:
  /// **'この設定について'**
  String get samsungAboutSetting;

  /// No description provided for @samsungRestoreEnvironment.
  ///
  /// In ja, this message translates to:
  /// **'環境を復元'**
  String get samsungRestoreEnvironment;

  /// No description provided for @samsungSettingsIntro.
  ///
  /// In ja, this message translates to:
  /// **'Samsung純正設定が外部ディスプレイ未接続として隠すDeX設定値を直接変更します。変更はSamsung DeXと対応するDextop機能に反映されます。'**
  String get samsungSettingsIntro;

  /// No description provided for @samsungResolution.
  ///
  /// In ja, this message translates to:
  /// **'外部画面の解像度'**
  String get samsungResolution;

  /// No description provided for @samsungScreenZoom.
  ///
  /// In ja, this message translates to:
  /// **'画面ズーム（DPI）'**
  String get samsungScreenZoom;

  /// No description provided for @samsungFontScale.
  ///
  /// In ja, this message translates to:
  /// **'フォントサイズ'**
  String get samsungFontScale;

  /// No description provided for @samsungScreenTimeout.
  ///
  /// In ja, this message translates to:
  /// **'画面タイムアウト'**
  String get samsungScreenTimeout;

  /// No description provided for @samsungAudioOutput.
  ///
  /// In ja, this message translates to:
  /// **'外部画面から音声を出力'**
  String get samsungAudioOutput;

  /// No description provided for @samsungDisplayOrientation.
  ///
  /// In ja, this message translates to:
  /// **'外部画面の回転'**
  String get samsungDisplayOrientation;

  /// No description provided for @samsungDisplayArrangement.
  ///
  /// In ja, this message translates to:
  /// **'画面配置'**
  String get samsungDisplayArrangement;

  /// No description provided for @samsungSectionInput.
  ///
  /// In ja, this message translates to:
  /// **'入力'**
  String get samsungSectionInput;

  /// No description provided for @samsungSectionDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ'**
  String get samsungSectionDesktop;

  /// No description provided for @samsungInputLockedWhileRunning.
  ///
  /// In ja, this message translates to:
  /// **'Dextop使用中は、競合するSamsung入力設定を変更できません。'**
  String get samsungInputLockedWhileRunning;

  /// No description provided for @samsungAutorunTouchpad.
  ///
  /// In ja, this message translates to:
  /// **'タッチパッドを自動起動'**
  String get samsungAutorunTouchpad;

  /// No description provided for @samsungTouchpadScrollDirection.
  ///
  /// In ja, this message translates to:
  /// **'スクロール方向を反転'**
  String get samsungTouchpadScrollDirection;

  /// No description provided for @samsungTouchKeyboard.
  ///
  /// In ja, this message translates to:
  /// **'接続時に画面キーボードを表示'**
  String get samsungTouchKeyboard;

  /// No description provided for @samsungKeyboardDex.
  ///
  /// In ja, this message translates to:
  /// **'物理キーボード使用中も表示'**
  String get samsungKeyboardDex;

  /// No description provided for @samsungSpenInputMode.
  ///
  /// In ja, this message translates to:
  /// **'S Penをマウスとして使用'**
  String get samsungSpenInputMode;

  /// No description provided for @samsungThreeFingerGesture.
  ///
  /// In ja, this message translates to:
  /// **'3本指ジェスチャー'**
  String get samsungThreeFingerGesture;

  /// No description provided for @samsungFourFingerGesture.
  ///
  /// In ja, this message translates to:
  /// **'4本指ジェスチャー'**
  String get samsungFourFingerGesture;

  /// No description provided for @samsungAutoHideTaskbar.
  ///
  /// In ja, this message translates to:
  /// **'タスクバーを自動的に隠す'**
  String get samsungAutoHideTaskbar;

  /// No description provided for @samsungDexCommandArrow.
  ///
  /// In ja, this message translates to:
  /// **'コマンド矢印を表示'**
  String get samsungDexCommandArrow;

  /// No description provided for @samsungIncludePhoneDisplay.
  ///
  /// In ja, this message translates to:
  /// **'Dextopをディスプレイトポロジーに含める'**
  String get samsungIncludePhoneDisplay;

  /// No description provided for @samsungMirrorPhoneDisplay.
  ///
  /// In ja, this message translates to:
  /// **'端末画面をミラーリング'**
  String get samsungMirrorPhoneDisplay;

  /// No description provided for @samsungReviewEnable.
  ///
  /// In ja, this message translates to:
  /// **'注意事項を確認して設定変更を有効化'**
  String get samsungReviewEnable;

  /// No description provided for @samsungSeconds15.
  ///
  /// In ja, this message translates to:
  /// **'15秒'**
  String get samsungSeconds15;

  /// No description provided for @samsungSeconds30.
  ///
  /// In ja, this message translates to:
  /// **'30秒'**
  String get samsungSeconds30;

  /// No description provided for @samsungMinute1.
  ///
  /// In ja, this message translates to:
  /// **'1分'**
  String get samsungMinute1;

  /// No description provided for @samsungMinutes2.
  ///
  /// In ja, this message translates to:
  /// **'2分'**
  String get samsungMinutes2;

  /// No description provided for @samsungMinutes5.
  ///
  /// In ja, this message translates to:
  /// **'5分'**
  String get samsungMinutes5;

  /// No description provided for @samsungMinutes10.
  ///
  /// In ja, this message translates to:
  /// **'10分'**
  String get samsungMinutes10;

  /// No description provided for @samsungMinutes20.
  ///
  /// In ja, this message translates to:
  /// **'20分'**
  String get samsungMinutes20;

  /// No description provided for @samsungMinutes30.
  ///
  /// In ja, this message translates to:
  /// **'30分'**
  String get samsungMinutes30;

  /// No description provided for @samsungHour1.
  ///
  /// In ja, this message translates to:
  /// **'1時間'**
  String get samsungHour1;

  /// No description provided for @samsungLeft.
  ///
  /// In ja, this message translates to:
  /// **'左'**
  String get samsungLeft;

  /// No description provided for @samsungRight.
  ///
  /// In ja, this message translates to:
  /// **'右'**
  String get samsungRight;

  /// No description provided for @samsungAutomatic.
  ///
  /// In ja, this message translates to:
  /// **'自動'**
  String get samsungAutomatic;

  /// No description provided for @samsungGestureNone.
  ///
  /// In ja, this message translates to:
  /// **'なし'**
  String get samsungGestureNone;

  /// No description provided for @samsungGestureApps.
  ///
  /// In ja, this message translates to:
  /// **'アプリ一覧'**
  String get samsungGestureApps;

  /// No description provided for @samsungGestureRecents.
  ///
  /// In ja, this message translates to:
  /// **'履歴'**
  String get samsungGestureRecents;

  /// No description provided for @samsungGestureNotifications.
  ///
  /// In ja, this message translates to:
  /// **'通知'**
  String get samsungGestureNotifications;

  /// No description provided for @samsungGestureQuickSettings.
  ///
  /// In ja, this message translates to:
  /// **'クイック設定'**
  String get samsungGestureQuickSettings;

  /// No description provided for @samsungHelp_resolution.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップがアプリやウィンドウを描画する作業領域を決めます。高い解像度ほど一度に多くの情報を表示できますが、文字やボタンは小さくなり、描画負荷も増えます。低い解像度は見やすさと動作の軽さを優先できます。Dextop本体の解像度とは別に保存されます。'**
  String get samsungHelp_resolution;

  /// No description provided for @samsungHelp_screenZoom.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップ上の文字・アイコン・ボタンをまとめて拡大または縮小します。DPIを高くすると各要素が大きく見やすくなり、低くすると同じ画面により多くの内容を表示できます。解像度そのものは変わりません。'**
  String get samsungHelp_screenZoom;

  /// No description provided for @samsungHelp_fontScale.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップ内の文字だけを拡大・縮小します。アイコンやウィンドウの大きさを大きく変えずに読みやすさを調整したい場合に使います。大きくしすぎると一部の画面で文章が折り返されたり、ボタンからはみ出す場合があります。'**
  String get samsungHelp_fontScale;

  /// No description provided for @samsungHelp_screenTimeout.
  ///
  /// In ja, this message translates to:
  /// **'操作がないときにSamsungデスクトップ画面が消灯するまでの時間を決めます。長くすると資料や動画を表示したままにしやすくなりますが、消費電力と発熱が増える可能性があります。'**
  String get samsungHelp_screenTimeout;

  /// No description provided for @samsungHelp_audioOutput.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると、音楽・動画・通知などの音声をHDMIモニターやドックなど外部画面側へ出力します。無効にすると通常は端末側のスピーカーや現在選択中の音声機器が使われます。外部画面にスピーカーがない場合は音が聞こえなくなることがあります。'**
  String get samsungHelp_audioOutput;

  /// No description provided for @samsungHelp_displayOrientation.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップを指定した角度で表示します。縦置きモニターや回転可能な外部画面に向きを合わせるための設定です。実際の画面の向きと合わない値にすると、表示とマウス操作の方向がずれる場合があります。'**
  String get samsungHelp_displayOrientation;

  /// No description provided for @samsungHelp_displayArrangement.
  ///
  /// In ja, this message translates to:
  /// **'端末画面が外部画面の左側・右側のどちらにあるかをSamsungへ伝えます。マウスポインターを画面間で移動するときのつながる辺が変わります。実際の設置位置と合わせると、自然に別画面へ移動できます。'**
  String get samsungHelp_displayArrangement;

  /// No description provided for @samsungHelp_autorunTouchpad.
  ///
  /// In ja, this message translates to:
  /// **'有効にするとデスクトップ接続時に端末画面へSamsungのタッチパッドが自動表示され、端末をノートPCのタッチパッドのように使えます。Dextop独自のタッチ入力と二重に反応するため、Dextop実行中は非表示にしています。'**
  String get samsungHelp_autorunTouchpad;

  /// No description provided for @samsungHelp_touchpadScrollDirection.
  ///
  /// In ja, this message translates to:
  /// **'Samsungタッチパッドで2本指を動かした方向と、画面がスクロールする方向の関係を反転します。マウスホイール式とスマートフォンの直接操作式のうち、慣れている方向へ合わせるための設定です。'**
  String get samsungHelp_touchpadScrollDirection;

  /// No description provided for @samsungHelp_touchKeyboard.
  ///
  /// In ja, this message translates to:
  /// **'有効にするとデスクトップ接続時でも文字入力欄を選んだ際に画面キーボードを表示できます。物理キーボードがない環境では便利ですが、Dextopのキーボード表示制御と重複するため、Dextop実行中は非表示にしています。'**
  String get samsungHelp_touchKeyboard;

  /// No description provided for @samsungHelp_keyboardDex.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると物理キーボードを接続していても画面キーボードを表示できます。絵文字・手書き・音声入力を併用したい場合に便利ですが、作業領域が狭くなりDextopのIME制御とも競合するため、Dextop実行中は非表示にしています。'**
  String get samsungHelp_keyboardDex;

  /// No description provided for @samsungHelp_spenInputMode.
  ///
  /// In ja, this message translates to:
  /// **'有効にするとS Penを画面へ触れる前のホバー位置も含めてマウスポインターとして利用できます。細かな位置指定やペンでのデスクトップ操作がしやすくなります。描画アプリで筆圧を使いたい場合は、アプリ側の挙動が変わらないか確認してください。'**
  String get samsungHelp_spenInputMode;

  /// No description provided for @samsungHelp_threeFingerGesture.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップで3本指操作を行ったときに、アプリ一覧・ホーム・履歴・戻るなど指定した操作を実行します。Dextopも3本指を操作メニューに使用するため、同時に有効だと誤動作しやすく、Dextop実行中は非表示にしています。'**
  String get samsungHelp_threeFingerGesture;

  /// No description provided for @samsungHelp_fourFingerGesture.
  ///
  /// In ja, this message translates to:
  /// **'Samsungデスクトップで4本指操作を行ったときに、選択したシステム操作を実行します。対応タッチパッドでは素早く画面を切り替えられますが、Dextopのマルチタッチ判定と競合するため、Dextop実行中は非表示にしています。'**
  String get samsungHelp_fourFingerGesture;

  /// No description provided for @samsungHelp_autoHideTaskbar.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると操作していない間はSamsungデスクトップのタスクバーを隠し、アプリが使える縦方向の領域を広げます。画面下端へポインターを移動すると再表示されます。常にアプリ切り替えを見せたい場合は無効にしてください。'**
  String get samsungHelp_autoHideTaskbar;

  /// No description provided for @samsungHelp_dexCommandArrow.
  ///
  /// In ja, this message translates to:
  /// **'有効にするとSamsungデスクトップの操作コマンドを呼び出す矢印を表示します。Samsung側の補助操作へ素早くアクセスできますが、Dextopのオーバーレイや画面端操作と重なる場合があります。'**
  String get samsungHelp_dexCommandArrow;

  /// No description provided for @samsungHelp_includePhoneDisplay.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると端末内蔵画面を外部画面と同じデスクトップの画面構成に含めます。アプリやポインターを端末画面と外部画面の間で移動できる構成になります。端末画面を独立したAndroid操作用として残したい場合は無効にしてください。'**
  String get samsungHelp_includePhoneDisplay;

  /// No description provided for @samsungHelp_mirrorPhoneDisplay.
  ///
  /// In ja, this message translates to:
  /// **'有効にすると端末内蔵画面と同じ内容をデスクトップ側にも表示します。説明やデモで同じ画面を見せたい場合に便利ですが、作業領域を拡張する機能ではなく、両画面に別々のアプリを表示できなくなります。'**
  String get samsungHelp_mirrorPhoneDisplay;

  /// No description provided for @keyboardSettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'キーボード'**
  String get keyboardSettingsTitle;

  /// No description provided for @keyboardSettingsDescription.
  ///
  /// In ja, this message translates to:
  /// **'キーボードテーマとスワイプ入力言語を設定'**
  String get keyboardSettingsDescription;

  /// No description provided for @keyboardSwipeLanguages.
  ///
  /// In ja, this message translates to:
  /// **'スワイプ入力の言語'**
  String get keyboardSwipeLanguages;

  /// No description provided for @keyboardSwipeLanguagesDescription.
  ///
  /// In ja, this message translates to:
  /// **'MENUを長押しした時に表示する言語を選択します。'**
  String get keyboardSwipeLanguagesDescription;

  /// No description provided for @keyboardSwipeAddLanguage.
  ///
  /// In ja, this message translates to:
  /// **'言語を追加'**
  String get keyboardSwipeAddLanguage;

  /// No description provided for @keyboardSwipeDefaultLanguage.
  ///
  /// In ja, this message translates to:
  /// **'デフォルト'**
  String get keyboardSwipeDefaultLanguage;

  /// No description provided for @keyboardSwipeInput.
  ///
  /// In ja, this message translates to:
  /// **'なぞり入力'**
  String get keyboardSwipeInput;

  /// No description provided for @keyboardSwipeInputDescription.
  ///
  /// In ja, this message translates to:
  /// **'キーボードをなぞって単語を入力します。初期状態では無効です。'**
  String get keyboardSwipeInputDescription;

  /// No description provided for @keyboardSwipeCandidates.
  ///
  /// In ja, this message translates to:
  /// **'変換候補を表示'**
  String get keyboardSwipeCandidates;

  /// No description provided for @keyboardSwipeCandidatesDescription.
  ///
  /// In ja, this message translates to:
  /// **'なぞり入力後に選択できる変換候補を表示します。'**
  String get keyboardSwipeCandidatesDescription;

  /// No description provided for @keyboardThemesTitle.
  ///
  /// In ja, this message translates to:
  /// **'キーボードテーマ'**
  String get keyboardThemesTitle;

  /// No description provided for @keyboardThemesChoose.
  ///
  /// In ja, this message translates to:
  /// **'テーマを選択'**
  String get keyboardThemesChoose;

  /// No description provided for @keyboardThemesNew.
  ///
  /// In ja, this message translates to:
  /// **'新しいキーボードテーマ'**
  String get keyboardThemesNew;

  /// No description provided for @keyboardThemesName.
  ///
  /// In ja, this message translates to:
  /// **'テーマ名'**
  String get keyboardThemesName;

  /// No description provided for @keyboardThemesCreate.
  ///
  /// In ja, this message translates to:
  /// **'作成'**
  String get keyboardThemesCreate;

  /// No description provided for @keyboardThemesEdit.
  ///
  /// In ja, this message translates to:
  /// **'編集'**
  String get keyboardThemesEdit;

  /// No description provided for @keyboardThemesDone.
  ///
  /// In ja, this message translates to:
  /// **'完了'**
  String get keyboardThemesDone;

  /// No description provided for @keyboardThemesDeleteTitle.
  ///
  /// In ja, this message translates to:
  /// **'テーマを削除しますか？'**
  String get keyboardThemesDeleteTitle;

  /// No description provided for @keyboardThemesDeleteBody.
  ///
  /// In ja, this message translates to:
  /// **'「{name}」を削除しますか？この操作は元に戻せません。'**
  String keyboardThemesDeleteBody(String name);

  /// No description provided for @keyboardThemesBuiltIn.
  ///
  /// In ja, this message translates to:
  /// **'組み込みテーマは削除できません'**
  String get keyboardThemesBuiltIn;

  /// No description provided for @keyboardThemesSelectFirst.
  ///
  /// In ja, this message translates to:
  /// **'先にこのテーマを選択してください。'**
  String get keyboardThemesSelectFirst;

  /// No description provided for @keyboardThemesStartFirst.
  ///
  /// In ja, this message translates to:
  /// **'実際のキーボードデモを表示するには、先にDextopを開始してください。'**
  String get keyboardThemesStartFirst;

  /// No description provided for @keyboardThemesAdd.
  ///
  /// In ja, this message translates to:
  /// **'カスタムテーマを追加'**
  String get keyboardThemesAdd;

  /// No description provided for @keyboardThemesPreview.
  ///
  /// In ja, this message translates to:
  /// **'キーボードデモを表示'**
  String get keyboardThemesPreview;

  /// No description provided for @keyboardThemesEditTip.
  ///
  /// In ja, this message translates to:
  /// **'編集'**
  String get keyboardThemesEditTip;

  /// No description provided for @keyboardThemesImage.
  ///
  /// In ja, this message translates to:
  /// **'背景画像を選択'**
  String get keyboardThemesImage;

  /// No description provided for @keyboardThemesExport.
  ///
  /// In ja, this message translates to:
  /// **'テーマをエクスポート'**
  String get keyboardThemesExport;

  /// No description provided for @keyboardThemesExportDialog.
  ///
  /// In ja, this message translates to:
  /// **'キーボードテーマをエクスポート'**
  String get keyboardThemesExportDialog;

  /// No description provided for @keyboardThemesOpacity.
  ///
  /// In ja, this message translates to:
  /// **'不透明度'**
  String get keyboardThemesOpacity;

  /// No description provided for @keyboardThemesBlur.
  ///
  /// In ja, this message translates to:
  /// **'ぼかし'**
  String get keyboardThemesBlur;

  /// No description provided for @keyboardThemesRadius.
  ///
  /// In ja, this message translates to:
  /// **'角の丸み'**
  String get keyboardThemesRadius;

  /// No description provided for @keyboardThemesBackground.
  ///
  /// In ja, this message translates to:
  /// **'背景'**
  String get keyboardThemesBackground;

  /// No description provided for @keyboardThemesKey.
  ///
  /// In ja, this message translates to:
  /// **'キー'**
  String get keyboardThemesKey;

  /// No description provided for @keyboardThemesBorder.
  ///
  /// In ja, this message translates to:
  /// **'枠線'**
  String get keyboardThemesBorder;

  /// No description provided for @keyboardThemesText.
  ///
  /// In ja, this message translates to:
  /// **'文字'**
  String get keyboardThemesText;

  /// No description provided for @keyboardThemesTrackpad.
  ///
  /// In ja, this message translates to:
  /// **'トラックパッド'**
  String get keyboardThemesTrackpad;

  /// No description provided for @keyboardThemesKeyOpacity.
  ///
  /// In ja, this message translates to:
  /// **'キーの透明度'**
  String get keyboardThemesKeyOpacity;

  /// No description provided for @keyboardThemesTrackpadOpacity.
  ///
  /// In ja, this message translates to:
  /// **'トラックパッドの透明度'**
  String get keyboardThemesTrackpadOpacity;

  /// No description provided for @keyboardThemesShowTrackpadLabel.
  ///
  /// In ja, this message translates to:
  /// **'TRACKPADの文字を表示'**
  String get keyboardThemesShowTrackpadLabel;

  /// No description provided for @keyboardThemesDescription.
  ///
  /// In ja, this message translates to:
  /// **'ラップトップキーボードのテーマと外観をカスタマイズ'**
  String get keyboardThemesDescription;

  /// No description provided for @autoSettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'Auto'**
  String get autoSettingsTitle;

  /// No description provided for @autoSettingsDescription.
  ///
  /// In ja, this message translates to:
  /// **'Auto専用の表示とスマホ側ミラーリングを設定'**
  String get autoSettingsDescription;

  /// No description provided for @autoSettingsOptions.
  ///
  /// In ja, this message translates to:
  /// **'Android Auto'**
  String get autoSettingsOptions;

  /// No description provided for @autoMatchPhoneOrientation.
  ///
  /// In ja, this message translates to:
  /// **'スマホ側ミラーリングの向きをAutoに合わせる'**
  String get autoMatchPhoneOrientation;

  /// No description provided for @autoMatchPhoneOrientationDescription.
  ///
  /// In ja, this message translates to:
  /// **'スマホ側DextopをAutoへ表示するとき、車載画面の縦横比に合わせて向きを変更します。'**
  String get autoMatchPhoneOrientationDescription;

  /// No description provided for @autoExperimentalFeatures.
  ///
  /// In ja, this message translates to:
  /// **'実験的な機能'**
  String get autoExperimentalFeatures;

  /// No description provided for @autoHiddenDisplay.
  ///
  /// In ja, this message translates to:
  /// **'Auto用仮想ディスプレイを端末で非表示にする'**
  String get autoHiddenDisplay;

  /// No description provided for @autoHiddenDisplayDescription.
  ///
  /// In ja, this message translates to:
  /// **'Auto用デスクトップの仮想ディスプレイを端末上へ表示せずに転送します。利用可否は端末によって異なります。'**
  String get autoHiddenDisplayDescription;

  /// No description provided for @autoDisplayModeDescription.
  ///
  /// In ja, this message translates to:
  /// **'Android Autoでは、接続した車載画面に合わせた独立したデスクトップを使用します。'**
  String get autoDisplayModeDescription;

  /// No description provided for @setupEmbeddedTitle.
  ///
  /// In ja, this message translates to:
  /// **'Dextopアクセスを設定'**
  String get setupEmbeddedTitle;

  /// No description provided for @setupEmbeddedDescription.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの内蔵アクセスサービスを接続します。\n\n1. 通知を許可します。\n2. ワイヤレスデバッグを開いて有効にします。\n3. 「ペア設定コードによるデバイスのペア設定」をタップします。\n4. 通知の入力欄にAndroidが表示した6桁のコードを入力します。'**
  String get setupEmbeddedDescription;

  /// No description provided for @setupEmbeddedSetupDescription.
  ///
  /// In ja, this message translates to:
  /// **'ワイヤレスデバッグの「ペア設定コードによるデバイスのペア設定」を開いてください。ペア設定サービスを検出すると、6桁のコードを入力する通知が自動的に表示されます。'**
  String get setupEmbeddedSetupDescription;

  /// No description provided for @setupEmbeddedWirelessDebuggingDescription.
  ///
  /// In ja, this message translates to:
  /// **'Androidのワイヤレスデバッグ設定を開きます。ここでワイヤレスデバッグを有効にしてください。'**
  String get setupEmbeddedWirelessDebuggingDescription;

  /// No description provided for @setupEmbeddedOpenWirelessDebugging.
  ///
  /// In ja, this message translates to:
  /// **'ワイヤレスデバッグを開く'**
  String get setupEmbeddedOpenWirelessDebugging;

  /// No description provided for @setupEmbeddedEnableWirelessDebugging.
  ///
  /// In ja, this message translates to:
  /// **'ワイヤレスデバッグを有効化'**
  String get setupEmbeddedEnableWirelessDebugging;

  /// No description provided for @setupEmbeddedPairingCode.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定コード'**
  String get setupEmbeddedPairingCode;

  /// No description provided for @setupEmbeddedPairingCodeHint.
  ///
  /// In ja, this message translates to:
  /// **'Androidに表示された6桁のコード'**
  String get setupEmbeddedPairingCodeHint;

  /// No description provided for @setupEmbeddedInvalidCode.
  ///
  /// In ja, this message translates to:
  /// **'有効な6桁のコードを入力してください'**
  String get setupEmbeddedInvalidCode;

  /// No description provided for @setupEmbeddedPair.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定して開始'**
  String get setupEmbeddedPair;

  /// No description provided for @setupEmbeddedPairAndStart.
  ///
  /// In ja, this message translates to:
  /// **'Dextopアクセスを設定'**
  String get setupEmbeddedPairAndStart;

  /// No description provided for @setupEmbeddedIncluded.
  ///
  /// In ja, this message translates to:
  /// **'Dextopアクセスサービス内蔵'**
  String get setupEmbeddedIncluded;

  /// No description provided for @setupEmbeddedConnectedDescription.
  ///
  /// In ja, this message translates to:
  /// **'Dextopのアクセス権限を使用できます。'**
  String get setupEmbeddedConnectedDescription;

  /// No description provided for @setupEmbeddedConfigure.
  ///
  /// In ja, this message translates to:
  /// **'ワイヤレスデバッグのペア設定'**
  String get setupEmbeddedConfigure;

  /// No description provided for @setupEmbeddedPairingFailed.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定に失敗しました'**
  String get setupEmbeddedPairingFailed;

  /// No description provided for @setupEmbeddedStartFailed.
  ///
  /// In ja, this message translates to:
  /// **'Dextopアクセスサービスを開始できませんでした'**
  String get setupEmbeddedStartFailed;

  /// No description provided for @setupEmbeddedNotificationPermission.
  ///
  /// In ja, this message translates to:
  /// **'通知権限'**
  String get setupEmbeddedNotificationPermission;

  /// No description provided for @setupEmbeddedAllowNotifications.
  ///
  /// In ja, this message translates to:
  /// **'通知を許可'**
  String get setupEmbeddedAllowNotifications;

  /// No description provided for @setupEmbeddedSearchingPairing.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定サービスを検索中'**
  String get setupEmbeddedSearchingPairing;

  /// No description provided for @setupEmbeddedPairingServiceFound.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定サービスが見つかりました'**
  String get setupEmbeddedPairingServiceFound;

  /// No description provided for @setupEmbeddedPairingInProgress.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定中'**
  String get setupEmbeddedPairingInProgress;

  /// No description provided for @setupEmbeddedPairingServiceNotFound.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定サービスが見つかりません'**
  String get setupEmbeddedPairingServiceNotFound;

  /// No description provided for @setupEmbeddedPairingComplete.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定が完了しました'**
  String get setupEmbeddedPairingComplete;

  /// No description provided for @setupEmbeddedRetryPairing.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定を再試行'**
  String get setupEmbeddedRetryPairing;

  /// No description provided for @setupEmbeddedPairingNotificationReady.
  ///
  /// In ja, this message translates to:
  /// **'通知の入力欄に6桁のコードを入力してください。'**
  String get setupEmbeddedPairingNotificationReady;

  /// No description provided for @experimentalCoverDisplay.
  ///
  /// In ja, this message translates to:
  /// **'カバーディスプレイセッション'**
  String get experimentalCoverDisplay;

  /// No description provided for @experimentalGamepad.
  ///
  /// In ja, this message translates to:
  /// **'実験的なゲームパッド機能'**
  String get experimentalGamepad;

  /// No description provided for @experimentalGamepadDescription.
  ///
  /// In ja, this message translates to:
  /// **'仮想ゲームパッドとカバー画面の背面L/Rボタンを有効にします'**
  String get experimentalGamepadDescription;

  /// No description provided for @experimentalCoverDisplayDescription.
  ///
  /// In ja, this message translates to:
  /// **'折りたたみ端末のカバー画面で通常のAndroidまたは独立したDextopセッションを使用します'**
  String get experimentalCoverDisplayDescription;

  /// No description provided for @experimentalCoverDisplayUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'折りたたみ端末でのみ利用できます'**
  String get experimentalCoverDisplayUnavailable;

  /// No description provided for @experimentalForceLaptopMode.
  ///
  /// In ja, this message translates to:
  /// **'ラップトップモードを強制的に利用'**
  String get experimentalForceLaptopMode;

  /// No description provided for @experimentalForceLaptopModeDescription.
  ///
  /// In ja, this message translates to:
  /// **'非折りたたみ端末でもオーバーレイからラップトップモードを手動で起動できるようにします'**
  String get experimentalForceLaptopModeDescription;

  /// No description provided for @experimentalBlackBerryMode.
  ///
  /// In ja, this message translates to:
  /// **'BlackBerryモード'**
  String get experimentalBlackBerryMode;

  /// No description provided for @experimentalBlackBerryModeDescription.
  ///
  /// In ja, this message translates to:
  /// **'スマートフォン向けのコンパクトな物理キーボード風配列をオーバーレイから利用できるようにします'**
  String get experimentalBlackBerryModeDescription;

  /// No description provided for @blackBerryAutoStart.
  ///
  /// In ja, this message translates to:
  /// **'BlackBerryモードを自動で開く'**
  String get blackBerryAutoStart;

  /// No description provided for @blackBerryAutoStartDescription.
  ///
  /// In ja, this message translates to:
  /// **'縦持ちでDextopセッションを開始した時にBlackBerryキーボードを自動で表示します'**
  String get blackBerryAutoStartDescription;

  /// No description provided for @keyboardHaptics.
  ///
  /// In ja, this message translates to:
  /// **'キーボードのハプティック'**
  String get keyboardHaptics;

  /// No description provided for @keyboardHapticsDescription.
  ///
  /// In ja, this message translates to:
  /// **'キーボードのキーを操作した時に振動します'**
  String get keyboardHapticsDescription;

  /// No description provided for @pointerHaptics.
  ///
  /// In ja, this message translates to:
  /// **'カーソル操作のハプティック'**
  String get pointerHaptics;

  /// No description provided for @pointerHapticsDescription.
  ///
  /// In ja, this message translates to:
  /// **'トラックパッドでクリックやジェスチャーを操作した時に振動します'**
  String get pointerHapticsDescription;

  /// No description provided for @hapticsStrength.
  ///
  /// In ja, this message translates to:
  /// **'ハプティックの強さ'**
  String get hapticsStrength;

  /// No description provided for @nativeUnknownPermissionResult.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuから不明な権限結果が返されました'**
  String get nativeUnknownPermissionResult;

  /// No description provided for @nativeDevice.
  ///
  /// In ja, this message translates to:
  /// **'端末'**
  String get nativeDevice;

  /// No description provided for @nativeCoverDisplay.
  ///
  /// In ja, this message translates to:
  /// **'カバーディスプレイ'**
  String get nativeCoverDisplay;

  /// No description provided for @nativeCoverDisplayDescription.
  ///
  /// In ja, this message translates to:
  /// **'カバー画面で通常のAndroidを開くか、独立したDextopセッションを作成します'**
  String get nativeCoverDisplayDescription;

  /// No description provided for @nativeCoverAndroidDescription.
  ///
  /// In ja, this message translates to:
  /// **'カバー画面を通常のAndroidとして使用します。メイン側のDextopセッションは継続します。'**
  String get nativeCoverAndroidDescription;

  /// No description provided for @nativeCoverDextopDescription.
  ///
  /// In ja, this message translates to:
  /// **'カバー画面にメイン側とは独立したDextopセッションを作成します。'**
  String get nativeCoverDextopDescription;

  /// No description provided for @nativeOpenCoverAndroid.
  ///
  /// In ja, this message translates to:
  /// **'通常のAndroidを開く'**
  String get nativeOpenCoverAndroid;

  /// No description provided for @nativeStopCoverAndroid.
  ///
  /// In ja, this message translates to:
  /// **'Androidセッションを終了'**
  String get nativeStopCoverAndroid;

  /// No description provided for @nativeStartCoverDextop.
  ///
  /// In ja, this message translates to:
  /// **'カバー側にDextopセッションを作成'**
  String get nativeStartCoverDextop;

  /// No description provided for @nativeStopCoverDextop.
  ///
  /// In ja, this message translates to:
  /// **'カバー側のセッションを終了'**
  String get nativeStopCoverDextop;

  /// No description provided for @nativeCoverDisplayFailed.
  ///
  /// In ja, this message translates to:
  /// **'カバーディスプレイを変更できませんでした'**
  String get nativeCoverDisplayFailed;

  /// No description provided for @nativeBackButtons.
  ///
  /// In ja, this message translates to:
  /// **'背面ボタン'**
  String get nativeBackButtons;

  /// No description provided for @nativeBackButtonsDescription.
  ///
  /// In ja, this message translates to:
  /// **'カバー画面をL/R・L2/R2の背面ボタンとして使用します'**
  String get nativeBackButtonsDescription;

  /// No description provided for @nativeStartBackButtons.
  ///
  /// In ja, this message translates to:
  /// **'背面ボタンを開始'**
  String get nativeStartBackButtons;

  /// No description provided for @nativeStopBackButtons.
  ///
  /// In ja, this message translates to:
  /// **'背面ボタンを終了'**
  String get nativeStopBackButtons;

  /// No description provided for @nativeBackButtonsConfirmTitle.
  ///
  /// In ja, this message translates to:
  /// **'カバー画面を切り替えますか？'**
  String get nativeBackButtonsConfirmTitle;

  /// No description provided for @nativeBackButtonsConfirmMessage.
  ///
  /// In ja, this message translates to:
  /// **'現在のカバー画面の動作を終了して、背面ボタンを表示します。'**
  String get nativeBackButtonsConfirmMessage;

  /// No description provided for @nativeSwitchToResolutionSuffix.
  ///
  /// In ja, this message translates to:
  /// **'この解像度とDPIへ切り替えます'**
  String get nativeSwitchToResolutionSuffix;

  /// No description provided for @nativeShizukuUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを利用できません'**
  String get nativeShizukuUnavailable;

  /// No description provided for @nativeSelectedAppCannotLaunch.
  ///
  /// In ja, this message translates to:
  /// **'選択したアプリを起動できません'**
  String get nativeSelectedAppCannotLaunch;

  /// No description provided for @nativeShizukuBinderUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuへの接続を利用できません'**
  String get nativeShizukuBinderUnavailable;

  /// No description provided for @nativeMirrorSurfaceUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'ミラー表示領域を利用できません'**
  String get nativeMirrorSurfaceUnavailable;

  /// No description provided for @nativeRotationReleaseUnsupported.
  ///
  /// In ja, this message translates to:
  /// **'画面回転の固定解除に対応していません'**
  String get nativeRotationReleaseUnsupported;

  /// No description provided for @nativePerformanceHudFormat.
  ///
  /// In ja, this message translates to:
  /// **'%1\$.1f FPS  |  %2\$d MB\nバッテリー: %3\$d%%  |  %4\$s\nCPU温度: %6\$s  |  入力: %5\$s'**
  String get nativePerformanceHudFormat;

  /// No description provided for @nativeInputMouse.
  ///
  /// In ja, this message translates to:
  /// **'マウス'**
  String get nativeInputMouse;

  /// No description provided for @nativeInputTouch.
  ///
  /// In ja, this message translates to:
  /// **'タップ'**
  String get nativeInputTouch;

  /// No description provided for @nativeInputTrackpad.
  ///
  /// In ja, this message translates to:
  /// **'トラックパッド'**
  String get nativeInputTrackpad;

  /// No description provided for @nativeInputIdle.
  ///
  /// In ja, this message translates to:
  /// **'待機中'**
  String get nativeInputIdle;

  /// No description provided for @nativePhysicalMouse.
  ///
  /// In ja, this message translates to:
  /// **'物理マウスの入力先を切り替え'**
  String get nativePhysicalMouse;

  /// No description provided for @nativePhysicalKeyboard.
  ///
  /// In ja, this message translates to:
  /// **'物理キーボードの入力先を切り替え'**
  String get nativePhysicalKeyboard;

  /// No description provided for @nativePhysicalMouseDemo.
  ///
  /// In ja, this message translates to:
  /// **'物理マウスの入力先をAndroidとDextopの間で切り替えます。対応端末で外部ディスプレイ接続中に表示されます'**
  String get nativePhysicalMouseDemo;

  /// No description provided for @nativePhysicalKeyboardDemo.
  ///
  /// In ja, this message translates to:
  /// **'物理キーボードの入力先をAndroidとDextopの間で切り替えます。対応端末で外部ディスプレイ接続中に表示されます'**
  String get nativePhysicalKeyboardDemo;

  /// No description provided for @nativeTheThreeFingerGestureIsAnEssential.
  ///
  /// In ja, this message translates to:
  /// **'3本指ジェスチャーはDextop使用中に必須の操作方法です。\\n各ボタンをタップすると、ここに機能の説明が表示されます'**
  String get nativeTheThreeFingerGestureIsAnEssential;

  /// No description provided for @nativeAsusZenuiRogUiDesktop.
  ///
  /// In ja, this message translates to:
  /// **'ASUS ZenUI / ROG UI デスクトップ'**
  String get nativeAsusZenuiRogUiDesktop;

  /// No description provided for @nativeAndroidDesktopFreeform.
  ///
  /// In ja, this message translates to:
  /// **'Android デスクトップ（Freeform）'**
  String get nativeAndroidDesktopFreeform;

  /// No description provided for @nativeColorosDesktop.
  ///
  /// In ja, this message translates to:
  /// **'ColorOS 系デスクトップ'**
  String get nativeColorosDesktop;

  /// No description provided for @nativeAdjustTheVolumeOfPlaybackOnDextop.
  ///
  /// In ja, this message translates to:
  /// **'Dextopで再生する音量を調整します'**
  String get nativeAdjustTheVolumeOfPlaybackOnDextop;

  /// No description provided for @nativeSwitchBetweenPortraitAndLandscapeOrientationOf.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの縦向きと横向きを切り替えます'**
  String get nativeSwitchBetweenPortraitAndLandscapeOrientationOf;

  /// No description provided for @nativeSwitchDextopResolutionAndDpi.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの解像度とDPIを切り替えます'**
  String get nativeSwitchDextopResolutionAndDpi;

  /// No description provided for @nativePauseDextopAndReturnYourAndroidTo.
  ///
  /// In ja, this message translates to:
  /// **'Dextopを一時停止し、Androidを通常操作できる状態へ戻します'**
  String get nativePauseDextopAndReturnYourAndroidTo;

  /// No description provided for @nativeTerminateYourDextopSession.
  ///
  /// In ja, this message translates to:
  /// **'Dextopセッションを終了します'**
  String get nativeTerminateYourDextopSession;

  /// No description provided for @nativeAdjustTheBrightnessOfTheDesktopDisplay.
  ///
  /// In ja, this message translates to:
  /// **'Dextop表示の明るさを調整します'**
  String get nativeAdjustTheBrightnessOfTheDesktopDisplay;

  /// No description provided for @nativeHonorMagicosDesktop.
  ///
  /// In ja, this message translates to:
  /// **'HONOR MagicOS デスクトップ'**
  String get nativeHonorMagicosDesktop;

  /// No description provided for @nativeHuaweiEmuiDesktop.
  ///
  /// In ja, this message translates to:
  /// **'Huawei EMUI デスクトップ'**
  String get nativeHuaweiEmuiDesktop;

  /// No description provided for @nativeHyperosMiuiDesktop.
  ///
  /// In ja, this message translates to:
  /// **'HyperOS / MIUI デスクトップ'**
  String get nativeHyperosMiuiDesktop;

  /// No description provided for @nativeMotorolaLenovoDesktop.
  ///
  /// In ja, this message translates to:
  /// **'Motorola / Lenovo デスクトップ'**
  String get nativeMotorolaLenovoDesktop;

  /// No description provided for @nativeNothingOsDesktop.
  ///
  /// In ja, this message translates to:
  /// **'Nothing OS デスクトップ'**
  String get nativeNothingOsDesktop;

  /// No description provided for @nativeOriginosFuntouchOsDesktop.
  ///
  /// In ja, this message translates to:
  /// **'OriginOS / Funtouch OS デスクトップ'**
  String get nativeOriginosFuntouchOsDesktop;

  /// No description provided for @nativePixelAndroidDesktop.
  ///
  /// In ja, this message translates to:
  /// **'Pixel Android デスクトップ'**
  String get nativePixelAndroidDesktop;

  /// No description provided for @nativeShizukuPermissionCheckTimedOut.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuの権限確認がタイムアウトしました'**
  String get nativeShizukuPermissionCheckTimedOut;

  /// No description provided for @nativeRequiresConnectionToShizukuAndPermissions.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuへの接続と権限許可が必要です'**
  String get nativeRequiresConnectionToShizukuAndPermissions;

  /// No description provided for @nativePermissionDeniedToShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuへの権限が拒否されました'**
  String get nativePermissionDeniedToShizuku;

  /// No description provided for @nativePleaseInstallShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuをインストールしてください'**
  String get nativePleaseInstallShizuku;

  /// No description provided for @nativePleaseStartShizuku.
  ///
  /// In ja, this message translates to:
  /// **'Shizukuを起動してください'**
  String get nativePleaseStartShizuku;

  /// No description provided for @nativeRemoveThisResolution.
  ///
  /// In ja, this message translates to:
  /// **'この解像度を削除'**
  String get nativeRemoveThisResolution;

  /// No description provided for @nativeNoAppSelected.
  ///
  /// In ja, this message translates to:
  /// **'アプリが選択されていません'**
  String get nativeNoAppSelected;

  /// No description provided for @nativeCouldNotStartApp.
  ///
  /// In ja, this message translates to:
  /// **'アプリを起動できませんでした'**
  String get nativeCouldNotStartApp;

  /// No description provided for @nativeAddCustomResolution.
  ///
  /// In ja, this message translates to:
  /// **'カスタム解像度を追加'**
  String get nativeAddCustomResolution;

  /// No description provided for @nativeRotate180.
  ///
  /// In ja, this message translates to:
  /// **'180度回転'**
  String get nativeRotate180;

  /// No description provided for @nativeCast.
  ///
  /// In ja, this message translates to:
  /// **'キャスト'**
  String get nativeCast;

  /// No description provided for @nativeCastDescription.
  ///
  /// In ja, this message translates to:
  /// **'キャスト先を選択'**
  String get nativeCastDescription;

  /// No description provided for @nativeNoCastDevices.
  ///
  /// In ja, this message translates to:
  /// **'利用可能なGoogle Castデバイスがありません'**
  String get nativeNoCastDevices;

  /// No description provided for @nativeCastUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'Google Castを初期化できませんでした'**
  String get nativeCastUnavailable;

  /// No description provided for @nativeCasting.
  ///
  /// In ja, this message translates to:
  /// **'キャスト中'**
  String get nativeCasting;

  /// No description provided for @nativeStopCasting.
  ///
  /// In ja, this message translates to:
  /// **'キャストを終了'**
  String get nativeStopCasting;

  /// No description provided for @nativeScanAgain.
  ///
  /// In ja, this message translates to:
  /// **'再スキャン'**
  String get nativeScanAgain;

  /// No description provided for @nativeScanning.
  ///
  /// In ja, this message translates to:
  /// **'スキャン中…'**
  String get nativeScanning;

  /// No description provided for @nativeCursor.
  ///
  /// In ja, this message translates to:
  /// **'カーソル'**
  String get nativeCursor;

  /// No description provided for @nativeTap.
  ///
  /// In ja, this message translates to:
  /// **'タップ'**
  String get nativeTap;

  /// No description provided for @nativeTapToExit.
  ///
  /// In ja, this message translates to:
  /// **'タップして終了'**
  String get nativeTapToExit;

  /// No description provided for @nativeTapToOpen.
  ///
  /// In ja, this message translates to:
  /// **'タップして開く'**
  String get nativeTapToOpen;

  /// No description provided for @nativeYouCanRearrangeTheLayoutInThe.
  ///
  /// In ja, this message translates to:
  /// **'ボタンを長押しして、操作パネル内の配置を並べ替えられます'**
  String get nativeYouCanRearrangeTheLayoutInThe;

  /// No description provided for @nativeWorkSpace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペース'**
  String get nativeWorkSpace;

  /// No description provided for @nativeExpandWorkspace.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースを展開'**
  String get nativeExpandWorkspace;

  /// No description provided for @nativeTemporarilyReturnToAndroid.
  ///
  /// In ja, this message translates to:
  /// **'一時的にAndroidに戻る'**
  String get nativeTemporarilyReturnToAndroid;

  /// No description provided for @nativeLaptopMode.
  ///
  /// In ja, this message translates to:
  /// **'ラップトップモード'**
  String get nativeLaptopMode;

  /// No description provided for @nativeLaptopModeDescription.
  ///
  /// In ja, this message translates to:
  /// **'折りたたみ端末の下半分にキーボードとトラックパッドを表示します'**
  String get nativeLaptopModeDescription;

  /// No description provided for @nativeKeyboardStyle.
  ///
  /// In ja, this message translates to:
  /// **'スタイル'**
  String get nativeKeyboardStyle;

  /// No description provided for @nativeBlackBerryMode.
  ///
  /// In ja, this message translates to:
  /// **'BlackBerryモード'**
  String get nativeBlackBerryMode;

  /// No description provided for @nativeBlackBerryLayout.
  ///
  /// In ja, this message translates to:
  /// **'BlackBerryレイアウト'**
  String get nativeBlackBerryLayout;

  /// No description provided for @nativeAutomaticLayout.
  ///
  /// In ja, this message translates to:
  /// **'自動レイアウト'**
  String get nativeAutomaticLayout;

  /// No description provided for @nativeManualHeight.
  ///
  /// In ja, this message translates to:
  /// **'高さを手動調整'**
  String get nativeManualHeight;

  /// No description provided for @nativeKeyboardHeight.
  ///
  /// In ja, this message translates to:
  /// **'キーボードの高さ'**
  String get nativeKeyboardHeight;

  /// No description provided for @nativeBlackBerryModeDescription.
  ///
  /// In ja, this message translates to:
  /// **'スマートフォン向けのコンパクトなキーボードだけを表示します'**
  String get nativeBlackBerryModeDescription;

  /// No description provided for @nativeVirtualGamepad.
  ///
  /// In ja, this message translates to:
  /// **'仮想ゲームパッド'**
  String get nativeVirtualGamepad;

  /// No description provided for @nativeVirtualGamepadDescription.
  ///
  /// In ja, this message translates to:
  /// **'ABXY、スティック、トリガーなどを備えた仮想ゲームパッドを表示します'**
  String get nativeVirtualGamepadDescription;

  /// No description provided for @nativeGamepadLayout.
  ///
  /// In ja, this message translates to:
  /// **'ゲームパッドレイアウト'**
  String get nativeGamepadLayout;

  /// No description provided for @nativeGameBoyStyle.
  ///
  /// In ja, this message translates to:
  /// **'ゲームボーイスタイル'**
  String get nativeGameBoyStyle;

  /// No description provided for @nativeGameBoyStyleDescription.
  ///
  /// In ja, this message translates to:
  /// **'ゲームボーイ風の十字キー、A/B、SELECT/STARTを表示します'**
  String get nativeGameBoyStyleDescription;

  /// No description provided for @nativeOk.
  ///
  /// In ja, this message translates to:
  /// **'OK'**
  String get nativeOk;

  /// No description provided for @nativeCancel.
  ///
  /// In ja, this message translates to:
  /// **'キャンセル'**
  String get nativeCancel;

  /// No description provided for @nativeKeyboardSettings.
  ///
  /// In ja, this message translates to:
  /// **'キーボード設定'**
  String get nativeKeyboardSettings;

  /// No description provided for @nativeKeyboardSettingsDescription.
  ///
  /// In ja, this message translates to:
  /// **'ラップトップキーボードの外観をカスタマイズします'**
  String get nativeKeyboardSettingsDescription;

  /// No description provided for @nativeTheme.
  ///
  /// In ja, this message translates to:
  /// **'テーマ'**
  String get nativeTheme;

  /// No description provided for @nativeSwipeLanguage.
  ///
  /// In ja, this message translates to:
  /// **'なぞり入力の言語'**
  String get nativeSwipeLanguage;

  /// No description provided for @nativeSwipeLanguageDescription.
  ///
  /// In ja, this message translates to:
  /// **'タップ入力は現在のIMEを引き続き使用します'**
  String get nativeSwipeLanguageDescription;

  /// No description provided for @nativeKeyboardThemeStandard.
  ///
  /// In ja, this message translates to:
  /// **'標準'**
  String get nativeKeyboardThemeStandard;

  /// No description provided for @nativeKeyboardThemeCrimson.
  ///
  /// In ja, this message translates to:
  /// **'クリムゾン'**
  String get nativeKeyboardThemeCrimson;

  /// No description provided for @nativeKeyboardThemeCloud.
  ///
  /// In ja, this message translates to:
  /// **'Cloud Pop'**
  String get nativeKeyboardThemeCloud;

  /// No description provided for @nativeKeyboardThemeAmoled.
  ///
  /// In ja, this message translates to:
  /// **'AMOLED'**
  String get nativeKeyboardThemeAmoled;

  /// No description provided for @nativeKeyboardThemeStandardDescription.
  ///
  /// In ja, this message translates to:
  /// **'落ち着いたダークキーボード'**
  String get nativeKeyboardThemeStandardDescription;

  /// No description provided for @nativeKeyboardThemeCrimsonDescription.
  ///
  /// In ja, this message translates to:
  /// **'折りたたみPCをイメージした暖色のクリムゾン'**
  String get nativeKeyboardThemeCrimsonDescription;

  /// No description provided for @nativeKeyboardThemeCloudDescription.
  ///
  /// In ja, this message translates to:
  /// **'やわらかな雲色のキーボード'**
  String get nativeKeyboardThemeCloudDescription;

  /// No description provided for @nativeKeyboardThemeAmoledDescription.
  ///
  /// In ja, this message translates to:
  /// **'黒を基調にした省電力キーボード'**
  String get nativeKeyboardThemeAmoledDescription;

  /// No description provided for @nativeKeyboardThemeCustomDescription.
  ///
  /// In ja, this message translates to:
  /// **'カスタムキーボードテーマ'**
  String get nativeKeyboardThemeCustomDescription;

  /// No description provided for @nativeOpenDextopWithYourSavedAppPlacement.
  ///
  /// In ja, this message translates to:
  /// **'保存されたアプリ配置でDextopを開きます'**
  String get nativeOpenDextopWithYourSavedAppPlacement;

  /// No description provided for @nativeSaveAndApply.
  ///
  /// In ja, this message translates to:
  /// **'保存して適用'**
  String get nativeSaveAndApply;

  /// No description provided for @nativeFailedToSaveUnableToRetrieveRunning.
  ///
  /// In ja, this message translates to:
  /// **'保存できませんでした：Dextop上で起動中のアプリを取得できません。'**
  String get nativeFailedToSaveUnableToRetrieveRunning;

  /// No description provided for @nativeFailedToSaveFailedToWriteTo.
  ///
  /// In ja, this message translates to:
  /// **'保存できませんでした：端末ストレージへの書き込みに失敗しました。'**
  String get nativeFailedToSaveFailedToWriteTo;

  /// No description provided for @nativeViewSavedWorkspacesAndSaveCurrentArrangement.
  ///
  /// In ja, this message translates to:
  /// **'保存済みワークスペースの表示と、現在の配置の保存ができます'**
  String get nativeViewSavedWorkspacesAndSaveCurrentArrangement;

  /// No description provided for @nativeNoSavedWorkspaces.
  ///
  /// In ja, this message translates to:
  /// **'保存済みワークスペースはありません'**
  String get nativeNoSavedWorkspaces;

  /// No description provided for @nativePleaseStartDextopFirst.
  ///
  /// In ja, this message translates to:
  /// **'先にDextopを開始してください'**
  String get nativePleaseStartDextopFirst;

  /// No description provided for @nativeReconnect.
  ///
  /// In ja, this message translates to:
  /// **'再接続'**
  String get nativeReconnect;

  /// No description provided for @nativeWidth.
  ///
  /// In ja, this message translates to:
  /// **'幅'**
  String get nativeWidth;

  /// No description provided for @nativeReturn.
  ///
  /// In ja, this message translates to:
  /// **'戻る'**
  String get nativeReturn;

  /// No description provided for @nativePermissionRequestInProgress.
  ///
  /// In ja, this message translates to:
  /// **'権限リクエストが進行中です'**
  String get nativePermissionRequestInProgress;

  /// No description provided for @nativeHorizontalHolding.
  ///
  /// In ja, this message translates to:
  /// **'横持ち'**
  String get nativeHorizontalHolding;

  /// No description provided for @nativeSaveTheCurrentAppArrangementAsA.
  ///
  /// In ja, this message translates to:
  /// **'現在のアプリ配置をワークスペースとして保存します'**
  String get nativeSaveTheCurrentAppArrangementAsA;

  /// No description provided for @nativeAddCurrentAppPlacement.
  ///
  /// In ja, this message translates to:
  /// **'現在のアプリ配置を追加'**
  String get nativeAddCurrentAppPlacement;

  /// No description provided for @nativeScreenBrightness.
  ///
  /// In ja, this message translates to:
  /// **'画面の明るさ'**
  String get nativeScreenBrightness;

  /// No description provided for @nativeUseTheScreenAsATrackpadTo.
  ///
  /// In ja, this message translates to:
  /// **'画面をトラックパッドとして使い、カーソルを操作します'**
  String get nativeUseTheScreenAsATrackpadTo;

  /// No description provided for @nativeEnd.
  ///
  /// In ja, this message translates to:
  /// **'終了'**
  String get nativeEnd;

  /// No description provided for @nativeEdit.
  ///
  /// In ja, this message translates to:
  /// **'編集'**
  String get nativeEdit;

  /// No description provided for @nativeVerticalHolding.
  ///
  /// In ja, this message translates to:
  /// **'縦持ち'**
  String get nativeVerticalHolding;

  /// No description provided for @nativeReconnectIfYouHaveDisplayOrConnection.
  ///
  /// In ja, this message translates to:
  /// **'表示や接続に問題がある場合に再接続します'**
  String get nativeReconnectIfYouHaveDisplayOrConnection;

  /// No description provided for @nativeDisplayProfileIsOutOfRange.
  ///
  /// In ja, this message translates to:
  /// **'表示プロファイルが範囲外です'**
  String get nativeDisplayProfileIsOutOfRange;

  /// No description provided for @nativeResolution.
  ///
  /// In ja, this message translates to:
  /// **'解像度'**
  String get nativeResolution;

  /// No description provided for @nativeEditResolution.
  ///
  /// In ja, this message translates to:
  /// **'解像度を編集'**
  String get nativeEditResolution;

  /// No description provided for @nativeAddResolution.
  ///
  /// In ja, this message translates to:
  /// **'解像度を追加'**
  String get nativeAddResolution;

  /// No description provided for @nativeSendsTheTouchedPositionDirectlyToDextop.
  ///
  /// In ja, this message translates to:
  /// **'触れた位置をDextopへ直接タップとして送ります'**
  String get nativeSendsTheTouchedPositionDirectlyToDextop;

  /// No description provided for @nativeAddAndApply.
  ///
  /// In ja, this message translates to:
  /// **'追加して適用'**
  String get nativeAddAndApply;

  /// No description provided for @nativeEditPlacement.
  ///
  /// In ja, this message translates to:
  /// **'配置を編集'**
  String get nativeEditPlacement;

  /// No description provided for @nativeCompletePlacementEdit.
  ///
  /// In ja, this message translates to:
  /// **'配置編集を完了'**
  String get nativeCompletePlacementEdit;

  /// No description provided for @nativeVolume.
  ///
  /// In ja, this message translates to:
  /// **'音量'**
  String get nativeVolume;

  /// No description provided for @nativeHeight.
  ///
  /// In ja, this message translates to:
  /// **'高さ'**
  String get nativeHeight;

  /// No description provided for @multiTouchUpgradeTitle.
  ///
  /// In ja, this message translates to:
  /// **'アプリが更新され、ジェスチャーが変更されました。'**
  String get multiTouchUpgradeTitle;

  /// No description provided for @multiTouchUpgradeBody.
  ///
  /// In ja, this message translates to:
  /// **'マルチタッチに対応し、ジェスチャー操作が更新されました。'**
  String get multiTouchUpgradeBody;

  /// No description provided for @multiTouchUpgradeLandscape.
  ///
  /// In ja, this message translates to:
  /// **'横向きの場合\\n画面左から右に3本指でスワイプ'**
  String get multiTouchUpgradeLandscape;

  /// No description provided for @multiTouchUpgradePortrait.
  ///
  /// In ja, this message translates to:
  /// **'縦持ちの場合\\n画面上から下に3本指でスワイプ'**
  String get multiTouchUpgradePortrait;

  /// No description provided for @multiTouchUpgradeClose.
  ///
  /// In ja, this message translates to:
  /// **'確認'**
  String get multiTouchUpgradeClose;

  /// No description provided for @appUpdatedTitle.
  ///
  /// In ja, this message translates to:
  /// **'{version}へ更新されました！'**
  String appUpdatedTitle(String version);

  /// No description provided for @appUpdatedMessage.
  ///
  /// In ja, this message translates to:
  /// **'Dextopが最新バージョンになりました。'**
  String get appUpdatedMessage;

  /// No description provided for @androidSwipeImeLabel.
  ///
  /// In ja, this message translates to:
  /// **'Dextop なぞり入力'**
  String get androidSwipeImeLabel;

  /// No description provided for @androidAccessibilityServiceDescription.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの仮想ディスプレイ、入力、操作パネルを制御します'**
  String get androidAccessibilityServiceDescription;

  /// No description provided for @androidEmbeddedPairingChannel.
  ///
  /// In ja, this message translates to:
  /// **'内蔵アクセスサービスの設定'**
  String get androidEmbeddedPairingChannel;

  /// No description provided for @androidEmbeddedPairingTitle.
  ///
  /// In ja, this message translates to:
  /// **'Dextopをペア設定'**
  String get androidEmbeddedPairingTitle;

  /// No description provided for @androidEmbeddedPairingNotificationText.
  ///
  /// In ja, this message translates to:
  /// **'ワイヤレスデバッグに表示された6桁のコードを入力してください'**
  String get androidEmbeddedPairingNotificationText;

  /// No description provided for @androidEmbeddedPairingCode.
  ///
  /// In ja, this message translates to:
  /// **'6桁のペア設定コード'**
  String get androidEmbeddedPairingCode;

  /// No description provided for @androidEmbeddedPairingEnterCode.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定コードを入力'**
  String get androidEmbeddedPairingEnterCode;

  /// No description provided for @androidEmbeddedPairingSuccess.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定に成功しました'**
  String get androidEmbeddedPairingSuccess;

  /// No description provided for @androidEmbeddedPairingSuccessMessage.
  ///
  /// In ja, this message translates to:
  /// **'Dextop アクセスに接続しました。Dextop に戻ってください。'**
  String get androidEmbeddedPairingSuccessMessage;

  /// No description provided for @androidEmbeddedPairingFailed.
  ///
  /// In ja, this message translates to:
  /// **'Dextopを接続できませんでした'**
  String get androidEmbeddedPairingFailed;

  /// No description provided for @androidEmbeddedPairingInvalidCode.
  ///
  /// In ja, this message translates to:
  /// **'6桁のコードを入力してください'**
  String get androidEmbeddedPairingInvalidCode;

  /// No description provided for @androidEmbeddedPairingSearching.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定サービスを検索中'**
  String get androidEmbeddedPairingSearching;

  /// No description provided for @androidEmbeddedPairingServiceFound.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定サービスが見つかりました'**
  String get androidEmbeddedPairingServiceFound;

  /// No description provided for @androidEmbeddedPairingServiceNotFound.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定サービスが見つかりません'**
  String get androidEmbeddedPairingServiceNotFound;

  /// No description provided for @androidEmbeddedPairingRetry.
  ///
  /// In ja, this message translates to:
  /// **'再試行'**
  String get androidEmbeddedPairingRetry;

  /// No description provided for @androidEmbeddedPairingInProgress.
  ///
  /// In ja, this message translates to:
  /// **'ペア設定中'**
  String get androidEmbeddedPairingInProgress;

  /// No description provided for @windowManager.
  ///
  /// In ja, this message translates to:
  /// **'使用WM'**
  String get windowManager;

  /// No description provided for @windowManagerSystem.
  ///
  /// In ja, this message translates to:
  /// **'システム内蔵デスクトップモード'**
  String get windowManagerSystem;

  /// No description provided for @windowManagerSystemDescription.
  ///
  /// In ja, this message translates to:
  /// **'Samsung DeXやAndroidのデスクトップウィンドウ機能をそのまま使用します'**
  String get windowManagerSystemDescription;

  /// No description provided for @windowManagerPlasma.
  ///
  /// In ja, this message translates to:
  /// **'Dextop Plasma（独自WM）'**
  String get windowManagerPlasma;

  /// No description provided for @windowManagerPlasmaDescription.
  ///
  /// In ja, this message translates to:
  /// **'DextopがKDE Plasma 6風のデスクトップ、パネル、ウィンドウ装飾、タイル配置、仮想デスクトップを描画します'**
  String get windowManagerPlasmaDescription;

  /// No description provided for @windowManagerPlasmaV2.
  ///
  /// In ja, this message translates to:
  /// **'Dextop Plasma v2（合成型WM）'**
  String get windowManagerPlasmaV2;

  /// No description provided for @windowManagerPlasmaV2Description.
  ///
  /// In ja, this message translates to:
  /// **'アプリごとに専用の仮想ディスプレイを作り、その画面をDextopが描くBreezeウィンドウの中に表示します。ドラッグ・リサイズ・アニメーション・仮想デスクトップがDextop内で完結し、パネルからネットワーク・音量・電源を操作できます。'**
  String get windowManagerPlasmaV2Description;

  /// No description provided for @windowManagerAppliedLive.
  ///
  /// In ja, this message translates to:
  /// **'実行中のデスクトップへ適用しました'**
  String get windowManagerAppliedLive;

  /// No description provided for @plasmaSettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'Dextop Plasmaの設定'**
  String get plasmaSettingsTitle;

  /// No description provided for @plasmaSettingsSummary.
  ///
  /// In ja, this message translates to:
  /// **'外観、パネル、仮想デスクトップ、アニメーション'**
  String get plasmaSettingsSummary;

  /// No description provided for @plasmaHotCorner.
  ///
  /// In ja, this message translates to:
  /// **'左上のホットコーナー'**
  String get plasmaHotCorner;

  /// No description provided for @plasmaHotCornerDescription.
  ///
  /// In ja, this message translates to:
  /// **'ポインターを左上の角へ動かすとOverviewを開きます'**
  String get plasmaHotCornerDescription;

  /// No description provided for @plasmaShortcutsTitle.
  ///
  /// In ja, this message translates to:
  /// **'キーボードショートカット'**
  String get plasmaShortcutsTitle;

  /// No description provided for @plasmaShortcutsBody.
  ///
  /// In ja, this message translates to:
  /// **'Meta: Kickoff\nAlt+Space / Alt+F2: KRunner\nMeta+W: Overview\nAlt+Tab: ウィンドウ切替\nMeta+矢印: クイックタイル\nMeta+PgUp / PgDn: 最大化 / 最小化\nMeta+D: デスクトップを表示\nCtrl+F1〜F4 / Meta+Ctrl+←→: 仮想デスクトップ\nAlt+F3: ウィンドウ操作メニュー\nAlt+F4: 閉じる'**
  String get plasmaShortcutsBody;

  /// No description provided for @nativePlasmaAccentColor.
  ///
  /// In ja, this message translates to:
  /// **'アクセントカラー'**
  String get nativePlasmaAccentColor;

  /// No description provided for @nativePlasmaAddToFavorites.
  ///
  /// In ja, this message translates to:
  /// **'お気に入りに追加'**
  String get nativePlasmaAddToFavorites;

  /// No description provided for @nativePlasmaAllApplications.
  ///
  /// In ja, this message translates to:
  /// **'すべてのアプリケーション'**
  String get nativePlasmaAllApplications;

  /// No description provided for @nativePlasmaAllDesktops.
  ///
  /// In ja, this message translates to:
  /// **'すべてのデスクトップ'**
  String get nativePlasmaAllDesktops;

  /// No description provided for @nativePlasmaAnimationSpeed.
  ///
  /// In ja, this message translates to:
  /// **'アニメーション速度'**
  String get nativePlasmaAnimationSpeed;

  /// No description provided for @nativePlasmaAppInfo.
  ///
  /// In ja, this message translates to:
  /// **'アプリ情報'**
  String get nativePlasmaAppInfo;

  /// No description provided for @nativePlasmaApplication.
  ///
  /// In ja, this message translates to:
  /// **'アプリケーション'**
  String get nativePlasmaApplication;

  /// No description provided for @nativePlasmaApplications.
  ///
  /// In ja, this message translates to:
  /// **'アプリケーション'**
  String get nativePlasmaApplications;

  /// No description provided for @nativePlasmaAudioVolume.
  ///
  /// In ja, this message translates to:
  /// **'音量'**
  String get nativePlasmaAudioVolume;

  /// No description provided for @nativePlasmaCalculatorCopy.
  ///
  /// In ja, this message translates to:
  /// **'計算結果 — クリックでコピー'**
  String get nativePlasmaCalculatorCopy;

  /// No description provided for @nativePlasmaCategoryGames.
  ///
  /// In ja, this message translates to:
  /// **'ゲーム'**
  String get nativePlasmaCategoryGames;

  /// No description provided for @nativePlasmaCategoryGraphics.
  ///
  /// In ja, this message translates to:
  /// **'グラフィック'**
  String get nativePlasmaCategoryGraphics;

  /// No description provided for @nativePlasmaCategoryInternet.
  ///
  /// In ja, this message translates to:
  /// **'インターネット'**
  String get nativePlasmaCategoryInternet;

  /// No description provided for @nativePlasmaCategoryLost.
  ///
  /// In ja, this message translates to:
  /// **'その他'**
  String get nativePlasmaCategoryLost;

  /// No description provided for @nativePlasmaCategoryMultimedia.
  ///
  /// In ja, this message translates to:
  /// **'マルチメディア'**
  String get nativePlasmaCategoryMultimedia;

  /// No description provided for @nativePlasmaCategoryNews.
  ///
  /// In ja, this message translates to:
  /// **'ニュース'**
  String get nativePlasmaCategoryNews;

  /// No description provided for @nativePlasmaCategoryOffice.
  ///
  /// In ja, this message translates to:
  /// **'オフィス'**
  String get nativePlasmaCategoryOffice;

  /// No description provided for @nativePlasmaCategorySystem.
  ///
  /// In ja, this message translates to:
  /// **'システム'**
  String get nativePlasmaCategorySystem;

  /// No description provided for @nativePlasmaCategoryTravel.
  ///
  /// In ja, this message translates to:
  /// **'地図・旅行'**
  String get nativePlasmaCategoryTravel;

  /// No description provided for @nativePlasmaCategoryVideo.
  ///
  /// In ja, this message translates to:
  /// **'ビデオ'**
  String get nativePlasmaCategoryVideo;

  /// No description provided for @nativePlasmaCharging.
  ///
  /// In ja, this message translates to:
  /// **'充電中'**
  String get nativePlasmaCharging;

  /// No description provided for @nativePlasmaClose.
  ///
  /// In ja, this message translates to:
  /// **'閉じる'**
  String get nativePlasmaClose;

  /// No description provided for @nativePlasmaCloseAll.
  ///
  /// In ja, this message translates to:
  /// **'すべて閉じる'**
  String get nativePlasmaCloseAll;

  /// No description provided for @nativePlasmaColorScheme.
  ///
  /// In ja, this message translates to:
  /// **'配色'**
  String get nativePlasmaColorScheme;

  /// No description provided for @nativePlasmaComputer.
  ///
  /// In ja, this message translates to:
  /// **'コンピュータ'**
  String get nativePlasmaComputer;

  /// No description provided for @nativePlasmaConfigureAudio.
  ///
  /// In ja, this message translates to:
  /// **'オーディオデバイスを設定…'**
  String get nativePlasmaConfigureAudio;

  /// No description provided for @nativePlasmaConfigureDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップと壁紙を設定…'**
  String get nativePlasmaConfigureDesktop;

  /// No description provided for @nativePlasmaConfigureNetwork.
  ///
  /// In ja, this message translates to:
  /// **'ネットワーク接続を設定…'**
  String get nativePlasmaConfigureNetwork;

  /// No description provided for @nativePlasmaConfigurePower.
  ///
  /// In ja, this message translates to:
  /// **'電源管理を設定…'**
  String get nativePlasmaConfigurePower;

  /// No description provided for @nativePlasmaConnected.
  ///
  /// In ja, this message translates to:
  /// **'接続済み'**
  String get nativePlasmaConnected;

  /// No description provided for @nativePlasmaDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ'**
  String get nativePlasmaDesktop;

  /// No description provided for @nativePlasmaDesktopN.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ %1\$d'**
  String get nativePlasmaDesktopN;

  /// No description provided for @nativePlasmaDeviceSpeaker.
  ///
  /// In ja, this message translates to:
  /// **'端末のスピーカー'**
  String get nativePlasmaDeviceSpeaker;

  /// No description provided for @nativePlasmaDextopSettings.
  ///
  /// In ja, this message translates to:
  /// **'Dextopの設定'**
  String get nativePlasmaDextopSettings;

  /// No description provided for @nativePlasmaDischarging.
  ///
  /// In ja, this message translates to:
  /// **'放電中'**
  String get nativePlasmaDischarging;

  /// No description provided for @nativePlasmaDisconnected.
  ///
  /// In ja, this message translates to:
  /// **'未接続'**
  String get nativePlasmaDisconnected;

  /// No description provided for @nativePlasmaDocked.
  ///
  /// In ja, this message translates to:
  /// **'画面端に固定'**
  String get nativePlasmaDocked;

  /// No description provided for @nativePlasmaFavorites.
  ///
  /// In ja, this message translates to:
  /// **'お気に入り'**
  String get nativePlasmaFavorites;

  /// No description provided for @nativePlasmaFloating.
  ///
  /// In ja, this message translates to:
  /// **'フローティング'**
  String get nativePlasmaFloating;

  /// No description provided for @nativePlasmaFollowSystem.
  ///
  /// In ja, this message translates to:
  /// **'システムに合わせる'**
  String get nativePlasmaFollowSystem;

  /// No description provided for @nativePlasmaInstant.
  ///
  /// In ja, this message translates to:
  /// **'なし'**
  String get nativePlasmaInstant;

  /// No description provided for @nativePlasmaKrunnerHint.
  ///
  /// In ja, this message translates to:
  /// **'検索…'**
  String get nativePlasmaKrunnerHint;

  /// No description provided for @nativePlasmaLeave.
  ///
  /// In ja, this message translates to:
  /// **'終了…'**
  String get nativePlasmaLeave;

  /// No description provided for @nativePlasmaLogOut.
  ///
  /// In ja, this message translates to:
  /// **'ログアウト'**
  String get nativePlasmaLogOut;

  /// No description provided for @nativePlasmaLoggingOutIn.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d 秒後にシステムデスクトップへ戻ります'**
  String get nativePlasmaLoggingOutIn;

  /// No description provided for @nativePlasmaMaximize.
  ///
  /// In ja, this message translates to:
  /// **'最大化'**
  String get nativePlasmaMaximize;

  /// No description provided for @nativePlasmaMinimize.
  ///
  /// In ja, this message translates to:
  /// **'最小化'**
  String get nativePlasmaMinimize;

  /// No description provided for @nativePlasmaMobileData.
  ///
  /// In ja, this message translates to:
  /// **'モバイルデータ'**
  String get nativePlasmaMobileData;

  /// No description provided for @nativePlasmaMoveToDesktopN.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ %1\$d へ移動'**
  String get nativePlasmaMoveToDesktopN;

  /// No description provided for @nativePlasmaNetworks.
  ///
  /// In ja, this message translates to:
  /// **'ネットワーク'**
  String get nativePlasmaNetworks;

  /// No description provided for @nativePlasmaNewInstance.
  ///
  /// In ja, this message translates to:
  /// **'新しいインスタンスを開始'**
  String get nativePlasmaNewInstance;

  /// No description provided for @nativePlasmaNoActiveNetwork.
  ///
  /// In ja, this message translates to:
  /// **'有効なネットワークがありません'**
  String get nativePlasmaNoActiveNetwork;

  /// No description provided for @nativePlasmaNoFavorites.
  ///
  /// In ja, this message translates to:
  /// **'お気に入りはまだありません。アプリを右クリックして追加できます。'**
  String get nativePlasmaNoFavorites;

  /// No description provided for @nativePlasmaNoMatches.
  ///
  /// In ja, this message translates to:
  /// **'一致する項目はありません'**
  String get nativePlasmaNoMatches;

  /// No description provided for @nativePlasmaNoWindows.
  ///
  /// In ja, this message translates to:
  /// **'このデスクトップにウィンドウはありません'**
  String get nativePlasmaNoWindows;

  /// No description provided for @nativePlasmaNothingHere.
  ///
  /// In ja, this message translates to:
  /// **'項目はありません'**
  String get nativePlasmaNothingHere;

  /// No description provided for @nativePlasmaOpen.
  ///
  /// In ja, this message translates to:
  /// **'開く'**
  String get nativePlasmaOpen;

  /// No description provided for @nativePlasmaOverview.
  ///
  /// In ja, this message translates to:
  /// **'Overview'**
  String get nativePlasmaOverview;

  /// No description provided for @nativePlasmaOverviewSearch.
  ///
  /// In ja, this message translates to:
  /// **'入力して検索…'**
  String get nativePlasmaOverviewSearch;

  /// No description provided for @nativePlasmaPanel.
  ///
  /// In ja, this message translates to:
  /// **'パネル'**
  String get nativePlasmaPanel;

  /// No description provided for @nativePlasmaPeekAtDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップを表示'**
  String get nativePlasmaPeekAtDesktop;

  /// No description provided for @nativePlasmaPinToTaskManager.
  ///
  /// In ja, this message translates to:
  /// **'タスクマネージャーに固定'**
  String get nativePlasmaPinToTaskManager;

  /// No description provided for @nativePlasmaPlaces.
  ///
  /// In ja, this message translates to:
  /// **'場所'**
  String get nativePlasmaPlaces;

  /// No description provided for @nativePlasmaPowerAndBattery.
  ///
  /// In ja, this message translates to:
  /// **'電源とバッテリー'**
  String get nativePlasmaPowerAndBattery;

  /// No description provided for @nativePlasmaRecentApplications.
  ///
  /// In ja, this message translates to:
  /// **'最近使ったアプリケーション'**
  String get nativePlasmaRecentApplications;

  /// No description provided for @nativePlasmaRemoveFromFavorites.
  ///
  /// In ja, this message translates to:
  /// **'お気に入りから削除'**
  String get nativePlasmaRemoveFromFavorites;

  /// No description provided for @nativePlasmaRestart.
  ///
  /// In ja, this message translates to:
  /// **'再起動'**
  String get nativePlasmaRestart;

  /// No description provided for @nativePlasmaRestartingIn.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d 秒後にデスクトップを再起動します'**
  String get nativePlasmaRestartingIn;

  /// No description provided for @nativePlasmaRestore.
  ///
  /// In ja, this message translates to:
  /// **'元に戻す'**
  String get nativePlasmaRestore;

  /// No description provided for @nativePlasmaRunCommand.
  ///
  /// In ja, this message translates to:
  /// **'コマンドを実行 (KRunner)'**
  String get nativePlasmaRunCommand;

  /// No description provided for @nativePlasmaSearch.
  ///
  /// In ja, this message translates to:
  /// **'検索…'**
  String get nativePlasmaSearch;

  /// No description provided for @nativePlasmaShutDown.
  ///
  /// In ja, this message translates to:
  /// **'シャットダウン'**
  String get nativePlasmaShutDown;

  /// No description provided for @nativePlasmaShuttingDownIn.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d 秒後にDextopを終了します'**
  String get nativePlasmaShuttingDownIn;

  /// No description provided for @nativePlasmaSleep.
  ///
  /// In ja, this message translates to:
  /// **'スリープ'**
  String get nativePlasmaSleep;

  /// No description provided for @nativePlasmaSleepingIn.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d 秒後にスリープします'**
  String get nativePlasmaSleepingIn;

  /// No description provided for @nativePlasmaStatusAndNotifications.
  ///
  /// In ja, this message translates to:
  /// **'ステータスと通知'**
  String get nativePlasmaStatusAndNotifications;

  /// No description provided for @nativePlasmaStopPeeking.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップ表示を終了'**
  String get nativePlasmaStopPeeking;

  /// No description provided for @nativePlasmaSystemSettings.
  ///
  /// In ja, this message translates to:
  /// **'システム設定'**
  String get nativePlasmaSystemSettings;

  /// No description provided for @nativePlasmaTileLeft.
  ///
  /// In ja, this message translates to:
  /// **'左半分にタイル'**
  String get nativePlasmaTileLeft;

  /// No description provided for @nativePlasmaTileRight.
  ///
  /// In ja, this message translates to:
  /// **'右半分にタイル'**
  String get nativePlasmaTileRight;

  /// No description provided for @nativePlasmaUnpinFromTaskManager.
  ///
  /// In ja, this message translates to:
  /// **'タスクマネージャーから固定解除'**
  String get nativePlasmaUnpinFromTaskManager;

  /// No description provided for @nativePlasmaVirtualDesktops.
  ///
  /// In ja, this message translates to:
  /// **'仮想デスクトップ'**
  String get nativePlasmaVirtualDesktops;

  /// No description provided for @nativePlasmaWallpaper.
  ///
  /// In ja, this message translates to:
  /// **'壁紙'**
  String get nativePlasmaWallpaper;

  /// No description provided for @nativePlasmaWallpaperAndroid.
  ///
  /// In ja, this message translates to:
  /// **'Androidの壁紙'**
  String get nativePlasmaWallpaperAndroid;

  /// No description provided for @nativePlasmaWallpaperPlasma.
  ///
  /// In ja, this message translates to:
  /// **'Plasma'**
  String get nativePlasmaWallpaperPlasma;

  /// No description provided for @nativePlasmaBreezeDark.
  ///
  /// In ja, this message translates to:
  /// **'Breeze Dark'**
  String get nativePlasmaBreezeDark;

  /// No description provided for @nativePlasmaBreezeLight.
  ///
  /// In ja, this message translates to:
  /// **'Breeze Light'**
  String get nativePlasmaBreezeLight;

  /// No description provided for @nativePlasmaAirplaneMode.
  ///
  /// In ja, this message translates to:
  /// **'機内モード'**
  String get nativePlasmaAirplaneMode;

  /// No description provided for @nativePlasmaBluetooth.
  ///
  /// In ja, this message translates to:
  /// **'Bluetooth'**
  String get nativePlasmaBluetooth;

  /// No description provided for @nativePlasmaOn.
  ///
  /// In ja, this message translates to:
  /// **'オン'**
  String get nativePlasmaOn;

  /// No description provided for @nativePlasmaOff.
  ///
  /// In ja, this message translates to:
  /// **'オフ'**
  String get nativePlasmaOff;

  /// No description provided for @nativePlasmaCurrentConnection.
  ///
  /// In ja, this message translates to:
  /// **'現在の接続'**
  String get nativePlasmaCurrentConnection;

  /// No description provided for @nativePlasmaAvailableNetworks.
  ///
  /// In ja, this message translates to:
  /// **'利用可能なネットワーク'**
  String get nativePlasmaAvailableNetworks;

  /// No description provided for @nativePlasmaNoInternet.
  ///
  /// In ja, this message translates to:
  /// **'インターネットに接続されていません'**
  String get nativePlasmaNoInternet;

  /// No description provided for @nativePlasmaWifiIsOff.
  ///
  /// In ja, this message translates to:
  /// **'Wi-Fi はオフです'**
  String get nativePlasmaWifiIsOff;

  /// No description provided for @nativePlasmaScanning.
  ///
  /// In ja, this message translates to:
  /// **'スキャン中…'**
  String get nativePlasmaScanning;

  /// No description provided for @nativePlasmaNoNetworksFound.
  ///
  /// In ja, this message translates to:
  /// **'ネットワークが見つかりません'**
  String get nativePlasmaNoNetworksFound;

  /// No description provided for @nativePlasmaSavedNetwork.
  ///
  /// In ja, this message translates to:
  /// **'保存済み'**
  String get nativePlasmaSavedNetwork;

  /// No description provided for @nativePlasmaSecuredNetwork.
  ///
  /// In ja, this message translates to:
  /// **'保護'**
  String get nativePlasmaSecuredNetwork;

  /// No description provided for @nativePlasmaOpenNetwork.
  ///
  /// In ja, this message translates to:
  /// **'オープン'**
  String get nativePlasmaOpenNetwork;

  /// No description provided for @nativePlasmaPassword.
  ///
  /// In ja, this message translates to:
  /// **'パスワード'**
  String get nativePlasmaPassword;

  /// No description provided for @nativePlasmaConnect.
  ///
  /// In ja, this message translates to:
  /// **'接続'**
  String get nativePlasmaConnect;

  /// No description provided for @nativePlasmaCancel.
  ///
  /// In ja, this message translates to:
  /// **'キャンセル'**
  String get nativePlasmaCancel;

  /// No description provided for @nativePlasmaConnectingTo.
  ///
  /// In ja, this message translates to:
  /// **'%1\$s に接続しています…'**
  String get nativePlasmaConnectingTo;

  /// No description provided for @nativePlasmaConnectionFailed.
  ///
  /// In ja, this message translates to:
  /// **'接続できませんでした'**
  String get nativePlasmaConnectionFailed;

  /// No description provided for @nativePlasmaUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'この端末では利用できません'**
  String get nativePlasmaUnavailable;

  /// No description provided for @nativePlasmaVolume.
  ///
  /// In ja, this message translates to:
  /// **'音量'**
  String get nativePlasmaVolume;

  /// No description provided for @nativePlasmaMediaVolume.
  ///
  /// In ja, this message translates to:
  /// **'メディア'**
  String get nativePlasmaMediaVolume;

  /// No description provided for @nativePlasmaRingVolume.
  ///
  /// In ja, this message translates to:
  /// **'着信音'**
  String get nativePlasmaRingVolume;

  /// No description provided for @nativePlasmaNotificationVolume.
  ///
  /// In ja, this message translates to:
  /// **'通知'**
  String get nativePlasmaNotificationVolume;

  /// No description provided for @nativePlasmaAlarmVolume.
  ///
  /// In ja, this message translates to:
  /// **'アラーム'**
  String get nativePlasmaAlarmVolume;

  /// No description provided for @nativePlasmaNothingPlaying.
  ///
  /// In ja, this message translates to:
  /// **'再生中のメディアはありません'**
  String get nativePlasmaNothingPlaying;

  /// No description provided for @nativePlasmaOutputDevice.
  ///
  /// In ja, this message translates to:
  /// **'出力デバイス'**
  String get nativePlasmaOutputDevice;

  /// No description provided for @nativePlasmaHeadphones.
  ///
  /// In ja, this message translates to:
  /// **'ヘッドホン'**
  String get nativePlasmaHeadphones;

  /// No description provided for @nativePlasmaExternalOutput.
  ///
  /// In ja, this message translates to:
  /// **'外部出力'**
  String get nativePlasmaExternalOutput;

  /// No description provided for @nativePlasmaBatterySaver.
  ///
  /// In ja, this message translates to:
  /// **'バッテリーセーバー'**
  String get nativePlasmaBatterySaver;

  /// No description provided for @nativePlasmaAutoBrightness.
  ///
  /// In ja, this message translates to:
  /// **'明るさの自動調節'**
  String get nativePlasmaAutoBrightness;

  /// No description provided for @nativePlasmaScreenBrightness.
  ///
  /// In ja, this message translates to:
  /// **'画面の明るさ'**
  String get nativePlasmaScreenBrightness;

  /// No description provided for @nativePlasmaFullyCharged.
  ///
  /// In ja, this message translates to:
  /// **'充電完了'**
  String get nativePlasmaFullyCharged;

  /// No description provided for @nativePlasmaPowerSourceAc.
  ///
  /// In ja, this message translates to:
  /// **'AC 電源'**
  String get nativePlasmaPowerSourceAc;

  /// No description provided for @nativePlasmaPowerSourceWireless.
  ///
  /// In ja, this message translates to:
  /// **'ワイヤレス充電'**
  String get nativePlasmaPowerSourceWireless;

  /// No description provided for @nativePlasmaPowerSourceDock.
  ///
  /// In ja, this message translates to:
  /// **'ドック'**
  String get nativePlasmaPowerSourceDock;

  /// No description provided for @nativePlasmaTimeUntilFull.
  ///
  /// In ja, this message translates to:
  /// **'満充電まで %1\$s'**
  String get nativePlasmaTimeUntilFull;

  /// No description provided for @nativePlasmaHoursMinutes.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d 時間 %2\$d 分'**
  String get nativePlasmaHoursMinutes;

  /// No description provided for @nativePlasmaMinutes.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d 分'**
  String get nativePlasmaMinutes;

  /// No description provided for @nativePlasmaApplying.
  ///
  /// In ja, this message translates to:
  /// **'切り替え中…'**
  String get nativePlasmaApplying;

  /// No description provided for @linuxUnsupportedDevice.
  ///
  /// In ja, this message translates to:
  /// **'Linux は arm64 端末でのみ使えます。'**
  String get linuxUnsupportedDevice;

  /// No description provided for @linuxRequiresPlasma.
  ///
  /// In ja, this message translates to:
  /// **'Linux は Dextop Plasma v2 を使っているときだけ使えます。'**
  String get linuxRequiresPlasma;

  /// No description provided for @linuxSwitchToPlasma.
  ///
  /// In ja, this message translates to:
  /// **'Plasma v2 に切り替える'**
  String get linuxSwitchToPlasma;

  /// No description provided for @linuxRequiresPrivilege.
  ///
  /// In ja, this message translates to:
  /// **'特権シェル方式には、Shizuku・Stellar・内蔵バインダなどの特権アクセスが必要です。Shizuku か Stellar を起動するか、内蔵バインダをセットアップしてください。'**
  String get linuxRequiresPrivilege;

  /// No description provided for @linuxEnable.
  ///
  /// In ja, this message translates to:
  /// **'Linux を有効にする'**
  String get linuxEnable;

  /// No description provided for @linuxEnableDescription.
  ///
  /// In ja, this message translates to:
  /// **'コンテナを作成・管理し、Plasma から Linux アプリを開けるようにします'**
  String get linuxEnableDescription;

  /// No description provided for @linuxNoContainers.
  ///
  /// In ja, this message translates to:
  /// **'コンテナはまだありません。「新規追加」から作成してください。'**
  String get linuxNoContainers;

  /// No description provided for @linuxAddContainer.
  ///
  /// In ja, this message translates to:
  /// **'新規追加'**
  String get linuxAddContainer;

  /// No description provided for @linuxContainerName.
  ///
  /// In ja, this message translates to:
  /// **'名前'**
  String get linuxContainerName;

  /// No description provided for @linuxDistribution.
  ///
  /// In ja, this message translates to:
  /// **'ディストリビューション'**
  String get linuxDistribution;

  /// No description provided for @linuxStorageNote.
  ///
  /// In ja, this message translates to:
  /// **'コンテナは /data/local/tmp/dextop/linux に保存され、Dextop をアンインストールしても残ります。不要になったらここで削除してください。'**
  String get linuxStorageNote;

  /// No description provided for @linuxInstall.
  ///
  /// In ja, this message translates to:
  /// **'インストール'**
  String get linuxInstall;

  /// No description provided for @linuxCancel.
  ///
  /// In ja, this message translates to:
  /// **'キャンセル'**
  String get linuxCancel;

  /// No description provided for @linuxDelete.
  ///
  /// In ja, this message translates to:
  /// **'削除'**
  String get linuxDelete;

  /// No description provided for @linuxDeleteConfirm.
  ///
  /// In ja, this message translates to:
  /// **'「{name}」とその中のファイルをすべて削除しますか？'**
  String linuxDeleteConfirm(String name);

  /// No description provided for @linuxRepair.
  ///
  /// In ja, this message translates to:
  /// **'修復'**
  String get linuxRepair;

  /// No description provided for @linuxShowLog.
  ///
  /// In ja, this message translates to:
  /// **'ログを表示'**
  String get linuxShowLog;

  /// No description provided for @linuxRunCommand.
  ///
  /// In ja, this message translates to:
  /// **'コマンドを実行'**
  String get linuxRunCommand;

  /// No description provided for @linuxRun.
  ///
  /// In ja, this message translates to:
  /// **'実行'**
  String get linuxRun;

  /// No description provided for @linuxStateInstalling.
  ///
  /// In ja, this message translates to:
  /// **'インストール中'**
  String get linuxStateInstalling;

  /// No description provided for @linuxStateInstalled.
  ///
  /// In ja, this message translates to:
  /// **'インストール済み'**
  String get linuxStateInstalled;

  /// No description provided for @linuxStateFailed.
  ///
  /// In ja, this message translates to:
  /// **'失敗'**
  String get linuxStateFailed;

  /// No description provided for @linuxPhaseDownload.
  ///
  /// In ja, this message translates to:
  /// **'ダウンロード中'**
  String get linuxPhaseDownload;

  /// No description provided for @linuxPhaseVerify.
  ///
  /// In ja, this message translates to:
  /// **'検証中'**
  String get linuxPhaseVerify;

  /// No description provided for @linuxPhaseExtract.
  ///
  /// In ja, this message translates to:
  /// **'展開中'**
  String get linuxPhaseExtract;

  /// No description provided for @linuxPhaseConfigure.
  ///
  /// In ja, this message translates to:
  /// **'設定中'**
  String get linuxPhaseConfigure;

  /// No description provided for @linuxPhaseProvision.
  ///
  /// In ja, this message translates to:
  /// **'必要なパッケージをインストール中'**
  String get linuxPhaseProvision;

  /// No description provided for @linuxOpenDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップを開く'**
  String get linuxOpenDesktop;

  /// No description provided for @linuxStartPlasmaFirst.
  ///
  /// In ja, this message translates to:
  /// **'Dextop を Plasma v2 で起動してから開いてください。'**
  String get linuxStartPlasmaFirst;

  /// No description provided for @nativePlasmaShowKeyboard.
  ///
  /// In ja, this message translates to:
  /// **'キーボードを表示'**
  String get nativePlasmaShowKeyboard;

  /// No description provided for @nativeLinuxDesktopConnecting.
  ///
  /// In ja, this message translates to:
  /// **'Linux サービスに接続しています…'**
  String get nativeLinuxDesktopConnecting;

  /// No description provided for @nativeLinuxDesktopStartingContainer.
  ///
  /// In ja, this message translates to:
  /// **'コンテナと画面を起動しています…'**
  String get nativeLinuxDesktopStartingContainer;

  /// No description provided for @nativeLinuxDesktopStartingWm.
  ///
  /// In ja, this message translates to:
  /// **'ウィンドウマネージャーを起動しています…'**
  String get nativeLinuxDesktopStartingWm;

  /// No description provided for @nativePlasmaCategoryLinux.
  ///
  /// In ja, this message translates to:
  /// **'Linux'**
  String get nativePlasmaCategoryLinux;

  /// No description provided for @linuxPhasePrepare.
  ///
  /// In ja, this message translates to:
  /// **'イメージ情報を取得中'**
  String get linuxPhasePrepare;

  /// No description provided for @linuxPhaseRefresh.
  ///
  /// In ja, this message translates to:
  /// **'パッケージ一覧を更新中'**
  String get linuxPhaseRefresh;

  /// No description provided for @linuxPhaseFinish.
  ///
  /// In ja, this message translates to:
  /// **'仕上げ中'**
  String get linuxPhaseFinish;

  /// No description provided for @linuxPhaseStep.
  ///
  /// In ja, this message translates to:
  /// **'ステップ {step}/{total}'**
  String linuxPhaseStep(int step, int total);

  /// No description provided for @linuxSetupTitle.
  ///
  /// In ja, this message translates to:
  /// **'Linux のセットアップ'**
  String get linuxSetupTitle;

  /// No description provided for @linuxSetupIntro.
  ///
  /// In ja, this message translates to:
  /// **'使い方に合わせて Linux を準備します。言語、入力方法、アプリを順番に選びましょう。'**
  String get linuxSetupIntro;

  /// No description provided for @linuxSetupExisting.
  ///
  /// In ja, this message translates to:
  /// **'この Linux 環境に機能を追加します。既存のファイルやアプリは保持されます。設定を反映するには、完了後にデスクトップを開き直してください。'**
  String get linuxSetupExisting;

  /// No description provided for @linuxSetupSystem.
  ///
  /// In ja, this message translates to:
  /// **'Linux 環境を選ぶ'**
  String get linuxSetupSystem;

  /// No description provided for @linuxSetupDesktop.
  ///
  /// In ja, this message translates to:
  /// **'デスクトップを準備'**
  String get linuxSetupDesktop;

  /// No description provided for @linuxSetupLanguage.
  ///
  /// In ja, this message translates to:
  /// **'言語とフォント'**
  String get linuxSetupLanguage;

  /// No description provided for @linuxSetupInput.
  ///
  /// In ja, this message translates to:
  /// **'文字入力の設定'**
  String get linuxSetupInput;

  /// No description provided for @linuxSetupApps.
  ///
  /// In ja, this message translates to:
  /// **'アプリを選ぶ'**
  String get linuxSetupApps;

  /// No description provided for @linuxSetupReview.
  ///
  /// In ja, this message translates to:
  /// **'セットアップ内容を確認'**
  String get linuxSetupReview;

  /// No description provided for @linuxSetupProgress.
  ///
  /// In ja, this message translates to:
  /// **'ワークスペースを準備中'**
  String get linuxSetupProgress;

  /// No description provided for @linuxSetupDone.
  ///
  /// In ja, this message translates to:
  /// **'Linux の準備ができました'**
  String get linuxSetupDone;

  /// No description provided for @linuxSetupDoneDetail.
  ///
  /// In ja, this message translates to:
  /// **'Linux タブからアプリを開けます。'**
  String get linuxSetupDoneDetail;

  /// No description provided for @linuxSetupNext.
  ///
  /// In ja, this message translates to:
  /// **'次へ'**
  String get linuxSetupNext;

  /// No description provided for @linuxSetupBack.
  ///
  /// In ja, this message translates to:
  /// **'戻る'**
  String get linuxSetupBack;

  /// No description provided for @linuxSetupApply.
  ///
  /// In ja, this message translates to:
  /// **'セットアップを開始'**
  String get linuxSetupApply;

  /// No description provided for @linuxSetupCustomize.
  ///
  /// In ja, this message translates to:
  /// **'セットアップ・機能を追加'**
  String get linuxSetupCustomize;

  /// No description provided for @linuxSetupMinimal.
  ///
  /// In ja, this message translates to:
  /// **'最小構成の IceWM'**
  String get linuxSetupMinimal;

  /// No description provided for @linuxSetupMinimalDetail.
  ///
  /// In ja, this message translates to:
  /// **'Xvfb・IceWM・ターミナルの軽量な構成です。追加機能は次のステップで選べます。'**
  String get linuxSetupMinimalDetail;

  /// No description provided for @linuxSetupComplete.
  ///
  /// In ja, this message translates to:
  /// **'普段使いの IceWM'**
  String get linuxSetupComplete;

  /// No description provided for @linuxSetupCompleteDetail.
  ///
  /// In ja, this message translates to:
  /// **'テーマ・アイコン・Mesa ソフトウェア描画・ファイルマネージャー・エディターを選択した構成です。各項目は変更できます。'**
  String get linuxSetupCompleteDetail;

  /// No description provided for @linuxSetupThemes.
  ///
  /// In ja, this message translates to:
  /// **'テーマとアイコン'**
  String get linuxSetupThemes;

  /// No description provided for @linuxSetupThemesDetail.
  ///
  /// In ja, this message translates to:
  /// **'IceWM のテーマと、GTK アプリ向けの Adwaita スタイルを用意します。'**
  String get linuxSetupThemesDetail;

  /// No description provided for @linuxSetupGraphics.
  ///
  /// In ja, this message translates to:
  /// **'Mesa グラフィックス対応'**
  String get linuxSetupGraphics;

  /// No description provided for @linuxSetupGraphicsDetail.
  ///
  /// In ja, this message translates to:
  /// **'OpenGL・EGL ライブラリとソフトウェア描画を追加します。この Xvfb デスクトップは GPU のハードウェアアクセラレーションには対応していません。'**
  String get linuxSetupGraphicsDetail;

  /// No description provided for @linuxSetupLocale.
  ///
  /// In ja, this message translates to:
  /// **'Linux の表示言語'**
  String get linuxSetupLocale;

  /// No description provided for @linuxSetupLocaleDetail.
  ///
  /// In ja, this message translates to:
  /// **'選んだ言語の UTF-8 ロケールを生成し、対応するデスクトップやアプリに適用します。'**
  String get linuxSetupLocaleDetail;

  /// No description provided for @linuxSetupFonts.
  ///
  /// In ja, this message translates to:
  /// **'日本語・中国語・韓国語フォント'**
  String get linuxSetupFonts;

  /// No description provided for @linuxSetupFontsDetail.
  ///
  /// In ja, this message translates to:
  /// **'Noto CJK フォントを追加します。通常の Noto フォントと絵文字フォントはすべての構成に含まれます。'**
  String get linuxSetupFontsDetail;

  /// No description provided for @linuxSetupNoIme.
  ///
  /// In ja, this message translates to:
  /// **'Android のキーボードのみ'**
  String get linuxSetupNoIme;

  /// No description provided for @linuxSetupNoImeDetail.
  ///
  /// In ja, this message translates to:
  /// **'Linux 側の IME は起動しません。Plasma では Android のキーボードを引き続き利用できます。'**
  String get linuxSetupNoImeDetail;

  /// No description provided for @linuxSetupImeDetail.
  ///
  /// In ja, this message translates to:
  /// **'Linux の起動時に Fcitx 5 を起動し、GTK・Qt アプリと連携します。IME を選ぶと CJK フォントも追加します。'**
  String get linuxSetupImeDetail;

  /// No description provided for @linuxSetupMozc.
  ///
  /// In ja, this message translates to:
  /// **'日本語 — Mozc'**
  String get linuxSetupMozc;

  /// No description provided for @linuxSetupPinyin.
  ///
  /// In ja, this message translates to:
  /// **'中国語 — 拼音'**
  String get linuxSetupPinyin;

  /// No description provided for @linuxSetupHangul.
  ///
  /// In ja, this message translates to:
  /// **'韓国語 — ハングル'**
  String get linuxSetupHangul;

  /// No description provided for @linuxSetupFirefoxDetail.
  ///
  /// In ja, this message translates to:
  /// **'Debian では Firefox ESR、Arch では Firefox を追加します。'**
  String get linuxSetupFirefoxDetail;

  /// No description provided for @linuxSetupChromeDetail.
  ///
  /// In ja, this message translates to:
  /// **'Google 公式の ARM64 版を Google から取得します。Debian・Ubuntu で利用できます。'**
  String get linuxSetupChromeDetail;

  /// No description provided for @linuxSetupChromiumDetail.
  ///
  /// In ja, this message translates to:
  /// **'ディストリビューションの公式リポジトリから Chromium を追加します。'**
  String get linuxSetupChromiumDetail;

  /// No description provided for @linuxSetupSnapUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'この Ubuntu イメージでは Snap が必要なため選択できません。Debian・Arch を選ぶか、Google Chrome を利用してください。'**
  String get linuxSetupSnapUnavailable;

  /// No description provided for @linuxSetupChromeUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'このセットアップでは Debian・Ubuntu 向けの公式インストーラーを利用します。'**
  String get linuxSetupChromeUnavailable;

  /// No description provided for @linuxSetupBrowserNote.
  ///
  /// In ja, this message translates to:
  /// **'ブラウザーは PRoot 向けにサンドボックスを無効化したランチャーで起動します。この環境で使うものを選んでください。'**
  String get linuxSetupBrowserNote;

  /// No description provided for @linuxSetupFiles.
  ///
  /// In ja, this message translates to:
  /// **'ファイルマネージャー'**
  String get linuxSetupFiles;

  /// No description provided for @linuxSetupFilesDetail.
  ///
  /// In ja, this message translates to:
  /// **'PCManFM — フォルダーの閲覧とファイル管理。'**
  String get linuxSetupFilesDetail;

  /// No description provided for @linuxSetupEditor.
  ///
  /// In ja, this message translates to:
  /// **'テキストエディター'**
  String get linuxSetupEditor;

  /// No description provided for @linuxSetupEditorDetail.
  ///
  /// In ja, this message translates to:
  /// **'Mousepad — 軽量なグラフィカルエディター。'**
  String get linuxSetupEditorDetail;

  /// No description provided for @linuxSetupOffice.
  ///
  /// In ja, this message translates to:
  /// **'オフィススイート'**
  String get linuxSetupOffice;

  /// No description provided for @linuxSetupOfficeDetail.
  ///
  /// In ja, this message translates to:
  /// **'LibreOffice — 文書・表計算・プレゼンテーション。ダウンロード量と必要な空き容量が増えます。'**
  String get linuxSetupOfficeDetail;

  /// No description provided for @linuxSetupSteamDetail.
  ///
  /// In ja, this message translates to:
  /// **'Valve の Steam（ARM64 版）。初回に Valve から取得します。Proton と FEX は Steam が入れます。'**
  String get linuxSetupSteamDetail;

  /// No description provided for @linuxSetupStorage.
  ///
  /// In ja, this message translates to:
  /// **'数 GB 以上の空き容量を確保してください。ダウンロード量と使用容量は、選んだ環境やアプリによって変わります。この画面を閉じてもインストールは続きます。'**
  String get linuxSetupStorage;

  /// No description provided for @linuxSetupAdditive.
  ///
  /// In ja, this message translates to:
  /// **'選択を外したアプリは削除しません。選んだパッケージを追加し、言語やセッション設定を更新します。'**
  String get linuxSetupAdditive;

  /// No description provided for @linuxSetupNothingExtra.
  ///
  /// In ja, this message translates to:
  /// **'追加アプリなし'**
  String get linuxSetupNothingExtra;

  /// No description provided for @linuxSetupRetry.
  ///
  /// In ja, this message translates to:
  /// **'内容を確認して再試行'**
  String get linuxSetupRetry;

  /// No description provided for @linuxSetupBackground.
  ///
  /// In ja, this message translates to:
  /// **'バックグラウンドで続行'**
  String get linuxSetupBackground;

  /// No description provided for @linuxSetupLog.
  ///
  /// In ja, this message translates to:
  /// **'インストールの詳細'**
  String get linuxSetupLog;

  /// No description provided for @linuxSetupFailed.
  ///
  /// In ja, this message translates to:
  /// **'セットアップを完了できませんでした'**
  String get linuxSetupFailed;

  /// No description provided for @linuxSetupPhaseLanguage.
  ///
  /// In ja, this message translates to:
  /// **'言語とフォントを設定中'**
  String get linuxSetupPhaseLanguage;

  /// No description provided for @linuxSetupPhaseInput.
  ///
  /// In ja, this message translates to:
  /// **'IME をインストール中'**
  String get linuxSetupPhaseInput;

  /// No description provided for @linuxSetupPhaseDesktop.
  ///
  /// In ja, this message translates to:
  /// **'テーマとアイコンを設定中'**
  String get linuxSetupPhaseDesktop;

  /// No description provided for @linuxSetupPhaseGraphics.
  ///
  /// In ja, this message translates to:
  /// **'グラフィックスライブラリをインストール中'**
  String get linuxSetupPhaseGraphics;

  /// No description provided for @linuxSetupPhaseApps.
  ///
  /// In ja, this message translates to:
  /// **'選んだアプリをインストール中'**
  String get linuxSetupPhaseApps;

  /// No description provided for @linuxSetupPhaseIntegration.
  ///
  /// In ja, this message translates to:
  /// **'アプリとデスクトップを連携中'**
  String get linuxSetupPhaseIntegration;

  /// No description provided for @linuxRuntimeStarting.
  ///
  /// In ja, this message translates to:
  /// **'Linuxを起動中…'**
  String get linuxRuntimeStarting;

  /// No description provided for @linuxRuntimeRunning.
  ///
  /// In ja, this message translates to:
  /// **'Linux実行中'**
  String get linuxRuntimeRunning;

  /// No description provided for @linuxRuntimeStopped.
  ///
  /// In ja, this message translates to:
  /// **'Linux停止中'**
  String get linuxRuntimeStopped;

  /// No description provided for @linuxSessionReset.
  ///
  /// In ja, this message translates to:
  /// **'セッションをリセット'**
  String get linuxSessionReset;

  /// No description provided for @linuxForceStop.
  ///
  /// In ja, this message translates to:
  /// **'PRootを強制終了'**
  String get linuxForceStop;

  /// No description provided for @linuxForceStopConfirm.
  ///
  /// In ja, this message translates to:
  /// **'この環境のLinuxプロセスをすべて強制終了します。未保存の作業は失われます。インストール済みアプリとファイルは残ります。'**
  String get linuxForceStopConfirm;

  /// No description provided for @linuxSettingsTitle.
  ///
  /// In ja, this message translates to:
  /// **'Linux 設定'**
  String get linuxSettingsTitle;

  /// No description provided for @linuxSettingsEntry.
  ///
  /// In ja, this message translates to:
  /// **'グラフィックスなど、すべてのコンテナに共通する設定'**
  String get linuxSettingsEntry;

  /// No description provided for @linuxGpuSection.
  ///
  /// In ja, this message translates to:
  /// **'グラフィックスアクセラレーション'**
  String get linuxGpuSection;

  /// No description provided for @linuxGpuHardware.
  ///
  /// In ja, this message translates to:
  /// **'ハードウェア（VirGL）'**
  String get linuxGpuHardware;

  /// No description provided for @linuxGpuHardwareDescription.
  ///
  /// In ja, this message translates to:
  /// **'端末の GPU で OpenGL を描画します。3D アプリ、ゲーム、ブラウザが速くなります。'**
  String get linuxGpuHardwareDescription;

  /// No description provided for @linuxGpuSoftware.
  ///
  /// In ja, this message translates to:
  /// **'ソフトウェア（llvmpipe）'**
  String get linuxGpuSoftware;

  /// No description provided for @linuxGpuSoftwareDescription.
  ///
  /// In ja, this message translates to:
  /// **'CPU で描画します。遅くなりますが、GPU で表示が乱れるアプリでも正しく描けます。'**
  String get linuxGpuSoftwareDescription;

  /// No description provided for @linuxGpuUnavailable.
  ///
  /// In ja, this message translates to:
  /// **'この端末では VirGL を使えません。'**
  String get linuxGpuUnavailable;

  /// No description provided for @linuxGpuApplyNote.
  ///
  /// In ja, this message translates to:
  /// **'変更は、これから起動するアプリに反映されます。開いているデスクトップは開き直してください。'**
  String get linuxGpuApplyNote;

  /// No description provided for @linuxContainerSettings.
  ///
  /// In ja, this message translates to:
  /// **'このコンテナの設定'**
  String get linuxContainerSettings;

  /// No description provided for @linuxGpuFollowDefault.
  ///
  /// In ja, this message translates to:
  /// **'既定に従う'**
  String get linuxGpuFollowDefault;

  /// No description provided for @linuxGpuFollowDefaultDescription.
  ///
  /// In ja, this message translates to:
  /// **'Linux 設定の既定のグラフィックスを使います'**
  String get linuxGpuFollowDefaultDescription;

  /// No description provided for @linuxDefaultSection.
  ///
  /// In ja, this message translates to:
  /// **'既定'**
  String get linuxDefaultSection;

  /// No description provided for @linuxDefaultContainer.
  ///
  /// In ja, this message translates to:
  /// **'既定のコンテナ'**
  String get linuxDefaultContainer;

  /// No description provided for @linuxDefaultContainerDescription.
  ///
  /// In ja, this message translates to:
  /// **'Plasma のランチャーにアプリを表示するコンテナ'**
  String get linuxDefaultContainerDescription;

  /// No description provided for @linuxDefaultContainerAll.
  ///
  /// In ja, this message translates to:
  /// **'すべてのコンテナ'**
  String get linuxDefaultContainerAll;

  /// No description provided for @linuxDefaultBadge.
  ///
  /// In ja, this message translates to:
  /// **'既定'**
  String get linuxDefaultBadge;

  /// No description provided for @linuxGpuDefaultSection.
  ///
  /// In ja, this message translates to:
  /// **'既定のグラフィックスアクセラレーション'**
  String get linuxGpuDefaultSection;

  /// No description provided for @linuxGpuDefaultNote.
  ///
  /// In ja, this message translates to:
  /// **'コンテナごとの設定で変えていないコンテナに使われます。'**
  String get linuxGpuDefaultNote;

  /// No description provided for @linuxWmSection.
  ///
  /// In ja, this message translates to:
  /// **'ウィンドウマネージャ'**
  String get linuxWmSection;

  /// No description provided for @linuxWmDefault.
  ///
  /// In ja, this message translates to:
  /// **'既定'**
  String get linuxWmDefault;

  /// No description provided for @linuxWmDefaultDescription.
  ///
  /// In ja, this message translates to:
  /// **'コンテナの種類に合わせます（DroidDeck ランタイムは DroidDeck、ほかは Dextop）'**
  String get linuxWmDefaultDescription;

  /// No description provided for @linuxWmDextopDescription.
  ///
  /// In ja, this message translates to:
  /// **'Xvfb と Dextop のウィンドウ管理。アプリごとのウィンドウと、IceWM のデスクトップ'**
  String get linuxWmDextopDescription;

  /// No description provided for @linuxWmDroidDeckDescription.
  ///
  /// In ja, this message translates to:
  /// **'DroidDeck と同じ構成。Wayland のコンポジタに KDE Plasma（KWin）を入れ子で動かし、X アプリは Xwayland、GPU アプリは gamescope。DroidDeck ランタイムが必要です'**
  String get linuxWmDroidDeckDescription;

  /// No description provided for @linuxGpuRunning.
  ///
  /// In ja, this message translates to:
  /// **'VirGL を {count} 個のコンテナで使用中'**
  String linuxGpuRunning(int count);

  /// No description provided for @nativePlasmaNotifications.
  ///
  /// In ja, this message translates to:
  /// **'通知'**
  String get nativePlasmaNotifications;

  /// No description provided for @nativePlasmaNoNotifications.
  ///
  /// In ja, this message translates to:
  /// **'通知はありません'**
  String get nativePlasmaNoNotifications;

  /// No description provided for @nativePlasmaClearAll.
  ///
  /// In ja, this message translates to:
  /// **'すべて消去'**
  String get nativePlasmaClearAll;

  /// No description provided for @linuxGpuTurnip.
  ///
  /// In ja, this message translates to:
  /// **'Turnip + Zink（推奨）'**
  String get linuxGpuTurnip;

  /// No description provided for @linuxGpuTurnipDescription.
  ///
  /// In ja, this message translates to:
  /// **'Linux アプリが Adreno GPU を直接使います（Vulkan と OpenGL 4.6）。最も速く、ゲームにも向いています。'**
  String get linuxGpuTurnipDescription;

  /// No description provided for @linuxGpuTurnipSetup.
  ///
  /// In ja, this message translates to:
  /// **'コンテナを修復すると使えます。それまでは VirGL を使います。'**
  String get linuxGpuTurnipSetup;

  /// No description provided for @linuxSetupPhaseGpu.
  ///
  /// In ja, this message translates to:
  /// **'GPU ドライバー（Turnip）をビルド中'**
  String get linuxSetupPhaseGpu;

  /// No description provided for @linuxSetupDisplayBackend.
  ///
  /// In ja, this message translates to:
  /// **'表示方式'**
  String get linuxSetupDisplayBackend;

  /// No description provided for @linuxSetupXvfbDetail.
  ///
  /// In ja, this message translates to:
  /// **'アプリとIceWMデスクトップをX11で表示します。'**
  String get linuxSetupXvfbDetail;

  /// No description provided for @linuxSetupWaylandDetail.
  ///
  /// In ja, this message translates to:
  /// **'対応アプリはWayland、X11専用アプリとIceWMデスクトップはXwaylandで表示します。'**
  String get linuxSetupWaylandDetail;

  /// No description provided for @nativeSteamModeTitle.
  ///
  /// In ja, this message translates to:
  /// **'Steam Deck Mode'**
  String get nativeSteamModeTitle;

  /// No description provided for @nativeSteamModeStarting.
  ///
  /// In ja, this message translates to:
  /// **'起動しています…'**
  String get nativeSteamModeStarting;

  /// No description provided for @nativeSteamModeStepDisplay.
  ///
  /// In ja, this message translates to:
  /// **'画面を準備しています…'**
  String get nativeSteamModeStepDisplay;

  /// No description provided for @nativeSteamModeStepClient.
  ///
  /// In ja, this message translates to:
  /// **'Steamクライアントを確認しています…'**
  String get nativeSteamModeStepClient;

  /// No description provided for @nativeSteamModeStepDownload.
  ///
  /// In ja, this message translates to:
  /// **'Steamをダウンロードしています · %1\$s'**
  String get nativeSteamModeStepDownload;

  /// No description provided for @nativeSteamModeStepRepair.
  ///
  /// In ja, this message translates to:
  /// **'Steamクライアントを修復しています…'**
  String get nativeSteamModeStepRepair;

  /// No description provided for @nativeSteamModeStepUpdate.
  ///
  /// In ja, this message translates to:
  /// **'Steamのアップデートをダウンロードしています · %1\$d%%'**
  String get nativeSteamModeStepUpdate;

  /// No description provided for @nativeSteamModeStepServices.
  ///
  /// In ja, this message translates to:
  /// **'システムサービスを起動しています…'**
  String get nativeSteamModeStepServices;

  /// No description provided for @nativeSteamModeStepSteam.
  ///
  /// In ja, this message translates to:
  /// **'Steamを起動しています…'**
  String get nativeSteamModeStepSteam;

  /// No description provided for @nativeSteamModeStepStopping.
  ///
  /// In ja, this message translates to:
  /// **'終了しています…'**
  String get nativeSteamModeStepStopping;

  /// No description provided for @nativeSteamModeElapsed.
  ///
  /// In ja, this message translates to:
  /// **'%1\$d:%2\$02d 経過'**
  String get nativeSteamModeElapsed;

  /// No description provided for @nativeSteamModeHint1.
  ///
  /// In ja, this message translates to:
  /// **'初回はSteamのダウンロードに数分かかります。'**
  String get nativeSteamModeHint1;

  /// No description provided for @nativeSteamModeHint2.
  ///
  /// In ja, this message translates to:
  /// **'電源メニューの「シャットダウン」でSteam Deck Modeを終了します。'**
  String get nativeSteamModeHint2;

  /// No description provided for @nativeSteamModeHint3.
  ///
  /// In ja, this message translates to:
  /// **'ゲームはSteamのライブラリから起動できます。Protonは自動で準備されます。'**
  String get nativeSteamModeHint3;

  /// No description provided for @nativeSteamModeFailed.
  ///
  /// In ja, this message translates to:
  /// **'Steam Deck Modeが終了しました'**
  String get nativeSteamModeFailed;

  /// No description provided for @nativeSteamModeRestart.
  ///
  /// In ja, this message translates to:
  /// **'再起動'**
  String get nativeSteamModeRestart;

  /// No description provided for @nativeSteamModeClose.
  ///
  /// In ja, this message translates to:
  /// **'閉じる'**
  String get nativeSteamModeClose;

  /// No description provided for @uiShortcutAdd.
  ///
  /// In ja, this message translates to:
  /// **'ホーム画面にショートカットを追加'**
  String get uiShortcutAdd;

  /// No description provided for @uiShortcutUnsupported.
  ///
  /// In ja, this message translates to:
  /// **'このホームアプリはショートカットの固定に対応していません。Dextop のアイコンを長押しして「Dextop を起動」を選んでください。'**
  String get uiShortcutUnsupported;

  /// No description provided for @uiShortcutFailed.
  ///
  /// In ja, this message translates to:
  /// **'ショートカットを追加できませんでした：\$error'**
  String uiShortcutFailed(String error);

  /// No description provided for @uiShortcutDismissed.
  ///
  /// In ja, this message translates to:
  /// **'ショートカットは追加されませんでした'**
  String get uiShortcutDismissed;

  /// No description provided for @uiShortcutAdded.
  ///
  /// In ja, this message translates to:
  /// **'ホーム画面に追加しました。タップすると Dextop の仮想ディスプレイを起動または停止します。'**
  String get uiShortcutAdded;

  /// No description provided for @nativeShortcutStartDisplayLong.
  ///
  /// In ja, this message translates to:
  /// **'Dextop の仮想ディスプレイを起動または停止します'**
  String get nativeShortcutStartDisplayLong;

  /// No description provided for @nativeShortcutStartDisplay.
  ///
  /// In ja, this message translates to:
  /// **'Dextop を起動'**
  String get nativeShortcutStartDisplay;

  /// No description provided for @androidDisplayTileLabel.
  ///
  /// In ja, this message translates to:
  /// **'Dextopディスプレイ'**
  String get androidDisplayTileLabel;

  /// No description provided for @nativeVirtualPointerStoppedReconnecting.
  ///
  /// In ja, this message translates to:
  /// **'仮想マウスが停止しました。再接続しています…'**
  String get nativeVirtualPointerStoppedReconnecting;

  /// No description provided for @nativeVirtualPointerRecovered.
  ///
  /// In ja, this message translates to:
  /// **'仮想マウスが再接続されました'**
  String get nativeVirtualPointerRecovered;

  /// No description provided for @uiRunningVirtualPointerStopped.
  ///
  /// In ja, this message translates to:
  /// **'実行中・仮想マウス停止中（再接続しています）'**
  String get uiRunningVirtualPointerStopped;

  /// No description provided for @uiGestureFingerCount.
  ///
  /// In ja, this message translates to:
  /// **'ジェスチャーの指の本数'**
  String get uiGestureFingerCount;

  /// No description provided for @uiGestureThreeFingers.
  ///
  /// In ja, this message translates to:
  /// **'3本指'**
  String get uiGestureThreeFingers;

  /// No description provided for @uiGestureFourFingers.
  ///
  /// In ja, this message translates to:
  /// **'4本指'**
  String get uiGestureFourFingers;

  /// No description provided for @uiPenDirectInput.
  ///
  /// In ja, this message translates to:
  /// **'ペンで直接入力'**
  String get uiPenDirectInput;

  /// No description provided for @uiPenDirectInputHint.
  ///
  /// In ja, this message translates to:
  /// **'S Penなどのスタイラスは、どのモードでも触れた位置をそのまま操作します。指はタッチパッドのままです'**
  String get uiPenDirectInputHint;

  /// No description provided for @uiFloatingMenuButton.
  ///
  /// In ja, this message translates to:
  /// **'メニューボタン'**
  String get uiFloatingMenuButton;

  /// No description provided for @uiFloatingMenuButtonHint.
  ///
  /// In ja, this message translates to:
  /// **'画面を指でタッチすると、メニューを開くボタンが数秒間表示されます。ドラッグで好きな位置に置け、端の近くで離すと端に付きます'**
  String get uiFloatingMenuButtonHint;
}

class _AppLocalizationsDelegate
    extends LocalizationsDelegate<AppLocalizations> {
  const _AppLocalizationsDelegate();

  @override
  Future<AppLocalizations> load(Locale locale) {
    return SynchronousFuture<AppLocalizations>(lookupAppLocalizations(locale));
  }

  @override
  bool isSupported(Locale locale) => <String>[
    'en',
    'ja',
    'ko',
    'pt',
    'ru',
    'zh',
  ].contains(locale.languageCode);

  @override
  bool shouldReload(_AppLocalizationsDelegate old) => false;
}

AppLocalizations lookupAppLocalizations(Locale locale) {
  // Lookup logic when language+country codes are specified.
  switch (locale.languageCode) {
    case 'pt':
      {
        switch (locale.countryCode) {
          case 'BR':
            return AppLocalizationsPtBr();
        }
        break;
      }
  }

  // Lookup logic when only language code is specified.
  switch (locale.languageCode) {
    case 'en':
      return AppLocalizationsEn();
    case 'ja':
      return AppLocalizationsJa();
    case 'ko':
      return AppLocalizationsKo();
    case 'pt':
      return AppLocalizationsPt();
    case 'ru':
      return AppLocalizationsRu();
    case 'zh':
      return AppLocalizationsZh();
  }

  throw FlutterError(
    'AppLocalizations.delegate failed to load unsupported locale "$locale". This is likely '
    'an issue with the localizations generation tool. Please file an issue '
    'on GitHub with a reproducible sample app and the gen-l10n configuration '
    'that was used.',
  );
}
