package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Mensagem;
import br.vianna.zezineventos.model.TipoUsuario;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;
import br.vianna.zezineventos.model.repository.CompraRepository;
import br.vianna.zezineventos.model.repository.EventoRepository;
import br.vianna.zezineventos.model.repository.MensagemRepository;
import br.vianna.zezineventos.model.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private MensagemRepository mensagemRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Override
    public List<UsuarioDTO> listarUsuariosComuns() {
        return usuarioRepository.findByTipo(TipoUsuario.COMUM)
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
    }

    @Override
    public List<UsuarioDTO> listarOrganizadoresDTO() {
        return usuarioRepository.findByTipo(TipoUsuario.ORGANIZADOR)
                .stream()
                .map(u -> {
                    UsuarioDTO dto = new UsuarioDTO();
                    dto.setId(u.getId());
                    dto.setNome(u.getNome());
                    dto.setEmail(u.getEmail());
                    dto.setTipo(u.getTipo());
                    dto.setAprovado(u.getAprovado());
                    dto.setTotalEventos(eventoRepository.countByOrganizador(u));
                    return dto;
                })
                .toList();
    }

    @Override
    public void removerUsuario(Long usuarioId) {
        usuarioRepository.deleteById(usuarioId);
    }

    @Override
    public Map<Long, List<EventoDTO>> listarOrganizadoresComEventos() {
        return usuarioRepository.findByTipo(TipoUsuario.ORGANIZADOR)
                .stream()
                .collect(Collectors.toMap(
                        Usuario::getId,
                        org -> eventoRepository.findByOrganizador(org)
                                .stream()
                                .map(e -> {
                                    EventoDTO dto = new EventoDTO();
                                    dto.setId(e.getId());
                                    dto.setNome(e.getNome());
                                    return dto;
                                })
                                .toList()
                ));
    }

    @Override
    public void removerOrganizador(Long organizadorId) {
        usuarioRepository.deleteById(organizadorId);
    }

    @Override
    public void aprovarOrganizador(Long organizadorId, boolean aprovado) {
        usuarioRepository.findById(organizadorId).ifPresent(u -> {
            u.setAprovado(aprovado);
            usuarioRepository.save(u);
        });
    }

    @Override
    public void enviarMensagem(Long remetenteId, Long destinatarioId,
                               String titulo, String conteudo, Long eventoId) {
        Usuario admin = usuarioRepository.findById(remetenteId).orElseThrow();
        Usuario organizador = usuarioRepository.findById(destinatarioId).orElseThrow();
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
    }

    @Override
    public long countEventos() {
        return eventoRepository.count();
    }

    @Override
    public long countOrganizadores() {
        return usuarioRepository.countByTipo(TipoUsuario.ORGANIZADOR);
    }

    @Override
    public long countUsuariosComuns() {
        return usuarioRepository.countByTipo(TipoUsuario.COMUM);
    }

    @Override
    public BigDecimal sumReceitaTotal() {
        return compraRepository.sumReceitaTotal();
    }

    @Override
    public List<EventoDTO> listarTodosEventos() {
        return eventoRepository.findAll()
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
    }
}
