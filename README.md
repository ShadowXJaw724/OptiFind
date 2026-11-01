# Szukajmy się (OptiFind) - Aplikacja do koordynacji zespołu w terenie

Projekt mobilny tworzony w ramach pracy zespołowej. Aplikacja ma na celu ułatwienie komunikacji i zarządzania grupą osób w trudnych warunkach terenowych (np. akcje poszukiwawcze, wycieczki).

## 🚀 Zrealizowane funkcje (Branch: `mobile_project_krzysztof`)
- [x] **Architektura projektu**: Poprawne skonfigurowanie pakietów, zależności Gradle i struktury katalogów.
- [x] **Model danych**: Implementacja klas bazowych (`Participant`, `Role`, `Team`, `Command`).
- [x] **Ekran startowy**: Stworzenie głównego widoku (`MainActivity`) z informacją o statusie użytkownika.
- [x] **Weryfikacja Lidera (Biometria)**: Integracja z systemowym API `BiometricPrompt`. Lider zespołu może potwierdzić swoją tożsamość za pomocą odcisku palca.

## 🛠 W trakcie realizacji (Roadmap)
- [ ] **Baza danych**: Implementacja lokalnego repozytorium w pamięci (`InMemoryParticipantRepository`).
- [ ] **Zarządzanie zespołem**: Podłączenie `TeamManager` (tworzenie zespołu, przekazywanie dowodzenia).
- [ ] **Czujniki**: Odczyt GPS, poziomu baterii i siły sygnału.
- [ ] **Moduł komunikacji**: Wysyłanie poleceń (np. zbiórka) i punktów stałych na mapie.

## 💻 Jak uruchomić projekt
1. Sklonuj to repozytorium na swój komputer.
2. Otwórz Android Studio i wybierz **File -> Open**, wskazując folder projektu.
3. Poczekaj na zakończenie synchronizacji Gradle (w razie potrzeby kliknij "Sync Now").
4. Uruchom aplikację na wbudowanym emulatorze (np. Pixel 8) lub podłączonym telefonie z Androidem.

---
*Projekt rozwijany zespołowo. Wkład w ten branch obejmuje konfigurację środowiska, podłączenie biometrii oraz architekturę ekranu startowego.*