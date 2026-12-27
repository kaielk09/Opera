# Opera GX for Android — Termux project

An independent Android browser project inspired by Opera GX's gaming-focused visual style. This is not the official Opera GX browser and does not contain Opera's proprietary code, branding assets, or Chromium engine.

## Build
The Android APK is built by GitHub Actions on every push to `main`.

1. Open **Actions** in this repository.
2. Select **Build Android APK**.
3. Download the `opera-gx-android-debug` artifact from a successful run.
4. Install the APK on Android.

## Termux
Termux is used to clone, update, inspect, and trigger builds. The browser itself is a native Android application and runs outside Termux after APK installation.

```bash
pkg update -y
pkg install git curl -y
git clone https://github.com/kaielk09/Opera.git
cd Opera
bash termux.sh
```

## Current starter features
- Dark GX-inspired interface with red accent
- Address/search bar and WebView browsing
- Back, forward, reload, home and tab counter controls
- Start page shortcuts
- Bookmark current page
- Basic browser preferences and safe browsing
- GitHub Actions APK build

This is a foundation, not a feature-for-feature copy of Opera GX. Features such as sync, GX Mods, full ad blocking, VPN, and Chromium-level controls require separate implementation and testing.
