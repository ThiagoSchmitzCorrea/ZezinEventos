// src/main/java/br/vianna/zezineventos/service/EventoServiceImpl.java
package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventoServiceImpl implements EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    @Override
    public List<Evento> findAll() {
        return eventoRepository.findAll();
    }

    @Override
    public List<Evento> findTop5ByOrderByIngressosVendidosDesc(Pageable pageable) {
        return eventoRepository.findTop5ByOrderByIngressosVendidosDesc(pageable);
    }

    @Override
    public Optional<Evento> findById(Long id) {
        return eventoRepository.findById(id);
    }

    @Override
    public Evento save(Evento evento) {
        return eventoRepository.save(evento);
    }

    @Override
    public void deleteById(Long id) {
        eventoRepository.deleteById(id);
    }
}
