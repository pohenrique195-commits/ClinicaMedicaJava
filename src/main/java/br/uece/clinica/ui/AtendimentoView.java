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

        TextArea sintomas = campo(3);
        TextArea diagnostico = campo(3);
        TextArea tratamento = campo(3);
        TextArea medicamentos = campo(2);
        TextArea exames = campo(2);
        TextArea observacoes = campo(3);

        String cobranca = consulta.isUsaPlano() ? "pelo plano " + paciente.getPlano().getNome()
                : "particular (" + Util.dinheiro(consulta.getMedico().getValorConsulta()) + ")";
        Button registrar = Util.botao("Registrar e realizar consulta", "btn-primario");
        Button voltar = Util.botao("Voltar à agenda", "btn-secundario");
        voltar.setOnAction(e -> painel.irParaAgenda(consulta.getData()));
        registrar.setOnAction(e -> {
            if (!Util.confirmar("Registrar e realizar esta consulta? Depois de realizada ela não pode mais ser cancelada.")) {
                return;
            }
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
                Util.label("Consulta de " + Util.data(consulta.getData()) + " · " + cobranca, "subtitulo"),
                Util.label("Sintomas *", "rotulo"), sintomas,
                Util.label("Diagnóstico *", "rotulo"), diagnostico,
                Util.label("Tratamento sugerido", "rotulo"), tratamento,
                Util.label("Medicamentos", "rotulo"), medicamentos,
                Util.label("Exames solicitados", "rotulo"), exames,
                Util.label("Observações gerais", "rotulo"), observacoes,
                new HBox(10, registrar, voltar));
        formulario.setPadding(new Insets(16));
        HBox.setHgrow(formulario, Priority.ALWAYS);

        HBox corpo = new HBox(16, historico, formulario);
        getChildren().add(corpo);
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
