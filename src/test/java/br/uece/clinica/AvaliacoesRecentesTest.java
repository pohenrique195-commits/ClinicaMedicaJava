package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AvaliacoesRecentesTest {
    private Medico medico;
    private Paciente paciente;

    @BeforeEach
    void preparar() {
        medico = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.ESSENCIAL)), 200);
        paciente = new Paciente("Ana", LocalDate.of(1990, 1, 1), "11111111111", "1234", null);
    }

    private void avaliar(int nota, String texto) throws ClinicaException {
        Consulta c = new Consulta(LocalDate.now(), medico, paciente, false);
        c.realizar("a", "b", "c", "d", "e", "f");
        Avaliacao a = new Avaliacao(c, texto, nota);
        c.avaliar(a);
        medico.adicionarAvaliacao(a);
    }

    @Test
    void semAvaliacoesAListaVemVazia() {
        assertTrue(medico.getAvaliacoesMaisRecentes(3).isEmpty());
    }

    @Test
    void devolveAsUltimasDaMaisRecenteParaAMaisAntiga() throws ClinicaException {
        avaliar(1, "primeira");
        avaliar(2, "segunda");
        avaliar(3, "terceira");
        avaliar(4, "quarta");
        avaliar(5, "quinta");

        List<Avaliacao> recentes = medico.getAvaliacoesMaisRecentes(3);
        assertEquals(3, recentes.size());
        assertEquals("quinta", recentes.get(0).getTexto());
        assertEquals("quarta", recentes.get(1).getTexto());
        assertEquals("terceira", recentes.get(2).getTexto());
        assertSame(medico.getAvaliacaoMaisRecente(), recentes.get(0));
    }

    @Test
    void pedirMaisQueExisteDevolveTodasEPedirZeroOuNegativoDevolveNenhuma() throws ClinicaException {
        avaliar(5, "boa");
        avaliar(4, "ok");
        assertEquals(2, medico.getAvaliacoesMaisRecentes(10).size());
        assertEquals("ok", medico.getAvaliacoesMaisRecentes(10).get(0).getTexto());
        assertTrue(medico.getAvaliacoesMaisRecentes(0).isEmpty());
        assertTrue(medico.getAvaliacoesMaisRecentes(-1).isEmpty());
    }

    @Test
    void listaDevolvidaNaoPermiteAlterarAsAvaliacoesDoMedico() throws ClinicaException {
        avaliar(5, "boa");
        List<Avaliacao> recentes = medico.getAvaliacoesMaisRecentes(1);
        assertThrows(UnsupportedOperationException.class, () -> recentes.clear());
        assertEquals(1, medico.getTotalAvaliacoes());
    }
}
