package com.example.szukajmysie.data.model;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== TEST SYSTEMU KOORDYNACJI 'SZUKAJMY SIĘ' ===\n");

        // 1. Tworzymy bazę dostępnych zasobów ludzkich w terenie (Węzłów)
        List<ActiveNode> wezlyWTerenie = new ArrayList<>();

        // Uczestnik 1: Janusz (Ma apteczkę, ale NIE MA uprawnień medycznych)
        List<Asset> eq1 = new ArrayList<>();
        eq1.add(new Asset("QR-001", "Apteczka Typu A", AssetCategory.MEDICAL, 1.5, true));
        List<Capability> cap1 = new ArrayList<>();
        cap1.add(new Capability(1, "Gotowanie polowe", CapabilityType.FIELD_EXPERT, true));
        
        wezlyWTerenie.add(new ActiveNode("Janusz (Blisko, ale brak skilla)", NodeRole.USER_PRIVATE, 
            new LocationState(50.062, 19.938, 220, 0, 0, System.currentTimeMillis()), eq1, cap1, 85));

        // Uczestnik 2: Anna (Jest lekarzem, ale MA ROZŁADOWANĄ BATERIĘ)
        List<Asset> eq2 = new ArrayList<>();
        eq2.add(new Asset("QR-002", "Zestaw Opatrunków", AssetCategory.MEDICAL, 0.8, true));
        List<Capability> cap2 = new ArrayList<>();
        cap2.add(new Capability(2, "Lekarz Chirurg", CapabilityType.MEDICAL_PROFESSIONAL, true));

        wezlyWTerenie.add(new ActiveNode("Anna (Lekarz, ale rozładowana bateria)", NodeRole.FIELD_AGENT, 
            new LocationState(50.061, 19.939, 215, 2, 120, System.currentTimeMillis()), eq2, cap2, 5));

        // Uczestnik 3: Marek (Spełnia WSZYSTKIE kryteria: Lekarz, ma sprzęt, sprawna bateria, choć jest ciut dalej)
        List<Asset> eq3 = new ArrayList<>();
        eq3.add(new Asset("QR-003", "Torba Ratownicza R1", AssetCategory.MEDICAL, 4.2, true));
        List<Capability> cap3 = new ArrayList<>();
        cap3.add(new Capability(3, "Ratownik Medyczny", CapabilityType.MEDICAL_PROFESSIONAL, true));

        wezlyWTerenie.add(new ActiveNode("Marek (Optymalny wybór)", NodeRole.FIELD_AGENT, 
            new LocationState(50.065, 19.942, 230, 5, 45, System.currentTimeMillis()), eq3, cap3, 90));


        // 2. SYMULACJA INCYDENTU MEDYCZNEGO W TERENIE
        double wypadekLat = 50.0613;
        double wypadekLon = 19.9383;

        System.out.println("🚨 ZGŁOSZENIE INCZDENTU: Wypadek w terenie!");
        System.out.println("Lokalizacja zdarzenia: " + wypadekLat + ", " + wypadekLon);
        System.out.println("Wymagania: Kompetencje medyczne + Sprzęt medyczny\n");

        // 3. URUCHOMIENIE SILNIKA DYSPOZYTORSKIEGO
        System.out.println("🔍 Algorytm uruchomiony. Szukanie optymalnego węzła...");
        ActiveNode wybranyUczestnik = EmergencyDispatcher.findOptimalNode(
            wezlyWTerenie, 
            wypadekLat, 
            wypadekLon, 
            CapabilityType.MEDICAL_PROFESSIONAL, 
            AssetCategory.MEDICAL
        );

        // 4. WYNIK DZIAŁANIA SYSTEMU
        if (wybranyUczestnik != null) {
            System.out.println("\n✅ SUKCES! System automatycznie przydzielił zadanie.");
            System.out.println("👉 Wybrany ratownik: " + wybranyUczestnik.getName());
            System.out.println("🔋 Poziom baterii: " + wybranyUczestnik.getBatteryLevel() + "%");
            System.out.println("📦 Posiadany sprzęt: " + wybranyUczestnik.getInventory().get(0).getName());
        } else {
            System.out.println("\n❌ ALARM: Brak odpowiednich osób w pobliżu spełniających kryteria!");
        }
    }
}
