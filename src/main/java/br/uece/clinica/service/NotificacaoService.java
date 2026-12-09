package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificacaoService {

    public List<Mensagem> notificacoesDoPaciente(Paciente paciente) {
        List<Mensagem> lista = new ArrayList<>(paciente.getMensagens());
        Collections.reverse(lista);
        return lista;
    }

    public void marcarNotificacaoComoLida(Paciente paciente, Mensagem mensagem) throws ClinicaException {
        if (mensagem == null || !paciente.getMensagens().contains(mensagem))
            throw new ClinicaException("Esta notificação não pertence a você.");
        mensagem.marcarComoLida();
    }

    public int marcarTodasNotificacoesComoLidas(Paciente paciente) {
        int novas = (int) paciente.getMensagensNaoLidas();
        paciente.marcarTodasComoLidas();
        return novas;
    }
}
