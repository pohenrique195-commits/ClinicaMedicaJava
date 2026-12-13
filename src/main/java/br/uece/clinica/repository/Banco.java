package br.uece.clinica.repository;

import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.jdbc.db.SqliteDatabaseType;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import br.uece.clinica.model.*;
import br.uece.clinica.exception.RepositoryException;

import java.sql.SQLException;

public final class Banco {

    private static final String URL_PADRAO = "jdbc:sqlite:clinica.db?foreign_keys=on";

    private static String url = URL_PADRAO;

    private static ConnectionSource conexao;

    private Banco() {}

    public static synchronized ConnectionSource getConnection() {
        if (conexao == null) {
            try {
                conexao = new JdbcConnectionSource(url, new SqliteDatabaseType());
                criarTabelas();
            } catch (SQLException e) {
                conexao = null;
                throw new RepositoryException("Não foi possível abrir o banco de dados", e);
            }
        }
        return conexao;
    }

    /** Troca o banco usado (ex.: um arquivo temporário nos testes). Fecha a conexão atual. */
    public static synchronized void usarUrl(String novaUrl) {
        fechar();
        url = (novaUrl == null) ? URL_PADRAO : novaUrl;
    }

    private static void criarTabelas() throws SQLException {
        TableUtils.createTableIfNotExists(conexao, Medico.class);
        TableUtils.createTableIfNotExists(conexao, Paciente.class);
        TableUtils.createTableIfNotExists(conexao, Consulta.class);
        TableUtils.createTableIfNotExists(conexao, Prontuario.class);
        TableUtils.createTableIfNotExists(conexao, Mensagem.class);
        TableUtils.createTableIfNotExists(conexao, Conta.class);
        TableUtils.createTableIfNotExists(conexao, Avaliacao.class);
        TableUtils.createTableIfNotExists(conexao, EntradaEspera.class);
    }

    public static boolean estaVazio() {
        try {
            var dao = com.j256.ormlite.dao.DaoManager.createDao(getConnection(), Medico.class);
            return dao.countOf() == 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao verificar o banco", e);
        }
    }

    public static synchronized void fechar() {
        if (conexao != null) {
            try {
                conexao.close();
            } catch (Exception e) {
                throw new RepositoryException("Erro ao fechar o banco", e);
            } finally {
                conexao = null;
            }
        }
    }
}