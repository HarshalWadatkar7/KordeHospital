-- Korde Multispeciality Hospital - Cloud & Local MySQL Schema
-- Compatible with MySQL 8.0+, XAMPP MySQL/MariaDB, and TiDB Cloud (Starter)

CREATE DATABASE IF NOT EXISTS kordehospital;
USE kordehospital;

CREATE TABLE IF NOT EXISTS admin_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Default Admin Login: username = admin | password = admin123
INSERT IGNORE INTO admin_users (username, password_hash)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(150) NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    email VARCHAR(150),
    doctor VARCHAR(150) NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    reason TEXT,
    status VARCHAR(50) DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(150) NOT NULL,
    guardian_name VARCHAR(150) NOT NULL,
    age DOUBLE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    blood_group VARCHAR(20),
    weight DOUBLE NOT NULL,
    address TEXT NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    allergies TEXT,
    medical_history TEXT,
    current_problem TEXT,
    selected_doctor VARCHAR(150) NOT NULL,
    patient_category VARCHAR(30) DEFAULT 'Adult',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS medical_visits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    visit_date DATE NOT NULL,
    diagnosis TEXT,
    prescription TEXT,
    doctor_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient_visit FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS hospital_blogs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(150),
    category VARCHAR(100),
    read_time VARCHAR(50),
    excerpt TEXT,
    content LONGTEXT,
    image_url VARCHAR(500),
    status VARCHAR(50) DEFAULT 'Published',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS hospital_services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    subtitle VARCHAR(255),
    icon VARCHAR(100),
    description TEXT,
    badge VARCHAR(100),
    status VARCHAR(50) DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS hospital_gallery (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    category VARCHAR(100),
    caption TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE OR REPLACE VIEW pediatric_patients AS
SELECT * FROM patients WHERE age < 18.0 OR patient_category = 'Pediatric';

CREATE OR REPLACE VIEW adult_patients AS
SELECT * FROM patients WHERE age >= 18.0 OR patient_category = 'Adult';
