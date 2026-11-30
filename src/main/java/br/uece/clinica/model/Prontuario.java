package br.uece.clinica.model;

import java.time.LocalDate;
import java.util.UUID;

public class Prontuario {
    private final String id;
    private final Consulta consulta;
    private final Medico medico;
    private final LocalDate data;
    private final String sintomas;
    private final String diagnostico;
    private final String tratamento;
    private final String medicamentos;
    private final String exames;
    private final String observacao;

    public Prontuario(Consulta consulta, String sintomas, String diagnostico, String tratamento,
                      String medicamentos, String exames, String observacao) {
        this.id = UUID.randomUUID().toString();
        this.consulta = consulta;
        this.medico = consulta.getMedico();
        this.data = consulta.getData();
        this.sintomas = sintomas;
        this.diagnostico = diagnostico;
        this.tratamento = tratamento;
        this.medicamentos = medicamentos;
        this.exames = exames;
        this.observacao = observacao;
    }

    public String getId() { return id; }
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
