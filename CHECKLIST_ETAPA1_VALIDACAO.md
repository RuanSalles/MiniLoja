# CHECKLIST — Validação Etapa 1 (MiniLoja)

**Fonte de referência:** `Planejamento-MiniLoja-Java.md` → “4. Roadmap por etapas → Etapa 1 — CRUD de produtos e repositório em memória”.  
**Data da validação/atualização:** 2026-11-20; **última revisão:** 2026-11-28 (ambiente local).  
**Branch observado:** `main` (git); as evoluções de 2026-11-22 e 2026-11-28 estão na working tree (ainda não commitadas).  
**Commits de origem da implementação:** `894f24f iniciada implementação`, `142adfd documentacao`.  
**Critério de conclusão do plano:** “o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”.  
**Resultado da aderência:** **QUASE CONCLUÍDO (≈96%)** — CRUD completo pelo terminal (cadastro, busca, listagem, atualização e exclusão), validações reutilizadas no domínio e erros tratados no menu; falta apenas a inversão de dependência do serviço para a interface `ProdutoRepository`.  
**Checklist da etapa anterior:** `CHECKLIST_ETAPA0_VALIDACAO.md`.

---

## 1) Estado observado — o que foi montado até agora

### Estrutura/camadas (observado)
- [x] `domain.entities.Produto` (`src/main/java/domain/entities/Produto.java`)
- [x] `domain.enums.ProdutoCategoria` (`src/main/java/domain/enums/ProdutoCategoria.java`)
- [x] `domain.exceptions.*` (`ProductDomainException`, `InvalidProductArgumentException`, `InvalidProductQuantityException`, `ProductValueArgumentException`, `ProductNotFoundException`)
- [x] `infra.repositories.ProdutoRepository` — contrato (`ProdutoRepository.java:9`)
- [x] `infra.repositories.ProdutoRepositoryInMemory` — implementação com `Map<UUID, Produto>` (`ProdutoRepositoryInMemory.java:8-9`)
- [x] `application.ProdutoService` — serviço de aplicação (`ProdutoService.java:13`)
- [x] `presentation.Menu` — menu principal (`Menu.java:5`)
- [x] `presentation.ProdutoMenu` — menu de produtos (`ProdutoMenu.java:13`)
- [x] `Main` — composição das dependências na raiz (`Main.java:14-21`)
- [x] `pom.xml` Java 21 (Maven), sem dependências de frameworks

### Contrato e repositório (Etapa 1)
- [x] Contrato `ProdutoRepository` com `salvar`, `buscarPorId`, `buscarTodos`, `atualizar`, `excluir` (`ProdutoRepository.java:10-14`)
- [x] `salvar` implementado com `Map.put(...)` (`ProdutoRepositoryInMemory.java:11-14`)
- [x] `buscarPorId` implementado com `Optional.ofNullable(...)` (`ProdutoRepositoryInMemory.java:16-19`)
- [x] `listar todos` implementado como `buscarTodos()` devolvendo cópia (`new ArrayList<>(...)`) (`ProdutoRepositoryInMemory.java:21-24`)
- [x] `atualizar` implementado no repositório, com verificação de existência (`ProdutoRepositoryInMemory.java:26-32`)
- [x] `remover` implementado no repositório como `excluir(...)`, com verificação de existência (`ProdutoRepositoryInMemory.java:34-40`)
- [x] Identificador `UUID` gerado na entidade e usado como chave do mapa (`Produto.java:27`, `Produto.java:77`)

### Serviço e terminal (Etapa 1)
- [x] `ProdutoService` criado com o CRUD completo: `cadastrarProduto(...)` (`:20-25`), `buscarProduto(UUID)` → `Optional<Produto>` (`:27-30`), `listarProdutos()` (`:39-41`), `atualizarProduto(...)` (`:32-37`) e `excluirProduto(UUID)` (`:43-46`)
- [x] Menu principal com acesso ao módulo de produtos e opção `0 - Sair` explícita (`Menu.java:18-34`)
- [x] Menu de produtos com as opções 1 a 5 exibidas e todas implementadas no `switch` (`ProdutoMenu.java:27-31`, `:38-62`)
- [x] `break` nos cases do `switch` — eliminado o *fall-through*; opção `0` com `case` explícito para não cair no `default` (`ProdutoMenu.java:39-61`)
- [x] Opção `1 - Cadastrar Produto` funcional (`ProdutoMenu.java:68-151`)
- [x] Opção `2 - Buscar Produto` funcional: imprime o produto encontrado via `ifPresentOrElse` (`ProdutoMenu.java:166-172`)
- [x] Opção `3 - Listar Produtos` funcional: imprime os produtos ou “Nenhum produto cadastrado.” (`ProdutoMenu.java:259-267`)
- [x] Opção `4 - Atualizar Produto` funcional: lê UUID, coleta os novos dados e chama o serviço (`ProdutoMenu.java:174-257`)
- [x] Opção `5 - Excluir Produto` funcional: lê UUID, chama o serviço e trata ID inexistente (`ProdutoMenu.java:269-279`)
- [x] Leitura de UUID reutilizada entre busca, atualização e exclusão (`lerId()`, `ProdutoMenu.java:153-164`)
- [x] Cadastro, busca, listagem, atualização e exclusão verificados pelo terminal em 2026-11-28 (produto “Teclado”/“Mouse”, UUID, preço `100`/`50`, categoria `ELETRONICO`)
- [ ] Nenhum teste automatizado (`src/test` inexistente) — previsto para a Etapa 9; validação atual é manual

### Validações e tratamento de erros
- [x] Validações extraídas em `Produto` (`validarNome`, `validarPreco`, `validarCategoria`, `validarDescricao` — `:33-55`) e reutilizadas pelo construtor (`:19-31`) e por `atualizarDados` (`:105-115`), com `trim()` no nome
- [x] Estoque não negativo protegido na entidade (`Produto.java:81-103`) — herdado da Etapa 0; `id` e `quantidade` preservados na atualização
- [x] Nome, descrição, preço e categoria revalidados no cadastro **e** na atualização, com repetição da pergunta e mensagem amigável (`ProdutoMenu.java:68-151`, `:174-257`)
- [x] `NumberFormatException` no preço tratada: linha vazia, texto não numérico e valores `<= 0` não encerram a aplicação (`ProdutoMenu.java:82-105`, `:191-214`)
- [x] Categoria inválida (`IllegalArgumentException` de `Enum.valueOf`) tratada no menu (`ProdutoMenu.java:128-139`, `:237-248`)
- [x] `UUID.fromString` protegido por laço de repetição em `lerId()`; IDs inválidos não geram stack trace (`ProdutoMenu.java:153-164`)
- [x] ID inexistente tratado na busca com “Produto não encontrado.” via `Optional.ifPresentOrElse` (`ProdutoMenu.java:166-172`) e na atualização/exclusão por `catch (ProductNotFoundException)` (`ProdutoMenu.java:251-256`, `:273-278`)
- [x] Exceção de domínio específica criada: `ProductNotFoundException extends ProductDomainException`, usada em `atualizar`/`excluir` do repositório (`ProdutoRepositoryInMemory.java:26-40`) e no serviço (`ProdutoService.java:34`, `:44`)
- [x] Opção `0` do menu de produtos sai sem exibir “Opção inválida”; opções desconhecidas exibem mensagem (`ProdutoMenu.java:56-61`)
- [~] `InputMismatchException` em opções não numéricas de `Menu`/`ProdutoMenu` ainda não tratada (`Menu.java:21`, `ProdutoMenu.java:35`)
- [~] `ProdutoService` continua dependente da classe concreta `ProdutoRepositoryInMemory` (`ProdutoService.java:6`, `:14-18`)

### Build/execução
- [x] `mvn -q -DskipTests compile` executado na raiz com sucesso (exit 0) em 2026-11-20 e 2026-11-22; `mvn -q compile` em 2026-11-28
- [x] `java -cp target/classes Main` executado com sucesso em 2026-11-22 (cadastro + busca) e 2026-11-28 (CRUD completo e cenários de erro)
- [x] Testes de 2026-11-28: listagem vazia e com produtos; atualização via menu preservando `id`/`quantidade` e aplicando `trim()`; exclusão com ID válido (item removido da listagem) e ID inexistente (sem stack trace); UUID inválido com nova tentativa; opção `0` sem mensagem de erro
- [x] Falhas historicamente reproduzidas (`InputMismatchException` em opção e `NumberFormatException` em preço vazio/`ABC`) usadas para subsidiar as melhorias; a de preço está corrigida

---

## 2) Checklist do plano (Etapa 1) — marcação por item

| # | Item do planejamento | Status | Evidência / aderência |
|---|---|---:|---|
| 1 | Criar contrato `ProdutoRepository` | [x] | `ProdutoRepository.java:9-15`. Aderente: contrato no pacote de infraestrutura, consumido pela camada de aplicação. |
| 2 | Criar implementação `ProdutoRepositoryInMemory` | [x] | `ProdutoRepositoryInMemory.java:8-40`, `Map<UUID, Produto>`. Aderente ao escopo “persistência inicial em memória”. |
| 3 | Implementar salvar | [x] | `ProdutoRepositoryInMemory.java:11-14`. Aderente; usa o `UUID` da entidade como chave. |
| 4 | Implementar buscar por ID | [x] | `ProdutoRepositoryInMemory.java:16-19`, retorno `Optional<Produto>`; exposto no serviço e no menu desde 2026-11-22. |
| 5 | Implementar listar todos | [x] | `ProdutoRepositoryInMemory.java:21-24` e `ProdutoService.java:39-41`; menu imprime a lista em `ProdutoMenu.java:259-267`. Observação: `HashMap` não garante ordem. |
| 6 | Implementar atualizar | [x] | Repositório (`:26-32`), serviço (`ProdutoService.java:32-37`) e menu (`ProdutoMenu.java:174-257`), com `Produto.atualizarDados` (`:105-115`). |
| 7 | Implementar remover | [x] | `excluir` no repositório (`:34-40`), `excluirProduto(UUID)` no serviço (`:43-46`) e opção `5` no menu (`:269-279`). |
| 8 | Criar `ProdutoService` | [~] | CRUD completo (`ProdutoService.java:20-46`), porém ainda depende de `ProdutoRepositoryInMemory` (classe concreta) em vez do contrato `ProdutoRepository` — fere “as regras não dependem da implementação em memória”. |
| 9 | Implementar validações de cadastro e atualização | [x] | Validadores privados em `Produto` (`:33-55`) reutilizados no construtor e em `atualizarDados`; revalidação no menu nos dois fluxos. |
| 10 | Criar menu de produtos | [x] | Opções `1` a `5` funcionais (`ProdutoMenu.java:38-55`, `:68-279`); opção `0` sai sem cair no `default`. |
| 11 | Tratar identificadores inexistentes e entradas inválidas | [~] | Preço, categoria, UUID, ID inexistente e opção inválida tratados; falta `InputMismatchException` nas opções de menu. |
| 12 | Testar manualmente todos os fluxos | [x] | Build OK em 2026-11-28; CRUD completo, listagem vazia, ID inexistente, UUID inválido e opção `0` verificados. |

**Critério de conclusão da Etapa 1:**
- CRUD funciona pelo terminal: **SIM** — cadastrar, buscar, listar, atualizar e excluir operacionais em 2026-11-28.
- Regras não dependem da implementação em memória: **NÃO** — existe contrato, mas `ProdutoService` ainda recebe `ProdutoRepositoryInMemory`; única pendência para concluir a etapa.
- Projeto compila e executa: **SIM** — `mvn compile` e simulação completa do CRUD OK em 2026-11-28.

---

## 3) Aderência às regras de organização do planejamento

| Regra (seção 3 do planejamento) | Aderência | Observação |
|---|---|---|
| Entidades não leem dados do terminal | [x] | `Produto` não usa `Scanner`. |
| Serviços não dependem de `Scanner`/interface | [x] | `ProdutoService` não recebe `Scanner`. |
| Menus coletam dados e chamam serviços | [x] | Cadastro, busca, listagem, atualização e exclusão chamam `ProdutoService`; a apresentação imprime os dados recebidos. |
| Regras de negócio no domínio ou serviços | [x] | Validações comuns em `Produto`; “produto não encontrado” usa `ProductNotFoundException` no repositório e no serviço, com mensagens amigáveis no menu. |
| Evitar classes/interfaces sem responsabilidade clara | [x] | Contrato, implementação, serviço e menus têm papéis distintos. |
| Evitar dependências desnecessárias | [~] | `ProdutoService` e `Main` referenciam a implementação concreta; `Main` possui imports não utilizados (`Produto`, `ProdutoCategoria`, `BigDecimal`). |
| Manter aplicação executável ao final da etapa | [x] | Compila e executa; os cinco fluxos do CRUD concluem com sucesso em 2026-11-28. |

**Aderência arquitetural geral:** **quase atendida.** O fluxo presentation → application → domain → infra está completo para o CRUD, com validações centralizadas no domínio e tratamento de erro na apresentação. Resta apenas a inversão de dependência (`ProdutoService` → `ProdutoRepository`) para atender integralmente ao critério da Etapa 1.

**Observação de nomenclatura (decidida em 2026-11-28):** manter `infra/repositories`, pacote já adotado pelo código; o planejamento foi ajustado para refletir essa decisão. Não há ganho em renomear pacotes agora.

---

## 4) Porcentagem do planejamento realizado (escopo: Etapa 1)

**Método:** 12 itens do checklist da Etapa 1. `1.0` concluído, `0.75` parcialmente evoluído, `0.5` parcial, `0.0` pendente/não verificado. A escala foi refinada em 2026-11-22 e atualizada em 2026-11-28 com a conclusão do CRUD.

| Item (resumo) | Status 2026-11-20 | Status 2026-11-22 | Status 2026-11-28 | Peso |
|---|---:|---:|---:|---:|
| Contrato `ProdutoRepository` | 1.0 | 1.0 | 1.0 | 1 |
| Implementação em memória | 1.0 | 1.0 | 1.0 | 1 |
| Salvar | 1.0 | 1.0 | 1.0 | 1 |
| Buscar por ID | 1.0 | 1.0 | 1.0 | 1 |
| Listar todos | 1.0 | 1.0 | 1.0 | 1 |
| Atualizar (repositório → serviço → menu) | 0.5 | 0.5 | 1.0 | 1 |
| Remover (repositório → serviço → menu) | 0.5 | 0.5 | 1.0 | 1 |
| `ProdutoService` (CRUD completo; dependência concreta) | 0.5 | 0.5 | 0.75 | 1 |
| Validações de cadastro/atualização | 0.5 | 0.5 | 1.0 | 1 |
| Menu de produtos (opções 1 a 5) | 0.5 | 0.5 | 1.0 | 1 |
| IDs inexistentes/entradas inválidas | 0.5 | 0.75 | 0.75 | 1 |
| Testes manuais de todos os fluxos | 0.5 | 0.75 | 1.0 | 1 |

**Total em 2026-11-20:** 8,5 / 12 = ~71%.  
**Total em 2026-11-22:** 9,0 / 12 = ~75%.  
**Total em 2026-11-28:** 11,5 / 12 = **≈96%** (Etapa 1).

**Leitura:** o CRUD está completo do terminal ao repositório, com validações reutilizadas e erros tratados. Os dois únicos pontos não conclusivos são a inversão de dependência do serviço (`ProdutoService` → `ProdutoRepository`) e o `InputMismatchException` em opções não numéricas; por isso o critério “as regras não dependem da implementação em memória” ainda não está atendido.

---

## 5) Melhorias recomendadas (priorizadas)

### Prioridade 1 — necessárias para concluir a Etapa 1
1. **Pendente — inverter a dependência do serviço:** trocar `ProdutoRepositoryInMemory` por `ProdutoRepository` em `ProdutoService` (construtor e campo `private final`). É a única pendência do critério “as regras não dependem da implementação em memória”.
2. **Concluído em 2026-11-28 — `ProdutoService` completo:** `listarProdutos()`, `atualizarProduto(...)` e `excluirProduto(UUID)` adicionados; `ProductNotFoundException` centralizada no serviço.
3. **Concluído em 2026-11-28 — `ProdutoMenu` completo:** `cases 3`, `4` e `5` implementados; a listagem já exibe o `UUID` no `toString()` do produto, permitindo informar o identificador na atualização e na exclusão.
4. **Pendente — tratar `InputMismatchException` nas opções de menu** (`Menu.java:21`, `ProdutoMenu.java:35`), exibindo mensagem clara e limpando o buffer do `Scanner`. Preço, categoria, UUID, ID inexistente e opção inválida já são tratados.

### Concluído em 2026-11-22 (itens antes priorizados)
- Busca por ID de ponta a ponta: serviço devolve `Optional`, menu desembrulha e imprime o produto.
- `NumberFormatException` no preço, `Enum.valueOf` na categoria e `UUID.fromString` no ID tratados com repetição da pergunta.
- ID inexistente exibe mensagem amigável no menu (decisão registrada: sem exceção).
- `break` nos `switch` e opção `0 - Sair` explícita no menu principal.
- Rótulos do menu corrigidos (`2 - Buscar Produto`, `3 - Listar Produtos`).

### Concluído em 2026-11-28
- CRUD completo pelo terminal: listar, atualizar e excluir somados a cadastro e busca.
- `atualizarDados` no domínio reaproveita as validações do construtor, preservando `id` e `quantidade`.
- Listagem passou a imprimir os produtos e a avisar quando a lista está vazia.
- Atualização/exclusão capturam `ProductNotFoundException`; `case 0` evita mensagem de opção inválida ao voltar.
- Todos os fluxos e principais erros verificados manualmente (registro na seção 6).

### Prioridade 2 — robustez e consistência
5. **Concluído — uniformizar pacotes:** decisão de manter `infra.repositories`; planejamento e documentação alinhados.
6. **Concluído — atualização preservando identidade:** `Produto.atualizarDados(...)` reaproveita as validações do construtor sem setters públicos.
7. **Pendente — listagem determinística:** ordenar `buscarTodos()` (por nome ou ID) ou trocar `HashMap` por estrutura ordenada, para saída estável no terminal e nos testes.
8. **Pendente — política de valores:** alinhar o domínio (`preco == 0` aceito) com o menu (`> 0`) e validar descrição em branco, não apenas `null`.
9. **Concluído — testes de aceite manuais:** roteiro dos cinco fluxos do CRUD registrado neste checklist e no README.

---

## 6) Comandos úteis / evidências

```bash
cd /home/sales/vhost/MiniLoja

mvn -q compile                      # exit 0 (executado em 2026-11-28)
mvn -q -DskipTests compile          # exit 0 (executado em 2026-11-20 e 2026-11-22)
java -cp target/classes Main        # CRUD completo OK (exit 0 em 2026-11-28)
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

**Roteiro manual executado em 2026-11-28 (CRUD completo):**
```
1            # Produtos (menu principal)
1            # Cadastrar Produto
Teclado
100
descricao
ELETRONICO
<copiar o UUID exibido em "Produto{ID: ...}">
3            # Listar Produtos (imprime o produto e seu UUID)
4            # Atualizar Produto
<colar o UUID copiado>
Mouse
50
nova descricao
ELETRONICO
2            # Buscar Produto
<colar o UUID copiado>               # imprime "Mouse" com o mesmo ID
5            # Excluir Produto
<colar o UUID copiado>               # "Produto excluído com sucesso!"
3            # Listar Produtos -> "Nenhum produto cadastrado."
0            # Voltar (sem "Opção inválida!")
0            # Sair
```

**Falhas reproduzidas e tratadas:**
- preço vazio (Enter) ou `ABC` → antes `java.lang.NumberFormatException`, agora mensagem e nova tentativa (`ProdutoMenu.java:82-105`, `:191-214`);
- categoria inválida → antes `IllegalArgumentException`, agora mensagem e nova tentativa (`ProdutoMenu.java:128-139`, `:237-248`);
- UUID inválido → antes `IllegalArgumentException`, agora mensagem e nova tentativa em `lerId()` (`ProdutoMenu.java:153-164`);
- ID inexistente na busca → antes `Optional.empty` era descartado, agora “Produto não encontrado.” (`ProdutoMenu.java:166-172`);
- ID inexistente na atualização/exclusão → antes encerrava com stack trace, agora `catch (ProductNotFoundException)` exibe mensagem (`ProdutoMenu.java:251-256`, `:273-278`);
- listagem vazia → antes não imprimia nada, agora “Nenhum produto cadastrado.” (`ProdutoMenu.java:259-267`);
- opção `0` no menu de produtos → antes caía no `default` e exibia “Opção inválida”, agora `case 0` encerra (`ProdutoMenu.java:56-58`);
- lambda com variáveis reatribuídas na atualização → erro de compilação “must be final or effectively final”, corrigido chamando o service diretamente (`ProdutoMenu.java:250-256`);
- opção `abc` no menu principal → ainda lança `java.util.InputMismatchException` (`Menu.java:21`) — pendência registrada.

**Observação sobre build obsoleto:** durante a investigação de 2026-11-22, o `.class` em `target/classes` estava defasado em relação ao `.java` e mantinha o comportamento antigo (`areturn` no método de busca e retorno descartado pelo chamador). Sempre recompilar com `mvn -q -DskipTests compile` antes de validar a execução.
