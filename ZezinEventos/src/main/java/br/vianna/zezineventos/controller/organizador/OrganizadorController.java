package br.vianna.zezineventos.controller.organizador;

import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.MensagemDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;
import br.vianna.zezineventos.service.OrganizadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/organizador")
public class OrganizadorController {

    @Autowired
    private OrganizadorService organizadorService;

    @GetMapping("/meusEventos")
    public String meusEventos(Model model, Principal principal) {
        String email = principal.getName();
        model.addAttribute("aprovado", true);
        List<EventoDTO> eventos = organizadorService.listarEventos(email);
        model.addAttribute("eventos", eventos);
        return "organizador/meusEventos";
    }

    @GetMapping("/registrarEvento")
    public String mostrarFormularioEvento() {
        return "organizador/registrarEvento";
    }

    @PostMapping("/registrar")
    public String registrarEvento(@RequestParam String nome,
                                  @RequestParam String subtitulo,
                                  @RequestParam String tipo,
                                  @RequestParam String descricao,
                                  @RequestParam String dataHora,
                                  @RequestParam String local,
                                  @RequestParam List<String> nomes,
                                  @RequestParam List<Double> precos,
                                  @RequestParam List<Integer> quantidades,
                                  Principal principal) {
        organizadorService.criarEvento(principal.getName(), nome, subtitulo,
                tipo, descricao, dataHora, local, nomes, precos, quantidades);
        return "redirect:/organizador/meusEventos";
    }

    @GetMapping("/editarInfoEvento")
    public String editarEventoForm(@RequestParam Long id, Model model, Principal principal) {
        EventoDTO dto = organizadorService.buscarEventoParaEdicao(id, principal.getName());
        model.addAttribute("evento", dto);
        return "organizador/editarInfoEvento";
    }

    @PostMapping("/editarInfoEvento")
    public String editarEvento(@RequestParam Long id,
                               @RequestParam String nome,
                               @RequestParam String subtitulo,
                               @RequestParam String tipo,
                               @RequestParam String descricao,
                               @RequestParam String dataHora,
                               @RequestParam String local,
                               Principal principal) {
        organizadorService.atualizarEvento(id, nome, subtitulo, tipo,
                descricao, dataHora, local, principal.getName());
        return "redirect:/organizador/meusEventos";
    }

    @GetMapping("/perfil")
    public String perfil(Model model, Principal principal) {
        UsuarioDTO dto = organizadorService.obterPerfil(principal.getName());
        model.addAttribute("usuario", dto);
        return "organizador/perfilOrg";
    }

    @PostMapping("/perfil")
    public String atualizarPerfil(@RequestParam String nome,
                                  @RequestParam String email,
                                  @RequestParam(required = false) String senha,
                                  Principal principal) {
        organizadorService.atualizarPerfil(principal.getName(), nome, email, senha);
        return "redirect:/organizador/perfil?sucesso";
    }

    @GetMapping("/mensagens")
    public String minhasMensagens(Model model, Principal principal) {
        List<MensagemDTO> mensagens = organizadorService.listarMensagens(principal.getName());
        model.addAttribute("mensagens", mensagens);
        return "organizador/mensagensAdm";
    }
}