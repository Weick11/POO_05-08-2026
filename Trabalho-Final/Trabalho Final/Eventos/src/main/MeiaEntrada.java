package br.erick.poo;

public class MeiaEntrada extends Ingresso {

    public MeiaEntrada(String id, Evento evento, ModalidadeEvento modalidadeEvento, String participanteNome, String participanteCpf, String justificativa) {
        super(id, evento, modalidadeEvento, participanteNome, participanteCpf, justificativa);

        if (getJustificativa().isBlank()) {
            throw new IllegalArgumentException(
                    "A justificativa é obrigatória para ingressos de Meia-Entrada (ingresso " + getId() + ").");
        }
    }

    @Override
    public double calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase() * 0.5;
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public Modalidade getModalidade() {
        return Modalidade.MEIA_ENTRADA;
    }
}
