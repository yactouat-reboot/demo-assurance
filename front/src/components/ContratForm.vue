<script setup lang="ts">
import { ref } from 'vue'
import { useContratsStore } from '../stores/contrats'
import type { Formule } from '../api/contrats'

const store = useContratsStore()

const souscripteur = ref('')
const formule = ref<Formule>('TIERS')
const primeAnnuelle = ref<number | null>(null)
const erreur = ref<string | null>(null)

async function envoyer() {
  erreur.value = null
  if (!souscripteur.value.trim() || !primeAnnuelle.value || primeAnnuelle.value <= 0) {
    erreur.value = 'Renseignez le souscripteur et une prime positive.'
    return
  }
  try {
    await store.souscrire({
      souscripteur: souscripteur.value.trim(),
      formule: formule.value,
      primeAnnuelle: primeAnnuelle.value,
    })
    souscripteur.value = ''
    primeAnnuelle.value = null
  } catch (e) {
    erreur.value = e instanceof Error ? e.message : 'Erreur inconnue'
  }
}
</script>

<template>
  <form @submit.prevent="envoyer">
    <h2>Nouveau contrat</h2>
    <label>
      Souscripteur
      <input v-model="souscripteur" name="souscripteur" />
    </label>
    <label>
      Formule
      <select v-model="formule" name="formule">
        <option value="TIERS">Tiers</option>
        <option value="INTERMEDIAIRE">Intermédiaire</option>
        <option value="TOUS_RISQUES">Tous risques</option>
      </select>
    </label>
    <label>
      Prime annuelle (EUR)
      <input v-model.number="primeAnnuelle" name="primeAnnuelle" type="number" step="0.01" />
    </label>
    <button type="submit">Souscrire</button>
    <p v-if="erreur" role="alert">{{ erreur }}</p>
  </form>
</template>
