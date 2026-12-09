package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Conta;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;

public class ContaRepository {

    private final Dao<Conta, String> dao;

    public ContaRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Conta.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de contas", e);
        }
    }

    public void salvar(Conta c) {
        try {
            dao.createOrUpdate(c);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar conta", e);
        }
    }

    public Conta buscarPorConsulta(Consulta consulta) {
        try {
            Conta c = dao.queryBuilder().where()
                    .eq("consultaId", consulta.getId())
                    .queryForFirst();
            if (c != null) c.vincular(consulta.getPaciente(), consulta);
            return c;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao buscar conta", e);
        }
    }
}