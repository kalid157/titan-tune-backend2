package com.titan.tune.application.dto.karaoke;

import java.time.LocalDateTime;

public record KaraokeRecordingDTO(
        String trackingId,
        String titre,
        String songTrackingId,
        String mimeType,
        Integer durationSeconds,
        Long sizeBytes,
        boolean expired,
        long daysRemaining,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {}