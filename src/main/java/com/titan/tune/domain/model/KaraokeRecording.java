package com.titan.tune.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "karaoke_recordings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KaraokeRecording {

    @Id
    @Column(name = "tracking_id")
    private String trackingId;

    @Column(name = "user_tracking_id", nullable = false)
    private String userTrackingId;

    @Column(name = "song_tracking_id")
    private String songTrackingId;

    @Column(nullable = false)
    private String titre;

    @Column(name = "mime_type", nullable = false)
    private String mimeType;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "audio_data", columnDefinition = "bytea")
    private byte[] audioData;

    @Column(name = "audio_url", length = 1024)
    private String audioUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    void prePersist() {
        final LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (expiresAt == null) expiresAt = createdAt.plusMonths(3);
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}