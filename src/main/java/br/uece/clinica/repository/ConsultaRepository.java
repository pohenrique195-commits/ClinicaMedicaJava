package br.uece.clinica.repository;

import br.uece.clinica.exception.RepositoryException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ConsultaRepository {

    private final Dao<Consulta, String> dao;

    public ConsultaRepository() {
        try {
            dao = DaoManager.createDao(Banco.getConnection(), Consulta.class);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao abrir o repositório de consultas", e);
        }
    }

    public void salvar(Consulta c) {
        try {
            dao.createOrUpdate(c);
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao salvar consulta", e);
        }
    }

    public List<Consulta> listarPorPaciente(Paciente paciente, Map<String, Medico> medicosPorId) {
        try {
            List<Consulta> lista = dao.queryForEq("pacienteCpf", paciente.getCpf());
            for (Consulta c : lista) {
                Medico m = medicosPorId.get(c.getMedicoId());
                if (m == null) {
                    throw new RepositoryException(
                            "Consulta " + c.getId() + " aponta para médico inexistente: " + c.getMedicoId(), null);
                }
                c.vincular(m, paciente);
            }
            return lista;
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao listar consultas do paciente", e);
        }
    }

    public long contarOcupadas(String medicoId, java.time.LocalDate data) {
        try {
            return dao.queryBuilder().where()
                    .eq("medicoId", medicoId).and()
                    .eq("dataIso", data.toString()).and()
                    .ne("estado", StatusConsulta.CANCELADA)
                    .countOf();
        } catch (SQLException e) {
            throw new RepositoryException("Erro ao contar vagas", e);
        }
    }
}