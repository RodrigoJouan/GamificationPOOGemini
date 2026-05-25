# 🎮 Gamification API – Educação Continuada

> Projeto da disciplina **POO – Programação Orientada a Objetos**
> Profa. Andréia D. de Leles
> **Autor:** Rodrigo Saramago

API REST construída em **Spring Boot 3** seguindo **Clean Architecture**, com práticas de **TDD**, **BDD** e **ATDD**, persistência em **H2/PostgreSQL** e empacotamento via **Docker**.

---

## 📋 Estudo de Caso

Plataforma de cursos online (EAD) por assinatura, com as seguintes regras de **gamificação**:

| # | Regra |
|---|-------|
| **RN-01** | Aluno BÁSICO paga mensalidade e acessa cursos básicos |
| **RN-02** | Concluir curso com **nota > 7.0** → ganha **+3 cursos extras** |
| **RN-03** | Maior engajamento no fórum (tópicos + comentários úteis) → **1 curso grátis no fim do mês** |
| **RN-04** | Atingir **12 cursos** concluídos → upgrade automático para **PREMIUM** + **3 moedas** |
| **RN-05** | Premium recebe **vouchers** e moedas conversíveis em cursos / criptomoeda |

---

## 🏛️ Arquitetura (Clean Architecture)

```
com.saramago.gamification
├── entity/         → Aluno, Curso, Matricula, PlanoAssinatura  (Modelo de Domínio)
├── repository/     → Spring Data JPA (abstração de persistência)
├── service/        → AlunoService, CursoService, GamificacaoService (regras de negócio)
├── dto/            → DTOs de entrada/saída (desacoplamento)
├── controller/     → REST Controllers (Padrão RESTful)
├── gemini/         → Integração com Google Gemini AI (BÔNUS)
├── exception/      → Tratamento global de exceções
└── config/         → OpenAPI/Swagger, DataSeeder
```

**Princípios SOLID aplicados:**
- **SRP** – cada classe tem uma única responsabilidade
- **OCP** – aberto para extensão (novas regras na Service) e fechado para modificação
- **LSP** – uso correto de herança em exceções
- **ISP** – DTOs específicos para cada caso de uso
- **DIP** – Services dependem de abstrações (Repository interfaces)

---

## 🚀 Como executar

### Opção 1 – Localmente (H2 em memória)

```bash
./mvnw spring-boot:run
```

Acesse:
- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Console H2: <http://localhost:8080/h2-console> (JDBC URL: `jdbc:h2:mem:gamificationdb`)

### Opção 2 – Docker (PostgreSQL + API)

```bash
# Opcional: definir a chave do Gemini para a tarefa bônus
export GEMINI_API_KEY=sua-chave-aqui

docker compose up --build
```

---

## 🧪 Testes (TDD + BDD + ATDD)

```bash
./mvnw test
```

- **TDD (JUnit + Mockito):** `src/test/java/.../service/` – cobre as 4 regras de negócio
- **BDD (Cucumber):** `src/test/resources/features/gamificacao.feature` – cenários em **Gherkin/Português**
- **ATDD:** os mesmos cenários BDD funcionam como critério de aceitação acordado com o "negócio"

---

## 📡 Endpoints REST

### Alunos
| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/alunos` | Cadastra novo aluno (BÁSICO) |
| GET  | `/api/alunos` | Lista todos |
| GET  | `/api/alunos/{id}` | Busca por id |
| GET  | `/api/alunos/ranking` | Ranking do fórum |
| POST | `/api/alunos/premiar-top-forum` | Premia top do mês |

### Cursos
| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/cursos` | Cadastra curso |
| GET  | `/api/cursos?categoria=Programação` | Lista (com filtro opcional) |

### Gamificação
| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/gamificacao/matriculas` | Matricula aluno em curso |
| POST | `/api/gamificacao/conclusoes` | Conclui curso (dispara regras) |
| POST | `/api/gamificacao/forum/{alunoId}?tipo=TOPICO\|COMENTARIO` | Registra atividade no fórum |
| POST | `/api/gamificacao/moedas/converter/{alunoId}?quantidade=N` | Converte moedas em cursos |

### BÔNUS – IA Gemini
| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/ia/recomendar-trilha` | Sugere trilha de aprendizagem via Gemini AI |

---

## 🧪 Exemplo de uso (curl)

```bash
# 1) Cadastrar aluno
curl -X POST http://localhost:8080/api/alunos \
  -H "Content-Type: application/json" \
  -d '{"nome":"Rodrigo Saramago","email":"rodrigo@example.com"}'

# 2) Cadastrar curso
curl -X POST http://localhost:8080/api/cursos \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Java","categoria":"Programação","cargaHoraria":20}'

# 3) Matricular
curl -X POST http://localhost:8080/api/gamificacao/matriculas \
  -H "Content-Type: application/json" \
  -d '{"alunoId":1,"cursoId":1}'

# 4) Concluir com nota 8.5 (vai ganhar +3 cursos extras!)
curl -X POST http://localhost:8080/api/gamificacao/conclusoes \
  -H "Content-Type: application/json" \
  -d '{"matriculaId":1,"nota":8.5}'
```

---

## 📦 Stack

- **Java 17** • **Spring Boot 3.2** • **Maven**
- **JPA / Hibernate** • **H2** (dev) • **PostgreSQL** (prod)
- **springdoc-openapi** (Swagger UI)
- **JUnit 5** • **Mockito** • **Cucumber 7** (BDD/Gherkin)
- **Lombok** • **Spring WebFlux** (cliente Gemini)
- **Docker** / **Docker Compose**

---

## 👨‍💻 Autor

**Rodrigo Saramago** – Programação Orientada a Objetos
