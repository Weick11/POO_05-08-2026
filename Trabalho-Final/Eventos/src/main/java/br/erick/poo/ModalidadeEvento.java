package br.erick.poo;

import java.util.Objects;

public class ModalidadeEvento {
    private final String eventoId;
    private final int descontoPromocionalPercentual;
    private final int limitePromocional;

    public ModalidadeEvento(String eventoId, int descontoPromocionalPercentual, int limitePromocional) {
        if (eventoId == null || eventoId.isBlank()) {
            throw new IllegalArgumentException("O ID do evento configurado é obrigatório.");
        }
        if (descontoPromocionalPercentual < 0 || descontoPromocionalPercentual > 100) {
            throw new IllegalArgumentException("O desconto promocional deve estar entre 0% e 100%.");
        }
        if (limitePromocional < 0) {
            throw new IllegalArgumentException("O limite promocional não pode ser negativo.");
        }

        this.eventoId = eventoId.trim().toUpperCase();
        this.descontoPromocionalPercentual = descontoPromocionalPercentual;
        this.limitePromocional = limitePromocional;
    }

    public String getEventoId() {
        return eventoId;
    }

    public int getDescontoPromocionalPercentual() {
        return descontoPromocionalPercentual;
    }

    public int getLimitePromocional() {
        return limitePromocional;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ModalidadeEvento that)) return false;
        return Objects.equals(eventoId, that.eventoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventoId);
    }

    @Override
    public String toString() {
        return String.format("ModalidadeEvento[eventoId=%s, desconto=%d%%, limite=%d]",
                eventoId, descontoPromocionalPercentual, limitePromocional);
    }
}
