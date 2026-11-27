package br.erick.poo;

public class Promocional extends Ingresso {

    public Promocional(String id, Evento evento, ModalidadeEvento modalidadeEvento, String participanteNome, String participanteCpf) {
        super(id, evento, modalidadeEvento, participanteNome, participanteCpf, "");
    }

    @Override
    public double calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        int desconto = (modalidadeEvento != null) ? modalidadeEvento.getDescontoPromocionalPercentual() : 0;
        double fatorPagamento = (100.0 - desconto) / 100.0;
        return evento.getPrecoBase() * fatorPagamento;
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.PROMOCIONAL;
    }
}
