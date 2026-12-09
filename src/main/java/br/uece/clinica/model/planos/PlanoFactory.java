package br.uece.clinica.model.planos;

public final class PlanoFactory {
    private PlanoFactory() {}

    public static String tipoDe(Plano p) {
        if (p instanceof Premium)   return "PREMIUM";
        if (p instanceof Essencial) return "ESSENCIAL";
        if (p instanceof Standard)  return "STANDARD";
        return "SEM_PLANO";
    }

    public static Plano criar(String tipo) {
        if (tipo == null) return new SemPlano();
        return switch (tipo) {
            case "PREMIUM"   -> new Premium();
            case "ESSENCIAL" -> new Essencial();
            case "STANDARD"  -> new Standard();
            default          -> new SemPlano();
        };
    }
}