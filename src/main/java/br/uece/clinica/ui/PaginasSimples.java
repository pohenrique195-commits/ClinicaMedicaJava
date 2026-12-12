package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.model.planos.Plano;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.scene.Node;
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

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Páginas menores: prontuário, notificações, pacientes do médico e "Meus dados". */
final class PaginasSimples {
    private PaginasSimples() {}

    // ---------- Paciente ----------
    static Node prontuario(Paciente p) {
        VBox raiz = new VBox(14);
        List<Prontuario> registros = p.getHistorico().stream()
                .sorted(Comparator.comparing(Prontuario::getData).reversed()).toList();
        if (registros.isEmpty()) raiz.getChildren().add(UiStyles.muted("Você ainda não possui registros no prontuário."));
        for (Prontuario r : registros) {
            VBox c = UiStyles.card();
            c.setSpacing(4);
            c.getChildren().add(UiStyles.titulo(Formato.data(r.getData()) + " \u00B7 " + r.getMedico().getNome(), 17));
            c.getChildren().add(UiStyles.badge(r.getMedico().getEspecialidade().getNome()));
            c.getChildren().add(UiStyles.divisor());
            linha(c, "Sintomas", r.getSintomas());
            linha(c, "Diagnóstico", r.getDiagnostico());
            linha(c, "Tratamento", r.getTratamento());
            linha(c, "Medicamentos", r.getMedicamentos());
            linha(c, "Exames solicitados", r.getExames());
            linha(c, "Observações", r.getObservacao());
            raiz.getChildren().add(c);
        }
        return raiz;
    }

    private static void linha(VBox c, String rot, String valor) {
        if (valor == null || valor.isBlank()) return;
        Label r = UiStyles.rotulo(rot);
        r.setMinWidth(150);
        Label v = UiStyles.quebra(UiStyles.texto(valor));
        HBox h = new HBox(12, r, v);
        h.setPadding(new Insets(4, 0, 0, 0));
        c.getChildren().add(h);
    }

    static Node notificacoes(Clinica clinica, Paciente p) {
        VBox raiz = new VBox(12);
        List<Mensagem> lista = clinica.notificacoesDoPaciente(p);
        if (lista.isEmpty()) raiz.getChildren().add(UiStyles.muted("Sem notificações."));
        for (Mensagem n : lista) {
            VBox c = UiStyles.card();
            c.setSpacing(6);
            if (!n.isLida()) c.getChildren().add(UiStyles.badge("NOVA"));
            c.getChildren().add(UiStyles.quebra(UiStyles.negrito(n.getTitulo())));
            c.getChildren().add(UiStyles.quebra(UiStyles.texto(n.getTexto())));
            c.getChildren().add(UiStyles.muted(Formato.data(n.getData())));
            raiz.getChildren().add(c);
        }
        // marcadas como lidas ao abrir a página; o contador do menu atualiza na próxima navegação
        clinica.marcarTodasNotificacoesComoLidas(p);
        return raiz;
    }

    static Node dadosPaciente(Navegador nav, Paciente p) {
        TextField nome = UiStyles.input("");
        nome.setText(p.getNome());
        Label cpf = UiStyles.texto(p.getCpfFormatado());
        Label nascimento = UiStyles.texto(Formato.data(p.getNascimento()) + " (" + p.getIdade() + " anos)");
        ComboBox<Plano> plano = UiStyles.combo();
        plano.setConverter(Catalogo.conversorPlano());
        plano.getItems().addAll(Catalogo.planos());
        plano.setValue(Catalogo.daLista(p.getPlano()));
        PasswordField senhaAtual = UiStyles.senha();
        senhaAtual.setPromptText("Só para trocar a senha");
        PasswordField novaSenha = UiStyles.senha();
        novaSenha.setPromptText("Deixe em branco para manter");

        Button salvar = UiStyles.primario("Salvar alterações");
        salvar.setOnAction(e -> {
            try {
                boolean mudou = nav.clinica().atualizarDados(p, p, nome.getText(), plano.getValue());
                if (!novaSenha.getText().isBlank()) {
                    nav.clinica().alterarSenha(p, p, senhaAtual.getText(), novaSenha.getText());
                    mudou = true;
                }
                Dialogos.info("Meus dados", mudou ? "Dados atualizados." : "Nenhuma alteração a salvar.");
                nav.irPaciente(Navegador.PaginaPaciente.DADOS);
            } catch (ClinicaException ex) {
                Dialogos.erro(ex.getMessage());
            }
        });

        VBox c = UiStyles.card();
        c.setSpacing(14);
        c.setMaxWidth(560);
        c.getChildren().addAll(UiStyles.titulo("Dados cadastrais", 19), UiStyles.campo("Nome completo", nome),
                UiStyles.campo("CPF", cpf), UiStyles.campo("Data de nascimento", nascimento),
                UiStyles.campo("Plano de saúde", plano),
                UiStyles.campo("Senha atual", senhaAtual), UiStyles.campo("Nova senha", novaSenha),
                UiStyles.acoes(salvar));
        return c;
    }

    // ---------- Médico ----------
    static Node pacientesDoMedico(Clinica clinica, Medico m) {
        double[] cols = {28, 12, 22, 18, 20};
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Pacientes atendidos", 19),
                UiStyles.linha(cols, UiStyles.rotulo("Nome"), UiStyles.rotulo("Idade"), UiStyles.rotulo("Plano"),
                        UiStyles.rotulo("Consultas"), UiStyles.rotulo("Última realizada")),
                UiStyles.divisor());
        List<Paciente> pacientes = clinica.pacientesDoMedico(m, "");
        if (pacientes.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhum paciente ainda."));
        for (int i = 0; i < pacientes.size(); i++) {
            Paciente p = pacientes.get(i);
            List<Consulta> doMedico = p.getConsultas().stream()
                    .filter(k -> k.getMedico().getCRM().equals(m.getCRM()) && k.getEstado() != StatusConsulta.CANCELADA)
                    .toList();
            String ultima = doMedico.stream().filter(k -> k.getEstado() == StatusConsulta.REALIZADA)
                    .map(Consulta::getData).max(Comparator.naturalOrder()).map(Formato::data).orElse("-");
            c.getChildren().add(UiStyles.linha(cols, UiStyles.texto(p.getNome()), UiStyles.texto(p.getIdade() + " anos"),
                    UiStyles.acoes(p.getPlano().temCobertura() ? UiStyles.badge(p.getPlano().getNome()) : UiStyles.badgeNeutro("Sem plano")),
                    UiStyles.texto(String.valueOf(doMedico.size())), UiStyles.texto(ultima)));
            if (i < pacientes.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    /** Somente leitura: o sistema ainda não tem como alterar os dados de um médico já cadastrado. */
    static Node dadosMedico(Medico m) {
        HBox planos = new HBox(12);
        for (Plano pl : Catalogo.planosComCobertura()) {
            CheckBox cb = new CheckBox();
            cb.setSelected(m.getPlanosAtendidos().contains(Planos.de(pl)));
            cb.setDisable(true);
            HBox cartao = UiStyles.cartaoOpcao(cb, cb.selectedProperty(),
                    UiStyles.tituloDescricao(pl.getNome(), Catalogo.resumoLimite(pl)));
            HBox.setHgrow(cartao, Priority.ALWAYS);
            cartao.setPrefWidth(1);
            planos.getChildren().add(cartao);
        }
        int limite = m.getEspecialidade().getLimiteDiario();
        VBox c = UiStyles.card();
        c.setSpacing(14);
        c.setMaxWidth(680);
        c.getChildren().addAll(UiStyles.titulo("Dados cadastrais", 19),
                UiStyles.campo("Nome completo", UiStyles.texto(m.getNome())),
                UiStyles.campo("CRM", UiStyles.texto(m.getCRM())),
                UiStyles.campo("Especialidade", UiStyles.muted(m.getEspecialidade().getNome()
                        + " \u00B7 limite diário de " + limite + (limite == 1 ? " consulta" : " consultas"))),
                UiStyles.campo("Valor da consulta particular", UiStyles.texto(Formato.moeda(m.getValorConsulta()))),
                UiStyles.rotulo("Planos de saúde que atende"), planos);
        return c;
    }
}
