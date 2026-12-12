package view;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import model.Clinica;
import model.Consulta;
import model.Notificacao;
import model.Paciente;
import util.Dialogos;
import util.Formato;
import util.UiStyles;

import java.util.List;

/** Paciente: consultas (cancelar / avaliar / prontuário) e contas (pagar). */
final class ConsultasContasView {
    private static final double[] COLS = {20, 28, 20, 32};

    private final Navegador nav;
    private final Paciente paciente;
    private final Clinica clinica = Clinica.get();

    ConsultasContasView(Navegador nav, Paciente paciente) {
        this.nav = nav;
        this.paciente = paciente;
    }

    Node construir() {
        VBox raiz = new VBox(18);
        List<Notificacao> novas = clinica.notificacoesDe(paciente).stream().filter(n -> !n.lida).toList();
        if (!novas.isEmpty()) raiz.getChildren().add(banner(novas.get(0)));
        raiz.getChildren().addAll(cartaoConsultas(), cartaoContas());
        return raiz;
    }

    private Node banner(Notificacao n) {
        Text a = new Text("Notificação: ");
        a.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-fill: " + UiStyles.TEXTO + ";");
        Text b = new Text(n.texto);
        b.setStyle("-fx-font-size: 15px; -fx-fill: " + UiStyles.TEXTO + ";");
        TextFlow fluxo = new TextFlow(a, b);
        VBox box = new VBox(fluxo);
        box.setPadding(new javafx.geometry.Insets(16, 20, 16, 20));
        box.setStyle("-fx-background-color: " + UiStyles.MENTA + "; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + UiStyles.PRIMARIA + "; -fx-border-width: 1;");
        return box;
    }

    private Node cartaoConsultas() {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Minhas consultas", 19), espaco(6),
                UiStyles.linha(COLS, UiStyles.rotulo("Data"), UiStyles.rotulo("Médico"), UiStyles.rotulo("Estado"), UiStyles.rotulo("Ação")),
                UiStyles.divisor());
        List<Consulta> lista = clinica.doPaciente(paciente);
        for (int i = 0; i < lista.size(); i++) {
            Consulta k = lista.get(i);
            c.getChildren().add(UiStyles.linha(COLS, UiStyles.texto(Formato.data(k.data)), UiStyles.texto(k.medico.nome),
                    badgeEstado(k), acoesConsulta(k)));
            if (i < lista.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    private Node badgeEstado(Consulta k) {
        return k.estado == Consulta.Estado.CANCELADA ? UiStyles.badgeNeutro(k.estado.name()) : UiStyles.badge(k.estado.name());
    }

    private Node acoesConsulta(Consulta k) {
        switch (k.estado) {
            case AGENDADA: {
                Button b = UiStyles.outlineCompacto("Cancelar");
                b.setOnAction(e -> {
                    if (Dialogos.confirmar("Cancelar a consulta com " + k.medico.nome + " em " + Formato.data(k.data) + "?")) {
                        clinica.cancelar(k);
                        nav.irPaciente(Navegador.PaginaPaciente.CONSULTAS);
                    }
                });
                return UiStyles.acoes(b);
            }
            case REALIZADA: {
                HBox h = UiStyles.acoes();
                if (!k.avaliada) {
                    Button av = UiStyles.outlineCompacto("Avaliar ★");
                    av.setOnAction(e -> Dialogos.pedirNota(k.medico.nome).ifPresent(nota -> {
                        String com = Dialogos.pedirComentario().orElse("");
                        clinica.avaliar(k, nota, com);
                        nav.irPaciente(Navegador.PaginaPaciente.CONSULTAS);
                    }));
                    h.getChildren().add(av);
                }
                if (k.prontuario != null) {
                    Button pr = UiStyles.outlineCompacto("Prontuário");
                    pr.setOnAction(e -> Dialogos.info("Prontuário", k.prontuario.detalhado()));
                    h.getChildren().add(pr);
                }
                if (h.getChildren().isEmpty()) h.getChildren().add(UiStyles.muted("—"));
                return h;
            }
            default:
                return UiStyles.muted("—");
        }
    }

    private Node cartaoContas() {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Minhas contas", 19), espaco(6),
                UiStyles.linha(COLS, UiStyles.rotulo("Consulta"), UiStyles.rotulo("Médico"), UiStyles.rotulo("Valor"), UiStyles.rotulo("Situação")),
                UiStyles.divisor());
        List<Consulta> contas = clinica.doPaciente(paciente).stream().filter(Consulta::geraConta).toList();
        if (contas.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhuma conta."));
        for (int i = 0; i < contas.size(); i++) {
            Consulta k = contas.get(i);
            Node situacao;
            if (k.paga) situacao = UiStyles.badge("PAGA");
            else {
                Button pagar = UiStyles.primarioCompacto("Pagar");
                pagar.setOnAction(e -> {
                    if (Dialogos.confirmar("Pagar " + Formato.moeda(k.valor()) + " da consulta com " + k.medico.nome + "?")) {
                        k.paga = true;
                        nav.irPaciente(Navegador.PaginaPaciente.CONSULTAS);
                    }
                });
                situacao = UiStyles.acoes(UiStyles.badgeAlerta("PENDENTE"), pagar);
            }
            c.getChildren().add(UiStyles.linha(COLS, UiStyles.texto(Formato.data(k.data)), UiStyles.texto(k.medico.nome),
                    UiStyles.texto(Formato.moeda(k.valor())), situacao));
            if (i < contas.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    private static Region espaco(double h) {
        Region r = new Region();
        r.setMinHeight(h);
        r.setPrefHeight(h);
        return r;
    }
}
