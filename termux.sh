#!/data/data/com.termux/files/usr/bin/bash
set -Eeuo pipefail

APP_ID="pl.code321.operagx"
APK_URL="https://github.com/kaielk09/Opera/releases/download/termux-latest/app-debug.apk"
APK="$TMPDIR/opera-gx.apk"

start_browser() {
  if ! pm path "$APP_ID" >/dev/null 2>&1; then
    echo "[INFO] Opera GX nie jest jeszcze zainstalowana."
    return 1
  fi
  echo "[OK] Uruchamiam przeglądarkę..."
  am start -n "$APP_ID/.MainActivity"
}

install_browser() {
  echo "======================================"
  echo "       OPERA GX - TERMUX LAUNCHER"
  echo "======================================"

  if pm path "$APP_ID" >/dev/null 2>&1; then
    echo "[INFO] Aplikacja jest już zainstalowana."
    read -r -p "Uruchomić ją teraz? [T/n] " answer || true
    if [[ "${answer:-t}" =~ ^[Nn]$ ]]; then exit 0; fi
    start_browser
    exit 0
  fi

  command -v curl >/dev/null 2>&1 || pkg install -y curl
  command -v termux-open >/dev/null 2>&1 || pkg install -y termux-tools

  echo "[1/3] Pobieram najnowszy APK..."
  if ! curl -fL --retry 3 --connect-timeout 20 "$APK_URL" -o "$APK"; then
    echo "[ERROR] APK nie jest jeszcze opublikowany."
    echo "Sprawdź kompilację: https://github.com/kaielk09/Opera/actions"
    exit 1
  fi

  echo "[2/3] Otwieram instalator Androida."
  echo "Potwierdź instalację w oknie systemowym."
  termux-open --view "$APK" || termux-open "$APK"

  echo "[3/3] Czekam na zakończenie instalacji..."
  for i in $(seq 1 150); do
    if pm path "$APP_ID" >/dev/null 2>&1; then
      echo "[OK] Aplikacja zainstalowana."
      sleep 2
      start_browser
      exit 0
    fi
    sleep 2
  done

  echo "[INFO] Nie wykryto instalacji. Po zainstalowaniu uruchom:"
  echo "bash termux.sh start"
}

case "${1:-install}" in
  start|open)
    start_browser || {
      echo "Najpierw zainstaluj aplikację: bash termux.sh install"
      exit 1
    }
    ;;
  install|update)
    install_browser
    ;;
  *)
    echo "Użycie: bash termux.sh [install|update|start]"
    exit 2
    ;;
esac
