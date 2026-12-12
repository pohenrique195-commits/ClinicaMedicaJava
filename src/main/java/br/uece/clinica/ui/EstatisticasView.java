package br.uece.clinica.ui;

import br.uece.clinica.model.Medico;
import br.uece.clinica.service.Clinica;
import br.uece.clinica.service.Estatisticas;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.util.Map;

/** Médico: estatísticas da clínica, calculadas a partir do banco. */
final class EstatisticasView {
    private EstatisticasView() {}

    static Node construir(Clinica clinica) {
        Estatisticas est = clinica.estatisticas();

        // GridPane com 4 colunas de 25%: garante cards de larguras iguais
        GridPane kpis = new GridPane();
        kpis.setHgap(16);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            kpis.getColumnConstraints().add(cc);
        }
        Medico melhor = est.maisBemAvaliado();
        Node[] cards = {
                kpi("Consultas realizadas", String.valueOf(est.consultasRealizadas()), UiStyles.TEXTO, 34),
                kpi("Média geral", est.totalAvaliacoes() == 0 ? "-" : "\u2605 " + Formato.nota(est.mediaGeral()),
                        UiStyles.ESTRELA, 34),
                kpi("Mais bem avaliado", melhor == null ? "-" : melhor.getNome(), UiStyles.TEXTO, 18),
                kpi("Especialidade mais procurada",
                        est.especialidadeMaisProcurada() == null ? "-" : est.especialidadeMaisProcurada(),
                        UiStyles.TEXTO, 18)};
        for (int i = 0; i < cards.length; i++) kpis.add(cards[i], i, 0);

        VBox grafico = UiStyles.card();
        grafico.setSpacing(12);
        grafico.setMinHeight(380);
        grafico.getChildren().add(UiStyles.titulo("Consultas realizadas por médico", 19));
        int maximo = est.realizadasPorMedico().values().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (Map.Entry<Medico, Integer> e : est.realizadasPorMedico().entrySet())
            grafico.getChildren().add(barra(e.getKey().getNome(), e.getValue(), Math.max(1, maximo)));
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
