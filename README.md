# Opera GX-inspired Android browser

An independent Android browser project inspired by Opera GX's dark gaming style. It is not the official Opera GX app and does not use Opera's proprietary code.

## Install and launch from Termux

After GitHub Actions has completed a successful build, run:

```bash
pkg update -y
pkg install git curl -y
git clone https://github.com/kaielk09/Opera.git
cd Opera
bash termux.sh
```

The script downloads the latest APK, opens Android's normal installation screen, waits for you to confirm installation, and then launches the browser automatically.

After installation, open it again from Termux with:

```bash
cd Opera
bash termux.sh start
```

To update it, run:

```bash
bash termux.sh update
```

## Important

The browser window is a native Android application. Termux is the command launcher and installer; it does not embed the Android app inside a Linux desktop window. No Termux:X11 setup is required.

## Current browser foundation

- Android WebView-based web browsing
- Address bar and selectable search providers
- GX-inspired dark interface and red accent
- Home shortcuts, bookmarks, back/forward and reload
- APK build through GitHub Actions
