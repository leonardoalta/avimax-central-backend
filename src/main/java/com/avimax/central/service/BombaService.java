package com.avimax.central.service;

import com.avimax.central.dto.BombaProgrammingDto;
import com.avimax.central.entity.Bomba;
import com.avimax.central.entity.BombaProgramming;
import com.avimax.central.entity.BombaProgrammingHistory;
import com.avimax.central.repository.BombaProgrammingHistoryRepository;
import com.avimax.central.repository.BombaProgrammingRepository;
import com.avimax.central.repository.BombaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class BombaService {

    private static final String ORIGIN_CENTRAL = "CENTRAL";

    private final BombaRepository repository;
    private final BombaProgrammingRepository programmingRepository;
    private final BombaProgrammingHistoryRepository historyRepository;
    private final GalponService galponService;
    private final ObjectMapper objectMapper;

    public BombaService(BombaRepository repository,
                        BombaProgrammingRepository programmingRepository,
                        BombaProgrammingHistoryRepository historyRepository,
                        GalponService galponService,
                        ObjectMapper objectMapper) {
        this.repository = repository;
        this.programmingRepository = programmingRepository;
        this.historyRepository = historyRepository;
        this.galponService = galponService;
        this.objectMapper = objectMapper;
    }

    public Bomba create(Long galponId, Bomba b) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        b.setGalponId(galponId);
        b.setCreatedAt(OffsetDateTime.now());
        return repository.save(b);
    }

    public List<Bomba> list(Long galponId) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        return repository.findByGalponId(galponId);
    }

    public List<BombaProgramming> updateProgramming(Long galponId, Long actuatorId, BombaProgrammingDto dto) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));

        List<BombaProgramming> prevList = programmingRepository.findByActuatorId(actuatorId);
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

        // Bomba: ON when temperature >= temperatureOn, OFF when temperature <= temperatureOff
        BombaProgramming onRecord = BombaProgramming.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .triggerCondition("TEMPERATURA>=" + dto.getTemperatureOn()).action("ON")
                .workDurationSeconds(dto.getWorkDurationSeconds())
                .active(active).origin(ORIGIN_CENTRAL).version(newVersion).updatedAt(now)
                .build();
        BombaProgramming offRecord = BombaProgramming.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .triggerCondition("TEMPERATURA<=" + dto.getTemperatureOff()).action("OFF")
                .workDurationSeconds(dto.getWorkDurationSeconds())
                .active(active).origin(ORIGIN_CENTRAL).version(newVersion).updatedAt(now)
                .build();

        List<BombaProgramming> saved = List.of(
                programmingRepository.save(onRecord),
                programmingRepository.save(offRecord)
        );

        historyRepository.save(BombaProgrammingHistory.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .changeType(prevList.isEmpty() ? "CREATE" : "UPDATE")
                .previousValue(prevJson)
                .newValue(objectMapper.valueToTree(saved))
                .origin(ORIGIN_CENTRAL).changedAt(now)
                .build());

        return saved;
    }

    public List<BombaProgrammingHistory> history(Long actuatorId) {
        return historyRepository.findByActuatorIdOrderByChangedAtDesc(actuatorId);
    }
}
