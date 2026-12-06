package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.planos.Premium;
import br.uece.clinica.model.planos.SemPlano;
import br.uece.clinica.model.planos.Standard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PacienteTest {
    private Medico medico;

    @BeforeEach
    void preparar() {
        medico = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.STANDARD, Planos.PREMIUM)), 100);
    }

    private Paciente paciente(String cpf, br.uece.clinica.model.planos.Plano plano) {
        return new Paciente("Ana", LocalDate.of(1990, 5, 20), cpf, "1234", plano);
    }

    @Test
    void cpfEhNormalizadoEFormatado() {
        Paciente p = paciente("123.456.789-01", null);
        assertEquals("12345678901", p.getCpf());
        assertEquals("123.456.789-01", p.getCpfFormatado());
        assertEquals("", Paciente.normalizarCpf(null));
    }

    @Test
    void idadeConsideraSeOAniversarioJaPassou() {
        LocalDate hoje = LocalDate.now();
        assertEquals(30, new Paciente("A", hoje.minusYears(30).minusDays(1), "11111111111", "1234", null).getIdade());
        assertEquals(29, new Paciente("B", hoje.minusYears(30).plusDays(1), "22222222222", "1234", null).getIdade());
    }

    @Test
    void semPlanoEhOPadraoENaoTemCobertura() {
        Paciente p = paciente("11111111111", null);
        assertInstanceOf(SemPlano.class, p.getPlano());
        assertFalse(p.getPlano().temCobertura());
        assertEquals(0, p.consultasPlanoDisponiveis(YearMonth.now()));
    }

    @Test
    void senhaFicaSomenteComoHashEAutentica() {
        Paciente p = paciente("11111111111", null);
        assertFalse(p.getSenhaHash().contains("1234"));
        assertTrue(p.autenticar("1234"));
        assertFalse(p.autenticar("12345"));
        assertFalse(p.autenticar(null));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentesPorCausaDoSal() {
        assertNotEquals(paciente("11111111111", null).getSenhaHash(), paciente("22222222222", null).getSenhaHash());
    }

    @Test
    void consultasDoPlanoContamNoMesEAsCanceladasNaoContam() throws ClinicaException {
        Paciente p = paciente("11111111111", new Standard());
        LocalDate base = LocalDate.of(2027, 3, 10);
        Consulta c1 = new Consulta(base, medico, p, true);
        Consulta c2 = new Consulta(base.plusDays(1), medico, p, true);
        Consulta particular = new Consulta(base.plusDays(2), medico, p, false);
        Consulta outroMes = new Consulta(base.plusMonths(1), medico, p, true);
        for (Consulta c : List.of(c1, c2, particular, outroMes)) p.adicionarConsulta(c);

        YearMonth marco = YearMonth.of(2027, 3);
        assertEquals(2, p.consultasPlanoUsadasNoMes(marco));
        assertEquals(1, p.consultasPlanoDisponiveis(marco));

        c2.cancelar();
        assertEquals(1, p.consultasPlanoUsadasNoMes(marco));
        assertEquals(2, p.consultasPlanoDisponiveis(marco));
    }

    @Test
    void planoPremiumEhIlimitado() {
        Paciente p = paciente("11111111111", new Premium());
        assertEquals(Integer.MAX_VALUE, p.consultasPlanoDisponiveis(YearMonth.now()));
    }

    @Test
    void listasExpostasNaoPodemSerAlteradasPorFora() {
        Paciente p = paciente("11111111111", null);
        assertThrows(UnsupportedOperationException.class, () -> p.getConsultas().add(null));
        assertThrows(UnsupportedOperationException.class, () -> p.getMensagens().add(null));
        assertThrows(UnsupportedOperationException.class, () -> p.getHistorico().add(null));
    }

    @Test
    void notificacoesNaoLidasSaoContadasEMarcadas() {
        Paciente p = paciente("11111111111", null);
        p.adicionarMensagem(new Mensagem("Um", "texto 1"));
        p.adicionarMensagem(new Mensagem("Dois", "texto 2"));
        assertEquals(2, p.getMensagensNaoLidas());
        p.marcarTodasComoLidas();
        assertEquals(0, p.getMensagensNaoLidas());
    }

    @Test
    void contasVemSomenteDeConsultasParticularesRealizadas() throws ClinicaException {
        Paciente p = paciente("11111111111", new Standard());
        Consulta particular = new Consulta(LocalDate.now(), medico, p, false);
        Consulta peloPlano = new Consulta(LocalDate.now().plusDays(1), medico, p, true);
        p.adicionarConsulta(particular);
        p.adicionarConsulta(peloPlano);
        assertTrue(p.getContas().isEmpty());

        particular.realizar("s", "d", "t", "m", "e", "o");
        peloPlano.realizar("s", "d", "t", "m", "e", "o");
        assertEquals(1, p.getContas().size());
        assertSame(particular.getPagamento(), p.getContas().get(0));
        assertEquals(2, p.getHistorico().size());
        assertEquals(StatusConsulta.REALIZADA, peloPlano.getEstado());
    }
}
