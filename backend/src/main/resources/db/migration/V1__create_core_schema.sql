CREATE TABLE users (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMINISTRATOR', 'WHOLESALER', 'PHARMACY_OWNER')),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'PENDING', 'REJECTED', 'SUSPENDED'))
);

CREATE TABLE wholesalers (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    address VARCHAR(255),
    license_number VARCHAR(100),
    verification_status VARCHAR(20) NOT NULL,
    verification_notes TEXT,
    PRIMARY KEY (id),
    CONSTRAINT uq_wholesalers_user UNIQUE (user_id),
    CONSTRAINT fk_wholesalers_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_wholesalers_verification
        CHECK (verification_status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED'))
);

CREATE TABLE pharmacies (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    pharmacy_name VARCHAR(200) NOT NULL,
    address VARCHAR(255),
    license_number VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT uq_pharmacies_user UNIQUE (user_id),
    CONSTRAINT fk_pharmacies_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE medicines (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    generic_name VARCHAR(150) NOT NULL,
    brand_name VARCHAR(150),
    strength VARCHAR(50),
    dosage_form VARCHAR(50),
    manufacturer VARCHAR(150),
    PRIMARY KEY (id)
);

CREATE TABLE medicine_listings (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    wholesaler_id BIGINT UNSIGNED NOT NULL,
    medicine_id BIGINT UNSIGNED NOT NULL,
    quantity DECIMAL(12,2) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    expiry_date DATE NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_listings_wholesaler FOREIGN KEY (wholesaler_id) REFERENCES wholesalers(id),
    CONSTRAINT fk_listings_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(id),
    CONSTRAINT chk_listing_quantity CHECK (quantity > 0),
    CONSTRAINT chk_listing_price CHECK (price >= 0),
    CONSTRAINT chk_listing_status
        CHECK (status IN ('ACTIVE', 'UNAVAILABLE', 'REMOVED'))
);
