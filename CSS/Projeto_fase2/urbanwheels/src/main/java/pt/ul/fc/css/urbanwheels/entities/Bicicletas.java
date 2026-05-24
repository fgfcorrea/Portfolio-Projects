package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "bicicletas")
public class Bicicletas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bicicleta")
    private Long idBicicleta;

    @Column(name = "modelo", nullable = false, length = 100)
    private String modelo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_bicicleta", nullable = false)
    private EstadoBicicleta estadoBicicleta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estacao")
    private Estacao estacao;

    @OneToMany(mappedBy = "bicicleta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Viagem> viagens = new ArrayList<>();

    @OneToMany(mappedBy = "bicicleta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Manutencao> manutencoes = new ArrayList<>();

    // =============================
    // CONSTRUCTORS
    // =============================

    public Bicicletas() {}

    public Bicicletas(String modelo, EstadoBicicleta estadoBicicleta, Estacao estacao) {
        this.modelo = modelo;
        this.estadoBicicleta = estadoBicicleta;
        this.estacao = estacao;
    }

    // =============================
    // GETTERS AND SETTERS
    // =============================

    public Long getIdBicicleta() {
        return idBicicleta;
    }

    public void setIdBicicleta(Long idBicicleta) {
        this.idBicicleta = idBicicleta;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public EstadoBicicleta getEstadoBicicleta() {
        return estadoBicicleta;
    }

    public void setEstadoBicicleta(EstadoBicicleta estadoBicicleta) {
        this.estadoBicicleta = estadoBicicleta;
    }

    public Estacao getEstacao() {
        return estacao;
    }

    public void setEstacao(Estacao estacao) {
        this.estacao = estacao;
    }

    public List<Viagem> getViagens() {
        return viagens;
    }

    public void setViagens(List<Viagem> viagens) {
        this.viagens = viagens;
    }

    public List<Manutencao> getManutencoes() {
        return manutencoes;
    }

    public void setManutencoes(List<Manutencao> manutencoes) {
        this.manutencoes = manutencoes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Bicicletas)) return false;
        Bicicletas that = (Bicicletas) o;
        return Objects.equals(idBicicleta, that.idBicicleta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idBicicleta);
    }
}