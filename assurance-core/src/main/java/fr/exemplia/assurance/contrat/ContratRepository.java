package fr.exemplia.assurance.contrat;

import java.util.List;
import java.util.Optional;

public interface ContratRepository {

    List<Contrat> findAll();

    Optional<Contrat> findById(Long id);

    Contrat save(Contrat contrat);
}
