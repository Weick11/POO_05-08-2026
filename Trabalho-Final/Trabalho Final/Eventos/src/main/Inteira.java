package br.erick.poo;

public class Inteira extends Ingresso {

    public Inteira(String id, Evento evento, ModalidadeEvento modalidadeEvento, String participanteNome, String participanteCpf) {
        super(id, evento, modalidadeEvento, participanteNome, participanteCpf, "");
    }

    @Override
    public double calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase();
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.INTEIRA;
    }
}
