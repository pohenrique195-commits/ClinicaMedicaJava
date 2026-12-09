package br.uece.clinica.model;

import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.model.planos.PlanoFactory;
import br.uece.clinica.model.planos.SemPlano;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@DatabaseTable(tableName = "paciente")
public class Paciente {
    @DatabaseField(id = true)
    private String cpf;

    @DatabaseField(canBeNull = false)
    private String nome;

    @DatabaseField(canBeNull = false)
    private String nascimentoIso;

    @DatabaseField(canBeNull = false)
    private String senhaHash;

    @DatabaseField(canBeNull = false)
    private String tipoPlano;

    private Plano plano;

    private final ArrayList<Consulta> consultas = new ArrayList<>();
    private final ArrayList<Mensagem> mensagens = new ArrayList<>();
    private final ArrayList<Prontuario> historico = new ArrayList<>();

    Paciente() {}

    public Paciente(String nome, LocalDate nascimento, String cpf, String senha, Plano plano) {
        this.nome = nome;
        this.nascimentoIso = nascimento.toString();
        this.cpf = normalizarCpf(cpf);
        this.senhaHash = Senha.gerarHash(senha);
        definirPlano(plano);
    }

    private void definirPlano(Plano p) {
        this.plano = (p == null) ? new SemPlano() : p;
        this.tipoPlano = PlanoFactory.tipoDe(this.plano);
    }

    public void carregarConsultas(List<Consulta> lista)   { consultas.clear(); consultas.addAll(lista); }
    public void carregarMensagens(List<Mensagem> lista)   { mensagens.clear(); mensagens.addAll(lista); }
    public void carregarHistorico(List<Prontuario> lista) { historico.clear(); historico.addAll(lista); }

    public String getNome() { return nome; }
    public LocalDate getNascimento() { return LocalDate.parse(nascimentoIso); }
    public int getIdade() { return Period.between(LocalDate.parse((nascimentoIso)), LocalDate.now()).getYears(); }
    public String getCpf() { return cpf; }

    public Plano getPlano() {
        if (plano == null) plano = PlanoFactory.criar(tipoPlano);
        return plano;
    }

    public String getCpfFormatado() {
        if (cpf.length() != 11) return cpf;
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public static String normalizarCpf(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }

    public boolean autenticar(String senhaInformada) {
        return Senha.confere(senhaInformada, senhaHash);
    }

    public String getSenhaHash() { return senhaHash; }

    public void alterarNome(String novoNome) { this.nome = novoNome; }

    public void alterarPlano(Plano novo) { definirPlano(novo); }

    public void alterarSenha(String novaSenha) { this.senhaHash = Senha.gerarHash(novaSenha); }

    public List<Consulta> getConsultas() { return Collections.unmodifiableList(consultas); }

    public void adicionarConsulta(Consulta consulta) { consultas.add(consulta); }

    public List<Conta> getContas() {
        List<Conta> contas = new ArrayList<>();
        for (Consulta c : consultas) {
            if (c.getPagamento() != null) contas.add(c.getPagamento());
        }
        return contas;
    }

    public int consultasPlanoUsadasNoMes(YearMonth mes) {
        int usadas = 0;
        for (Consulta c : consultas) {
            if (c.isUsaPlano() && c.getEstado() != StatusConsulta.CANCELADA
                    && YearMonth.from(c.getData()).equals(mes)) {
                usadas++;
            }
        }
        return usadas;
    }

    public int consultasPlanoDisponiveis(YearMonth mes) {
        int limite = getPlano().getLimiteConsultas();
        if (limite == Integer.MAX_VALUE) return Integer.MAX_VALUE;
        return Math.max(0, limite - consultasPlanoUsadasNoMes(mes));
    }

    public List<Prontuario> getHistorico() { return Collections.unmodifiableList(historico); }

    public void adicionarProntuario(Prontuario prontuario) { historico.add(prontuario); }

    public List<Mensagem> getMensagens() { return Collections.unmodifiableList(mensagens); }

    public void adicionarMensagem(Mensagem mensagem) {
        mensagem.atribuirPaciente(cpf);
        mensagens.add(mensagem);
    }

    public long getMensagensNaoLidas() {
        return mensagens.stream().filter(m -> !m.isLida()).count();
    }

    public void marcarTodasComoLidas() { mensagens.forEach(Mensagem::marcarComoLida); }
}
