package br.vianna.zezineventos.config.security;

import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) throw new UsernameNotFoundException("Usuário não encontrado");

        return new User(usuario.getEmail(), usuario.getSenhaHash(),
                Collections.singleton(() -> usuario.getTipo().name()));
    }
}
