package com.titan.tune.domain.service;

import org.springframework.web.multipart.MultipartFile;

public interface KaraokeStorageService {
    String store(String trackingId, String userId, MultipartFile file);
    void delete(String reference);
}