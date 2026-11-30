package br.erick.poo;

public enum Modalidade {
    INTEIRA("Inteira"),
    VIP("VIP"),
    MEIA_ENTRADA("Meia-Entrada"),
    PROMOCIONAL("Promocional");

    private final String descricao;

    Modalidade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
