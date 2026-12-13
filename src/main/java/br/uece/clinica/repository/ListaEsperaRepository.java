package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.EntradaEspera;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.stmt.DeleteBuilder;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ListaEsperaRepository {
    private final Dao<EntradaEspera, Integer> dao;

    public ListaEsperaRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), EntradaEspera.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório da lista de espera", e);
        }
    }

    public void salvar(EntradaEspera entrada) {
        try {
            dao.create(entrada);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar na lista de espera", e);
        }
    }

    public void remover(String medicoCrm, LocalDate data, String pacienteCpf) {
        try {
            DeleteBuilder<EntradaEspera, Integer> apagar = dao.deleteBuilder();
            apagar.where().eq("medicoCrm", medicoCrm).and().eq("dataIso", data.toString())
                    .and().eq("pacienteCpf", pacienteCpf);
            apagar.delete();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao remover da lista de espera", e);
        }
    }

    /** Todas as entradas, na ordem em que entraram na fila. */
    public List<EntradaEspera> listarTodas() {
        try {
            return dao.queryBuilder().orderBy("id", true).query();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar a lista de espera", e);
        }
    }
}