-- =========================
-- AUTH SERVICE
-- =========================
CREATE USER auth_user WITH PASSWORD 'auth123';
CREATE DATABASE auth_db OWNER auth_user;
GRANT ALL PRIVILEGES ON DATABASE auth_db TO auth_user;

-- =========================
-- USER SERVICE
-- =========================
CREATE USER user_user WITH PASSWORD 'user123';
CREATE DATABASE user_db OWNER user_user;
GRANT ALL PRIVILEGES ON DATABASE user_db TO user_user;

-- =========================
-- ROOM SERVICE
-- =========================
CREATE USER room_user WITH PASSWORD 'room123';
CREATE DATABASE room_db OWNER room_user;
GRANT ALL PRIVILEGES ON DATABASE room_db TO room_user;

-- =========================
-- BOOKING SERVICE
-- =========================
CREATE USER booking_user WITH PASSWORD 'booking123';
CREATE DATABASE booking_db OWNER booking_user;
GRANT ALL PRIVILEGES ON DATABASE booking_db TO booking_user;
