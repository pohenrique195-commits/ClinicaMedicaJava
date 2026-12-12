package model;

import java.time.LocalDate;

public class Consulta {
    public enum Estado { AGENDADA, REALIZADA, CANCELADA }

    public final Paciente paciente;
    public final Medico medico;
    public final LocalDate data;
    public Estado estado;
    /** true = coberta pelo plano; false = particular (gera conta). */
    public final boolean coberta;
    public boolean paga;
    public boolean avaliada;
    public Prontuario prontuario;

    public Consulta(Paciente paciente, Medico medico, LocalDate data, Estado estado, boolean coberta) {
        this.paciente = paciente;
        this.medico = medico;
        this.data = data;
        this.estado = estado;
        this.coberta = coberta;
    }

    public double valor() { return coberta ? 0 : medico.valorBase; }

    /** Consulta particular ainda cobrada (não cancelada) gera conta. */
    public boolean geraConta() { return !coberta && estado != Estado.CANCELADA; }
}
