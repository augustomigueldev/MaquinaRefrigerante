package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado da máquina (produtos e caixa) compartilhado pelas duas telas.
 * Quando algo muda, as telas registradas são avisadas e se atualizam.
 */
public class Maquina {

    private final Produto[] produtos;
    private final Caixa caixa;
    private final List<Runnable> ouvintes = new ArrayList<>();

    public Maquina(Produto[] produtos, Caixa caixa) {
        this.produtos = produtos.clone();
        this.caixa = caixa;
    }

    // Máquina com os 5 produtos de preços distintos
    public static Maquina comProdutosPadrao() {

        Produto[] produtos = {
            new Produto("Coca-Cola", 500, 10),
            new Produto("Pepsi", 450, 10),
            new Produto("Fanta Laranja", 400, 10),
            new Produto("Sprite", 300, 10),
            new Produto("Guaraná", 350, 10)
        };

        return new Maquina(produtos, new Caixa());
    }

    public Produto[] getProdutos() {
        return produtos.clone();
    }

    public Caixa getCaixa() {
        return caixa;
    }

    public void adicionarOuvinte(Runnable ouvinte) {
        ouvintes.add(ouvinte);
    }

    // Avisa as telas que o estoque, o caixa ou as vendas mudaram
    public void notificarMudanca() {

        for (Runnable ouvinte : ouvintes) {
            ouvinte.run();
        }
    }
}
