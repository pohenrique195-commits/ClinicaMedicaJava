package br.uece.clinica.service;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.repository.Persistencia;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

public class MedicoService {
    private final List<Medico> medicos;
    private final Persistencia persistencia;

    public MedicoService(List<Medico> medicos, Persistencia persistencia) {
        this.medicos = medicos;
        this.persistencia = persistencia;
    }

    public void adicionarMedico(Medico medico) {
        medicos.add(medico);
        persistencia.salvar(medico);
    }

    public List<Medico> getMedicos() { return Collections.unmodifiableList(medicos); }

    public Medico cadastrarMedico(String nome, String crm, Especialidade especialidade,
                                  Collection<Planos> planosAtendidos, double valorBase,
                                  String senha) throws ClinicaException {
        if (nome == null || nome.isBlank()) throw new ClinicaException("Informe o nome completo.");
        String crmNormalizado = Medico.normalizarCrm(crm);
        if (!Medico.crmValido(crmNormalizado))
            throw new ClinicaException("Informe o CRM no formato CRM/CE 00000.");
        if (buscarMedicoPorCrm(crmNormalizado) != null)
            throw new ClinicaException("Já existe um médico cadastrado com este CRM.");
        if (especialidade == null) throw new ClinicaException("Escolha a especialidade.");
        if (planosAtendidos != null) {
            for (Planos p : planosAtendidos) {
                if (!especialidade.aceitaPlano(p))
                    throw new ClinicaException("A especialidade " + especialidade.getNome()
                            + " não atende o plano " + p.getNome() + ".");
            }
        }
        if (valorBase < 0) throw new ClinicaException("O valor-base da consulta não pode ser negativo.");
        if (senha == null || senha.length() < 4) throw new ClinicaException("A senha deve ter pelo menos 4 caracteres.");

        Medico m = new Medico(nome.trim(), crmNormalizado, especialidade,
                planosAtendidos == null ? new ArrayList<>() : new ArrayList<>(new LinkedHashSet<>(planosAtendidos)),
                valorBase, senha);
        adicionarMedico(m);
        return m;
    }

    public Medico loginMedico(String crm, String senha) throws ClinicaException {
        Medico m = buscarMedicoPorCrm(Medico.normalizarCrm(crm));
        if (m == null || !m.autenticar(senha)) throw new ClinicaException("CRM ou senha inválidos.");
        return m;
    }

    private Medico buscarMedicoPorCrm(String crm) {
        for (Medico m : medicos) if (m.getCRM().equals(crm)) return m;
        return null;
    }

    public List<Medico> buscarMedicos(String termo, Paciente paciente, boolean usarPlano) {
        String t = ServiceUtil.normalizar(termo);
        List<Medico> resultado = new ArrayList<>();
        for (Medico m : medicos) {
            boolean bate = t.isEmpty() || ServiceUtil.normalizar(m.getNome()).contains(t)
                    || ServiceUtil.normalizar(m.getEspecialidade().getNome()).contains(t);
            boolean planoOk = !(usarPlano && paciente.getPlano().temCobertura()) || m.atende(paciente.getPlano());
            boolean pacienteOk = m.getEspecialidade().aceitaPaciente(paciente);
            if (bate && planoOk && pacienteOk) resultado.add(m);
        }
        return resultado;
    }
}
