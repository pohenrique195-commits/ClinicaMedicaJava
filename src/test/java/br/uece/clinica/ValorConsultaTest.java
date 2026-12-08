package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValorConsultaTest {
    private Medico cardio;
    private Paciente paciente;
    private LocalDate dia;

    @BeforeEach
    void preparar() {
        cardio = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.ESSENCIAL)), 100);
        paciente = new Paciente("Ana", LocalDate.of(1990, 1, 1), "11111111111", "1234", new Essencial());
        dia = LocalDate.now().plusDays(3);
    }

    @Test
    void consultaParticularCobraOValorDaConsultaDoMedico() {
        Consulta c = new Consulta(dia, cardio, paciente, false);
        assertTrue(c.getValor() > 0);
        assertEquals(cardio.getValorConsulta(), c.getValor(), 0.001);
    }

    @Test
    void consultaPeloPlanoNaoCobraNada() {
        Consulta c = new Consulta(dia, cardio, paciente, true);
        assertEquals(0.0, c.getValor(), 0.001);
    }

    @Test
    void contaGeradaAoRealizarTemOMesmoValorDaConsulta() throws ClinicaException {
        Consulta c = new Consulta(dia, cardio, paciente, false);
        c.realizar("a", "b", "c", "d", "e", "f");
        assertNotNull(c.getPagamento());
        assertEquals(c.getValor(), c.getPagamento().getValor(), 0.001);
    }

    @Test
    void consultaPeloPlanoRealizadaNaoGeraContaEContinuaComValorZero() throws ClinicaException {
        Consulta c = new Consulta(dia, cardio, paciente, true);
        c.realizar("a", "b", "c", "d", "e", "f");
        assertNull(c.getPagamento());
        assertEquals(0.0, c.getValor(), 0.001);
    }

    @Test
    void valorJaVemPreenchidoQuandoAConsultaEAgendadaPeloServico() throws ClinicaException {
        Clinica clinica = new Clinica();
        clinica.adicionarMedico(cardio);
        Paciente p = clinica.cadastrarPaciente("Bia", LocalDate.of(1991, 2, 2), "22222222222", "1234", new Essencial());

        Consulta particular = clinica.agendar(p, cardio, dia, false);
        Consulta peloPlano = clinica.agendar(p, cardio, dia.plusDays(1), true);

        assertEquals(cardio.getValorConsulta(), particular.getValor(), 0.001);
        assertEquals(0.0, peloPlano.getValor(), 0.001);
    }
}
