# Analizuj zdarzenia

Scenariusz obejmuje wykrywanie według WF-03 i WF-04, ustawienia reguł według WF-05, generowanie alertów według WF-06 oraz lokalną historię i deduplikację według WF-08. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml) · [Diagram sekwencji analizy](../uml/02-sekwencja-analiza-zdarzen.puml)

## Cel, aktor i warunki początkowe

- **Cel.** Wykryć podejrzane zdarzenia i sekwencje w całej zapisanej historii oraz utrwalić alerty dla nowych wykryć.
- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Warunki początkowe.** Aplikacja jest uruchomiona, a użytkownik ma dostęp do akcji „Analizuj zdarzenia”. Aplikacja sprawdza zajętość operacji przy próbie uruchomienia. Zdarzenia i aktywne reguły mogą być niedostępne lub ich listy mogą być puste.

## Scenariusz podstawowy

1. Użytkownik ręcznie wybiera „Analizuj zdarzenia”. Kontroler jednym wywołaniem `OperationState.tryAcquire(ANALYSIS)` sprawdza i zajmuje stan współdzielony z importem. Po uzyskaniu tokenu widok sygnalizuje rozpoczęcie, a kontroler zleca pracę w tle.
2. Na początku zadania `DetectionEngine` pobiera ustawienia przez `RuleConfigurationRepository.loadActiveConfigurations()` i po ustaleniu co najmniej jednej aktywnej reguły pobiera całą zapisaną historię przez `EventRepository`. Przed pierwszym zapisem ustawień wybiera aktywne reguły z tej samej definicji domyślnej `RuleConfigurationPolicy.createDefaults()`, której używa edytor. Błąd odczytu istniejącego zapisu kończy analizę. Ustawienia są niezmienne dla danego uruchomienia.
3. Silnik wykonuje dołączony przypadek „Wykrywaj podejrzaną aktywność” (`«include»`). Dla każdej aktywnej reguły wywołuje `evaluate(events, configuration)` przez wspólny interfejs `DetectionRule`. Konkretna implementacja ocenia zdarzenia według swojej konfiguracji i zwraca wykrycia z powiązanymi zdarzeniami. Pomija zdarzenia, w których brakuje wymaganych przez nią pól. Kolejną regułę można dodać przez udostępnienie implementacji tego samego interfejsu i jej konfiguracji.

   | Reguła WF-04 | Wykrywana aktywność |
   |---|---|
   | Wielokrotne nieudane próby logowania | Sekwencja nieudanych prób spełniająca próg w skonfigurowanym przedziale czasu. |
   | Połączenie z blokowanym adresem IP | Pojedyncze zdarzenie połączenia z adresem ze skonfigurowanej listy. |
   | Próby połączenia z wieloma różnymi portami | Sekwencja prób spełniająca próg liczby różnych portów w skonfigurowanym przedziale czasu. |

4. Silnik wyznacza klucze wykryć i usuwa powtórzenia z bieżącej partii. Dla unikalnych kluczy sprawdza w `AlertRepository`, czy istnieją już odpowiadające im alerty.
5. Jeśli pozostały nowe wykrycia, silnik uruchamia rozszerzenie „Generuj alerty”. Tworzy alerty ze statusem początkowym „nieprzeanalizowany” i zleca ich zbiorczy zapis. `AlertRepository` gwarantuje unikalność kluczy również przy zapisie i zwraca liczbę faktycznie zapisanych alertów oraz duplikatów pominiętych na tym etapie.
6. Zadanie umieszcza obsługę wyniku w kolejce JavaFX. Kontroler zwalnia swój token, przywraca gotowość widoku i pokazuje liczbę wykryć przed deduplikacją, zapisanych nowych alertów oraz pominiętych duplikatów. Po potwierdzonym zapisie nowych alertów zleca odczyt otwartej listy alertów i dashboardu. Lista zachowuje bieżące kryteria.

## Warianty i obsługa błędów

| Sytuacja | Przebieg |
|---|---|
| Import lub analiza już trwa | Wspólny stan jest zajęty. Kontroler informuje o trwającej operacji. |
| Odrzucenie lub wyjątek przed przyjęciem zlecenia | Kontroler od razu zwalnia token, przywraca gotowość widoku i wyświetla komunikat. |
| Błąd odczytu konfiguracji, zdarzeń lub kluczy alertów | Silnik kończy zadanie przed zapisem i wskazuje dane, których nie udało się odczytać. |
| Brak zdarzeń | Silnik pomija ocenę reguł. Wynik informuje o pustej historii zdarzeń. |
| Brak aktywnych reguł | Silnik pomija ocenę. Wynik informuje o braku aktywnych reguł. |
| Błąd podczas oceny reguły | Silnik przerywa ocenę i kończy analizę przed zapisem alertów. Wynik wskazuje niepowodzenie oceny. |
| Brak wykryć | Silnik kończy analizę z zerową liczbą wykryć i nowych alertów. |
| Wszystkie wykrycia mają już alerty | Silnik pomija generowanie i zapis. Wynik pokazuje liczbę wykryć i duplikatów oraz zero nowych alertów. |
| Błąd zapisu alertów | Żaden alert z bieżącej partii nie zostaje utrwalony. Wynik pokazuje błąd, zero nowych alertów oraz liczbę wykryć i duplikatów ustaloną przed zapisem. |
| Nieoczekiwany wyjątek zadania | Zadanie przekazuje błąd do kolejki JavaFX. Kontroler zwalnia token, przywraca gotowość i wyświetla komunikat. |
| Błąd prezentacji po potwierdzonym zapisie | Zapis nadal obowiązuje. Kontroler sygnalizuje problem z widokiem i umożliwia ponowny odczyt danych. |

Przyjęte zadanie stosuje wspólny mechanizm zakończenia i odświeżania widoków opisany przy imporcie. [Scenariusz importu](scenariusz-importu-logow.md#wspólny-mechanizm-wykonywania-zadań)

## Punkt rozszerzenia

**Po wykryciu aktywności i sprawdzeniu istniejących alertów**, w kroku 5. Rozszerzenie „Generuj alerty” (`«extend»`) uruchamia się, gdy pozostało co najmniej jedno wykrycie bez odpowiadającego mu alertu. Nowy alert zawiera unikalny identyfikator, nazwę i opis zagrożenia, czas wykrycia, poziom ważności, powiązane zdarzenia, adres IP źródła, jeśli jest dostępny, oraz stabilny `RuleId`, który określa rodzaj zagrożenia niezależnie od prezentowanej nazwy.

Kontroler przechwytuje dokładnie token zwrócony przez `tryAcquire()`. Do chwili przyjęcia zadania zwalnia go w `finally` także po wyjątku podczas przygotowania widoku, callbacku lub zlecenia. Po przyjęciu odpowiedzialność przejmuje jeden callback JavaFX, który zwalnia przechwycony token przed prezentacją wyniku. Po potwierdzeniu zapisu `OpenDataViews` niezależnie zleca odświeżenie listy i dashboardu. Błąd jednego widoku pozostawia wynik zapisu i obsługę drugiego widoku bez zmian.

## Deduplikacja i warunki końcowe

- Klucz wykrycia składa się ze stabilnego identyfikatora reguły `RuleId` i posortowanej listy unikalnych identyfikatorów powiązanych zdarzeń. Identyfikatory zdarzeń są trwałe i unikalne, a identyfikator reguły jest niezależny od nazwy i ustawień.
- Zapis nowych alertów jest atomowy. Repozytorium pomija istniejące klucze bez nadpisywania alertów. Wcześniejsze alerty zachowują swoje dane i status, w tym oznaczenie jako przeanalizowane.
- Potwierdzone alerty są dostępne w lokalnej historii także po ponownym uruchomieniu aplikacji. Użytkownik widzi wynik lub komunikat o błędzie i może ponownie uruchomić operację.

## Decyzje do późniejszego uzgodnienia

- Deduplikacja zdarzeń przy ponownym imporcie tych samych logów.
- Traktowanie nakładających się sekwencji, których zestawy zdarzeń częściowo się pokrywają.
- Szczegółowe algorytmy reguł, w tym grupowanie zdarzeń i granice przedziałów czasowych.
- Technologia persystencji oraz sposób realizacji atomowości i unikalności kluczy w tej technologii.
