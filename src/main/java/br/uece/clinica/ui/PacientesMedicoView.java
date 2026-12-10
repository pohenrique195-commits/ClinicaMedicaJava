package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

class PacientesMedicoView extends VBox {
    private final PainelMedicoView painel;
    private final Clinica clinica;
    private final TextField busca = new TextField();
    private final VBox lista = new VBox(8);
    private final VBox detalhe = new VBox(10);

    PacientesMedicoView(PainelMedicoView painel) {
        super(14);
        this.painel = painel;
        this.clinica = painel.clinica();

        getChildren().addAll(
                Util.label("Pacientes", "titulo"),
                Util.label(painel.medico().getNome() + " · " + painel.medico().getEspecialidade().getNome(), "subtitulo"));

        busca.setPromptText("Buscar paciente");
        busca.textProperty().addListener((o, antigo, novo) -> carregarLista());
        getChildren().add(busca);

        lista.setPrefWidth(300);
        lista.setMinWidth(300);
        detalhe.getChildren().add(Util.label("Escolha um paciente para abrir o prontuário.", "subtitulo"));
        HBox.setHgrow(detalhe, Priority.ALWAYS);
        getChildren().add(new HBox(16, lista, detalhe));
        carregarLista();
    }

    private void carregarLista() {
        lista.getChildren().clear();
        List<Paciente> pacientes = clinica.pacientesDoMedico(painel.medico(), busca.getText());
        if (pacientes.isEmpty()) {
            lista.getChildren().add(Util.label("Nenhum paciente encontrado.", "subtitulo"));
            return;
        }
        for (Paciente p : pacientes) {
            VBox card = Util.card(
                    Util.label(p.getNome(), "nome-medico"),
                    Util.label(p.getPlano().temCobertura() ? "Plano " + p.getPlano().getNome() : "Particular", "subtitulo"));
            card.getStyleClass().add("card-clicavel");
            card.setCursor(Cursor.HAND);
            card.setOnMouseClicked(e -> mostrar(p));
            lista.getChildren().add(card);
        }
    }

    private void mostrar(Paciente paciente) {
        detalhe.getChildren().clear();
        try {
            List<Prontuario> itens = clinica.atendimentosDoMedico(painel.medico(), paciente);
            detalhe.getChildren().add(Util.label("Prontuário de " + paciente.getNome() + " · "
                    + paciente.getIdade() + " anos", "secao"));
            if (itens.isEmpty()) {
                detalhe.getChildren().add(Util.label("Você ainda não realizou consultas com este paciente.", "subtitulo"));
            }
            for (Prontuario p : itens) detalhe.getChildren().add(cartao(p));
            detalhe.getChildren().add(Util.label("Acesso restrito aos médicos autorizados a atender o paciente.", "dica"));
        } catch (ClinicaException ex) {
            detalhe.getChildren().add(Util.label(ex.getMessage(), "aviso"));
        }
    }

    private VBox cartao(Prontuario p) {
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox cabecalho = new HBox(12,
                Util.label(Util.data(p.getData()) + " · " + p.getMedico().getNome(), "nome-medico"),
                espaco, Util.label(ProntuarioDialogo.cobrancaCurta(p.getConsulta()), "subtitulo"));
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        VBox card = Util.card(cabecalho,
                Util.label("Sintomas: " + Util.vazioComoTraco(p.getSintomas())
                        + "     Diagnóstico: " + Util.vazioComoTraco(p.getDiagnostico()), "subtitulo"),
                Util.label("Medicamentos: " + Util.vazioComoTraco(p.getMedicamentos())
                        + "     Exames: " + Util.vazioComoTraco(p.getExames()), "subtitulo"));
        card.getStyleClass().add("card-clicavel");
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(e -> ProntuarioDialogo.mostrar(p, false));
        return card;
    }
}
