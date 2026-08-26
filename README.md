# AgendaFlow

### Plataforma SaaS de Agendamentos Multi-tenant

O **AgendaFlow** é uma plataforma de gerenciamento de agendamentos desenvolvida como projeto de portfólio, com arquitetura **SaaS Multi-tenant**.

A aplicação permite que diferentes empresas utilizem o mesmo sistema e a mesma base de dados, mantendo seus profissionais, serviços e agendamentos completamente isolados entre si.

O projeto foi desenvolvido com foco em demonstrar conhecimentos de **desenvolvimento full stack, APIs REST, arquitetura multi-tenant, persistência de dados, validação de regras de negócio e containerização**.

---

## ✨ Funcionalidades

- 🏢 Gerenciamento de múltiplas empresas (tenants)
- 👥 Cadastro e gerenciamento de profissionais
- 🛠️ Cadastro e gerenciamento de serviços
- 📅 Criação e gerenciamento de agendamentos
- 🔎 Filtros por período, status e profissional
- 📄 Paginação dos agendamentos
- ⏱️ Validação de conflitos de horários
- 🔄 Alteração do status dos agendamentos
- 🗑️ Soft delete de profissionais e serviços
- 📊 Dashboard com informações dos agendamentos
- 🔐 Isolamento de dados entre tenants
- 🌱 Dados de demonstração pré-configurados
- 🐳 Ambiente completo utilizando Docker Compose
- 🗃️ Versionamento do banco utilizando Flyway
- 💾 Suporte a H2 para execução simplificada
- 🐘 Suporte a PostgreSQL para ambientes de produção

---

## 🏢 Arquitetura Multi-tenant

O principal objetivo técnico do projeto é demonstrar uma implementação de **Multi-tenancy utilizando Shared Database + Shared Schema**.

Todas as empresas compartilham a mesma estrutura de banco de dados, porém os registros pertencentes a cada empresa são identificados através de `tenant_id`.

### Estrutura simplificada

```text
                    ┌─────────────────────┐
                    │      Front-end      │
                    │   React + Vite      │
                    └──────────┬──────────┘
                               │
                         X-Tenant-ID
                               │
                               ▼
                    ┌─────────────────────┐
                    │     REST API        │
                    │   Spring Boot       │
                    └──────────┬──────────┘
                               │
                    TenantInterceptor
                               │
                               ▼
                    ┌─────────────────────┐
                    │   TenantContext     │
                    │     ThreadLocal     │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │    Hibernate        │
                    │    Tenant Filter    │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │    PostgreSQL       │
                    │ Shared Database     │
                    │ Shared Schema       │
                    └─────────────────────┘
```

### Como o isolamento funciona

O front-end identifica a empresa selecionada e envia o seu identificador através do header:

```http
X-Tenant-ID: 1
```

No back-end, o `TenantInterceptor` intercepta as requisições da API e identifica o tenant ativo.

Esse contexto é armazenado durante a execução da requisição e utilizado pelo Hibernate para filtrar automaticamente os registros pertencentes à empresa atual.

Dessa forma, uma empresa não consegue consultar, alterar ou excluir dados pertencentes a outro tenant.

Além disso, quando um recurso de outro tenant é solicitado, a API retorna `404 Not Found`, evitando expor a existência de registros pertencentes a outras empresas.

---

## 🧩 Tecnologias utilizadas

### Back-end

- Java 17
- Spring Boot 3.3.4
- Spring Web
- Spring Data JPA
- Hibernate
- Bean Validation
- Lombok
- Flyway
- H2
- PostgreSQL
- Maven

### Front-end

- React 18
- Vite
- React Router
- Axios
- JavaScript
- HTML5
- CSS3

### Infraestrutura

- Docker
- Docker Compose
- PostgreSQL 16
- Nginx

---

## 📁 Estrutura do projeto

```text
agendamento-saas/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/portfolio/agendamento/
│   │       │       ├── config/
│   │       │       ├── controller/
│   │       │       ├── dto/
│   │       │       ├── exception/
│   │       │       ├── model/
│   │       │       ├── repository/
│   │       │       ├── service/
│   │       │       └── tenant/
│   │       │
│   │       └── resources/
│   │           ├── db/
│   │           │   └── migration/
│   │           └── application.yml
│   │
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   └── styles/
│   │
│   ├── Dockerfile
│   └── package.json
│
├── docker-compose.yml
├── render.yaml
└── README.md
```

---

## 🚀 Executando o projeto

### Pré-requisitos

Para executar manualmente:

- Java 17+
- Maven
- Node.js 18+

Ou, de forma mais simples:

- Docker
- Docker Compose

---

## 🐳 Executando com Docker

A maneira recomendada para testar o projeto é utilizando Docker Compose.

Na raiz do projeto:

```bash
docker compose up --build
```

O Docker irá iniciar automaticamente:

```text
PostgreSQL
    ↓
Spring Boot API
    ↓
React + Nginx
```

Após a inicialização:

| Serviço | URL |
|---|---|
| Front-end | http://localhost:8081 |
| Back-end | http://localhost:8080 |
| Health Check | http://localhost:8080/ |

O banco PostgreSQL também será criado automaticamente pelo Docker.

---

## ☕ Executando o back-end sem Docker

O projeto possui um perfil H2 que permite executar a API sem instalar PostgreSQL.

Entre na pasta:

```bash
cd backend
```

Execute:

```bash
mvn spring-boot:run
```

O projeto utiliza H2 em memória por padrão.

A API estará disponível em:

```text
http://localhost:8080
```

O banco é recriado a cada execução, utilizando as migrations do Flyway e os dados de demonstração.

---

## ⚛️ Executando o front-end

Entre na pasta:

```bash
cd frontend
```

Instale as dependências:

```bash
npm install
```

Execute:

```bash
npm run dev
```

O Vite disponibilizará a aplicação normalmente em:

```text
http://localhost:5173
```

---

## 📡 API REST

A API foi estruturada seguindo uma arquitetura baseada em:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

### Tenants

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/tenants` | Lista as empresas disponíveis |

Esse endpoint não exige `X-Tenant-ID`, pois é utilizado para permitir que o usuário selecione a empresa que deseja acessar.

### Profissionais

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/profissionais` | Lista profissionais |
| POST | `/api/profissionais` | Cria profissional |
| PUT | `/api/profissionais/{id}` | Atualiza profissional |
| DELETE | `/api/profissionais/{id}` | Remove profissional |

### Serviços

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/servicos` | Lista serviços |
| POST | `/api/servicos` | Cria serviço |
| PUT | `/api/servicos/{id}` | Atualiza serviço |
| DELETE | `/api/servicos/{id}` | Remove serviço |

### Agendamentos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/agendamentos` | Lista agendamentos |
| POST | `/api/agendamentos` | Cria agendamento |
| PATCH | `/api/agendamentos/{id}/status` | Atualiza status |

O endpoint de listagem permite filtros por:

```text
dataInicio
dataFim
status
profissionalId
page
size
```

---

## 📅 Regras de negócio

O sistema possui regras implementadas no back-end para garantir a consistência dos dados.

### Conflito de horários

Não é permitido criar dois agendamentos conflitantes para o mesmo profissional.

Caso exista conflito, a API retorna:

```http
400 Bad Request
```

### Status dos agendamentos

Os agendamentos podem possuir os seguintes estados:

```text
PENDENTE
CONFIRMADO
CANCELADO
```

### Isolamento entre empresas

Um tenant somente consegue acessar seus próprios:

- profissionais
- serviços
- agendamentos

Mesmo que seja informado manualmente o ID de um registro pertencente a outra empresa, o recurso não será disponibilizado.

---

## 🗃️ Banco de dados

O projeto utiliza **Flyway** para controlar a evolução do banco de dados.

As migrations estão localizadas em:

```text
backend/src/main/resources/db/migration/
```

### H2

Utilizado principalmente para facilitar a avaliação do projeto.

```text
jdbc:h2:mem:agendamento
```

### PostgreSQL

Utilizado no ambiente Docker e recomendado para produção.

```text
PostgreSQL 16
```

---

## 🧪 Dados de demonstração

O projeto possui empresas pré-configuradas para facilitar a avaliação.

### Empresas disponíveis

- **Studio Bella Hair**
- **Clínica OdontoVida**
- **Consultoria Prisma**

Cada empresa possui seus próprios profissionais, serviços e agendamentos.

Também existe um mecanismo de geração de agendamentos de demonstração para que o dashboard possua informações mesmo quando o projeto é executado novamente.

---

## 🔐 Autenticação

Este projeto **não possui sistema de login ou autenticação**.

Essa é uma decisão intencional para facilitar a avaliação do projeto em processos seletivos e permitir que um recrutador explore rapidamente as funcionalidades.

O foco do projeto está na demonstração de:

- regras de negócio
- arquitetura REST
- multi-tenancy
- persistência
- isolamento de dados
- integração entre front-end e back-end

Portanto, o projeto não deve ser utilizado diretamente como sistema de produção sem a implementação de autenticação e demais mecanismos de segurança.

---

## 🌐 Deploy

O projeto foi preparado para ser hospedado separadamente:

```text
Frontend → Vercel / Netlify
Backend  → Render / Railway
Database → PostgreSQL
```

Também existe um `render.yaml` preparado para facilitar a configuração do back-end e banco PostgreSQL no Render.

Para produção, o back-end utiliza variáveis de ambiente:

```text
SPRING_PROFILES_ACTIVE=prod

SPRING_DATASOURCE_URL=
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=

APP_CORS_ALLOWED_ORIGINS=
```

No front-end:

```text
VITE_API_URL=
```

---

## 🐳 Por que Docker?

O Docker permite reproduzir o ambiente completo da aplicação sem exigir que o desenvolvedor instale e configure individualmente cada serviço.

Com:

```bash
docker compose up --build
```

são iniciados:

- PostgreSQL
- Spring Boot
- Nginx
- Front-end React

Isso torna o projeto mais simples de executar em diferentes máquinas e aproxima o ambiente local de uma estrutura de deploy.

---

## 🎯 Objetivos do projeto

Este projeto foi desenvolvido com o objetivo de demonstrar conhecimentos práticos em:

- Desenvolvimento de APIs REST
- Java e Spring Boot
- Spring Data JPA
- Hibernate
- React
- Integração Front-end ↔ Back-end
- Arquitetura em camadas
- Multi-tenancy
- Isolamento de dados
- Validação de regras de negócio
- Paginação e filtros
- Versionamento de banco com Flyway
- PostgreSQL
- H2
- Docker e Docker Compose
- Configuração de ambientes
- Deploy de aplicações web

---

## 📌 Melhorias futuras

- [ ] Autenticação e autorização
- [ ] JWT
- [ ] Controle de permissões por usuário
- [ ] Cadastro de clientes
- [ ] Notificações e lembretes
- [ ] Integração com Google Calendar
- [ ] Envio de e-mail/WhatsApp
- [ ] Relatórios financeiros
- [ ] Dashboard com métricas avançadas
- [ ] Testes automatizados de integração
- [ ] Observabilidade e logs centralizados

---

## 👨‍💻 Projeto de Portfólio

O **AgendaFlow** foi desenvolvido como projeto de portfólio com foco na aplicação prática de conceitos de desenvolvimento de software, arquitetura de APIs e sistemas SaaS multi-tenant.

### Stack

```text
Java 17
Spring Boot
Spring Data JPA
Hibernate
React
Vite
PostgreSQL
H2
Flyway
Docker
Docker Compose
Nginx
```

---

⭐ **AgendaFlow — Multi-tenant SaaS Appointment Management**
