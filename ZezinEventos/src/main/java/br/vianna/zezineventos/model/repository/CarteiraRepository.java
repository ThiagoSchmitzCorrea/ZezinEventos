package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Carteira;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarteiraRepository extends JpaRepository<Carteira, Long> {
    Carteira findByUsuarioId(Long usuarioId);
}
