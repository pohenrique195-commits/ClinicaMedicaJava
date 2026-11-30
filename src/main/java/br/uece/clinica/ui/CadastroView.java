package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.planos.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/** Passo 2: cadastro de paciente (nome, nascimento, plano ou "Não tenho plano", CPF e senha). */
class CadastroView extends StackPane {

    private final ToggleGroup grupoPlano = new ToggleGroup();

    CadastroView(ClinicaApp app) {
        getStyleClass().add("fundo");

        TextField nome = new TextField();
        DatePicker nascimento = new DatePicker();
        Util.configurarData(nascimento);
        nascimento.setPromptText("dd/mm/aaaa");
        nascimento.setMaxWidth(Double.MAX_VALUE);
        TextField cpf = new TextField();
        cpf.setPromptText("000.000.000-00");
        PasswordField senha = new PasswordField();

        VBox planos = new VBox(8,
                opcao("Não tenho plano", "Sem mensalidade. Consultas pagas pelo valor cheio.", SemPlano::new, true),
                opcao("Standard · R$ 67,00/mês", "3 consultas gratuitas por mês.", Standard::new, false),
                opcao("Essencial · R$ 115,00/mês", "5 consultas gratuitas por mês.", Essencial::new, false),
                opcao("Premium · R$ 299,90/mês", "Consultas ilimitadas.", Premium::new, false));

        Button cadastrar = Util.botao("Cadastrar paciente", "btn-primario");
        Button voltar = Util.botao("Voltar ao login", "btn-secundario");
        cadastrar.setOnAction(e -> {
            try {
                @SuppressWarnings("unchecked")
                Supplier<Plano> fabrica = (Supplier<Plano>) grupoPlano.getSelectedToggle().getUserData();
                Paciente p = app.getClinica().cadastrarPaciente(nome.getText(), nascimento.getValue(),
                        cpf.getText(), senha.getText(), fabrica.get());
                Util.info("Cadastro concluído",
                        "Paciente cadastrado! Use o CPF " + p.getCpfFormatado() + " para entrar.");
                app.mostrarLogin(p.getCpfFormatado());
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
            }
        });
        voltar.setOnAction(e -> app.mostrarLogin());

        VBox form = new VBox(8,
                Util.label("Cadastro de paciente", "titulo"),
                Util.label("Nome completo", "rotulo"), nome,
                Util.label("Data de nascimento", "rotulo"), nascimento,
                Util.label("Plano de saúde", "rotulo"), planos,
                Util.label("CPF (será o seu usuário)", "rotulo"), cpf,
                Util.label("Senha", "rotulo"), senha,
                new HBox(10, cadastrar, voltar));
        form.getStyleClass().add("card");
        form.setPadding(new Insets(24));
        form.setMaxWidth(480);

        StackPane centro = new StackPane(form);
        centro.setPadding(new Insets(24));
        ScrollPane rolagem = new ScrollPane(centro);
        rolagem.setFitToWidth(true);
        getChildren().add(rolagem);
    }

    private RadioButton opcao(String titulo, String descricao, Supplier<Plano> fabrica, boolean selecionado) {
        RadioButton rb = new RadioButton(titulo + "\n" + descricao);
        rb.setToggleGroup(grupoPlano);
        rb.setUserData(fabrica);
        rb.setSelected(selecionado);
        rb.setMaxWidth(Double.MAX_VALUE);
        rb.getStyleClass().add("opcao-plano");
        return rb;
    }
}
