package br.uece.clinica.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import br.uece.clinica.util.Marca;
import br.uece.clinica.util.UiStyles;

import java.util.List;

/** Estrutura padrão das telas logadas: sidebar fixa de 220px + área central com cabeçalho. */
final class Shell {
    private Shell() {}

    static Parent criar(List<String> rotulos, int ativo, List<Runnable> acoes, Runnable sair,
                        String titulo, String usuario, Node corpo) {
        VBox lateral = new VBox(6);
        lateral.setPadding(new Insets(24, 16, 20, 16));
        lateral.setMinWidth(220);
        lateral.setPrefWidth(220);
        lateral.setMaxWidth(220);
        lateral.setStyle("-fx-background-color: " + UiStyles.PETROLEO + ";");
        Label marca = new Label(Marca.NOME);
        marca.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18px;");
        marca.setPadding(new Insets(0, 0, 20, 14));
        lateral.getChildren().add(marca);
        for (int i = 0; i < rotulos.size(); i++) {
            Button b = UiStyles.itemMenu(rotulos.get(i), i == ativo);
            Runnable r = acoes.get(i);
            b.setOnAction(e -> r.run());
            lateral.getChildren().add(b);
        }
        Region mola = new Region();
        VBox.setVgrow(mola, Priority.ALWAYS);
        Button btnSair = UiStyles.itemMenu("Sair", false);
        btnSair.setOnAction(e -> sair.run());
        lateral.getChildren().addAll(mola, btnSair);

        Label t = UiStyles.titulo(titulo, 26);
        Label u = UiStyles.muted(usuario);
        HBox cab = new HBox(t, UiStyles.espacador(), u);
        cab.setAlignment(Pos.CENTER_LEFT);

        VBox centro = new VBox(18, cab, corpo);
        centro.setPadding(new Insets(28));
        centro.setStyle("-fx-background-color: " + UiStyles.FUNDO + ";");

        ScrollPane sc = new ScrollPane(centro);
        sc.setFitToWidth(true);
        sc.setStyle("-fx-background-color: transparent; -fx-background: " + UiStyles.FUNDO + "; -fx-border-color: transparent; -fx-padding: 0;");

        BorderPane bp = new BorderPane();
        bp.setLeft(lateral);
        bp.setCenter(sc);
        UiStyles.raiz(bp);
        return bp;
    }
}
