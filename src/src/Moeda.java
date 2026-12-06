package src;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formatação de valores em reais. Centraliza o que antes estava
 * repetido em Main, Produto e Compra.
 */
public final class Moeda {

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    private Moeda() {
    }

    // Recebe o valor em centavos e devolve, por exemplo, "R$ 4,50"
    public static String formatar(int centavos) {
        return NumberFormat.getCurrencyInstance(BRASIL)
                .format(centavos / 100.0);
    }
}
