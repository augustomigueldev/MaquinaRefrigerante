package src;

import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;

import org.junit.Test;

/**
 * Testa as telas sem abrir janelas: os diálogos são trocados por
 * versões que apenas guardam o texto.
 */
public class TelasTest {

    private static List<JButton> botoes(Container tela) {
        List<JButton> lista = new ArrayList<>();

        for (Component c : tela.getComponents()) {
            if (c instanceof JButton) {
                lista.add((JButton) c);
            } else if (c instanceof Container) {
                lista.addAll(botoes((Container) c));
            }
        }

        return lista;
    }

    private static JButton botaoCom(Container tela, String trecho) {
        for (JButton botao : botoes(tela)) {
            if (botao.getText().contains(trecho)) {
                return botao;
            }
        }
        throw new AssertionError("botao nao encontrado: " + trecho);
    }

    @Test
    public void vendaAtualizaEstoqueNasDuasTelas() {
        Maquina maquina = Maquina.comProdutosPadrao();
        maquina.getCaixa().adicionarDinheiro(500, 1);

        List<String> avisos = new ArrayList<>();
        TelaCliente cliente = new TelaCliente(maquina) {
            private static final long serialVersionUID = 1L;
            @Override
            void mostrarMensagem(String texto) {
                avisos.add(texto);
            }
        };
        TelaManutencao manutencao = new TelaManutencao(maquina);

        // Compra uma Coca-Cola (R$ 5,00) pagando R$ 10,00
        botaoCom(cliente, "Coca-Cola").doClick();
        botaoCom(cliente, "10,00").doClick();
        botaoCom(cliente, "Finalizar").doClick();

        assertTrue(avisos.get(avisos.size() - 1).contains("sucesso"));
        assertTrue("tela do cliente mostra estoque 9",
                botaoCom(cliente, "Coca-Cola").getText().contains("Estoque: 9"));
        assertTrue("tela de manutencao tambem mostra estoque 9",
                botaoCom(manutencao, "Coca-Cola").getText().contains("Atual: 9"));
    }

    @Test
    public void manutencaoAdicionaEstoqueEAtualizaOCliente() {
        Maquina maquina = Maquina.comProdutosPadrao();

        TelaCliente cliente = new TelaCliente(maquina) {
            private static final long serialVersionUID = 1L;
            @Override
            void mostrarMensagem(String texto) {
            }
        };
        TelaManutencao manutencao = new TelaManutencao(maquina) {
            private static final long serialVersionUID = 1L;
            @Override
            String pedirQuantidade(Produto produto) {
                return "5";
            }
            @Override
            void mostrarMensagem(String texto) {
            }
        };

        botaoCom(manutencao, "Pepsi").doClick();

        assertTrue(botaoCom(manutencao, "Pepsi").getText().contains("Atual: 15"));
        assertTrue(botaoCom(cliente, "Pepsi").getText().contains("Estoque: 15"));
    }
}
