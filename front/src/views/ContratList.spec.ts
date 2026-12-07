import { afterEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import ContratList from './ContratList.vue'

const contrats = [
  {
    id: 1,
    numero: 'EXE-00001',
    souscripteur: 'Alice Exemple',
    formule: 'TOUS_RISQUES',
    primeAnnuelle: 812.4,
    statut: 'ACTIF',
    dateEffet: '2024-03-01',
  },
]

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('ContratList', () => {
  it('affiche les contrats renvoyés par l API', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, json: async () => contrats }))

    const wrapper = mount(ContratList, { global: { plugins: [createPinia()] } })
    await flushPromises()

    expect(wrapper.text()).toContain('EXE-00001')
    expect(wrapper.text()).toContain('Alice Exemple')
  })

  it('affiche un message quand il n y a aucun contrat', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, json: async () => [] }))

    const wrapper = mount(ContratList, { global: { plugins: [createPinia()] } })
    await flushPromises()

    expect(wrapper.text()).toContain('Aucun contrat')
  })

  it('affiche une erreur quand l API échoue', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 500 }))

    const wrapper = mount(ContratList, { global: { plugins: [createPinia()] } })
    await flushPromises()

    expect(wrapper.find('[role="alert"]').text()).toContain('500')
  })
})
