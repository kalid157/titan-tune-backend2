package com.titan.tune.domain.repository;

import com.titan.tune.domain.model.HomeConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HomeConfigRepository extends JpaRepository<HomeConfig, Integer> {
}