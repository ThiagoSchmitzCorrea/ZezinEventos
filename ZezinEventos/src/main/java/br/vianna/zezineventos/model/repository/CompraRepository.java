package br.vianna.zezineventos.model.repository;

import br.vianna.zezineventos.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {
    List<Compra> findByUsuarioEmail(String email);

    @Query("SELECT COALESCE(SUM(c.precoTotal), 0) FROM Compra c WHERE c.cancelada = false")
    BigDecimal sumReceitaTotal();

}
