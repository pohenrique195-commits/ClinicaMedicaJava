package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.repository.Persistencia;

public class AvaliacaoService {
    private final Persistencia persistencia;

    public AvaliacaoService(Persistencia persistencia) {
        this.persistencia = persistencia;
    }

    public Avaliacao avaliar(Paciente paciente, Consulta consulta, int nota, String texto) throws ClinicaException {
        if (!ServiceUtil.mesmo(consulta.getPaciente(), paciente))
            throw new ClinicaException("Você só pode avaliar as suas próprias consultas.");
        if (nota < 1 || nota > 5) throw new ClinicaException("Escolha uma nota de 1 a 5 estrelas.");
        Avaliacao a = new Avaliacao(consulta, texto == null ? "" : texto.trim(), nota);
        consulta.avaliar(a);
        consulta.getMedico().adicionarAvaliacao(a);
        persistencia.salvar(a);
        return a;
    }
}
