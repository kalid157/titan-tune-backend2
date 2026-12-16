package com.titan.tune.domain.service;

import org.springframework.web.multipart.MultipartFile;

public interface KaraokeStorageService {

    /** Retourne un identifiant/URL de stockage à persister. */
    String store(String trackingId, String userId, MultipartFile file);

    /** Lit le contenu binaire (utilisé par DatabaseKaraokeStorageService). */
    default byte[] readBytes(String reference) {
        return null;
    }

    /** Supprime le média. */
    void delete(String reference);
}