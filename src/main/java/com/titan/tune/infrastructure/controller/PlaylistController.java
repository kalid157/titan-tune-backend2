package com.titan.tune.infrastructure.controller;

import com.titan.tune.application.dto.playlist.AddSongRequest;
import com.titan.tune.application.dto.playlist.CreatePlaylistRequest;
import com.titan.tune.application.dto.playlist.PlaylistDTO;
import com.titan.tune.domain.model.Song;
import com.titan.tune.domain.service.PlaylistService;
import jakarta.servlet.http.HttpServletRequest; // ⭐ L'IMPORT MANQUANT EST ICI
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/playlist")
@RequiredArgsConstructor
public class PlaylistController {
    private final PlaylistService playlistService;

    // ═══════════════════════════════════════════════════════════════
    // --- LECTURE & CRÉATION ---
    // ═══════════════════════════════════════════════════════════════

    @GetMapping("/all")
    public ResponseEntity<List<PlaylistDTO>> getAll(HttpServletRequest request) {
        // Si tu as configuré Spring Security pour mettre l'ID dans les attributs de la requête
        // String currentUserId = (String) request.getAttribute("trackingId");
        // Sinon, on passe null pour l'instant pour ne pas bloquer
        String currentUserId = null; 
        
        return ResponseEntity.ok(playlistService.getAllPlaylists(currentUserId));
    }

    @PostMapping("/create/{clientId}")
    public ResponseEntity<PlaylistDTO> create(
            @PathVariable String clientId,
            @Valid @RequestBody CreatePlaylistRequest request) {
        return ResponseEntity.ok(playlistService.createPlaylist(clientId, request));
    }

    @PostMapping("/addSong")
    public ResponseEntity<Void> addSong(@Valid @RequestBody AddSongRequest request) {
        playlistService.addSong(request.playlistId(), request.songId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        playlistService.deletePlaylist(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistDTO> getPlaylistDetails(@PathVariable String id) {
        return ResponseEntity.ok(playlistService.getPlaylistById(id));
    }

    @GetMapping({"/{id}/songs", "/allSongForOne/{id}"})
    public ResponseEntity<List<Song>> getSongsByPlaylist(@PathVariable String id) {
        return ResponseEntity.ok(playlistService.getSongsByPlaylist(id));
    }
}