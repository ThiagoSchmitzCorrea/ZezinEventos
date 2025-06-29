package br.vianna.zezineventos.service;

import br.vianna.zezineventos.model.dto.EventoDTO;
import br.vianna.zezineventos.model.dto.MensagemDTO;
import br.vianna.zezineventos.model.dto.UsuarioDTO;

import java.util.List;

public interface OrganizadorService {
    List<EventoDTO> listarEventos(String email);
    void criarEvento(String email, String nome, String subtitulo, String tipo,
                     String descricao, String dataHora, String local,
                     List<String> nomes, List<Double> precos, List<Integer> quantidades);
    EventoDTO buscarEventoParaEdicao(Long id, String email);
    void atualizarEvento(Long id, String nome, String subtitulo, String tipo,
                         String descricao, String dataHora, String local, String email);
    UsuarioDTO obterPerfil(String email);
    void atualizarPerfil(String email, String nome, String novoEmail, String senha);
    List<MensagemDTO> listarMensagens(String email);
}
