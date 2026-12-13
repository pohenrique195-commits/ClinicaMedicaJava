package br.uece.clinica.util;

import javafx.beans.property.BooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

/** Design system da clínica: cores, tipografia e fábricas de componentes estilizados via setStyle. */
public final class UiStyles {
    public static final String PETROLEO = "#0F4C42";
    public static final String PRIMARIA = "#0E7466";
    public static final String PRIMARIA_HOVER = "#0B5F54";
    public static final String FUNDO = "#F3F7F6";
    public static final String BORDA = "#DCE3E2";
    public static final String TEXTO = "#1A2322";
    public static final String TEXTO2 = "#5F6D6B";
    public static final String MENTA = "#E5F3F0";
    public static final String MENTA_SUAVE = "#EEF6F4";
    public static final String ALERTA_BG = "#FDF4E7";
    public static final String ALERTA_BORDA = "#C87A32";
    public static final String ALERTA_TEXTO = "#8A4B12";
    public static final String ESTRELA = "#C86D1F";
    public static final String FONTE = "-fx-font-family: \"Segoe UI\", \"Inter\", \"System\";";

    private UiStyles() {}

    /** Estilo base aplicado ao nó raiz de cada tela (fonte e tamanho herdados pelos filhos). */
    public static void raiz(Region r) {
        r.setStyle(FONTE + " -fx-font-size: 14px; -fx-background-color: " + FUNDO + ";");
    }

    // ---------- Textos ----------
    public static Label texto(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + TEXTO + "; -fx-font-size: 14px;");
        return l;
    }

    public static Label muted(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + TEXTO2 + "; -fx-font-size: 14px;");
        return l;
    }

    public static Label titulo(String s, int tamanho) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + TEXTO + "; -fx-font-weight: bold; -fx-font-size: " + tamanho + "px;");
        return l;
    }

    public static Label negrito(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + TEXTO + "; -fx-font-weight: bold; -fx-font-size: 15px;");
        return l;
    }

    public static Label rotulo(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + TEXTO2 + "; -fx-font-size: 13px;");
        return l;
    }

    public static Label quebra(Label l) {
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    public static Region espacador() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Region divisor() {
        Region r = new Region();
        r.setMinHeight(1);
        r.setPrefHeight(1);
        r.setMaxHeight(1);
        r.setStyle("-fx-background-color: #E6ECEB;");
        return r;
    }

    // ---------- Cartões e caixas ----------
    public static VBox card() {
        VBox c = new VBox(10);
        c.setPadding(new Insets(20));
        c.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + BORDA + "; -fx-border-width: 1;");
        c.setEffect(sombra());
        return c;
    }

    public static void destacarCard(Region c, boolean destaque) {
        c.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + (destaque ? PRIMARIA : BORDA) + "; -fx-border-width: " + (destaque ? "1.5" : "1") + ";");
    }

    public static VBox caixaAlerta(String titulo, String texto) {
        VBox b = new VBox(4);
        b.setPadding(new Insets(14, 16, 14, 16));
        b.setStyle("-fx-background-color: " + ALERTA_BG + "; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + ALERTA_BORDA + "; -fx-border-width: 1.5;");
        Label t = new Label(titulo);
        t.setStyle("-fx-text-fill: " + TEXTO + "; -fx-font-weight: bold; -fx-font-size: 17px;");
        Label d = quebra(new Label(texto));
        d.setStyle("-fx-text-fill: " + TEXTO2 + "; -fx-font-size: 14px;");
        b.getChildren().addAll(t, d);
        return b;
    }

    public static HBox caixaInfo(Node conteudo) {
        HBox b = new HBox(conteudo);
        b.setPadding(new Insets(14, 16, 14, 16));
        b.setStyle("-fx-background-color: " + MENTA_SUAVE + "; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + PRIMARIA + "; -fx-border-width: 1.5;");
        return b;
    }

    // ---------- Badges ----------
    public static Label badge(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-background-color: " + MENTA + "; -fx-text-fill: " + PRIMARIA + "; -fx-background-radius: 20; "
                + "-fx-padding: 3 12 3 12; -fx-font-size: 12.5px;");
        return l;
    }

    public static Label badgeAlerta(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-background-color: " + ALERTA_BG + "; -fx-text-fill: " + ALERTA_TEXTO + "; -fx-background-radius: 20; "
                + "-fx-padding: 3 12 3 12; -fx-font-size: 12.5px;");
        return l;
    }

    public static Label badgeNeutro(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-background-color: #ECEFEF; -fx-text-fill: " + TEXTO2 + "; -fx-background-radius: 20; "
                + "-fx-padding: 3 12 3 12; -fx-font-size: 12.5px;");
        return l;
    }

    // ---------- Botões ----------
    private static final String BTN_BASE = "-fx-background-radius: 6; -fx-border-radius: 6; -fx-font-size: 14px; "
            + "-fx-padding: 10 18 10 18; -fx-cursor: hand; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;";

    public static Button primario(String s) { return botao(s, true, false); }

    public static Button outline(String s) { return botao(s, false, false); }

    /** Variantes menores, para uso dentro de linhas de tabela. */
    public static Button primarioCompacto(String s) { return botao(s, true, true); }

    public static Button outlineCompacto(String s) { return botao(s, false, true); }

    private static Button botao(String s, boolean primario, boolean compacto) {
        Button b = new Button(s);
        b.setMinWidth(Region.USE_PREF_SIZE); // nunca truncar o texto do botão
        String base = BTN_BASE + (compacto ? "-fx-padding: 7 14 7 14;" : "");
        String normal = primario
                ? base + "-fx-background-color: " + PRIMARIA + "; -fx-text-fill: white; -fx-border-color: " + PRIMARIA + ";"
                : base + "-fx-background-color: white; -fx-text-fill: " + PRIMARIA + "; -fx-border-color: " + PRIMARIA + ";";
        String hover = primario
                ? base + "-fx-background-color: " + PRIMARIA_HOVER + "; -fx-text-fill: white; -fx-border-color: " + PRIMARIA_HOVER + ";"
                : base + "-fx-background-color: " + MENTA_SUAVE + "; -fx-text-fill: " + PRIMARIA + "; -fx-border-color: " + PRIMARIA + ";";
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    public static DropShadow sombra() {
        return new DropShadow(8, 0, 2, Color.rgb(15, 76, 66, 0.07));
    }

    public static <T extends Region> T larguraTotal(T r) {
        r.setMaxWidth(Double.MAX_VALUE);
        return r;
    }

    /** Item do menu lateral; o ativo recebe fundo primário e cantos arredondados. */
    public static Button itemMenu(String s, boolean ativo) {
        Button b = new Button(s);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        String base = "-fx-text-fill: white; -fx-font-size: 15px; -fx-padding: 12 16 12 16; -fx-background-radius: 8; "
                + "-fx-cursor: hand; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-background-color: ";
        String normal = base + (ativo ? PRIMARIA : "transparent") + ";";
        b.setStyle(normal);
        if (!ativo) {
            b.setOnMouseEntered(e -> b.setStyle(base + "rgba(255,255,255,0.09);"));
            b.setOnMouseExited(e -> b.setStyle(normal));
        }
        return b;
    }

    // ---------- Campos ----------
    private static final String INPUT_FOCUS_OFF = "-fx-background-color: white; -fx-background-radius: 6; -fx-border-radius: 6; "
            + "-fx-border-color: " + BORDA + "; -fx-border-width: 1; -fx-padding: 10 12 10 12; -fx-font-size: 14px; "
            + "-fx-text-fill: " + TEXTO + "; -fx-prompt-text-fill: #9AA7A5; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;";
    private static final String INPUT_FOCUS_ON = INPUT_FOCUS_OFF.replace("-fx-border-color: " + BORDA, "-fx-border-color: " + PRIMARIA);

    public static void estilizarInput(TextInputControl t) {
        t.setStyle(INPUT_FOCUS_OFF);
        t.focusedProperty().addListener((o, a, f) -> t.setStyle(f ? INPUT_FOCUS_ON : INPUT_FOCUS_OFF));
    }

    public static TextField input(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        estilizarInput(t);
        return t;
    }

    public static PasswordField senha() {
        PasswordField t = new PasswordField();
        estilizarInput(t);
        return t;
    }

    public static TextArea area(int linhas) {
        TextArea t = new TextArea();
        t.setPrefRowCount(linhas);
        t.setWrapText(true);
        t.setStyle("-fx-background-color: white; -fx-background-insets: 0; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + BORDA
                + "; -fx-font-size: 14px; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; "
                + "-fx-control-inner-background: white; -fx-text-fill: " + TEXTO + ";");
        // remove a borda interna do ScrollPane embutido no TextArea (evita a linha dupla no topo)
        t.skinProperty().addListener((o, a, sk) -> javafx.application.Platform.runLater(() -> {
            Node sp = t.lookup(".scroll-pane");
            if (sp != null) sp.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0; -fx-border-color: transparent;");
            Node vp = t.lookup(".viewport");
            if (vp != null) vp.setStyle("-fx-background-color: transparent;");
            Node ct = t.lookup(".content");
            if (ct != null) ct.setStyle("-fx-background-color: white; -fx-background-insets: 0; -fx-background-radius: 6;");
        }));
        return t;
    }

    /** Campo de data com calendário (DatePicker), digitável no formato dd/mm/aaaa. */
    public static DatePicker dataPicker(java.time.LocalDate inicial, java.time.LocalDate minimo, java.time.LocalDate maximo) {
        DatePicker dp = new DatePicker();
        dp.setPromptText("dd/mm/aaaa");
        dp.setMaxWidth(Double.MAX_VALUE);
        dp.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(java.time.LocalDate d) { return d == null ? "" : Formato.data(d); }
            @Override public java.time.LocalDate fromString(String s) { return Formato.lerData(s); }
        });
        dp.setDayCellFactory(v -> new DateCell() {
            @Override public void updateItem(java.time.LocalDate d, boolean vazio) {
                super.updateItem(d, vazio);
                boolean fora = !vazio && ((minimo != null && d.isBefore(minimo)) || (maximo != null && d.isAfter(maximo)));
                setDisable(fora);
                if (fora) setStyle("-fx-opacity: 0.4;");
            }
        });
        dp.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + BORDA
                + "; -fx-border-width: 1; -fx-font-size: 14px; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        dp.getEditor().setStyle("-fx-background-color: transparent; -fx-padding: 9 10 9 10; -fx-font-size: 14px;");
        dp.setValue(inicial);
        return dp;
    }

    public static <T> ComboBox<T> combo() {
        ComboBox<T> c = new ComboBox<>();
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + BORDA
                + "; -fx-border-width: 1; -fx-padding: 5 4 5 4; -fx-font-size: 14px; -fx-focus-color: transparent; "
                + "-fx-faint-focus-color: transparent;");
        return c;
    }

    /** Rótulo pequeno acima do controle. */
    public static VBox campo(String rotulo, Node controle) {
        VBox v = new VBox(5, rotulo(rotulo), controle);
        return v;
    }

    // ---------- Cartões selecionáveis (RadioButton / CheckBox) ----------
    public static VBox tituloDescricao(String titulo, String descricao) {
        Label t = negrito(titulo);
        Label d = quebra(muted(descricao));
        return new VBox(2, t, d);
    }

    public static HBox cartaoOpcao(ButtonBase controle, BooleanProperty selecionado, Node conteudo) {
        controle.setMouseTransparent(true);
        controle.setFocusTraversable(false);
        controle.setStyle("-fx-accent: " + PRIMARIA + "; -fx-mark-color: " + PRIMARIA + "; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        HBox box = new HBox(14, controle, conteudo);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(16, 18, 16, 18));
        box.setStyle(estiloOpcao(false));
        box.setStyle(estiloOpcao(selecionado.get()));
        selecionado.addListener((o, a, s) -> box.setStyle(estiloOpcao(s)));
        box.setOnMouseClicked(e -> {
            if (!box.isDisabled()) controle.fire();
        });
        box.setCursor(javafx.scene.Cursor.HAND);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private static String estiloOpcao(boolean sel) {
        return "-fx-background-color: " + (sel ? MENTA_SUAVE : "white") + "; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: " + (sel ? PRIMARIA : BORDA) + "; -fx-border-width: " + (sel ? "1.5" : "1") + ";";
    }

    // ---------- Seletor de perfil (ToggleButton) ----------
    public static ToggleButton toggleAba(String s, ToggleGroup g) {
        ToggleButton t = new ToggleButton(s);
        t.setToggleGroup(g);
        t.setMaxWidth(Double.MAX_VALUE);
        t.setStyle(estiloToggle(false));
        t.selectedProperty().addListener((o, a, sel) -> t.setStyle(estiloToggle(sel)));
        return t;
    }

    private static String estiloToggle(boolean sel) {
        return "-fx-background-radius: 6; -fx-border-radius: 6; -fx-font-size: 14px; -fx-padding: 11 18 11 18; -fx-cursor: hand; "
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-border-color: " + PRIMARIA + "; "
                + "-fx-background-color: " + (sel ? PRIMARIA : "white") + "; -fx-text-fill: " + (sel ? "white" : PRIMARIA) + ";";
    }

    // ---------- Barra de progresso feita com Region ----------
    public static StackPane barraProgresso(double proporcao) {
        StackPane trilho = new StackPane();
        trilho.setAlignment(Pos.CENTER_LEFT);
        trilho.setMinHeight(20);
        trilho.setPrefHeight(20);
        trilho.setMaxHeight(20);
        trilho.setStyle("-fx-background-color: #E5E9EB; -fx-background-radius: 10;");
        Region preench = new Region();
        preench.setMinHeight(20);
        preench.setMaxHeight(20);
        preench.setStyle("-fx-background-color: " + PRIMARIA + "; -fx-background-radius: 10;");
        StackPane.setAlignment(preench, Pos.CENTER_LEFT);
        double p = Math.max(0, Math.min(1, proporcao));
        trilho.widthProperty().addListener((o, a, w) -> {
            double largura = Math.max(p > 0 ? 20 : 0, w.doubleValue() * p);
            preench.setMinWidth(largura);
            preench.setPrefWidth(largura);
            preench.setMaxWidth(largura);
        });
        trilho.getChildren().add(preench);
        return trilho;
    }

    // ---------- Tabelas simples (linhas de GridPane com colunas percentuais) ----------
    public static GridPane linha(double[] pct, Node... celulas) {
        GridPane g = new GridPane();
        g.setHgap(12);
        for (double p : pct) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(p);
            g.getColumnConstraints().add(c);
        }
        for (int i = 0; i < celulas.length; i++) {
            Node n = celulas[i];
            g.add(n, i, 0);
            GridPane.setValignment(n, javafx.geometry.VPos.CENTER);
        }
        g.setPadding(new Insets(9, 0, 9, 0));
        return g;
    }

    /** Botões que quebram de linha quando falta espaço, em vez de truncar. */
    public static FlowPane botoes(Node... nos) {
        FlowPane f = new FlowPane(8, 8, nos);
        f.setAlignment(Pos.CENTER_LEFT);
        return f;
    }

    public static HBox acoes(Node... nos) {
        HBox h = new HBox(8, nos);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    // ---------- Páginas sem sidebar ----------
    public static Parent paginaCentral(Region card) {
        card.setMaxWidth(900);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane sp = new StackPane(card);
        sp.setAlignment(Pos.TOP_CENTER);
        sp.setPadding(new Insets(36));
        sp.setStyle("-fx-background-color: " + FUNDO + ";");
        ScrollPane sc = new ScrollPane(sp);
        sc.setFitToWidth(true);
        sc.setFitToHeight(true);
        sc.setStyle("-fx-background-color: transparent; -fx-background: " + FUNDO + "; -fx-border-color: transparent;");
        VBox raiz = new VBox(sc);
        VBox.setVgrow(sc, Priority.ALWAYS);
        raiz(raiz);
        return raiz;
    }
}
