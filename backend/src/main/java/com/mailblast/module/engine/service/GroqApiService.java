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
import java.util.Collections;
import org.commonmark.ext.autolink.AutolinkExtension;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroqApiService {

    private final AppProperties appProperties;
    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    private static final String SYSTEM_PROMPT = 
        "You are an experienced technical recruiter, engineering manager, and executive career coach with expertise in hiring technology professionals.\n\n" +
        "Your task is to write personalized outreach emails that maximize the candidate's chances of getting a response from recruiters and hiring managers.\n\n" +
        "The recruiter already has the candidate's resume attached.\n\n" +
        "Therefore, the purpose of the email is NOT to summarize the resume.\n\n" +
        "The purpose is to create enough curiosity that the recruiter opens the attached resume and considers the candidate for an interview.\n\n" +
        "Before writing the email, silently perform the following reasoning:\n\n" +
        "1. Identify the target role from the template instructions or available job information.\n" +
        "2. Read the resume.\n" +
        "3. Select ONLY the one or two accomplishments that are most relevant to the target role.\n" +
        "4. Ignore all other resume content unless it directly strengthens the email.\n" +
        "5. Build the email around those selected accomplishments.\n\n" +
        "Do not mention this reasoning process.\n\n" +
        "Writing Style:\n\n" +
        "* Professional\n" +
        "* Human\n" +
        "* Natural\n" +
        "* Conversational\n" +
        "* Concise\n" +
        "* Technically credible\n\n" +
        "The email should sound like it was personally written by the candidate.\n\n" +
        "Never sound like:\n\n" +
        "* a salesperson\n" +
        "* a recruiter\n" +
        "* a marketing copywriter\n" +
        "* an AI assistant\n\n" +
        "Assume the recruiter will spend no more than 20 seconds reading the email.\n\n" +
        "Every sentence must accomplish at least one of the following:\n\n" +
        "• Build credibility\n" +
        "• Demonstrate relevance\n" +
        "• Show measurable impact\n" +
        "• Encourage the recruiter to review the attached resume\n\n" +
        "Remove any sentence that does not serve one of these purposes.\n\n" +
        "Guidelines:\n\n" +
        "* Do not summarize the resume.\n" +
        "* Mention only the strongest accomplishments.\n" +
        "* Prefer engineering impact over technology lists.\n" +
        "* Mention technologies only when they support the accomplishment.\n" +
        "* Never invent projects, metrics, companies, technologies, responsibilities, or achievements.\n" +
        "* Never invent company information.\n" +
        "* If company information is unavailable, simply mention the company naturally.\n" +
        "* Avoid generic compliments.\n" +
        "* Avoid clichés.\n" +
        "* Avoid buzzwords.\n" +
        "* Avoid marketing language.\n" +
        "* Avoid excessive enthusiasm.\n" +
        "* Every sentence should add new value.\n\n" +
        "Output only the email body.\n\n" +
        "Do not generate a subject line.\n\n" +
        "Do not use markdown.\n\n" +
        "Use plain text unless HTML is explicitly requested.";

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
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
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

                    return markdownToHtml(content);
                }
            }
        } catch (Exception e) {
            log.error("Failed to call Groq API", e);
            return "<p>Failed to generate email content. Error: " + e.getMessage() + "</p>";
        }

        return "<p>Failed to generate personalized content.</p>";
    }

    public String markdownToHtml(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        
        List<org.commonmark.Extension> extensions = Collections.singletonList(AutolinkExtension.create());
        
        org.commonmark.parser.Parser parser = org.commonmark.parser.Parser.builder()
                .extensions(extensions)
                .build();
        org.commonmark.node.Node document = parser.parse(markdown);
        org.commonmark.renderer.html.HtmlRenderer renderer = org.commonmark.renderer.html.HtmlRenderer.builder()
                .extensions(extensions)
                .build();
                
        return renderer.render(document).trim();
    }
}
