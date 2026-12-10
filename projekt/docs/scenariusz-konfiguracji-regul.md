# Konfiguruj reguły

Scenariusz realizuje WF-05 dla wszystkich trzech reguł z WF-04. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml) · [Diagram sekwencji konfiguracji](../uml/02-sekwencja-konfiguracja-regul.puml)

## Cel, aktor i warunki początkowe

- **Cel.** Zmienić i lokalnie zapisać ustawienia reguł używanych podczas analizy zdarzeń.
- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Warunki początkowe.** Aplikacja jest uruchomiona, a akcja „Konfiguruj reguły” jest dostępna.

## Parametry reguł

| Reguła WF-04 | Edytowalne parametry |
|---|---|
| Wielokrotne nieudane próby logowania | Aktywność, próg liczby prób, przedział czasowy, poziom ważności alertu. |
| Połączenie z blokowanym adresem IP | Aktywność, lista blokowanych adresów IP, poziom ważności alertu. |
| Próby połączenia z wieloma różnymi portami | Aktywność, próg liczby różnych portów, przedział czasowy, poziom ważności alertu. |

## Scenariusz podstawowy

1. Użytkownik wybiera „Konfiguruj reguły”. Kontroler rezerwuje jedną sesję przed zleceniem odczytu w tle. `RuleConfigurationRepository.loadAll()` odczytuje reguły aktywne i nieaktywne. Widok sygnalizuje ładowanie. Kolejne otwarcie kieruje do tej samej sesji, także w trakcie odczytu.
2. Zadanie kieruje obsługę wyniku do kolejki JavaFX. Po udanym odczycie kontroler tworzy niezależną kopię roboczą i otwiera edytor. Brak zapisu przed pierwszą konfiguracją oznacza użycie `RuleConfigurationPolicy.createDefaults()`, które zasila także pierwszą analizę. Błędu odczytu istniejącego zapisu nie zastępuje się ustawieniami domyślnymi.
3. Użytkownik zmienia parametry wybranych reguł w kopii roboczej. Może wykonać kilka zmian przed zapisem.
4. Użytkownik wybiera „Zapisz”. Kontroler przekazuje kopię bieżących ustawień do zadania w tle. Na czas tej próby edytor wstrzymuje edycję, anulowanie i ponowne zlecenie zapisu. Pozostały interfejs działa dalej.
5. `RuleConfigurationService.saveDraft(draftSnapshot)` wywołuje `RuleConfigurationPolicy`, która sprawdza poprawność parametrów właściwych dla każdej reguły. Obejmuje to poprawność progów, przedziałów czasowych, poziomów ważności i adresów IP. Przy poprawnej konfiguracji serwis przekazuje `ValidatedRuleSettings` do atomowego `saveAll(settings)`.
6. `BackgroundTasks` przekazuje do JavaFX `Completion<List<FieldError>>`. Niepusta lista wskazuje błędy pól, pusta potwierdza zakończony zapis, a awaria operacji trafia do `Completion.failure(error)`. Po potwierdzeniu zapisu kontroler kończy sesję, zamyka edytor i wyświetla potwierdzenie. Zapisane ustawienia będą dostępne po ponownym uruchomieniu aplikacji.

## Warianty i obsługa błędów

| Sytuacja | Przebieg |
|---|---|
| Brak zapisu przy pierwszym otwarciu | Kontroler tworzy kopię roboczą z ustawień domyślnych. Dopiero „Zapisz” utrwala konfigurację. |
| Ponowne otwarcie | Kontroler przenosi uwagę do istniejącego edytora lub trwającego ładowania. |
| Odrzucenie zlecenia odczytu, błąd odczytu lub nieoczekiwany wyjątek przy odczycie | Kontroler kończy ładowanie, zwalnia sesję i informuje o problemie. Akcję można ponowić. |
| Anulowanie edycji | Kontroler odrzuca kopię roboczą, kończy sesję i zamyka edytor. Zapisana konfiguracja pozostaje bez zmian. |
| Niepoprawne parametry | Zadanie pomija zapis. Widok ponownie umożliwia edycję tej samej kopii i wskazuje pola wymagające poprawy. |
| Odrzucenie zlecenia zapisu | Kontroler przywraca edycję i pokazuje komunikat. Sesja i kopia robocza pozostają dostępne. |
| Błąd zapisu lub nieoczekiwany wyjątek przed potwierdzeniem zapisu | Repozytorium zachowuje poprzednią konfigurację. Kontroler przywraca edycję tej samej kopii w tej samej sesji i informuje o problemie. |
| Błąd wyświetlenia formularza po odczycie | Kontroler odzyskuje gotowość, zamyka niedostępną sesję i umożliwia ponowne otwarcie. |
| Błąd prezentacji po potwierdzonym zapisie | Sesja jest zakończona, a zapis nadal obowiązuje. Interfejs informuje o problemie i pozwala ponownie odczytać ustawienia. |

Obsługa wyników odczytu i zapisu korzysta z mechanizmu wspólnego dla zadań w tle. [Scenariusz importu](scenariusz-importu-logow.md#wspólny-mechanizm-wykonywania-zadań)

## Punkt rozszerzenia

**Edycja kopii roboczej**, w kroku 3. Gdy użytkownik wybiera „Przywróć ustawienia domyślne”, uruchamia się rozszerzenie `«extend»`. Kontroler zastępuje kopię roboczą domyślnymi ustawieniami wszystkich trzech reguł i odświeża formularz. Użytkownik może dalej edytować, zapisać albo anulować zmiany.

## Warunki końcowe

- Po poprawnym zapisie cała nowa konfiguracja obowiązuje przy kolejnych odczytach i jest dostępna po restarcie.
- Po anulowaniu edycji, błędzie walidacji lub błędzie zapisu obowiązuje dotychczas zapisana konfiguracja. Po błędzie walidacji lub zapisu użytkownik nadal ma dostęp do swojej kopii roboczej.
- `DetectionEngine` pobiera aktywne ustawienia przez istniejące `loadActiveConfigurations()`. Już trwająca analiza pracuje na ustawieniach pobranych przy swoim starcie. Odczyt równoległy z zapisem otrzymuje pełną poprzednią albo pełną nową konfigurację. [Scenariusz analizy](scenariusz-analizy-zdarzen.md)

## Decyzje do późniejszego uzgodnienia

- Domyślne wartości parametrów, w tym początkowa aktywność reguł, oraz dopuszczalne zakresy.
- Technologia persystencji i sposób realizacji atomowego zapisu konfiguracji.
- Szczegóły implementacji współdzielonego wykonania zadań i stanu operacji.
