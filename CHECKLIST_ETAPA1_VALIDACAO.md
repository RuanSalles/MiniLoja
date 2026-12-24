# CHECKLIST — Validação Etapa 1 (MiniLoja)

**Fonte de referência:** `Planejamento-MiniLoja-Java.md` → “4. Roadmap por etapas → Etapa 1 — CRUD de produtos e repositório em memória”.  
**Data da validação/atualização:** 2026-11-20; **última revisão:** 2026-12-24 (ambiente local).  
**Branch observado:** `feat/implementando-roteamento-mvc` (a partir de `main`; PR #3 `feat/implementacao-jsp` mesclado em `734f0b1`, PR #5 mesclado em `d4f6a06`; alterações de roteamento MVC/JSON na working tree em 2026-12-24).  
**Commits de origem da implementação:** `894f24f iniciada implementação`, `142adfd documentacao`, `bf76deb implementação JSP`, `af64bce implementação do crud com servlet produtos`.  
**Critério de conclusão do plano:** “o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”.  
**Resultado da aderência (revisada em 2026-12-24):** **CONCLUÍDO NO CRITÉRIO DA ETAPA (≈98% no checklist detalhado, inalterado)** — CRUD completo pelo terminal, validações reutilizadas no domínio, erros de negócio tratados e inversão de dependência concluída (`ProdutoService` depende apenas da interface `ProdutoRepository`, agora em `application.services`). A camada **Web (JSP + Servlets)** cobre **cadastro, listagem, consulta para edição, atualização e exclusão**, e a evolução **MVC/JSON (`/app/*`)** adicionou Front Controller, Router, controller, DTO/mapper e primeiro teste JUnit 5. Resta como subitem parcial da Etapa 1 o tratamento de `InputMismatchException` nas opções numéricas dos menus; a Etapa 9 foi iniciada com JUnit no `pom.xml` (sem executor JUnit 5 configurado no Surefire).  
**Checklist da etapa anterior:** `CHECKLIST_ETAPA0_VALIDACAO.md` (100%).

---

## 1) Estado observado — o que foi montado até agora

### Estrutura/camadas (observado)
- [x] `domain.entities.Produto` (`src/main/java/domain/entities/Produto.java`)
- [x] `domain.enums.ProdutoCategoria` (`src/main/java/domain/enums/ProdutoCategoria.java`)
- [x] `domain.exceptions.*` (`ProductDomainException`, `InvalidProductArgumentException`, `InvalidProductQuantityException`, `ProductValueArgumentException`, `ProductNotFoundException`)
- [x] `infra.repositories.ProdutoRepository` — contrato (`ProdutoRepository.java:9`)
- [x] `infra.repositories.ProdutoRepositoryInMemory` — implementação com `Map<UUID, Produto>` (`ProdutoRepositoryInMemory.java:8-9`)
- [x] `application.services.ProdutoService` — serviço de aplicação desacoplado pela interface `ProdutoRepository` (`ProdutoService.java:17-28`), movido de `application` para `application.services` em 2026-12-24
- [x] `presentation.Menu` — menu principal (`Menu.java:5`)
- [x] `presentation.ProdutoMenu` — menu de produtos (`ProdutoMenu.java:13`)
- [x] `Main` — composição das dependências na raiz (`Main.java:10-20`), com imports atualizados e limpos em 2026-12-24
- [x] `pom.xml` Java 21 (Maven), evoluído em 2026-12-12 na branch `feat/implementacao-jsp` para `<packaging>war</packaging>` com `jakarta.servlet-api:6.0.0` (`provided`) e profile `deploy-tomcat`; em 2026-12-24 acrescentou `jackson-databind:2.20.1`, `junit:4.13.2` e `junit-jupiter:5.12.2` (`test`)
- [x] Camada Web concluída nesta evolução (2026-12-12): `web.xml` (Jakarta EE 6.0), `index.jsp` (Bootstrap 5.3.9 CDN + `ProdutoCategoria` + ambiente + **card de Produtos com link para `/produtos`**), `produtos.jsp`, `editar-produto.jsp` e `ProdutoServlet.java` (`@WebServlet("/produtos")`) com cadastro, listagem, edição, atualização e exclusão
- [x] Evolução MVC/JSON (2026-12-24, `feat/implementando-roteamento-mvc`): `framework.core.FrontController` (`/app/*`), `Request`, `Response`, `framework.core.routing.*`, `controller.ProdutoController`, `application.dto.response.ProdutoResponse`, `application.mappers.ProdutoMapper` e `Produto.reconstituir(...)`; comentários de contexto acima das alterações em todos os arquivos Java afetados

#### Cobertura funcional da camada Web (2026-12-12)
- [x] **Navegação:** o card **Produtos** do `index.jsp` aponta para `<contexto>/produtos`; o brand/navbar das telas retorna para `<contexto>/`
- [x] **Cadastro:** `POST /produtos` → `ProdutoService.cadastrarProduto(...)` → `sendRedirect` para `/produtos?sucesso` (mensagem exibida no JSP)
- [x] **Listagem:** `GET /produtos` → `request.setAttribute("produtos", ...)` + `categorias` → `forward` para `produtos.jsp`
- [x] **Consulta para edição:** `GET /produtos?acao=editar&id=<UUID>` → valida UUID (`400`), busca produto (`404` se ausente) → `forward` para `editar-produto.jsp`
- [x] **Atualização:** `POST /produtos` com `acao=atualizar` → `ProdutoService.atualizarProduto(...)` → `sendRedirect` para `/produtos?sucesso`
- [x] **Tratamento de erros:** `doPost` captura `RuntimeException`, define o atributo `erro` e reencaminha para o JSP (mensagem no topo da página)
- [x] **Exclusão:** `POST /produtos` com `acao=excluir` → `ProdutoService.excluirProduto(...)` → `sendRedirect` para `/produtos?sucesso=exclusao`; botão "Excluir" no `produtos.jsp` com confirmação (`confirm`) e mensagem de sucesso
- [~] **Falha de atualização:** o `catch` de `doPost` reexecuta `doGet` sem `acao` (nova listagem), retornando à listagem em vez de permanecer no formulário de edição

#### Cobertura funcional do roteamento MVC/JSON (2026-12-24)
- [x] **Front Controller:** `FrontController` (`@WebServlet("/app/*")`, `loadOnStartup = 1`) compõe `ProdutoRepositoryInMemory → ProdutoService → ProdutoMapper → ProdutoController` em `init()` e registra as rotas, substituindo o retorno `501`
- [x] **Roteamento:** `Router.get/post/put/delete`, `Route`, `RouteMatch` e `RouteHandler` (`@FunctionalInterface`) casam método HTTP + segmentos de `pathInfo` e extraem `{id}`; `FrontController` injeta os parâmetros como atributos e devolve `404` quando não há casamento
- [x] **Fachadas:** `Request` (`route`, `query`, `input`, `method`, `path`, `header`) e `Response` (`status`, `send`, `redirect`, `json(String)`, `json(Object)` com Jackson e constantes de status)
- [x] **Endpoints:** `GET /app/produtos` (`200`, lista em JSON), `GET /app/produtos/{id}` (`200`/`400` UUID inválido/`404` não encontrado) e `POST /app/produtos` (`201`, usa `request.input("nome")`)
- [x] **DTO/Mapper e domínio:** `ProdutoResponse` (record) + `ProdutoMapper` isolam a serialização da entidade; `Produto.reconstituir(...)` preserva `id`/`quantidade` e é coberto por `ProdutoTest`
- [~] **Limitações da nova camada:** `store` usa preço/categoria/descrição fixos para teste de serialização; `Router` e `FrontController` mantêm `System.out.println` de diagnóstico; não há rotas PUT/DELETE nem tratamento centralizado de exceções; o repositório do `FrontController` é independente do `ProdutoServlet`

### Contrato e repositório (Etapa 1)
- [x] Contrato `ProdutoRepository` com `salvar`, `buscarPorId`, `buscarTodos`, `atualizar`, `excluir` (`ProdutoRepository.java:10-14`)
- [x] `salvar` implementado com `Map.put(...)` (`ProdutoRepositoryInMemory.java:11-14`)
- [x] `buscarPorId` implementado com `Optional.ofNullable(...)` (`ProdutoRepositoryInMemory.java:16-19`)
- [x] `listar todos` implementado como `buscarTodos()` devolvendo cópia (`new ArrayList<>(...)`) (`ProdutoRepositoryInMemory.java:21-24`)
- [x] `atualizar` implementado no repositório, com verificação de existência (`ProdutoRepositoryInMemory.java:26-32`)
- [x] `remover` implementado no repositório como `excluir(...)`, com verificação de existência (`ProdutoRepositoryInMemory.java:34-40`)
- [x] Identificador `UUID` gerado na entidade (delegação ao construtor privado em `Produto.java:20-34`, exposto por `getId()` em `:116`) e usado como chave do mapa; `reconstituir(...)` (`:61-66`) permite preservar id/quantidade

### Serviço e terminal (Etapa 1)
- [x] `ProdutoService` (em `application.services` desde 2026-12-24) com o CRUD completo: `cadastrarProduto(...)` (`:31-48`), `buscarProduto(UUID)` → `Optional<Produto>` (`:51-53`), `listarProdutos()` (`:56-58`), `atualizarProduto(...)` (`:61-85`) e `excluirProduto(UUID)` (`:88-96`)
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
- [~] Primeiro teste automatizado adicionado em 2026-12-24 (`src/test/java/domain/entities/ProdutoTest.java`, JUnit 5: `reconstituir` preserva `id`/`quantidade`); o Surefire padrão do Maven ainda não executa JUnit 5 (`mvn test` reporta `Tests run: 0`), então a validação dos fluxos ainda é manual

### Validações e tratamento de erros
- [x] Validações extraídas em `Produto` (`validarNome`, `validarPreco`, `validarCategoria`, `validarDescricao` — `:72-94`) e reutilizadas pelo construtor privado (`:38-57`, também usado por `reconstituir` e pelo construtor público) e por `atualizarDados` (`:144-154`), com `trim()` no nome
- [x] Estoque não negativo protegido na entidade (`Produto.java:120-142`) — herdado da Etapa 0; `id` e `quantidade` preservados na atualização e na reconstituição
- [x] Nome, descrição, preço e categoria revalidados no cadastro **e** na atualização, com repetição da pergunta e mensagem amigável (`ProdutoMenu.java:68-151`, `:174-257`)
- [x] `NumberFormatException` no preço tratada: linha vazia, texto não numérico e valores `<= 0` não encerram a aplicação (`ProdutoMenu.java:82-105`, `:191-214`)
- [x] Categoria inválida (`IllegalArgumentException` de `Enum.valueOf`) tratada no menu (`ProdutoMenu.java:128-139`, `:237-248`)
- [x] `UUID.fromString` protegido por laço de repetição em `lerId()`; IDs inválidos não geram stack trace (`ProdutoMenu.java:153-164`)
- [x] ID inexistente tratado na busca com “Produto não encontrado.” via `Optional.ifPresentOrElse` (`ProdutoMenu.java:166-172`) e na atualização/exclusão por `catch (ProductNotFoundException)` (`ProdutoMenu.java:251-256`, `:273-278`)
- [x] Exceção de domínio específica criada: `ProductNotFoundException extends ProductDomainException`, usada em `atualizar`/`excluir` do repositório (`ProdutoRepositoryInMemory.java:26-40`) e no serviço (`ProdutoService.java:67`, `:94`)
- [x] Opção `0` do menu de produtos sai sem exibir “Opção inválida”; opções desconhecidas exibem mensagem (`ProdutoMenu.java:56-61`)
- [~] `InputMismatchException` em opções não numéricas de `Menu`/`ProdutoMenu` ainda não tratada (`Menu.java:21`, `ProdutoMenu.java:35`)
- [x] `ProdutoService` passou a depender apenas da interface `ProdutoRepository`, com campo `private final` e `Objects.requireNonNull` no construtor (`ProdutoService.java:20`, `:23-28`, concluído em 2026-12-12; pacote atualizado para `application.services` em 2026-12-24)
- [x] Nova camada MVC/JSON trata UUID inválido (`400`) e produto inexistente (`404`) em `ProdutoController.show` (`:50-82`), sem duplicar validações do domínio

### Build/execução
- [x] `mvn -q -DskipTests compile` executado na raiz com sucesso (exit 0) em 2026-11-20 e 2026-11-22; `mvn -q compile` em 2026-11-28; `mvn -q clean verify` com sucesso (exit 0) em 2026-12-12
- [x] `mvn -q clean test` executado em 2026-12-24 com sucesso (exit 0), compilando os novos pacotes `framework.core`, `framework.core.routing`, `application.dto.response`, `application.mappers` e `ProdutoTest`; Surefire padrão reportou `Tests run: 0` (JUnit 5 ainda não executado)
- [x] `mvn -q clean package -DskipTests` executado em 2026-12-12 com sucesso (exit 0), gerando `target/miniloja.war` (≈23 KB) contendo `index.jsp`, `produtos.jsp`, `editar-produto.jsp`, `WEB-INF/web.xml` e `WEB-INF/classes/controller/ProdutoServlet.class`
- [x] Deploy Web (`mvn -q package -Pdeploy-tomcat` no `tomcat10.service` do WSL) validado em 2026-12-12 com `HTTP/1.1 200` em `http://localhost:8080/miniloja/` (`index.jsp` + `ProdutoCategoria`); os fluxos de `produtos.jsp`/`editar-produto.jsp` são servidos pelo `ProdutoServlet` (build do `war` validado em 2026-12-12)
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
| 5 | Implementar listar todos | [x] | `ProdutoRepositoryInMemory.java:21-24` e `ProdutoService.java:56-58`; menu imprime a lista em `ProdutoMenu.java:259-267`; novo endpoint `GET /app/produtos` em `ProdutoController.index`. Observação: `HashMap` não garante ordem. |
| 6 | Implementar atualizar | [x] | Repositório (`:26-32`), serviço (`ProdutoService.java:61-85`) e menu (`ProdutoMenu.java:174-257`), com `Produto.atualizarDados` (`:144-154`). |
| 7 | Implementar remover | [x] | `excluir` no repositório (`:34-40`), `excluirProduto(UUID)` no serviço (`ProdutoService.java:88-96`) e opção `5` no menu (`:269-279`). |
| 8 | Criar `ProdutoService` | [x] | CRUD completo (`ProdutoService.java:31-96`) e dependência invertida para a interface `ProdutoRepository` (`:20-28`, com `private final` e `Objects.requireNonNull` em 2026-12-12; pacote `application.services` desde 2026-12-24). Critério “as regras não dependem da implementação em memória” atendido. |
| 9 | Implementar validações de cadastro e atualização | [x] | Validadores privados em `Produto` (`:72-94`) reutilizados no construtor e em `atualizarDados` (e em `reconstituir`); revalidação no menu nos dois fluxos. |
| 10 | Criar menu de produtos | [x] | Opções `1` a `5` funcionais (`ProdutoMenu.java:38-55`, `:68-279`); opção `0` sai sem cair no `default`. |
| 11 | Tratar identificadores inexistentes e entradas inválidas | [~] | Preço, categoria, UUID, ID inexistente e opção inválida tratados (também `400`/`404` no `ProdutoController.show`); falta `InputMismatchException` nas opções de menu. |
| 12 | Testar manualmente todos os fluxos | [x] | Build OK em 2026-11-28, `mvn clean verify` OK em 2026-12-12 e `mvn clean test` OK em 2026-12-24; CRUD completo, listagem vazia, ID inexistente, UUID inválido e opção `0` verificados; primeiro teste JUnit 5 escrito (sem execução pelo Surefire padrão). |

**Critério de conclusão da Etapa 1:**
- CRUD funciona pelo terminal: **SIM** — cadastrar, buscar, listar, atualizar e excluir operacionais em 2026-11-28.
- Regras não dependem da implementação em memória: **SIM** — concluído em 2026-12-12; `ProdutoService` recebe e armazena apenas a interface `ProdutoRepository`.
- Projeto compila e executa: **SIM** — `mvn compile` e simulação do CRUD OK em 2026-11-28; `mvn clean verify` e deploy no Tomcat 10 OK em 2026-12-12; `mvn clean test` (compilação com os novos pacotes MVC/JSON) OK em 2026-12-24.

---

## 3) Aderência às regras de organização do planejamento

| Regra (seção 3 do planejamento) | Aderência | Observação |
|---|---|---|
| Entidades não leem dados do terminal | [x] | `Produto` não usa `Scanner`. |
| Serviços não dependem de `Scanner`/interface | [x] | `ProdutoService` não recebe `Scanner`. |
| Menus coletam dados e chamam serviços | [x] | Cadastro, busca, listagem, atualização e exclusão chamam `ProdutoService`; a apresentação imprime os dados recebidos. |
| Regras de negócio no domínio ou serviços | [x] | Validações comuns em `Produto`; “produto não encontrado” usa `ProductNotFoundException` no repositório e no serviço, com mensagens amigáveis no menu. |
| Evitar classes/interfaces sem responsabilidade clara | [x] | Contrato, implementação, serviço, menus, `ProdutoServlet` (JSP), `FrontController`/`Router`/`Request`/`Response` (framework MVC) e `ProdutoController` (JSON) têm papéis distintos; DTO/mapper e JSPs cuidam apenas da saída. |
| Evitar dependências desnecessárias | [x] | `ProdutoService` depende apenas de `ProdutoRepository` desde 2026-12-12 (`Main` compõe `ProdutoRepositoryInMemory` na raiz; imports não usados removidos em 2026-12-24). `ProdutoController` depende de `ProdutoService` + `ProdutoMapper` + fachadas `Request`/`Response`, sem conhecer `HttpServletRequest`. |
| Manter aplicação executável ao final da etapa | [x] | Compila e executa; os cinco fluxos do CRUD concluem com sucesso, o pacote WAR sobe no Tomcat 10 em 2026-12-12 e `mvn clean test` compila os novos pacotes em 2026-12-24. |

**Aderência arquitetural geral:** **atendida.** O fluxo presentation → application → domain → infra está completo para o CRUD e para a nova via MVC/JSON (`FrontController`/`Router` → `controller` → `application` → `domain` → `infra`), com validações centralizadas no domínio, tratamento de erro na apresentação e inversão de dependência concluída (`ProdutoService` → `ProdutoRepository`), atendendo integralmente ao critério da Etapa 1.

**Observação de nomenclatura (decidida em 2026-11-28):** manter `infra/repositories`, pacote já adotado pelo código; o planejamento foi ajustado para refletir essa decisão. Não há ganho em renomear pacotes agora.

---

## 4) Porcentagem do planejamento realizado (escopo: Etapa 1)

**Método:** 12 itens do checklist da Etapa 1. `1.0` concluído, `0.75` parcialmente evoluído, `0.5` parcial, `0.0` pendente/não verificado. A escala foi refinada em 2026-11-22 e atualizada em 2026-11-28 com a conclusão do CRUD.

| Item (resumo) | Status 2026-11-20 | Status 2026-11-22 | Status 2026-11-28 | Status 2026-12-12 | Peso |
|---|---:|---:|---:|---:|---:|
| Contrato `ProdutoRepository` | 1.0 | 1.0 | 1.0 | 1.0 | 1 |
| Implementação em memória | 1.0 | 1.0 | 1.0 | 1.0 | 1 |
| Salvar | 1.0 | 1.0 | 1.0 | 1.0 | 1 |
| Buscar por ID | 1.0 | 1.0 | 1.0 | 1.0 | 1 |
| Listar todos | 1.0 | 1.0 | 1.0 | 1.0 | 1 |
| Atualizar (repositório → serviço → menu) | 0.5 | 0.5 | 1.0 | 1.0 | 1 |
| Remover (repositório → serviço → menu) | 0.5 | 0.5 | 1.0 | 1.0 | 1 |
| `ProdutoService` (CRUD completo; dependência pela interface) | 0.5 | 0.5 | 0.75 | 1.0 | 1 |
| Validações de cadastro/atualização | 0.5 | 0.5 | 1.0 | 1.0 | 1 |
| Menu de produtos (opções 1 a 5) | 0.5 | 0.5 | 1.0 | 1.0 | 1 |
| IDs inexistentes/entradas inválidas | 0.5 | 0.75 | 0.75 | 0.75 | 1 |
| Testes manuais de todos os fluxos | 0.5 | 0.75 | 1.0 | 1.0 | 1 |

**Total em 2026-11-20:** 8,5 / 12 = ~71%.  
**Total em 2026-11-22:** 9,0 / 12 = ~75%.  
**Total em 2026-11-28:** 11,5 / 12 = ≈96% (Etapa 1).  
**Total em 2026-12-12:** 11,75 / 12 = **≈98%** (Etapa 1 — **critério de conclusão integralmente atendido**).  
**Total revisado em 2026-12-24:** 11,75 / 12 = **≈98%** (sem alteração do percentual; a evolução MVC/JSON e o primeiro teste JUnit não alteram os 12 itens do escopo original da Etapa 1).

**Leitura:** com a inversão de dependência em `ProdutoService` (`ProdutoRepository`), o critério da Etapa 1 (“o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”) foi **100% atendido**. O único subitem parcial restante é o tratamento de `InputMismatchException` nas opções numéricas de menu (`Menu.java:21`, `ProdutoMenu.java:35`). A aderência da Etapa 0 segue **100%** (`CHECKLIST_ETAPA0_VALIDACAO.md`, com `Produto.reconstituir(...)` preservando as validações e a identidade).

---

## 5) Melhorias recomendadas (priorizadas)

### Prioridade 1 — critério da Etapa 1 e acabamento
1. **Concluído em 2026-12-12 — inverter a dependência do serviço:** `ProdutoService` passou a receber e armazenar apenas a interface `ProdutoRepository` em campo `private final`, validado com `Objects.requireNonNull` no construtor (`ProdutoService.java:14-21`). Critério “as regras não dependem da implementação em memória” atendido.
2. **Concluído em 2026-11-28 — `ProdutoService` completo:** `listarProdutos()`, `atualizarProduto(...)` e `excluirProduto(UUID)` adicionados; `ProductNotFoundException` centralizada no serviço.
3. **Concluído em 2026-11-28 — `ProdutoMenu` completo:** `cases 3`, `4` e `5` implementados; a listagem já exibe o `UUID` no `toString()` do produto, permitindo informar o identificador na atualização e na exclusão.
4. **Pendente — tratar `InputMismatchException` nas opções de menu** (`Menu.java:21`, `ProdutoMenu.java:35`), exibindo mensagem clara e limpando o buffer do `Scanner`. Preço, categoria, UUID, ID inexistente e opção inválida já são tratados.

### Evolução adicional consolidada em 2026-12-12 (`feat/implementacao-jsp` → `main`)
- Ambiente Web no `pom.xml` (`war`, `jakarta.servlet-api:6.0.0` `provided`, `finalName` `miniloja` e profile `deploy-tomcat` para `/var/lib/tomcat10/webapps`), com `web.xml` (Jakarta EE 6.0) e `index.jsp` com Bootstrap 5.3.9 CDN integrando `ProdutoCategoria` do domínio.
- **`ProdutoServlet` completo** (`@WebServlet("/produtos")`): cadastro, listagem, consulta para edição (com validação de UUID e produto inexistente), atualização e exclusão; sucesso via `?sucesso=cadastro|atualizacao|exclusao` e erros de negócio reencaminhados aos JSPs.
- **`produtos.jsp`** (formulário de cadastro + listagem com link de edição) e **`editar-produto.jsp`** (formulário de atualização preenchido) consumindo os atributos do servlet.
- **Pendências da Web:** manter o formulário de edição em caso de erro de atualização e rever a concorrência/estado em memória do repositório criado em `init()`.

### Evolução adicional consolidada em 2026-12-24 (`feat/implementando-roteamento-mvc`)
- **Concluído — roteamento MVC/JSON:** `FrontController` (`/app/*`), `Router`/`Route`/`RouteMatch`/`RouteHandler`, `Request`/`Response`, `ProdutoController`, `ProdutoResponse` (record) e `ProdutoMapper`, com `jackson-databind:2.20.1` no `pom.xml` e comentários de contexto acima das alterações nos arquivos Java.
- **Concluído — alinhamento de pacotes e domínio:** `ProdutoService` → `application.services`, `ProdutoMapper` → `application.mappers`, imports atualizados em `Main`/`ProdutoServlet`/`ProdutoMenu` e `Produto.reconstituir(...)` testado em `ProdutoTest` (JUnit 5).
- **Pendências da nova camada:** configurar Surefire para executar JUnit 5 (`mvn test` hoje reporta `Tests run: 0`), defender o corpo completo de `store` (preço/categoria/descrição ainda fixos), remover logs de `Router`/`FrontController`, implementar rotas de atualização/exclusão, tratar exceções de domínio de forma centralizada e decidir se `/app/*` e `/produtos` devem compartilhar repositório.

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
mvn -q clean test                   # exit 0 (executado em 2026-12-24; Tests run: 0 — Surefire padrão não executa JUnit 5)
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
