package com.titan.tune.infrastructure.controller;

import com.titan.tune.application.dto.karaoke.KaraokeRecordingDTO;
import com.titan.tune.domain.model.KaraokeRecording;
import com.titan.tune.domain.model.User;
import com.titan.tune.domain.service.KaraokeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/karaoke")
@RequiredArgsConstructor
public class KaraokeController {

    private final KaraokeService karaokeService;

    /**
     * ⭐ Extraction robuste de l'utilisateur connecté.
     * Retourne null si non authentifié (au lieu de lever une exception 500).
     */
    private String currentUserIdOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        Object principal = auth.getPrincipal();

        if (principal instanceof User user) {
            return user.getTrackingId();
        }

        // Fallback si le principal est un username/email ou trackingId brut
        String name = auth.getName();
        if (name != null && !name.isBlank() && !"anonymousUser".equals(name)) {
            return name;
        }

        return null;
    }

    private String requireUserId() {
        String id = currentUserIdOrNull();
        if (id == null || id.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié");
        }
        return id;
    }

    @GetMapping("/me")
    public ResponseEntity<List<KaraokeRecordingDTO>> myRecordings() {
        return ResponseEntity.ok(karaokeService.listActive(requireUserId()));
    }

    @GetMapping("/me/quota")
    public ResponseEntity<Map<String, Object>> quota() {
        long active = karaokeService.countActive(requireUserId());
        return ResponseEntity.ok(Map.of(
                "activeCount", active,
                "maxActive", 2,
                "remaining", Math.max(0, 2 - active),
                "canUpload", active < 2
        ));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<KaraokeRecordingDTO> upload(
            @RequestParam("titre") String titre,
            @RequestParam(value = "songTrackingId", required = false) String songTrackingId,
            @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds,
            @RequestParam("audio") MultipartFile audio) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(karaokeService.create(
                        requireUserId(), titre, songTrackingId, durationSeconds, audio));
    }

    @PutMapping(value = "/{trackingId}/renew", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<KaraokeRecordingDTO> renew(
            @PathVariable String trackingId,
            @RequestParam(value = "titre", required = false) String titre,
            @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds,
            @RequestParam("audio") MultipartFile audio) {
        return ResponseEntity.ok(
                karaokeService.renew(
                        requireUserId(), trackingId, titre, durationSeconds, audio));
    }

    @DeleteMapping("/{trackingId}")
    public ResponseEntity<Void> delete(@PathVariable String trackingId) {
        karaokeService.delete(requireUserId(), trackingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{trackingId}/audio")
    public ResponseEntity<byte[]> streamAudio(@PathVariable String trackingId) {
        KaraokeRecording rec = karaokeService.getActiveForStreaming(requireUserId(), trackingId);
        if (rec.getAudioData() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, rec.getMimeType())
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(rec.getAudioData());
    }
}