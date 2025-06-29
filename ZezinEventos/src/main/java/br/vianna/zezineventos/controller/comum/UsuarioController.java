package br.vianna.zezineventos.controller.comum;

import br.vianna.zezineventos.model.Carteira;
import br.vianna.zezineventos.model.Compra;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.dto.CompraDTO;
import br.vianna.zezineventos.model.dto.IngressoDTO;
import br.vianna.zezineventos.service.CarteiraService;
import br.vianna.zezineventos.service.CompraService;
import br.vianna.zezineventos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CarteiraService carteiraService;

    @Autowired
    private CompraService compraService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/perfilComum")
    public String perfil(Model model, Principal principal) {
        Usuario usuario = usuarioService.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        Carteira carteira = carteiraService.getOrCreateCarteira(usuario);
        model.addAttribute("usuario", usuario);
        return "comum/perfilComum";
    }

    @PostMapping("/perfilComum")
    public String atualizarPerfil(@RequestParam String nome,
                                  @RequestParam String email,
                                  @RequestParam(required = false) String senha,
                                  Principal principal) {
        Usuario usuario = usuarioService.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        usuario.setNome(nome);
        usuario.setEmail(email);
        if (senha != null && !senha.isBlank()) {
            usuario.setSenhaHash(passwordEncoder.encode(senha));
        }
        usuarioService.saveUsuario(usuario);
        return "redirect:/usuario/perfilComum?sucesso";
    }

    @GetMapping("/meusIngressos")
    public String meusIngressos(Model model, Principal principal) {
        String email = principal.getName();
        List<Compra> compras = compraService.findByUsuarioEmail(email);
        List<CompraDTO> minhasIngressos = compras.stream().map(c -> {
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
        }).toList();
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
