package poo.erick.br;

public class Inteira extends Ingressos {
    @Override
    public BigDecimal calcularValorIngresso() {
        return new BigDecimal("50.00");
    }

}
