-- 1. Ajustar dados existentes na tabela users antes das constraints
UPDATE users SET email = LOWER(email);
UPDATE users SET role = REPLACE(role, 'ROLE_', '') WHERE role LIKE 'ROLE_%';

-- 2. Evoluir a tabela users para o schema final
ALTER TABLE users RENAME COLUMN password TO password_hash;
ALTER TABLE users ALTER COLUMN email TYPE VARCHAR(255);
ALTER TABLE users ALTER COLUMN role TYPE VARCHAR(20);
ALTER TABLE users ALTER COLUMN role SET DEFAULT 'CLIENT';

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS full_name  VARCHAR(100) NOT NULL DEFAULT 'Usuario',
    ADD COLUMN IF NOT EXISTS phone      VARCHAR(20),
    ADD COLUMN IF NOT EXISTS bio        TEXT,
    ADD COLUMN IF NOT EXISTS avatar_url VARCHAR(500),
    ADD COLUMN IF NOT EXISTS is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP    NOT NULL DEFAULT NOW();

ALTER TABLE users ALTER COLUMN full_name DROP DEFAULT;

ALTER TABLE users
    ADD CONSTRAINT chk_users_email_low CHECK (email = LOWER(email)),
    ADD CONSTRAINT chk_users_role      CHECK (role IN ('ADMIN', 'PROVIDER', 'CLIENT'));

-- 3. Criar tabela services
CREATE TABLE IF NOT EXISTS services (
    id           BIGSERIAL      PRIMARY KEY,
    title        VARCHAR(150)   NOT NULL,
    description  TEXT,
    price        NUMERIC(10,2)  NOT NULL,
    category     VARCHAR(50)    NOT NULL,
    provider_id  BIGINT         NOT NULL,
    is_active    BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_services_provider  FOREIGN KEY (provider_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_services_price    CHECK (price > 0),
    CONSTRAINT chk_services_category CHECK (category IN (
        'LIMPEZA', 'DIARISTA', 'ENCANAMENTO', 'ELETRICA', 'JARDINAGEM', 'PINTURA',
        'MARCENARIA', 'PEDREIRO', 'DEDETIZACAO', 'AR_CONDICIONADO', 'CHAVEIRO',
        'MONTAGEM_MOVEIS', 'MUDANCA', 'SUPORTE_TECNICO', 'MANUTENCAO_COMPUTADORES',
        'DESENVOLVIMENTO_SOFTWARE', 'REDES_E_INFRAESTRUTURA', 'SEGURANCA_DIGITAL',
        'RECUPERACAO_DE_DADOS', 'CONSULTORIA_TI', 'OUTROS'))
);

CREATE INDEX IF NOT EXISTS idx_services_provider ON services (provider_id);
CREATE INDEX IF NOT EXISTS idx_services_category ON services (category) WHERE is_active;

-- 4. Criar tabela service_requests
CREATE TABLE IF NOT EXISTS service_requests (
    id            BIGSERIAL      PRIMARY KEY,
    service_id    BIGINT         NOT NULL,
    client_id     BIGINT         NOT NULL,
    status        VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    scheduled_at  TIMESTAMP,
    notes         TEXT,
    total_price   NUMERIC(10,2)  NOT NULL,
    created_at    TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_requests_service FOREIGN KEY (service_id) REFERENCES services (id) ON DELETE RESTRICT,
    CONSTRAINT fk_requests_client  FOREIGN KEY (client_id)  REFERENCES users (id)    ON DELETE RESTRICT,
    CONSTRAINT chk_requests_status CHECK (status IN ('PENDING', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_requests_price  CHECK (total_price > 0)
);

CREATE INDEX IF NOT EXISTS idx_requests_service ON service_requests (service_id);
CREATE INDEX IF NOT EXISTS idx_requests_client  ON service_requests (client_id);
CREATE INDEX IF NOT EXISTS idx_requests_status  ON service_requests (status);

-- 5. Criar tabela reviews
CREATE TABLE IF NOT EXISTS reviews (
    id           BIGSERIAL  PRIMARY KEY,
    request_id   BIGINT     NOT NULL,
    reviewer_id  BIGINT     NOT NULL,
    rating       SMALLINT   NOT NULL,
    comment      TEXT,
    created_at   TIMESTAMP  NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_reviews_request   UNIQUE (request_id),
    CONSTRAINT fk_reviews_request   FOREIGN KEY (request_id)  REFERENCES service_requests (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reviews_reviewer  FOREIGN KEY (reviewer_id) REFERENCES users (id)            ON DELETE RESTRICT,
    CONSTRAINT chk_reviews_rating   CHECK (rating BETWEEN 1 AND 5)
);

CREATE INDEX IF NOT EXISTS idx_reviews_reviewer ON reviews (reviewer_id);