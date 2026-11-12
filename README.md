![OptiFine Logo](https://i.ibb.co/C3RLmCbD/Opti-Fine-Logo.png)

# OptiFine — Aplikacja do śledzenia oparta na GPS

OptiFind to aplikacja wykorzystująca technologię GPS, oparta na koncepcji systemu klasy **RITM (Real-Time Dynamic Resource & Incident Management)**. Jej głównym założeniem jest zapewnienie zespołom ratunkowym oraz grupom działającym na obszarach oddalonych od infrastruktury komunikacyjnej możliwości sprawnej komunikacji i koordynacji działań. System ma wykorzystywać lokalizację GPS oraz technologie komunikacyjne niezależne od tradycyjnego dostępu do sieci komórkowej i Internetu.

## Główne założenia OptiFind

Aplikacja ma umożliwiać zarówno pojedynczym użytkownikom, jak i całym zespołom komunikację z innymi uczestnikami, na przykład w sytuacjach awaryjnych lub podczas codziennych działań, bez konieczności korzystania z bezpośredniego połączenia internetowego.

Użytkownicy będą mogli określić swoją rolę w systemie oraz uzupełnić informacje o sobie, takie jak posiadane umiejętności czy dostępne wyposażenie. Dane te będą wykorzystywane do organizowania współpracy pomiędzy uczestnikami. Aplikacja ma również umożliwiać nawiązywanie kontaktu z innymi użytkownikami oraz udostępnianie im swojej lokalizacji w różnych sytuacjach.

## Kluczowe funkcjonalności

### 1. Inteligentne przydzielanie zadań (Proximity & Skill Dispatcher)

System ma umożliwiać przydzielanie zadań na podstawie lokalizacji uczestników, ich umiejętności oraz dostępnego wyposażenia. Przykładowo, osoba posiadająca apteczkę mogłaby zostać poproszona o przekazanie jej uczestnikowi z kwalifikacjami medycznymi znajdującemu się bliżej poszkodowanego.

### 2. Dynamiczny punkt zbiórki (Dynamic Meeting Point)

Mechanizm wyznaczania optymalnego miejsca zbiórki, uwzględniający nie tylko położenie uczestników, ale również dostępność tras, ukształtowanie terenu i szacowany czas dotarcia. W przyszłości możliwa jest również integracja z urządzeniami typu smartwatch.

### 3. Komunikacja w sieci kratowej (Tactical Mesh Network)

Możliwość wymiany danych pomiędzy urządzeniami bez dostępu do Internetu lub sieci komórkowej. Planowane jest wykorzystanie technologii Bluetooth Low Energy (BLE) oraz Wi-Fi Direct, umożliwiających bezpośrednią komunikację i przekazywanie informacji pomiędzy uczestnikami sieci.

## Proponowany stos technologiczny

- **Aplikacja mobilna:** Java / Kotlin, z możliwością wykorzystania Kotlin Multiplatform.
- **Backend:** Node.js lub Go – obsługa komunikacji i synchronizacji danych.
- **Komunikacja:** WebSockets / MQTT – wymiana danych w czasie rzeczywistym.
- **Baza danych:** PostgreSQL + PostGIS – przechowywanie danych i wykonywanie operacji geoprzestrzennych.
