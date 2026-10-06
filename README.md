# Gym Service API

API REST em **Java + Spring Boot** para gerenciar treinos (`Workout`) e exercícios (`Exercise`), com persistência em **SQL Server** via **Spring Data JPA** e criação do schema com **Flyway**.

Projeto referente ao **Check Point 2 — Microservices and Web Engineering (2º semestre/2026)**.

---

## Tecnologias

- Java 17+
- Spring Boot 4.0.3 (Web MVC, Data JPA, Validation)
- **Microsoft SQL Server 2022** (driver `mssql-jdbc`)
- Flyway (criação/versionamento das tabelas)
- Lombok
- Springdoc OpenAPI (Swagger UI)
- Maven (wrapper incluído)
- Docker / Docker Compose (para subir o SQL Server localmente)

---

## Estrutura do Projeto

```
src/main/java/com/github/victoruizz/gym_service/
├── Application.java
├── controller/
│   ├── ExerciseController.java   # Endpoints /exercises
│   └── WorkoutController.java    # Endpoints /workouts
├── model/
│   ├── Exercise.java             # @Entity -> tabela "exercises"
│   └── Workout.java              # @Entity -> tabela "workouts"
└── repository/
    ├── ExerciseRepository.java   # JpaRepository<Exercise, Long>
    └── WorkoutRepository.java    # JpaRepository<Workout, Long>

src/main/resources/
├── application.properties        # Configuração da conexão com o SQL Server
└── db/migration/
    ├── V1__create_workouts_and_exercises.sql   # Cria as tabelas
    └── V2__seed_data.sql                       # Insere dados de exemplo
```

Camadas:

- **controller**: expõe a API REST (recebe as requisições HTTP e devolve JSON).
- **repository**: camada de persistência com Spring Data JPA (consultas e gravações no SQL Server).
- **model**: entidades JPA mapeadas para as tabelas do banco.

---

## Pré-requisitos

- **Java 17 ou superior**
- **Docker Desktop**, para subir o SQL Server local. Também é possível usar um SQL Server já instalado ou remoto (veja a seção 2).
- Maven não é obrigatório: o projeto inclui o wrapper (`mvnw` / `mvnw.cmd`).

---

## 1. Subindo o SQL Server (Docker)

Na raiz do projeto:

```bash
docker compose up -d
```

Esse comando:

- sobe o container `gym-service-sqlserver` com a imagem `mcr.microsoft.com/mssql/server:2022-latest`;
- expõe o SQL Server em `localhost:1433`;
- define o usuário `sa` com a senha `GymService@2026`;
- executa o container auxiliar `gym-service-sqlserver-init`, que cria a database **`gymdb`** assim que o servidor fica pronto.

Para verificar:

```bash
docker compose ps
docker logs gym-service-sqlserver-init
```

### Porta 1433 ocupada ou bloqueada

Se aparecer o erro `ports are not available ... 1433`, porque já existe um SQL Server instalado na máquina ou porque o Windows/Hyper-V reservou a porta (confira com `netsh int ipv4 show excludedportrange protocol=tcp`), suba o container em outra porta e informe essa porta na `DB_URL`:

```powershell
$env:SQLSERVER_PORT="14330"
docker compose up -d
$env:DB_URL="jdbc:sqlserver://localhost:14330;databaseName=gymdb;encrypt=true;trustServerCertificate=true"
.\mvnw.cmd spring-boot:run
```

Para parar o banco: `docker compose down`
Para parar e **apagar os dados**: `docker compose down -v`

---

## 2. Configurando a conexão com o SQL Server

A conexão está em `src/main/resources/application.properties`:

```properties
spring.datasource.url=${DB_URL:jdbc:sqlserver://localhost:1433;databaseName=gymdb;encrypt=true;trustServerCertificate=true}
spring.datasource.username=${DB_USERNAME:sa}
spring.datasource.password=${DB_PASSWORD:GymService@2026}
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
```

Sem nenhuma configuração extra, a aplicação conecta no SQL Server do `docker-compose`.

### Informações de conexão (banco local via Docker)

| Item       | Valor             |
|------------|-------------------|
| Servidor   | `localhost,1433`  |
| Database   | `gymdb`           |
| Usuário    | `sa`              |
| Senha      | `GymService@2026` |
| Tabelas    | `workouts`, `exercises` (e `flyway_schema_history`) |

Esses dados também servem para conectar no banco por ferramentas como **SSMS**, **Azure Data Studio** ou a extensão **SQL Server (mssql)** do VS Code e conferir os registros gravados pela API. Use a opção "Trust server certificate".

### Usando outro SQL Server (remoto ou instalado na máquina)

Defina as variáveis de ambiente antes de rodar a aplicação. A database informada precisa existir; as tabelas são criadas automaticamente pelo Flyway.

**PowerShell (Windows):**

```powershell
$env:DB_URL="jdbc:sqlserver://SERVIDOR:1433;databaseName=NOME_DO_BANCO;encrypt=true;trustServerCertificate=true"
$env:DB_USERNAME="usuario"
$env:DB_PASSWORD="senha"
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
export DB_URL="jdbc:sqlserver://SERVIDOR:1433;databaseName=NOME_DO_BANCO;encrypt=true;trustServerCertificate=true"
export DB_USERNAME="usuario"
export DB_PASSWORD="senha"
./mvnw spring-boot:run
```

Se for usar um SQL Server local já instalado, habilite a autenticação SQL (modo misto) e o protocolo TCP/IP na porta 1433.

---

## 3. Criação das tabelas (Flyway)

Ao iniciar, o Flyway executa os scripts de `src/main/resources/db/migration/` que ainda não foram aplicados:

| Arquivo                                 | O que faz                                        |
|-----------------------------------------|--------------------------------------------------|
| `V1__create_workouts_and_exercises.sql` | Cria as tabelas `workouts` e `exercises`         |
| `V2__seed_data.sql`                     | Insere 3 treinos e 3 exercícios de exemplo       |

Depois disso, o Hibernate (`ddl-auto=validate`) confere se as tabelas batem com as entidades JPA.

---

## 4. Executando a aplicação

Com o banco no ar, na raiz do projeto:

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

A aplicação sobe em **http://localhost:8080**.

Para gerar o `.jar` e executar:

```bash
./mvnw clean package -DskipTests
java -jar target/gym-service-0.0.1-SNAPSHOT.jar
```

> O teste `ApplicationTests` sobe o contexto completo e por isso precisa do SQL Server rodando. Use `-DskipTests` se o banco não estiver disponível.

---

## 5. Documentação interativa (Swagger)

- **Swagger UI:** http://localhost:8080/ (permite testar todos os endpoints pelo navegador)
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## 6. Endpoints

### Workouts (`/workouts`)

| Método | Rota                          | Descrição                              | Sucesso |
|--------|-------------------------------|----------------------------------------|---------|
| GET    | `/workouts`                   | Lista todos os treinos                 | 200     |
| GET    | `/workouts?difficulty=Hard`   | Filtra treinos por dificuldade         | 200     |
| GET    | `/workouts/{id}`              | Busca um treino pelo id                | 200     |
| POST   | `/workouts`                   | Cria um treino                         | 201     |
| PUT    | `/workouts/{id}`              | Atualiza um treino                     | 200     |
| DELETE | `/workouts/{id}`              | Remove um treino                       | 204     |

Body (POST/PUT):

```json
{
  "name": "Strength Training",
  "durationMinutes": 60,
  "difficulty": "Intermediate",
  "caloriesBurned": 450,
  "description": "Treino completo de força para o corpo todo"
}
```

Campos obrigatórios: `name`, `durationMinutes`, `difficulty`.

### Exercises (`/exercises`)

| Método | Rota                           | Descrição                               | Sucesso |
|--------|--------------------------------|-----------------------------------------|---------|
| GET    | `/exercises`                   | Lista todos os exercícios               | 200     |
| GET    | `/exercises?muscleGroup=Chest` | Filtra exercícios por grupo muscular    | 200     |
| GET    | `/exercises/{id}`              | Busca um exercício pelo id              | 200     |
| POST   | `/exercises`                   | Cria um exercício                       | 201     |
| PUT    | `/exercises/{id}`              | Atualiza um exercício                   | 200     |
| DELETE | `/exercises/{id}`              | Remove um exercício                     | 204     |

Body (POST/PUT):

```json
{
  "name": "Push-up",
  "muscleGroup": "Chest",
  "repetitions": 15,
  "equipment": "None",
  "description": "Flexão tradicional, mãos na largura dos ombros"
}
```

Campos obrigatórios: `name`, `muscleGroup`, `repetitions`.

### Respostas de erro

| Situação                                    | Status |
|---------------------------------------------|--------|
| Id inexistente (GET/PUT/DELETE por id)      | 404    |
| Body inválido (campo obrigatório faltando)  | 400    |

---

## 7. Testando com `curl`

```bash
# Listar (já vem com os dados do V2__seed_data.sql)
curl http://localhost:8080/workouts

# Filtrar
curl "http://localhost:8080/workouts?difficulty=Hard"

# Criar
curl -X POST http://localhost:8080/workouts \
  -H "Content-Type: application/json" \
  -d '{"name":"Cardio","durationMinutes":40,"difficulty":"Easy","caloriesBurned":300,"description":"Esteira e bike"}'

# Buscar por id
curl http://localhost:8080/workouts/1

# Atualizar
curl -X PUT http://localhost:8080/workouts/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Strength Training Pro","durationMinutes":75,"difficulty":"Hard","caloriesBurned":600,"description":"Versão avançada"}'

# Remover
curl -X DELETE http://localhost:8080/workouts/1
```

No PowerShell, use `curl.exe` no lugar de `curl` ou `Invoke-RestMethod`:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/exercises -ContentType "application/json" `
  -Body '{"name":"Plank","muscleGroup":"Core","repetitions":3,"equipment":"None","description":"Prancha 60s"}'
```

### Conferindo os dados direto no SQL Server

```bash
docker exec -it gym-service-sqlserver /opt/mssql-tools18/bin/sqlcmd \
  -S localhost -U sa -P "GymService@2026" -C -d gymdb \
  -Q "SELECT * FROM workouts; SELECT * FROM exercises;"
```

> No Git Bash (Windows), rode antes `export MSYS_NO_PATHCONV=1` para que o caminho `/opt/...` não seja convertido.

---

## 8. Modelagem de Dados

### `Workout` -> tabela `workouts`

| Coluna           | Tipo SQL Server       | Nulo?   |
|------------------|-----------------------|---------|
| id (PK)          | BIGINT IDENTITY(1,1)  | não     |
| name             | NVARCHAR(100)         | não     |
| duration_minutes | INT                   | não     |
| difficulty       | NVARCHAR(30)          | não     |
| calories_burned  | INT                   | sim     |
| description      | NVARCHAR(500)         | sim     |

### `Exercise` -> tabela `exercises`

| Coluna       | Tipo SQL Server       | Nulo?   |
|--------------|-----------------------|---------|
| id (PK)      | BIGINT IDENTITY(1,1)  | não     |
| name         | NVARCHAR(100)         | não     |
| muscle_group | NVARCHAR(50)          | não     |
| repetitions  | INT                   | não     |
| equipment    | NVARCHAR(50)          | sim     |
| description  | NVARCHAR(500)         | sim     |

---

## Integrantes

| Nome completo | RM |
|---------------|----|
|               |    |
|               |    |
