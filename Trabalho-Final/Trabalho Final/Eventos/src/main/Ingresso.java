package br.erick.poo;

import java.util.Objects;

public abstract class Ingresso {
    private final String id;
    private final String participanteNome;
    private final String participanteCpf;
    private final String justificativa;
    private final Evento evento;
    private final ModalidadeEvento modalidadeEvento;

    public Ingresso(String id, Evento evento, ModalidadeEvento modalidadeEvento,
                    String participanteNome, String participanteCpf, String justificativa) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O identificador do ingresso é obrigatório.");
        }
        if (evento == null) {
            throw new IllegalArgumentException("O ingresso deve estar associado a um evento válido.");
        }
        if (participanteNome == null || participanteNome.isBlank()) {
            throw new IllegalArgumentException("O nome do participante é obrigatório.");
        }
        if (participanteCpf == null || !participanteCpf.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException(
                    "O CPF do participante deve conter exatamente 11 dígitos numéricos: " + participanteCpf);
        }

        this.id = id.trim().toUpperCase();
        this.evento = evento;
        this.modalidadeEvento = modalidadeEvento;
        this.participanteNome = participanteNome.trim();
        this.participanteCpf = participanteCpf.trim();
        this.justificativa = (justificativa != null) ? justificativa.trim() : "";
    }

    public abstract double calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento);

    public abstract boolean permiteEntradaAntecipada();

    public abstract Modalidade getModalidade();

    public double calcularPreco() {
        return calcularPreco(this.evento, this.modalidadeEvento);
    }

    public String getId() {
        return id;
    }

    public String getParticipanteNome() {
        return participanteNome;
    }

    public String getParticipanteCpf() {
        return participanteCpf;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public Evento getEvento() {
        return evento;
    }

    public ModalidadeEvento getModalidadeEvento() {
        return modalidadeEvento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ingresso ingresso)) return false;
        return Objects.equals(id, ingresso.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s [%s] - %s (CPF: %s) - R$ %.2f",
                id, getModalidade(), participanteNome, participanteCpf, calcularPreco());
    }
}
