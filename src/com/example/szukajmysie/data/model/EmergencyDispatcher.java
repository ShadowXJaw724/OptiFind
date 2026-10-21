package com.example.szukajmysie.data.model;

import java.util.List;
import java.util.ArrayList;

/**
 * Silnik dyspozytorski realizujący załozenia orkiestracji ad-hoc.
 * Odpowiada za wyszukiwanie optymalnego węzła w terenie.
 */
public class EmergencyDispatcher {

    /**
     * Główny algorytm dopasowania: Szuka najbliższej osoby, która posiada
     * WYMAGANĄ kompetencję oraz WYMAGANY sprzęt w inwentarzu i ma sprawną baterię.
     */
    public static ActiveNode findOptimalNode(
        List<ActiveNode> allNodes, 
        double emergencyLat, 
        double emergencyLon,
        CapabilityType requiredSkill,
        AssetCategory requiredAssetCategory
    ) {
        ActiveNode optimalNode = null;
        double minDistance = Double.MAX_VALUE;

        for (ActiveNode node : allNodes) {
            // 0. Bezpieczeństwo energetyczne: Odrzucamy urządzenia z padającą baterią (< 10%)
            if (node.getBatteryLevel() < 10) continue;

            // 1. FILTR KOMPETENCJI (Czy człowiek ma odpowiedni skill?)
            boolean hasSkill = false;
            for (Capability cap : node.getCapabilities()) {
                if (cap.getType() == requiredSkill) {
                    hasSkill = true;
                    break;
                }
            }

            // 2. FILTR INWENTARZA (Czy człowiek ma przy sobie sprawny sprzęt?)
            boolean hasAsset = false;
            for (Asset asset : node.getInventory()) {
                if (asset.getCategory() == requiredAssetCategory && asset.isAvailable()) {
                    hasAsset = true;
                    break;
                }
            }

            // Jeśli węzeł spełnia kryteria ludzkie i sprzętowe, liczymy odległość
            if (hasSkill && hasAsset && node.getLocationState() != null) {
                double nodeLat = node.getLocationState().getLatitude();
                double nodeLon = node.getLocationState().getLongitude();
                
                // Uproszczony wzór matematyczny na odległość w terenie (metryka euklidesowa)
                double distance = Math.hypot(nodeLat - emergencyLat, nodeLon - emergencyLon);

                // Wybieramy tego, kto jest najbliżej
                if (distance < minDistance) {
                    minDistance = distance;
                    optimalNode = node;
                }
            }
        }

        return optimalNode;
    }
}
