package com.sendistudio.base.domain.system.services;

import org.springframework.stereotype.Service;

import com.sendistudio.base.domain.system.repositories.HealthCheckRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;

    public boolean isDatabaseUp() {
        return healthCheckRepository.isConnectionValid();
    }
}
