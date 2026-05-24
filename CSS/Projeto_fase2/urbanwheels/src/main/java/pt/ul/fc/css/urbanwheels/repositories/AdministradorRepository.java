package pt.ul.fc.css.urbanwheels.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Administrador;

/**
 * Repositório responsável pelo acesso e manipulação dos dados da entidade
 * {@link Administrador} na base de dados.
 *
 * <p>Ao estender {@link JpaRepository}, este repositório obtém automaticamente
 * um conjunto completo de operações CRUD, além de funcionalidades adicionais
 * como paginação e ordenação.</p>
 *
 * <p>O Spring Data JPA fornece a implementação deste repositório em tempo de execução,
 * permitindo a sua utilização direta nos serviços da aplicação.</p>
 */
@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
}

