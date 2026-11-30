package br.erick.poo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Venda {
    private final String id;
    private final Evento evento;
    private final String comprador;
    private final LocalDateTime dataHora;
    private final List<Ingresso> ingressos;

    public Venda(String id, Evento evento, String comprador, LocalDateTime dataHora) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O identificador da venda é obrigatório.");
        }
        if (evento == null) {
            throw new IllegalArgumentException("A venda deve estar associada a um evento.");
        }
        if (comprador == null || comprador.isBlank()) {
            throw new IllegalArgumentException("O nome do comprador é obrigatório.");
        }
        if (dataHora == null) {
            throw new IllegalArgumentException("A data e hora da venda são obrigatórias.");
        }

        this.id = id.trim().toUpperCase();
        this.evento = evento;
        this.comprador = comprador.trim();
        this.dataHora = dataHora;
        this.ingressos = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public Evento getEvento() {
        return evento;
    }

    public String getComprador() {
        return comprador;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public List<Ingresso> getIngressos() {
        return Collections.unmodifiableList(ingressos);
    }

    public void adicionarIngresso(Ingresso ingresso) {
        if (ingresso == null) {
            throw new IllegalArgumentException("Não é possível adicionar um ingresso nulo à venda.");
        }
        if (!ingresso.getEvento().equals(this.evento)) {
            throw new IllegalArgumentException(
                    "O ingresso " + ingresso.getId() + " pertence a outro evento.");
        }

        boolean cpfDuplicadoNaVenda = ingressos.stream()
                .anyMatch(i -> i.getParticipanteCpf().equals(ingresso.getParticipanteCpf()));

        if (cpfDuplicadoNaVenda) {
            throw new IllegalArgumentException(
                    "O CPF " + ingresso.getParticipanteCpf() + " já possui ingresso nesta venda.");
        }

        this.ingressos.add(ingresso);
    }

    // Exemplo 1 de Polimorfismo e Stream
    public double calcularValorTotal() {
        return ingressos.stream()
                .mapToDouble(ingresso -> ingresso.calcularPreco(ingresso.getEvento(), ingresso.getModalidadeEvento()))
                .sum();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Venda venda)) return false;
        return Objects.equals(id, venda.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Venda %s | Evento: %s | Comprador: %s | Ingressos: %d | Total: R$ %.2f",
                id, evento.getId(), comprador, ingressos.size(), calcularValorTotal());
    }
}
