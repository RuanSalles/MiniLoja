package framework.core;

import jakarta.servlet.http.HttpServletRequest;

// Contexto: fachada sobre HttpServletRequest para isolar os controllers da API do servlet;
// criada pelo FrontController a cada requisição.
public class Request {

    private final HttpServletRequest request;

    public Request(HttpServletRequest request) {
        this.request = request;
    }

    // Contexto: lê parâmetros de rota (`{id}`) injetados como atributos pelo FrontController.
    public String route(String parameter) {
        return (String) request.getAttribute(parameter);
    }

    // Contexto: lê parâmetros da query string (ex.: `?acao=editar`).
    public String query(String parameter) {
        return request.getParameter(parameter);
    }

    // Contexto: lê campos enviados no formulário/corpo da requisição (ex.: `nome` no POST).
    public String input(String parameter) {
        return request.getParameter(parameter);
    }

    // Contexto: expõe método HTTP e caminho sem depender diretamente de HttpServletRequest no controller.
    public String method() {
        return request.getMethod();
    }

    public String path() {
        return request.getPathInfo();
    }

    public String header(String name) {
        return request.getHeader(name);
    }
}