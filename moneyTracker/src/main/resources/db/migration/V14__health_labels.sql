-- Healthy / unhealthy spending.
--
-- Every sub-category carries a default label, and so does every category (for
-- transactions filed without a sub-category). A user can override the label of
-- any sub-category; transactions follow the effective label of where they're filed.

INSERT INTO sub_categories (category_id, name)
SELECT c.id, 'Supplements' FROM categories c WHERE c.name = 'Medical'
ON CONFLICT (category_id, name) DO NOTHING;

ALTER TABLE categories
    ADD COLUMN health VARCHAR(10) NOT NULL DEFAULT 'NEUTRAL'
        CHECK (health IN ('HEALTHY', 'UNHEALTHY', 'NEUTRAL'));
ALTER TABLE sub_categories
    ADD COLUMN health VARCHAR(10) NOT NULL DEFAULT 'NEUTRAL'
        CHECK (health IN ('HEALTHY', 'UNHEALTHY', 'NEUTRAL'));

-- Moderate defaults: smokes and snacks are unhealthy; tea, delivery and cafes stay neutral.
UPDATE categories SET health = 'HEALTHY' WHERE name = 'Medical';
UPDATE sub_categories s SET health = 'HEALTHY'
FROM categories c
WHERE s.category_id = c.id AND (
    c.name = 'Medical'
    OR (c.name = 'Sports & hobbies' AND s.name IN ('Gym', 'Sports'))
    OR (c.name = 'Food' AND s.name = 'Grocery'));
UPDATE sub_categories s SET health = 'UNHEALTHY'
FROM categories c
WHERE s.category_id = c.id AND c.name = 'Tea & smokes' AND s.name IN ('Cigarettes', 'Paan', 'Snacks');

CREATE TABLE user_health_labels (
    user_id         BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    sub_category_id BIGINT      NOT NULL REFERENCES sub_categories(id) ON DELETE CASCADE,
    label           VARCHAR(10) NOT NULL CHECK (label IN ('HEALTHY', 'UNHEALTHY', 'NEUTRAL')),
    updated_at      TIMESTAMP   NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, sub_category_id)
);
