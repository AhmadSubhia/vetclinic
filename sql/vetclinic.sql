-- Final normalized schema for the vetclinic assignment.
-- This script creates an empty schema; it does not delete existing data or insert sample rows.

CREATE DATABASE IF NOT EXISTS vetclinic
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vetclinic;

CREATE TABLE IF NOT EXISTS owner (
    owner_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS species (
    species_id INT AUTO_INCREMENT PRIMARY KEY,
    species_name VARCHAR(50) NOT NULL UNIQUE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS pet (
    pet_id INT AUTO_INCREMENT PRIMARY KEY,
    pet_name VARCHAR(100) NOT NULL,
    species_id INT NOT NULL,
    owner_id INT NOT NULL,
    CONSTRAINT fk_pet_species
        FOREIGN KEY (species_id) REFERENCES species(species_id),
    CONSTRAINT fk_pet_owner
        FOREIGN KEY (owner_id) REFERENCES owner(owner_id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS visit (
    visit_id INT AUTO_INCREMENT PRIMARY KEY,
    pet_id INT NOT NULL,
    visit_date DATE,
    diagnosis VARCHAR(255),
    fee DECIMAL(10, 2),
    CONSTRAINT fk_visit_pet
        FOREIGN KEY (pet_id) REFERENCES pet(pet_id),
    CONSTRAINT chk_visit_fee
        CHECK (fee IS NULL OR fee >= 0)
) ENGINE = InnoDB;
