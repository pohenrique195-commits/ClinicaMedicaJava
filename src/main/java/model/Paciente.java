package model;

import java.util.ArrayList;
import java.util.List;

public class Paciente {
    public String nome;
    public int idade;
    public Plano plano;
    public final String usuario;
    public String senha;
    /** Consultas gratuitas já consumidas no mês antes das registradas no sistema (valores de demonstração). */
    public int usoAnterior;
    public final List<Prontuario> prontuarios = new ArrayList<>();

    public Paciente(String nome, int idade, Plano plano, String usuario, String senha) {
        this.nome = nome;
        this.idade = idade;
        this.plano = plano;
        this.usuario = usuario;
        this.senha = senha;
    }
}
