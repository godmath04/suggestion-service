package com.portalperiodistico.suggestion_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${google.gemini.api-key}")
    private String apiKey;
    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    public String getSuggestions(List<String> trends) {
        String url = GEMINI_URL + apiKey;

        // 1. Crear el Prompt
        String prompt = "Actúa como un editor de noticias en Ecuador. " +
                "Tengo estas tendencias actuales: " + String.join(", ", trends) + ". " +
                "Dame 3 sugerencias de artículos creativos para mi portal periodístico basados en ellas. " +
                "Devuélveme SOLO un arreglo JSON de strings con los títulos sugeridos, sin formato markdown ni explicaciones. Ejemplo: [\"Titulo 1\", \"Titulo 2\"]";

        // 2. Construir el cuerpo del JSON para Gemini
        // Estructura: { "contents": [{ "parts": [{ "text": "PROMPT" }] }] }
        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(part));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(content));

        // 3. Hacer la petición HTTP POST
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            // 4. Extraer el texto de la respuesta (navegando el JSON de vuelta)
            Map<String, Object> body = response.getBody();
            List<Map> candidates = (List<Map>) body.get("candidates");
            Map contentResponse = (Map) candidates.get(0).get("content");
            List<Map> parts = (List<Map>) contentResponse.get("parts");
            String text = (String) parts.get(0).get("text");

            return text; // Devuelve el JSON generado por la IA
        } catch (Exception e) {
            e.printStackTrace();
            return "[\"Error generando sugerencias con IA\"]";
        }
    }
}