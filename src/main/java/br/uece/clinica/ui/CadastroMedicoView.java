package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Cardiologia;
import br.uece.clinica.model.especialidades.Dermatologia;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.especialidades.Neurologia;
import br.uece.clinica.model.especialidades.Nutricao;
import br.uece.clinica.model.especialidades.Pediatria;
import br.uece.clinica.model.especialidades.Psicologia;
import br.uece.clinica.model.especialidades.Psiquiatria;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

class CadastroMedicoView extends StackPane {
    CadastroMedicoView(ClinicaApp app) {
        getStyleClass().add("fundo");

        TextField nome = new TextField();

        ComboBox<Especialidade> especialidade = new ComboBox<>();
        especialidade.getItems().addAll(new Cardiologia(), new Pediatria(), new Neurologia(), new Nutricao(),
                new Psicologia(), new Psiquiatria(), new Dermatologia());
        especialidade.setConverter(new StringConverter<>() {
            @Override public String toString(Especialidade e) { return e == null ? "" : e.getNome(); }
            @Override public Especialidade fromString(String s) { return null; }
        });
        especialidade.getSelectionModel().selectFirst();
        especialidade.setMaxWidth(Double.MAX_VALUE);
        Label limite = Util.label("", "dica");

        TextField valor = new TextField();
        valor.setPromptText("R$ 0,00");

        CheckBox standard = new CheckBox("Standard · R$ 67,00/mês · 3 consultas");
        CheckBox essencial = new CheckBox("Essencial · R$ 115,00/mês · 5 consultas");
        CheckBox premium = new CheckBox("Premium · R$ 299,90/mês · ilimitado");
        VBox planos = new VBox(6, standard, essencial, premium);

        Runnable atualizarRegras = () -> {
            Especialidade atual = especialidade.getValue();
            limite.setText(textoRegras(atual));
            atualizarPlano(standard, atual, Planos.STANDARD);
            atualizarPlano(essencial, atual, Planos.ESSENCIAL);
            atualizarPlano(premium, atual, Planos.PREMIUM);
        };
        especialidade.valueProperty().addListener((o, antiga, nova) -> atualizarRegras.run());
        atualizarRegras.run();

        TextField crm = new TextField();
        crm.setPromptText("CRM/CE 00000");
        PasswordField senha = new PasswordField();

        Button cadastrar = Util.botao("Cadastrar médico", "btn-primario");
        Button voltar = Util.botao("Voltar ao login", "btn-secundario");
        cadastrar.setOnAction(e -> {
            double base;
            try {
                base = lerValor(valor.getText());
            } catch (NumberFormatException ex) {
                Util.erro("Informe o valor-base da consulta particular, por exemplo 150,00.");
                return;
            }
            List<Planos> escolhidos = new ArrayList<>();
            if (standard.isSelected()) escolhidos.add(Planos.STANDARD);
            if (essencial.isSelected()) escolhidos.add(Planos.ESSENCIAL);
            if (premium.isSelected()) escolhidos.add(Planos.PREMIUM);
            try {
                Medico m = app.getClinica().cadastrarMedico(nome.getText(), crm.getText(),
                        especialidade.getValue(), escolhidos, base, senha.getText());
                Util.info("Cadastro concluído", "Médico cadastrado! Use o CRM " + m.getCRM() + " para entrar.");
                app.mostrarLoginMedico(m.getCRM());
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
            }
        });
        voltar.setOnAction(e -> app.mostrarLoginMedico(""));

        VBox form = new VBox(8,
                Util.label("Cadastro de médico", "titulo"),
                Util.label("Nome completo", "rotulo"), nome,
                Util.label("Especialidade", "rotulo"), especialidade, limite,
                Util.label("Valor-base da consulta particular", "rotulo"), valor,
                Util.label("Planos de saúde que atende (marque um ou mais)", "rotulo"), planos,
                Util.label("CRM (será o seu usuário)", "rotulo"), crm,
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

    private static void atualizarPlano(CheckBox caixa, Especialidade e, Planos plano) {
        boolean aceita = e != null && e.aceitaPlano(plano);
        caixa.setDisable(!aceita);
        if (!aceita) caixa.setSelected(false);
    }

    private static String textoRegras(Especialidade e) {
        if (e == null) return "";
        int limite = e.getLimiteDiario();
        StringBuilder t = new StringBuilder("O limite diário de consultas segue a regra da especialidade: até ")
                .append(limite).append(limite == 1 ? " consulta" : " consultas").append(" por dia.");
        List<String> recusados = new ArrayList<>();
        for (Planos p : Planos.values()) if (!e.aceitaPlano(p)) recusados.add(p.getNome());
        if (recusados.size() == 1) t.append(" Não atende o plano ").append(recusados.get(0)).append(".");
        if (recusados.size() > 1) {
            String ultimo = recusados.remove(recusados.size() - 1);
            t.append(" Não atende os planos ").append(String.join(", ", recusados)).append(" e ").append(ultimo).append(".");
        }
        if (!e.getRestricao().isEmpty()) t.append(" Atende ").append(e.getRestricao()).append(".");
        return t.toString();
    }

    private static double lerValor(String texto) {
        String t = texto == null ? "" : texto.replace("R$", "").trim();
        if (t.contains(",")) t = t.replace(".", "").replace(",", ".");
        double v = Double.parseDouble(t);
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new NumberFormatException();
        return v;
    }
}
