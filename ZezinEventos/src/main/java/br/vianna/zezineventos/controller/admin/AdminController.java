package br.vianna.zezineventos.controller.admin;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Mensagem;
import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;
import br.vianna.zezineventos.model.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private MensagemRepository mensagemRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @GetMapping("/usuariosComuns")
    public String listarUsuariosComuns(Model model) {
        List<UsuarioDTO> usuarios = usuarioRepository.findByTipo(TipoUsuario.COMUM)
                .stream()
                .map(u -> {
                    UsuarioDTO dto = new UsuarioDTO();
                    dto.setId(u.getId());
                    dto.setNome(u.getNome());
                    dto.setEmail(u.getEmail());
                    dto.setTipo(u.getTipo());
                    dto.setAprovado(u.getAprovado());
                    return dto;
                })
                .toList();
        model.addAttribute("usuarios", usuarios);
        return "admin/usuariosComuns";
    }

    @PostMapping("/removerUsuario")
    public String removerUsuario(@RequestParam Long id) {
        usuarioRepository.deleteById(id);
        return "redirect:/admin/usuariosComuns";
    }

    @GetMapping("/organizadores")
    public String listarOrganizadores(Model model) {
        List<Usuario> organizadores = usuarioRepository.findByTipo(TipoUsuario.ORGANIZADOR);

        Map<Long, List<EventoDTO>> eventosMap = new HashMap<>();
        for (Usuario org : organizadores) {
            List<EventoDTO> eventos = eventoRepository.findByOrganizador(org).stream().map(e -> {
                EventoDTO dto = new EventoDTO();
                dto.setId(e.getId());
                dto.setNome(e.getNome());
                return dto;
            }).toList();
            eventosMap.put(org.getId(), eventos);
        }
        model.addAttribute("organizadores", organizadores);
        model.addAttribute("eventosMap", eventosMap);
        return "admin/organizadores";
    }

    @PostMapping("/removerOrganizador")
    public String removerOrganizador(@RequestParam Long id) {
        usuarioRepository.deleteById(id);
        return "redirect:/admin/organizadores";
    }

    @PostMapping("/organizadores/aprovar")
    @ResponseBody
    public ResponseEntity<String> aprovarOrganizador(@RequestParam Long id, @RequestParam boolean aprovado) {
        Optional<Usuario> opt = usuarioRepository.findById(id);
        if (opt.isPresent()) {
            Usuario u = opt.get();
            u.setAprovado(aprovado);
            usuarioRepository.save(u);
            return ResponseEntity.ok("Atualizado");
        }
        return ResponseEntity.badRequest().body("Usuário não encontrado");
    }

    @PostMapping("/mensagem")
    public String enviarMensagem(@RequestParam Long organizadorId,
                                 @RequestParam String titulo,
                                 @RequestParam String conteudo,
                                 @RequestParam(required = false) Long eventoId,
                                 Principal principal) {
        Usuario admin = usuarioRepository.findByEmail(principal.getName());
        Usuario organizador = usuarioRepository.findById(organizadorId).orElse(null);

        if (admin == null || organizador == null) {
            return "redirect:/admin/organizadores?erro";
        }

        Mensagem mensagem = new Mensagem();
        mensagem.setRemetente(admin);
        mensagem.setDestinatario(organizador);
        mensagem.setTitulo(titulo);
        mensagem.setConteudo(conteudo);
        mensagem.setDataEnvio(LocalDateTime.now());

        if (eventoId != null) {
            eventoRepository.findById(eventoId).ifPresent(mensagem::setEvento);
        }

        mensagemRepository.save(mensagem);
        return "redirect:/admin/organizadores";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long numEventos          = eventoRepository.count();
        long numOrganizadores    = usuarioRepository.countByTipo(TipoUsuario.ORGANIZADOR);
        long numUsuariosComuns   = usuarioRepository.countByTipo(TipoUsuario.COMUM);
        BigDecimal totalReceita = compraRepository.sumReceitaTotal();

        model.addAttribute("numEventos", numEventos);
        model.addAttribute("numOrganizadores", numOrganizadores);
        model.addAttribute("numUsuariosComuns", numUsuariosComuns);
        model.addAttribute("totalReceita", totalReceita);

        return "admin/dashboard";
    }

    @GetMapping("/eventos")
    public String listarEventos(Model model) {
        List<EventoDTO> eventos = eventoRepository.findAll()
                .stream()
                .map(e -> {
                    EventoDTO dto = new EventoDTO();
                    dto.setId(e.getId());
                    dto.setNome(e.getNome());
                    dto.setSubtitulo(e.getSubtitulo());
                    dto.setTipo(e.getTipo());
                    dto.setDataHora(e.getDataHora());
                    dto.setLocal(e.getLocal());
                    dto.setOrganizador(e.getOrganizador().getNome());
                    return dto;
                })
                .toList();

        model.addAttribute("eventos", eventos);
        return "admin/eventosCadastrados";
    }
}
