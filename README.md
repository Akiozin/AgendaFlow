# AgendaFlow

[![Testes](https://github.com/Akiozin/AgendaFlow/actions/workflows/testes.yml/badge.svg)](https://github.com/Akiozin/AgendaFlow/actions/workflows/testes.yml)

Aplicação de demonstração de agendamentos em que várias empresas usam o mesmo sistema, cada uma com seus profissionais, serviços e horários.

**Demonstração:** https://agenda-flow-tau.vercel.app (o servidor gratuito pode levar alguns minutos para acordar)

**Tecnologias:** Java 17, Spring Boot 3, Spring Data JPA, Hibernate, PostgreSQL, Flyway, React, Docker Compose

## O que o sistema faz

- Recusa horários sobrepostos do mesmo profissional, conforme a duração de cada serviço
- Separa os dados de cada empresa, inclusive na busca por ID
- Lista agendamentos com paginação e filtros por período, status e profissional
- Desativa profissionais e serviços sem apagar o histórico
- Mostra um painel com os agendamentos dos próximos 7 dias

## Como funciona a separação por empresa

Todas as empresas compartilham o mesmo banco, e cada registro tem um `tenant_id`.

1. O front-end envia a empresa escolhida no cabeçalho `X-Tenant-ID`.
2. O `TenantInterceptor` valida a empresa e guarda o ID durante a requisição.
3. Um filtro do Hibernate limita as consultas a essa empresa. Um registro de outra empresa responde `404`.

## Como rodar

Com Docker, na raiz do projeto:

```bash
docker compose up --build
```

O front-end abre em http://localhost:8081 e a API em http://localhost:8080.

Sem Docker, com Java 17, Maven e Node.js 18 ou superior, em dois terminais:

```bash
cd backend
mvn spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

Nesse modo, a API usa o banco H2 em memória, e o front-end abre em http://localhost:5173. Três empresas de exemplo são criadas ao iniciar.

## Testes

```bash
cd backend
mvn verify
```

Os testes cobrem o isolamento entre empresas e o conflito de horários. O GitHub Actions roda os mesmos testes a cada push na `main` e a cada pull request.

## API

| Recurso | Endpoints |
|---|---|
| Empresas | `GET /api/tenants` |
| Profissionais | `GET`, `POST /api/profissionais` e `GET`, `PUT`, `DELETE /api/profissionais/{id}` |
| Serviços | `GET`, `POST /api/servicos` e `GET`, `PUT`, `DELETE /api/servicos/{id}` |
| Agendamentos | `GET`, `POST /api/agendamentos`, `GET /api/agendamentos/{id}` e `PATCH /api/agendamentos/{id}/status` |

Filtros de `GET /api/agendamentos`: `dataInicio`, `dataFim`, `status`, `profissionalId`, `page` e `size`.

Todos os endpoints exigem `X-Tenant-ID`, menos `/api/tenants`.

## Limitações

- Não há login: qualquer pessoa pode escolher a empresa. É uma decisão para a demonstração, e não serve para produção.
- Dois pedidos simultâneos ainda podem reservar o mesmo horário, porque a checagem não usa trava no banco.
