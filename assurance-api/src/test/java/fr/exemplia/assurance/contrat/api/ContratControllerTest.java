package fr.exemplia.assurance.contrat.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.exemplia.assurance.contrat.Contrat;
import fr.exemplia.assurance.contrat.ContratIntrouvableException;
import fr.exemplia.assurance.contrat.ContratService;
import fr.exemplia.assurance.contrat.Formule;
import fr.exemplia.assurance.contrat.StatutContrat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContratController.class)
class ContratControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContratService contratService;

    private static Contrat contrat(Long id, String souscripteur) {
        return new Contrat(id, "EXE-0000" + id, souscripteur, Formule.TIERS, new BigDecimal("301.55"),
                StatutContrat.ACTIF, LocalDate.of(2024, 1, 15));
    }

    @Test
    void listeLesContrats() throws Exception {
        when(contratService.lister()).thenReturn(List.of(contrat(1L, "Alice Exemple"), contrat(2L, "Bob Modèle")));

        mockMvc.perform(get("/api/contrats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].souscripteur").value("Alice Exemple"))
                .andExpect(jsonPath("$[0].primeAnnuelle").value(301.55));
    }

    @Test
    void renvoie404PourUnContratInconnu() throws Exception {
        when(contratService.trouver(42L)).thenThrow(new ContratIntrouvableException(42L));

        mockMvc.perform(get("/api/contrats/42"))
                .andExpect(status().isNotFound());
    }

    @Test
    void souscrireRenvoie201() throws Exception {
        when(contratService.souscrire(any(), any(), any())).thenReturn(contrat(7L, "Dana Fictive"));

        mockMvc.perform(post("/api/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"souscripteur":"Dana Fictive","formule":"TIERS","primeAnnuelle":301.55}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void souscrireRefuseUneRequeteInvalide() throws Exception {
        mockMvc.perform(post("/api/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"souscripteur":"","formule":"TIERS","primeAnnuelle":0}
                                """))
                .andExpect(status().isBadRequest());
    }
}
