package br.uece.clinica.model;

public class Avaliacao {
    private final Consulta consulta;
    private final String texto;
    private final int nota;   // 1 a 5

    public Avaliacao(Consulta consulta, String texto, int nota) {
        this.consulta = consulta;
        this.texto = texto;
        this.nota = nota;
    }

    public Consulta getConsulta() { return consulta; }
    public String getTexto() { return texto; }
    public int getNota() { return nota; }
}
