package fr.exemplia.assurance.devis.api;

import java.math.BigDecimal;

public record DevisDto(
        BigDecimal primeAnnuelleHt,
        BigDecimal taxes,
        BigDecimal primeAnnuelleTtc,
        BigDecimal mensualite) {
}
