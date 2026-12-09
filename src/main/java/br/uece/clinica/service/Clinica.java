package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.planos.Plano;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Clinica {
    public record EntradaFila(Paciente paciente, LocalDate inscritoEm) {}

    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Consulta> consultas = new ArrayList<>();

    private final MedicoService medicoService = new MedicoService(medicos);
    private final PacienteService pacienteService = new PacienteService(pacientes);
    private final AgendaService agendaService = new AgendaService(consultas);
    private final ListaEsperaService listaEsperaService = new ListaEsperaService(agendaService);
    private final ConsultaService consultaService = new ConsultaService(consultas, agendaService, listaEsperaService);
    private final AvaliacaoService avaliacaoService = new AvaliacaoService();
    private final ContaService contaService = new ContaService();
    private final NotificacaoService notificacaoService = new NotificacaoService();
    private final ProntuarioService prontuarioService = new ProntuarioService(consultas);
    private final EstatisticasService estatisticasService = new EstatisticasService(medicos, consultas);

    public void adicionarMedico(Medico medico) { medicoService.adicionarMedico(medico); }

    public List<Medico> getMedicos() { return medicoService.getMedicos(); }

    public List<Consulta> getConsultas() { return consultaService.getConsultas(); }

    public Medico cadastrarMedico(String nome, String crm, Especialidade especialidade,
                                  Collection<Planos> planosAtendidos, double valorBase,
                                  String senha) throws ClinicaException {
        return medicoService.cadastrarMedico(nome, crm, especialidade, planosAtendidos, valorBase, senha);
    }

    public Medico loginMedico(String crm, String senha) throws ClinicaException {
        return medicoService.loginMedico(crm, senha);
    }

    public Paciente cadastrarPaciente(String nome, LocalDate nascimento, String cpf,
                                      String senha, Plano plano) throws ClinicaException {
        return pacienteService.cadastrarPaciente(nome, nascimento, cpf, senha, plano);
    }

    public Paciente loginPaciente(String cpf, String senha) throws ClinicaException {
        return pacienteService.loginPaciente(cpf, senha);
    }

    public List<Medico> buscarMedicos(String termo, Paciente paciente, boolean usarPlano) {
        return medicoService.buscarMedicos(termo, paciente, usarPlano);
    }

    public int limiteDiario(Medico medico) { return agendaService.limiteDiario(medico); }

    public int vagasOcupadas(Medico medico, LocalDate data) { return agendaService.vagasOcupadas(medico, data); }

    public int vagasLivres(Medico medico, LocalDate data) { return agendaService.vagasLivres(medico, data); }

    public Consulta agendar(Paciente paciente, Medico medico, LocalDate data, boolean usarPlano)
            throws ClinicaException {
        return consultaService.agendar(paciente, medico, data, usarPlano);
    }

    public void registrarHistorica(Consulta c) { consultaService.registrarHistorica(c); }

    public int entrarListaEspera(Paciente paciente, Medico medico, LocalDate data) throws ClinicaException {
        return listaEsperaService.entrarListaEspera(paciente, medico, data);
    }

    public int posicaoNaFila(Paciente paciente, Medico medico, LocalDate data) {
        return listaEsperaService.posicaoNaFila(paciente, medico, data);
    }

    public List<EntradaFila> getListaEspera(Medico medico, LocalDate data) {
        return listaEsperaService.getListaEspera(medico, data);
    }

    public void sairDaListaEspera(Paciente paciente, Medico medico, LocalDate data) {
        listaEsperaService.sairDaListaEspera(paciente, medico, data);
    }

    public void cancelar(Paciente paciente, Consulta consulta) throws ClinicaException {
        consultaService.cancelar(paciente, consulta);
    }

    public Avaliacao avaliar(Paciente paciente, Consulta consulta, int nota, String texto) throws ClinicaException {
        return avaliacaoService.avaliar(paciente, consulta, nota, texto);
    }

    public void pagar(Paciente paciente, Conta conta) throws ClinicaException {
        contaService.pagar(paciente, conta);
    }

    public boolean atualizarDados(Paciente solicitante, Paciente paciente, String novoNome, Plano novoPlano)
            throws ClinicaException {
        return pacienteService.atualizarDados(solicitante, paciente, novoNome, novoPlano);
    }

    public void alterarSenha(Paciente solicitante, Paciente paciente, String senhaAtual, String novaSenha)
            throws ClinicaException {
        pacienteService.alterarSenha(solicitante, paciente, senhaAtual, novaSenha);
    }

    public List<Mensagem> notificacoesDoPaciente(Paciente paciente) {
        return notificacaoService.notificacoesDoPaciente(paciente);
    }

    public void marcarNotificacaoComoLida(Paciente paciente, Mensagem mensagem) throws ClinicaException {
        notificacaoService.marcarNotificacaoComoLida(paciente, mensagem);
    }

    public int marcarTodasNotificacoesComoLidas(Paciente paciente) {
        return notificacaoService.marcarTodasNotificacoesComoLidas(paciente);
    }

    public List<Consulta> consultasDoDia(Medico medico, LocalDate data) {
        return consultaService.consultasDoDia(medico, data);
    }

    public void realizarConsulta(Medico medico, Consulta consulta, String sintomas, String diagnostico,
                                 String tratamento, String medicamentos, String exames,
                                 String observacao) throws ClinicaException {
        consultaService.realizarConsulta(medico, consulta, sintomas, diagnostico, tratamento, medicamentos,
                exames, observacao);
    }

    public boolean medicoAutorizado(Medico medico, Paciente paciente) {
        return prontuarioService.medicoAutorizado(medico, paciente);
    }

    public List<Paciente> pacientesDoMedico(Medico medico, String termo) {
        return prontuarioService.pacientesDoMedico(medico, termo);
    }

    public List<Prontuario> historicoDoPaciente(Medico medico, Paciente paciente) throws ClinicaException {
        return prontuarioService.historicoDoPaciente(medico, paciente);
    }

    public Estatisticas estatisticas() { return estatisticasService.estatisticas(); }
}
