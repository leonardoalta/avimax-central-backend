# Despliegue Docker — AviMax Central Backend

## Requisitos

- Docker 24+
- Docker Compose v2

## Inicio rápido

```bash
cd avimax-central-backend
cp .env.example .env
docker compose up -d --build
```

## Verificar estado

```bash
docker compose ps
docker compose logs -f avimax-central-backend
```

## Puertos expuestos

| Servicio              | Puerto | Descripción                              |
|-----------------------|--------|------------------------------------------|
| API backend central   | 8080   | REST API                                 |
| Broker MQTT           | 1883   | Para Raspberry Pi / backend local        |
| PostgreSQL central    | 5434   | Base de datos central                    |

## Configuración de la Raspberry Pi / backend local

La Raspberry debe apuntar al broker MQTT de la VM:

```bash
MQTT_BROKER_URL=tcp://IP_DE_LA_VM:1883
```

## Pruebas rápidas

```bash
# API dashboard
curl -s http://localhost:8080/api/dashboard/general | jq .

# Gateways registrados
curl -s http://localhost:8080/api/gateways | jq .

# Comandos pendientes
curl -s http://localhost:8080/api/galpones/1/control/commands/pending | jq .

# Broker MQTT (requiere mosquitto-clients instalado)
mosquitto_sub -h localhost -p 1883 -t "avicola/#" -v
```

## Detener

```bash
docker compose down
```

## Detener y limpiar datos

```bash
docker compose down -v
```
