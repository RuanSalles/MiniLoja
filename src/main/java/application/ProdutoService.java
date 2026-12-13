package application;

import domain.entities.Produto;
import domain.enums.ProdutoCategoria;
import domain.exceptions.ProductNotFoundException;
import infra.repositories.ProdutoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class ProdutoService {
    // Motivação: encapsular a dependência na interface (inversão de dependência) e torná-la imutável após a construção.
    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        // Motivação: falhar cedo caso o repositório não seja informado, evitando NullPointerException nos métodos de negócio.
        this.produtoRepository = Objects.requireNonNull(produtoRepository, "Repositório de produtos não pode ser nulo");
    }

    public Produto cadastrarProduto(String nome, BigDecimal preco, ProdutoCategoria categoria, String descricao) {
        Produto produto = new Produto(nome, preco, categoria, descricao);
        produtoRepository.salvar(produto);

        return produto;
    }

    public Optional<Produto> buscarProduto(UUID id) {
        Optional<Produto> produto = produtoRepository.buscarPorId(id);
        return produto;
    }

    public void atualizarProduto(UUID id, String nome, BigDecimal preco, ProdutoCategoria categoria, String descricao) {
        // Correção: busca centralizada no service, com mensagem de erro grafada corretamente.
        Produto produto = produtoRepository.buscarPorId(id).orElseThrow(() -> new ProductNotFoundException("Produto não encontrado"));
        produto.atualizarDados(nome, preco, categoria, descricao);
        produtoRepository.atualizar(produto);
    }

    public List<Produto> listarProdutos() {
        return produtoRepository.buscarTodos();
    }

    public void excluirProduto(UUID id) {
        Produto produto = produtoRepository.buscarPorId(id).orElseThrow(() -> new ProductNotFoundException("Produto não encontrado"));
        produtoRepository.excluir(produto);
    }
}
