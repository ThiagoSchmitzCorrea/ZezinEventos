package br.vianna.zezineventos.model.dto;

import java.math.BigDecimal;

public class CompraDTO {
    private Long id;
    private IngressoDTO ingresso;
    private int quantidade;
    private BigDecimal precoTotal;
    private Boolean cancelada;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public IngressoDTO getIngresso() { return ingresso; }
    public void setIngresso(IngressoDTO ingresso) { this.ingresso = ingresso; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoTotal() { return precoTotal; }
    public void setPrecoTotal(BigDecimal precoTotal) { this.precoTotal = precoTotal; }

    public Boolean getCancelada() {return cancelada;}
    public void setCancelada(Boolean cancelada) {this.cancelada = cancelada;}
}
