-- Daily commute is not travel: a trip is a flight, a hotel and a train, while
-- getting to work every day is the metro, an auto, a ride-hailing app or your
-- own two-wheeler. They deserve separate budgets, so they get separate categories.
INSERT INTO categories (name) VALUES ('Commute') ON CONFLICT (name) DO NOTHING;

-- Cab and Fuel move from Travel to Commute, carrying their transactions with
-- them: the sub-category rows keep their ids, so nothing already filed is lost.
UPDATE sub_categories SET category_id = (SELECT id FROM categories WHERE name = 'Commute')
WHERE category_id = (SELECT id FROM categories WHERE name = 'Travel')
  AND name IN ('Cab', 'Fuel');

UPDATE transactions SET category_id = (SELECT id FROM categories WHERE name = 'Commute')
WHERE sub_category_id IN (
    SELECT id FROM sub_categories
    WHERE category_id = (SELECT id FROM categories WHERE name = 'Commute')
      AND name IN ('Cab', 'Fuel')
);

INSERT INTO sub_categories (category_id, name)
SELECT c.id, s.name
FROM categories c, (VALUES ('Metro'), ('Bus'), ('Auto'), ('Bike taxi'), ('Parking'), ('Servicing')) AS s(name)
WHERE c.name = 'Commute'
ON CONFLICT (category_id, name) DO NOTHING;

-- Travel keeps the trip itself.
INSERT INTO sub_categories (category_id, name)
SELECT c.id, 'Train' FROM categories c WHERE c.name = 'Travel'
ON CONFLICT (category_id, name) DO NOTHING;

-- Lunch ordered to the office is neither a restaurant nor home delivery.
INSERT INTO sub_categories (category_id, name)
SELECT c.id, 'Office order' FROM categories c WHERE c.name = 'Food'
ON CONFLICT (category_id, name) DO NOTHING;

-- The small daily UPI payments: tea, cigarettes, paan, a quick snack run.
-- Seeded only; nothing is auto-filed here yet, the user tags these themselves.
INSERT INTO categories (name) VALUES ('Tea & smokes') ON CONFLICT (name) DO NOTHING;
INSERT INTO sub_categories (category_id, name)
SELECT c.id, s.name
FROM categories c, (VALUES ('Tea'), ('Cigarettes'), ('Paan'), ('Snacks')) AS s(name)
WHERE c.name = 'Tea & smokes'
ON CONFLICT (category_id, name) DO NOTHING;
