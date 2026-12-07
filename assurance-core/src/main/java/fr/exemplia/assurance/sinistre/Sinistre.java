package fr.exemplia.assurance.sinistre;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Sinistre(
        Long id,
        Long contratId,
        LocalDate dateSurvenance,
        String nature,
        BigDecimal montantEstime) {
}
