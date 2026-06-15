# Avimax Central Backend

Backend central multi-galpón para AviMax.

## Levantar dependencias

```bash
docker-compose up -d postgres emqx
```

## Correr el backend

```bash
mvn -f avimax-central-backend/pom.xml spring-boot:run
```

## Seed de prueba

La migración `V5__seed_demo_data.sql` crea:
- `Galpón 1` con `G-01`
- gateway `raspi5-galpon-01`
- sensores de temperatura, humedad y NH3
- parvada activa
- reglas de alarma de demo
- extractor, criadora y bomba de ejemplo

## MQTT de prueba

```bash
mosquitto_pub -h localhost -p 1883 \
	-t "avicola/galpon/1/lecturas" \
	-m '{"galpon_id":1,"gateway_id":"raspi5-galpon-01","timestamp":"2026-06-12T14:26:20","readings":[{"sensor":"ambiente_1_temperatura","temperatura_c":36.5,"humedad_relativa":65.0,"nh3_ppm":12.0}]}'
```

## Consultas rápidas

```bash
curl http://localhost:8080/api/dashboard/general
curl http://localhost:8080/api/alarms/active
curl http://localhost:8080/api/galpones/1/lecturas/latest
curl http://localhost:8080/api/galpones/1/control/commands/pending
```

## API básica

```bash
curl http://localhost:8080/api/gateways
curl http://localhost:8080/api/sensores
curl http://localhost:8080/api/galpones/1/gateways
curl http://localhost:8080/api/galpones/1/sensores
```
