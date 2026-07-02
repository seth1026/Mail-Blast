package com.mailblast.module.campaign.model;

import com.mailblast.module.recipient.model.Recipient;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "campaign_recipients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CampaignRecipient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "message_id", length = 255)
    private String messageId;

    @Column(name = "thread_id", length = 255)
    private String threadId;

    @Column(name = "sent_at")
    private OffsetDateTime sentAt;

    @Column(name = "opened_at")
    private OffsetDateTime openedAt;

    @Column(name = "open_count", nullable = false)
    @Builder.Default
    private int openCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private boolean replied = false;

    @Column(name = "replied_at")
    private OffsetDateTime repliedAt;

    @Column(name = "bounce_reason", columnDefinition = "TEXT")
    private String bounceReason;

    @Column(name = "personalized_subject", length = 500)
    private String personalizedSubject;

    @Column(name = "personalized_body", columnDefinition = "TEXT")
    private String personalizedBody;

    @Column(name = "scheduled_for")
    private OffsetDateTime scheduledFor;

    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private int retryCount = 0;

    @Column(name = "reply_body", columnDefinition = "TEXT")
    private String replyBody;
}
