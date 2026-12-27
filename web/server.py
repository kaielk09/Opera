#!/usr/bin/env python3
from __future__ import annotations
import argparse, json
from html.parser import HTMLParser
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import parse_qs, quote_plus, urlsplit
from urllib.request import Request, urlopen

class DuckDuckGoParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.results = []
        self.title = None
        self.snippet = None
        self.in_title = False
        self.in_snippet = False
    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        classes = attrs.get("class", "").split()
        if tag == "a" and "result__a" in classes:
            self.title = {"href": attrs.get("href", ""), "text": []}
            self.in_title = True
        if "result__snippet" in classes:
            self.snippet = []
            self.in_snippet = True
    def handle_data(self, data):
        if self.in_title and self.title is not None:
            self.title["text"].append(data)
        if self.in_snippet and self.snippet is not None:
            self.snippet.append(data)
    def handle_endtag(self, tag):
        if tag == "a" and self.in_title:
            title = " ".join("".join(self.title["text"]).split())
            if title and self.title["href"]:
                self.results.append({"url": self.title["href"], "title": title, "snippet": ""})
            self.title = None
            self.in_title = False
        if tag in ("div", "a", "span") and self.in_snippet:
            snippet = " ".join("".join(self.snippet or []).split())
            if snippet and self.results and not self.results[-1]["snippet"]:
                self.results[-1]["snippet"] = snippet
            self.snippet = None
            self.in_snippet = False

def search_web(query):
    url = "https://html.duckduckgo.com/html/?q=" + quote_plus(query)
    req = Request(url, headers={
        "User-Agent": "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36",
        "Accept": "text/html,application/xhtml+xml",
        "Accept-Language": "pl-PL,pl;q=0.9,en;q=0.8"})
    with urlopen(req, timeout=15) as response:
        page = response.read(2500000).decode("utf-8", errors="replace")
    parser = DuckDuckGoParser()
    parser.feed(page)
    results = []
    for item in parser.results:
        href = item["url"]
        parts = urlsplit(href)
        if parts.netloc.endswith("duckduckgo.com"):
            redirected = parse_qs(parts.query).get("uddg", [])
            if redirected:
                href = redirected[0]
        if href.startswith("//"):
            href = "https:" + href
        if urlsplit(href).scheme not in ("http", "https"):
            continue
        item["url"] = href
        results.append(item)
    return results[:15]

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
            self.send_json(200, {"status": "ok", "engine": "opera-termux", "search": "ready"})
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
            except (HTTPError, URLError, TimeoutError, OSError) as exc:
                print(f"[SEARCH] {type(exc).__name__}: {exc}", flush=True)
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
