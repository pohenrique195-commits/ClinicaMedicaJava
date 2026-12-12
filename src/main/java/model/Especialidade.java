package model;

/** Especialidades médicas e seus limites diários de consultas. */
public enum Especialidade {
    CARDIOLOGIA("Cardiologia", 3),
    PEDIATRIA("Pediatria", 4),
    DERMATOLOGIA("Dermatologia", 5),
    CLINICA_GERAL("Clínica geral", 6);

    public final String nome;
    public final int limiteDiario;

    Especialidade(String nome, int limiteDiario) {
        this.nome = nome;
        this.limiteDiario = limiteDiario;
    }

    @Override
    public String toString() { return nome; }
}
