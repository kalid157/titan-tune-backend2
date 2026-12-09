package com.titan.tune.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "home_config")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class HomeConfig {
    @Id
    @Builder.Default
    private Integer id = 1; // Toujours 1, car il n'y a qu'une seule config globale

    private String backgroundImageUrl;
    private String featuredTitle;
    private String featuredSubtitle;
    private String featuredArtist;
    private String featuredImageUrl;
    
    private LocalDateTime updatedAt;

    @PreUpdate
    @PrePersist
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}