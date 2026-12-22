@Entity
@Table(name = "song_ecouter")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SongEcouter {
    @Id
    private String trackingId;

    @Column(name = "user_tracking_id", nullable = false)
    private String userTrackingId;

    @Column(name = "song_tracking_id", nullable = false)
    private String songTrackingId;

    @Column(name = "listened_at", nullable = false)
    private LocalDateTime listenedAt;

    // Géolocalisation (nullable : dépend de la permission)
    private String city;
    private String country;
    @Column(name = "country_code", length = 8)
    private String countryCode;

    @PrePersist
    void prePersist() {
        if (listenedAt == null) listenedAt = LocalDateTime.now();
    }
}