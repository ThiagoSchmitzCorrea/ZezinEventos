package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.TipoUsuario;

import java.util.Optional;

public interface UsuarioService {
    Usuario registrarUsuario(String nome, String email, String senha, TipoUsuario tipo);
    Optional<Usuario> findByEmail(String email);
    Usuario saveUsuario(Usuario usuario);
}