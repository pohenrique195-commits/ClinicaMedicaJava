package model;

import util.Formato;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/** Repositório em memória e regras de negócio. Os dados iniciais reproduzem o design. */
public final class Clinica {
    public static final String NOME = "[NOME]";
    /** Data "de hoje" fixa para que o mês de referência (novembro/2026) seja o do design. */
    public static final LocalDate HOJE = LocalDate.of(2026, 11, 18);
    public static final YearMonth MES = YearMonth.of(2026, 11);

    private static final Clinica INSTANCIA = new Clinica();

    public static Clinica get() { return INSTANCIA; }

    public final List<Paciente> pacientes = new ArrayList<>();
    public final List<Medico> medicos = new ArrayList<>();
    public final List<Consulta> consultas = new ArrayList<>();
    public final List<Notificacao> notificacoes = new ArrayList<>();
    public final List<EsperaItem> espera = new ArrayList<>();

    private Clinica() { popular(); }

    // ---------- Dados iniciais ----------
    private void popular() {
        Set<Plano> todos = EnumSet.of(Plano.STANDARD, Plano.ESSENCIAL, Plano.PREMIUM);
        Medico helena = new Medico("Dra. Helena Prado", Especialidade.CARDIOLOGIA, 180, todos, "helena", "123")
                .comAvaliacao(4.6, 23, "Atenciosa e explicou tudo com clareza.");
        Medico marcos = new Medico("Dr. Marcos Lima", Especialidade.PEDIATRIA, 180, todos, "marcos", "123")
                .comAvaliacao(4.9, 41, "Ótimo com crianças, muito paciente.");
        Medico rita = new Medico("Dra. Rita Campos", Especialidade.DERMATOLOGIA, 180, todos, "rita", "123")
                .comAvaliacao(4.2, 12, "Consulta rápida e objetiva.");
        Medico caio = new Medico("Dr. Caio Mendes", Especialidade.CLINICA_GERAL, 150, EnumSet.of(Plano.PREMIUM), "caio", "123")
                .comAvaliacao(4.0, 9, "Bom atendimento.");
        medicos.addAll(List.of(helena, marcos, rita, caio));

        Paciente ana = new Paciente("Ana Souza", 34, Plano.STANDARD, "ana", "123");
        Paciente paulo = new Paciente("Paulo Reis", 52, Plano.NENHUM, "paulo", "123");
        Paciente lia = new Paciente("Lia Nunes", 41, Plano.STANDARD, "lia", "123");
        Paciente bruno = new Paciente("Bruno Alves", 29, Plano.NENHUM, "bruno", "123");
        pacientes.addAll(List.of(ana, paulo, lia, bruno));

        // Consultas de Ana
        Consulta c1 = new Consulta(ana, helena, LocalDate.of(2026, 11, 20), Consulta.Estado.AGENDADA, true);
        Consulta c2 = new Consulta(ana, marcos, LocalDate.of(2026, 11, 10), Consulta.Estado.REALIZADA, false);
        c2.prontuario = new Prontuario(c2.data, marcos, "Tosse e coriza", "Resfriado comum", "Repouso e hidratação",
                "Paracetamol", "", "Retornar se houver febre.");
        Consulta c3 = new Consulta(ana, rita, LocalDate.of(2026, 11, 5), Consulta.Estado.CANCELADA, false);
        Consulta c4 = new Consulta(ana, rita, LocalDate.of(2026, 10, 28), Consulta.Estado.REALIZADA, false);
        c4.paga = true;
        c4.avaliada = true;
        Consulta c5 = new Consulta(ana, marcos, LocalDate.of(2026, 12, 2), Consulta.Estado.AGENDADA, false);
        consultas.addAll(List.of(c1, c2, c3, c4, c5));

        ana.prontuarios.add(c2.prontuario);
        ana.prontuarios.add(new Prontuario(LocalDate.of(2026, 9, 10), helena, "Pressão elevada", "Hipertensão leve",
                "Dieta com pouco sal", "Losartana", "ECG", ""));
        ana.prontuarios.add(new Prontuario(LocalDate.of(2026, 6, 2), helena, "", "Check-up", "", "sem medicação", "", ""));

        // Agenda de Helena em 20/11 (lotada: 3 de 3) e 27/11 (2 vagas livres)
        consultas.add(new Consulta(paulo, helena, LocalDate.of(2026, 11, 20), Consulta.Estado.AGENDADA, false));
        consultas.add(new Consulta(lia, helena, LocalDate.of(2026, 11, 20), Consulta.Estado.REALIZADA, true));
        consultas.add(new Consulta(paulo, helena, LocalDate.of(2026, 11, 27), Consulta.Estado.AGENDADA, false));

        notificacoes.add(new Notificacao(ana, "uma vaga abriu e você foi promovido da lista de espera: Dr. Marcos Lima, 24/11/2026."));
    }

    // ---------- Autenticação e cadastro ----------
    public Paciente loginPaciente(String u, String s) {
        return pacientes.stream().filter(p -> p.usuario.equalsIgnoreCase(u.trim()) && p.senha.equals(s)).findFirst().orElse(null);
    }

    public Medico loginMedico(String u, String s) {
        return medicos.stream().filter(m -> m.usuario.equalsIgnoreCase(u.trim()) && m.senha.equals(s)).findFirst().orElse(null);
    }

    public boolean usuarioExiste(String u) {
        return pacientes.stream().anyMatch(p -> p.usuario.equalsIgnoreCase(u.trim()))
                || medicos.stream().anyMatch(m -> m.usuario.equalsIgnoreCase(u.trim()));
    }

    public void cadastrar(Paciente p) { pacientes.add(p); }

    public void cadastrar(Medico m) { medicos.add(m); }

    // ---------- Consultas de médicos ----------
    public List<Medico> buscar(Paciente p, String termo) {
        String t = Formato.semAcento(termo == null ? "" : termo.trim());
        return medicos.stream()
                .filter(m -> m.atende(p.plano))
                .filter(m -> t.isEmpty() || Formato.semAcento(m.nome).contains(t) || Formato.semAcento(m.especialidade.nome).contains(t))
                .collect(Collectors.toList());
    }

    public int vagasLivres(Medico m, LocalDate d) {
        long ocupadas = consultas.stream()
                .filter(c -> c.medico == m && c.data.equals(d) && c.estado != Consulta.Estado.CANCELADA).count();
        return (int) Math.max(0, m.especialidade.limiteDiario - ocupadas);
    }

    // ---------- Plano ----------
    public int usadasNoMes(Paciente p) {
        long registradas = consultas.stream()
                .filter(c -> c.paciente == p && c.coberta && c.estado != Consulta.Estado.CANCELADA
                        && YearMonth.from(c.data).equals(MES)).count();
        return p.usoAnterior + (int) registradas;
    }

    public int restantes(Paciente p) {
        return p.plano.ilimitado() ? Integer.MAX_VALUE : Math.max(0, p.plano.limite - usadasNoMes(p));
    }

    public boolean planoCobre(Paciente p, Medico m) {
        return p.plano.temPlano() && m.atende(p.plano) && restantes(p) > 0;
    }

    /** Troca o plano; usoAnterior reproduz os números de demonstração do design (1/3, 3/5, 4 realizadas). */
    public void mudarPlano(Paciente p, Plano novo) {
        p.plano = novo;
        switch (novo) {
            case ESSENCIAL: p.usoAnterior = 2; break;
            case PREMIUM: p.usoAnterior = 3; break;
            default: p.usoAnterior = 0;
        }
    }

    // ---------- Agendamento ----------
    private void validarData(Paciente p, Medico m, LocalDate d) {
        if (d == null) throw new IllegalStateException("Informe uma data válida (dd/mm/aaaa).");
        if (d.isBefore(HOJE)) throw new IllegalStateException("A data não pode ser anterior a " + Formato.data(HOJE) + ".");
        boolean jaTem = consultas.stream().anyMatch(c -> c.paciente == p && c.medico == m && c.data.equals(d)
                && c.estado == Consulta.Estado.AGENDADA);
        if (jaTem) throw new IllegalStateException("Você já possui consulta com " + m.nome + " nesta data.");
    }

    public Consulta agendar(Paciente p, Medico m, LocalDate d, boolean usarPlano) {
        validarData(p, m, d);
        if (vagasLivres(m, d) == 0)
            throw new IllegalStateException("Agenda lotada nesta data. Entre na lista de espera deste médico e data.");
        if (usarPlano && !planoCobre(p, m))
            throw new IllegalStateException("Seu plano não cobre esta consulta (limite atingido ou médico não atende o plano).");
        Consulta c = new Consulta(p, m, d, Consulta.Estado.AGENDADA, usarPlano);
        consultas.add(c);
        return c;
    }

    public void entrarListaEspera(Paciente p, Medico m, LocalDate d) {
        validarData(p, m, d);
        if (vagasLivres(m, d) > 0)
            throw new IllegalStateException("Ainda há vagas nesta data. Confirme o agendamento diretamente.");
        boolean jaNaFila = espera.stream().anyMatch(e -> e.paciente == p && e.medico == m && e.data.equals(d));
        if (jaNaFila) throw new IllegalStateException("Você já está na lista de espera deste médico e data.");
        espera.add(new EsperaItem(p, m, d));
    }

    /** Cancela e, se houver fila de espera para a data, promove o primeiro paciente. Retorna a consulta promovida ou null. */
    public Consulta cancelar(Consulta c) {
        c.estado = Consulta.Estado.CANCELADA;
        for (Iterator<EsperaItem> it = espera.iterator(); it.hasNext(); ) {
            EsperaItem e = it.next();
            if (e.medico == c.medico && e.data.equals(c.data)) {
                it.remove();
                Consulta nova = new Consulta(e.paciente, e.medico, e.data, Consulta.Estado.AGENDADA, planoCobre(e.paciente, e.medico));
                consultas.add(nova);
                notificacoes.add(new Notificacao(e.paciente, "uma vaga abriu e você foi promovido da lista de espera: "
                        + e.medico.nome + ", " + Formato.data(e.data) + "."));
                return nova;
            }
        }
        return null;
    }

    public void realizar(Consulta c, Prontuario pr) {
        c.estado = Consulta.Estado.REALIZADA;
        c.prontuario = pr;
        c.paciente.prontuarios.add(0, pr);
    }

    public void avaliar(Consulta c, int nota, String comentario) {
        c.medico.registrarAvaliacao(nota, comentario);
        c.avaliada = true;
    }

    // ---------- Consultas (consultas de pacientes / médicos) ----------
    public List<Consulta> doPaciente(Paciente p) {
        return consultas.stream().filter(c -> c.paciente == p)
                .sorted(Comparator.comparing((Consulta c) -> c.data).reversed()).collect(Collectors.toList());
    }

    public List<Consulta> doMedico(Medico m, LocalDate d) {
        return consultas.stream().filter(c -> c.medico == m && c.data.equals(d) && c.estado != Consulta.Estado.CANCELADA)
                .collect(Collectors.toList());
    }

    public List<Notificacao> notificacoesDe(Paciente p) {
        return notificacoes.stream().filter(n -> n.paciente == p).collect(Collectors.toList());
    }

    public long naoLidas(Paciente p) {
        return notificacoes.stream().filter(n -> n.paciente == p && !n.lida).count();
    }
}
