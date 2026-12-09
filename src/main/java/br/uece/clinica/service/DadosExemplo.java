package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.*;
import br.uece.clinica.model.planos.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DadosExemplo {
    private DadosExemplo() {}

    public static Clinica criar() {
        Clinica clinica = new Clinica();
        try {
            Medico helena = new Medico("Dra. Helena Prado", "CRM/CE 10001", new Cardiologia(),
                    planos(Planos.ESSENCIAL, Planos.PREMIUM), 150.0, "1234");
            Medico marcos = new Medico("Dr. Marcos Lima", "CRM/CE 10002", new Pediatria(),
                    planos(Planos.STANDARD, Planos.ESSENCIAL, Planos.PREMIUM), 180.0, "1234");
            Medico rita = new Medico("Dra. Rita Campos", "CRM/CE 10003", new Dermatologia(),
                    planos(Planos.PREMIUM), 200.0, "1234");
            Medico caio = new Medico("Dr. Caio Mendes", "CRM/CE 10004", new Neurologia(),
                    planos(Planos.PREMIUM), 180.0, "1234");
            Medico bianca = new Medico("Dra. Bianca Rocha", "CRM/CE 10005", new Nutricao(),
                    planos(Planos.STANDARD, Planos.ESSENCIAL, Planos.PREMIUM), 120.0, "1234");
            Medico andre = new Medico("Dr. André Souza", "CRM/CE 10006", new Psicologia(),
                    planos(Planos.STANDARD, Planos.ESSENCIAL, Planos.PREMIUM), 150.0, "1234");
            Medico marta = new Medico("Dra. Marta Alves", "CRM/CE 10007", new Psiquiatria(),
                    planos(Planos.STANDARD, Planos.ESSENCIAL, Planos.PREMIUM), 250.0, "1234");
            for (Medico m : List.of(helena, marcos, rita, caio, bianca, andre, marta)) clinica.adicionarMedico(m);

            Paciente ana = clinica.cadastrarPaciente("Ana Souza", LocalDate.of(1992, 3, 14),
                    "111.111.111-11", "1234", new Essencial());

            realizada(clinica, ana, caio, LocalDate.of(2026, 11, 10), false,
                    "dor de cabeça frequente", "enxaqueca leve", "evitar gatilhos e manter boa hidratação",
                    "dipirona", "nenhum", "");
            Consulta c2 = realizada(clinica, ana, helena, LocalDate.of(2026, 9, 10), true,
                    "dor de cabeça e tontura", "hipertensão leve",
                    "reduzir sal, atividade física e retorno em 30 dias", "losartana (uso contínuo)", "ECG",
                    "paciente orientada a medir a pressão em casa");
            clinica.avaliar(ana, c2, 5, "Atenciosa e explicou tudo com clareza.");

            Paciente paulo = avaliacaoDeOutro(clinica, helena, "Paulo Reis", "222.222.222-22",
                    LocalDate.of(1985, 1, 1), 4, "Muito atenciosa, mas a espera foi longa.");
            avaliacaoDeOutro(clinica, marcos, "Davi Lima", "333.333.333-33",
                    LocalDate.now().minusYears(8), 5, "Ótimo com crianças, muito paciente.");
            Paciente carla = avaliacaoDeOutro(clinica, rita, "Carla Dias", "444.444.444-44",
                    LocalDate.of(1985, 1, 1), 4, "Consulta rápida e objetiva.");
            Paciente lia = avaliacaoDeOutro(clinica, bianca, "Lia Nunes", "555.555.555-55",
                    LocalDate.of(1985, 1, 1), 5, "Plano alimentar claro e fácil de seguir.");

            LocalDate hoje = LocalDate.now();
            clinica.agendar(ana, helena, hoje, true);
            clinica.agendar(paulo, helena, hoje, false);
            Consulta daLia = clinica.agendar(lia, helena, hoje, false);
            clinica.realizarConsulta(helena, daLia, "palpitações ocasionais", "check-up sem alterações",
                    "manter acompanhamento", "nenhum", "hemograma", "");
            clinica.entrarListaEspera(carla, helena, hoje);
        } catch (ClinicaException e) {
            throw new IllegalStateException("Falha ao montar os dados de exemplo: " + e.getMessage(), e);
        }
        return clinica;
    }

    private static ArrayList<Planos> planos(Planos... ps) { return new ArrayList<>(List.of(ps)); }

    private static Consulta realizada(Clinica clinica, Paciente p, Medico m, LocalDate data, boolean plano,
                                      String sint, String diag, String trat, String med, String ex, String obs)
            throws ClinicaException {
        Consulta c = new Consulta(data, m, p, plano);
        clinica.registrarHistorica(c);
        clinica.realizarConsulta(m, c, sint, diag, trat, med, ex, obs);
        return c;
    }

    private static Paciente avaliacaoDeOutro(Clinica clinica, Medico m, String nome, String cpf,
                                             LocalDate nascimento, int nota, String texto) throws ClinicaException {
        Paciente p = clinica.cadastrarPaciente(nome, nascimento, cpf, "1234", new Standard());
        Consulta c = realizada(clinica, p, m, LocalDate.of(2026, 10, 1), false, "-", "-", "-", "-", "-", "");
        clinica.avaliar(p, c, nota, texto);
        return p;
    }
}
