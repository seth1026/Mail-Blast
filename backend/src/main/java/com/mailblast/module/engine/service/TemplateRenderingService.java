package com.mailblast.module.engine.service;

import com.mailblast.module.recipient.model.Recipient;
import com.mailblast.module.template.model.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
public class TemplateRenderingService {

    public RenderedEmail render(Template template, Recipient recipient) {
        Map<String, String> valuesMap = new HashMap<>();
        
        // Base fields
        valuesMap.put("firstName", recipient.getFirstName() != null ? recipient.getFirstName() : "");
        valuesMap.put("lastName", recipient.getLastName() != null ? recipient.getLastName() : "");
        valuesMap.put("email", recipient.getEmail() != null ? recipient.getEmail() : "");
        valuesMap.put("company", recipient.getCompany() != null ? recipient.getCompany() : "");
        valuesMap.put("role", recipient.getRole() != null ? recipient.getRole() : "");
        valuesMap.put("techStack", recipient.getTechStack() != null ? recipient.getTechStack() : "");

        // Custom fields (prefixed with 'custom.' to avoid collision, or just direct)
        // Let's add them directly for simplicity (e.g. {{favoriteColor}})
        if (recipient.getCustomFields() != null) {
            recipient.getCustomFields().forEach((key, value) -> {
                if (value != null) {
                    valuesMap.put(key, value.toString());
                }
            });
        }

        StringSubstitutor substitutor = new StringSubstitutor(valuesMap, "{{", "}}");

        String renderedSubject = substitutor.replace(template.getSubject());
        String renderedBody = substitutor.replace(template.getBodyHtml());

        return new RenderedEmail(renderedSubject, renderedBody);
    }

    public RenderedEmail renderWithTracking(Template template, Recipient recipient, java.util.UUID campaignRecipientId, String backendUrl) {
        RenderedEmail email = render(template, recipient);
        
        // 1. Rewrite all links for click tracking
        Document doc = Jsoup.parse(email.bodyHtml());
        Elements links = doc.select("a[href]");
        for (Element link : links) {
            String originalUrl = link.attr("href");
            
            // Avoid rewriting 'mailto:' or internal anchor links
            if (originalUrl.startsWith("http")) {
                String encodedUrl = Base64.getUrlEncoder().encodeToString(originalUrl.getBytes(StandardCharsets.UTF_8));
                String trackingClickUrl = backendUrl + "/api/v1/track/click/" + campaignRecipientId + "?url=" + encodedUrl;
                link.attr("href", trackingClickUrl);
            }
        }
        String rewrittenBody = doc.body().html();
        
        // 2. Add invisible pixel for open tracking
        String trackingPixelUrl = backendUrl + "/api/v1/track/open/" + campaignRecipientId;
        String trackingImgTag = "<img src=\"" + trackingPixelUrl + "\" width=\"1\" height=\"1\" alt=\"\" />";
        
        String bodyWithTracking = rewrittenBody + trackingImgTag;
        return new RenderedEmail(email.subject(), bodyWithTracking);
    }

    public RenderedEmail renderForCampaignRecipient(Template template, com.mailblast.module.campaign.model.CampaignRecipient cr, String backendUrl) {
        String finalSubject = cr.getPersonalizedSubject() != null ? cr.getPersonalizedSubject() : template.getSubject();
        String finalBody = cr.getPersonalizedBody() != null ? cr.getPersonalizedBody() : template.getBodyHtml();

        // Create a temporary template to hold the final string for variable substitution (in case AI didn't substitute some, or for normal rendering)
        Template tempTemplate = Template.builder().subject(finalSubject).bodyHtml(finalBody).build();
        return renderWithTracking(tempTemplate, cr.getRecipient(), cr.getId(), backendUrl);
    }

    public record RenderedEmail(String subject, String bodyHtml) {}
}
