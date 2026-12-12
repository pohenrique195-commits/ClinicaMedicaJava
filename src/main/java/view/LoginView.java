package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Clinica;
import util.UiStyles;

public final class LoginView {
    private LoginView() {}

    public static Parent criar(Navegador nav) {
        // ----- Esquerda: painel de marca -----
        Label marca = new Label("Clínica " + Clinica.NOME);
        marca.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 44px;");
        Label sub = new Label("Agende consultas, acompanhe seu prontuário e suas contas.");
        sub.setWrapText(true);
        sub.setMaxWidth(460);
        sub.setStyle("-fx-text-fill: " + UiStyles.MENTA + "; -fx-font-size: 19px;");
        VBox esquerda = new VBox(8, marca, sub);
        esquerda.setAlignment(Pos.BOTTOM_LEFT);
        esquerda.setPadding(new Insets(64));
        esquerda.setStyle("-fx-background-color: " + UiStyles.PETROLEO + ";");

        // ----- Direita: card de login -----
        ToggleGroup perfil = new ToggleGroup();
        ToggleButton tPaciente = UiStyles.toggleAba("Paciente", perfil);
        ToggleButton tMedico = UiStyles.toggleAba("Médico", perfil);
        tPaciente.setSelected(true);
        perfil.selectedToggleProperty().addListener((o, antigo, novo) -> {
            if (novo == null && antigo != null) antigo.setSelected(true); // sempre um perfil ativo
        });
        HBox.setHgrow(tPaciente, Priority.ALWAYS);
        HBox.setHgrow(tMedico, Priority.ALWAYS);
        HBox abas = new HBox(12, tPaciente, tMedico);

        TextField usuario = UiStyles.input("");
        PasswordField senha = UiStyles.senha();
        Label erro = UiStyles.quebra(new Label());
        erro.setStyle("-fx-text-fill: " + UiStyles.ALERTA_TEXTO + "; -fx-font-size: 13px;");
        erro.setVisible(false);
        erro.setManaged(false);

        Button entrar = UiStyles.larguraTotal(UiStyles.primario("Entrar"));
        Hyperlink cadastro = new Hyperlink("Primeiro acesso? Cadastrar paciente");
        cadastro.setStyle("-fx-text-fill: " + UiStyles.TEXTO2 + "; -fx-font-size: 14px; -fx-border-color: transparent; "
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        cadastro.setMaxWidth(Double.MAX_VALUE);
        cadastro.setAlignment(Pos.CENTER);
        tPaciente.selectedProperty().addListener((o, a, sel) ->
                cadastro.setText(sel ? "Primeiro acesso? Cadastrar paciente" : "Primeiro acesso? Cadastrar médico"));
        cadastro.setOnAction(e -> {
            if (tPaciente.isSelected()) nav.irCadastroPaciente();
            else nav.irCadastroMedico();
        });

        Runnable acaoEntrar = () -> {
            Clinica c = Clinica.get();
            Object pessoa = tPaciente.isSelected()
                    ? c.loginPaciente(usuario.getText(), senha.getText())
                    : c.loginMedico(usuario.getText(), senha.getText());
            if (pessoa == null) {
                erro.setText("Usuário ou senha inválidos.");
                erro.setVisible(true);
                erro.setManaged(true);
            } else {
                nav.entrar(pessoa);
            }
        };
        entrar.setOnAction(e -> acaoEntrar.run());
        senha.setOnAction(e -> acaoEntrar.run());
        usuario.setOnAction(e -> senha.requestFocus());

        VBox card = UiStyles.card();
        card.setSpacing(14);
        card.setPadding(new Insets(22));
        card.setMaxWidth(400);
        card.setMinWidth(400);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.getChildren().addAll(UiStyles.titulo("Entrar", 24), abas,
                UiStyles.campo("Usuário", usuario), UiStyles.campo("Senha", senha), erro, entrar, cadastro);

        StackPane direita = new StackPane(card);
        direita.setStyle("-fx-background-color: " + UiStyles.FUNDO + ";");

        HBox raiz = new HBox(esquerda, direita);
        esquerda.prefWidthProperty().bind(raiz.widthProperty().divide(2));
        direita.prefWidthProperty().bind(raiz.widthProperty().divide(2));
        esquerda.setMinWidth(0);
        direita.setMinWidth(0);
        HBox.setHgrow(esquerda, Priority.ALWAYS);
        HBox.setHgrow(direita, Priority.ALWAYS);
        raiz.setStyle(UiStyles.FONTE + " -fx-font-size: 14px;");
        return raiz;
    }
}
