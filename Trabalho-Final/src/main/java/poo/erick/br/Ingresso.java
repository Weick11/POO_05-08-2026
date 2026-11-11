package poo.erick.br;

public abstract class Ingresso {

    public Ingresso(Evento e){
        
    }

    public abstract BigDecimal calcularValorIngresso();

    public boolean permiteEntradaAntecipada(Ingresso i) {
        if(i instanceof VIP)
            return true;
        return false;
    }
}
