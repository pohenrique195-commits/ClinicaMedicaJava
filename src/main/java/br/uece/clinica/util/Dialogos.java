package br.uece.clinica.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Region;

import java.util.List;
import java.util.Optional;

/** Diálogos nativos do JavaFX com estilo consistente. */
public final class Dialogos {
    private Dialogos() {}

    private static Alert alerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo, msg, ButtonType.OK);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.getDialogPane().setStyle("-fx-background-color: #FFFFFF; -fx-font-size: 14px;");
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return a;
    }

    public static void info(String titulo, String msg) {
        alerta(Alert.AlertType.INFORMATION, titulo, msg).showAndWait();
    }

    public static void erro(String msg) {
        alerta(Alert.AlertType.WARNING, "Atenção", msg).showAndWait();
    }

    public static boolean confirmar(String msg) {
        Alert a = alerta(Alert.AlertType.CONFIRMATION, "Confirmação", msg);
        a.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    /** Pede uma nota de 1 a 5; vazio se cancelado. */
    public static Optional<Integer> pedirNota(String medico) {
        ChoiceDialog<Integer> d = new ChoiceDialog<>(5, List.of(5, 4, 3, 2, 1));
        d.setTitle("Avaliar consulta");
        d.setHeaderText("Qual nota (1 a 5 estrelas) para " + medico + "?");
        d.setContentText("Nota:");
        return d.showAndWait();
    }

    public static Optional<String> pedirComentario() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Avaliar consulta");
        d.setHeaderText("Deixe um comentário (opcional).");
        d.setContentText("Comentário:");
        return d.showAndWait();
    }
}
