package fr.exemplia.assurance.devis;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Paramètres de tarification, lus sous le préfixe {@code exemplia.devis} de application.properties.
 *
 * @param tauxTaxes taxe sur les conventions d'assurance, appliquée à la prime hors taxes (0.09 = 9 %)
 */
@ConfigurationProperties("exemplia.devis")
public record DevisProperties(BigDecimal tauxTaxes) {
}
