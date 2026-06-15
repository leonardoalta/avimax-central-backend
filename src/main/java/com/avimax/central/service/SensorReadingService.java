package com.avimax.central.service;

import com.avimax.central.dto.SensorReadingFilter;
import com.avimax.central.entity.Gateway;
import com.avimax.central.entity.SensorReading;
import com.avimax.central.repository.GatewayRepository;
import com.avimax.central.repository.SensorReadingRepository;
import com.avimax.central.repository.SensorRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SensorReadingService {

    private static final String RECORDED_AT = "recordedAt";

    private final SensorReadingRepository repository;
    private final GatewayRepository gatewayRepository;
    private final SensorRepository sensorRepository;

    public SensorReadingService(SensorReadingRepository repository,
                                GatewayRepository gatewayRepository,
                                SensorRepository sensorRepository) {
        this.repository = repository;
        this.gatewayRepository = gatewayRepository;
        this.sensorRepository = sensorRepository;
    }

    public SensorReading save(SensorReading r) {
        r.setCreatedAt(OffsetDateTime.now());
        return repository.save(r);
    }

    public List<SensorReading> findRange(Long galponId, OffsetDateTime start, OffsetDateTime end) {
        return repository.findByGalponIdAndRecordedAtBetween(galponId, start, end);
    }

    public SensorReading findLatest(Long galponId) {
        return repository.findTopByGalponIdOrderByRecordedAtDesc(galponId).orElse(null);
    }

    public Page<SensorReading> findFiltered(Long galponId, SensorReadingFilter filter, Pageable pageable) {
        Long resolvedGatewayId = resolveGatewayId(galponId, filter.gatewayId(), filter.gatewayCode());
        Long resolvedSensorId = resolveSensorId(galponId, resolvedGatewayId, filter.sensorId(), filter.sensorCode());

        if (!pageable.getSort().isSorted()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Order.desc(RECORDED_AT), Sort.Order.desc("id")));
        }

        Specification<SensorReading> spec = buildSpec(galponId, filter.start(), filter.end(),
                filter.variable(), resolvedGatewayId, resolvedSensorId);
        return repository.findAll(spec, pageable);
    }

    private Long resolveGatewayId(Long galponId, Long gatewayId, String gatewayCode) {
        if (gatewayCode != null) {
            Gateway gw = gatewayRepository.findByGatewayCode(gatewayCode)
                    .orElseThrow(() -> new IllegalArgumentException("Gateway no encontrado: " + gatewayCode));
            if (!gw.getGalponId().equals(galponId)) {
                throw new IllegalArgumentException("El gateway '" + gatewayCode + "' no pertenece al galpón " + galponId);
            }
            return gw.getId();
        }
        if (gatewayId != null) {
            Gateway gw = gatewayRepository.findById(gatewayId)
                    .orElseThrow(() -> new IllegalArgumentException("Gateway no encontrado: " + gatewayId));
            if (!gw.getGalponId().equals(galponId)) {
                throw new IllegalArgumentException("El gateway " + gatewayId + " no pertenece al galpón " + galponId);
            }
            return gatewayId;
        }
        return null;
    }

    private Long resolveSensorId(Long galponId, Long resolvedGatewayId, Long sensorId, String sensorCode) {
        if (sensorId != null) {
            return sensorId;
        }
        if (sensorCode == null) {
            return null;
        }
        if (resolvedGatewayId != null) {
            return sensorRepository.findByGatewayIdAndCodigo(resolvedGatewayId, sensorCode)
                    .map(s -> s.getId())
                    .orElse(null);
        }
        List<Long> gatewayIds = gatewayRepository.findByGalponId(galponId).stream()
                .map(Gateway::getId)
                .toList();
        return sensorRepository.findByGatewayIdIn(gatewayIds).stream()
                .filter(s -> sensorCode.equals(s.getCodigo()))
                .map(s -> s.getId())
                .findFirst()
                .orElse(null);
    }

    private Specification<SensorReading> buildSpec(Long galponId, OffsetDateTime start, OffsetDateTime end,
                                                    String variable, Long gatewayId, Long sensorId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("galponId"), galponId));
            if (start != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(RECORDED_AT), start));
            }
            if (end != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(RECORDED_AT), end));
            }
            if (gatewayId != null) {
                predicates.add(cb.equal(root.get("gatewayId"), gatewayId));
            }
            if (sensorId != null) {
                predicates.add(cb.equal(root.get("sensorId"), sensorId));
            }
            addVariablePredicate(variable, root, cb, predicates);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void addVariablePredicate(String variable, Root<SensorReading> root,
                                       CriteriaBuilder cb, List<Predicate> predicates) {
        if (variable == null) {
            return;
        }
        String v = variable.toUpperCase();
        if ("TEMPERATURA".equals(v) || "TEMPERATURE".equals(v)) {
            predicates.add(cb.isNotNull(root.get("temperatureC")));
        } else if ("HUMEDAD".equals(v) || "HUMIDITY".equals(v)) {
            predicates.add(cb.isNotNull(root.get("humidityPercent")));
        } else if ("NH3".equals(v) || "NH3_PPM".equals(v)) {
            predicates.add(cb.isNotNull(root.get("nh3Ppm")));
        }
    }
}
