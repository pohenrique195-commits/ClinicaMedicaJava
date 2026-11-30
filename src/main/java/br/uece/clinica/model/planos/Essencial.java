package br.uece.clinica.model.planos;

public class Essencial extends Plano {
    public Essencial() { super("Essencial", 115.00); }

    @Override
    public int getLimiteConsultas() { return 5; }
}
