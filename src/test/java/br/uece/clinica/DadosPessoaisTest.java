package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.model.planos.Premium;
import br.uece.clinica.model.planos.SemPlano;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DadosPessoaisTest {
    private Clinica clinica;
    private Medico cardio;
    private Paciente ana;
    private Paciente bia;

    @BeforeEach
    void preparar() throws ClinicaException {
        clinica = new Clinica();
        cardio = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(),
                new ArrayList<>(List.of(Planos.ESSENCIAL, Planos.PREMIUM)), 100);
        clinica.adicionarMedico(cardio);
        ana = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "11111111111", "1234", new Essencial());
        bia = clinica.cadastrarPaciente("Bia", LocalDate.of(1991, 2, 2), "22222222222", "1234", null);
    }

    @Test
    void pacienteAlteraNomeEPlanoEFicaUmaNotificacao() throws ClinicaException {
        assertTrue(clinica.atualizarDados(ana, ana, "  Ana Maria  ", new Premium()));
        assertEquals("Ana Maria", ana.getNome());
        assertEquals("Premium", ana.getPlano().getNome());
        assertEquals(1, ana.getMensagens().size());
        assertEquals("Dados atualizados", ana.getMensagens().get(0).getTitulo());
        assertEquals(1, ana.getMensagensNaoLidas());
    }

    @Test
    void dadosIguaisAosAtuaisNaoMudamNemNotificam() throws ClinicaException {
        assertFalse(clinica.atualizarDados(ana, ana, "Ana", new Essencial()));
        assertTrue(ana.getMensagens().isEmpty());
    }

    @Test
    void voltarParaSemPlanoEhPermitidoESemPlanoApareceNoAviso() throws ClinicaException {
        assertTrue(clinica.atualizarDados(ana, ana, "Ana", new SemPlano()));
        assertFalse(ana.getPlano().temCobertura());
        assertTrue(ana.getMensagens().get(0).getTexto().contains("sem plano"));
    }

    @Test
    void soOProprioPacientePodeAlterarOsDados() {
        assertThrows(ClinicaException.class, () -> clinica.atualizarDados(bia, ana, "Invasor", new Premium()));
        assertThrows(ClinicaException.class, () -> clinica.atualizarDados(null, ana, "Invasor", new Premium()));
        assertThrows(ClinicaException.class, () -> clinica.alterarSenha(bia, ana, "1234", "9999"));
        assertEquals("Ana", ana.getNome());
        assertEquals("Essencial", ana.getPlano().getNome());
        assertTrue(ana.autenticar("1234"));
        assertTrue(ana.getMensagens().isEmpty());
    }

    @Test
    void nomeVazioOuPlanoNuloSaoRecusadosSemAlterarNada() {
        assertThrows(ClinicaException.class, () -> clinica.atualizarDados(ana, ana, "   ", new Premium()));
        assertThrows(ClinicaException.class, () -> clinica.atualizarDados(ana, ana, null, new Premium()));
        assertThrows(ClinicaException.class, () -> clinica.atualizarDados(ana, ana, "Novo Nome", null));
        assertEquals("Ana", ana.getNome());
        assertEquals("Essencial", ana.getPlano().getNome());
    }

    @Test
    void naoTrocaDePlanoComConsultaAgendadaPeloPlanoEnaoAlteraNadaPelaMetade() throws ClinicaException {
        Consulta c = clinica.agendar(ana, cardio, LocalDate.now().plusDays(3), true);

        assertThrows(ClinicaException.class, () -> clinica.atualizarDados(ana, ana, "Outro Nome", new Premium()));
        assertEquals("Ana", ana.getNome());
        assertEquals("Essencial", ana.getPlano().getNome());

        assertTrue(clinica.atualizarDados(ana, ana, "Outro Nome", new Essencial()));
        assertEquals("Outro Nome", ana.getNome());

        clinica.cancelar(ana, c);
        assertTrue(clinica.atualizarDados(ana, ana, "Outro Nome", new Premium()));
        assertEquals("Premium", ana.getPlano().getNome());
    }

    @Test
    void consultaParticularNaoImpedeTrocaDePlano() throws ClinicaException {
        clinica.agendar(ana, cardio, LocalDate.now().plusDays(3), false);
        assertTrue(clinica.atualizarDados(ana, ana, "Ana", new Premium()));
        assertEquals("Premium", ana.getPlano().getNome());
    }

    @Test
    void alterarSenhaTrocaOAcessoEAvisa() throws ClinicaException {
        clinica.alterarSenha(ana, ana, "1234", "nova-senha");
        assertSame(ana, clinica.loginPaciente("111.111.111-11", "nova-senha"));
        assertThrows(ClinicaException.class, () -> clinica.loginPaciente("11111111111", "1234"));
        assertEquals("Senha alterada", ana.getMensagens().get(0).getTitulo());
    }

    @Test
    void alterarSenhaExigeSenhaAtualCertaNovaValidaEDiferente() {
        assertThrows(ClinicaException.class, () -> clinica.alterarSenha(ana, ana, "errada", "nova-senha"));
        assertThrows(ClinicaException.class, () -> clinica.alterarSenha(ana, ana, null, "nova-senha"));
        assertThrows(ClinicaException.class, () -> clinica.alterarSenha(ana, ana, "1234", "123"));
        assertThrows(ClinicaException.class, () -> clinica.alterarSenha(ana, ana, "1234", null));
        assertThrows(ClinicaException.class, () -> clinica.alterarSenha(ana, ana, "1234", "1234"));
        assertTrue(ana.autenticar("1234"));
        assertTrue(ana.getMensagens().isEmpty());
    }
}
