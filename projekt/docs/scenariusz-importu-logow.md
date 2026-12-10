# Importuj logi

Scenariusz realizuje WF-01, WF-02 i WF-07 oraz uwzględnia WNF-03, WNF-04, WNF-05 i WNF-06. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml) · [Diagram sekwencji](../uml/02-sekwencja-import-logow.puml)

## Cel, aktor i warunki początkowe

- **Cel.** Wczytać lokalne logi systemowe i sieciowe, sprowadzić poprawne rekordy do wspólnego modelu zdarzenia i zapisać je w historii.
- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Warunki początkowe.** Aplikacja jest uruchomiona, a widok importu i wybór plików są dostępne. Dostępność plików i możliwość zapisu aplikacja sprawdza w trakcie importu.

## Scenariusz podstawowy

1. Użytkownik wybiera „Importuj logi”, wskazuje co najmniej jeden lokalny plik i zatwierdza wybór. W jednym imporcie może wybrać pliki obu rodzajów.
2. Kontroler jednym wywołaniem `OperationState.tryAcquire(IMPORT)` sprawdza i zajmuje stan współdzielony z analizą. Po uzyskaniu tokenu widok sygnalizuje rozpoczęcie, a kontroler zleca import w tle. Zlecenie zwraca od razu informację o przyjęciu albo odrzuceniu.
3. Dla każdego pliku importer otwiera źródło danych i automatycznie dopasowuje parser na podstawie próbki, która pozostaje dostępna do przetworzenia.
4. W ramach dołączonego przypadku „Parsuj i normalizuj logi” (`«include»`) parser weryfikuje rekordy, rozpoznaje rodzaj zdarzenia i zwraca wyłącznie bezpieczne pola wspólnego modelu. Poprawne zdarzenia trafiają do tymczasowego wyniku pliku. Po końcu danych albo błędzie odczytu importer kończy pętlę dla tego pliku.
5. Po poprawnym odczycie całego pliku importer dołącza jego zdarzenia do partii i zamyka źródło danych. Powtarza te kroki dla pozostałych plików.
6. Jeżeli partia zawiera zdarzenia, importer zleca atomowy zapis do lokalnej historii. Najpóźniej przy pierwszym trwałym zapisie zdarzenia uzyskują unikalne, trwałe identyfikatory. Liczba zapisanych zdarzeń pochodzi z potwierdzenia repozytorium.
7. Zadanie umieszcza obsługę wyniku w kolejce wątku JavaFX. Kontroler zwalnia token, przywraca gotowość widoku i pokazuje rzeczywistą liczbę zapisanych zdarzeń, liczbę błędnych rekordów oraz problemy z plikami lub zapisem. Po potwierdzonym zapisie nowych zdarzeń zleca ponowny odczyt otwartych widoków historii i dashboardu.

## Wspólny model zdarzenia i bezpieczna normalizacja

| Pole | Warunek dostępności |
|---|---|
| Identyfikator | Wymagany dla zdarzenia zapisanego. Nadawany jednokrotnie, najpóźniej przy pierwszym trwałym zapisie. |
| Rodzaj zdarzenia i źródło logu | Wymagane. Źródło identyfikuje pochodzenie logu, odrębne od adresu IP zdarzenia. Gdy źródła systemowego nie da się ustalić, importer może podać bezpieczny identyfikator pliku. |
| Czas zdarzenia | Opcjonalny w historii. Wymagany dla reguł oceniających sekwencje w przedziale czasu. |
| Opis | Opcjonalny, składany z bezpiecznych pól albo oczyszczony przed utrwaleniem. |
| Wynik logowania | Właściwy dla zdarzeń logowania. Wymagany przez regułę nieudanych prób. |
| Źródłowy i docelowy adres IP | Właściwe dla zdarzeń zawierających informacje o połączeniu lub adresie klienta. Reguła listy blokad wymaga co najmniej jednego dostępnego adresu objętego oceną. |
| Port docelowy | Właściwy dla zdarzeń połączeń z portem. Wymagany przez regułę wielu portów. |

Brak pola wymaganego przez konkretną regułę wyklucza zdarzenie z oceny tej reguły. Adresy i port są przechowywane w przeznaczonych do tego polach.

Parser przepuszcza tylko dozwolone pola o oczekiwanym typie i znaczeniu. Hasła, tokeny i inne dane uwierzytelniające nie trafiają do znormalizowanych danych, opisu, metadanych ani diagnostyki. Jeśli wartości nie można bezpiecznie oczyścić, parser pomija opcjonalne pole albo odrzuca rekord, gdy dotyczy to pola wymaganego. System nie utrwala surowych rekordów, a komunikaty o błędach zawierają wyłącznie bezpieczne oznaczenie źródła, pozycję rekordu, jeśli jest dostępna, i przyczynę. Zawartość logów jest traktowana jak niezaufane dane i nie jest wykonywana.

## Warianty i obsługa błędów

| Sytuacja | Przebieg |
|---|---|
| Anulowanie wyboru albo brak wskazanych plików | Widok zamyka wybór. Zadanie importu nie jest uruchamiane. |
| Trwa import albo analiza | Wspólny stan jest zajęty. Kontroler informuje o trwającej operacji. |
| Odrzucenie zlecenia | Kontroler od razu zwalnia swój token, przywraca gotowość widoku i wyświetla komunikat. |
| Błąd otwarcia pliku lub odczytu próbki | Czytnik zwalnia ewentualnie otwarte zasoby. Importer odnotowuje plik i przyczynę, po czym przechodzi do następnego pliku. |
| Brak pasującego parsera | Importer odnotowuje nieobsługiwany plik, zamyka źródło i przechodzi dalej. |
| Pusty plik | Importer zamyka źródło i przechodzi dalej. Plik wnosi zero zdarzeń i zero błędnych rekordów. |
| Błędny rekord | Importer odnotowuje błąd, pomija rekord i kontynuuje przetwarzanie pliku. |
| Błąd odczytu po rozpoczęciu przetwarzania pliku | Importer kończy pętlę parsera dla tego pliku, odnotowuje problem, odrzuca wszystkie zdarzenia z pliku, zamyka źródło i przechodzi dalej. W podsumowaniu uwzględnia błędne rekordy rozpoznane przed awarią. |
| Pusta partia po przetworzeniu plików | Importer pomija zapis. Podsumowanie wskazuje zero zapisanych zdarzeń i zawiera odnotowane problemy, jeśli wystąpiły. |
| Błąd zapisu partii | Żadne zdarzenie z partii nie trafia do historii. Wcześniejsza historia pozostaje dostępna. Podsumowanie wskazuje zero zapisanych zdarzeń i błąd zapisu. |
| Nieoczekiwany wyjątek podczas importu | Importer zwalnia otwarte źródło. Zadanie przekazuje błąd do kolejki JavaFX, a kontroler zwalnia token, przywraca gotowość i wyświetla komunikat. |
| Błąd prezentacji po potwierdzonym zapisie | Zapis nadal obowiązuje. Kontroler sygnalizuje problem z widokiem i umożliwia ponowny odczyt. |

## Punkt rozszerzenia

**Prezentacja wyniku importu**, podczas kroku 7. Gdy pominięto co najmniej jeden błędny rekord, przypadek „Informuj o błędnych rekordach” (`«extend»`) uzupełnia podsumowanie o wskazanie plików i liczby odnotowanych w nich błędów. Wykrywanie i pomijanie rekordów odbywa się w kroku 4.

## Warunki końcowe

- Potwierdzone zdarzenia są dostępne w lokalnej historii, także po ponownym uruchomieniu aplikacji.
- Użytkownik widzi wynik zakończonego importu, w tym wynik częściowy przy problemach z poszczególnymi plikami albo zero zapisanych zdarzeń przy błędzie zapisu partii.
- Po zakończeniu zadania widok wraca do stanu gotowości także po nieoczekiwanym wyjątku. W tym wariancie użytkownik otrzymuje komunikat o niepowodzeniu.
- Analizę bezpieczeństwa użytkownik uruchamia ręcznie jako osobną operację.

## Decyzje projektowe

- Początkowa wersja obsługuje co najmniej jeden format logów systemowych i jeden sieciowych. Importer dopasowuje parser automatycznie. Wspólny kontrakt parserów pozwala dodawać kolejne formaty bez zmiany przebiegu importu. Szczegóły formatów, próbkowania i rozstrzygania niejednoznacznych dopasowań pozostają do ustalenia.
- Odczyt, parsowanie, normalizacja i zapis odbywają się w tle.
- Tymczasowy wynik jest gromadzony osobno dla każdego pliku. Do partii trafiają tylko zdarzenia z plików odczytanych do końca. Licznik błędnych rekordów obejmuje błędy rzeczywiście rozpoznane podczas parsowania.
- Lokalny zapis ma kontrakt „cała partia albo nic”. Technologia persystencji pozostaje do wyboru.

### Wspólny mechanizm wykonywania zadań

`ImportTask`, `AnalysisTask`, `RuleConfigurationTask` i `AlertTask` oznaczają w diagramach role operacji. Mogą korzystać z jednego mechanizmu, roboczo `BackgroundTasks`, który zgłasza przyjęcie lub odrzucenie bez czekania na wynik pracy, wykonuje przyjęte zadania w tle i kieruje ich zakończenie do kolejki JavaFX. Przyjęte zadanie przekazuje jeden wynik lub informację o nieoczekiwanym wyjątku. Odrzucone zlecenie jest obsługiwane od razu przez kontroler. Obsługa zakończenia zwalnia zajęty stan i przywraca gotowość odpowiednich akcji. Wynik zapisu jest odrębny od wyniku prezentacji. Sprzątanie zasobów należy do operacji, która je otworzyła. Walidacja, import, wykrywanie, odczyt i zapis pozostają po stronie właściwych operacji biznesowych. Konkretna struktura klas i sposób wykonania pozostają otwarte.

Po potwierdzonym zapisie kontroler prosi bezpośrednio zainteresowane otwarte widoki o odświeżenie. Jeśli widok już pobiera dane, ponawia odczyt po zakończeniu bieżącego zadania z aktualnymi kryteriami. Historia, lista alertów i dashboard pobierają aktualne dane również przy wejściu. [Historia zdarzeń](scenariusz-historii-zdarzen.md) · [Dashboard](scenariusz-dashboardu.md)
