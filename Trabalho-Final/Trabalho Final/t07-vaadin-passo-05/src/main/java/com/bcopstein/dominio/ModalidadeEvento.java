package poo.erick.br;

public class ModalidadeEvento{
    private String eventoId;
    private int descontoPromo, limitePromo;

    public ModalidadeEvento(String eventoId, int descontoPromo, int limitePromo) {
        this.eventoId = eventoId;
        this.descontoPromo = descontoPromo;
        this.limitePromo = limitePromo;
    }

    public String getEventoId() {
        return eventoId;
    }

    public int getDescontoPromo() {
        return descontoPromo;
    }

    public int getLimitePromo() {
        return limitePromo;
    }

    @Override
    public String toString() {
        return "ModalidadeEvento [eventoId=" + eventoId + ", descontoPromo=" + descontoPromo + ", limitePromo="
                + limitePromo + "]";
    }
}
