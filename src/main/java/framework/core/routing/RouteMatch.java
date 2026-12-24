package framework.core.routing;

import java.util.Map;

// Contexto: resultado do casamento de uma requisição com uma rota: a rota encontrada
// e os valores extraídos dos segmentos dinâmicos (`{id}` → valor da URL).
public class RouteMatch {

    private final Route route;
    private final Map<String, String> parameters;

    public RouteMatch(Route route, Map<String, String> parameters) {
        this.route = route;
        this.parameters = parameters;
    }

    public Route getRoute() {
        return route;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }
}