package br.uece.clinica.model;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.enums.StatusPagamento;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.UUID;

@DatabaseTable(tableName = "conta")
public class Conta {

    @DatabaseField(id = true)
    private String id;

    @DatabaseField(canBeNull = false, unique = true)
    private String consultaId;

    @DatabaseField(canBeNull = false, index = true)
    private String pacienteCpf;

    @DatabaseField
    private double valor;

    @DatabaseField(canBeNull = false, dataType = DataType.ENUM_STRING)
    private StatusPagamento status;

    // Sem anotação: não vão para a tabela
    private Paciente paciente;
    private Consulta consulta;

    Conta() {}

    public Conta(double valor, Paciente paciente, Consulta consulta) {
        this.id = UUID.randomUUID().toString();
        this.valor = valor;
        this.status = StatusPagamento.PENDENTE;
        this.paciente = paciente;
        this.pacienteCpf = paciente.getCpf();
        this.consulta = consulta;
        this.consultaId = consulta.getId();
    }

    public void vincular(Paciente paciente, Consulta consulta) {
        this.paciente = paciente;
        this.consulta = consulta;
    }

    public String getId() { return id; }
    public String getConsultaId() { return consultaId; }
    public String getPacienteCpf() { return pacienteCpf; }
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