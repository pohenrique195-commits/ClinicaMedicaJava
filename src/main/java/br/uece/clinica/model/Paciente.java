package br.uece.clinica.model;

import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.model.planos.SemPlano;

import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Paciente {
    private String nome;
    private final LocalDate nascimento;
    private final String cpf;
    private String senhaHash;
    private Plano plano;
    private final ArrayList<Consulta> consultas;
    private final ArrayList<Mensagem> mensagens;
    private final ArrayList<Prontuario> historico;

    public Paciente(String nome, LocalDate nascimento, String cpf, String senha, Plano plano) {
        this.nome = nome;
        this.nascimento = nascimento;
        this.cpf = normalizarCpf(cpf);
        this.senhaHash = Senha.gerarHash(senha);
        this.plano = (plano == null) ? new SemPlano() : plano;
        this.consultas = new ArrayList<>();
        this.mensagens = new ArrayList<>();
        this.historico = new ArrayList<>();
    }

    public String getNome() { return nome; }
    public LocalDate getNascimento() { return nascimento; }
    public int getIdade() { return Period.between(nascimento, LocalDate.now()).getYears(); }
    public String getCpf() { return cpf; }
    public Plano getPlano() { return plano; }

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

    // Só o serviço (Clinica) deve chamar estes três métodos: é lá que ficam as regras
    // (só o próprio paciente altera, validações, aviso por notificação).
    public void alterarNome(String novoNome) { this.nome = novoNome; }

    public void alterarPlano(Plano novoPlano) { this.plano = (novoPlano == null) ? new SemPlano() : novoPlano; }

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
        int limite = plano.getLimiteConsultas();
        if (limite == Integer.MAX_VALUE) return Integer.MAX_VALUE;
        return Math.max(0, limite - consultasPlanoUsadasNoMes(mes));
    }

    public List<Prontuario> getHistorico() { return Collections.unmodifiableList(historico); }

    public void adicionarProntuario(Prontuario prontuario) { historico.add(prontuario); }

    public List<Mensagem> getMensagens() { return Collections.unmodifiableList(mensagens); }

    public void adicionarMensagem(Mensagem mensagem) { mensagens.add(mensagem); }

    public long getMensagensNaoLidas() {
        return mensagens.stream().filter(m -> !m.isLida()).count();
    }

    public void marcarTodasComoLidas() { mensagens.forEach(Mensagem::marcarComoLida); }
}
