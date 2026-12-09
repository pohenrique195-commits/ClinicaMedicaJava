package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;

public class ContaService {

    public void pagar(Paciente paciente, Conta conta) throws ClinicaException {
        if (conta.getPaciente() != paciente)
            throw new ClinicaException("Você só pode pagar as suas próprias contas.");
        conta.pagar();
        paciente.adicionarMensagem(new Mensagem("Pagamento confirmado",
                "A conta de " + conta.getConsulta().getData().format(ServiceUtil.FMT) + " ("
                        + conta.getConsulta().getMedico().getNome() + ") está PAGA."));
    }
}
