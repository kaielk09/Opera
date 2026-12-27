#!/data/data/com.termux/files/usr/bin/bash
set -Eeuo pipefail

APP_ID="pl.code321.operagx"
APK_URL="https://github.com/kaielk09/Opera/releases/download/termux-latest/app-debug.apk"
APK="${TMPDIR:-$PREFIX/tmp}/opera-gx.apk"

is_installed() {
  pm path "$APP_ID" >/dev/null 2>&1
}

start_browser() {
  if ! is_installed; then
    echo "[BLAD] Opera GX nie jest zainstalowana."
    return 1
  fi

  echo "[INFO] Uruchamiam Opera GX..."
  # Intent launch works on more Android/Termux versions than an explicit component.
  if am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p "$APP_ID"; then
    return 0
  fi
  if command -v monkey >/dev/null 2>&1; then
    monkey -p "$APP_ID" -c android.intent.category.LAUNCHER 1
    return 0
  fi
  echo "[BLAD] Android nie pozwolil uruchomic aplikacji."
  return 1
}

download_apk() {
  command -v curl >/dev/null 2>&1 || pkg install -y curl
  command -v termux-open >/dev/null 2>&1 || pkg install -y termux-tools
  mkdir -p "$(dirname "$APK")"

  echo "[1/3] Pobieram aktualny instalator..."
  rm -f "$APK"
  if ! curl -fL --retry 3 --connect-timeout 20 "$APK_URL" -o "$APK"; then
    echo "[BLAD] Nie udalo sie pobrac APK. Kompilacja moze jeszcze trwac:"
    echo "https://github.com/kaielk09/Opera/actions"
    return 1
  fi
  if [[ ! -s "$APK" ]]; then
    echo "[BLAD] Pobrany plik APK jest pusty."
    return 1
  fi

  echo "[2/3] Otwieram instalator Androida."
  echo "Jesli Android zapyta, ze Termux nie moze instalowac aplikacji:"
  echo "Ustawienia > Zezwalaj z tego zrodla, a potem wroc i ponow instalacje."
  termux-open --view "$APK" || termux-open "$APK" || {
    echo "[BLAD] Nie mozna otworzyc instalatora. APK zapisany: $APK"
    return 1
  }

  echo "[3/3] Po potwierdzeniu instalacji aplikacja uruchomi sie automatycznie."
  for _ in $(seq 1 150); do
    if is_installed; then
      sleep 2
      start_browser
      return 0
    fi
    sleep 2
  done

  echo "[INFO] Nie wykryto instalacji. Po recznym zainstalowaniu wpisz:"
  echo "bash termux.sh start"
}

case "${1:-install}" in
  start|open)
    start_browser
    ;;
  install)
    download_apk
    ;;
  update)
    if ! is_installed; then
      echo "[INFO] Brak poprzedniej wersji - wykonuje instalacje."
    fi
    download_apk
    ;;
  *)
    echo "Uzycie: bash termux.sh [install|update|start]"
    exit 2
    ;;
esac
