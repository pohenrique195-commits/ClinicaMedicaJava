package br.uece.clinica.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class Mensagem {

    private final String id;
    private final String titulo;
    private final String texto;
    private final LocalDate data;
    private final LocalTime hora;
    private final Medico remetente;   // pode ser null (mensagem do sistema)
    private boolean lida;

    public Mensagem(String titulo, String texto, Medico remetente) {
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo;
        this.texto = texto;
        this.remetente = remetente;
        this.data = LocalDate.now();
        this.hora = LocalTime.now();
        this.lida = false;
    }

    public Mensagem(String titulo, String texto) { this(titulo, texto, null); }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getTexto() { return texto; }
    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }
    public Medico getRemetente() { return remetente; }
    public boolean isLida() { return lida; }
    public void marcarComoLida() { this.lida = true; }
}
