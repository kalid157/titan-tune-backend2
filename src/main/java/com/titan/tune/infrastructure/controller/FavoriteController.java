package com.titan.tune.infrastructure.controller;

import com.titan.tune.application.dto.favorite.FavoriteRequest;
import com.titan.tune.domain.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/favoris")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    // ══════════════════════════════════════════════════════════
    // POST /favoris — Ajouter un favori (body JSON — conservé)
    // ══════════════════════════════════════════════════════════
    @PostMapping
    public ResponseEntity<Void> addFavorite(@Valid @RequestBody FavoriteRequest request) {
        favoriteService.addFavorite(request.clientId(), request.songId());
        return ResponseEntity.ok().build();
    }

    // ══════════════════════════════════════════════════════════
    // ⭐ DELETE /favoris?clientId=...&songId=...
    //    → body strippé par Cloudflare/Render → on passe par query params
    // ══════════════════════════════════════════════════════════
    @DeleteMapping
    public ResponseEntity<Void> removeFavoriteQuery(
            @RequestParam("clientId") String clientId,
            @RequestParam("songId") String songId) {
        favoriteService.removeFavorite(clientId, songId);
        return ResponseEntity.noContent().build();
    }

    // ══════════════════════════════════════════════════════════
    // ⭐ DELETE /favoris/{clientId}/{songId}
    //    → variante REST encore plus propre (recommandée à terme)
    // ══════════════════════════════════════════════════════════
    @DeleteMapping("/{clientId}/{songId}")
    public ResponseEntity<Void> removeFavoritePath(
            @PathVariable String clientId,
            @PathVariable String songId) {
        favoriteService.removeFavorite(clientId, songId);
        return ResponseEntity.noContent().build();
    }

    // ══════════════════════════════════════════════════════════
    // GET /favoris/{clientId} — Liste des IDs de chansons aimées
    // ══════════════════════════════════════════════════════════
    @GetMapping("/{clientId}")
    public ResponseEntity<List<String>> getFavorites(@PathVariable String clientId) {
        return ResponseEntity.ok(favoriteService.getFavoriteSongIds(clientId));
    }

    // ══════════════════════════════════════════════════════════
    // GET /favoris/stats/nbrLikeForOneSong/{songId} — Compteur global
    // ══════════════════════════════════════════════════════════
    @GetMapping("/stats/nbrLikeForOneSong/{songId}")
    public ResponseEntity<Long> getLikeCount(@PathVariable String songId) {
        return ResponseEntity.ok(favoriteService.getSongLikeCount(songId));
    }
}