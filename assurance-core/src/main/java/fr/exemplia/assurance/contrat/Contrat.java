package fr.exemplia.assurance.contrat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Contrat(
        Long id,
        String numero,
        String souscripteur,
        Formule formule,
        BigDecimal primeAnnuelle,
        StatutContrat statut,
        LocalDate dateEffet) {
}
