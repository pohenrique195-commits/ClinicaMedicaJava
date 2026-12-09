package br.uece.clinica.service;

import java.text.Normalizer;
import java.time.format.DateTimeFormatter;

final class ServiceUtil {
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ServiceUtil() {}

    static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
