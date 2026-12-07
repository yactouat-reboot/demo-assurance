package fr.exemplia.assurance.ddl;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import liquibase.changelog.ChangeLogParameters;
import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import liquibase.parser.ChangeLogParserFactory;
import liquibase.resource.ClassLoaderResourceAccessor;
import liquibase.resource.ResourceAccessor;
import org.junit.jupiter.api.Test;

/**
 * Vérification de structure, sans base de données : le changelog de la version en cours se charge,
 * chaque changeset a un rollback, et aucun dossier de changeset n'est oublié dans un include.
 */
class ChangelogTest {

    private static final Pattern NOM_DOSSIER = Pattern.compile("\\d{8}-[A-Z]+-\\d{3}");

    /** Le changelog de la version la plus récente : assurance-N.0 avec le plus grand N. */
    private static String dernierChangelog() throws Exception {
        Path racine = Path.of(ChangelogTest.class.getClassLoader().getResource("changelogs").toURI());
        try (Stream<Path> flux = Files.list(racine)) {
            String version = flux.map(p -> p.getFileName().toString().replace("assurance-", ""))
                    .max(Comparator.comparingDouble(Double::parseDouble)).orElseThrow();
            return "changelogs/assurance-" + version + "/changelog.xml";
        }
    }

    private static List<ChangeSet> chargerChangeSets() throws Exception {
        String chemin = dernierChangelog();
        ResourceAccessor accesseur = new ClassLoaderResourceAccessor();
        DatabaseChangeLog changelog = ChangeLogParserFactory.getInstance()
                .getParser(chemin, accesseur)
                .parse(chemin, new ChangeLogParameters(), accesseur);
        return changelog.getChangeSets();
    }

    @Test
    void leChangelogDeLaVersionEnCoursSeCharge() throws Exception {
        assertThat(chargerChangeSets()).isNotEmpty();
    }

    @Test
    void chaqueChangesetADesIdentifiantsUniques() throws Exception {
        List<String> identifiants = chargerChangeSets().stream().map(ChangeSet::getId).toList();

        assertThat(identifiants).doesNotHaveDuplicates();
    }

    @Test
    void chaqueChangesetADuneRollbackExplicite() throws Exception {
        List<String> sansRollback = chargerChangeSets().stream()
                .filter(cs -> cs.getRollback().getChanges().isEmpty())
                .map(ChangeSet::getId)
                .toList();

        assertThat(sansRollback).as("changesets sans rollback").isEmpty();
    }

    @Test
    void chaqueDossierDeChangesetEstNommeSelonLaConventionEtInclus() throws Exception {
        Path racine = Path.of(getClass().getClassLoader().getResource("changesets").toURI());
        Set<String> dossiers;
        try (Stream<Path> flux = Files.list(racine)) {
            dossiers = flux.filter(Files::isDirectory).map(p -> p.getFileName().toString())
                    .collect(Collectors.toSet());
        }
        Set<String> inclus = chargerChangeSets().stream()
                .map(cs -> cs.getFilePath().replaceAll(".*changesets/([^/]+)/changelog.xml", "$1"))
                .collect(Collectors.toCollection(HashSet::new));

        assertThat(dossiers).allMatch(nom -> NOM_DOSSIER.matcher(nom).matches());
        assertThat(inclus).containsExactlyInAnyOrderElementsOf(dossiers);
    }

    @Test
    void aucunSqlNeSupprimeDeDonneesSansClauseWhere() throws IOException {
        Path racine = Path.of("src/main/resources/changesets");
        try (Stream<Path> flux = Files.walk(racine)) {
            List<Path> fautifs = flux.filter(p -> p.toString().endsWith(".sql"))
                    .filter(p -> lire(p).toUpperCase().matches("(?s).*DELETE\\s+FROM\\s+\\S+\\s*(;|$).*"))
                    .toList();

            assertThat(fautifs).as("DELETE sans WHERE").isEmpty();
        }
    }

    private static String lire(Path chemin) {
        try {
            return Files.readString(chemin);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
