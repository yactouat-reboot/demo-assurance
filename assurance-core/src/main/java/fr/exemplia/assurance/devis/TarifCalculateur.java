package fr.exemplia.assurance.devis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Calcul de la prime annuelle d'un contrat auto. Les arrondis sont volontairement hétérogènes
 * (HALF_EVEN, HALF_UP, CEILING) et les cas particuliers nombreux : c'est une règle métier, pas un défaut.
 */
@Component
public class TarifCalculateur {

    private static final Map<String, BigDecimal> BASE = Map.of(
            "TIERS", new BigDecimal("280.00"),
            "INTERMEDIAIRE", new BigDecimal("410.00"),
            "TOUS_RISQUES", new BigDecimal("655.00"));

    private static final Map<String, BigDecimal> ZONE = Map.of(
            "A", new BigDecimal("1.30"),
            "B", new BigDecimal("1.12"),
            "C", new BigDecimal("1.00"),
            "D", new BigDecimal("0.93"));

    /**
     * @param formule     TIERS, INTERMEDIAIRE ou TOUS_RISQUES
     * @param age         âge du conducteur principal
     * @param puissance   puissance fiscale (CV)
     * @param bonusMalus  coefficient de bonus-malus (0.50 à 3.50)
     * @param zone        zone tarifaire A, B, C ou D (toute autre valeur : C)
     * @param nbSinistres sinistres responsables des 36 derniers mois
     * @param jeunePermis permis de moins de 3 ans
     * @return prime annuelle hors taxes, 2 décimales
     */
    public BigDecimal calculerPrime(String formule, int age, int puissance, BigDecimal bonusMalus,
                                    String zone, int nbSinistres, boolean jeunePermis) {
        BigDecimal base = BASE.get(formule);
        if (base == null) {
            throw new IllegalArgumentException("Formule inconnue : " + formule);
        }
        BigDecimal z = ZONE.getOrDefault(zone == null ? "C" : zone.toUpperCase(), ZONE.get("C"));

        BigDecimal prime = base.multiply(z).setScale(2, RoundingMode.HALF_EVEN);

        // puissance : palier de 0.04 par CV au-delà de 5, plafonné à 12 CV
        int cv = Math.min(puissance, 12);
        if (cv > 5) {
            prime = prime.multiply(BigDecimal.ONE.add(new BigDecimal("0.04").multiply(new BigDecimal(cv - 5))));
            prime = prime.setScale(2, RoundingMode.HALF_UP);
        }

        // âge
        BigDecimal coefAge;
        if (age < 21) {
            coefAge = new BigDecimal("1.85");
        } else if (age < 25) {
            coefAge = new BigDecimal("1.45");
        } else if (age <= 65) {
            coefAge = BigDecimal.ONE;
        } else if (age <= 75) {
            coefAge = new BigDecimal("1.10");
        } else {
            coefAge = new BigDecimal("1.28");
        }
        // le jeune permis ne se cumule pas avec l'âge : on garde le plus sévère
        if (jeunePermis && coefAge.compareTo(new BigDecimal("1.45")) < 0) {
            coefAge = new BigDecimal("1.45");
        }
        prime = prime.multiply(coefAge).setScale(2, RoundingMode.HALF_UP);

        // bonus-malus borné ; le bonus ne joue pas sur la formule TIERS en zone A
        BigDecimal bm = bonusMalus.max(new BigDecimal("0.50")).min(new BigDecimal("3.50"));
        if (!("TIERS".equals(formule) && "A".equalsIgnoreCase(zone) && bm.compareTo(BigDecimal.ONE) < 0)) {
            prime = prime.multiply(bm).setScale(2, RoundingMode.HALF_EVEN);
        }

        // sinistres : +12 % pour le premier, +9 % par sinistre suivant ; ignorés au-delà de 4
        if (nbSinistres > 0) {
            int n = Math.min(nbSinistres, 4);
            BigDecimal majoration = new BigDecimal("0.12");
            for (int i = 1; i < n; i++) {
                majoration = majoration.add(new BigDecimal("0.09"));
            }
            prime = prime.add(prime.multiply(majoration)).setScale(2, RoundingMode.HALF_UP);
        }

        // plancher commercial, puis arrondi aux 5 centimes supérieurs (sauf TIERS : au centime)
        BigDecimal plancher = new BigDecimal("190.00");
        if (prime.compareTo(plancher) < 0) {
            prime = plancher;
        }
        if (!"TIERS".equals(formule)) {
            BigDecimal vingt = new BigDecimal("20");
            prime = prime.multiply(vingt).setScale(0, RoundingMode.CEILING)
                    .divide(vingt, 2, RoundingMode.UNNECESSARY);
        }
        return prime;
    }
}
