package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Clinica;
import model.Consulta;
import model.Medico;
import model.Paciente;
import util.Dialogos;
import util.Formato;
import util.UiStyles;

import java.time.LocalDate;

/** Paciente: busca de médicos e agendamento rápido. */
final class MedicosView {
    private final Navegador nav;
    private final Paciente paciente;
    private final Clinica clinica = Clinica.get();

    private Medico selecionado;
    private String ultimoTermo = "";
    private final VBox lista = new VBox(14);
    private final Label lblMedico = UiStyles.muted("");
    private final TextField campoData = UiStyles.input("dd/mm/aaaa");
    private final HBox vagasBox = new HBox();

    MedicosView(Navegador nav, Paciente paciente) {
        this.nav = nav;
        this.paciente = paciente;
    }

    Node construir() {
        TextField busca = UiStyles.input("Nome ou especialidade");
        HBox.setHgrow(busca, Priority.ALWAYS);
        Button buscar = UiStyles.primario("Buscar");
        HBox barra = new HBox(14, busca, buscar);

        Label pill = UiStyles.badge(paciente.plano.temPlano()
                ? "Plano " + paciente.plano.nome + ": exibindo apenas médicos que atendem seu plano"
                : "Sem plano: exibindo todos os médicos (consultas particulares pelo valor cheio)");
        pill.setStyle(pill.getStyle() + " -fx-font-size: 13px;");

        busca.setOnAction(e -> renderLista(busca.getText()));
        buscar.setOnAction(e -> renderLista(busca.getText()));

        VBox esquerda = lista;
        esquerda.setMinWidth(0);
        HBox.setHgrow(esquerda, Priority.ALWAYS);
        VBox direita = cartaoAgendar();
        HBox colunas = new HBox(18, esquerda, direita);
        colunas.setFillHeight(false);

        campoData.setText("27/11/2026");
        campoData.textProperty().addListener((o, a, b) -> atualizarVagas());
        var inicial = clinica.buscar(paciente, "");
        selecionado = inicial.isEmpty() ? null : inicial.get(0);
        renderLista("");
        atualizarSelecao();

        VBox raiz = new VBox(14, barra, pill, colunas);
        return raiz;
    }

    private void renderLista(String termo) {
        ultimoTermo = termo;
        lista.getChildren().clear();
        var medicos = clinica.buscar(paciente, termo);
        if (medicos.isEmpty()) lista.getChildren().add(UiStyles.muted("Nenhum médico encontrado."));
        for (Medico m : medicos) lista.getChildren().add(cartaoMedico(m));
    }

    private Node cartaoMedico(Medico m) {
        Label nome = UiStyles.titulo(m.nome, 18);
        FlowPane l1 = new FlowPane(10, 4, nome, UiStyles.badge(m.especialidade.nome));
        l1.setAlignment(Pos.CENTER_LEFT);
        Label estrelas = new Label(Formato.estrelas(m.nota));
        estrelas.setStyle("-fx-text-fill: " + UiStyles.ESTRELA + "; -fx-font-size: 16px;");
        FlowPane l2 = new FlowPane(8, 2, estrelas, UiStyles.muted(Formato.nota(m.nota) + " · " + m.avaliacoes + " avaliações"));
        l2.setAlignment(Pos.CENTER_LEFT);
        Label cit = UiStyles.quebra(UiStyles.muted("“" + m.comentario + "”"));
        cit.setStyle(cit.getStyle() + " -fx-font-style: italic;");
        VBox info = new VBox(4, l1, l2, cit);
        info.setMinWidth(0);
        HBox.setHgrow(info, Priority.ALWAYS);
        Button sel = UiStyles.outline("Selecionar");
        sel.setOnAction(e -> {
            selecionado = m;
            renderLista(ultimoTermo);
            atualizarSelecao();
        });
        HBox card = new HBox(12, info, sel);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 18, 20));
        UiStyles.destacarCard(card, m == selecionado);
        card.setEffect(UiStyles.sombra());
        return card;
    }

    private VBox cartaoAgendar() {
        VBox c = UiStyles.card();
        c.setSpacing(12);
        c.setMinWidth(350);
        c.setPrefWidth(370);
        c.setMaxWidth(370);

        Button confirmar = UiStyles.larguraTotal(UiStyles.primario("Confirmar agendamento"));
        Button espera = UiStyles.larguraTotal(UiStyles.outline("Entrar na lista de espera"));
        confirmar.setOnAction(e -> agendar());
        espera.setOnAction(e -> entrarNaEspera());

        c.getChildren().addAll(UiStyles.titulo("Agendar consulta", 19), lblMedico,
                UiStyles.campo("Data", campoData), vagasBox, confirmar,
                UiStyles.muted("Se a data estiver lotada:"),
                UiStyles.caixaAlerta("Agenda lotada", "Entre na lista de espera deste médico e data."), espera);
        return c;
    }

    private void atualizarSelecao() {
        lblMedico.setText("Médico: " + (selecionado == null ? "—" : selecionado.nome));
        atualizarVagas();
    }

    private void atualizarVagas() {
        LocalDate d = Formato.lerData(campoData.getText());
        Label b;
        if (selecionado == null) b = UiStyles.badgeNeutro("Selecione um médico");
        else if (d == null) b = UiStyles.badgeNeutro("Data inválida");
        else {
            int livres = clinica.vagasLivres(selecionado, d);
            String t = livres + " de " + selecionado.especialidade.limiteDiario + " vagas livres";
            b = livres > 0 ? UiStyles.badge(t) : UiStyles.badgeAlerta(t);
        }
        vagasBox.getChildren().setAll(b);
    }

    private void agendar() {
        if (selecionado == null) { Dialogos.erro("Selecione um médico."); return; }
        try {
            boolean usarPlano = clinica.planoCobre(paciente, selecionado);
            Consulta c = clinica.agendar(paciente, selecionado, Formato.lerData(campoData.getText()), usarPlano);
            Dialogos.info("Agendamento confirmado", "Consulta com " + c.medico.nome + " em " + Formato.data(c.data) + ".\n"
                    + (c.coberta ? "Coberta pelo seu plano." : "Consulta particular de " + Formato.moeda(c.valor())
                    + " (conta pendente gerada)."));
            atualizarVagas();
        } catch (IllegalStateException ex) {
            Dialogos.erro(ex.getMessage());
        }
    }

    private void entrarNaEspera() {
        if (selecionado == null) { Dialogos.erro("Selecione um médico."); return; }
        try {
            clinica.entrarListaEspera(paciente, selecionado, Formato.lerData(campoData.getText()));
            Dialogos.info("Lista de espera", "Você entrou na lista de espera de " + selecionado.nome + " para "
                    + campoData.getText().trim() + ". Avisaremos se uma vaga abrir.");
        } catch (IllegalStateException ex) {
            Dialogos.erro(ex.getMessage());
        }
    }
}
