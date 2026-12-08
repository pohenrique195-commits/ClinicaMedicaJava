package br.uece.clinica.ui;

import br.uece.clinica.exception.ClinicaException;
import br.uece.clinica.model.Mensagem;
import br.uece.clinica.service.Clinica;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

class NotificacoesView extends VBox {
    NotificacoesView(PainelView painel) {
        super(12);
        Clinica clinica = painel.clinica();
        getChildren().add(Util.label("Notificações", "titulo"));

        // A tela só mostra e pede: ler e marcar como lida passam sempre pelo serviço (Clinica)
        List<Mensagem> mensagens = clinica.notificacoesDoPaciente(painel.paciente());
        if (mensagens.isEmpty()) {
            getChildren().add(Util.label("Nenhuma notificação por enquanto.", "subtitulo"));
            return;
        }

        for (Mensagem m : mensagens) {
            HBox titulo = new HBox(8);
            titulo.setAlignment(Pos.CENTER_LEFT);
            if (!m.isLida()) titulo.getChildren().add(Util.label("NOVA", "tag-nova"));
            titulo.getChildren().add(Util.label(m.getTitulo(), "nome-medico"));

            HBox rodape = new HBox(12, Util.label(Util.data(m.getData()) + " " + m.getHora().withNano(0), "dica"));
            rodape.setAlignment(Pos.CENTER_LEFT);
            if (!m.isLida()) {
                Button lida = Util.botao("Marcar como lida", "link");
                lida.setOnAction(e -> {
                    try {
                        clinica.marcarNotificacaoComoLida(painel.paciente(), m);
                        painel.irParaNotificacoes();
                    } catch (ClinicaException ex) {
                        Util.erro(ex.getMessage());
                    }
                });
                rodape.getChildren().add(lida);
            }
            getChildren().add(Util.card(titulo, Util.label(m.getTexto(), "subtitulo"), rodape));
        }

        if (painel.paciente().getMensagensNaoLidas() > 0) {
            Button marcar = Util.botao("Marcar todas como lidas", "btn-secundario");
            marcar.setOnAction(e -> {
                clinica.marcarTodasNotificacoesComoLidas(painel.paciente());
                painel.irParaNotificacoes();
            });
            getChildren().add(marcar);
        }
    }
}
