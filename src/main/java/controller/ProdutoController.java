
package controller;

import application.dto.response.ProdutoResponse;
import application.mappers.ProdutoMapper;
import application.services.ProdutoService;
import domain.entities.Produto;
import domain.enums.ProdutoCategoria;
import framework.core.Request;
import framework.core.Response;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Contexto: controller do roteamento MVC (`/app/*`); recebe Request/Response do framework,
// delega regras ao ProdutoService e devolve JSON por meio do ProdutoMapper/Response.
public class ProdutoController {

    private final ProdutoService produtoService;
    private final ProdutoMapper produtoMapper;

    // Contexto: dependências injetadas pelo FrontController em `init()` (composition root), sem instanciar repositório.
    public ProdutoController(
            ProdutoService produtoService,
            ProdutoMapper produtoMapper
    ) {
        this.produtoService = produtoService;
        this.produtoMapper = produtoMapper;
    }

    // Contexto: GET /app/produtos → lista todos os produtos convertidos para DTO e serializados em JSON.
    public void index(
            Request request,
            Response response
    ) throws IOException {

        List<ProdutoResponse> produtos = produtoService
                .listarProdutos()
                .stream()
                .map(produtoMapper::toResponse)
                .toList();

        response.json(produtos);
    }


    // Contexto: GET /app/produtos/{id} → lê o parâmetro de rota injetado pelo router e retorna 400/404/200 em JSON.
    public void show(
            Request request,
            Response response
    ) throws IOException {

        UUID id;

        // Contexto: o parâmetro `{id}` foi injetado como atributo da requisição pelo Router/FrontController.
        try {
            id = UUID.fromString(request.route("id"));
        } catch (IllegalArgumentException exception) {
            response.status(Response.BAD_REQUEST);
            response.json(
                    java.util.Map.of("erro", "UUID inválido")
            );
            return;
        }

        Produto produto = produtoService
                .buscarProduto(id)
                .orElse(null);

        // Contexto: ausência de produto é tratada como 404 em JSON, sem lançar exceção até a view/API.
        if (produto == null) {
            response.status(Response.NOT_FOUND);
            response.json(
                    java.util.Map.of("erro", "Produto não encontrado")
            );
            return;
        }

        response.json(produtoMapper.toResponse(produto));
    }


    // Contexto: POST /app/produtos → valida a entrada e responde 201 com o produto criado.
    // Ressalva: preço, categoria e descrição ainda são fixos para teste da serialização; a extração completa do corpo
    // da requisição fica para a evolução seguinte.
    public void store(
            Request request,
            Response response
    ) throws IOException {

        String nome = request.input("nome");

        Produto produto = produtoService.cadastrarProduto(
                nome,
                new BigDecimal("2999.90"),
                ProdutoCategoria.ELETRONICO,
                "Produto criado para teste de serialização"
        );

        ProdutoResponse produtoResponse = produtoMapper.toResponse(produto);

        // Contexto: sucesso na criação retorna 201 (Created) com o DTO serializado.
        response.status(Response.CREATED);
        response.json(produtoResponse);
    }
}
