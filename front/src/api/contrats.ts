export type Formule = 'TIERS' | 'INTERMEDIAIRE' | 'TOUS_RISQUES'

export interface Contrat {
  id: number
  numero: string
  souscripteur: string
  formule: Formule
  primeAnnuelle: number
  statut: 'ACTIF' | 'SUSPENDU' | 'RESILIE'
  dateEffet: string
}

export interface NouveauContrat {
  souscripteur: string
  formule: Formule
  primeAnnuelle: number
}

export async function listerContrats(): Promise<Contrat[]> {
  const reponse = await fetch('/api/contrats')
  if (!reponse.ok) {
    throw new Error(`Chargement impossible (${reponse.status})`)
  }
  return reponse.json()
}

export async function souscrireContrat(contrat: NouveauContrat): Promise<Contrat> {
  const reponse = await fetch('/api/contrats', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(contrat),
  })
  if (!reponse.ok) {
    throw new Error(`Souscription refusée (${reponse.status})`)
  }
  return reponse.json()
}
