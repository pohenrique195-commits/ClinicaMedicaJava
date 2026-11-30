package br.uece.clinica.ui;

import br.uece.clinica.model.Paciente;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

/** Tela principal do paciente: barra superior, menu lateral e área de conteúdo. */
class PainelView extends BorderPane {

    private final ClinicaApp app;
    private final Paciente paciente;
    private final Button btnMedicos = Util.botao("Médicos", "menu-btn");
    private final Button btnConsultas = Util.botao("Consultas e contas", "menu-btn");
    private final Button btnProntuario = Util.botao("Prontuário", "menu-btn");
    private final Button btnNotificacoes = Util.botao("Notificações", "menu-btn");

    PainelView(ClinicaApp app, Paciente paciente) {
        this.app = app;
        this.paciente = paciente;
        getStyleClass().add("fundo");

        Label marca = Util.label("Clínica NOME", "brand");
        Label usuario = Util.label("Paciente: " + paciente.getNome() + " · Plano "
                + paciente.getPlano().getNome(), "topbar-info");
        Button sair = Util.botao("Sair", "btn-secundario");
        sair.setOnAction(e -> app.mostrarLogin());
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(16, marca, espaco, usuario, sair);
        topo.getStyleClass().add("topbar");
        topo.setAlignment(Pos.CENTER_LEFT);
        setTop(topo);

        for (Button b : new Button[]{btnMedicos, btnConsultas, btnProntuario, btnNotificacoes}) {
            b.setMaxWidth(Double.MAX_VALUE);
        }
        VBox menu = new VBox(6, btnMedicos, btnConsultas, btnProntuario, btnNotificacoes);
        menu.getStyleClass().add("sidebar");
        menu.setPrefWidth(210);
        setLeft(menu);

        btnMedicos.setOnAction(e -> irParaMedicos());
        btnConsultas.setOnAction(e -> irParaConsultas());
        btnProntuario.setOnAction(e -> irParaProntuario());
        btnNotificacoes.setOnAction(e -> irParaNotificacoes());

        irParaMedicos();
    }

    Clinica clinica() { return app.getClinica(); }

    Paciente paciente() { return paciente; }

    void irParaMedicos() { exibir(btnMedicos, new MedicosView(this)); }

    void irParaConsultas() { exibir(btnConsultas, new ConsultasView(this)); }

    void irParaProntuario() { exibir(btnProntuario, new ProntuarioView(this)); }

    void irParaNotificacoes() { exibir(btnNotificacoes, new NotificacoesView(this)); }

    /** Mostra uma tela interna (ex.: lista de espera) mantendo o item de menu atual. */
    void mostrar(Region conteudo) { setCenter(embrulhar(conteudo)); atualizarBadge(); }

    private void exibir(Button ativo, Region conteudo) {
        for (Button b : new Button[]{btnMedicos, btnConsultas, btnProntuario, btnNotificacoes}) {
            b.getStyleClass().remove("menu-btn-ativo");
        }
        ativo.getStyleClass().add("menu-btn-ativo");
        setCenter(embrulhar(conteudo));
        atualizarBadge();
    }

    private ScrollPane embrulhar(Region conteudo) {
        conteudo.setPadding(new Insets(22));
        ScrollPane sp = new ScrollPane(conteudo);
        sp.setFitToWidth(true);
        return sp;
    }

    /** Atualiza o contador do item Notificações. */
    void atualizarBadge() {
        long n = paciente.getMensagensNaoLidas();
        btnNotificacoes.setText(n > 0 ? "Notificações (" + n + ")" : "Notificações");
    }
}
