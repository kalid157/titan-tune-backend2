@Service
@RequiredArgsConstructor
public class KaraokeService {

    private static final int MAX_ACTIVE = 2;
    private static final long MAX_SIZE_BYTES = 25L * 1024 * 1024; // 25 Mo
    private static final int MAX_DURATION_SECONDS = 60; //  1 minute maximum

    private static final Set<String> ALLOWED_MIME = Set.of(
            "audio/mpeg", "audio/mp4", "audio/aac", "audio/ogg", "audio/wav", "audio/x-m4a", "audio/webm"
    );

    private final KaraokeRecordingRepository repository;
    private final KaraokeStorageService storageService;

    // ══════════════════════════════════════════════════════════
    // CREATE
    // ══════════════════════════════════════════════════════════
    @Transactional
    public KaraokeRecordingDTO create(String userId, String titre, String songTrackingId,
                                      Integer durationSeconds, MultipartFile audio) {
        validateAudio(audio);
        validateDuration(durationSeconds); //  validation 60s

        if (titre == null || titre.isBlank()) {
            throw new BusinessException("Le titre du karaoké est obligatoire.");
        }

        LocalDateTime now = LocalDateTime.now();
        lazyPurge(userId, now);

        long active = repository
                .countByUserTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(userId, now);

        if (active >= MAX_ACTIVE) {
            throw new BusinessException(
                    "Limite atteinte : 2 audios karaoké actifs maximum. " +
                    "Renouvelez ou supprimez un enregistrement existant.");
        }

        String id = UUID.randomUUID().toString();
        String reference = storageService.store(id, userId, audio);

        KaraokeRecording rec = KaraokeRecording.builder()
                .trackingId(id)
                .userTrackingId(userId)
                .songTrackingId(songTrackingId)
                .titre(titre.trim())
                .mimeType(audio.getContentType())
                .durationSeconds(durationSeconds)
                .sizeBytes(audio.getSize())
                .audioData(readBytesSafely(audio))
                .audioUrl(reference.startsWith("db://") ? null : reference)
                .createdAt(now)
                .updatedAt(now)
                .expiresAt(now.plusMonths(3))
                .build();

        repository.save(rec);
        return toDto(rec, now);
    }

    // ══════════════════════════════════════════════════════════
    // RENEW
    // ══════════════════════════════════════════════════════════
    @Transactional
    public KaraokeRecordingDTO renew(String userId, String trackingId, String titre,
                                     Integer durationSeconds, MultipartFile audio) {
        validateAudio(audio);
        validateDuration(durationSeconds); //  validation 60s

        LocalDateTime now = LocalDateTime.now();
        KaraokeRecording rec = repository
                .findByTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(trackingId, now)
                .orElseThrow(() -> new ResourceNotFoundException("Karaoké introuvable ou expiré"));

        if (!rec.getUserTrackingId().equals(userId)) {
            throw new BusinessException("Vous n'êtes pas propriétaire de cet enregistrement.");
        }

        if (rec.getAudioUrl() != null) {
            try { storageService.delete(rec.getAudioUrl()); } catch (Exception ignored) {}
        }

        String reference = storageService.store(trackingId, userId, audio);

        rec.setTitre((titre == null || titre.isBlank()) ? rec.getTitre() : titre.trim());
        rec.setMimeType(audio.getContentType());
        rec.setDurationSeconds(durationSeconds);
        rec.setSizeBytes(audio.getSize());
        rec.setAudioData(readBytesSafely(audio));
        rec.setAudioUrl(reference.startsWith("db://") ? null : reference);
        rec.setUpdatedAt(now);
        rec.setExpiresAt(now.plusMonths(3));

        repository.save(rec);
        return toDto(rec, now);
    }

    // ══════════════════════════════════════════════════════════
    // VALIDATIONS
    // ══════════════════════════════════════════════════════════
    private void validateAudio(MultipartFile audio) {
        if (audio == null || audio.isEmpty()) {
            throw new BusinessException("Fichier audio manquant.");
        }
        if (audio.getSize() > MAX_SIZE_BYTES) {
            throw new BusinessException("Fichier trop volumineux (max 25 Mo).");
        }
        String ct = audio.getContentType();
        if (ct == null || !ALLOWED_MIME.contains(ct.toLowerCase())) {
            throw new BusinessException("Format audio non supporté : " + ct);
        }
    }

    // ⭐ Validation durée : max 60 secondes
    private void validateDuration(Integer durationSeconds) {
        if (durationSeconds != null && durationSeconds > MAX_DURATION_SECONDS) {
            throw new BusinessException(
                    "La durée maximale d'un karaoké est de 1 minute (60 secondes).");
        }
        if (durationSeconds != null && durationSeconds <= 0) {
            throw new BusinessException("Durée audio invalide.");
        }
    }
}