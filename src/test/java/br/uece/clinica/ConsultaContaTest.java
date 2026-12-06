package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.enums.StatusPagamento;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.especialidades.Pediatria;
import br.uece.clinica.model.planos.Essencial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsultaContaTest {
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

    private Consulta nova(boolean usaPlano) {
        Consulta c = new Consulta(dia, cardio, paciente, usaPlano);
        paciente.adicionarConsulta(c);
        return c;
    }

    @Test
    void consultaNasceAgendadaSemProntuarioContaOuAvaliacao() {
        Consulta c = nova(false);
        assertEquals(StatusConsulta.AGENDADA, c.getEstado());
        assertNull(c.getProntuario());
        assertNull(c.getPagamento());
        assertNull(c.getAvaliacao());
        assertNotNull(c.getId());
    }

    @Test
    void cancelarSoValeParaAgendada() throws ClinicaException {
        Consulta c = nova(false);
        c.cancelar();
        assertEquals(StatusConsulta.CANCELADA, c.getEstado());
        assertThrows(ClinicaException.class, c::cancelar);
    }

    @Test
    void realizarSoValeParaAgendada() throws ClinicaException {
        Consulta cancelada = nova(false);
        cancelada.cancelar();
        assertThrows(ClinicaException.class, () -> cancelada.realizar("a", "b", "c", "d", "e", "f"));

        Consulta realizada = nova(false);
        realizada.realizar("a", "b", "c", "d", "e", "f");
        assertThrows(ClinicaException.class, () -> realizada.realizar("a", "b", "c", "d", "e", "f"));
        assertThrows(ClinicaException.class, realizada::cancelar);
    }

    @Test
    void realizarGeraProntuarioComMedicoEDataDaConsulta() throws ClinicaException {
        Consulta c = nova(true);
        c.realizar("febre", "virose", "repouso", "paracetamol", "nenhum", "voltar em 7 dias");
        Prontuario pr = c.getProntuario();
        assertNotNull(pr);
        assertSame(cardio, pr.getMedico());
        assertEquals(dia, pr.getData());
        assertEquals("febre", pr.getSintomas());
        assertEquals("paracetamol", pr.getMedicamentos());
        assertTrue(paciente.getHistorico().contains(pr));
    }

    @Test
    void consultaParticularGeraContaPendenteComValorDaEspecialidade() throws ClinicaException {
        Consulta c = nova(false);
        c.realizar("a", "b", "c", "d", "e", "f");
        Conta conta = c.getPagamento();
        assertNotNull(conta);
        assertEquals(120.0, conta.getValor(), 0.001);
        assertEquals(StatusPagamento.PENDENTE, conta.getStatus());
        assertSame(paciente, conta.getPaciente());
        assertSame(c, conta.getConsulta());
    }

    @Test
    void consultaPeloPlanoNaoGeraConta() throws ClinicaException {
        Consulta c = nova(true);
        c.realizar("a", "b", "c", "d", "e", "f");
        assertNull(c.getPagamento());
    }

    @Test
    void contaPagaNaoPodeSerPagaDeNovo() throws ClinicaException {
        Conta conta = new Conta(50.0, paciente, nova(false));
        assertFalse(conta.isPaga());
        conta.pagar();
        assertTrue(conta.isPaga());
        ClinicaException ex = assertThrows(ClinicaException.class, conta::pagar);
        assertTrue(ex.getMessage().contains("já foi paga"));
    }

    @Test
    void avaliacaoSoEmConsultaRealizadaEApenasUma() throws ClinicaException {
        Consulta c = nova(false);
        assertThrows(ClinicaException.class, () -> c.avaliar(new Avaliacao(c, "x", 5)));
        c.realizar("a", "b", "c", "d", "e", "f");
        Avaliacao a = new Avaliacao(c, "ótimo", 5);
        c.avaliar(a);
        assertSame(a, c.getAvaliacao());
        assertThrows(ClinicaException.class, () -> c.avaliar(new Avaliacao(c, "de novo", 1)));
        assertSame(a, c.getAvaliacao());
    }

    @Test
    void pediatriaTemOutroLimiteDiarioQueCardiologia() {
        assertEquals(2, new Pediatria().getLimiteDiario());
        assertEquals(3, new Cardiologia().getLimiteDiario());
    }
}
