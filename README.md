# Gym Service API

API RESTful em Spring Boot para gerenciar treinos (`Workout`) e exercícios (`Exercise`), com persistência em MySQL via Spring Data JPA.

Projeto referente ao **Checkpoint 2 — Persistência de Dados e CRUD com Spring Boot**.

---

## Tecnologias

- Java 17
- Spring Boot 4.0.3 (Web MVC + Data JPA)
- MySQL 8
- **Flyway** (versionamento e criação automática do schema)
- Lombok
- Springdoc OpenAPI (Swagger UI)
- Maven

---

## Estrutura do Projeto

```
src/main/java/com/github/victoruizz/gym_service/
├── Application.java
├── controller/
│   ├── ExerciseController.java   # CRUD /exercises
│   └── WorkoutController.java    # CRUD /workouts
├── model/
│   ├── Exercise.java             # @Entity → tabela "exercises"
│   └── Workout.java              # @Entity → tabela "workouts"
└── repository/
    ├── ExerciseRepository.java   # JpaRepository<Exercise, Long>
    └── WorkoutRepository.java    # JpaRepository<Workout, Long>

src/main/resources/
├── application.properties
└── db/migration/
    └── V1__create_workouts_and_exercises.sql   # migration Flyway
```

---

## Pré-requisitos

- **Java 17+**
- **Maven** (ou use o wrapper `./mvnw` / `mvnw.cmd`)
- **Docker** e **Docker Compose** (para subir o banco MySQL)

---

## 1. Subindo o Banco de Dados (MySQL via Docker)

O projeto inclui um `docker-compose.yml` na raiz, já configurado com o usuário, senha e database esperados pela aplicação.

Na raiz do projeto, execute:

```bash
docker compose up -d
```

Isso vai:

- Baixar a imagem `mysql:8.0`
- Criar o container `gym-service-mysql`
- Expor o MySQL em `localhost:3306`
- Criar automaticamente a database `api`
- Definir o usuário `root` com senha `root_pwd`

Para verificar:

```bash
docker compose ps
```

Para parar o banco:

```bash
docker compose down
```

Para parar e remover o volume (apaga os dados):

```bash
docker compose down -v
```

### Alternativa: comando `docker run`

Caso prefira não usar o Compose:

```bash
docker run -d \
  --name gym-service-mysql \
  -e MYSQL_ROOT_PASSWORD=root_pwd \
  -e MYSQL_DATABASE=api \
  -p 3306:3306 \
  mysql:8.0
```

---

## 2. Configuração da Aplicação

O arquivo `src/main/resources/application.properties` já está configurado:

```properties
spring.application.name=gym-service
server.port=8080
springdoc.swagger-ui.path=/
api.version=v1

spring.datasource.url=jdbc:mysql://localhost:3306/api?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root_pwd

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
```

A criação das tabelas é feita pelo **Flyway** (não pelo Hibernate). Com `ddl-auto=validate`, o Hibernate apenas valida que o schema bate com as entidades — quem cria as tabelas é o Flyway, executando os scripts em `src/main/resources/db/migration/` automaticamente no startup.

---

## 3. Migrations com Flyway

As tabelas são versionadas e criadas via scripts SQL em `src/main/resources/db/migration/`, seguindo o padrão de nomes do Flyway: `V<versão>__<descrição>.sql`.

| Arquivo                                     | O que faz                                  |
|---------------------------------------------|--------------------------------------------|
| `V1__create_workouts_and_exercises.sql`     | Cria as tabelas `workouts` e `exercises`  |

Ao subir a aplicação:

1. O Flyway verifica a tabela `flyway_schema_history` no banco.
2. Aplica em ordem todas as migrations `V*` ainda não executadas.
3. O Hibernate (`ddl-auto=validate`) valida que as tabelas batem com as entidades JPA.

**Para adicionar uma nova migration**, basta criar um arquivo novo (ex: `V2__add_seed_data.sql`) — o Flyway aplica no próximo startup. Nunca edite uma migration já aplicada; crie uma nova.

Para limpar o histórico de migrations e recomeçar do zero, basta derrubar o volume do MySQL:

```bash
docker compose down -v
```

---

## 4. Rodando a Aplicação

Com o banco já em pé, na raiz do projeto:

**Windows (PowerShell / cmd):**

```bash
mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

A aplicação sobe em **http://localhost:8080**.

---

## 5. Documentação (Swagger / OpenAPI)

Com a aplicação rodando, acesse:

- **Swagger UI:** http://localhost:8080/
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## 6. Endpoints CRUD

### Workouts (`/workouts`)

| Método | Rota              | Descrição              |
|--------|-------------------|------------------------|
| GET    | `/workouts`       | Lista todos os workouts (`findAll`) |
| GET    | `/workouts/{id}`  | Busca um workout pelo id (`findById`) |
| POST   | `/workouts`       | Cria um novo workout   |
| PUT    | `/workouts/{id}`  | Atualiza um workout    |
| DELETE | `/workouts/{id}`  | Remove um workout      |

Exemplo de body (POST/PUT):

```json
{
  "name": "Strength Training",
  "durationMinutes": 60,
  "difficulty": "Intermediate",
  "caloriesBurned": 450,
  "description": "Treino completo de força para o corpo todo"
}
```

### Exercises (`/exercises`)

| Método | Rota               | Descrição              |
|--------|--------------------|------------------------|
| GET    | `/exercises`       | Lista todos os exercícios (`findAll`) |
| GET    | `/exercises/{id}`  | Busca um exercício pelo id (`findById`) |
| POST   | `/exercises`       | Cria um novo exercício |
| PUT    | `/exercises/{id}`  | Atualiza um exercício  |
| DELETE | `/exercises/{id}`  | Remove um exercício    |

Exemplo de body (POST/PUT):

```json
{
  "name": "Push-up",
  "muscleGroup": "Chest",
  "repetitions": 15,
  "equipment": "None",
  "description": "Flexão tradicional, mãos na largura dos ombros"
}
```

---

## 7. Modelagem de Dados

### Entidade `Workout` → tabela `workouts`

| Coluna           | Tipo     | Nulo? |
|------------------|----------|-------|
| id (PK)          | BIGINT   | não   |
| name             | VARCHAR  | não   |
| duration_minutes | INT      | não   |
| difficulty       | VARCHAR  | não   |
| calories_burned  | INT      | **sim** |
| description      | VARCHAR  | **sim** |

### Entidade `Exercise` → tabela `exercises`

| Coluna       | Tipo     | Nulo? |
|--------------|----------|-------|
| id (PK)      | BIGINT   | não   |
| name         | VARCHAR  | não   |
| muscle_group | VARCHAR  | não   |
| repetitions  | INT      | não   |
| equipment    | VARCHAR  | **sim** |
| description  | VARCHAR  | **sim** |

> Classes no singular (`Workout`, `Exercise`); tabelas no plural (`workouts`, `exercises`).

---

## 8. Testando rapidamente com `curl`

```bash
# Criar um workout
curl -X POST http://localhost:8080/workouts \
  -H "Content-Type: application/json" \
  -d '{"name":"HIIT","durationMinutes":30,"difficulty":"Hard","caloriesBurned":400,"description":"High intensity"}'

# Listar todos
curl http://localhost:8080/workouts

# Buscar por id
curl http://localhost:8080/workouts/1

# Atualizar
curl -X PUT http://localhost:8080/workouts/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"HIIT Avançado","durationMinutes":45,"difficulty":"Hard","caloriesBurned":600,"description":"HIIT extremo"}'

# Remover
curl -X DELETE http://localhost:8080/workouts/1
```

---

## Autor

**Victor Ruiz** — ruiz.victorvieira@gmail.com
