package br.uece.clinica.model.especialidades;

import br.uece.clinica.model.enums.Planos;

public class Neurologia extends Especialidade {
    public Neurologia() { super("Neurologia"); }

    @Override
    public int getLimiteDiario() { return 1; }

    @Override
    public boolean aceitaPlano(Planos plano) { return plano == Planos.PREMIUM; }
}
