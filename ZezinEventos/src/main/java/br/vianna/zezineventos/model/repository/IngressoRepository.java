package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngressoRepository extends JpaRepository<Ingresso, Long> {
    long countByEvento(Evento evento);
    List<Ingresso> findByEvento(Evento evento);
}
