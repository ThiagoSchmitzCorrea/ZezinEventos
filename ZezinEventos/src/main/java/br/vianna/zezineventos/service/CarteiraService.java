package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Carteira;
import br.vianna.zezineventos.model.Usuario;

import java.math.BigDecimal;

public interface CarteiraService {
    Carteira getOrCreateCarteira(Usuario usuario);
    Carteira adicionarSaldo(Usuario usuario, BigDecimal valor);
}
