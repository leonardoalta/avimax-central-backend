package com.avimax.central.service;

import com.avimax.central.entity.ActuatorProgrammingSync;
import com.avimax.central.repository.ActuatorProgrammingSyncRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ActuatorProgrammingRetryService {

    private static final Logger log = LoggerFactory.getLogger(ActuatorProgrammingRetryService.class);
    private static final String STATUS_SENT  = "SENT";
    private static final String STATUS_ERROR = "ERROR";

    private final ActuatorProgrammingSyncRepository syncRepository;
    private final MqttProgrammingPublisherService mqttPublisher;

    @Value("${app.retry.enabled:true}")
    private boolean retryEnabled;

    @Value("${app.retry.programming-timeout-seconds:30}")
    private int programmingTimeoutSeconds;

    @Value("${app.retry.max-attempts:10}")
    private int maxAttempts;

    public ActuatorProgrammingRetryService(ActuatorProgrammingSyncRepository syncRepository,
                                            MqttProgrammingPublisherService mqttPublisher) {
        this.syncRepository = syncRepository;
        this.mqttPublisher = mqttPublisher;
    }

    @Scheduled(fixedDelayString = "${app.retry.interval-ms:15000}")
    public void retryPendingProgramming() {
        if (!retryEnabled) return;

        OffsetDateTime cutoff = OffsetDateTime.now().minusSeconds(programmingTimeoutSeconds);
        List<ActuatorProgrammingSync> configs = syncRepository
                .findRetryableSentConfigs(STATUS_SENT, cutoff, maxAttempts);

        if (configs.isEmpty()) return;

        log.info("[ProgRetry] Reintentando {} config(s) SENT sin ACK", configs.size());

        for (ActuatorProgrammingSync sync : configs) {
            retryConfig(sync);
        }
    }

    private void retryConfig(ActuatorProgrammingSync sync) {
        int currentCount = sync.getRetryCount() != null ? sync.getRetryCount() : 0;
        int newCount = currentCount + 1;
        sync.setRetryCount(newCount);
        sync.setLastRetryAt(OffsetDateTime.now());

        try {
            mqttPublisher.publishProgramming(sync);
            log.info("[ProgRetry] Config {} reenviada (intento {}/{})", sync.getId(), newCount, maxAttempts);
        } catch (Exception e) {
            sync.setLastError(e.getMessage());
            log.warn("[ProgRetry] Fallo al reenviar config {} (intento {}): {}", sync.getId(), newCount, e.getMessage());
        }

        if (newCount >= maxAttempts) {
            sync.setStatus(STATUS_ERROR);
            sync.setLastError("Max reintentos (" + maxAttempts + ") alcanzados sin ACK");
            log.warn("[ProgRetry] Config {} marcada ERROR", sync.getId());
        }

        syncRepository.save(sync);
    }
}
