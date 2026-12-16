-- What the user did with a savings suggestion. Keys are stable per suggestion
-- (rule + subject, e.g. "category_overspend:category-3"), so a dismissed one
-- stays hidden and accept rates per rule can be measured.
CREATE TABLE suggestion_feedback (
    user_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    suggestion_key VARCHAR(160) NOT NULL,
    rule           VARCHAR(40) NOT NULL,
    action         VARCHAR(16) NOT NULL CHECK (action IN ('ACCEPTED', 'DISMISSED', 'DONE')),
    updated_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, suggestion_key)
);
