package br.uece.clinica.model;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.enums.StatusPagamento;

import java.util.UUID;

public class Conta {

    private final String id;
    private final double valor;
    private StatusPagamento status;
    private final Paciente paciente;
    private final Consulta consulta;

    public Conta(double valor, Paciente paciente, Consulta consulta) {
        this.id = UUID.randomUUID().toString();
        this.valor = valor;
        this.status = StatusPagamento.PENDENTE;
        this.paciente = paciente;
        this.consulta = consulta;
    }

    public String getId() { return id; }
    public double getValor() { return valor; }
    public StatusPagamento getStatus() { return status; }
    public Paciente getPaciente() { return paciente; }
    public Consulta getConsulta() { return consulta; }
    public boolean isPaga() { return status == StatusPagamento.PAGA; }


    public void pagar() throws ClinicaException {
        if (isPaga()) throw new ClinicaException("Esta conta já foi paga.");
        status = StatusPagamento.PAGA;
    }
}
