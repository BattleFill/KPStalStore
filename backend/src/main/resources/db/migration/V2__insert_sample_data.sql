-- Insert sample items for Stalcraft (ASCII-friendly set)
INSERT INTO item_catalog (name, slug, category, rarity, description, image_thumb, image_medium) VALUES
('AK-101 Assault Rifle', 'ak-101', 'WEAPON', 'EPIC', 'Reliable 5.56 rifle favoured by stalkers in the Frontier.', NULL, NULL),
('AK-74 Classic', 'ak-74', 'WEAPON', 'RARE', 'Workhorse platform produced in countless variants.', NULL, NULL),
('AK-74M Modernized', 'ak-74m', 'WEAPON', 'RARE', 'Polymer furniture and folding stock improve portability.', NULL, NULL),
('AK-105 Compact', 'ak-105', 'WEAPON', 'EPIC', 'Short barrel carbine, perfect for close quarter raids.', NULL, NULL),
('AK-12 Prototype', 'ak-12', 'WEAPON', 'LEGENDARY', 'Experimental design with advanced ergonomics.', NULL, NULL),
('SVD Marksman Rifle', 'svd', 'WEAPON', 'RARE', 'Iconic semi-auto sniper platform for long range fights.', NULL, NULL),
('PM Sidearm', 'pm', 'WEAPON', 'COMMON', 'Old military sidearm, cheap but dependable.', NULL, NULL),
('Glock-17 Custom', 'glock-17', 'WEAPON', 'RARE', 'Imported handgun popular among mercenaries.', NULL, NULL),
('Izh-81 Shotgun', 'izh-81', 'WEAPON', 'COMMON', 'Budget pump shotgun used by rookie traders.', NULL, NULL),
('Saiga-12 Tactical', 'saiga-12', 'WEAPON', 'EPIC', 'Semi-auto shotgun reconfigured for close assaults.', NULL, NULL),
('SKAT Armor Suit', 'armor-skat', 'ARMOR', 'RARE', 'Balanced suit protecting explorers in rust zones.', NULL, NULL),
('Fleksiya Vest', 'armor-fleksiya', 'ARMOR', 'EPIC', 'Lightweight composite armor with modular plates.', NULL, NULL),
('Strelok Coat', 'armor-strelok', 'ARMOR', 'COMMON', 'Signature trench coat for veteran stalkers.', NULL, NULL),
('Monolith Exo', 'armor-monolith', 'ARMOR', 'LEGENDARY', 'Bulky exoskeleton allegedly reverse engineered.', NULL, NULL),
('Tech Scanner', 'gadget-scanner', 'GADGET', 'RARE', 'Portable scanner detecting anomalies nearby.', NULL, NULL),
('Field Medkit', 'medkit-field', 'UTILITY', 'COMMON', 'Basic medical kit crafted by quartermasters.', NULL, NULL),
('Adrenaline Shot', 'adrenaline-shot', 'UTILITY', 'RARE', 'Single-use stimulant for emergency escapes.', NULL, NULL),
('Artifact Container', 'artifact-box', 'UTILITY', 'EPIC', 'Shielded box for transporting rare artifacts.', NULL, NULL),
('Tactical Backpack', 'tac-backpack', 'UTILITY', 'COMMON', 'Increases carry capacity for loot runs.', NULL, NULL),
('Engineer Toolkit', 'eng-toolkit', 'UTILITY', 'RARE', 'Allows quick repairs of weapons and armor.', NULL, NULL)
ON CONFLICT (slug) DO NOTHING;
