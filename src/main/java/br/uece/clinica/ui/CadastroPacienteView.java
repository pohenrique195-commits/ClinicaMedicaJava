package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.planos.Plano;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import br.uece.clinica.util.Catalogo;
import br.uece.clinica.util.Dialogos;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.time.LocalDate;
import java.util.List;

public final class CadastroPacienteView {
    private CadastroPacienteView() {}

    public static Parent criar(Navegador nav) {
        TextField nome = UiStyles.input("");
        DatePicker nascimento = UiStyles.dataPicker(null, null, LocalDate.now().minusDays(1));
        nascimento.setPrefWidth(150);
        nascimento.setMinWidth(150);
        HBox.setHgrow(nome, Priority.ALWAYS);
        VBox colNome = UiStyles.campo("Nome completo", nome);
        HBox.setHgrow(colNome, Priority.ALWAYS);
        HBox linha1 = new HBox(18, colNome, UiStyles.campo("Data de nascimento", nascimento));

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
        List<Plano> opcoes = Catalogo.planos();
        for (int i = 0; i < opcoes.size(); i++) {
            Plano p = opcoes.get(i);
            RadioButton rb = new RadioButton();
            rb.setToggleGroup(grupo);
            rb.setUserData(p);
            HBox cartao = UiStyles.cartaoOpcao(rb, rb.selectedProperty(),
                    UiStyles.tituloDescricao(Catalogo.tituloComPreco(p), Catalogo.descricao(p)));
            planos.add(cartao, i % 2, i / 2);
            if (i == 0) rb.setSelected(true);
        }

        TextField cpf = UiStyles.input("000.000.000-00");
        PasswordField senha = UiStyles.senha();
        VBox cu = UiStyles.campo("CPF", cpf);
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
            LocalDate nasc = Formato.lerData(nascimento.getEditor().getText());
            if (nasc == null) { Dialogos.erro("Informe a data de nascimento no formato dd/mm/aaaa."); return; }
            Plano plano = (Plano) grupo.getSelectedToggle().getUserData();
            try {
                nav.clinica().cadastrarPaciente(nome.getText(), nasc, cpf.getText(), senha.getText(), plano);
            } catch (ClinicaException ex) {
                Dialogos.erro(ex.getMessage());
                return;
            }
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
