package br.edu.exemplo.dados;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Venda {
    private String id;
    private String comprador;
    private LocalTime dataHora;
    private Evento evento;
    private List<Ingresso> ingressos = new ArrayList<>();


    public Venda(String id, Evento evento,  String comprador, LocalDateTime dataHora) {
        this.id = id.trim().toUpperCase();
        this.evento = evento;
        this.comprador = comprador.trim();
        this.dataHora = dataHora;
    }

    public double calcularValorTotal(){
        double total;
        for(Ingresso i: ingresso){
            total += i.calcularPreco();
        }
        return total;
    }

    public void addIngresso(Ingresso ingresso){
        ingressos.add(ingresso);
    }

    public String getId() {
        return id;
    }

    public String getComprador() {
        return comprador;
    }

    public LocalTime getDataHora() {
        return dataHora;
    }

    public Evento getEvento() {
        return evento;
    }

    public List<Ingresso> getIngressos() {
        return ingressos;
    }

    @Override
    public String toString() {
      return "Venda [id=" + id + ", comprador=" + comprador + ", dataHora=" + dataHora + ", evento=" + evento + "]";
    }


}
