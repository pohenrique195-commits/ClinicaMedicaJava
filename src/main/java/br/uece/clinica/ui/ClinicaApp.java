package br.uece.clinica.ui;

import br.uece.clinica.model.Medico;
import br.uece.clinica.model.Paciente;
import br.uece.clinica.repository.Banco;
import br.uece.clinica.service.Clinica;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClinicaApp extends Application {
    private Stage stage;
    private Clinica clinica;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        Banco.getConnection();
        this.clinica = new Clinica();
        this.clinica.carregarPersistidos();
        stage.setTitle("Policlínica");
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        mostrarLogin();
        stage.show();
    }

    @Override
    public  void stop(){
        Banco.fechar();
    }

    Clinica getClinica() { return clinica; }

    private void trocar(Parent raiz) {
        Scene cena = stage.getScene();
        if (cena == null) {
            cena = new Scene(raiz, 1120, 740);
            cena.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            stage.setScene(cena);
        } else {
            cena.setRoot(raiz);
        }
    }

    void mostrarLogin() { trocar(new LoginView(this, "")); }

    void mostrarLogin(String cpfPreenchido) { trocar(new LoginView(this, cpfPreenchido)); }

    void mostrarLoginMedico(String crmPreenchido) { trocar(new LoginView(this, "", crmPreenchido, true)); }

    void mostrarCadastro() { trocar(new CadastroView(this)); }

    void mostrarCadastroMedico() { trocar(new CadastroMedicoView(this)); }

    void entrar(Paciente paciente) { trocar(new PainelView(this, paciente)); }

    void entrarMedico(Medico medico) { trocar(new PainelMedicoView(this, medico)); }
}
