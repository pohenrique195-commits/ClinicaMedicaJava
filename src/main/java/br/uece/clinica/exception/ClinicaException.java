package br.uece.clinica.exception;

/** Erro de regra de negócio com mensagem pronta para exibir ao usuário. */
public class ClinicaException extends Exception {
    public ClinicaException(String mensagem) { super(mensagem); }
}
