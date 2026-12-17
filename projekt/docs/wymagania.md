# Wymagania projektowe – Mini SIEM

## 1. Cel projektu

Celem projektu jest stworzenie desktopowego systemu wykrywania i analizy zagrożeń bezpieczeństwa, umożliwiającego analizę logów systemowych i sieciowych, wykrywanie podejrzanych aktywności, generowanie alertów oraz prezentowanie statystyk bezpieczeństwa.

Aplikacja wykorzystuje zasady programowania obiektowego.

## 2. Użytkownik systemu

Głównym użytkownikiem aplikacji jest analityk bezpieczeństwa lub administrator systemu.

Użytkownik może importować logi, analizować zdarzenia, konfigurować reguły bezpieczeństwa oraz przeglądać alerty i statystyki.

## 3. Wymagania funkcjonalne

### WF-01 – Import logów

- Import logów z lokalnych plików.
- Obsługa logów systemowych i sieciowych.
- Weryfikacja poprawności danych wejściowych.
- Informowanie użytkownika o błędnych rekordach.
- Możliwość importowania wielu plików.

### WF-02 – Parsowanie i normalizacja

- Odczytywanie informacji z logów.
- Przekształcanie logów do wspólnego modelu zdarzenia.
- Rozpoznawanie rodzaju zdarzenia.
- Odczytywanie czasu, adresu IP, źródła i opisu zdarzenia, jeżeli są dostępne.
- Pomijanie niepoprawnych rekordów bez przerywania całego importu.

### WF-03 – Analiza zdarzeń

- Analiza zaimportowanych zdarzeń.
- Sprawdzanie zdarzeń względem aktywnych reguł bezpieczeństwa.
- Wykrywanie pojedynczych podejrzanych zdarzeń.
- Wykrywanie podejrzanych sekwencji zdarzeń w określonym przedziale czasu.

### WF-04 – Reguły bezpieczeństwa

System powinien obsługiwać co najmniej trzy rodzaje reguł:

- Wielokrotne nieudane próby logowania.
- Wykrywanie połączeń z adresami IP znajdującymi się na liście blokowanych adresów.
- Wykrywanie prób połączenia z wieloma różnymi portami w krótkim czasie.

### WF-05 – Konfiguracja reguł

Użytkownik może:

- Włączać i wyłączać reguły.
- Zmieniać wartości progowe.
- Zmieniać przedziały czasowe.
- Ustawiać poziom ważności alertów.
- Konfigurować listę blokowanych adresów IP.
- Przywracać domyślne ustawienia reguł.

### WF-06 – Generowanie alertów

Po wykryciu podejrzanej aktywności system generuje alert zawierający:

- Unikalny identyfikator.
- Nazwę wykrytego zagrożenia.
- Czas wykrycia.
- Opis zagrożenia.
- Poziom ważności.
- Powiązane zdarzenia.
- Adres IP źródła, jeżeli jest dostępny.
- Informację o regule, która wygenerowała alert.

### WF-07 – Historia zdarzeń

- Wyświetlanie zaimportowanych zdarzeń.
- Przeglądanie szczegółów zdarzenia.
- Sortowanie zdarzeń.
- Wyszukiwanie i filtrowanie zdarzeń.
- Lokalne przechowywanie historii zdarzeń.

### WF-08 – Zarządzanie alertami

- Wyświetlanie listy alertów.
- Przeglądanie szczegółów alertu.
- Filtrowanie alertów według poziomu ważności.
- Filtrowanie według rodzaju zagrożenia i czasu.
- Oznaczanie alertów jako przeanalizowane.
- Lokalne przechowywanie historii alertów.
- Unikanie powielania alertów podczas ponownej analizy tych samych danych.

### WF-09 – Statystyki bezpieczeństwa

System prezentuje:

- Liczbę zaimportowanych zdarzeń.
- Liczbę wygenerowanych alertów.
- Rozkład alertów według poziomu ważności.
- Najczęściej wykrywane zagrożenia.
- Najczęściej występujące podejrzane adresy IP.
- Liczbę alertów w czasie.

### WF-10 – Graficzny interfejs użytkownika

Aplikacja powinna udostępniać następujące widoki:

- Dashboard bezpieczeństwa.
- Import logów.
- Historia zdarzeń.
- Lista alertów.
- Szczegóły alertu.
- Konfiguracja reguł bezpieczeństwa.

## 4. Wymagania niefunkcjonalne

### WNF-01 – Technologie

- Java 27.
- JavaFX.
- Maven.
- JUnit 5.
- PlantUML.

### WNF-02 – Programowanie obiektowe

- Stosowanie enkapsulacji, abstrakcji i polimorfizmu.
- Wykorzystanie interfejsów oraz dziedziczenia tam, gdzie jest to uzasadnione.
- Przestrzeganie zasad SOLID.
- Rozdzielenie logiki biznesowej od interfejsu użytkownika.

### WNF-03 – Rozszerzalność

Architektura powinna umożliwiać dodawanie nowych parserów logów i nowych reguł bezpieczeństwa bez konieczności przebudowy całego systemu.

### WNF-04 – Niezawodność

- Obsługa niepoprawnych danych wejściowych.
- Obsługa wyjątków.
- Czytelne komunikaty o błędach.
- Zachowanie działania aplikacji w przypadku błędnych rekordów.

### WNF-05 – Wydajność

- Możliwość przetwarzania wielu zdarzeń.
- Wstępny cel testowy: obsługa co najmniej 10 000 rekordów logów.
- Import i analiza nie powinny blokować interfejsu użytkownika.

### WNF-06 – Bezpieczeństwo

- Wykorzystywanie syntetycznych logów testowych.
- Brak przechowywania prawdziwych danych uwierzytelniających.
- Traktowanie importowanych logów jako niezaufanych danych.
- Brak wykonywania poleceń zawartych w logach.
- Działanie aplikacji lokalnie.

### WNF-07 – Użyteczność

- Czytelny interfejs graficzny.
- Prosta nawigacja.
- Jednoznaczne oznaczenia poziomów ważności alertów.
- Czytelne prezentowanie wyników analizy.

### WNF-08 – Testowalność

- Testy jednostkowe parserów logów.
- Testy jednostkowe reguł bezpieczeństwa.
- Testy generowania alertów.
- Testy filtrowania zdarzeń.
- Testy obsługi błędnych danych.
- Testy integracyjne głównych funkcjonalności.

### WNF-09 – Dokumentacja

- Diagram przypadków użycia.
- Diagramy sekwencji.
- Diagram klas.
- Dokumentacja architektury.
- Instrukcja uruchomienia aplikacji.
- Przykładowe logi testowe.

Diagramy UML powstają przed implementacją i są aktualizowane podczas rozwoju projektu.

## 5. Poziomy ważności alertów

- LOW – niski.
- MEDIUM – średni.
- HIGH – wysoki.
- CRITICAL – krytyczny.

## 6. Zakres poza projektem

Podstawowa wersja aplikacji nie obejmuje:

- Monitorowania sieci w czasie rzeczywistym.
- Automatycznego blokowania ruchu sieciowego.
- Aktywnego skanowania sieci.
- Integracji z zewnętrznymi systemami SIEM.
- Architektury rozproszonej.
- Uczenia maszynowego.
- Zarządzania wieloma kontami użytkowników.
- Infrastruktury chmurowej.

## 7. Kryteria ukończenia projektu

Projekt uznaje się za funkcjonalnie ukończony, gdy:

- Można zaimportować przykładowe logi systemowe i sieciowe.
- System poprawnie przetwarza zdarzenia.
- Działają co najmniej trzy reguły bezpieczeństwa.
- Użytkownik może zmieniać parametry reguł.
- System generuje poprawne alerty.
- Możliwe jest przeglądanie i filtrowanie historii.
- Historia zdarzeń i alertów jest dostępna po ponownym uruchomieniu aplikacji.
- Dashboard prezentuje statystyki.
- Interfejs graficzny umożliwia obsługę głównych funkcjonalności.
- Testy automatyczne przechodzą poprawnie.
- Dokumentacja i diagramy UML odpowiadają implementacji.

## 8. Status dokumentu

Wersja 0.1 – wstępne wymagania projektowe do wspólnego zatwierdzenia przez autorów.

Podział odpowiedzialności opisuje [architektura systemu](architektura.md). Ustalenia dotyczące zapisu danych, formatów logów i reguł zawiera [rejestr decyzji technicznych](decyzje-techniczne.md).
