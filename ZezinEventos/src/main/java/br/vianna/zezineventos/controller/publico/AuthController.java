package br.vianna.zezineventos.controller.publico;

import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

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
        usuarioService.registrarUsuario(nome, email, senha, tipo);
        return "redirect:/login";
    }
}