package br.uece.clinica.util;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

/** Formatação e leitura de valores no padrão brasileiro. */
public final class Formato {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    private Formato() {}

    public static String moeda(double v) {
        return "R$ " + String.format(BR, "%,.2f", v);
    }

    public static String data(LocalDate d) {
        return DATA.format(d);
    }

    /** Ex.: "dezembro/2026". */
    public static String mesAno(YearMonth m) {
        return m.getMonth().getDisplayName(TextStyle.FULL, BR) + "/" + m.getYear();
    }

    public static String diaMes(LocalDate d) {
        return DIA_MES.format(d);
    }

    /** Retorna null se o texto não for uma data válida (dd/MM/aaaa). */
    public static LocalDate lerData(String s) {
        try {
            return LocalDate.parse(s.trim(), DATA);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    /** Aceita "180", "180,50", "R$ 1.180,50". Retorna -1 se inválido. */
    public static double lerMoeda(String s) {
        try {
            String t = s.replace("R$", "").replace(" ", "").trim();
            if (t.contains(",")) t = t.replace(".", "").replace(",", ".");
            return Double.parseDouble(t);
        } catch (NumberFormatException | NullPointerException e) {
            return -1;
        }
    }

    public static String nota(double n) {
        return String.format(BR, "%.1f", n);
    }

    public static String estrelas(double nota) {
        int cheias = (int) Math.floor(nota + 0.25);
        cheias = Math.max(0, Math.min(5, cheias));
        return "★".repeat(cheias) + "☆".repeat(5 - cheias);
    }

    public static String semAcento(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(BR);
    }
}
