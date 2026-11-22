package presentation;

import application.ProdutoService;
import domain.entities.Produto;
import domain.enums.ProdutoCategoria;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.UUID;

public class ProdutoMenu {
    private final Scanner scanner;
    private ProdutoService produtoService;
    private String valor;

    public ProdutoMenu(Scanner scanner, ProdutoService produtoService) {
        this.scanner = scanner;
        this.produtoService = produtoService;
    }

    public void executar() {
        int opcao;

        do {
            System.out.println("\n====PRODUTOS====");
            System.out.println("1 - Cadastrar Produto");
            System.out.println("2 - Buscar Produto");
            System.out.println("3 - Listar Produtos");
            System.out.println("4 - Atualizar Produto");
            System.out.println("5 - Excluir Produto");
            System.out.println("0 - Voltar");

            System.out.println("Escolha: ");
            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1: cadastrar(); break;
                case 2: {
                    UUID id;
                    while (true) {
                        System.out.println("Digite o identificador do produto");
                        valor = scanner.nextLine();
                        try {
                            id = UUID.fromString(valor);
                            break;
                        } catch (IllegalArgumentException e) {
                            System.out.println("Identificador inválido. Digite um UUID válido.");
                        }
                    }
                    buscarProduto(id);
                    break;
                }
            }

        } while (opcao != 0);
    }


    private void cadastrar() {

        String nome;

        System.out.println("Nome: ");
        do {
            nome = scanner.nextLine();

            if (nome.isBlank()) {
                System.out.println("Nome inválido. Digite um nome válido.");
            }
        } while (nome.isBlank());


        BigDecimal preco;

        System.out.println("Preço: ");
        while (true) {
            String valor = scanner.nextLine();

            try {
                if (valor.isBlank()) {
                    throw new NumberFormatException();
                }

                preco = new BigDecimal(valor);

                if (preco.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Preço inválido. Digite um valor maior que zero.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Preço inválido. Digite um valor numérico válido.");
            }
        }


        String descricao;

        System.out.println("Descrição: ");
        do {
            descricao = scanner.nextLine();

            if (descricao.isBlank()) {
                System.out.println("Descrição inválida. Digite uma descrição válida.");
            }
        } while (descricao.isBlank());


        System.out.println("Categorias Disponíveis:");

        for (ProdutoCategoria categoria : ProdutoCategoria.values()) {
            System.out.println(categoria);
        }

        ProdutoCategoria categoria;

        while (true) {
            System.out.println("Categoria: ");

            String valor = scanner.nextLine();

            try {
                categoria = ProdutoCategoria.valueOf(valor.toUpperCase());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Categoria inválida. Digite uma categoria disponível.");
            }
        }


        Produto produto = produtoService.cadastrarProduto(
                nome,
                preco,
                categoria,
                descricao
        );

        System.out.println("Produto cadastrado com sucesso!");
        System.out.println(produto);
    }

    private void buscarProduto(UUID id) {
        produtoService.buscarProduto(id)
                .ifPresentOrElse(
                        produto -> System.out.println(produto),
                        () -> System.out.println("Produto não encontrado.")
                );
    }

}
