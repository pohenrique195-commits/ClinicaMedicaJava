package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.enums.StatusPagamento;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.model.planos.Standard;
import br.uece.clinica.repository.Banco;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaTest {
    private static final String CRM = "CRM/CE 20001";
    private static final String CPF = "123.456.789-09";

    @TempDir
    Path pasta;

    @BeforeEach
    void abrirBancoTemporario() {
        Banco.usarUrl("jdbc:sqlite:" + pasta.resolve("teste.db") + "?foreign_keys=on");
    }

    @AfterEach
    void voltarAoBancoPadrao() {
        Banco.usarUrl(null);
        Banco.fechar();
    }

    /** Fecha o banco e abre de novo, como se o programa tivesse sido reiniciado. */
    private static Clinica reiniciar() {
        Banco.fechar();
        return Clinica.comBanco();
    }

    @Test
    void medicoEPacienteSobrevivemAoReinicio() throws ClinicaException {
        Clinica antes = Clinica.comBanco();
        antes.cadastrarMedico("Dra. Helena", CRM, new Cardiologia(), List.of(Planos.ESSENCIAL), 100, "abcd");
        antes.cadastrarPaciente("Ana", LocalDate.of(1990, 5, 1), CPF, "1234", new Essencial());
        antes.cadastrarPaciente("Bia", LocalDate.of(1991, 6, 2), "987.654.321-00", "1234", new Standard());

        Clinica depois = reiniciar();

        Medico m = depois.loginMedico(CRM, "abcd");
        assertEquals("Cardiologia", m.getEspecialidade().getNome());
        assertEquals(List.of(Planos.ESSENCIAL), m.getPlanosAtendidos());
        assertEquals("Essencial", depois.loginPaciente(CPF, "1234").getPlano().getNome());
        assertEquals("Standard", depois.loginPaciente("98765432100", "1234").getPlano().getNome());
        assertThrows(ClinicaException.class, () -> depois.loginPaciente(CPF, "errada"));
    }

    @Test
    void consultaProntuarioContaAvaliacaoEMensagensSobrevivemAoReinicio() throws ClinicaException {
        Clinica antes = Clinica.comBanco();
        Medico medico = antes.cadastrarMedico("Dra. Helena", CRM, new Cardiologia(),
                List.of(Planos.ESSENCIAL), 100, "abcd");
        Paciente ana = antes.cadastrarPaciente("Ana", LocalDate.of(1990, 5, 1), CPF, "1234", new Essencial());

        LocalDate amanha = LocalDate.now().plusDays(1);
        Consulta pelaPlano = antes.agendar(ana, medico, amanha, true);
        Consulta particular = antes.agendar(ana, medico, amanha.plusDays(1), false);
        Consulta cancelada = antes.agendar(ana, medico, amanha.plusDays(2), false);

        antes.realizarConsulta(medico, particular, "febre", "virose", "repouso", "", "", "");
        antes.avaliar(ana, particular, 4, "bom");
        antes.pagar(ana, particular.getPagamento());
        antes.cancelar(ana, cancelada);
        antes.alterarSenha(ana, ana, "1234", "nova-senha");
        antes.marcarTodasNotificacoesComoLidas(ana);

        Clinica depois = reiniciar();

        Paciente p = depois.loginPaciente(CPF, "nova-senha");
        assertEquals(3, p.getConsultas().size());
        assertEquals(3, depois.getConsultas().size());

        Consulta c1 = achar(p, pelaPlano.getId());
        assertEquals(StatusConsulta.AGENDADA, c1.getEstado());
        assertTrue(c1.isUsaPlano());
        assertEquals(1, p.consultasPlanoUsadasNoMes(java.time.YearMonth.from(amanha)));

        Consulta c2 = achar(p, particular.getId());
        assertEquals(StatusConsulta.REALIZADA, c2.getEstado());
        assertEquals("virose", c2.getProntuario().getDiagnostico());
        assertEquals(1, p.getHistorico().size());
        assertEquals(StatusPagamento.PAGA, c2.getPagamento().getStatus());
        assertEquals(4, c2.getAvaliacao().getNota());

        assertEquals(StatusConsulta.CANCELADA, achar(p, cancelada.getId()).getEstado());

        Medico m = depois.loginMedico(CRM, "abcd");
        assertEquals(1, m.getTotalAvaliacoes());
        assertEquals(4.0, m.getMediaAvaliacoes());

        assertFalse(p.getMensagens().isEmpty());
        assertEquals(0, p.getMensagensNaoLidas());
        assertThrows(ClinicaException.class, () -> depois.cancelar(p, c2));
    }

    @Test
    void trocaDePlanoENomeSobrevivemAoReinicio() throws ClinicaException {
        Clinica antes = Clinica.comBanco();
        Paciente ana = antes.cadastrarPaciente("Ana", LocalDate.of(1990, 5, 1), CPF, "1234", new Essencial());
        antes.atualizarDados(ana, ana, "Ana Souza", new Standard());

        Paciente p = reiniciar().loginPaciente(CPF, "1234");
        assertEquals("Ana Souza", p.getNome());
        assertEquals("Standard", p.getPlano().getNome());
    }

    @Test
    void consultaDeOutroPacienteNaoPodeSerCanceladaComObjetoRecarregado() throws ClinicaException {
        Clinica antes = Clinica.comBanco();
        Medico medico = antes.cadastrarMedico("Dra. Helena", CRM, new Cardiologia(),
                List.of(Planos.ESSENCIAL), 100, "abcd");
        Paciente ana = antes.cadastrarPaciente("Ana", LocalDate.of(1990, 5, 1), CPF, "1234", new Essencial());
        antes.cadastrarPaciente("Bia", LocalDate.of(1991, 6, 2), "987.654.321-00", "1234", new Essencial());
        Consulta c = antes.agendar(ana, medico, LocalDate.now().plusDays(1), true);

        Clinica depois = reiniciar();
        Paciente ana2 = depois.loginPaciente(CPF, "1234");
        Paciente bia2 = depois.loginPaciente("98765432100", "1234");
        Consulta c2 = achar(ana2, c.getId());

        assertThrows(ClinicaException.class, () -> depois.cancelar(bia2, c2));
        depois.cancelar(ana2, c2);
        assertEquals(StatusConsulta.CANCELADA, c2.getEstado());
    }

    private static final String[] CPFS = {"11111111111", "22222222222", "33333333333", "44444444444", "55555555555"};

    private static LocalDate diaLotado() { return LocalDate.now().plusDays(3); }

    /** Médico com limite de 3 por dia, três pacientes com consulta no dia (0, 1, 2) e dois na fila (3, 4). */
    private static Clinica montarAgendaLotadaComFila() throws ClinicaException {
        Clinica c = Clinica.comBanco();
        Medico m = c.cadastrarMedico("Dra. Helena", CRM, new Cardiologia(), List.of(Planos.ESSENCIAL), 100, "abcd");
        Paciente[] ps = new Paciente[5];
        for (int i = 0; i < 5; i++)
            ps[i] = c.cadastrarPaciente("Paciente " + i, LocalDate.of(1990, 1, 1 + i), CPFS[i], "1234", new Essencial());
        for (int i = 0; i < 3; i++) c.agendar(ps[i], m, diaLotado(), false);
        assertEquals(1, c.entrarListaEspera(ps[3], m, diaLotado()));
        assertEquals(2, c.entrarListaEspera(ps[4], m, diaLotado()));
        return c;
    }

    @Test
    void listaDeEsperaSobreviveAoReinicioNaMesmaOrdem() throws ClinicaException {
        montarAgendaLotadaComFila();
        Clinica depois = reiniciar();
        Medico m = depois.loginMedico(CRM, "abcd");
        assertEquals(2, depois.getListaEspera(m, diaLotado()).size());
        assertEquals(1, depois.posicaoNaFila(depois.loginPaciente(CPFS[3], "1234"), m, diaLotado()));
        assertEquals(2, depois.posicaoNaFila(depois.loginPaciente(CPFS[4], "1234"), m, diaLotado()));
        assertEquals(0, depois.posicaoNaFila(depois.loginPaciente(CPFS[0], "1234"), m, diaLotado()));
    }

    @Test
    void cancelamentoPromoveOPrimeiroDaFilaEIssoFicaGravado() throws ClinicaException {
        Clinica antes = montarAgendaLotadaComFila();
        Paciente a = antes.loginPaciente(CPFS[0], "1234");
        antes.cancelar(a, a.getConsultas().get(0));
        Clinica depois = reiniciar();
        Medico m = depois.loginMedico(CRM, "abcd");
        Paciente d = depois.loginPaciente(CPFS[3], "1234");
        Paciente e = depois.loginPaciente(CPFS[4], "1234");
        assertEquals(0, depois.posicaoNaFila(d, m, diaLotado()));
        assertEquals(1, depois.posicaoNaFila(e, m, diaLotado()));
        assertEquals(1, depois.getListaEspera(m, diaLotado()).size());
        assertEquals(1, d.getConsultas().size());
        assertEquals(StatusConsulta.AGENDADA, d.getConsultas().get(0).getEstado());
        assertEquals(diaLotado(), d.getConsultas().get(0).getData());
        assertEquals(0, e.getConsultas().size());
    }

    @Test
    void sairDaListaDeEsperaFicaGravado() throws ClinicaException {
        Clinica antes = montarAgendaLotadaComFila();
        Medico m = antes.loginMedico(CRM, "abcd");
        antes.sairDaListaEspera(antes.loginPaciente(CPFS[3], "1234"), m, diaLotado());
        Clinica depois = reiniciar();
        Medico m2 = depois.loginMedico(CRM, "abcd");
        assertEquals(1, depois.getListaEspera(m2, diaLotado()).size());
        assertEquals(1, depois.posicaoNaFila(depois.loginPaciente(CPFS[4], "1234"), m2, diaLotado()));
        assertEquals(0, depois.posicaoNaFila(depois.loginPaciente(CPFS[3], "1234"), m2, diaLotado()));
    }

    private static Consulta achar(Paciente p, String id) {
        return p.getConsultas().stream().filter(c -> c.getId().equals(id)).findFirst().orElseThrow();
    }
}
