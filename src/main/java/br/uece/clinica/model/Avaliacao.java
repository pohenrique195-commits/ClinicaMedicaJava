package br.uece.clinica.model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "avaliacao")
public class Avaliacao {

    @DatabaseField(id = true)
    private String consultaId;

    @DatabaseField
    private String texto;

    @DatabaseField
    private int nota;

    @DatabaseField
    private long criadaEm;

    // Sem anotação: não vai para a tabela
    private Consulta consulta;

    Avaliacao() {}

    public Avaliacao(Consulta consulta, String texto, int nota) {
        this.consulta = consulta;
        this.consultaId = consulta.getId();
        this.texto = texto;
        this.nota = nota;
        this.criadaEm = System.currentTimeMillis();
    }

    public void vincular(Consulta consulta) { this.consulta = consulta; }

    public Consulta getConsulta() { return consulta; }
    public String getConsultaId() { return consultaId; }
    public String getTexto() { return texto; }
    public int getNota() { return nota; }
    public long getCriadaEm() { return criadaEm; }
}