package presentation;

import java.util.Scanner;

public class Menu {
    private final Scanner scanner;
    private ProdutoMenu produtoMenu;

    public Menu(Scanner scanner, ProdutoMenu produtoMenu) {
        this.scanner = scanner;
        this.produtoMenu = produtoMenu;
    }

    public void executar() {
        int opcao;

        do {
            System.out.println("\n====MINILOJA====");
            System.out.println("1 - Produtos");
            System.out.println("0 - Sair");
            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 0:
                    System.out.println("Obrigado pela preferência!");
                    System.out.println("Saindo da loja!");
                    break;
                case 1:
                    produtoMenu.executar();
                    break;
                default:
                    System.out.println("Opção inválida! Tente novamente");
            }

        } while (opcao != 0);
    }
}
