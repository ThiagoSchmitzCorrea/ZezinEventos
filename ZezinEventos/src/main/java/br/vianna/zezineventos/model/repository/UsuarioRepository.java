package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.TipoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Usuario findByEmail(String email);
    List<Usuario> findByTipo(TipoUsuario tipo);
    long countByTipo(TipoUsuario tipo);
}
