package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.repository.Persistencia;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class AgendaService {
    private final List<Consulta> consultas;
    private final Persistencia persistencia;

    public AgendaService(List<Consulta> consultas, Persistencia persistencia) {
        this.consultas = consultas;
        this.persistencia = persistencia;
    }

    public int limiteDiario(Medico medico) { return medico.getEspecialidade().getLimiteDiario(); }

    public int vagasOcupadas(Medico medico, LocalDate data) {
        int n = 0;
        for (Consulta c : consultas) {
            if (ServiceUtil.mesmo(c.getMedico(), medico) && c.getData().equals(data)
                    && c.getEstado() != StatusConsulta.CANCELADA) n++;
        }
        return n;
    }

    public int vagasLivres(Medico medico, LocalDate data) {
        return Math.max(0, limiteDiario(medico) - vagasOcupadas(medico, data));
    }

    public boolean temConsultaAtiva(Paciente p, Medico m, LocalDate data) {
        for (Consulta c : consultas) {
            if (ServiceUtil.mesmo(c.getPaciente(), p) && ServiceUtil.mesmo(c.getMedico(), m)
                    && c.getData().equals(data) && c.getEstado() != StatusConsulta.CANCELADA) return true;
        }
        return false;
    }

    public void validarData(LocalDate data) throws ClinicaException {
        if (data == null) throw new ClinicaException("Escolha uma data.");
        if (data.isBefore(LocalDate.now())) throw new ClinicaException("Não é possível agendar em uma data passada.");
    }

    public void validarPacienteAceito(Medico medico, Paciente paciente) throws ClinicaException {
        String motivo = medico.getEspecialidade().motivoDeRecusa(paciente);
        if (motivo != null) throw new ClinicaException(motivo);
    }

    public void validarUsoDoPlano(Paciente paciente, Medico medico, LocalDate data) throws ClinicaException {
        if (!paciente.getPlano().temCobertura())
            throw new ClinicaException("Você não tem plano. Agende como consulta particular.");
        if (!medico.atende(paciente.getPlano()))
            throw new ClinicaException(medico.getNome() + " não atende o plano " + paciente.getPlano().getNome() + ".");
        if (paciente.consultasPlanoDisponiveis(YearMonth.from(data)) <= 0)
            throw new ClinicaException("Suas consultas gratuitas deste mês acabaram. Agende como consulta particular.");
    }

    public void registrar(Consulta c) {
        consultas.add(c);
        c.getPaciente().adicionarConsulta(c);
        persistencia.salvar(c);
    }
}
