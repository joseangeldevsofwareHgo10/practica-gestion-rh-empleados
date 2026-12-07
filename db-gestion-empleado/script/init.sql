CREATE DATABASE IF NOT EXISTS db_gestion_rh
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_gestion_rh;

-- Crear tabla de empleados
CREATE TABLE IF NOT EXISTS employees (
  id INT AUTO_INCREMENT PRIMARY KEY,
  first_name VARCHAR(100) NOT NULL,
  middle_name VARCHAR(100) NULL,
  last_name VARCHAR(100) NOT NULL,
  second_last_name VARCHAR(100) NULL,
  age INT NOT NULL,
  gender VARCHAR(10) NOT NULL, -- Sexo
  birth_date DATE NOT NULL,
  position VARCHAR(150) NOT NULL, 
  hire_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;