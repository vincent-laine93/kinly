package com.kinly.client.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * La seule classe du client qui parle à l'API Kinly.
 * Même principe que OpenRouteService dans GestTravaux, mais vers NOTRE API.
 */
public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final HttpClient http = HttpClient.newHttpClient();

    public String getHealth() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                // TODO 1 : remplace ___ par la route de ton HealthController
                .uri(URI.create(BASE_URL + "/api/health"))
                .GET()
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

        // TODO 2 : renvoie le "corps" de la réponse (le JSON) au lieu de null.
        // Indice : regarde comment tu lisais response dans OpenRouteService.geocodeAddress()
        return response.body();
    }
}
