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
| Optical Cyan | `#00CFFF` | Dark/AMOLED active navigation lens, luminous specular tint |
| Deep Cobalt | `#0045D8` | Light-mode active navigation lens and high-contrast interactive text |
| Glacier Canvas | `#F4F8FF` | Light mode background |
| Midnight Canvas | `#080C14` | Dark mode background |
| True Black AMOLED | `#000000` | AMOLED canvas with elevated midnight-blue containers (`#090E18`, `#0E1524`, `#152035`) |

### Supported Themes

1. **System:** Follows Android night mode.
2. **ZURA Light (`#F4F8FF`):** Crisp dark ink (`#080C14`, 18.38:1 AAA), pure white `#FFFFFF` cards, Cobalt `#0045D8` active dock lens, dark status-bar icons.
3. **ZURA Dark (`#080C14`):** Glacier primary text (`#F4F8FF`, 18.38:1 AAA), `#0F172A` / `#162033` midnight surfaces, Optical Cyan `#00CFFF` active dock lens (11.15:1 AAA).
4. **ZURA AMOLED (`#000000`):** Pure black canvas for OLED power savings paired with subtle midnight-blue elevation steps so glass and cards stay legible without grey haze.
5. **Adaptive Artwork:** Optional Material Kolor seed quantization from playing album cover (off by default in ZURA to preserve brand identity; toggleable in Welcome and Settings > Appearance).

All primary, secondary, muted, active navigation, error, and CTA foreground/background pairs are unit-tested for WCAG AA/AAA compliance in `app/src/test/java/com/ngoprek/zura/ui/theme/ZuraDesignTest.kt`. Machine-readable tokens are exported in [deliverables/DESIGN_TOKENS.json](deliverables/DESIGN_TOKENS.json).

---

## ZURA Optical Blue

The Android renderer samples one recorded background. Crystal uses the widest lens on the player and mini player. Ice softens navigation and search. Azure emphasizes actions, Porcelain keeps dense controls readable and Midnight anchors immersive surfaces.

Android 13 and later can refract an accelerated backdrop. Android 12 uses blur. Older devices, software canvases, low-memory devices, power saver, elevated thermal load and reduced transparency use opaque fills with directional edges. Three consecutive 90-frame windows above 25% late frames suspend sampling for the session. The dock never records its icons into its lens.

The default backdrop combines low-resolution cover color with static blue radial gradients. Video, full-cover artwork and the black player keep their own drawing paths.

## Typography (`Type.kt` & `AppFont.OUTFIT`)

- **Default Typeface:** `Outfit` (legally distributable SIL Open Font License geometric sans-serif bundled in `app/src/main/res/font/outfit_*.ttf`). No proprietary Apple fonts are bundled.
- **Hierarchy:** Tight display/headline tracking for page mastheads (`Good morning`, `Settings`, `Liquid Glass`), high-legibility medium/semibold track titles, and restrained metadata subtitles.
- **Accessibility:** Supports dynamic Android font scaling and adaptive `PillSegmented` label sizing (`labelLarge` auto-scaling to `labelMedium` when needed so labels like `Performance` never split mid-word on `360dp` screens).

---

## Screen-by-Screen Architecture

- **Home (`HomeScreen.kt`):** Row 1 pairs the `ZURA` wordmark directly across from the floating glass `TabPillBar` (48dp alignment); Row 2 renders the single-line contextual greeting (`Good morning` / `Good afternoon` / `Good evening` / `Late night`), followed by quick-access pills (`Liked`, `Downloads`, `Recents`, `Radio`), Speed dial / Continue Listening hero / 2-column recently played mosaic, and Quick picks. Empty and offline states render actionable `HomeStateCard` CTAs (`Search music`, `Open Downloads`, `Try again`).
- **Floating Navigation & Mini Player (`BottomChrome.kt`, `PlayerParts.kt`):** Cohesive optical glass bottom system with `dockInk()` (Cobalt `#0045D8` light / Optical Cyan `#00CFFF` dark active lens), rounded-square `12dp` artwork, subtle `artworkTint`, and zero-recomposition bottom-edge `Canvas` progress hairline.
- **Full Now Playing (`PlayerScreen.kt`):** Prominent rounded-square album artwork with responsive vertical height adaptation (`roomy = windowHeight >= 720.dp` yields redundant volume/inline-lyric extras on compact 640dp screens while keeping full controls on tall 870–970dp screens like POCO X6 5G), adaptive artwork backdrop, wavy seek bar, quality badge, and morphing bottom glass pill (`Lyrics`, `Sleep / Output / Comments`, `Queue`).
- **Immersive Lyrics (`LyricsView.kt`):** Real word-level sync only when timing data exists (never fabricated), manual scroll override, and floating Midnight optical glass `Back to live` (`44dp`) return pill.
- **Search (`SearchScreen.kt`, `SearchViewModel.kt`):** Glass search bar with debounced suggestions, source-gated live results, in-flight job cancellation, and `AtomicLong` generation guards eliminating stale search flashes.
- **Welcome (`WelcomeScreen.kt`, `CommunityStep.kt`):** Synced `SystemBars` contrast across Light/Dark/AMOLED previews, compact `SignInStep` layout clear of bottom actions, and ZURA **"Ready for ZURA"** completion step with Glass Quality selector and GPL-3.0 attribution.
- **Settings & About ZURA (`SettingsLayout.kt`, `SettingsScreen.kt`):** Reorganized native sections with dedicated **Liquid Glass** screen, single non-duplicated ZURA Blue swatch, `Music/ZURA` export path, `zura-backup.json` backup name, and flagship `ZuraAboutCard` preserving GPL-3.0 licenses and upstream credits.
