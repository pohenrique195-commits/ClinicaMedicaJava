package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Paciente;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;
import java.util.List;

public class PacienteRepository {

    private final Dao<Paciente, String> dao;

    public PacienteRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Paciente.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de pacientes", e);
        }
    }

    public void salvar(Paciente p) {
        try {
            dao.createOrUpdate(p);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar paciente", e);
        }
    }

    public boolean existe(String cpf) {
        try {
            return dao.idExists(Paciente.normalizarCpf(cpf));
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao verificar CPF", e);
        }
    }

    public Paciente buscarPorCpf(String cpf) {
        try {
            return dao.queryForId(Paciente.normalizarCpf(cpf));
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar paciente", e);
        }
    }

    public List<Paciente> listarTodos() {
        try {
            return dao.queryForAll();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar pacientes", e);
        }
    }
}
