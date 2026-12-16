package com.titan.tune.infrastructure.scheduler;

import com.titan.tune.domain.service.KaraokeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KaraokeCleanupJob {

    private final KaraokeService karaokeService;

    // Tous les jours à 03h00
    @Scheduled(cron = "0 0 3 * * *")
    public void purgeExpiredKaraoke() {
        int purged = karaokeService.purgeExpiredGlobally();
        log.info("🧹 Karaoké : {} enregistrements expirés purgés", purged);
    }
}