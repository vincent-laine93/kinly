package com.kinly.api.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController      // 1. "cette classe est un contrôleur qui renvoie des données (JSON)"
public class HealthController {

    // 2. l'objet renvoyé : un record = une petite classe de données en une ligne
    record HealthResponse(String status, String message) {}

    @GetMapping("/api/health")               // 3. l'équivalent de #[Route(..., methods: ['GET'])]
    public HealthResponse health() {
        return new HealthResponse("UP", "API kinly connectée");   // 4. les deux valeurs
    }
}