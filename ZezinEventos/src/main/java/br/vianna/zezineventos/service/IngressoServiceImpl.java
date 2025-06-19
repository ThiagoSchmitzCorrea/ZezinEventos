package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;
import br.vianna.zezineventos.model.repository.IngressoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngressoServiceImpl implements IngressoService {

    @Autowired
    private IngressoRepository repo;

    @Override
    public int totalIngressosDisponiveis(Evento evento) {
        List<Ingresso> ingressos = repo.findByEvento(evento);
        return ingressos.stream()
                .mapToInt(Ingresso::getQuantidadeTotal)
                .sum();
    }

    @Override
    public int vagasRestantes(Evento evento) {
        List<Ingresso> ingressos = repo.findByEvento(evento);
        return ingressos.stream()
                .mapToInt(Ingresso::getQuantidadeRestante)
                .sum();
    }

    @Override
    public List<Ingresso> findByEvento(Evento evento) {
        return repo.findByEvento(evento);
    }
}
