// src/main/java/br/vianna/zezineventos/service/OrganizadorServiceImpl.java
package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.Evento;
import br.vianna.zezineventos.model.Ingresso;
import br.vianna.zezineventos.model.Mensagem;
import br.vianna.zezineventos.model.Usuario;
import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.MensagemDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;
import br.vianna.zezineventos.model.repository.EventoRepository;
import br.vianna.zezineventos.model.repository.IngressoRepository;
import br.vianna.zezineventos.model.repository.MensagemRepository;
import br.vianna.zezineventos.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganizadorServiceImpl implements OrganizadorService {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private IngressoRepository ingressoRepository;

    @Autowired
    private MensagemRepository mensagemRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public List<EventoDTO> listarEventos(String email) {
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        return eventoRepository.findByOrganizador(org).stream().map(e -> {
            EventoDTO dto = new EventoDTO();
            dto.setId(e.getId());
            dto.setNome(e.getNome());
            dto.setTipo(e.getTipo());
            dto.setDataHora(e.getDataHora());
            dto.setLocal(e.getLocal());
            dto.setOrganizador(org.getNome());
            return dto;
        }).toList();
    }

    @Override
    public void criarEvento(String email, String nome, String subtitulo, String tipo,
                            String descricao, String dataHora, String local,
                            List<String> nomes, List<Double> precos, List<Integer> quantidades) {
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        Evento e = new Evento();
        e.setNome(nome);
        e.setSubtitulo(subtitulo);
        e.setTipo(tipo);
        e.setDescricao(descricao);
        e.setDataHora(LocalDateTime.parse(dataHora));
        e.setLocal(local);
        e.setOrganizador(org);
        eventoRepository.save(e);
        for (int i = 0; i < nomes.size(); i++) {
            Ingresso ing = new Ingresso();
            ing.setTipo(nomes.get(i));
            ing.setPreco(BigDecimal.valueOf(precos.get(i)));
            ing.setQuantidadeTotal(quantidades.get(i));
            ing.setQuantidadeRestante(quantidades.get(i));
            ing.setEvento(e);
            ingressoRepository.save(ing);
        }
    }

    @Override
    public EventoDTO buscarEventoParaEdicao(Long id, String email) {
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        Evento e = eventoRepository.findById(id).orElseThrow();
        if (!e.getOrganizador().getId().equals(org.getId())) throw new IllegalArgumentException();
        EventoDTO dto = new EventoDTO();
        dto.setId(e.getId());
        dto.setNome(e.getNome());
        dto.setSubtitulo(e.getSubtitulo());
        dto.setTipo(e.getTipo());
        dto.setDescricao(e.getDescricao());
        dto.setDataHora(e.getDataHora());
        dto.setLocal(e.getLocal());
        return dto;
    }

    @Override
    public void atualizarEvento(Long id, String nome, String subtitulo, String tipo,
                                String descricao, String dataHora, String local, String email) {
        Evento e = eventoRepository.findById(id).orElseThrow();
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        if (!e.getOrganizador().getId().equals(org.getId())) throw new IllegalArgumentException();
        e.setNome(nome);
        e.setSubtitulo(subtitulo);
        e.setTipo(tipo);
        e.setDescricao(descricao);
        e.setDataHora(LocalDateTime.parse(dataHora));
        e.setLocal(local);
        eventoRepository.save(e);
    }

    @Override
    public UsuarioDTO obterPerfil(String email) {
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(org.getId());
        dto.setNome(org.getNome());
        dto.setEmail(org.getEmail());
        dto.setTotalEventos(eventoRepository.countByOrganizador(org));
        return dto;
    }

    @Override
    public void atualizarPerfil(String email, String nome, String novoEmail, String senha) {
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        org.setNome(nome);
        org.setEmail(novoEmail);
        if (senha != null && !senha.isBlank()) {
            org.setSenhaHash(passwordEncoder.encode(senha));
        }
        usuarioService.saveUsuario(org);
    }

    @Override
    public List<MensagemDTO> listarMensagens(String email) {
        Usuario org = usuarioService.findByEmail(email).orElseThrow();
        return mensagemRepository.findByDestinatarioOrderByDataEnvioDesc(org)
                .stream().map(m -> {
                    MensagemDTO dto = new MensagemDTO();
                    dto.setId(m.getId());
                    dto.setTitulo(m.getTitulo());
                    dto.setConteudo(m.getConteudo());
                    dto.setDataEnvio(m.getDataEnvio());

                    UsuarioDTO remetenteDto = new UsuarioDTO();
                    remetenteDto.setId(m.getRemetente().getId());
                    remetenteDto.setNome(m.getRemetente().getNome());
                    remetenteDto.setEmail(m.getRemetente().getEmail());
                    remetenteDto.setTipo(m.getRemetente().getTipo());
                    remetenteDto.setAprovado(m.getRemetente().getAprovado());
                    dto.setRemetente(remetenteDto);

                    if (m.getEvento() != null) {
                        EventoDTO eventoDto = new EventoDTO();
                        eventoDto.setId(m.getEvento().getId());
                        eventoDto.setNome(m.getEvento().getNome());
                        eventoDto.setSubtitulo(m.getEvento().getSubtitulo());
                        eventoDto.setTipo(m.getEvento().getTipo());
                        eventoDto.setDataHora(m.getEvento().getDataHora());
                        eventoDto.setLocal(m.getEvento().getLocal());
                        eventoDto.setOrganizador(m.getEvento().getOrganizador().getNome());
                        dto.setEvento(eventoDto);
                    }

                    return dto;
                }).toList();
    }
}
