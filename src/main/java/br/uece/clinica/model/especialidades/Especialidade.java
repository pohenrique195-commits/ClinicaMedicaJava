package br.uece.clinica.model.especialidades;

import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.Planos;

public abstract class Especialidade {
    private final String nome;

    protected Especialidade(String nome) { this.nome = nome; }

    public String getNome() { return nome; }

    public int getLimiteDiario() { return 3; }

    public double calcularValor(double valorBase) { return valorBase; }

    public boolean aceitaPlano(Planos plano) { return true; }

    public String motivoDeRecusa(Paciente paciente) { return null; }

    public final boolean aceitaPaciente(Paciente paciente) { return motivoDeRecusa(paciente) == null; }

    public String getRestricao() { return ""; }
}
