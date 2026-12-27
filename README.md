# Opera Web Engine

Webowy interfejs startowy i wyszukiwarka uruchamiane w Termux jako lokalny serwer WWW i udostępniane przez Cloudflare Quick Tunnel.

## Start w Termux

    pkg update -y
    pkg install git -y
    git clone https://github.com/kaielk09/Opera.git
    cd Opera
    bash termux.sh

Skrypt instaluje Pythona i Cloudflared (z repozytorium TUR), uruchamia silnik na 127.0.0.1:8765 i tworzy Cloudflare Quick Tunnel. W terminalu pojawi się publiczny adres https://....trycloudflare.com. Otwórz go w przeglądarce telefonu.

Ponowne uruchomienie: bash termux.sh start
Instalacja zależności: bash termux.sh install
Zatrzymanie: CTRL+C.

## Funkcje

- Ciemna strona startowa z czerwonym akcentem.
- Google, Bing, DuckDuckGo, Brave, Ecosia, Startpage i Qwant.
- Rozpoznawanie adresów stron i szybki dostęp do popularnych witryn.
- Zapamiętywanie wybranej wyszukiwarki.

## Ważne

To webowy interfejs startowy i wyszukiwarka, a nie pełny silnik Chromium. Wyniki wyszukiwania i odwiedzane strony otwierają się w nowej karcie przeglądarki. Cloudflare Quick Tunnel udostępnia stronę publicznie — każdy, kto ma aktywny link, może ją otworzyć. Nie umieszczaj w tym serwerze prywatnych plików ani danych.
