# Mini Loja

Projeto de uma **Mini Loja** construída em **Java puro**, iniciada como aplicação de **terminal (CLI)** com **menu interativo** e agora também exposta na **Web com JSP + Servlets (Jakarta EE)** rodando no **Tomcat 10**, evoluindo aos poucos para consolidar fundamentos da linguagem e boas práticas.

## Intuito do projeto

Construir uma Mini Loja com módulos de:
- **Cadastro** (ex.: produtos)
- **Estoque**
- **Vendas (carrinho de compra)**
- Posteriormente **recibo de venda** e validação de transações

Iniciado no terminal e evoluído para Web com JSP + Servlets, com foco em aprendizado prático. Como desenvolvedor **pleno em PHP**, este projeto também serve para **migrar para a stack Java**, fazendo paralelos entre estruturas e hábitos das duas linguagens.

## Stack e restrições (resumo)

- **Java puro**, sem Spring/Hibernate/Lombok/frameworks no início
- **Terminal/CLI** com menus + **camada Web** com **JSP + Servlets** (`jakarta.servlet`)
- **Java 21** e **Maven** (`packaging` `war` para a Web)
- **Tomcat 10** (Jakarta EE 6.0) para executar a aplicação Web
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

## Estado atual — Etapa 1 concluída no critério + evolução Web (JSP)

A Etapa 1 do planejamento (CRUD de produtos com repositório em memória) está **concluída no critério**: **cadastro, consulta por ID, listagem, atualização e exclusão funcionam pelo terminal**, a estrutura em camadas está montada e `ProdutoService` já depende apenas da interface `ProdutoRepository` (inversão de dependência concluída em 2026-12-12).

Em 2026-12-12 o projeto ganhou uma **camada Web com JSP + Servlets**, acessível em `http://localhost:8080/miniloja/`. A Web hoje cobre **cadastro, listagem, consulta para edição e atualização** de produtos; a **exclusão ainda não foi exposta na Web** (existe no serviço/repositório e no terminal).

**Aderência ao planejamento:** **≈98%** da Etapa 1 (era ~96% em 2026-11-28, ~75% em 2026-11-22 e ~71% em 2026-11-20); o único subitem parcial é o tratamento de `InputMismatchException` nas opções numéricas dos menus de terminal. A camada Web é uma evolução adicional desta etapa. Detalhamento em `CHECKLIST_ETAPA1_VALIDACAO.md`.

### O que já foi implementado

| Camada | Arquivo | Situação |
|---|---|---|
| Domínio | `src/main/java/domain/entities/Produto.java` | Entidade concreta, `UUID`, `BigDecimal`, validações reutilizadas e `atualizarDados(...)` (preserva `id`/`quantidade`) |
| Domínio | `src/main/java/domain/enums/ProdutoCategoria.java` | `enum` com `ELETRONICO`, `FERRAMENTA`, `VESTUARIO` |
| Domínio | `src/main/java/domain/exceptions/` | Exceções de domínio para argumentos, quantidade, valor e produto não encontrado |
| Infraestrutura | `src/main/java/infra/repositories/ProdutoRepository.java` | Contrato com `salvar`, `buscarPorId`, `buscarTodos`, `atualizar`, `excluir` |
| Infraestrutura | `src/main/java/infra/repositories/ProdutoRepositoryInMemory.java` | Implementação com `Map<UUID, Produto>`: salvar, buscar, listar, atualizar e excluir |
| Aplicação | `src/main/java/application/ProdutoService.java` | CRUD completo: `cadastrarProduto`, `buscarProduto` (`Optional`), `listarProdutos`, `atualizarProduto` e `excluirProduto` |
| Apresentação | `src/main/java/presentation/Menu.java` | Menu principal com `1 - Produtos` e `0 - Sair`; `break` no `switch` |
| Apresentação | `src/main/java/presentation/ProdutoMenu.java` | Opções `1` a `5` funcionais; `lerId()` reutilizada; erros de cadastro, atualização, exclusão e opção inválida tratados |
| Domínio | `src/main/java/domain/exceptions/ProductNotFoundException.java` | Exceção de domínio usada no repositório e no serviço, capturada no menu |
| Entrada | `src/main/java/Main.java` | Monta repositório → serviço → menus → execução |
| Web | `src/main/java/controller/ProdutoServlet.java` | `@WebServlet("/produtos")`: cadastro (`POST`), listagem (`GET`), edição (`GET ?acao=editar`) e atualização (`POST acao=atualizar`); erros de negócio reencaminhados ao JSP |
| Web | `src/main/webapp/index.jsp` | Painel inicial com Bootstrap 5, categorias carregadas de `ProdutoCategoria`, dados do ambiente e card de **Produtos** que leva a `/produtos` |
| Web | `src/main/webapp/produtos.jsp` | Formulário de cadastro + listagem com link de edição por produto |
| Web | `src/main/webapp/editar-produto.jsp` | Formulário de atualização preenchido com os dados do produto selecionado |
| Build/Web | `pom.xml` + `src/main/webapp/WEB-INF/web.xml` | `packaging` `war`, `jakarta.servlet-api:6.0.0` (`provided`), `finalName` `miniloja` e profile `deploy-tomcat` para Tomcat 10 |

### O que ainda falta para concluir a Etapa 1

- Tratar `InputMismatchException` em opções não numéricas dos menus (preço, categoria, UUID, ID inexistente e opção inválida já são tratados).
- Decidir a listagem determinística (hoje `HashMap` não garante ordem) e alinhar a política de preço (`0` aceito no domínio, `> 0` no menu).
- **Expor a exclusão de produtos na camada Web** (hoje disponível no serviço/repositório e no terminal) e evitar que a falha de atualização caia na listagem em vez de permanecer no formulário de edição.
- Adicionar testes automatizados (JUnit está previsto para a Etapa 9; até lá, os fluxos são validados manualmente).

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
- **`ProdutoServlet` (`@WebServlet("/produtos")`):** cadastro (`POST`), listagem (`GET`), edição (`GET ?acao=editar&id=...`, com validação de UUID e produto inexistente) e atualização (`POST acao=atualizar`); sucesso via `sendRedirect` (`?sucesso`) e erros de negócio reencaminhados ao JSP via atributo `erro`.
- **`produtos.jsp` e `editar-produto.jsp`:** formulários e listagem usando apenas JSP (sem framework de view), consumindo os atributos definidos pelo servlet.
- **Arquitetura:** o fluxo continua `presentation → application → domain → infra`; o servlet atua como entrada Web e reaproveita `ProdutoService`, sem duplicar regras de negócio.
- **Inversão de dependência concluída:** `ProdutoService` depende apenas da interface `ProdutoRepository` (campo `private final` + `Objects.requireNonNull`), atendendo ao critério da Etapa 1.
- **Aderência atualizada:** Etapa 1 passou de ~96% para **≈98%**; a Web é uma evolução adicional (cadastro, listagem e atualização funcionais; exclusão ainda não exposta na Web).

### Aprendizados de hoje (paralelo PHP → Java)

- **Servlet ≈ Controller do MVC:** no PHP seria um controller que recebe a requisição e devolve a view; em Java, `doGet`/`doPost` decidem a ação, alimentam `request.setAttribute(...)` e fazem `forward` para o JSP.
- **`forward` vs `sendRedirect`:** `forward` mantém a requisição e os atributos (usado para renderizar os JSPs); `sendRedirect` inicia nova requisição, por isso o sucesso usa `?sucesso` para o JSP detectar a mensagem.
- **JSP é template, não regra:** os JSPs apenas leem atributos da requisição; as regras continuam no domínio/serviço, evitando o acoplamento típico de misturar lógica na view.
- **Estado em memória no servlet:** o repositório criado em `init()` é compartilhado entre requisições e perdido no redeploy; por isso a persistência/thread-safety continuam pendentes para etapas futuras.
- **Build `war`:** diferente do `java -cp target/classes Main`, a execução Web exige empacotar o `war` no `webapps` do Tomcat; o profile `deploy-tomcat` automatiza essa cópia.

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
- `/produtos?acao=editar&id=<UUID>` → `editar-produto.jsp` (formulário de atualização).

Observações da camada Web:

- o repositório é criado em `ProdutoServlet.init()` e permanece **em memória**: os dados são perdidos ao reiniciar/redeployar o Tomcat;
- o `Map` do repositório **não é sincronizado**, portanto não há garantia de concorrência sob múltiplas requisições simultâneas;
- a exclusão de produtos ainda **não** tem rota/fluxo na Web.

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

O checklist da Etapa 1 registra o que foi realizado, o que está parcial, as evidências de compilação/execução e as melhorias recomendadas para atingir o critério de conclusão: “o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”. O CRUD pelo terminal está pronto e a inversão de dependência do serviço foi concluída; a aderência em 2026-12-12 é de **≈98%**, restando apenas o tratamento de `InputMismatchException` nas opções numéricas. A camada Web (JSP + Servlets) é uma evolução adicional desta etapa, com cadastro, listagem, edição e atualização; a exclusão na Web ainda não foi exposta. O marco está no registro de evolução do planejamento.
