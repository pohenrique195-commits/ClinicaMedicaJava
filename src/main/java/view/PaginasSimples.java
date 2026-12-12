package view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;
import util.Dialogos;
import util.Formato;
import util.UiStyles;

import java.util.*;

/** Páginas menores: prontuário, notificações, pacientes do médico e "Meus dados". */
final class PaginasSimples {
    private PaginasSimples() {}

    // ---------- Paciente ----------
    static Node prontuario(Paciente p) {
        VBox raiz = new VBox(14);
        if (p.prontuarios.isEmpty()) raiz.getChildren().add(UiStyles.muted("Você ainda não possui registros no prontuário."));
        for (Prontuario r : p.prontuarios) {
            VBox c = UiStyles.card();
            c.setSpacing(4);
            c.getChildren().add(UiStyles.titulo(Formato.data(r.data) + " · " + r.medico.nome, 17));
            c.getChildren().add(UiStyles.badge(r.medico.especialidade.nome));
            c.getChildren().add(UiStyles.divisor());
            linha(c, "Sintomas", r.sintomas);
            linha(c, "Diagnóstico", r.diagnostico);
            linha(c, "Tratamento", r.tratamento);
            linha(c, "Medicamentos", r.medicamentos);
            linha(c, "Exames solicitados", r.exames);
            linha(c, "Observações", r.observacoes);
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

    static Node notificacoes(Paciente p) {
        VBox raiz = new VBox(12);
        List<Notificacao> lista = Clinica.get().notificacoesDe(p);
        if (lista.isEmpty()) raiz.getChildren().add(UiStyles.muted("Sem notificações."));
        for (Notificacao n : lista) {
            VBox c = UiStyles.card();
            c.setSpacing(6);
            if (!n.lida) c.getChildren().add(UiStyles.badge("NOVA"));
            c.getChildren().add(UiStyles.quebra(UiStyles.texto(n.texto)));
            raiz.getChildren().add(c);
            n.lida = true; // marcadas como lidas ao abrir a página; o contador do menu atualiza na próxima navegação
        }
        return raiz;
    }

    static Node dadosPaciente(Navegador nav, Paciente p) {
        TextField nome = UiStyles.input("");
        nome.setText(p.nome);
        TextField idade = UiStyles.input("");
        idade.setText(String.valueOf(p.idade));
        ComboBox<Plano> plano = UiStyles.combo();
        plano.getItems().addAll(Plano.values());
        plano.setValue(p.plano);
        PasswordField senha = UiStyles.senha();
        senha.setPromptText("Deixe em branco para manter");
        Button salvar = UiStyles.primario("Salvar alterações");
        salvar.setOnAction(e -> {
            int id;
            try {
                id = Integer.parseInt(idade.getText().trim());
            } catch (NumberFormatException ex) {
                id = -1;
            }
            if (nome.getText().isBlank() || id < 0 || id > 120) { Dialogos.erro("Verifique nome e idade."); return; }
            p.nome = nome.getText().trim();
            p.idade = id;
            if (!senha.getText().isBlank()) p.senha = senha.getText();
            if (plano.getValue() != p.plano) Clinica.get().mudarPlano(p, plano.getValue());
            Dialogos.info("Meus dados", "Dados atualizados.");
            nav.irPaciente(Navegador.PaginaPaciente.DADOS);
        });
        VBox c = UiStyles.card();
        c.setSpacing(14);
        c.setMaxWidth(560);
        c.getChildren().addAll(UiStyles.titulo("Dados cadastrais", 19), UiStyles.campo("Nome completo", nome),
                UiStyles.campo("Idade", idade), UiStyles.campo("Plano de saúde", plano),
                UiStyles.campo("Nova senha", senha), UiStyles.acoes(salvar));
        return c;
    }

    // ---------- Médico ----------
    static Node pacientesDoMedico(Medico m) {
        double[] cols = {28, 12, 22, 18, 20};
        VBox c = UiStyles.card();
        c.setSpacing(0);
        c.getChildren().addAll(UiStyles.titulo("Pacientes atendidos", 19),
                UiStyles.linha(cols, UiStyles.rotulo("Nome"), UiStyles.rotulo("Idade"), UiStyles.rotulo("Plano"),
                        UiStyles.rotulo("Consultas"), UiStyles.rotulo("Última realizada")),
                UiStyles.divisor());
        Map<Paciente, List<Consulta>> mapa = new LinkedHashMap<>();
        for (Consulta k : Clinica.get().consultas)
            if (k.medico == m && k.estado != Consulta.Estado.CANCELADA)
                mapa.computeIfAbsent(k.paciente, x -> new ArrayList<>()).add(k);
        if (mapa.isEmpty()) c.getChildren().add(UiStyles.muted("Nenhum paciente ainda."));
        int i = 0;
        for (Map.Entry<Paciente, List<Consulta>> en : mapa.entrySet()) {
            Paciente p = en.getKey();
            String ultima = en.getValue().stream().filter(k -> k.estado == Consulta.Estado.REALIZADA)
                    .map(k -> k.data).max(Comparator.naturalOrder()).map(Formato::data).orElse("—");
            c.getChildren().add(UiStyles.linha(cols, UiStyles.texto(p.nome), UiStyles.texto(p.idade + " anos"),
                    UiStyles.acoes(p.plano.temPlano() ? UiStyles.badge(p.plano.nome) : UiStyles.badgeNeutro("Sem plano")),
                    UiStyles.texto(String.valueOf(en.getValue().size())), UiStyles.texto(ultima)));
            if (++i < mapa.size()) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    static Node dadosMedico(Navegador nav, Medico m) {
        TextField nome = UiStyles.input("");
        nome.setText(m.nome);
        TextField valor = UiStyles.input("R$ 0,00");
        valor.setText(String.format(Locale.forLanguageTag("pt-BR"), "%.2f", m.valorBase));
        PasswordField senha = UiStyles.senha();
        senha.setPromptText("Deixe em branco para manter");
        HBox planos = new HBox(12);
        List<CheckBox> checks = new ArrayList<>();
        for (Plano pl : Plano.values()) {
            if (!pl.temPlano()) continue;
            CheckBox cb = new CheckBox();
            cb.setUserData(pl);
            cb.setSelected(m.planos.contains(pl));
            checks.add(cb);
            HBox cartao = UiStyles.cartaoOpcao(cb, cb.selectedProperty(), UiStyles.tituloDescricao(pl.nome, pl.resumoLimite()));
            HBox.setHgrow(cartao, Priority.ALWAYS);
            cartao.setPrefWidth(1);
            planos.getChildren().add(cartao);
        }
        Button salvar = UiStyles.primario("Salvar alterações");
        salvar.setOnAction(e -> {
            double v = Formato.lerMoeda(valor.getText());
            if (nome.getText().isBlank() || v <= 0) { Dialogos.erro("Verifique nome e valor-base."); return; }
            m.nome = nome.getText().trim();
            m.valorBase = v;
            m.planos.clear();
            for (CheckBox cb : checks) if (cb.isSelected()) m.planos.add((Plano) cb.getUserData());
            if (!senha.getText().isBlank()) m.senha = senha.getText();
            Dialogos.info("Meus dados", "Dados atualizados.");
            nav.irMedico(Navegador.PaginaMedico.DADOS);
        });
        VBox c = UiStyles.card();
        c.setSpacing(14);
        c.setMaxWidth(680);
        c.getChildren().addAll(UiStyles.titulo("Dados cadastrais", 19), UiStyles.campo("Nome completo", nome),
                UiStyles.campo("Especialidade", UiStyles.muted(m.especialidade.nome + " · limite diário de " + m.especialidade.limiteDiario + " consultas")),
                UiStyles.campo("Valor-base da consulta particular", valor),
                UiStyles.rotulo("Planos de saúde que atende"), planos,
                UiStyles.campo("Nova senha", senha), UiStyles.acoes(salvar));
        return c;
    }
}
