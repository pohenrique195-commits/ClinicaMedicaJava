package br.uece.clinica.model;

import br.uece.clinica.model.enums.Planos;
import br.uece.clinica.model.especialidades.Especialidade;
import br.uece.clinica.model.planos.Plano;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Medico {

    private final String nome;
    private final String CRM;
    private final ArrayList<Planos> planosAtendidos;
    private final Especialidade especialidade;
    private final double valorBase;
    private final ArrayList<Avaliacao> avaliacoes;

    public Medico(String nome, String CRM, Especialidade especialidade,
                  ArrayList<Planos> planosAtendidos, double valorBase) {
        this.nome = nome;
        this.CRM = CRM;
        this.especialidade = especialidade;
        this.planosAtendidos = (planosAtendidos == null) ? new ArrayList<>() : planosAtendidos;
        this.valorBase = valorBase;
        this.avaliacoes = new ArrayList<>();
    }

    public String getNome() { return nome; }
    public String getCRM() { return CRM; }
    public Especialidade getEspecialidade() { return especialidade; }
    public double getValorBase() { return valorBase; }
    public List<Planos> getPlanosAtendidos() { return Collections.unmodifiableList(planosAtendidos); }

    public double getValorConsulta() { return especialidade.calcularValor(valorBase); }

    public boolean atende(Plano plano) {
        Planos tipo = Planos.de(plano);
        return tipo != null && planosAtendidos.contains(tipo);
    }


    public void adicionarAvaliacao(Avaliacao avaliacao) { avaliacoes.add(avaliacao); }

    public List<Avaliacao> getAvaliacoes() { return Collections.unmodifiableList(avaliacoes); }

    public int getTotalAvaliacoes() { return avaliacoes.size(); }

    public double getMediaAvaliacoes() {
        if (avaliacoes.isEmpty()) return 0.0;
        double soma = 0;
        for (Avaliacao a : avaliacoes) soma += a.getNota();
        return soma / avaliacoes.size();
    }


    public Avaliacao getAvaliacaoMaisRecente() {
        return avaliacoes.isEmpty() ? null : avaliacoes.get(avaliacoes.size() - 1);
    }

    @Override
    public String toString() { return nome + " · " + especialidade.getNome(); }
}
