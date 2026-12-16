CREATE TABLE accounts (
    id VARCHAR2(36) PRIMARY KEY,
    holder_name VARCHAR2(150) NOT NULL,
    document VARCHAR2(20) NOT NULL,
    balance NUMBER(19, 2) DEFAULT 0.00 NOT NULL,
    version NUMBER(19) DEFAULT 0 NOT NULL,
    created_by VARCHAR2(36),
    updated_by VARCHAR2(36),
    deleted_by VARCHAR2(36),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE
);

CREATE UNIQUE INDEX idx_accounts_document_active
ON accounts (CASE WHEN deleted_at IS NULL THEN document END);
