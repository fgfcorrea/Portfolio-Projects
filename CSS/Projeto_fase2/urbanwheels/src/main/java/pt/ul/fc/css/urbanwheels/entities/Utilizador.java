package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidade base abstrata que representa um utilizador do sistema UrbanWheels.
 *
 * <p>Esta classe é a raiz da hierarquia de utilizadores, sendo estendida por
 * tipos concretos como {@link pt.ul.fc.css.urbanwheels.entities.Cliente} e
 * {@link pt.ul.fc.css.urbanwheels.entities.Administrador}.</p>
 *
 * <p>A entidade utiliza herança JPA com a estratégia {@code JOINED}, o que
 * significa que cada subclasse terá a sua própria tabela, sendo todas ligadas
 * à tabela base "utilizador".</p>
 *
 * <p>Os atributos comuns a todos os utilizadores incluem:
 * <ul>
 *     <li><b>idUser</b> — identificador único gerado automaticamente</li>
 *     <li><b>nome</b> — nome do utilizador</li>
 *     <li><b>email</b> — endereço de email único no sistema</li>
 *     <li><b>password</b> — password encriptada</li>
 * </ul>
 * </p>
 *
 * <p>O método {@code equals} e {@code hashCode} têm como base o ID, garantindo
 * consistência na identidade da entidade dentro do contexto de persistência.</p>
 */
@Entity
@Table(name = "utilizador")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_utilizador", discriminatorType = DiscriminatorType.STRING)
public abstract class Utilizador {

    /**
     * Identificador único do utilizador. Gerado automaticamente pelo sistema.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long idUser;

    /**
     * Nome completo do utilizador.
     */
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    /**
     * Email único do utilizador. Também funciona como credencial de login.
     */
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Password encriptada do utilizador.
     */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    /**
     * Construtor vazio exigido pelo JPA.
     */
    public Utilizador() {}

    /**
     * Cria um utilizador com os dados essenciais.
     *
     * @param nome nome do utilizador
     * @param email email único do utilizador
     * @param password password encriptada do utilizador
     */
    public Utilizador(String nome, String email, String password) {
        this.nome = nome;
        this.email = email;
        this.password = password;
    }

    // Getters e Setters
    public Long getId() {
        return idUser;
    }

    public void setId(Long id) {
        this.idUser = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Compara utilizadores com base no seu identificador único.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Utilizador utilizador = (Utilizador) o;
        return Objects.equals(idUser, utilizador.idUser);
    }

    /**
     * Gera hash code baseado no ID do utilizador.
     */
    @Override
    public int hashCode() {
        return Objects.hash(idUser);
    }
}

