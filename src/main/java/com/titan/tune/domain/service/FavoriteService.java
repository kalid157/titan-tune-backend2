package com.titan.tune.domain.service;

import com.titan.tune.domain.model.Favorite;
import com.titan.tune.domain.model.LikeEvent;
import com.titan.tune.domain.repository.FavoriteRepository;
import com.titan.tune.domain.repository.LikeEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final LikeEventRepository likeEventRepository;

    // ══════════════════════════════════════════════════════════
    // LIKE : +1 à CHAQUE CLIC + favorite créé au 1er clic
    // ══════════════════════════════════════════════════════════
    @Transactional
    public void addFavorite(String clientId, String songId) {
        // 1. ⭐ TOUJOURS : enregistre un nouvel événement (incrémente le compteur)
        LikeEvent event = LikeEvent.builder()
                .trackingId(UUID.randomUUID().toString())
                .clientTrackingId(clientId)
                .songTrackingId(songId)
                .build();
        likeEventRepository.save(event);

        // 2. ⭐ IDEMPOTENT : crée le favori seulement s'il n'existe pas déjà
        boolean alreadyFavorited = favoriteRepository
                .findByClientTrackingIdAndSongTrackingId(clientId, songId)
                .isPresent();

        if (!alreadyFavorited) {
            Favorite fav = Favorite.builder()
                    .trackingId(UUID.randomUUID().toString())
                    .clientTrackingId(clientId)
                    .songTrackingId(songId)
                    .build();
            favoriteRepository.save(fav);
        }
    }

    // ══════════════════════════════════════════════════════════
    // UNLIKE : retire le favori + retire 1 événement (le plus récent)
    // ══════════════════════════════════════════════════════════
    @Transactional
    public void removeFavorite(String clientId, String songId) {
        // 1. Retire le favori (s'il existe)
        favoriteRepository.deleteByClientTrackingIdAndSongTrackingId(clientId, songId);

        // 2. ⭐ Décrémente le compteur : supprime le like event le plus récent
        List<LikeEvent> latest = likeEventRepository
                .findLatestByUserAndSong(clientId, songId, PageRequest.of(0, 1));
        if (!latest.isEmpty()) {
            likeEventRepository.delete(latest.get(0));
        }
    }

    // ══════════════════════════════════════════════════════════
    // LISTE DES FAVORIS (inchangé)
    // ══════════════════════════════════════════════════════════
    public List<String> getFavoriteSongIds(String clientId) {
        return favoriteRepository.findByClientTrackingId(clientId).stream()
                .map(Favorite::getSongTrackingId)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════
    // COMPTEUR GLOBAL (basé sur like_events)
    // ══════════════════════════════════════════════════════════
    public long getSongLikeCount(String songId) {
        return likeEventRepository.countBySongTrackingId(songId);
    }
}