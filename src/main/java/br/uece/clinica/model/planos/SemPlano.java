package br.uece.clinica.model.planos;

public class SemPlano extends Plano {
    public SemPlano() { super("Não tenho plano", 0.0); }

    @Override
    public int getLimiteConsultas() { return 0; }
}
