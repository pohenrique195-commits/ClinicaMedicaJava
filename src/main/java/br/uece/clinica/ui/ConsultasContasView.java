package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.service.Clinica;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import br.uece.clinica.util.Catalogo;
import br.uece.clinica.util.Dialogos;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.util.Comparator;
import java.util.List;

/** Paciente: consultas (cancelar / avaliar / prontuário) e contas (pagar). */
final class ConsultasContasView {
    private static final double[] COLS = {20, 28, 20, 32};

    private final Navegador nav;
    private final Paciente paciente;
    private final Clinica clinica;

    ConsultasContasView(Navegador nav, Paciente paciente) {
        this.nav = nav;
        this.paciente = paciente;
        this.clinica = nav.clinica();
    }

    Node construir() {
        VBox raiz = new VBox(18);
        List<Mensagem> novas = clinica.notificacoesDoPaciente(paciente).stream().filter(n -> !n.isLida()).toList();
        if (!novas.isEmpty()) raiz.getChildren().add(banner(novas.get(0)));
        raiz.getChildren().addAll(cartaoConsultas(), cartaoContas());
        return raiz;
    }

    private Node banner(Mensagem n) {
        Text a = new Text("Notificação: ");
        a.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-fill: " + UiStyles.TEXTO + ";");
        Text b = new Text(n.getTitulo() + ". " + n.getTexto());
        b.setStyle("-fx-font-size: 15px; -fx-fill: " + UiStyles.TEXTO + ";");
        TextFlow fluxo = new TextFlow(a, b);
        VBox box = new VBox(fluxo);
        box.setPadding(new javafx.geometry.Insets(16, 20, 16, 20));
        box.setStyle("-fx-background-color: " + UiStyles.MENTA + "; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + UiStyles.PRIMARIA + "; -fx-border-width: 1;");
        return box;
    }

    private List<Consulta> consultasDoPaciente() {
        return paciente.getConsultas().stream()
                .sorted(Comparator.comparing(Consulta::getData).reversed()).toList();
    }

    private Node cartaoConsultas() {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Minhas consultas", 19), espaco(6),
                UiStyles.linha(COLS, UiStyles.rotulo("Data"), UiStyles.rotulo("Médico"), UiStyles.rotulo("Estado"), UiStyles.rotulo("Ação")),
                UiStyles.divisor());
        List<Consulta> lista = consultasDoPaciente();
        if (lista.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhuma consulta."));
        for (int i = 0; i < lista.size(); i++) {
            Consulta k = lista.get(i);
            c.getChildren().add(UiStyles.linha(COLS, UiStyles.texto(Formato.data(k.getData())),
                    UiStyles.texto(k.getMedico().getNome()), badgeEstado(k), acoesConsulta(k)));
            if (i < lista.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    private Node badgeEstado(Consulta k) {
        return k.getEstado() == StatusConsulta.CANCELADA
                ? UiStyles.badgeNeutro(k.getEstado().name()) : UiStyles.badge(k.getEstado().name());
    }

    private Node acoesConsulta(Consulta k) {
        switch (k.getEstado()) {
            case AGENDADA: {
                Button b = UiStyles.outlineCompacto("Cancelar");
                b.setOnAction(e -> {
                    if (Dialogos.confirmar("Cancelar a consulta com " + k.getMedico().getNome() + " em "
                            + Formato.data(k.getData()) + "?")) {
                        try {
                            clinica.cancelar(paciente, k);
                        } catch (ClinicaException ex) {
                            Dialogos.erro(ex.getMessage());
                        }
                        nav.irPaciente(Navegador.PaginaPaciente.CONSULTAS);
                    }
                });
                return UiStyles.acoes(b);
            }
            case REALIZADA: {
                HBox h = UiStyles.acoes();
                if (k.getAvaliacao() == null) {
                    Button av = UiStyles.outlineCompacto("Avaliar \u2605");
                    av.setOnAction(e -> Dialogos.pedirNota(k.getMedico().getNome()).ifPresent(nota -> {
                        String com = Dialogos.pedirComentario().orElse("");
                        try {
                            clinica.avaliar(paciente, k, nota, com);
                        } catch (ClinicaException ex) {
                            Dialogos.erro(ex.getMessage());
                        }
                        nav.irPaciente(Navegador.PaginaPaciente.CONSULTAS);
                    }));
                    h.getChildren().add(av);
                }
                if (k.getProntuario() != null) {
                    Button pr = UiStyles.outlineCompacto("Prontuário");
                    pr.setOnAction(e -> Dialogos.info("Prontuário", Catalogo.detalhado(k.getProntuario())));
                    h.getChildren().add(pr);
                }
                if (h.getChildren().isEmpty()) h.getChildren().add(UiStyles.muted("-"));
                return h;
            }
            default:
                return UiStyles.muted("-");
        }
    }

    private Node cartaoContas() {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Minhas contas", 19), espaco(6),
                UiStyles.linha(COLS, UiStyles.rotulo("Consulta"), UiStyles.rotulo("Médico"), UiStyles.rotulo("Valor"), UiStyles.rotulo("Situação")),
                UiStyles.divisor());
        List<Consulta> contas = consultasDoPaciente().stream().filter(k -> k.getPagamento() != null).toList();
        if (contas.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhuma conta."));
        for (int i = 0; i < contas.size(); i++) {
            Consulta k = contas.get(i);
            Conta conta = k.getPagamento();
            Node situacao;
            if (conta.isPaga()) situacao = UiStyles.badge("PAGA");
            else {
                Button pagar = UiStyles.primarioCompacto("Pagar");
                pagar.setOnAction(e -> {
                    if (Dialogos.confirmar("Pagar " + Formato.moeda(conta.getValor()) + " da consulta com "
                            + k.getMedico().getNome() + "?")) {
                        try {
                            clinica.pagar(paciente, conta);
                        } catch (ClinicaException ex) {
                            Dialogos.erro(ex.getMessage());
                        }
                        nav.irPaciente(Navegador.PaginaPaciente.CONSULTAS);
                    }
                });
                situacao = UiStyles.acoes(UiStyles.badgeAlerta("PENDENTE"), pagar);
            }
            c.getChildren().add(UiStyles.linha(COLS, UiStyles.texto(Formato.data(k.getData())),
                    UiStyles.texto(k.getMedico().getNome()), UiStyles.texto(Formato.moeda(conta.getValor())), situacao));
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
