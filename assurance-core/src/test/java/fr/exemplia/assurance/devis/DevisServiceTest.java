package fr.exemplia.assurance.devis;

import static org.assertj.core.api.Assertions.assertThat;

import fr.exemplia.assurance.contrat.Formule;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

class DevisServiceTest {

    private final DevisService service = new DevisService(new TarifCalculateur(),
            new DevisProperties(new BigDecimal("0.09")));

    private static DemandeDevis demande(Formule formule, int age) {
        return new DemandeDevis(formule, age, 6, BigDecimal.ONE, "C", 0, false);
    }

    @Test
    void ajouteLesTaxesALaPrimeHorsTaxes() {
        Devis devis = service.etablirDevis(demande(Formule.TOUS_RISQUES, 40));

        BigDecimal taxesAttendues = devis.primeAnnuelleHt().multiply(new BigDecimal("0.09"))
                .setScale(2, RoundingMode.HALF_UP);
        assertThat(devis.taxes()).isEqualByComparingTo(taxesAttendues);
        assertThat(devis.primeAnnuelleTtc()).isEqualByComparingTo(devis.primeAnnuelleHt().add(devis.taxes()));
    }

    @Test
    void calculeLaMensualiteSurDouzeMois() {
        Devis devis = service.etablirDevis(demande(Formule.INTERMEDIAIRE, 35));

        assertThat(devis.mensualite().multiply(new BigDecimal("12")))
                .isBetween(devis.primeAnnuelleTtc().subtract(new BigDecimal("0.10")),
                        devis.primeAnnuelleTtc().add(new BigDecimal("0.10")));
    }

    @Test
    void unJeuneConducteurPayePlusCherQuUnConducteurConfirme() {
        Devis jeune = service.etablirDevis(demande(Formule.TOUS_RISQUES, 19));
        Devis confirme = service.etablirDevis(demande(Formule.TOUS_RISQUES, 45));

        assertThat(jeune.primeAnnuelleTtc()).isGreaterThan(confirme.primeAnnuelleTtc());
    }
}
