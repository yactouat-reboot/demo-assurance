package fr.exemplia.assurance.devis.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.exemplia.assurance.devis.Devis;
import fr.exemplia.assurance.devis.DevisService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DevisController.class)
class DevisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DevisService devisService;

    @Test
    void etablitUnDevis() throws Exception {
        when(devisService.etablirDevis(any())).thenReturn(
                new Devis(new BigDecimal("500.00"), new BigDecimal("45.00"), new BigDecimal("545.00"),
                        new BigDecimal("45.42")));

        mockMvc.perform(post("/api/devis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"formule":"TOUS_RISQUES","age":40,"puissance":6,"bonusMalus":1.00,
                                 "zone":"C","nbSinistres":0,"jeunePermis":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.primeAnnuelleTtc").value(545.00))
                .andExpect(jsonPath("$.mensualite").value(45.42));
    }

    @Test
    void refuseUnConducteurMineur() throws Exception {
        mockMvc.perform(post("/api/devis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"formule":"TIERS","age":16,"puissance":4,"bonusMalus":1.00,
                                 "zone":"C","nbSinistres":0,"jeunePermis":false}
                                """))
                .andExpect(status().isBadRequest());
    }
}
