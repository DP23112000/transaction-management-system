CREATE TABLE transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,

    user_id VARCHAR(100) NOT NULL,

    amount DECIMAL(19, 2) NOT NULL,

    type VARCHAR(10) NOT NULL,

    status VARCHAR(10) NOT NULL,

    transaction_date DATETIME(6) NOT NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_transactions PRIMARY KEY (id),

    CONSTRAINT chk_transaction_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transaction_type
        CHECK (type IN ('CREDIT', 'DEBIT')),

    CONSTRAINT chk_transaction_status
        CHECK (status IN ('SUCCESS', 'FAILED')),

    INDEX idx_transactions_user_date
        (user_id, transaction_date, id),

    INDEX idx_transactions_user_type_date
        (user_id, type, transaction_date, id)
);
