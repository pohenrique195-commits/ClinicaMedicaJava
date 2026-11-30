package br.uece.clinica.service;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.planos.Plano;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Regras de negócio da clínica (sem nada de interface gráfica). Dados mantidos em memória. */
public class Clinica {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Consulta> consultas = new ArrayList<>();
    /** Lista de espera por médico + data, na ordem de inscrição. */
    private final Map<String, LinkedList<Paciente>> listasEspera = new HashMap<>();

    // ================= cadastro / login =================

    public void adicionarMedico(Medico medico) { medicos.add(medico); }

    public List<Medico> getMedicos() { return Collections.unmodifiableList(medicos); }

    public List<Consulta> getConsultas() { return Collections.unmodifiableList(consultas); }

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

    // ================= pesquisa de médicos =================

    /**
     * Pesquisa por nome ou especialidade (sem acento/maiúscula). Se o paciente tem plano e
     * escolheu usá-lo, mostra só os médicos que atendem o plano; caso contrário, todos.
     */
    public List<Medico> buscarMedicos(String termo, Paciente paciente, boolean usarPlano) {
        String t = normalizar(termo);
        List<Medico> resultado = new ArrayList<>();
        for (Medico m : medicos) {
            boolean bate = t.isEmpty() || normalizar(m.getNome()).contains(t)
                    || normalizar(m.getEspecialidade().getNome()).contains(t);
            boolean planoOk = !(usarPlano && paciente.getPlano().temCobertura()) || m.atende(paciente.getPlano());
            if (bate && planoOk) resultado.add(m);
        }
        return resultado;
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    // ================= agenda =================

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

    /** Registra uma consulta já existente (usado para carregar dados de exemplo/histórico). */
    public void registrarHistorica(Consulta c) { registrar(c); }

    // ================= lista de espera =================

    private String chave(Medico m, LocalDate d) { return m.getCRM() + "|" + d; }

    /** Entra na fila (só se a agenda estiver mesmo lotada). Retorna a posição (1 = primeiro). */
    public int entrarListaEspera(Paciente paciente, Medico medico, LocalDate data) throws ClinicaException {
        validarData(data);
        if (temConsultaAtiva(paciente, medico, data))
            throw new ClinicaException("Você já tem consulta com " + medico.getNome() + " nesta data.");
        if (vagasLivres(medico, data) > 0)
            throw new ClinicaException("Há vagas livres nesta data: agende normalmente.");
        LinkedList<Paciente> fila = listasEspera.computeIfAbsent(chave(medico, data), k -> new LinkedList<>());
        if (fila.contains(paciente)) throw new ClinicaException("Você já está na lista de espera desta data.");
        fila.addLast(paciente);
        return fila.size();
    }

    /** Posição na fila (1 = primeiro) ou 0 se não estiver nela. */
    public int posicaoNaFila(Paciente paciente, Medico medico, LocalDate data) {
        LinkedList<Paciente> fila = listasEspera.get(chave(medico, data));
        return fila == null ? 0 : fila.indexOf(paciente) + 1;
    }

    public void sairDaListaEspera(Paciente paciente, Medico medico, LocalDate data) { removerDaFila(paciente, medico, data); }

    private void removerDaFila(Paciente p, Medico m, LocalDate d) {
        LinkedList<Paciente> fila = listasEspera.get(chave(m, d));
        if (fila != null) fila.remove(p);
    }

    // ================= cancelamento (+ promoção automática) =================

    /**
     * Cancela a consulta, libera a vaga e promove o primeiro da lista de espera.
     * A promoção só acontece depois do cancelamento ter dado certo (a transição de estado
     * lança exceção antes de qualquer outra alteração), então não ficam atualizações parciais.
     */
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
        LinkedList<Paciente> fila = listasEspera.get(chave(medico, data));
        while (fila != null && !fila.isEmpty() && vagasLivres(medico, data) > 0) {
            Paciente proximo = fila.pollFirst();
            if (temConsultaAtiva(proximo, medico, data)) continue;
            boolean usaPlano = medico.atende(proximo.getPlano())
                    && proximo.consultasPlanoDisponiveis(YearMonth.from(data)) > 0;
            registrar(new Consulta(data, medico, proximo, usaPlano));
            proximo.adicionarMensagem(new Mensagem("Você foi promovido da lista de espera",
                    medico.getNome() + " · " + data.format(FMT) + " · consulta AGENDADA.", medico));
            return;
        }
    }

    // ================= avaliação / pagamento =================

    public Avaliacao avaliar(Paciente paciente, Consulta consulta, int nota, String texto) throws ClinicaException {
        if (consulta.getPaciente() != paciente)
            throw new ClinicaException("Você só pode avaliar as suas próprias consultas.");
        if (nota < 1 || nota > 5) throw new ClinicaException("Escolha uma nota de 1 a 5 estrelas.");
        Avaliacao a = new Avaliacao(consulta, texto == null ? "" : texto.trim(), nota);
        consulta.avaliar(a);                       // valida estado e duplicidade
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
}
