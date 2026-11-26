-- ============================================================================
-- Tabla de usuarios para Spring Security + relación con casos (PostgreSQL/Supabase)
-- ============================================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(100) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL, -- Hash BCrypt (60 caracteres)
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    email       VARCHAR(150) UNIQUE,
    matricula   VARCHAR(60),
    rol         VARCHAR(30) NOT NULL DEFAULT 'ABOGADO', -- 'ADMIN' o 'ABOGADO'
    activo      BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Relación con casos por username (usuario_propietario)
ALTER TABLE casos
    ADD COLUMN IF NOT EXISTS usuario_propietario VARCHAR(100);

UPDATE casos
SET usuario_propietario = 'abogado'
WHERE usuario_propietario IS NULL;

CREATE INDEX IF NOT EXISTS idx_casos_usuario_propietario ON casos(usuario_propietario);

-- Usuario inicial de prueba:
-- username: abogado | password: 123456 (hash BCrypt)
INSERT INTO usuarios (username, password, nombre, apellido, email, rol, activo)
VALUES (
    'abogado',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'M.',
    'Valenzuela',
    'valenzuela@estudio.com',
    'ADMIN',
    TRUE
)
ON CONFLICT (username) DO NOTHING;
