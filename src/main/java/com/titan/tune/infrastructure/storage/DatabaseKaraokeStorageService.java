package com.titan.tune.infrastructure.storage;

import com.titan.tune.domain.service.KaraokeStorageService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
public class DatabaseKaraokeStorageService implements KaraokeStorageService {

    @Override
    public String store(String trackingId, String userId, MultipartFile file) {
        return "db://karaoke/" + userId + "/" + UUID.randomUUID();
    }

    @Override
    public void delete(String reference) {
        // Le binaire est libéré via audioData = null dans le service
    }
}