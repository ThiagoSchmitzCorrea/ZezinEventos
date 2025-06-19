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
    private EventoRepository repo;

    @Override
    public List<Evento> findAll() {
        return repo.findAll();
    }

    @Override
    public List<Evento> findTop5ByIngressosVendidos(Pageable pageable) {
        return repo.findTop5ByOrderByIngressosVendidosDesc(pageable);
    }

    @Override
    public Optional<Evento> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public Evento save(Evento evento) {
        return repo.save(evento);
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
