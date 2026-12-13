package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import br.uece.clinica.util.Catalogo;
import br.uece.clinica.util.Dialogos;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.time.LocalDate;
import java.util.List;

/** Paciente: busca de médicos e agendamento rápido. */
final class MedicosView {
    private final Navegador nav;
    private final Paciente paciente;
    private final Clinica clinica;
    private Medico selecionado;
    private String ultimoTermo = "";
    /** true: só médicos que atendem o plano (usa o plano); false: todos, agendando como particular. */
    private boolean soMeuPlano;

    private final VBox lista = new VBox(14);
    private final Label lblMedico = UiStyles.muted("");
    private final DatePicker campoData = UiStyles.dataPicker(LocalDate.now().plusDays(1), LocalDate.now(), null);
    private final HBox vagasBox = new HBox();
    /** Só a ação que cabe à data escolhida: agendar (há vaga) ou lista de espera (agenda lotada). */
    private final VBox acoesBox = new VBox(12);
    private final Button confirmar = UiStyles.larguraTotal(UiStyles.primario("Confirmar agendamento"));
    private final Button espera = UiStyles.larguraTotal(UiStyles.outline("Entrar na lista de espera"));

    MedicosView(Navegador nav, Paciente paciente) {
        this.nav = nav;
        this.paciente = paciente;
        this.clinica = nav.clinica();
    }

    Node construir() {
        TextField busca = UiStyles.input("Nome ou especialidade");
        HBox.setHgrow(busca, Priority.ALWAYS);
        Button buscar = UiStyles.primario("Buscar");
        HBox barra = new HBox(14, busca, buscar);

        boolean temPlano = paciente.getPlano().temCobertura();
        soMeuPlano = temPlano;
        Label pill = UiStyles.badge("");
        pill.setStyle(pill.getStyle() + " -fx-font-size: 13px;");
        atualizarPill(pill);

        ToggleGroup modo = new ToggleGroup();
        ToggleButton tPlano = UiStyles.toggleAba("Atendem meu plano", modo);
        ToggleButton tTodos = UiStyles.toggleAba("Todos os médicos (consulta particular)", modo);
        tPlano.setDisable(!temPlano);
        (temPlano ? tPlano : tTodos).setSelected(true);
        modo.selectedToggleProperty().addListener((o, antigo, novo) -> {
            if (novo == null) { if (antigo != null) antigo.setSelected(true); return; }
            soMeuPlano = novo == tPlano;
            atualizarPill(pill);
            List<Medico> visiveis = buscarMedicos(ultimoTermo);
            if (selecionado == null || visiveis.stream().noneMatch(m -> m.getCRM().equals(selecionado.getCRM())))
                selecionado = visiveis.isEmpty() ? null : visiveis.get(0);
            renderLista(ultimoTermo);
            atualizarSelecao();
        });
        HBox modos = new HBox(12, tPlano, tTodos);

        busca.setOnAction(e -> renderLista(busca.getText()));
        buscar.setOnAction(e -> renderLista(busca.getText()));

        VBox esquerda = lista;
        esquerda.setMinWidth(0);
        HBox.setHgrow(esquerda, Priority.ALWAYS);
        VBox direita = cartaoAgendar();
        HBox colunas = new HBox(18, esquerda, direita);
        colunas.setFillHeight(false);

        campoData.getEditor().textProperty().addListener((o, a, b) -> atualizarVagas());
        var inicial = buscarMedicos("");
        selecionado = inicial.isEmpty() ? null : inicial.get(0);
        renderLista("");
        atualizarSelecao();

        return new VBox(14, barra, modos, pill, colunas);
    }

    private void atualizarPill(Label pill) {
        if (!paciente.getPlano().temCobertura())
            pill.setText("Sem plano: exibindo todos os médicos (consultas particulares pelo valor cheio)");
        else if (soMeuPlano)
            pill.setText("Plano " + paciente.getPlano().getNome() + ": exibindo apenas médicos que atendem seu plano");
        else
            pill.setText("Exibindo todos os médicos: o agendamento será como consulta particular (valor cheio)");
    }

    private List<Medico> buscarMedicos(String termo) {
        return clinica.buscarMedicos(termo, paciente, soMeuPlano);
    }

    private void renderLista(String termo) {
        ultimoTermo = termo;
        lista.getChildren().clear();
        var medicos = buscarMedicos(termo);
        if (medicos.isEmpty()) lista.getChildren().add(UiStyles.muted("Nenhum médico encontrado."));
        for (Medico m : medicos) lista.getChildren().add(cartaoMedico(m));
    }

    private Node cartaoMedico(Medico m) {
        Label nome = UiStyles.titulo(m.getNome(), 18);
        FlowPane l1 = new FlowPane(10, 4, nome, UiStyles.badge(m.getEspecialidade().getNome()));
        l1.setAlignment(Pos.CENTER_LEFT);

        Label estrelas = new Label(Formato.estrelas(m.getMediaAvaliacoes()));
        estrelas.setStyle("-fx-text-fill: " + UiStyles.ESTRELA + "; -fx-font-size: 16px;");
        int total = m.getTotalAvaliacoes();
        String resumo = total == 0 ? "Sem avaliações"
                : Formato.nota(m.getMediaAvaliacoes()) + " \u00B7 " + total + (total == 1 ? " avaliação" : " avaliações");
        FlowPane l2 = new FlowPane(8, 2, estrelas, UiStyles.muted(resumo));
        l2.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(4, l1, l2);
        Avaliacao recente = m.getAvaliacaoMaisRecente();
        if (recente != null && recente.getTexto() != null && !recente.getTexto().isBlank()) {
            Label cit = UiStyles.quebra(UiStyles.muted("\u201C" + recente.getTexto() + "\u201D"));
            cit.setStyle(cit.getStyle() + " -fx-font-style: italic;");
            info.getChildren().add(cit);
        }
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
        UiStyles.destacarCard(card, selecionado != null && m.getCRM().equals(selecionado.getCRM()));
        card.setEffect(UiStyles.sombra());
        return card;
    }

    private VBox cartaoAgendar() {
        VBox c = UiStyles.card();
        c.setSpacing(12);
        c.setMinWidth(350);
        c.setPrefWidth(370);
        c.setMaxWidth(370);
        confirmar.setOnAction(e -> agendar());
        espera.setOnAction(e -> entrarNaEspera());
        c.getChildren().addAll(UiStyles.titulo("Agendar consulta", 19), lblMedico,
                UiStyles.campo("Data", campoData), vagasBox, acoesBox);
        return c;
    }

    private void atualizarSelecao() {
        lblMedico.setText("Médico: " + (selecionado == null ? "-" : selecionado.getNome()));
        atualizarVagas();
    }

    private void atualizarVagas() {
        LocalDate d = Formato.lerData(campoData.getEditor().getText());
        Label b;
        if (selecionado == null) {
            b = UiStyles.badgeNeutro("Selecione um médico");
            acoesBox.getChildren().clear();
        } else if (d == null) {
            b = UiStyles.badgeNeutro("Data inválida");
            acoesBox.getChildren().clear();
        } else {
            int livres = clinica.vagasLivres(selecionado, d);
            String t = livres + " de " + clinica.limiteDiario(selecionado) + " vagas livres";
            if (livres > 0) {
                b = UiStyles.badge(t);
                acoesBox.getChildren().setAll(confirmar);
            } else {
                b = UiStyles.badgeAlerta(t);
                acoesBox.getChildren().setAll(
                        UiStyles.caixaAlerta("Agenda lotada", "Entre na lista de espera deste médico e data."), espera);
            }
        }
        vagasBox.getChildren().setAll(b);
    }

    private void agendar() {
        if (selecionado == null) { Dialogos.erro("Selecione um médico."); return; }
        LocalDate data = Formato.lerData(campoData.getEditor().getText());
        try {
            boolean usarPlano = soMeuPlano && Catalogo.planoCobre(paciente, selecionado, data);
            Consulta c = clinica.agendar(paciente, selecionado, data, usarPlano);
            Dialogos.info("Agendamento confirmado", "Consulta com " + c.getMedico().getNome() + " em "
                    + Formato.data(c.getData()) + ".\n"
                    + (c.isUsaPlano() ? "Coberta pelo seu plano."
                    : "Consulta particular de " + Formato.moeda(c.getValor()) + " (a conta é gerada após o atendimento)."));
            atualizarVagas();
        } catch (ClinicaException ex) {
            Dialogos.erro(ex.getMessage());
        }
    }

    private void entrarNaEspera() {
        if (selecionado == null) { Dialogos.erro("Selecione um médico."); return; }
        try {
            int posicao = clinica.entrarListaEspera(paciente, selecionado, Formato.lerData(campoData.getEditor().getText()));
            Dialogos.info("Lista de espera", "Você entrou na lista de espera de " + selecionado.getNome() + " para "
                    + campoData.getEditor().getText().trim() + " (posição " + posicao + "). Avisaremos se uma vaga abrir.");
        } catch (ClinicaException ex) {
            Dialogos.erro(ex.getMessage());
        }
    }
}
