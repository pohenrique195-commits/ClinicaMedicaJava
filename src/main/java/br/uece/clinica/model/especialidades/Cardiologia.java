package br.uece.clinica.model.especialidades;

import br.uece.clinica.model.enums.Planos;

public class Cardiologia extends Especialidade {
    public Cardiologia() { super("Cardiologia"); }

    @Override
    public double calcularValor(double valorBase) { return valorBase * 1.20; }

    @Override
    public boolean aceitaPlano(Planos plano) { return plano != Planos.STANDARD; }
}
