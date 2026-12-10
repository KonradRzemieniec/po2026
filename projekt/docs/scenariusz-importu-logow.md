# Importuj logi

Scenariusz realizuje WF-01, WF-02 i WF-07 oraz uwzględnia WNF-03, WNF-04, WNF-05 i WNF-06. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml) · [Diagram sekwencji](../uml/02-sekwencja-import-logow.puml)

## Cel, aktor i warunki początkowe

- **Cel.** Wczytać lokalne logi systemowe i sieciowe, sprowadzić poprawne rekordy do wspólnego modelu zdarzenia i zapisać je w historii.
- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Warunki początkowe.** Aplikacja jest uruchomiona, a widok importu i wybór plików są dostępne. Dostępność plików i możliwość zapisu aplikacja sprawdza w trakcie importu.

## Scenariusz podstawowy

1. Użytkownik wybiera „Importuj logi”, wskazuje co najmniej jeden lokalny plik i zatwierdza wybór. W jednym imporcie może wybrać pliki obu rodzajów.
2. Widok informuje o rozpoczęciu operacji. Kontroler zleca import w tle i oddaje sterowanie interfejsowi.
3. Dla każdego pliku importer otwiera źródło danych i automatycznie dopasowuje parser na podstawie próbki, która pozostaje dostępna do przetworzenia.
4. W ramach dołączonego przypadku „Parsuj i normalizuj logi” (`«include»`) parser przetwarza kolejne rekordy. Weryfikuje je, rozpoznaje rodzaj zdarzenia i odczytuje czas, adres IP, źródło oraz opis, jeśli są dostępne. Poprawne zdarzenia trafiają do tymczasowego wyniku danego pliku. Gdy parser zwróci koniec danych albo błąd odczytu, importer kończy pętlę dla tego pliku bez kolejnego wywołania parsera. Zawartość logów jest traktowana jak niezaufane dane i nigdy nie jest wykonywana.
5. Po poprawnym odczycie całego pliku importer dołącza jego zdarzenia do partii i zamyka źródło danych. Powtarza te kroki dla pozostałych plików.
6. Jeżeli partia zawiera zdarzenia, importer zleca jeden atomowy zapis do lokalnej historii. Liczba zapisanych zdarzeń pochodzi z potwierdzenia repozytorium.
7. Zadanie umieszcza obsługę wyniku w kolejce wątku JavaFX. W tym wątku kontroler przywraca widok do stanu gotowości i wyświetla podsumowanie z rzeczywistą liczbą zapisanych zdarzeń, liczbą błędnych rekordów oraz problemami z plikami lub zapisem.

## Warianty i obsługa błędów

| Sytuacja | Przebieg |
|---|---|
| Anulowanie wyboru albo brak wskazanych plików | Widok zamyka wybór. Zadanie importu nie jest uruchamiane. |
| Błąd otwarcia pliku lub odczytu próbki | Czytnik zwalnia ewentualnie otwarte zasoby. Importer odnotowuje plik i przyczynę, po czym przechodzi do następnego pliku. |
| Brak pasującego parsera | Importer odnotowuje nieobsługiwany plik, zamyka źródło i przechodzi dalej. |
| Pusty plik | Importer zamyka źródło i przechodzi dalej. Plik wnosi zero zdarzeń i zero błędnych rekordów. |
| Błędny rekord | Importer odnotowuje błąd, pomija rekord i kontynuuje przetwarzanie pliku. |
| Błąd odczytu po rozpoczęciu przetwarzania pliku | Importer kończy pętlę parsera dla tego pliku, odnotowuje problem, odrzuca wszystkie zdarzenia z pliku, zamyka źródło i przechodzi dalej. W podsumowaniu uwzględnia błędne rekordy rozpoznane przed awarią. |
| Pusta partia po przetworzeniu plików | Importer pomija zapis. Podsumowanie wskazuje zero zapisanych zdarzeń i zawiera odnotowane problemy, jeśli wystąpiły. |
| Błąd zapisu partii | Żadne zdarzenie z partii nie trafia do historii. Wcześniejsza historia pozostaje dostępna. Podsumowanie wskazuje zero zapisanych zdarzeń i błąd zapisu. |
| Nieoczekiwany wyjątek podczas importu | Importer zwalnia ewentualnie otwarte źródło, a zadanie umieszcza obsługę niepowodzenia w kolejce wątku JavaFX. W tym wątku kontroler przywraca widok do stanu gotowości i wyświetla komunikat o niepowodzeniu. |

## Punkt rozszerzenia

**Prezentacja wyniku importu**, podczas kroku 7. Gdy pominięto co najmniej jeden błędny rekord, przypadek „Informuj o błędnych rekordach” (`«extend»`) uzupełnia podsumowanie o wskazanie plików i liczby odnotowanych w nich błędów. Wykrywanie i pomijanie rekordów odbywa się w kroku 4.

## Warunki końcowe

- Potwierdzone zdarzenia są dostępne w lokalnej historii, także po ponownym uruchomieniu aplikacji.
- Użytkownik widzi wynik zakończonego importu, w tym wynik częściowy przy problemach z poszczególnymi plikami albo zero zapisanych zdarzeń przy błędzie zapisu partii.
- Po zakończeniu zadania widok wraca do stanu gotowości także po nieoczekiwanym wyjątku. W tym wariancie użytkownik otrzymuje komunikat o niepowodzeniu.
- Analizę bezpieczeństwa użytkownik uruchamia ręcznie jako osobną operację.

## Decyzje projektowe

- Początkowa wersja obsługuje co najmniej jeden format logów systemowych i jeden sieciowych. Importer dopasowuje parser automatycznie. Wspólny kontrakt parserów pozwala dodawać kolejne formaty bez zmiany przebiegu importu. Szczegóły formatów, próbkowania i rozstrzygania niejednoznacznych dopasowań pozostają do ustalenia.
- Odczyt, parsowanie, normalizacja i zapis odbywają się w tle. `ImportTask` reprezentuje uruchomienie pracy oraz jawne zaplanowanie obsługi wyniku lub niepowodzenia w kolejce wątku JavaFX. Kontroler aktualizuje widok dopiero podczas wykonania tej zaplanowanej operacji w wątku JavaFX. Mechanizm wykonania zostanie wybrany później.
- Tymczasowy wynik jest gromadzony osobno dla każdego pliku. Do partii trafiają tylko zdarzenia z plików odczytanych do końca. Licznik błędnych rekordów obejmuje błędy rzeczywiście rozpoznane podczas parsowania.
- Lokalny zapis ma kontrakt „cała partia albo nic”. Technologia persystencji pozostaje do wyboru.
