-- Seed roles
INSERT INTO roles (name, description) VALUES
('ROLE_CONSUMER', 'Eco-conscious consumer'),
('ROLE_FARMER', 'Ecological farmer'),
('ROLE_ADMIN', 'Platform administrator');

-- Password: Password123! (BCrypt)
INSERT INTO users (email, password_hash, first_name, last_name, phone, locale, active) VALUES
('admin@farmerisland.az', '$2b$10$2R3K4grjZt6whFwOevZLZu3vFR7TUxDBQDKKLzr9yS01ZQOtPntaa', 'Admin', 'EcoTrace', '+994501234567', 'en', TRUE),
('farmer1@greenvalley.az', '$2b$10$2R3K4grjZt6whFwOevZLZu3vFR7TUxDBQDKKLzr9yS01ZQOtPntaa', 'Rəşad', 'Məmmədov', '+994501111111', 'az', TRUE),
('farmer2@organicsteppe.az', '$2b$10$2R3K4grjZt6whFwOevZLZu3vFR7TUxDBQDKKLzr9yS01ZQOtPntaa', 'Elena', 'Petrova', '+994502222222', 'ru', TRUE),
('consumer@demo.az', '$2b$10$2R3K4grjZt6whFwOevZLZu3vFR7TUxDBQDKKLzr9yS01ZQOtPntaa', 'Leyla', 'Həsənova', '+994503333333', 'az', TRUE);

INSERT INTO user_roles (user_id, role_id) VALUES
(1, 3), (2, 2), (3, 2), (4, 1);

INSERT INTO farmers (user_id, farm_name, slug, description, location, region, certified, approved, sustainability_score, eco_practices) VALUES
(2, 'Green Valley Organic', 'green-valley-organic',
 'Family-owned organic farm in Şamaxı producing pesticide-free vegetables and honey.',
 'Şamaxı, Azerbaijan', 'Şamaxı', TRUE, TRUE, 92.5,
 'Crop rotation, compost fertilization, solar-powered irrigation, zero synthetic pesticides.'),
(3, 'Organic Steppe Farm', 'organic-steppe-farm',
 'Sustainable livestock and grain farm in Gəncə with regenerative soil practices.',
 'Gəncə, Azerbaijan', 'Gəncə', TRUE, TRUE, 88.0,
 'Regenerative grazing, cover crops, minimal tillage, rainwater harvesting.');

INSERT INTO categories (name_en, name_az, name_ru, slug, icon, sort_order) VALUES
('Vegetables', 'Tərəvəz', 'Овощи', 'vegetables', 'leaf', 1),
('Fruits', 'Meyvə', 'Фрукты', 'fruits', 'apple', 2),
('Dairy', 'Süd məhsulları', 'Молочные', 'dairy', 'milk', 3),
('Honey & Bee', 'Bal və arı', 'Мёд и пчёлы', 'honey', 'bee', 4),
('Grains', 'Taxıl', 'Зерно', 'grains', 'wheat', 5);

INSERT INTO products (farmer_id, category_id, name_en, name_az, name_ru, slug, description_en, description_az, description_ru,
 price, stock_quantity, unit, eco_score, production_method, chemical_usage_info, sustainability_info,
 packaging_type, farm_origin, harvest_date, ecology_notes, active, approved, featured) VALUES
(1, 1, 'Organic Tomatoes', 'Üzüm bişmiş pomidor', 'Органические помидоры', 'organic-tomatoes',
 'Vine-ripened heirloom tomatoes grown without synthetic fertilizers.',
 'Sintetik gübrə olmadan yetişdirilmiş üzüm bişmiş pomidorlar.',
 'Помидоры без синтетических удобрений, созревшие на лозе.',
 4.50, 120, 'kg', 94.0, 'Open-field organic polyculture',
 'No synthetic pesticides or herbicides. Neem oil used sparingly for aphid control.',
 'Rain-fed irrigation, companion planting with basil, compost-only nutrition.',
 'Recyclable paper tray', 'Green Valley Organic, Şamaxı', '2026-05-10',
 'Certified organic by local eco board. Carbon footprint: 0.3 kg CO2e/kg.', TRUE, TRUE, TRUE),

(1, 4, 'Wildflower Honey', 'Çöl çiçəyi balı', 'Мёд диких цветов', 'wildflower-honey',
 'Raw unfiltered honey from mountain wildflowers.',
 'Dağ çöl çiçəklərindən xam süzülməmiş bal.',
 'Сырой нефильтрованный мёд с горных лугов.',
 18.00, 45, 'jar (500g)', 96.5, 'Traditional beekeeping',
 'Zero chemical treatments in hives. Natural wax foundations only.',
 'Bee-friendly zones, no monoculture within 2km radius.',
 'Glass jar with bamboo lid', 'Green Valley Organic apiary', '2026-04-20',
 'Lab-tested: no antibiotic residues. Supports local pollinator populations.', TRUE, TRUE, TRUE),

(1, 2, 'Organic Apples', 'Üzvi alma', 'Органические яблоки', 'organic-apples',
 'Crisp Gala apples from heritage orchards.',
 'Miras bağlarından xırtıldayan Gala almaları.',
 'Хрустящие яблоки Gala из старинных садов.',
 3.20, 200, 'kg', 91.0, 'Heritage orchard, low-intervention',
 'No post-harvest chemical waxing. Natural pest traps only.',
 'Drip irrigation from collected rainwater. Orchard floor cover crops.',
 'Reusable cotton bag', 'Green Valley Organic orchards', '2026-05-01',
 'Stored at optimal humidity without preservatives.', TRUE, TRUE, FALSE),

(2, 3, 'Grass-Fed Yogurt', 'Ot yemi ilə qatıq', 'Йогурт с травяным откормом', 'grass-fed-yogurt',
 'Creamy yogurt from pasture-raised cows.',
 'Çayırda saxlanılan inəklərdən qatıq.',
 'Густой йогурт от коров на выпасе.',
 5.80, 80, 'unit (400g)', 89.5, 'Pasture-based dairy',
 'No growth hormones. Antibiotics only for documented veterinary emergencies.',
 'Rotational grazing restores soil carbon. Solar-powered milking parlor.',
 'Returnable glass pot', 'Organic Steppe Farm, Gəncə', '2026-05-15',
 'Live cultures, no artificial thickeners. A2 protein friendly.', TRUE, TRUE, TRUE),

(2, 5, 'Ancient Grain Flour', 'Qədim taxıl unu', 'Мука древних зёрен', 'ancient-grain-flour',
 'Stone-ground emmer wheat flour.',
 'Daşda yığılmış emmer buğda unu.',
 'Мука из полбы, перемолотая в каменной мельнице.',
 7.50, 60, 'kg', 93.0, 'Heritage grain stone milling',
 'No glyphosate desiccation. Organic certified seed stock.',
 'Cover crop rotation between grain seasons. Local mill reduces transport emissions.',
 'Compostable kraft bag', 'Organic Steppe Farm fields', '2026-03-28',
 'High fiber, low gluten. Supports biodiversity through heritage varieties.', TRUE, TRUE, FALSE),

(2, 1, 'Rainbow Chard Bundle', 'Göyərti dəstəsi', 'Свёкла мангольд', 'rainbow-chard',
 'Colorful Swiss chard harvested same-day.',
 'Eyni gün yığılmış rəngarəng göyərti.',
 'Разноцветный мангольд, собранный в день заказа.',
 2.90, 90, 'bundle', 90.0, 'Hydroponic-free open field',
 'Hand-picked pest management. No systemic insecticides.',
 'Green manure between seasons. Hand weeding only.',
 'Biodegradable wrap', 'Organic Steppe Farm greenhouse adjacent', '2026-05-18',
 'Rich in vitamins K and A. Zero food miles when local delivery.', TRUE, TRUE, FALSE);

INSERT INTO product_images (product_id, url, alt_text, is_primary, sort_order) VALUES
(1, 'https://images.unsplash.com/photo-1546094096-0df4bc3a2d08?w=800', 'Organic tomatoes', TRUE, 0),
(2, 'https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=800', 'Wildflower honey', TRUE, 0),
(3, 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=800', 'Organic apples', TRUE, 0),
(4, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=800', 'Grass-fed yogurt', TRUE, 0),
(5, 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800', 'Ancient grain flour', TRUE, 0),
(6, 'https://images.unsplash.com/photo-1622206151226-18ca2c9e9f98?w=800', 'Rainbow chard', TRUE, 0);

INSERT INTO eco_reports (product_id, title, content, score, verified) VALUES
(1, 'Soil Health Report 2026', 'Soil organic matter increased 12% YoY. Zero nitrate runoff detected.', 94.0, TRUE),
(2, 'Pollinator Impact Study', 'Hive health index 98%. Native wildflower coverage expanded 15%.', 96.5, TRUE),
(4, 'Pasture Carbon Audit', 'Rotational grazing sequestered estimated 2.1t CO2e per hectare.', 89.5, TRUE);

INSERT INTO reviews (product_id, user_id, rating, comment) VALUES
(1, 4, 5, 'Best tomatoes I have tasted — truly organic flavor!'),
(2, 4, 5, 'Amazing honey, you can taste the wildflowers.'),
(4, 4, 4, 'Creamy and fresh, will order again.');

INSERT INTO cart_items (user_id, product_id, quantity) VALUES
(4, 1, 2),
(4, 2, 1);

INSERT INTO wishlist_items (user_id, product_id) VALUES
(4, 5);

INSERT INTO orders (user_id, order_number, status, subtotal, shipping_fee, total, shipping_address) VALUES
(4, 'FI-20260501-001', 'DELIVERED', 27.00, 3.00, 30.00, 'Bakı, Nizami küç. 45, mənzil 12');

INSERT INTO order_items (order_id, product_id, farmer_id, quantity, unit_price, total_price) VALUES
(1, 1, 1, 2, 4.50, 9.00),
(1, 2, 1, 1, 18.00, 18.00);

INSERT INTO chats (consumer_id, farmer_id, last_message_at) VALUES
(4, 1, CURRENT_TIMESTAMP);

INSERT INTO messages (chat_id, sender_id, content, read_at) VALUES
(1, 4, 'Salam! Pomidorlar bu həftə mövcuddurmu?', CURRENT_TIMESTAMP),
(1, 2, 'Salam Leyla! Bəli, cümə axşamına qədər təzə yığılmış partiya var.', NULL);

INSERT INTO notifications (user_id, title, message, type, read_flag, link) VALUES
(4, 'Order Delivered', 'Your order FI-20260501-001 has been delivered.', 'ORDER', TRUE, '/orders'),
(4, 'New Message', 'Green Valley Organic replied to your message.', 'CHAT', FALSE, '/chat'),
(2, 'New Order', 'You received a new order request.', 'ORDER', FALSE, '/farmer/orders');
