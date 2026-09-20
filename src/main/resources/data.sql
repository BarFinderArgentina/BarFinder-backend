-- =============================================================================
-- SCRIPT DE DATOS DE PRUEBA (SEED DATA) PARA BARFINDER - POSTGRESQL
-- =============================================================================

-- Limpieza de tablas (opcional pero recomendado para re-ejecución limpia)
TRUNCATE TABLE 
    movimiento_puntos, canje, recompensa, promocion_item, promocion, 
    puntuacion, visita, reserva, item_menu_sucursal, item, horario, 
    sucursal_vibe_tag, sucursal, direccion_sucursal, direccion, 
    suscripcion_local, local, cliente, dueno, encargado, usuario 
CASCADE;

-- =============================================================================
-- 1. USUARIOS & HERENCIA (usuario, cliente, dueno, encargado)
-- Estrategia InheritanceType.JOINED
-- =============================================================================

-- --- DUEÑOS ---
INSERT INTO usuario (id, cognito_id, email, nombre_completo, telefono, foto_perfil_url, fecha_registro, activo, dtype) VALUES
('d0000000-0000-0000-0000-000000000001', 'cog-dueno-001', 'dueno.temple@barfinder.com', 'Juan Carlos Gómez', '+5491144441111', 'https://images.unsplash.com/photo-1534528741775-53994a69daeb', '2026-01-10', true, 'Dueno'),
('d0000000-0000-0000-0000-000000000002', 'cog-dueno-002', 'dueno.buller@barfinder.com', 'Valeria Rossi', '+5491144442222', 'https://images.unsplash.com/photo-1580489944761-15a19d654956', '2026-01-15', true, 'Dueno'),
('d0000000-0000-0000-0000-000000000003', 'cog-dueno-003', 'dueno.tacuara@barfinder.com', 'Martín Palermo', '+5491144443333', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d', '2026-02-01', true, 'Dueno');

INSERT INTO dueno (id, cuit, razon_social, condicion_fiscal, cbu, dni_frente_url, dni_dorso_url, estatuto_url) VALUES
('d0000000-0000-0000-0000-000000000001', '20301112229', 'Temple Bar S.R.L.', 'Responsable Inscripto', '0170054120000001234567', 'https://barfinder.s3.amazonaws.com/dni/front_1.jpg', 'https://barfinder.s3.amazonaws.com/dni/back_1.jpg', 'https://barfinder.s3.amazonaws.com/docs/estatuto_temple.pdf'),
('d0000000-0000-0000-0000-000000000002', '27329998884', 'Buller Brewing Co. S.A.', 'Responsable Inscripto', '0170054120000007654321', 'https://barfinder.s3.amazonaws.com/dni/front_2.jpg', 'https://barfinder.s3.amazonaws.com/dni/back_2.jpg', 'https://barfinder.s3.amazonaws.com/docs/estatuto_buller.pdf'),
('d0000000-0000-0000-0000-000000000003', '20287776669', 'Cervecería Tacuara S.H.', 'Monotributo', '0170054120000009988776', 'https://barfinder.s3.amazonaws.com/dni/front_3.jpg', 'https://barfinder.s3.amazonaws.com/dni/back_3.jpg', 'https://barfinder.s3.amazonaws.com/docs/estatuto_tacuara.pdf');

-- --- ENCARGADOS ---
INSERT INTO usuario (id, cognito_id, email, nombre_completo, telefono, foto_perfil_url, fecha_registro, activo, dtype) VALUES
('e0000000-0000-0000-0000-000000000001', 'cog-enc-001', 'encargado.palermo@temple.com', 'Esteban Quito', '+5491155551111', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e', '2026-02-10', true, 'Encargado'),
('e0000000-0000-0000-0000-000000000002', 'cog-enc-002', 'encargado.belgrano@temple.com', 'Ana Clara Martínez', '+5491155552222', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330', '2026-02-12', true, 'Encargado'),
('e0000000-0000-0000-0000-000000000003', 'cog-enc-003', 'encargado.recoleta@buller.com', 'Lucas Podestá', '+5491155553333', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e', '2026-02-15', true, 'Encargado'),
('e0000000-0000-0000-0000-000000000004', 'cog-enc-004', 'encargado.santelmo@tacuara.com', 'Sofía Loren', '+5491155554444', 'https://images.unsplash.com/photo-1544005313-94ddf0286df2', '2026-02-20', true, 'Encargado');

INSERT INTO encargado (id, cuil, telefono_contacto) VALUES
('e0000000-0000-0000-0000-000000000001', '20351112229', '+5491155551111'),
('e0000000-0000-0000-0000-000000000002', '27362223334', '+5491155552222'),
('e0000000-0000-0000-0000-000000000003', '20333334449', '+5491155553333'),
('e0000000-0000-0000-0000-000000000004', '27384445554', '+5491155554444');

-- --- CLIENTES ---
INSERT INTO usuario (id, cognito_id, email, nombre_completo, telefono, foto_perfil_url, fecha_registro, activo, dtype) VALUES
('c0000000-0000-0000-0000-000000000001', 'cog-cli-001', 'nico.fernandez@gmail.com', 'Nicolás Fernández', '+5491166661111', 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7', '2026-03-01', true, 'Cliente'),
('c0000000-0000-0000-0000-000000000002', 'cog-cli-002', 'marialuz.diaz@hotmail.com', 'María Luz Díaz', '+5491166662222', 'https://images.unsplash.com/photo-1517841905240-472988babdf9', '2026-03-05', true, 'Cliente'),
('c0000000-0000-0000-0000-000000000003', 'cog-cli-003', 'agus.alvarez@yahoo.com', 'Agustín Álvarez', '+5491166663333', 'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6', '2026-03-10', true, 'Cliente'),
('c0000000-0000-0000-0000-000000000004', 'cog-cli-004', 'cami.benitez@outlook.com', 'Camila Benítez', '+5491166664444', 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1', '2026-03-15', true, 'Cliente');

INSERT INTO cliente (id, username, fecha_nacimiento, puntos_acumulados) VALUES
('c0000000-0000-0000-0000-000000000001', 'nico_fdz', '1998-05-14', 1250),
('c0000000-0000-0000-0000-000000000002', 'marialuz', '2001-09-22', 800),
('c0000000-0000-0000-0000-000000000003', 'agus_alvarez', '1995-11-03', 350),
('c0000000-0000-0000-0000-000000000004', 'cami_b', '2002-01-30', 0);

-- =============================================================================
-- 2. LOCALES & SUSCRIPCIONES
-- =============================================================================

INSERT INTO local (id, nombre, id_dueno) VALUES
('l0000000-0000-0000-0000-000000000001', 'Temple Bar', 'd0000000-0000-0000-0000-000000000001'),
('l0000000-0000-0000-0000-000000000002', 'Buller Brewing Co.', 'd0000000-0000-0000-0000-000000000002'),
('l0000000-0000-0000-0000-000000000003', 'El Galpón de Tacuara', 'd0000000-0000-0000-0000-000000000003');

INSERT INTO suscripcion_local (id, fecha_inicio, fecha_fin, estado, id_local) VALUES
('sub00000-0000-0000-0000-000000000001', '2026-01-01', '2027-01-01', 'ACTIVA', 'l0000000-0000-0000-0000-000000000001'),
('sub00000-0000-0000-0000-000000000002', '2026-01-15', '2027-01-15', 'ACTIVA', 'l0000000-0000-0000-0000-000000000002'),
('sub00000-0000-0000-0000-000000000003', '2026-03-01', '2026-04-01', 'PRUEBA_GRATUITA', 'l0000000-0000-0000-0000-000000000003');

-- =============================================================================
-- 3. DIRECCIONES & SUCURSALES
-- Estrategia InheritanceType.JOINED para Direccion
-- =============================================================================

INSERT INTO direccion (id, direccion_texto, localidad, latitud, longitud, dtype) VALUES
('a0000000-0000-0000-0000-000000000001', 'Costa Rica 4677', 'Palermo, CABA', -34.5885, -58.4302, 'DireccionSucursal'),
('a0000000-0000-0000-0000-000000000002', 'Juramento 1527', 'Belgrano, CABA', -34.5582, -58.4485, 'DireccionSucursal'),
('a0000000-0000-0000-0000-000000000003', 'Junín 1747', 'Recoleta, CABA', -34.5881, -58.3931, 'DireccionSucursal'),
('a0000000-0000-0000-0000-000000000004', 'Defensa 700', 'San Telmo, CABA', -34.6179, -58.3742, 'DireccionSucursal');

INSERT INTO direccion_sucursal (id) VALUES
('a0000000-0000-0000-0000-000000000001'),
('a0000000-0000-0000-0000-000000000002'),
('a0000000-0000-0000-0000-000000000003'),
('a0000000-0000-0000-0000-000000000004');

INSERT INTO sucursal (id, nombre, capacidad, acepta_reservas, tolerancia_reserva_minutos, qr_token, id_local, id_encargado, id_direccion) VALUES
('s0000000-0000-0000-0000-000000000001', 'Temple Craft Palermo', 120, true, 15, 'QR-TMPL-PALERMO-2026', 'l0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001'),
('s0000000-0000-0000-0000-000000000002', 'Temple Bar Belgrano', 90, true, 20, 'QR-TMPL-BELGRANO-2026', 'l0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000002'),
('s0000000-0000-0000-0000-000000000003', 'Buller Pub Recoleta', 150, true, 15, 'QR-BULL-RECOLETA-2026', 'l0000000-0000-0000-0000-000000000002', 'e0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000003'),
('s0000000-0000-0000-0000-000000000004', 'Tacuara Bar San Telmo', 80, false, 0, 'QR-TAC-SANTELMO-2026', 'l0000000-0000-0000-0000-000000000003', 'e0000000-0000-0000-0000-000000000004', 'a0000000-0000-0000-0000-000000000004');

-- ElementCollection: sucursal_vibe_tag
INSERT INTO sucursal_vibe_tag (id_sucursal, vibe_tag) VALUES
('s0000000-0000-0000-0000-000000000001', 'Craft Beer'),
('s0000000-0000-0000-0000-000000000001', 'After Work'),
('s0000000-0000-0000-0000-000000000001', 'Patio Cervecero'),
('s0000000-0000-0000-0000-000000000002', 'Happy Hour'),
('s0000000-0000-0000-0000-000000000002', 'Bar de Amigos'),
('s0000000-0000-0000-0000-000000000003', 'Rooftop'),
('s0000000-0000-0000-0000-000000000003', 'DJ Sets'),
('s0000000-0000-0000-0000-000000000004', 'IPAs Especiales'),
('s0000000-0000-0000-0000-000000000004', 'Pet Friendly');

-- =============================================================================
-- 4. HORARIOS
-- =============================================================================

-- Temple Palermo Horarios (Miercoles a Domingo)
INSERT INTO horario (id, id_sucursal, dia, hora_apertura, hora_cierre) VALUES
('h0000000-0000-0000-0000-000000000001', 's0000000-0000-0000-0000-000000000001', 'MIERCOLES', '18:00:00', '02:00:00'),
('h0000000-0000-0000-0000-000000000002', 's0000000-0000-0000-0000-000000000001', 'JUEVES',    '18:00:00', '02:00:00'),
('h0000000-0000-0000-0000-000000000003', 's0000000-0000-0000-0000-000000000001', 'VIERNES',   '18:00:00', '04:00:00'),
('h0000000-0000-0000-0000-000000000004', 's0000000-0000-0000-0000-000000000001', 'SABADO',    '19:00:00', '04:00:00'),
('h0000000-0000-0000-0000-000000000005', 's0000000-0000-0000-0000-000000000001', 'DOMINGO',   '19:00:00', '01:00:00');

-- Buller Recoleta Horarios (Todos los dias)
INSERT INTO horario (id, id_sucursal, dia, hora_apertura, hora_cierre) VALUES
('h0000000-0000-0000-0000-000000000006', 's0000000-0000-0000-0000-000000000003', 'LUNES',     '17:00:00', '01:00:00'),
('h0000000-0000-0000-0000-000000000007', 's0000000-0000-0000-0000-000000000003', 'MARTES',    '17:00:00', '01:00:00'),
('h0000000-0000-0000-0000-000000000008', 's0000000-0000-0000-0000-000000000003', 'VIERNES',   '17:00:00', '03:30:00'),
('h0000000-0000-0000-0000-000000000009', 's0000000-0000-0000-0000-000000000003', 'SABADO',    '18:00:00', '04:00:00');

-- =============================================================================
-- 5. CATÁLOGO DE ITEMS (MASTER POR LOCAL) & MENÚ POR SUCURSAL
-- =============================================================================

-- ITEMS TEMPLE BAR
INSERT INTO item (id, nombre, descripcion, url_imagen, clasificacion, tipo, id_local) VALUES
('i0000000-0000-0000-0000-000000000001', 'Wolf IPA Artesanal 500ml', 'Cerveza amarga con notas de frutas tropicales y cítricos.', 'https://images.unsplash.com/photo-1535958636474-b021ee887b13', 'BEBIDA', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000001'),
('i0000000-0000-0000-0000-000000000002', 'Honey Ale 500ml', 'Cerveza dorada suave aromatizada con miel pura de pradera.', 'https://images.unsplash.com/photo-1566633806327-68e152aaf26d', 'BEBIDA', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000001'),
('i0000000-0000-0000-0000-000000000003', 'Hamburguesa Temple Doble', 'Doble medallón de entraña, cheddar fundido, bacon crocante y barbacoa casera.', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd', 'COMIDA', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000001'),
('i0000000-0000-0000-0000-000000000004', 'Papas Temple para Compartir', 'Papas rústicas con salsa cheddar, verdeo fresco y panceta desmenuzada.', 'https://images.unsplash.com/photo-1576107232684-1279f3908594', 'COMIDA', 'PARA_COMPARTIR', 'l0000000-0000-0000-0000-000000000001'),
('i0000000-0000-0000-0000-000000000005', 'Gin Tonic Botanical', 'Gin artesanal, agua tónica premium, pepino y bayas de enebro.', 'https://images.unsplash.com/photo-1551024709-8f23befc6f87', 'TRAGOS', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000001');

-- ITEMS BULLER BREWING CO.
INSERT INTO item (id, nombre, descripcion, url_imagen, clasificacion, tipo, id_local) VALUES
('i0000000-0000-0000-0000-000000000006', 'Buller Hazy IPA', 'Intensa aroma a lúpulo, turbiedad natural y notas a mango.', 'https://images.unsplash.com/photo-1608270586620-248524c67de9', 'BEBIDA', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000002'),
('i0000000-0000-0000-0000-000000000007', 'Pizza Margherita a la Piedra', 'Masa madre, salsa de tomate italiano, mozzarella fior di latte y albahaca.', 'https://images.unsplash.com/photo-1604382354936-07c5d9983bd3', 'COMIDA', 'PARA_COMPARTIR', 'l0000000-0000-0000-0000-000000000002'),
('i0000000-0000-0000-0000-000000000008', 'Volcán de Chocolate', 'Bizcocho tibio de chocolate amargo con corazón fluido y helado de crema.', 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c', 'POSTRE', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000002');

-- ITEMS TACUARA
INSERT INTO item (id, nombre, descripcion, url_imagen, clasificacion, tipo, id_local) VALUES
('i0000000-0000-0000-0000-000000000009', 'IPA San Galpón', 'Cerveza maza de lúpulos americanos, amargor persistente y limpio.', 'https://images.unsplash.com/photo-1571613316887-6f8d5cbf7ef7', 'BEBIDA', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000003'),
('i0000000-0000-0000-0000-000000000010', 'Burger Smoked Tacuara', 'Medallón ahumado a la leña, queso provolone fundido y cebolla caramelizada.', 'https://images.unsplash.com/photo-1550547660-d9450f859349', 'COMIDA', 'INDIVIDUAL', 'l0000000-0000-0000-0000-000000000003');

-- ITEM MENU SUCURSAL (Precios y disponibilidad por Sucursal)
INSERT INTO item_menu_sucursal (id, precio, disponibilidad, activo, agotado, promedio, id_sucursal, id_item) VALUES
-- Temple Palermo
('im000000-0000-0000-0000-000000000001', 4800.0, true, true, false, 4.8, 's0000000-0000-0000-0000-000000000001', 'i0000000-0000-0000-0000-000000000001'),
('im000000-0000-0000-0000-000000000002', 4500.0, true, true, false, 4.5, 's0000000-0000-0000-0000-000000000001', 'i0000000-0000-0000-0000-000000000002'),
('im000000-0000-0000-0000-000000000003', 9800.0, true, true, false, 4.9, 's0000000-0000-0000-0000-000000000001', 'i0000000-0000-0000-0000-000000000003'),
('im000000-0000-0000-0000-000000000004', 8500.0, true, true, false, 4.6, 's0000000-0000-0000-0000-000000000001', 'i0000000-0000-0000-0000-000000000004'),
('im000000-0000-0000-0000-000000000005', 6500.0, true, true, false, 4.7, 's0000000-0000-0000-0000-000000000001', 'i0000000-0000-0000-0000-000000000005'),

-- Temple Belgrano
('im000000-0000-0000-0000-000000000006', 4800.0, true, true, false, 4.4, 's0000000-0000-0000-0000-000000000002', 'i0000000-0000-0000-0000-000000000001'),
('im000000-0000-0000-0000-000000000007', 9800.0, true, true, true,  4.2, 's0000000-0000-0000-0000-000000000002', 'i0000000-0000-0000-0000-000000000003'), -- Marcado como agotado!

-- Buller Recoleta
('im000000-0000-0000-0000-000000000008', 5200.0, true, true, false, 4.9, 's0000000-0000-0000-0000-000000000003', 'i0000000-0000-0000-0000-000000000006'),
('im000000-0000-0000-0000-000000000009', 11500.0, true, true, false, 4.8, 's0000000-0000-0000-0000-000000000003', 'i0000000-0000-0000-0000-000000000007'),
('im000000-0000-0000-0000-000000000010', 5500.0, true, true, false, 4.6, 's0000000-0000-0000-0000-000000000003', 'i0000000-0000-0000-0000-000000000008'),

-- Tacuara San Telmo
('im000000-0000-0000-0000-000000000011', 4600.0, true, true, false, 4.7, 's0000000-0000-0000-0000-000000000004', 'i0000000-0000-0000-0000-000000000009'),
('im000000-0000-0000-0000-000000000012', 9200.0, true, true, false, 4.5, 's0000000-0000-0000-0000-000000000004', 'i0000000-0000-0000-0000-000000000010');

-- =============================================================================
-- 6. RESERVAS & VISITAS
-- =============================================================================

INSERT INTO reserva (id, cantidad_personas, fecha_hora, estado, id_cliente, id_sucursal) VALUES
('r0000000-0000-0000-0000-000000000001', 4, '2026-09-25 21:00:00', 'CONFIRMADA', 'c0000000-0000-0000-0000-000000000001', 's0000000-0000-0000-0000-000000000001'),
('r0000000-0000-0000-0000-000000000002', 2, '2026-09-18 20:30:00', 'COMPLETADA', 'c0000000-0000-0000-0000-000000000002', 's0000000-0000-0000-0000-000000000003'),
('r0000000-0000-0000-0000-000000000003', 6, '2026-09-26 22:00:00', 'PENDIENTE',  'c0000000-0000-0000-0000-000000000003', 's0000000-0000-0000-0000-000000000002'),
('r0000000-0000-0000-0000-000000000004', 2, '2026-09-12 21:30:00', 'CANCELADA',  'c0000000-0000-0000-0000-000000000004', 's0000000-0000-0000-0000-000000000001');

INSERT INTO visita (id, origen, fecha, estado, penalidad_aplicada, id_cliente, id_sucursal) VALUES
('v0000000-0000-0000-0000-000000000001', 'RESERVA',  '2026-09-18 20:25:00', 'FINALIZADA', false, 'c0000000-0000-0000-0000-000000000002', 's0000000-0000-0000-0000-000000000003'),
('v0000000-0000-0000-0000-000000000002', 'QR_MESA',  '2026-09-20 22:15:00', 'EN_PROCESO', false, 'c0000000-0000-0000-0000-000000000001', 's0000000-0000-0000-0000-000000000001');

INSERT INTO puntuacion (id, puntaje, comentario, foto_url, id_visita, id_item_menu_sucursal) VALUES
('p0000000-0000-0000-0000-000000000001', 5, '¡Impresionante la Hazy IPA de Buller y el ambiente en la terraza!', 'https://images.unsplash.com/photo-1514933651103-005eec06c04b', 'v0000000-0000-0000-0000-000000000001', 'im000000-0000-0000-0000-000000000008');

-- =============================================================================
-- 7. PROMOCIONES & RECOMPENSAS (FIDELIZACIÓN)
-- =============================================================================

INSERT INTO promocion (id, nombre, tipo, dias_activa, hora_inicio, hora_fin, id_sucursal) VALUES
('pr000000-0000-0000-0000-000000000001', 'Happy Hour 2x1 Cerveza Craft', 'HAPPY_HOUR', 'MIERCOLES,JUEVES,VIERNES', '18:00:00', '20:30:00', 's0000000-0000-0000-0000-000000000001'),
('pr000000-0000-0000-0000-000000000002', 'Night Descuento Pizza & Beer', 'DESCUENTO',   'LUNES,MARTES',          '20:00:00', '23:00:00', 's0000000-0000-0000-0000-000000000003');

INSERT INTO promocion_item (id, id_promocion, id_item_menu_sucursal) VALUES
('pi000000-0000-0000-0000-000000000001', 'pr000000-0000-0000-0000-000000000001', 'im000000-0000-0000-0000-000000000001'),
('pi000000-0000-0000-0000-000000000002', 'pr000000-0000-0000-0000-000000000002', 'im000000-0000-0000-0000-000000000008');

INSERT INTO recompensa (id, nombre, costo_puntos, estado, id_local) VALUES
('rec00000-0000-0000-0000-000000000001', 'Pinta Artesanal Gratis', 500, true, 'l0000000-0000-0000-0000-000000000001'),
('rec00000-0000-0000-0000-000000000002', 'Portión de Papas Cheddar Gratis', 800, true, 'l0000000-0000-0000-0000-000000000001'),
('rec00000-0000-0000-0000-000000000003', '2x1 en Pizzas a la Piedra', 1200, true, 'l0000000-0000-0000-0000-000000000002');

INSERT INTO movimiento_puntos (id, cantidad, fecha_movimiento, motivo, saldo_resultante, id_cliente, id_visita) VALUES
('mp000000-0000-0000-0000-000000000001', 500, '2026-09-18 22:00:00', 'Visita completada via Reserva', 800, 'c0000000-0000-0000-0000-000000000002', 'v0000000-0000-0000-0000-000000000001'),
('mp000000-0000-0000-0000-000000000002', 1250, '2026-09-15 21:00:00', 'Bono Bienvenida BarFinder', 1250, 'c0000000-0000-0000-0000-000000000001', NULL);

INSERT INTO canje (id, fecha_canje, estado, id_cliente, id_sucursal, id_recompensa) VALUES
('cnj00000-0000-0000-0000-000000000001', '2026-09-18 21:10:00', 'UTILIZADO', 'c0000000-0000-0000-0000-000000000002', 's0000000-0000-0000-0000-000000000003', 'rec00000-0000-0000-0000-000000000003');