package com.titan.tune.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "songs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Song {

    @Id
    @Column(name = "tracking_id")
    private String trackingId;

    private String titre;

    private String audio;

    private String artiste;

    @Column(name = "artiste_tracking_id")
    private String artisteTrackingId;

    @Column(name = "album_tracking_id")
    private String albumTrackingId;

    @Column(name = "categorie_tracking_id")
    private String categorieTrackingId;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "is_vip")
    private Boolean isVip;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (isVip == null) isVip = false;
    }
}