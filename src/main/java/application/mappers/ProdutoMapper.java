
package application.mappers;

import application.dto.response.ProdutoResponse;
import domain.entities.Produto;

// Contexto: movido de `application.dto.mappers` para `application.mappers` e implementado para
// converter a entidade de domínio no DTO consumido pelo controller/serialização Jackson.
public class ProdutoMapper {

    // Contexto: mapeamento explícito campo a campo, sem reflexão nem anotações na entidade de domínio.
    public ProdutoResponse toResponse(Produto produto) {

        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getCategoria(),
                produto.getDescricao(),
                produto.getQuantidade()
        );
    }
}
