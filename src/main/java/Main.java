// Contexto: ProdutoService foi movido para `application.services`; imports não usados foram removidos.
import application.services.ProdutoService;
import infra.repositories.ProdutoRepositoryInMemory;
import presentation.Menu;
import presentation.ProdutoMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        ProdutoRepositoryInMemory produtoRepository = new ProdutoRepositoryInMemory();
        ProdutoService produtoService = new ProdutoService(produtoRepository);
        Scanner scanner = new Scanner(System.in);

        ProdutoMenu produtoMenu = new ProdutoMenu(scanner, produtoService);
        Menu menuPrincipal = new Menu(scanner, produtoMenu);

        menuPrincipal.executar();

    }
}
