package src;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Main {

    private static final NumberFormat MOEDA =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public static void main(String[] args) {

        Produto[] produtos = {
            new Produto("Coca-Cola", 500, 10),
            new Produto("Pepsi", 450, 10),
            new Produto("Fanta Laranja", 400, 10),
            new Produto("Sprite", 300, 10),
            new Produto("Guaraná", 350, 10)
        };

        Caixa caixa = new Caixa();
        JLabel saldoTroco = new JLabel();
        
        JButton[][] botoesManutencaoRef = { null };
        JButton[][] botoesProdutosRef = { null };

        JTabbedPane abas = new JTabbedPane();

        abas.addTab("Cliente",
                criarTelaCliente(produtos, caixa, saldoTroco,
                        botoesProdutosRef, botoesManutencaoRef));

        abas.addTab("Manutenção",
                criarTelaManutencao(produtos, caixa, saldoTroco,
                        botoesProdutosRef, botoesManutencaoRef));
        
        JFrame janela = new JFrame("Máquina de Refrigerantes");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(700, 500);
        janela.setLocationRelativeTo(null);
        janela.add(abas);
        janela.setVisible(true);
    }

    private static JPanel criarTelaCliente(
            Produto[] produtos, Caixa caixa, JLabel saldoTroco,
            JButton[][] botoesProdutosRef,
            JButton[][] botoesManutencaoRef) {

        JPanel painel = new JPanel(new BorderLayout(10, 10));

        JLabel titulo = new JLabel(
                "Selecione seu refrigerante",
                SwingConstants.CENTER);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel painelProdutos = new JPanel(
                new GridLayout(0, 2, 10, 10));

        JButton[] botoesProdutos = new JButton[produtos.length];
        
        botoesProdutosRef[0] = botoesProdutos;

        Produto[] selecionado = { null };
        int[] valorPago = { 0 };

        JLabel produtoSelecionado = new JLabel(
                "Nenhum produto selecionado",
                SwingConstants.CENTER);

        JLabel pagamento = new JLabel(
                "Valor inserido: R$ 0,00",
                SwingConstants.CENTER);

        JLabel mensagem = new JLabel(
                "Selecione um produto para começar.",
                SwingConstants.CENTER);

        // Botões dos produtos
        for (int i = 0; i < produtos.length; i++) {

            final Produto produto = produtos[i];

            JButton botao = new JButton();
            atualizarBotaoProduto(botao, produto);

            botao.addActionListener(e -> {
                selecionado[0] = produto;
                valorPago[0] = 0;

                produtoSelecionado.setText(
                        "Produto: " + produto.getNome()
                        + " - " + produto.getPrecoFormatado());

                atualizarPagamento(pagamento, valorPago[0], produto);
                mensagem.setText("Insira o dinheiro para continuar.");
            });

            botoesProdutos[i] = botao;
            painelProdutos.add(botao);
        }

        painel.add(painelProdutos, BorderLayout.CENTER);

        // Área de pagamento
        JPanel painelPagamento = new JPanel(
                new GridLayout(0, 3, 5, 5));

        painelPagamento.add(produtoSelecionado);
        painelPagamento.add(pagamento);
        painelPagamento.add(mensagem);

        int[] valores = { 200, 500, 1000, 50, 100 };
        String[] nomes = {
            "R$ 2,00", "R$ 5,00", "R$ 10,00",
            "R$ 0,50", "R$ 1,00"
        };

        for (int i = 0; i < valores.length; i++) {

            final int valor = valores[i];

            JButton botaoDinheiro = new JButton(nomes[i]);

            botaoDinheiro.addActionListener(e -> {

                if (selecionado[0] == null) {
                    JOptionPane.showMessageDialog(
                            painel, "Primeiro selecione um produto.");
                    return;
                }

                if (selecionado[0].getQuantidadeEstoque() <= 0) {
                    JOptionPane.showMessageDialog(
                            painel, "Produto fora de estoque.");
                    return;
                }

                valorPago[0] += valor;

                atualizarPagamento(
                        pagamento, valorPago[0], selecionado[0]);

                mensagem.setText("Dinheiro inserido.");
            });

            painelPagamento.add(botaoDinheiro);
        }

        JButton finalizar = new JButton("Finalizar compra");
        finalizar.addActionListener(e -> {

            if (selecionado[0] == null) {
                JOptionPane.showMessageDialog(
                        painel, "Selecione um produto.");
                return;
            }

            Compra compra = new Compra(caixa);

            String resultado = compra.finalizarCompra(
                    selecionado[0], valorPago[0]);

            JOptionPane.showMessageDialog(painel, resultado);

            if (resultado.startsWith("Compra realizada")) {

                // Atualiza o estoque na tela
                for (int i = 0; i < produtos.length; i++) {
                    atualizarBotaoProduto(
                            botoesProdutos[i], produtos[i]);
                }

                // Atualiza o saldo do caixa de troco
                atualizarSaldo(caixa, saldoTroco);

                selecionado[0] = null;
                valorPago[0] = 0;

                produtoSelecionado.setText(
                        "Nenhum produto selecionado");
                pagamento.setText("Valor inserido: R$ 0,00");
                mensagem.setText("Compra concluída!");
            } else {
                // Mantém o valor inserido para o cliente tentar novamente
                mensagem.setText("Verifique a mensagem da compra.");
            }
        });

        JButton cancelar = new JButton("Cancelar pagamento");
        cancelar.addActionListener(e -> {

            selecionado[0] = null;
            valorPago[0] = 0;

            produtoSelecionado.setText(
                    "Nenhum produto selecionado");
            pagamento.setText("Valor inserido: R$ 0,00");
            mensagem.setText("Pagamento cancelado.");
        });

        painelPagamento.add(finalizar);
        painelPagamento.add(cancelar);

        painel.add(painelPagamento, BorderLayout.SOUTH);

        return painel;
    }

    private static JPanel criarTelaManutencao(
            Produto[] produtos, Caixa caixa, JLabel saldoTroco,
            JButton[][] botoesProdutosRef,
            JButton[][] botoesManutencaoRef) {

        JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));

        JLabel titulo = new JLabel(
                "Área de Manutenção",
                SwingConstants.CENTER);
        painel.add(titulo);

        painel.add(new JLabel("Adicionar dinheiro ao caixa de troco:"));

        String[] tiposDinheiro = {
            "R$ 2,00", "R$ 5,00", "R$ 10,00",
            "R$ 0,50", "R$ 1,00"
        };

        int[] valoresDinheiro = { 200, 500, 1000, 50, 100 };

        JComboBox<String> escolhaDinheiro =
                new JComboBox<>(tiposDinheiro);

        JTextField quantidadeDinheiro = new JTextField();

        JButton adicionarDinheiro =
                new JButton("Adicionar dinheiro");

        adicionarDinheiro.addActionListener(e -> {

            try {
                int quantidade = Integer.parseInt(
                        quantidadeDinheiro.getText());

                int indice = escolhaDinheiro.getSelectedIndex();
                int valor = valoresDinheiro[indice];

                if (caixa.adicionarDinheiro(valor, quantidade)) {
                    atualizarSaldo(caixa, saldoTroco);
                    JOptionPane.showMessageDialog(
                            painel, "Dinheiro adicionado com sucesso!");
                    quantidadeDinheiro.setText("");
                } else {
                    JOptionPane.showMessageDialog(
                            painel, "Informe uma quantidade válida.");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        painel, "Digite uma quantidade válida.");
            }
        });

        painel.add(escolhaDinheiro);
        painel.add(new JLabel("Quantidade:"));
        painel.add(quantidadeDinheiro);
        painel.add(adicionarDinheiro);

        painel.add(new JLabel("Saldo disponível para troco:"));
        atualizarSaldo(caixa, saldoTroco);
        painel.add(saldoTroco);

        painel.add(new JLabel("Adicionar produtos ao estoque:"));

        for (Produto produto : produtos) {

            JButton botaoEstoque = new JButton(
                    "Adicionar estoque - " + produto.getNome()
                    + " (Atual: " + produto.getQuantidadeEstoque() + ")");

            botaoEstoque.addActionListener(e -> {

                String entrada = JOptionPane.showInputDialog(
                        painel,
                        "Quantidade a adicionar de " + produto.getNome() + ":");

                if (entrada == null) {
                    return;
                }

                try {
                    int quantidade = Integer.parseInt(entrada);

                    if (quantidade > 0) {
                        produto.adicionarEstoque(quantidade);
                        
                        if (botoesProdutosRef[0] != null) {
                            for (int i = 0; i < produtos.length; i++) {
                                atualizarBotaoProduto(
                                        botoesProdutosRef[0][i], produtos[i]);
                            }
                        }

                        botaoEstoque.setText(
                                "Adicionar estoque - " + produto.getNome()
                                + " (Atual: "
                                + produto.getQuantidadeEstoque() + ")");

                        JOptionPane.showMessageDialog(
                                painel, "Estoque atualizado!");
                    } else {
                        JOptionPane.showMessageDialog(
                                painel, "A quantidade deve ser maior que zero.");
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                            painel, "Digite uma quantidade válida.");
                }
            });

            painel.add(botaoEstoque);
        }

        JButton relatorio = new JButton("Consultar faturamento");

        relatorio.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                    painel,
                    "Total de vendas: "
                    + MOEDA.format(caixa.getTotalVendasCentavos() / 100.0));
        });

        painel.add(relatorio);

        return painel;
    }

    private static void atualizarBotaoProduto(
            JButton botao, Produto produto) {

        botao.setText(
                "<html><center>"
                + produto.getNome()
                + "<br>" + produto.getPrecoFormatado()
                + "<br>Estoque: " + produto.getQuantidadeEstoque()
                + "</center></html>");

        botao.setEnabled(produto.getQuantidadeEstoque() > 0);
    }

    private static void atualizarPagamento(
            JLabel pagamento, int valorPago, Produto produto) {

        int falta = Math.max(
                produto.getPrecoCentavos() - valorPago, 0);

        pagamento.setText(
                "Inserido: " + MOEDA.format(valorPago / 100.0)
                + " | Falta: " + MOEDA.format(falta / 100.0));
    }

    private static void atualizarSaldo(
            Caixa caixa, JLabel saldoTroco) {

        saldoTroco.setText(
                MOEDA.format(caixa.getSaldoTrocoCentavos() / 100.0));
    }
}
