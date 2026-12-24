package domain.entities;

import domain.enums.ProdutoCategoria;
import domain.exceptions.InvalidProductArgumentException;
import domain.exceptions.InvalidProductQuantityException;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Produto {
    private final UUID id;
    private String nome;
    private BigDecimal preco;
    private ProdutoCategoria categoria;
    private String descricao;
    private Integer quantidade;

    // Contexto: cadastro comum gera identidade nova e estoque inicial zerado, delegando ao construtor completo.
    public Produto(
            String nome,
            BigDecimal preco,
            ProdutoCategoria categoria,
            String descricao
    ) {
        this(
                UUID.randomUUID(),
                nome,
                preco,
                categoria,
                descricao,
                0
        );
    }

    // Contexto: construtor privado centraliza as validações e permite reconstituir um produto já existente
    // (preservando id e quantidade) sem expor esses dados como parâmetros do cadastro público.
    private Produto(
            UUID id,
            String nome,
            BigDecimal preco,
            ProdutoCategoria categoria,
            String descricao,
            Integer quantidade
    ) {
        validarNome(nome);
        validarPreco(preco);
        validarCategoria(categoria);
        validarDescricao(descricao);

        this.id = Objects.requireNonNull(id);
        this.nome = nome.trim();
        this.preco = preco;
        this.categoria = categoria;
        this.descricao = descricao;
        this.quantidade = Objects.requireNonNull(quantidade);
    }

    // Contexto: ponto de entrada para reconstruir entidades a partir de persistência/serialização ou testes,
    // reaplicando as mesmas regras de validação do cadastro e mantendo a identidade e o estoque informados.
    public static Produto reconstituir(
            UUID id,
            String nome,
            BigDecimal preco,
            ProdutoCategoria categoria,
            String descricao,
            Integer quantidade
    ) {
        return new Produto(id, nome, preco, categoria, descricao, quantidade);
    }

    private void validarNome(String nome) {
        // Motivação: impedir nome nulo/vazio/espacos; identidade de exibição não pode ser em branco.
        if (nome == null || nome.isBlank()) {
            throw new InvalidProductArgumentException("Nome do produto não pode ser nulo ou vazio");
        }
    }

    private void validarPreco(BigDecimal preco) {
        // Motivação: preco obrigatório e monetário; rejeita nulo e evita valor negativo (regra de domínio inicial).
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductArgumentException("Preço do produto não pode ser nulo ou negativo");
        }
    }

    private void validarCategoria(ProdutoCategoria categoria) {
        // Motivação: categoria define classificação obrigatória do produto (enum), não pode ser ausente.
        Objects.requireNonNull(categoria, "Categoria do produto não pode ser nula");
    }

    private void validarDescricao(String descricao) {
        // Motivação: descricao é campo obrigatório na modelagem atual; evita estado nulo em saídas/serialização simples.
        Objects.requireNonNull(descricao, "Descrição do produto não pode ser nula");
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public ProdutoCategoria getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public UUID getId() {
        return id;
    }

    public void adicionarQuantidade(Integer quantidade) {
        // Motivação: quantidade informada deve existir e ser >= 0; evita NullPointerException e entradas inválidas.
        Objects.requireNonNull(quantidade, "Quantidade não pode ser nula");
        if (quantidade.compareTo(0) < 0) {
            throw new InvalidProductQuantityException("Quantidade inválida");
        }

        this.quantidade += quantidade;
    }

    public void removerQuantidade(Integer quantidade) {
        // Motivação: mesma validação de entrada para operações simétricas e mensagens consistentes.
        Objects.requireNonNull(quantidade, "Quantidade não pode ser nula");
        if (quantidade.compareTo(0) < 0) {
            throw new InvalidProductQuantityException("Quantidade inválida");
        }

        // Motivação: impedir remover mais do que existe ou de estoque já zerado (invariante de estoque não negativo).
        if (this.quantidade.compareTo(0) <= 0 || quantidade.compareTo(this.quantidade) > 0) {
            throw new InvalidProductQuantityException("Não é possível remover quantidade maior que a disponível");
        }
        this.quantidade -= quantidade;
    }

    public void atualizarDados(String nome, BigDecimal preco, ProdutoCategoria categoria, String descricao) {
        // Correção: valida os novos valores antes de alterar o estado do produto.
        validarNome(nome);
        validarPreco(preco);
        validarCategoria(categoria);
        validarDescricao(descricao);
        this.nome = nome.trim();
        this.preco = preco;
        this.categoria = categoria;
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return "Produto{" +
                "ID: " + id +
                ", nome: '" + nome + '\'' +
                ", preco: " + preco +
                ", categoria: " + categoria +
                ", quantidade: " + quantidade +
                ", descrição: " + descricao +
                '}';
    }
}
