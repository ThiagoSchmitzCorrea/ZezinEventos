package br.vianna.zezineventos.controller.publico;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.repository.EventoRepository;
import br.vianna.zezineventos.model.repository.IngressoRepository;
import org.springframework.ui.Model;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/")
public class PublicoController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private IngressoRepository ingressoRepository;

    @GetMapping
    public String home(Model model) {
        Pageable pageable = PageRequest.of(0, 5);
        List<Evento> eventosMaisVendidos = eventoRepository.findTop5ByOrderByIngressosVendidosDesc(pageable);
        model.addAttribute("eventosPopulares", eventosMaisVendidos);
        return "publico/home";
    }


    @GetMapping("/eventos")
    public String listarTodosEventos(Model model) {
        List<Evento> todosEventos = eventoRepository.findAll();
        model.addAttribute("eventos", todosEventos);
        return "publico/eventos";
    }
}

