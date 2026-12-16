package com.titan.tune.domain.repository;

import com.titan.tune.domain.model.KaraokeRecording;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface KaraokeRecordingRepository extends JpaRepository<KaraokeRecording, String> {

    long countByUserTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(
            String userTrackingId, LocalDateTime now);

    List<KaraokeRecording> findByUserTrackingIdAndExpiresAtAfterAndDeletedAtIsNullOrderByCreatedAtDesc(
            String userTrackingId, LocalDateTime now);

    Optional<KaraokeRecording> findByTrackingIdAndExpiresAtAfterAndDeletedAtIsNull(
            String trackingId, LocalDateTime now);

    List<KaraokeRecording> findByExpiresAtBeforeAndDeletedAtIsNull(LocalDateTime now);

    // ⭐ Purge paresseuse : supprime les binaires expirés au passage
    @Query("SELECT k FROM KaraokeRecording k WHERE k.userTrackingId = :userId " +
           "AND (k.expiresAt <= :now OR k.deletedAt IS NOT NULL)")
    List<KaraokeRecording> findPurgeableForUser(@Param("userId") String userId,
                                                @Param("now") LocalDateTime now);
}