# Remaining work

1. No Android build, merged manifest, signed APK, device run or performance trace. Run BUILD_REPORT.md first. Kotlin syntax and offline checks cannot establish runtime correctness.
2. Shared styles reach many pages. Detailed visual and interaction QA for all layouts, dialogs, tooltips, account flows, widgets, controls and icons remains open. The player preset uses Classic with existing controls. No ninth layout was added. Existing expansion, back handling, lyric timing and provider behavior need device verification.
3. New English settings and notices need localization. Some upstream names remain for attribution, companion products, payment recipients, shared media folders, historical notes, integrations and compatibility. Review remaining text in localized builds.
4. Package and signer changes may require legitimate provider registration. Test callbacks, deep link selection, Auto and casting. No credentials or redirect registrations were changed. No full vulnerability scan or live authentication audit ran.
5. Debug and release are signed separately and share the ZURA ID. Install only the release on the target. Keep key continuity. Shared external media and account sync can expose the same user-selected content across apps. Check consent before linking accounts.
6. Performance mode limits the shared glass effects. Individual video, visualizer and artwork effects retain their own controls. Measure before accepting frame rate, battery or memory targets.
