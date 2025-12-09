-- ServerScope canonical schema (latest)
-- Database: serverscope
-- All tables prefixed with ss_

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =====================================================================
-- 1. Customers
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_customer (
    id                  BIGSERIAL PRIMARY KEY,
    ip_address_private  TEXT,
    ip_address_public   TEXT,
    code                TEXT UNIQUE,
    name                TEXT NOT NULL UNIQUE,
    description         TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 2. Servers (per customer)
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_server (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT NOT NULL REFERENCES ss_customer(id) ON DELETE CASCADE,
    code                TEXT NOT NULL,
    hostname            TEXT NOT NULL,
    ip_address_private  TEXT,
    ip_address_public   TEXT,
    environment         TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ss_server_uk_customer_code UNIQUE (customer_id, code)
);

CREATE INDEX IF NOT EXISTS ss_server_customer_idx ON ss_server (customer_id);
CREATE INDEX IF NOT EXISTS ss_server_ip_private_idx ON ss_server (ip_address_private);

-- =====================================================================
-- 3. Capture sessions
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_capture_session (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT NOT NULL REFERENCES ss_customer(id) ON DELETE CASCADE,
    server_id           BIGINT NOT NULL REFERENCES ss_server(id) ON DELETE CASCADE,
    ip_address_private  TEXT,
    status              TEXT NOT NULL,           -- running | success | failed
    trigger_type        TEXT NOT NULL,           -- manual | api | schedule | agent
    triggered_by        TEXT,
    started_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ended_at            TIMESTAMPTZ,
    error_message       TEXT
);

CREATE INDEX IF NOT EXISTS ss_capture_session_server_idx
    ON ss_capture_session (server_id, started_at DESC);
CREATE INDEX IF NOT EXISTS ss_capture_session_customer_idx
    ON ss_capture_session (customer_id, started_at DESC);

-- =====================================================================
-- 4. Server specs (key/value metrics per capture)
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_server_spec (
    id                  BIGSERIAL PRIMARY KEY,
    server_id           BIGINT NOT NULL REFERENCES ss_server(id) ON DELETE CASCADE,
    capture_id          BIGINT NOT NULL REFERENCES ss_capture_session(id) ON DELETE CASCADE,
    ip_address_private  TEXT,
    namespace           TEXT NOT NULL,           -- system, os, cpu, memory, load, uptime, cmd_ameyo_status, etc.
    key                 TEXT NOT NULL,
    value               TEXT NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS ss_server_spec_server_capture_idx
    ON ss_server_spec (server_id, capture_id);
CREATE INDEX IF NOT EXISTS ss_server_spec_namespace_idx
    ON ss_server_spec (namespace, key);

-- =====================================================================
-- 5. Package inventory
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_package_inventory (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT NOT NULL REFERENCES ss_customer(id) ON DELETE CASCADE,
    server_id           BIGINT NOT NULL REFERENCES ss_server(id) ON DELETE CASCADE,
    capture_id          BIGINT NOT NULL REFERENCES ss_capture_session(id) ON DELETE CASCADE,
    ip_address_private  TEXT,
    name                TEXT,        -- full rpm string (php-8.2.29-1.el8.remi.x86_64)
    pkg_name            TEXT,        -- base name (php)
    version             TEXT,
    release             TEXT,
    arch                TEXT,
    group_tag           TEXT,        -- logical group like ameyo_stack, db, php, web, etc.
    raw_line            TEXT NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS ss_package_inventory_server_capture_idx
    ON ss_package_inventory (server_id, capture_id);
CREATE INDEX IF NOT EXISTS ss_package_inventory_pkg_idx
    ON ss_package_inventory (pkg_name);

-- =====================================================================
-- 6. Dependency checks
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_dependency_check (
    id                      BIGSERIAL PRIMARY KEY,
    customer_id             BIGINT NOT NULL REFERENCES ss_customer(id) ON DELETE CASCADE,
    server_id               BIGINT NOT NULL REFERENCES ss_server(id) ON DELETE CASCADE,
    capture_id              BIGINT NOT NULL REFERENCES ss_capture_session(id) ON DELETE CASCADE,
    ip_address_private      TEXT,
    module                  TEXT,           -- php, db, ameyo_stack, web, etc.
    name                    TEXT,           -- human-friendly
    required                BOOLEAN NOT NULL DEFAULT TRUE,
    required_package_name   TEXT,
    status                  TEXT NOT NULL,  -- ok / missing / warning
    details                 TEXT,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS ss_dependency_check_server_capture_idx
    ON ss_dependency_check (server_id, capture_id);

-- =====================================================================
-- 7. Server volumes
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_server_volume (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT NOT NULL REFERENCES ss_customer(id) ON DELETE CASCADE,
    server_id           BIGINT NOT NULL REFERENCES ss_server(id) ON DELETE CASCADE,
    ip_address_private  TEXT,
    capture_id          BIGINT NOT NULL REFERENCES ss_capture_session(id) ON DELETE CASCADE,
    filesystem          TEXT,
    mount_point         TEXT,
    size_kb             BIGINT,
    used_kb             BIGINT,
    use_percent         INT,
    captured_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS ss_server_volume_server_capture_idx
    ON ss_server_volume (server_id, capture_id);

-- =====================================================================
-- 8. Dump log (for dump operations)
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_dump_log (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT REFERENCES ss_customer(id) ON DELETE SET NULL,
    server_id           BIGINT REFERENCES ss_server(id) ON DELETE SET NULL,
    ip_address_private  TEXT,
    action_type         TEXT NOT NULL,     -- download / upload / sync
    status              TEXT NOT NULL,     -- success / fail
    file_path           TEXT,
    message             TEXT,
    triggered_by        TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS ss_dump_log_customer_idx
    ON ss_dump_log (customer_id, created_at DESC);

-- =====================================================================
-- 9. Report log (for report generation)
-- =====================================================================
CREATE TABLE IF NOT EXISTS ss_report_log (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT REFERENCES ss_customer(id) ON DELETE SET NULL,
    server_id           BIGINT REFERENCES ss_server(id) ON DELETE SET NULL,
    ip_address_private  TEXT,
    capture_id          BIGINT REFERENCES ss_capture_session(id) ON DELETE SET NULL,
    report_type         TEXT NOT NULL,     -- csv / xlsx / html / combined
    status              TEXT NOT NULL,     -- success / fail
    file_path           TEXT,
    message             TEXT,
    triggered_by        TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS ss_report_log_customer_idx
    ON ss_report_log (customer_id, created_at DESC);

-- =====================================================================
-- updated_at trigger for ss_customer and ss_server
-- =====================================================================
CREATE OR REPLACE FUNCTION ss_touch_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_trigger WHERE tgname = 'ss_customer_touch_updated_at'
    ) THEN
        CREATE TRIGGER ss_customer_touch_updated_at
            BEFORE UPDATE ON ss_customer
            FOR EACH ROW
            EXECUTE FUNCTION ss_touch_updated_at();
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_trigger WHERE tgname = 'ss_server_touch_updated_at'
    ) THEN
        CREATE TRIGGER ss_server_touch_updated_at
            BEFORE UPDATE ON ss_server
            FOR EACH ROW
            EXECUTE FUNCTION ss_touch_updated_at();
    END IF;
END;
$$;
