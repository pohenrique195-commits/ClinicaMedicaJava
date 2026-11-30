package br.uece.clinica.ui;

import br.uece.clinica.model.Medico;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/** Passo 4: confirmação de entrada na lista de espera, com a posição na fila. */
class ListaEsperaView extends VBox {

    ListaEsperaView(PainelView painel, Medico medico, LocalDate data, int posicao) {
        super(14);
        int limite = painel.clinica().limiteDiario(medico);

        VBox aviso = new VBox(4,
                Util.label("Você entrou na lista de espera", "secao"),
                Util.label("A agenda de " + Util.data(data) + " estava lotada (" + limite + " de " + limite
                        + " vagas).", "subtitulo"));
        aviso.getStyleClass().add("sucesso");

        VBox detalhes = Util.card(
                Util.label("Médico", "rotulo"),
                Util.label(medico.getNome() + " · " + medico.getEspecialidade().getNome(), "nome-medico"),
                Util.label("Data", "rotulo"),
                Util.label(Util.data(data), "nome-medico"),
                Util.label("Sua posição na fila (ordem de inscrição)", "rotulo"),
                Util.label(posicao + "º", "titulo"));
        detalhes.setMaxWidth(480);

        Button voltar = Util.botao("Voltar à busca", "btn-primario");
        voltar.setOnAction(e -> painel.irParaMedicos());
        Button sair = Util.botao("Sair da lista", "btn-secundario");
        sair.setOnAction(e -> {
            painel.clinica().sairDaListaEspera(painel.paciente(), medico, data);
            Util.info("Lista de espera", "Você saiu da lista de espera.");
            painel.irParaMedicos();
        });

        getChildren().addAll(
                Util.label("Lista de espera", "titulo"), aviso, detalhes,
                Util.label("Se uma consulta desta data for cancelada, o 1º da fila é promovido "
                        + "automaticamente e você recebe uma notificação.", "dica"),
                new HBox(10, voltar, sair));
    }
}
