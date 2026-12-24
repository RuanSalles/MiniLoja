# Mini Loja

Projeto de uma **Mini Loja** construída em **Java puro**, iniciada como aplicação de **terminal (CLI)** com **menu interativo**, evoluída para **Web com JSP + Servlets (Jakarta EE)** no **Tomcat 10** e, na branch `feat/implementando-roteamento-mvc`, para um **roteamento MVC próprio com respostas JSON (`/app/*`)**. As três frentes coexistem e reutilizam o mesmo domínio e serviço de aplicação.

## Intuito do projeto

Construir uma Mini Loja com módulos de:
- **Cadastro** (ex.: produtos)
- **Estoque**
- **Vendas (carrinho de compra)**
- Posteriormente **recibo de venda** e validação de transações

Iniciado no terminal e evoluído para Web com JSP + Servlets, com foco em aprendizado prático. Como desenvolvedor **pleno em PHP**, este projeto também serve para **migrar para a stack Java**, fazendo paralelos entre estruturas e hábitos das duas linguagens.

## Stack e restrições (resumo)

- **Java puro**, sem Spring/Hibernate/Lombok/frameworks no início
- **Terminal/CLI** com menus + **camada Web** com **JSP + Servlets** (`jakarta.servlet`) + **Front Controller/Router próprio** com JSON
- **Java 21** e **Maven** (`packaging` `war` para a Web)
- **Tomcat 10** (Jakarta EE 6.0) para executar a aplicação Web
- **Jackson (`jackson-databind`)** para serialização JSON e **JUnit 5** para testes automatizados
- Valores monetários com `BigDecimal` e identificadores com `UUID`
- Evolução incremental conforme planejamento do repositório

## Decisão técnica (Etapa 0 / planejamento)

Por decisão técnica e aderência às orientações do planejamento, **classes adicionais criadas anteriormente foram removidas por hora** (incluindo hierarquia/fábricas/seletores associados ao padrão **Factory Method**). A modelagem atual segue com a classe **`Produto` concreta** e a categoria representada por **`enum`** (`ProdutoCategoria`), até surgirem diferenças reais de atributos/comportamento que justifiquem outra estrutura.

- A implementação anterior baseada em **Factory Method foi revisada** e, por não agregar valor ao cenário atual, foi **removida**, mantendo o foco na modelagem simples definida no planejamento.
- **Não será criada nova branch** nesta etapa (conforme alinhado), seguindo o fluxo atual do repositório.

## O que aprendi na Etapa 0 (paralelo PHP → Java)

- Em **PHP**, é comum validar a ausência/“vazio” de variáveis com verificações como **`!$var`** (dependendo do contexto, checando falsy/nulidade de forma implícita). Em **Java**, a validação é mais explícita e tipada: por exemplo, uso de **`Objects.requireNonNull(...)`** para **não aceitar valores nulos** e falhar cedo com uma mensagem clara.
- Também trabalhei a ideia de **normalizar entrada**: ao receber texto, aplicar **`trim()`** e rejeitar conteúdo em branco (ex.: nome vazio após remover espaços), em vez de confiar em checagens frouxas.
- Em conjunto com validações de domínio (tamanho/regra de negócio), isso aproxima o hábito de “garantir estado válido no momento da criação/entrada”, fazendo um paralelo direto com as guard clauses que já uso em PHP, mas agora com APIs e semântica do Java (`null` explícito, exceções de domínio, tipos).

## Estado atual — Etapa 1 concluída no critério + Web (JSP) + roteamento MVC/JSON

A Etapa 1 do planejamento (CRUD de produtos com repositório em memória) está **concluída no critério**: **cadastro, consulta por ID, listagem, atualização e exclusão funcionam pelo terminal**, a estrutura em camadas está montada e `ProdutoService` (agora em `application.services`, alinhado ao planejamento) depende apenas da interface `ProdutoRepository` (inversão de dependência concluída em 2026-12-12).

Em 2026-12-12 o projeto ganhou uma **camada Web com JSP + Servlets**, acessível em `http://localhost:8080/miniloja/`, cobrindo **cadastro, listagem, consulta para edição, atualização e exclusão** de produtos. Em 2026-12-24, na branch `feat/implementando-roteamento-mvc`, foi acrescentado um **Front Controller + Router** sob `/app/*`, com **controller, DTO, mapper e serialização JSON**, mantendo o fluxo `controller → application → domain → infra` sem duplicar regras de negócio.

**Aderência ao planejamento:** Etapa 0 **100%**; Etapa 1 **≈98%** (era ~96% em 2026-11-28, ~75% em 2026-11-22 e ~71% em 2026-11-20); o único subitem parcial da Etapa 1 é o tratamento de `InputMismatchException` nas opções numéricas dos menus de terminal. A Web JSP e o roteamento MVC/JSON são evoluções adicionais; a Etapa 9 teve início com a inclusão de JUnit e do primeiro teste de domínio (ainda sem executor configurado no `mvn test`). Detalhamento em `CHECKLIST_ETAPA1_VALIDACAO.md` e `Planejamento-MiniLoja-Java.md`.

### O que já foi implementado

| Camada | Arquivo | Situação |
|---|---|---|
| Domínio | `src/main/java/domain/entities/Produto.java` | Entidade concreta, `UUID`, `BigDecimal`, validações reutilizadas, `atualizarDados(...)` (preserva `id`/`quantidade`) e `reconstituir(...)` (recria entidade preservando identidade/estoque) |
| Domínio | `src/main/java/domain/enums/ProdutoCategoria.java` | `enum` com `ELETRONICO`, `FERRAMENTA`, `VESTUARIO` |
| Domínio | `src/main/java/domain/exceptions/` | Exceções de domínio para argumentos, quantidade, valor e produto não encontrado |
| Infraestrutura | `src/main/java/infra/repositories/ProdutoRepository.java` | Contrato com `salvar`, `buscarPorId`, `buscarTodos`, `atualizar`, `excluir` |
| Infraestrutura | `src/main/java/infra/repositories/ProdutoRepositoryInMemory.java` | Implementação com `Map<UUID, Produto>`: salvar, buscar, listar, atualizar e excluir |
| Aplicação | `src/main/java/application/services/ProdutoService.java` | CRUD completo: `cadastrarProduto`, `buscarProduto` (`Optional`), `listarProdutos`, `atualizarProduto` e `excluirProduto`; movido de `application` para `application.services` |
| Aplicação | `src/main/java/application/dto/response/ProdutoResponse.java` | `record` DTO de saída para serialização JSON sem expor a entidade |
| Aplicação | `src/main/java/application/mappers/ProdutoMapper.java` | Converte `Produto` em `ProdutoResponse` (movido de `application.dto.mappers`) |
| Apresentação | `src/main/java/presentation/Menu.java` | Menu principal com `1 - Produtos` e `0 - Sair`; `break` no `switch` |
| Apresentação | `src/main/java/presentation/ProdutoMenu.java` | Opções `1` a `5` funcionais; `lerId()` reutilizada; erros de cadastro, atualização, exclusão e opção inválida tratados |
| Domínio | `src/main/java/domain/exceptions/ProductNotFoundException.java` | Exceção de domínio usada no repositório e no serviço, capturada no menu |
| Entrada | `src/main/java/Main.java` | Monta repositório → serviço → menus → execução |
| Web (JSP) | `src/main/java/controller/ProdutoServlet.java` | `@WebServlet("/produtos")`: cadastro (`POST`), listagem (`GET`), edição (`GET ?acao=editar`), atualização (`POST acao=atualizar`) e exclusão; erros de negócio reencaminhados ao JSP |
| Web (JSP) | `src/main/webapp/index.jsp` | Painel inicial com Bootstrap 5, categorias carregadas de `ProdutoCategoria`, dados do ambiente e card de **Produtos** que leva a `/produtos` |
| Web (JSP) | `src/main/webapp/produtos.jsp` | Formulário de cadastro + listagem com ações de edição e exclusão (exclusão via `POST` com confirmação) |
| Web (JSP) | `src/main/webapp/editar-produto.jsp` | Formulário de atualização preenchido com os dados do produto selecionado |
| MVC/JSON | `src/main/java/framework/core/FrontController.java` | `@WebServlet("/app/*")`: compõe dependências em `init()`, registra rotas e despacha para o handler; `404` quando não há casamento |
| MVC/JSON | `src/main/java/framework/core/Request.java`, `Response.java` | Fachadas sobre servlet: parâmetros de rota/query/input e resposta `json(...)` via Jackson + constantes de status HTTP |
| MVC/JSON | `src/main/java/framework/core/routing/` | `Router`, `Route`, `RouteMatch`, `RouteHandler`: registro por verbo HTTP, casamento por segmentos e captura de `{parâmetros}` |
| MVC/JSON | `src/main/java/controller/ProdutoController.java` | `index` (`GET`), `show` (`GET /{id}`) e `store` (`POST`) retornando JSON com DTO/status adequados |
| Testes | `src/test/java/domain/entities/ProdutoTest.java` | Teste JUnit 5 de `Produto.reconstituir(...)` preservando `id`/`quantidade` (execução via `mvn test` ainda depende de configurar o Surefire para JUnit 5) |
| Build/Web | `pom.xml` + `src/main/webapp/WEB-INF/web.xml` | `packaging` `war`, `jakarta.servlet-api:6.0.0` (`provided`), `jackson-databind:2.20.1`, `junit`/`junit-jupiter` (`test`), `finalName` `miniloja` e profile `deploy-tomcat` para Tomcat 10 |

### O que ainda falta para concluir a Etapa 1

- Tratar `InputMismatchException` em opções não numéricas dos menus (preço, categoria, UUID, ID inexistente e opção inválida já são tratados).
- Decidir a listagem determinística (hoje `HashMap` não garante ordem) e alinhar a política de preço (`0` aceito no domínio, `> 0` no menu).
- Evitar que a falha de atualização caia na listagem em vez de permanecer no formulário de edição.
- Concluir a aderência total da Etapa 1 (tratar `InputMismatchException` nas opções não numéricas dos menus).
- Na evolução MVC/JSON: remover valores fixos de `store`, logs de diagnóstico no `Router`/`FrontController` e adicionar handlers de atualização/exclusão; configurar o Surefire para executar os testes JUnit 5 no `mvn test`.

## Evoluções e aprendizados — 2026-11-22

### Evoluções de hoje

- **Busca por ID completa:** `ProdutoService.buscarProduto(UUID)` devolve `Optional<Produto>` e `ProdutoMenu` imprime o produto encontrado (o mesmo objeto cadastrado).
- **Erros da busca tratados:** UUID inválido gera mensagem e repete a pergunta; ID inexistente exibe “Produto não encontrado.” sem stack trace.
- **Cadastro blindado:** nome e descrição não vazios, preço com `try/catch` e regra `> 0`, categoria validada com repetição da pergunta.
- **Navegação corrigida:** opção `0 - Sair` explícita, `break` nos `switch` (fim do *fall-through*) e rótulos `2 - Buscar Produto` / `3 - Listar Produtos` coerentes.
- **Domínio:** criada `ProductNotFoundException`, substituindo `IllegalArgumentException` genérica no repositório.
- **Documentação:** aderência da Etapa 1 passou de ~71% para ~75%, com evidências registradas no checklist e atualizações no planejamento.

### Aprendizados de hoje (paralelo PHP → Java)

- **`return` não encerra a aplicação:** ele devolve o valor a quem chamou. O menu retornava o `Optional` e o chamador descartava o retorno — por isso nada aparecia. O serviço deve devolver dados; quem imprime é a apresentação.
- **`Optional` é um container:** imprimir diretamente mostra `Optional[Produto{...}]`, não o produto. É preciso desembrulhar — usei `ifPresentOrElse`, equivalente em espírito ao `??` / tratamento de vazio do PHP, mas com dois caminhos explícitos.
- **`BigDecimal` é rigoroso:** `new BigDecimal("")` (Enter sem valor), `150,50` e textos como `ABC` lançam `NumberFormatException`. Validar `isBlank()` e converter dentro de `try/catch`, em vez de contar com coerção implícita como no PHP.
- **`switch` exige `break`:** sem ele, o cadastro caía na busca e o retorno ao menu principal exibia “Opção inválida!”. Mesma regra do PHP, reforçada na prática.
- **`Scanner` misturando `nextInt()` e `nextLine()`:** a leitura de opção deixa o `\n` pendente; a linha vazia seguinte chegou como preço e estourou `NumberFormatException`.
- **Java compila, PHP interpreta:** alterar o `.java` sem rodar `mvn compile` deixa o `.class` antigo em `target/classes`, mantendo o comportamento antigo na execução — sempre recompilar antes de validar.

## Evoluções e aprendizados — 2026-11-28

### Evoluções de hoje

- **CRUD completo pelo terminal:** opções `1` a `5` do `ProdutoMenu` operacionais, com `ProdutoService` expondo cadastro, busca, listagem, atualização e exclusão.
- **Atualização segura:** `Produto.atualizarDados(...)` reaproveita as validações do construtor, preserva `id` e `quantidade` e evita setters públicos.
- **Listagem visível:** o menu imprime os produtos (com `UUID`) e exibe “Nenhum produto cadastrado.” quando não há itens.
- **Erros tratados:** ID inexistente na atualização/exclusão exibe mensagem sem stack trace; `lerId()` reaproveita a repetição da pergunta para UUID inválido; opção `0` não cai no `default`.
- **Aderência atualizada:** Etapa 1 passou de ~75% para **≈96%**; Etapa 0 passou de ~91% para **100%**.

### Aprendizados de hoje (paralelo PHP → Java)

- **Lambda não captura variável reatribuída:** `nome`, `preco`, `descricao` e `categoria` eram atribuídos em laços e usados dentro de `ifPresentOrElse`; o compilador exige `final`/`effectively final`. Chamar o service diretamente eliminou o problema e a busca duplicada.
- **Método que só retorna não imprime:** `listarProdutos()` devolvia a lista e o chamador descartava o retorno — igual a função PHP que faz `return` sem `echo`. O menu passou a imprimir o resultado.
- **Exceção unchecked não capturada derruba o fluxo:** `ProductNotFoundException` é `RuntimeException`; sem `try/catch` no menu, um ID inexistente encerrava a aplicação com stack trace.
- **Validação duplicada diverge:** o menu aceitava só preço `> 0` enquanto o domínio aceitava `0`; centralizar os validadores em `Produto` evita regras conflitantes entre camadas.

## Evoluções e aprendizados — 2026-12-12 (camada Web com JSP)

### Evoluções de hoje

- **Projeto Web habilitado:** `pom.xml` passou a `war`, com `jakarta.servlet-api:6.0.0` (`provided`), `finalName` `miniloja` e profile `deploy-tomcat`; `web.xml` em Jakarta EE 6.0.
- **`index.jsp`:** painel inicial com Bootstrap 5, categorias lidas de `ProdutoCategoria`, dados do ambiente (servidor, versão do Java, contexto e data de renderização) e **card de Produtos com link para `/produtos`**, ligando o painel ao módulo JSP de produtos.
- **`ProdutoServlet` (`@WebServlet("/produtos")`):** cadastro (`POST`), listagem (`GET`), edição (`GET ?acao=editar&id=...`, com validação de UUID e produto inexistente), atualização (`POST acao=atualizar`) e exclusão (`POST acao=excluir`); sucesso via `sendRedirect` (`?sucesso=cadastro|atualizacao|exclusao`) e erros de negócio reencaminhados ao JSP via atributo `erro`.
- **`produtos.jsp` e `editar-produto.jsp`:** formulários e listagem usando apenas JSP (sem framework de view), consumindo os atributos definidos pelo servlet.
- **Arquitetura:** o fluxo continua `presentation → application → domain → infra`; o servlet atua como entrada Web e reaproveita `ProdutoService`, sem duplicar regras de negócio.
- **Inversão de dependência concluída:** `ProdutoService` depende apenas da interface `ProdutoRepository` (campo `private final` + `Objects.requireNonNull`), atendendo ao critério da Etapa 1.
- **Aderência atualizada:** Etapa 1 passou de ~96% para **≈98%**; a Web é uma evolução adicional com **cadastro, listagem, atualização e exclusão funcionais**.

### Aprendizados de hoje (paralelo PHP → Java)

- **Servlet ≈ Controller do MVC:** no PHP seria um controller que recebe a requisição e devolve a view; em Java, `doGet`/`doPost` decidem a ação, alimentam `request.setAttribute(...)` e fazem `forward` para o JSP.
- **`forward` vs `sendRedirect`:** `forward` mantém a requisição e os atributos (usado para renderizar os JSPs); `sendRedirect` inicia nova requisição, por isso o sucesso usa `?sucesso` para o JSP detectar a mensagem.
- **JSP é template, não regra:** os JSPs apenas leem atributos da requisição; as regras continuam no domínio/serviço, evitando o acoplamento típico de misturar lógica na view.
- **Estado em memória no servlet:** o repositório criado em `init()` é compartilhado entre requisições e perdido no redeploy; por isso a persistência/thread-safety continuam pendentes para etapas futuras.
- **Build `war`:** diferente do `java -cp target/classes Main`, a execução Web exige empacotar o `war` no `webapps` do Tomcat; o profile `deploy-tomcat` automatiza essa cópia.

## Evoluções e aprendizados — 2026-12-24 (roteamento MVC + API JSON)

Branch: `feat/implementando-roteamento-mvc`. Comentários de contexto foram colocados acima de cada bloco alterado/adicionado nos arquivos Java, documentando a motivação das mudanças.

### Evoluções de hoje

- **Novo ponto de entrada Web:** `FrontController` (`@WebServlet("/app/*")`, `loadOnStartup = 1`) substitui o placeholder que devolvia `501`, compondo no `init()` a cadeia `ProdutoRepositoryInMemory → ProdutoService → ProdutoMapper → ProdutoController` e registrando as rotas; as telas JSP em `/produtos` continuam funcionando.
- **Roteador próprio:** `Router` + `Route` + `RouteMatch` + `RouteHandler` (`@FunctionalInterface`) registram rotas por verbo HTTP (`get`, `post`, `put`, `delete`), casam método e segmentos do `pathInfo` e extraem parâmetros `{id}`, injetados como atributos da requisição pelo `FrontController`. Sem casamento, responde `404`.
- **Fachadas de requisição/resposta:** `Request` expõe `route`, `query`, `input`, `method`, `path` e `header`; `Response` expõe `status`, `send`, `redirect` e `json(...)` com `ObjectMapper` (Jackson) e constantes de status HTTP.
- **Controller + DTO + Mapper:** `ProdutoController` (`index`, `show`, `store`) devolve JSON de `ProdutoResponse` (record) via `ProdutoMapper`, sem anotações de serialização na entidade de domínio.
- **Reorganização de pacotes e domínio:** `ProdutoService` passou de `application` para `application.services` e `ProdutoMapper` de `application.dto.mappers` para `application.mappers` (alinhados ao planejamento; imports atualizados em `Main`, `ProdutoServlet` e `ProdutoMenu`, com limpeza de imports não usados). `Produto` ganhou construtor privado completo e `reconstituir(...)`, preservando `id` e `quantidade` ao reconstruir entidades existentes.
- **Dependências e teste inicial:** `pom.xml` adicionou `jackson-databind:2.20.1`, `junit:4.13.2` e `junit-jupiter:5.12.2` (`test`); `ProdutoTest` valida `reconstituir`. Aderências anteriores revisadas: Etapa 0 permanece **100%**, Etapa 1 **≈98%** e a Etapa 9 iniciou (JUnit adicionado, sem executor JUnit 5 configurado no Surefire ainda).

### Endpoints da camada MVC/JSON

| Método e caminho | Comportamento |
|---|---|
| `GET /miniloja/app/produtos` | `200` com a lista de `ProdutoResponse` em JSON |
| `GET /miniloja/app/produtos/{id}` | `200` com o produto; `400` para UUID inválido; `404` se não encontrado |
| `POST /miniloja/app/produtos` | `201` com o produto criado (lê `nome` de `request.input("nome")`; preço/categoria/descrição ainda fixos para teste de serialização) |

### Aprendizados de hoje (paralelo PHP → Java)

- **Front Controller ≈ roteador único do PHP:** em vez de um arquivo por rota (ou vários `@WebServlet`), um servlet central recebe `/app/*`, consulta uma tabela de rotas e delega ao handler; o `RouteHandler` funcional equivale a passar um callable/closure como ação do controller.
- **Method reference como callback:** `produtoController::index` satisfaz a interface funcional `RouteHandler`, mantendo o roteador desacoplado dos controllers concretos — semelhante a registrar `[$controller, 'index']` em PHP.
- **Parâmetros de rota viram atributos:** o `Router` devolve `RouteMatch` com `{id}` → valor, e o `FrontController` injeta isso na requisição; assim o controller lê `request.route("id")` sem parsear a URL manualmente.
- **DTO + Mapper antes de serializar:** expor `Produto` diretamente acopla a API ao domínio; um `record` `ProdutoResponse` + `ProdutoMapper` deixam explícitos os campos que saem no JSON (equivalente a um Resource/Transformer no PHP).
- **JUnit no `pom.xml` não basta:** com o Surefire padrão do Maven, `mvn test` reporta `Tests run: 0` para testes JUnit 5; é necessário configurar o plugin (ou usar JUnit Vintage) para que os testes sejam de fato executados.

## Como executar

### Terminal (CLI)

Requisito: **Java 21** e **Maven** instalados.

```bash
cd /home/sales/vhost/MiniLoja
mvn -q -DskipTests compile
java -cp target/classes Main
```

### Web (JSP + Servlets)

Requisitos: **Java 21**, **Maven** e **Tomcat 10** instalado (por padrão em `/var/lib/tomcat10`).

```bash
cd /home/sales/vhost/MiniLoja
mvn -q clean package -Pdeploy-tomcat   # gera miniloja.war e copia para /var/lib/tomcat10/webapps
sudo systemctl restart tomcat10         # ou aguardar o auto-deploy do Tomcat
```

Acesse `http://localhost:8080/miniloja/`:

- `/` → `index.jsp` (painel inicial com categorias do domínio e dados do ambiente);
- `/produtos` → `produtos.jsp` (formulário de cadastro + listagem, com link de edição);
- `/produtos?acao=editar&id=<UUID>` → `editar-produto.jsp` (formulário de atualização);
- `/app/produtos`, `/app/produtos/{id}` e `POST /app/produtos` → endpoints JSON do `FrontController` + `ProdutoController`.

Observações da camada Web:

- o repositório é criado em `ProdutoServlet.init()` e permanece **em memória**: os dados são perdidos ao reiniciar/redeployar o Tomcat;
- o `Map` do repositório **não é sincronizado**, portanto não há garantia de concorrência sob múltiplas requisições simultâneas;
- a exclusão usa `POST` (`acao=excluir`) com confirmação no navegador (`confirm`) antes de remover o produto;
- o `FrontController` e o `ProdutoServlet` criam cada um sua própria instância de `ProdutoRepositoryInMemory` em `init()`, portanto as listas `/produtos` e `/app/produtos` não compartilham estado;
- `mvn test` compila os testes, mas o Surefire padrão ainda não executa JUnit 5 (`Tests run: 0`) — configurar o plugin na Etapa 9.

Roteiro de teste do fluxo de terminal (CRUD completo):

```
1            # Produtos
1            # Cadastrar Produto
Teclado
100
Descricao teste
ELETRONICO
<copiar o UUID exibido em "Produto{ID: ...}">
2            # Buscar Produto
abc                                  # "Identificador inválido..." e repete a pergunta
<colar o UUID copiado>               # imprime o mesmo produto cadastrado
00000000-0000-0000-0000-000000000000 # "Produto não encontrado."
3            # Listar Produtos (imprime o produto e seu UUID)
4            # Atualizar Produto
<colar o UUID copiado>
Mouse
50
Nova descricao
ELETRONICO
2            # Buscar Produto
<colar o UUID copiado>               # imprime "Mouse" com o mesmo ID
5            # Excluir Produto
00000000-0000-0000-0000-000000000000 # "Produto não encontrado" (sem stack trace)
<colar o UUID copiado>               # "Produto excluído com sucesso!"
3            # Listar Produtos -> "Nenhum produto cadastrado."
0            # Voltar (sem "Opção inválida!")
0            # Sair do menu principal
```

## Validação e documentação

- Etapa 0: `CHECKLIST_ETAPA0_VALIDACAO.md`
- Etapa 1: `CHECKLIST_ETAPA1_VALIDACAO.md` (aderência, itens marcados, evidências de build/execução e melhorias priorizadas)
- Planejamento completo: `Planejamento-MiniLoja-Java.md` (roadmap, registro de evolução e conceitos praticados)

O checklist da Etapa 1 registra o que foi realizado, o que está parcial, as evidências de compilação/execução e as melhorias recomendadas para atingir o critério de conclusão: “o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”. O CRUD pelo terminal está pronto e a inversão de dependência do serviço foi concluída; a aderência revisada em 2026-12-24 permanece **≈98%**, restando apenas o tratamento de `InputMismatchException` nas opções numéricas. A camada Web (JSP + Servlets) e o roteamento MVC/JSON (`/app/*`) são evoluções adicionais, com cadastro, listagem, edição, atualização e exclusão; permanecem pendentes refinamentos de erro/concorrência na Web e a configuração do executor JUnit 5. Os marcos estão no registro de evolução do planejamento e na seção “Evoluções e aprendizados — 2026-12-24” deste README.
