package poo.erick.br;

public class Evento {
    private String titulo, descricao, local;
    private int capacidade, identificador;
    private double precoBase;
    private Date dataEvento;
    private Time horario;

    public Evento(int identificador, String titulo, String descricao, String local, int capacidade, double precoBase, Date dataEvento, Time horario) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.descricao = descricao;
        this.local = local;
        this.capacidade = capacidade;
        this.precoBase = precoBase;
        this.dataEvento = dataEvento;
        this.horario = horario;
    }


}
