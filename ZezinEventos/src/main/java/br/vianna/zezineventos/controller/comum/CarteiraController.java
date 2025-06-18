package br.vianna.zezineventos.controller.comum;

import br.vianna.zezineventos.model.Carteira;
import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.repository.CarteiraRepository;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;

@Controller
@RequestMapping("/carteira")
public class CarteiraController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CarteiraRepository carteiraRepository;

    @GetMapping("/saldo")
    @ResponseBody
    public ResponseEntity<?> verSaldo(Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
        if (usuario.getTipo() != TipoUsuario.COMUM || usuario.getCarteira() == null) {
            return ResponseEntity.status(403).body("Apenas usuários comuns possuem carteira.");
        }
        return ResponseEntity.ok(usuario.getCarteira().getSaldo());
    }

    @PostMapping("/adicionar")
    @Transactional
    public String adicionarSaldo(@RequestParam("valor") BigDecimal valor, Principal principal, RedirectAttributes redirectAttrs) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());

        if (usuario.getTipo() != TipoUsuario.COMUM || usuario.getCarteira() == null) {
            redirectAttrs.addFlashAttribute("erro", "Carteira não encontrada.");
            return "redirect:/usuario/perfilComum";
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            redirectAttrs.addFlashAttribute("erro", "Valor inválido.");
            return "redirect:/usuario/perfilComum";
        }

        Carteira carteira = usuario.getCarteira();
        carteira.adicionarSaldo(valor);
        carteiraRepository.save(carteira);

        redirectAttrs.addFlashAttribute("mensagem", "Saldo adicionado com sucesso!");
        return "redirect:/usuario/perfilComum";
    }


}
