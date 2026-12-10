package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.enums.StatusConsulta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ProntuarioService {
    private final List<Consulta> consultas;

    public ProntuarioService(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public boolean medicoAutorizado(Medico medico, Paciente paciente) {
        for (Consulta c : paciente.getConsultas()) {
            if (ServiceUtil.mesmo(c.getMedico(), medico) && c.getEstado() != StatusConsulta.CANCELADA) return true;
        }
        return false;
    }

    public List<Paciente> pacientesDoMedico(Medico medico, String termo) {
        String t = ServiceUtil.normalizar(termo);
        Set<Paciente> unicos = new LinkedHashSet<>();
        for (Consulta c : consultas) {
            if (ServiceUtil.mesmo(c.getMedico(), medico) && c.getEstado() != StatusConsulta.CANCELADA
                    && (t.isEmpty() || ServiceUtil.normalizar(c.getPaciente().getNome()).contains(t))) {
                unicos.add(c.getPaciente());
            }
        }
        List<Paciente> lista = new ArrayList<>(unicos);
        lista.sort(Comparator.comparing(p -> ServiceUtil.normalizar(p.getNome())));
        return lista;
    }

    /** Só os atendimentos feitos por este médico (aba Pacientes); o histórico completo é o do atendimento. */
    public List<Prontuario> atendimentosDoMedico(Medico medico, Paciente paciente) throws ClinicaException {
        List<Prontuario> lista = historicoDoPaciente(medico, paciente);
        lista.removeIf(p -> !ServiceUtil.mesmo(p.getMedico(), medico));
        return lista;
    }

    public List<Prontuario> historicoDoPaciente(Medico medico, Paciente paciente) throws ClinicaException {
        if (!medicoAutorizado(medico, paciente))
            throw new ClinicaException("Acesso restrito: você não está autorizado a atender este paciente.");
        List<Prontuario> historico = new ArrayList<>(paciente.getHistorico());
        historico.sort(Comparator.comparing(Prontuario::getData).reversed());
        return historico;
    }
}
