# 📚 Library API

API RESTful construída com Spring Boot, PostgreSQL, Docker e CI/CD automatizado.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

> API de gerenciamento de biblioteca, organizada para rodar inteira com Docker Compose (API + PostgreSQL) ou localmente com Maven. Os endpoints da API ainda não estão documentados neste README — consulte o código em `src/main/java` para ver as rotas disponíveis.

## Principais recursos

- 🚀 **Arquitetura moderna**: Spring Boot com JPA/Hibernate e HikariCP para alta performance em pool de conexões.
- 🐘 **Banco de dados PostgreSQL**: integrado, com migração automática via Hibernate e suporte a profiles.
- 🐳 **Docker multi-stage build**: imagem final enxuta baseada em Alpine Linux (`eclipse-temurin:17-jre-alpine`), com tamanho reduzido e inicialização rápida.
- 🔒 **Segurança em contêineres**: a aplicação roda como usuário sem privilégios (`non-root user`) dentro do contêiner.
- 🩺 **Healthcheck nativo**: Spring Boot Actuator (`/actuator/health`), acoplado ao `docker-compose` e a readiness/liveness do Kubernetes.
- ⚙️ **Configuração via `.env`**: orientada a 12-Factor App, separando configurações de ambiente e credenciais do código.
- 🧪 **Testes automatizados com H2**: bateria de testes que roda sem depender de banco externo, além de integração com PostgreSQL no CI.
- 🤖 **CI/CD automatizado**: pipeline no GitHub Actions que valida compilação, testes unitários, build da imagem Docker e integridade da stack.

## Tecnologias

| Camada | Tecnologias |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot (JPA/Hibernate, Actuator) |
| Banco de dados | PostgreSQL 16 (H2 nos testes) |
| Build | Maven (com wrapper `./mvnw` incluso) |
| Contêineres | Docker, Docker Compose |
| CI/CD | GitHub Actions |

## Requisitos

Para executar com contêineres:

- [Docker Engine](https://docs.docker.com/engine/install/) `>= 24.0`
- [Docker Compose](https://docs.docker.com/compose/) `>= 2.20`

Para desenvolvimento local direto na máquina:

- [Java JDK 17](https://adoptium.net/) ou superior
- [Maven 3.8+](https://maven.apache.org/) (ou utilize o `./mvnw` incluso)

## Inicialização rápida com Docker

A forma mais simples e recomendada para rodar toda a aplicação e o banco de dados PostgreSQL é via Docker Compose.

### 1. Clonar o repositório

```bash
git clone https://github.com/Benevanio/libraryapi.git
cd libraryapi
```

### 2. Configurar o arquivo `.env`

O projeto já contém um arquivo `.env.example` documentado. Crie seu `.env` a partir dele:

```bash
cp .env.example .env
```

> Os valores padrão já vêm configurados para rodar no Docker.

### 3. Subir os contêineres

```bash
docker compose up -d --build
```

O Docker Compose:

1. Sobe o contêiner do **PostgreSQL 16**.
2. Aguarda o banco ficar saudável (`condition: service_healthy`).
3. Constrói e inicia a **Library API** conectando-se ao banco.

### 4. Verificar status e logs

```bash
docker compose logs -f app
docker compose ps
```

### 5. Testar a aplicação

- **Healthcheck**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- **Info da aplicação**: [http://localhost:8080/actuator/info](http://localhost:8080/actuator/info)

### 6. Parar a aplicação

```bash
# Para os contêineres mantendo os dados do banco
docker compose down

# Para e remove também os volumes de dados
docker compose down -v
```

## Variáveis de ambiente

As variáveis de ambiente são centralizadas no arquivo `.env` e mapeadas em `src/main/resources/application.yml`.

| Variável | Padrão | Descrição |
| :--- | :--- | :--- |
| `SERVER_PORT` | `8080` | Porta HTTP da aplicação |
| `SPRING_PROFILES_ACTIVE` | `prod` | Perfil ativo do Spring Boot |
| `DB_HOST` | `postgres` | Host do banco (use `localhost` para dev local sem Docker) |
| `DB_PORT` | `5433` | Porta externa do PostgreSQL (5433 para evitar conflito com Postgres local) |
| `DB_NAME` | `librarydb` | Nome do banco de dados |
| `DB_USER` | `postgres` | Usuário do banco de dados |
| `DB_PASSWORD` | `postgres123` | Senha do usuário do banco |
| `DB_POOL_MAX_SIZE` | `10` | Quantidade máxima de conexões no HikariCP |
| `DB_POOL_MIN_IDLE` | `2` | Mínimo de conexões ociosas no pool |
| `JPA_DDL_AUTO` | `update` | Estratégia do Hibernate (`none`, `validate`, `update`, `create-drop`) |
| `JPA_SHOW_SQL` | `true` | Exibe as queries SQL executadas no console |
| `JPA_FORMAT_SQL` | `true` | Formata as queries SQL para fácil leitura |
| `JAVA_OPTS` | `-XX:+UseContainerSupport...` | Flags de controle de memória da JVM no contêiner |

> ⚠️ Os valores padrão do `.env.example` (como a senha `postgres123`) são apenas para desenvolvimento local. Nunca use essas credenciais em ambiente de produção.

## Execução local (desenvolvimento)

Para rodar o Java diretamente na máquina e apenas o PostgreSQL no Docker:

### 1. Iniciar apenas o banco PostgreSQL

```bash
docker compose up -d postgres
```

### 2. Rodar a aplicação com `DB_HOST=localhost`

```bash
# Linux/macOS
export DB_HOST=localhost
./mvnw spring-boot:run

# Windows (PowerShell)
$env:DB_HOST="localhost"
.\mvnw.cmd spring-boot:run
```

### 3. Rodar os testes automatizados

```bash
# Linux/macOS
./mvnw clean test

# Windows (PowerShell)
.\mvnw.cmd clean test
```

## Esteira de CI/CD (GitHub Actions)

O projeto conta com um fluxo de CI configurado em `.github/workflows/ci.yml`:

```mermaid
flowchart LR
    A[Push / PR] --> B[Checkout]
    B --> C[Docker Build]
```

O que o CI faz:

1. **Checkout do código**: baixa o repositório na máquina virtual do GitHub Actions.
2. **Build da imagem Docker**: executa `docker build .`, que compila o projeto dentro do estágio builder do Dockerfile e valida a geração da imagem final.

## Comandos Docker úteis

```bash
# Visualizar logs da aplicação em tempo real
docker compose logs -f app

# Visualizar logs do PostgreSQL
docker compose logs -f postgres

# Entrar no bash do contêiner da aplicação
docker compose exec app sh

# Entrar no cliente psql do banco
docker compose exec postgres psql -U postgres -d librarydb

# Reconstruir imagens após alteração de código
docker compose up -d --build
```

## Estrutura

```text
libraryapi/
├── src/
│   ├── main/
│   │   ├── java/                    # Código-fonte da API
│   │   └── resources/
│   │       └── application.yml      # Configuração do Spring Boot (lê as variáveis do .env)
│   └── test/                        # Testes automatizados (H2)
├── .github/workflows/ci.yml         # Pipeline de CI/CD
├── Dockerfile                       # Build multi-stage (Alpine + usuário non-root)
├── docker-compose.yml               # API + PostgreSQL 16
├── .env.example                     # Exemplo documentado das variáveis de ambiente
├── pom.xml                          # Dependências e build Maven
└── mvnw / mvnw.cmd                  # Maven Wrapper
```

## Como contribuir

1. Faça um fork do repositório.
2. Crie uma branch para a sua mudança (`git checkout -b minha-mudanca`).
3. Faça commit das alterações (`git commit -m "Descreva a mudança"`).
4. Envie para o seu fork (`git push origin minha-mudanca`) e abra um Pull Request.

Antes de abrir o PR, rode `./mvnw clean test` e, se possível, `docker compose up -d --build` para validar a stack completa.

## Licença

Este repositório não tem arquivo de licença. Se quiser permitir reuso do código, adicione uma licença (por exemplo, MIT) ao repositório.

## Autor

- [Benevanio Santos](https://github.com/Benevanio)
