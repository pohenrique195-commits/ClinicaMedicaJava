package br.uece.clinica.ui;

import br.uece.clinica.repository.Banco;
import br.uece.clinica.service.Clinica;
import javafx.application.Application;
import javafx.stage.Stage;
import br.uece.clinica.util.Marca;

/** Ponto de entrada. Os dados vêm do SQLite (clinica.db): paciente entra com CPF e médico com CRM. */
public class ClinicaApp extends Application {
    @Override
    public void start(Stage stage) {
        Clinica clinica = Clinica.comBanco();
        stage.setTitle(Marca.NOME);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        stage.setWidth(1180);
        stage.setHeight(760);
        Navegador nav = new Navegador(stage, clinica);
        nav.irLogin();
        stage.show();
    }

    @Override
    public void stop() {
        Banco.fechar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
