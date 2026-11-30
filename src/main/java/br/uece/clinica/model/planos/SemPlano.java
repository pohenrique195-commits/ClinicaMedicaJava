package br.uece.clinica.model.planos;

/** Null Object: paciente que marcou "Não tenho plano". Evita null espalhado pelo código. */
public class SemPlano extends Plano {
    public SemPlano() { super("Não tenho plano", 0.0); }

    @Override
    public int getLimiteConsultas() { return 0; }
}
