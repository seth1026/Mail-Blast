package com.mailblast.module.engine.service;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.mailblast.common.exception.BusinessException;
import com.mailblast.common.utils.EncryptionUtils;
import com.mailblast.config.AppProperties;
import com.mailblast.module.auth.model.OAuthToken;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Properties;

@Service
@RequiredArgsConstructor
@Slf4j
public class GmailApiService {

    private final AppProperties appProperties;
    private final EncryptionUtils encryptionUtils;

    private NetHttpTransport httpTransport;
    private final GsonFactory jsonFactory = GsonFactory.getDefaultInstance();

    public record GmailResponse(String messageId, String threadId) {}

    public GmailResponse sendEmail(OAuthToken token, String recipientEmail, String subject, String bodyHtml) {
        try {
            Gmail service = getGmailService(token);
            MimeMessage mimeMessage = createEmail(recipientEmail, token.getGmailEmail(), subject, bodyHtml);
            Message message = createMessageWithEmail(mimeMessage);
            
            message = service.users().messages().send("me", message).execute();
            
            log.info("Email sent successfully to {}, Message ID: {}, Thread ID: {}", recipientEmail, message.getId(), message.getThreadId());
            return new GmailResponse(message.getId(), message.getThreadId());
        } catch (Exception e) {
            log.error("Failed to send email to {}", recipientEmail, e);
            throw new RuntimeException("Failed to send email via Gmail API", e);
        }
    }

    private Gmail getGmailService(OAuthToken token) throws GeneralSecurityException, IOException {
        if (httpTransport == null) {
            httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        }

        String encryptionKey = appProperties.getEncryption().getKey();
        String accessToken = encryptionKey != null && token.getAccessTokenEnc() != null ? encryptionUtils.decrypt(token.getAccessTokenEnc(), encryptionKey) : null;
        String refreshToken = encryptionKey != null && token.getRefreshTokenEnc() != null ? encryptionUtils.decrypt(token.getRefreshTokenEnc(), encryptionKey) : null;

        Credential credential = new GoogleCredential.Builder()
                .setTransport(httpTransport)
                .setJsonFactory(jsonFactory)
                .setClientSecrets(appProperties.getGmail().getClientId(), appProperties.getGmail().getClientSecret())
                .build()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken);

        return new Gmail.Builder(httpTransport, jsonFactory, credential)
                .setApplicationName("Mail-Blast")
                .build();
    }

    public int syncReplies(OAuthToken token, com.mailblast.module.campaign.CampaignRecipientRepository repo) {
        try {
            Gmail service = getGmailService(token);
            com.google.api.services.gmail.model.ListMessagesResponse response = service.users().messages()
                    .list("me")
                    .setQ("in:inbox newer_than:1d")
                    .execute();

            if (response.getMessages() == null || response.getMessages().isEmpty()) {
                return 0;
            }

            int syncedCount = 0;
            for (Message msgRef : response.getMessages()) {
                Message fullMsg = service.users().messages().get("me", msgRef.getId()).setFormat("full").execute();
                
                // Get thread ID from message
                String threadId = fullMsg.getThreadId();

                if (threadId != null) {
                    java.util.Optional<com.mailblast.module.campaign.model.CampaignRecipient> crOpt = repo.findByThreadId(threadId);
                    if (crOpt.isPresent()) {
                        com.mailblast.module.campaign.model.CampaignRecipient cr = crOpt.get();
                        if (!cr.isReplied()) {
                            cr.setReplied(true);
                            cr.setRepliedAt(java.time.OffsetDateTime.now());
                            
                            // Extract reply body
                            String replyBody = extractMessageBody(fullMsg.getPayload());
                            if (replyBody != null) {
                                cr.setReplyBody(replyBody.length() > 5000 ? replyBody.substring(0, 5000) : replyBody);
                            }
                            
                            repo.save(cr);
                            syncedCount++;
                        }
                    }
                }
            }
            return syncedCount;
        } catch (Exception e) {
            log.error("Failed to sync replies for token {}", token.getId(), e);
            return 0;
        }
    }

    private MimeMessage createEmail(String toEmailAddress, String fromEmailAddress, String subject, String bodyText) throws MessagingException {
        Properties props = new Properties();
        Session session = Session.getDefaultInstance(props, null);

        MimeMessage email = new MimeMessage(session);
        email.setFrom(new InternetAddress(fromEmailAddress));
        email.addRecipient(jakarta.mail.Message.RecipientType.TO, new InternetAddress(toEmailAddress));
        email.setSubject(subject);
        email.setContent(bodyText, "text/html; charset=utf-8");

        return email;
    }

    private Message createMessageWithEmail(MimeMessage emailContent) throws MessagingException, IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        emailContent.writeTo(buffer);
        byte[] bytes = buffer.toByteArray();
        String encodedEmail = java.util.Base64.getUrlEncoder().encodeToString(bytes);
        Message message = new Message();
        message.setRaw(encodedEmail);
        return message;
    }

    private String extractMessageBody(com.google.api.services.gmail.model.MessagePart payload) {
        if (payload == null) return null;
        
        if (payload.getMimeType() != null && payload.getMimeType().startsWith("text/plain") && payload.getBody() != null && payload.getBody().getData() != null) {
            return new String(java.util.Base64.getUrlDecoder().decode(payload.getBody().getData()), java.nio.charset.StandardCharsets.UTF_8);
        }

        if (payload.getParts() != null) {
            for (com.google.api.services.gmail.model.MessagePart part : payload.getParts()) {
                String body = extractMessageBody(part);
                if (body != null) {
                    return body;
                }
            }
        }
        
        // Fallback for HTML only emails
        if (payload.getMimeType() != null && payload.getMimeType().startsWith("text/html") && payload.getBody() != null && payload.getBody().getData() != null) {
            return new String(java.util.Base64.getUrlDecoder().decode(payload.getBody().getData()), java.nio.charset.StandardCharsets.UTF_8);
        }

        return null;
    }
}
