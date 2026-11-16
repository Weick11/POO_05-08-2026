package poo.erick.br;

public class Inteira extends Ingresso {

    public Inteira(String id, String participante, String cpf, String justificativa){
        super(id, participante, cpf, justificativa);
    }

    public double calcularPreco(Evento evento){
        return evento.getPrecoBase()/2;
    }

    public boolean permiteEntradaAntecipada(){
        return false;
    }
}
