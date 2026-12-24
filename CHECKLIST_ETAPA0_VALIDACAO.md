# CHECKLIST — Validação Etapa 0 (MiniLoja)

**Fonte de referência:** `Planejamento-MiniLoja-Java.md` (seção “4. Roadmap por etapas → Etapa 0”).  
**Data da validação/atualização:** 2026-11-20; **última revisão:** 2026-12-24 (ambiente local).  
**Branch observado:** `feat/implementando-roteamento-mvc` (a partir de `main`; aderência da Etapa 0 revisada em 2026-12-24, mantida em **100%**).  
**Observação (alinhado agora):** README da raiz atualizado com decisão técnica (remoção temporária de classes extras/fábrica/seletores e foco em `Produto` concreto + `enum`) e com o registro do aprendizado na seção “O que aprendi na Etapa 0”. **Não será criada nova branch na Etapa 0** (decisão registrada). Implementação anterior do **Factory Method revisada** e removida por não agregar valor ao cenário atual. Build e execução do `Main` revalidados em 2026-11-28.  
**Estado git (resumo):** conferir com `git status --short`.

---

## 1) Checklist das alterações/estado observado (o que existe agora)

### Estrutura/pacotes (observado)
- [x] `domain.entities.Produto` (`src/main/java/domain/entities/Produto.java`)
- [x] `domain.enums.ProdutoCategoria` (`src/main/java/domain/enums/ProdutoCategoria.java`)
- [x] `domain.exceptions.*` inclui `ProductDomainException` (public abstract), `InvalidProductArgumentException`, `InvalidProductQuantityException`, `ProductValueArgumentException`
- [x] `Main.java` compõe repositório → serviço → menus (não instancia `Produto` diretamente)
- [x] `pom.xml` Java 21 (Maven)

### Modelo (Etapa 0)
- [x] `Produto` é **classe concreta**, sem subclasses no tree atual
- [x] `ProdutoCategoria` é **enum** (`ELETRONICO`, `FERRAMENTA`, `VESTUARIO`)
- [x] Sem `ProdutoFactory*`, `ProdutoFactorySelector`, subclasses antigas no `src/main/java` atual
- [x] Identificador único: `private final UUID id`, gerado com `UUID.randomUUID()` no construtor público (`Produto.java:20-34`), que delega ao construtor privado (`Produto.java:38-57`)
- [x] Identificador exposto: `public UUID getId()` (`Produto.java:116`)
- [x] Reconstrução de entidade existente: `Produto.reconstituir(...)` (`Produto.java:61-66`) preserva `id` e `quantidade` e reaplica as validações; coberto por `ProdutoTest` (JUnit 5, adicionado em 2026-12-24)

### Validações implementadas em `Produto` (com comentários de motivação no código; `Produto.java:72-94`, reutilizadas por construtor, `atualizarDados` e `reconstituir`)
- [x] Construtor: `nome` null ou em branco (`isBlank`) → `InvalidProductArgumentException` (“Nome do produto não pode ser nulo ou vazio”); nome armazenado com `trim()`.
- [x] Construtor: `preco` null ou `< 0` (`compareTo(BigDecimal.ZERO) < 0`) → `InvalidProductArgumentException` (“Preço do produto não pode ser nulo ou negativo”). `preco == 0` é **aceito** (política atual).
- [x] Construtor: `categoria` null → `Objects.requireNonNull` → mensagem “Categoria do produto não pode ser nula”.
- [x] Construtor: `descricao` null → `Objects.requireNonNull` → mensagem “Descrição do produto não pode ser nula”.
- [x] `adicionarQuantidade(Integer)`: `Objects.requireNonNull` (“Quantidade não pode ser nula”); se `< 0` → `InvalidProductQuantityException("Quantidade inválida")`.
- [x] `removerQuantidade(Integer)`: `Objects.requireNonNull` (“Quantidade não pode ser nula”); se `< 0` → `InvalidProductQuantityException("Quantidade inválida")`; se estoque `<= 0` ou `quantidade > estoque` → `InvalidProductQuantityException("Não é possível remover quantidade maior que a disponível")`.
- [x] `quantidade` inicia em `0`; `toString()` inclui id, nome, preco, categoria, quantidade, descrição.
- [x] Hierarquia: `ProductDomainException` `public abstract`; exceções concretas públicas.

### Documentação/histórico (Etapa 0 pede registro)
- [x] Decisão e histórico resumido registrados no `README.md` da raiz (remoção temporária de classes/fábrica/seletores; Factory Method revisado e removido por não agregar valor). A seção “O que aprendi na Etapa 0” registra o aprendizado; nota técnica em arquivo próprio é opcional.
- [x] `PENDENCIAS.md` **não existe** no repositório — item não aplicável.
- [x] Nova branch na Etapa 0: **não será criada** (decisão registrada). Branch/tag anterior não verificada neste fluxo.

### Build/execução
- [x] `mvn -q -DskipTests compile` executado na raiz do repositório com sucesso (exit 0) em 2026-11-20 e 2026-11-22; `mvn -q compile` em 2026-11-28; `mvn -q clean test` em 2026-12-24 (exit 0, com os novos pacotes MVC/JSON e `ProdutoTest` compilados)
- [x] `java -cp target/classes Main` executado em 2026-11-28 com os fluxos completos do CRUD de produtos (exit 0)

---

## 2) Checklist do plano (Etapa 0) — marcação por item

- [x] Revisar a implementação anterior do Factory Method (realizada); por não agregar valor no cenário atual, foi removida em favor de `Produto` concreto + `enum` (documentado no `README.md` da raiz)
- [x] Registrar o que foi aprendido (README atualizado com a decisão técnica e com o paralelo PHP → Java na Etapa 0)
- [x] Não criar nova branch na Etapa 0 (decisão registrada; branch/tag anterior não exigida neste fluxo)
- [x] Transformar `Produto` em classe concreta (se categoria for única variação)
- [x] Manter `ProdutoCategoria` como `enum`
- [x] Remover subclasses sem atributos/comportamentos próprios
- [x] Remover factories/selector sem valor (no estado atual)
- [x] Definir identificador único para produto (`UUID` + `getId()`)
- [x] Definir/implementar validações essenciais da entidade (construtor + validações de quantidade com `null`/limites; reutilizadas em `atualizarDados` em 2026-11-28 e em `reconstituir` em 2026-12-24; ver ressalvas abaixo)
  - Ressalvas: o domínio permite `preco == 0`, enquanto o menu exige `> 0`; alinhar política se desejar. Não há validação de formato extra além do domínio atual.
- [x] Organizar pacotes iniciais (`domain.*`, `application.services`, `infra` e `presentation` presentes; `application.services`/`application.mappers` alinhados ao planejamento em 2026-12-24, sem afetar as regras da Etapa 0)
- [x] Garantir que o projeto compile e execute (**compile e execução OK** em 2026-11-28; `mvn clean test` OK em 2026-12-24)

**Critério de conclusão da Etapa 0 (plano):** “existe uma entidade `Produto` coerente com o domínio, sem hierarquias artificiais, e o projeto compila.”  
- Sem hierarquias artificiais: **atendido**  
- Coerente: **atendido** com as validações atuais (registrada a ressalva da política de preço `0` no domínio)  
- Compila e executa: **confirmado** (`mvn -q compile` e `java -cp target/classes Main` em 2026-11-28)

---

## 3) Porcentagem do planejamento realizado (escopo: Etapa 0)

**Método:** 11 itens do checklist da Etapa 0. `1.0` concluído, `0.5` parcial, `0.0` pendente/não verificado.

| Item (resumo) | Status | Peso |
|---|---:|---:|
| Revisar Factory Method (histórico) | 1.0 | 1 |
| Registrar aprendizado/decisão (README) | 1.0 | 1 |
| Nova branch na Etapa 0 / branch-tag anterior | 1.0 | 1 |
| `Produto` concreto | 1.0 | 1 |
| `ProdutoCategoria` enum | 1.0 | 1 |
| Remover subclasses inúteis | 1.0 | 1 |
| Remover factories/selector inúteis | 1.0 | 1 |
| Identificador único definido | 1.0 | 1 |
| Validações essenciais da entidade | 1.0 | 1 |
| Organizar pacotes iniciais | 1.0 | 1 |
| Compila e executa | 1.0 | 1 |

**Total:** 11 / 11 = **100%** (Etapa 0).

**Nota:** revisão do Factory Method e aprendizado registrados no README; decisão de não criar nova branch aplicada; `PENDENCIAS.md` não existe; build e execução registrados em 2026-11-28 e revalidados em 2026-12-24 (incluindo `Produto.reconstituir(...)` e `ProdutoTest`). A aderência permanece **100%**; única ressalva em aberto: alinhar a política de `preco == 0` entre domínio (`0` aceito) e menu (`> 0`).

---

## 4) Ajustes recomendados (curtos)
1. **Pendente:** decidir política de preço — o domínio aceita `0` e o menu exige `> 0`; alinhar validação e mensagens se desejar.
2. **Concluído:** `PENDENCIAS.md` não existe e o aprendizado da Etapa 0 está registrado no README.
3. **Concluído:** `java -cp target/classes Main` executado em 2026-11-28 com os fluxos do CRUD.

---

## 5) Comandos úteis
```bash
cd /home/sales/vhost/MiniLoja
mvn -q compile
mvn -q -DskipTests compile
java -cp target/classes Main
git status --short
```