-- A user's own "this payee is always X" rules. The pattern is normalized text
-- (lower-case letters, digits, single spaces) matched at a word start inside a
-- transaction's description, so one rule covers the payee whether it was paid
-- by UPI, card or from another bank.
CREATE TABLE payee_rules (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    pattern         VARCHAR(120) NOT NULL,
    category_id     BIGINT NOT NULL REFERENCES categories(id),
    sub_category_id BIGINT REFERENCES sub_categories(id),
    brand           VARCHAR(60),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, pattern)
);

-- Brand behind a payee (e.g. Zomato for its payment entity), shown as a third level.
ALTER TABLE transactions ADD COLUMN brand VARCHAR(60);
