-- Initial courts (runs only if courts table is empty)
INSERT INTO court (name, surface, indoor, price_per_hour, active)
SELECT 'Kort 1', 'CLAY', false, 60.00, true
WHERE NOT EXISTS (SELECT 1 FROM court WHERE name = 'Kort 1');

INSERT INTO court (name, surface, indoor, price_per_hour, active)
SELECT 'Kort 2', 'HARD', false, 50.00, true
WHERE NOT EXISTS (SELECT 1 FROM court WHERE name = 'Kort 2');

INSERT INTO court (name, surface, indoor, price_per_hour, active)
SELECT 'Kort 3', 'GRASS', false, 70.00, true
WHERE NOT EXISTS (SELECT 1 FROM court WHERE name = 'Kort 3');

INSERT INTO court (name, surface, indoor, price_per_hour, active)
SELECT 'Kort 4 (Hala)', 'HARD', true, 90.00, true
WHERE NOT EXISTS (SELECT 1 FROM court WHERE name = 'Kort 4 (Hala)');
