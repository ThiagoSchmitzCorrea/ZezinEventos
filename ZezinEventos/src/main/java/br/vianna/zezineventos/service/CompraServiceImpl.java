package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.*;
import br.vianna.zezineventos.model.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompraServiceImpl implements CompraService {

    @Autowired private CompraRepository compraRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private CarteiraRepository carteiraRepo;
    @Autowired private IngressoRepository ingressoRepo;

    @Override
    public List<Compra> findByUsuarioEmail(String email) {
        return compraRepo.findByUsuarioEmail(email);
    }

    @Override
    @Transactional
    public void registrarCompra(Long ingressoId, int quantidade, String emailUsuario) {
        Usuario user = usuarioRepo.findByEmail(emailUsuario);
        Ingresso ing = ingressoRepo.findById(ingressoId)
                .orElseThrow(() -> new IllegalArgumentException("Ingresso não encontrado"));
        if (ing.getQuantidadeRestante() < quantidade) {
            throw new IllegalArgumentException("Quantidade insuficiente");
        }
        ing.setQuantidadeRestante(ing.getQuantidadeRestante() - quantidade);
        ingressoRepo.save(ing);

        BigDecimal total = ing.getPreco()
                .multiply(BigDecimal.valueOf(quantidade));

        Compra c = new Compra();
        c.setUsuario(user);
        c.setIngresso(ing);
        c.setQuantidade(quantidade);
        c.setPrecoTotal(total);
        c.setDataCompra(LocalDateTime.now());
        compraRepo.save(c);

        Carteira cart = user.getCarteira();
        cart.setSaldo(cart.getSaldo().subtract(total));
        carteiraRepo.save(cart);
    }

    @Override
    @Transactional
    public void cancelarCompra(Long compraId, String emailUsuario) {
        Compra c = compraRepo.findById(compraId)
                .orElseThrow(() -> new IllegalArgumentException("Compra não encontrada"));
        if (!c.getUsuario().getEmail().equals(emailUsuario)) {
            throw new SecurityException("Não autorizado");
        }
        if (c.getCancelada()) {
            return;
        }
        c.setCancelada(true);
        c.setDataCancelamento(LocalDateTime.now());
        compraRepo.save(c);

        Carteira cart = c.getUsuario().getCarteira();
        cart.setSaldo(cart.getSaldo().add(c.getPrecoTotal()));
        carteiraRepo.save(cart);

        Ingresso ing = c.getIngresso();
        ing.setQuantidadeRestante(ing.getQuantidadeRestante() + c.getQuantidade());
        ingressoRepo.save(ing);
    }
}
