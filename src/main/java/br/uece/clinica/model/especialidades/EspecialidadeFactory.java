package br.uece.clinica.model.especialidades;

public final class EspecialidadeFactory {
    private EspecialidadeFactory() {}

    public static String tipoDe(Especialidade e) {
        if (e instanceof Cardiologia)  return "CARDIOLOGIA";
        if (e instanceof Dermatologia) return "DERMATOLOGIA";
        if (e instanceof Neurologia)   return "NEUROLOGIA";
        if (e instanceof Nutricao)     return "NUTRICAO";
        if (e instanceof Pediatria)    return "PEDIATRIA";
        if (e instanceof Psicologia)   return "PSICOLOGIA";
        if (e instanceof Psiquiatria)  return "PSIQUIATRIA";
        throw new IllegalArgumentException("Especialidade desconhecida: " + e.getClass().getName());
    }

    public static Especialidade criar(String tipo) {
        return switch (tipo) {
            case "CARDIOLOGIA"  -> new Cardiologia();
            case "DERMATOLOGIA" -> new Dermatologia();
            case "NEUROLOGIA"   -> new Neurologia();
            case "NUTRICAO"     -> new Nutricao();
            case "PEDIATRIA"    -> new Pediatria();
            case "PSICOLOGIA"   -> new Psicologia();
            case "PSIQUIATRIA"  -> new Psiquiatria();
            default -> throw new IllegalArgumentException("Especialidade desconhecida: " + tipo);
        };
    }
}