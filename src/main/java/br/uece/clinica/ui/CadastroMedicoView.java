package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.planos.Plano;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import br.uece.clinica.util.Catalogo;
import br.uece.clinica.util.Dialogos;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.util.ArrayList;
import java.util.List;

public final class CadastroMedicoView {
    private CadastroMedicoView() {}

    public static Parent criar(Navegador nav) {
        TextField nome = UiStyles.input("");
        VBox cNome = UiStyles.campo("Nome completo", nome);

        ComboBox<Especialidade> esp = UiStyles.combo();
        esp.setConverter(Catalogo.conversorEspecialidade());
        esp.getItems().addAll(Catalogo.especialidades());
        Label ajuda = UiStyles.muted("");
        VBox cEsp = new VBox(5, UiStyles.rotulo("Especialidade"), esp, ajuda);

        TextField valor = UiStyles.input("R$ 0,00");
        VBox cValor = UiStyles.campo("Valor-base da consulta particular", valor);
        cValor.setMinWidth(300);
        cValor.setPrefWidth(300);
        HBox.setHgrow(cEsp, Priority.ALWAYS);
        cEsp.setMaxWidth(Double.MAX_VALUE);
        HBox linha2 = new HBox(18, cEsp, cValor);

        // Planos atendidos: cartões com CheckBox (alguns não valem para certas especialidades)
        HBox planos = new HBox(14);
        List<CheckBox> checks = new ArrayList<>();
        List<HBox> cartoes = new ArrayList<>();
        for (Plano p : Catalogo.planosComCobertura()) {
            CheckBox cb = new CheckBox();
            cb.setUserData(Planos.de(p));
            HBox cartao = UiStyles.cartaoOpcao(cb, cb.selectedProperty(), UiStyles.tituloDescricao(p.getNome(),
                    Formato.moeda(p.getPreco()) + "/mês \u00B7 " + Catalogo.resumoLimite(p)));
            HBox.setHgrow(cartao, Priority.ALWAYS);
            cartao.setPrefWidth(1);
            planos.getChildren().add(cartao);
            checks.add(cb);
            cartoes.add(cartao);
        }
        esp.valueProperty().addListener((o, a, e) -> {
            if (e == null) return;
            String limite = e.getLimiteDiario() + (e.getLimiteDiario() == 1 ? " consulta" : " consultas") + " por dia";
            ajuda.setText("Limite diário: " + limite + (e.getRestricao().isEmpty() ? "." : " \u00B7 " + e.getRestricao() + "."));
            for (int i = 0; i < checks.size(); i++) {
                boolean aceita = e.aceitaPlano((Planos) checks.get(i).getUserData());
                cartoes.get(i).setDisable(!aceita);
                cartoes.get(i).setOpacity(aceita ? 1 : 0.55);
                if (!aceita) checks.get(i).setSelected(false);
            }
        });
        esp.getSelectionModel().selectFirst();

        TextField crm = UiStyles.input("CRM/CE 00000");
        PasswordField senha = UiStyles.senha();
        VBox cu = UiStyles.campo("CRM", crm);
        VBox cs = UiStyles.campo("Senha", senha);
        HBox linhaCred = new HBox(18, cu, cs);
        cu.prefWidthProperty().bind(linhaCred.widthProperty().divide(2));
        cs.prefWidthProperty().bind(linhaCred.widthProperty().divide(2));

        Button cadastrar = UiStyles.primario("Cadastrar médico");
        Button voltar = UiStyles.outline("Voltar ao login");
        voltar.setOnAction(e -> nav.irLogin());
        cadastrar.setOnAction(e -> {
            double v = Formato.lerMoeda(valor.getText());
            List<Planos> atendidos = new ArrayList<>();
            for (CheckBox cb : checks) if (cb.isSelected()) atendidos.add((Planos) cb.getUserData());
            if (v <= 0) { Dialogos.erro("Informe o valor-base da consulta particular (ex.: 180,00)."); return; }
            try {
                nav.clinica().cadastrarMedico(nome.getText(), crm.getText(), esp.getValue(), atendidos, v, senha.getText());
            } catch (ClinicaException ex) {
                Dialogos.erro(ex.getMessage());
                return;
            }
            Dialogos.info("Cadastro concluído", "Médico cadastrado. Faça login para continuar.");
            nav.irLogin();
        });

        VBox card = UiStyles.card();
        card.setSpacing(14);
        card.setPadding(new Insets(24));
        card.getChildren().addAll(UiStyles.titulo("Cadastro de médico", 26), cNome, linha2,
                UiStyles.rotulo("Planos de saúde que atende (marque um ou mais)"), planos, linhaCred,
                UiStyles.acoes(cadastrar, voltar));
        return UiStyles.paginaCentral(card);
    }
}
