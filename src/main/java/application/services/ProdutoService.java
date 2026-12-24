
package application.services;

import domain.entities.Produto;
import domain.enums.ProdutoCategoria;
import domain.exceptions.ProductNotFoundException;
import infra.repositories.ProdutoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

// Contexto: movido de `application` para `application.services` para alinhar o código à organização
// em camadas do planejamento; continua dependendo apenas da interface ProdutoRepository.
public class ProdutoService {

    // Motivação: encapsular a dependência na interface (inversão de dependência) e torná-la imutável após a construção.
    private final ProdutoRepository produtoRepository;

    // Motivação: falhar cedo caso o repositório não seja informado, evitando NullPointerException nos métodos de negócio.
    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = Objects.requireNonNull(
                produtoRepository,
                "Repositório de produtos não pode ser nulo"
        );
    }

    // Contexto: cria a entidade (que valida os dados e gera o UUID) e a entrega ao repositório, sem conhecer a implementação.
    public Produto cadastrarProduto(
            String nome,
            BigDecimal preco,
            ProdutoCategoria categoria,
            String descricao
    ) {

        Produto produto = new Produto(
                nome,
                preco,
                categoria,
                descricao
        );

        produtoRepository.salvar(produto);

        return produto;
    }

    // Contexto: expõe a busca como Optional para que a apresentação (menu ou controller) decida como tratar a ausência.
    public Optional<Produto> buscarProduto(UUID id) {
        return produtoRepository.buscarPorId(id);
    }

    // Contexto: lista os produtos para o menu CLI e para o endpoint GET /app/produtos.
    public List<Produto> listarProdutos() {
        return produtoRepository.buscarTodos();
    }

    // Contexto: busca centralizada no serviço, com exceção de domínio para ID inexistente, antes de revalidar e atualizar.
    public void atualizarProduto(
            UUID id,
            String nome,
            BigDecimal preco,
            ProdutoCategoria categoria,
            String descricao
    ) {

        Produto produto = produtoRepository
                .buscarPorId(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Produto não encontrado"
                        )
                );

        produto.atualizarDados(
                nome,
                preco,
                categoria,
                descricao
        );

        produtoRepository.atualizar(produto);
    }

    // Contexto: mesma regra de "produto não encontrado" da atualização, garantindo mensagem consistente entre fluxos.
    public void excluirProduto(UUID id) {

        Produto produto = produtoRepository
                .buscarPorId(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Produto não encontrado"
                        )
                );

        produtoRepository.excluir(produto);
    }
}
