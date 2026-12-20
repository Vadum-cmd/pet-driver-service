CREATE TABLE IF NOT EXISTS drivers (
	id UUID PRIMARY KEY,
	email VARCHAR(255) NOT NULL UNIQUE,
	password_hash VARCHAR(255) NOT NULL,
	first_name VARCHAR(255) NOT NULL,
	last_name VARCHAR(255) NOT NULL,
	phone VARCHAR(20) NOT NULL UNIQUE,
	license_number VARCHAR(255) NOT NULL UNIQUE,
	rating NUMERIC(3, 2) NOT NULL DEFAULT 5.0
		CHECK(rating >= 0.0 AND rating <= 5.0),
	is_online BOOLEAN NOT NULL DEFAULT false,
	current_lat DECIMAL(9, 6),
	current_lng DECIMAL(9, 6),
	verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
		CHECK(verification_status in ('PENDING', 'VERIFIED', 'REJECTED')),
	created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vehicles (
	id UUID PRIMARY KEY,
	driver_id UUID NOT NULL UNIQUE,
	brand VARCHAR(255) NOT NULL,
	model VARCHAR(255) NOT NULL,
	color VARCHAR(255) NOT NULL,
	plate_number VARCHAR(255) NOT NULL UNIQUE,
	car_class VARCHAR(20) NOT NULL DEFAULT 'ECONOMY'
		CHECK(car_class in ('ECONOMY', 'COMFORT', 'BUSINESS')),
	
	CONSTRAINT fk_vehicles_driver
        FOREIGN KEY (driver_id)
        REFERENCES drivers (id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS driver_documents (
	id UUID PRIMARY KEY,
	driver_id UUID NOT NULL,
	doc_type VARCHAR(20) NOT NULL DEFAULT 'LICENSE'
		CHECK(doc_type in ('LICENSE', 'INSURANCE', 'TECH_PASSPORT')),
	document_url VARCHAR(255) NOT NULL,
	status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
		CHECK(status in ('PENDING', 'APPROVED')),
	
	CONSTRAINT fk_driver_documents_driver
        FOREIGN KEY (driver_id)
        REFERENCES drivers (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_driver_documents_driver_id ON driver_documents(driver_id);
