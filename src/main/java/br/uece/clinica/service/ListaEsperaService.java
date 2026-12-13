package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.repository.Persistencia;
import br.uece.clinica.service.Clinica.EntradaFila;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ListaEsperaService {
    private final Map<String, LinkedList<EntradaFila>> listasEspera = new HashMap<>();
    private final AgendaService agenda;
    private final Persistencia persistencia;

    public ListaEsperaService(AgendaService agenda, Persistencia persistencia) {
        this.agenda = agenda;
        this.persistencia = persistencia;
    }

    private String chave(Medico m, LocalDate d) { return m.getCRM() + "|" + d; }

    public int entrarListaEspera(Paciente paciente, Medico medico, LocalDate data) throws ClinicaException {
        agenda.validarData(data);
        if (agenda.temConsultaAtiva(paciente, medico, data))
            throw new ClinicaException("Você já tem consulta com " + medico.getNome() + " nesta data.");
        agenda.validarPacienteAceito(medico, paciente);
        if (agenda.vagasLivres(medico, data) > 0)
            throw new ClinicaException("Há vagas livres nesta data: agende normalmente.");
        LinkedList<EntradaFila> fila = listasEspera.computeIfAbsent(chave(medico, data), k -> new LinkedList<>());
        if (fila.stream().anyMatch(e -> ServiceUtil.mesmo(e.paciente(), paciente)))
            throw new ClinicaException("Você já está na lista de espera desta data.");
        LocalDate hoje = LocalDate.now();
        persistencia.salvarNaFila(medico, data, paciente, hoje);
        fila.addLast(new EntradaFila(paciente, hoje));
        return fila.size();
    }

    public int posicaoNaFila(Paciente paciente, Medico medico, LocalDate data) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(medico, data));
        if (fila == null) return 0;
        int i = 1;
        for (EntradaFila e : fila) {
            if (ServiceUtil.mesmo(e.paciente(), paciente)) return i;
            i++;
        }
        return 0;
    }

    public List<EntradaFila> getListaEspera(Medico medico, LocalDate data) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(medico, data));
        return fila == null ? List.of() : List.copyOf(fila);
    }

    public void sairDaListaEspera(Paciente paciente, Medico medico, LocalDate data) {
        removerDaFila(paciente, medico, data);
    }

    public void removerDaFila(Paciente p, Medico m, LocalDate d) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(m, d));
        if (fila != null && fila.removeIf(e -> ServiceUtil.mesmo(e.paciente(), p)))
            persistencia.removerDaFila(m, d, p);
    }

    /** Recoloca na fila, sem gravar de novo, uma entrada lida do banco ao abrir o programa. */
    void restaurar(Medico medico, LocalDate data, Paciente paciente, LocalDate inscritoEm) {
        listasEspera.computeIfAbsent(chave(medico, data), k -> new LinkedList<>())
                .addLast(new EntradaFila(paciente, inscritoEm));
    }

    public void promoverPrimeiroDaFila(Medico medico, LocalDate data) {
        LinkedList<EntradaFila> fila = listasEspera.get(chave(medico, data));
        while (fila != null && !fila.isEmpty() && agenda.vagasLivres(medico, data) > 0) {
            Paciente proximo = fila.pollFirst().paciente();
            persistencia.removerDaFila(medico, data, proximo);
            if (agenda.temConsultaAtiva(proximo, medico, data)) continue;
            boolean usaPlano = medico.atende(proximo.getPlano())
                    && proximo.consultasPlanoDisponiveis(YearMonth.from(data)) > 0;
            agenda.registrar(new Consulta(data, medico, proximo, usaPlano));
            ServiceUtil.notificar(persistencia, proximo, new Mensagem("Você foi promovido da lista de espera",
                    medico.getNome() + " · " + data.format(ServiceUtil.FMT) + " · consulta AGENDADA.", medico));
            return;
        }
    }
}
