package src;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class CompraTest {

    private Caixa caixa;
    private Produto produto;
    private Compra compra;

    @Before
    public void preparar() {
        caixa = new Caixa();
        produto = new Produto("Coca-Cola", 500, 3);
        compra = new Compra(caixa);
    }

    @Test
    public void compraComTrocoRetiraEstoqueERegistraVenda() {
        caixa.adicionarDinheiro(500, 1);

        ResultadoCompra resultado = compra.finalizarCompra(produto, 1000);

        assertTrue(resultado.isSucesso());
        assertTrue(resultado.getMensagem().contains("Coca-Cola"));
        assertEquals(2, produto.getQuantidadeEstoque());
        assertEquals("so o preco do produto vira venda", 500,
                caixa.getTotalVendasCentavos());
        assertEquals("o troco saiu do caixa", 0,
                caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void compraComValorExatoNaoPrecisaDeTroco() {
        ResultadoCompra resultado = compra.finalizarCompra(produto, 500);

        assertTrue(resultado.isSucesso());
        assertEquals(500, caixa.getTotalVendasCentavos());
    }

    @Test
    public void dinheiroInsuficienteNaoAlteraNada() {
        ResultadoCompra resultado = compra.finalizarCompra(produto, 400);

        assertFalse(resultado.isSucesso());
        assertEquals("Dinheiro insuficiente.", resultado.getMensagem());
        assertEquals(3, produto.getQuantidadeEstoque());
        assertEquals(0, caixa.getTotalVendasCentavos());
    }

    @Test
    public void produtoSemEstoqueEhRecusado() {
        Produto esgotado = new Produto("Pepsi", 450, 0);

        ResultadoCompra resultado = compra.finalizarCompra(esgotado, 500);

        assertFalse(resultado.isSucesso());
        assertEquals("Produto fora de estoque.", resultado.getMensagem());
    }

    @Test
    public void semProdutoSelecionadoEhRecusado() {
        ResultadoCompra resultado = compra.finalizarCompra(null, 500);

        assertFalse(resultado.isSucesso());
        assertEquals("Selecione um produto.", resultado.getMensagem());
    }

    @Test
    public void semTrocoDisponivelCancelaACompra() {
        // Caixa vazio: nao ha como devolver R$ 5,00 de troco
        ResultadoCompra resultado = compra.finalizarCompra(produto, 1000);

        assertFalse(resultado.isSucesso());
        assertEquals(3, produto.getQuantidadeEstoque());
        assertEquals(0, caixa.getTotalVendasCentavos());
    }
}
