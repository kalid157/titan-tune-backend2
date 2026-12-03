package com.titan.tune.domain.service;

import com.titan.tune.domain.model.HomeConfig;
import com.titan.tune.domain.repository.HomeConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HomeConfigService {
    private final HomeConfigRepository repository;

    public HomeConfig getConfig() {
        return repository.findById(1).orElseGet(() -> {
            // Si la base est vide, on renvoie une config par défaut
            HomeConfig defaultConfig = new HomeConfig();
            defaultConfig.setId(1);
            return repository.save(defaultConfig);
        });
    }

    public HomeConfig updateConfig(HomeConfig newConfig) {
        newConfig.setId(1); // On force l'ID à 1
        return repository.save(newConfig);
    }
}