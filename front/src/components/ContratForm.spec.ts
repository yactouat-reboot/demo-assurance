import { afterEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import ContratForm from './ContratForm.vue'

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('ContratForm', () => {
  it('refuse un formulaire vide', async () => {
    const fetchMock = vi.fn()
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mount(ContratForm, { global: { plugins: [createPinia()] } })
    await wrapper.find('form').trigger('submit')

    expect(wrapper.find('[role="alert"]').exists()).toBe(true)
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('envoie la souscription puis recharge la liste', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, json: async () => [] })
    vi.stubGlobal('fetch', fetchMock)

    const wrapper = mount(ContratForm, { global: { plugins: [createPinia()] } })
    await wrapper.find('input[name="souscripteur"]').setValue('Dana Fictive')
    await wrapper.find('input[name="primeAnnuelle"]').setValue(290)
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/contrats',
      expect.objectContaining({ method: 'POST' }),
    )
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })
})
