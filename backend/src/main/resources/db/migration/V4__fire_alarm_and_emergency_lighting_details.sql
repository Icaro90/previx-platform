CREATE TABLE IF NOT EXISTS fire_alarm_equipment_details (
    equipment_id BIGINT PRIMARY KEY,
    system_reference VARCHAR(240),
    area VARCHAR(240),
    circuit VARCHAR(240),
    address VARCHAR(240),
    manufacturer VARCHAR(240),
    model VARCHAR(240),
    serial_number VARCHAR(240),
    CONSTRAINT fk_fire_alarm_details_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE IF NOT EXISTS emergency_lighting_equipment_details (
    equipment_id BIGINT PRIMARY KEY,
    light_type VARCHAR(240),
    area VARCHAR(240),
    power_source VARCHAR(240),
    battery_technology VARCHAR(240),
    battery_installed_at DATE,
    observed_autonomy_minutes INTEGER,
    manufacturer VARCHAR(240),
    model VARCHAR(240),
    serial_number VARCHAR(240),
    CONSTRAINT fk_emergency_lighting_details_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);
