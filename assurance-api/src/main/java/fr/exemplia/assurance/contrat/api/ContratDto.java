package fr.exemplia.assurance.contrat.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratDto(
        Long id,
        String numero,
        String souscripteur,
        String formule,
        BigDecimal primeAnnuelle,
        String statut,
        LocalDate dateEffet) {
}
