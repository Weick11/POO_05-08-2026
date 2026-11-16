package poo.erick.br;

public class Inteira extends Ingresso {
    private final String autor;

    public Inteira(String id, String participante, String cpf){
        super(id, participante, cpf);
    }

    public double calcularPreco(Evento evento, ModalidadeEvento modalidade){
        return evento.getPrecoBase()*1.5;
    }

    public boolean permiteEntradaAntecipada(){
        return true;
    }
}
