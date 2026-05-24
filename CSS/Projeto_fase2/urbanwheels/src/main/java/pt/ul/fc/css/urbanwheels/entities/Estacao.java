package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "estacao")
public class Estacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estacao")
    private Long idEstacao;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "latitude", nullable = false)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false)
    private BigDecimal longitude;

    @Column(name = "maxDocas", nullable = false)
    private int maxDocas;

    @OneToMany(mappedBy = "estacao", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bicicletas> bicicletas = new ArrayList<>();

    // =============================
    // CONSTRUCTORS
    // =============================

    public Estacao() {}

    public Estacao(String nome, BigDecimal latitude, BigDecimal longitude, int maxDocas) {
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxDocas = maxDocas;
    }

    // =============================
    // GETTERS AND SETTERS
    // =============================

    public Long getIdEstacao() {
        return idEstacao;
    }

    public void setIdEstacao(Long idEstacao) {
        this.idEstacao = idEstacao;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public int getMaxDocas() {
        return maxDocas;
    }

    public void setMaxDocas(int maxDocas) {
        this.maxDocas = maxDocas;
    }

    public List<Bicicletas> getBicicletas() {
        return bicicletas;
    }

    public void setBicicletas(List<Bicicletas> bicicletas) {
        this.bicicletas = bicicletas;
    }

    public void addBicicleta(Bicicletas bicicleta) {
        bicicletas.add(bicicleta);
        bicicleta.setEstacao(this);
    }

    public void removeBicicleta(Bicicletas bicicleta) {
        bicicletas.remove(bicicleta);
        bicicleta.setEstacao(null);
    }

    // =============================
    // EQUALS & HASHCODE (optional)
    // =============================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Estacao estacao = (Estacao) o;
        return Objects.equals(idEstacao, estacao.idEstacao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEstacao);
    }
}
