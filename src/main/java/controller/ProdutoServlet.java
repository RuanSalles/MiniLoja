
package controller;

// Contexto: acompanha a mudança de pacote de ProdutoService (application.services) na nova estrutura MVC.
import application.services.ProdutoService;
import domain.entities.Produto;
import domain.enums.ProdutoCategoria;
import infra.repositories.ProdutoRepositoryInMemory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@WebServlet("/produtos")
public class ProdutoServlet extends HttpServlet {

    private ProdutoService produtoService;

    @Override
    public void init() throws ServletException {
        ProdutoRepositoryInMemory repository =
                new ProdutoRepositoryInMemory();

        produtoService = new ProdutoService(repository);
    }


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String acao = request.getParameter("acao");

        // Fluxo de edição

        if ("editar".equals(acao)) {

            String idParametro = request.getParameter("id");

            UUID id;

            // Primeiro: validar o identificador recebido pela URL.
            try {
                id = UUID.fromString(idParametro);
            } catch (IllegalArgumentException | NullPointerException exception) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identificador do produto inválido."
                );
                return;
            }

            // Segundo: buscar o produto.
            Optional<Produto> produto = produtoService.buscarProduto(id);

            if (produto.isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Produto não encontrado."
                );
                return;
            }

            // Terceiro: disponibilizar os dados para o JSP.
            request.setAttribute("produto", produto.get());

            request.setAttribute(
                    "categorias",
                    ProdutoCategoria.values()
            );

            request.getRequestDispatcher("/editar-produto.jsp")
                    .forward(request, response);

            return;
        }

        // Fluxo de listagem
        List<Produto> produtos = produtoService.listarProdutos();

        request.setAttribute("produtos", produtos);

        request.setAttribute(
                "categorias",
                ProdutoCategoria.values()
        );

        request.getRequestDispatcher("/produtos.jsp")
                .forward(request, response);
    }



    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String acao = request.getParameter("acao");

        try {

            // EXCLUSÃO
            if ("excluir".equals(acao)) {

                UUID id = UUID.fromString(
                        request.getParameter("id")
                );

                produtoService.excluirProduto(id);

                response.sendRedirect(
                        request.getContextPath()
                                + "/produtos?sucesso=exclusao"
                );

                return;
            }

            // DADOS COMUNS AO CADASTRO E À ATUALIZAÇÃO
            String nome = request.getParameter("nome");

            BigDecimal preco = new BigDecimal(
                    request.getParameter("preco")
            );

            ProdutoCategoria categoria =
                    ProdutoCategoria.valueOf(
                            request.getParameter("categoria")
                    );

            String descricao = request.getParameter("descricao");

            // ATUALIZAÇÃO
            if ("atualizar".equals(acao)) {

                UUID id = UUID.fromString(
                        request.getParameter("id")
                );

                produtoService.atualizarProduto(
                        id,
                        nome,
                        preco,
                        categoria,
                        descricao
                );

                response.sendRedirect(
                        request.getContextPath()
                                + "/produtos?sucesso=atualizacao"
                );

                return;
            }

            // CADASTRO
            produtoService.cadastrarProduto(
                    nome,
                    preco,
                    categoria,
                    descricao
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/produtos?sucesso=cadastro"
            );

        } catch (RuntimeException exception) {

            request.setAttribute(
                    "erro",
                    exception.getMessage()
            );

            doGet(request, response);
        }
    }



}
