import { defineStore } from 'pinia'
import { ref } from 'vue'
import { listerContrats, souscrireContrat, type Contrat, type NouveauContrat } from '../api/contrats'

export const useContratsStore = defineStore('contrats', () => {
  const contrats = ref<Contrat[]>([])
  const erreur = ref<string | null>(null)
  const chargement = ref(false)

  async function charger() {
    chargement.value = true
    erreur.value = null
    try {
      contrats.value = await listerContrats()
    } catch (e) {
      erreur.value = e instanceof Error ? e.message : 'Erreur inconnue'
    } finally {
      chargement.value = false
    }
  }

  async function souscrire(nouveau: NouveauContrat) {
    await souscrireContrat(nouveau)
    await charger()
  }

  return { contrats, erreur, chargement, charger, souscrire }
})
