package poo.erick.br;

import java.time.LocalDate;
import java.time.LocalTime;

public class Evento{
    private String id, titulo, descricao, local;
    private LocalDate data;
    private int capacidade;
    private BigDecimal precoBase;
    private LocalTime horarioInicio;

    public Evento(String id, String titulo, String descricao, String local, int capacidade, BigDecimal precoBase, LocalDate data, LocalTime horarioInicio){
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.local = local;
        this.data = data;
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

    public String getLocal() {
        return local;
    }

    public LocalDate getData() {
        return data;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public boolean isPassado(){
        if(LocalTime.now.isAfter(horarioInicio))
            return true;
        return false;
    }

}
