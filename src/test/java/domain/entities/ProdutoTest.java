package domain.entities;

import domain.enums.ProdutoCategoria;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Contexto: primeiro teste automatizado (JUnit 5), introduzido junto ao JUnit no pom.xml
// para proteger o novo método de reconstituição de entidades.
class ProdutoTest {

    // Contexto: garante que `reconstituir` preserve o UUID e a quantidade existentes,
    // e não gere uma nova identidade nem zere o estoque.
    @Test
    void deveReconstituirProdutoPreservandoIdentidade() {
        UUID idOriginal = UUID.randomUUID();

        Produto produto = Produto.reconstituir(
                idOriginal,
                "Notebook",
                new BigDecimal("2999.90"),
                ProdutoCategoria.ELETRONICO,
                "Notebook para desenvolvimento",
                10
        );

        assertEquals(idOriginal, produto.getId());
        assertEquals(10, produto.getQuantidade());
    }
}