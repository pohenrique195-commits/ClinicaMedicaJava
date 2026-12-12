package view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Clinica;
import model.Paciente;
import model.Plano;
import util.Dialogos;
import util.UiStyles;

public final class CadastroPacienteView {
    private CadastroPacienteView() {}

    public static Parent criar(Navegador nav) {
        TextField nome = UiStyles.input("");
        TextField idade = UiStyles.input("");
        idade.setPrefWidth(150);
        idade.setMinWidth(150);
        HBox.setHgrow(nome, Priority.ALWAYS);
        VBox colNome = UiStyles.campo("Nome completo", nome);
        HBox.setHgrow(colNome, Priority.ALWAYS);
        HBox linha1 = new HBox(18, colNome, UiStyles.campo("Idade", idade));

        // Cartões de plano (2x2) ligados a um ToggleGroup de RadioButton
        ToggleGroup grupo = new ToggleGroup();
        GridPane planos = new GridPane();
        planos.setHgap(14);
        planos.setVgap(14);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            planos.getColumnConstraints().add(cc);
        }
        RadioButton[] radios = new RadioButton[Plano.values().length];
        for (Plano p : Plano.values()) {
            RadioButton rb = new RadioButton();
            rb.setToggleGroup(grupo);
            rb.setUserData(p);
            radios[p.ordinal()] = rb;
            String titulo = p.temPlano() ? p.tituloComPreco() : p.nome;
            HBox cartao = UiStyles.cartaoOpcao(rb, rb.selectedProperty(), UiStyles.tituloDescricao(titulo, p.descricao));
            planos.add(cartao, p.ordinal() % 2, p.ordinal() / 2);
        }
        radios[Plano.NENHUM.ordinal()].setSelected(true);

        TextField usuario = UiStyles.input("");
        PasswordField senha = UiStyles.senha();
        VBox cu = UiStyles.campo("Usuário", usuario);
        VBox cs = UiStyles.campo("Senha", senha);
        HBox.setHgrow(cu, Priority.ALWAYS);
        HBox.setHgrow(cs, Priority.ALWAYS);
        cu.setMaxWidth(Double.MAX_VALUE);
        cs.setMaxWidth(Double.MAX_VALUE);
        HBox linhaCred = new HBox(18, cu, cs);
        cu.prefWidthProperty().bind(linhaCred.widthProperty().divide(2));
        cs.prefWidthProperty().bind(linhaCred.widthProperty().divide(2));

        Button cadastrar = UiStyles.primario("Cadastrar paciente");
        Button voltar = UiStyles.outline("Voltar ao login");
        voltar.setOnAction(e -> nav.irLogin());
        cadastrar.setOnAction(e -> {
            int id;
            try {
                id = Integer.parseInt(idade.getText().trim());
            } catch (NumberFormatException ex) {
                id = -1;
            }
            if (nome.getText().isBlank()) { Dialogos.erro("Informe o nome completo."); return; }
            if (id < 0 || id > 120) { Dialogos.erro("Informe uma idade válida."); return; }
            if (usuario.getText().isBlank() || senha.getText().isBlank()) { Dialogos.erro("Informe usuário e senha."); return; }
            if (Clinica.get().usuarioExiste(usuario.getText())) { Dialogos.erro("Este usuário já existe."); return; }
            Plano plano = (Plano) grupo.getSelectedToggle().getUserData();
            Clinica.get().cadastrar(new Paciente(nome.getText().trim(), id, plano, usuario.getText().trim(), senha.getText()));
            Dialogos.info("Cadastro concluído", "Paciente cadastrado. Faça login para continuar.");
            nav.irLogin();
        });

        VBox card = UiStyles.card();
        card.setSpacing(14);
        card.setPadding(new Insets(24));
        card.getChildren().addAll(UiStyles.titulo("Cadastro de paciente", 26), linha1,
                UiStyles.rotulo("Plano de saúde"), planos, linhaCred, UiStyles.acoes(cadastrar, voltar));
        return UiStyles.paginaCentral(card);
    }
}
