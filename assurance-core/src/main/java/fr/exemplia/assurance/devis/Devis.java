package fr.exemplia.assurance.devis;

import java.math.BigDecimal;

public record Devis(
        BigDecimal primeAnnuelleHt,
        BigDecimal taxes,
        BigDecimal primeAnnuelleTtc,
        BigDecimal mensualite) {
}
