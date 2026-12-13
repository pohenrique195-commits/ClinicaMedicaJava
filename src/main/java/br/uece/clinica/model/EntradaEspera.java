package br.uece.clinica.model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.time.LocalDate;

/** Uma pessoa na lista de espera de um médico em uma data. A ordem da fila é a ordem do id (gerado em sequência). */
@DatabaseTable(tableName = "lista_espera")
public class EntradaEspera {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false, index = true, uniqueCombo = true)
    private String medicoCrm;

    @DatabaseField(canBeNull = false, uniqueCombo = true)
    private String dataIso;

    @DatabaseField(canBeNull = false, index = true, uniqueCombo = true)
    private String pacienteCpf;

    @DatabaseField(canBeNull = false)
    private String inscritoEmIso;

    EntradaEspera() {}

    public EntradaEspera(Medico medico, LocalDate data, Paciente paciente, LocalDate inscritoEm) {
        this.medicoCrm = medico.getCRM();
        this.dataIso = data.toString();
        this.pacienteCpf = paciente.getCpf();
        this.inscritoEmIso = inscritoEm.toString();
    }

    public String getMedicoCrm() { return medicoCrm; }
    public LocalDate getData() { return LocalDate.parse(dataIso); }
    public String getPacienteCpf() { return pacienteCpf; }
    public LocalDate getInscritoEm() { return LocalDate.parse(inscritoEmIso); }
}