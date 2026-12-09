package br.uece.clinica.service;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConsultaService {
    private final List<Consulta> consultas;
    private final AgendaService agenda;
    private final ListaEsperaService listaEspera;

    public ConsultaService(List<Consulta> consultas, AgendaService agenda, ListaEsperaService listaEspera) {
        this.consultas = consultas;
        this.agenda = agenda;
        this.listaEspera = listaEspera;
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
        if (consulta.getPaciente() != paciente)
            throw new ClinicaException("Só o próprio paciente pode cancelar esta consulta.");
        consulta.cancelar();
        paciente.adicionarMensagem(new Mensagem("Consulta cancelada",
                "A consulta de " + consulta.getData().format(ServiceUtil.FMT) + " com " + consulta.getMedico().getNome()
                        + " foi CANCELADA."));
        listaEspera.promoverPrimeiroDaFila(consulta.getMedico(), consulta.getData());
    }

    public List<Consulta> consultasDoDia(Medico medico, LocalDate data) {
        List<Consulta> resultado = new ArrayList<>();
        for (Consulta c : consultas) {
            if (c.getMedico() == medico && c.getData().equals(data) && c.getEstado() != StatusConsulta.CANCELADA) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public void realizarConsulta(Medico medico, Consulta consulta, String sintomas, String diagnostico,
                                 String tratamento, String medicamentos, String exames,
                                 String observacao) throws ClinicaException {
        if (!consultas.contains(consulta)) throw new ClinicaException("Consulta inexistente.");
        if (consulta.getMedico() != medico)
            throw new ClinicaException("Esta consulta pertence a outro médico.");
        if (sintomas == null || sintomas.isBlank()) throw new ClinicaException("Registre os sintomas do paciente.");
        if (diagnostico == null || diagnostico.isBlank()) throw new ClinicaException("Registre o diagnóstico.");
        consulta.realizar(sintomas.trim(), diagnostico.trim(), limpo(tratamento), limpo(medicamentos),
                limpo(exames), limpo(observacao));
    }

    private static String limpo(String s) { return s == null ? "" : s.trim(); }
}
