package br.uece.clinica.service;

import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.repository.Persistencia;

import java.text.Normalizer;
import java.time.format.DateTimeFormatter;

final class ServiceUtil {
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ServiceUtil() {}

    static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    /** Compara pela chave (CRM), não pela referência: o mesmo médico pode vir de outra leitura do banco. */
    static boolean mesmo(Medico a, Medico b) {
        return a != null && b != null && a.getCRM().equals(b.getCRM());
    }

    /** Compara pela chave (CPF), não pela referência. */
    static boolean mesmo(Paciente a, Paciente b) {
        return a != null && b != null && a.getCpf().equals(b.getCpf());
    }

    /** Entrega a mensagem ao paciente e grava. */
    static void notificar(Persistencia persistencia, Paciente paciente, Mensagem mensagem) {
        paciente.adicionarMensagem(mensagem);
        persistencia.salvar(mensagem);
    }
}
