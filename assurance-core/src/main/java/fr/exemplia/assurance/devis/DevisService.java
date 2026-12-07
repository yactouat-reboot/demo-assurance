package fr.exemplia.assurance.devis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DevisService {

    private final TarifCalculateur tarifCalculateur;
    private final DevisProperties proprietes;

    public Devis etablirDevis(DemandeDevis demande) {
        BigDecimal primeHt = tarifCalculateur.calculerPrime(
                demande.formule().name(), demande.age(), demande.puissance(), demande.bonusMalus(),
                demande.zone(), demande.nbSinistres(), demande.jeunePermis());
        BigDecimal taxes = primeHt.multiply(proprietes.tauxTaxes()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal primeTtc = primeHt.add(taxes);
        BigDecimal mensualite = primeTtc.divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        return new Devis(primeHt, taxes, primeTtc, mensualite);
    }
}
