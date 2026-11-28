# Mini Loja

Projeto de uma **Mini Loja** executada no **terminal (CLI)**, com **menu interativo**, construída em **Java puro** (sem frameworks), evoluindo aos poucos para consolidar fundamentos da linguagem e boas práticas.

## Intuito do projeto

Construir uma Mini Loja com módulos de:
- **Cadastro** (ex.: produtos)
- **Estoque**
- **Vendas (carrinho de compra)**
- Posteriormente **recibo de venda** e validação de transações

Tudo rodando via terminal, com foco em aprendizado prático. Como desenvolvedor **pleno em PHP**, este projeto também serve para **migrar para a stack Java**, fazendo paralelos entre estruturas e hábitos das duas linguagens.

## Stack e restrições (resumo)

- **Java puro**, sem Spring/Hibernate/Lombok/frameworks no início
- Execução via **terminal/CLI**
- Evolução incremental conforme planejamento do repositório

## Decisão técnica (Etapa 0 / planejamento)

Por decisão técnica e aderência às orientações do planejamento, **classes adicionais criadas anteriormente foram removidas por hora** (incluindo hierarquia/fábricas/seletores associados ao padrão **Factory Method**). A modelagem atual segue com a classe **`Produto` concreta** e a categoria representada por **`enum`** (`ProdutoCategoria`), até surgirem diferenças reais de atributos/comportamento que justifiquem outra estrutura.

- A implementação anterior baseada em **Factory Method foi revisada** e, por não agregar valor ao cenário atual, foi **removida**, mantendo o foco na modelagem simples definida no planejamento.
- **Não será criada nova branch** nesta etapa (conforme alinhado), seguindo o fluxo atual do repositório.

## O que aprendi na Etapa 0 (paralelo PHP → Java)

- Em **PHP**, é comum validar a ausência/“vazio” de variáveis com verificações como **`!$var`** (dependendo do contexto, checando falsy/nulidade de forma implícita). Em **Java**, a validação é mais explícita e tipada: por exemplo, uso de **`Objects.requireNonNull(...)`** para **não aceitar valores nulos** e falhar cedo com uma mensagem clara.
- Também trabalhei a ideia de **normalizar entrada**: ao receber texto, aplicar **`trim()`** e rejeitar conteúdo em branco (ex.: nome vazio após remover espaços), em vez de confiar em checagens frouxas.
- Em conjunto com validações de domínio (tamanho/regra de negócio), isso aproxima o hábito de “garantir estado válido no momento da criação/entrada”, fazendo um paralelo direto com as guard clauses que já uso em PHP, mas agora com APIs e semântica do Java (`null` explícito, exceções de domínio, tipos).

## Estado atual — Etapa 1 (quase concluída)

A Etapa 1 do planejamento (CRUD de produtos com repositório em memória) está **quase concluída**. **Cadastro, consulta por ID, listagem, atualização e exclusão funcionam pelo terminal**; a estrutura em camadas está montada e os fluxos foram validados manualmente em 2026-11-28.

**Aderência ao planejamento:** aproximadamente **96%** da Etapa 1 (era ~75% em 2026-11-22 e ~71% em 2026-11-20). O CRUD está completo; resta inverter a dependência do serviço para a interface `ProdutoRepository` para atender integralmente ao critério da etapa. Detalhamento em `CHECKLIST_ETAPA1_VALIDACAO.md`.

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

### O que ainda falta para concluir a Etapa 1

- Fazer `ProdutoService` depender da interface `ProdutoRepository` (e não de `ProdutoRepositoryInMemory`) — única pendência do critério da etapa.
- Tratar `InputMismatchException` em opções não numéricas dos menus (preço, categoria, UUID, ID inexistente e opção inválida já são tratados).
- Decidir a listagem determinística (hoje `HashMap` não garante ordem) e alinhar a política de preço (`0` aceito no domínio, `> 0` no menu).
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

## Como executar

Requisito: **Java 21** e **Maven** instalados.

```bash
cd /home/sales/vhost/MiniLoja
mvn -q -DskipTests compile
java -cp target/classes Main
```

Roteiro de teste dos fluxos disponíveis hoje (CRUD completo):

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

O checklist da Etapa 1 registra o que foi realizado, o que está parcial, as evidências de compilação/execução e as melhorias recomendadas para atingir o critério de conclusão: “o CRUD funciona pelo terminal e as regras não dependem da implementação em memória”. O CRUD pelo terminal está pronto; a aderência em 2026-11-28 é de **≈96%**, com a inversão de dependência do serviço como única pendência do critério. O marco está no registro de evolução do planejamento.
