package com.titan.tune.infrastructure.controller;

import com.titan.tune.domain.service.FavoriteService;
import com.titan.tune.domain.service.SongEcouterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {
    
    private final FavoriteService favoriteService;
    private final SongEcouterService songEcouterService; //  Injection ajoutée

    // Nombre de likes d'une chanson (déjà existant)
    @GetMapping("/nbrLikeForOneSong/{songTrackingId}")
    public ResponseEntity<Long> getSongLikeCount(@PathVariable String songTrackingId) {
        return ResponseEntity.ok(favoriteService.getSongLikeCount(songTrackingId));
    }

    //  NOUVEL ENDPOINT : Nombre total d'écoutes d'une chanson
    @GetMapping("/nbrTotalEcoute/{trackingIdSong}")
    public ResponseEntity<Long> getTotalEcoute(@PathVariable String trackingIdSong) {
        return ResponseEntity.ok(songEcouterService.getTotalEcoute(trackingIdSong));
    }

    @GetMapping("/totalEcouteAll")
    public ResponseEntity<Long> getGlobalTotalEcoute() {
        return ResponseEntity.ok(songEcouterService.getGlobalTotalEcoute());
    }
}