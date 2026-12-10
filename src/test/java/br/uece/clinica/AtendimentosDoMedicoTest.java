package br.uece.clinica;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.especialidades.Dermatologia;
import br.uece.clinica.model.planos.SemPlano;
import br.uece.clinica.service.Clinica;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AtendimentosDoMedicoTest {

    @Test
    void abaPacientesMostraSoOQueOMedicoAtendeEoAtendimentoMostraTudo() throws ClinicaException {
        Clinica clinica = new Clinica();
        Medico helena = new Medico("Dra. Helena", "CRM/CE 30001", new Cardiologia(), new ArrayList<Planos>(), 100);
        Medico rita = new Medico("Dra. Rita", "CRM/CE 30002", new Dermatologia(), new ArrayList<Planos>(), 100);
        clinica.adicionarMedico(helena);
        clinica.adicionarMedico(rita);
        Paciente ana = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "111.222.333-44", "1234",
                new SemPlano());

        LocalDate amanha = LocalDate.now().plusDays(1);
        Consulta comHelena = clinica.agendar(ana, helena, amanha, false);
        Consulta comRita = clinica.agendar(ana, rita, amanha, false);
        clinica.realizarConsulta(helena, comHelena, "dor", "ok", "", "", "", "");
        clinica.realizarConsulta(rita, comRita, "pele", "ok", "", "", "", "");

        List<Prontuario> daHelena = clinica.atendimentosDoMedico(helena, ana);
        assertEquals(1, daHelena.size());
        assertEquals("CRM/CE 30001", daHelena.get(0).getMedico().getCRM());
        assertEquals(2, clinica.historicoDoPaciente(helena, ana).size());
    }

    @Test
    void medicoSemVinculoComOPacienteNaoVeNada() throws ClinicaException {
        Clinica clinica = new Clinica();
        Medico helena = new Medico("Dra. Helena", "CRM/CE 30001", new Cardiologia(), new ArrayList<Planos>(), 100);
        clinica.adicionarMedico(helena);
        Paciente ana = clinica.cadastrarPaciente("Ana", LocalDate.of(1990, 1, 1), "111.222.333-44", "1234",
                new SemPlano());
        assertThrows(ClinicaException.class, () -> clinica.atendimentosDoMedico(helena, ana));
    }
}
