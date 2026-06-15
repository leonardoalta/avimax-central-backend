package com.avimax.central.service;

import com.avimax.central.entity.ActuatorControlCommand;
import com.avimax.central.enums.CommandStatus;
import com.avimax.central.repository.ActuatorControlCommandRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ActuatorCommandRetryService {

    private static final Logger log = LoggerFactory.getLogger(ActuatorCommandRetryService.class);

    private final ActuatorControlCommandRepository commandRepository;
    private final MqttCommandPublisherService mqttPublisher;

    @Value("${app.retry.enabled:true}")
    private boolean retryEnabled;

    @Value("${app.retry.command-timeout-seconds:30}")
    private int commandTimeoutSeconds;

    @Value("${app.retry.max-attempts:10}")
    private int maxAttempts;

    public ActuatorCommandRetryService(ActuatorControlCommandRepository commandRepository,
                                        MqttCommandPublisherService mqttPublisher) {
        this.commandRepository = commandRepository;
        this.mqttPublisher = mqttPublisher;
    }

    @Scheduled(fixedDelayString = "${app.retry.interval-ms:15000}")
    public void retryPendingCommands() {
        if (!retryEnabled) return;

        OffsetDateTime cutoff = OffsetDateTime.now().minusSeconds(commandTimeoutSeconds);
        List<ActuatorControlCommand> commands = commandRepository
                .findRetryableSentCommands(CommandStatus.SENT, cutoff, maxAttempts);

        if (commands.isEmpty()) return;

        log.info("[CmdRetry] Reintentando {} comando(s) SENT sin respuesta", commands.size());

        for (ActuatorControlCommand command : commands) {
            retryCommand(command);
        }
    }

    private void retryCommand(ActuatorControlCommand command) {
        int currentCount = command.getRetryCount() != null ? command.getRetryCount() : 0;
        int newCount = currentCount + 1;
        command.setRetryCount(newCount);
        command.setLastRetryAt(OffsetDateTime.now());

        try {
            mqttPublisher.publishCommand(command);
            log.info("[CmdRetry] Comando {} reenviado (intento {}/{})", command.getId(), newCount, maxAttempts);
        } catch (Exception e) {
            command.setLastError(e.getMessage());
            log.warn("[CmdRetry] Fallo al reenviar comando {} (intento {}): {}", command.getId(), newCount, e.getMessage());
        }

        if (newCount >= maxAttempts) {
            command.setStatus(CommandStatus.EXPIRED);
            command.setLastError("Max reintentos (" + maxAttempts + ") alcanzados sin respuesta");
            log.warn("[CmdRetry] Comando {} marcado EXPIRED", command.getId());
        }

        commandRepository.save(command);
    }
}
