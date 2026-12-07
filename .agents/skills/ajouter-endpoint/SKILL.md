---
name: ajouter-endpoint
description: Ajoute un endpoint REST Spring selon les conventions de l'équipe (contrôleur, DTO validé, mapper MapStruct, service, test @WebMvcTest). À utiliser dès qu'on demande de créer, exposer ou ajouter une route, une API ou un endpoint. Ne pas utiliser pour expliquer ou modifier une route existante.
---
# Ajouter un endpoint

1. Lire le modèle [template-endpoint.md](template-endpoint.md) de ce dossier et le contrôleur voisin le plus proche (`assurance-api/src/main/java/fr/exemplia/assurance/<fonctionnalité>/api/`).
2. Si la donnée n'existe pas encore côté domaine, ajouter la méthode dans le **service** de `assurance-core` (et son test), jamais dans le contrôleur.
3. Déclarer la route dans le contrôleur, **sans logique métier** : il valide, délègue, convertit en DTO. Le contrôleur vit dans le package de sa fonctionnalité (`contrat.api`, `devis.api`, `sinistre.api`).
4. Entrées : un DTO `record` avec Bean Validation et `@Valid` sur le `@RequestBody`. Sorties : un DTO, jamais l'objet du domaine. La conversion passe par une interface **MapStruct** (`@Mapper`), obtenue par `Mappers.getMapper(...)` ; pas de `new XxxDto(...)` à la main.
5. Montants en `BigDecimal`. Erreur métier : une exception du domaine, traduite dans `GestionnaireErreurs`. Constructeur par `@RequiredArgsConstructor`.
6. Écrire le test `@WebMvcTest` : cas nominal, entrée invalide (400), ressource absente (404) si pertinent ; et un test du mapper (`Mappers.getMapper`).
7. Lancer le script de vérification, puis les tests de la classe concernée :
   `bash .agents/skills/ajouter-endpoint/verifier-endpoint.sh NomDuControleur`
   Commande de test d'une seule classe : voir [AGENTS.md](../../../AGENTS.md).

## Checklist de fin
- [ ] Le script de vérification affiche « OK ».
- [ ] Les tests du contrôleur et du service passent.
- [ ] Aucun `double` ni `float` pour un montant.
- [ ] Rendre compte : route ajoutée, fichiers touchés, tests ajoutés.
