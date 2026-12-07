package fr.exemplia.assurance.contrat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/** Stockage en mémoire : suffit pour la démo. Le schéma de la vraie base vit dans le module assurance-ddl. */
@Repository
public class InMemoryContratRepository implements ContratRepository {

    private final Map<Long, Contrat> contrats = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public InMemoryContratRepository() {
        save(new Contrat(null, null, "Alice Exemple", Formule.TOUS_RISQUES,
                new BigDecimal("812.40"), StatutContrat.ACTIF, LocalDate.of(2024, 3, 1)));
        save(new Contrat(null, null, "Bob Modèle", Formule.TIERS,
                new BigDecimal("301.55"), StatutContrat.ACTIF, LocalDate.of(2023, 9, 15)));
        save(new Contrat(null, null, "Chloé Test", Formule.INTERMEDIAIRE,
                new BigDecimal("455.20"), StatutContrat.RESILIE, LocalDate.of(2021, 1, 10)));
    }

    @Override
    public List<Contrat> findAll() {
        return contrats.values().stream().sorted(Comparator.comparing(Contrat::id)).toList();
    }

    @Override
    public Optional<Contrat> findById(Long id) {
        return Optional.ofNullable(contrats.get(id));
    }

    @Override
    public Contrat save(Contrat contrat) {
        Long id = contrat.id() != null ? contrat.id() : sequence.incrementAndGet();
        String numero = contrat.numero() != null ? contrat.numero() : String.format("EXE-%05d", id);
        Contrat enregistre = new Contrat(id, numero, contrat.souscripteur(), contrat.formule(),
                contrat.primeAnnuelle(), contrat.statut(), contrat.dateEffet());
        contrats.put(id, enregistre);
        return enregistre;
    }
}
