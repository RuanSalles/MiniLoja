<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDateTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="domain.enums.ProdutoCategoria" %>
<%
    String dataHoraAtual = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    String versaoJava = System.getProperty("java.version");
    String servidor = application.getServerInfo();
    ProdutoCategoria[] categorias = ProdutoCategoria.values();
%>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>MiniLoja - Painel Inicial</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/dist/css/bootstrap.min.css"
          rel="stylesheet"
          integrity="sha384-yEPZ7jP9S0QKiUQ0m3jjsO4ProIW7wvR9gXkI7JOGa2XVsw53Yke2bsdkBbjmmiX"
          crossorigin="anonymous">
</head>
<body class="bg-body-tertiary">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark border-bottom border-primary border-3">
    <div class="container">
        <a class="navbar-brand fw-bold" href="<%= request.getContextPath() %>/">
            Mini<span class="text-primary">Loja</span>
        </a>
        <span class="badge rounded-pill text-bg-secondary">Tomcat + JSP ativos</span>
    </div>
</nav>

<main class="container py-4">
    <div class="p-4 p-md-5 mb-4 bg-white border rounded-3 shadow-sm">
        <h1 class="h2 fw-bold mb-2">Bem-vindo à MiniLoja</h1>
        <p class="text-body-secondary mb-0">
            Sistema comercial modular em Java 21, evoluindo da interface de terminal para a camada Web com JSP e Servlets.
        </p>
    </div>

    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-4 g-3 mb-4">
        <div class="col">
            <a href="<%= request.getContextPath() %>/produtos"
               class="card h-100 shadow-sm text-decoration-none text-reset">
                <div class="card-body d-flex flex-column justify-content-between">
                    <div>
                        <h2 class="h5 card-title">Produtos</h2>
                        <p class="card-text text-body-secondary small">
                            Cadastro, listagem, consulta por ID, atualização e remoção de produtos em memória.
                        </p>
                    </div>
                    <span class="badge text-bg-primary align-self-start">Acessar produtos &rarr;</span>
                </div>
            </a>
        </div>

        <div class="col">
            <div class="card h-100 shadow-sm">
                <div class="card-body d-flex flex-column justify-content-between">
                    <div>
                        <h2 class="h5 card-title">Estoque</h2>
                        <p class="card-text text-body-secondary small">
                            Controle de quantidades disponíveis e validação de movimentações.
                        </p>
                    </div>
                    <span class="badge text-bg-warning align-self-start">Planejado</span>
                </div>
            </div>
        </div>

        <div class="col">
            <div class="card h-100 shadow-sm">
                <div class="card-body d-flex flex-column justify-content-between">
                    <div>
                        <h2 class="h5 card-title">Carrinho &amp; Vendas</h2>
                        <p class="card-text text-body-secondary small">
                            Montagem de carrinho, aplicação de descontos e simulação de pagamento.
                        </p>
                    </div>
                    <span class="badge text-bg-warning align-self-start">Planejado</span>
                </div>
            </div>
        </div>

        <div class="col">
            <div class="card h-100 shadow-sm">
                <div class="card-body d-flex flex-column justify-content-between">
                    <div>
                        <h2 class="h5 card-title">Recibos</h2>
                        <p class="card-text text-body-secondary small">
                            Emissão de comprovante de venda ao concluir transações.
                        </p>
                    </div>
                    <span class="badge text-bg-warning align-self-start">Planejado</span>
                </div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-body">
            <h3 class="h6 fw-bold mb-3">Categorias carregadas do domínio (<code>ProdutoCategoria</code>)</h3>
            <div class="d-flex flex-wrap gap-2">
                <% for (ProdutoCategoria categoria : categorias) { %>
                    <span class="badge text-bg-light border text-dark fs-6 fw-semibold px-3 py-2">
                        <%= categoria.name() %>
                    </span>
                <% } %>
            </div>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <h3 class="h6 fw-bold mb-3">Ambiente de Execução</h3>
            <div class="row g-3 small text-body-secondary">
                <div class="col-6 col-md-3">
                    <strong class="d-block text-body">Servidor</strong>
                    <%= servidor %>
                </div>
                <div class="col-6 col-md-3">
                    <strong class="d-block text-body">Java</strong>
                    <%= versaoJava %>
                </div>
                <div class="col-6 col-md-3">
                    <strong class="d-block text-body">Última renderização</strong>
                    <%= dataHoraAtual %>
                </div>
                <div class="col-6 col-md-3">
                    <strong class="d-block text-body">Contexto Web</strong>
                    <%= request.getContextPath() %>
                </div>
            </div>
        </div>
    </div>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-WyOxWvTyr1QaMPfiPJSv76iReVthorl5uWlFtZPyK0IEB0hGzo9y5Bp9mYanr8Bu"
        crossorigin="anonymous"></script>
</body>
</html>
