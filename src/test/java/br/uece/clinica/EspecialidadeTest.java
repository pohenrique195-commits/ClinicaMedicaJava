package br.uece.clinica;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.especialidades.*;
import br.uece.clinica.model.planos.*;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EspecialidadeTest {
    private Clinica clinica;
    private Medico cardio;
    private Medico neuro;
    private Medico pediatra;
    private Medico nutri;
    private LocalDate dia;
    private int seq;

    private static ArrayList<Planos> todosOsPlanos() { return new ArrayList<>(List.of(Planos.values())); }

    @BeforeEach
    void preparar() {
        clinica = new Clinica();
        cardio = new Medico("Dra. Helena", "CRM/CE 1", new Cardiologia(), todosOsPlanos(), 100);
        neuro = new Medico("Dr. Caio", "CRM/CE 2", new Neurologia(), todosOsPlanos(), 100);
        pediatra = new Medico("Dr. Marcos", "CRM/CE 3", new Pediatria(), todosOsPlanos(), 100);
        nutri = new Medico("Dra. Bianca", "CRM/CE 4", new Nutricao(), todosOsPlanos(), 100);
        for (Medico m : List.of(cardio, neuro, pediatra, nutri)) clinica.adicionarMedico(m);
        dia = LocalDate.now().plusDays(5);
        seq = 0;
    }

    private Paciente paciente(int idade, Plano plano) throws ClinicaException {
        String cpf = String.format("%011d", ++seq);
        return clinica.cadastrarPaciente("Paciente " + seq, LocalDate.now().minusYears(idade), cpf, "1234", plano);
    }

    @Test
    void nomesELimitesDiariosDeCadaEspecialidade() {
        assertEquals("Neurologia", new Neurologia().getNome());
        assertEquals("Nutrição", new Nutricao().getNome());
        assertEquals("Psicologia", new Psicologia().getNome());
        assertEquals("Psiquiatria", new Psiquiatria().getNome());
        assertEquals(1, new Neurologia().getLimiteDiario());
        assertEquals(2, new Pediatria().getLimiteDiario());
        for (Especialidade e : List.of(new Cardiologia(), new Nutricao(), new Psicologia(),
                new Psiquiatria(), new Dermatologia())) {
            assertEquals(3, e.getLimiteDiario(), e.getNome());
        }
    }

    @Test
    void neurologiaSoAceitaPlanoPremium() {
        Especialidade e = new Neurologia();
        assertTrue(e.aceitaPlano(Planos.PREMIUM));
        assertFalse(e.aceitaPlano(Planos.STANDARD));
        assertFalse(e.aceitaPlano(Planos.ESSENCIAL));
    }

    @Test
    void cardiologiaNaoAceitaApenasOPlanoStandard() {
        Especialidade e = new Cardiologia();
        assertFalse(e.aceitaPlano(Planos.STANDARD));
        assertTrue(e.aceitaPlano(Planos.ESSENCIAL));
        assertTrue(e.aceitaPlano(Planos.PREMIUM));
    }

    @Test
    void demaisEspecialidadesAceitamTodosOsPlanos() {
        for (Especialidade e : List.of(new Pediatria(), new Nutricao(), new Psicologia(),
                new Psiquiatria(), new Dermatologia())) {
            for (Planos p : Planos.values()) assertTrue(e.aceitaPlano(p), e.getNome() + " " + p);
        }
    }

    @Test
    void pediatriaAceitaAteDezoitoAnosInclusive() throws ClinicaException {
        Especialidade e = new Pediatria();
        assertTrue(e.aceitaPaciente(paciente(1, null)));
        assertTrue(e.aceitaPaciente(paciente(18, null)));
        Paciente de19 = paciente(19, null);
        assertFalse(e.aceitaPaciente(de19));
        assertTrue(e.motivoDeRecusa(de19).contains("18"));
        assertNull(e.motivoDeRecusa(paciente(10, null)));
    }

    @Test
    void outrasEspecialidadesNaoRestringemIdade() throws ClinicaException {
        Paciente idoso = paciente(80, null);
        for (Especialidade e : List.of(new Cardiologia(), new Neurologia(), new Nutricao(),
                new Psicologia(), new Psiquiatria(), new Dermatologia())) {
            assertTrue(e.aceitaPaciente(idoso), e.getNome());
        }
    }

    @Test
    void medicoDescartaPlanosQueASuaEspecialidadeNaoAtende() {
        assertEquals(List.of(Planos.PREMIUM), neuro.getPlanosAtendidos());
        assertEquals(List.of(Planos.ESSENCIAL, Planos.PREMIUM), cardio.getPlanosAtendidos());
        assertEquals(3, nutri.getPlanosAtendidos().size());
        assertTrue(neuro.atende(new Premium()));
        assertFalse(neuro.atende(new Essencial()));
        assertFalse(neuro.atende(new Standard()));
        assertFalse(cardio.atende(new Standard()));
        assertTrue(cardio.atende(new Essencial()));
    }

    @Test
    void cadastroDeMedicoRejeitaPlanoQueAEspecialidadeNaoAtende() throws ClinicaException {
        ClinicaException ex = assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico(
                "Dr. Novo", "CRM/CE 50", new Neurologia(), List.of(Planos.PREMIUM, Planos.ESSENCIAL), 100, "1234"));
        assertTrue(ex.getMessage().contains("Neurologia"));
        assertThrows(ClinicaException.class, () -> clinica.cadastrarMedico(
                "Dra. Nova", "CRM/CE 51", new Cardiologia(), List.of(Planos.STANDARD), 100, "1234"));
        Medico ok = clinica.cadastrarMedico("Dra. Certa", "CRM/CE 52", new Cardiologia(),
                List.of(Planos.ESSENCIAL, Planos.PREMIUM), 100, "1234");
        assertEquals(2, ok.getPlanosAtendidos().size());
        Medico particular = clinica.cadastrarMedico("Dr. Particular", "CRM/CE 53", new Neurologia(),
                List.of(), 100, "1234");
        assertTrue(particular.getPlanosAtendidos().isEmpty());
    }

    @Test
    void neurologistaAtendeUmaConsultaPorDia() throws ClinicaException {
        Paciente primeiro = paciente(30, null);
        Paciente segundo = paciente(31, null);
        Consulta k = clinica.agendar(primeiro, neuro, dia, false);
        assertEquals(0, clinica.vagasLivres(neuro, dia));
        assertThrows(AgendaLotadaException.class, () -> clinica.agendar(segundo, neuro, dia, false));

        assertEquals(1, clinica.entrarListaEspera(segundo, neuro, dia));
        clinica.cancelar(primeiro, k);
        assertEquals(StatusConsulta.AGENDADA, segundo.getConsultas().get(0).getEstado());
        assertEquals(1, clinica.vagasOcupadas(neuro, dia));
    }

    @Test
    void neurologiaEmPlanoStandardOuEssencialSoParticular() throws ClinicaException {
        Paciente standard = paciente(40, new Standard());
        Paciente essencial = paciente(41, new Essencial());
        for (Paciente p : List.of(standard, essencial)) {
            ClinicaException ex = assertThrows(ClinicaException.class, () -> clinica.agendar(p, neuro, dia, true));
            assertTrue(ex.getMessage().contains("não atende o plano"));
        }
        Consulta particular = clinica.agendar(standard, neuro, dia, false);
        assertFalse(particular.isUsaPlano());
        Consulta premium = clinica.agendar(paciente(42, new Premium()), neuro, dia.plusDays(1), true);
        assertTrue(premium.isUsaPlano());
    }

    @Test
    void cardiologiaNaoUsaPlanoStandardMasAtendeParticular() throws ClinicaException {
        Paciente standard = paciente(40, new Standard());
        assertThrows(ClinicaException.class, () -> clinica.agendar(standard, cardio, dia, true));
        assertNotNull(clinica.agendar(standard, cardio, dia, false));
        assertTrue(clinica.agendar(paciente(41, new Essencial()), cardio, dia, true).isUsaPlano());
    }

    @Test
    void pediatraNaoAtendeMaioresDeDezoitoAnos() throws ClinicaException {
        Paciente adulto = paciente(19, null);
        ClinicaException ex = assertThrows(ClinicaException.class, () -> clinica.agendar(adulto, pediatra, dia, false));
        assertFalse(ex instanceof AgendaLotadaException);
        assertTrue(ex.getMessage().contains("18"));
        assertTrue(adulto.getConsultas().isEmpty());

        assertNotNull(clinica.agendar(paciente(18, null), pediatra, dia, false));
        assertNotNull(clinica.agendar(paciente(5, null), pediatra, dia, false));
        assertThrows(ClinicaException.class, () -> clinica.entrarListaEspera(adulto, pediatra, dia));
    }

    @Test
    void buscaEscondeMedicosQueNaoAtendemOPaciente() throws ClinicaException {
        Paciente adulto = paciente(35, new Essencial());
        List<Medico> particular = clinica.buscarMedicos("", adulto, false);
        assertFalse(particular.contains(pediatra));
        assertTrue(particular.containsAll(List.of(cardio, neuro, nutri)));

        List<Medico> peloPlano = clinica.buscarMedicos("", adulto, true);
        assertEquals(List.of(cardio, nutri), peloPlano);

        Paciente crianca = paciente(9, new Standard());
        assertTrue(clinica.buscarMedicos("", crianca, false).contains(pediatra));
        assertEquals(List.of(pediatra, nutri), clinica.buscarMedicos("", crianca, true));
    }

    @Test
    void resumoDeAtendimentoMostraAsRegrasDaEspecialidade() {
        String n = neuro.resumoDeAtendimento();
        assertTrue(n.contains("Particular") && n.contains("Premium") && n.contains("1 consulta por dia"), n);
        assertFalse(n.contains("Essencial") || n.contains("Standard"), n);
        assertTrue(pediatra.resumoDeAtendimento().contains("18 anos"));
        assertFalse(cardio.resumoDeAtendimento().contains("Standard"));
        assertTrue(nutri.resumoDeAtendimento().contains("3 consultas por dia"));
    }
}
