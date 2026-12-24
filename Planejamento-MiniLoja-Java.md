# MiniLoja --- Planejamento de Desenvolvimento

> **Objetivo:** construir uma aplicação de loja executada pelo terminal,
> utilizando Java puro (sem frameworks inicialmente), para consolidar
> fundamentos da linguagem, orientação a objetos, estruturas de dados,
> persistência, testes e aplicação consciente de padrões de projeto.

Este documento funciona como roteiro de desenvolvimento. Marque cada
item conforme concluir e atualize as decisões quando o projeto evoluir.

------------------------------------------------------------------------

## 1. Visão geral

A MiniLoja será um sistema comercial simplificado, operado por menus no
terminal. O usuário poderá cadastrar produtos, administrar estoque,
montar um carrinho, aplicar descontos, simular pagamentos, concluir
vendas e emitir recibos.

### Objetivos de aprendizagem

-   [x] Consolidar sintaxe e recursos da linguagem Java.
-   [~] Praticar encapsulamento, abstração, composição, herança e
    polimorfismo (encapsulamento/abstração/composição exercitados;
    herança e polimorfismo ainda não foram necessários).
-   [x] Trabalhar com interfaces, enums, generics e collections.
-   [x] Entender organização em camadas e separação de
    responsabilidades.
-   [x] Aprender a modelar regras de negócio sem depender de frameworks.
-   [x] Identificar problemas reais que justifiquem Design Patterns
    (Factory Method descartado; Repository aplicado).
-   [~] Implementar persistência inicialmente em memória e, depois, em
    arquivos e banco relacional (memória concluída; arquivos/JDBC
    previstos nas Etapas 7 e 8).
-   [~] Desenvolver testes automatizados e código de fácil manutenção
    (fluxos validados manualmente em 2026-11-28; JUnit adicionado em
    2026-12-24 com o primeiro teste de domínio, ainda sem executor
    JUnit 5 configurado no Surefire).

### Restrições iniciais

-   Java 21.
-   Aplicação executada pelo terminal.
-   Maven para gerenciamento e execução do projeto.
-   Sem Spring, Hibernate/JPA, Lombok ou outros frameworks inicialmente.
-   Persistência inicial em memória, sem banco de dados.
-   Valores monetários representados com `BigDecimal`.
-   Datas representadas com as APIs de data e hora do Java.
-   Não aplicar padrões de projeto apenas para aumentar a quantidade de
    padrões utilizados.

------------------------------------------------------------------------

## 2. Escopo funcional

### Módulo de produtos

-   [x] Cadastrar produto.
-   [x] Listar produtos (2026-11-28: serviço + menu, com mensagem para lista vazia).
-   [x] Consultar produto por identificador (2026-11-22: busca exposta no serviço e no menu).
-   [x] Atualizar dados do produto (2026-11-28: serviço + menu; `id` e `quantidade` preservados).
-   [x] Excluir produto, respeitando as regras do domínio (2026-11-28: serviço + menu; ID inexistente tratado).
-   [x] Associar produto a uma categoria.
-   [x] Validar nome, preço e demais dados obrigatórios no cadastro e na atualização (entidade + menu).

**Decisão inicial de modelagem:** enquanto a categoria for a única
diferença entre os produtos, utilizar uma única classe `Produto` e
representar a categoria com `enum`. Não criar subclasses ou factories
específicas sem que surjam diferenças reais de atributos, comportamento
ou processo de criação.

### Módulo de categorias

-   [x] Definir as categorias disponíveis (`ELETRONICO`, `FERRAMENTA`, `VESTUARIO`).
-   [x] Utilizar `enum` para representar as categorias iniciais.
-   [x] Validar a categoria informada no cadastro de produtos (2026-11-22: valor inválido gera mensagem e nova tentativa).

> A utilização de `enum` é suficiente para o escopo inicial. Um CRUD
> independente de categorias só deverá ser criado se houver necessidade
> de categorias dinâmicas, cadastradas durante a execução.

### Módulo de estoque

-   [x] Consultar quantidade disponível de um produto (`Produto.getQuantidade()`).
-   [~] Registrar entrada de mercadorias (`Produto.adicionarQuantidade`, sem serviço/menu).
-   [~] Registrar saída de mercadorias (`Produto.removerQuantidade`, sem serviço/menu).
-   [~] Realizar ajuste de quantidade (métodos de domínio disponíveis, sem operação dedicada).
-   [x] Impedir estoque negativo (validações em `adicionarQuantidade`/`removerQuantidade`).
-   [ ] Consultar histórico de movimentações.
-   [ ] Validar disponibilidade antes de concluir uma venda (previsto na Etapa 5).

### Módulo de carrinho

-   [ ] Criar/iniciar um carrinho.
-   [ ] Adicionar produto ao carrinho.
-   [ ] Remover produto do carrinho.
-   [ ] Alterar quantidade de um item.
-   [ ] Consultar itens e quantidades.
-   [ ] Calcular subtotal.
-   [ ] Validar produtos e quantidades.
-   [ ] Impedir quantidades inválidas e tratar indisponibilidade de
    estoque.

### Módulo de descontos

-   [ ] Aplicar desconto percentual.
-   [ ] Aplicar desconto de valor fixo.
-   [ ] Aplicar desconto por cupom.
-   [ ] Validar condições de aplicação.
-   [ ] Impedir desconto superior ao valor permitido.
-   [ ] Exibir subtotal, desconto e total final.

**Padrão a investigar:** Strategy, pois cada modalidade de desconto
possui uma regra de cálculo própria. A aplicação deve ser justificada
pelo problema, não apenas pelo desejo de utilizar o padrão.

### Módulo de vendas e pagamentos

-   [ ] Iniciar o processo de finalização do carrinho.
-   [ ] Revalidar produtos, quantidades e estoque.
-   [ ] Calcular valores finais.
-   [ ] Selecionar uma forma de pagamento simulada.
-   [ ] Simular aprovação ou recusa do pagamento.
-   [ ] Debitar o estoque após a aprovação e validação da operação.
-   [ ] Registrar a venda.
-   [ ] Registrar os itens vendidos e seus valores no momento da compra.
-   [ ] Impedir que uma venda seja registrada parcialmente.
-   [ ] Definir o estado da venda e suas transições válidas.

**Ponto de atenção:** o histórico da venda deve preservar uma fotografia
dos dados comerciais no momento da compra. Alterar posteriormente o nome
ou preço do produto não pode modificar vendas antigas.

### Módulo de recibos e consultas

-   [ ] Gerar recibo/comprovante de venda.
-   [ ] Exibir identificador e data da venda.
-   [ ] Exibir itens, quantidades e preços unitários.
-   [ ] Exibir subtotal, descontos e total.
-   [ ] Exibir forma e resultado do pagamento simulado.
-   [ ] Consultar vendas anteriores.
-   [ ] Consultar detalhes de uma venda.

> O documento inicial será um recibo didático, não uma Nota Fiscal
> eletrônica fiscalmente válida. A emissão de NF-e real exige requisitos
> fiscais e integrações que estão fora do escopo desta versão.

------------------------------------------------------------------------

## 3. Organização arquitetural sugerida

Começar com uma arquitetura simples em camadas. A estrutura pode evoluir
conforme os requisitos forem implementados; não é necessário criar
antecipadamente todos os diretórios e arquivos.

``` text
src/main/java/
├── Main.java
├── presentation/
│   ├── Menu.java
│   ├── ProdutoMenu.java
│   ├── EstoqueMenu.java
│   ├── CarrinhoMenu.java
│   └── VendaMenu.java
├── application/
│   ├── dto/response/
│   │   └── ProdutoResponse.java
│   ├── mappers/
│   │   └── ProdutoMapper.java
│   └── services/
│       ├── ProdutoService.java
│       ├── EstoqueService.java
│       ├── CarrinhoService.java
│       ├── DescontoService.java
│       └── VendaService.java
├── controller/
│   ├── ProdutoController.java
│   └── ProdutoServlet.java
├── framework/
│   └── core/
│       ├── FrontController.java
│       ├── Request.java
│       ├── Response.java
│       └── routing/
│           ├── Route.java
│           ├── RouteHandler.java
│           ├── RouteMatch.java
│           └── Router.java
├── domain/
│   ├── entities/
│   ├── enums/
│   ├── interfaces/
│   └── exceptions/
└── infra/
    ├── repositories/
    └── documents/
``` text

> Decisão de nomenclatura (2026-11-28): manter `infra` (pacote já usado
> pelo código) em vez de `infrastructure`; não há ganho em renomear
> pacotes neste momento.

> Evolução (2026-12-24): `ProdutoService` foi movido de `application` para
> `application.services` e `ProdutoMapper` para `application.mappers`,
> alinhando o código a esta organização; `controller` e `framework.core`
> foram adicionados pelo roteamento MVC/JSON (`/app/*`), convivendo com
> `ProdutoServlet` e os JSPs.

### Responsabilidades

  -----------------------------------------------------------------------
  Camada                              Responsabilidade
  ----------------------------------- -----------------------------------
  `presentation`                      Menus, leitura de entradas e
                                      exibição de informações no
                                      terminal.

  `application`                       Orquestração dos casos de uso e
                                      coordenação dos serviços; DTOs e
                                      mappers de saída (2026-12-24).

  `controller`                        Controllers Web: `ProdutoServlet`
                                      (JSP) e `ProdutoController` (JSON
                                      via framework, 2026-12-24).

  `framework.core`                    Infraestrutura do MVC próprio:
                                      `FrontController`, `Request`,
                                      `Response` e `routing.*`
                                      (2026-12-24).

  `domain`                            Entidades, regras de negócio,
                                      enums, contratos e exceções de
                                      domínio.

  `infrastructure`                    Implementações técnicas,
                                      repositórios, arquivos, JDBC e
                                      geração de documentos.
  -----------------------------------------------------------------------

### Regras de organização

-   [x] Entidades não devem ler dados diretamente do terminal.
-   [x] Serviços não devem depender de `Scanner` ou de detalhes da
    interface.
-   [x] Menus devem coletar dados e chamar os serviços apropriados
    (cadastro, busca, listagem, atualização e exclusão verificados em
    2026-11-28).
-   [x] Regras de negócio devem ficar no domínio ou nos serviços
    responsáveis pelo caso de uso; “produto não encontrado” usa exceção
    de domínio (`ProductNotFoundException`), capturada nos fluxos de
    atualização e exclusão do menu.
-   [x] Evitar classes e interfaces sem responsabilidade clara.
-   [x] Evitar dependências desnecessárias entre módulos — `ProdutoService`
    recebe apenas a interface `ProdutoRepository` desde 2026-12-12
    (inversão de dependência concluída).
-   [x] Manter a aplicação executável ao final de cada etapa (build e
    execução verificados em 2026-11-28 e revalidados em 2026-12-24 com
    `mvn clean test`, incluindo os novos pacotes MVC/JSON).

------------------------------------------------------------------------

## 4. Roadmap por etapas

## Etapa 0 --- Revisão e fundação do projeto

**Objetivo:** preparar a base do projeto e simplificar a modelagem atual
antes de expandir o sistema.

-   [x] Revisar a implementação atual de Factory Method.
-   [x] Registrar no README ou em uma nota técnica o que foi aprendido
    com o padrão (seção “O que aprendi na Etapa 0”).
-   [x] Manter uma branch ou tag com a implementação anterior, se for
    útil para consulta.
-   [x] Transformar `Produto` em uma classe concreta, caso categoria
    continue sendo sua única variação.
-   [x] Manter `ProdutoCategoria` como `enum`.
-   [x] Remover subclasses que não possuem atributos ou comportamentos
    próprios.
-   [x] Remover factories e selector que não agregam valor ao cenário
    atual.
-   [x] Definir identificador único para produto.
-   [x] Definir validações essenciais da entidade.
-   [x] Organizar os pacotes iniciais.
-   [x] Garantir que o projeto compile e execute (2026-11-28: `mvn compile` e `Main` executados).

**Conceitos Java:** classes, objetos, construtores, encapsulamento,
`enum`, `UUID`, `BigDecimal`, pacotes e modificadores de acesso.

**Critério de conclusão:** existe uma entidade `Produto` coerente com o
domínio, sem hierarquias artificiais, e o projeto compila.

## Etapa 1 --- CRUD de produtos e repositório em memória

**Objetivo:** implementar o primeiro fluxo completo, do terminal até a
camada de domínio e armazenamento.

-   [x] Criar contrato `ProdutoRepository`.
-   [x] Criar implementação `ProdutoRepositoryInMemory`.
-   [x] Implementar salvar.
-   [x] Implementar buscar por ID (2026-11-22: exposto em `ProdutoService` e no `ProdutoMenu`, que imprime o produto encontrado).
-   [x] Implementar listar todos (2026-11-28: exposto no serviço e no menu, com mensagem para lista vazia).
-   [x] Implementar atualizar (2026-11-28: serviço + menu; método de domínio `atualizarDados` preserva `id` e `quantidade`).
-   [x] Implementar remover (2026-11-28: exposto como `excluirProduto(UUID)` no serviço e opção `5` no menu).
-   [x] Criar `ProdutoService` (CRUD completo em 2026-11-28; dependência invertida para a interface `ProdutoRepository` em 2026-12-12).
-   [x] Implementar validações de cadastro e atualização (2026-11-28: validações extraídas em `Produto` e reutilizadas nos dois fluxos).
-   [x] Criar menu de produtos (2026-11-28: opções `1` a `5` funcionais; opção `0` sai sem cair no `default`).
-   [~] Tratar identificadores inexistentes e entradas inválidas (preço, categoria, UUID, ID inexistente e opção inválida tratados; falta `InputMismatchException` nas opções de menu).
-   [x] Testar manualmente todos os fluxos (2026-11-28: build + cadastro, busca, listagem, atualização, exclusão e cenários de erro).

**Conceitos Java:** interfaces, `List`, `Map`, `HashMap`, `Optional`,
generics, exceções e separação de responsabilidades.

**Aderência registrada em 2026-12-12 e revisada em 2026-12-24:** **≈98%**
da Etapa 1 (era ≈96% em 2026-11-28, ≈75% em 2026-11-22 e ≈71% em
2026-11-20). CRUD completo pelo terminal, com validações reutilizadas no
domínio, tratamento de erros no menu e **inversão de dependência
concluída** (`ProdutoService` → `ProdutoRepository`), atendendo ao
critério da etapa. O único subitem parcial é o tratamento de
`InputMismatchException` nas opções numéricas dos menus. Em 2026-12-24,
`ProdutoService` passou a `application.services` (alinhado à seção 3),
`Produto` ganhou `reconstituir(...)` e foi adicionado o primeiro teste
automatizado; a aderência percentual mantém-se em ≈98% pelo item pendente
do menu. Veja evidências e cálculo em `CHECKLIST_ETAPA1_VALIDACAO.md`.

**Critério de conclusão:** o CRUD funciona pelo terminal e as regras não
dependem da implementação em memória.

### Evolução Web da Etapa 1 (2026-12-12)

Ainda no escopo da Etapa 1, o projeto ganhou uma **camada Web com JSP +
Servlets** (Jakarta EE, Tomcat 10), publicada como `war` (`miniloja`):

-   [x] `pom.xml` com `packaging` `war`, `jakarta.servlet-api:6.0.0`
    (`provided`) e profile `deploy-tomcat`; `web.xml` em Jakarta EE 6.0.
-   [x] `index.jsp`: painel inicial com Bootstrap 5, categorias de
    `ProdutoCategoria`, dados do ambiente e **card de Produtos com link
    para `/produtos`** (navegação até o módulo JSP de produtos).
-   [x] `ProdutoServlet` (`@WebServlet("/produtos")`) como controller Web:
    cadastro (`POST`), listagem (`GET`), consulta para edição
    (`GET ?acao=editar&id=...`, com validação de UUID e produto
    inexistente) e atualização (`POST acao=atualizar`).
-   [x] `produtos.jsp` e `editar-produto.jsp` como views, consumindo
    atributos da requisição sem conter regras de negócio.
-   [x] Exclusão na Web: `POST acao=excluir` → `excluirProduto(...)` →
    `sendRedirect` para `/produtos?sucesso=exclusao`, com botão e
    confirmação (`confirm`) no `produtos.jsp`.
-   [~] Manter o formulário de edição em caso de erro de atualização e
    revisar concorrência/estado em memória do repositório do servlet.

**Aderência da evolução Web:** cadastro, listagem, consulta, atualização e
exclusão **concluídos**; refinamentos de erro/concorrência **pendentes**.
A Web reutiliza `ProdutoService` e não duplica as regras do domínio.

### Evolução MVC/JSON da Etapa 1 (2026-12-24)

Na branch `feat/implementando-roteamento-mvc`, a camada Web ganhou um
roteamento MVC próprio sob `/app/*`, sem frameworks externos de rota:

-   [x] `FrontController` (`@WebServlet("/app/*")`): composição das
    dependências em `init()`, registro de rotas e despacho via `Router`;
    `404` para rotas não casadas.
-   [x] `framework.core.routing` (`Router`, `Route`, `RouteMatch`,
    `RouteHandler`): registro por verbo HTTP, casamento por segmentos e
    extração de parâmetros `{id}`.
-   [x] `Request` e `Response`: fachadas sobre servlet com leitura de
    parâmetros de rota/query/input e serialização JSON via Jackson.
-   [x] `ProdutoController` (`index`, `show`, `store`), `ProdutoResponse`
    (record) e `ProdutoMapper`: endpoints `GET /app/produtos`,
    `GET /app/produtos/{id}` e `POST /app/produtos` com status HTTP.
-   [x] `Produto.reconstituir(...)` e primeiro teste JUnit 5
    (`ProdutoTest`), além de `jackson-databind` e `junit-jupiter` no
    `pom.xml`; comentários de contexto colocados acima das alterações.
-   [~] `store` ainda usa preço/categoria/descrição fixos para teste de
    serialização; `Router`/`FrontController` mantêm logs de diagnóstico;
    faltam rotas de atualização/exclusão e configuração do Surefire para
    executar JUnit 5 no `mvn test`.

**Aderência da evolução MVC/JSON:** estrutura de roteamento, controller,
DTO/mapper e serialização **concluídos**; fluxo completo de escrita e
execução automatizada de testes **pendentes**. O domínio e
`ProdutoService` continuam reutilizados, sem duplicar regras de negócio.

## Etapa 2 --- Estoque

**Objetivo:** controlar quantidades e registrar movimentações de
estoque.

-   [x] Definir como o estoque será associado ao produto (atributo `quantidade` em `Produto`).
-   [ ] Modelar movimentação de estoque (ainda não existe entidade de movimentação).
-   [~] Implementar entrada (`Produto.adicionarQuantidade`, sem serviço/menu).
-   [~] Implementar saída (`Produto.removerQuantidade`, sem serviço/menu).
-   [~] Implementar ajuste (métodos de domínio disponíveis, sem fluxo dedicado).
-   [x] Impedir quantidades negativas (validações na entidade, herdadas da Etapa 0).
-   [x] Consultar saldo por produto (`Produto.getQuantidade()`).
-   [ ] Listar movimentações.
-   [ ] Criar serviço e menu de estoque.
-   [ ] Criar testes para entradas, saídas, ajustes e situações
    inválidas.

**Conceitos Java:** encapsulamento de estado, composição, collections,
datas, exceções específicas e testes unitários.

**Critério de conclusão:** nenhuma operação consegue deixar o estoque em
estado inválido e as movimentações podem ser consultadas.

## Etapa 3 --- Carrinho de compras

**Objetivo:** representar uma compra em andamento e controlar seus
itens.

-   [ ] Criar entidade `Carrinho`.
-   [ ] Criar entidade `ItemCarrinho`.
-   [ ] Definir como identificar produtos dentro do carrinho.
-   [ ] Adicionar produto.
-   [ ] Remover produto.
-   [ ] Alterar quantidade.
-   [ ] Calcular subtotal por item.
-   [ ] Calcular subtotal geral.
-   [ ] Tratar carrinho vazio.
-   [ ] Validar quantidade e existência do produto.
-   [ ] Criar serviço e menu de carrinho.
-   [ ] Criar testes unitários.

**Conceitos Java:** composição, `List`, `Map`, `BigDecimal`, métodos de
domínio e invariantes.

**Critério de conclusão:** o usuário consegue montar e modificar um
carrinho e consultar seus valores corretamente.

## Etapa 4 --- Estratégias de desconto

**Objetivo:** implementar regras de desconto independentes e
extensíveis.

-   [ ] Definir as regras de negócio de cada desconto.
-   [ ] Criar contrato de estratégia de desconto, se a variação
    justificar.
-   [ ] Implementar desconto percentual.
-   [ ] Implementar desconto fixo.
-   [ ] Implementar desconto por cupom.
-   [ ] Validar limites e condições.
-   [ ] Definir se descontos podem ser combinados.
-   [ ] Exibir o cálculo detalhado no carrinho.
-   [ ] Criar testes para cada estratégia e seus limites.

**Conceitos Java:** interfaces, polimorfismo, composição, `BigDecimal`,
validações e testes.

**Pattern a estudar:** Strategy.

**Critério de conclusão:** novas modalidades de desconto podem ser
implementadas sem concentrar todas as regras em condicionais extensos no
carrinho.

## Etapa 5 --- Venda e pagamento simulado

**Objetivo:** transformar um carrinho em uma venda registrada,
preservando a consistência da operação.

-   [ ] Criar entidade `Venda`.
-   [ ] Criar entidade `ItemVenda`.
-   [ ] Definir status da venda.
-   [ ] Definir formas de pagamento simuladas.
-   [ ] Modelar o resultado do pagamento.
-   [ ] Implementar simulação de aprovação e recusa.
-   [ ] Revalidar o estoque no momento da finalização.
-   [ ] Definir uma ordem segura para validação, pagamento e baixa de
    estoque.
-   [ ] Evitar baixa parcial de estoque.
-   [ ] Registrar os dados históricos dos itens vendidos.
-   [ ] Impedir transições inválidas de status.
-   [ ] Criar serviço de venda.
-   [ ] Criar testes de sucesso, recusa e falhas durante a operação.

**Conceitos Java:** modelagem de domínio, interfaces, polimorfismo,
exceções, consistência de estado e testes.

**Patterns a investigar, se necessários:** Strategy para formas de
pagamento; State para ciclo de vida da venda.

**Critério de conclusão:** uma venda aprovada é registrada e o estoque é
atualizado de forma consistente; uma venda recusada ou inválida não gera
baixa indevida nem registro de venda concluída.

## Etapa 6 --- Recibos e histórico

**Objetivo:** apresentar os dados da venda de maneira clara e permitir
consultas posteriores.

-   [ ] Definir o formato do recibo.
-   [ ] Gerar recibo no terminal.
-   [ ] Salvar recibo em arquivo.
-   [ ] Exibir itens, quantidades, preços e descontos.
-   [ ] Exibir total e forma de pagamento.
-   [ ] Listar vendas.
-   [ ] Consultar uma venda por identificador.
-   [ ] Criar testes para a geração do documento.

**Conceitos Java:** `StringBuilder`, formatação, `java.time`,
`java.nio.file` e operações de I/O.

**Pattern a investigar:** Builder somente se a montagem do documento
ficar suficientemente complexa para justificar a abstração.

**Critério de conclusão:** uma venda pode ser consultada e seu recibo
pode ser exibido e salvo.

## Etapa 7 --- Persistência em arquivos

**Objetivo:** manter os dados entre execuções sem ainda introduzir banco
de dados.

-   [ ] Escolher um formato de armazenamento adequado.
-   [ ] Implementar leitura dos dados na inicialização.
-   [ ] Implementar gravação das alterações.
-   [ ] Persistir produtos.
-   [ ] Persistir estoque e movimentações.
-   [ ] Persistir vendas e itens vendidos.
-   [ ] Tratar arquivo inexistente, vazio ou inválido.
-   [ ] Testar encerramento e reinicialização da aplicação.

**Conceitos Java:** I/O, `Path`, `Files`, tratamento de exceções e
representação de dados.

**Critério de conclusão:** os dados necessários continuam disponíveis
após encerrar e iniciar novamente a aplicação.

## Etapa 8 --- PostgreSQL com JDBC

**Objetivo:** aprender acesso a banco relacional diretamente pela API
JDBC, sem ORM.

-   [ ] Modelar tabelas e relacionamentos.
-   [ ] Criar banco e schema PostgreSQL.
-   [ ] Estudar `Connection`, `PreparedStatement` e `ResultSet`.
-   [ ] Implementar repositório JDBC de produtos.
-   [ ] Implementar repositório JDBC de estoque.
-   [ ] Implementar repositório JDBC de vendas.
-   [ ] Utilizar consultas parametrizadas.
-   [ ] Gerenciar conexões e recursos corretamente.
-   [ ] Implementar transações com `commit` e `rollback`.
-   [ ] Garantir que a conclusão da venda e a baixa do estoque sejam
    atômicas no banco.
-   [ ] Testar falhas e rollback.

**Conceitos Java:** JDBC, SQL, `try-with-resources`, interfaces,
transações e exceções.

**Critério de conclusão:** a aplicação utiliza PostgreSQL sem ORM e
consegue concluir ou reverter operações de venda de maneira consistente.

## Etapa 9 --- Qualidade, testes e refatoração

**Objetivo:** elevar a confiabilidade e a qualidade do projeto.

-   [x] Adicionar JUnit (`junit` e `junit-jupiter` no `pom.xml` em 2026-12-24; falta configurar o Surefire para executar JUnit 5 no `mvn test`).
-   [~] Testar regras das entidades (`ProdutoTest` cobre `reconstituir` preservando `id`/`quantidade`).
-   [ ] Testar serviços.
-   [ ] Testar repositórios.
-   [ ] Criar testes de integração com PostgreSQL.
-   [ ] Testar cenários de erro e limites.
-   [ ] Revisar nomes, responsabilidades e acoplamento.
-   [ ] Remover duplicações.
-   [ ] Revisar tratamento de exceções.
-   [ ] Documentar decisões arquiteturais.
-   [ ] Atualizar README com instalação, execução e funcionalidades.

**Conceitos Java:** JUnit, organização de testes, doubles/mocks quando
úteis, refatoração e princípios SOLID.

**Critério de conclusão:** os principais fluxos possuem testes
automatizados e o projeto pode ser executado por outra pessoa seguindo o
README.

------------------------------------------------------------------------

## 5. Design Patterns: guia de aplicação consciente

Os padrões abaixo são possibilidades a investigar durante o
desenvolvimento. Não são requisitos obrigatórios.

  -----------------------------------------------------------------------
  Padrão                  Possível aplicação      Quando considerar
  ----------------------- ----------------------- -----------------------
  Strategy                Descontos e formas de   Quando existem
                          pagamento               algoritmos
                                                  intercambiáveis com
                                                  regras diferentes.

  Factory Method          Criação de objetos      Quando subclasses ou
                                                  implementações precisam
                                                  decidir como criar
                                                  objetos.

  Builder                 Montagem de recibos ou  Quando a construção
                          objetos complexos       possui muitos
                                                  parâmetros ou etapas
                                                  opcionais.

  Observer                Eventos de venda e      Quando múltiplos
                          notificações            interessados precisam
                                                  reagir a um evento sem
                                                  acoplamento direto.

  State                   Estados da venda        Quando o comportamento
                                                  e as transições
                                                  dependem do estado
                                                  atual.

  Decorator               Composição de           Quando for necessário
                          funcionalidades         adicionar
                                                  responsabilidades de
                                                  forma combinável.

  Repository              Acesso a dados          Para separar regras de
                                                  negócio dos detalhes de
                                                  persistência.
  -----------------------------------------------------------------------

### Registro de decisões sobre padrões

Para cada padrão considerado, registrar:

-   **Problema:** qual dificuldade concreta apareceu?
-   **Alternativas:** como seria resolvido sem o padrão?
-   **Decisão:** por que o padrão foi escolhido ou descartado?
-   **Consequência:** o que melhorou e qual complexidade foi adicionada?

  Padrão           Decisão     Justificativa
  ---------------- ----------- --------------------------------------------
  Factory Method   Descartado  Sem variação real de produto; fábricas e
                               subclasses removidas na Etapa 0.
  Strategy         A avaliar   Aplicar na Etapa 4 se descontos divergerem.
  Builder          A avaliar   Somente se a montagem de recibos ficar complexa.
  Observer         A avaliar   Sem interessados múltiplos no escopo atual.
  State            A avaliar   Reavaliar na Etapa 5 com transições de venda.
  Decorator        A avaliar   Sem necessidade hoje de composição de
                               responsabilidades.
  Repository       Aplicado    `ProdutoRepository` separa regras de negócio
                               dos detalhes de persistência em memória.

------------------------------------------------------------------------

## 6. Conceitos Java para acompanhar

Use esta lista como referência de estudo ao longo das etapas.

-   [x] Sintaxe, tipos primitivos e tipos de referência.
-   [x] Classes, objetos, construtores e sobrecarga.
-   [x] Encapsulamento e modificadores de acesso.
-   [~] Herança, abstração e polimorfismo (abstração usada; herança e
    polimorfismo seguem sem aplicação real no escopo atual).
-   [x] Interfaces e classes abstratas (`ProdutoRepository` e
    `ProductDomainException`).
-   [x] Enums.
-   [x] Records (`ProdutoResponse` em 2026-12-24).
-   [x] Generics (`List<Produto>`, `Optional<Produto>`).
-   [x] Collections: `List`, `Set`, `Map`, `Queue` (`List` e `Map` em uso).
-   [x] `HashMap`, `HashSet`, `ArrayList` e `EnumMap` (`HashMap` e
    `ArrayList` em uso).
-   [ ] `equals()` e `hashCode()`.
-   [x] Exceções checked e unchecked.
-   [x] `Optional` (inclusive `ifPresentOrElse` para sucesso/falha no menu).
-   [x] Lambdas e functional interfaces (`ifPresentOrElse` e
    `System.out::println` no menu).
-   [x] Streams (`ProdutoController.index` converte a lista com `stream().map(...).toList()` em 2026-12-24).
-   [x] `BigDecimal` (valores monetários, validação de preço no menu e no domínio).
-   [ ] API `java.time`.
-   [ ] I/O e NIO.
-   [x] Maven.
-   [x] Web com Servlets e JSP (`@WebServlet`, `doGet`/`doPost`,
    `forward`/`sendRedirect`, `request.setAttribute`) no Tomcat 10.
-   [x] Front Controller + roteamento próprio (`@WebServlet("/app/*")`,
    `RouteHandler` funcional, casamento de rotas e serialização JSON com
    Jackson) em 2026-12-24.
-   [~] JUnit (dependências e primeiro teste JUnit 5 adicionados em
    2026-12-24; `mvn test` ainda não executa JUnit 5 sem configurar o
    Surefire).
-   [ ] JDBC.
-   [ ] Transações e gerenciamento de recursos.

------------------------------------------------------------------------

## 7. Critérios gerais de qualidade

Antes de considerar um módulo concluído, verificar:

-   [x] O requisito funcional está implementado (CRUD de produtos em 2026-11-28).
-   [~] As entradas inválidas são tratadas (preço, categoria, UUID, ID
    inexistente e opção inválida; falta `InputMismatchException`).
-   [x] As regras de negócio estão protegidas (validações comuns no domínio).
-   [x] As responsabilidades estão separadas (presentation/application/domain/infra).
-   [x] Não há dependência desnecessária da interface de terminal.
-   [x] Os valores monetários usam `BigDecimal`.
-   [x] Os cenários principais e de erro foram testados manualmente em 2026-11-28.
-   [x] O código compila e a aplicação continua executável.
-   [x] A decisão por abstrações e padrões está justificada (ver item 5).
-   [x] O README e os checklists foram atualizados em 2026-12-12 (camada Web com JSP) e revisados em 2026-12-24 (roteamento MVC/JSON e aderências anteriores).

------------------------------------------------------------------------

## 8. Fluxo de trabalho recomendado

Para cada funcionalidade:

1.  **Entender:** escrever o requisito com suas próprias palavras.
2.  **Modelar:** identificar entidades, atributos, comportamentos e
    regras.
3.  **Planejar:** decidir quais classes e contratos são realmente
    necessários.
4.  **Implementar:** desenvolver a funcionalidade sem antecipar
    requisitos futuros.
5.  **Testar:** validar o fluxo normal, os limites e as falhas.
6.  **Revisar:** avaliar encapsulamento, acoplamento, coesão e uso de
    recursos Java.
7.  **Refatorar:** simplificar o que estiver complexo ou duplicado.
8.  **Documentar:** registrar decisões importantes e marcar os itens
    concluídos.

### Registro de evolução

  Data       Etapa/módulo   O que foi concluído                         Dificuldades e decisões
  ---------- -------------- ------------------------------------------- -------------------------------------------------
  2026-11-20 Etapa 0         `Produto` concreto, `enum`, validações,    Factory Method revisado e removido; sem nova branch.
                             build OK; decisões no README.
  2026-11-20 Etapa 1         Contrato e repositório em memória,         Service e menu parciais; entradas inválidas ainda
                             `ProdutoService` e menus criados;          não tratadas. Ver `CHECKLIST_ETAPA1_VALIDACAO.md`.
                             cadastro funcional pelo terminal.

  2026-11-22 Etapa 1         Busca por ID de ponta a ponta (service +   `Optional` devolvido e descartado pelo chamador não
                              menu), tratamento de preço/categoria/      imprime nada: corrigido com `ifPresentOrElse` no
                              UUID/ID inexistente, `0 - Sair`, `break`   menu. `return` não encerra a aplicação; `.class`
                              nos switches e rótulos do menu ajustados.   defasado exige recompilar. Aderência ≈75%.

  2026-11-28 Etapa 1         CRUD completo pelo terminal: listar,      Lambda com variáveis reatribuídas não compila;
                              atualizar e excluir expostos no serviço   corrigido chamando o service diretamente.
                              e no menu; validações extraídas em        `atualizarDados` reaproveita as regras do
                              `Produto`; `case 0` e mensagens de erro   construtor. Listagem exigia impressão no menu.
                              ajustadas; todos os fluxos testados.      Aderência ≈96%; falta inverter a dependência
                                                                        do serviço para a interface `ProdutoRepository`.

   2026-12-12 Etapa 1         Inversão de dependência concluída          Servlet cria o repositório em `init()` e o
                               (`ProdutoService` → `ProdutoRepository`);   estado é em memória (perdido no redeploy).
                               camada Web com JSP + Servlets (cadastro,   Erro de atualização retorna à listagem.
                               listagem, edição, atualização e exclusão)  Aderência da Etapa 1 ≈98%; refinamentos da
                               publicada como `war` no Tomcat 10.         Web pendentes.

   2026-12-24 Etapa 1         Roteamento MVC/JSON sob `/app/*`            `store` ainda usa dados fixos para teste de
                               (FrontController, Router, Request,          serialização; logs de diagnóstico no
                               Response, ProdutoController,               Router/FrontController; Surefire padrão
                               ProdutoResponse, ProdutoMapper),           não executa JUnit 5. Aderência da Etapa 1
                               reconstituição de `Produto`, JUnit e       revisada em ≈98% (Etapa 0: 100%); Etapa 9
                               comentários de contexto no código.         iniciada.


------------------------------------------------------------------------

## 9. Definição de pronto do projeto

A MiniLoja poderá ser considerada concluída quando:

-   [ ] Todos os módulos funcionais estiverem implementados.
-   [ ] O fluxo completo de compra funcionar pelo terminal.
-   [ ] O estoque for atualizado corretamente após uma venda aprovada.
-   [ ] Vendas e itens vendidos forem preservados no histórico.
-   [ ] Recibos puderem ser gerados e consultados.
-   [ ] Os dados forem persistidos no PostgreSQL por JDBC.
-   [ ] As operações críticas utilizarem transações adequadamente.
-   [ ] Os principais comportamentos possuírem testes automatizados.
-   [ ] O projeto possuir documentação suficiente para instalação e
    execução.
-   [ ] As decisões arquiteturais e o uso de Design Patterns estiverem
    documentados.

**Princípio central:** construir uma solução simples que resolva
corretamente o problema atual. Adicionar abstrações, interfaces e
padrões somente quando houver uma razão concreta para isso.

O foco não é terminar com a maior quantidade de classes ou Design
Patterns, mas demonstrar domínio de Java e capacidade de tomar boas
decisões de engenharia de software.
