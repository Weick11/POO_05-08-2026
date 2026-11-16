package poo.erick.br;

public class Inteira extends Ingresso {
    private final String autor;

    public Inteira(String id, String participante, String cpf){
        super(id, participante, cpf);
    }

    public double calcularPreco(Evento evento){
        return evento.getPrecoBase();
    }

    public boolean permiteEntradaAntecipada(){
        return false;
    }
}
