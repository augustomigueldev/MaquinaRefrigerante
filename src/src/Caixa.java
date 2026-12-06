package src;


public class Caixa {

    // Valores das cédulas e moedas em centavos
	private final int[] valores = {
	    1000, 500, 200, 100, 50
	};

    // Quantidade disponível de cada cédula ou moeda
    private final int[] quantidades = new int[5];

    // Total acumulado pelas vendas
    private int totalVendasCentavos = 0;

    // Adiciona dinheiro à reserva de troco
    public boolean adicionarDinheiro(int valor, int quantidade) {

        if (quantidade <= 0) {
            return false;
        }

        for (int i = 0; i < valores.length; i++) {

            if (valores[i] == valor) {

                quantidades[i] += quantidade;
                return true;
            }
        }

        return false;
    }

    // Calcula o saldo da reserva de troco
    public int getSaldoTrocoCentavos() {

        int total = 0;

        for (int i = 0; i < valores.length; i++) {

            total += valores[i] * quantidades[i];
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

        int restante = valorTroco;

        int[] utilizadas = new int[valores.length];

        // Calcula o troco sem alterar o caixa inicialmente
        for (int i = 0; i < valores.length; i++) {

            int quantidadeNecessaria = restante / valores[i];

            utilizadas[i] = Math.min(
                quantidadeNecessaria,
                quantidades[i]
            );

            restante -= utilizadas[i] * valores[i];
        }

        // Não possui dinheiro suficiente para formar o troco
        if (restante != 0) {
            return false;
        }

        // Retira as cédulas e moedas utilizadas
        for (int i = 0; i < valores.length; i++) {

            quantidades[i] -= utilizadas[i];
        }

        return true;
    }

}
