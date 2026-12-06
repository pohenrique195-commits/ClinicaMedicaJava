package br.uece.clinica.ui;

import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.enums.StatusConsulta;
import br.uece.clinica.service.Clinica;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

class AgendaView extends VBox {
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    AgendaView(PainelMedicoView painel) {
        super(14);
        Clinica clinica = painel.clinica();
        LocalDate data = painel.getDataAgenda();

        getChildren().addAll(
                Util.label("Agenda do dia", "titulo"),
                Util.label(painel.medico().getNome() + " · " + painel.medico().getEspecialidade().getNome(), "subtitulo"));

        Button anterior = Util.botao("◀", "btn-secundario");
        Button proximo = Util.botao("▶", "btn-secundario");
        Button hoje = Util.botao("Hoje", "btn-secundario");
        DatePicker seletor = new DatePicker(data);
        Util.configurarData(seletor);
        seletor.setEditable(false);
        anterior.setOnAction(e -> painel.irParaAgenda(data.minusDays(1)));
        proximo.setOnAction(e -> painel.irParaAgenda(data.plusDays(1)));
        hoje.setOnAction(e -> painel.irParaAgenda(LocalDate.now()));
        seletor.valueProperty().addListener((o, antiga, nova) -> {
            if (nova != null && !nova.equals(data)) painel.irParaAgenda(nova);
        });

        int ocupadas = clinica.vagasOcupadas(painel.medico(), data);
        int limite = clinica.limiteDiario(painel.medico());
        HBox navegacao = new HBox(8, anterior, seletor, proximo, hoje,
                Util.label(ocupadas + " de " + limite + " vagas ocupadas", "secao"));
        navegacao.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(navegacao);

        List<Consulta> agenda = clinica.consultasDoDia(painel.medico(), data);
        TableView<Consulta> tabela = new TableView<>(FXCollections.observableArrayList(agenda));
        tabela.getColumns().add(Tabelas.coluna("Paciente", c -> c.getPaciente().getNome(), 240));
        tabela.getColumns().add(Tabelas.coluna("Plano",
                c -> c.isUsaPlano() ? c.getPaciente().getPlano().getNome() : "Particular", 150));
        tabela.getColumns().add(Tabelas.colunaStatus("Estado", c -> c.getEstado().name(), "estado-", 130));
        tabela.getColumns().add(Tabelas.colunaAcao("Ação", c -> acao(painel, c), 300));
        Tabelas.ajustarAltura(tabela, agenda.size(), "Nenhuma consulta marcada para este dia.");
        getChildren().add(tabela);

        List<Clinica.EntradaFila> fila = clinica.getListaEspera(painel.medico(), data);
        VBox cartaoFila = Util.card(Util.label("Lista de espera desta data", "secao"));
        if (fila.isEmpty()) {
            cartaoFila.getChildren().add(Util.label("Ninguém na lista de espera desta data.", "subtitulo"));
        } else {
            StringBuilder nomes = new StringBuilder();
            for (Clinica.EntradaFila e : fila) {
                if (nomes.length() > 0) nomes.append(", ");
                nomes.append(e.paciente().getNome()).append(" (inscrição em ")
                        .append(e.inscritoEm().format(DIA_MES)).append(")");
            }
            cartaoFila.getChildren().add(Util.label(fila.size() + (fila.size() == 1 ? " paciente: " : " pacientes: ")
                    + nomes, "subtitulo"));
        }
        cartaoFila.getChildren().add(Util.label("Só o paciente pode cancelar uma consulta. Se ele cancelar uma "
                + "consulta desta data, o primeiro da fila é promovido automaticamente e recebe uma notificação.", "dica"));
        getChildren().add(cartaoFila);
    }

    private Node acao(PainelMedicoView painel, Consulta c) {
        if (c.getEstado() == StatusConsulta.AGENDADA) {
            Button iniciar = Util.botao("Iniciar atendimento", "btn-acao");
            iniciar.setOnAction(e -> painel.irParaAtendimento(c));
            return iniciar;
        }
        Button ver = Util.botao("Ver prontuário", "link");
        ver.setOnAction(e -> ProntuarioDialogo.mostrar(c.getProntuario(), false));
        return ver;
    }
}
