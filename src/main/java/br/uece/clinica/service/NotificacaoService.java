package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.repository.Persistencia;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificacaoService {
    private final Persistencia persistencia;

    public NotificacaoService(Persistencia persistencia) {
        this.persistencia = persistencia;
    }

    public List<Mensagem> notificacoesDoPaciente(Paciente paciente) {
        List<Mensagem> lista = new ArrayList<>(paciente.getMensagens());
        Collections.reverse(lista);
        return lista;
    }

    public void marcarNotificacaoComoLida(Paciente paciente, Mensagem mensagem) throws ClinicaException {
        if (mensagem == null || paciente.getMensagens().stream().noneMatch(m -> m.getId().equals(mensagem.getId())))
            throw new ClinicaException("Esta notificação não pertence a você.");
        mensagem.marcarComoLida();
        persistencia.salvar(mensagem);
    }

    public int marcarTodasNotificacoesComoLidas(Paciente paciente) {
        List<Mensagem> naoLidas = paciente.getMensagens().stream().filter(m -> !m.isLida()).toList();
        persistencia.emTransacao(() -> {
            for (Mensagem m : naoLidas) {
                m.marcarComoLida();
                persistencia.salvar(m);
            }
        });
        return naoLidas.size();
    }
}
