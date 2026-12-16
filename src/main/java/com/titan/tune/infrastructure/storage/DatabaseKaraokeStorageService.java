package com.titan.tune.infrastructure.storage;

import com.titan.tune.domain.service.KaraokeStorageService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class DatabaseKaraokeStorageService implements KaraokeStorageService {

    @Override
    public String store(String trackingId, String userId, MultipartFile file) {
        // On référence simplement l'ID ; les bytes seront stockés dans l'entité.
        return "db://karaoke/" + userId + "/" + UUID.randomUUID();
    }

    @Override
    public void delete(String reference) {
        // Rien à faire : la suppression se fait via la colonne audio_data (mise à NULL).
    }
}