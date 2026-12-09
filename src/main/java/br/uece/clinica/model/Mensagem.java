package br.uece.clinica.model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@DatabaseTable(tableName = "mensagem")
public class Mensagem {

    @DatabaseField(id = true)
    private String id;

    @DatabaseField(index = true)
    private String pacienteCpf;

    @DatabaseField
    private String titulo;

    @DatabaseField
    private String texto;

    @DatabaseField(canBeNull = false)
    private String dataIso;

    @DatabaseField(canBeNull = false)
    private String horaIso;

    @DatabaseField
    private String remetenteCrm;

    @DatabaseField
    private boolean lida;

    private Medico remetente;

    Mensagem() {}

    public Mensagem(String titulo, String texto, Medico remetente) {
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo;
        this.texto = texto;
        this.remetente = remetente;
        this.remetenteCrm = (remetente == null) ? null : remetente.getCRM();
        this.dataIso = LocalDate.now().toString();
        this.horaIso = LocalTime.now().toString();
        this.lida = false;
    }

    public Mensagem(String titulo, String texto) { this(titulo, texto, null); }

    public void atribuirPaciente(String cpf) { this.pacienteCpf = cpf; }

    public void vincular(Medico remetente) { this.remetente = remetente; }

    public String getId() { return id; }
    public String getPacienteCpf() { return pacienteCpf; }
    public String getRemetenteCrm() { return remetenteCrm; }
    public String getTitulo() { return titulo; }
    public String getTexto() { return texto; }
    public LocalDate getData() { return LocalDate.parse(dataIso); }
    public LocalTime getHora() { return LocalTime.parse(horaIso); }
    public Medico getRemetente() { return remetente; }
    public boolean isLida() { return lida; }
    public void marcarComoLida() { this.lida = true; }
}