package br.uece.clinica.model;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.enums.StatusConsulta;

import java.time.LocalDate;
import java.util.UUID;

public class Consulta {
    private final String id;
    private final LocalDate data;
    private final Medico medico;
    private final Paciente paciente;
    private StatusConsulta estado;
    private final boolean usaPlano;
    private final double valor;
    private Conta pagamento;
    private Prontuario prontuario;
    private Avaliacao avaliacao;

    public Consulta(LocalDate data, Medico medico, Paciente paciente, boolean usaPlano) {
        this.id = UUID.randomUUID().toString();
        this.data = data;
        this.medico = medico;
        this.paciente = paciente;
        this.usaPlano = usaPlano;
        // valor cobrado do paciente: fixado na hora do agendamento (pelo plano não se paga nada)
        this.valor = usaPlano ? 0.0 : medico.getValorConsulta();
        this.estado = StatusConsulta.AGENDADA;
    }

    public String getId() { return id; }
    public LocalDate getData() { return data; }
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
