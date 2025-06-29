package br.vianna.zezineventos.controller.admin;

import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;
import br.vianna.zezineventos.service.AdminService;
import br.vianna.zezineventos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/usuariosComuns")
    public String listarUsuariosComuns(Model model) {
        List<UsuarioDTO> usuarios = adminService.listarUsuariosComuns();
        model.addAttribute("usuarios", usuarios);
        return "admin/usuariosComuns";
    }

    @PostMapping("/removerUsuario")
    public String removerUsuario(@RequestParam Long id) {
        adminService.removerUsuario(id);
        return "redirect:/admin/usuariosComuns";
    }

    @GetMapping("/organizadores")
    public String listarOrganizadores(Model model) {
        List<UsuarioDTO> organizadores = adminService.listarOrganizadoresDTO();
        Map<Long, List<EventoDTO>> eventosMap = adminService.listarOrganizadoresComEventos();
        model.addAttribute("organizadores", organizadores);
        model.addAttribute("eventosMap", eventosMap);
        return "admin/organizadores";
    }

    @PostMapping("/removerOrganizador")
    public String removerOrganizador(@RequestParam Long id) {
        adminService.removerOrganizador(id);
        return "redirect:/admin/organizadores";
    }

    @PostMapping("/organizadores/aprovar")
    @ResponseBody
    public String aprovarOrganizador(@RequestParam Long id, @RequestParam boolean aprovado) {
        adminService.aprovarOrganizador(id, aprovado);
        return "Atualizado";
    }

    @PostMapping("/mensagem")
    public String enviarMensagem(@RequestParam Long organizadorId,
                                 @RequestParam String titulo,
                                 @RequestParam String conteudo,
                                 @RequestParam(required = false) Long eventoId,
                                 Principal principal) {
        Long adminId = usuarioService.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Admin não encontrado"))
                .getId();
        adminService.enviarMensagem(adminId, organizadorId, titulo, conteudo, eventoId);
        return "redirect:/admin/organizadores";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long numEventos = adminService.countEventos();
        long numOrganizadores = adminService.countOrganizadores();
        long numUsuariosComuns = adminService.countUsuariosComuns();
        BigDecimal totalReceita = adminService.sumReceitaTotal();
        model.addAttribute("numEventos", numEventos);
        model.addAttribute("numOrganizadores", numOrganizadores);
        model.addAttribute("numUsuariosComuns", numUsuariosComuns);
        model.addAttribute("totalReceita", totalReceita);
        return "admin/dashboard";
    }

    @GetMapping("/eventos")
    public String listarEventos(Model model) {
        List<EventoDTO> eventos = adminService.listarTodosEventos();
        model.addAttribute("eventos", eventos);
        return "admin/eventosCadastrados";
    }
}
