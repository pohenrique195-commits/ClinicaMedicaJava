package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Medico;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class MensagemRepository {

    private final Dao<Mensagem, String> dao;

    public MensagemRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Mensagem.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de mensagens", e);
        }
    }

    public void salvar(Mensagem m) {
        try {
            dao.createOrUpdate(m);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar mensagem", e);
        }
    }

    public void salvarTodas(List<Mensagem> mensagens) {
        for (Mensagem m : mensagens) salvar(m);
    }

    public List<Mensagem> listarPorPaciente(String cpf, Map<String, Medico> medicosPorCrm) {
        try {
            List<Mensagem> lista = dao.queryBuilder()
                    .orderBy("dataIso", true)
                    .orderBy("horaIso", true)
                    .where().eq("pacienteCpf", cpf)
                    .query();
            for (Mensagem m : lista) {
                if (m.getRemetenteCrm() != null) m.vincular(medicosPorCrm.get(m.getRemetenteCrm()));
            }
            return lista;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar mensagens", e);
        }
    }
}
