package pt.ul.fc.css.urbanwheels.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Utilizador;

/**
 * Repositório responsável pelo acesso e manipulação dos dados da entidade
 * {@link Utilizador} na base de dados.
 *
 * <p>Esta interface estende {@link JpaRepository}, fornecendo métodos
 * CRUD completos (criação, leitura, atualização e remoção), assim como
 * funcionalidades de paginação e ordenação disponibilizadas pelo Spring Data JPA.</p>
 *
 * <p>O Spring gera automaticamente a implementação concreta deste repositório
 * em tempo de execução, permitindo que seja injetado e utilizado nos serviços
 * da aplicação.</p>
 */
@Repository
public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {

    /**
     * Verifica se existe um utilizador registado com o email especificado.
     *
     * <p>A query correspondente é gerada automaticamente com base no nome
     * do método, seguindo a convenção do Spring Data JPA.</p>
     *
     * @param email o email a verificar
     * @return {@code true} caso já exista um utilizador com o email fornecido;
     *         {@code false} caso contrário
     */
    boolean existsByEmail(String email);
    Optional<Utilizador> findByEmail(String email);
}

