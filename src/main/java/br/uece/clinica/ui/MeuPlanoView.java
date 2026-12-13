package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Conta;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.StringConverter;
import br.uece.clinica.util.Catalogo;
import br.uece.clinica.util.Dialogos;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

/** Paciente: Meu plano, com os 4 estados visuais (sem plano, Standard, Essencial, Premium). */
final class MeuPlanoView {
    private final Navegador nav;
    private final Paciente p;
    private final Clinica clinica;
    private final YearMonth mes = YearMonth.now();

    MeuPlanoView(Navegador nav, Paciente p) {
        this.nav = nav;
        this.p = p;
        this.clinica = nav.clinica();
    }

    Node construir() {
        VBox raiz = new VBox(18);
        boolean tem = p.getPlano().temCobertura();
        if (!tem) {
            raiz.getChildren().add(UiStyles.caixaAlerta("Você não possui plano de saúde",
                    "Agende quantas consultas quiser. Todas são cobradas pelo valor cheio do médico."));
        }
        VBox esq = new VBox(16);
        HBox.setHgrow(esq, Priority.ALWAYS);
        if (tem) esq.getChildren().add(cartaoPlano());
        else esq.getChildren().addAll(cartaoAgendamentos(), cartaoPlanos());

        HBox colunas = new HBox(18, esq, cartaoAgendar());
        colunas.setFillHeight(false);
        colunas.setAlignment(Pos.TOP_LEFT);
        raiz.getChildren().add(colunas);
        if (tem) raiz.getChildren().add(cartaoProximas());
        return raiz;
    }

    // ---------- Sem plano ----------
    private Node cartaoAgendamentos() {
        VBox c = UiStyles.card();
        c.setSpacing(2);
        long noMes = p.getConsultas().stream().filter(k -> k.getEstado() != StatusConsulta.CANCELADA
                && YearMonth.from(k.getData()).equals(mes)).count();
        double total = p.getContas().stream().filter(k -> !k.isPaga()).mapToDouble(Conta::getValor).sum();
        c.getChildren().addAll(UiStyles.muted("Agendamentos"), UiStyles.titulo("Sem limite", 34),
                UiStyles.quebra(UiStyles.muted(noMes + (noMes == 1 ? " consulta" : " consultas") + " em "
                        + Formato.mesAno(mes) + " \u00B7 total a pagar " + Formato.moeda(total))));
        return c;
    }

    private Node cartaoPlanos() {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Conheça os planos", 19), UiStyles.divisor());
        List<Plano> oferta = Catalogo.planosComCobertura();
        for (int i = 0; i < oferta.size(); i++) {
            Plano pl = oferta.get(i);
            Button b = UiStyles.outlineCompacto("Contratar");
            b.setOnAction(e -> {
                if (Dialogos.confirmar("Contratar o plano " + Catalogo.tituloComPreco(pl) + "?")) {
                    mudarPlano(pl);
                }
            });
            Label nome = UiStyles.texto(pl.getNome());
            nome.setMinWidth(90);
            nome.setPrefWidth(90);
            Label resumo = UiStyles.quebra(UiStyles.muted(Formato.moeda(pl.getPreco()) + " \u00B7 "
                    + (Catalogo.ilimitado(pl) ? "ilimitado" : pl.getLimiteConsultas() + "/mês")));
            HBox.setHgrow(resumo, Priority.ALWAYS);
            resumo.setMaxWidth(Double.MAX_VALUE);
            HBox linha = new HBox(10, nome, resumo, b);
            linha.setAlignment(Pos.CENTER_LEFT);
            linha.setPadding(new Insets(9, 0, 9, 0));
            c.getChildren().add(linha);
            if (i < oferta.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    private void mudarPlano(Plano novo) {
        try {
            clinica.atualizarDados(p, p, p.getNome(), novo);
        } catch (ClinicaException ex) {
            Dialogos.erro(ex.getMessage());
        }
        nav.irPaciente(Navegador.PaginaPaciente.PLANO);
    }

    // ---------- Com plano ----------
    private Node cartaoPlano() {
        Plano pl = p.getPlano();
        boolean ilimitado = Catalogo.ilimitado(pl);
        int usadas = p.consultasPlanoUsadasNoMes(mes);
        int rest = p.consultasPlanoDisponiveis(mes);
        int limite = pl.getLimiteConsultas();

        VBox c = UiStyles.card();
        UiStyles.destacarCard(c, true);
        c.setSpacing(8);
        c.setPadding(new Insets(22));
        String grande = ilimitado ? "Ilimitado" : usadas + " de " + limite + " usadas";
        String nota = ilimitado
                ? "Sem limite mensal. " + usadas + (usadas == 1 ? " consulta" : " consultas") + " pelo plano em "
                + Formato.mesAno(mes) + "."
                : (rest == 1 ? "Resta 1 consulta gratuita." : "Restam " + rest + " consultas gratuitas.")
                + " Após o limite, as consultas são cobradas como particulares.";
        double prop = ilimitado ? 1 : (double) usadas / limite;
        c.getChildren().addAll(UiStyles.badge("PLANO " + pl.getNome().toUpperCase()),
                UiStyles.quebra(UiStyles.titulo(Formato.moeda(pl.getPreco()) + "/mês", 34)),
                UiStyles.quebra(UiStyles.muted("Consultas gratuitas em " + Formato.mesAno(mes))),
                UiStyles.quebra(UiStyles.titulo(grande, 38)), UiStyles.barraProgresso(prop), UiStyles.quebra(UiStyles.muted(nota)));
        c.setEffect(UiStyles.sombra());
        return c;
    }

    private Node cartaoProximas() {
        double[] cols = {20, 30, 50};
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Próximas consultas", 19), UiStyles.divisor());
        List<Consulta> prox = p.getConsultas().stream()
                .filter(k -> k.getEstado() == StatusConsulta.AGENDADA && !k.getData().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(Consulta::getData)).toList();
        if (prox.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhuma consulta agendada."));
        for (int i = 0; i < prox.size(); i++) {
            Consulta k = prox.get(i);
            Label b = k.isUsaPlano() ? UiStyles.badge("Coberta pelo plano")
                    : UiStyles.badgeAlerta("Particular \u00B7 " + Formato.moeda(k.getValor())
                    + " \u00B7 conta gerada após o atendimento");
            HBox bb = UiStyles.acoes(b);
            c.getChildren().add(UiStyles.linha(cols, UiStyles.texto(Formato.data(k.getData())),
                    UiStyles.texto(k.getMedico().getNome()), bb));
            if (i < prox.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    // ---------- Agendar nova consulta (todos os estados) ----------
    private Node cartaoAgendar() {
        boolean tem = p.getPlano().temCobertura();
        VBox c = UiStyles.card();
        c.setSpacing(12);
        c.setMinWidth(370);
        c.setPrefWidth(380);
        c.setMaxWidth(380);

        ComboBox<Medico> combo = UiStyles.combo();
        combo.getItems().addAll(clinica.buscarMedicos("", p, true));
        combo.setConverter(new StringConverter<>() {
            @Override public String toString(Medico m) { return m == null ? "" : m.getNome(); }
            @Override public Medico fromString(String s) { return null; }
        });
        combo.getSelectionModel().selectFirst();
        DatePicker data = UiStyles.dataPicker(LocalDate.now().plusDays(1), LocalDate.now(), null);
        Button agendar = UiStyles.larguraTotal(UiStyles.primario("Agendar"));

        c.getChildren().addAll(UiStyles.titulo("Agendar nova consulta", 19),
                UiStyles.campo("Médico", combo), UiStyles.campo("Data", data));

        if (!tem) {
            Label info = UiStyles.quebra(UiStyles.texto(""));
            Runnable atualizar = () -> {
                Medico m = combo.getValue();
                info.setText("Consulta particular: " + Formato.moeda(m == null ? 0 : m.getValorConsulta())
                        + " (valor cheio, conta gerada após o atendimento)");
            };
            combo.valueProperty().addListener((o, a, b) -> atualizar.run());
            atualizar.run();
            c.getChildren().addAll(UiStyles.caixaInfo(info), agendar);
            agendar.setOnAction(e -> agendar(combo.getValue(), data.getEditor().getText(), false));
            return c;
        }

        ToggleGroup g = new ToggleGroup();
        RadioButton rbPlano = new RadioButton();
        RadioButton rbPart = new RadioButton();
        rbPlano.setToggleGroup(g);
        rbPart.setToggleGroup(g);
        Text detPlano = new Text();
        HBox opPlano = UiStyles.cartaoOpcao(rbPlano, rbPlano.selectedProperty(), fluxo("Usar o plano ", detPlano));
        Text detPart = new Text();
        HBox opPart = UiStyles.cartaoOpcao(rbPart, rbPart.selectedProperty(), fluxo("Consulta particular ", detPart));

        Runnable atualizar = () -> {
            Medico m = combo.getValue();
            LocalDate d = Formato.lerData(data.getEditor().getText());
            YearMonth ym = d == null ? mes : YearMonth.from(d);
            detPart.setText("(" + Formato.moeda(m == null ? 0 : m.getValorConsulta()) + ", conta após o atendimento)");
            boolean atende = m != null && m.atende(p.getPlano());
            int rest = p.consultasPlanoDisponiveis(ym);
            boolean pode = atende && rest > 0;
            if (!atende) detPlano.setText("(médico não atende seu plano)");
            else if (Catalogo.ilimitado(p.getPlano())) detPlano.setText("(sem limite)");
            else if (rest == 0) detPlano.setText("(limite do mês atingido)");
            else detPlano.setText("(restam " + rest + " de " + p.getPlano().getLimiteConsultas() + ")");
            opPlano.setDisable(!pode);
            opPlano.setOpacity(pode ? 1 : 0.55);
            if (pode) rbPlano.setSelected(true);
            else rbPart.setSelected(true);
        };
        combo.valueProperty().addListener((o, a, b) -> atualizar.run());
        data.getEditor().textProperty().addListener((o, a, b) -> atualizar.run());
        atualizar.run();
        c.getChildren().addAll(opPlano, opPart, agendar);
        agendar.setOnAction(e -> agendar(combo.getValue(), data.getEditor().getText(), rbPlano.isSelected()));
        return c;
    }

    private static TextFlow fluxo(String principal, Text detalhe) {
        Text t = new Text(principal);
        t.setStyle("-fx-font-size: 15px; -fx-fill: " + UiStyles.TEXTO + ";");
        detalhe.setStyle("-fx-font-size: 13.5px; -fx-fill: " + UiStyles.TEXTO2 + ";");
        TextFlow f = new TextFlow(t, detalhe);
        HBox.setHgrow(f, Priority.ALWAYS);
        return f;
    }

    private void agendar(Medico m, String texto, boolean usarPlano) {
        if (m == null) { Dialogos.erro("Selecione um médico."); return; }
        LocalDate d = Formato.lerData(texto);
        try {
            Consulta k = clinica.agendar(p, m, d, usarPlano);
            Dialogos.info("Agendamento confirmado", "Consulta com " + m.getNome() + " em " + Formato.data(k.getData()) + ".\n"
                    + (k.isUsaPlano() ? "Coberta pelo plano."
                    : "Consulta particular de " + Formato.moeda(k.getValor()) + " (a conta é gerada após o atendimento)."));
            nav.irPaciente(Navegador.PaginaPaciente.PLANO);
        } catch (ClinicaException ex) {
            Dialogos.erro(ex.getMessage());
        }
    }
}
