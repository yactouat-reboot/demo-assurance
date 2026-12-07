package fr.exemplia.assurance.devis.api;

import fr.exemplia.assurance.contrat.Formule;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DemandeDevisRequest(
        @NotNull Formule formule,
        @Min(18) @Max(99) int age,
        @Min(1) @Max(60) int puissance,
        @NotNull @DecimalMin("0.50") @DecimalMax("3.50") BigDecimal bonusMalus,
        String zone,
        @Min(0) int nbSinistres,
        boolean jeunePermis) {
}
