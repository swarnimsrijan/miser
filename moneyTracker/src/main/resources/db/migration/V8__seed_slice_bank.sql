-- slice credit cards (statements parsed by SliceCreditCardLayout).
INSERT INTO banks (name, country) VALUES ('slice', 'IN') ON CONFLICT (name) DO NOTHING;
