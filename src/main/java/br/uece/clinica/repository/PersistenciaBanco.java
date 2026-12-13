package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.EntradaEspera;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import com.j256.ormlite.misc.TransactionManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PersistenciaBanco implements Persistencia {
    private final MedicoRepository medicos = new MedicoRepository();
    private final PacienteRepository pacientes = new PacienteRepository();
    private final ConsultaRepository consultas = new ConsultaRepository();
    private final ProntuarioRepository prontuarios = new ProntuarioRepository();
    private final ContaRepository contas = new ContaRepository();
    private final AvaliacaoRepository avaliacoes = new AvaliacaoRepository();
    private final MensagemRepository mensagens = new MensagemRepository();
    private final ListaEsperaRepository fila = new ListaEsperaRepository();

    @Override public void salvar(Medico m)      { medicos.salvar(m); }
    @Override public void salvar(Paciente p)    { pacientes.salvar(p); }
    @Override public void salvar(Consulta c)    { consultas.salvar(c); }
    @Override public void salvar(Prontuario p)  { prontuarios.salvar(p); }
    @Override public void salvar(Conta c)       { contas.salvar(c); }
    @Override public void salvar(Avaliacao a)   { avaliacoes.salvar(a); }
    @Override public void salvar(Mensagem m)    { mensagens.salvar(m); }

    @Override
    public void salvarNaFila(Medico medico, LocalDate data, Paciente paciente, LocalDate inscritoEm) {
        fila.salvar(new EntradaEspera(medico, data, paciente, inscritoEm));
    }

    @Override
    public void removerDaFila(Medico medico, LocalDate data, Paciente paciente) {
        fila.remover(medico.getCRM(), data, paciente.getCpf());
    }

    /** As entradas da lista de espera gravadas, na ordem da fila. */
    public List<EntradaEspera> listarFila() { return fila.listarTodas(); }

    @Override
    public void emTransacao(Runnable acao) {
        try {
            TransactionManager.callInTransaction(Banco.getConnection(), () -> {
                acao.run();
                return null;
            });
        } catch (SQLException e) {
            throw new RepositoryException("Erro na transação", e);
        }
    }

    public void carregar(List<Medico> listaMedicos, List<Paciente> listaPacientes, List<Consulta> listaConsultas) {
        listaMedicos.addAll(medicos.listarTodos());
        Map<String, Medico> porCrm = new HashMap<>();
        for (Medico m : listaMedicos) porCrm.put(m.getCRM(), m);
        List<Avaliacao> todasAvaliacoes = new ArrayList<>();

        for (Paciente p : pacientes.listarTodos()) {
            List<Consulta> doPaciente = consultas.listarPorPaciente(p, porCrm);
            List<Prontuario> historico = new ArrayList<>();
            for (Consulta c : doPaciente) {
                Prontuario pr = prontuarios.buscarPorConsulta(c);
                if (pr != null) {
                    c.vincularProntuario(pr);
                    historico.add(pr);
                }
                Conta conta = contas.buscarPorConsulta(c);
                if (conta != null) c.vincularPagamento(conta);
                Avaliacao a = avaliacoes.buscarPorConsulta(c);
                if (a != null) {
                    c.vincularAvaliacao(a);
                    todasAvaliacoes.add(a);
                }
            }
            p.carregarConsultas(doPaciente);
            p.carregarHistorico(historico);
            p.carregarMensagens(mensagens.listarPorPaciente(p.getCpf(), porCrm));
            listaPacientes.add(p);
            listaConsultas.addAll(doPaciente);
        }

        todasAvaliacoes.sort(Comparator.comparingLong(Avaliacao::getCriadaEm));
        for (Avaliacao a : todasAvaliacoes) a.getConsulta().getMedico().adicionarAvaliacao(a);
    }
}
