package pt.ul.fc.css.urbanwheels.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;

import java.util.List;

@Repository
public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {
    List<Manutencao> findByBicicletaIdBicicleta(Long bicicletaId);
    List<Manutencao> findByAdministradorId(Long adminId);

    @Query("""
        SELECT m.administrador.id, COUNT(m)
        FROM Manutencao m
        WHERE EXTRACT(MONTH FROM m.dataInicio) = :mes
        GROUP BY m.administrador.id
        ORDER BY COUNT(m) DESC
    """)
    List<Object[]> countManotencoesNoMes(@Param("mes") int mes);

    // Query corrigida: Bicicleta com mais tempo em manutenção no último ano
    @Query("""
        SELECT m.bicicleta.idBicicleta, m.bicicleta.modelo,
               SUM(
                   CASE 
                   WHEN m.dataFim IS NOT NULL 
                   THEN TIMESTAMPDIFF(SECOND, m.dataInicio, m.dataFim)
                   ELSE TIMESTAMPDIFF(SECOND, m.dataInicio, CURRENT_TIMESTAMP)
                   END
               ) as tempoTotal
        FROM Manutencao m
        WHERE m.dataInicio >= DATEADD(YEAR, -1, CURRENT_DATE)
        GROUP BY m.bicicleta.idBicicleta, m.bicicleta.modelo
        ORDER BY tempoTotal DESC
    """)
    List<Object[]> bicicletaMaisTempoManutencao();
}