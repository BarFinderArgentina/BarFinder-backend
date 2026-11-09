-- =============================================================================
-- SEED DATA SCRIPT FOR BARFINDER - POSTGRESQL (ENGLISH SCHEMA)
-- =============================================================================

TRUNCATE TABLE 
    redemption, reward, 
    review, visit, reservation, menu_item, product, schedule, 
    branch, branch_address, address, 
    brand_subscription, brand, customer, owner, manager, app_user 
CASCADE;

-- =============================================================================
-- 1. USERS & INHERITANCE (app_user, customer, owner, manager)
-- =============================================================================

-- --- OWNERS ---
INSERT INTO app_user (id, cognito_id, email, username, full_name, phone, profile_picture_url, created_at, is_active) VALUES
('d0000000-0000-0000-0000-000000000001', 'cog-dueno-001', 'dueno.temple@barfinder.com', 'dueno.temple', 'Juan Carlos Gómez', '+5491144441111', 'https://images.unsplash.com/photo-1534528741775-53994a69daeb', '2026-01-10', true),
('d0000000-0000-0000-0000-000000000002', 'cog-dueno-002', 'dueno.buller@barfinder.com', 'dueno.buller', 'Valeria Rossi', '+5491144442222', 'https://images.unsplash.com/photo-1580489944761-15a19d654956', '2026-01-15', true),
('d0000000-0000-0000-0000-000000000003', 'cog-dueno-003', 'dueno.tacuara@barfinder.com', 'dueno.tacuara', 'Martín Palermo', '+5491144443333', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d', '2026-02-01', true);

INSERT INTO owner (id, cuit, company_name, tax_status, cbu, id_front_url, id_back_url, bylaws_url) VALUES
('d0000000-0000-0000-0000-000000000001', '20301112229', 'Temple Bar S.R.L.', 'Responsable Inscripto', '0170054120000001234567', 'https://barfinder.s3.amazonaws.com/dni/front_1.jpg', 'https://barfinder.s3.amazonaws.com/dni/back_1.jpg', 'https://barfinder.s3.amazonaws.com/docs/estatuto_temple.pdf'),
('d0000000-0000-0000-0000-000000000002', '27329998884', 'Buller Brewing Co. S.A.', 'Responsable Inscripto', '0170054120000007654321', 'https://barfinder.s3.amazonaws.com/dni/front_2.jpg', 'https://barfinder.s3.amazonaws.com/dni/back_2.jpg', 'https://barfinder.s3.amazonaws.com/docs/estatuto_buller.pdf'),
('d0000000-0000-0000-0000-000000000003', '20287776669', 'Cervecería Tacuara S.H.', 'Monotributo', '0170054120000009988776', 'https://barfinder.s3.amazonaws.com/dni/front_3.jpg', 'https://barfinder.s3.amazonaws.com/dni/back_3.jpg', 'https://barfinder.s3.amazonaws.com/docs/estatuto_tacuara.pdf');

-- --- MANAGERS ---
INSERT INTO app_user (id, cognito_id, email, username, full_name, phone, profile_picture_url, created_at, is_active) VALUES
('e0000000-0000-0000-0000-000000000001', 'cog-enc-001', 'encargado.palermo@temple.com', 'encargado.palermo', 'Esteban Quito', '+5491155551111', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e', '2026-02-10', true),
('e0000000-0000-0000-0000-000000000002', 'cog-enc-002', 'encargado.belgrano@temple.com', 'encargado.belgrano', 'Ana Clara Martínez', '+5491155552222', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330', '2026-02-12', true),
('e0000000-0000-0000-0000-000000000003', 'cog-enc-003', 'encargado.recoleta@buller.com', 'encargado.recoleta', 'Lucas Podestá', '+5491155553333', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e', '2026-02-15', true),
('e0000000-0000-0000-0000-000000000004', 'cog-enc-004', 'encargado.santelmo@tacuara.com', 'encargado.santelmo', 'Sofía Loren', '+5491155554444', 'https://images.unsplash.com/photo-1544005313-94ddf0286df2', '2026-02-20', true);

INSERT INTO manager (id, cuil, contact_phone) VALUES
('e0000000-0000-0000-0000-000000000001', '20351112229', '+5491155551111'),
('e0000000-0000-0000-0000-000000000002', '27362223334', '+5491155552222'),
('e0000000-0000-0000-0000-000000000003', '20333334449', '+5491155553333'),
('e0000000-0000-0000-0000-000000000004', '27384445554', '+5491155554444');

-- --- CUSTOMERS ---
INSERT INTO app_user (id, cognito_id, email, username, full_name, phone, profile_picture_url, created_at, is_active) VALUES
('c0000000-0000-0000-0000-000000000001', 'cog-cli-001', 'nico.fernandez@gmail.com', 'nico_fdz', 'Nicolás Fernández', '+5491166661111', 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7', '2026-03-01', true),
('c0000000-0000-0000-0000-000000000002', 'cog-cli-002', 'marialuz.diaz@hotmail.com', 'marialuz', 'María Luz Díaz', '+5491166662222', 'https://images.unsplash.com/photo-1517841905240-472988babdf9', '2026-03-05', true),
('c0000000-0000-0000-0000-000000000003', 'cog-cli-003', 'agus.alvarez@yahoo.com', 'agus_alvarez', 'Agustín Álvarez', '+5491166663333', 'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6', '2026-03-10', true),
('c0000000-0000-0000-0000-000000000004', 'cog-cli-004', 'cami.benitez@outlook.com', 'cami_b', 'Camila Benítez', '+5491166664444', 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1', '2026-03-15', true);

INSERT INTO customer (id, birth_date, accumulated_points) VALUES
('c0000000-0000-0000-0000-000000000001', '1998-05-14', 1250),
('c0000000-0000-0000-0000-000000000002', '2001-09-22', 800),
('c0000000-0000-0000-0000-000000000003', '1995-11-03', 350),
('c0000000-0000-0000-0000-000000000004', '2002-01-30', 0);

-- =============================================================================
-- 2. BRANDS & SUBSCRIPTIONS
-- =============================================================================

INSERT INTO brand (id, name, owner_id) VALUES
('b0000000-0000-0000-0000-000000000001', 'Temple Bar', 'd0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000002', 'Buller Brewing Co.', 'd0000000-0000-0000-0000-000000000002'),
('b0000000-0000-0000-0000-000000000003', 'El Galpón de Tacuara', 'd0000000-0000-0000-0000-000000000003');

INSERT INTO brand_subscription (id, start_date, end_date, status, brand_id) VALUES
('f0000000-0000-0000-0000-000000000001', '2026-01-01', '2027-01-01', 'ACTIVE', 'b0000000-0000-0000-0000-000000000001'),
('f0000000-0000-0000-0000-000000000002', '2026-01-15', '2027-01-15', 'ACTIVE', 'b0000000-0000-0000-0000-000000000002'),
('f0000000-0000-0000-0000-000000000003', '2026-03-01', '2026-04-01', 'FREE_TRIAL', 'b0000000-0000-0000-0000-000000000003');

-- =============================================================================
-- 3. ADDRESSES & BRANCHES
-- =============================================================================

INSERT INTO address (id, address_text, locality, latitude, longitude) VALUES
('a0000000-0000-0000-0000-000000000001', 'Costa Rica 4677', 'Palermo, CABA', -34.5885, -58.4302),
('a0000000-0000-0000-0000-000000000002', 'Juramento 1527', 'Belgrano, CABA', -34.5582, -58.4485),
('a0000000-0000-0000-0000-000000000003', 'Junín 1747', 'Recoleta, CABA', -34.5881, -58.3931),
('a0000000-0000-0000-0000-000000000004', 'Defensa 700', 'San Telmo, CABA', -34.6179, -58.3742);

INSERT INTO branch_address (id) VALUES
('a0000000-0000-0000-0000-000000000001'),
('a0000000-0000-0000-0000-000000000002'),
('a0000000-0000-0000-0000-000000000003'),
('a0000000-0000-0000-0000-000000000004');

INSERT INTO branch (id, name, capacity, accepts_reservations, reservation_tolerance_minutes, qr_token, brand_id, manager_id, address_id) VALUES
('10000000-0000-0000-0000-000000000001', 'Temple Craft Palermo', 120, true, 15, 'QR-TMPL-PALERMO-2026', 'b0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001'),
('10000000-0000-0000-0000-000000000002', 'Temple Bar Belgrano', 90, true, 20, 'QR-TMPL-BELGRANO-2026', 'b0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000002'),
('10000000-0000-0000-0000-000000000003', 'Buller Pub Recoleta', 150, true, 15, 'QR-BULL-RECOLETA-2026', 'b0000000-0000-0000-0000-000000000002', 'e0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000003'),
('10000000-0000-0000-0000-000000000004', 'Tacuara Bar San Telmo', 80, false, 0, 'QR-TAC-SANTELMO-2026', 'b0000000-0000-0000-0000-000000000003', 'e0000000-0000-0000-0000-000000000004', 'a0000000-0000-0000-0000-000000000004');

INSERT INTO branch_vibe_tag (branch_id, vibe_tag) VALUES
('10000000-0000-0000-0000-000000000001', 'Craft Beer'),
('10000000-0000-0000-0000-000000000001', 'After Work'),
('10000000-0000-0000-0000-000000000001', 'Patio Cervecero'),
('10000000-0000-0000-0000-000000000002', 'Happy Hour'),
('10000000-0000-0000-0000-000000000002', 'Bar de Amigos'),
('10000000-0000-0000-0000-000000000003', 'Rooftop'),
('10000000-0000-0000-0000-000000000003', 'DJ Sets');

-- =============================================================================
-- 4. PRODUCTS & MENU ITEMS
-- =============================================================================

INSERT INTO product (id, name, normalized_name, description, image_url, category, type, brand_id) VALUES
('aa000000-0000-0000-0000-000000000001', 'Wolf IPA 500ml', 'wolf ipa 500ml', 'Cerveza artesanal IPA bien lupulada', 'https://images.unsplash.com/photo-1535958636474-b021ee887b13', 'BEBIDA', 'INDIVIDUAL', 'b0000000-0000-0000-0000-000000000001'),
('aa000000-0000-0000-0000-000000000002', 'Honey Beer 500ml', 'honey beer 500ml', 'Cerveza suave con toques de miel pura', 'https://images.unsplash.com/photo-1608270586620-248524c67de9', 'BEBIDA', 'INDIVIDUAL', 'b0000000-0000-0000-0000-000000000001'),
('aa000000-0000-0000-0000-000000000003', 'Hamburguesa Temple Doble', 'hamburguesa temple doble', 'Doble medalla de carne, cheddar, bacon y salsa especial', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd', 'COMIDA', 'INDIVIDUAL', 'b0000000-0000-0000-0000-000000000001'),
('aa000000-0000-0000-0000-000000000004', 'Papas Temple con Cheddar y Bacon', 'papas temple con cheddar y bacon', 'Papas rústicas acompañadas con cheddar derretido', 'https://images.unsplash.com/photo-1573080496219-bb080dd4f877', 'COMIDA', 'PARA_COMPARTIR', 'b0000000-0000-0000-0000-000000000001');

INSERT INTO menu_item (id, price, is_available, is_active, is_out_of_stock, average_rating, ratings_count, branch_id, product_id) VALUES
('ab000000-0000-0000-0000-000000000001', 4500.00, true, true, false, 5.0, 1, '10000000-0000-0000-0000-000000000001', 'aa000000-0000-0000-0000-000000000001'),
('ab000000-0000-0000-0000-000000000002', 4200.00, true, true, false, null, 0, '10000000-0000-0000-0000-000000000001', 'aa000000-0000-0000-0000-000000000002'),
('ab000000-0000-0000-0000-000000000003', 8900.00, true, true, false, null, 0, '10000000-0000-0000-0000-000000000001', 'aa000000-0000-0000-0000-000000000003'),
('ab000000-0000-0000-0000-000000000004', 6500.00, true, true, false, null, 0, '10000000-0000-0000-0000-000000000001', 'aa000000-0000-0000-0000-000000000004');

-- =============================================================================
-- 5. RESERVATIONS & VISITS
-- =============================================================================

INSERT INTO reservation (id, party_size, reservation_date_time, status, customer_id, branch_id) VALUES
('ac000000-0000-0000-0000-000000000001', 4, '2026-03-20 21:00:00', 'CONFIRMED', 'c0000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001'),
('ac000000-0000-0000-0000-000000000002', 2, '2026-03-21 20:30:00', 'PENDING', 'c0000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000003');

INSERT INTO visit (id, origin, visit_date, status, penalty_applied, customer_id, branch_id, reservation_id) VALUES
('ad000000-0000-0000-0000-000000000001', 'RESERVATION', '2026-03-15 21:10:00', 'COMPLETED', false, 'c0000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', 'ac000000-0000-0000-0000-000000000001');

INSERT INTO review (id, rating, comment, photo_url, visit_id, menu_item_id, created_at) VALUES
('ae000000-0000-0000-0000-000000000001', 5, 'La Wolf IPA estuvo excelente y la hamburguesa salió rápida!', 'https://barfinder.s3.amazonaws.com/reviews/burger_photo.jpg', 'ad000000-0000-0000-0000-000000000001', 'ab000000-0000-0000-0000-000000000001', '2026-03-15 22:00:00');