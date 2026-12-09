package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Paciente;

public class AvaliacaoService {

    public Avaliacao avaliar(Paciente paciente, Consulta consulta, int nota, String texto) throws ClinicaException {
        if (consulta.getPaciente() != paciente)
            throw new ClinicaException("Você só pode avaliar as suas próprias consultas.");
        if (nota < 1 || nota > 5) throw new ClinicaException("Escolha uma nota de 1 a 5 estrelas.");
        Avaliacao a = new Avaliacao(consulta, texto == null ? "" : texto.trim(), nota);
        consulta.avaliar(a);
        consulta.getMedico().adicionarAvaliacao(a);
        return a;
    }
}
