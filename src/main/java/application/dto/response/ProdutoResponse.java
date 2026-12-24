
package application.dto.response;

import domain.enums.ProdutoCategoria;

import java.math.BigDecimal;
import java.util.UUID;

// Contexto: DTO de saída da API JSON; expõe apenas os dados de leitura do produto sem acoplar
// a serialização HTTP à entidade de domínio (e sem expor métodos de negócio).
public record ProdutoResponse(
        UUID id,
        String nome,
        BigDecimal preco,
        ProdutoCategoria categoria,
        String descricao,
        Integer quantidade
) {}
