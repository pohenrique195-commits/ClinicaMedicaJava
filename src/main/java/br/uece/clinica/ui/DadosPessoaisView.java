package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.planos.Essencial;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.model.planos.Premium;
import br.uece.clinica.model.planos.SemPlano;
import br.uece.clinica.model.planos.Standard;
import br.uece.clinica.service.Clinica;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

class DadosPessoaisView extends VBox {
    private final PainelView painel;
    private final Clinica clinica;
    private final Paciente paciente;
    private final ToggleGroup grupoPlano = new ToggleGroup();

    DadosPessoaisView(PainelView painel) {
        super(14);
        this.painel = painel;
        this.clinica = painel.clinica();
        this.paciente = painel.paciente();

        getChildren().add(Util.label("Meus dados", "titulo"));
        getChildren().add(Util.label("Só você pode alterar estes dados. O CPF é o seu usuário e, junto com a "
                + "data de nascimento, não pode ser mudado.", "subtitulo"));
        getChildren().addAll(cartaoDados(), cartaoSenha());
    }

    private VBox cartaoDados() {
        TextField nome = new TextField(paciente.getNome());

        VBox planos = new VBox(8);
        for (Plano opcao : new Plano[]{new SemPlano(), new Standard(), new Essencial(), new Premium()}) {
            planos.getChildren().add(opcaoDePlano(opcao));
        }

        Button salvar = Util.botao("Salvar alterações", "btn-primario");
        salvar.setOnAction(e -> salvarDados(nome.getText()));

        VBox card = Util.card(
                Util.label("Dados cadastrais", "secao"),
                Util.label("CPF: " + paciente.getCpfFormatado() + "  ·  Nascimento: "
                        + Util.data(paciente.getNascimento()), "dica"),
                Util.label("Nome completo", "rotulo"), nome,
                Util.label("Plano de saúde", "rotulo"), planos,
                salvar);
        card.setMaxWidth(520);
        return card;
    }

    private RadioButton opcaoDePlano(Plano plano) {
        String titulo = plano.temCobertura()
                ? plano.getNome() + " · " + Util.dinheiro(plano.getPreco()) + "/mês"
                : plano.getNome();
        String descricao;
        if (!plano.temCobertura()) descricao = "Sem mensalidade. Consultas pagas pelo valor cheio.";
        else if (plano.getLimiteConsultas() == Integer.MAX_VALUE) descricao = "Consultas ilimitadas.";
        else descricao = plano.getLimiteConsultas() + " consultas gratuitas por mês.";

        RadioButton rb = new RadioButton(titulo + "\n" + descricao);
        rb.setToggleGroup(grupoPlano);
        rb.setUserData(plano);
        rb.setSelected(plano.getNome().equals(paciente.getPlano().getNome()));
        rb.setMaxWidth(Double.MAX_VALUE);
        rb.getStyleClass().add("opcao-plano");
        return rb;
    }

    private void salvarDados(String nome) {
        Plano escolhido = (Plano) grupoPlano.getSelectedToggle().getUserData();
        boolean trocaDePlano = !escolhido.getNome().equals(paciente.getPlano().getNome());
        if (trocaDePlano && !Util.confirmar("Trocar o seu plano para \"" + escolhido.getNome() + "\"?")) return;
        try {
            boolean mudou = clinica.atualizarDados(paciente, paciente, nome, escolhido);
            painel.atualizarTopo();
            Util.info("Meus dados", mudou ? "Seus dados foram atualizados." : "Nenhuma alteração para salvar.");
            painel.irParaDados();
        } catch (ClinicaException ex) {
            Util.erro(ex.getMessage());
        }
    }

    private VBox cartaoSenha() {
        PasswordField atual = new PasswordField();
        PasswordField nova = new PasswordField();
        PasswordField confirmacao = new PasswordField();

        Button alterar = Util.botao("Alterar senha", "btn-primario");
        alterar.setOnAction(e -> {
            if (!nova.getText().equals(confirmacao.getText())) {
                Util.erro("A confirmação não confere com a nova senha.");
                return;
            }
            try {
                clinica.alterarSenha(paciente, paciente, atual.getText(), nova.getText());
                Util.info("Senha alterada", "Sua senha foi alterada com sucesso.");
                painel.irParaDados();
            } catch (ClinicaException ex) {
                Util.erro(ex.getMessage());
            }
        });

        VBox card = Util.card(
                Util.label("Alterar senha", "secao"),
                Util.label("Senha atual", "rotulo"), atual,
                Util.label("Nova senha (mínimo de 4 caracteres)", "rotulo"), nova,
                Util.label("Confirmar nova senha", "rotulo"), confirmacao,
                alterar);
        card.setMaxWidth(520);
        return card;
    }
}
