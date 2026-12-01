# Análise de Caixa-Branca — Fase 2

> **Nota sobre a integração do código-fonte:** A integração do código-fonte da Fase 2 (`src/main/java/br/edu/biblioteca/RegrasBiblioteca.java`, `TipoUsuario.java`, remoção de `lib/biblioteca-1.0.jar` e configuração do JaCoCo no `pom.xml`) já havia sido realizada e commitada no repositório no commit `86e400d` (*mudanças para a fase 2 - caixa branca*).

---

## 1. Cobertura de Código (JaCoCo) — Antes e Depois

Execuções reais realizadas com `mvn test` (JaCoCo `0.8.12`, classe `br.edu.biblioteca.RegrasBiblioteca`).

- **Antes**: execução apenas da suíte da Fase 1 (117 execuções de teste, 46 falhas esperadas por defeitos da spec).
- **Depois**: execução da suíte completa (Fase 1 + 13 testes dos caminhos-base da Fase 2 em `CaminhosBaseCaixaBrancaTest` = 130 execuções, 48 falhas esperadas).

| Método | Instruções (Antes) | Ramos (Antes) | Instruções (Depois) | Ramos (Depois) |
|---|---:|---:|---:|---:|
| `<init>()` | 3 / 3 (100%) | 0 / 0 (N/A) | 3 / 3 (100%) | 0 / 0 (N/A) |
| `prazoDias(TipoUsuario)` | 14 / 14 (100%) | 3 / 3 (100%) | 14 / 14 (100%) | 3 / 3 (100%) |
| `dataDevolucao(LocalDate, TipoUsuario)` | 24 / 24 (100%) | 4 / 4 (100%) | 24 / 24 (100%) | 4 / 4 (100%) |
| `limiteEmprestimos(TipoUsuario)` | 14 / 14 (100%) | 3 / 3 (100%) | 14 / 14 (100%) | 3 / 3 (100%) |
| `multaCentavos(TipoUsuario, int)` | 32 / 32 (100%) | 4 / 4 (100%) | 32 / 32 (100%) | 4 / 4 (100%) |
| `podeEmprestar(TipoUsuario, int, int, boolean)` | 24 / 24 (100%) | 8 / 8 (100%) | 24 / 24 (100%) | 8 / 8 (100%) |
| `podeRenovar(TipoUsuario, int, boolean, boolean)` | 28 / 28 (100%) | 10 / 10 (100%) | 28 / 28 (100%) | 10 / 10 (100%) |
| `multaTotalCentavos(TipoUsuario, int[])` | 36 / 36 (100%) | 6 / 6 (100%) | 36 / 36 (100%) | 6 / 6 (100%) |
| `exigirTipo(TipoUsuario)` | 8 / 8 (100%) | 2 / 2 (100%) | 8 / 8 (100%) | 2 / 2 (100%) |
| **Total (`RegrasBiblioteca`)** | **183 / 183 (100%)** | **40 / 40 (100%)** | **183 / 183 (100%)** | **40 / 40 (100%)** |

### Ramos não cobertos
Nenhum ramo ficou de fora (`40 / 40` ramos cobertos = **100%**). A suíte da Fase 1 já exercitava todos os ramos compilados de `RegrasBiblioteca`, e os testes da Fase 2 foram adicionados para cobrir explicitamente os caminhos independentes do conjunto-base de `multaCentavos`, `podeRenovar` e `multaTotalCentavos`.

---

## 2. Grafos de Fluxo de Controle (CFG) e Complexidade Ciclomática $V(G)$

> **Aviso:** Os diagramas abaixo são um **rascunho** em Mermaid com nós numerados correspondentes às linhas de `RegrasBiblioteca.java`, para que você possa transpor à mão se desejar.
>
> **Convenção da disciplina:** cada `if`, `for`, `while`, `case` e operador ternário (`?:`) é um nó predicado. Operadores `&&` e `||` dentro de uma condição e chamadas a outros métodos **não** contam como predicados.

---

### 2.1 `multaCentavos(TipoUsuario tipo, int diasAtraso)` (linhas 52–65)

```mermaid
flowchart TD
    N1["N1 (L53-54): exigirTipo(tipo); int dias = diasAtraso;"] --> N2{"N2 (L55): if (tipo == PROFESSOR)"}
    N2 -- V --> N3["N3 (L56): dias = Math.max(0, diasAtraso - 2);"]
    N2 -- F --> N4{"N4 (L58-59): if (dias <= 11)"}
    N3 --> N4
    N4 -- V --> N5["N5 (L60): multa = dias * 100;"]
    N4 -- F --> N6["N6 (L62): multa = 1000 + (dias - 10) * 200;"]
    N5 --> N7["N7 (L64): return multa;"]
    N6 --> N7
```

**Cálculo de $V(G)$:**
- **Arestas - Nós + 2:** $E = 8$, $N = 7$ $\Rightarrow V(G) = 8 - 7 + 2 = \mathbf{3}$.
- **Regiões:** 2 regiões internas fechadas (losangos `N2-N3-N4` e `N4-N5-N6`) + 1 região externa = $\mathbf{3}$.
- **Predicados + 1:** 2 predicados (`if` na L55 e `if` na L59; a chamada `exigirTipo(tipo)` na L53 não conta) $\Rightarrow V(G) = 2 + 1 = \mathbf{3}$.
- **Conclusão:** As três fórmulas coincidem em **$V(G) = 3$**.

**Conjunto-base (3 caminhos independentes):**

| Caminho | Sequência de Nós | Entrada de Teste | Teste Correspondente (`CaminhosBaseCaixaBrancaTest`) |
|---|---|---|---|
| C1 | `N1 → N2(F) → N4(V) → N5 → N7` | `ALUNO, 5` | `multaCentavos_caminho1_naoProfessorFaixa1` |
| C2 | `N1 → N2(V) → N3 → N4(V) → N5 → N7` | `PROFESSOR, 5` | `multaCentavos_caminho2_professorFaixa1` *(falha pela spec: defeito de carência)* |
| C3 | `N1 → N2(F) → N4(F) → N6 → N7` | `ALUNO, 12` | `multaCentavos_caminho3_naoProfessorFaixa2` |

---

### 2.2 `podeRenovar(TipoUsuario tipo, int renovacoesFeitas, boolean possuiReserva, boolean emAtraso)` (linhas 78–86)

No grafo abaixo, os desvios de curto-circuito dos operadores `&&` na linha 85 (`renovacoesFeitas < maximo && !possuiReserva && !emAtraso`) estão expandidos para refletir o fluxo real de execução (com nó virtual de saída `N12` unificando os retornos/exceção):

```mermaid
flowchart TD
    N1["N1 (L80): exigirTipo(tipo);"] --> N2{"N2 (L81): if (renovacoesFeitas < 0)"}
    N2 -- V --> N3["N3 (L82): throw IllegalArgumentException"]
    N3 --> N12(["N12: Fim"])
    N2 -- F --> N4{"N4 (L84): tipo == PROFESSOR ?"}
    N4 -- V --> N5["N5 (L84): maximo = 4"]
    N4 -- F --> N6["N6 (L84): maximo = 2"]
    N5 --> N7{"N7 (L85a): renovacoesFeitas < maximo"}
    N6 --> N7
    N7 -- V --> N8{"N8 (L85b): !possuiReserva"}
    N7 -- F --> N11["N11 (L85): return false"]
    N8 -- V --> N9{"N9 (L85c): !emAtraso"}
    N8 -- F --> N11
    N9 -- V --> N10["N10 (L85): return true"]
    N9 -- F --> N11
    N10 --> N12
    N11 --> N12
```

**Cálculo de $V(G)$:**
- **Arestas - Nós + 2:** $E = 16$, $N = 12$ $\Rightarrow V(G) = 16 - 12 + 2 = \mathbf{6}$.
- **Regiões:** 5 regiões internas fechadas (`N4-N5-N6-N7`, `N7-N8-N11`, `N8-N9-N11`, `N9-N10-N11-N12`, `N2-N3-N12-...`) + 1 região externa = $\mathbf{6}$.
- **Predicados + 1:** 2 predicados pela convenção (`if` na L81 e operador ternário `?:` na L84; os dois `&&` na L85 e a chamada `exigirTipo(tipo)` na L80 não contam) $\Rightarrow V(G) = 2 + 1 = \mathbf{3}$.

**Explicação explícita da divergência:**
- Há divergência entre $E - N + 2 = 6$ (e Regiões $= 6$) e $P + 1 = 3$.
- O motivo é que a linha 85 contém **dois operadores `&&`** (`renovacoesFeitas < maximo && !possuiReserva && !emAtraso`). Em Java, cada `&&` gera avaliação em curto-circuito com um desvio condicional próprio no fluxo de controle (3 nós de decisão na L85: `N7`, `N8`, `N9`), acrescentando 3 decisões ao grafo (`E - N + 2` e regiões sobem em +3). Como a convenção da disciplina **não conta `&&` nem `||` como nós predicados**, `P + 1` permanece `3`.
- Para o conjunto-base abaixo, adotamos os **6 caminhos independentes** do grafo completo, pois isso garante a cobertura de todos os desvios reais do método (incluindo os curtos-circuitos de `&&`).

**Conjunto-base (6 caminhos independentes):**

| Caminho | Sequência de Nós | Entrada de Teste | Teste Correspondente (`CaminhosBaseCaixaBrancaTest`) |
|---|---|---|---|
| C1 | `N1 → N2(V) → N3 → N12` | `ALUNO, -1, false, false` | `podeRenovar_caminho1_renovacoesNegativas` |
| C2 | `N1 → N2(F) → N4(V) → N5 → N7(V) → N8(V) → N9(V) → N10 → N12` | `PROFESSOR, 2, false, false` | `podeRenovar_caminho2_professorPermitido` |
| C3 | `N1 → N2(F) → N4(F) → N6 → N7(F) → N11 → N12` | `ALUNO, 2, false, false` | `podeRenovar_caminho3_alunoLimiteAtingido` |
| C4 | `N1 → N2(F) → N4(F) → N6 → N7(V) → N8(F) → N11 → N12` | `ALUNO, 0, true, false` | `podeRenovar_caminho4_comReserva` |
| C5 | `N1 → N2(F) → N4(F) → N6 → N7(V) → N8(V) → N9(F) → N11 → N12` | `ALUNO, 0, false, true` | `podeRenovar_caminho5_emAtraso` |
| C6 | `N1 → N2(F) → N4(F) → N6 → N7(V) → N8(V) → N9(V) → N10 → N12` | `ALUNO, 0, false, false` | `podeRenovar_caminho6_alunoPermitido` |

---

### 2.3 `multaTotalCentavos(TipoUsuario tipo, int[] diasAtrasoPorEmprestimo)` (linhas 88–101)

```mermaid
flowchart TD
    N1["N1 (L89): exigirTipo(tipo);"] --> N2{"N2 (L90): if (diasAtrasoPorEmprestimo == null)"}
    N2 -- V --> N3["N3 (L91): throw IllegalArgumentException"]
    N3 --> N10(["N10: Fim"])
    N2 -- F --> N4["N4 (L93-94a): int total = 0; int i = 1;"]
    N4 --> N5{"N5 (L94b): i < diasAtrasoPorEmprestimo.length"}
    N5 -- V --> N6["N6 (L95, L94c): total += multaCentavos(...); i++;"]
    N6 --> N5
    N5 -- F --> N7{"N7 (L97): if (total > TETO_MULTA_TOTAL_CENTAVOS)"}
    N7 -- V --> N8["N8 (L98): total = TETO_MULTA_CENTAVOS;"]
    N7 -- F --> N9["N9 (L100): return total;"]
    N8 --> N9
    N9 --> N10
```

**Cálculo de $V(G)$:**
- **Arestas - Nós + 2:** $E = 12$, $N = 10$ $\Rightarrow V(G) = 12 - 10 + 2 = \mathbf{4}$.
- **Regiões:** 3 regiões internas fechadas (laço `N5-N6-N5`, desvio `N7-N8-N9` e região `N2-N3-N10-...`) + 1 região externa = $\mathbf{4}$.
- **Predicados + 1:** 3 predicados (`if` na L90, `for` na L94 e `if` na L97; as chamadas `exigirTipo` na L89 e `multaCentavos` na L95 não contam) $\Rightarrow V(G) = 3 + 1 = \mathbf{4}$.
- **Conclusão:** As três fórmulas coincidem em **$V(G) = 4$**.

**Conjunto-base (4 caminhos independentes):**

| Caminho | Sequência de Nós | Entrada de Teste | Teste Correspondente (`CaminhosBaseCaixaBrancaTest`) |
|---|---|---|---|
| C1 | `N1 → N2(V) → N3 → N10` | `ALUNO, null` | `multaTotalCentavos_caminho1_listaNula` |
| C2 | `N1 → N2(F) → N4 → N5(F) → N7(F) → N9 → N10` | `ALUNO, {}` | `multaTotalCentavos_caminho2_listaVazia` |
| C3 | `N1 → N2(F) → N4 → N5(V) → N6 → N5(F) → N7(F) → N9 → N10` | `ALUNO, {0, 5}` | `multaTotalCentavos_caminho3_abaixoDoTeto` |
| C4 | `N1 → N2(F) → N4 → N5(V) → N6 → N5(F) → N7(V) → N8 → N9 → N10` | `ALUNO, {0, 100, 100}` | `multaTotalCentavos_caminho4_acimaDoTeto` *(falha pela spec: atribui 5000 em vez de 10000)* |
