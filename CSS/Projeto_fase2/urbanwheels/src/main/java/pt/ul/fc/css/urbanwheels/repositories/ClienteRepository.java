package pt.ul.fc.css.urbanwheels.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Cliente;

/**
 * Repositório responsável pelo acesso e manipulação dos dados da entidade
 * {@link Cliente} na base de dados.
 *
 * <p>Extende {@link JpaRepository}, herdando automaticamente métodos CRUD
 * (criar, ler, atualizar e eliminar), assim como paginação e ordenação
 * fornecidas pelo Spring Data JPA.</p>
 *
 * <p>A implementação concreta é gerada automaticamente pelo Spring, permitindo
 * a injeção deste repositório nos serviços que necessitam de interagir com
 * dados de clientes.</p>
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}

