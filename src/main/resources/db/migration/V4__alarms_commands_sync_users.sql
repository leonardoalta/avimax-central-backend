CREATE TABLE alarm_rules (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NULL REFERENCES galpones(id),
  name VARCHAR(255) NOT NULL,
  variable VARCHAR(255) NOT NULL,
  condition_type VARCHAR(100) NOT NULL,
  threshold DOUBLE PRECISION NOT NULL,
  unit VARCHAR(50),
  minimum_duration_seconds INTEGER,
  severity VARCHAR(50) NOT NULL,
  message TEXT,
  active BOOLEAN,
  created_at TIMESTAMP WITH TIME ZONE,
  updated_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE alarms (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  rule_id BIGINT NOT NULL REFERENCES alarm_rules(id),
  variable VARCHAR(255),
  detected_value DOUBLE PRECISION,
  threshold DOUBLE PRECISION,
  severity VARCHAR(50),
  message TEXT,
  status VARCHAR(50),
  activated_at TIMESTAMP WITH TIME ZONE,
  acknowledged_at TIMESTAMP WITH TIME ZONE,
  resolved_at TIMESTAMP WITH TIME ZONE,
  closed_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE alarm_events (
  id BIGSERIAL PRIMARY KEY,
  alarm_id BIGINT NOT NULL REFERENCES alarms(id),
  event_type VARCHAR(50),
  previous_status VARCHAR(50),
  new_status VARCHAR(50),
  description TEXT,
  event_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE actuator_control_commands (
  id BIGSERIAL PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  gateway_id BIGINT,
  actuator_type VARCHAR(50) NOT NULL,
  actuator_id BIGINT,
  action TEXT,
  reason TEXT,
  status VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE,
  dispatched_at TIMESTAMP WITH TIME ZONE,
  executed_at TIMESTAMP WITH TIME ZONE,
  response_message TEXT
);
CREATE INDEX idx_commands_galpon_status ON actuator_control_commands(galpon_id, status);

CREATE TABLE sync_events (
  id UUID PRIMARY KEY,
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  gateway_id BIGINT,
  source VARCHAR(50),
  event_type VARCHAR(100),
  entity_type VARCHAR(100),
  entity_id VARCHAR(100),
  version INTEGER,
  payload JSONB,
  status VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE,
  synced_at TIMESTAMP WITH TIME ZONE,
  applied_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_sync_events_galpon_status ON sync_events(galpon_id, status);

CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255),
  email VARCHAR(255) UNIQUE,
  password_hash VARCHAR(255),
  role VARCHAR(100),
  active BOOLEAN,
  created_at TIMESTAMP WITH TIME ZONE,
  updated_at TIMESTAMP WITH TIME ZONE
);
CREATE TABLE user_galpon_access (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  galpon_id BIGINT NOT NULL REFERENCES galpones(id),
  permission_level VARCHAR(100),
  created_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_user_access_user ON user_galpon_access(user_id);
