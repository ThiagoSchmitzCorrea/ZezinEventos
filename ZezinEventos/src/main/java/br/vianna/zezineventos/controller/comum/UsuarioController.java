package br.vianna.zezineventos.controller.comum;

import br.vianna.zezineventos.model.Carteira;
import br.vianna.zezineventos.model.Compra;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.dto.CompraDTO;
import br.vianna.zezineventos.model.dto.IngressoDTO;
import br.vianna.zezineventos.model.repository.CarteiraRepository;
import br.vianna.zezineventos.model.repository.CompraRepository;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import br.vianna.zezineventos.service.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CarteiraRepository carteiraRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private CompraService compraService;

    @GetMapping("/perfilComum")
    public String perfil(Model model, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());

        if (usuario.getTipo() != null
                && usuario.getTipo().name().equals("COMUM")
                && usuario.getCarteira() == null) {
            Carteira nova = new Carteira(usuario);
            usuario.setCarteira(nova);
            usuarioRepository.save(usuario);
        }

        model.addAttribute("usuario", usuario);
        return "comum/perfilComum";
    }

    @PostMapping("/perfilComum")
    public String atualizarPerfil(@RequestParam String nome,
                                  @RequestParam String email,
                                  @RequestParam(required = false) String senha,
                                  Principal principal) {

        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
        usuario.setNome(nome);
        usuario.setEmail(email);

        if (senha != null && !senha.isBlank()) {
            usuario.setSenhaHash(passwordEncoder.encode(senha));
        }

        usuarioRepository.save(usuario);
        return "redirect:/usuario/perfilComum?sucesso";
    }

    @GetMapping("/meusIngressos")
    public String meusIngressos(Model model, Principal principal) {
        String email = principal.getName();

        List<Compra> compras = compraService.findByUsuarioEmail(email);

        List<CompraDTO> minhasIngressos = compras.stream()
                .map(c -> {
                    IngressoDTO ingressoDTO = new IngressoDTO();
                    ingressoDTO.setId(c.getIngresso().getId());
                    ingressoDTO.setTipo(c.getIngresso().getTipo());
                    ingressoDTO.setPreco(c.getIngresso().getPreco());
                    ingressoDTO.setNomeEvento(c.getIngresso().getEvento().getNome());
                    ingressoDTO.setDataEvento(c.getIngresso().getEvento().getDataHora().toString());

                    CompraDTO dto = new CompraDTO();
                    dto.setId(c.getId());
                    dto.setQuantidade(c.getQuantidade());
                    dto.setPrecoTotal(c.getPrecoTotal());
                    dto.setIngresso(ingressoDTO);
                    dto.setCancelada(c.getCancelada());

                    return dto;
                })
                .toList();

        model.addAttribute("minhasIngressos", minhasIngressos);
        return "comum/meusIngressos";
    }

    @PostMapping("/meusIngressos/cancelar")
    public String cancelarIngresso(@RequestParam Long compraId, Principal principal) {
        String email = principal.getName();
        compraService.cancelarCompra(compraId, email);
        return "redirect:/usuario/meusIngressos";
    }

    @PostMapping("/inscricao")
    public String comprarIngresso(@RequestParam Long ingressoId,
                                  @RequestParam Integer quantidade,
                                  Principal principal) {
        String email = principal.getName();
        compraService.registrarCompra(ingressoId, quantidade, email);
        return "redirect:/usuario/meusIngressos";
    }
}
