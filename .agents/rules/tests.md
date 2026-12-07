---
trigger: glob
globs: "**/src/test/java/**/*.java"
---
# Tests Java

- JUnit 5, Mockito et AssertJ uniquement : pas de JUnit 4, pas de Hamcrest.
- Une méthode de test = une phrase qui décrit le comportement, en français (`refuseUnConducteurMineur`).
- Montants : `isEqualByComparingTo(new BigDecimal("12.50"))`, jamais `isEqualTo` sur un `BigDecimal`.
- Contrôleur : `@WebMvcTest(MonController.class)` (Spring Boot 4 : `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`) et `MockMvc`, service remplacé par `@MockitoBean`.
- Mapper MapStruct : `Mappers.getMapper(MonMapper.class)`, sans contexte Spring.
- Service : test unitaire pur (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`), sans contexte Spring.
- Module `assurance-ddl` : pas de base de données dans les tests ; `ChangelogTest` vérifie la structure du changelog.
- Ne jamais affaiblir ou supprimer une assertion pour faire passer un test : corriger le code, ou demander.
