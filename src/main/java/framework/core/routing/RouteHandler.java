package framework.core.routing;

import framework.core.Request;
import framework.core.Response;
import jakarta.servlet.ServletException;

import java.io.IOException;

// Contexto: contrato funcional que permite registrar métodos do controller como handlers
// (ex.: `produtoController::index`) sem acoplar o roteador a classes concretas.
@FunctionalInterface
public interface RouteHandler {

    void handle(
            Request request,
            Response response
    ) throws ServletException, IOException;
}