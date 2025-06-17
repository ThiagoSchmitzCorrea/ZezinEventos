package br.vianna.zezineventos.controller.admin;

import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/setup")
public class CriarAdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/criar-admin")
    public String criarAdmin() {
        Optional<Usuario> adminExistente = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getTipo() == TipoUsuario.ADMIN)
                .findFirst();

        if (adminExistente.isPresent()) {
            return "Um administrador já está registrado no sistema.";
        }

        Usuario admin = new Usuario();
        admin.setNome("Administrador");
        admin.setEmail("admin@email.com");
        admin.setSenhaHash(passwordEncoder.encode("12345"));
        admin.setTipo(TipoUsuario.ADMIN);
        admin.setAprovado(true);

        usuarioRepository.save(admin);
        return "Administrador criado com sucesso.";
    }
}
