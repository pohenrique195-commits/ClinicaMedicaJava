package br.uece.clinica.ui;

import br.uece.clinica.exception.AgendaLotadaException;
import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Avaliacao;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.service.Clinica;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import javafx.util.Duration;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;

/** Passo 3: busca de médicos, filtro por plano, plano/consultas do mês e agendamento. */
class MedicosView extends VBox {

    private final PainelView painel;
    private final Clinica clinica;
    private final Paciente paciente;

    private final TextField busca = new TextField();
    private final RadioButton rbPlano = new RadioButton("Usar o plano");
    private final RadioButton rbParticular = new RadioButton("Consulta particular");
    private final VBox lista = new VBox(10);
    private final VBox areaAgendar = new VBox(10);

    private Medico selecionado;
    private DatePicker data;
    private Label lblVagas;
    private Button btnConfirmar;
    private VBox boxLotada;

    MedicosView(PainelView painel) {
        super(14);
        this.painel = painel;
        this.clinica = painel.clinica();
        this.paciente = painel.paciente();

        getChildren().add(Util.label("Buscar médicos", "titulo"));

        busca.setPromptText("Nome ou especialidade");
        HBox.setHgrow(busca, Priority.ALWAYS);
        Button buscar = Util.botao("Buscar", "btn-primario");
        buscar.setOnAction(e -> carregarLista());
        busca.setOnAction(e -> carregarLista());
        getChildren().add(new HBox(8, busca, buscar));

        boolean temPlano = paciente.getPlano().temCobertura();
        ToggleGroup filtro = new ToggleGroup();
        rbPlano.setToggleGroup(filtro);
        rbParticular.setToggleGroup(filtro);
        rbPlano.setSelected(true);
        if (temPlano) {
            HBox linhaFiltro = new HBox(14, Util.label("Filtrar por:", "subtitulo"), rbPlano, rbParticular,
                    Util.label("(Usar o plano mostra só médicos do seu plano)", "dica"));
            linhaFiltro.setAlignment(Pos.CENTER_LEFT);
            getChildren().add(linhaFiltro);
            filtro.selectedToggleProperty().addListener((o, a, b) -> {
                limparAgendamento();
                carregarLista();
            });
        } else {
            getChildren().add(Util.label("Você não tem plano: todas as consultas são particulares.", "dica"));
        }

        getChildren().add(lista);
        VBox infoPlano = montarInfoPlano();
        if (infoPlano != null) getChildren().add(infoPlano);
        getChildren().add(areaAgendar);
        carregarLista();
    }

    private boolean usarPlano() {
        return paciente.getPlano().temCobertura() && rbPlano.isSelected();
    }

    // ---------- lista de médicos ----------

    private void carregarLista() {
        lista.getChildren().clear();
        List<Medico> medicos = clinica.buscarMedicos(busca.getText(), paciente, usarPlano());
        if (medicos.isEmpty()) {
            lista.getChildren().add(Util.label("Nenhum médico encontrado.", "subtitulo"));
            return;
        }
        for (Medico m : medicos) lista.getChildren().add(cartaoMedico(m));
    }

    private VBox cartaoMedico(Medico m) {
        Label nome = Util.label(m.getNome() + "  ·  " + m.getEspecialidade().getNome(), "nome-medico");
        VBox card = Util.card(nome);

        if (m.getTotalAvaliacoes() == 0) {
            card.getChildren().add(Util.label("Sem avaliações ainda", "subtitulo"));
        } else {
            long nota = Math.round(m.getMediaAvaliacoes());
            card.getChildren().add(Util.label(Util.estrelas((int) nota) + " " + Util.media(m.getMediaAvaliacoes())
                    + " · " + m.getTotalAvaliacoes()
                    + (m.getTotalAvaliacoes() == 1 ? " avaliação" : " avaliações"), "estrelas"));
            Avaliacao recente = m.getAvaliacaoMaisRecente();
            if (recente != null && !recente.getTexto().isBlank()) {
                card.getChildren().add(Util.label("“" + recente.getTexto() + "”", "citacao"));
            }
        }
        if (!usarPlano()) {
            card.getChildren().add(Util.label("Consulta particular: " + Util.dinheiro(m.getValorConsulta()), "dica"));
        }
        Button selecionar = Util.botao("Selecionar", "btn-secundario");
        selecionar.setOnAction(e -> selecionar(m));
        card.getChildren().add(selecionar);
        return card;
    }

    // ---------- plano e consultas do mês ----------

    private VBox montarInfoPlano() {
        Plano plano = paciente.getPlano();
        if (!plano.temCobertura()) return null;

        YearMonth mes = YearMonth.now();
        VBox box = new VBox(4);
        box.getStyleClass().add("plano-box");
        box.getChildren().add(Util.label("Seu plano: " + plano.getNome() + "  " + Util.dinheiro(plano.getPreco())
                + "/mês", "secao"));
        if (plano.getLimiteConsultas() == Integer.MAX_VALUE) {
            box.getChildren().add(Util.label("Consultas ilimitadas", "subtitulo"));
        } else {
            int usadas = paciente.consultasPlanoUsadasNoMes(mes);
            Month m = mes.getMonth();
            box.getChildren().addAll(
                    Util.label(paciente.consultasPlanoDisponiveis(mes) + " disponíveis", "subtitulo"),
                    Util.label(usadas + " de " + plano.getLimiteConsultas() + " consultas gratuitas usadas em "
                            + m.getDisplayName(TextStyle.FULL, Util.PT_BR), "dica"));
        }
        return box;
    }

    // ---------- agendamento ----------

    private void limparAgendamento() {
        selecionado = null;
        areaAgendar.getChildren().clear();
    }

    private void selecionar(Medico m) {
        selecionado = m;
        areaAgendar.getChildren().clear();

        data = new DatePicker();
        Util.configurarData(data);
        data.setPromptText("dd/mm/aaaa");
        data.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
            }
        });
        lblVagas = Util.label("Escolha uma data.", "subtitulo");
        btnConfirmar = Util.botao("Confirmar agendamento", "btn-primario");
        btnConfirmar.setDisable(true);
        btnConfirmar.setOnAction(e -> confirmar());
        data.valueProperty().addListener((o, a, b) -> atualizarVagas());

        Button entrarFila = Util.botao("Entrar na lista de espera", "btn-primario");
        entrarFila.setOnAction(e -> entrarNaFila());
        boxLotada = new VBox(8, Util.label("Agenda lotada", "secao"),
                Util.label("Entre na lista de espera deste médico e data.", "subtitulo"), entrarFila);
        boxLotada.getStyleClass().add("aviso");
        boxLotada.setVisible(false);
        boxLotada.setManaged(false);

        VBox card = Util.card(
                Util.label("Agendar consulta", "secao"),
                Util.label("Médico: " + m.getNome(), "subtitulo"),
                data, lblVagas, btnConfirmar, boxLotada);
        card.setMaxWidth(480);
        areaAgendar.getChildren().add(card);
        rolarParaBaixo();
    }

    private void atualizarVagas() {
        LocalDate d = data.getValue();
        boolean lotada = false;
        if (d == null) {
            lblVagas.setText("Escolha uma data.");
            btnConfirmar.setDisable(true);
        } else {
            int limite = clinica.limiteDiario(selecionado);
            int livres = clinica.vagasLivres(selecionado, d);
            lblVagas.setText(livres + " de " + limite + " vagas livres");
            lotada = livres == 0;
            btnConfirmar.setDisable(lotada);
        }
        boxLotada.setVisible(lotada);
        boxLotada.setManaged(lotada);
        if (lotada) rolarParaBaixo();
    }

    /** Leva a rolagem até o painel de agendamento (que nasce abaixo da lista). */
    private void rolarParaBaixo() {
        PauseTransition espera = new PauseTransition(Duration.millis(80));   // deixa o layout terminar
        espera.setOnFinished(e -> {
            Node n = getParent();
            while (n != null && !(n instanceof ScrollPane)) n = n.getParent();
            if (n != null) ((ScrollPane) n).setVvalue(1.0);
        });
        espera.play();
    }

    private void confirmar() {
        try {
            clinica.agendar(paciente, selecionado, data.getValue(), usarPlano());
            Util.info("Consulta agendada", "Consulta com " + selecionado.getNome() + " em "
                    + Util.data(data.getValue()) + " agendada"
                    + (usarPlano() ? " pelo seu plano." : " como consulta particular."));
            painel.irParaConsultas();
        } catch (AgendaLotadaException ex) {
            Util.erro(ex.getMessage());
            atualizarVagas();
        } catch (ClinicaException ex) {
            Util.erro(ex.getMessage());
        }
    }

    private void entrarNaFila() {
        try {
            int posicao = clinica.entrarListaEspera(paciente, selecionado, data.getValue());
            painel.mostrar(new ListaEsperaView(painel, selecionado, data.getValue(), posicao));
        } catch (ClinicaException ex) {
            Util.erro(ex.getMessage());
        }
    }
}
