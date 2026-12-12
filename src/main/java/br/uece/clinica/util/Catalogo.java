package br.uece.clinica.util;

import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.especialidades.Dermatologia;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.especialidades.Neurologia;
import br.uece.clinica.model.especialidades.Nutricao;
import br.uece.clinica.model.especialidades.Pediatria;
import br.uece.clinica.model.especialidades.Psicologia;
import br.uece.clinica.model.especialidades.Psiquiatria;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.model.planos.Premium;
import br.uece.clinica.model.planos.SemPlano;
import br.uece.clinica.model.planos.Standard;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Opções de planos e especialidades para as telas, e textos de apoio que o modelo do banco não traz. */
public final class Catalogo {
    private Catalogo() {}

    /** Todas as opções de plano, incluindo "Não tenho plano". */
    public static List<Plano> planos() {
        return List.of(new SemPlano(), new Standard(), new Essencial(), new Premium());
    }

    /** Planos que têm cobertura (sem "Não tenho plano"). */
    public static List<Plano> planosComCobertura() {
        return planos().stream().filter(Plano::temCobertura).collect(Collectors.toList());
    }

    public static List<Especialidade> especialidades() {
        return List.of(new Cardiologia(), new Dermatologia(), new Neurologia(), new Nutricao(),
                new Pediatria(), new Psicologia(), new Psiquiatria());
    }

    public static boolean ilimitado(Plano p) { return p.getLimiteConsultas() == Integer.MAX_VALUE; }

    /** O plano da lista com o mesmo nome do informado (o paciente guarda outra instância). */
    public static Plano daLista(Plano atual) {
        return planos().stream().filter(p -> p.getNome().equals(atual.getNome())).findFirst().orElse(atual);
    }

    public static String tituloComPreco(Plano p) {
        return p.temCobertura() ? p.getNome() + " \u00B7 " + Formato.moeda(p.getPreco()) + "/mês" : p.getNome();
    }

    public static String descricao(Plano p) {
        if (!p.temCobertura()) return "Sem mensalidade. Consultas pagas pelo valor cheio.";
        if (ilimitado(p)) return "Consultas ilimitadas.";
        return p.getLimiteConsultas() + " consultas gratuitas por mês.";
    }

    public static String resumoLimite(Plano p) {
        return ilimitado(p) ? "ilimitado" : p.getLimiteConsultas() + " consultas";
    }

    /** O plano do paciente cobre esta consulta (tem plano, o médico o atende e ainda há consultas no mês)? */
    public static boolean planoCobre(Paciente paciente, Medico medico, LocalDate data) {
        Plano plano = paciente.getPlano();
        YearMonth mes = data == null ? YearMonth.now() : YearMonth.from(data);
        return plano.temCobertura() && medico.atende(plano) && paciente.consultasPlanoDisponiveis(mes) > 0;
    }

    public static StringConverter<Especialidade> conversorEspecialidade() {
        return new StringConverter<>() {
            @Override public String toString(Especialidade e) { return e == null ? "" : e.getNome(); }
            @Override public Especialidade fromString(String s) { return null; }
        };
    }

    public static StringConverter<Plano> conversorPlano() {
        return new StringConverter<>() {
            @Override public String toString(Plano p) { return p == null ? "" : tituloComPreco(p); }
            @Override public Plano fromString(String s) { return null; }
        };
    }

    /** Ex.: "10/09/2026 \u00B7 hipertensão leve \u00B7 losartana \u00B7 ECG" */
    public static String resumo(Prontuario p) {
        return Formato.data(p.getData()) + " \u00B7 " + Stream.of(p.getDiagnostico(), p.getMedicamentos(), p.getExames())
                .filter(s -> s != null && !s.isBlank()).collect(Collectors.joining(" \u00B7 "));
    }

    public static String detalhado(Prontuario p) {
        return "Data: " + Formato.data(p.getData()) + "\nMédico: " + p.getMedico().getNome()
                + "\n\nSintomas: " + vazio(p.getSintomas()) + "\nDiagnóstico: " + vazio(p.getDiagnostico())
                + "\nTratamento: " + vazio(p.getTratamento()) + "\nMedicamentos: " + vazio(p.getMedicamentos())
                + "\nExames solicitados: " + vazio(p.getExames()) + "\nObservações: " + vazio(p.getObservacao());
    }

    private static String vazio(String s) { return s == null || s.isBlank() ? "-" : s; }
}
