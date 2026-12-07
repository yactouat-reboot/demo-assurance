package fr.exemplia.assurance.sinistre;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SinistreService {

    private final List<Sinistre> sinistres = List.of(
            new Sinistre(1L, 1L, LocalDate.of(2024, 11, 4), "Bris de glace", new BigDecimal("320.00")),
            new Sinistre(2L, 1L, LocalDate.of(2025, 6, 21), "Collision", new BigDecimal("2450.90")),
            new Sinistre(3L, 2L, LocalDate.of(2025, 2, 2), "Vol d'accessoire", new BigDecimal("180.00")));

    public List<Sinistre> listerParContrat(Long contratId) {
        return sinistres.stream().filter(s -> s.contratId().equals(contratId)).toList();
    }
}
