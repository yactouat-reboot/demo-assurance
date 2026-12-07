package fr.exemplia.assurance.contrat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContratService {

    private final ContratRepository repository;

    public List<Contrat> lister() {
        return repository.findAll();
    }

    public Contrat trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ContratIntrouvableException(id));
    }

    public Contrat souscrire(String souscripteur, Formule formule, BigDecimal primeAnnuelle) {
        Contrat nouveau = new Contrat(null, null, souscripteur, formule, primeAnnuelle,
                StatutContrat.ACTIF, LocalDate.now());
        return repository.save(nouveau);
    }
}
