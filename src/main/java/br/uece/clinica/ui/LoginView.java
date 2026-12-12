package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import br.uece.clinica.util.Marca;
import br.uece.clinica.util.UiStyles;

public final class LoginView {
    private LoginView() {}

    public static Parent criar(Navegador nav) {
        // ----- Esquerda: painel de marca -----
        Label marca = new Label(Marca.NOME);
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

        Label rotuloUsuario = UiStyles.rotulo("CPF");
        TextField usuario = UiStyles.input("000.000.000-00");
        VBox campoUsuario = new VBox(5, rotuloUsuario, usuario);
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
        tPaciente.selectedProperty().addListener((o, a, sel) -> {
            cadastro.setText(sel ? "Primeiro acesso? Cadastrar paciente" : "Primeiro acesso? Cadastrar médico");
            rotuloUsuario.setText(sel ? "CPF" : "CRM");
            usuario.setPromptText(sel ? "000.000.000-00" : "CRM/CE 00000");
            usuario.clear();
            erro.setVisible(false);
            erro.setManaged(false);
        });
        cadastro.setOnAction(e -> {
            if (tPaciente.isSelected()) nav.irCadastroPaciente();
            else nav.irCadastroMedico();
        });

        Runnable acaoEntrar = () -> {
            Clinica c = nav.clinica();
            try {
                Object pessoa = tPaciente.isSelected()
                        ? c.loginPaciente(usuario.getText(), senha.getText())
                        : c.loginMedico(usuario.getText(), senha.getText());
                nav.entrar(pessoa);
            } catch (ClinicaException ex) {
                erro.setText(ex.getMessage());
                erro.setVisible(true);
                erro.setManaged(true);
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
                campoUsuario, UiStyles.campo("Senha", senha), erro, entrar, cadastro);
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
