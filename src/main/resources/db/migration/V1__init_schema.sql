-- V1__init_schema.sql
-- Creates user + role + join + refresh token + audit tables

CREATE DATABASE IF NOT EXISTS disney_auth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE disney_auth;

-- Roles
# CREATE TABLE IF NOT EXISTS roles
# (
#     id          BIGINT AUTO_INCREMENT PRIMARY KEY,
#     name        VARCHAR(50) NOT NULL UNIQUE,
#     description VARCHAR(255),
#     created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
# ) ENGINE = InnoDB;

-- Users
CREATE TABLE IF NOT EXISTS users
(
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    email                 VARCHAR(255) NOT NULL UNIQUE,
    name                  VARCHAR(255),
    password_hash         VARCHAR(255) NOT NULL,
    enabled               BOOLEAN      NOT NULL DEFAULT TRUE,
    locked                BOOLEAN      NOT NULL DEFAULT FALSE,
    failed_login_attempts INT          NOT NULL DEFAULT 0,
    last_failed_login_at  DATETIME     NULL,
    last_login_at         DATETIME     NULL,
    created_at            TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE = InnoDB;

-- User <-> Role
# CREATE TABLE IF NOT EXISTS user_roles
# (
#     user_id     BIGINT NOT NULL,
#     role_id     BIGINT NOT NULL,
#     assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
#     PRIMARY KEY (user_id, role_id),
#     FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
#     FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
# ) ENGINE = InnoDB;

-- Refresh tokens (for refresh-token flow, optional)
# CREATE TABLE IF NOT EXISTS refresh_tokens
# (
#     id          BIGINT AUTO_INCREMENT PRIMARY KEY,
#     user_id     BIGINT       NOT NULL,
#     token_hash  VARCHAR(255) NOT NULL,
#     issued_at   TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,
#     expires_at  TIMESTAMP    NOT NULL,
#     revoked     BOOLEAN      NOT NULL DEFAULT FALSE,
#     device_info VARCHAR(512),
#     FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
#     INDEX idx_refresh_user (user_id)
# ) ENGINE = InnoDB;

-- Audit events (append-only)
# CREATE TABLE IF NOT EXISTS auth_audit
# (
#     id            BIGINT AUTO_INCREMENT PRIMARY KEY,
#     user_id       BIGINT       NULL,
#     event_type    VARCHAR(100) NOT NULL, -- e.g., REGISTER, LOGIN_SUCCESS, LOGIN_FAIL, PASSWORD_RESET
#     event_payload JSON         NULL,
#     created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
#     FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
#     INDEX (event_type),
#     INDEX (created_at)
# ) ENGINE = InnoDB;
