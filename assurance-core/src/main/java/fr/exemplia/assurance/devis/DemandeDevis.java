package fr.exemplia.assurance.devis;

import fr.exemplia.assurance.contrat.Formule;
import java.math.BigDecimal;

/** Profil du conducteur et du véhicule, pour tarifer une formule. */
public record DemandeDevis(
        Formule formule,
        int age,
        int puissance,
        BigDecimal bonusMalus,
        String zone,
        int nbSinistres,
        boolean jeunePermis) {
}
