package src;

public class Compra {

    private Caixa caixa;

    public Compra(Caixa caixa) {
        this.caixa = caixa;
    }

    // Processa uma compra
    public String finalizarCompra(
            Produto produto, int valorPagoCentavos) {

        if (produto == null) {
            return "Selecione um produto.";
        }

        if (produto.getQuantidadeEstoque() <= 0) {
            return "Produto fora de estoque.";
        }

        int preco = produto.getPrecoCentavos();

        if (valorPagoCentavos < preco) {
            return "Dinheiro insuficiente.";
        }

        int troco = valorPagoCentavos - preco;

        // Verifica e entrega o troco
        if (!caixa.fornecerTroco(troco)) {
            return "A máquina não possui troco disponível.";
        }

        // Finaliza a compra
        produto.retirarUnidade();

        // Registra somente o preço do produto como venda
        caixa.registrarVenda(preco);

        return "Compra realizada com sucesso!\n"
                + "Produto: " + produto.getNome()
                + "\nValor: " + produto.getPrecoFormatado()
                + "\nTroco: R$ "
                + String.format("%.2f", troco / 100.0);
    }
}
