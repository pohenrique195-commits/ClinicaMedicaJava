package view;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Clinica;
import model.Medico;
import model.Paciente;

import java.util.ArrayList;
import java.util.List;

/** Controla a troca de telas dentro de uma única Scene. */
public final class Navegador {
    public enum PaginaPaciente { MEDICOS, CONSULTAS, PLANO, PRONTUARIO, NOTIFICACOES, DADOS }

    public enum PaginaMedico { AGENDA, PACIENTES, ESTATISTICAS, DADOS }

    private final Scene scene;
    private Object logado;

    public Navegador(Stage stage) {
        scene = new Scene(new javafx.scene.layout.Pane(), 1180, 760);
        stage.setScene(scene);
    }

    private void mostrar(Parent p) { scene.setRoot(p); }

    public void irLogin() {
        logado = null;
        mostrar(LoginView.criar(this));
    }

    public void irCadastroPaciente() { mostrar(CadastroPacienteView.criar(this)); }

    public void irCadastroMedico() { mostrar(CadastroMedicoView.criar(this)); }

    public void entrar(Object pessoa) {
        logado = pessoa;
        if (pessoa instanceof Paciente) irPaciente(PaginaPaciente.MEDICOS);
        else irMedico(PaginaMedico.AGENDA);
    }

    public void irPaciente(PaginaPaciente pg) {
        Paciente p = (Paciente) logado;
        long n = Clinica.get().naoLidas(p);
        String[] rot = {"Médicos", "Consultas e contas", "Meu plano", "Prontuário",
                n > 0 ? "Notificações (" + n + ")" : "Notificações", "Meus dados"};
        String titulo;
        javafx.scene.Node corpo;
        switch (pg) {
            case MEDICOS: titulo = "Buscar médicos"; corpo = new MedicosView(this, p).construir(); break;
            case CONSULTAS: titulo = "Consultas e contas"; corpo = new ConsultasContasView(this, p).construir(); break;
            case PLANO: titulo = "Meu plano"; corpo = new MeuPlanoView(this, p).construir(); break;
            case PRONTUARIO: titulo = "Prontuário"; corpo = PaginasSimples.prontuario(p); break;
            case NOTIFICACOES: titulo = "Notificações"; corpo = PaginasSimples.notificacoes(p); break;
            default: titulo = "Meus dados"; corpo = PaginasSimples.dadosPaciente(this, p); break;
        }
        List<Runnable> acoes = new ArrayList<>();
        for (PaginaPaciente alvo : PaginaPaciente.values()) acoes.add(() -> irPaciente(alvo));
        mostrar(Shell.criar(List.of(rot), pg.ordinal(), acoes, this::irLogin, titulo, "Paciente: " + p.nome, corpo));
    }

    public void irMedico(PaginaMedico pg) {
        Medico m = (Medico) logado;
        String[] rot = {"Agenda do dia", "Pacientes", "Estatísticas", "Meus dados"};
        String titulo;
        String usuario = m.nome + " · " + m.especialidade.nome;
        javafx.scene.Node corpo;
        switch (pg) {
            case AGENDA: titulo = "Atendimento"; corpo = new AtendimentoView(this, m).construir(); break;
            case PACIENTES: titulo = "Pacientes"; corpo = PaginasSimples.pacientesDoMedico(m); break;
            case ESTATISTICAS: titulo = "Estatísticas"; corpo = EstatisticasView.construir(); usuario = "Valores de exemplo"; break;
            default: titulo = "Meus dados"; corpo = PaginasSimples.dadosMedico(this, m); break;
        }
        List<Runnable> acoes = new ArrayList<>();
        for (PaginaMedico alvo : PaginaMedico.values()) acoes.add(() -> irMedico(alvo));
        mostrar(Shell.criar(List.of(rot), pg.ordinal(), acoes, this::irLogin, titulo, usuario, corpo));
    }
}
