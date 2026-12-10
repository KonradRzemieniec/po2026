# Przeglądaj statystyki bezpieczeństwa

Scenariusz realizuje WF-09 oraz część WF-10 dotyczącą dashboardu. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml)

- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Cel i warunek początkowy.** Użytkownik otwiera dashboard, aby zobaczyć podsumowanie zapisanej historii. Źródła mogą być puste.

## Przebieg i definicje statystyk

Przy wejściu do widoku aplikacja pobiera aktualne dane z `EventRepository` i `AlertRepository`. W tle oblicza statystyki dla całej zapisanej historii. Każde zdarzenie i alert liczy raz według trwałego identyfikatora. Wynik przekazuje do kolejki JavaFX.

| Statystyka WF-09 | Źródło i reguła |
|---|---|
| Liczba zaimportowanych zdarzeń | `EventRepository`. Liczba zapisanych zdarzeń. |
| Liczba wygenerowanych alertów | `AlertRepository`. Liczba zapisanych alertów, niezależnie od statusu. Wykrycia bez nowego zapisu nie zwiększają tej liczby. |
| Rozkład alertów według poziomu ważności | `AlertRepository`. Liczba alertów w każdej kategorii LOW, MEDIUM, HIGH, CRITICAL, również w kategoriach z wynikiem zero. |
| Najczęściej wykrywane zagrożenia | `AlertRepository`. Grupowanie według `RuleId`. Etykieta pochodzi z najnowszego alertu grupy (przy równym czasie wybieramy największy UUID). Kolejność według liczby malejąco, następnie etykiety i `RuleId` rosnąco. |
| Najczęściej występujące podejrzane adresy IP | `AlertRepository`. Jeden wpis do zliczenia dla zapisanego adresu IP źródła w każdym alercie. Alerty bez adresu są pomijane w rankingu. Kolejność malejąco według liczby alertów, przy remisie rosnąco według tekstowej reprezentacji znormalizowanego adresu. |
| Liczba alertów w czasie | `AlertRepository`. Liczba alertów według dnia UTC czasu wykrycia. W zakresie od pierwszego do ostatniego dnia z alertem dni bez alertów mają wartość zero. |

## Warianty i zakończenie

- Puste repozytorium zdarzeń daje licznik zero. Pusta historia alertów daje licznik zero i zerowy rozkład ważności. Rankingi i szereg czasowy są puste, a widok pokazuje komunikat o braku danych.
- Błąd odczytu, nieoczekiwany wyjątek albo odrzucenie zlecenia pozostawia ostatni poprawny wynik, jeśli jest dostępny. Widok pokazuje komunikat i ponownie umożliwia odczyt. Brak danych wynikający z błędu nie jest liczony jako zero.
- Po potwierdzonym imporcie nowych zdarzeń albo zapisie nowych alertów otwarty dashboard ponawia odczyt i aktualizuje statystyki. Zmiana statusu alertu nie zmienia żadnej z sześciu metryk. Błąd odświeżenia dashboardu jest obsługiwany lokalnie. Dashboard odczytuje dane i nie zmienia historii. [Wspólny mechanizm wykonywania zadań](scenariusz-importu-logow.md#wspólny-mechanizm-wykonywania-zadań)
