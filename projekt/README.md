
# Mini SIEM – System Wykrywania i Analizy Zagrożeń Bezpieczeństwa

## Autorzy

- Konrad Rzemieniec
- Krzysztof Mrowiec

## Informacje o projekcie

Projekt realizowany w ramach przedmiotu Programowanie Obiektowe na AGH.

Termin oddania: 27.01.2027.

## Opis projektu

Mini SIEM (Security Information and Event Management) to aplikacja
desktopowa służąca do analizy logów systemowych i sieciowych,
wykrywania podejrzanych aktywności oraz generowania alertów
bezpieczeństwa na podstawie konfigurowalnych reguł.

Celem projektu jest stworzenie uproszczonego systemu SIEM
z wykorzystaniem zasad programowania obiektowego.

## Planowane funkcjonalności

- Import logów systemowych i sieciowych.
- Parsowanie i normalizacja zdarzeń.
- Analiza zdarzeń bezpieczeństwa.
- Wykrywanie podejrzanych aktywności.
- Konfigurowalne reguły wykrywania zagrożeń.
- Generowanie alertów bezpieczeństwa.
- Przeglądanie historii zdarzeń i alertów.
- Filtrowanie i wyszukiwanie danych.
- Prezentacja statystyk bezpieczeństwa.
- Graficzny interfejs użytkownika.

## Planowane technologie

- Java 27
- JavaFX
- Maven
- JUnit 5
- PlantUML
- Git i GitHub

## Docelowa struktura projektu

- `uml/` – diagramy projektowe PlantUML.
- `docs/` – dokumentacja techniczna.
- `src/main/java/` – kod źródłowy aplikacji.
- `src/main/resources/` – zasoby aplikacji.
- `src/test/java/` – testy jednostkowe.
- `sample-logs/` – przykładowe logi testowe.
- `AGENTS.md` – instrukcje dla agentów programistycznych.
- `pom.xml` – konfiguracja Maven.

## Organizacja pracy

Projekt rozwijany jest na gałęzi `mini-siem`.
Zmiany wprowadzane są poprzez osobne gałęzie zadaniowe
oraz Pull Requesty.

Każdy autor pracuje na swoim istniejącym forku repozytorium po2026.

Wszystkie zmiany związane z projektem znajdują się w katalogu
`projekt/`. Katalog `lab/` nie jest modyfikowany.

## Dokumentacja UML

Diagramy tworzone są tekstowo w PlantUML, w następującej kolejności:

1. Diagram przypadków użycia.
2. Diagramy sekwencji.
3. Diagram klas.
4. Diagram obiektów (opcjonalnie).

Diagramy są aktualizowane podczas rozwoju aplikacji.

## Uruchomienie

Instrukcja uruchomienia zostanie uzupełniona po przygotowaniu
konfiguracji Maven i pierwszej działającej wersji aplikacji.

## Status projektu

Etap planowania, dokumentacji i projektowania architektury.
