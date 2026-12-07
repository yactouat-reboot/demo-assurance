---
trigger: glob
globs: "front/src/**/*.vue"
---
# Composants Vue

- `<script setup lang="ts">` et Composition API ; pas d'Options API.
- Props et événements typés : `defineProps<...>()` et `defineEmits<...>()`.
- Les appels HTTP passent par `front/src/api/`, jamais directement depuis un composant. L'état partagé vit dans un store Pinia (`front/src/stores/`).
- Trois états à gérer pour toute donnée distante : chargement, erreur (`role="alert"`), vide.
- Un test Vitest à côté du composant (`NomComposant.spec.ts`), avec `@vue/test-utils`, `createPinia()` en plugin et `fetch` simulé.
