package com.avimax.central.service;

import com.avimax.central.dto.ExtractorProgrammingDto;
import com.avimax.central.entity.ExtractorProgramming;
import com.avimax.central.entity.ExtractorProgrammingHistory;
import com.avimax.central.repository.ExtractorProgrammingHistoryRepository;
import com.avimax.central.repository.ExtractorProgrammingRepository;
import com.avimax.central.repository.ExtractorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class ActuatorProgrammingService {

    private static final String ORIGIN_CENTRAL = "CENTRAL";

    private final ExtractorProgrammingRepository programmingRepository;
    private final ExtractorProgrammingHistoryRepository historyRepository;
    private final GalponService galponService;
    private final ExtractorRepository extractorRepository;
    private final ObjectMapper objectMapper;

    public ActuatorProgrammingService(ExtractorProgrammingRepository programmingRepository,
                                      ExtractorProgrammingHistoryRepository historyRepository,
                                      GalponService galponService,
                                      ExtractorRepository extractorRepository,
                                      ObjectMapper objectMapper) {
        this.programmingRepository = programmingRepository;
        this.historyRepository = historyRepository;
        this.galponService = galponService;
        this.extractorRepository = extractorRepository;
        this.objectMapper = objectMapper;
    }

    public List<ExtractorProgramming> updateProgramming(Long galponId, Long actuatorId, ExtractorProgrammingDto dto) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        extractorRepository.findById(actuatorId).orElseThrow(() -> new IllegalArgumentException("Actuator not found"));

        List<ExtractorProgramming> prevList = programmingRepository.findByActuatorId(actuatorId);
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

        // Extractor: ON when temperature >= temperatureOn, OFF when temperature <= temperatureOff
        ExtractorProgramming onRecord = ExtractorProgramming.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .triggerCondition("TEMPERATURA>=" + dto.getTemperatureOn()).action("ON")
                .active(active).origin(ORIGIN_CENTRAL).version(newVersion).updatedAt(now)
                .build();
        ExtractorProgramming offRecord = ExtractorProgramming.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .triggerCondition("TEMPERATURA<=" + dto.getTemperatureOff()).action("OFF")
                .active(active).origin(ORIGIN_CENTRAL).version(newVersion).updatedAt(now)
                .build();

        List<ExtractorProgramming> saved = List.of(
                programmingRepository.save(onRecord),
                programmingRepository.save(offRecord)
        );

        historyRepository.save(ExtractorProgrammingHistory.builder()
                .actuatorId(actuatorId).galponId(galponId)
                .changeType(prevList.isEmpty() ? "CREATE" : "UPDATE")
                .previousValue(prevJson)
                .newValue(objectMapper.valueToTree(saved))
                .origin(ORIGIN_CENTRAL).changedAt(now)
                .build());

        return saved;
    }
}
