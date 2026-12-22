package com.titan.tune.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "like_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LikeEvent {

    @Id
    @Column(name = "tracking_id")
    private String trackingId;

    @Column(name = "client_tracking_id", nullable = false)
    private String clientTrackingId;

    @Column(name = "song_tracking_id", nullable = false)
    private String songTrackingId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}