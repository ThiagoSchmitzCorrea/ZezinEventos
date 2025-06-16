package br.vianna.zezineventos.controller.comum;

import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/perfilComum")
    public String perfil(Model model, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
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
}
