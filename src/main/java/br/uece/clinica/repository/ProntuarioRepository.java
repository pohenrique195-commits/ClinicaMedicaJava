package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Prontuario;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;

public class ProntuarioRepository {

    private final Dao<Prontuario, String> dao;

    public ProntuarioRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Prontuario.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de prontuários", e);
        }
    }

    public void salvar(Prontuario p) {
        try {
            dao.createOrUpdate(p);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar prontuário", e);
        }
    }

    public Prontuario buscarPorConsulta(Consulta consulta) {
        try {
            Prontuario p = dao.queryBuilder().where()
                    .eq("consultaId", consulta.getId())
                    .queryForFirst();
            if (p != null) p.vincular(consulta);
            return p;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar prontuário", e);
        }
    }
}