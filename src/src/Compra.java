package src;

public class Compra {

    private Caixa caixa;

    public Compra(Caixa caixa) {
        this.caixa = caixa;
    }

    // Processa uma compra
    public ResultadoCompra finalizarCompra(
            Produto produto, int valorPagoCentavos) {

        String erro = validar(produto, valorPagoCentavos);

        if (erro != null) {
            return ResultadoCompra.falha(erro);
        }

        int troco = valorPagoCentavos - produto.getPrecoCentavos();

        // Verifica e entrega o troco
        if (!caixa.fornecerTroco(troco)) {
            return ResultadoCompra.falha(
                    "A máquina não possui troco disponível.");
        }

        concluir(produto);

        return ResultadoCompra.sucesso(montarComprovante(produto, troco));
    }

    // Devolve a mensagem de erro, ou null se a compra pode seguir
    private String validar(Produto produto, int valorPagoCentavos) {

        String erro = validarProduto(produto);

        if (erro != null) {
            return erro;
        }

        if (valorPagoCentavos < produto.getPrecoCentavos()) {
            return "Dinheiro insuficiente.";
        }

        return null;
    }

    private String validarProduto(Produto produto) {

        if (produto == null) {
            return "Selecione um produto.";
        }

        if (produto.getQuantidadeEstoque() <= 0) {
            return "Produto fora de estoque.";
        }

        return null;
    }

    // Retira o produto do estoque e registra somente o preço como venda
    private void concluir(Produto produto) {
        produto.retirarUnidade();
        caixa.registrarVenda(produto.getPrecoCentavos());
    }

    private String montarComprovante(Produto produto, int troco) {

        return "Compra realizada com sucesso!\n"
                + "Produto: " + produto.getNome()
                + "\nValor: " + produto.getPrecoFormatado()
                + "\nTroco: " + Moeda.formatar(troco);
    }
}
