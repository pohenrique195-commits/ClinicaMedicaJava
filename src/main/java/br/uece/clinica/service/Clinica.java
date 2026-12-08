package br.uece.clinica.service;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.planos.Plano;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Clinica {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public record EntradaFila(Paciente paciente, LocalDate inscritoEm) {}

    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Consulta> consultas = new ArrayList<>();
    private final Map<String, LinkedList<EntradaFila>> listasEspera = new HashMap<>();

    public void adicionarMedico(Medico medico) { medicos.add(medico); }

    public List<Medico> getMedicos() { return Collections.unmodifiableList(medicos); }

    public List<Consulta> getConsultas() { return Collections.unmodifiableList(consultas); }

    public Medico cadastrarMedico(String nome, String crm, Especialidade especialidade,
                                  Collection<Planos> planosAtendidos, double valorBase,
                                  String senha) throws ClinicaException {
        if (nome == null || nome.isBlank()) throw new ClinicaException("Informe o nome completo.");
        String crmNormalizado = Medico.normalizarCrm(crm);
        if (!Medico.crmValido(crmNormalizado))
            throw new ClinicaException("Informe o CRM no formato CRM/CE 00000.");
        if (buscarMedicoPorCrm(crmNormalizado) != null)
            throw new ClinicaException("Já existe um médico cadastrado com este CRM.");
        if (especialidade == null) throw new ClinicaException("Escolha a especialidade.");
        if (planosAtendidos != null) {
            for (Planos p : planosAtendidos) {
                if (!especialidade.aceitaPlano(p))
                    throw new ClinicaException("A especialidade " + especialidade.getNome()
                            + " não atende o plano " + p.getNome() + ".");
            }
        }
        if (valorBase < 0) throw new ClinicaException("O valor-base da consulta não pode ser negativo.");
        if (senha == null || senha.length() < 4) throw new ClinicaException("A senha deve ter pelo menos 4 caracteres.");

        Medico m = new Medico(nome.trim(), crmNormalizado, especialidade,
                planosAtendidos == null ? new ArrayList<>() : new ArrayList<>(new LinkedHashSet<>(planosAtendidos)),
                valorBase, senha);
        medicos.add(m);
        return m;
    }

    public Medico loginMedico(String crm, String senha) throws ClinicaException {
        Medico m = buscarMedicoPorCrm(Medico.normalizarCrm(crm));
        if (m == null || !m.autenticar(senha)) throw new ClinicaException("CRM ou senha inválidos.");
        return m;
    }

    private Medico buscarMedicoPorCrm(String crm) {
        for (Medico m : medicos) if (m.getCRM().equals(crm)) return m;
        return null;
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

    public List<Medico> buscarMedicos(String termo, Paciente paciente, boolean usarPlano) {
        String t = normalizar(termo);
        List<Medico> resultado = new ArrayList<>();
        for (Medico m : medicos) {
            boolean bate = t.isEmpty() || normalizar(m.getNome()).contains(t)
                    || normalizar(m.getEspecialidade().getNome()).contains(t);
            boolean planoOk = !(usarPlano && paciente.getPlano().temCobertura()) || m.atende(paciente.getPlano());
            boolean pacienteOk = m.getEspecialidade().aceitaPaciente(paciente);
            if (bate && planoOk && pacienteOk) resultado.add(m);
        }
        return resultado;
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    public int limiteDiario(Medico medico) { return medico.getEspecialidade().getLimiteDiario(); }

    public int vagasOcupadas(Medico medico, LocalDate data) {
        int n = 0;
        for (Consulta c : consultas) {
            if (c.getMedico() == medico && c.getData().equals(data) && c.getEstado() != StatusConsulta.CANCELADA) n++;
        }
        return n;
    }

    public int vagasLivres(Medico medico, LocalDate data) {
        return Math.max(0, limiteDiario(medico) - vagasOcupadas(medico, data));
    }

    private boolean temConsultaAtiva(Paciente p, Medico m, LocalDate data) {
        for (Consulta c : consultas) {
            if (c.getPaciente() == p && c.getMedico() == m && c.getData().equals(data)
                    && c.getEstado() != StatusConsulta.CANCELADA) return true;
        }
        return false;
    }

    public Consulta agendar(Paciente paciente, Medico medico, LocalDate data, boolean usarPlano)
            throws ClinicaException {
        validarData(data);
        if (temConsultaAtiva(paciente, medico, data))
            throw new ClinicaException("Você já tem consulta com " + medico.getNome() + " em " + data.format(FMT) + ".");
        validarPacienteAceito(medico, paciente);
        if (usarPlano) validarUsoDoPlano(paciente, medico, data);
        if (vagasLivres(medico, data) == 0)
            throw new AgendaLotadaException("A agenda de " + data.format(FMT) + " está lotada ("
                    + limiteDiario(medico) + " de " + limiteDiario(medico) + " vagas).");

        Consulta c = new Consulta(data, medico, paciente, usarPlano);
        registrar(c);
        removerDaFila(paciente, medico, data);
        return c;
    }

    private void validarData(LocalDate data) throws ClinicaException {
        if (data == null) throw new ClinicaException("Escolha uma data.");
        if (data.isBefore(LocalDate.now())) throw new ClinicaException("Não é possível agendar em uma data passada.");
    }

    private void validarPacienteAceito(Medico medico, Paciente paciente) throws ClinicaException {
        String motivo = medico.getEspecialidade().motivoDeRecusa(paciente);
        if (motivo != null) throw new ClinicaException(motivo);
    }

    private void validarUsoDoPlano(Paciente paciente, Medico medico, LocalDate data) throws ClinicaException {
        if (!paciente.getPlano().temCobertura())
            throw new ClinicaException("Você não tem plano. Agende como consulta particular.");
        if (!medico.atende(paciente.getPlano()))
            throw new ClinicaException(medico.getNome() + " não atende o plano " + paciente.getPlano().getNome() + ".");
        if (paciente.consultasPlanoDisponiveis(YearMonth.from(data)) <= 0)
            throw new ClinicaException("Suas consultas gratuitas deste mês acabaram. Agende como consulta particular.");
    }

    private void registrar(Consulta c) {
        consultas.add(c);
        c.getPaciente().adicionarConsulta(c);
    }

    public void registrarHistorica(Consulta c) { registrar(c); }

    private String chave(Medico m, LocalDate d) { return m.getCRM() + "|" + d; }

    public int entrarListaEspera(Paciente paciente, Medico medico, LocalDate data) throws ClinicaException {
        validarData(data);
        if (temConsultaAtiva(paciente, medico, data))
            throw new ClinicaException("Você já tem consulta com " + medico.getNome() + " nesta data.");
        validarPacienteAceito(medico, paciente);
        if (vagasLivres(medico, data) > 0)
            throw new ClinicaException("Há vagas livres nesta data: agende normalmente.");
        LinkedList<EntradaFila> fila = listasEspera.computeIfAbsent(chave(medico, data), k -> new LinkedList<>());
        if (fila.stream().anyMatch(e -> e.paciente() == paciente))
            throw new ClinicaException("Você já está na lista de espera desta data.");
        fila.addLast(new EntradaFila(paciente, LocalDate.now()));
        return fila.size();
    }

    public int posicaoNaFila(Paciente paciente, Medico medico, LocalDate data) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(medico, data));
        if (fila == null) return 0;
        int i = 1;
        for (EntradaFila e : fila) {
            if (e.paciente() == paciente) return i;
            i++;
        }
        return 0;
    }

    public List<EntradaFila> getListaEspera(Medico medico, LocalDate data) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(medico, data));
        return fila == null ? List.of() : List.copyOf(fila);
    }

    public void sairDaListaEspera(Paciente paciente, Medico medico, LocalDate data) {
        removerDaFila(paciente, medico, data);
    }

    private void removerDaFila(Paciente p, Medico m, LocalDate d) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(m, d));
        if (fila != null) fila.removeIf(e -> e.paciente() == p);
    }

    public void cancelar(Paciente paciente, Consulta consulta) throws ClinicaException {
        if (consulta.getPaciente() != paciente)
            throw new ClinicaException("Só o próprio paciente pode cancelar esta consulta.");
        consulta.cancelar();
        paciente.adicionarMensagem(new Mensagem("Consulta cancelada",
                "A consulta de " + consulta.getData().format(FMT) + " com " + consulta.getMedico().getNome()
                        + " foi CANCELADA."));
        promoverPrimeiroDaFila(consulta.getMedico(), consulta.getData());
    }

    private void promoverPrimeiroDaFila(Medico medico, LocalDate data) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(medico, data));
        while (fila != null && !fila.isEmpty() && vagasLivres(medico, data) > 0) {
            Paciente proximo = fila.pollFirst().paciente();
            if (temConsultaAtiva(proximo, medico, data)) continue;
            boolean usaPlano = medico.atende(proximo.getPlano())
                    && proximo.consultasPlanoDisponiveis(YearMonth.from(data)) > 0;
            registrar(new Consulta(data, medico, proximo, usaPlano));
            proximo.adicionarMensagem(new Mensagem("Você foi promovido da lista de espera",
                    medico.getNome() + " · " + data.format(FMT) + " · consulta AGENDADA.", medico));
            return;
        }
    }

    public Avaliacao avaliar(Paciente paciente, Consulta consulta, int nota, String texto) throws ClinicaException {
        if (consulta.getPaciente() != paciente)
            throw new ClinicaException("Você só pode avaliar as suas próprias consultas.");
        if (nota < 1 || nota > 5) throw new ClinicaException("Escolha uma nota de 1 a 5 estrelas.");
        Avaliacao a = new Avaliacao(consulta, texto == null ? "" : texto.trim(), nota);
        consulta.avaliar(a);
        consulta.getMedico().adicionarAvaliacao(a);
        return a;
    }

    public void pagar(Paciente paciente, Conta conta) throws ClinicaException {
        if (conta.getPaciente() != paciente)
            throw new ClinicaException("Você só pode pagar as suas próprias contas.");
        conta.pagar();
        paciente.adicionarMensagem(new Mensagem("Pagamento confirmado",
                "A conta de " + conta.getConsulta().getData().format(FMT) + " ("
                        + conta.getConsulta().getMedico().getNome() + ") está PAGA."));
    }

    // ------------------------------------------------------------------
    // Dados pessoais: só o PRÓPRIO paciente pode alterar (nome, plano e senha)
    // ------------------------------------------------------------------

    /**
     * Atualiza nome e plano do paciente. Tudo é validado antes de qualquer alteração,
     * então o cadastro nunca fica atualizado pela metade.
     *
     * @return true se algo mudou; false se os dados enviados eram iguais aos atuais
     */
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
        paciente.adicionarMensagem(new Mensagem("Dados atualizados",
                "Seus dados foram atualizados em " + LocalDate.now().format(FMT) + ": "
                        + String.join("; ", mudancas) + "."));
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
        paciente.adicionarMensagem(new Mensagem("Senha alterada",
                "A senha da sua conta foi alterada em " + LocalDate.now().format(FMT)
                        + ". Se não foi você, procure a clínica."));
    }

    private static void exigirProprioPaciente(Paciente solicitante, Paciente paciente) throws ClinicaException {
        if (solicitante == null || solicitante != paciente)
            throw new ClinicaException("Só o próprio paciente pode alterar os seus dados.");
    }

    private static boolean temConsultaAgendadaPeloPlano(Paciente paciente) {
        for (Consulta c : paciente.getConsultas()) {
            if (c.getEstado() == StatusConsulta.AGENDADA && c.isUsaPlano()) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Notificações: a tela lê e marca como lida SEMPRE por aqui
    // ------------------------------------------------------------------

    /** Notificações do paciente, da mais recente para a mais antiga. */
    public List<Mensagem> notificacoesDoPaciente(Paciente paciente) {
        List<Mensagem> lista = new ArrayList<>(paciente.getMensagens());
        Collections.reverse(lista);
        return lista;
    }

    public void marcarNotificacaoComoLida(Paciente paciente, Mensagem mensagem) throws ClinicaException {
        if (mensagem == null || !paciente.getMensagens().contains(mensagem))
            throw new ClinicaException("Esta notificação não pertence a você.");
        mensagem.marcarComoLida();
    }

    /** @return quantas notificações estavam não lidas e foram marcadas agora */
    public int marcarTodasNotificacoesComoLidas(Paciente paciente) {
        int novas = (int) paciente.getMensagensNaoLidas();
        paciente.marcarTodasComoLidas();
        return novas;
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

    public boolean medicoAutorizado(Medico medico, Paciente paciente) {
        for (Consulta c : paciente.getConsultas()) {
            if (c.getMedico() == medico && c.getEstado() != StatusConsulta.CANCELADA) return true;
        }
        return false;
    }

    public List<Paciente> pacientesDoMedico(Medico medico, String termo) {
        String t = normalizar(termo);
        Set<Paciente> unicos = new LinkedHashSet<>();
        for (Consulta c : consultas) {
            if (c.getMedico() == medico && c.getEstado() != StatusConsulta.CANCELADA
                    && (t.isEmpty() || normalizar(c.getPaciente().getNome()).contains(t))) {
                unicos.add(c.getPaciente());
            }
        }
        List<Paciente> lista = new ArrayList<>(unicos);
        lista.sort(Comparator.comparing(p -> normalizar(p.getNome())));
        return lista;
    }

    public List<Prontuario> historicoDoPaciente(Medico medico, Paciente paciente) throws ClinicaException {
        if (!medicoAutorizado(medico, paciente))
            throw new ClinicaException("Acesso restrito: você não está autorizado a atender este paciente.");
        List<Prontuario> historico = new ArrayList<>(paciente.getHistorico());
        historico.sort(Comparator.comparing(Prontuario::getData).reversed());
        return historico;
    }

    public Estatisticas estatisticas() {
        int realizadas = 0;
        Map<String, Integer> procura = new TreeMap<>();
        Map<Medico, Integer> porMedico = new LinkedHashMap<>();
        for (Medico m : medicos) porMedico.put(m, 0);
        for (Consulta c : consultas) {
            if (c.getEstado() == StatusConsulta.CANCELADA) continue;
            procura.merge(c.getMedico().getEspecialidade().getNome(), 1, Integer::sum);
            if (c.getEstado() == StatusConsulta.REALIZADA) {
                realizadas++;
                porMedico.merge(c.getMedico(), 1, Integer::sum);
            }
        }

        double soma = 0;
        int totalAvaliacoes = 0;
        Medico melhor = null;
        for (Medico m : medicos) {
            for (Avaliacao a : m.getAvaliacoes()) {
                soma += a.getNota();
                totalAvaliacoes++;
            }
            if (m.getTotalAvaliacoes() == 0) continue;
            if (melhor == null || m.getMediaAvaliacoes() > melhor.getMediaAvaliacoes()
                    || (m.getMediaAvaliacoes() == melhor.getMediaAvaliacoes()
                    && m.getTotalAvaliacoes() > melhor.getTotalAvaliacoes())) {
                melhor = m;
            }
        }

        String maisProcurada = null;
        int maior = 0;
        for (Map.Entry<String, Integer> e : procura.entrySet()) {
            if (e.getValue() > maior) {
                maior = e.getValue();
                maisProcurada = e.getKey();
            }
        }
        return new Estatisticas(realizadas, totalAvaliacoes == 0 ? 0 : soma / totalAvaliacoes, totalAvaliacoes,
                melhor, maisProcurada, porMedico);
    }
}
