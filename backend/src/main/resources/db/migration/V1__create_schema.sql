-- ============================================================================
-- V1: Criacao do schema do Sistema de Agendamentos SaaS Multi-tenant
--
-- Estrategia adotada: "Shared Database, Shared Schema" — uma unica base
-- de dados e um unico conjunto de tabelas atende todos os tenants. O
-- isolamento entre empresas e garantido pela coluna tenant_id, presente em
-- toda tabela exceto "tenants" (que e a propria raiz do isolamento).
--
-- Sintaxe compativel com PostgreSQL 12+ e H2 (modo PostgreSQL). Para uso
-- com MySQL, troque "GENERATED ALWAYS AS IDENTITY" por "AUTO_INCREMENT" e
-- ajuste os tipos TIMESTAMP conforme necessario (ver README).
-- ============================================================================

CREATE TABLE tenants (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome_fantasia   VARCHAR(150) NOT NULL,
    cnpj_ficticio   VARCHAR(32)  NOT NULL,
    criado_em       TIMESTAMP    NOT NULL
);

CREATE TABLE profissionais (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL REFERENCES tenants(id),
    nome            VARCHAR(150) NOT NULL,
    especialidade   VARCHAR(150) NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_profissionais_tenant_id ON profissionais(tenant_id);

CREATE TABLE servicos (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id           BIGINT        NOT NULL REFERENCES tenants(id),
    nome                VARCHAR(150)  NOT NULL,
    preco               NUMERIC(10,2) NOT NULL,
    duracao_minutos     INTEGER       NOT NULL,
    ativo               BOOLEAN       NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_servicos_tenant_id ON servicos(tenant_id);

CREATE TABLE agendamentos (
    id                          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id                   BIGINT       NOT NULL REFERENCES tenants(id),
    cliente_nome                VARCHAR(150) NOT NULL,
    cliente_telefone            VARCHAR(32)  NOT NULL,
    data_hora                   TIMESTAMP    NOT NULL,
    status                      VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    profissional_id             BIGINT       NOT NULL REFERENCES profissionais(id),
    servico_id                  BIGINT       NOT NULL REFERENCES servicos(id),
    duracao_minutos_snapshot    INTEGER      NOT NULL,
    observacoes                 VARCHAR(500),
    CONSTRAINT chk_status CHECK (status IN ('PENDENTE', 'CONFIRMADO', 'CANCELADO'))
);
-- Indice composto: acelera tanto a busca de conflitos por profissional
-- quanto a listagem paginada por periodo, os dois acessos mais frequentes.
CREATE INDEX idx_agendamentos_tenant_profissional_data ON agendamentos(tenant_id, profissional_id, data_hora);
CREATE INDEX idx_agendamentos_tenant_data ON agendamentos(tenant_id, data_hora);
