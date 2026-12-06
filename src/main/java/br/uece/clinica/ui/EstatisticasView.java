package br.uece.clinica.ui;

import br.uece.clinica.model.Medico;
import br.uece.clinica.service.Estatisticas;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Map;

class EstatisticasView extends VBox {
    private static final double LARGURA_MAXIMA_BARRA = 340;

    EstatisticasView(PainelMedicoView painel) {
        super(14);
        Estatisticas e = painel.clinica().estatisticas();

        getChildren().addAll(Util.label("Estatísticas", "titulo"),
                Util.label("Números de toda a clínica.", "subtitulo"));

        FlowPane indicadores = new FlowPane(14, 14);
        indicadores.getChildren().addAll(
                indicador("Consultas realizadas", String.valueOf(e.consultasRealizadas()), null),
                indicador("Média geral de avaliações",
                        e.totalAvaliacoes() == 0 ? "—" : "★ " + Util.media(e.mediaGeral()),
                        e.totalAvaliacoes() + (e.totalAvaliacoes() == 1 ? " avaliação" : " avaliações")),
                indicador("Médico mais bem avaliado",
                        e.maisBemAvaliado() == null ? "—" : e.maisBemAvaliado().getNome(),
                        e.maisBemAvaliado() == null ? null : "★ " + Util.media(e.maisBemAvaliado().getMediaAvaliacoes())),
                indicador("Especialidade mais procurada",
                        e.especialidadeMaisProcurada() == null ? "—" : e.especialidadeMaisProcurada(), null));
        getChildren().add(indicadores);

        VBox porMedico = Util.card(Util.label("Consultas realizadas por médico", "secao"));
        int maior = 1;
        for (int v : e.realizadasPorMedico().values()) maior = Math.max(maior, v);
        for (Map.Entry<Medico, Integer> entrada : e.realizadasPorMedico().entrySet()) {
            Label nome = Util.label(entrada.getKey().getNome(), "");
            nome.setMinWidth(190);
            Region barra = new Region();
            barra.getStyleClass().add("barra");
            barra.setPrefHeight(16);
            barra.setMinHeight(16);
            double largura = LARGURA_MAXIMA_BARRA * entrada.getValue() / maior;
            barra.setPrefWidth(entrada.getValue() == 0 ? 0 : Math.max(4, largura));
            barra.setMaxWidth(barra.getPrefWidth());
            HBox linha = new HBox(12, nome, barra, Util.label(String.valueOf(entrada.getValue()), "secao"));
            linha.setAlignment(Pos.CENTER_LEFT);
            porMedico.getChildren().add(linha);
        }
        getChildren().add(porMedico);
    }

    private VBox indicador(String rotulo, String valor, String complemento) {
        VBox card = Util.card(Util.label(rotulo, "rotulo"), Util.label(valor, "kpi-valor"));
        if (complemento != null) card.getChildren().add(Util.label(complemento, "subtitulo"));
        card.setPrefWidth(250);
        card.setMinWidth(250);
        return card;
    }
}
