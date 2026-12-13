package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.repository.Persistencia;

public class ContaService {
    private final Persistencia persistencia;

    public ContaService(Persistencia persistencia) {
        this.persistencia = persistencia;
    }

    public void pagar(Paciente paciente, Conta conta) throws ClinicaException {
        if (!ServiceUtil.mesmo(conta.getPaciente(), paciente))
            throw new ClinicaException("Você só pode pagar as suas próprias contas.");
        conta.pagar();
        persistencia.emTransacao(() -> {
            persistencia.salvar(conta);
            ServiceUtil.notificar(persistencia, paciente, new Mensagem("Pagamento confirmado",
                    "A conta de " + conta.getConsulta().getData().format(ServiceUtil.FMT) + " ("
                            + conta.getConsulta().getMedico().getNome() + ") está PAGA."));
        });
    }
}
