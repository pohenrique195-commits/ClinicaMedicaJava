package model;

import util.Formato;

/** Planos de saúde oferecidos pela clínica. */
public enum Plano {
    NENHUM("Não tenho plano", 0, 0, "Sem mensalidade. Consultas pagas pelo valor cheio."),
    STANDARD("Standard", 67.00, 3, "3 consultas gratuitas por mês."),
    ESSENCIAL("Essencial", 115.00, 5, "5 consultas gratuitas por mês."),
    PREMIUM("Premium", 299.90, -1, "Consultas ilimitadas.");

    public final String nome;
    public final double mensalidade;
    public final int limite; // -1 = ilimitado
    public final String descricao;

    Plano(String nome, double mensalidade, int limite, String descricao) {
        this.nome = nome;
        this.mensalidade = mensalidade;
        this.limite = limite;
        this.descricao = descricao;
    }

    public boolean temPlano() { return this != NENHUM; }

    public boolean ilimitado() { return limite < 0; }

    public String tituloComPreco() { return nome + " · " + Formato.moeda(mensalidade) + "/mês"; }

    public String resumoLimite() { return ilimitado() ? "ilimitado" : limite + " consultas"; }

    @Override
    public String toString() { return temPlano() ? tituloComPreco() : nome; }
}
