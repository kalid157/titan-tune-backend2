package com.titan.tune.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "song_ecouter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongEcouter {

    @Id
    @Column(name = "tracking_id")
    private String trackingId;

    @Column(name = "user_tracking_id", nullable = false)
    private String userTrackingId;

    @Column(name = "song_tracking_id", nullable = false)
    private String songTrackingId;

    @Column(name = "listened_at", nullable = false)
    private LocalDateTime listenedAt;

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    @Column(name = "country_code", length = 8)
    private String countryCode;

    @PrePersist
    void prePersist() {
        if (listenedAt == null) {
            listenedAt = LocalDateTime.now();
        }
    }
}
//newchange