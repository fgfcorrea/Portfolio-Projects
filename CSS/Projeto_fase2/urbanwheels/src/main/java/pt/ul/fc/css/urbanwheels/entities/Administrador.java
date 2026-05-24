package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gabriel 
 * @version 1.0
 * Representa um administrador do sistema UrbanWheels.
 *
 * <p>Esta entidade herda de {@link Utilizador}, beneficiando dos atributos
 * comuns a todos os utilizadores, como nome, email e password. Além disso,
 * o administrador possui a responsabilidade de registar e gerir manutenções,
 * sendo por isso associado a uma lista de registos de {@link Manutencao}.</p>
 *
 * <p>A classe utiliza herança JPA com estratégia {@code JOINED}, estando a
 * tabela "administrador" ligada à tabela "utilizador" via chave primária
 * partilhada definida em {@link PrimaryKeyJoinColumn}.</p>
 */
@Entity
@Table(name = "administrador")
@PrimaryKeyJoinColumn(name = "id_user")
public class Administrador extends Utilizador {

    /**
     * Lista de manutenções registadas pelo administrador.
     *
     * <p>Relacionamento bidirecional 1:N com {@link Manutencao}. Cada
     * manutenção identifica este administrador como o responsável pelo
     * registo. A coleção é carregada de forma preguiçosa (LAZY).</p>
     */
    @OneToMany(mappedBy = "administrador", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Manutencao> manutencoesRegistadas = new ArrayList<>();

    /**
     * Construtor vazio necessário para funcionamento do JPA.
     */
    public Administrador() {
        super();
    }

    /**
     * Cria um administrador com os dados obrigatórios.
     *
     * @param nome nome completo do administrador
     * @param email email único do administrador
     * @param password password encriptada
     */
    public Administrador(String nome, String email, String password) {
        super(nome, email, password);
    }

    /**
     * Obtém a lista de manutenções registadas pelo administrador.
     *
     * @return lista de manutenções
     */
    public List<Manutencao> getManutencoesRegistadas() {
        return manutencoesRegistadas;
    }

    /**
     * Define a lista de manutenções registadas.
     *
     * @param manutencoesRegistadas nova lista de manutenções
     */
    public void setManutencoesRegistadas(List<Manutencao> manutencoesRegistadas) {
        this.manutencoesRegistadas = manutencoesRegistadas;
    }

    /**
     * Adiciona uma manutenção à lista e atualiza a referência bidirecional.
     *
     * @param m manutenção a adicionar
     */
    public void addManutencao(Manutencao m) {
        manutencoesRegistadas.add(m);
        m.setAdministrador(this);
    }

    /**
     * Remove uma manutenção da lista e atualiza a referência bidirecional.
     *
     * @param m manutenção a remover
     */
    public void removeManutencao(Manutencao m) {
        manutencoesRegistadas.remove(m);
        m.setAdministrador(null); 
    }
}

