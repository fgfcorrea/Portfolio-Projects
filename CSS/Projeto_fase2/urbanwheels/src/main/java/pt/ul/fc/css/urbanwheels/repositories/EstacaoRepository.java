package pt.ul.fc.css.urbanwheels.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Estacao;

import java.util.List;

@Repository
public interface EstacaoRepository extends JpaRepository<Estacao, Long> {
    
    // Query de negócio: Estações com mais bicicletas disponíveis
    @Query("""
        SELECT e.idEstacao, e.nome, COUNT(b)
        FROM Estacao e
        JOIN e.bicicletas b
        WHERE b.estadoBicicleta = pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta.DISPONIVEL
        GROUP BY e.idEstacao, e.nome
        ORDER BY COUNT(b) DESC
    """)
    List<Object[]> estacoesComMaisBicicletasDisponiveis();
}