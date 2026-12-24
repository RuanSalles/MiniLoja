
package framework.core.routing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Contexto: registro e resolução de rotas do framework MVC; compara método HTTP e segmentos do caminho,
// extraindo parâmetros `{nome}` para serem injetados na requisição pelo FrontController.
public class Router {

    // Contexto: ordem de inserção é preservada — a primeira rota que casar é a despachada.
    private final List<Route> routes = new ArrayList<>();

    // Contexto: atalhos para os verbos HTTP suportados no registro de rotas.
    public void get(String path, RouteHandler handler) {
        routes.add(new Route("GET", path, handler));
    }

    public void post(String path, RouteHandler handler) {
        routes.add(new Route("POST", path, handler));
    }

    public void put(String path, RouteHandler handler) {
        routes.add(new Route("PUT", path, handler));
    }

    public void delete(String path, RouteHandler handler) {
        routes.add(new Route("DELETE", path, handler));
    }

    public List<Route> getRoutes() {
        return List.copyOf(routes);
    }

    // Contexto: comparação segmento a segmento; segmentos `{parametro}` capturam o valor correspondente
    // da URL e segmentos fixos precisam ser iguais, retornando null quando não há casamento.
    private RouteMatch matchRoute(Route route, String requestPath) {

        String[] routeSegments = route.getPath().split("/");
        String[] requestSegments = requestPath.split("/");

        if (routeSegments.length != requestSegments.length) {
            return null;
        }

        Map<String, String> parameters = new HashMap<>();

        for (int i = 0; i < routeSegments.length; i++) {

            String routeSegment = routeSegments[i];
            String requestSegment = requestSegments[i];

            // Contexto: extrai o nome do parâmetro entre chaves e guarda o valor do segmento requisitado.
            if (routeSegment.startsWith("{") && routeSegment.endsWith("}")) {

                String parameterName = routeSegment.substring(
                        1,
                        routeSegment.length() - 1
                );

                parameters.put(parameterName, requestSegment);

            } else if (!routeSegment.equals(requestSegment)) {
                return null;
            }
        }

        return new RouteMatch(route, parameters);
    }

    // Contexto: percorre as rotas registradas, filtra por método HTTP (case-insensitive)
    // e retorna o primeiro RouteMatch; null sinaliza 404 no FrontController.
    public RouteMatch match(String method, String path) {

        for (Route route : routes) {

            // Contexto: log de diagnóstico do casamento de rotas durante o aprendizado do roteador.
            System.out.println(
                    "Método recebido: " + method +
                            " | Método registrado: " + route.getMethod() +
                            " | Rota: " + route.getPath()
            );

            if (!route.getMethod().equalsIgnoreCase(method)) {
                continue;
            }

            RouteMatch routeMatch = matchRoute(route, path);

            if (routeMatch != null) {
                return routeMatch;
            }
        }

        return null;
    }
}
