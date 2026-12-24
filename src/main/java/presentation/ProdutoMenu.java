package presentation;

// Contexto: acompanha a mudança de pacote de ProdutoService (application.services) na nova estrutura MVC.
import application.services.ProdutoService;
import domain.entities.Produto;
import domain.enums.ProdutoCategoria;
import domain.exceptions.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class ProdutoMenu {
    private final Scanner scanner;
    private ProdutoService produtoService;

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
                case 1:
                    cadastrar();
                    break;
                case 2:
                    // Correção: leitura de UUID reaproveitada da busca para a atualização.
                    buscarProduto(lerId());
                    break;
                case 3:
                    listarProdutos();
                    break;
                case 4:
                    // Correção: opção 4 passou a chamar o fluxo de atualização.
                    atualizarProduto();
                    break;
                case 5:
                    excluirProduto();
                    break;
                // Correção: opção 0 encerra o menu sem cair no default.
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida. Digite uma opção válida: ");
                    break;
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

    // Correção: repete a leitura até o UUID ser válido, evitando encerrar o menu.
    private UUID lerId() {
        while (true) {
            System.out.println("Digite o identificador do produto");
            String valor = scanner.nextLine();
            try {
                return UUID.fromString(valor);
            } catch (IllegalArgumentException e) {
                System.out.println("Identificador inválido. Digite um UUID válido.");
            }
        }
    }

    private void buscarProduto(UUID id) {
        produtoService.buscarProduto(id)
                .ifPresentOrElse(
                        produto -> System.out.println(produto),
                        () -> System.out.println("Produto não encontrado.")
                );
    }

    private void atualizarProduto() {

        // Correção: usa a leitura validada de UUID em vez de converter diretamente.
        UUID id = lerId();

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

        // Correção: chama o service diretamente, sem lambda sobre variáveis reatribuídas.
        try {
            produtoService.atualizarProduto(id, nome, preco, categoria, descricao);
            System.out.println("Produto atualizado com sucesso!");
        } catch (ProductNotFoundException e) {
            System.out.println("Produto não encontrado");
        }
    }

    // Correção: imprime os produtos retornados pelo service; antes o retorno era descartado.
    private void listarProdutos() {
        List<Produto> produtos = produtoService.listarProdutos();
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            produtos.forEach(System.out::println);
        }
    }

    // Correção: captura a exceção de produto inexistente para não encerrar o menu.
    private void excluirProduto() {

        UUID id = lerId();
        try {
            produtoService.excluirProduto(id);
            System.out.println("Produto excluído com sucesso!");
        } catch (ProductNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }


}
