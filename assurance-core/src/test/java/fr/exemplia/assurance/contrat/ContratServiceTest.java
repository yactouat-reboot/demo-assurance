package fr.exemplia.assurance.contrat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContratServiceTest {

    @Mock
    private ContratRepository repository;

    @InjectMocks
    private ContratService service;

    private static Contrat contrat(Long id) {
        return new Contrat(id, "EXE-0000" + id, "Alice Exemple", Formule.TIERS, new BigDecimal("301.55"),
                StatutContrat.ACTIF, LocalDate.of(2024, 1, 15));
    }

    @Test
    void listeLesContratsDuRepository() {
        when(repository.findAll()).thenReturn(List.of(contrat(1L), contrat(2L)));

        assertThat(service.lister()).hasSize(2);
    }

    @Test
    void souscrireEnregistreUnContratActifALaDateDuJour() {
        when(repository.save(any(Contrat.class))).thenAnswer(appel -> appel.getArgument(0));

        service.souscrire("Dana Fictive", Formule.TIERS, new BigDecimal("290.00"));

        ArgumentCaptor<Contrat> capture = ArgumentCaptor.forClass(Contrat.class);
        verify(repository).save(capture.capture());
        assertThat(capture.getValue().statut()).isEqualTo(StatutContrat.ACTIF);
        assertThat(capture.getValue().dateEffet()).isEqualTo(LocalDate.now());
        assertThat(capture.getValue().primeAnnuelle()).isEqualByComparingTo("290.00");
    }

    @Test
    void trouverUnContratInconnuLeveUneException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.trouver(999L))
                .isInstanceOf(ContratIntrouvableException.class)
                .hasMessageContaining("999");
    }
}
