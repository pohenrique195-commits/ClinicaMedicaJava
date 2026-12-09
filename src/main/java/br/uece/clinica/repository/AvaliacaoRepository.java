package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Consulta;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;

public class AvaliacaoRepository {

    private final Dao<Avaliacao, String> dao;

    public AvaliacaoRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Avaliacao.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de avaliações", e);
        }
    }

    public void salvar(Avaliacao a) {
        try {
            dao.createOrUpdate(a);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar avaliação", e);
        }
    }

    public Avaliacao buscarPorConsulta(Consulta consulta) {
        try {
            Avaliacao a = dao.queryForId(consulta.getId());
            if (a != null) a.vincular(consulta);
            return a;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar avaliação", e);
        }
    }
}