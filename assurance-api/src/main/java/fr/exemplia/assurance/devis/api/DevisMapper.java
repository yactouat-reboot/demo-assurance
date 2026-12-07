package fr.exemplia.assurance.devis.api;

import fr.exemplia.assurance.devis.DemandeDevis;
import fr.exemplia.assurance.devis.Devis;
import org.mapstruct.Mapper;

@Mapper
public interface DevisMapper {

    DemandeDevis versDemande(DemandeDevisRequest requete);

    DevisDto versDto(Devis devis);
}
