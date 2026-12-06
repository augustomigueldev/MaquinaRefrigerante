package src;

import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Parte de manutenção: adicionar dinheiro ao caixa de troco, repor
 * estoque e consultar a renda (faturamento).
 */
public class TelaManutencao extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Maquina maquina;

    private final JComboBox<String> escolhaDinheiro =
            new JComboBox<>(rotulosDeDinheiro());
    private final JTextField quantidadeDinheiro = new JTextField();
    private final JLabel saldoTroco = new JLabel();
    private final Map<Produto, JButton> botoesEstoque =
            new LinkedHashMap<>();

    public TelaManutencao(Maquina maquina) {
        super(new GridLayout(0, 1, 5, 5));

        this.maquina = maquina;

        add(new JLabel("Área de Manutenção", SwingConstants.CENTER));
        adicionarSecaoDinheiro();
        adicionarSecaoSaldo();
        adicionarSecaoEstoque();
        adicionarRelatorio();

        maquina.adicionarOuvinte(this::atualizar);
    }

    // ---------- Montagem da tela ----------

    private static String[] rotulosDeDinheiro() {

        int[] valores = Caixa.valoresAceitos();
        String[] rotulos = new String[valores.length];

        for (int i = 0; i < valores.length; i++) {
            rotulos[i] = Moeda.formatar(valores[i]);
        }

        return rotulos;
    }

    private void adicionarSecaoDinheiro() {

        JButton botao = new JButton("Adicionar dinheiro");
        botao.addActionListener(e -> adicionarDinheiro());

        add(new JLabel("Adicionar dinheiro ao caixa de troco:"));
        add(escolhaDinheiro);
        add(new JLabel("Quantidade:"));
        add(quantidadeDinheiro);
        add(botao);
    }

    private void adicionarSecaoSaldo() {
        add(new JLabel("Saldo disponível para troco:"));
        add(saldoTroco);
        atualizarSaldo();
    }

    private void adicionarSecaoEstoque() {

        add(new JLabel("Adicionar produtos ao estoque:"));

        for (Produto produto : maquina.getProdutos()) {

            JButton botao = new JButton();
            botao.addActionListener(e -> adicionarEstoque(produto));

            botoesEstoque.put(produto, botao);
            add(botao);
        }

        atualizarRotulosEstoque();
    }

    private void adicionarRelatorio() {

        JButton relatorio = new JButton("Consultar faturamento");
        relatorio.addActionListener(e -> mostrarRelatorio());
        add(relatorio);
    }

    // ---------- Ações da manutenção ----------

    private void adicionarDinheiro() {

        OptionalInt quantidade = lerInteiro(quantidadeDinheiro.getText());

        if (!quantidade.isPresent()) {
            mostrarMensagem("Digite uma quantidade válida.");
            return;
        }

        int valor = Caixa.valoresAceitos()[escolhaDinheiro.getSelectedIndex()];

        if (maquina.getCaixa().adicionarDinheiro(valor, quantidade.getAsInt())) {
            maquina.notificarMudanca();
            mostrarMensagem("Dinheiro adicionado com sucesso!");
            quantidadeDinheiro.setText("");
        } else {
            mostrarMensagem("Informe uma quantidade válida.");
        }
    }

    private void adicionarEstoque(Produto produto) {

        String entrada = pedirQuantidade(produto);

        if (entrada != null) {
            processarEstoque(produto, entrada);
        }
    }

    private void processarEstoque(Produto produto, String entrada) {

        OptionalInt quantidade = lerInteiro(entrada);

        if (!quantidade.isPresent()) {
            mostrarMensagem("Digite uma quantidade válida.");
            return;
        }

        if (quantidade.getAsInt() <= 0) {
            mostrarMensagem("A quantidade deve ser maior que zero.");
            return;
        }

        produto.adicionarEstoque(quantidade.getAsInt());
        maquina.notificarMudanca();
        mostrarMensagem("Estoque atualizado!");
    }

    private void mostrarRelatorio() {
        mostrarMensagem("Total de vendas: "
                + Moeda.formatar(maquina.getCaixa().getTotalVendasCentavos()));
    }

    private static OptionalInt lerInteiro(String texto) {

        try {
            return OptionalInt.of(Integer.parseInt(texto.trim()));
        } catch (NumberFormatException ex) {
            return OptionalInt.empty();
        }
    }

    // ---------- Atualização da tela ----------

    private void atualizar() {
        atualizarSaldo();
        atualizarRotulosEstoque();
    }

    private void atualizarSaldo() {
        saldoTroco.setText(
                Moeda.formatar(maquina.getCaixa().getSaldoTrocoCentavos()));
    }

    // Mostra o estoque atual, inclusive depois de vendas feitas pelo cliente
    private void atualizarRotulosEstoque() {

        for (Map.Entry<Produto, JButton> item : botoesEstoque.entrySet()) {

            Produto produto = item.getKey();

            item.getValue().setText("Adicionar estoque - "
                    + produto.getNome() + " (Atual: "
                    + produto.getQuantidadeEstoque() + ")");
        }
    }

    // Separados para poder ser trocados nos testes (sem diálogos)
    String pedirQuantidade(Produto produto) {
        return JOptionPane.showInputDialog(this,
                "Quantidade a adicionar de " + produto.getNome() + ":");
    }

    void mostrarMensagem(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }
}
