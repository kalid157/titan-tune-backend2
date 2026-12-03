package com.titan.tune.infrastructure.controller;

import com.titan.tune.domain.model.HomeConfig;
import com.titan.tune.domain.service.HomeConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
public class HomeConfigController {
    private final HomeConfigService service;

    // Utilisé par l'application Flutter pour afficher la page
    @GetMapping("/config")
    public ResponseEntity<HomeConfig> getConfig() {
        return ResponseEntity.ok(service.getConfig());
    }

    // Utilisé par le Dashboard React pour mettre à jour la page
    @PutMapping("/config")
    public ResponseEntity<HomeConfig> updateConfig(@RequestBody HomeConfig config) {
        return ResponseEntity.ok(service.updateConfig(config));
    }
}