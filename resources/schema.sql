-- DebtorsLedger V2 Database Schema

-- Drop existing tables if they exist
# DROP TABLE IF EXISTS transactions;
# DROP TABLE IF EXISTS debts;
# DROP TABLE IF EXISTS clients;

-- 1. Clients Table
CREATE TABLE clients (
                         client_id BIGINT PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         contact VARCHAR(100),
                         email VARCHAR(255),
                         registration_date DATE NOT NULL,
                         notes TEXT,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         INDEX idx_client_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Debts Table
CREATE TABLE debts (
                       debt_id BIGINT PRIMARY KEY,
                       client_id BIGINT NOT NULL,
                       description VARCHAR(255),
                       principal_amount DECIMAL(15, 2) NOT NULL,
                       current_balance DECIMAL(15, 2) NOT NULL,
                       interest_rate DECIMAL(5, 4) NOT NULL,
                       start_date DATE NOT NULL,
                       due_date DATE,
                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE,
                       INDEX idx_debt_client (client_id),
                       INDEX idx_debt_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Transactions Table
CREATE TABLE transactions (
                              transaction_id BIGINT PRIMARY KEY,
                              debt_id BIGINT NOT NULL,
                              transaction_type VARCHAR(20) NOT NULL,
                              amount DECIMAL(15, 2) NOT NULL,
                              transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              description VARCHAR(500),
                              reference_number VARCHAR(100),
                              balance_after DECIMAL(15, 2),
                              FOREIGN KEY (debt_id) REFERENCES debts(debt_id) ON DELETE CASCADE,
                              INDEX idx_transaction_debt (debt_id),
                              INDEX idx_transaction_date (transaction_date),
                              INDEX idx_transaction_type (transaction_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;