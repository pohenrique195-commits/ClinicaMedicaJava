import javafx.application.Application;
import javafx.stage.Stage;
import model.Clinica;
import view.Navegador;

/** Ponto de entrada. Usuários de demonstração: pacientes ana/paulo/lia/bruno e médicos helena/marcos/rita/caio (senha 123). */
public class Main extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("Clínica " + Clinica.NOME);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        stage.setWidth(1180);
        stage.setHeight(760);
        Navegador nav = new Navegador(stage);
        nav.irLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
