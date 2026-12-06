package src;


import java.text.NumberFormat;
import java.util.Locale;

public class Produto {

    private String nome;
    private int precoCentavos;
    private int quantidadeEstoque;

    // Construtor
    public Produto(String nome, int precoCentavos,
                   int quantidadeEstoque) {

        this.nome = nome;
        this.precoCentavos = precoCentavos;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    // Retorna o nome
    public String getNome() {
        return nome;
    }

    // Retorna o preço em centavos
    public int getPrecoCentavos() {
        return precoCentavos;
    }

    // Retorna o preço formatado em reais
    public String getPrecoFormatado() {

        NumberFormat formato =
                NumberFormat.getCurrencyInstance(
                        new Locale("pt", "BR"));

        return formato.format(precoCentavos / 100.0);
    }

    // Retorna a quantidade disponível
    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    // Adiciona produtos ao estoque
    public void adicionarEstoque(int quantidade) {

        if (quantidade > 0) {
            quantidadeEstoque += quantidade;
        }
    }

    // Retira uma unidade do estoque
    public boolean retirarUnidade() {

        if (quantidadeEstoque > 0) {
            quantidadeEstoque--;
            return true;
        }

        return false;
    }
}

