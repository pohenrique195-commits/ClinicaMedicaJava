package br.uece.clinica.model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.time.LocalDate;
import java.util.UUID;

@DatabaseTable(tableName = "prontuario")
public class Prontuario {

    @DatabaseField(id = true)
    private String id;

    @DatabaseField(canBeNull = false, unique = true)
    private String consultaId;

    @DatabaseField
    private String sintomas;

    @DatabaseField
    private String diagnostico;

    @DatabaseField
    private String tratamento;

    @DatabaseField
    private String medicamentos;

    @DatabaseField
    private String exames;

    @DatabaseField
    private String observacao;

    private Consulta consulta;
    private Medico medico;
    private LocalDate data;

    Prontuario() {}

    public Prontuario(Consulta consulta, String sintomas, String diagnostico, String tratamento,
                      String medicamentos, String exames, String observacao) {
        this.id = UUID.randomUUID().toString();
        this.consulta = consulta;
        this.consultaId = consulta.getId();
        this.medico = consulta.getMedico();
        this.data = consulta.getData();
        this.sintomas = sintomas;
        this.diagnostico = diagnostico;
        this.tratamento = tratamento;
        this.medicamentos = medicamentos;
        this.exames = exames;
        this.observacao = observacao;
    }

    public void vincular(Consulta consulta) {
        this.consulta = consulta;
        this.medico = consulta.getMedico();
        this.data = consulta.getData();
    }

    public String getId() { return id; }
    public String getConsultaId() { return consultaId; }
    public Consulta getConsulta() { return consulta; }
    public Medico getMedico() { return medico; }
    public LocalDate getData() { return data; }
    public String getSintomas() { return sintomas; }
    public String getDiagnostico() { return diagnostico; }
    public String getTratamento() { return tratamento; }
    public String getMedicamentos() { return medicamentos; }
    public String getExames() { return exames; }
    public String getObservacao() { return observacao; }
}