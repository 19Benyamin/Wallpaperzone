# Cafe Bazaar publishing checklist

## What I verified (from Bazaar's developer pages / official GitHub)
- Bazaar accepts **APK** uploads; **AAB** is also supported but needs Bazaar's own `bundle-signer` step (github.com/cafebazaar/bundle-signer, example `genbin ... --v2-signing-enabled true --v3-signing-enabled false`).
- Bazaar publishes an icon-design guideline and a "step by step to publish" guide in the developer panel (developers.cafebazaar.ir).

## What I could NOT verify (the Bazaar docs site blocked my automated access)
Check these yourself in the panel before uploading; do not trust numbers from third-party blogs:
- [ ] Minimum **targetSdk** Bazaar currently accepts (project uses 36; Bazaar has restricted *raising* target SDK for some developers in the past, see their news blog).
- [ ] Exact **icon**, **screenshot** and **feature-graphic** sizes and counts. Ready files: `store/graphics/icon-512.png`, `store/graphics/feature-graphic-1024x500.png`, `store/screenshots/*.png` (1080x1920).
- [ ] Short-description and full-description **character limits** (texts are in `store/listing_fa.md` / `listing_en.md`; the short Persian one is ~60 characters).
- [ ] Developer account verification, any fees, and age/content rating questions.
- [ ] Whether the panel asks for a privacy-policy **URL**. Host `store/PRIVACY_POLICY.md` (e.g. GitHub Pages or a public Gist) and paste its link.

## Before upload
- [ ] Set `SUPPORT_EMAIL` in `gradle.properties` and in `store/PRIVACY_POLICY.md`.
- [ ] Build the signed release (docs/RELEASE_SIGNING.md) and keep the keystore backed up.
- [ ] Install the debug APK on a real phone and test: set home/lock/both, download, share, favorites after restarting, each live wallpaper, language switch, Android 9 and 13+ if possible.
- [ ] Confirm all images are the original artwork in this project (no licensed/trademarked content added).
- [ ] Upload APK, icon, screenshots, descriptions, release notes (`store/release_notes.md`).
- [ ] Declare permissions as in `store/PERMISSIONS.md`.
