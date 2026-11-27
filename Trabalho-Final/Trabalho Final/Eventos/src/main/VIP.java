package br.erick.poo;

public class VIP extends Ingresso {

    public VIP(String id, Evento evento, ModalidadeEvento modalidadeEvento, String participanteNome, String participanteCpf) {
        super(id, evento, modalidadeEvento, participanteNome, participanteCpf, "");
    }

    @Override
    public double calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase() * 1.5;
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return true;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.VIP;
    }
}
