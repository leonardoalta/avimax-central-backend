package com.avimax.central.service;

import com.avimax.central.dto.DashboardGeneralDto;
import com.avimax.central.entity.*;
import com.avimax.central.enums.AlarmStatus;
import com.avimax.central.enums.FlockStatus;
import com.avimax.central.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final GalponRepository galponRepository;
    private final FlockRepository flockRepository;
    private final SensorReadingRepository sensorReadingRepository;
    private final MortalityRecordRepository mortalityRecordRepository;
    private final AlarmRepository alarmRepository;
    private final GatewayRepository gatewayRepository;
    private final ExtractorRepository extractorRepository;
    private final CriadoraRepository criadoraRepository;
    private final BombaRepository bombaRepository;

    public DashboardService(GalponRepository galponRepository,
                            FlockRepository flockRepository,
                            SensorReadingRepository sensorReadingRepository,
                            MortalityRecordRepository mortalityRecordRepository,
                            AlarmRepository alarmRepository,
                            GatewayRepository gatewayRepository,
                            ExtractorRepository extractorRepository,
                            CriadoraRepository criadoraRepository,
                            BombaRepository bombaRepository) {
        this.galponRepository = galponRepository;
        this.flockRepository = flockRepository;
        this.sensorReadingRepository = sensorReadingRepository;
        this.mortalityRecordRepository = mortalityRecordRepository;
        this.alarmRepository = alarmRepository;
        this.gatewayRepository = gatewayRepository;
        this.extractorRepository = extractorRepository;
        this.criadoraRepository = criadoraRepository;
        this.bombaRepository = bombaRepository;
    }

    public DashboardGeneralDto general() {
        List<Galpon> galpones = galponRepository.findAll();

        List<DashboardGeneralDto.GalponSummaryDto> summaries = galpones.stream()
                .map(this::summaryFor)
                .toList();

        int alertasCriticas = (int) alarmRepository.findByStatusOrderByActivatedAtDesc(AlarmStatus.ACTIVA)
                .stream()
                .filter(a -> a.getSeverity() != null && a.getSeverity().name().equalsIgnoreCase("CRITICA"))
                .count();

        return DashboardGeneralDto.builder()
                .totalGalpones(galpones.size())
                .galponesNormales((int) summaries.stream()
                        .filter(s -> "CONECTADO".equals(s.getGatewayEstado()))
                        .count())
                .galponesAdvertencia((int) summaries.stream()
                        .filter(s -> "SIN_DATOS".equals(s.getGatewayEstado()))
                        .count())
                .galponesCriticos((int) summaries.stream()
                        .filter(s -> "DESCONECTADO".equals(s.getGatewayEstado()) || "ERROR".equals(s.getGatewayEstado()))
                        .count())
                .gatewaysOffline((int) gatewayRepository.findAll().stream()
                        .filter(g -> g.getEstado() != null && !"CONECTADO".equals(g.getEstado().name()))
                        .count())
                .alertasCriticas(alertasCriticas)
                .ultimaActualizacion(OffsetDateTime.now())
                .galpones(summaries)
                .build();
    }

    private DashboardGeneralDto.GalponSummaryDto summaryFor(Galpon galpon) {
        Optional<Flock> activeFlock = flockRepository.findByGalponIdAndStatus(galpon.getId(), FlockStatus.ACTIVE);
        Optional<SensorReading> latest = sensorReadingRepository.findTopByGalponIdOrderByRecordedAtDesc(galpon.getId());
        Gateway gateway = latestGateway(gatewayRepository.findByGalponId(galpon.getId()));

        List<Alarm> activeAlarms = alarmRepository.findByGalponIdOrderByActivatedAtDesc(galpon.getId())
                .stream()
                .filter(a -> a.getStatus() == AlarmStatus.ACTIVA)
                .toList();

        LocalDate today = LocalDate.now();
        List<com.avimax.central.entity.MortalityRecord> allMortality =
                mortalityRecordRepository.findByGalponIdOrderByRecordDateDesc(galpon.getId());

        int mortalidadHoy = allMortality.stream()
                .filter(m -> today.equals(m.getRecordDate()))
                .mapToInt(m -> m.getTotalCount() == null ? 0 : m.getTotalCount())
                .sum();

        DashboardGeneralDto.FlockDto flockDto = activeFlock
                .map(f -> buildFlockDto(f, allMortality, mortalidadHoy))
                .orElse(null);

        DashboardGeneralDto.ReadingDto readingDto = latest.map(r -> DashboardGeneralDto.ReadingDto.builder()
                .temperatura(r.getTemperatureC())
                .humedad(r.getHumidityPercent())
                .nh3(r.getNh3Ppm())
                .build()
        ).orElse(null);

        int extractoresOn = extractorsOn(galpon.getId());
        int criadorasOn = criadorasOn(galpon.getId());
        int bombasOn = bombasOn(galpon.getId());

        return DashboardGeneralDto.GalponSummaryDto.builder()
                .galponId(galpon.getId())
                .codigo(galpon.getCodigo())
                .nombre(galpon.getNombre())
                .estado(galpon.getEstado() == null ? null : galpon.getEstado().name())
                .gatewayEstado(gateway == null || gateway.getEstado() == null ? "SIN_DATOS" : gateway.getEstado().name())
                .ultimaLectura(latest.map(SensorReading::getRecordedAt).orElse(null))
                .parvada(flockDto)
                .lecturaActual(readingDto)
                .alertasActivas(activeAlarms.size())
                .actuadoresActivos(DashboardGeneralDto.ActuatorsDto.builder()
                        .extractoresOn(extractoresOn)
                        .criadorasOn(criadorasOn)
                        .bombasOn(bombasOn)
                        .build())
                .build();
    }

    private DashboardGeneralDto.FlockDto buildFlockDto(
            Flock f,
            List<com.avimax.central.entity.MortalityRecord> allMortality,
            int mortalidadHoy) {

        int mortalidadAcumulada = allMortality.stream()
                .filter(m -> f.getId().equals(m.getFlockId()))
                .mapToInt(m -> m.getTotalCount() == null ? 0 : m.getTotalCount())
                .sum();
        int avesIniciales = f.getTotalBirds() == null ? 0 : f.getTotalBirds();
        int avesActuales = Math.max(0, avesIniciales - mortalidadAcumulada);

        return DashboardGeneralDto.FlockDto.builder()
                .id(f.getId())
                .nombre(f.getName())
                .dia(calcularDiaParvada(f))
                .avesIniciales(avesIniciales)
                .avesActuales(avesActuales)
                .mortalidadHoy(mortalidadHoy)
                .build();
    }

    private Gateway latestGateway(List<Gateway> gateways) {
        return gateways.stream()
                .sorted((a, b) -> {
                    if (a.getUltimaConexion() == null) return 1;
                    if (b.getUltimaConexion() == null) return -1;
                    return b.getUltimaConexion().compareTo(a.getUltimaConexion());
                })
                .findFirst()
                .orElse(null);
    }

    private Integer calcularDiaParvada(Flock flock) {
        if (flock == null || flock.getStartedAt() == null) {
            return null;
        }
        long dias = ChronoUnit.DAYS.between(flock.getStartedAt().toLocalDate(), LocalDate.now());
        return (int) Math.max(0, dias);
    }

    private int extractorsOn(Long galponId) {
        return (int) extractorRepository.findByGalponId(galponId)
                .stream()
                .filter(e -> "ON".equalsIgnoreCase(e.getEstado()))
                .count();
    }

    private int criadorasOn(Long galponId) {
        return (int) criadoraRepository.findByGalponId(galponId)
                .stream()
                .filter(e -> "ON".equalsIgnoreCase(e.getEstado()))
                .count();
    }

    private int bombasOn(Long galponId) {
        return (int) bombaRepository.findByGalponId(galponId)
                .stream()
                .filter(e -> "ON".equalsIgnoreCase(e.getEstado()))
                .count();
    }
}