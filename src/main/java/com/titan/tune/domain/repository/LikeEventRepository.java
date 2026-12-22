package com.titan.tune.domain.repository;

import com.titan.tune.domain.model.LikeEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LikeEventRepository extends JpaRepository<LikeEvent, String> {

    long countBySongTrackingId(String songTrackingId);

    @Query("""
        SELECT e FROM LikeEvent e
        WHERE e.clientTrackingId = :clientId
          AND e.songTrackingId = :songId
        ORDER BY e.createdAt DESC
    """)
    List<LikeEvent> findLatestByUserAndSong(
            @Param("clientId") String clientId,
            @Param("songId") String songId,
            Pageable pageable);
}