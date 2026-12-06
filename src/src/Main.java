package src;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::abrirJanela);
    }

    private static void abrirJanela() {

        Maquina maquina = Maquina.comProdutosPadrao();

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cliente", new TelaCliente(maquina));
        abas.addTab("Manutenção", new TelaManutencao(maquina));

        JFrame janela = new JFrame("Máquina de Refrigerantes");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(700, 500);
        janela.setLocationRelativeTo(null);
        janela.add(abas);
        janela.setVisible(true);
    }
}
