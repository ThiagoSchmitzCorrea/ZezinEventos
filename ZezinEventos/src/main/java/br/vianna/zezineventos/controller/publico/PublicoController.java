package br.vianna.zezineventos.controller.publico;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;
import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.repository.EventoRepository;
import br.vianna.zezineventos.service.EventoService;
import br.vianna.zezineventos.service.IngressoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/")
public class PublicoController {

    @Autowired
    private EventoService eventoService;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private IngressoService ingressoService;

    @GetMapping
    public String home(Model model) {
        Pageable pageable = PageRequest.of(0, 5);
        List<Evento> eventosMaisVendidos = eventoService.findTop5ByIngressosVendidos(pageable);
        model.addAttribute("eventosPopulares", eventosMaisVendidos);
        return "publico/home";
    }

    @GetMapping("/eventos")
    public String listarTodosEventos(@RequestParam(required = false) String busca, Model model) {
        List<EventoDTO> eventos = eventoRepository.findAll()
                .stream()
                .filter(e -> busca == null || busca.isBlank() ||
                        e.getNome().toLowerCase().contains(busca.toLowerCase()))
                .map(e -> {
                    EventoDTO dto = new EventoDTO();
                    dto.setId(e.getId());
                    dto.setNome(e.getNome());
                    dto.setTipo(e.getTipo());
                    dto.setDataHora(e.getDataHora());
                    dto.setLocal(e.getLocal());
                    dto.setOrganizador(e.getOrganizador().getNome());
                    return dto;
                })
                .toList();
        model.addAttribute("eventos", eventos);
        model.addAttribute("busca", busca);
        return "publico/eventos";
    }

    @GetMapping("/eventos/{id}")
    public String infoEvento(@PathVariable Long id, Model model) {
        Evento evento = eventoService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Evento não encontrado: " + id));

        int totalVagas     = ingressoService.totalIngressosDisponiveis(evento);
        int vagasRestantes = ingressoService.vagasRestantes(evento);
        List<Ingresso> ingressos = ingressoService.findByEvento(evento);

        model.addAttribute("evento", evento);
        model.addAttribute("totalVagas", totalVagas);
        model.addAttribute("vagasRestantes", vagasRestantes);
        model.addAttribute("ingressos", ingressos);
        return "comum/infoEventos";
    }
}
