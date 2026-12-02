# Uso de Inteligência Artificial — Fase 1 (Caixa-Preta)

## O que pedimos à IA
- Solicitamos à IA que analisasse os arquivos existentes do projeto (`src/test/java/**`, `PLANO-DE-TESTES.md`, `DEFEITOS.md`, `pom.xml`) e o Anexo A da especificação para diagnosticar o que já havia sido testado e o que ainda faltava cobrir.
- Pedimos que a IA estruturasse a partição em classes de equivalência (PE) e a análise de valores-limite (AVL) para os 4 métodos faltantes (`multaCentavos`, `podeEmprestar`, `podeRenovar`, `multaTotalCentavos`), gerando a documentação completa em `PLANO-DE-TESTES.md`.
- Solicitamos a geração das quatro classes de teste correspondentes em JUnit 5 (`MultaCentavosTest`, `PodeEmprestarTest`, `PodeRenovarTest`, `MultaTotalCentavosTest`), garantindo rastreabilidade com comentários de ID de classe/limite, testes parametrizados com `@ParameterizedTest` / `@CsvSource` e `@DisplayName`.
- Pedimos auxílio na configuração do Apache Maven no ambiente de execução (PowerShell / Windows) para permitir a compilação e execução automatizada via `mvn test`.
- Pedimos a compilação do relatório de defeitos em `DEFEITOS.md` com base estritamente nas falhas reais observadas no `surefire-reports`, além de perguntas prováveis para a arguição oral com suas justificativas técnicas.

## O que aproveitamos
- A estrutura e as tabelas formais de Classes de Equivalência e Valores-Limite adicionadas ao `PLANO-DE-TESTES.md`, que cobriram exaustivamente os requisitos de cada método.
- Os testes em JUnit 5 gerados para os 4 métodos faltantes, que seguiram à risca a especificação sem violar a regra de caixa-preta (nenhuma inspeção interna do `.jar`).
- A compilação e execução automatizada via `mvn test`, que gerou 114 testes no total e revelou 45 falhas reais sem erros de compilação.
- A catalogação dos defeitos no `DEFEITOS.md`, agrupando falhas com a mesma causa aparente e registrando a rastreabilidade direta com o caso de teste e a classe/limite do plano.
- As respostas formuladas para a preparação da equipe para a arguição oral presencial.

## O que tivemos de corrigir
- Inicialmente, em uma rodada intermediária, alguns testes de `multaTotalCentavos` foram gerados com valores arbitrários que não cobriam as fronteiras críticas especificadas no checklist do professor (como o teste de `[1, 2, 12]`, elemento negativo no início, meio e fim, e a distinção clara entre teto individual de 5000 e teto global de 10000). A equipe solicitou a refatoração para garantir a exata aderência ao checklist.
- Corrigimos o plano de testes para separar explicitamente as tabelas de Classes de Equivalência e as tabelas de Valores-Limite para cada um dos quatro métodos, alinhando ao formato padrão exigido.
- Reforçamos os nomes dos métodos de teste para que fossem autodescritivos e incluíssem anotações explícitas e comentários com o ID exato da tabela do plano de testes.

---

# Uso de Inteligência Artificial — Fases 2 e 3 (Caixa-Branca e TDD)

## O que pedimos à IA
- Que lesse o repositório, o enunciado e o `LEIAME.md` da atualização da fase 2, e dissesse o que já estava feito e o que faltava. A resposta mostrou quais testes falhavam e por quê, onde estavam os testes do professor (só o `ExemploTest`) e que a classe `FilaReservas` ainda tinha `posicao` e `cancelar` como stubs.
- Que revisasse o cálculo de V(G) de `podeRenovar` no `CAIXA-BRANCA.md` e o corrigisse segundo a convenção do enunciado.
- Que conduzisse, em ciclos `[red]` / `[green]`, as regras que faltavam da fila de reservas: R7 (`cancelar`), R8 (`posicao`) e a validação de usuário nulo ou em branco e de tipo nulo. Em cada ciclo a IA escreveu o teste, rodou `mvn test` para conferir que ele falhava pelo motivo certo e fez um commit só com o teste. Depois escreveu o código mínimo, conferiu que a suíte passava e fez outro commit só com o código.
- Que explicasse a regra R8, como rodar um único teste com o Maven (`-Dtest=...`) e o aviso de stack trace do JaCoCo com o JDK 26.

## O que aproveitamos
- A leitura do estado do repositório e a lista de pendências, que nos fez perceber que a fila já cobria R1 a R6.
- A correção do V(G) de `podeRenovar` para 3 no `CAIXA-BRANCA.md`: grafo com 8 nós e 9 arestas, três fórmulas coincidindo e conjunto-base de 3 caminhos.
- Os testes e o código dos ciclos de `cancelar`, `posicao` e da validação (commits `[red]` e `[green]` no histórico), que seguem uma regra por ciclo.
- A orientação de rodar `mvn test -Dtest=FilaReservasTest "-Djacoco.skip=true"` durante o TDD, para não poluir a saída com os erros do JaCoCo, sem alterar o `pom.xml` do professor.

## O que tivemos de corrigir
- A IA propôs, no início, corrigir os defeitos de `RegrasBiblioteca` com ciclos de TDD. Isso contraria o enunciado, que proíbe corrigir essa classe porque o placar roda os testes da equipe contra as versões do professor. Descartamos a proposta e o teste solto que ela gerou (`PrazoDiasTDDTest`, sem commit, foi apagado). O TDD ficou restrito à `FilaReservas`.
- O `CAIXA-BRANCA.md` trazia V(G) = 6 para `podeRenovar`, expandindo o curto-circuito dos `&&`. A convenção do enunciado não conta `&&` nem `||`, então o valor correto é 3, e o texto sobre "divergência entre as fórmulas" foi removido. O comentário correspondente em `CaminhosBaseCaixaBrancaTest` também foi ajustado.
- O comando com `-Djacoco.skip=true` sugerido pela IA falhou no PowerShell, porque o ponto quebra o argumento. A correção foi colocar o argumento entre aspas.
- Na R7 deixamos o primeiro `[green]` propositalmente ingênuo (`cancelar` devolvia sempre `true`) para que o ciclo seguinte tivesse um `[red]` real. Na R8, o caso "usuário ausente devolve 0" não ganhou ciclo próprio: o stub original já devolvia 0 e o teste passaria sem `[red]`.
- Um arquivo de teste de caixa-branca colado na conversa, de origem incerta, foi analisado e descartado. Vários esperados vinham do comportamento do código e não da especificação (por exemplo, prazo de 10 dias para visitante e limite de 4 renovações para professor).
