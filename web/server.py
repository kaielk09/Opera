#!/usr/bin/env python3
from __future__ import annotations
import argparse, json
from html.parser import HTMLParser
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import parse_qs, urlencode, urlsplit
from urllib.request import Request, urlopen

def search_web(query):
    """Pobiera wyniki z Qwant i zwraca je do własnego interfejsu Opera."""
    params = {
        "q": query,
        "count": 10,
        "locale": "pl_PL",
        "offset": 0,
        "tgp": 1,
        "device": "desktop",
        "safesearch": 1,
    }
    url = "https://api.qwant.com/v3/search/web?" + urlencode(params)
    req = Request(url, headers={
        "User-Agent": "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/131.0.0.0 Mobile Safari/537.36",
        "Accept": "application/json, text/plain, */*",
        "Accept-Language": "pl-PL,pl;q=0.9,en;q=0.8",
        "Origin": "https://www.qwant.com",
        "Referer": "https://www.qwant.com/",
    })
    with urlopen(req, timeout=20) as response:
        payload = json.loads(response.read(3000000).decode("utf-8", errors="replace"))

    if payload.get("status") != "success":
        details = payload.get("data", {}).get("message", "Qwant nie zwrócił wyników.")
        raise RuntimeError(str(details))

    data = payload.get("data", {}).get("result", {}).get("items", {})
    mainline = data.get("mainline", []) if isinstance(data, dict) else []
    results = []
    if isinstance(mainline, dict):
        mainline = list(mainline.values())

    for section in mainline:
        if not isinstance(section, dict) or section.get("type") != "web":
            continue
        for item in section.get("items", []):
            if not isinstance(item, dict):
                continue
            title = " ".join(str(item.get("title", "")).split())
            destination = str(item.get("url", "")).strip()
            parts = urlsplit(destination)
            if not title or parts.scheme not in ("http", "https") or not parts.netloc:
                continue
            results.append({
                "title": title,
                "url": destination,
                "snippet": " ".join(str(item.get("desc", "")).split()),
            })
            if len(results) >= 15:
                return results
    return results

class Handler(SimpleHTTPRequestHandler):
    server_version = "OperaWebEngine/1.1"
    def __init__(self, *args, directory=None, **kwargs):
        super().__init__(*args, directory=directory, **kwargs)
    def send_json(self, status, payload):
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)
    def do_GET(self):
        path = urlsplit(self.path)
        if path.path == "/health":
            self.send_json(200, {"status": "ok", "engine": "opera-termux", "search": "Qwant"})
            return
        if path.path == "/go":
            destination = parse_qs(path.query).get("url", [""])[0].strip()
            target = urlsplit(destination)
            if target.scheme not in ("http", "https") or not target.netloc:
                self.send_error(400, "Invalid destination URL")
                return
            self.send_response(302)
            self.send_header("Location", destination)
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            print(f"[NAV] Redirecting to {target.netloc}", flush=True)
            return
        if path.path == "/api/search":
            query = parse_qs(path.query).get("q", [""])[0].strip()
            if not query:
                self.send_json(400, {"error": "Wpisz, czego szukasz."})
                return
            if len(query) > 200:
                self.send_json(400, {"error": "Zapytanie jest za długie (maksymalnie 200 znaków)."})
                return
            try:
                results = search_web(query)
                self.send_json(200, {"query": query, "results": results,
                    "message": "" if results else "Brak wyników. Spróbuj inaczej sformułować zapytanie."})
            except (HTTPError, URLError, TimeoutError, OSError, ValueError, RuntimeError) as exc:
                print(f"[SEARCH] Qwant {type(exc).__name__}: {exc}", flush=True)
                self.send_json(502, {"error": "Nie udało się pobrać wyników. Sprawdź połączenie i spróbuj ponownie."})
            return
        super().do_GET()
    def end_headers(self):
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("Referrer-Policy", "strict-origin-when-cross-origin")
        self.send_header("Cache-Control", "no-cache")
        super().end_headers()
    def log_message(self, fmt, *args):
        print("[HTTP] " + (fmt % args))

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()
    root = Path(__file__).resolve().parent
    handler = lambda *a, **kw: Handler(*a, directory=str(root), **kw)
    httpd = ThreadingHTTPServer((args.host, args.port), handler)
    print(f"[OPERA] Web engine ready at http://{args.host}:{args.port}", flush=True)
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        httpd.server_close()

if __name__ == "__main__":
    main()
