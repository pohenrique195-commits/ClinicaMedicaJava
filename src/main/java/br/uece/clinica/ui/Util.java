package br.uece.clinica.ui;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Pequenos helpers de formatação e de criação de componentes. */
final class Util {
    private Util() {}

    static final Locale PT_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static String dinheiro(double v) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(v).replace('\u00a0', ' ');
    }

    static String data(LocalDate d) { return d.format(DATA); }

    static String estrelas(int n) { return "★".repeat(n) + "☆".repeat(5 - n); }

    static String media(double m) { return String.format(PT_BR, "%.1f", m); }

    static String vazioComoTraco(String s) { return (s == null || s.isBlank()) ? "—" : s; }

    static Label label(String texto, String... classes) {
        Label l = new Label(texto);
        l.getStyleClass().addAll(classes);
        l.setWrapText(true);
        return l;
    }

    static Button botao(String texto, String classe) {
        Button b = new Button(texto);
        b.getStyleClass().add(classe);
        return b;
    }

    static VBox card(Node... filhos) {
        VBox c = new VBox(8, filhos);
        c.getStyleClass().add("card");
        return c;
    }

    static void erro(String mensagem) {
        Alert a = new Alert(Alert.AlertType.ERROR, mensagem, ButtonType.OK);
        a.setTitle("Atenção");
        a.setHeaderText(null);
        a.showAndWait();
    }

    static void info(String titulo, String mensagem) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static boolean confirmar(String mensagem) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmação");
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Força o formato dd/MM/aaaa no seletor de datas, independente do idioma do sistema. */
    static void configurarData(DatePicker dp) {
        dp.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate d) { return d == null ? "" : DATA.format(d); }
            @Override public LocalDate fromString(String s) {
                try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s.trim(), DATA); }
                catch (DateTimeParseException e) { return null; }
            }
        });
    }

    /** Diálogos abrem em outra cena: aplica a folha de estilo da aplicação neles também. */
    static void estilizar(Dialog<?> dialogo) {
        dialogo.getDialogPane().getStylesheets().add(Util.class.getResource("/style.css").toExternalForm());
    }
}
