package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import model.Clinica;
import model.Consulta;
import model.Medico;
import model.Prontuario;
import util.Dialogos;
import util.Formato;
import util.UiStyles;

import java.time.LocalDate;
import java.util.List;

/** Médico: agenda do dia, histórico do paciente e registro de prontuário. */
final class AtendimentoView {
    private final Navegador nav;
    private final Medico medico;
    private final Clinica clinica = Clinica.get();

    private LocalDate dia = LocalDate.of(2026, 11, 20);
    private Consulta selecionada;
    private final VBox esquerda = new VBox(16);
    private final VBox direita = UiStyles.card();

    AtendimentoView(Navegador nav, Medico medico) {
        this.nav = nav;
        this.medico = medico;
    }

    Node construir() {
        esquerda.setMinWidth(320);
        esquerda.setPrefWidth(340);
        esquerda.setMaxWidth(380);
        direita.setSpacing(14);
        HBox.setHgrow(direita, Priority.ALWAYS);
        HBox colunas = new HBox(18, esquerda, direita);
        colunas.setFillHeight(false);
        render();
        return colunas;
    }

    private void render() {
        List<Consulta> lista = clinica.doMedico(medico, dia);
        if (selecionada == null || !lista.contains(selecionada)) {
            selecionada = lista.stream().filter(c -> c.estado == Consulta.Estado.AGENDADA).findFirst()
                    .orElse(lista.isEmpty() ? null : lista.get(0));
        }
        esquerda.getChildren().setAll(cartaoAgenda(lista));
        if (selecionada != null) esquerda.getChildren().add(cartaoHistorico());
        renderProntuario();
    }

    private Node cartaoAgenda(List<Consulta> lista) {
        VBox c = UiStyles.card();
        c.setSpacing(0);
        TextField campo = UiStyles.input("dd/mm/aaaa");
        campo.setText(Formato.data(dia));
        campo.setPrefWidth(112);
        campo.setMaxWidth(112);
        campo.setStyle(campo.getStyle() + " -fx-padding: 6 10 6 10;");
        campo.setOnAction(e -> {
            LocalDate d = Formato.lerData(campo.getText());
            if (d == null) { Dialogos.erro("Informe uma data válida (dd/mm/aaaa)."); return; }
            dia = d;
            selecionada = null;
            render();
        });
        Label titulo = UiStyles.titulo("Agenda de " + Formato.diaMes(dia), 20);
        titulo.setMinWidth(Region.USE_PREF_SIZE);
        int lim = medico.especialidade.limiteDiario;
        Label sub = UiStyles.muted(lista.size() + (lista.size() == 1 ? " consulta" : " consultas") + ", limite " + lim);
        sub.setMinWidth(Region.USE_PREF_SIZE);
        HBox subLinha = new HBox(sub, UiStyles.espacador(), campo);
        subLinha.setAlignment(Pos.CENTER_LEFT);
        subLinha.setPadding(new Insets(2, 0, 8, 0));
        c.getChildren().addAll(titulo, subLinha, UiStyles.divisor());
        if (lista.isEmpty()) {
            Label vazio = UiStyles.muted("Nenhuma consulta nesta data.");
            vazio.setPadding(new Insets(12, 0, 4, 0));
            c.getChildren().add(vazio);
        }
        for (int i = 0; i < lista.size(); i++) {
            Consulta k = lista.get(i);
            Label nome = UiStyles.texto(k.paciente.nome);
            nome.setStyle(nome.getStyle() + " -fx-font-size: 15px;");
            Label badge = k.estado == Consulta.Estado.REALIZADA ? UiStyles.badge("REALIZADA") : UiStyles.badge("AGENDADA");
            HBox linha = new HBox(nome, UiStyles.espacador(), badge);
            linha.setAlignment(Pos.CENTER_LEFT);
            linha.setPadding(new Insets(11, 8, 11, 8));
            linha.setCursor(Cursor.HAND);
            if (k == selecionada)
                linha.setStyle("-fx-background-color: " + UiStyles.MENTA_SUAVE + "; -fx-background-radius: 6;");
            linha.setOnMouseClicked(e -> {
                selecionada = k;
                render();
            });
            c.getChildren().add(linha);
            if (i < lista.size() - 1) c.getChildren().add(UiStyles.divisor());
        }
        return c;
    }

    private Node cartaoHistorico() {
        VBox c = UiStyles.card();
        c.setSpacing(10);
        c.getChildren().add(UiStyles.titulo("Histórico de " + selecionada.paciente.nome, 20));
        List<Prontuario> regs = selecionada.paciente.prontuarios.stream().filter(r -> r.medico == medico).toList();
        if (regs.isEmpty()) c.getChildren().add(UiStyles.muted("Sem registros anteriores."));
        for (Prontuario r : regs) c.getChildren().add(UiStyles.quebra(UiStyles.muted(r.resumo())));
        return c;
    }

    private void renderProntuario() {
        direita.getChildren().clear();
        if (selecionada == null) {
            direita.getChildren().add(UiStyles.muted("Nenhuma consulta selecionada. Escolha uma data com consultas agendadas."));
            return;
        }
        Consulta k = selecionada;
        String plano = k.paciente.plano.temPlano() ? "Plano " + k.paciente.plano.nome : "Sem plano";
        direita.getChildren().add(UiStyles.quebra(UiStyles.titulo("Paciente: " + k.paciente.nome + " · " + k.paciente.idade + " anos · " + plano, 19)));

        String[] nomes = {"Sintomas", "Diagnóstico", "Tratamento", "Medicamentos", "Exames solicitados", "Observações"};
        TextArea[] areas = new TextArea[6];
        GridPane grade = new GridPane();
        grade.setHgap(14);
        grade.setVgap(12);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            grade.getColumnConstraints().add(cc);
        }
        for (int i = 0; i < 6; i++) {
            areas[i] = UiStyles.area(3);
            grade.add(UiStyles.campo(nomes[i], areas[i]), i % 2, i / 2);
        }
        direita.getChildren().add(grade);

        if (k.estado == Consulta.Estado.REALIZADA) {
            Prontuario r = k.prontuario;
            if (r != null) {
                String[] vals = {r.sintomas, r.diagnostico, r.tratamento, r.medicamentos, r.exames, r.observacoes};
                for (int i = 0; i < 6; i++) areas[i].setText(vals[i]);
            }
            for (TextArea a : areas) a.setEditable(false);
            direita.getChildren().add(UiStyles.badge("Consulta já realizada — prontuário registrado"));
            return;
        }

        Button realizar = UiStyles.primario("Registrar e realizar consulta");
        Button cancelar = UiStyles.outline("Cancelar consulta");
        realizar.setOnAction(e -> {
            if (areas[1].getText().isBlank()) { Dialogos.erro("Informe ao menos o diagnóstico."); return; }
            Prontuario pr = new Prontuario(k.data, medico, areas[0].getText().trim(), areas[1].getText().trim(),
                    areas[2].getText().trim(), areas[3].getText().trim(), areas[4].getText().trim(), areas[5].getText().trim());
            clinica.realizar(k, pr);
            Dialogos.info("Consulta realizada", "Prontuário registrado para " + k.paciente.nome + ".");
            render();
        });
        cancelar.setOnAction(e -> {
            if (!Dialogos.confirmar("Cancelar a consulta de " + k.paciente.nome + "?")) return;
            Consulta promovida = clinica.cancelar(k);
            if (promovida != null)
                Dialogos.info("Lista de espera", promovida.paciente.nome + " foi promovido(a) da lista de espera para esta vaga.");
            selecionada = null;
            render();
        });
        direita.getChildren().add(UiStyles.botoes(realizar, cancelar));
    }
}
