package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.planos.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MedicoTest {
    private Medico medico;
    private Paciente paciente;

    @BeforeEach
    void preparar() {
        medico = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.ESSENCIAL, Planos.PREMIUM)), 200);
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
    void semAvaliacoesAMediaEhZero() {
        assertEquals(0.0, medico.getMediaAvaliacoes());
        assertEquals(0, medico.getTotalAvaliacoes());
        assertNull(medico.getAvaliacaoMaisRecente());
    }

    @Test
    void mediaTotalEMaisRecenteSaoAtualizadosAoAvaliar() throws ClinicaException {
        avaliar(5, "ótima");
        avaliar(4, "boa");
        avaliar(3, "ok");
        assertEquals(3, medico.getTotalAvaliacoes());
        assertEquals(4.0, medico.getMediaAvaliacoes(), 0.001);
        assertEquals("ok", medico.getAvaliacaoMaisRecente().getTexto());
    }

    @Test
    void atendeSomenteOsPlanosCadastrados() {
        assertTrue(medico.atende(new Essencial()));
        assertTrue(medico.atende(new Premium()));
        assertFalse(medico.atende(new Standard()));
        assertFalse(medico.atende(new SemPlano()));
        assertFalse(medico.atende(null));
    }

    @Test
    void planosEnumConverteObjetoPlanoPeloNome() {
        assertEquals(Planos.STANDARD, Planos.de(new Standard()));
        assertEquals(Planos.ESSENCIAL, Planos.de(new Essencial()));
        assertEquals(Planos.PREMIUM, Planos.de(new Premium()));
        assertNull(Planos.de(new SemPlano()));
        assertNull(Planos.de(null));
    }

    @Test
    void valorDaConsultaSegueARegraDaEspecialidade() {
        assertEquals(200.0, medico.getValorBase(), 0.001);
        assertEquals(240.0, medico.getValorConsulta(), 0.001);
    }

    @Test
    void medicoSemListaDePlanosNaoQuebra() {
        Medico m = new Medico("Dr. X", "CRM/CE 2", new Cardiologia(), null, 100);
        assertTrue(m.getPlanosAtendidos().isEmpty());
        assertFalse(m.atende(new Standard()));
    }

    @Test
    void listasExpostasNaoPodemSerAlteradasPorFora() {
        assertThrows(UnsupportedOperationException.class, () -> medico.getAvaliacoes().add(null));
        assertThrows(UnsupportedOperationException.class, () -> medico.getPlanosAtendidos().add(Planos.STANDARD));
    }
}
