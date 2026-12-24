# Source audit

Base 2d57701047b37d2a7603f1c5a23bbcd1db2d270c from a local Git mirror checkout of https://github.com/justshivv/Opentune.git. Remote freshness is unknown. Direct clone failed on destination permissions and DNS. The local clone uses separate Git objects and the upstream remote. The desktop installation and original checkout were left alone.

## Architecture

- Gradle includes app, core, shared, wear, tv and desktop. Phone app depends on core which exports shared. Shared contains multiplatform models, serialization and common logic. Core contains playback, repositories, extractors, audio, settings, downloads and native code. The iOS, web and service trees are outside the Android phone build.
- Android Gradle Plugin 8.10.1, Kotlin and Compose plugin 2.4.10, wrapper 8.11.1, Java and Kotlin JVM target 17. Phone compile SDK 37 for InnerTubeX, target 36, minimum 26. Debug and release with arm64-v8a, armeabi-v7a, x86_64 and universal splits. Upstream debug builds can omit TDLib.
- MainActivity and AppRoot coordinate the Compose navigation host, overlays, BottomChrome and SideChrome. PlayerViewModel and SearchViewModel connect UI to playback and search. MusicRepository.home supplies shelves. History, DailyMixes and HomeLayout provide personal content. Media3 PlaybackService extends MediaLibraryService. LyricsRepository, LyricsClock, LyricsView and LyricSweep own lyric data, timing and rendering.
- AppSettings serializes settings into private SharedPreferences. History and library synchronization use files under filesDir. No storage migrations were edited. Shared downloads, account state and document grants need device verification.
- Kyant Backdrop 2.0.0-alpha03 records layers for drawBackdrop, blur, lens and lighting. Haze 1.7.1 supports page edge frost. FloatingCard and ContextMenu use separate screen or window frost paths. Motion, PageMotion, PlayerSwipe and cover flight code already exist. PlayerStyle retains Classic, Apple Music inspired, Vinyl, Lyrics first, Minimal, Cassette, Halo and Polaroid.
- Baseline tracked Kotlin tests include 231 app and 259 core files under src/test, with Robolectric, JUnit, Compose and screenshot coverage. No tracked Kotlin androidTest files found. Review covered architecture and relevant code paths, not every implementation or provider.

## Isolation

Base application ID com.opentune becomes com.ngoprek.zura. Kotlin namespace stays com.opentune. Provider suffixes .share and .artwork follow applicationId. Icon aliases follow the package used by AppIconDialog. RemoteViews uses the runtime package. Media service declarations remain intact. Upstream APK scheduling, version lock initialization and foreground checks are excluded for ZURA. Install permission was removed and the installer rejects ZURA. Provider authorization and account flows are unchanged.

Existing opentune and HTTPS handlers remain available. Android may offer both apps for pairing, approval and music links. No dedicated OAuth callback was identified in the phone manifest. Account callbacks, signing certificate restrictions, merged manifest, widgets, media routing and coexistence remain unverified.

## ZURA targeted review

The existing phone checkout and branch were reused. FigCraft exports came from ~/Developer/ZURA/brand-identity/. No source brand project was modified. Adaptive layers and wordmarks are direct exports. Compose drawing uses a uniform 1080 to 108 coordinate conversion. Alternate launcher colors keep their pre-existing fills.

AccountStore uses a SecretSealer and AndroidKeyStore-backed storage. The sign-in screens retain their original provider sessions, cookies, and page logic. No new embedded browser was added. The existing private account and add-on backup exclusions remain. File sharing is restricted to the configured shared cache path. The original network configuration permits HTTP for user-configured music servers through a broad base policy. No TLS settings were changed. Confirm trusted server URLs and verify all external login and pairing paths on a device. No secrets were inspected or copied into reports.

Code paths exist for Media3 playback, queue, background audio, download management, local audio, search, lyrics, equalizer, AutoEq, crossfade, automix, radio, podcasts, casting, Auto library browsing, picture in picture, account and playlist sync, and source-dependent lossless playback. Availability and provider acceptance are unverified. The shared payment target, service identities, companion product names and some shared storage paths intentionally keep upstream names.
