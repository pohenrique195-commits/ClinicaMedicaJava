package br.uece.clinica;

import br.uece.clinica.ui.ClinicaApp;
import javafx.application.Application;

/** Ponto de entrada. (Não estende Application para funcionar também fora do módulo JavaFX.) */
public class Main {
    public static void main(String[] args) {
        Application.launch(ClinicaApp.class, args);
    }
}
