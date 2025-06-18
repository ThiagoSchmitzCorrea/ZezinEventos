package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByOrganizadorId(Long organizadorId);

    List<Evento> findByOrganizador(Usuario organizador);
}
