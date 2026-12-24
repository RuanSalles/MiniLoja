package framework.core.routing;

// Contexto: imutável; representa o cadastro de uma rota (método HTTP, padrão de caminho e handler).
public class Route {

    private final String method;
    private final String path;
    private final RouteHandler handler;

    public Route(String method, String path, RouteHandler handler) {
        this.method = method;
        this.path = path;
        this.handler = handler;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public RouteHandler getHandler() {
        return handler;
    }

    // Contexto: identifica rotas com parâmetros dinâmicos (`/produtos/{id}`) usadas no diagnóstico do boot.
    public boolean hasParameters() {
        return path.contains("{") && path.contains("}");
    }
}