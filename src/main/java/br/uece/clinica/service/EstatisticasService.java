package br.uece.clinica.service;

import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.enums.StatusConsulta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class EstatisticasService {
    private final List<Medico> medicos;
    private final List<Consulta> consultas;

    public EstatisticasService(List<Medico> medicos, List<Consulta> consultas) {
        this.medicos = medicos;
        this.consultas = consultas;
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
