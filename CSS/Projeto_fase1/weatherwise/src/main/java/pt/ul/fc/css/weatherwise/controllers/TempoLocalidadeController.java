package pt.ul.fc.css.weatherwise.controllers;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; 
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pt.ul.fc.css.weatherwise.service.TempoLocalidadeService;
import pt.ul.fc.css.weatherwise.dto.TempoLocalidadeDTO; 

@RestController
@RequestMapping("/api/weath")
@Validated
@Tag(name = "Ver tempo", description = "Endpoints para consultar a condição meteorológica")
public class TempoLocalidadeController {

  
  
    @Autowired
    TempoLocalidadeService tempoLocalidadeService;

   
    @Operation(summary = "Obtém o clima mais recente por coordenadas")
    @GetMapping("/today/{latitude}/{longitude}/{id}")
public ResponseEntity<List<TempoLocalidadeDTO>> getTodayWeather(
        @PathVariable("latitude") BigDecimal latitude,
        @PathVariable("longitude") BigDecimal longitude,
        @PathVariable("id") int id) {

    List<TempoLocalidadeDTO> list =
        tempoLocalidadeService.getTodayWeather(latitude, longitude, id);

    if (list == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(list);
}
}
