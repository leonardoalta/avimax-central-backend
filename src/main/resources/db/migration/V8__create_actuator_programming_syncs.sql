CREATE TABLE IF NOT EXISTS actuator_programming_syncs (
    id                      BIGSERIAL PRIMARY KEY,
    galpon_id               BIGINT        NOT NULL,
    gateway_id              BIGINT,
    actuator_type           VARCHAR(20)   NOT NULL,
    actuator_id             BIGINT        NOT NULL,
    temperature_on          DOUBLE PRECISION NOT NULL,
    temperature_off         DOUBLE PRECISION NOT NULL,
    work_duration_seconds   INTEGER,
    status                  VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    message                 TEXT,
    created_at              TIMESTAMPTZ   NOT NULL,
    sent_at                 TIMESTAMPTZ,
    applied_at              TIMESTAMPTZ
);
