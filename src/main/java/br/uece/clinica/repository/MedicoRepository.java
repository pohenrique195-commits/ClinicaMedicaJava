package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Medico;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MedicoRepository {

    private final Dao<Medico, String> dao;

    public MedicoRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Medico.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de médicos", e);
        }
    }

    public void salvar(Medico m) {
        try {
            dao.createOrUpdate(m);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar médico", e);
        }
    }

    public boolean existe(String crm) {
        try {
            return dao.idExists(Medico.normalizarCrm(crm));
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao verificar CRM", e);
        }
    }

    public Medico buscarPorCrm(String crm) {
        try {
            Medico m = dao.queryForId(Medico.normalizarCrm(crm));
            if (m != null) m.restaurar();
            return m;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar médico", e);
        }
    }

    public List<Medico> listarTodos() {
        try {
            List<Medico> lista = dao.queryForAll();
            lista.forEach(Medico::restaurar);
            return lista;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar médicos", e);
        }
    }

    public Map<String, Medico> mapaPorCrm() {
        Map<String, Medico> mapa = new LinkedHashMap<>();
        for (Medico m : listarTodos()) mapa.put(m.getCRM(), m);
        return mapa;
    }
}
