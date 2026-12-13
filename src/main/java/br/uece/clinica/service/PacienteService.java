package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.repository.Persistencia;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PacienteService {
    private final List<Paciente> pacientes;
    private final Persistencia persistencia;

    public PacienteService(List<Paciente> pacientes, Persistencia persistencia) {
        this.pacientes = pacientes;
        this.persistencia = persistencia;
    }

    public Paciente cadastrarPaciente(String nome, LocalDate nascimento, String cpf,
                                      String senha, Plano plano) throws ClinicaException {
        if (nome == null || nome.isBlank()) throw new ClinicaException("Informe o nome completo.");
        if (nascimento == null || !nascimento.isBefore(LocalDate.now()))
            throw new ClinicaException("Informe uma data de nascimento válida.");
        String cpfLimpo = Paciente.normalizarCpf(cpf);
        if (cpfLimpo.length() != 11) throw new ClinicaException("O CPF deve ter 11 dígitos.");
        if (senha == null || senha.length() < 4) throw new ClinicaException("A senha deve ter pelo menos 4 caracteres.");
        if (buscarPorCpf(cpfLimpo) != null) throw new ClinicaException("Já existe um paciente cadastrado com este CPF.");

        Paciente p = new Paciente(nome.trim(), nascimento, cpfLimpo, senha, plano);
        persistencia.salvar(p);
        pacientes.add(p);
        return p;
    }

    public Paciente loginPaciente(String cpf, String senha) throws ClinicaException {
        Paciente p = buscarPorCpf(Paciente.normalizarCpf(cpf));
        if (p == null || !p.autenticar(senha)) throw new ClinicaException("CPF ou senha inválidos.");
        return p;
    }

    private Paciente buscarPorCpf(String cpfLimpo) {
        for (Paciente p : pacientes) if (p.getCpf().equals(cpfLimpo)) return p;
        return null;
    }

    public boolean atualizarDados(Paciente solicitante, Paciente paciente, String novoNome, Plano novoPlano)
            throws ClinicaException {
        exigirProprioPaciente(solicitante, paciente);
        if (novoNome == null || novoNome.isBlank()) throw new ClinicaException("Informe o nome completo.");
        if (novoPlano == null) throw new ClinicaException("Escolha o plano.");

        String nome = novoNome.trim();
        boolean mudouNome = !nome.equals(paciente.getNome());
        boolean mudouPlano = !novoPlano.getNome().equals(paciente.getPlano().getNome());
        if (mudouPlano && temConsultaAgendadaPeloPlano(paciente))
            throw new ClinicaException("Não é possível trocar de plano com consultas agendadas pelo plano atual. "
                    + "Cancele-as ou aguarde o atendimento.");
        if (!mudouNome && !mudouPlano) return false;

        List<String> mudancas = new ArrayList<>();
        if (mudouNome) {
            paciente.alterarNome(nome);
            mudancas.add("nome alterado para " + nome);
        }
        if (mudouPlano) {
            paciente.alterarPlano(novoPlano);
            mudancas.add("plano alterado para " + (novoPlano.temCobertura() ? novoPlano.getNome() : "sem plano"));
        }
        persistencia.emTransacao(() -> {
            persistencia.salvar(paciente);
            ServiceUtil.notificar(persistencia, paciente, new Mensagem("Dados atualizados",
                    "Seus dados foram atualizados em " + LocalDate.now().format(ServiceUtil.FMT) + ": "
                            + String.join("; ", mudancas) + "."));
        });
        return true;
    }

    public void alterarSenha(Paciente solicitante, Paciente paciente, String senhaAtual, String novaSenha)
            throws ClinicaException {
        exigirProprioPaciente(solicitante, paciente);
        if (!paciente.autenticar(senhaAtual)) throw new ClinicaException("A senha atual está incorreta.");
        if (novaSenha == null || novaSenha.length() < 4)
            throw new ClinicaException("A senha deve ter pelo menos 4 caracteres.");
        if (novaSenha.equals(senhaAtual)) throw new ClinicaException("A nova senha deve ser diferente da atual.");

        paciente.alterarSenha(novaSenha);
        persistencia.emTransacao(() -> {
            persistencia.salvar(paciente);
            ServiceUtil.notificar(persistencia, paciente, new Mensagem("Senha alterada",
                    "A senha da sua conta foi alterada em " + LocalDate.now().format(ServiceUtil.FMT)
                            + ". Se não foi você, procure a clínica."));
        });
    }

    private static void exigirProprioPaciente(Paciente solicitante, Paciente paciente) throws ClinicaException {
        if (!ServiceUtil.mesmo(solicitante, paciente))
            throw new ClinicaException("Só o próprio paciente pode alterar os seus dados.");
    }

    private static boolean temConsultaAgendadaPeloPlano(Paciente paciente) {
        for (Consulta c : paciente.getConsultas()) {
            if (c.getEstado() == StatusConsulta.AGENDADA && c.isUsaPlano()) return true;
        }
        return false;
    }
}
