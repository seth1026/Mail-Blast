package com.mailblast.module.engine;

import com.mailblast.module.campaign.CampaignRecipientRepository;
import com.mailblast.module.campaign.model.CampaignRecipient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/track")
@RequiredArgsConstructor
@Slf4j
public class TrackingController {

    private final CampaignRecipientRepository campaignRecipientRepository;

    // 1x1 transparent GIF byte array
    private static final byte[] PIXEL_BYTES = new byte[]{
            0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00, 0x01, 0x00,
            (byte) 0x80, 0x00, 0x00, 0x00, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF,
            (byte) 0xFF, 0x21, (byte) 0xF9, 0x04, 0x01, 0x00, 0x00, 0x00, 0x00,
            0x2C, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x02,
            0x02, 0x44, 0x01, 0x00, 0x3B
    };

    @GetMapping("/open/{campaignRecipientId}")
    public ResponseEntity<byte[]> trackOpen(@PathVariable UUID campaignRecipientId) {
        log.info("Email opened for CampaignRecipient: {}", campaignRecipientId);

        Optional<CampaignRecipient> crOpt = campaignRecipientRepository.findById(campaignRecipientId);
        
        if (crOpt.isPresent()) {
            CampaignRecipient cr = crOpt.get();
            
            // Always increment open count
            cr.setOpenCount(cr.getOpenCount() + 1);
            
            if (cr.getOpenedAt() == null) {
                cr.setOpenedAt(OffsetDateTime.now());
            }

            if ("SENT".equals(cr.getStatus())) {
                cr.setStatus("OPENED");
            }
            
            campaignRecipientRepository.save(cr);
            log.info("Email opened for CampaignRecipient: {}, Total Opens: {}", campaignRecipientId, cr.getOpenCount());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_GIF);
        headers.setCacheControl("no-cache, no-store, must-revalidate");
        headers.setPragma("no-cache");
        headers.setExpires(0);

        return new ResponseEntity<>(PIXEL_BYTES, headers, HttpStatus.OK);
    }

    @GetMapping("/click/{campaignRecipientId}")
    public ResponseEntity<Void> trackClick(@PathVariable UUID campaignRecipientId, @org.springframework.web.bind.annotation.RequestParam("url") String encodedUrl) {
        log.info("Link clicked for CampaignRecipient: {}", campaignRecipientId);

        Optional<CampaignRecipient> crOpt = campaignRecipientRepository.findById(campaignRecipientId);
        
        if (crOpt.isPresent()) {
            CampaignRecipient cr = crOpt.get();
            
            // Increment open count as click implies open
            cr.setOpenCount(cr.getOpenCount() + 1);
            
            if (cr.getOpenedAt() == null) {
                cr.setOpenedAt(OffsetDateTime.now());
            }

            if ("SENT".equals(cr.getStatus())) {
                cr.setStatus("OPENED");
            }
            
            campaignRecipientRepository.save(cr);
            log.info("Email clicked for CampaignRecipient: {}", campaignRecipientId);
        }

        String decodedUrl = "";
        try {
            decodedUrl = new String(java.util.Base64.getUrlDecoder().decode(encodedUrl), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to decode tracking URL", e);
            decodedUrl = "http://localhost:5173"; // fallback
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, decodedUrl)
                .build();
    }
}
