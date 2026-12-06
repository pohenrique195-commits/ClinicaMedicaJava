package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

class LoginView extends StackPane {
    private static final String SUBTITULO_PACIENTE = "Agende consultas, acompanhe seu prontuário e suas contas.";
    private static final String SUBTITULO_MEDICO = "Gerencie sua agenda, seus atendimentos e seus pacientes.";

    LoginView(ClinicaApp app, String cpfInicial) {
        this(app, cpfInicial, "", false);
    }

    LoginView(ClinicaApp app, String cpfInicial, String crmInicial, boolean abrirNaAbaMedico) {
        getStyleClass().add("fundo");

        TextField cpf = new TextField(cpfInicial);
        cpf.setPromptText("000.000.000-00");
        PasswordField senhaPaciente = new PasswordField();
        Button entrarPaciente = Util.botao("Entrar", "btn-primario");
        entrarPaciente.setMaxWidth(Double.MAX_VALUE);
        Button cadastrarPaciente = Util.botao("Cadastrar paciente", "link");

        entrarPaciente.setOnAction(e -> {
            try {
                Paciente p = app.getClinica().loginPaciente(cpf.getText(), senhaPaciente.getText());
                app.entrar(p);
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
                senhaPaciente.clear();
                senhaPaciente.requestFocus();
            }
        });
        cadastrarPaciente.setOnAction(e -> app.mostrarCadastro());

        VBox formPaciente = new VBox(8,
                Util.label("CPF (seu usuário)", "rotulo"), cpf,
                Util.label("Senha", "rotulo"), senhaPaciente,
                entrarPaciente,
                Util.label("Demonstração: CPF 111.111.111-11 · senha 1234", "dica"),
                rodape("Primeiro acesso?", cadastrarPaciente));
        formPaciente.setPadding(new Insets(16, 0, 0, 0));

        TextField crm = new TextField(crmInicial);
        crm.setPromptText("CRM/CE 00000");
        PasswordField senhaMedico = new PasswordField();
        Button entrarMedico = Util.botao("Entrar", "btn-primario");
        entrarMedico.setMaxWidth(Double.MAX_VALUE);
        Button cadastrarMedico = Util.botao("Cadastrar médico", "link");

        entrarMedico.setOnAction(e -> {
            try {
                Medico m = app.getClinica().loginMedico(crm.getText(), senhaMedico.getText());
                app.entrarMedico(m);
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
                senhaMedico.clear();
                senhaMedico.requestFocus();
            }
        });
        cadastrarMedico.setOnAction(e -> app.mostrarCadastroMedico());

        VBox formMedico = new VBox(8,
                Util.label("CRM (seu usuário)", "rotulo"), crm,
                Util.label("Senha", "rotulo"), senhaMedico,
                entrarMedico,
                Util.label("Demonstração: CRM/CE 10001 · senha 1234", "dica"),
                rodape("Primeiro acesso?", cadastrarMedico));
        formMedico.setPadding(new Insets(16, 0, 0, 0));

        Tab abaPaciente = new Tab("Paciente", formPaciente);
        Tab abaMedico = new Tab("Médico", formMedico);
        abaPaciente.setClosable(false);
        abaMedico.setClosable(false);
        TabPane abas = new TabPane(abaPaciente, abaMedico);

        Label subtitulo = Util.label(SUBTITULO_PACIENTE, "subtitulo");
        abas.getSelectionModel().selectedItemProperty().addListener((o, antiga, atual) -> {
            boolean medico = atual == abaMedico;
            subtitulo.setText(medico ? SUBTITULO_MEDICO : SUBTITULO_PACIENTE);
            entrarPaciente.setDefaultButton(!medico);
            entrarMedico.setDefaultButton(medico);
        });
        if (abrirNaAbaMedico) {
            abas.getSelectionModel().select(abaMedico);
        } else {
            entrarPaciente.setDefaultButton(true);
        }

        VBox cartao = Util.card(Util.label("Clínica NOME", "titulo"), subtitulo, abas);
        cartao.setMaxWidth(420);
        cartao.setMaxHeight(Region.USE_PREF_SIZE);
        cartao.setSpacing(12);
        cartao.setPadding(new Insets(28));

        setAlignment(Pos.CENTER);
        getChildren().add(cartao);
    }

    private HBox rodape(String texto, Button link) {
        HBox caixa = new HBox(6, Util.label(texto, "subtitulo"), link);
        caixa.setAlignment(Pos.CENTER);
        return caixa;
    }
}
