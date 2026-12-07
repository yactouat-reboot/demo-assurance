package fr.exemplia.assurance.contrat;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class InMemoryContratRepositoryTest {

    private final InMemoryContratRepository repository = new InMemoryContratRepository();

    @Test
    void contientLesContratsDeDemonstration() {
        assertThat(repository.findAll()).hasSize(3);
    }

    @Test
    void enregistreUnContratAvecUnIdentifiantEtUnNumero() {
        Contrat enregistre = repository.save(new Contrat(null, null, "Dana Fictive", Formule.TIERS,
                new BigDecimal("290.00"), StatutContrat.ACTIF, null));

        assertThat(enregistre.id()).isNotNull();
        assertThat(enregistre.numero()).startsWith("EXE-");
        assertThat(repository.findById(enregistre.id())).contains(enregistre);
    }
}
