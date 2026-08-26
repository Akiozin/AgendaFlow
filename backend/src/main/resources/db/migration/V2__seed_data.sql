-- ============================================================================
-- V2: Dados iniciais (seed) para que o recrutador nunca abra o sistema
-- vazio. Cadastra 3 tenants (empresas de segmentos diferentes, para deixar
-- claro que o sistema e generico) com profissionais e servicos proprios.
--
-- Os AGENDAMENTOS de exemplo (que precisam de datas relativas a "hoje")
-- sao inseridos em Java, por um ApplicationRunner, e nao aqui — ver
-- com.portfolio.agendamento.config.DemoDataSeeder. Isso evita depender de
-- funcoes de data especificas de cada banco (Postgres vs H2 vs MySQL) em
-- uma migration Flyway estatica.
-- ============================================================================

-- ------------------------------------------------------------------
-- Tenant 1: Studio Bella Hair (salao de beleza)
-- ------------------------------------------------------------------
INSERT INTO tenants (nome_fantasia, cnpj_ficticio, criado_em) VALUES
    ('Studio Bella Hair', '12.345.678/0001-90', CURRENT_TIMESTAMP);

INSERT INTO profissionais (tenant_id, nome, especialidade, ativo) VALUES
    (1, 'Camila Ferreira', 'Colorista', TRUE),
    (1, 'Rodrigo Alves',   'Barbeiro',  TRUE),
    (1, 'Juliana Prado',   'Manicure',  TRUE);

INSERT INTO servicos (tenant_id, nome, preco, duracao_minutos, ativo) VALUES
    (1, 'Corte Feminino',            120.00, 60,  TRUE),
    (1, 'Corte Masculino',           60.00,  30,  TRUE),
    (1, 'Coloracao Completa',        280.00, 120, TRUE),
    (1, 'Manicure + Pedicure',       90.00,  75,  TRUE);

-- ------------------------------------------------------------------
-- Tenant 2: Clinica OdontoVida (clinica odontologica)
-- ------------------------------------------------------------------
INSERT INTO tenants (nome_fantasia, cnpj_ficticio, criado_em) VALUES
    ('Clinica OdontoVida', '98.765.432/0001-10', CURRENT_TIMESTAMP);

INSERT INTO profissionais (tenant_id, nome, especialidade, ativo) VALUES
    (2, 'Dr. Marcelo Souza', 'Ortodontista',        TRUE),
    (2, 'Dra. Fernanda Lima', 'Clinico Geral',      TRUE);

INSERT INTO servicos (tenant_id, nome, preco, duracao_minutos, ativo) VALUES
    (2, 'Consulta de Avaliacao',   150.00, 30, TRUE),
    (2, 'Limpeza Dental',          180.00, 45, TRUE),
    (2, 'Manutencao de Aparelho',  200.00, 40, TRUE);

-- ------------------------------------------------------------------
-- Tenant 3: Consultoria Prisma (consultoria empresarial)
-- ------------------------------------------------------------------
INSERT INTO tenants (nome_fantasia, cnpj_ficticio, criado_em) VALUES
    ('Consultoria Prisma', '45.111.222/0001-33', CURRENT_TIMESTAMP);

INSERT INTO profissionais (tenant_id, nome, especialidade, ativo) VALUES
    (3, 'Beatriz Nogueira', 'Consultora Financeira', TRUE),
    (3, 'Thiago Martins',   'Consultor de RH',       TRUE);

INSERT INTO servicos (tenant_id, nome, preco, duracao_minutos, ativo) VALUES
    (3, 'Diagnostico Financeiro Inicial', 350.00, 60, TRUE),
    (3, 'Sessao de Mentoria',             250.00, 50, TRUE),
    (3, 'Auditoria de Processos de RH',   500.00, 90, TRUE);
