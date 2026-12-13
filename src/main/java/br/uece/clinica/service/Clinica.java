package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.EntradaEspera;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.repository.Persistencia;
import br.uece.clinica.repository.PersistenciaBanco;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Clinica {
    public record EntradaFila(Paciente paciente, LocalDate inscritoEm) {}

    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Consulta> consultas = new ArrayList<>();

    private final MedicoService medicoService;
    private final PacienteService pacienteService;
    private final AgendaService agendaService;
    private final ListaEsperaService listaEsperaService;
    private final ConsultaService consultaService;
    private final AvaliacaoService avaliacaoService;
    private final ContaService contaService;
    private final NotificacaoService notificacaoService;
    private final ProntuarioService prontuarioService;
    private final EstatisticasService estatisticasService;

    /** Clínica só em memória, sem gravar em banco (usada nos testes). */
    public Clinica() { this(Persistencia.NENHUMA); }

    public Clinica(Persistencia persistencia) {
        medicoService = new MedicoService(medicos, persistencia);
        pacienteService = new PacienteService(pacientes, persistencia);
        agendaService = new AgendaService(consultas, persistencia);
        listaEsperaService = new ListaEsperaService(agendaService, persistencia);
        consultaService = new ConsultaService(consultas, agendaService, listaEsperaService, persistencia);
        avaliacaoService = new AvaliacaoService(persistencia);
        contaService = new ContaService(persistencia);
        notificacaoService = new NotificacaoService(persistencia);
        prontuarioService = new ProntuarioService(consultas);
        estatisticasService = new EstatisticasService(medicos, consultas);
    }

    /** Clínica ligada ao banco SQLite: carrega o que já existe e grava cada alteração. */
    public static Clinica comBanco() {
        PersistenciaBanco banco = new PersistenciaBanco();
        Clinica clinica = new Clinica(banco);
        banco.carregar(clinica.medicos, clinica.pacientes, clinica.consultas);
        clinica.restaurarListaEspera(banco.listarFila());
        return clinica;
    }

    /** Devolve à fila as entradas gravadas no banco, ignorando datas que já passaram. */
    private void restaurarListaEspera(List<EntradaEspera> entradas) {
        LocalDate hoje = LocalDate.now();
        for (EntradaEspera e : entradas) {
            if (e.getData().isBefore(hoje)) continue;
            Medico medico = medicos.stream().filter(m -> m.getCRM().equals(e.getMedicoCrm())).findFirst().orElse(null);
            Paciente paciente = pacientes.stream().filter(p -> p.getCpf().equals(e.getPacienteCpf())).findFirst().orElse(null);
            if (medico != null && paciente != null)
                listaEsperaService.restaurar(medico, e.getData(), paciente, e.getInscritoEm());
        }
    }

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

    public List<Prontuario> atendimentosDoMedico(Medico medico, Paciente paciente) throws ClinicaException {
        return prontuarioService.atendimentosDoMedico(medico, paciente);
    }

    public Estatisticas estatisticas() { return estatisticasService.estatisticas(); }
}
