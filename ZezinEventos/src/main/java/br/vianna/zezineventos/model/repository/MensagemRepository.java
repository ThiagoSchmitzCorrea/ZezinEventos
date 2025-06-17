package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Mensagem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
}
