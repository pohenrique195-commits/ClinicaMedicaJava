package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.model.Prontuario;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import br.uece.clinica.util.Dialogos;
import br.uece.clinica.util.Catalogo;
import br.uece.clinica.util.Formato;
import br.uece.clinica.util.UiStyles;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Médico: agenda do dia, histórico do paciente e registro de prontuário. */
final class AtendimentoView {
    private final Navegador nav;
    private final Medico medico;
    private final Clinica clinica;
    private LocalDate dia = LocalDate.now();
    private Consulta selecionada;

    private final VBox esquerda = new VBox(16);
    private final VBox direita = UiStyles.card();

    AtendimentoView(Navegador nav, Medico medico) {
        this.nav = nav;
        this.medico = medico;
        this.clinica = nav.clinica();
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

    private static boolean mesma(Consulta a, Consulta b) {
        return a != null && b != null && a.getId().equals(b.getId());
    }

    private void render() {
        List<Consulta> lista = clinica.consultasDoDia(medico, dia);
        Consulta atual = selecionada;
        selecionada = lista.stream().filter(c -> mesma(c, atual)).findFirst().orElse(null);
        if (selecionada == null) {
            selecionada = lista.stream().filter(c -> c.getEstado() == StatusConsulta.AGENDADA).findFirst()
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
        int lim = clinica.limiteDiario(medico);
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
            Label nome = UiStyles.texto(k.getPaciente().getNome());
            nome.setStyle(nome.getStyle() + " -fx-font-size: 15px;");
            Label badge = k.getEstado() == StatusConsulta.REALIZADA ? UiStyles.badge("REALIZADA") : UiStyles.badge("AGENDADA");
            HBox linha = new HBox(nome, UiStyles.espacador(), badge);
            linha.setAlignment(Pos.CENTER_LEFT);
            linha.setPadding(new Insets(11, 8, 11, 8));
            linha.setCursor(Cursor.HAND);
            if (mesma(k, selecionada))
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
        Paciente paciente = selecionada.getPaciente();
        VBox c = UiStyles.card();
        c.setSpacing(10);
        c.getChildren().add(UiStyles.titulo("Histórico de " + paciente.getNome(), 20));
        List<Prontuario> regs;
        try {
            regs = clinica.atendimentosDoMedico(medico, paciente);
        } catch (ClinicaException ex) {
            regs = List.of();
        }
        if (regs.isEmpty()) c.getChildren().add(UiStyles.muted("Sem registros anteriores."));
        for (Prontuario r : regs) c.getChildren().add(UiStyles.quebra(UiStyles.muted(Catalogo.resumo(r))));
        return c;
    }

    private void renderProntuario() {
        direita.getChildren().clear();
        if (selecionada == null) {
            direita.getChildren().add(UiStyles.muted("Nenhuma consulta selecionada. Escolha uma data com consultas agendadas."));
            return;
        }
        Consulta k = selecionada;
        Paciente paciente = k.getPaciente();
        String plano = paciente.getPlano().temCobertura() ? "Plano " + paciente.getPlano().getNome() : "Sem plano";
        direita.getChildren().add(UiStyles.quebra(UiStyles.titulo("Paciente: " + paciente.getNome() + " \u00B7 "
                + paciente.getIdade() + " anos \u00B7 " + plano, 19)));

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

        if (k.getEstado() == StatusConsulta.REALIZADA) {
            Prontuario r = k.getProntuario();
            if (r != null) {
                String[] vals = {r.getSintomas(), r.getDiagnostico(), r.getTratamento(), r.getMedicamentos(),
                        r.getExames(), r.getObservacao()};
                for (int i = 0; i < 6; i++) areas[i].setText(vals[i]);
            }
            for (TextArea a : areas) a.setEditable(false);
            direita.getChildren().add(UiStyles.badge("Consulta já realizada - prontuário registrado"));
            return;
        }

        Button realizar = UiStyles.primario("Registrar e realizar consulta");
        Button cancelar = UiStyles.outline("Cancelar consulta");
        realizar.setOnAction(e -> {
            try {
                clinica.realizarConsulta(medico, k, areas[0].getText(), areas[1].getText(), areas[2].getText(),
                        areas[3].getText(), areas[4].getText(), areas[5].getText());
            } catch (ClinicaException ex) {
                Dialogos.erro(ex.getMessage());
                return;
            }
            Dialogos.info("Consulta realizada", "Prontuário registrado para " + paciente.getNome() + ".");
            render();
        });
        cancelar.setOnAction(e -> {
            if (!Dialogos.confirmar("Cancelar a consulta de " + paciente.getNome() + "?")) return;
            Set<String> antes = new HashSet<>();
            for (Consulta x : clinica.consultasDoDia(medico, k.getData())) antes.add(x.getId());
            try {
                clinica.cancelar(paciente, k);
            } catch (ClinicaException ex) {
                Dialogos.erro(ex.getMessage());
                return;
            }
            // quem entrou na agenda depois do cancelamento veio da lista de espera
            for (Consulta x : clinica.consultasDoDia(medico, k.getData())) {
                if (!antes.contains(x.getId()))
                    Dialogos.info("Lista de espera", x.getPaciente().getNome() + " foi promovido(a) da lista de espera para esta vaga.");
            }
            selecionada = null;
            render();
        });
        direita.getChildren().add(UiStyles.botoes(realizar, cancelar));
    }
}
