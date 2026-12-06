package src;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class CaixaTest {

    private Caixa caixa;

    @Before
    public void preparar() {
        caixa = new Caixa();
    }

    @Test
    public void adicionarDinheiroValidoAtualizaSaldoDeTroco() {
        assertTrue(caixa.adicionarDinheiro(500, 2));
        assertTrue(caixa.adicionarDinheiro(50, 4));

        // 2 x R$ 5,00 + 4 x R$ 0,50 = R$ 12,00
        assertEquals(1200, caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void adicionarDinheiroRejeitaValorOuQuantidadeInvalidos() {
        assertFalse("R$ 3,00 nao existe", caixa.adicionarDinheiro(300, 1));
        assertFalse("quantidade zero", caixa.adicionarDinheiro(500, 0));
        assertFalse("quantidade negativa", caixa.adicionarDinheiro(500, -2));
        assertEquals(0, caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void fornecerTrocoExatoDebitaOSaldo() {
        caixa.adicionarDinheiro(200, 3);
        caixa.adicionarDinheiro(100, 2);

        assertTrue(caixa.fornecerTroco(500));

        // R$ 5,00 saem como 2 x R$ 2,00 + 1 x R$ 1,00; sobram R$ 3,00
        assertEquals(300, caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void fornecerTrocoSemDinheiroSuficienteNaoAlteraOCaixa() {
        caixa.adicionarDinheiro(500, 1);

        assertFalse(caixa.fornecerTroco(150));
        assertEquals(500, caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void fornecerTrocoNegativoEhRecusado() {
        caixa.adicionarDinheiro(500, 1);

        assertFalse(caixa.fornecerTroco(-100));
        assertEquals(500, caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void fornecerTrocoZeroNaoPrecisaDeDinheiro() {
        assertTrue(caixa.fornecerTroco(0));
    }

    @Test
    public void fornecerTrocoCombinaNotasQuandoAMaiorNaoServe() {
        // R$ 6,00 so e possivel com 3 x R$ 2,00 (usar a nota de R$ 5,00
        // deixaria R$ 1,00 impossivel de pagar).
        caixa.adicionarDinheiro(500, 1);
        caixa.adicionarDinheiro(200, 3);

        assertTrue(caixa.fornecerTroco(600));
        assertEquals(500, caixa.getSaldoTrocoCentavos());
    }

    @Test
    public void dinheiroDasVendasNaoSeMisturaComODoTroco() {
        caixa.adicionarDinheiro(100, 10);

        caixa.registrarVenda(500);
        assertEquals("venda nao entra no troco", 1000,
                caixa.getSaldoTrocoCentavos());
        assertEquals(500, caixa.getTotalVendasCentavos());

        caixa.fornecerTroco(300);
        assertEquals("troco nao altera as vendas", 500,
                caixa.getTotalVendasCentavos());
    }

    @Test
    public void registrarVendaIgnoraValorNaoPositivo() {
        caixa.registrarVenda(0);
        caixa.registrarVenda(-50);

        assertEquals(0, caixa.getTotalVendasCentavos());
    }
}
