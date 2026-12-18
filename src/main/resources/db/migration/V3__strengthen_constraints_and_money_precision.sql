UPDATE usuarios
SET email = LOWER(TRIM(email))
WHERE email IS NOT NULL;

ALTER TABLE usuarios
    ADD CONSTRAINT uk_usuarios_email UNIQUE (email);

ALTER TABLE cabanas
    ALTER COLUMN preco SET DATA TYPE DECIMAL(12, 2);

ALTER TABLE reservas
    ALTER COLUMN preco_total SET DATA TYPE DECIMAL(12, 2);

CREATE INDEX ix_reservas_cabana_status_dates
    ON reservas (cabana_id, status, data_check_in, data_check_out);

CREATE INDEX ix_reservas_usuario
    ON reservas (usuario_id);
