package src;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class MaquinaTest {

    @Test
    public void maquinaPadraoTemCincoProdutosComPrecosDistintos() {
        Produto[] produtos = Maquina.comProdutosPadrao().getProdutos();

        Set<Integer> precos = new HashSet<>();
        for (Produto produto : produtos) {
            precos.add(produto.getPrecoCentavos());
        }

        assertEquals(5, produtos.length);
        assertEquals("precos devem ser todos diferentes", 5, precos.size());
    }

    @Test
    public void cedulasEMoedasAceitasSaoAsDoEnunciado() {
        // R$ 10, 5, 2 (cedulas) e R$ 1, 0,50 (moedas)
        int[] esperado = { 1000, 500, 200, 100, 50 };

        org.junit.Assert.assertArrayEquals(esperado, Caixa.valoresAceitos());
    }

    @Test
    public void notificarMudancaAvisaTodosOsOuvintes() {
        Maquina maquina = Maquina.comProdutosPadrao();
        int[] avisos = { 0 };

        maquina.adicionarOuvinte(() -> avisos[0]++);
        maquina.adicionarOuvinte(() -> avisos[0]++);
        maquina.notificarMudanca();

        assertEquals(2, avisos[0]);
    }

    @Test
    public void formatacaoEmReaisUsaVirgula() {
        assertTrue(Moeda.formatar(450).contains("4,50"));
        assertTrue(Moeda.formatar(1000).contains("10,00"));
    }
}
