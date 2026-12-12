package model;

import java.util.EnumSet;
import java.util.Set;

public class Medico {
    public String nome;
    public Especialidade especialidade;
    public double valorBase;
    public final Set<Plano> planos = EnumSet.noneOf(Plano.class);
    public final String usuario;
    public String senha;
    public double nota;
    public int avaliacoes;
    public String comentario = "";

    public Medico(String nome, Especialidade esp, double valorBase, Set<Plano> planos, String usuario, String senha) {
        this.nome = nome;
        this.especialidade = esp;
        this.valorBase = valorBase;
        this.planos.addAll(planos);
        this.usuario = usuario;
        this.senha = senha;
    }

    public Medico comAvaliacao(double nota, int total, String comentario) {
        this.nota = nota;
        this.avaliacoes = total;
        this.comentario = comentario;
        return this;
    }

    /** Pacientes sem plano veem todos os médicos; com plano, apenas os que o atendem. */
    public boolean atende(Plano p) { return p == Plano.NENHUM || planos.contains(p); }

    public void registrarAvaliacao(int n, String comentarioNovo) {
        nota = (nota * avaliacoes + n) / (avaliacoes + 1);
        avaliacoes++;
        if (comentarioNovo != null && !comentarioNovo.isBlank()) comentario = comentarioNovo.trim();
    }
}
