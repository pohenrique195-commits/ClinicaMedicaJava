package br.uece.clinica.ui;

import br.uece.clinica.model.Mensagem;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Passo 10: avisos (promoção da lista de espera, pagamentos, cancelamentos). */
class NotificacoesView extends VBox {

    NotificacoesView(PainelView painel) {
        super(12);
        getChildren().add(Util.label("Notificações", "titulo"));

        List<Mensagem> mensagens = new ArrayList<>(painel.paciente().getMensagens());
        Collections.reverse(mensagens);                       // mais recentes primeiro
        if (mensagens.isEmpty()) {
            getChildren().add(Util.label("Nenhuma notificação por enquanto.", "subtitulo"));
            return;
        }

        for (Mensagem m : mensagens) {
            HBox titulo = new HBox(8);
            titulo.setAlignment(Pos.CENTER_LEFT);
            if (!m.isLida()) titulo.getChildren().add(Util.label("NOVA", "tag-nova"));
            titulo.getChildren().add(Util.label(m.getTitulo(), "nome-medico"));
            getChildren().add(Util.card(titulo, Util.label(m.getTexto(), "subtitulo"),
                    Util.label(Util.data(m.getData()) + " " + m.getHora().withNano(0), "dica")));
        }

        Button marcar = Util.botao("Marcar todas como lidas", "btn-secundario");
        marcar.setOnAction(e -> {
            painel.paciente().marcarTodasComoLidas();
            painel.irParaNotificacoes();
        });
        getChildren().add(marcar);
    }
}
