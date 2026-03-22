-- DebtorsLedger V2 Database Schema
CREATE DATABASE IF EXISTS ledger_db;

USE ledger_db;

CREATE TABLE IF NOT EXISTS clients (
    client_id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    contact VARCHAR(100),
    email VARCHAR(255),
    registration_date DATE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_client_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS debts (
    debt_id BIGINT PRIMARY KEY,
    client_id BIGINT NOT NULL,
    description VARCHAR(255),
    principal_amount DECIMAL(15, 2) NOT NULL,
    current_balance DECIMAL(15, 2) NOT NULL,
    interest_rate DECIMAL(5, 4) NOT NULL,
    start_date DATE NOT NULL,
    due_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_debts_client
        FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE,
    INDEX idx_debt_client (client_id),
    INDEX idx_debt_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT PRIMARY KEY,
    debt_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(500),
    reference_number VARCHAR(100),
    balance_after DECIMAL(15, 2),
    CONSTRAINT fk_transactions_debt
    FOREIGN KEY (debt_id) REFERENCES debts(debt_id) ON DELETE CASCADE,
    INDEX idx_transaction_debt (debt_id),
    INDEX idx_transaction_date (transaction_date),
    INDEX idx_transaction_type (transaction_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


ALTER TABLE transactions
  ADD COLUMN is_deleted TINYINT(1) NOT NULL DEFAULT 0,
  ADD COLUMN deleted_at TIMESTAMP NULL DEFAULT NULL,
  ADD COLUMN deleted_reason VARCHAR(255) NULL,
  ADD INDEX idx_tx_is_deleted (is_deleted);

  SET @idx := (
  SELECT COUNT(*)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'transactions'
    AND index_name = 'idx_tx_debt_non_deleted_date'
);

SET @sql := IF(@idx = 0,
  'CREATE INDEX idx_tx_debt_non_deleted_date ON transactions (debt_id, is_deleted, transaction_date)',
  'SELECT ''index already exists''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

--CREATE INDEX IF NOT EXISTS idx_tx_debt_non_deleted_date
--  ON transactions (debt_id, is_deleted, transaction_date);
