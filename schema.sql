-- ==================== DATABASE CREATION ====================

CREATE DATABASE IF NOT EXISTS smart_campus_java
CHARACTER SET utf8mb4;

USE smart_campus_java;


-- ==================== USERS TABLE ====================

CREATE TABLE IF NOT EXISTS users (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    role ENUM(
        'STUDENT',
        'STAFF',
        'ADMIN'
    ) NOT NULL DEFAULT 'STUDENT',

    department VARCHAR(80)
);


-- ==================== TICKETS TABLE ====================

CREATE TABLE IF NOT EXISTS tickets (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,

    title VARCHAR(150) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    category VARCHAR(80) NOT NULL,
    department VARCHAR(80) NOT NULL,

    building VARCHAR(100) NOT NULL,
    floor VARCHAR(30) NOT NULL,
    room VARCHAR(50) NOT NULL,
    equipment VARCHAR(100) NOT NULL,

    priority ENUM(
        'LOW',
        'MEDIUM',
        'HIGH',
        'CRITICAL'
    ) NOT NULL,

    status ENUM(
        'OPEN',
        'IN_PROGRESS',
        'RESOLVED'
    ) NOT NULL DEFAULT 'OPEN',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (student_id) REFERENCES users(id)
);


-- ==================== DEPARTMENT REQUESTS TABLE ====================

CREATE TABLE IF NOT EXISTS department_requests (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    staff_id BIGINT NOT NULL,

    old_department VARCHAR(80) NOT NULL,
    requested_department VARCHAR(80) NOT NULL,
    reason VARCHAR(500) NOT NULL,

    status ENUM(
        'PENDING',
        'APPROVED',
        'REJECTED'
    ) DEFAULT 'PENDING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (staff_id) REFERENCES users(id)
);