package br.uece.clinica.service;

import br.uece.clinica.model.Medico;

import java.util.Map;

public record Estatisticas(int consultasRealizadas,
                           double mediaGeral,
                           int totalAvaliacoes,
                           Medico maisBemAvaliado,
                           String especialidadeMaisProcurada,
                           Map<Medico, Integer> realizadasPorMedico) {
}
