-- Time Capsule Messages: database schema (MySQL 8)
-- Run once:  mysql -u root -p -e "source schema.sql"

CREATE DATABASE IF NOT EXISTS timecapsule
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE timecapsule;

CREATE TABLE IF NOT EXISTS users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS capsules (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    title      VARCHAR(200) NOT NULL,
    body       TEXT         NOT NULL,
    unlock_at  DATETIME     NOT NULL,
    created_at DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_capsules_user_unlock (user_id, unlock_at),
    CONSTRAINT fk_capsules_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;
