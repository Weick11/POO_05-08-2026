package com.bcopstein.dominio;

import java.time.Year;

/**
 * Um item do acervo da biblioteca.
 * Cada tipo concreto define seu próprio prazo de empréstimo e sua multa:
 * é aqui que está o polimorfismo do domínio.
 */
public abstract class Ingresso {
    private String id, participante, cpf, justificativa;
    private ModalidadeEvento modalidade;
    private Modalidade m;

    public Ingresso(String id, String participante, String cpf, String justificativa) {
        this.id = id;
        this.participante = participante;
        this.cpf = cpf;
        this.justificativa = justificativa;
    }

    public Ingresso(String id, String participante, String cpf, ModalidadeEvento modalidade) {
        this.id = id;
        this.participante = participante;
        this.cpf = cpf;
        this.modalidade = modalidade;
    }

    public Ingresso(String id, String participante, String cpf) {
        this.id = id;
        this.participante = participante;
        this.cpf = cpf;
    }

    public void criar(Modalidade m, ModalidadeEvento modalidade, String id, String participante, String cpf, String justificativa){
        switch (m) {
            case INTEIRA: new Inteiro(id, participante, cpf);
                break;
            case MEIA_ENTRADA: new MeiaEntrada(id, participante, cpf, justificativa);
                break;
            case VIP: new VIP(id, participante, cpf);
                break;
            case PROMOCIONAL: if(contarIngressosPromocionais() < modalidade.getLimitePromo())
                                    Promocional(id, participante, cpf, modalidade);
                                else throw new IllegalStateException("Limite de ingressos promocionais atingido");
        }
    }

    public abstract double calcularPreco(Evento evento);

    public abstract boolean permiteEntradaAntecipada();

    public String getId() {
        return id;
    }

    public ModalidadeEvento getModalidade(){
        return modalidade;
    }

    public String getParticipante() {
        return participante;
    }
}
