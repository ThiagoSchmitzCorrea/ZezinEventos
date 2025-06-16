package br.vianna.zezineventos.controller.publico;

import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/registro")
    public String registro() {
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registroConcluido(@RequestParam String nome,
                                    @RequestParam String email,
                                    @RequestParam String senha,
                                    @RequestParam TipoUsuario tipo) {

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setTipo(tipo);
        usuario.setAprovado(tipo != TipoUsuario.ORGANIZADOR);
        usuario.setSenhaHash(passwordEncoder.encode(senha));

        usuarioRepository.save(usuario);

        return "redirect:/login";
    }
}
