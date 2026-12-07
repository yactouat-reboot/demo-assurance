package fr.exemplia.assurance.contrat;

public class ContratIntrouvableException extends RuntimeException {

    public ContratIntrouvableException(Long id) {
        super("Contrat introuvable : " + id);
    }
}
