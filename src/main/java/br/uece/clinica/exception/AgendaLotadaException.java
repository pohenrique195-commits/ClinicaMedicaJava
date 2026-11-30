package br.uece.clinica.exception;

/** Lançada quando o médico já atingiu o limite de consultas do dia (a tela oferece a lista de espera). */
public class AgendaLotadaException extends ClinicaException {
    public AgendaLotadaException(String mensagem) { super(mensagem); }
}
