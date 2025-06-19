package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;

import java.util.List;

public interface IngressoService {
    int totalIngressosDisponiveis(Evento evento);
    int vagasRestantes(Evento evento);
    List<Ingresso> findByEvento(Evento evento);
}
