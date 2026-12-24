
package framework.core;

import application.mappers.ProdutoMapper;
import application.services.ProdutoService;
import controller.ProdutoController;
import framework.core.routing.Route;
import framework.core.routing.RouteMatch;
import framework.core.routing.Router;
import infra.repositories.ProdutoRepository;
import infra.repositories.ProdutoRepositoryInMemory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// Contexto: padrão Front Controller da nova camada MVC; único ponto de entrada para `/app/*`,
// concentrando a composição de dependências e o despacho das rotas (convive com `/produtos` JSP).
@WebServlet(urlPatterns = "/app/*", loadOnStartup = 1)
public class FrontController extends HttpServlet {

    // Contexto: tabela de rotas compartilhada entre todas as requisições do servlet.
    private final Router router = new Router();

    private ProdutoController produtoController;

    // Contexto: inicialização eager (loadOnStartup = 1) monta a cadeia Repositório → Service → Mapper → Controller
    // e registra os endpoints antes de atender a primeira requisição; estado permanece em memória.
    @Override
    public void init() throws ServletException {

        // 1. Cria a implementação concreta do repositório
        ProdutoRepository produtoRepository =
                new ProdutoRepositoryInMemory();

        // 2. Injeta o repositório no Service
        ProdutoService produtoService =
                new ProdutoService(produtoRepository);

        // 3. Cria o Mapper
        ProdutoMapper produtoMapper = new ProdutoMapper();

        // 4. Injeta Service e Mapper no Controller
        produtoController = new ProdutoController(
                produtoService,
                produtoMapper
        );

        // 5. Registra as rotas (method references do controller como RouteHandler)
        router.get("/produtos", produtoController::index);
        router.get("/produtos/{id}", produtoController::show);
        router.post("/produtos", produtoController::store);

        // Contexto: diagnóstico das rotas registradas e detecção de parâmetros `{...}` no boot.
        for (Route route : router.getRoutes()) {
            System.out.println(
                    route.getPath() + " possui parâmetros? "
                            + route.hasParameters()
            );
        }
    }

    // Contexto: intercepta GET/POST/etc. de `/app/*`, resolve a rota pelo método HTTP + pathInfo
    // e delega ao handler correspondente; antes retornava 501 com método e caminho.
    @Override
    protected void service(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException, ServletException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain;charset=UTF-8");

        String httpMethod = request.getMethod();
        String requestPath = request.getPathInfo();

        // Contexto: casamento por método e segments da URL; `null` indica rota não registrada.
        RouteMatch routeMatch = router.match(
                httpMethod,
                requestPath
        );

        // Contexto: nenhuma rota casou → 404 em texto simples, sem invocar controller.
        if (routeMatch == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().println("404 - Route not found");
            return;
        }

        Route route = routeMatch.getRoute();

        // Contexto: parâmetros extraídos da URL (ex.: `{id}`) viram atributos da requisição
        // para serem lidos pelo controller via `Request.route(...)`.
        routeMatch.getParameters().forEach(request::setAttribute);

        // Contexto: status padrão 200; handlers podem sobrescrevê-lo (201/400/404) via `Response.status(...)`.
        response.setStatus(HttpServletResponse.SC_OK);

        // Contexto: adapta os objetos do servlet para a API própria do framework (Request/Response).
        Request frameworkRequest = new Request(request);
        Response frameworkResponse = new Response(response);

        // Contexto: execução efetiva do método do controller associado à rota.
        route.getHandler().handle(
                frameworkRequest,
                frameworkResponse
        );
    }
}
