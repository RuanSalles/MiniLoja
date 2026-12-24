package framework.core;

import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

// Contexto: fachada sobre HttpServletResponse com serialização JSON via Jackson (jackson-databind),
// permitindo que o controller responda sem manipular diretamente o servlet.
public class Response {

    private final HttpServletResponse response;

    // Contexto: ObjectMapper serializa DTOs/records e Map diretamente no corpo da resposta.
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Response(HttpServletResponse response) {
        this.response = response;
    }

    // Contexto: permite ao controller ajustar o status HTTP (201, 400, 404, ...).
    public void status(int statusCode) {
        response.setStatus(statusCode);
    }

    public void send(String content) throws IOException {
        response.getWriter().write(content);
    }

    public void redirect(String location) throws IOException {
        response.sendRedirect(location);
    }

    // Contexto: JSON já pronto (ex.: mensagens de erro construídas com Map.of).
    public void json(String content) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(content);
    }

    // Contexto: serialização automática de objetos (List<ProdutoResponse>, ProdutoResponse) com UTF-8.
    public void json(Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), data);
    }

    // Contexto: constantes de status HTTP usadas pelos controllers, evitando números soltos no código.
    public static final int OK = 200;
    public static final int CREATED = 201;
    public static final int NO_CONTENT = 204;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int UNPROCESSABLE_CONTENT = 422;
    public static final int INTERNAL_SERVER_ERROR = 500;
}