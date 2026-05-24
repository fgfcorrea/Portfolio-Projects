package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gabriel
 * @version 1.0
 * Representa um cliente do sistema UrbanWheels.
 *
 * <p>Esta entidade estende {@link Utilizador}, herdando os atributos comuns
 * a todos os utilizadores do sistema e acrescentando propriedades específicas
 * dos clientes, tais como o tipo de subscrição e o histórico de viagens.</p>
 *
 * <p>A classe utiliza herança JPA com a estratégia {@code JOINED}, sendo a
 * tabela "cliente" ligada à tabela base "utilizador" através da chave primária
 * partilhada. É identificado no discriminador de herança como "CLIENTE".</p>
 */
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "id_user")
@DiscriminatorValue("CLIENTE")
public class Cliente extends Utilizador {

    /**
     * Tipo de subscrição do cliente (OCASIONAL,ANUAL, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_subscricao", nullable = false)
    private TipoSubscricao tipoSubscricao;

    /**
     * Lista de viagens realizadas pelo cliente.
     *
     * <p>Relacionamento bidirecional 1:N com {@link Viagem}. A lista é
     * inicializada vazia e mantida sincronizada por meio dos métodos
     * {@link #addViagem(Viagem)} e {@link #removeViagem(Viagem)}.</p>
     */
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Viagem> viagens = new ArrayList<>();

    /**
     * Construtor vazio exigido pelo JPA.
     */
    public Cliente() {}

    /**
     * Cria um novo cliente com os atributos essenciais.
     *
     * @param nome nome completo do cliente
     * @param email email único do cliente
     * @param password password encriptada
     * @param tipoSubscricao tipo de subscrição contratada
     */
    public Cliente(String nome, String email, String password, TipoSubscricao tipoSubscricao) {
        super(nome, email, password);
        this.tipoSubscricao = tipoSubscricao;
    }

    // =============================
    // GETTERS AND SETTERS
    // =============================

    /**
     * Obtém o tipo de subscrição atual do cliente.
     *
     * @return tipo de subscrição
     */
    public TipoSubscricao getTipoSubscricao() {
        return tipoSubscricao;
    }

    /**
     * Define o tipo de subscrição do cliente.
     *
     * @param tipoSubscricao novo tipo de subscrição
     */
    public void setTipoSubscricao(TipoSubscricao tipoSubscricao) {
        this.tipoSubscricao = tipoSubscricao;
    }

    /**
     * Obtém a lista de viagens realizadas pelo cliente.
     *
     * @return lista de viagens
     */
    public List<Viagem> getViagens() {
        return viagens;
    }

    /**
     * Define a lista de viagens associada ao cliente.
     *
     * @param viagens lista de viagens
     */
    public void setViagens(List<Viagem> viagens) {
        this.viagens = viagens;
    }

    /**
     * Adiciona uma viagem ao cliente e atualiza a referência bidirecional.
     *
     * @param v viagem a adicionar
     */
    public void addViagem(Viagem v) {
        viagens.add(v);
        v.setCliente(this);
    }

    /**
     * Remove uma viagem do cliente e atualiza a referência bidirecional.
     *
     * @param v viagem a remover
     */
    public void removeViagem(Viagem v) {
        viagens.remove(v);
        v.setCliente(null);
    }
}

