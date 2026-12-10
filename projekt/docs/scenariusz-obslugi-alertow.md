# Przeglądaj alerty i oznaczaj je jako przeanalizowane

Scenariusz obejmuje obsługę alertów z WF-08 i prezentację danych alertu określonych w WF-06. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml) · [Diagram sekwencji obsługi alertów](../uml/02-sekwencja-obsluga-alertow.puml)

## Cel, aktor i warunki początkowe

- **Cel.** Przeglądać zapisaną historię alertów i trwale oznaczać wybrane alerty jako przeanalizowane.
- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Warunki początkowe.** Aplikacja jest uruchomiona, a widok alertów jest dostępny. Historia może być pusta. Zmiana statusu wymaga wskazania konkretnego alertu.

## Scenariusz podstawowy „Przeglądaj alerty”

1. Przy każdym wejściu do listy kontroler zleca w tle pobranie aktualnych alertów z `AlertRepository`. Gdy analiza zapisze nowe alerty podczas wyświetlania listy, kontroler ponawia odczyt z zachowaniem aktualnych filtrów.
2. Zadanie przekazuje wynik do kolejki wątku JavaFX. Kontroler kończy stan ładowania, a widok pokazuje listę wraz z bieżącym statusem alertów.
3. Użytkownik może zmienić filtry albo wybrać alert do wyświetlenia szczegółów. Obie akcje są osobnymi rozszerzeniami przeglądania.

## Punkty rozszerzeń

- **Filtrowanie listy.** Gdy użytkownik ustawia lub usuwa kryteria, uruchamia się „Filtruj alerty” (`«extend»`). Zadanie pobiera z `AlertRepository` alerty pasujące do wskazanego poziomu ważności, rodzaju zagrożenia (`RuleId`) i przedziału czasu wykrycia. Wyczyszczenie kryteriów przywraca pełną listę. Filtrowanie zmienia tylko wyświetlany wynik.
- **Wybór alertu do podglądu.** Gdy użytkownik prosi o szczegóły, uruchamia się „Wyświetl szczegóły alertu” (`«extend»`). `AlertService.loadAlertDetails(alertId)` pobiera alert z `AlertRepository`, a jego powiązane zdarzenia z `EventRepository` na podstawie trwałych identyfikatorów. Widok pokazuje identyfikator alertu, nazwę i opis zagrożenia, czas wykrycia, poziom ważności, powiązane zdarzenia, adres IP źródła, jeśli jest dostępny, oraz informację o regule. Nazwa zagrożenia jest etykietą prezentacyjną. Widok pokazuje też bieżący status. Podgląd nie zmienia statusu.

## Samodzielny przypadek użycia „Oznacz alert jako przeanalizowany”

1. Użytkownik jawnie wybiera akcję oznaczenia wskazanego alertu. Akcja jest dostępna dla alertu wskazanego na liście także bez otwierania jego szczegółów.
2. Kontroler zleca zadanie w tle. `AlertRepository` po identyfikatorze trwale aktualizuje tylko status alertu. Repozytorium pozostawia wszystkie pozostałe dane bez zmian i zwraca alert z potwierdzonym statusem. Jeśli alert był już przeanalizowany, repozytorium zwraca tę informację bez dodatkowego zapisu.
3. Zadanie przekazuje wynik do kolejki wątku JavaFX. Po potwierdzonym zapisie kontroler odświeża wiersz alertu i jego szczegóły, jeśli są otwarte, na podstawie danych zwróconych przez repozytorium. Widok zachowuje użyte filtry. Błąd odświeżenia wiersza lub szczegółów jest obsługiwany osobno i pozostawia potwierdzony wynik zapisu.

## Warianty i obsługa błędów

| Sytuacja | Przebieg |
|---|---|
| Pusta historia alertów | Widok pokazuje komunikat o braku zapisanych alertów. |
| Brak wyników filtrowania | Widok pokazuje komunikat o braku alertów pasujących do kryteriów i pozostawia filtry dostępne. |
| Błąd odczytu listy lub wyników filtrowania | Widok pokazuje komunikat i zachowuje ostatnią poprawnie wczytaną listę wraz z jej filtrami, jeśli jest dostępna. |
| Alertu nie znaleziono lub wystąpił błąd jego odczytu | Widok pokazuje komunikat o przyczynie i pozostawia listę bez zmian. |
| Brak części lub wszystkich powiązanych zdarzeń | Odczyt się powiódł, lecz część lub wszystkie wskazane identyfikatory są niedostępne. Widok pokazuje alert, dostępne zdarzenia i informację o brakach. |
| Błąd odczytu powiązanych zdarzeń | Widok pokazuje dostępne dane alertu i informuje o niepowodzeniu odczytu zdarzeń. |
| Alert był już przeanalizowany | System informuje o dotychczasowym statusie. Repozytorium nie wykonuje kolejnego zapisu. |
| Alertu nie znaleziono przy zmianie statusu | Widok informuje, że wskazany alert jest niedostępny. Status nie jest zmieniany. |
| Błąd zapisu statusu | Widok pokazuje komunikat o błędzie i pozostawia poprzedni status widoczny. Repozytorium zachowuje zapisany stan alertu. |
| Odrzucenie zlecenia lub nieoczekiwany wyjątek zadania | Kontroler przywraca gotowość danego widoku i pokazuje komunikat. Odrzucenie jest obsługiwane od razu, a wynik uruchomionego zadania w kolejce JavaFX. |
| Błąd prezentacji po potwierdzonym zapisie statusu | Zapis nadal obowiązuje. Kontroler pokazuje problem z widokiem i umożliwia ponowny odczyt. |

Odczyt i zapis odbywają się w tle. Obsługa wyniku trafia do kolejki JavaFX. Na czas zadania widok alertów sygnalizuje zajętość i wstrzymuje kolejne akcje na tym widoku. Pozostały interfejs działa dalej. Jeśli potrzebne jest odświeżenie podczas odczytu, kontroler zleca je po odebraniu bieżącego wyniku. [Scenariusz importu](scenariusz-importu-logow.md#wspólny-mechanizm-wykonywania-zadań)

## Warunki końcowe

- Lista i szczegóły pokazują ostatnie potwierdzone dane, a filtrowanie i podgląd pozostawiają historię bez zmian.
- Po udanym oznaczeniu status jest widoczny w interfejsie i zachowany po ponownym uruchomieniu aplikacji. Pozostałe pola alertu zachowują swoje wartości.
- Ponowna analiza bezpieczeństwa pomija istniejące alerty podczas zapisu nowych. Zachowuje ich dotychczasowy status. [Scenariusz analizy](scenariusz-analizy-zdarzen.md)

## Decyzje do późniejszego uzgodnienia

- Technologia persystencji i sposób zapewnienia trwałej, atomowej zmiany statusu jednego alertu.
- Dokładne znaczenie granic przedziału czasu i strefa czasowa prezentacji.
- Domyślna kolejność alertów oraz ewentualne stronicowanie długiej listy.
