<script setup lang="ts">
import { onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { useContratsStore } from '../stores/contrats'

const store = useContratsStore()
const { contrats, erreur, chargement } = storeToRefs(store)

onMounted(() => store.charger())

function formaterMontant(montant: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(montant)
}
</script>

<template>
  <section>
    <h2>Contrats</h2>
    <p v-if="chargement">Chargement...</p>
    <p v-else-if="erreur" role="alert">{{ erreur }}</p>
    <p v-else-if="contrats.length === 0">Aucun contrat.</p>
    <table v-else>
      <thead>
        <tr>
          <th>Numéro</th>
          <th>Souscripteur</th>
          <th>Formule</th>
          <th>Prime annuelle</th>
          <th>Statut</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="contrat in contrats" :key="contrat.id">
          <td>{{ contrat.numero }}</td>
          <td>{{ contrat.souscripteur }}</td>
          <td>{{ contrat.formule }}</td>
          <td>{{ formaterMontant(contrat.primeAnnuelle) }}</td>
          <td>{{ contrat.statut }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>
