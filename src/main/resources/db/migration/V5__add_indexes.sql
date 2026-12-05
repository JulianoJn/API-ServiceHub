-- Índice para acelerar o login (busca por email na tabela users)
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Índice para acelerar buscas de prestadores por email
CREATE INDEX IF NOT EXISTS idx_providers_email ON providers(email);