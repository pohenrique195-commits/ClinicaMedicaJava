package br.uece.clinica.model;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.enums.StatusConsulta;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.time.LocalDate;
import java.util.UUID;

@DatabaseTable(tableName = "consulta")
public class Consulta {
    @DatabaseField(id = true)
    private String id;

    @DatabaseField(canBeNull = false)
    private String dataIso;

    @DatabaseField(canBeNull = false, index = true)
    private String medicoId;

    @DatabaseField(canBeNull = false, index = true)
    private String pacienteCpf;

    @DatabaseField(canBeNull = false, dataType = DataType.ENUM_STRING)
    private StatusConsulta estado;

    @DatabaseField
    private boolean usaPlano;

    @DatabaseField
    private double valor;


    private Medico medico;
    private Paciente paciente;
    private Conta pagamento;
    private Prontuario prontuario;
    private Avaliacao avaliacao;

    Consulta() {}

    public Consulta(LocalDate data, Medico medico, Paciente paciente, boolean usaPlano) {
        this.id = UUID.randomUUID().toString();
        this.dataIso = data.toString();
        this.medico = medico;
        this.medicoId = medico.getCRM();
        this.paciente = paciente;
        this.pacienteCpf = paciente.getCpf();
        this.usaPlano = usaPlano;
        this.valor = usaPlano ? 0.0 : medico.getValorConsulta();
        this.estado = StatusConsulta.AGENDADA;
    }


    public String getMedicoId() { return medicoId; }
    public String getPacienteCpf() { return pacienteCpf; }

    public void vincular(Medico m, Paciente p) { this.medico = m; this.paciente = p; }
    public void vincularPagamento(Conta c) { this.pagamento = c; }
    public void vincularProntuario(Prontuario p) { this.prontuario = p; }
    public void vincularAvaliacao(Avaliacao a) { this.avaliacao = a; }

    public String getId() { return id; }
    public LocalDate getData() { return LocalDate.parse(dataIso); }
    public Medico getMedico() { return medico; }
    public Paciente getPaciente() { return paciente; }
    public StatusConsulta getEstado() { return estado; }
    public boolean isUsaPlano() { return usaPlano; }
    public double getValor() { return valor; }
    public Conta getPagamento() { return pagamento; }
    public Prontuario getProntuario() { return prontuario; }
    public Avaliacao getAvaliacao() { return avaliacao; }

    public void cancelar() throws ClinicaException {
        if (estado != StatusConsulta.AGENDADA) {
            throw new ClinicaException("Só é possível cancelar consultas AGENDADAS (esta está " + estado + ").");
        }
        estado = StatusConsulta.CANCELADA;
    }

    public void realizar(String sintomas, String diagnostico, String tratamento,
                         String medicamentos, String exames, String observacao) throws ClinicaException {
        if (estado != StatusConsulta.AGENDADA) {
            throw new ClinicaException("Só é possível realizar consultas AGENDADAS (esta está " + estado + ").");
        }
        estado = StatusConsulta.REALIZADA;
        prontuario = new Prontuario(this, sintomas, diagnostico, tratamento, medicamentos, exames, observacao);
        paciente.adicionarProntuario(prontuario);
        if (!usaPlano) {
            pagamento = new Conta(valor, paciente, this);
        }
    }

    public void avaliar(Avaliacao nova) throws ClinicaException {
        if (estado != StatusConsulta.REALIZADA) {
            throw new ClinicaException("Só consultas REALIZADAS podem ser avaliadas.");
        }
        if (avaliacao != null) {
            throw new ClinicaException("Esta consulta já foi avaliada.");
        }
        avaliacao = nova;
    }
}
