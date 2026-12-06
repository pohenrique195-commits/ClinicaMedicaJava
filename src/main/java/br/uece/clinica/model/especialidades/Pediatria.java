package br.uece.clinica.model.especialidades;

import br.uece.clinica.model.Paciente;

public class Pediatria extends Especialidade {
    public static final int IDADE_MAXIMA = 18;

    public Pediatria() { super("Pediatria"); }

    @Override
    public int getLimiteDiario() { return 2; }

    @Override
    public String motivoDeRecusa(Paciente paciente) {
        return paciente.getIdade() > IDADE_MAXIMA
                ? "A Pediatria atende apenas pacientes com até " + IDADE_MAXIMA + " anos."
                : null;
    }

    @Override
    public String getRestricao() { return "pacientes com até " + IDADE_MAXIMA + " anos"; }
}
