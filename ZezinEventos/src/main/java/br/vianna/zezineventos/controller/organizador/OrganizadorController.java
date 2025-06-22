package br.vianna.zezineventos.controller.organizador;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;
import br.vianna.zezineventos.model.Mensagem;
import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.MensagemDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;
import br.vianna.zezineventos.model.repository.EventoRepository;
import br.vianna.zezineventos.model.repository.IngressoRepository;
import br.vianna.zezineventos.model.repository.MensagemRepository;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/organizador")
public class OrganizadorController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private IngressoRepository ingressoRepository;

    @Autowired
    private MensagemRepository mensagemRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/meusEventos")
    public String meusEventos(Model model, Principal principal) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());

        if (organizador.getAprovado() == null || !organizador.getAprovado()) {
            model.addAttribute("aprovado", false);
            return "organizador/meusEventos";
        }

        List<EventoDTO> eventos = eventoRepository.findByOrganizador(organizador)
                .stream()
                .map(e -> {
                    EventoDTO dto = new EventoDTO();
                    dto.setId(e.getId());
                    dto.setNome(e.getNome());
                    dto.setTipo(e.getTipo());
                    dto.setDataHora(e.getDataHora());
                    dto.setLocal(e.getLocal());
                    dto.setOrganizador(organizador.getNome());
                    return dto;
                })
                .toList();

        model.addAttribute("aprovado", true);
        model.addAttribute("eventos", eventos);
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


    @GetMapping("/editarInfoEvento")
    public String editarEventoForm(@RequestParam Long id, Model model, Principal principal) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());
        Evento evento = eventoRepository.findById(id).orElse(null);
        if (evento == null || !evento.getOrganizador().getId().equals(organizador.getId())) {
            return "redirect:/organizador/meusEventos";
        }
        model.addAttribute("evento", evento);
        return "organizador/editarInfoEvento";
    }

    @PostMapping("/editarInfoEvento")
    public String editarEvento(
            @RequestParam Long id,
            @RequestParam String nome,
            @RequestParam String subtitulo,
            @RequestParam String tipo,
            @RequestParam String descricao,
            @RequestParam String dataHora,
            @RequestParam String local,
            Principal principal) {

        Usuario organizador = usuarioRepository.findByEmail(principal.getName());
        Evento evento = eventoRepository.findById(id).orElse(null);
        if (evento == null || !evento.getOrganizador().getId().equals(organizador.getId())) {
            return "redirect:/organizador/meusEventos";
        }
        evento.setNome(nome);
        evento.setSubtitulo(subtitulo);
        evento.setTipo(tipo);
        evento.setDescricao(descricao);
        evento.setDataHora(LocalDateTime.parse(dataHora));
        evento.setLocal(local);
        eventoRepository.save(evento);
        return "redirect:/organizador/meusEventos";
    }

    @GetMapping("/perfil")
    public String perfil(Model model, Principal principal) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());
        int totalEventos = eventoRepository.countByOrganizador(organizador);
        model.addAttribute("usuario", organizador);
        model.addAttribute("totalEventos", totalEventos);
        return "organizador/perfilOrg";
    }

    @PostMapping("/perfil")
    public String atualizarPerfil(@RequestParam String nome,
                                  @RequestParam String email,
                                  @RequestParam(required = false) String senha,
                                  Principal principal) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());
        organizador.setNome(nome);
        organizador.setEmail(email);
        if (senha != null && !senha.isBlank()) {
            organizador.setSenhaHash(passwordEncoder.encode(senha));
        }
        usuarioRepository.save(organizador);
        return "redirect:/organizador/perfil?sucesso";
    }

    @GetMapping("/mensagens")
    public String minhasMensagens(Model model, Principal principal) {
        Usuario organizador = usuarioRepository.findByEmail(principal.getName());

        List<MensagemDTO> mensagens = mensagemRepository.findByDestinatarioOrderByDataEnvioDesc(organizador)
                .stream()
                .map(m -> {
                    MensagemDTO dto = new MensagemDTO();
                    dto.setId(m.getId());
                    dto.setTitulo(m.getTitulo());
                    dto.setConteudo(m.getConteudo());

                    UsuarioDTO remetenteDTO = new UsuarioDTO();
                    remetenteDTO.setNome(m.getRemetente().getNome());
                    dto.setRemetente(remetenteDTO);

                    if (m.getEvento() != null) {
                        EventoDTO eventoDTO = new EventoDTO();
                        eventoDTO.setNome(m.getEvento().getNome());
                        dto.setEvento(eventoDTO);
                    }

                    dto.setDataEnvio(m.getDataEnvio());
                    return dto;
                })
                .toList();
        model.addAttribute("mensagens", mensagens);
        return "organizador/mensagensAdm";
    }
}


