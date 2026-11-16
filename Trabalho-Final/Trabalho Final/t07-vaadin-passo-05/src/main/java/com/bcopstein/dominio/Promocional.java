package poo.erick.br;

import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;

public class Promocional extends Ingresso {


    public Promocional(String id, String participante, String cpf, ModalidadeEvento modalidade){
        super(id, participante, cpf, modalidade);
    }


    public double calcularPreco(Evento evento){
        if(contarIngressosPromocionais() < getModalidade().getLimitePromo())
            return (evento.getPrecoBase() * getModalidade().getDescontoPromo())/100;
        return evento.getPrecoBase();
    }

    public boolean permiteEntradaAntecipada(){
        return false;
    }
}
