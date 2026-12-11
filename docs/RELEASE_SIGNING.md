# Release signing (phone only)

Your signing key is the identity of the app on Cafe Bazaar. **If you lose it you cannot update the app.** Keep a copy somewhere safe and never commit it to GitHub (`.gitignore` already blocks `*.jks`).

## 1. Create the key once
You need Java's `keytool`. Without a computer, use a free online cloud shell or Termux on the phone:

```
pkg install openjdk-17          # Termux only
keytool -genkeypair -v -keystore wallpaperzone.jks -alias wallpaperzone \
  -keyalg RSA -keysize 4096 -validity 36500
base64 -w0 wallpaperzone.jks > wallpaperzone.b64
```
Choose a strong password and write down the password and alias.

## 2. Add four GitHub Secrets
Repository → Settings → Secrets and variables → Actions → New repository secret:

| Name | Value |
|---|---|
| `KEYSTORE_BASE64` | the whole text inside `wallpaperzone.b64` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | `wallpaperzone` (or your alias) |
| `KEY_PASSWORD` | key password (same as keystore password if you pressed Enter) |

## 3. Build
Actions tab → "Android build" → Run workflow → tick **release** → Run. When it ends, download the `WallpaperZone-release` artifact. It holds the signed `.apk`, the `.aab` and `mapping.txt` (keep it; it decodes crash reports).

For each new version raise `APP_VERSION_CODE` (and `APP_VERSION_NAME`) in `gradle.properties` first. Bazaar rejects a version code that is not higher than the published one.

## Bundle (AAB) on Bazaar
Bazaar documents its own signing step for bundles with its open-source `bundle-signer` tool (`java -jar bundlesigner-<version>.jar genbin --bundle app.aab --bin . --v2-signing-enabled true --v3-signing-enabled false --ks key.jks`). Check the current guide at developers.cafebazaar.ir before using it. **The simplest path is to upload the signed APK**, which this project produces directly.
