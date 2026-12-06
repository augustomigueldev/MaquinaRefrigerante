package src;

/**
 * Resultado de uma tentativa de compra. Substitui o antigo teste
 * "mensagem começa com 'Compra realizada'" feito na tela.
 */
public class ResultadoCompra {

    private final boolean sucesso;
    private final String mensagem;

    private ResultadoCompra(boolean sucesso, String mensagem) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
    }

    public static ResultadoCompra sucesso(String mensagem) {
        return new ResultadoCompra(true, mensagem);
    }

    public static ResultadoCompra falha(String mensagem) {
        return new ResultadoCompra(false, mensagem);
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public String getMensagem() {
        return mensagem;
    }
}
