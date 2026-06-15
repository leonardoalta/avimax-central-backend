# Contexto del proyecto AviMax Central Backend

Este proyecto es el backend central de AviMax, un sistema IoT para monitoreo y gestión de galpones avícolas.

## Arquitectura general

El sistema funciona así:

Raspberry por galpón → MQTT EMQX central → Backend Spring Boot → PostgreSQL central → Dashboard web

La Raspberry lee sensores por Modbus y publica lecturas al broker central. El backend central se suscribe a MQTT, guarda lecturas, evalúa alarmas y actualiza el dashboard.

## Stack técnico

* Java 17
* Spring Boot
* Maven
* PostgreSQL
* Flyway
* JPA / Hibernate
* MQTT con Eclipse Paho
* EMQX como broker MQTT

## Estado actual

El backend central ya levanta correctamente.

PostgreSQL central corre en Docker:

* DB: avimax_central
* User: avimax
* Puerto externo: 5434

EMQX ya está corriendo en:

* MQTT: 1883
* Dashboard EMQX: 18083

El backend corre en:

* http://localhost:8080

La Raspberry ya está publicando lecturas reales al servidor central. Las lecturas llegan correctamente al endpoint:

GET /api/galpones/1/lecturas/latest

El dashboard también funciona:

GET /api/dashboard/general

Actualmente el sensor real conectado es XY-MD03, por lo que solo se recibe:

* temperatura_c
* humedad_relativa

El campo nh3_ppm debe quedarse en null hasta conectar un sensor real de amoniaco. No inventar valores de amoniaco.

## Topics MQTT usados

Lecturas:

avicola/galpon/{galponId}/lecturas

Ejemplo:

avicola/galpon/1/lecturas

Payload esperado:

{
"galpon_id": 1,
"gateway_id": "raspi5-galpon-01",
"timestamp": "2026-06-13T05:33:51Z",
"readings": [
{
"sensor": "ambiente_1_temperatura",
"temperatura_c": 28.9,
"humedad_relativa": 64.9
}
]
}

Heartbeat gateway:

avicola/gateway/{gatewayId}/estado

Ejemplo:

avicola/gateway/raspi5-galpon-01/estado

## Seed demo actual

Existe un galpón demo:

* id: 1
* codigo: G-01
* nombre: Galpón 1

Gateway demo:

* id: 1
* gatewayCode: raspi5-galpon-01
* galponId: 1

Sensores demo:

* ambiente_1_temperatura
* ambiente_1_humedad
* ambiente_1_nh3

Actualmente, como el sensor físico solo mide temperatura y humedad, nh3 puede quedar null.

## Cambios ya corregidos

1. En SensorReading.java se corrigió el mapeo de columnas usando @Column para evitar errores con:

   * temperature_c
   * humidity_percent
   * nh3_ppm

2. En DashboardService.java se corrigió el cálculo del día de parvada para que no regrese -1. Si la fecha de inicio es futura, debe devolver 0.

## Reglas importantes

No cambiar la arquitectura general sin preguntar.

No modificar migraciones Flyway ya aplicadas si no es necesario.

No cambiar los nombres de columnas existentes en PostgreSQL sin revisar entidades y migraciones.

No inventar datos de NH3.

No romper el flujo MQTT que ya funciona.

No convertir el script de Raspberry a servicio systemd, porque por ahora se ejecuta manualmente.

Antes de hacer cambios grandes, explicar qué archivos se van a tocar.

Después de cada cambio, ejecutar:

mvn clean package

y proponer pruebas con curl.

## Pendientes actuales

1. Asociar correctamente sensorId en las nuevas lecturas MQTT.
   Actualmente algunas lecturas viejas quedaron con sensorId null.
   Las nuevas deben guardar sensorId buscando el sensor por gatewayId y codigo.

2. Mejorar la consulta de última lectura para ordenar por recordedAt DESC y también id DESC.

3. Corregir el endpoint de mortalidad.
   Actualmente al enviar:
   {
   "recordDate":"2026-06-13",
   "totalCount":5,
   "cause":"Prueba de registro",
   "notes":"Registro manual desde prueba"
   }
   el backend guarda totalCount como 0.
   Se debe revisar DTO, servicio, controlador y entidad para aceptar correctamente totalCount, cause/observations y notes si aplica.

4. Más adelante implementar comandos de actuadores:
   Backend central → MQTT → Raspberry → respuesta MQTT → backend central.

## Forma de trabajar

Trabaja por pasos pequeños.

Primero revisa las clases involucradas.

No edites todo el proyecto.

Cuando propongas una solución, indica:

* archivo a modificar
* razón del cambio
* código exacto
* comando de prueba
* resultado esperado
