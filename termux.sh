#!/data/data/com.termux/files/usr/bin/bash
set -Eeuo pipefail
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
WEB_DIR="$APP_DIR/web"
HOST="127.0.0.1"
PORT=""
for candidate in $(seq 8765 8775); do
  if python -c 'import socket,sys; s=socket.socket(); s.settimeout(.2); r=s.connect_ex(("127.0.0.1",int(sys.argv[1]))); s.close(); sys.exit(0 if r else 1)' "$candidate"; then
    PORT="$candidate"
    break
  fi
done
[ -n "$PORT" ] || { echo "[ERROR] Porty 8765-8775 są zajęte. Zamknij poprzedni serwer Opera i spróbuj ponownie."; exit 1; }
URL="http://$HOST:$PORT"
SERVER_PID=""
CMD="start"
if [ "$#" -gt 0 ]; then CMD="$1"; fi
banner() {
  clear 2>/dev/null || true
  printf '\n  ◉  O P E R A   W E B   E N G I N E\n  TERMUX  +  CLOUDFLARE TUNNEL\n\n'
}
cleanup() { if [ -n "$SERVER_PID" ]; then kill "$SERVER_PID" 2>/dev/null || true; fi; }
trap cleanup EXIT INT TERM
install_dependencies() {
  command -v pkg >/dev/null 2>&1 || { echo "[ERROR] Uruchom skrypt w Termux."; exit 1; }
  pkg update -y
  pkg install -y python curl
  if ! command -v cloudflared >/dev/null 2>&1; then
    echo "[INFO] Instaluję Cloudflared z repozytorium TUR..."
    pkg install -y tur-repo || true
    pkg update -y
    pkg install -y cloudflared
  fi
  command -v cloudflared >/dev/null 2>&1 || {
    echo "[ERROR] Brak cloudflared. Wykonaj: pkg install tur-repo && pkg install cloudflared"
    exit 1
  }
}
start_engine() {
  [ -f "$WEB_DIR/index.html" ] || { echo "[ERROR] Nie znaleziono katalogu web."; exit 1; }
  echo "[INFO] Start lokalnego silnika: $URL"
  echo "[INFO] Wybrany wolny port: $PORT"
  cd "$WEB_DIR"
  python server.py --host "$HOST" --port "$PORT" &
  SERVER_PID=$!
  for _ in $(seq 1 40); do
    curl -fsS "$URL/health" >/dev/null 2>&1 && break
    kill -0 "$SERVER_PID" 2>/dev/null || { echo "[ERROR] Silnik zakończył pracę."; exit 1; }
    sleep 0.5
  done
  curl -fsS "$URL/health" >/dev/null 2>&1 || { echo "[ERROR] Serwer nie wystartował."; exit 1; }
  echo
  echo "[OK] Silnik działa. Uruchamiam Cloudflare Tunnel..."
  echo "[INFO] Skopiuj adres https://....trycloudflare.com z komunikatu poniżej."
  echo "[INFO] CTRL+C zatrzymuje tunel i serwer."
  echo
  cloudflared tunnel --no-autoupdate --protocol http2 --url "$URL"
}
case "$CMD" in
  start|run) banner; install_dependencies; start_engine ;;
  install) banner; install_dependencies; echo "[OK] Gotowe. Uruchom: bash termux.sh start" ;;
  *) echo "Użycie: bash termux.sh [install|start]"; exit 2 ;;
esac
