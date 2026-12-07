# Modèle d'endpoint

Remplacer `Ressource`, `ressources` et les champs. Un exemple complet existe : `ContratController`, `ContratMapper` et `ContratControllerTest` (package `fr.exemplia.assurance.contrat.api`).

## DTO, mapper MapStruct

```java
public record RessourceDto(Long id, String libelle, BigDecimal montant) {
}

public record NouvelleRessourceRequest(
        @NotBlank String libelle,
        @NotNull @DecimalMin("0.01") BigDecimal montant) {
}

@Mapper
public interface RessourceMapper {

    RessourceDto versDto(Ressource ressource);
}
```

## Contrôleur

```java
@RestController
@RequestMapping("/api/ressources")
@RequiredArgsConstructor
public class RessourceController {

    private final RessourceService ressourceService;
    private final RessourceMapper mapper = Mappers.getMapper(RessourceMapper.class);

    @GetMapping("/{id}")
    public RessourceDto trouver(@PathVariable Long id) {
        return mapper.versDto(ressourceService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RessourceDto creer(@Valid @RequestBody NouvelleRessourceRequest requete) {
        return mapper.versDto(ressourceService.creer(requete.libelle(), requete.montant()));
    }
}
```

## Tests

```java
@WebMvcTest(RessourceController.class)
class RessourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RessourceService ressourceService;

    @Test
    void renvoie404PourUneRessourceInconnue() throws Exception {
        when(ressourceService.trouver(42L)).thenThrow(new RessourceIntrouvableException(42L));

        mockMvc.perform(get("/api/ressources/42")).andExpect(status().isNotFound());
    }
}

class RessourceMapperTest {

    private final RessourceMapper mapper = Mappers.getMapper(RessourceMapper.class);

    @Test
    void convertitUneRessourceEnDto() {
        RessourceDto dto = mapper.versDto(new Ressource(1L, "Libellé", new BigDecimal("12.50")));

        assertThat(dto.montant()).isEqualByComparingTo("12.50");
    }
}
```
