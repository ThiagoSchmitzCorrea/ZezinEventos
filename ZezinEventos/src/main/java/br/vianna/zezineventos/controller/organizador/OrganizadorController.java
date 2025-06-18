package br.vianna.zezineventos.controller.organizador;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;
import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.repository.EventoRepository;
import br.vianna.zezineventos.model.repository.IngressoRepository;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

@Controller
@RequestMapping("/organizador")
public class OrganizadorController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private IngressoRepository ingressoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/meusEventos")
    public String meusEventos(Model model, Principal principal) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());

        if (organizador.getAprovado() == null || !organizador.getAprovado()) {
            model.addAttribute("aprovado", false);
            return "organizador/meusEventos";
        }

        model.addAttribute("aprovado", true);
        model.addAttribute("eventos", eventoRepository.findByOrganizador(organizador));
        return "organizador/meusEventos";
    }

    @GetMapping("/registrarEvento")
    public String mostrarFormularioEvento() {
        return "organizador/registrarEvento";
    }

    @PostMapping("/registrar")
    public String registrarEvento(
            @RequestParam String nome,
            @RequestParam String subtitulo,
            @RequestParam String tipo,
            @RequestParam String descricao,
            @RequestParam String dataHora,
            @RequestParam String local,
            @RequestParam List<String> nomes,
            @RequestParam List<Double> precos,
            @RequestParam List<Integer> quantidades,
            Principal principal
    ) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());
        if (organizador == null || !organizador.getTipo().equals(TipoUsuario.ORGANIZADOR)) {
            return "redirect:/login";
        }

        Evento evento = new Evento();
        evento.setNome(nome);
        evento.setSubtitulo(subtitulo);
        evento.setTipo(tipo);
        evento.setDescricao(descricao);
        evento.setDataHora(LocalDateTime.parse(dataHora));
        evento.setLocal(local);
        evento.setOrganizador(organizador);

        eventoRepository.save(evento);

        for (int i = 0; i < nomes.size(); i++) {
            Ingresso ingresso = new Ingresso();
            ingresso.setTipo(nomes.get(i));
            ingresso.setPreco(BigDecimal.valueOf(precos.get(i)));
            ingresso.setQuantidadeTotal(quantidades.get(i));
            ingresso.setQuantidadeRestante(quantidades.get(i));
            ingresso.setEvento(evento);

            ingressoRepository.save(ingresso);
        }

        return "redirect:/organizador/meusEventos";
    }
}
