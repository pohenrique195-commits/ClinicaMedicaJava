package model;

import util.Formato;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Prontuario {
    public final LocalDate data;
    public final Medico medico;
    public final String sintomas, diagnostico, tratamento, medicamentos, exames, observacoes;

    public Prontuario(LocalDate data, Medico medico, String sintomas, String diagnostico, String tratamento,
                      String medicamentos, String exames, String observacoes) {
        this.data = data;
        this.medico = medico;
        this.sintomas = sintomas;
        this.diagnostico = diagnostico;
        this.tratamento = tratamento;
        this.medicamentos = medicamentos;
        this.exames = exames;
        this.observacoes = observacoes;
    }

    /** Ex.: "10/09/2026 · Hipertensão leve · Losartana · ECG" */
    public String resumo() {
        return Formato.data(data) + " · " + Stream.of(diagnostico, medicamentos, exames)
                .filter(s -> s != null && !s.isBlank()).collect(Collectors.joining(" · "));
    }

    public String detalhado() {
        return "Data: " + Formato.data(data) + "\nMédico: " + medico.nome
                + "\n\nSintomas: " + vazio(sintomas) + "\nDiagnóstico: " + vazio(diagnostico)
                + "\nTratamento: " + vazio(tratamento) + "\nMedicamentos: " + vazio(medicamentos)
                + "\nExames solicitados: " + vazio(exames) + "\nObservações: " + vazio(observacoes);
    }

    private static String vazio(String s) { return s == null || s.isBlank() ? "—" : s; }
}
