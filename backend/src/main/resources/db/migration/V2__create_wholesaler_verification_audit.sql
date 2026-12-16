CREATE TABLE wholesaler_verification_events (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    wholesaler_id BIGINT UNSIGNED NOT NULL,
    administrator_id BIGINT UNSIGNED NOT NULL,
    previous_status VARCHAR(20) NOT NULL,
    new_status VARCHAR(20) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_verification_events_wholesaler
        FOREIGN KEY (wholesaler_id) REFERENCES wholesalers(id),
    CONSTRAINT fk_verification_events_administrator
        FOREIGN KEY (administrator_id) REFERENCES users(id),
    CONSTRAINT chk_verification_event_previous
        CHECK (previous_status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED')),
    CONSTRAINT chk_verification_event_new
        CHECK (new_status IN ('APPROVED', 'REJECTED', 'SUSPENDED')),
    INDEX idx_verification_events_wholesaler (wholesaler_id, created_at)
);
