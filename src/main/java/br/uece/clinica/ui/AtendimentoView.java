package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

class AtendimentoView extends VBox {
    AtendimentoView(PainelMedicoView painel, Consulta consulta) {
        super(14);
        Clinica clinica = painel.clinica();
        Paciente paciente = consulta.getPaciente();

        getChildren().addAll(
                Util.label("Atendimento", "titulo"),
                Util.label(painel.medico().getNome() + " · " + painel.medico().getEspecialidade().getNome(), "subtitulo"));

        VBox historico = new VBox(10);
        historico.setPrefWidth(390);
        historico.setMinWidth(390);
        try {
            List<Prontuario> itens = clinica.historicoDoPaciente(painel.medico(), paciente);
            historico.getChildren().addAll(
                    Util.label("Histórico completo de " + paciente.getNome(), "secao"),
                    Util.label(itens.size() + (itens.size() == 1 ? " consulta realizada" : " consultas realizadas"),
                            "subtitulo"));
            for (Prontuario p : itens) historico.getChildren().add(cartaoHistorico(p));
        } catch (ClinicaException ex) {
            historico.getChildren().add(Util.label(ex.getMessage(), "aviso"));
        }

        TextArea sintomas = campo(4);
        TextArea diagnostico = campo(4);
        TextArea tratamento = campo(4);
        TextArea medicamentos = campo(4);
        TextArea exames = campo(4);
        TextArea observacoes = campo(4);

        // Dois campos por linha, como no PDF
        GridPane grade = new GridPane();
        grade.setHgap(16);
        grade.setVgap(10);
        ColumnConstraints esquerda = new ColumnConstraints();
        esquerda.setPercentWidth(50);
        ColumnConstraints direita = new ColumnConstraints();
        direita.setPercentWidth(50);
        grade.getColumnConstraints().addAll(esquerda, direita);
        grade.add(celula("Sintomas", sintomas), 0, 0);
        grade.add(celula("Diagnóstico", diagnostico), 1, 0);
        grade.add(celula("Tratamento", tratamento), 0, 1);
        grade.add(celula("Medicamentos", medicamentos), 1, 1);
        grade.add(celula("Exames solicitados", exames), 0, 2);
        grade.add(celula("Observações", observacoes), 1, 2);

        Button registrar = Util.botao("Registrar e realizar consulta", "btn-primario");
        registrar.setOnAction(e -> {
            try {
                clinica.realizarConsulta(painel.medico(), consulta, sintomas.getText(), diagnostico.getText(),
                        tratamento.getText(), medicamentos.getText(), exames.getText(), observacoes.getText());
                Util.info("Consulta realizada", consulta.getPagamento() == null
                        ? "Consulta realizada. Coberta pelo plano: nenhuma conta foi gerada."
                        : "Consulta realizada. Conta de " + Util.dinheiro(consulta.getPagamento().getValor())
                        + " gerada para o paciente.");
                painel.irParaAgenda(consulta.getData());
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
            }
        });

        VBox formulario = Util.card(
                Util.label("Paciente: " + paciente.getNome() + " · " + paciente.getIdade() + " anos · "
                        + (paciente.getPlano().temCobertura() ? "Plano " + paciente.getPlano().getNome() : "Sem plano"),
                        "secao"),
                grade, registrar);
        formulario.setPadding(new Insets(16));
        HBox.setHgrow(formulario, Priority.ALWAYS);

        HBox corpo = new HBox(16, historico, formulario);
        getChildren().add(corpo);
    }

    private static VBox celula(String rotulo, TextArea campo) {
        return new VBox(4, Util.label(rotulo, "rotulo"), campo);
    }

    private TextArea campo(int linhas) {
        TextArea t = new TextArea();
        t.setPrefRowCount(linhas);
        t.setWrapText(true);
        return t;
    }

    private VBox cartaoHistorico(Prontuario p) {
        VBox card = Util.card(
                Util.label(Util.data(p.getData()) + " · " + p.getMedico().getNome(), "nome-medico"),
                Util.label("Sintomas: " + Util.vazioComoTraco(p.getSintomas()), "subtitulo"),
                Util.label("Diagnóstico: " + Util.vazioComoTraco(p.getDiagnostico()), "subtitulo"),
                Util.label("Medicamentos: " + Util.vazioComoTraco(p.getMedicamentos())
                        + " · Exames: " + Util.vazioComoTraco(p.getExames()), "subtitulo"));
        card.getStyleClass().add("card-clicavel");
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(e -> ProntuarioDialogo.mostrar(p, false));
        return card;
    }
}
