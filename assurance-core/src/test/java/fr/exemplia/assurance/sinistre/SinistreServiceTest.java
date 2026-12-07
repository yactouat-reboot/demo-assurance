package fr.exemplia.assurance.sinistre;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SinistreServiceTest {

    private final SinistreService service = new SinistreService();

    @Test
    void listeLesSinistresDUnContrat() {
        assertThat(service.listerParContrat(1L)).hasSize(2);
    }

    @Test
    void renvoieUneListeVidePourUnContratSansSinistre() {
        assertThat(service.listerParContrat(3L)).isEmpty();
    }
}
