# Decyzje techniczne Mini SIEM

## Decyzje zatwierdzone przez autorów

Projekt wymaga JDK 27. Maven kompiluje kod aplikacji i testów z opcją `--release 27`, która określa wersję języka, dostępne API platformy i format plików klas.

Lokalna baza SQLite nosi nazwę `mini-siem.db`. Aplikacja korzysta z JDBC i sterownika Xerial, bez Springa i Hibernate. Operacje zapisu są atomowe dzięki transakcjom. Baza wymusza unikalność kluczy wykryć. Zgodnie z diagramem klas `DetectionKey` składa się z identyfikatora reguły i uporządkowanych, unikalnych UUID zdarzeń.

Import obejmuje ograniczony, jawnie opisany zbiór rekordów systemowych OpenSSH wzorowanych na `auth.log` oraz sieciowych UFW wzorowanych na `ufw.log`. Znaczniki czasu mają format ISO 8601 ze strefą lub przesunięciem czasowym. Wszystkie dane testowe są syntetyczne.

| Reguła | Domyślny warunek wykrycia | Ważność | Aktywna |
|---|---|---|---|
| `FailedLoginRule` | 5 nieudanych logowań z tego samego źródłowego IP w ciągu 60 s | HIGH | Tak |
| `BlockedIpRule` | Źródłowy lub docelowy IP znajduje się na liście blokowanych | HIGH | Tak |
| `MultiplePortsRule` | Co najmniej 10 różnych portów docelowych jednego hosta z tego samego źródłowego IP w ciągu 30 s | MEDIUM | Tak |

Użytkownik może przełączać aktywność, zmieniać ważność, progi i okna odpowiednich reguł, edytować listę IP i przywracać ustawienia domyślne. Edytor zapisuje cały poprawny zestaw w jednej transakcji. Analiza korzysta z migawki ustawień. [Wymagania WF-04–WF-06](wymagania.md) · [Kontrakty operacji](architektura.md)

### Rekordy wejściowe

Jeden plik UTF-8 zawiera jeden format, jeden rekord na wiersz. Poniższe szablony określają kolejność pól. Nawiasy ostre oznaczają pojedynczy token do podstawienia. Nawiasy kwadratowe w przykładach są dosłowne.

```text
<czas> <host> sshd[<pid>]: Failed password for <konto> from <ip> port <port> ssh2
<czas> <host> sshd[<pid>]: Failed password for invalid user <konto> from <ip> port <port> ssh2
<czas> <host> sshd[<pid>]: Accepted password for <konto> from <ip> port <port> ssh2
<czas> <host> kernel: [UFW BLOCK] SRC=<ip> DST=<ip> PROTO=<protokół> SPT=<port> DPT=<port>
<czas> <host> kernel: [UFW ALLOW] SRC=<ip> DST=<ip> PROTO=<protokół> SPT=<port> DPT=<port>
```

Znacznik czasu ma postać `YYYY-MM-DDThh:mm:ss`, opcjonalnie z ułamkiem sekundy (1–9 cyfr), oraz obowiązkowe `Z` lub offset `±hh:mm`. Porównujemy czas po konwersji do `Instant`. Host i konto są niepustymi tokenami bez białych znaków, PID dodatnią liczbą dziesiętną, IP literałem IPv4 lub IPv6, port liczbą dziesiętną 1–65535, a protokół to TCP lub UDP. Pola rozdziela co najmniej jedna spacja. Zakres celowo obejmuje tylko powyższe warianty.

Pierwszy pasujący wiersz wyznacza parser pliku. Zgłaszamy pozostałe niepasujące wiersze z numerami, również te poprzedzające rozpoznanie. Brak rozpoznawalnego wiersza w niepustym pliku daje błąd formatu pliku. Pusty plik wnosi zero zdarzeń i zero błędów. OpenSSH tworzy `LOGIN` z wynikiem `FAILURE` albo `SUCCESS` i IP źródła. Port klienta SSH nie jest portem docelowym. UFW tworzy `CONNECTION` z oboma IP i portem docelowym. Konto i surowy tekst pomijamy w historii i diagnostyce.

### Parametry reguł

| Ustawienie | Zakres włącznie |
|---|---|
| Próg nieudanych logowań | 2–1000 prób |
| Próg różnych portów | 2–1000 portów |
| Okno obu reguł sekwencyjnych | 1–3600 pełnych sekund |
| Ważność każdej reguły | LOW, MEDIUM, HIGH, CRITICAL (zgodnie z UML) |
| Lista blokowanych | 0–1024 różne, pojedyncze IP. Porównanie według wartości adresu, bez DNS i CIDR |

Lista domyślna zawiera adresy dokumentacyjne `192.0.2.10` i `2001:db8::10`. Pusta lista oznacza zero dopasowań. Równoważne zapisy adresu liczymy raz. Błąd dowolnego pola pozostawia dotychczasowe ustawienia w bazie.

### Algorytmy i nakładanie się wykryć

1. Dla każdej reguły analizujemy tylko zdarzenia z polami wymaganymi do jej oceny. `BlockedIpRule` porównuje każdy obecny adres z listą. Trafienie po obu stronach daje jedno wykrycie z UUID tego zdarzenia.
2. Dla `FailedLoginRule` grupujemy wyłącznie `LOGIN/FAILURE` po IP źródła. Udane logowanie nie zeruje licznika. Dla `MultiplePortsRule` grupujemy po parze (IP źródła, IP celu) wszystkie zdarzenia `CONNECTION` z portem docelowym. Powtórzenie portu w tej samej grupie nie zwiększa liczby różnych portów.
3. Obie reguły sekwencyjne pomijają zdarzenia bez czasu. W każdej grupie przetwarzamy zdarzenia pojedynczo, rosnąco według `occurredAt` jako `Instant` z pełną precyzją. Remis rozstrzyga rosnący porządek leksykograficzny kanonicznych UUID zdarzeń (`UUID.toString()`, małe litery z łącznikami). Dla tej samej historii i ustawień wynik jest niezależny od kolejności odczytu z SQLite. Gwarancja dotyczy zachowanych UUID.
4. Dla czasu `t` usuwamy wpisy starsze niż `t − okno`, dodajemy bieżące zdarzenie i sprawdzamy próg. Obie granice okna są włączone. Dla portów aktualizujemy licznik wystąpień każdego portu przy dodaniu i usunięciu wpisu. Po osiągnięciu progu emitujemy wykrycie ze wszystkimi UUID z kolejki i zerujemy kolejkę oraz liczniki tej grupy przed kolejnym zdarzeniem, także przy tym samym czasie.
5. Sześć błędów logowania z jednego IP z identycznym czasem daje jeden alert dla pierwszej piątki. Szósta próba otwiera kolejną sekwencję. Inna reguła może użyć tych samych zdarzeń. Czas wykrycia alertu jest czasem analizy, a okno wyznaczają czasy z logów.

### Ponowny import i trwałość

Identyfikator rekordu to para `(SHA-256 wszystkich bajtów pliku, numer fizycznego wiersza)` objęta ograniczeniem `UNIQUE` w SQLite. Wiersze liczymy od 1, wliczając błędne i puste. Identyczne wiersze na różnych pozycjach są odrębnymi próbami. Ponowny import identycznych bajtów, także pod inną ścieżką, zachowuje pierwotne zdarzenia i ich UUID. Konflikt tej pary pomijamy również w obrębie jednej partii.

**Ograniczenie deduplikacji.** Zmiana nawet jednego bajtu, w tym dopisanie wiersza lub zmiana zakończeń linii, zmienia skrót całego pliku. Po imporcie pliku z 10 poprawnymi wierszami i ponownym imporcie po dopisaniu jednego poprawnego wiersza historia zawiera 21 zdarzeń. Pierwsze 10 występuje dwukrotnie z różnymi UUID. Może to zawyżyć statystyki, spowodować przekroczenie progów i wygenerować dodatkowe alerty.

Zapisujemy poprawne zdarzenia i ich identyfikatory importu we wspólnej transakcji dla wszystkich poprawnie odczytanych plików. Błąd odczytu odrzuca bieżący plik. Błąd zapisu wycofuje całą partię. Liczba zapisanych zdarzeń odpowiada rzeczywistemu przyrostowi.

### Klucz wykrycia i historia alertów

W SQLite klucz `DetectionKey` zajmuje dwie kolumny `NOT NULL` zawierające stabilny `RuleId` i ciąg posortowanych leksykograficznie, unikalnych UUID w kanonicznym zapisie małymi literami, rozdzielonych przecinkiem. Obie kolumny obejmuje jedno ograniczenie `UNIQUE`. W jednej transakcji zapisujemy alert i jego powiązania. Konflikt tego klucza zwiększa licznik duplikatów, pozostałe błędy zapisu wycofują partię. Ponowna analiza tych samych danych z tymi samymi ustawieniami zachowuje liczbę i status alertów. Nowy próg lub późny import może zmienić skład sekwencji. Dla nowego klucza powstaje nowy alert. Wszystkie wcześniejsze alerty zachowują swoje dane i status, również `REVIEWED`.
