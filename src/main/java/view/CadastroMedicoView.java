package view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Clinica;
import model.Especialidade;
import model.Medico;
import model.Plano;
import util.Dialogos;
import util.Formato;
import util.UiStyles;

import java.util.EnumSet;
import java.util.Set;

public final class CadastroMedicoView {
    private CadastroMedicoView() {}

    public static Parent criar(Navegador nav) {
        TextField nome = UiStyles.input("");
        VBox cNome = UiStyles.campo("Nome completo", nome);

        ComboBox<Especialidade> esp = UiStyles.combo();
        esp.getItems().addAll(Especialidade.values());
        esp.getSelectionModel().selectFirst();
        Label ajuda = UiStyles.muted("O limite diário de consultas segue a regra da especialidade.");
        VBox cEsp = new VBox(5, UiStyles.rotulo("Especialidade"), esp, ajuda);
        TextField valor = UiStyles.input("R$ 0,00");
        VBox cValor = UiStyles.campo("Valor-base da consulta particular", valor);
        cValor.setMinWidth(300);
        cValor.setPrefWidth(300);
        HBox.setHgrow(cEsp, Priority.ALWAYS);
        cEsp.setMaxWidth(Double.MAX_VALUE);
        HBox linha2 = new HBox(18, cEsp, cValor);

        // Planos atendidos: cartões com CheckBox
        HBox planos = new HBox(14);
        CheckBox[] checks = new CheckBox[Plano.values().length];
        for (Plano p : Plano.values()) {
            if (!p.temPlano()) continue;
            CheckBox cb = new CheckBox();
            cb.setUserData(p);
            checks[p.ordinal()] = cb;
            HBox cartao = UiStyles.cartaoOpcao(cb, cb.selectedProperty(), UiStyles.tituloDescricao(p.nome,
                    Formato.moeda(p.mensalidade) + "/mês · " + p.resumoLimite()));
            HBox.setHgrow(cartao, Priority.ALWAYS);
            cartao.setPrefWidth(1);
            planos.getChildren().add(cartao);
        }

        TextField usuario = UiStyles.input("");
        PasswordField senha = UiStyles.senha();
        VBox cu = UiStyles.campo("Usuário", usuario);
        VBox cs = UiStyles.campo("Senha", senha);
        HBox linhaCred = new HBox(18, cu, cs);
        cu.prefWidthProperty().bind(linhaCred.widthProperty().divide(2));
        cs.prefWidthProperty().bind(linhaCred.widthProperty().divide(2));

        Button cadastrar = UiStyles.primario("Cadastrar médico");
        Button voltar = UiStyles.outline("Voltar ao login");
        voltar.setOnAction(e -> nav.irLogin());
        cadastrar.setOnAction(e -> {
            double v = Formato.lerMoeda(valor.getText());
            Set<Plano> atendidos = EnumSet.noneOf(Plano.class);
            for (CheckBox cb : checks) if (cb != null && cb.isSelected()) atendidos.add((Plano) cb.getUserData());
            if (nome.getText().isBlank()) { Dialogos.erro("Informe o nome completo."); return; }
            if (v <= 0) { Dialogos.erro("Informe o valor-base da consulta particular (ex.: 180,00)."); return; }
            if (usuario.getText().isBlank() || senha.getText().isBlank()) { Dialogos.erro("Informe usuário e senha."); return; }
            if (Clinica.get().usuarioExiste(usuario.getText())) { Dialogos.erro("Este usuário já existe."); return; }
            Clinica.get().cadastrar(new Medico(nome.getText().trim(), esp.getValue(), v, atendidos,
                    usuario.getText().trim(), senha.getText()));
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
