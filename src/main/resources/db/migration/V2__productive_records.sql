CREATE TABLE mortality_records (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  flock_id BIGINT NOT NULL REFERENCES flocks(id),
  record_date DATE NOT NULL,
  age_days INTEGER,
  male_count INTEGER,
  female_count INTEGER,
  total_count INTEGER,
  observations TEXT,
  origin VARCHAR(50),
  sync_status VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_mortality_galpon_date ON mortality_records(galpon_id, record_date DESC);

CREATE TABLE weight_records (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  flock_id BIGINT NOT NULL REFERENCES flocks(id),
  sampled_birds_count INTEGER,
  average_weight DOUBLE PRECISION,
  age_days INTEGER,
  record_date DATE,
  gender VARCHAR(50),
  location VARCHAR(255),
  origin VARCHAR(50),
  sync_status VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_weight_galpon_date ON weight_records(galpon_id, record_date DESC);

CREATE TABLE consumption_records (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  flock_id BIGINT NOT NULL REFERENCES flocks(id),
  consumption_date DATE NOT NULL,
  water_liters DOUBLE PRECISION,
  food_kg DOUBLE PRECISION,
  origin VARCHAR(50),
  sync_status VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_consumption_galpon_date ON consumption_records(galpon_id, consumption_date DESC);
