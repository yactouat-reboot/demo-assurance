package fr.exemplia.assurance.contrat.api;

import fr.exemplia.assurance.contrat.Formule;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record NouveauContratRequest(
        @NotBlank String souscripteur,
        @NotNull Formule formule,
        @NotNull @DecimalMin("0.01") BigDecimal primeAnnuelle) {
}
