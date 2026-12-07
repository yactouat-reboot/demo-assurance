package fr.exemplia.assurance.contrat.api;

import fr.exemplia.assurance.contrat.ContratService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final ContratService contratService;
    private final ContratMapper mapper = Mappers.getMapper(ContratMapper.class);

    @GetMapping
    public List<ContratDto> lister() {
        return mapper.versDtos(contratService.lister());
    }

    @GetMapping("/{id}")
    public ContratDto trouver(@PathVariable Long id) {
        return mapper.versDto(contratService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDto souscrire(@Valid @RequestBody NouveauContratRequest requete) {
        return mapper.versDto(
                contratService.souscrire(requete.souscripteur(), requete.formule(), requete.primeAnnuelle()));
    }
}
