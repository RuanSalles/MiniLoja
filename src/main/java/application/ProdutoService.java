package application;

import domain.entities.Produto;
import domain.enums.ProdutoCategoria;
import domain.exceptions.ProductNotFoundException;
import infra.repositories.ProdutoRepositoryInMemory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ProdutoService {
    ProdutoRepositoryInMemory produtoRepository;

    public ProdutoService(ProdutoRepositoryInMemory produtoRepository) {
        this.produtoRepository = produtoRepository;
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
