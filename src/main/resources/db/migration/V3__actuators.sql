CREATE TABLE extractors (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  name VARCHAR(255),
  code_name VARCHAR(255),
  estado VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE extractor_programming (
  id BIGSERIAL PRIMARY KEY,
  actuator_id BIGINT NOT NULL REFERENCES extractors(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  trigger_condition TEXT,
  action TEXT,
  active BOOLEAN,
  version INTEGER,
  origin VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE extractor_programming_history (
  id BIGSERIAL PRIMARY KEY,
  actuator_id BIGINT NOT NULL REFERENCES extractors(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  change_type VARCHAR(50),
  previous_value JSONB,
  new_value JSONB,
  origin VARCHAR(50),
  changed_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE criadoras (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  name VARCHAR(255),
  code_name VARCHAR(255),
  estado VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE criadora_programming (
  id BIGSERIAL PRIMARY KEY,
  actuator_id BIGINT NOT NULL REFERENCES criadoras(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  trigger_condition TEXT,
  action TEXT,
  active BOOLEAN,
  version INTEGER,
  origin VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE criadora_programming_history (
  id BIGSERIAL PRIMARY KEY,
  actuator_id BIGINT NOT NULL REFERENCES criadoras(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  change_type VARCHAR(50),
  previous_value JSONB,
  new_value JSONB,
  origin VARCHAR(50),
  changed_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE bombas (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  name VARCHAR(255),
  code_name VARCHAR(255),
  estado VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE bomba_programming (
  id BIGSERIAL PRIMARY KEY,
  actuator_id BIGINT NOT NULL REFERENCES bombas(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  trigger_condition TEXT,
  action TEXT,
  active BOOLEAN,
  version INTEGER,
  origin VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE bomba_programming_history (
  id BIGSERIAL PRIMARY KEY,
  actuator_id BIGINT NOT NULL REFERENCES bombas(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  change_type VARCHAR(50),
  previous_value JSONB,
  new_value JSONB,
  origin VARCHAR(50),
  changed_at TIMESTAMP WITH TIME ZONE
);
