package br.uece.clinica.service;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.repository.Persistencia;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConsultaService {
    private final List<Consulta> consultas;
    private final AgendaService agenda;
    private final ListaEsperaService listaEspera;
    private final Persistencia persistencia;

    public ConsultaService(List<Consulta> consultas, AgendaService agenda, ListaEsperaService listaEspera,
                           Persistencia persistencia) {
        this.consultas = consultas;
        this.agenda = agenda;
        this.listaEspera = listaEspera;
        this.persistencia = persistencia;
    }

    public List<Consulta> getConsultas() { return Collections.unmodifiableList(consultas); }

    public Consulta agendar(Paciente paciente, Medico medico, LocalDate data, boolean usarPlano)
            throws ClinicaException {
        agenda.validarData(data);
        if (agenda.temConsultaAtiva(paciente, medico, data))
            throw new ClinicaException("Você já tem consulta com " + medico.getNome() + " em " + data.format(ServiceUtil.FMT) + ".");
        agenda.validarPacienteAceito(medico, paciente);
        if (usarPlano) agenda.validarUsoDoPlano(paciente, medico, data);
        if (agenda.vagasLivres(medico, data) == 0)
            throw new AgendaLotadaException("A agenda de " + data.format(ServiceUtil.FMT) + " está lotada ("
                    + agenda.limiteDiario(medico) + " de " + agenda.limiteDiario(medico) + " vagas).");

        Consulta c = new Consulta(data, medico, paciente, usarPlano);
        agenda.registrar(c);
        listaEspera.removerDaFila(paciente, medico, data);
        return c;
    }

    public void registrarHistorica(Consulta c) { agenda.registrar(c); }

    public void cancelar(Paciente paciente, Consulta consulta) throws ClinicaException {
        if (!ServiceUtil.mesmo(consulta.getPaciente(), paciente))
            throw new ClinicaException("Só o próprio paciente pode cancelar esta consulta.");
        consulta.cancelar();
        persistencia.emTransacao(() -> {
            persistencia.salvar(consulta);
            ServiceUtil.notificar(persistencia, paciente, new Mensagem("Consulta cancelada",
                    "A consulta de " + consulta.getData().format(ServiceUtil.FMT) + " com "
                            + consulta.getMedico().getNome() + " foi CANCELADA."));
            listaEspera.promoverPrimeiroDaFila(consulta.getMedico(), consulta.getData());
        });
    }

    public List<Consulta> consultasDoDia(Medico medico, LocalDate data) {
        List<Consulta> resultado = new ArrayList<>();
        for (Consulta c : consultas) {
            if (ServiceUtil.mesmo(c.getMedico(), medico) && c.getData().equals(data)
                    && c.getEstado() != StatusConsulta.CANCELADA) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public void realizarConsulta(Medico medico, Consulta consulta, String sintomas, String diagnostico,
                                 String tratamento, String medicamentos, String exames,
                                 String observacao) throws ClinicaException {
        if (consulta == null || consultas.stream().noneMatch(c -> c.getId().equals(consulta.getId())))
            throw new ClinicaException("Consulta inexistente.");
        if (!ServiceUtil.mesmo(consulta.getMedico(), medico))
            throw new ClinicaException("Esta consulta pertence a outro médico.");
        if (sintomas == null || sintomas.isBlank()) throw new ClinicaException("Registre os sintomas do paciente.");
        if (diagnostico == null || diagnostico.isBlank()) throw new ClinicaException("Registre o diagnóstico.");
        consulta.realizar(sintomas.trim(), diagnostico.trim(), limpo(tratamento), limpo(medicamentos),
                limpo(exames), limpo(observacao));
        persistencia.emTransacao(() -> {
            persistencia.salvar(consulta);
            persistencia.salvar(consulta.getProntuario());
            if (consulta.getPagamento() != null) persistencia.salvar(consulta.getPagamento());
        });
    }

    private static String limpo(String s) { return s == null ? "" : s.trim(); }
}
