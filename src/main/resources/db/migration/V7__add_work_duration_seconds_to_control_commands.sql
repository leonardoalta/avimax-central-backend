ALTER TABLE actuator_control_commands
    ADD COLUMN IF NOT EXISTS work_duration_seconds INTEGER;
