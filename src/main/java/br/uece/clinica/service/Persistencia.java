package br.uece.clinica.service;

import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;


public interface Persistencia {
    Persistencia NENHUMA = new Persistencia() {};

    default void salvar(Medico m) {}
    default void salvar(Paciente p) {}
    default void salvar(Consulta c) {}
    default void salvar(Prontuario p) {}
    default void salvar(Conta c) {}
    default void salvar(Avaliacao a) {}
    default void salvar(Mensagem m) {}

    default void emTransacao(Runnable acao) { acao.run(); }
}
