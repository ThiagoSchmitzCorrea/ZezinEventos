package br.vianna.zezineventos.model.dto;

import java.time.LocalDateTime;

public class MensagemDTO {
    private Long id;
    private String titulo;
    private String conteudo;
    private LocalDateTime dataEnvio;
    private UsuarioDTO remetente;
    private EventoDTO evento;

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    public String getTitulo() {return titulo;}
    public void setTitulo(String titulo) {this.titulo = titulo;}

    public String getConteudo() {return conteudo;}
    public void setConteudo(String conteudo) {this.conteudo = conteudo;}

    public LocalDateTime getDataEnvio() {return dataEnvio;}
    public void setDataEnvio(LocalDateTime dataEnvio) {this.dataEnvio = dataEnvio;}

    public UsuarioDTO getRemetente() {return remetente;}
    public void setRemetente(UsuarioDTO remetente) {this.remetente = remetente;}

    public EventoDTO getEvento() {return evento;}
    public void setEvento(EventoDTO evento) {this.evento = evento;}
}
