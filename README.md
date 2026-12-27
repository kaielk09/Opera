# Opera Web Engine

Webowy interfejs startowy z wyszukiwarką, uruchamiany w Termux jako lokalny serwer WWW i udostępniany przez Cloudflare Quick Tunnel.

## Start w Termux

    pkg update -y
    pkg install git -y
    git clone https://github.com/kaielk09/Opera.git
    cd Opera
    bash termux.sh

Skrypt instaluje Pythona i Cloudflared (z repozytorium TUR), uruchamia silnik na 127.0.0.1:8765 i tworzy Cloudflare Quick Tunnel. W terminalu pojawi się publiczny adres https://....trycloudflare.com. Otwórz go w przeglądarce telefonu.

Ponowne uruchomienie: `bash termux.sh start`
Instalacja zależności: `bash termux.sh install`
Zatrzymanie: CTRL+C.

## Funkcje

- Własna strona startowa Opera z ciemnym motywem i czerwonym akcentem.
- Wyszukiwanie przez Qwant API z wynikami wyświetlanymi bezpośrednio na stronie Opera.
- Tytuł, adres i opis każdego wyniku; kliknięcie otwiera bezpośrednio wybraną stronę w tej samej karcie.
- Rozpoznawanie adresów i szybki dostęp do popularnych witryn.
- Serwerowe API wyszukiwania pod adresem `/api/search?q=...`.

## Ważne

To webowy interfejs startowy i wyszukiwarka, a nie pełny silnik Chromium. Lista wyników Qwant jest renderowana w interfejsie Opera, natomiast kliknięta witryna otwiera się bezpośrednio w tej samej karcie przeglądarki. Wyszukiwanie wymaga połączenia internetowego i dostępu serwera do Qwant. Cloudflare Quick Tunnel udostępnia stronę publicznie — każdy, kto ma aktywny link, może ją otworzyć. Nie umieszczaj w tym serwerze prywatnych plików ani danych.
