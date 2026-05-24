package pt.ul.fc.css.urbanwheels.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pt.ul.fc.css.urbanwheels.entities.Bicicletas;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.repositories.EstacaoRepository;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(EstacaoRepository estacaoRepository) {
        return args -> {

            // Clean DB on every run (optional)
            estacaoRepository.deleteAll();

            // ====================================================
            // CREATE 7 STATIONS
            // ====================================================
            Estacao est1 = new Estacao("Lisboa",   new BigDecimal("38.71690"), new BigDecimal("-9.13990"),  12);
            Estacao est2 = new Estacao("Porto",    new BigDecimal("41.15790"), new BigDecimal("-8.62910"),  12);
            Estacao est3 = new Estacao("Coimbra",  new BigDecimal("40.21100"), new BigDecimal("-8.42920"),  10);
            Estacao est4 = new Estacao("Faro",     new BigDecimal("37.01940"), new BigDecimal("-7.93220"),  12);
            Estacao est5 = new Estacao("Braga",    new BigDecimal("41.54540"), new BigDecimal("-8.42650"),   8);
            Estacao est6 = new Estacao("Aveiro",   new BigDecimal("40.64050"), new BigDecimal("-8.65380"),   10);
            Estacao est7 = new Estacao("Évora",    new BigDecimal("38.57140"), new BigDecimal("-7.91350"),   9);

            // ====================================================
            // BIKES FOR LISBOA
            // ====================================================
            est1.addBicicleta(new Bicicletas("Modelo X1", EstadoBicicleta.DISPONIVEL, est1));
            est1.addBicicleta(new Bicicletas("Modelo X2", EstadoBicicleta.DISPONIVEL, est1));
            est1.addBicicleta(new Bicicletas("Modelo X3", EstadoBicicleta.DISPONIVEL, est1));
            est1.addBicicleta(new Bicicletas("Urban Eco", EstadoBicicleta.DISPONIVEL, est1));
            est1.addBicicleta(new Bicicletas("CityRide 300", EstadoBicicleta.DISPONIVEL, est1));

            // ====================================================
            // BIKES FOR PORTO
            // ====================================================
            est2.addBicicleta(new Bicicletas("Bike A1", EstadoBicicleta.DISPONIVEL, est2));
            est2.addBicicleta(new Bicicletas("Bike A2", EstadoBicicleta.DISPONIVEL, est2));
            est2.addBicicleta(new Bicicletas("Modelo X1", EstadoBicicleta.DISPONIVEL, est2));  // repeated
            est2.addBicicleta(new Bicicletas("Urban Eco", EstadoBicicleta.DISPONIVEL, est2)); // in maintenance

            // ====================================================
            // BIKES FOR COIMBRA
            // ====================================================
            est3.addBicicleta(new Bicicletas("Coimbra Bike 1", EstadoBicicleta.DISPONIVEL, est3));
            est3.addBicicleta(new Bicicletas("Coimbra Bike 2", EstadoBicicleta.DISPONIVEL, est3));
            est3.addBicicleta(new Bicicletas("Modelo X2", EstadoBicicleta.DISPONIVEL, est3));  // repeated

            // ====================================================
            // BIKES FOR FARO
            // ====================================================
            est4.addBicicleta(new Bicicletas("Faro Cruiser", EstadoBicicleta.DISPONIVEL, est4));
            est4.addBicicleta(new Bicicletas("Beach Rider", EstadoBicicleta.DISPONIVEL, est4));
            est4.addBicicleta(new Bicicletas("Urban Eco", EstadoBicicleta.DISPONIVEL, est4)); // repeated

            // ====================================================
            // BIKES FOR BRAGA
            // ====================================================
            est5.addBicicleta(new Bicicletas("Braga Classic", EstadoBicicleta.DISPONIVEL, est5));
            est5.addBicicleta(new Bicicletas("Braga MTB", EstadoBicicleta.DISPONIVEL, est5));
            est5.addBicicleta(new Bicicletas("Modelo X3", EstadoBicicleta.DISPONIVEL, est5)); // absent

            // ====================================================
            // BIKES FOR AVEIRO
            // ====================================================
            est6.addBicicleta(new Bicicletas("Aveiro Wind", EstadoBicicleta.DISPONIVEL, est6));
            est6.addBicicleta(new Bicicletas("Modelo X1", EstadoBicicleta.DISPONIVEL, est6)); // repeated
            est6.addBicicleta(new Bicicletas("CityRide 300", EstadoBicicleta.DISPONIVEL, est6)); // maintenance

            // ====================================================
            // BIKES FOR ÉVORA
            // ====================================================
            est7.addBicicleta(new Bicicletas("Evora Speed", EstadoBicicleta.DISPONIVEL, est7));
            est7.addBicicleta(new Bicicletas("Urban Eco", EstadoBicicleta.DISPONIVEL, est7)); // repeated
            est7.addBicicleta(new Bicicletas("Modelo X2", EstadoBicicleta.DISPONIVEL, est7)); // repeated

            // ====================================================
            // SAVE ALL STATIONS (bikes saved via cascade)
            // ====================================================
            estacaoRepository.save(est1);
            estacaoRepository.save(est2);
            estacaoRepository.save(est3);
            estacaoRepository.save(est4);
            estacaoRepository.save(est5);
            estacaoRepository.save(est6);
            estacaoRepository.save(est7);

            System.out.println("🔥 Database initialized with stations + bikes!");
        };
    }
}
