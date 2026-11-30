package br.uece.clinica;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.especialidades.Pediatria;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.model.planos.Standard;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClinicaTest {

    private Clinica clinica;
    private Medico cardio;
    private Medico pediatra;
    private LocalDate dia;

    @BeforeEach
    void preparar() {
        clinica = new Clinica();
        cardio = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.ESSENCIAL)), 100);
        pediatra = new Medico("Dr. Marcos", "CRM/CE 2", new Pediatria(),
                new ArrayList<>(List.of(Planos.STANDARD, Planos.ESSENCIAL)), 100);
        clinica.adicionarMedico(cardio);
        clinica.adicionarMedico(pediatra);
        dia = LocalDate.now().plusDays(5);
    }

    private Paciente novo(String nome, String cpf) throws ClinicaException {
        return clinica.cadastrarPaciente(nome, LocalDate.of(1990, 1, 1), cpf, "1234", null);
    }

    @Test
    void agendaLotadaImpedeAgendamento() throws ClinicaException {
        for (int i = 0; i < 3; i++) clinica.agendar(novo("P" + i, "0000000000" + i), cardio, dia, false);
        Paciente extra = novo("Extra", "99999999999");
        assertThrows(AgendaLotadaException.class, () -> clinica.agendar(extra, cardio, dia, false));
    }

    @Test
    void pediatriaTemLimiteDeDuasConsultas() throws ClinicaException {
        clinica.agendar(novo("A", "11111111111"), pediatra, dia, false);
        clinica.agendar(novo("B", "22222222222"), pediatra, dia, false);
        Paciente c = novo("C", "33333333333");
        assertThrows(AgendaLotadaException.class, () -> clinica.agendar(c, pediatra, dia, false));
        assertEquals(2, clinica.limiteDiario(pediatra));
        assertEquals(3, clinica.limiteDiario(cardio));
    }

    @Test
    void cancelamentoPromoveOPrimeiroDaFilaEAvisa() throws ClinicaException {
        List<Consulta> marcadas = new ArrayList<>();
        for (int i = 0; i < 3; i++) marcadas.add(clinica.agendar(novo("P" + i, "0000000000" + i), cardio, dia, false));
        Paciente primeiro = novo("Primeiro", "55555555555");
        Paciente segundo = novo("Segundo", "66666666666");
        assertEquals(1, clinica.entrarListaEspera(primeiro, cardio, dia));
        assertEquals(2, clinica.entrarListaEspera(segundo, cardio, dia));

        clinica.cancelar(marcadas.get(0).getPaciente(), marcadas.get(0));

        assertEquals(1, primeiro.getConsultas().size());
        assertEquals(StatusConsulta.AGENDADA, primeiro.getConsultas().get(0).getEstado());
        assertEquals(1, primeiro.getMensagensNaoLidas());
        assertEquals(0, segundo.getConsultas().size());
        assertEquals(1, clinica.posicaoNaFila(segundo, cardio, dia));   // subiu na fila
        assertEquals(0, clinica.vagasLivres(cardio, dia));
    }

    @Test
    void naoRealizaConsultaCancelada() throws ClinicaException {
        Paciente p = novo("P", "12345678901");
        Consulta c = clinica.agendar(p, cardio, dia, false);
        clinica.cancelar(p, c);
        assertThrows(ClinicaException.class, () -> c.realizar("a", "b", "c", "d", "e", "f"));
        assertThrows(ClinicaException.class, c::cancelar);
    }

    @Test
    void naoCancelaConsultaRealizada() throws ClinicaException {
        Paciente p = novo("P", "12345678901");
        Consulta c = clinica.agendar(p, cardio, dia, false);
        c.realizar("a", "b", "c", "d", "e", "f");
        assertThrows(ClinicaException.class, () -> clinica.cancelar(p, c));
    }

    @Test
    void avaliacaoSoEmRealizadaEUmaPorConsulta() throws ClinicaException {
        Paciente p = novo("P", "12345678901");
        Consulta c = clinica.agendar(p, cardio, dia, false);
        assertThrows(ClinicaException.class, () -> clinica.avaliar(p, c, 5, "x"));   // ainda AGENDADA
        c.realizar("a", "b", "c", "d", "e", "f");
        clinica.avaliar(p, c, 4, "bom");
        assertThrows(ClinicaException.class, () -> clinica.avaliar(p, c, 5, "de novo"));
        assertEquals(4.0, cardio.getMediaAvaliacoes(), 0.001);
        assertThrows(ClinicaException.class, () -> clinica.avaliar(p, c, 0, "nota inválida"));
    }

    @Test
    void contaPagaNaoPodeSerPagaDeNovo() throws ClinicaException {
        Paciente p = novo("P", "12345678901");
        Consulta c = clinica.agendar(p, cardio, dia, false);
        c.realizar("a", "b", "c", "d", "e", "f");
        Conta conta = c.getPagamento();
        assertNotNull(conta);
        assertEquals(120.0, conta.getValor(), 0.001);            // Cardiologia: regra própria de preço
        clinica.pagar(p, conta);
        assertTrue(conta.isPaga());
        assertThrows(ClinicaException.class, () -> clinica.pagar(p, conta));
    }

    @Test
    void consultaPeloPlanoNaoGeraConta() throws ClinicaException {
        Paciente p = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "12345678901", "1234", new Essencial());
        Consulta c = clinica.agendar(p, cardio, dia, true);
        c.realizar("a", "b", "c", "d", "e", "f");
        assertNull(c.getPagamento());
    }

    @Test
    void limiteMensalDoPlanoEhRespeitado() throws ClinicaException {
        Paciente p = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "12345678901", "1234", new Standard());
        LocalDate base = LocalDate.now().plusDays(40).withDayOfMonth(1);
        for (int i = 0; i < 3; i++) clinica.agendar(p, pediatra, base.plusDays(i), true);
        assertEquals(0, p.consultasPlanoDisponiveis(java.time.YearMonth.from(base)));
        assertThrows(ClinicaException.class, () -> clinica.agendar(p, pediatra, base.plusDays(5), true));
        assertNotNull(clinica.agendar(p, pediatra, base.plusDays(5), false));   // particular continua liberado
    }

    @Test
    void agendamentoDuplicadoEhBloqueado() throws ClinicaException {
        Paciente p = novo("P", "12345678901");
        clinica.agendar(p, cardio, dia, false);
        assertThrows(ClinicaException.class, () -> clinica.agendar(p, cardio, dia, false));
    }

    @Test
    void filtroDePlanoMostraSoMedicosQueAtendem() throws ClinicaException {
        Paciente p = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "12345678901", "1234", new Standard());
        assertEquals(1, clinica.buscarMedicos("", p, true).size());    // só o pediatra atende Standard
        assertEquals(2, clinica.buscarMedicos("", p, false).size());   // consulta particular: todos
        assertEquals(1, clinica.buscarMedicos("cardio", p, false).size());
    }

    @Test
    void loginECadastroValidam() throws ClinicaException {
        novo("Ana", "123.456.789-01");
        assertThrows(ClinicaException.class, () -> novo("Outra", "12345678901"));     // CPF duplicado
        assertThrows(ClinicaException.class, () -> clinica.loginPaciente("123.456.789-01", "errada"));
        assertEquals("Ana", clinica.loginPaciente("12345678901", "1234").getNome());
    }
}
