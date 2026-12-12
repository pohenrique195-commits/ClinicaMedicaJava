package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.StringConverter;
import model.Clinica;
import model.Consulta;
import model.Medico;
import model.Paciente;
import model.Plano;
import util.Dialogos;
import util.Formato;
import util.UiStyles;

import java.time.LocalDate;
import java.util.List;

/** Paciente: Meu plano, com os 4 estados visuais (sem plano, Standard, Essencial, Premium). */
final class MeuPlanoView {
    private final Navegador nav;
    private final Paciente p;
    private final Clinica clinica = Clinica.get();

    MeuPlanoView(Navegador nav, Paciente p) {
        this.nav = nav;
        this.p = p;
    }

    Node construir() {
        VBox raiz = new VBox(18);
        boolean tem = p.plano.temPlano();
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
        long nov = clinica.doPaciente(p).stream().filter(k -> k.estado != Consulta.Estado.CANCELADA
                && java.time.YearMonth.from(k.data).equals(Clinica.MES)).count();
        double total = clinica.doPaciente(p).stream().filter(k -> k.geraConta() && !k.paga).mapToDouble(Consulta::valor).sum();
        c.getChildren().addAll(UiStyles.muted("Agendamentos"), UiStyles.titulo("Sem limite", 34),
                UiStyles.quebra(UiStyles.muted(nov + " consultas em novembro/2026 · total a pagar " + Formato.moeda(total))));
        return c;
    }

    private Node cartaoPlanos() {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Conheça os planos", 19), UiStyles.divisor());
        Plano[] oferta = {Plano.STANDARD, Plano.ESSENCIAL, Plano.PREMIUM};
        for (int i = 0; i < oferta.length; i++) {
            Plano pl = oferta[i];
            Button b = UiStyles.outlineCompacto("Contratar");
            b.setOnAction(e -> {
                if (Dialogos.confirmar("Contratar o plano " + pl.tituloComPreco() + "?")) {
                    clinica.mudarPlano(p, pl);
                    nav.irPaciente(Navegador.PaginaPaciente.PLANO);
                }
            });
            Label nome = UiStyles.texto(pl.nome);
            nome.setMinWidth(90);
            nome.setPrefWidth(90);
            Label resumo = UiStyles.quebra(UiStyles.muted(Formato.moeda(pl.mensalidade) + " · "
                    + (pl.ilimitado() ? "ilimitado" : pl.limite + "/mês")));
            HBox.setHgrow(resumo, Priority.ALWAYS);
            resumo.setMaxWidth(Double.MAX_VALUE);
            HBox linha = new HBox(10, nome, resumo, b);
            linha.setAlignment(Pos.CENTER_LEFT);
            linha.setPadding(new Insets(9, 0, 9, 0));
            c.getChildren().add(linha);
            if (i < oferta.length - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    // ---------- Com plano ----------
    private Node cartaoPlano() {
        int usadas = clinica.usadasNoMes(p);
        int rest = clinica.restantes(p);
        Plano pl = p.plano;
        VBox c = UiStyles.card();
        UiStyles.destacarCard(c, true);
        c.setSpacing(8);
        c.setPadding(new Insets(22));
        String grande = pl.ilimitado() ? "Ilimitado" : usadas + " de " + pl.limite + " usadas";
        String nota = pl.ilimitado()
                ? "Sem limite mensal. " + usadas + " consultas realizadas em novembro/2026."
                : (rest == 1 ? "Resta 1 consulta gratuita." : "Restam " + rest + " consultas gratuitas.")
                + " Após o limite, as consultas são cobradas como particulares.";
        double prop = pl.ilimitado() ? 1 : (double) usadas / pl.limite;
        c.getChildren().addAll(UiStyles.badge("PLANO " + pl.nome.toUpperCase()),
                UiStyles.quebra(UiStyles.titulo(Formato.moeda(pl.mensalidade) + "/mês", 34)),
                UiStyles.quebra(UiStyles.muted("Consultas gratuitas em novembro/2026")),
                UiStyles.quebra(UiStyles.titulo(grande, 38)), UiStyles.barraProgresso(prop), UiStyles.quebra(UiStyles.muted(nota)));
        c.setEffect(UiStyles.sombra());
        return c;
    }

    private Node cartaoProximas() {
        double[] cols = {20, 30, 50};
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Próximas consultas", 19), UiStyles.divisor());
        List<Consulta> prox = clinica.doPaciente(p).stream()
                .filter(k -> k.estado == Consulta.Estado.AGENDADA && !k.data.isBefore(Clinica.HOJE))
                .sorted(java.util.Comparator.comparing((Consulta k) -> k.data)).toList();
        if (prox.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhuma consulta agendada."));
        for (int i = 0; i < prox.size(); i++) {
            Consulta k = prox.get(i);
            Label b = k.coberta ? UiStyles.badge("Coberta pelo plano")
                    : UiStyles.badgeAlerta("Particular · " + Formato.moeda(k.valor()) + " · " + (k.paga ? "paga" : "conta pendente"));
            HBox bb = UiStyles.acoes(b);
            c.getChildren().add(UiStyles.linha(cols, UiStyles.texto(Formato.data(k.data)), UiStyles.texto(k.medico.nome), bb));
            if (i < prox.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    // ---------- Agendar nova consulta (todos os estados) ----------
    private Node cartaoAgendar() {
        boolean tem = p.plano.temPlano();
        VBox c = UiStyles.card();
        c.setSpacing(12);
        c.setMinWidth(370);
        c.setPrefWidth(380);
        c.setMaxWidth(380);

        ComboBox<Medico> combo = UiStyles.combo();
        combo.getItems().addAll(clinica.buscar(p, ""));
        combo.setConverter(new StringConverter<>() {
            @Override public String toString(Medico m) { return m == null ? "" : m.nome; }
            @Override public Medico fromString(String s) { return null; }
        });
        combo.getSelectionModel().selectFirst();
        TextField data = UiStyles.input("dd/mm/aaaa");
        data.setText("27/11/2026");
        Button agendar = UiStyles.larguraTotal(UiStyles.primario("Agendar"));

        c.getChildren().addAll(UiStyles.titulo("Agendar nova consulta", 19),
                UiStyles.campo("Médico", combo), UiStyles.campo("Data", data));

        if (!tem) {
            Label info = UiStyles.quebra(UiStyles.texto(""));
            Runnable atualizar = () -> {
                Medico m = combo.getValue();
                info.setText("Consulta particular: " + Formato.moeda(m == null ? 0 : m.valorBase) + " (valor cheio, gera conta pendente)");
            };
            combo.valueProperty().addListener((o, a, b) -> atualizar.run());
            atualizar.run();
            c.getChildren().addAll(UiStyles.caixaInfo(info), agendar);
            agendar.setOnAction(e -> agendar(combo.getValue(), data.getText(), false));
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
            detPart.setText("(" + Formato.moeda(m == null ? 0 : m.valorBase) + ", gera conta)");
            boolean atende = m != null && m.atende(p.plano);
            int rest = clinica.restantes(p);
            boolean pode = atende && rest > 0;
            if (!atende) detPlano.setText("(médico não atende seu plano)");
            else if (p.plano.ilimitado()) detPlano.setText("(sem limite)");
            else if (rest == 0) detPlano.setText("(limite do mês atingido)");
            else detPlano.setText("(restam " + rest + " de " + p.plano.limite + ")");
            opPlano.setDisable(!pode);
            opPlano.setOpacity(pode ? 1 : 0.55);
            if (pode) rbPlano.setSelected(true);
            else rbPart.setSelected(true);
        };
        combo.valueProperty().addListener((o, a, b) -> atualizar.run());
        atualizar.run();

        c.getChildren().addAll(opPlano, opPart, agendar);
        agendar.setOnAction(e -> agendar(combo.getValue(), data.getText(), rbPlano.isSelected()));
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
            Dialogos.info("Agendamento confirmado", "Consulta com " + m.nome + " em " + Formato.data(k.data) + ".\n"
                    + (k.coberta ? "Coberta pelo plano." : "Consulta particular de " + Formato.moeda(k.valor()) + " (conta pendente gerada)."));
            nav.irPaciente(Navegador.PaginaPaciente.PLANO);
        } catch (IllegalStateException ex) {
            Dialogos.erro(ex.getMessage());
        }
    }
}
