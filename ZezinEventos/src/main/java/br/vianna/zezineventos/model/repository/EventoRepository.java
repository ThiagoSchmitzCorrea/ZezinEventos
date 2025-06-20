package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByOrganizadorId(Long organizadorId);

    List<Evento> findByOrganizador(Usuario organizador);

    int countByOrganizador(Usuario organizador);


    @Query("SELECT e FROM Evento e LEFT JOIN e.ingressos i GROUP BY e ORDER BY SUM(i.quantidadeTotal - i.quantidadeRestante) DESC")
    List<Evento> findTop5ByOrderByIngressosVendidosDesc(Pageable pageable);
}
