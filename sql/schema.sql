CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(120),
    city VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS pet_reports (
    id VARCHAR(64) PRIMARY KEY,
    owner_id VARCHAR(64) NOT NULL,
    pet_name VARCHAR(100) NOT NULL,
    species VARCHAR(50) NOT NULL,
    breed VARCHAR(100) NOT NULL,
    color VARCHAR(100) NOT NULL,
    city VARCHAR(80) NOT NULL,
    last_seen_location VARCHAR(200) NOT NULL,
    last_seen_date VARCHAR(40) NOT NULL,
    description TEXT NOT NULL,
    contact_phone VARCHAR(30) NOT NULL,
    image_path VARCHAR(255),
    latitude DOUBLE,
    longitude DOUBLE,
    status VARCHAR(20) NOT NULL,
    tags_json TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS sightings (
    id VARCHAR(64) PRIMARY KEY,
    report_id VARCHAR(64) NOT NULL,
    reporter_name VARCHAR(100) NOT NULL,
    location VARCHAR(200) NOT NULL,
    city VARCHAR(80) NOT NULL,
    seen_at VARCHAR(40) NOT NULL,
    notes TEXT NOT NULL,
    confidence_level INT NOT NULL,
    FOREIGN KEY (report_id) REFERENCES pet_reports(id)
);
