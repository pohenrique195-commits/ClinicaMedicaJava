package br.uece.clinica.ui;

import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

final class ProntuarioDialogo {
    private ProntuarioDialogo() {}

    static String cobrancaCurta(Consulta c) {
        if (c.isUsaPlano()) return "coberta pelo plano";
        return Util.dinheiro(c.getPagamento().getValor()) + " · particular";
    }

    private static String cobrancaLonga(Consulta c) {
        if (c.isUsaPlano()) {
            return "Coberta pelo plano " + c.getPaciente().getPlano().getNome() + " (nenhuma conta gerada)";
        }
        return Util.dinheiro(c.getPagamento().getValor()) + " · " + c.getPagamento().getStatus();
    }

    static void mostrar(Prontuario p, boolean visaoDoPaciente) {
        Consulta c = p.getConsulta();
        Paciente paciente = c.getPaciente();
        Dialog<Void> d = new Dialog<>();
        Util.estilizar(d);
        d.setTitle("Prontuário · " + Util.data(p.getData()));
        d.setHeaderText(null);
        d.getDialogPane().getButtonTypes().add(new ButtonType("Fechar", ButtonBar.ButtonData.CANCEL_CLOSE));

        VBox corpo = new VBox(8);
        corpo.setPrefWidth(460);
        corpo.setPadding(new Insets(4, 12, 4, 4));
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
        campo(corpo, visaoDoPaciente ? "Sua avaliação" : "Avaliação do paciente",
                c.getAvaliacao() == null ? "Ainda não avaliada"
                        : Util.estrelas(c.getAvaliacao().getNota()) + "  “" + c.getAvaliacao().getTexto() + "”");

        ScrollPane rolagem = new ScrollPane(corpo);
        rolagem.setFitToWidth(true);
        rolagem.setPrefViewportHeight(560);
        d.getDialogPane().setContent(rolagem);
        d.showAndWait();
    }

    private static void campo(VBox destino, String rotulo, String valor) {
        destino.getChildren().addAll(Util.label(rotulo, "rotulo"), Util.label(Util.vazioComoTraco(valor), ""));
    }
}
