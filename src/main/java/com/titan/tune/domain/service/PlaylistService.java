package com.titan.tune.domain.service;

import com.titan.tune.application.dto.playlist.PlaylistDTO;
import com.titan.tune.application.mapper.PlaylistMapper;
import com.titan.tune.common.exception.BusinessException;
import com.titan.tune.common.exception.ResourceNotFoundException;
import com.titan.tune.domain.model.Playlist;
import com.titan.tune.domain.model.Song;
import com.titan.tune.domain.repository.PlaylistRepository;
import com.titan.tune.domain.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final PlaylistMapper playlistMapper;
    private final SongRepository songRepository;
    
    // ⭐ Tu ajouteras ton MinIO ici plus tard
    // private final MinioService minioService; 

    // ══════════════════════════════════════════════════════════
    // GET ALL PLAYLISTS
    // ══════════════════════════════════════════════════════════
    @Transactional(readOnly = true)
    public List<PlaylistDTO> getAllPlaylists(String currentUserId) {
        List<Playlist> playlists;
        
        if (currentUserId == null || currentUserId.isEmpty()) {
            playlists = playlistRepository.findByVisibiliteTrue();
        } else {
            playlists = playlistRepository.findByVisibiliteTrueOrClientTrackingId(currentUserId);
        }

        return playlists.stream()
                .map(playlistMapper::toDto)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════
    // CREATE PLAYLIST (Prêt pour Multipart, en attente de MinIO)
    // ══════════════════════════════════════════════════════════
    @Transactional
    public PlaylistDTO createPlaylist(String clientId, String titre, Boolean visibilite, MultipartFile image) {
        
        // ⭐ On met null pour l'instant car MinIO n'est pas configuré
        String imageUrl = null;
        
        /* 
        // ⭐ QUAND TU AURAS CONFIGURÉ MINIO, TU DÉCOMMENTERAS CECI :
        if (image != null && !image.isEmpty()) {
            imageUrl = minioService.uploadFile(image); 
        }
        */

        Playlist playlist = Playlist.builder()
                .trackingId(UUID.randomUUID().toString())
                .titre(titre)
                .imageUrl(imageUrl) // Sera null pour l'instant
                .clientTrackingId(clientId)
                .visibilite(visibilite != null ? visibilite : true) 
                .songIds(new ArrayList<>()) 
                .build();
                
        playlistRepository.save(playlist);
        return playlistMapper.toDto(playlist);
    }

    // ══════════════════════════════════════════════════════════
    // ADD SONG
    // ══════════════════════════════════════════════════════════
    @Transactional
    public void addSong(String playlistId, String songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist introuvable avec l'ID : " + playlistId));
        
        if (playlist.getSongIds() == null) {
            playlist.setSongIds(new ArrayList<>());
        }
        
        if (playlist.getSongIds().contains(songId)) {
            throw new BusinessException("Chanson déjà dans la playlist.");
        }
        
        playlist.getSongIds().add(songId);
        playlistRepository.save(playlist);
    }

    // ══════════════════════════════════════════════════════════
    // DELETE PLAYLIST
    // ══════════════════════════════════════════════════════════
    @Transactional
    public void deletePlaylist(String playlistId) {
        if (!playlistRepository.existsById(playlistId)) {
            throw new ResourceNotFoundException("Playlist introuvable");
        }
        playlistRepository.deleteById(playlistId);
    }

    // ══════════════════════════════════════════════════════════
    // GET SONGS
    // ══════════════════════════════════════════════════════════
    @Transactional(readOnly = true)
    public List<Song> getSongsByPlaylist(String playlistId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist introuvable"));
                
        if (playlist.getSongIds() == null || playlist.getSongIds().isEmpty()) {
            return new ArrayList<>();
        }
        
        return songRepository.findAllById(playlist.getSongIds());
    }

    // ══════════════════════════════════════════════════════════
    // GET PLAYLIST BY ID
    // ══════════════════════════════════════════════════════════
    @Transactional(readOnly = true)
    public PlaylistDTO getPlaylistById(String id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist introuvable"));
        return playlistMapper.toDto(playlist);
    }
}