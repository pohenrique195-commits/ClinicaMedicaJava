package br.uece.clinica.repository;

import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;

import java.time.LocalDate;


public interface Persistencia {
    Persistencia NENHUMA = new Persistencia() {};

    default void salvar(Medico m) {}
    default void salvar(Paciente p) {}
    default void salvar(Consulta c) {}
    default void salvar(Prontuario p) {}
    default void salvar(Conta c) {}
    default void salvar(Avaliacao a) {}
    default void salvar(Mensagem m) {}

    /** Grava a entrada de um paciente na lista de espera de um médico em uma data. */
    default void salvarNaFila(Medico medico, LocalDate data, Paciente paciente, LocalDate inscritoEm) {}

    /** Apaga a entrada do paciente na lista de espera (ele saiu, agendou ou foi promovido). */
    default void removerDaFila(Medico medico, LocalDate data, Paciente paciente) {}

    default void emTransacao(Runnable acao) { acao.run(); }
}
