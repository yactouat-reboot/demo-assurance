package fr.exemplia.assurance.devis.api;

import fr.exemplia.assurance.devis.DevisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mapstruct.factory.Mappers;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/devis")
@RequiredArgsConstructor
public class DevisController {

    private final DevisService devisService;
    private final DevisMapper mapper = Mappers.getMapper(DevisMapper.class);

    @PostMapping
    public DevisDto etablir(@Valid @RequestBody DemandeDevisRequest requete) {
        return mapper.versDto(devisService.etablirDevis(mapper.versDemande(requete)));
    }
}
