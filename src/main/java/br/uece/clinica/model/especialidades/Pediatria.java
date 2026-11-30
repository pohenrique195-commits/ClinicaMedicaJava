package br.uece.clinica.model.especialidades;

public class Pediatria extends Especialidade {
    public Pediatria() { super("Pediatria"); }

    @Override
    public int getLimiteDiario() { return 2; }
}
