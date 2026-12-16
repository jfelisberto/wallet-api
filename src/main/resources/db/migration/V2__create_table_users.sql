CREATE TABLE users (
    id VARCHAR2(36) PRIMARY KEY,
    name VARCHAR2(255) NOT NULL,
    email VARCHAR2(155) NOT NULL,
    password VARCHAR2(255) NOT NULL,
    admin NUMBER(1) DEFAULT 0 NOT NULL,
    active NUMBER(1) DEFAULT 1 NOT NULL,
    avatar VARCHAR2(2048) DEFAULT NULL,
    email_verified_at TIMESTAMP WITH TIME ZONE,
    version NUMBER(19) DEFAULT 0 NOT NULL,
    created_by VARCHAR2(36),
    updated_by VARCHAR2(36),
    deleted_by VARCHAR2(36),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE
);

CREATE UNIQUE INDEX idx_users_email_active
ON users (CASE WHEN deleted_at IS NULL THEN email END);
