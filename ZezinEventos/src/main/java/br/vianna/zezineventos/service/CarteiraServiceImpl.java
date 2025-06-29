package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Carteira;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.repository.CarteiraRepository;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CarteiraServiceImpl implements CarteiraService {

    @Autowired
    private CarteiraRepository carteiraRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Carteira getOrCreateCarteira(Usuario usuario) {
        if (usuario.getCarteira() == null) {
            Carteira carteira = new Carteira(usuario);
            Carteira salva = carteiraRepository.save(carteira);
            usuario.setCarteira(salva);
            usuarioRepository.save(usuario);
            return salva;
        }
        return usuario.getCarteira();
    }

    @Override
    public Carteira adicionarSaldo(Usuario usuario, BigDecimal valor) {
        Carteira carteira = getOrCreateCarteira(usuario);
        carteira.adicionarSaldo(valor);
        return carteiraRepository.save(carteira);
    }
}