# 📚 Conceitos Aplicados no Projeto

> Material de apoio – Rodrigo Saramago

## 1. Clean Architecture (Arquitetura Limpa)

**Definição:** Proposta por Robert C. Martin (Uncle Bob), organiza o código em **camadas concêntricas** com regra de dependência clara: as camadas internas **não conhecem** as externas.

### Camadas (do núcleo para fora)

```
┌────────────────────────────────────────────┐
│        Frameworks & Drivers                │ ← Spring, JPA, REST, DB
│  ┌──────────────────────────────────────┐  │
│  │   Interface Adapters                 │  │ ← Controllers, DTOs, Mappers
│  │  ┌────────────────────────────────┐  │  │
│  │  │   Application Business Rules   │  │  │ ← Services (Use Cases)
│  │  │  ┌──────────────────────────┐  │  │  │
│  │  │  │ Enterprise Business Rules│  │  │  │ ← Entities (Aluno, Curso)
│  │  │  └──────────────────────────┘  │  │  │
│  │  └────────────────────────────────┘  │  │
│  └──────────────────────────────────────┘  │
└────────────────────────────────────────────┘
```

### Como aplicamos:

| Camada | Pacote | Responsabilidade |
|--------|--------|------------------|
| Entities | `entity/` | Aluno, Curso, Matricula — modelo de domínio com comportamento (ex: `avaliarPromocaoPremium()`) |
| Use Cases | `service/` | Orquestra as regras (matricular, concluir, premiar) |
| Adapters | `controller/`, `dto/`, `repository/` | Traduz HTTP ↔ domínio e domínio ↔ banco |
| Frameworks | Spring Boot, JPA, H2/Postgres | Detalhes técnicos isoláveis |

### Benefícios:
- **Testabilidade**: dá pra testar regras de negócio sem subir o Spring
- **Independência de framework**: trocar JPA por MongoDB afeta só o Repository
- **Manutenção**: novas regras vão no Service, não em vários lugares

---

## 2. TDD – Test-Driven Development

**Definição:** Cunhado por Kent Beck — escreva o **teste antes** do código de produção.

### Ciclo Red-Green-Refactor

```
┌─────────┐     ┌─────────┐     ┌──────────────┐
│   RED   │ →   │  GREEN  │ →   │   REFACTOR   │
│ teste   │     │ código  │     │ melhora o    │
│ falha   │     │ passa   │     │ código       │
└─────────┘     └─────────┘     └──────────────┘
      ↑                                    │
      └────────────────────────────────────┘
```

### Exemplo no projeto

**1) RED** – Escrevemos o teste primeiro:
```java
@Test
@DisplayName("RN-02: Nota > 7.0 concede +3 cursos extras")
void deveConcederCursosExtras() {
    // ... arrange ...
    var resp = gamificacaoService.concluirCurso(dto);
    assertThat(resp.getCursosExtrasDisponiveis()).isEqualTo(3);
}
```
> Falha porque `concluirCurso()` ainda não existe.

**2) GREEN** – Implementamos o mínimo para passar:
```java
public AlunoResponseDTO concluirCurso(ConclusaoCursoDTO dto) {
    // lógica que faz o teste passar
    if (matricula.elegivelCursosExtras())
        aluno.concederCursosExtras(3);
    ...
}
```

**3) REFACTOR** – Limpamos: extraímos a constante `CURSOS_EXTRAS_BONUS`, criamos métodos de domínio na Entity, etc.

### Vantagens:
- 🛡️ Cobertura natural
- 📐 Design dirigido pelo uso (a API surge sob demanda)
- 🚀 Confiança para refatorar

---

## 3. BDD – Behavior-Driven Development

**Definição:** Evolução do TDD (Dan North, 2006). Foco em **comportamento** descrito em linguagem natural compreensível por todos (devs, PO, QA).

### Linguagem Gherkin

```gherkin
Funcionalidade: [O que]
  Como [persona]
  Quero [ação]
  Para [benefício]

  Cenário: [caso específico]
    Dado [contexto inicial]
    Quando [evento dispara]
    Então [resultado esperado]
```

### Exemplo do projeto

```gherkin
Cenário: Aluno é promovido para Premium ao concluir 12 cursos
  Dado um aluno cadastrado no plano "BASICO" com 11 cursos concluídos
  E o aluno está matriculado em um curso "Spring Boot"
  Quando o aluno conclui o curso com nota 9.0
  Então o plano do aluno deve ser "PREMIUM"
  E o aluno deve ter 3 moedas
```

### Ferramentas:
- **Cucumber** – executa os `.feature` em qualquer linguagem
- **Cucumber Spring** – integra com o contexto Spring Boot (testes de integração)

### TDD × BDD

| | TDD | BDD |
|-|-----|-----|
| Foco | Unidades de código | Comportamento do sistema |
| Linguagem | Técnica (Java) | Natural (Gherkin) |
| Audiência | Devs | Toda a equipe |
| Granularidade | Fina | Mais grossa |

> 💡 **Não são excludentes**: usamos TDD nos Services e BDD para descrever cenários do negócio.

---

## 4. ATDD – Acceptance Test-Driven Development

**Definição:** Os **critérios de aceitação** são acordados ANTES do desenvolvimento, entre **negócio + dev + QA**, e viram testes executáveis.

### Fluxo ATDD

```
1. Discussão       → PO, dev e QA conversam sobre a User Story
2. Especificação   → Critérios viram cenários BDD
3. Implementação   → TDD para fazer o código atender os critérios
4. Aceitação       → Cenários executam = pronto pra entregar
```

### Exemplo aplicado

**User Story:**
> "Como aluno, quero ser promovido para Premium ao concluir 12 cursos."

**Critérios de aceitação (ATDD):**
- ✅ 12 cursos concluídos → plano vira PREMIUM
- ✅ Aluno recebe 3 moedas como bônus
- ✅ Aluno já Premium não é promovido novamente

→ Esses critérios viraram os cenários no `gamificacao.feature` e os testes em `GamificacaoServiceTest`.

### BDD × ATDD

- **BDD** = técnica (linguagem, ferramenta)
- **ATDD** = processo (acordo prévio de aceite)

Na prática são complementares: ATDD define **o quê** acordar; BDD oferece **como** descrever.

---

## 5. Gamificação no Caso

| Elemento | Mecânica do jogo | Implementação |
|----------|------------------|---------------|
| **Recompensa** | XP ao completar quest | +3 cursos por nota alta |
| **Progressão** | Level up | BÁSICO → PREMIUM aos 12 cursos |
| **Economia virtual** | Moedas / tokens | Atributo `moedas` (conversível) |
| **Competição** | Leaderboard | `/api/alunos/ranking` |
| **Status** | Badges / títulos | Enum `PlanoAssinatura` |

Essas mecânicas criam **engajamento** e **retenção** — o core do negócio EAD.

---

## 📖 Referências

- Martin, R. C. – *Clean Architecture* (2017)
- Beck, K. – *Test-Driven Development by Example* (2003)
- North, D. – *Introducing BDD* (2006)
- Cucumber Docs – <https://cucumber.io/docs>
- Spring Docs – <https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/>
