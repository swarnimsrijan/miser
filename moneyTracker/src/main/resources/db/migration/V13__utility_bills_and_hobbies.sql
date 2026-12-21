-- Utility bills beyond electricity: piped or cylinder gas, and water.
INSERT INTO sub_categories (category_id, name)
SELECT c.id, s.name
FROM categories c, (VALUES ('Gas'), ('Water')) AS s(name)
WHERE c.name = 'Bills'
ON CONFLICT (category_id, name) DO NOTHING;

-- What you do for fun or fitness: the gym, a game of badminton, a pottery class.
INSERT INTO categories (name) VALUES ('Sports & hobbies') ON CONFLICT (name) DO NOTHING;
INSERT INTO sub_categories (category_id, name)
SELECT c.id, s.name
FROM categories c, (VALUES ('Gym'), ('Sports'), ('Hobbies'), ('Classes'), ('Gear')) AS s(name)
WHERE c.name = 'Sports & hobbies'
ON CONFLICT (category_id, name) DO NOTHING;
