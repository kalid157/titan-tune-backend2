package com.titan.tune.infrastructure.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.titan.tune.application.dto.playlist.AddSongRequest;
import com.titan.tune.application.dto.playlist.CreatePlaylistRequest;
import com.titan.tune.application.dto.playlist.PlaylistDTO;
import com.titan.tune.domain.model.Song;
import com.titan.tune.domain.model.User;
import com.titan.tune.domain.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/playlist")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * ⭐ Extraction fiable de l'utilisateur :
     * 1) SecurityContext (principal User)
     * 2) Fallback : décodage manuel du JWT dans le header Authorization
     */
    private String resolveUserId(String authorizationHeader) {
        // 1) SecurityContext
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                Object principal = auth.getPrincipal();
                if (principal instanceof User user) {
                    return user.getTrackingId();
                }
                String name = auth.getName();
                if (name != null && !name.isBlank() && !"anonymousUser".equals(name)) {
                    return name;
                }
            }
        } catch (Exception ignored) {}

        // 2) Fallback JWT
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            try {
                String token = authorizationHeader.substring(7).trim();
                String[] parts = token.split("\\.");
                if (parts.length >= 2) {
                    String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
                    JsonNode node = objectMapper.readTree(payload);

                    if (node.has("trackingId") && !node.get("trackingId").asText().isBlank()) {
                        return node.get("trackingId").asText();
                    }
                    if (node.has("userId") && !node.get("userId").asText().isBlank()) {
                        return node.get("userId").asText();
                    }
                    if (node.has("sub") && !node.get("sub").asText().isBlank()) {
                        return node.get("sub").asText();
                    }
                }
            } catch (Exception e) {
                System.out.println("⚠️ [PLAYLIST] Impossible de décoder le JWT: " + e.getMessage());
            }
        }

        return null;
    }

    @GetMapping("/all")
    public ResponseEntity<List<PlaylistDTO>> getAll(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String currentUserId = resolveUserId(authHeader);
        System.out.println("🎵 [PLAYLIST] /all currentUserId = " + currentUserId);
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