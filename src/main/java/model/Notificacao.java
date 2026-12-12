package model;

public class Notificacao {
    public final Paciente paciente;
    public final String texto;
    public boolean lida;

    public Notificacao(Paciente paciente, String texto) {
        this.paciente = paciente;
        this.texto = texto;
    }
}
