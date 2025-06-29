package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface AdminService {
    List<UsuarioDTO> listarUsuariosComuns();
    List<UsuarioDTO> listarOrganizadoresDTO();
    void removerUsuario(Long usuarioId);
    Map<Long, List<EventoDTO>> listarOrganizadoresComEventos();
    void removerOrganizador(Long organizadorId);
    void aprovarOrganizador(Long organizadorId, boolean aprovado);
    void enviarMensagem(Long remetenteId, Long destinatarioId,
                        String titulo, String conteudo, Long eventoId);
    long countEventos();
    long countOrganizadores();
    long countUsuariosComuns();
    BigDecimal sumReceitaTotal();
    List<EventoDTO> listarTodosEventos();
}
