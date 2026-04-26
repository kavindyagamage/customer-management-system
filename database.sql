-- DDL (Data Definition Language)
CREATE DATABASE IF NOT EXISTS customer_management;
USE customer_management;

-- Country table
CREATE TABLE country (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- City table
CREATE TABLE city (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    country_id BIGINT NOT NULL,
    FOREIGN KEY (country_id) REFERENCES country(id),
    UNIQUE KEY unique_city_country (name, country_id)
);

-- Customer table
CREATE TABLE customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    date_of_birth DATE NOT NULL,
    nic_number VARCHAR(20) NOT NULL UNIQUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Customer mobile numbers (multiple)
CREATE TABLE customer_mobile (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    mobile_number VARCHAR(15) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE
);

-- Address table
CREATE TABLE address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city_id BIGINT NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE,
    FOREIGN KEY (city_id) REFERENCES city(id)
);

-- Family relationship (customer can have family members who are also customers)
CREATE TABLE family_relationship (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    family_member_id BIGINT NOT NULL,
    relationship_type VARCHAR(50),
    FOREIGN KEY (customer_id) REFERENCES customer(id),
    FOREIGN KEY (family_member_id) REFERENCES customer(id),
    UNIQUE KEY unique_relationship (customer_id, family_member_id)
);

-- DML (Data Manipulation Language) - Sample master data
INSERT INTO country (name) VALUES 
('Sri Lanka'), ('USA'), ('UK'), ('India'), ('Canada');

INSERT INTO city (name, country_id) VALUES 
('Colombo', 1), ('Kandy', 1), ('Galle', 1),
('New York', 2), ('Los Angeles', 2), ('London', 3),
('Mumbai', 4), ('Delhi', 4), ('Toronto', 5), ('Vancouver', 5);