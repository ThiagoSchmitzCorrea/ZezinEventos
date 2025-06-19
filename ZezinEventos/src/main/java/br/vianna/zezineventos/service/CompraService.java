package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Compra;

import java.util.List;

public interface CompraService {
    List<Compra> findByUsuarioEmail(String email);
    void registrarCompra(Long ingressoId, int quantidade, String emailUsuario);
    void cancelarCompra(Long compraId, String emailUsuario);
}
