#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
echo "=== OPERA GX ANDROID PROJECT ==="
if ! command -v git >/dev/null 2>&1; then
  pkg install -y git
fi
echo "[1/3] Checking project..."
git pull --ff-only
echo "[2/3] Build is performed safely on GitHub Actions (Android SDK required)."
echo "[3/3] Open the Actions tab to download the APK:"
echo "https://github.com/kaielk09/Opera/actions"
