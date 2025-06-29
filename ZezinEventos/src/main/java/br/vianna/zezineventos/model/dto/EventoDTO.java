package br.vianna.zezineventos.model.dto;

import java.time.LocalDateTime;

public class EventoDTO {
    private Long id;
    private String nome;
    private String subtitulo;
    private String tipo;
    private LocalDateTime dataHora;
    private String local;
    private String organizador;
    private int ingressosVendidos;
    private Boolean cancelado;
    private String descricao;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getSubtitulo() {return subtitulo;}
    public void setSubtitulo(String subtitulo) {this.subtitulo = subtitulo;}

    public String getTipo() {return tipo;}
    public void setTipo(String tipo) {this.tipo = tipo;}

    public LocalDateTime getDataHora() {return dataHora;}
    public void setDataHora(LocalDateTime dataHora) {this.dataHora = dataHora;}

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getOrganizador() { return organizador; }
    public void setOrganizador(String organizadorNome) { this.organizador = organizadorNome; }

    public int getIngressosVendidos() { return ingressosVendidos; }
    public void setIngressosVendidos(int ingressosVendidos) { this.ingressosVendidos = ingressosVendidos; }

    public Boolean isCancelado() { return cancelado; }
    public void setCancelado(Boolean cancelado) { this.cancelado = cancelado; }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
