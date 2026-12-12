package com.titan.tune.domain.service;

import com.titan.tune.domain.model.Favorite;
import com.titan.tune.domain.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;

    @Transactional
    public void addFavorite(String clientId, String songId) {
        //  CORRECTION : On vérifie si le favori existe déjà
        boolean alreadyLiked = favoriteRepository
                .findByClientTrackingIdAndSongTrackingId(clientId, songId)
                .isPresent();

        // Si ça n'existe pas, on l'ajoute
        if (!alreadyLiked) {
            Favorite fav = Favorite.builder()
                    .trackingId(UUID.randomUUID().toString())
                    .clientTrackingId(clientId)
                    .songTrackingId(songId)
                    .build();
            favoriteRepository.save(fav);
        }
        // Si ça existe déjà, on ne fait rien (Idempotence). 
        // Cela évite les erreurs si l'utilisateur clique plusieurs fois vite.
    }

    @Transactional
    public void removeFavorite(String clientId, String songId) {
        // deleteBy... ne lèvera pas d'erreur si le favori n'existe pas.
        favoriteRepository.deleteByClientTrackingIdAndSongTrackingId(clientId, songId);
    }

    public List<String> getFavoriteSongIds(String clientId) {
        return favoriteRepository.findByClientTrackingId(clientId).stream()
                .map(Favorite::getSongTrackingId)
                .collect(Collectors.toList());
    }

    public long getSongLikeCount(String songId) {
        return favoriteRepository.countBySongTrackingId(songId);
    }
}