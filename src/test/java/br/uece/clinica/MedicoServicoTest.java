package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.especialidades.Dermatologia;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.service.Clinica;
import br.uece.clinica.service.Estatisticas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MedicoServicoTest {
    private Clinica clinica;
    private Medico helena;
    private Medico marcos;
    private LocalDate dia;

    @BeforeEach
    void preparar() throws ClinicaException {
        clinica = new Clinica();
        helena = clinica.cadastrarMedico("Dra. Helena", "CRM/CE 10001", new Cardiologia(),
                List.of(Planos.ESSENCIAL), 100, "1234");
        marcos = clinica.cadastrarMedico("Dr. Marcos", "CRM/CE 10002", new Dermatologia(),
                List.of(Planos.ESSENCIAL, Planos.STANDARD), 100, "1234");
        dia = LocalDate.now().plusDays(4);
    }

    private Paciente paciente(String nome, String cpf) throws ClinicaException {
        return clinica.cadastrarPaciente(nome, LocalDate.of(1990, 1, 1), cpf, "1234", null);
    }

    @Test
    void crmEhNormalizadoEValidado() {
        assertEquals("CRM/CE 10001", Medico.normalizarCrm("10001"));
        assertEquals("CRM/CE 10001", Medico.normalizarCrm("  crm/ce   10001 "));
        assertEquals("CRM/SP 555", Medico.normalizarCrm("CRM-SP555"));
        assertTrue(Medico.crmValido("CRM/CE 10001"));
        assertFalse(Medico.crmValido("abc"));
        assertFalse(Medico.crmValido(Medico.normalizarCrm("")));
    }

    @Test
    void cadastroDeMedicoValidaOsCampos() {
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico(" ", "CRM/CE 1", new Cardiologia(), List.of(), 10, "1234"));
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico("X", "sem-formato", new Cardiologia(), List.of(), 10, "1234"));
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico("X", "CRM/CE 99", null, List.of(), 10, "1234"));
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico("X", "CRM/CE 99", new Cardiologia(), List.of(), -1, "1234"));
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico("X", "CRM/CE 99", new Cardiologia(), List.of(), 10, "123"));
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico("Outra", "10001", new Cardiologia(), List.of(), 10, "1234"));
        assertEquals(2, clinica.getMedicos().size());
    }

    @Test
    void loginDeMedicoUsaCrmESenha() throws ClinicaException {
        assertSame(helena, clinica.loginMedico("CRM/CE 10001", "1234"));
        assertSame(helena, clinica.loginMedico("10001", "1234"));
        assertThrows(ClinicaException.class, () -> clinica.loginMedico("10001", "errada"));
        assertThrows(ClinicaException.class, () -> clinica.loginMedico("99999", "1234"));
        Medico semSenha = new Medico("Sem senha", "CRM/CE 5", new Cardiologia(), null, 10);
        assertFalse(semSenha.autenticar("1234"));
    }

    @Test
    void agendaDoDiaNaoMostraConsultasCanceladas() throws ClinicaException {
        Paciente a = paciente("Ana", "11111111111");
        Paciente b = paciente("Bia", "22222222222");
        Consulta ca = clinica.agendar(a, helena, dia, false);
        clinica.agendar(b, helena, dia, false);
        clinica.agendar(a, marcos, dia, false);
        clinica.cancelar(a, ca);

        List<Consulta> agenda = clinica.consultasDoDia(helena, dia);
        assertEquals(1, agenda.size());
        assertSame(b, agenda.get(0).getPaciente());
        assertEquals(1, clinica.consultasDoDia(marcos, dia).size());
        assertTrue(clinica.consultasDoDia(helena, dia.plusDays(1)).isEmpty());
    }

    @Test
    void listaDeEsperaMostraAOrdemEADataDeInscricao() throws ClinicaException {
        for (int i = 0; i < 3; i++) clinica.agendar(paciente("P" + i, "0000000000" + i), helena, dia, false);
        Paciente primeiro = paciente("Primeiro", "55555555555");
        Paciente segundo = paciente("Segundo", "66666666666");
        clinica.entrarListaEspera(primeiro, helena, dia);
        clinica.entrarListaEspera(segundo, helena, dia);

        List<Clinica.EntradaFila> fila = clinica.getListaEspera(helena, dia);
        assertEquals(2, fila.size());
        assertSame(primeiro, fila.get(0).paciente());
        assertSame(segundo, fila.get(1).paciente());
        assertEquals(LocalDate.now(), fila.get(0).inscritoEm());
        assertThrows(UnsupportedOperationException.class, () -> fila.add(null));
        assertTrue(clinica.getListaEspera(helena, dia.plusDays(9)).isEmpty());
        assertTrue(clinica.getListaEspera(marcos, dia).isEmpty());
    }

    @Test
    void cancelamentoAindaPromoveOPrimeiroDaFilaComAListaNova() throws ClinicaException {
        Paciente a = paciente("A", "11111111111");
        Paciente b = paciente("B", "22222222222");
        Paciente c = paciente("C", "33333333333");
        Paciente d = paciente("D", "44444444444");
        Consulta ka = clinica.agendar(a, marcos, dia, false);
        clinica.agendar(b, marcos, dia, false);
        clinica.agendar(d, marcos, dia, false);
        clinica.entrarListaEspera(c, marcos, dia);
        clinica.cancelar(a, ka);

        assertEquals(StatusConsulta.AGENDADA, c.getConsultas().get(0).getEstado());
        assertTrue(clinica.getListaEspera(marcos, dia).isEmpty());
        assertEquals(0, clinica.posicaoNaFila(c, marcos, dia));
    }

    @Test
    void medicoRealizaConsultaESoAsDele() throws ClinicaException {
        Paciente a = paciente("Ana", "11111111111");
        Consulta k = clinica.agendar(a, helena, dia, false);

        assertThrows(ClinicaException.class,
                () -> clinica.realizarConsulta(marcos, k, "tosse", "gripe", "", "", "", ""));
        assertEquals(StatusConsulta.AGENDADA, k.getEstado());

        clinica.realizarConsulta(helena, k, " tosse ", " gripe ", null, "xarope", "", "obs");
        assertEquals(StatusConsulta.REALIZADA, k.getEstado());
        assertEquals("tosse", k.getProntuario().getSintomas());
        assertEquals("", k.getProntuario().getTratamento());
        assertNotNull(k.getPagamento());
        assertThrows(ClinicaException.class,
                () -> clinica.realizarConsulta(helena, k, "tosse", "gripe", "", "", "", ""));
    }

    @Test
    void atendimentoExigeSintomasEDiagnostico() throws ClinicaException {
        Paciente a = paciente("Ana", "11111111111");
        Consulta k = clinica.agendar(a, helena, dia, false);
        assertThrows(ClinicaException.class, () -> clinica.realizarConsulta(helena, k, " ", "gripe", "", "", "", ""));
        assertThrows(ClinicaException.class, () -> clinica.realizarConsulta(helena, k, "tosse", null, "", "", "", ""));
        assertEquals(StatusConsulta.AGENDADA, k.getEstado());
    }

    @Test
    void consultaCanceladaNaoPodeSerRealizadaPeloMedico() throws ClinicaException {
        Paciente a = paciente("Ana", "11111111111");
        Consulta k = clinica.agendar(a, helena, dia, false);
        clinica.cancelar(a, k);
        assertThrows(ClinicaException.class, () -> clinica.realizarConsulta(helena, k, "tosse", "gripe", "", "", "", ""));
    }

    @Test
    void consultaPeloPlanoRealizadaNaoGeraConta() throws ClinicaException {
        Paciente a = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "11111111111", "1234", new Essencial());
        Consulta k = clinica.agendar(a, helena, dia, true);
        clinica.realizarConsulta(helena, k, "tosse", "gripe", "", "", "", "");
        assertNull(k.getPagamento());
    }

    @Test
    void prontuarioSoParaMedicoAutorizado() throws ClinicaException {
        Paciente a = paciente("Ana", "11111111111");
        Consulta comHelena = clinica.agendar(a, helena, dia, false);
        clinica.realizarConsulta(helena, comHelena, "tosse", "gripe", "", "", "", "");

        assertTrue(clinica.medicoAutorizado(helena, a));
        assertFalse(clinica.medicoAutorizado(marcos, a));
        assertEquals(1, clinica.historicoDoPaciente(helena, a).size());
        ClinicaException ex = assertThrows(ClinicaException.class, () -> clinica.historicoDoPaciente(marcos, a));
        assertTrue(ex.getMessage().contains("Acesso restrito"));

        Consulta comMarcos = clinica.agendar(a, marcos, dia.plusDays(1), false);
        assertEquals(1, clinica.historicoDoPaciente(marcos, a).size());
        clinica.cancelar(a, comMarcos);
        assertFalse(clinica.medicoAutorizado(marcos, a));
    }

    @Test
    void pacientesDoMedicoSaoSoOsQueTemConsultaComEle() throws ClinicaException {
        Paciente ana = paciente("Ana Souza", "11111111111");
        Paciente bia = paciente("Bia Lima", "22222222222");
        Paciente caio = paciente("Caio", "33333333333");
        clinica.agendar(ana, helena, dia, false);
        clinica.agendar(ana, helena, dia.plusDays(1), false);
        clinica.agendar(bia, helena, dia, false);
        Consulta cancelada = clinica.agendar(caio, helena, dia, false);
        clinica.cancelar(caio, cancelada);
        clinica.agendar(caio, marcos, dia, false);

        assertEquals(List.of(ana, bia), clinica.pacientesDoMedico(helena, ""));
        assertEquals(List.of(ana), clinica.pacientesDoMedico(helena, "souza"));
        assertEquals(List.of(caio), clinica.pacientesDoMedico(marcos, ""));
        assertTrue(clinica.pacientesDoMedico(helena, "zzz").isEmpty());
    }

    @Test
    void estatisticasConsolidamTudo() throws ClinicaException {
        Estatisticas vazia = clinica.estatisticas();
        assertEquals(0, vazia.consultasRealizadas());
        assertEquals(0.0, vazia.mediaGeral());
        assertNull(vazia.maisBemAvaliado());
        assertNull(vazia.especialidadeMaisProcurada());

        Paciente a = paciente("Ana", "11111111111");
        Paciente b = paciente("Bia", "22222222222");
        Paciente c = paciente("Caio", "33333333333");
        Consulta k1 = clinica.agendar(a, helena, dia, false);
        Consulta k2 = clinica.agendar(b, helena, dia, false);
        Consulta k3 = clinica.agendar(c, marcos, dia, false);
        Consulta k4 = clinica.agendar(a, marcos, dia, false);
        clinica.cancelar(a, k4);
        for (Consulta k : List.of(k1, k2, k3)) k.realizar("s", "d", "", "", "", "");
        clinica.avaliar(a, k1, 5, "ótima");
        clinica.avaliar(b, k2, 4, "boa");
        clinica.avaliar(c, k3, 3, "ok");

        Estatisticas e = clinica.estatisticas();
        assertEquals(3, e.consultasRealizadas());
        assertEquals(3, e.totalAvaliacoes());
        assertEquals(4.0, e.mediaGeral(), 0.001);
        assertSame(helena, e.maisBemAvaliado());
        assertEquals("Cardiologia", e.especialidadeMaisProcurada());
        assertEquals(2, e.realizadasPorMedico().get(helena));
        assertEquals(1, e.realizadasPorMedico().get(marcos));
        assertEquals(List.of(helena, marcos), List.copyOf(e.realizadasPorMedico().keySet()));
    }

    @Test
    void empateNaMediaDesempataPeloMaiorNumeroDeAvaliacoes() throws ClinicaException {
        Paciente a = paciente("Ana", "11111111111");
        Paciente b = paciente("Bia", "22222222222");
        Paciente c = paciente("Caio", "33333333333");
        Consulta k1 = clinica.agendar(a, helena, dia, false);
        Consulta k2 = clinica.agendar(b, marcos, dia, false);
        Consulta k3 = clinica.agendar(c, marcos, dia, false);
        for (Consulta k : List.of(k1, k2, k3)) k.realizar("s", "d", "", "", "", "");
        clinica.avaliar(a, k1, 4, "");
        clinica.avaliar(b, k2, 4, "");
        clinica.avaliar(c, k3, 4, "");
        assertSame(marcos, clinica.estatisticas().maisBemAvaliado());
    }
}
