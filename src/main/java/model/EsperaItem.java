package model;

import java.time.LocalDate;

public class EsperaItem {
    public final Paciente paciente;
    public final Medico medico;
    public final LocalDate data;

    public EsperaItem(Paciente paciente, Medico medico, LocalDate data) {
        this.paciente = paciente;
        this.medico = medico;
        this.data = data;
    }
}
