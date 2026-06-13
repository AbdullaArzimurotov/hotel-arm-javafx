-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS provided_services CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS stays CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS bookings CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS services CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS rooms CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS guests CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS audit_log CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP TABLE IF EXISTS admin_profiles CASCADE;
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP FUNCTION IF EXISTS find_available_rooms(DATE, DATE, VARCHAR);
-- Izoh: Eski obyekt mavjud bo`lsa o`chiriladi.
DROP FUNCTION IF EXISTS process_checkout(INT);

-- Izoh: SQL qatori vazifani bajaradi.
DO $$
-- Izoh: SQL qatori vazifani bajaradi.
BEGIN
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'hotel_admin') THEN
        -- Izoh: SQL qatori vazifani bajaradi.
        EXECUTE 'CREATE ROLE hotel_admin WITH LOGIN PASSWORD ''hotel2026''';
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    ELSE
        -- Izoh: SQL qatori vazifani bajaradi.
        EXECUTE 'ALTER ROLE hotel_admin WITH LOGIN PASSWORD ''hotel2026''';
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    END IF;
-- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
END;
$$;

-- Izoh: Jadval yaratiladi.
CREATE TABLE guests (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_guest      SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    full_name           VARCHAR(255) NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    passport_data VARCHAR(50)  NOT NULL UNIQUE,
    -- Izoh: SQL qatori vazifani bajaradi.
    phone_number  VARCHAR(20)
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE rooms (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_room        SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_number    INT           NOT NULL UNIQUE,
    -- Izoh: SQL qatori vazifani bajaradi.
    type           VARCHAR(50)   NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    price_per_day  DECIMAL(10,2) NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    status         VARCHAR(20)   NOT NULL DEFAULT 'free'
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE bookings (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_booking  SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    id_guest    INT REFERENCES guests(id_guest) ON DELETE SET NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    id_room     INT REFERENCES rooms(id_room) ON DELETE SET NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    start_date  DATE NOT NULL,
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    end_date    DATE NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    status      VARCHAR(20) NOT NULL DEFAULT 'active',
    -- Izoh: SQL qatori vazifani bajaradi.
    CONSTRAINT booking_date_check CHECK (end_date > start_date)
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE stays (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_stay        SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    id_guest       INT REFERENCES guests(id_guest) ON DELETE SET NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    id_room        INT REFERENCES rooms(id_room) ON DELETE SET NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    check_in_date  TIMESTAMP NOT NULL DEFAULT NOW(),
    -- Izoh: SQL qatori vazifani bajaradi.
    check_out_date TIMESTAMP,
    -- Izoh: SQL qatori vazifani bajaradi.
    total_cost     DECIMAL(10,2)
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE services (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_service    SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    service_name  VARCHAR(100) NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    price         DECIMAL(10,2) NOT NULL
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE provided_services (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_provided_service SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    id_stay             INT REFERENCES stays(id_stay) ON DELETE CASCADE,
    -- Izoh: SQL qatori vazifani bajaradi.
    id_service          INT REFERENCES services(id_service) ON DELETE SET NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    quantity            INT NOT NULL DEFAULT 1,
    -- Izoh: SQL qatori vazifani bajaradi.
    CONSTRAINT service_quantity_check CHECK (quantity > 0)
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE audit_log (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_audit       SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    table_name    VARCHAR(50),
    -- Izoh: SQL qatori vazifani bajaradi.
    action           VARCHAR(20),
    -- Izoh: SQL qatori vazifani bajaradi.
    username  VARCHAR(50),
    -- Izoh: SQL qatori vazifani bajaradi.
    created_at     TIMESTAMP DEFAULT NOW(),
    -- Izoh: SQL qatori vazifani bajaradi.
    description         TEXT
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Jadval yaratiladi.
CREATE TABLE admin_profiles (
    -- Izoh: SQL qatori vazifani bajaradi.
    id_admin      SERIAL PRIMARY KEY,
    -- Izoh: SQL qatori vazifani bajaradi.
    login         VARCHAR(80)  NOT NULL UNIQUE,
    -- Izoh: SQL qatori vazifani bajaradi.
    password_hash VARCHAR(255) NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    display_name  VARCHAR(160) NOT NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    photo_path    TEXT,
    -- Izoh: SQL qatori vazifani bajaradi.
    updated_at    TIMESTAMP DEFAULT NOW()
-- Izoh: SQL qatori vazifani bajaradi.
);

-- Izoh: Funksiya yaratiladi yoki yangilanadi.
CREATE OR REPLACE FUNCTION find_available_rooms(
    -- Izoh: SQL qatori vazifani bajaradi.
    p_start DATE, p_end DATE, p_type VARCHAR
-- Izoh: SQL qatori vazifani bajaradi.
) RETURNS TABLE(id_room INT, room_number INT, type VARCHAR, price_per_day DECIMAL) AS $$
-- Izoh: SQL qatori vazifani bajaradi.
BEGIN
    -- Izoh: Funksiya natijasi qaytariladi.
    RETURN QUERY
    -- Izoh: Kerakli ma`lumot tanlanadi.
    SELECT r.id_room, r.room_number, r.type, r.price_per_day
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    FROM rooms r
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    WHERE r.type = p_type
      -- Izoh: SQL qatori vazifani bajaradi.
      AND r.id_room NOT IN (
          -- Izoh: Kerakli ma`lumot tanlanadi.
          SELECT b.id_room
          -- Izoh: So`rov manbasi yoki sharti belgilanadi.
          FROM bookings b
          -- Izoh: So`rov manbasi yoki sharti belgilanadi.
          WHERE b.status = 'active'
            -- Izoh: SQL qatori vazifani bajaradi.
            AND b.start_date < p_end
            -- Izoh: SQL qatori vazifani bajaradi.
            AND b.end_date > p_start
      -- Izoh: SQL qatori vazifani bajaradi.
      )
      -- Izoh: SQL qatori vazifani bajaradi.
      AND r.id_room NOT IN (
          -- Izoh: Kerakli ma`lumot tanlanadi.
          SELECT s.id_room
          -- Izoh: So`rov manbasi yoki sharti belgilanadi.
          FROM stays s
          -- Izoh: So`rov manbasi yoki sharti belgilanadi.
          WHERE s.check_out_date IS NULL
      -- Izoh: SQL qatori vazifani bajaradi.
      )
    -- Izoh: SQL qatori vazifani bajaradi.
    ORDER BY r.room_number;
-- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
END;
$$ LANGUAGE plpgsql;

-- Izoh: Funksiya yaratiladi yoki yangilanadi.
CREATE OR REPLACE FUNCTION process_checkout(p_id_stay INT)
-- Izoh: Funksiya natijasi qaytariladi.
RETURNS DECIMAL AS $$
-- Izoh: SQL qatori vazifani bajaradi.
DECLARE
    -- Izoh: SQL qatori vazifani bajaradi.
    v_total DECIMAL := 0;
    -- Izoh: SQL qatori vazifani bajaradi.
    v_days INT;
    -- Izoh: SQL qatori vazifani bajaradi.
    v_price DECIMAL;
-- Izoh: SQL qatori vazifani bajaradi.
BEGIN
    -- Izoh: Kerakli ma`lumot tanlanadi.
    SELECT GREATEST(1, CEIL(EXTRACT(EPOCH FROM (NOW() - s.check_in_date)) / 86400.0)::INT),
           -- Izoh: SQL qatori vazifani bajaradi.
           r.price_per_day
    -- Izoh: SQL qatori vazifani bajaradi.
    INTO v_days, v_price
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    FROM stays s
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    JOIN rooms r ON r.id_room = s.id_room
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    WHERE s.id_stay = p_id_stay;

    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    IF v_days IS NULL OR v_price IS NULL THEN
        -- Izoh: SQL qatori vazifani bajaradi.
        RAISE EXCEPTION 'Stay with id % was not found', p_id_stay;
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    END IF;

    -- Izoh: SQL qatori vazifani bajaradi.
    v_total := v_days * v_price;

    -- Izoh: Kerakli ma`lumot tanlanadi.
    SELECT v_total + COALESCE(SUM(xs.price * k.quantity), 0)
    -- Izoh: SQL qatori vazifani bajaradi.
    INTO v_total
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    FROM provided_services k
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    JOIN services xs ON xs.id_service = k.id_service
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    WHERE k.id_stay = p_id_stay;

    -- Izoh: Mavjud yozuv yangilanadi.
    UPDATE stays
    -- Izoh: SQL qatori vazifani bajaradi.
    SET check_out_date = NOW(), total_cost = v_total
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    WHERE id_stay = p_id_stay;

    -- Izoh: Mavjud yozuv yangilanadi.
    UPDATE rooms r
    -- Izoh: SQL qatori vazifani bajaradi.
    SET status = 'free'
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    FROM stays s
    -- Izoh: So`rov manbasi yoki sharti belgilanadi.
    WHERE s.id_stay = p_id_stay AND r.id_room = s.id_room;

    -- Izoh: Funksiya natijasi qaytariladi.
    RETURN v_total;
-- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
END;
$$ LANGUAGE plpgsql;

-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO rooms (room_number, type, price_per_day, status)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    100 + room_index AS room_number,
    -- Izoh: SQL qatori vazifani bajaradi.
    CASE (room_index - 1) % 5
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 0 THEN 'single'
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 1 THEN 'double'
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 2 THEN 'junior_suite'
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 3 THEN 'suite'
        -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
        ELSE 'multi_bed'
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    END AS type,
    -- Izoh: SQL qatori vazifani bajaradi.
    CASE (room_index - 1) % 5
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 0 THEN 1200.00
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 1 THEN 1800.00
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 2 THEN 2800.00
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 3 THEN 4500.00
        -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
        ELSE 900.00
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    END AS price_per_day,
    -- Izoh: SQL qatori vazifani bajaradi.
    'free'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(1, 120) AS room(room_index);

-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO guests (full_name, passport_data, phone_number) VALUES
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Абдуллаев Азизбек Нодирович', 'AA1203456', '+998901112233'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Каримова Мадина Шухратовна', 'AA1203457', '+998901112234'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Юсупов Бехруз Акмалович', 'AA1203458', '+998901112235'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Исмоилова Дилноза Рустамовна', 'AA1203459', '+998901112236'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Рахимов Жасур Илхомович', 'AA1203460', '+998901112237'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Турсунова Нилуфар Алишеровна', 'AA1203461', '+998901112238'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Саидов Миржалол Анварович', 'AA1203462', '+998901112239'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Кадырова Мохира Бахтиёровна', 'AA1203463', '+998901112240'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Назаров Шерзод Улугбекович', 'AA1203464', '+998901112241'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Умарова Гузаль Салимовна', 'AA1203465', '+998901112242'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Хамидов Фаррух Зафарович', 'AA1203466', '+998901112243'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Мирзаева Шахноза Камоловна', 'AA1203467', '+998901112244'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Пулатов Санжар Равшанович', 'AA1203468', '+998901112245'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Алимова Малика Тохировна', 'AA1203469', '+998901112246'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Эргашев Бобур Бахромович', 'AA1203470', '+998901112247'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Расулова Азиза Олимовна', 'AA1203471', '+998901112248'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Холматов Дониёр Собирович', 'AA1203472', '+998901112249'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Сатторова Зилола Фарходовна', 'AA1203473', '+998901112250'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Туляганов Тимур Шавкатович', 'AA1203474', '+998901112251'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Норкулова Феруза Алишевна', 'AA1203475', '+998901112252'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Мамаджанов Ислом Ботирович', 'AA1203476', '+998901112253'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Касымова Лайло Муродовна', 'AA1203477', '+998901112254'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Шарипов Камрон Элдорович', 'AA1203478', '+998901112255'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Джураева Нафиса Равиловна', 'AA1203479', '+998901112256'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Ахмедов Самандар Отабекович', 'AA1203480', '+998901112257'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Ибрагимова Ситора Азаматовна', 'AA1203481', '+998901112258'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Худайбердиев Шохрух Алишерович', 'AA1203482', '+998901112259'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Мусаева Дилфуза Нематовна', 'AA1203483', '+998901112260'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Бекмуродов Алишер Курбанович', 'AA1203484', '+998901112261'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Тешабоева Нодира Абдугаффоровна', 'AA1203485', '+998901112262'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Рустамов Жавохир Комилович', 'AA1203486', '+998901112263'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Султанова Гулчехра Мирзоевна', 'AA1203487', '+998901112264'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Файзиев Улугбек Закирович', 'AA1203488', '+998901112265'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Очилова Шахло Баходировна', 'AA1203489', '+998901112266'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Собиров Шерали Хасанович', 'AA1203490', '+998901112267'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Хакимова Мехринисо Дилшодовна', 'AA1203491', '+998901112268'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Ганиев Сардор Бахтиярович', 'AA1203492', '+998901112269'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Ниязова Мубина Илдаровна', 'AA1203493', '+998901112270'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Юлдашев Темур Маликович', 'AA1203494', '+998901112271'),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Рахматова Дилором Жасуровна', 'AA1203495', '+998901112272');

-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO services (service_name, price) VALUES
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Breakfast', 350.00),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Laundry', 500.00),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Transfer', 1200.00),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Safe', 200.00),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Dinner', 700.00),
    -- Izoh: SQL qatori vazifani bajaradi.
    ('Mini bar', 450.00);

-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO admin_profiles (login, password_hash, display_name, photo_path) VALUES
    -- Izoh: SQL qatori vazifani bajaradi.
    ('hotel_admin', '65536:KFfvevjTVCacx/2eyXJePA==:K2kSF5kwjpyUwygGl5mXuYGXb4oKMsUxL7Q2i+4+S7s=', 'Hotel administrator', NULL);

-- 10 клиентов со статусом "booked": активные бронирования.
-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO bookings (id_guest, id_room, start_date, end_date, status)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    guest_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE + ((guest_index - 1) % 5),
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE + ((guest_index - 1) % 5) + 3,
    -- Izoh: SQL qatori vazifani bajaradi.
    'active'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(1, 10) AS guest(guest_index)
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
JOIN generate_series(1, 10) AS room(room_index) ON room.room_index = guest.guest_index;

-- Izoh: Mavjud yozuv yangilanadi.
UPDATE rooms
-- Izoh: SQL qatori vazifani bajaradi.
SET status = 'booked'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
WHERE id_room BETWEEN 1 AND 10;

-- 10 клиентов со статусом "occupied": выполненная бронь и activeе проживание.
-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO bookings (id_guest, id_room, start_date, end_date, status)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    guest_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE - 1,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE + 2,
    -- Izoh: SQL qatori vazifani bajaradi.
    'completed'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(11, 20) AS guest(guest_index)
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
JOIN generate_series(11, 20) AS room(room_index) ON room.room_index = guest.guest_index;

-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO stays (id_guest, id_room, check_in_date, check_out_date, total_cost)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    guest_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    NOW() - ((guest_index - 10) || ' days')::INTERVAL,
    -- Izoh: SQL qatori vazifani bajaradi.
    NULL,
    -- Izoh: SQL qatori vazifani bajaradi.
    NULL
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(11, 20) AS guest(guest_index)
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
JOIN generate_series(11, 20) AS room(room_index) ON room.room_index = guest.guest_index;

-- Izoh: Mavjud yozuv yangilanadi.
UPDATE rooms
-- Izoh: SQL qatori vazifani bajaradi.
SET status = 'occupied'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
WHERE id_room BETWEEN 11 AND 20;

-- 10 клиентов с завершенным проживанием: комнаты снова свободны.
-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO bookings (id_guest, id_room, start_date, end_date, status)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    guest_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE - 14,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE - 10,
    -- Izoh: SQL qatori vazifani bajaradi.
    'completed'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(21, 30) AS guest(guest_index)
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
JOIN generate_series(21, 30) AS room(room_index) ON room.room_index = guest.guest_index;

-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO stays (id_guest, id_room, check_in_date, check_out_date, total_cost)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    guest_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    NOW() - INTERVAL '14 days',
    -- Izoh: SQL qatori vazifani bajaradi.
    NOW() - INTERVAL '10 days',
    -- Izoh: SQL qatori vazifani bajaradi.
    CASE (room_index - 1) % 5
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 0 THEN 4 * 1200.00
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 1 THEN 4 * 1800.00
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 2 THEN 4 * 2800.00
        -- Izoh: SQL qatori vazifani bajaradi.
        WHEN 3 THEN 4 * 4500.00
        -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
        ELSE 4 * 900.00
    -- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
    END
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(21, 30) AS guest(guest_index)
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
JOIN generate_series(21, 30) AS room(room_index) ON room.room_index = guest.guest_index;

-- Еще 10 клиентов с отмененным бронированием для истории.
-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO bookings (id_guest, id_room, start_date, end_date, status)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    guest_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    room_index,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE + 7,
    -- Izoh: SQL qatori vazifani bajaradi.
    CURRENT_DATE + 10,
    -- Izoh: SQL qatori vazifani bajaradi.
    'cancelled'
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM generate_series(31, 40) AS guest(guest_index)
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
JOIN generate_series(31, 40) AS room(room_index) ON room.room_index = guest.guest_index;

-- Дополнительные услуги для активных проживаний.
-- Izoh: Boshlang`ich ma`lumot kiritiladi.
INSERT INTO provided_services (id_stay, id_service, quantity)
-- Izoh: SQL qatori vazifani bajaradi.
SELECT
    -- Izoh: SQL qatori vazifani bajaradi.
    id_stay,
    -- Izoh: SQL qatori vazifani bajaradi.
    ((id_stay - 1) % 6) + 1,
    -- Izoh: SQL qatori vazifani bajaradi.
    ((id_stay - 1) % 3) + 1
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
FROM stays
-- Izoh: So`rov manbasi yoki sharti belgilanadi.
WHERE id_stay BETWEEN 1 AND 10;

-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE guests OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE rooms OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE bookings OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE stays OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE services OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE provided_services OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE audit_log OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER TABLE admin_profiles OWNER TO hotel_admin;

-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE guests_id_guest_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE rooms_id_room_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE bookings_id_booking_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE stays_id_stay_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE services_id_service_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE provided_services_id_provided_service_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE audit_log_id_audit_seq OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER SEQUENCE admin_profiles_id_admin_seq OWNER TO hotel_admin;

-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER FUNCTION find_available_rooms(DATE, DATE, VARCHAR) OWNER TO hotel_admin;
-- Izoh: Obyekt egasi yoki huquqi sozlanadi.
ALTER FUNCTION process_checkout(INT) OWNER TO hotel_admin;

-- Izoh: SQL qatori vazifani bajaradi.
DO $$
-- Izoh: SQL qatori vazifani bajaradi.
BEGIN
    -- Izoh: SQL qatori vazifani bajaradi.
    EXECUTE format('GRANT CONNECT ON DATABASE %I TO hotel_admin', current_database());
-- Izoh: PL/pgSQL boshqaruv oqimi belgilanadi.
END;
$$;

-- Izoh: Ruxsatlar beriladi.
GRANT USAGE, CREATE ON SCHEMA public TO hotel_admin;
-- Izoh: Ruxsatlar beriladi.
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO hotel_admin;
-- Izoh: Ruxsatlar beriladi.
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO hotel_admin;
-- Izoh: Ruxsatlar beriladi.
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO hotel_admin;
