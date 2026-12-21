-- Wallets are accounts held with a wallet provider instead of a bank.
ALTER TABLE banks ADD COLUMN kind VARCHAR(10) NOT NULL DEFAULT 'BANK' CHECK (kind IN ('BANK', 'WALLET'));
INSERT INTO banks (name, country, kind) VALUES
    ('Paytm Wallet', 'IN', 'WALLET'),
    ('Amazon Pay', 'IN', 'WALLET'),
    ('PhonePe Wallet', 'IN', 'WALLET'),
    ('MobiKwik', 'IN', 'WALLET'),
    ('Freecharge', 'IN', 'WALLET'),
    ('Other wallet', 'IN', 'WALLET')
ON CONFLICT (name) DO NOTHING;

-- A user's UPI IDs (VPAs), each paying from one bank account, wallet or credit card.
CREATE TABLE upi_ids (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    handle         VARCHAR(100) NOT NULL,
    app            VARCHAR(40),
    account_id     BIGINT REFERENCES accounts(id) ON DELETE CASCADE,
    credit_card_id BIGINT REFERENCES credit_cards(id) ON DELETE CASCADE,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, handle),
    CHECK ((account_id IS NULL) <> (credit_card_id IS NULL))
);
CREATE INDEX idx_upi_ids_user ON upi_ids(user_id);
