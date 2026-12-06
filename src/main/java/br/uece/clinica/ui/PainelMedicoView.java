package br.uece.clinica.ui;

import br.uece.clinica.model.Consulta;
import br.uece.clinica.model.Medico;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.time.LocalDate;

class PainelMedicoView extends BorderPane {
    private final ClinicaApp app;
    private final Medico medico;
    private final Button btnAgenda = Util.botao("Agenda do dia", "menu-btn");
    private final Button btnPacientes = Util.botao("Pacientes", "menu-btn");
    private final Button btnEstatisticas = Util.botao("Estatísticas", "menu-btn");
    private LocalDate dataAgenda = LocalDate.now();

    PainelMedicoView(ClinicaApp app, Medico medico) {
        this.app = app;
        this.medico = medico;
        getStyleClass().add("fundo");

        Label marca = Util.label("Clínica NOME", "brand");
        Label usuario = Util.label(medico.getNome() + " · " + medico.getEspecialidade().getNome()
                + " · " + medico.getCRM(), "topbar-info");
        Button sair = Util.botao("Sair", "btn-secundario");
        sair.setOnAction(e -> app.mostrarLoginMedico(""));
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(16, marca, espaco, usuario, sair);
        topo.getStyleClass().add("topbar");
        topo.setAlignment(Pos.CENTER_LEFT);
        setTop(topo);

        for (Button b : new Button[]{btnAgenda, btnPacientes, btnEstatisticas}) b.setMaxWidth(Double.MAX_VALUE);
        VBox menu = new VBox(6, btnAgenda, btnPacientes, btnEstatisticas);
        menu.getStyleClass().add("sidebar");
        menu.setPrefWidth(210);
        setLeft(menu);

        btnAgenda.setOnAction(e -> irParaAgenda());
        btnPacientes.setOnAction(e -> irParaPacientes());
        btnEstatisticas.setOnAction(e -> irParaEstatisticas());

        irParaAgenda();
    }

    Clinica clinica() { return app.getClinica(); }

    Medico medico() { return medico; }

    LocalDate getDataAgenda() { return dataAgenda; }

    void irParaAgenda() { exibir(btnAgenda, new AgendaView(this)); }

    void irParaAgenda(LocalDate data) {
        dataAgenda = data;
        irParaAgenda();
    }

    void irParaAtendimento(Consulta consulta) { exibir(btnAgenda, new AtendimentoView(this, consulta)); }

    void irParaPacientes() { exibir(btnPacientes, new PacientesMedicoView(this)); }

    void irParaEstatisticas() { exibir(btnEstatisticas, new EstatisticasView(this)); }

    private void exibir(Button ativo, Region conteudo) {
        for (Button b : new Button[]{btnAgenda, btnPacientes, btnEstatisticas}) {
            b.getStyleClass().remove("menu-btn-ativo");
        }
        ativo.getStyleClass().add("menu-btn-ativo");
        conteudo.setPadding(new Insets(22));
        ScrollPane sp = new ScrollPane(conteudo);
        sp.setFitToWidth(true);
        setCenter(sp);
    }
}
