package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Paciente;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Passo 1: login (aba Paciente). A aba Médico fica desativada nesta etapa. */
class LoginView extends StackPane {

    LoginView(ClinicaApp app, String cpfInicial) {
        getStyleClass().add("fundo");

        TextField cpf = new TextField(cpfInicial);
        cpf.setPromptText("000.000.000-00");
        PasswordField senha = new PasswordField();
        Button entrar = Util.botao("Entrar", "btn-primario");
        entrar.setMaxWidth(Double.MAX_VALUE);
        entrar.setDefaultButton(true);
        Button cadastrar = Util.botao("Cadastrar paciente", "link");

        entrar.setOnAction(e -> {
            try {
                Paciente p = app.getClinica().loginPaciente(cpf.getText(), senha.getText());
                app.entrar(p);
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
                senha.clear();
                senha.requestFocus();
            }
        });
        cadastrar.setOnAction(e -> app.mostrarCadastro());

        VBox formPaciente = new VBox(8,
                Util.label("CPF (seu usuário)", "rotulo"), cpf,
                Util.label("Senha", "rotulo"), senha,
                entrar,
                Util.label("Demonstração: CPF 111.111.111-11 · senha 1234", "dica"));
        formPaciente.setPadding(new Insets(16, 0, 0, 0));

        Tab abaPaciente = new Tab("Paciente", formPaciente);
        Tab abaMedico = new Tab("Médico", new VBox(Util.label("Área do médico em desenvolvimento.", "subtitulo")));
        abaPaciente.setClosable(false);
        abaMedico.setClosable(false);
        abaMedico.setDisable(true);
        TabPane abas = new TabPane(abaPaciente, abaMedico);

        HBox rodape = new HBox(6, Util.label("Primeiro acesso?", "subtitulo"), cadastrar);
        rodape.setAlignment(Pos.CENTER);

        VBox cartao = Util.card(
                Util.label("Clínica NOME", "titulo"),
                Util.label("Agende consultas, acompanhe seu prontuário e suas contas.", "subtitulo"),
                abas, rodape);
        cartao.setMaxWidth(420);
        cartao.setMaxHeight(Region.USE_PREF_SIZE);
        cartao.setSpacing(12);
        cartao.setPadding(new Insets(28));

        setAlignment(Pos.CENTER);
        getChildren().add(cartao);
    }
}
