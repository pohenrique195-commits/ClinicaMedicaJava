package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.*;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.*;
import br.uece.clinica.model.planos.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Dados de demonstração (equivalentes aos exemplos do roteiro). Login demo: CPF 111.111.111-11 / senha 1234. */
public final class DadosExemplo {
    private DadosExemplo() {}

    public static Clinica criar() {
        Clinica clinica = new Clinica();
        try {
            Medico helena = new Medico("Dra. Helena Prado", "CRM/CE 10001", new Cardiologia(),
                    planos(Planos.ESSENCIAL, Planos.PREMIUM), 150.0);
            Medico marcos = new Medico("Dr. Marcos Lima", "CRM/CE 10002", new Pediatria(),
                    planos(Planos.STANDARD, Planos.ESSENCIAL, Planos.PREMIUM), 180.0);
            Medico rita = new Medico("Dra. Rita Campos", "CRM/CE 10003", new Dermatologia(),
                    planos(Planos.PREMIUM), 200.0);
            clinica.adicionarMedico(helena);
            clinica.adicionarMedico(marcos);
            clinica.adicionarMedico(rita);

            // Ana: o paciente de demonstração (plano Essencial)
            Paciente ana = clinica.cadastrarPaciente("Ana Souza", LocalDate.of(1992, 3, 14),
                    "111.111.111-11", "1234", new Essencial());

            // Consulta particular realizada, avaliável e com conta PENDENTE (R$ 180,00)
            realizada(clinica, ana, marcos, LocalDate.of(2026, 11, 10), false,
                    "febre e tosse", "virose leve", "repouso e hidratação", "paracetamol", "nenhum", "");
            // Consulta pelo plano, já avaliada
            Consulta c2 = realizada(clinica, ana, helena, LocalDate.of(2026, 9, 10), true,
                    "dor de cabeça e tontura", "hipertensão leve",
                    "reduzir sal, atividade física e retorno em 30 dias", "losartana (uso contínuo)", "ECG",
                    "paciente orientada a medir a pressão em casa");
            clinica.avaliar(ana, c2, 5, "Atenciosa e explicou tudo com clareza.");

            // Outros pacientes só para popular as médias de avaliação
            avaliacaoDeOutro(clinica, helena, "Paulo Reis", "222.222.222-22", 4, "Muito atenciosa, mas a espera foi longa.");
            avaliacaoDeOutro(clinica, marcos, "Lia Nunes", "333.333.333-33", 5, "Ótimo com crianças, muito paciente.");
            avaliacaoDeOutro(clinica, rita, "Carla Dias", "444.444.444-44", 4, "Consulta rápida e objetiva.");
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
        c.realizar(sint, diag, trat, med, ex, obs);
        return c;
    }

    private static void avaliacaoDeOutro(Clinica clinica, Medico m, String nome, String cpf, int nota, String texto)
            throws ClinicaException {
        Paciente p = clinica.cadastrarPaciente(nome, LocalDate.of(1985, 1, 1), cpf, "1234", new Standard());
        Consulta c = realizada(clinica, p, m, LocalDate.of(2026, 10, 1), true, "-", "-", "-", "-", "-", "");
        clinica.avaliar(p, c, nota, texto);
    }
}
