
<%@ page import="domain.entities.Produto" %>
<%@ page import="domain.enums.ProdutoCategoria" %>

<%
    Produto produto = (Produto) request.getAttribute("produto");
    ProdutoCategoria[] categorias =
            (ProdutoCategoria[]) request.getAttribute("categorias");
%>

<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Editar Produto</title>
    <link
            href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
            rel="stylesheet"
    >
</head>
<body class="container py-5">

<h1>Editar Produto</h1>

<form action="<%= request.getContextPath() %>/produtos"
      method="POST">

    <input type="hidden" name="acao" value="atualizar">

    <input type="hidden"
           name="id"
           value="<%= produto.getId() %>">

    <div class="mb-3">
        <label class="form-label">Nome</label>
        <input type="text"
               name="nome"
               class="form-control"
               value="<%= produto.getNome() %>"
               required>
    </div>

    <div class="mb-3">
        <label class="form-label">Preço</label>
        <input type="number"
               name="preco"
               class="form-control"
               step="0.01"
               min="0.01"
               value="<%= produto.getPreco() %>"
               required>
    </div>

    <div class="mb-3">
        <label class="form-label">Categoria</label>

        <select name="categoria" class="form-select" required>

            <% for (ProdutoCategoria categoria : categorias) { %>

            <option
                    value="<%= categoria.name() %>"
                    <%= categoria == produto.getCategoria()
                            ? "selected" : "" %>>

                <%= categoria %>

            </option>

            <% } %>

        </select>
    </div>

    <div class="mb-3">
        <label class="form-label">Descrição</label>

        <textarea name="descricao"
                  class="form-control"
                  rows="3"><%= produto.getDescricao() %></textarea>
    </div>

    <button type="submit" class="btn btn-primary">
        Salvar alterações
    </button>

    <a href="<%= request.getContextPath() %>/produtos"
       class="btn btn-secondary">
        Cancelar
    </a>

</form>

</body>
</html>
