package br.uece.clinica.ui;

import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class ProntuarioView extends VBox {
    private final Paciente paciente;

    ProntuarioView(PainelView painel) {
        super(12);
        this.paciente = painel.paciente();

        getChildren().addAll(Util.label("Meu prontuário", "titulo"),
                Util.label("Clique em uma consulta para abrir o prontuário detalhado.", "subtitulo"));

        List<Prontuario> itens = new ArrayList<>(paciente.getHistorico());
        itens.sort(Comparator.comparing(Prontuario::getData).reversed());
        if (itens.isEmpty()) {
            getChildren().add(Util.label("Você ainda não tem consultas realizadas.", "subtitulo"));
        }
        for (Prontuario p : itens) getChildren().add(cartao(p));
    }

    private VBox cartao(Prontuario p) {
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Button ver = Util.botao("Ver detalhes ›", "link");
        ver.setOnAction(e -> detalhes(p));
        HBox cabecalho = new HBox(12,
                Util.label(Util.data(p.getData()) + " · " + p.getMedico().getNome(), "nome-medico"),
                espaco, Util.label(cobrancaCurta(p.getConsulta()), "subtitulo"), ver);
        cabecalho.setAlignment(Pos.CENTER_LEFT);

        VBox card = Util.card(cabecalho,
                Util.label("Sintomas: " + Util.vazioComoTraco(p.getSintomas())
                        + "     Diagnóstico: " + Util.vazioComoTraco(p.getDiagnostico()), "subtitulo"),
                Util.label("Medicamentos: " + Util.vazioComoTraco(p.getMedicamentos())
                        + "     Exames: " + Util.vazioComoTraco(p.getExames()), "subtitulo"));
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(e -> detalhes(p));
        return card;
    }

    private String cobrancaCurta(Consulta c) {
        if (c.isUsaPlano()) return "coberta pelo plano";
        return Util.dinheiro(c.getPagamento().getValor()) + " · particular";
    }

    private void detalhes(Prontuario p) {
        ProntuarioDialogo.mostrar(p, true);
    }
}
