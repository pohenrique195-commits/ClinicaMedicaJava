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

/** Passos 8 e 9: lista de prontuários e modal com o prontuário detalhado. */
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

    private String cobrancaLonga(Consulta c) {
        if (c.isUsaPlano()) {
            return "Coberta pelo plano " + paciente.getPlano().getNome() + " (nenhuma conta gerada)";
        }
        return Util.dinheiro(c.getPagamento().getValor()) + " · " + c.getPagamento().getStatus();
    }

    private void detalhes(Prontuario p) {
        Consulta c = p.getConsulta();
        Dialog<Void> d = new Dialog<>();
        Util.estilizar(d);
        d.setTitle("Prontuário · " + Util.data(p.getData()));
        d.setHeaderText(null);
        d.getDialogPane().getButtonTypes().add(new ButtonType("Fechar", ButtonBar.ButtonData.CANCEL_CLOSE));

        VBox corpo = new VBox(8);
        corpo.setPrefWidth(460);
        corpo.setPadding(new javafx.geometry.Insets(4, 12, 4, 4));
        corpo.getChildren().add(Util.label("Prontuário · " + Util.data(p.getData()), "titulo"));
        campo(corpo, "Médico", p.getMedico().getNome() + " · " + p.getMedico().getEspecialidade().getNome());
        campo(corpo, "Paciente", paciente.getNome() + " · " + paciente.getIdade() + " anos");
        campo(corpo, "Estado", c.getEstado().name());
        campo(corpo, "Sintomas", p.getSintomas());
        campo(corpo, "Diagnóstico", p.getDiagnostico());
        campo(corpo, "Tratamento sugerido", p.getTratamento());
        campo(corpo, "Medicamentos", p.getMedicamentos());
        campo(corpo, "Exames solicitados", p.getExames());
        campo(corpo, "Observações gerais", p.getObservacao());
        campo(corpo, "Cobrança", cobrancaLonga(c));
        campo(corpo, "Sua avaliação", c.getAvaliacao() == null ? "Ainda não avaliada"
                : Util.estrelas(c.getAvaliacao().getNota()) + "  “" + c.getAvaliacao().getTexto() + "”");

        ScrollPane rolagem = new ScrollPane(corpo);
        rolagem.setFitToWidth(true);
        rolagem.setPrefViewportHeight(560);
        d.getDialogPane().setContent(rolagem);
        d.showAndWait();
    }

    private void campo(VBox destino, String rotulo, String valor) {
        destino.getChildren().addAll(Util.label(rotulo, "rotulo"), Util.label(Util.vazioComoTraco(valor), ""));
    }
}
