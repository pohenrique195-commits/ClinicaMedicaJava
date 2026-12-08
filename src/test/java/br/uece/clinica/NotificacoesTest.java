package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificacoesTest {
    private Clinica clinica;
    private Paciente ana;
    private Paciente bia;

    @BeforeEach
    void preparar() throws ClinicaException {
        clinica = new Clinica();
        ana = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "11111111111", "1234", null);
        bia = clinica.cadastrarPaciente("Bia", LocalDate.of(1991, 2, 2), "22222222222", "1234", null);
        ana.adicionarMensagem(new Mensagem("Um", "texto 1"));
        ana.adicionarMensagem(new Mensagem("Dois", "texto 2"));
    }

    @Test
    void notificacoesVemDaMaisRecenteParaAMaisAntiga() {
        List<Mensagem> lista = clinica.notificacoesDoPaciente(ana);
        assertEquals(2, lista.size());
        assertEquals("Dois", lista.get(0).getTitulo());
        assertEquals("Um", lista.get(1).getTitulo());
        assertEquals("Um", ana.getMensagens().get(0).getTitulo());
    }

    @Test
    void marcarUmaComoLidaNaoMexeNasOutras() throws ClinicaException {
        Mensagem primeira = ana.getMensagens().get(0);
        clinica.marcarNotificacaoComoLida(ana, primeira);
        assertTrue(primeira.isLida());
        assertFalse(ana.getMensagens().get(1).isLida());
        assertEquals(1, ana.getMensagensNaoLidas());
    }

    @Test
    void naoMarcaNotificacaoDeOutroPacienteNemNula() {
        Mensagem daAna = ana.getMensagens().get(0);
        assertThrows(ClinicaException.class, () -> clinica.marcarNotificacaoComoLida(bia, daAna));
        assertThrows(ClinicaException.class, () -> clinica.marcarNotificacaoComoLida(ana, null));
        assertFalse(daAna.isLida());
    }

    @Test
    void marcarTodasDevolveQuantasEstavamNaoLidas() throws ClinicaException {
        clinica.marcarNotificacaoComoLida(ana, ana.getMensagens().get(0));
        assertEquals(1, clinica.marcarTodasNotificacoesComoLidas(ana));
        assertEquals(0, ana.getMensagensNaoLidas());
        assertEquals(0, clinica.marcarTodasNotificacoesComoLidas(ana));
    }

    @Test
    void notificacaoGeradaPeloServicoPodeSerLida() throws ClinicaException {
        Medico cardio = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.ESSENCIAL)), 100);
        clinica.adicionarMedico(cardio);
        Consulta c = clinica.agendar(bia, cardio, LocalDate.now().plusDays(2), false);
        clinica.cancelar(bia, c);

        List<Mensagem> lista = clinica.notificacoesDoPaciente(bia);
        assertEquals("Consulta cancelada", lista.get(0).getTitulo());
        assertEquals(1, bia.getMensagensNaoLidas());
        clinica.marcarNotificacaoComoLida(bia, lista.get(0));
        assertEquals(0, bia.getMensagensNaoLidas());
    }
}
