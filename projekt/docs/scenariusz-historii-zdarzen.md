# Przeglądaj zdarzenia

Scenariusz realizuje WF-07 i część WF-10 dotyczącą historii zdarzeń. [Wymagania projektu](wymagania.md) · [Diagram przypadków użycia](../uml/01-przypadki-uzycia.puml)

- **Aktor.** Analityk bezpieczeństwa lub administrator systemu.
- **Cel i warunek początkowy.** Użytkownik otwiera widok, aby znaleźć i obejrzeć zapisane zdarzenia. Historia może być pusta.

## Przebieg i punkty rozszerzeń

1. Przy wejściu do widoku aplikacja pobiera aktualne zdarzenia z `EventRepository`. Domyślnie pokazuje najnowsze na początku. Zdarzenia bez czasu są na końcu, a przy remisie kolejność rozstrzyga identyfikator.
2. Punkt **Zmiana kryteriów listy** uruchamia rozszerzenie „Wyszukuj, filtruj i sortuj zdarzenia” (`«extend»`). Użytkownik może wyszukiwać po identyfikatorze, źródle logu, opisie lub adresie IP, filtrować według rodzaju, źródła i czasu oraz zmienić sortowanie według czasu, rodzaju lub źródła. Lista pokazuje wynik łączący podane kryteria. Wyczyszczenie kryteriów przywraca pełną listę.
3. Punkt **Wybór zdarzenia** uruchamia rozszerzenie „Wyświetl szczegóły zdarzenia” (`«extend»`). Aplikacja odczytuje zdarzenie po trwałym identyfikatorze i pokazuje zapisane pola wspólnego modelu. Niedostępne pola opcjonalne są oznaczane jako brak danych. [Model zdarzenia](scenariusz-importu-logow.md#wspólny-model-zdarzenia-i-bezpieczna-normalizacja)

## Warianty i zakończenie

- Pusta historia i brak dopasowań mają osobne komunikaty. W razie błędu odczytu, nieoczekiwanego wyjątku albo odrzucenia zlecenia widok zachowuje ostatni poprawny wynik, jeśli go ma, przywraca gotowość i pozwala ponowić akcję. Jeśli wybranego zdarzenia nie znaleziono, widok informuje o jego niedostępności.
- Po potwierdzonym imporcie otwarta historia pobiera dane ponownie z bieżącymi kryteriami. Odczyty działają w tle, a wynik jest obsługiwany w kolejce JavaFX. Historia i szczegóły są operacjami odczytu. [Wspólny mechanizm wykonywania zadań](scenariusz-importu-logow.md#wspólny-mechanizm-wykonywania-zadań)

Po potwierdzonym imporcie odczyt historii i odczyt dashboardu są zlecane niezależnie. Awaria historii pozostawia wynik importu i odświeżenie dashboardu bez zmian.
