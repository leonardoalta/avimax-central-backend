package com.avimax.central.service;

import com.avimax.central.dto.CriadoraProgrammingDto;
import com.avimax.central.entity.Criadora;
import com.avimax.central.entity.CriadoraProgramming;
import com.avimax.central.entity.CriadoraProgrammingHistory;
import com.avimax.central.repository.CriadoraProgrammingHistoryRepository;
import com.avimax.central.repository.CriadoraProgrammingRepository;
import com.avimax.central.repository.CriadoraRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class CriadoraService {

    private static final String ORIGIN_CENTRAL = "CENTRAL";

    private final CriadoraRepository repository;
    private final CriadoraProgrammingRepository programmingRepository;
    private final CriadoraProgrammingHistoryRepository historyRepository;
    private final GalponService galponService;
    private final ObjectMapper objectMapper;

    public CriadoraService(CriadoraRepository repository,
                           CriadoraProgrammingRepository programmingRepository,
                           CriadoraProgrammingHistoryRepository historyRepository,
                           GalponService galponService,
                           ObjectMapper objectMapper) {
        this.repository = repository;
        this.programmingRepository = programmingRepository;
        this.historyRepository = historyRepository;
        this.galponService = galponService;
        this.objectMapper = objectMapper;
    }

    public Criadora create(Long galponId, Criadora c) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        c.setGalponId(galponId);
        c.setCreatedAt(OffsetDateTime.now());
        return repository.save(c);
    }

    public List<Criadora> list(Long galponId) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        return repository.findByGalponId(galponId);
    }

    public List<CriadoraProgramming> updateProgramming(Long galponId, Long actuatorId, CriadoraProgrammingDto dto) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));

        List<CriadoraProgramming> prevList = programmingRepository.findByActuatorId(actuatorId);
        JsonNode prevJson = prevList.isEmpty() ? null : objectMapper.valueToTree(prevList);

        int prevVersion = 0;
        if (!prevList.isEmpty()) {
            prevVersion = prevList.stream()
                    .mapToInt(p -> p.getVersion() != null ? p.getVersion() : 1)
                    .max().orElse(0);
        }

        programmingRepository.deleteAll(prevList);

        Boolean active = dto.getActive() != null ? dto.getActive() : Boolean.TRUE;
        OffsetDateTime now = OffsetDateTime.now();
        int newVersion = prevVersion + 1;

        // Criadora (heater): ON when temperature <= temperatureOn (cold), OFF when temperature >= temperatureOff (warm)
        CriadoraProgramming onRecord = CriadoraProgramming.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .triggerCondition("TEMPERATURA<=" + dto.getTemperatureOn()).action("ON")
                .active(active).origin(ORIGIN_CENTRAL).version(newVersion).updatedAt(now)
                .build();
        CriadoraProgramming offRecord = CriadoraProgramming.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .triggerCondition("TEMPERATURA>=" + dto.getTemperatureOff()).action("OFF")
                .active(active).origin(ORIGIN_CENTRAL).version(newVersion).updatedAt(now)
                .build();

        List<CriadoraProgramming> saved = List.of(
                programmingRepository.save(onRecord),
                programmingRepository.save(offRecord)
        );

        historyRepository.save(CriadoraProgrammingHistory.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .changeType(prevList.isEmpty() ? "CREATE" : "UPDATE")
                .previousValue(prevJson)
                .newValue(objectMapper.valueToTree(saved))
                .origin(ORIGIN_CENTRAL).changedAt(now)
                .build());

        return saved;
    }

    public List<CriadoraProgrammingHistory> history(Long actuatorId) {
        return historyRepository.findByActuatorIdOrderByChangedAtDesc(actuatorId);
    }
}
