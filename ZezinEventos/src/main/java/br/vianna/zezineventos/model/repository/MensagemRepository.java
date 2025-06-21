package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Mensagem;
import br.vianna.zezineventos.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    List<Mensagem> findByDestinatarioOrderByDataEnvioDesc(Usuario destinatario);
}
