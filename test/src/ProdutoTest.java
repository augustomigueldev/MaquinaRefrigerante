package src;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ProdutoTest {

    @Test
    public void retirarUnidadeDiminuiOEstoque() {
        Produto produto = new Produto("Coca-Cola", 500, 2);

        assertTrue(produto.retirarUnidade());
        assertEquals(1, produto.getQuantidadeEstoque());
    }

    @Test
    public void retirarUnidadeSemEstoqueRetornaFalso() {
        Produto produto = new Produto("Coca-Cola", 500, 0);

        assertFalse(produto.retirarUnidade());
        assertEquals(0, produto.getQuantidadeEstoque());
    }

    @Test
    public void adicionarEstoqueSomaQuantidadePositiva() {
        Produto produto = new Produto("Pepsi", 450, 3);

        produto.adicionarEstoque(7);

        assertEquals(10, produto.getQuantidadeEstoque());
    }

    @Test
    public void adicionarEstoqueIgnoraZeroENegativo() {
        Produto produto = new Produto("Pepsi", 450, 3);

        produto.adicionarEstoque(0);
        produto.adicionarEstoque(-5);

        assertEquals(3, produto.getQuantidadeEstoque());
    }

    @Test
    public void precoFormatadoMostraValorEmReais() {
        Produto produto = new Produto("Fanta", 450, 1);

        assertTrue(produto.getPrecoFormatado().contains("4,50"));
    }
}
