package pt.ul.fc.css.urbanwheels.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Bicicletas;
import pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta;
import java.util.List;

@Repository

public interface BicicletasRepository extends JpaRepository<Bicicletas, Long> {
     List<Bicicletas> findByEstadoBicicleta(EstadoBicicleta estadoBicicleta);
}
