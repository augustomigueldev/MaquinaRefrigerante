package src;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Lado do cliente: escolher o produto, inserir dinheiro e finalizar
 * a compra (com cálculo do troco).
 */
public class TelaCliente extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String SEM_PRODUTO = "Nenhum produto selecionado";
    private static final String SEM_PAGAMENTO = "Valor inserido: R$ 0,00";

    private final Maquina maquina;
    private final Compra compra;
    private final Map<Produto, JButton> botoesProdutos =
            new LinkedHashMap<>();

    private final JLabel produtoSelecionado =
            new JLabel(SEM_PRODUTO, SwingConstants.CENTER);
    private final JLabel pagamento =
            new JLabel(SEM_PAGAMENTO, SwingConstants.CENTER);
    private final JLabel mensagem = new JLabel(
            "Selecione um produto para começar.", SwingConstants.CENTER);

    private Produto selecionado;
    private int valorPago;

    public TelaCliente(Maquina maquina) {
        super(new BorderLayout(10, 10));

        this.maquina = maquina;
        this.compra = new Compra(maquina.getCaixa());

        add(new JLabel("Selecione seu refrigerante",
                SwingConstants.CENTER), BorderLayout.NORTH);
        add(criarPainelProdutos(), BorderLayout.CENTER);
        add(criarPainelPagamento(), BorderLayout.SOUTH);

        maquina.adicionarOuvinte(this::atualizarBotoesProdutos);
    }

    // ---------- Montagem da tela ----------

    private JPanel criarPainelProdutos() {

        JPanel painel = new JPanel(new GridLayout(0, 2, 10, 10));

        for (Produto produto : maquina.getProdutos()) {
            painel.add(criarBotaoProduto(produto));
        }

        return painel;
    }

    private JButton criarBotaoProduto(Produto produto) {

        JButton botao = new JButton();
        atualizarBotao(botao, produto);
        botao.addActionListener(e -> selecionarProduto(produto));
        botoesProdutos.put(produto, botao);

        return botao;
    }

    private JPanel criarPainelPagamento() {

        JPanel painel = new JPanel(new GridLayout(0, 3, 5, 5));

        painel.add(produtoSelecionado);
        painel.add(pagamento);
        painel.add(mensagem);

        for (int valor : Caixa.valoresAceitos()) {
            painel.add(criarBotaoDinheiro(valor));
        }

        painel.add(criarBotao("Finalizar compra", this::finalizarCompra));
        painel.add(criarBotao("Cancelar pagamento", this::cancelar));

        return painel;
    }

    private JButton criarBotaoDinheiro(int valor) {
        return criarBotao(Moeda.formatar(valor), () -> inserirDinheiro(valor));
    }

    private JButton criarBotao(String texto, Runnable acao) {

        JButton botao = new JButton(texto);
        botao.addActionListener(e -> acao.run());

        return botao;
    }

    // ---------- Ações do cliente ----------

    private void selecionarProduto(Produto produto) {

        selecionado = produto;
        valorPago = 0;

        produtoSelecionado.setText("Produto: " + produto.getNome()
                + " - " + produto.getPrecoFormatado());
        atualizarPagamento();
        mensagem.setText("Insira o dinheiro para continuar.");
    }

    private void inserirDinheiro(int valor) {

        if (selecionado == null) {
            mostrarMensagem("Primeiro selecione um produto.");
            return;
        }

        if (selecionado.getQuantidadeEstoque() <= 0) {
            mostrarMensagem("Produto fora de estoque.");
            return;
        }

        valorPago += valor;
        atualizarPagamento();
        mensagem.setText("Dinheiro inserido.");
    }

    private void finalizarCompra() {

        if (selecionado == null) {
            mostrarMensagem("Selecione um produto.");
            return;
        }

        ResultadoCompra resultado =
                compra.finalizarCompra(selecionado, valorPago);

        mostrarMensagem(resultado.getMensagem());

        if (resultado.isSucesso()) {
            limparSelecao("Compra concluída!");
            maquina.notificarMudanca();
        } else {
            // Mantém o valor inserido para o cliente tentar novamente
            mensagem.setText("Verifique a mensagem da compra.");
        }
    }

    private void cancelar() {
        limparSelecao("Pagamento cancelado.");
    }

    // ---------- Atualização da tela ----------

    private void limparSelecao(String textoMensagem) {

        selecionado = null;
        valorPago = 0;

        produtoSelecionado.setText(SEM_PRODUTO);
        pagamento.setText(SEM_PAGAMENTO);
        mensagem.setText(textoMensagem);
    }

    private void atualizarPagamento() {

        int falta = Math.max(selecionado.getPrecoCentavos() - valorPago, 0);

        pagamento.setText("Inserido: " + Moeda.formatar(valorPago)
                + " | Falta: " + Moeda.formatar(falta));
    }

    private void atualizarBotoesProdutos() {

        for (Map.Entry<Produto, JButton> item : botoesProdutos.entrySet()) {
            atualizarBotao(item.getValue(), item.getKey());
        }
    }

    private static void atualizarBotao(JButton botao, Produto produto) {

        botao.setText("<html><center>" + produto.getNome()
                + "<br>" + produto.getPrecoFormatado()
                + "<br>Estoque: " + produto.getQuantidadeEstoque()
                + "</center></html>");

        botao.setEnabled(produto.getQuantidadeEstoque() > 0);
    }

    // Separado para poder ser trocado nos testes (sem janelas de diálogo)
    void mostrarMensagem(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }
}
