package br.uece.clinica.model;

import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.especialidades.EspecialidadeFactory;
import br.uece.clinica.model.planos.Plano;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@DatabaseTable(tableName = "medico")
public class Medico {

    @DatabaseField(id = true, columnName = "crm")
    private String CRM;

    @DatabaseField(canBeNull = false)
    private String nome;

    @DatabaseField(canBeNull = false)
    private String tipoEspecialidade;

    @DatabaseField(canBeNull = false)
    private String planosCsv = "";

    @DatabaseField
    private double valorBase;

    @DatabaseField
    private String senhaHash;

    private Especialidade especialidade;
    private final ArrayList<Planos> planosAtendidos = new ArrayList<>();
    private final ArrayList<Avaliacao> avaliacoes = new ArrayList<>();

    Medico() {}

    public Medico(String nome, String CRM, Especialidade especialidade,
                  ArrayList<Planos> planosAtendidos, double valorBase) {
        this(nome, CRM, especialidade, planosAtendidos, valorBase, null);
    }

    public Medico(String nome, String CRM, Especialidade especialidade,
                  ArrayList<Planos> planosAtendidos, double valorBase, String senha) {
        this.nome = nome;
        this.CRM = CRM;
        this.especialidade = especialidade;
        this.tipoEspecialidade = EspecialidadeFactory.tipoDe(especialidade);
        if (planosAtendidos != null) {
            for (Planos p : planosAtendidos) {
                if (especialidade.aceitaPlano(p) && !this.planosAtendidos.contains(p)) this.planosAtendidos.add(p);
            }
        }
        this.planosCsv = String.join(",", this.planosAtendidos.stream().map(Enum::name).toList());
        this.valorBase = valorBase;
        this.senhaHash = (senha == null) ? null : Senha.gerarHash(senha);
    }

    public void restaurar() {
        this.especialidade = EspecialidadeFactory.criar(tipoEspecialidade);
        planosAtendidos.clear();
        if (!planosCsv.isBlank()) {
            for (String s : planosCsv.split(",")) planosAtendidos.add(Planos.valueOf(s));
        }
    }

    public void carregarAvaliacoes(List<Avaliacao> lista) {
        avaliacoes.clear();
        avaliacoes.addAll(lista);
    }

    public boolean autenticar(String senhaInformada) {
        return senhaHash != null && Senha.confere(senhaInformada, senhaHash);
    }

    public static String normalizarCrm(String crm) {
        if (crm == null) return "";
        String t = crm.trim().toUpperCase().replaceAll("\\s+", " ");
        if (t.matches("\\d+")) return "CRM/CE " + t;
        Matcher m = Pattern.compile("^CRM\\s*[/\\-]?\\s*([A-Z]{2})\\s*[/\\- ]?\\s*(\\d{1,7})$").matcher(t);
        return m.matches() ? "CRM/" + m.group(1) + " " + m.group(2) : t;
    }

    public static boolean crmValido(String crmNormalizado) {
        return crmNormalizado != null && crmNormalizado.matches("CRM/[A-Z]{2} \\d{1,7}");
    }

    public String getNome() { return nome; }
    public String getCRM() { return CRM; }
    public Especialidade getEspecialidade() { return especialidade; }
    public double getValorBase() { return valorBase; }
    public List<Planos> getPlanosAtendidos() { return Collections.unmodifiableList(planosAtendidos); }

    public double getValorConsulta() { return especialidade.calcularValor(valorBase); }

    public boolean atende(Plano plano) {
        Planos tipo = Planos.de(plano);
        return tipo != null && planosAtendidos.contains(tipo);
    }

    public void adicionarAvaliacao(Avaliacao avaliacao) { avaliacoes.add(avaliacao); }

    public List<Avaliacao> getAvaliacoes() { return Collections.unmodifiableList(avaliacoes); }

    public int getTotalAvaliacoes() { return avaliacoes.size(); }

    public double getMediaAvaliacoes() {
        if (avaliacoes.isEmpty()) return 0.0;
        double soma = 0;
        for (Avaliacao a : avaliacoes) soma += a.getNota();
        return soma / avaliacoes.size();
    }

    public Avaliacao getAvaliacaoMaisRecente() {
        return avaliacoes.isEmpty() ? null : avaliacoes.get(avaliacoes.size() - 1);
    }

    /** As últimas avaliações recebidas, da mais recente para a mais antiga (no máximo {@code quantidade}). */
    public List<Avaliacao> getAvaliacoesMaisRecentes(int quantidade) {
        int total = avaliacoes.size();
        int n = Math.max(0, Math.min(quantidade, total));
        List<Avaliacao> recentes = new ArrayList<>(n);
        for (int i = total - 1; i >= total - n; i--) recentes.add(avaliacoes.get(i));
        return Collections.unmodifiableList(recentes);
    }

    public String resumoDeAtendimento() {
        StringBuilder s = new StringBuilder("Particular");
        for (Planos p : planosAtendidos) s.append(", ").append(p.getNome());
        int limite = especialidade.getLimiteDiario();
        s.append(" · até ").append(limite).append(limite == 1 ? " consulta" : " consultas").append(" por dia");
        if (!especialidade.getRestricao().isEmpty()) s.append(" · ").append(especialidade.getRestricao());
        return s.toString();
    }

    @Override
    public String toString() { return nome + " · " + especialidade.getNome(); }
}
