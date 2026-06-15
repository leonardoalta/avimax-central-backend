-- Demo seed data for local testing

INSERT INTO galpones (id, codigo, nombre, ubicacion, responsable, capacidad_aves, estado, created_at, updated_at)
VALUES (1, 'G-01', 'Galpón 1', 'Sitio demo', 'Admin demo', 10000, 'ACTIVO', now(), now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO gateways (id, galpon_id, gateway_code, nombre, tipo, ip_address, estado, ultima_conexion, created_at)
VALUES (1, 1, 'raspi5-galpon-01', 'Raspberry Galpón 1', 'RASPBERRY_PI', '192.168.1.50', 'SIN_DATOS', now(), now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO sensores (id, gateway_id, codigo, nombre, tipo, ubicacion, unidad, rango_min, rango_max, calibracion_offset, estado, ultima_lectura, created_at)
VALUES
  (1, 1, 'ambiente_1_temperatura', 'Ambiente 1 Temperatura', 'TEMPERATURA', 'Centro galpón', '°C', 0, 50, 0, 'ACTIVO', now(), now()),
  (2, 1, 'ambiente_1_humedad', 'Ambiente 1 Humedad', 'HUMEDAD', 'Centro galpón', '%', 0, 100, 0, 'ACTIVO', now(), now()),
  (3, 1, 'ambiente_1_nh3', 'Ambiente 1 NH3', 'NH3', 'Centro galpón', 'ppm', 0, 100, 0, 'ACTIVO', now(), now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO flocks (id, galpon_id, name, total_birds, male_count, female_count, bird_lot, status, flock_date, started_at, ended_at, notes)
VALUES (1, 1, 'Lote Demo Junio 2026', 10000, 5000, 5000, 'LOT-2026-06', 'ACTIVE', now(), now(), NULL, 'Parvada activa de demostración')
ON CONFLICT (id) DO NOTHING;

INSERT INTO alarm_rules (id, galpon_id, name, variable, condition_type, threshold, unit, minimum_duration_seconds, severity, message, active, created_at, updated_at)
VALUES
  (1, 1, 'Temperatura alta', 'TEMPERATURA', 'MAYOR_QUE', 35, '°C', 60, 'ALTA', 'Temperatura superior al umbral', true, now(), now()),
  (2, 1, 'Humedad alta', 'HUMEDAD', 'MAYOR_QUE', 75, '%', 60, 'MEDIA', 'Humedad superior al umbral', true, now(), now()),
  (3, 1, 'Amoniaco alto', 'NH3', 'MAYOR_QUE', 15, 'ppm', 60, 'CRITICA', 'Amoniaco superior al umbral', true, now(), now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO extractors (id, galpon_id, name, code_name, estado, created_at)
VALUES (1, 1, 'Extractor principal', 'EXT-01', 'OFF', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO criadoras (id, galpon_id, name, code_name, estado, created_at)
VALUES (1, 1, 'Criadora principal', 'CRI-01', 'OFF', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO bombas (id, galpon_id, name, code_name, estado, created_at)
VALUES (1, 1, 'Bomba principal', 'BOM-01', 'OFF', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO extractor_programming (id, actuator_id, galpon_id, trigger_condition, action, active, version, origin, updated_at)
VALUES (1, 1, 1, 'TEMPERATURA>35', 'ON', true, 1, 'CENTRAL', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO criadora_programming (id, actuator_id, galpon_id, trigger_condition, action, active, version, origin, updated_at)
VALUES (1, 1, 1, 'TEMPERATURA<26', 'ON', true, 1, 'CENTRAL', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO bomba_programming (id, actuator_id, galpon_id, trigger_condition, action, active, version, origin, updated_at)
VALUES (1, 1, 1, 'HUMEDAD>75', 'ON', true, 1, 'CENTRAL', now())
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('galpones','id'), (SELECT COALESCE(MAX(id), 1) FROM galpones));
SELECT setval(pg_get_serial_sequence('gateways','id'), (SELECT COALESCE(MAX(id), 1) FROM gateways));
SELECT setval(pg_get_serial_sequence('sensores','id'), (SELECT COALESCE(MAX(id), 1) FROM sensores));
SELECT setval(pg_get_serial_sequence('flocks','id'), (SELECT COALESCE(MAX(id), 1) FROM flocks));
SELECT setval(pg_get_serial_sequence('alarm_rules','id'), (SELECT COALESCE(MAX(id), 1) FROM alarm_rules));
SELECT setval(pg_get_serial_sequence('extractors','id'), (SELECT COALESCE(MAX(id), 1) FROM extractors));
SELECT setval(pg_get_serial_sequence('criadoras','id'), (SELECT COALESCE(MAX(id), 1) FROM criadoras));
SELECT setval(pg_get_serial_sequence('bombas','id'), (SELECT COALESCE(MAX(id), 1) FROM bombas));
SELECT setval(pg_get_serial_sequence('extractor_programming','id'), (SELECT COALESCE(MAX(id), 1) FROM extractor_programming));
SELECT setval(pg_get_serial_sequence('criadora_programming','id'), (SELECT COALESCE(MAX(id), 1) FROM criadora_programming));
SELECT setval(pg_get_serial_sequence('bomba_programming','id'), (SELECT COALESCE(MAX(id), 1) FROM bomba_programming));
