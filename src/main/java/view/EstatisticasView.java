package view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import util.UiStyles;

/** Médico: estatísticas (valores de exemplo). */
final class EstatisticasView {
    private EstatisticasView() {}

    static Node construir() {
        // GridPane com 4 colunas de 25%: garante cards de larguras iguais
        GridPane kpis = new GridPane();
        kpis.setHgap(16);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            kpis.getColumnConstraints().add(cc);
        }
        Node[] cards = {
                kpi("Consultas realizadas", "128", UiStyles.TEXTO, 34),
                kpi("Média geral", "★ 4,5", UiStyles.ESTRELA, 34),
                kpi("Mais bem avaliado", "Dr. Marcos Lima", UiStyles.TEXTO, 18),
                kpi("Especialidade mais procurada", "Cardiologia", UiStyles.TEXTO, 18)};
        for (int i = 0; i < cards.length; i++) kpis.add(cards[i], i, 0);

        VBox grafico = UiStyles.card();
        grafico.setSpacing(12);
        grafico.setMinHeight(380);
        grafico.getChildren().add(UiStyles.titulo("Consultas realizadas por médico", 19));
        String[] nomes = {"Dra. Helena Prado", "Dr. Marcos Lima", "Dra. Rita Campos", "Dr. Caio Mendes"};
        int[] valores = {46, 37, 23, 22};
        for (int i = 0; i < nomes.length; i++) grafico.getChildren().add(barra(nomes[i], valores[i], 46));

        return new VBox(16, kpis, grafico);
    }

    private static Node kpi(String rotulo, String valor, String cor, int tamanho) {
        Label r = UiStyles.quebra(UiStyles.muted(rotulo));
        Label v = new Label(valor);
        v.setWrapText(true);
        v.setStyle("-fx-text-fill: " + cor + "; -fx-font-weight: bold; -fx-font-size: " + tamanho + "px;");
        VBox c = UiStyles.card();
        c.setSpacing(2);
        c.getChildren().addAll(r, v);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setMaxHeight(Double.MAX_VALUE);
        GridPane.setFillHeight(c, true);
        return c;
    }

    /** Barra horizontal feita com Region arredondada; largura proporcional ao valor. */
    private static Node barra(String nome, int valor, int maximo) {
        Label n = UiStyles.texto(nome);
        n.setMinWidth(200);
        n.setPrefWidth(200);

        Region fatia = new Region();
        fatia.setPrefHeight(30);
        fatia.setStyle("-fx-background-color: " + UiStyles.PRIMARIA + "; -fx-background-radius: 5;");
        Label num = new Label(String.valueOf(valor));
        num.setStyle("-fx-text-fill: " + UiStyles.TEXTO + "; -fx-font-weight: bold; -fx-font-size: 16px;");

        Pane area = new Pane(fatia, num);
        area.setMinHeight(30);
        area.setPrefHeight(30);
        fatia.prefWidthProperty().bind(area.widthProperty().multiply(0.84 * valor / maximo));
        num.layoutXProperty().bind(fatia.prefWidthProperty().add(16));
        num.setLayoutY(3);
        HBox.setHgrow(area, Priority.ALWAYS);

        HBox linha = new HBox(n, area);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }
}
