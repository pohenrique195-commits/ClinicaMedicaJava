package br.uece.clinica.model.especialidades;


public abstract class Especialidade {
    private final String nome;

    protected Especialidade(String nome) { this.nome = nome; }

    public String getNome() { return nome; }


    public int getLimiteDiario() { return 3; }


    public double calcularValor(double valorBase) { return valorBase; }
}
