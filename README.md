# MobileProgramming_GeolocationApp

# Szukajmy się – System Dynamicznej Koordynacji i Zarządzania Zasobami w Terenie

![Szukajmy się - Ekosystem Terenowy](assets/prezentacja/kokpit_terenowy.png)

## O projekcie

**Szukajmy się** to innowacyjny system klasy **RITM (Real-Time Dynamic Resource & Incident Management)**, zaprojektowany z myślą o efektywnej orkiestracji ludzi, sprzętu oraz unikalnych kompetencji w zmiennych i nieprzewidywalnych warunkach terenowych.

Aplikacja rezygnuje z tradycyjnego podejścia, w którym użytkownik jest jedynie punktem GPS na mapie. W naszym systemie każdy uczestnik staje się **„Aktywnym Węzłem” (Node)** opisanym przez trzy dynamiczne warstwy danych:

![Trzy Filary Węzła](assets/prezentacja/wezel_profil.png)

1. **Lokalizacja (Gdzie jest?):** Śledzenie pozycji w czasie rzeczywistym z optymalizacją zużycia energii i analizą wektorów ruchu.
2. **Inwentarz (Co posiada?):** Płynne zarządzanie ekwipunkiem (np. apteczki, liny, narzędzia, defibrylatory) z możliwością transakcyjnego przekazywania przedmiotów w terenie za pomocą kodów QR/NFC.
3. **Kompetencje (Co potrafi?):** Mapa twardych i miękkich umiejętności (np. pierwsza pomoc, uprawnienia wysokościowe, znajomość języków obcych, survival).

---

## Kluczowe Funkcjonalności

### 1. Inteligentne Zadaniowanie Kontekstowe (Proximity & Skill Dispatcher)

W przypadku wystąpienia incydentu lub potrzeby, system automatycznie analizuje sytuację i dopasowuje optymalny zasób ludzki na podstawie odległości, posiadanych narzędzi oraz kwalifikacji. Potrafi generować mikro-zadania łączone (np. nakazanie osobie A przekazanie apteczki osobie B, która posiada umiejętności medyczne i znajduje się bliżej poszkodowanego).

### 2. Dynamiczny Punkt Spotkań (Dynamic Meeting Point)

Algorytm wyznaczający optymalne miejsce zbiórki nie na podstawie prostego środka geometrycznego, ale uwzględniający ukształtowanie terenu, stopień zmęczenia uczestników (integracja ze smartwatchami) oraz czas dotarcia.

### 3. Taktyczna Sieć Kratowa (Tactical Mesh Network)

W przypadku całkowitej utraty zasięgu GSM/Internetu w trudnym terenie, aplikacja automatycznie przełącza się w tryb offline, wykorzystując moduły Bluetooth Low Energy (BLE) oraz Wi-Fi Direct do budowania rozproszonej sieci p2p. Dane o pozycjach i zasobach krążą między urządzeniami skokowo.

![Interfejs Taktycznej Sieci Mesh](assets/ekrany_aplikacji/mesh_app_mockup.png)

---

## Stos Technologiczny (Sugerowany Tech Stack)

* **Aplikacja mobilna:** Java / Kotlin Multiplatform (wsparcie dla natywnych procesów lokalizacji w tle oraz BLE/NFC).
* **Backend:** Node.js / Go (komunikacja Real-Time przez WebSockets / MQTT).
* **Baza danych:** PostgreSQL + PostGIS (zaawansowane zapytania przestrzenne i obliczenia geoprzestrzenne


---

## 👥 Zespół Projektowy

* **Krzysztof** ([Krzysztof](https://github.com)) – Architektura systemu, orkiestracja zasobów w terenie, dokumentacja oraz makiety wizualne.
* **Kolega** ([ShadowXJaw724](https://github.com)) – Repozytorium bazowe, logistyka kodu, rozwój backendu i raportowanie.
