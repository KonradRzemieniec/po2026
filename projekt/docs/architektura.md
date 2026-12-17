# Architektura Mini SIEM

[Diagram klas](../uml/03-diagram-klas.puml) rozwija [wymagania projektu](wymagania.md) i uzgodnione przebiegi importu, analizy, konfiguracji i obsługi alertów. Historia zdarzeń i dashboard wynikają z ich scenariuszy tekstowych. Adaptery lokalne będą korzystać z SQLite przez JDBC zgodnie z [decyzjami technicznymi](decyzje-techniczne.md).

Trzy skrócone widoki wczytują definicje i relacje z nadrzędnego modelu przez `!include`. Pokazują [domenę i strategie](../uml/03a-diagram-klas-domena.puml), [aplikację i repozytoria](../uml/03b-diagram-klas-aplikacja.puml) oraz [prezentację i zadania](../uml/03c-diagram-klas-prezentacja.puml).

## Warstwy i odpowiedzialności

| Pakiet | Odpowiedzialność |
|---|---|
| `domain` | `Event`, `Detection`, `DetectionKey`, `Alert` oraz zatwierdzone ustawienia reguł. Typy wartościowe i ustawienia są niezmienne. Kolekcje są kopiowane na granicy modelu i udostępniane do odczytu. |
| `application.importing` | `LogImporter` obsługuje przebieg importu, `LogFileReader` otwiera źródło i sprząta po nieudanym otwarciu, `LogImporter` zamyka przekazany `LogSource` (`AutoCloseable`) w bloku `try` z zasobami, a parser rozpoznaje format i zwraca znormalizowane zdarzenia. |
| `application.analysis` | `DetectionEngine` pobiera historię i migawkę ustawień, uruchamia aktywne reguły, zlicza duplikaty oraz tworzy alerty dla nowych kluczy. |
| `application.configuration` | `RuleConfigurationPolicy` dostarcza jedną definicję ustawień domyślnych i waliduje kopię roboczą. `RuleConfigurationService` koordynuje walidację i zapis. |
| `application.history`, `application.alerts`, `application.statistics` | `EventQuery` i `AlertCriteria` opisują kryteria odczytu. `AlertService` składa szczegóły alertu i wynik odczytu jego zdarzeń. `StatisticsCalculator` oblicza metryki na przekazanych listach. |
| `application.repository`, `infrastructure.persistence` | Trzy interfejsy określają kontrakty przechowywania zdarzeń, alertów i konfiguracji. Lokalne adaptery realizują te kontrakty i pilnują trwałości, atomowości i unikalności. |
| `application.execution` | `OperationState` zajmuje i zwalnia wspólną blokadę importu i analizy. `BackgroundTasks` przyjmuje pracę jako funkcję i kieruje zakończenie przez wstrzyknięty mechanizm przekazania wyniku. |
| `presentation.javafx` | Widoki prezentują dane, a kontrolery obsługują akcje użytkownika, sesję konfiguracji, stan gotowości i odpowiedzi zadań. `OpenDataViews` przekazuje prośby o odświeżenie odpowiednim otwartym widokom. `MiniSiemApplication` składa zależności i przekazuje `Platform::runLater` do `BackgroundTasks`. |

Prezentacja korzysta z warstwy aplikacji i modelu. Logika aplikacji zależy od domeny i interfejsów repozytoriów. Adaptery zależą od tych interfejsów. Powiązanie JavaFX z wykonywaniem zadań powstaje przy składaniu aplikacji.

## Model, relacje i wzorce

- **Strategia.** `LogParser` i `DetectionRule` mają osobne implementacje dla właściwych formatów i reguł. Importer wybiera parser według pierwszego pasującego wiersza, a silnik wiąże regułę z ustawieniami przez `RuleId`. `WindowParameters` służy obu regułom sekwencyjnym. Interfejs reguły udostępnia stabilny identyfikator, a polityka sprawdza zgodność parametrów z regułą.
- **Repozytorium i odwrócenie zależności.** Import, analiza i widoki korzystają z tych samych kontraktów odczytu oraz zapisu. Implementacje lokalne można wymienić przy składaniu aplikacji. Aplikacja wstrzykuje kontrolerom po jednej współdzielonej instancji `BackgroundTasks` i `OperationState`. Silnik i edytor korzystają ze wspólnej `RuleConfigurationPolicy`.
- **Asocjacje i kompozycja.** Etykieta asocjacji zaczynająca się od `-` oznacza pole prywatne pokazane na relacji. Kontroler konfiguracji posiada do jednej edytowalnej kopii `ConfigurationDraft`. Zadanie zapisu otrzymuje niezależny snapshot. Wykrycia i alerty mogą współdzielić niezmienny `DetectionKey`, a konfiguracje mogą współdzielić niezmienne parametry. Każdy alert wskazuje co najmniej jedno ID zdarzenia. Zdarzenie ma niezależny cykl życia i może wystąpić w wielu alertach.
- **Tożsamość.** Parser nadaje UUID przy udanej, bezpiecznej normalizacji. `Alert.from()` tworzy nowy UUID i stan `UNREVIEWED`. Zmiana statusu tworzy wartość z tym samym UUID i pozostałymi danymi. `DetectionKey` przechowuje raz `RuleId` i uporządkowaną listę unikalnych UUID zdarzeń. Reguła i powiązania alertu wynikają z klucza.

Na diagramie pokazano operacje przypadków użycia, fabryki i istotne metody pomocnicze. Niezmienne wartości i wyniki udostępniają publiczne akcesory pól. Akcesory domyślne pominięto w zapisie UML. Adaptery pokazano przez realizacje interfejsów, które określają ich pełny kontrakt operacji.

## Kontrakty operacji

**Import.** `LogSource` przechowuje bufor próbki i udostępnia tę treść również podczas parsowania. Importer odpowiada za zamknięcie otwartego źródła. `ParseResult` rozróżnia zdarzenie, niepoprawny rekord, koniec źródła i błąd odczytu. Tylko poprawne zdarzenie ma wartość `event`, a niepoprawny rekord i błąd odczytu niosą bezpieczny opis problemu. Błąd odczytu odrzuca wynik bieżącego pliku. Po odczytaniu pliku do końca importer łączy każde zdarzenie z numerem wiersza i skrótem SHA-256 oryginalnych bajtów w `ImportRecord`. Jedno atomowe `saveBatch(records)` obejmuje wszystkie poprawnie odczytane pliki. Powtórzenie pary (skrót, numer wiersza) zachowuje pierwotny UUID. Normalizacja przepuszcza tylko dozwolone pola i usuwa dane uwierzytelniające przed zwróceniem zdarzenia. Diagnostyka używa bezpiecznego oznaczenia źródła, pozycji i przyczyny. Katalog `EventKind` na diagramie jest roboczy. Model historii dopuszcza brak czasu, ale zatwierdzone formaty OpenSSH i UFW wymagają znacznika czasu. Reguła, która ich wymaga, pomija takie zdarzenie. [Scenariusz importu](scenariusz-importu-logow.md)

**Analiza i deduplikacja.** Silnik używa konfiguracji pobranej na początku analizy. Po ocenie reguł zachowuje liczbę wszystkich dopasowań. `buildDetectionKeys()` wybiera jedno wykrycie dla każdego klucza, dzięki czemu zachowane są dane potrzebne do utworzenia alertu. Licznik duplikatów sumuje trzy rozłączne wartości.

1. Różnicy między liczbą wykryć a liczbą unikalnych kluczy w bieżącym wyniku.
2. Liczby unikalnych kluczy rozpoznanych przez `findExistingKeys()` w historii i wyłączonych z zapisu.
3. Liczby dodatkowych kluczy odrzuconych przez `saveNewBatch()` przy kontroli unikalności podczas zapisu.

Repozytorium zwraca faktyczny przyrost liczby alertów oraz duplikaty rozpoznane przy zapisie. W razie błędu atomowego zapisu przyrost wynosi zero, a wynik zachowuje liczbę duplikatów ustaloną przed zapisem. Dopisanie alertów nie zmienia danych ani statusu istniejących rekordów. [Scenariusz analizy](scenariusz-analizy-zdarzen.md)

**Konfiguracja.** `loadAll()` i `loadActiveConfigurations()` reprezentują brak zapisu przez `Optional.empty()`. Odczyt aktywnych reguł ze zapisanej konfiguracji z wyłączonymi regułami zwraca obecną pustą listę. Błędy repozytorium zgłasza `RepositoryException`. Tylko brak zapisu uruchamia wspólne `createDefaults()`. Poprawna walidacja tworzy `ValidatedRuleSettings` i zwraca je bez błędów. Niepoprawny wynik zawiera błędy pól i nie zawiera ustawień do zapisu. `saveAll()` przyjmuje wyłącznie zatwierdzony zestaw. `saveDraft()` zwraca niepustą listę błędów pól po nieudanej walidacji albo pustą listę dopiero po potwierdzonym zapisie. Wyjątek powoduje `Completion.failure(error)`. Kontroler rezerwuje sesję przed odczytem i kieruje kolejne otwarcie do niej. Odrzucenie lub błąd odczytu zwalnia sesję. Błąd zapisu lub walidacji zachowuje kopię roboczą. [Scenariusz konfiguracji](scenariusz-konfiguracji-regul.md)

**Alerty i odczyty.** `findById()` zwraca pusty `Optional` dla nieistniejącego rekordu. Szczegóły dostępnego alertu zawierają wynik odczytu powiązań lub jego błąd. Poprawny `findByIds()` rozróżnia odnalezione rekordy i brakujące ID. `markAsReviewed()` jest atomowe i idempotentne. Zwraca zaktualizowany alert, informację o istniejącym statusie albo informację o braku rekordu. W przypadku aktualizacji kontroler odświeża wiersz i otwarte szczegóły wybranego alertu. [Obsługa alertów](scenariusz-obslugi-alertow.md)

**Zadania i odświeżanie.** `trySubmit()` zwraca wynik próby zlecenia bez czekania na operację. Przyjęta praca dostarcza do kolejki JavaFX dokładnie jedno zakończenie z wartością lub błędem. Kontroler przechwytuje dokładnie token zwrócony przez `tryAcquire()`. Do chwili przyjęcia zadania zwalnia go w `finally` także po wyjątku podczas przygotowania widoku, callbacku lub zlecenia. Po przyjęciu odpowiedzialność przejmuje jeden callback JavaFX, który zwalnia przechwycony token przed prezentacją wyniku. Zwrócenie `true` oznacza przekazanie odpowiedzialności. `false` lub wyjątek oznaczają, że praca nie została przyjęta i callback nie zostanie wywołany. Przy zamykaniu aplikacji kolejka JavaFX musi obsłużyć zakończenia przyjętych prac przed zatrzymaniem dyspozytora. Kontrolery przywracają gotowość także w razie nieoczekiwanego błędu. Potwierdzony zapis stanowi osobny wynik od późniejszej prezentacji. Historia, lista alertów i dashboard pobierają aktualne dane przy wejściu. Po potwierdzonym imporcie odczyt ponawiają otwarta historia i dashboard. Każdy widok ma własną obsługę błędu zlecenia i odczytu. Kontroler izoluje również przywracanie gotowości GUI i prezentację podsumowania, aby wyjątek w jednej z tych czynności nie pomijał pozostałych. Po utworzeniu nowych alertów odczyt ponawiają ich otwarta lista i dashboard. Jeżeli trwa odczyt widoku, kontroler po jego zakończeniu wykonuje jedno ponowienie z aktualnymi kryteriami. [Historia zdarzeń](scenariusz-historii-zdarzen.md) · [Dashboard](scenariusz-dashboardu.md)

## Niezmienniki wyników i rekordy Java 27

Cztery typy wyników mają prywatne konstruktory i publiczne fabryki. Każda fabryka sprawdza wymagane argumenty. Odczyt wariantu i jego danych jest dostępny przez akcesory tylko do odczytu.

| Typ | Dozwolone stany |
|---|---|
| `Completion<T>` | `success(value)` wymaga wartości różnej od null, także gdy jest nią pusty Optional lub lista. `failure(error)` wymaga błędu. Dokładnie jedno pole jest obecne. |
| `ParseResult` | `parsed(event)` zawiera tylko zdarzenie. `endOfInput()` nie niesie danych. `invalid(issue)` i `readFailure(issue)` zawierają tylko problem rodzaju odpowiednio `INVALID_RECORD` i `FILE_READ_FAILURE`. |
| `ValidationResult` | `valid(settings)` zawiera zatwierdzone ustawienia i pustą listę błędów. `invalid(errors)` wymaga co najmniej jednego błędu pola i nie udostępnia ustawień. |
| `ReviewResult` | `updated(alert)` wymaga alertu o statusie `REVIEWED` po potwierdzonym zapisie. `alreadyReviewed()` i `notFound()` nie zawierają alertu. Awaria zapisu trafia do błędu zadania. |

Rekordami Java 27 mogą być m.in. `RuleId`, `IpAddress`, `DetectionKey`, `Event`, `WindowParameters`, `BlockedIpParameters`, `FieldError`, `AlertBatchResult` i `ThreatCount`. Konstruktor kanoniczny sprawdza wymagane pola, dopuszczalne zakresy i nieujemne liczniki. `DetectionKey` wymaga co najmniej jednego UUID i normalizuje kolejność oraz powtórzenia. Kolekcje kopiujemy defensywnie również wewnątrz zagnieżdżonych wartości, np. przez `List.copyOf` i `Set.copyOf`. Ranking zachowuje kolejność w liście. Edytowalna kopia konfiguracji pozostaje osobnym obiektem.

## Odwzorowanie sekwencji

| Sekwencja | Uczestnicy i operacje w modelu klas |
|---|---|
| [Import](../uml/02-sekwencja-import-logow.puml) | `ImportView`, `ImportController`, `OperationState`, `LogImporter`, `LogFileReader`, `LogParser` i `EventRepository` odpowiadają klasom lub interfejsom diagramu. Kontroler korzysta z `BackgroundTasks.trySubmit()` z pracą `importFiles(files)` i callbackiem `onImportFinished`. |
| [Analiza](../uml/02-sekwencja-analiza-zdarzen.puml) | `AnalysisView`, `AnalysisController`, `OperationState`, `DetectionEngine`, `RuleConfigurationPolicy`, `DetectionRule` i wszystkie trzy repozytoria mają odpowiedniki. Kontroler przekazuje `analyze()` i `onAnalysisFinished` do `trySubmit()`. `buildDetectionKeys()` zwraca mapę klucz–wykrycie, a `createAlerts()` otrzymuje również migawkę ustawień z bieżącej analizy. |
| [Konfiguracja](../uml/02-sekwencja-konfiguracja-regul.puml) | `RuleConfigurationView`, `RuleConfigurationController`, `RuleConfigurationPolicy` i `RuleConfigurationRepository` zachowują role. `trySubmit(work, onFinished)` uruchamia `RuleConfigurationService.loadAll()` lub `saveDraft(draftSnapshot)`. Serwis wywołuje `saveAll(settings)` wyłącznie po poprawnej walidacji. |
| [Alerty](../uml/02-sekwencja-obsluga-alertow.puml) | `AlertView`, `AlertController`, `AlertRepository` i `EventRepository` zachowują role. Kontroler wywołuje `trySubmit(work, onFinished)` z odczytem listy, złożeniem szczegółów przez `AlertService` albo zmianą statusu. |
| Historia i dashboard | `EventHistoryController` korzysta z `findEvents(query)` i `findById(id)`. `DashboardController` zleca odczyt pełnej historii z obu repozytoriów i przekazuje dane do `StatisticsCalculator`. |

Wspólne planowanie `enqueueOnFxThread` należy do `BackgroundTasks`. Callbacki pozostają metodami kontrolerów przekazywanymi podczas zlecania. Uczestnik `User` reprezentuje aktora przypadków użycia.

## Pokrycie wymagań i doprecyzowania

| Wymagania | Odwzorowanie |
|---|---|
| WF-01–WF-02 | Import wielu plików, strategie parserów, znormalizowany `Event`, bezpieczna diagnostyka i zapis historii. |
| WF-03–WF-04 | Silnik, trzy konkretne reguły i wspólny interfejs detekcji. |
| WF-05 | Kopia robocza, domyślne i walidowane ustawienia oraz trwały zapis konfiguracji. |
| WF-06, WF-08 | Model alertu, deduplikacja, lista i filtry, szczegóły, powiązane zdarzenia oraz zmiana statusu. |
| WF-07 | Lista, wyszukiwanie, filtry, sortowanie i szczegóły zdarzeń. Domyślne sortowanie według czasu malejąco uwzględnia brak czasu na końcu i trwały identyfikator jako rozstrzygnięcie remisu. |
| WF-09–WF-10 | Widoki JavaFX oraz sześć metryk dashboardu. Są to liczby zdarzeń i alertów, rozkład ważności, ranking zagrożeń, ranking źródłowych adresów IP i alerty w dniach UTC. |

Ranking grupuje alerty po `RuleId` i liczy każdy zapisany alert raz. Roboczo etykieta grupy pochodzi z najnowszego alertu według czasu wykrycia, przy remisie wybieramy największy UUID. Kolejność to malejąca liczba alertów, następnie alfabetyczna etykieta i stabilny `RuleId`. Ten identyfikator jest też kryterium filtrowania rodzaju w widoku alertów. Pozostałe definicje dashboardu obejmują zero dla nieobecnych kategorii ważności, pomijanie brakujących źródłowych IP w rankingu i zerowe dni między pierwszym a ostatnim alertem. Pusta historia daje zerowe liczniki i puste rankingi oraz szereg czasowy.

Integrację i poprawność kontraktów należy podczas implementacji sprawdzić testami atomowości, deduplikacji, odrzuconych zleceń i błędów widoku po potwierdzonym zapisie. Osobne testy parserów, reguł, filtrów i agregacji mogą korzystać z syntetycznych danych i repozytoriów testowych. Obsługa co najmniej 10 000 rekordów oraz responsywność wątku JavaFX pozostają kryteriami weryfikacji implementacji.

Zatwierdzone technologie, rodziny logów, reguły oraz szczegóły importu i wykrywania opisuje [rejestr decyzji](decyzje-techniczne.md). Otwarte pozostają granice filtrów czasu i ewentualne stronicowanie. Etykieta grupy zagrożenia i dokładny katalog rodzajów zdarzeń są roboczymi decyzjami diagramu.
