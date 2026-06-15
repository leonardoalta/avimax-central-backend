-- V1: core tables

CREATE TABLE galpones (
  id BIGSERIAL PRIMARY KEY,
  codigo VARCHAR(100) UNIQUE,
  nombre VARCHAR(255),
  ubicacion VARCHAR(255),
  responsable VARCHAR(255),
  capacidad_aves INTEGER,
  estado VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE,
  updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE gateways (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT REFERENCES galpones(id),
  gateway_code VARCHAR(255),
  nombre VARCHAR(255),
  tipo VARCHAR(100),
  ip_address VARCHAR(100),
  estado VARCHAR(50),
  ultima_conexion TIMESTAMP WITH TIME ZONE,
  created_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE sensores (
  id BIGSERIAL PRIMARY KEY,
  gateway_id BIGINT REFERENCES gateways(id),
  codigo VARCHAR(255),
  nombre VARCHAR(255),
  tipo VARCHAR(100),
  ubicacion VARCHAR(255),
  unidad VARCHAR(50),
  rango_min double precision,
  rango_max double precision,
  calibracion_offset double precision,
  estado VARCHAR(50),
  ultima_lectura TIMESTAMP WITH TIME ZONE,
  created_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE flocks (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT REFERENCES galpones(id),
  name VARCHAR(255),
  total_birds INTEGER,
  male_count INTEGER,
  female_count INTEGER,
  bird_lot VARCHAR(255),
  status VARCHAR(50),
  flock_date TIMESTAMP WITH TIME ZONE,
  started_at TIMESTAMP WITH TIME ZONE,
  ended_at TIMESTAMP WITH TIME ZONE,
  notes TEXT
);

-- Unique partial index: only one ACTIVE flock per galpon
CREATE UNIQUE INDEX uq_flock_active_by_galpon ON flocks (galpon_id) WHERE status = 'ACTIVE';

CREATE TABLE sensor_readings (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT REFERENCES galpones(id),
  flock_id BIGINT REFERENCES flocks(id),
  gateway_id BIGINT REFERENCES gateways(id),
  sensor_id BIGINT REFERENCES sensores(id),
  recorded_at TIMESTAMP WITH TIME ZONE,
  source_topic TEXT,
  temperature_c double precision,
  humidity_percent double precision,
  nh3_ppm double precision,
  created_at TIMESTAMP WITH TIME ZONE
);
