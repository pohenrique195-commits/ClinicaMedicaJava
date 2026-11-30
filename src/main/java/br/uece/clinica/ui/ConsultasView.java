package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.enums.StatusPagamento;
import br.uece.clinica.service.Clinica;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/** Passos 5 a 7: consultas e contas, cancelar, avaliar e pagar. */
class ConsultasView extends VBox {

    private static final double ALTURA_LINHA = 44;

    private final PainelView painel;
    private final Clinica clinica;
    private final Paciente paciente;

    ConsultasView(PainelView painel) {
        super(14);
        this.painel = painel;
        this.clinica = painel.clinica();
        this.paciente = painel.paciente();

        getChildren().add(Util.label("Consultas e contas", "titulo"));

        Mensagem recente = paciente.getMensagens().stream().filter(m -> !m.isLida())
                .reduce((primeira, ultima) -> ultima).orElse(null);
        if (recente != null) {
            VBox banner = new VBox(2, Util.label("Notificação: " + recente.getTitulo(), "secao"),
                    Util.label(recente.getTexto(), "subtitulo"));
            banner.getStyleClass().add("aviso");
            getChildren().add(banner);
        }

        getChildren().addAll(Util.label("Minhas consultas", "secao"), tabelaConsultas(),
                Util.label("Minhas contas", "secao"), tabelaContas());
    }

    // ================= consultas =================

    private TableView<Consulta> tabelaConsultas() {
        List<Consulta> ordenadas = new ArrayList<>(paciente.getConsultas());
        ordenadas.sort(Comparator.comparing(Consulta::getData).reversed());

        TableView<Consulta> t = new TableView<>(FXCollections.observableArrayList(ordenadas));
        t.getColumns().add(coluna("Data", c -> Util.data(c.getData()), 100));
        t.getColumns().add(coluna("Médico", c -> c.getMedico().getNome(), 190));
        t.getColumns().add(colunaStatus("Estado", c -> c.getEstado().name(), "estado-", 120));
        t.getColumns().add(colunaAcao("Ação", this::acoesDaConsulta, 460));
        ajustarAltura(t, ordenadas.size(), "Nenhuma consulta ainda.");
        return t;
    }

    private Node acoesDaConsulta(Consulta c) {
        HBox caixa = new HBox(8);
        caixa.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        if (c.getEstado() == StatusConsulta.AGENDADA) {
            Button cancelar = Util.botao("Cancelar", "btn-perigo");
            cancelar.setOnAction(e -> cancelar(c));
            caixa.getChildren().add(cancelar);
        } else if (c.getEstado() == StatusConsulta.REALIZADA) {
            if (c.getAvaliacao() == null) {
                Button avaliar = Util.botao("Avaliar ★", "btn-acao");
                avaliar.setOnAction(e -> avaliar(c));
                caixa.getChildren().add(avaliar);
            } else {
                Label avaliada = Util.label("Avaliada " + Util.estrelas(c.getAvaliacao().getNota()), "estrelas");
                avaliada.setWrapText(false);
                caixa.getChildren().add(avaliada);
            }
            Button prontuario = Util.botao("Prontuário", "link");
            prontuario.setOnAction(e -> painel.irParaProntuario());
            caixa.getChildren().add(prontuario);
        } else {
            caixa.getChildren().add(Util.label("—", "subtitulo"));
        }
        return caixa;
    }

    private void cancelar(Consulta c) {
        if (!Util.confirmar("Cancelar a consulta de " + Util.data(c.getData()) + " com "
                + c.getMedico().getNome() + "?")) return;
        try {
            clinica.cancelar(paciente, c);
            Util.info("Consulta cancelada", "A consulta foi cancelada e a vaga foi liberada.");
            painel.irParaConsultas();
        } catch (ClinicaException ex) {
            Util.erro(ex.getMessage());
        }
    }

    // ================= avaliar (passo 6) =================

    private void avaliar(Consulta c) {
        Dialog<ButtonType> d = new Dialog<>();
        Util.estilizar(d);
        d.setTitle("Avaliar consulta");
        d.setHeaderText(null);

        ToggleGroup notas = new ToggleGroup();
        HBox estrelas = new HBox(8);
        for (int i = 1; i <= 5; i++) {
            ToggleButton tb = new ToggleButton("★ " + i);
            tb.setToggleGroup(notas);
            tb.setUserData(i);
            estrelas.getChildren().add(tb);
        }
        TextArea comentario = new TextArea();
        comentario.setPromptText("Conte como foi a consulta");
        comentario.setPrefRowCount(4);
        comentario.setWrapText(true);

        VBox conteudo = new VBox(10,
                Util.label(Util.data(c.getData()) + " · " + c.getMedico().getNome(), "secao"),
                Util.label("Consulta REALIZADA. Cada consulta recebe uma única avaliação.", "dica"),
                Util.label("Nota", "rotulo"), estrelas,
                Util.label("Comentário", "rotulo"), comentario);
        conteudo.setPrefWidth(420);
        d.getDialogPane().setContent(conteudo);

        ButtonType enviar = new ButtonType("Enviar avaliação", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(enviar,
                new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE));
        d.getDialogPane().lookupButton(enviar).addEventFilter(ActionEvent.ACTION, ev -> {
            if (notas.getSelectedToggle() == null) {
                Util.erro("Escolha uma nota de 1 a 5 estrelas.");
                ev.consume();
                return;
            }
            try {
                clinica.avaliar(paciente, c, (Integer) notas.getSelectedToggle().getUserData(),
                        comentario.getText());
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
                ev.consume();          // mantém o diálogo aberto para o usuário corrigir
            }
        });

        if (d.showAndWait().filter(b -> b == enviar).isPresent()) {
            Util.info("Avaliação enviada", "Obrigado pela sua avaliação!");
            painel.irParaConsultas();
        }
    }

    // ================= contas / pagar (passo 7) =================

    private TableView<Conta> tabelaContas() {
        List<Conta> contas = new ArrayList<>(paciente.getContas());
        contas.sort(Comparator.comparing((Conta c) -> c.getConsulta().getData()).reversed());

        TableView<Conta> t = new TableView<>(FXCollections.observableArrayList(contas));
        t.getColumns().add(coluna("Consulta", c -> Util.data(c.getConsulta().getData()), 110));
        t.getColumns().add(coluna("Médico", c -> c.getConsulta().getMedico().getNome(), 210));
        t.getColumns().add(coluna("Valor", c -> Util.dinheiro(c.getValor()), 120));
        t.getColumns().add(colunaStatus("Situação", c -> c.getStatus().name(), "", 130));
        t.getColumns().add(colunaAcao("Ação", this::acaoDaConta, 210));
        ajustarAltura(t, contas.size(), "Nenhuma conta. Consultas pelo plano não geram cobrança.");
        return t;
    }

    private Node acaoDaConta(Conta conta) {
        if (conta.getStatus() == StatusPagamento.PENDENTE) {
            Button pagar = Util.botao("Pagar", "btn-acao");
            pagar.setOnAction(e -> pagar(conta));
            return pagar;
        }
        return Util.label("—", "subtitulo");
    }

    private void pagar(Conta conta) {
        Dialog<ButtonType> d = new Dialog<>();
        Util.estilizar(d);
        d.setTitle("Pagar conta");
        d.setHeaderText(null);

        ToggleGroup forma = new ToggleGroup();
        RadioButton pix = new RadioButton("Pix");
        RadioButton cartao = new RadioButton("Cartão de crédito");
        pix.setToggleGroup(forma);
        cartao.setToggleGroup(forma);
        pix.setSelected(true);

        VBox conteudo = new VBox(10,
                Util.label("Conta pendente", "secao"),
                Util.label("Consulta de " + Util.data(conta.getConsulta().getData()) + " · "
                        + conta.getConsulta().getMedico().getNome(), "subtitulo"),
                Util.label("Valor", "rotulo"),
                Util.label(Util.dinheiro(conta.getValor()), "titulo"),
                Util.label("Forma de pagamento (simulada)", "rotulo"), pix, cartao,
                Util.label("Uma conta já paga não pode ser paga novamente.", "dica"));
        conteudo.setPrefWidth(380);
        d.getDialogPane().setContent(conteudo);

        ButtonType confirmar = new ButtonType("Confirmar pagamento", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(confirmar,
                new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE));
        d.getDialogPane().lookupButton(confirmar).addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                clinica.pagar(paciente, conta);
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
                ev.consume();
            }
        });

        if (d.showAndWait().filter(b -> b == confirmar).isPresent()) {
            Util.info("Pagamento", "Pagamento registrado com sucesso.");
            painel.irParaConsultas();
        }
    }

    // ================= helpers de tabela =================

    private <T> TableColumn<T, String> coluna(String titulo, Function<T, String> texto, double largura) {
        TableColumn<T, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cd -> new ReadOnlyStringWrapper(texto.apply(cd.getValue())));
        col.setPrefWidth(largura);
        col.setSortable(false);
        return col;
    }

    /** Coluna de texto cuja cor depende do valor (classe CSS = prefixo + valor em minúsculas). */
    private <T> TableColumn<T, String> colunaStatus(String titulo, Function<T, String> texto,
                                                    String prefixoCss, double largura) {
        TableColumn<T, String> col = coluna(titulo, texto, largura);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String valor, boolean vazio) {
                super.updateItem(valor, vazio);
                getStyleClass().removeIf(s -> s.startsWith("estado-") || s.equals("pendente") || s.equals("paga"));
                if (vazio || valor == null) {
                    setText(null);
                    return;
                }
                setText(valor);
                getStyleClass().add(prefixoCss + valor.toLowerCase());
            }
        });
        return col;
    }

    private <T> TableColumn<T, Void> colunaAcao(String titulo, Function<T, Node> fabrica, double largura) {
        TableColumn<T, Void> col = new TableColumn<>(titulo);
        col.setPrefWidth(largura);
        col.setSortable(false);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Void v, boolean vazio) {
                super.updateItem(v, vazio);
                if (vazio || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                setGraphic(fabrica.apply(getTableView().getItems().get(getIndex())));
            }
        });
        return col;
    }

    private void ajustarAltura(TableView<?> t, int linhas, String textoVazio) {
        t.setPlaceholder(new Label(textoVazio));
        t.setFixedCellSize(ALTURA_LINHA);
        double h = Math.max(linhas, 1) * ALTURA_LINHA + 36;
        t.setPrefHeight(h);
        t.setMinHeight(h);
        t.setMaxHeight(h);
        // colunas fixas + a última ocupa o espaço restante (a política "constrained" ignora as larguras)
        List<? extends TableColumn<?, ?>> colunas = t.getColumns();
        double fixas = 0;
        for (int i = 0; i < colunas.size() - 1; i++) fixas += colunas.get(i).getPrefWidth();
        colunas.get(colunas.size() - 1).prefWidthProperty().bind(t.widthProperty().subtract(fixas + 20));
    }
}
