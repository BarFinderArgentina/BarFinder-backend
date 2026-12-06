-- =============================================================================
-- SCRIPT DE ALINEACIÓN DE ESQUEMA: SUPABASE -> BARFINDER (MODELO ACTUAL)
-- =============================================================================

-- 1. Eliminar tablas obsoletas en español (Modelo Legacy)
DROP TABLE IF EXISTS 
    canje, movimiento_puntos, recompensa, puntuacion, promocion, 
    visita, reserva, item_menu_sucursal, item, horario, 
    direccion_sucursal, sucursal, direccion, local, 
    usuario_cliente, usuario_dueno, usuario_encargado, usuario
CASCADE;

-- =============================================================================
-- 2. Creación del Esquema Oficial BarFinder (PostgreSQL - Entidades JPA)
-- =============================================================================
--
-- PostgreSQL database dump
--


-- Dumped from database version 16.15
-- Dumped by pg_dump version 16.15




--
-- Name: address; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.address (
    id uuid NOT NULL,
    address_text character varying(255) NOT NULL,
    latitude double precision NOT NULL,
    locality character varying(255) NOT NULL,
    longitude double precision NOT NULL
);


--
-- Name: app_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.app_user (
    id uuid NOT NULL,
    is_active boolean,
    cognito_id character varying(255) NOT NULL,
    created_at date,
    email character varying(255) NOT NULL,
    full_name character varying(255),
    phone character varying(255),
    profile_picture_url character varying(255),
    password character varying(255),
    username character varying(255)
);


--
-- Name: branch; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.branch (
    id uuid NOT NULL,
    accepts_reservations boolean,
    capacity bigint,
    name character varying(255) NOT NULL,
    qr_token character varying(255),
    reservation_tolerance_minutes integer,
    address_id uuid,
    brand_id uuid NOT NULL,
    manager_id uuid,
    establishment_type character varying(50) DEFAULT 'BAR'::character varying NOT NULL,
    CONSTRAINT chk_branch_establishment_type CHECK (((establishment_type)::text = ANY ((ARRAY['BAR'::character varying, 'RESTAURANT'::character varying, 'CAFE'::character varying, 'BREWERY'::character varying, 'BODEGON'::character varying, 'FAST_FOOD'::character varying])::text[])))
);


--
-- Name: branch_address; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.branch_address (
    id uuid NOT NULL
);


--
-- Name: branch_vibe_tag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.branch_vibe_tag (
    branch_id uuid NOT NULL,
    vibe_tag character varying(255)
);


--
-- Name: brand; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.brand (
    id uuid NOT NULL,
    name character varying(255) NOT NULL,
    owner_id uuid
);


--
-- Name: brand_subscription; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.brand_subscription (
    id uuid NOT NULL,
    end_date date,
    start_date date,
    status character varying(255),
    brand_id uuid,
    CONSTRAINT brand_subscription_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'EXPIRED'::character varying, 'FREE_TRIAL'::character varying])::text[])))
);


--
-- Name: customer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.customer (
    accumulated_points integer,
    birth_date date,
    id uuid NOT NULL
);


--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


--
-- Name: manager; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.manager (
    contact_phone character varying(255),
    cuil character varying(255),
    id uuid NOT NULL
);


--
-- Name: menu; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.menu (
    id uuid NOT NULL,
    name character varying(255) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    start_time time without time zone,
    end_time time without time zone,
    branch_id uuid NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);


--
-- Name: menu_item; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.menu_item (
    id uuid NOT NULL,
    is_active boolean,
    is_available boolean,
    average_rating double precision,
    is_out_of_stock boolean NOT NULL,
    price double precision,
    product_id uuid,
    ratings_count bigint DEFAULT 0 NOT NULL,
    menu_section_id uuid NOT NULL,
    branch_id uuid
);


--
-- Name: menu_section; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.menu_section (
    id uuid NOT NULL,
    name character varying(255) NOT NULL,
    order_index integer DEFAULT 0 NOT NULL,
    menu_id uuid NOT NULL
);


--
-- Name: owner; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.owner (
    bylaws_url character varying(255),
    cbu character varying(255),
    company_name character varying(255),
    cuit character varying(255),
    id_back_url character varying(255),
    id_front_url character varying(255),
    tax_status character varying(255),
    id uuid NOT NULL
);


--
-- Name: password_reset_token; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.password_reset_token (
    id uuid NOT NULL,
    expiry_date timestamp(6) without time zone NOT NULL,
    token character varying(255) NOT NULL,
    user_id uuid NOT NULL
);


--
-- Name: product; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.product (
    id uuid NOT NULL,
    category character varying(255),
    description character varying(255),
    image_url character varying(255),
    name character varying(255) NOT NULL,
    type character varying(255),
    brand_id uuid,
    normalized_name character varying(255),
    CONSTRAINT product_category_check CHECK (((category)::text = ANY ((ARRAY['FOOD'::character varying, 'DRINK'::character varying, 'COCKTAILS'::character varying, 'DESSERT'::character varying, 'OTHER'::character varying, 'COMIDA'::character varying, 'BEBIDA'::character varying, 'TRAGOS'::character varying, 'POSTRE'::character varying, 'OTRO'::character varying])::text[]))),
    CONSTRAINT product_type_check CHECK (((type)::text = ANY ((ARRAY['INDIVIDUAL'::character varying, 'TO_SHARE'::character varying, 'COMBO'::character varying, 'PROMO'::character varying, 'PARA_COMPARTIR'::character varying])::text[])))
);


--
-- Name: redemption; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.redemption (
    id uuid NOT NULL,
    redemption_date timestamp(6) without time zone,
    status character varying(255),
    branch_id uuid,
    customer_id uuid,
    reward_id uuid
);


--
-- Name: reservation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.reservation (
    id uuid NOT NULL,
    party_size integer,
    reservation_date_time timestamp(6) without time zone,
    status character varying(255),
    branch_id uuid,
    customer_id uuid,
    CONSTRAINT reservation_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'CONFIRMED'::character varying, 'CANCELLED'::character varying, 'COMPLETED'::character varying])::text[])))
);


--
-- Name: review; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.review (
    id uuid NOT NULL,
    comment character varying(1000),
    photo_url character varying(500),
    rating integer NOT NULL,
    menu_item_id uuid NOT NULL,
    visit_id uuid NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_review_rating_range CHECK (((rating >= 1) AND (rating <= 5)))
);


--
-- Name: reward; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.reward (
    id uuid NOT NULL,
    description character varying(255),
    name character varying(255) NOT NULL,
    points_required integer NOT NULL
);


--
-- Name: schedule; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.schedule (
    id uuid NOT NULL,
    closing_time time(6) without time zone NOT NULL,
    day character varying(255),
    opening_time time(6) without time zone NOT NULL,
    branch_id uuid,
    CONSTRAINT schedule_day_check CHECK (((day)::text = ANY ((ARRAY['MONDAY'::character varying, 'TUESDAY'::character varying, 'WEDNESDAY'::character varying, 'THURSDAY'::character varying, 'FRIDAY'::character varying, 'SATURDAY'::character varying, 'SUNDAY'::character varying])::text[])))
);


--
-- Name: visit; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.visit (
    id uuid NOT NULL,
    origin character varying(255),
    penalty_applied boolean,
    status character varying(255),
    visit_date timestamp(6) without time zone,
    branch_id uuid,
    customer_id uuid,
    reservation_id uuid,
    CONSTRAINT visit_origin_check CHECK (((origin)::text = ANY ((ARRAY['RESERVATION'::character varying, 'WALK_IN'::character varying])::text[]))),
    CONSTRAINT visit_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'ACTIVE'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[])))
);


--
-- Name: address address_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.address
    ADD CONSTRAINT address_pkey PRIMARY KEY (id);


--
-- Name: app_user app_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.app_user
    ADD CONSTRAINT app_user_pkey PRIMARY KEY (id);


--
-- Name: branch_address branch_address_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch_address
    ADD CONSTRAINT branch_address_pkey PRIMARY KEY (id);


--
-- Name: branch branch_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch
    ADD CONSTRAINT branch_pkey PRIMARY KEY (id);


--
-- Name: brand brand_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT brand_pkey PRIMARY KEY (id);


--
-- Name: brand_subscription brand_subscription_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.brand_subscription
    ADD CONSTRAINT brand_subscription_pkey PRIMARY KEY (id);


--
-- Name: customer customer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer
    ADD CONSTRAINT customer_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: manager manager_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.manager
    ADD CONSTRAINT manager_pkey PRIMARY KEY (id);


--
-- Name: menu_item menu_item_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_item
    ADD CONSTRAINT menu_item_pkey PRIMARY KEY (id);


--
-- Name: menu menu_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu
    ADD CONSTRAINT menu_pkey PRIMARY KEY (id);


--
-- Name: menu_section menu_section_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_section
    ADD CONSTRAINT menu_section_pkey PRIMARY KEY (id);


--
-- Name: owner owner_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.owner
    ADD CONSTRAINT owner_pkey PRIMARY KEY (id);


--
-- Name: password_reset_token password_reset_token_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.password_reset_token
    ADD CONSTRAINT password_reset_token_pkey PRIMARY KEY (id);


--
-- Name: product product_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.product
    ADD CONSTRAINT product_pkey PRIMARY KEY (id);


--
-- Name: redemption redemption_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.redemption
    ADD CONSTRAINT redemption_pkey PRIMARY KEY (id);


--
-- Name: reservation reservation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reservation
    ADD CONSTRAINT reservation_pkey PRIMARY KEY (id);


--
-- Name: review review_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT review_pkey PRIMARY KEY (id);


--
-- Name: reward reward_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reward
    ADD CONSTRAINT reward_pkey PRIMARY KEY (id);


--
-- Name: schedule schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.schedule
    ADD CONSTRAINT schedule_pkey PRIMARY KEY (id);


--
-- Name: app_user uk_1j9d9a06i600gd43uu3km82jw; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.app_user
    ADD CONSTRAINT uk_1j9d9a06i600gd43uu3km82jw UNIQUE (email);


--
-- Name: branch uk_3106uqgwx0mgx183sxeu3koln; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch
    ADD CONSTRAINT uk_3106uqgwx0mgx183sxeu3koln UNIQUE (address_id);


--
-- Name: manager uk_3hyh7cojmnorm758v6gwju85f; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.manager
    ADD CONSTRAINT uk_3hyh7cojmnorm758v6gwju85f UNIQUE (cuil);


--
-- Name: app_user uk_app_user_username; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.app_user
    ADD CONSTRAINT uk_app_user_username UNIQUE (username);


--
-- Name: app_user uk_eqtdr199muta0ugiew9p0igl6; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.app_user
    ADD CONSTRAINT uk_eqtdr199muta0ugiew9p0igl6 UNIQUE (cognito_id);


--
-- Name: password_reset_token uk_g0guo4k8krgpwuagos61oc06j; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.password_reset_token
    ADD CONSTRAINT uk_g0guo4k8krgpwuagos61oc06j UNIQUE (token);


--
-- Name: branch uk_gpha4yltwysmykjwvrlsjfgsr; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch
    ADD CONSTRAINT uk_gpha4yltwysmykjwvrlsjfgsr UNIQUE (qr_token);


--
-- Name: brand_subscription uk_ka9eka1uv3h2l60t1sjum68vf; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.brand_subscription
    ADD CONSTRAINT uk_ka9eka1uv3h2l60t1sjum68vf UNIQUE (brand_id);


--
-- Name: owner uk_kulac585ehgnl0o6ooinggrbk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.owner
    ADD CONSTRAINT uk_kulac585ehgnl0o6ooinggrbk UNIQUE (cuit);


--
-- Name: menu_item uk_menu_item_section_product; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_item
    ADD CONSTRAINT uk_menu_item_section_product UNIQUE (menu_section_id, product_id);


--
-- Name: review uk_review_visit_menu_item; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT uk_review_visit_menu_item UNIQUE (visit_id, menu_item_id);


--
-- Name: visit visit_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.visit
    ADD CONSTRAINT visit_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: idx_menu_branch_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_menu_branch_id ON public.menu USING btree (branch_id);


--
-- Name: idx_menu_item_section_eligible; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_menu_item_section_eligible ON public.menu_item USING btree (menu_section_id, is_active, is_available, is_out_of_stock);


--
-- Name: idx_menu_item_section_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_menu_item_section_id ON public.menu_item USING btree (menu_section_id);


--
-- Name: idx_menu_section_menu_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_menu_section_menu_id ON public.menu_section USING btree (menu_id);


--
-- Name: idx_product_normalized_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_product_normalized_name ON public.product USING btree (normalized_name);


--
-- Name: idx_review_menu_item; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_review_menu_item ON public.review USING btree (menu_item_id);


--
-- Name: uk_visit_active_customer_branch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_visit_active_customer_branch ON public.visit USING btree (customer_id, branch_id) WHERE ((status)::text = 'ACTIVE'::text);


--
-- Name: menu_item fk15mh93cvqy0wv1etwt4sa8vqa; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_item
    ADD CONSTRAINT fk15mh93cvqy0wv1etwt4sa8vqa FOREIGN KEY (product_id) REFERENCES public.product(id);


--
-- Name: branch fk171xiuyh1sisgk27bybv225vj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch
    ADD CONSTRAINT fk171xiuyh1sisgk27bybv225vj FOREIGN KEY (address_id) REFERENCES public.branch_address(id);


--
-- Name: review fk2lhkhqg6aw5fg2bwdda6mick0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT fk2lhkhqg6aw5fg2bwdda6mick0 FOREIGN KEY (menu_item_id) REFERENCES public.menu_item(id);


--
-- Name: menu_item fk3ucf31yqm1jd1pc22pdgo6t8m; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_item
    ADD CONSTRAINT fk3ucf31yqm1jd1pc22pdgo6t8m FOREIGN KEY (branch_id) REFERENCES public.branch(id);


--
-- Name: reservation fk41v6ueo0hiran65w8y1cta2c2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reservation
    ADD CONSTRAINT fk41v6ueo0hiran65w8y1cta2c2 FOREIGN KEY (customer_id) REFERENCES public.customer(id);


--
-- Name: schedule fk4ak7m8did07y741qbt2mm45c0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.schedule
    ADD CONSTRAINT fk4ak7m8did07y741qbt2mm45c0 FOREIGN KEY (branch_id) REFERENCES public.branch(id);


--
-- Name: menu fk_menu_branch; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu
    ADD CONSTRAINT fk_menu_branch FOREIGN KEY (branch_id) REFERENCES public.branch(id) ON DELETE CASCADE;


--
-- Name: menu_item fk_menu_item_menu_section; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_item
    ADD CONSTRAINT fk_menu_item_menu_section FOREIGN KEY (menu_section_id) REFERENCES public.menu_section(id) ON DELETE CASCADE;


--
-- Name: menu_section fk_menu_section_menu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.menu_section
    ADD CONSTRAINT fk_menu_section_menu FOREIGN KEY (menu_id) REFERENCES public.menu(id) ON DELETE CASCADE;


--
-- Name: visit fkaboc3wqvnt2rxxa1guh8df1iq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.visit
    ADD CONSTRAINT fkaboc3wqvnt2rxxa1guh8df1iq FOREIGN KEY (branch_id) REFERENCES public.branch(id);


--
-- Name: brand_subscription fkau8rb8m9938uo55v4fbad6y7b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.brand_subscription
    ADD CONSTRAINT fkau8rb8m9938uo55v4fbad6y7b FOREIGN KEY (brand_id) REFERENCES public.brand(id);


--
-- Name: owner fkcby3v4w0301wwvoqye2glderw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.owner
    ADD CONSTRAINT fkcby3v4w0301wwvoqye2glderw FOREIGN KEY (id) REFERENCES public.app_user(id);


--
-- Name: visit fkeppsqp936tyry29a33fe7spoe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.visit
    ADD CONSTRAINT fkeppsqp936tyry29a33fe7spoe FOREIGN KEY (customer_id) REFERENCES public.customer(id);


--
-- Name: branch fkfcqv80m9yureoqml45ryy2yee; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch
    ADD CONSTRAINT fkfcqv80m9yureoqml45ryy2yee FOREIGN KEY (brand_id) REFERENCES public.brand(id);


--
-- Name: redemption fkfd4tu18x935qxuqolraxewdmf; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.redemption
    ADD CONSTRAINT fkfd4tu18x935qxuqolraxewdmf FOREIGN KEY (branch_id) REFERENCES public.branch(id);


--
-- Name: review fkhc463bjbajmuijxegdxyolrll; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT fkhc463bjbajmuijxegdxyolrll FOREIGN KEY (visit_id) REFERENCES public.visit(id);


--
-- Name: branch fki1p51wxk0stn8rqxjqvfr1br8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch
    ADD CONSTRAINT fki1p51wxk0stn8rqxjqvfr1br8 FOREIGN KEY (manager_id) REFERENCES public.manager(id);


--
-- Name: customer fkjlfgi6ceqby6oau1krf393ba7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer
    ADD CONSTRAINT fkjlfgi6ceqby6oau1krf393ba7 FOREIGN KEY (id) REFERENCES public.app_user(id);


--
-- Name: redemption fkjo551xcfx2ch27i8v99q6v6xg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.redemption
    ADD CONSTRAINT fkjo551xcfx2ch27i8v99q6v6xg FOREIGN KEY (customer_id) REFERENCES public.customer(id);


--
-- Name: visit fkksem4hl88qhypfn4gmroiic37; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.visit
    ADD CONSTRAINT fkksem4hl88qhypfn4gmroiic37 FOREIGN KEY (reservation_id) REFERENCES public.reservation(id);


--
-- Name: password_reset_token fkli7wollcmb8tibymo3s94o57h; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.password_reset_token
    ADD CONSTRAINT fkli7wollcmb8tibymo3s94o57h FOREIGN KEY (user_id) REFERENCES public.app_user(id);


--
-- Name: reservation fklioab2ehkn3s2aaxm74912x1i; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reservation
    ADD CONSTRAINT fklioab2ehkn3s2aaxm74912x1i FOREIGN KEY (branch_id) REFERENCES public.branch(id);


--
-- Name: brand fklwhyte4s7g8vc27ymeus43qo9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT fklwhyte4s7g8vc27ymeus43qo9 FOREIGN KEY (owner_id) REFERENCES public.owner(id);


--
-- Name: branch_address fkr22ew0jbddab0yxqc5aoks1h6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch_address
    ADD CONSTRAINT fkr22ew0jbddab0yxqc5aoks1h6 FOREIGN KEY (id) REFERENCES public.address(id);


--
-- Name: redemption fkrxmg7dfqqxquvk2axasa0sbud; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.redemption
    ADD CONSTRAINT fkrxmg7dfqqxquvk2axasa0sbud FOREIGN KEY (reward_id) REFERENCES public.reward(id);


--
-- Name: product fks6cydsualtsrprvlf2bb3lcam; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.product
    ADD CONSTRAINT fks6cydsualtsrprvlf2bb3lcam FOREIGN KEY (brand_id) REFERENCES public.brand(id);


--
-- Name: manager fksnqi31uc306jfbm24s0d9rnej; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.manager
    ADD CONSTRAINT fksnqi31uc306jfbm24s0d9rnej FOREIGN KEY (id) REFERENCES public.app_user(id);


--
-- Name: branch_vibe_tag fkt2s5hx4sob0troxynk5n5nq4g; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch_vibe_tag
    ADD CONSTRAINT fkt2s5hx4sob0troxynk5n5nq4g FOREIGN KEY (branch_id) REFERENCES public.branch(id);


--
-- PostgreSQL database dump complete
--

