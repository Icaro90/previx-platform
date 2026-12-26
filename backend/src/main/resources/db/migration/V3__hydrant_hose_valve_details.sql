CREATE TABLE IF NOT EXISTS hydrant_equipment_details (
    equipment_id BIGINT PRIMARY KEY,
    point_number VARCHAR(240),
    system_reference VARCHAR(240),
    cabinet_description VARCHAR(240),
    components_description VARCHAR(240),
    CONSTRAINT fk_hydrant_details_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE IF NOT EXISTS fire_hose_equipment_details (
    equipment_id BIGINT PRIMARY KEY,
    manufacturer VARCHAR(240),
    model VARCHAR(240),
    hose_type VARCHAR(240),
    diameter VARCHAR(240),
    length_meters VARCHAR(240),
    manufactured_at DATE,
    coupling_description VARCHAR(240),
    condition_description VARCHAR(240),
    CONSTRAINT fk_fire_hose_details_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE IF NOT EXISTS valve_equipment_details (
    equipment_id BIGINT PRIMARY KEY,
    valve_type VARCHAR(240),
    manufacturer VARCHAR(240),
    model VARCHAR(240),
    nominal_diameter VARCHAR(240),
    actuation_description VARCHAR(240),
    condition_description VARCHAR(240),
    CONSTRAINT fk_valve_details_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);
