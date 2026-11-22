# CHECKLIST — Validação Etapa 1 (MiniLoja)

**Fonte de referência:** `Planejamento-MiniLoja-Java.md` → “4. Roadmap por etapas → Etapa 1 — CRUD de produtos e repositório em memória”.  
**Data da validação/atualização:** 2026-11-20; **última revisão:** 2026-11-22 (ambiente local).  
**Branch observado:** `main` (git); as evoluções de 2026-11-22 estão na working tree (ainda não commitadas).  
**Commits de origem da implementação:** `894f24f iniciada implementação`, `142adfd documentacao`.  
**Critério de conclusão do plano:** “o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”.  
**Resultado da aderência:** **PARCIAL (≈75%)** — contrato, repositório e cadastro prontos; **busca por ID concluída de ponta a ponta** e entradas inválidas tratadas no cadastro; atualização, remoção, listagem no terminal e inversão de dependência ainda pendentes.  
**Checklist da etapa anterior:** `CHECKLIST_ETAPA0_VALIDACAO.md`.

---

## 1) Estado observado — o que foi montado até agora

### Estrutura/camadas (observado)
- [x] `domain.entities.Produto` (`src/main/java/domain/entities/Produto.java`)
- [x] `domain.enums.ProdutoCategoria` (`src/main/java/domain/enums/ProdutoCategoria.java`)
- [x] `domain.exceptions.*` (`ProductDomainException`, `InvalidProductArgumentException`, `InvalidProductQuantityException`, `ProductValueArgumentException`, `ProductNotFoundException`)
- [x] `infra.repositories.ProdutoRepository` — contrato (`ProdutoRepository.java:9`)
- [x] `infra.repositories.ProdutoRepositoryInMemory` — implementação com `Map<UUID, Produto>` (`ProdutoRepositoryInMemory.java:8-9`)
- [x] `application.ProdutoService` — serviço de aplicação (`ProdutoService.java:11`)
- [x] `presentation.Menu` — menu principal (`Menu.java:5`)
- [x] `presentation.ProdutoMenu` — menu de produtos (`ProdutoMenu.java:11`)
- [x] `Main` — composição das dependências na raiz (`Main.java:14-21`)
- [x] `pom.xml` Java 21 (Maven), sem dependências de frameworks

### Contrato e repositório (Etapa 1)
- [x] Contrato `ProdutoRepository` com `salvar`, `buscarPorId`, `buscarTodos`, `atualizar`, `excluir` (`ProdutoRepository.java:10-14`)
- [x] `salvar` implementado com `Map.put(...)` (`ProdutoRepositoryInMemory.java:11-14`)
- [x] `buscarPorId` implementado com `Optional.ofNullable(...)` (`ProdutoRepositoryInMemory.java:16-19`)
- [x] `listar todos` implementado como `buscarTodos()` devolvendo cópia (`new ArrayList<>(...)`) (`ProdutoRepositoryInMemory.java:21-24`)
- [x] `atualizar` implementado no repositório, com verificação de existência (`ProdutoRepositoryInMemory.java:26-32`)
- [x] `remover` implementado no repositório como `excluir(...)`, com verificação de existência (`ProdutoRepositoryInMemory.java:34-40`)
- [x] Identificador `UUID` gerado na entidade e usado como chave do mapa (`Produto.java:32`, `Produto.java:58`)

### Serviço e terminal (Etapa 1)
- [x] `ProdutoService` criado (`ProdutoService.java:11`)
- [x] `cadastrarProduto(...)` implementado no serviço (`ProdutoService.java:18-23`)
- [x] `buscarProduto(UUID)` implementado no serviço, devolvendo `Optional<Produto>` (`ProdutoService.java:25-28`)
- [x] Menu principal com acesso ao módulo de produtos e opção `0 - Sair` explícita (`Menu.java:18-34`)
- [x] Menu de produtos com as opções 1 a 5 exibidas e rótulos coerentes: `2 - Buscar Produto`, `3 - Listar Produtos` (`ProdutoMenu.java:25-31`)
- [x] `break` nos cases do `switch` (`Menu.java:31`, `ProdutoMenu.java:38`, `:52`) — eliminado o *fall-through* que fazia o cadastro cair na busca e o retorno exibir “Opção inválida!”
- [x] Opção `1 - Cadastrar Produto` funcional (`ProdutoMenu.java:38`, `:60-143`)
- [x] Opção `2 - Buscar Produto` funcional: o menu imprime o produto encontrado (`ProdutoMenu.java:39-53`, `:145-151`)
- [x] Cadastro e busca pelo terminal verificados manualmente (produto “Teclado”, ID UUID, preço `150.50`, categoria `ELETRONICO`); a busca devolveu o mesmo objeto cadastrado
- [~] Opções `3`, `4` e `5` do menu **apenas exibidas** — o `switch` trata somente os cases `1` e `2` (`ProdutoMenu.java:37-54`)
- [~] Serviço expõe cadastro e busca; não há `listarTodos`, `atualizar` ou `excluir` em `ProdutoService`
- [ ] Nenhum teste automatizado (`src/test` inexistente) — previsto originalmente para a Etapa 9

### Validações e tratamento de erros
- [x] Validações de cadastro presentes na entidade: nome nulo/em branco, preço nulo/negativo, categoria e descrição nulas (`Produto.java:19-36`)
- [x] Estoque não negativo protegido na entidade (`Produto.java:62-84`) — heredado da Etapa 0
- [x] Nome, descrição, preço e categoria revalidados no menu, com repetição da pergunta e mensagem amigável (`ProdutoMenu.java:62-131`)
- [x] `NumberFormatException` no preço tratada: linha vazia, texto não numérico e valores `<= 0` não encerram a aplicação (`ProdutoMenu.java:77-97`)
- [x] Categoria inválida (`IllegalArgumentException` de `Enum.valueOf`) tratada no menu (`ProdutoMenu.java:120-130`)
- [x] `UUID.fromString` protegido por laço de repetição; IDs inválidos não geram stack trace (`ProdutoMenu.java:40-50`)
- [x] ID inexistente tratado na **apresentação** com “Produto não encontrado.” via `Optional.ifPresentOrElse` (`ProdutoMenu.java:145-151`) — decisão: mensagem amigável, sem exceção
- [x] Exceção de domínio específica criada: `ProductNotFoundException extends ProductDomainException`, usada em `atualizar`/`excluir` do repositório (`ProdutoRepositoryInMemory.java:27-40`)
- [~] `InputMismatchException` em opções não numéricas de `Menu`/`ProdutoMenu` ainda não tratada (`Menu.java:21`, `ProdutoMenu.java:34`)
- [~] `ProdutoService` continua dependente da classe concreta `ProdutoRepositoryInMemory` (`ProdutoService.java:5`, `:12-15`)

### Build/execução
- [x] `mvn -q -DskipTests compile` executado na raiz com sucesso (exit 0) em 2026-11-20 e 2026-11-22
- [x] `java -cp target/classes Main` executado com sucesso; cadastro e busca concluídos (exit 0)
- [x] Simulação interativa em 2026-11-22: cadastro → captura do UUID impresso → busca pelo mesmo ID reproduziu o `Produto` idêntico; ID inexistente e ID inválido exibiram mensagens amigáveis; voltar/sair sem “Opção inválida!”
- [x] Falhas historicamente reproduzidas (`InputMismatchException` em opção e `NumberFormatException` em preço vazio/`ABC`) usadas para subsidiar as melhorias; a de preço está corrigida

---

## 2) Checklist do plano (Etapa 1) — marcação por item

| # | Item do planejamento | Status | Evidência / aderência |
|---|---|---:|---|
| 1 | Criar contrato `ProdutoRepository` | [x] | `ProdutoRepository.java:9-15`. Aderente: contrato no pacote de infraestrutura, consumido pela camada de aplicação. |
| 2 | Criar implementação `ProdutoRepositoryInMemory` | [x] | `ProdutoRepositoryInMemory.java:8-40`, `Map<UUID, Produto>`. Aderente ao escopo “persistência inicial em memória”. |
| 3 | Implementar salvar | [x] | `ProdutoRepositoryInMemory.java:11-14`. Aderente; usa o `UUID` da entidade como chave. |
| 4 | Implementar buscar por ID | [x] | `ProdutoRepositoryInMemory.java:16-19`, retorno `Optional<Produto>`. Aderente ao conceito `Optional` previsto no plano; em 2026-11-22 passou a ser exposto no serviço e no menu. |
| 5 | Implementar listar todos | [x] | `ProdutoRepositoryInMemory.java:21-24`. Aderente; devolve cópia da coleção. Observação: `HashMap` não garante ordem. |
| 6 | Implementar atualizar | [~] | Implementado no repositório (`:26-32`), mas sem exposição em `ProdutoService`/`ProdutoMenu`. Critério “CRUD pelo terminal” não atendido para este item. |
| 7 | Implementar remover | [~] | Implementado como `excluir` no repositório (`:34-40`), mas sem exposição em `ProdutoService`/`ProdutoMenu`. |
| 8 | Criar `ProdutoService` | [~] | Criado com `cadastrarProduto` e `buscarProduto` (`ProdutoService.java:18-28`), porém depende de `ProdutoRepositoryInMemory` (classe concreta) em vez do contrato `ProdutoRepository` — fere “as regras não dependem da implementação em memória”. |
| 9 | Implementar validações de cadastro e atualização | [~] | Cadastro coberto pelas guard clauses de `Produto` (`:19-36`) **e** pelo menu (`ProdutoMenu.java:62-131`); não há fluxo de atualização. |
| 10 | Criar menu de produtos | [~] | Menu criado; cadastro e busca por ID funcionais (`ProdutoMenu.java:37-54`, `:60-151`). Opções 3 a 5 ainda sem implementação no `switch`. |
| 11 | Tratar identificadores inexistentes e entradas inválidas | [~] | Preço, categoria e UUID inválidos e ID inexistente tratados no menu; falta tratar `InputMismatchException` nas opções de menu. |
| 12 | Testar manualmente todos os fluxos | [~] | Build OK; cadastro e busca testados (sucesso, ID inexistente, ID inválido, voltar/sair); listar, atualizar e excluir indisponíveis no terminal. |

**Critério de conclusão da Etapa 1:**
- CRUD funciona pelo terminal: **NÃO** — `cadastrar` e `buscar` estão operacionais; faltam listar, atualizar e excluir.
- Regras não dependem da implementação em memória: **PARCIAL** — existe contrato, mas `ProdutoService` recebe `ProdutoRepositoryInMemory`.
- Projeto compila e executa: **SIM** — `mvn compile` e simulação completa de cadastro + busca OK.

---

## 3) Aderência às regras de organização do planejamento

| Regra (seção 3 do planejamento) | Aderência | Observação |
|---|---|---|
| Entidades não leem dados do terminal | [x] | `Produto` não usa `Scanner`. |
| Serviços não dependem de `Scanner`/interface | [x] | `ProdutoService` não recebe `Scanner`. |
| Menus coletam dados e chamam serviços | [~] | Cadastro e busca OK; a busca imprime o `Produto` recebido do serviço (`ifPresentOrElse`), mantendo a apresentação fora do domínio. Demais operações não chamam serviço porque ele não as expõe. |
| Regras de negócio no domínio ou serviços | [~] | Validações de atributos no domínio; “produto não encontrado” usa a exceção de domínio `ProductNotFoundException` no repositório (a busca pelo menu optou por mensagem amigável via `Optional`). |
| Evitar classes/interfaces sem responsabilidade clara | [x] | Contrato, implementação, serviço e menus têm papéis distintos. |
| Evitar dependências desnecessárias | [~] | `ProdutoService` e `Main` referenciam a implementação concreta; `Main` possui imports não utilizados (`Produto`, `ProdutoCategoria`, `BigDecimal`). |
| Manter aplicação executável ao final da etapa | [x] | Compila e executa; fluxos de cadastro e busca concluem com sucesso. |

**Aderência arquitetural geral:** **parcial, em evolução.** A separação em camadas foi iniciada corretamente e a busca reforçou o fluxo presentation → application → domain → infra (o serviço devolve dados, o menu imprime). Ainda faltam a inversão de dependência (service → interface) e a completude do CRUD pelo terminal para atender ao critério da Etapa 1.

**Observação de nomenclatura:** o plano sugere `infrastructure/repositories`; o código usa `infra/repositories`. Não é bloqueante, mas deve ser decidido e uniformizado (ver melhoria 5).

---

## 4) Porcentagem do planejamento realizado (escopo: Etapa 1)

**Método:** 12 itens do checklist da Etapa 1. `1.0` concluído, `0.75` parcialmente evoluído, `0.5` parcial, `0.0` pendente/não verificado. A escala foi refinada em 2026-11-22 para registrar a evolução da busca e do tratamento de entradas.

| Item (resumo) | Status 2026-11-20 | Status 2026-11-22 | Peso |
|---|---:|---:|---:|
| Contrato `ProdutoRepository` | 1.0 | 1.0 | 1 |
| Implementação em memória | 1.0 | 1.0 | 1 |
| Salvar | 1.0 | 1.0 | 1 |
| Buscar por ID | 1.0 | 1.0 | 1 |
| Listar todos | 1.0 | 1.0 | 1 |
| Atualizar (somente repositório) | 0.5 | 0.5 | 1 |
| Remover (somente repositório) | 0.5 | 0.5 | 1 |
| `ProdutoService` (cadastro + busca) | 0.5 | 0.5 | 1 |
| Validações de cadastro/atualização | 0.5 | 0.5 | 1 |
| Menu de produtos (cadastro + busca) | 0.5 | 0.5 | 1 |
| IDs inexistentes/entradas inválidas | 0.5 | 0.75 | 1 |
| Testes manuais de todos os fluxos | 0.5 | 0.75 | 1 |

**Total em 2026-11-20:** 8,5 / 12 = ~71%.  
**Total em 2026-11-22:** 9,0 / 12 = **~75%** (Etapa 1).

**Leitura:** a camada de dados está praticamente completa e a busca já chega ao terminal. O gargalo permanece na camada de aplicação e apresentação, que ainda não entregam listar, atualizar e excluir ao usuário — além da dependência do serviço à implementação concreta.

---

## 5) Melhorias recomendadas (priorizadas)

### Prioridade 1 — necessárias para concluir a Etapa 1
1. **Inverter a dependência do serviço:** trocar `ProdutoRepositoryInMemory` por `ProdutoRepository` em `ProdutoService` (construtor e campo `private final`). Isso atende diretamente ao critério “as regras não dependem da implementação em memória”.
2. **Completar `ProdutoService`:** adicionar `listarTodos()`, `atualizar(...)` e `excluir(UUID)` — `buscarProduto(UUID)` já existe. Centralizar a verificação de existência no serviço; a exceção de domínio `ProductNotFoundException` já foi criada e hoje é usada apenas no repositório.
3. **Completar `ProdutoMenu`:** implementar os `cases 3` a `5` e exibir o `UUID` na listagem para que o usuário possa informar o identificador nas operações de atualizar/excluir. O `case 2` (busca) já está pronto.
4. **Tratar `InputMismatchException` nas opções de menu** (`Menu.java:21`, `ProdutoMenu.java:34`), exibindo mensagem clara e limpando o buffer do `Scanner`. Preço, categoria e UUID já são tratados; `0 - Sair` já existe.

### Concluído em 2026-11-22 (itens antes priorizados)
- Busca por ID de ponta a ponta: serviço devolve `Optional`, menu desembrulha e imprime o produto.
- `NumberFormatException` no preço, `Enum.valueOf` na categoria e `UUID.fromString` no ID tratados com repetição da pergunta.
- ID inexistente exibe mensagem amigável no menu (decisão registrada: sem exceção).
- `break` nos `switch` e opção `0 - Sair` explícita no menu principal.
- Rótulos do menu corrigidos (`2 - Buscar Produto`, `3 - Listar Produtos`).

### Prioridade 2 — robustez e consistência
5. **Uniformizar pacotes:** decidir entre `infra.repositories` (atual) e `infrastructure.repositories` (sugestão do planejamento) e alinhar código, README e planejamento.
6. **Permitir atualização preservando identidade:** hoje `Produto` não tem setters e o `id` é `final`; criar um método de domínio (ex.: `atualizarDados(nome, preco, categoria, descricao)`) reaproveitando as validações do construtor, evitando a troca do `UUID` na atualização.
7. **Tornar a listagem determinística:** ordenar `buscarTodos()` (por nome ou ID) ou trocar `HashMap` por estrutura ordenada, para saída estável no terminal e nos testes.
8. **Revisar política de valores:** decidir se `preço == 0` é válido (pendência já registrada na Etapa 0) e validar descrição em branco, não apenas `null`.
9. **Registrar testes de aceite da Etapa 1:** mesmo com JUnit previsto para a Etapa 9, manter um roteiro curto de comandos/entradas para os 5 fluxos do CRUD no README ou em arquivo de testes manuais.

---

## 6) Comandos úteis / evidências

```bash
cd /home/sales/vhost/MiniLoja

mvn -q -DskipTests compile          # exit 0 (executado em 2026-11-22)
java -cp target/classes Main        # cadastro + busca OK (exit 0)
git status --short
```

**Roteiro manual executado em 2026-11-20 (cadastro):**
```
1            # Produtos (menu principal)
1            # Cadastrar Produto
Teclado
150.50
Descricao teste
ELETRONICO
0            # Voltar
0            # Sair
```

**Roteiro manual executado em 2026-11-22 (cadastro + busca):**
```
1            # Produtos (menu principal)
1            # Cadastrar Produto
Teclado
150.50
Descricao teste
ELETRONICO
<copiar o UUID impresso em "Produto{ID: ...}">
2            # Buscar Produto
<colar o UUID copiado>               # imprime o mesmo Produto cadastrado
00000000-0000-0000-0000-000000000000 # "Produto não encontrado."
abc                                  # "Identificador inválido..." e repete a pergunta
<colar o UUID copiado>
0            # Voltar
0            # Sair
```

**Falhas reproduzidas e tratadas:**
- preço vazio (Enter) ou `ABC` → antes `java.lang.NumberFormatException`, agora mensagem e nova tentativa (`ProdutoMenu.java:77-97`);
- categoria inválida → antes `IllegalArgumentException`, agora mensagem e nova tentativa (`ProdutoMenu.java:120-130`);
- UUID inválido → antes `IllegalArgumentException`, agora mensagem e nova tentativa (`ProdutoMenu.java:40-50`);
- ID inexistente → antes `Optional.empty` era descartado, agora “Produto não encontrado.” (`ProdutoMenu.java:145-151`);
- opção `abc` no menu principal → ainda lança `java.util.InputMismatchException` (`Menu.java:21`) — pendência registrada.

**Observação sobre build obsoleto:** durante a investigação de 2026-11-22, o `.class` em `target/classes` estava defasado em relação ao `.java` e mantinha o comportamento antigo (`areturn` no método de busca e retorno descartado pelo chamador). Sempre recompilar com `mvn -q -DskipTests compile` antes de validar a execução.
