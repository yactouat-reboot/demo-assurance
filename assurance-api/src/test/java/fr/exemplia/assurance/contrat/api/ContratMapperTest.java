package fr.exemplia.assurance.contrat.api;

import static org.assertj.core.api.Assertions.assertThat;

import fr.exemplia.assurance.contrat.Contrat;
import fr.exemplia.assurance.contrat.Formule;
import fr.exemplia.assurance.contrat.StatutContrat;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ContratMapperTest {

    private final ContratMapper mapper = Mappers.getMapper(ContratMapper.class);

    @Test
    void convertitUnContratEnDtoAvecFormuleEtStatutEnTexte() {
        Contrat contrat = new Contrat(1L, "EXE-00001", "Alice Exemple", Formule.TOUS_RISQUES,
                new BigDecimal("812.40"), StatutContrat.ACTIF, LocalDate.of(2024, 3, 1));

        ContratDto dto = mapper.versDto(contrat);

        assertThat(dto.numero()).isEqualTo("EXE-00001");
        assertThat(dto.formule()).isEqualTo("TOUS_RISQUES");
        assertThat(dto.statut()).isEqualTo("ACTIF");
        assertThat(dto.primeAnnuelle()).isEqualByComparingTo("812.40");
        assertThat(dto.dateEffet()).isEqualTo(LocalDate.of(2024, 3, 1));
    }
}
