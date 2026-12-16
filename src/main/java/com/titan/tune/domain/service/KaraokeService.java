package com.titan.tune.domain.service;

import com.titan.tune.application.dto.karaoke.KaraokeRecordingDTO;
import com.titan.tune.common.exception.BusinessException;
import com.titan.tune.common.exception.ResourceNotFoundException;
import com.titan.tune.domain.model.KaraokeRecording;
import com.titan.tune.domain.repository.KaraokeRecordingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KaraokeService {

    private static final int MAX_ACTIVE = 2;
    private static final long MAX_SIZE_BYTES = 25L * 1024 * 1024;
    private static final int MAX_DURATION_SECONDS = 60; // 1 minute max

    private static final Set<String> ALLOWED_MIME = Set.of(
            "audio/mpeg", "audio/mp4", "audio/aac",
            "audio/ogg", "audio/wav", "audio/x-m4a", "audio/webm"
    );

    private final KaraokeRecordingRepository repository;
    private final KaraokeStorageService storageService;

    @Transactional
    public List<KaraokeRecordingDTO> listActive(String userId) {
        LocalDateTime now = LocalDateTime.now();
        lazyPurge(userId, now);

        return repository
                .findByUserTrackingIdAndExpiresAtAfterAndDeletedAtIsNullOrderByCreatedAtDesc(userId, now)
                .stream()
                .map(r -> toDto(r, now))
                .toList();
    }

    @Transactional
    public long countActive(String userId) {
        LocalDateTime now = LocalDateTime.now();
        lazyPurge(userId, now);
        return repository.countByUserTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(userId, now);
    }

    @Transactional
    public KaraokeRecordingDTO create(String userId, String titre, String songTrackingId,
                                      Integer durationSeconds, MultipartFile audio) {
        validateAudio(audio);
        validateDuration(durationSeconds);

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

    @Transactional
    public KaraokeRecordingDTO renew(String userId, String trackingId, String titre,
                                     Integer durationSeconds, MultipartFile audio) {
        validateAudio(audio);
        validateDuration(durationSeconds);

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

    @Transactional
    public void delete(String userId, String trackingId) {
        LocalDateTime now = LocalDateTime.now();
        KaraokeRecording rec = repository
                .findByTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(trackingId, now)
                .orElseThrow(() -> new ResourceNotFoundException("Karaoké introuvable"));

        if (!rec.getUserTrackingId().equals(userId)) {
            throw new BusinessException("Vous n'êtes pas propriétaire de cet enregistrement.");
        }

        if (rec.getAudioUrl() != null) {
            try { storageService.delete(rec.getAudioUrl()); } catch (Exception ignored) {}
        }

        rec.setDeletedAt(now);
        rec.setAudioData(null);
        repository.save(rec);
    }

    @Transactional(readOnly = true)
    public KaraokeRecording getActiveForStreaming(String userId, String trackingId) {
        LocalDateTime now = LocalDateTime.now();
        KaraokeRecording rec = repository
                .findByTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(trackingId, now)
                .orElseThrow(() -> new ResourceNotFoundException("Karaoké introuvable ou expiré"));

        if (!rec.getUserTrackingId().equals(userId)) {
            throw new BusinessException("Accès refusé à cet audio.");
        }
        return rec;
    }

    @Transactional
    public int purgeExpiredGlobally() {
        LocalDateTime now = LocalDateTime.now();
        List<KaraokeRecording> expired =
                repository.findByExpiresAtBeforeAndDeletedAtIsNull(now);

        for (KaraokeRecording rec : expired) {
            if (rec.getAudioUrl() != null) {
                try { storageService.delete(rec.getAudioUrl()); } catch (Exception ignored) {}
            }
            rec.setAudioData(null);
            rec.setDeletedAt(now);
        }
        repository.saveAll(expired);
        return expired.size();
    }

    private void lazyPurge(String userId, LocalDateTime now) {
        List<KaraokeRecording> purgeable = repository.findPurgeableForUser(userId, now);
        if (purgeable.isEmpty()) return;

        for (KaraokeRecording rec : purgeable) {
            if (rec.getDeletedAt() == null) {
                rec.setDeletedAt(now);
                rec.setAudioData(null);
            }
        }
        repository.saveAll(purgeable);
    }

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

    private void validateDuration(Integer durationSeconds) {
        if (durationSeconds != null && durationSeconds > MAX_DURATION_SECONDS) {
            throw new BusinessException(
                    "La durée maximale d'un karaoké est de 1 minute (60 secondes).");
        }
        if (durationSeconds != null && durationSeconds <= 0) {
            throw new BusinessException("Durée audio invalide.");
        }
    }

    private byte[] readBytesSafely(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BusinessException("Impossible de lire le fichier audio.");
        }
    }

    private KaraokeRecordingDTO toDto(KaraokeRecording r, LocalDateTime now) {
        boolean expired = !r.getExpiresAt().isAfter(now);
        long daysRemaining = expired ? 0 : Duration.between(now, r.getExpiresAt()).toDays();
        return new KaraokeRecordingDTO(
                r.getTrackingId(),
                r.getTitre(),
                r.getSongTrackingId(),
                r.getMimeType(),
                r.getDurationSeconds(),
                r.getSizeBytes(),
                expired,
                daysRemaining,
                r.getCreatedAt(),
                r.getExpiresAt()
        );
    }
}