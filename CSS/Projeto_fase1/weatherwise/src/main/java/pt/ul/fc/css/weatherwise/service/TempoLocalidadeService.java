package pt.ul.fc.css.weatherwise.service;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.stereotype.Service;

import pt.ul.fc.css.weatherwise.rdgw.TempoLocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.rdgw.Auditoria_ConsultaRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dto.TempoLocalidadeDTO;
import pt.ul.fc.css.weatherwise.business.AuditoriaTransactionScripts;


@Service
public class TempoLocalidadeService {
    
    public List<TempoLocalidadeDTO> getTodayWeather(BigDecimal latitude, BigDecimal longitude, int id) {
    try {
        List<TempoLocalidadeRowDataGateway> entries =
            TempoLocalidadeRowDataGateway.meteorologia_hoje_coords(latitude, longitude);

        if (entries.isEmpty()) {
            return null;
        }

      
        Auditoria_ConsultaRowDataGateway audit =
            new Auditoria_ConsultaRowDataGateway(id, entries.get(0).getId_localidade());
        audit.insert();

        AuditoriaTransactionScripts.showAuditHistory();

        return entries.stream()
            .map(e -> new TempoLocalidadeDTO(
                e.getId_localidade(),
                e.getTemperatura(),
                e.getCondicao(),
                e.getData_registo()))
            .toList();

    } catch (PersistenceException e) {
        System.err.println("Erro ao obter meteorologia do dia: " + e.getMessage());
        return null;
    }
}

    
}
