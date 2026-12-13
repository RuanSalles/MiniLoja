
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="domain.entities.Produto" %>
<%@ page import="domain.enums.ProdutoCategoria" %>
<%@ page import="java.util.List" %>

<%
    List<Produto> produtos =
            (List<Produto>) request.getAttribute("produtos");

    ProdutoCategoria[] categorias =
            (ProdutoCategoria[]) request.getAttribute("categorias");

    String erro = (String) request.getAttribute("erro");
    String sucesso = request.getParameter("sucesso");
%>

<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>MiniLoja - Produtos</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-body-tertiary">

<nav class="navbar navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand fw-bold"
           href="<%= request.getContextPath() %>/">
            Mini<span class="text-primary">Loja</span>
        </a>
    </div>
</nav>

<main class="container py-4">

    <div class="mb-4">
        <h1 class="h3 fw-bold">Gerenciamento de Produtos</h1>
        <p class="text-secondary">
            Cadastre e visualize os produtos da sua loja.
        </p>
    </div>

    <!-- MENSAGENS -->

    <% if ("cadastro".equals(sucesso)) { %>
    <div class="alert alert-success">
        Produto cadastrado com sucesso!
    </div>
    <% } else if ("atualizacao".equals(sucesso)) { %>
    <div class="alert alert-success">
        Produto atualizado com sucesso!
    </div>
    <% } else if ("exclusao".equals(sucesso)) { %>
    <div class="alert alert-success">
        Produto excluído com sucesso!
    </div>
    <% } %>

    <% if (erro != null) { %>
    <div class="alert alert-danger">
        <%= erro %>
    </div>
    <% } %>

    <!-- FORMULÁRIO DE CADASTRO -->

    <div class="card shadow-sm mb-4">

        <div class="card-header bg-white">
            <h2 class="h5 mb-0">Cadastrar Produto</h2>
        </div>

        <div class="card-body">

            <form action="<%= request.getContextPath() %>/produtos"
                  method="POST">

                <div class="row g-3">

                    <div class="col-md-6">
                        <label class="form-label">
                            Nome do produto
                        </label>

                        <input type="text"
                               name="nome"
                               class="form-control"
                               placeholder="Ex: Teclado Mecânico"
                               required>
                    </div>

                    <div class="col-md-6">
                        <label class="form-label">
                            Preço
                        </label>

                        <input type="number"
                               name="preco"
                               class="form-control"
                               min="0.01"
                               step="0.01"
                               placeholder="Ex: 199.90"
                               required>
                    </div>

                    <div class="col-md-6">
                        <label class="form-label">
                            Categoria
                        </label>

                        <select name="categoria"
                                class="form-select"
                                required>

                            <option value="">
                                Selecione uma categoria
                            </option>

                            <% if (categorias != null) {
                                for (ProdutoCategoria categoria : categorias) { %>

                            <option value="<%= categoria.name() %>">
                                <%= categoria.name() %>
                            </option>

                            <%  }
                            } %>

                        </select>
                    </div>

                    <div class="col-md-6">
                        <label class="form-label">
                            Descrição
                        </label>

                        <input type="text"
                               name="descricao"
                               class="form-control"
                               placeholder="Descrição do produto"
                               required>
                    </div>

                    <div class="col-12">
                        <button type="submit"
                                class="btn btn-primary">
                            Cadastrar Produto
                        </button>
                    </div>

                </div>

            </form>

        </div>
    </div>

    <!-- LISTAGEM DE PRODUTOS -->

    <div class="card shadow-sm">

        <div class="card-header bg-white">
            <h2 class="h5 mb-0">Produtos cadastrados</h2>
        </div>

        <div class="card-body">

            <div class="table-responsive">

                <table class="table table-hover align-middle">

                    <thead>
                    <tr>
                        <th>Nome</th>
                        <th>Preço</th>
                        <th>Categoria</th>
                        <th>Estoque</th>
                        <th>Descrição</th>
                        <th>Ações</th>
                    </tr>
                    </thead>

                    <tbody>

                    <% if (produtos == null || produtos.isEmpty()) { %>

                    <tr>
                        <td colspan="6"
                            class="text-center text-secondary py-4">
                            Nenhum produto cadastrado.
                        </td>
                    </tr>

                    <% } else { %>

                    <% for (Produto produto : produtos) { %>

                    <tr>

                        <td class="fw-semibold">
                            <%= produto.getNome() %>
                        </td>

                        <td>
                            R$ <%= produto.getPreco() %>
                        </td>

                        <td>
                                    <span class="badge text-bg-secondary">
                                        <%= produto.getCategoria() %>
                                    </span>
                        </td>

                        <td>
                            <%= produto.getQuantidade() %>
                        </td>

                        <td>
                            <%= produto.getDescricao() %>
                        </td>

                        <td>
                            <div class="d-flex gap-2">

                                <!-- EDITAR -->

                                <a href="<%= request.getContextPath() %>/produtos?acao=editar&id=<%= produto.getId() %>"
                                   class="btn btn-sm btn-outline-primary">
                                    Editar
                                </a>

                                <!-- EXCLUIR -->

                                <form action="<%= request.getContextPath() %>/produtos"
                                      method="POST"
                                      onsubmit="return confirm('Deseja realmente excluir este produto?');">

                                    <input type="hidden"
                                           name="acao"
                                           value="excluir">

                                    <input type="hidden"
                                           name="id"
                                           value="<%= produto.getId() %>">

                                    <button type="submit"
                                            class="btn btn-sm btn-danger">
                                        Excluir
                                    </button>

                                </form>

                            </div>
                        </td>

                    </tr>

                    <% } %>

                    <% } %>

                    </tbody>

                </table>

            </div>

        </div>
    </div>

</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
