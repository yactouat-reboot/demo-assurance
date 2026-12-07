package fr.exemplia.assurance.contrat.api;

import fr.exemplia.assurance.contrat.Contrat;
import java.util.List;
import org.mapstruct.Mapper;

/** Conversion domaine vers DTO. Obtenu par {@code Mappers.getMapper(ContratMapper.class)}, sans contexte Spring. */
@Mapper
public interface ContratMapper {

    ContratDto versDto(Contrat contrat);

    List<ContratDto> versDtos(List<Contrat> contrats);
}
