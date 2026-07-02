package com.mailblast.module.engine.service;

import com.mailblast.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroqApiService {

    private final AppProperties appProperties;
    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    public String generatePersonalizedEmail(String prompt) {
        String apiKey = appProperties.getGroq().getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Groq API key is not configured. Falling back to simple prompt reflection.");
            return "<p>AI Generation skipped: Groq API key missing. Prompt was: " + prompt + "</p>";
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = Map.of(
                "model", "llama-3.1-8b-instant",
                "messages", List.of(
                        Map.of("role", "system", "content", "You are an expert sales and recruiting email copywriter. Generate the exact email body based on the instructions. Do not include subject lines, headers, or conclusions if they are not requested. Output plain text with Markdown formatting (using * for bullet points, ** for bold, etc). DO NOT output HTML tags."),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.7
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            Map<String, Object> response = restTemplate.postForObject(GROQ_API_URL, request, Map.class);
            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    String content = (String) message.get("content");
                    
                    // Clean up markdown code blocks if Groq accidentally added them
                    if (content.startsWith("```html")) {
                        content = content.substring(7);
                    }
                    if (content.startsWith("```")) {
                        content = content.substring(3);
                    }
                    if (content.endsWith("```")) {
                        content = content.substring(0, content.length() - 3);
                    }
                    
                    content = content.trim();

                    // Convert Markdown to HTML
                    org.commonmark.parser.Parser parser = org.commonmark.parser.Parser.builder().build();
                    org.commonmark.node.Node document = parser.parse(content);
                    org.commonmark.renderer.html.HtmlRenderer renderer = org.commonmark.renderer.html.HtmlRenderer.builder().build();
                    String htmlContent = renderer.render(document);

                    return htmlContent.trim();
                }
            }
        } catch (Exception e) {
            log.error("Failed to call Groq API", e);
            return "<p>Failed to generate email content. Error: " + e.getMessage() + "</p>";
        }

        return "<p>Failed to generate personalized content.</p>";
    }
}
