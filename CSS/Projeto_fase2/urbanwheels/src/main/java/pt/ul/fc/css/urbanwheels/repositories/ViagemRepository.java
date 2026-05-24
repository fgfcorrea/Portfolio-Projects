package pt.ul.fc.css.urbanwheels.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Viagem;

import java.util.List;

@Repository
public interface ViagemRepository extends JpaRepository<Viagem, Long> {
    List<Viagem> findByClienteId(Long clienteId);
    
    @Query("""
        SELECT v.cliente.id, COUNT(v)
        FROM Viagem v
        WHERE EXTRACT(MONTH FROM v.dataInicio) = :mes
        GROUP BY v.cliente.id
        ORDER BY COUNT(v) DESC
    """)
    List<Object[]> countViagensPorClienteNoMes(@Param("mes") int mes);

    // Query de negócio: Estação mais utilizada por um utilizador
    @Query("""
        SELECT v.estacaoOrigem.idEstacao, v.estacaoOrigem.nome, COUNT(v)
        FROM Viagem v
        WHERE v.cliente.id = :clienteId
        GROUP BY v.estacaoOrigem.idEstacao, v.estacaoOrigem.nome
        ORDER BY COUNT(v) DESC
    """)
    List<Object[]> estacaoMaisUtilizadaPorCliente(@Param("clienteId") Long clienteId);

    // Query de negócio: Viagens entre duas estações específicas
    @Query("""
        SELECT v FROM Viagem v
        WHERE v.estacaoOrigem.idEstacao = :origemId
        AND v.estacaoDestino.idEstacao = :destinoId
        ORDER BY v.dataInicio DESC
    """)
    List<Viagem> viagensEntreEstacoes(@Param("origemId") Long origemId, 
                                       @Param("destinoId") Long destinoId);
}