package br.erick.poo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

public class Evento {
    private final String id;
    private final String titulo;
    private final String descricao;
    private final LocalDate data;
    private final LocalTime horarioInicio;
    private final String local;
    private final int capacidade;
    private final double precoBase;

    public Evento(String id, String titulo, String descricao, LocalDate data, String local, int capacidade, double precoBase, LocalTime horarioInicio) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O identificador do evento é obrigatório.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título do evento é obrigatório.");
        }
        if (data == null || horarioInicio == null) {
            throw new IllegalArgumentException("Data e horário de início são obrigatórios.");
        }
        if (local == null || local.isBlank()) {
            throw new IllegalArgumentException("O local do evento é obrigatório.");
        }
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade máxima deve ser maior que zero.");
        }
        if (precoBase < 0.0) {
            throw new IllegalArgumentException("O preço-base não pode ser negativo.");
        }

        this.id = id.trim().toUpperCase();
        this.titulo = titulo.trim();
        this.descricao = descricao != null ? descricao.trim() : "";
        this.data = data;
        this.local = local.trim();
        this.capacidade = capacidade;
        this.precoBase = precoBase;
        this.horarioInicio = horarioInicio;
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public String getLocal() {
        return local;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public boolean isPassado() {
        LocalDateTime inicioEvento = LocalDateTime.of(this.data, this.horarioInicio);
        return inicioEvento.isBefore(LocalDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Evento evento)) return false;
        return Objects.equals(id, evento.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s às %s | %s)", id, titulo, data, horarioInicio, local);
    }
}
