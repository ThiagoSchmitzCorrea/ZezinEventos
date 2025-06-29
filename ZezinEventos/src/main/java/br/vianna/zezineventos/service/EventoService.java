package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Evento;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EventoService {
    List<Evento> findAll();
    List<Evento> findTop5ByOrderByIngressosVendidosDesc(Pageable pageable);
    Optional<Evento> findById(Long id);
    Evento save(Evento evento);
    void deleteById(Long id);
}