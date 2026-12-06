package br.uece.clinica.model.enums;

import br.uece.clinica.model.planos.Plano;

public enum Planos {
    STANDARD("Standard"), ESSENCIAL("Essencial"), PREMIUM("Premium");

    private final String nome;

    Planos(String nome) { this.nome = nome; }

    public String getNome() { return nome; }

    public static Planos de(Plano plano) {
        if (plano == null) return null;
        for (Planos p : values()) {
            if (p.nome.equalsIgnoreCase(plano.getNome())) return p;
        }
        return null;
    }
}
