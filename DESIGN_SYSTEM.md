# ZURA 2.0 Design System: Premium Optical Glass

## Design Direction & Dials

- **Product Identity:** ZURA by Ngoprek Digital (`com.ngoprek.zura`)
- **Visual Language:** Apple-inspired optical Liquid Glass combined with Meta-inspired Cobalt/Azure blue accents, editorial typography, and native Android edge-to-edge ergonomics.
- **Anti-Slop Dials:** `ENERGY 2 / RHYTHM 3 / MOTION 2`
  - **One focal point per screen:** Album artwork leads Home, Mini Player, Full Now Playing, and Lyrics; controls recede into structured glass or neutral surfaces.
  - **Restrained glass dose:** Optical glass marks floating chrome and interactive controls (top `TabPillBar`, floating bottom dock, Mini Player, back-to-live lyrics pill, player transport controls), never every card on the page.
  - **Preserved artwork fidelity:** Album covers retain their natural colors without blue washes or decorative overlays.

---

## Brand Assets & Iconography

All launcher icons, wordmarks, and monogram marks are sourced directly from the approved FigCraft assets and verified by `scripts/check-zura.py`:

- **Adaptive & Monochrome Launcher Icons:** `app/src/main/res/mipmap-anydpi/ic_launcher*.xml` (14 activity-alias launcher variants mapped to `${applicationId}.icon.*`).
- **Wordmarks:** `zura_wordmark_white` (Dark/AMOLED) and `zura_wordmark_black` (Light).
- **Status Bar & Media Notification Icon:** `app/src/main/res/drawable/ic_stat_opentune.xml` (`24dp x 24dp`, pure `#FFFFFFFF` monochrome vector required by Android notification tinting).
- **Splash & Opening Reveal:** `values/colors.xml` and `OpeningReveal.kt` unified on Midnight `#080C14` to eliminate startup flash.
- **UI Iconography:** Consistent Material vector glyphs (`AppIcons`), zero Unicode emoji in UI chrome.

---

## Semantic Color System (`ZuraPalette.kt` & `Theme.kt`)

Implemented via `@Immutable ZuraSemanticColors` exposed through `LocalZuraColors`, plus `ColorScheme.zura(dark)` and `ColorScheme.zuraAmoled()`:

### Brand Anchors

| Token | Hex | Role |
|---|---|---|
| Primary Blue | `#0866FF` | Primary CTA, light-mode accents, active indicators |
| Electric Blue | `#0095FF` | Interactive emphasis, quick-access icons, secondary accent |
| Optical Cyan | `#00D5FF` | Dark/AMOLED active navigation lens, luminous specular tint |
| Deep Cobalt | `#0045D8` | Light-mode active navigation lens and high-contrast interactive text |
| Glacier Canvas | `#F4F8FF` | Light mode background |
| Midnight Canvas | `#080C14` | Dark mode background |
| True Black AMOLED | `#000000` | AMOLED canvas with elevated midnight-blue containers (`#090E18`, `#0E1524`, `#152035`) |

### Supported Themes (All Verified)

1. **System:** Follows Android night mode.
2. **ZURA Light (`#F4F8FF`):** Crisp dark ink (`#080C14`, 18.38:1 AAA), pure white `#FFFFFF` cards, Cobalt `#0045D8` active dock lens, dark status-bar icons.
3. **ZURA Dark (`#080C14`):** Glacier primary text (`#F4F8FF`, 18.38:1 AAA), `#0F172A` / `#162033` midnight surfaces, Optical Cyan `#00D5FF` active dock lens (11.15:1 AAA).
4. **ZURA AMOLED (`#000000`):** Pure black canvas for OLED power savings paired with subtle midnight-blue elevation steps so glass and cards stay legible without grey haze.
5. **Adaptive Artwork:** Optional Material Kolor seed quantization from playing album cover (off by default in ZURA to preserve brand identity; toggleable in Welcome and Settings > Appearance).

All primary, secondary, muted, active navigation, error, and CTA foreground/background pairs are unit-tested for WCAG AA/AAA compliance in `app/src/test/java/com/opentune/ui/theme/ZuraDesignTest.kt`. Machine-readable tokens are exported in [deliverables/DESIGN_TOKENS.json](deliverables/DESIGN_TOKENS.json).

---

## Optical Liquid Glass Architecture (`Glass.kt` & `GlassPerformance.kt`)

ZURA consolidates glass rendering into one hardware-aware pipeline supporting Android 13+ backdrop refraction (`backdrop:2.0.1`), Android 12+ blur (`haze:1.7.3`), and graceful translucent fallbacks on Android 8–11 or software canvases:

| Mode | Rendering Behavior | Recommended Use |
|---|---|---|
| **Performance** | Disables expensive backdrop blur/refraction and ambient backdrop animation loops; uses high-contrast optical translucent surfaces (`>= 0.85` opacity). | Maximum battery life and zero GPU blur cost |
| **Balanced** *(Default)* | Real backdrop sampling with controlled blur, subtle specular rim bevels, optional `artworkTint`, and `Highlight.Plain` (safe on software canvases and fast on 120 Hz displays). | Daily flagship use on POCO X6 5G |
| **Ultra** | Full optical refraction, enhanced specular `Highlight.Default` AGSL rim lighting, and full-depth glass sampling on supported API 33+ hardware. | High-headroom devices when maximum visual depth is desired |

### Rendering Safeguards
- Single shared backdrop layer per screen (`GlassPage`), with zero nested blur layers.
- Frame-pacing monitor (`GlassPerformance.kt`) uses a 10 ms minimum late-frame threshold tuned for 120 Hz panels (`8.33 ms` vsync).
- Automatic fallback to `Highlight.Plain` on Balanced mode prevents AGSL `RuntimeShader` crashes on software canvases.
- Dedicated **Settings > Liquid Glass** page exposes Quality mode, Reduce transparency, Refraction, Glass style, and Reduce dynamic blur.

---

## Typography (`Type.kt` & `AppFont.OUTFIT`)

- **Default Typeface:** `Outfit` (legally distributable SIL Open Font License geometric sans-serif bundled in `app/src/main/res/font/outfit_*.ttf`). No proprietary Apple fonts are bundled.
- **Hierarchy:** Tight display/headline tracking for page mastheads (`Good morning`, `Settings`, `Liquid Glass`), high-legibility medium/semibold track titles, and restrained metadata subtitles.
- **Accessibility:** Supports dynamic Android font scaling and adaptive `PillSegmented` label sizing (`labelLarge` auto-scaling to `labelMedium` when needed so labels like `Performance` never split mid-word on `360dp` screens).

---

## Screen-by-Screen Architecture

- **Home (`HomeScreen.kt`):** Row 1 pairs the `ZURA` wordmark directly across from the floating glass `TabPillBar` (48dp alignment); Row 2 renders the single-line contextual greeting (`Good morning` / `Good afternoon` / `Good evening` / `Late night`), followed by quick-access pills (`Liked`, `Downloads`, `Recents`, `Radio`), Speed dial / Continue Listening hero / 2-column recently played mosaic, and Quick picks. Empty and offline states render actionable `HomeStateCard` CTAs (`Search music`, `Open Downloads`, `Try again`).
- **Floating Navigation & Mini Player (`BottomChrome.kt`, `PlayerParts.kt`):** Cohesive optical glass bottom system with `dockInk()` (Cobalt `#0045D8` light / Optical Cyan `#00D5FF` dark active lens), rounded-square `12dp` artwork, subtle `artworkTint`, and zero-recomposition bottom-edge `Canvas` progress hairline.
- **Full Now Playing (`PlayerScreen.kt`):** Prominent rounded-square album artwork with responsive vertical height adaptation (`roomy = windowHeight >= 720.dp` yields redundant volume/inline-lyric extras on compact 640dp screens while keeping full controls on tall 870–970dp screens like POCO X6 5G), adaptive artwork backdrop, wavy seek bar, quality badge, and morphing bottom glass pill (`Lyrics`, `Sleep / Output / Comments`, `Queue`).
- **Immersive Lyrics (`LyricsView.kt`):** Real word-level sync only when timing data exists (never fabricated), manual scroll override, and floating Midnight optical glass `Back to live` (`44dp`) return pill.
- **Search (`SearchScreen.kt`, `SearchViewModel.kt`):** Glass search bar with debounced suggestions, source-gated live results, in-flight job cancellation, and `AtomicLong` generation guards eliminating stale search flashes.
- **Welcome (`WelcomeScreen.kt`, `CommunityStep.kt`):** Synced `SystemBars` contrast across Light/Dark/AMOLED previews, compact `SignInStep` layout clear of bottom actions, and ZURA **"Ready for ZURA"** completion step with Glass Quality selector and GPL-3.0 attribution.
- **Settings & About ZURA (`SettingsLayout.kt`, `SettingsScreen.kt`):** Reorganized native sections with dedicated **Liquid Glass** screen, single non-duplicated ZURA Blue swatch, `Music/ZURA` export path, `zura-backup.json` backup name, and flagship `ZuraAboutCard` preserving GPL-3.0 licenses and upstream credits.
