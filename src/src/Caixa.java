package src;

public class Caixa {

    // Valores das cédulas e moedas em centavos
    private static final int[] VALORES = { 1000, 500, 200, 100, 50 };

    // Quantidade disponível de cada cédula ou moeda
    private final int[] quantidades = new int[VALORES.length];

    // Total acumulado pelas vendas (separado da reserva de troco)
    private int totalVendasCentavos = 0;

    // Cédulas e moedas aceitas pela máquina, em centavos
    public static int[] valoresAceitos() {
        return VALORES.clone();
    }

    // Adiciona dinheiro à reserva de troco
    public boolean adicionarDinheiro(int valor, int quantidade) {

        int indice = indiceDoValor(valor);

        if (quantidade <= 0 || indice < 0) {
            return false;
        }

        quantidades[indice] += quantidade;
        return true;
    }

    // Posição do valor na tabela de cédulas e moedas (-1 se não existir)
    private static int indiceDoValor(int valor) {

        for (int i = 0; i < VALORES.length; i++) {
            if (VALORES[i] == valor) {
                return i;
            }
        }

        return -1;
    }

    // Calcula o saldo da reserva de troco
    public int getSaldoTrocoCentavos() {

        int total = 0;

        for (int i = 0; i < VALORES.length; i++) {
            total += VALORES[i] * quantidades[i];
        }

        return total;
    }

    // Registra o valor de uma venda
    public void registrarVenda(int valorCentavos) {

        if (valorCentavos > 0) {
            totalVendasCentavos += valorCentavos;
        }
    }

    // Consulta o total das vendas
    public int getTotalVendasCentavos() {
        return totalVendasCentavos;
    }

    // Verifica e fornece o troco utilizando as notas e moedas disponíveis
    public boolean fornecerTroco(int valorTroco) {

        if (valorTroco < 0) {
            return false;
        }

        int[] utilizadas = new int[VALORES.length];

        if (!calcularTroco(0, valorTroco, utilizadas)) {
            return false;
        }

        retirarDoCaixa(utilizadas);
        return true;
    }

    // Procura uma combinação de cédulas e moedas que forme o troco,
    // da maior para a menor, voltando atrás quando não fecha.
    private boolean calcularTroco(int indice, int restante,
                                  int[] utilizadas) {

        if (restante == 0 || indice == VALORES.length) {
            return restante == 0;
        }

        return tentarQuantidades(indice, restante, utilizadas);
    }

    // Testa usar o máximo possível do valor atual e vai diminuindo
    private boolean tentarQuantidades(int indice, int restante,
                                      int[] utilizadas) {

        int maximo = Math.min(restante / VALORES[indice],
                quantidades[indice]);

        for (int qtd = maximo; qtd >= 0; qtd--) {

            utilizadas[indice] = qtd;
            int falta = restante - qtd * VALORES[indice];

            if (calcularTroco(indice + 1, falta, utilizadas)) {
                return true;
            }
        }

        utilizadas[indice] = 0;
        return false;
    }

    // Retira do caixa as cédulas e moedas usadas no troco
    private void retirarDoCaixa(int[] utilizadas) {

        for (int i = 0; i < VALORES.length; i++) {
            quantidades[i] -= utilizadas[i];
        }
    }
}
