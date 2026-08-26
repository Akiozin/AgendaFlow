import { createContext, useContext, useEffect, useMemo, useState, useCallback } from 'react'
import { api, setTenantHeaderId, extrairMensagemErro } from '../api/api'

const TenantContext = createContext(null)

const STORAGE_KEY = 'agendamento-saas:tenant-ativo'

// Paleta de assinatura: cada tenant recebe uma cor fixa, na ordem em que
// aparece na lista retornada pela API. É o "fio de cor" que atravessa toda
// a interface (ver global.css) para deixar o isolamento entre empresas
// visualmente óbvio, não apenas correto no back-end.
const PALETA_TENANTS = ['#3a6ea5', '#8b5fbf', '#2f8f6f', '#c2622f', '#3d7a94']

function corParaIndice(indice) {
  return PALETA_TENANTS[indice % PALETA_TENANTS.length]
}

export function TenantProvider({ children }) {
  const [tenants, setTenants] = useState([])
  const [tenantAtivoId, setTenantAtivoId] = useState(() => {
    const salvo = sessionStorage.getItem(STORAGE_KEY)
    return salvo ? Number(salvo) : null
  })
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState(null)

  const carregarTenants = useCallback(async () => {
    setCarregando(true)
    setErro(null)
    try {
      const { data } = await api.get('/tenants')
      setTenants(data)
      setTenantAtivoId((atual) => {
        if (atual && data.some((t) => t.id === atual)) return atual
        return data.length > 0 ? data[0].id : null
      })
    } catch (e) {
      setErro(extrairMensagemErro(e))
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => {
    carregarTenants()
  }, [carregarTenants])

  useEffect(() => {
    setTenantHeaderId(tenantAtivoId)
    if (tenantAtivoId != null) {
      sessionStorage.setItem(STORAGE_KEY, String(tenantAtivoId))
    }
  }, [tenantAtivoId])

  const indiceAtivo = tenants.findIndex((t) => t.id === tenantAtivoId)
  const corAtiva = corParaIndice(indiceAtivo >= 0 ? indiceAtivo : 0)

  useEffect(() => {
    document.documentElement.style.setProperty('--tenant-accent', corAtiva)
    document.documentElement.style.setProperty('--tenant-accent-soft', `${corAtiva}26`)
  }, [corAtiva])

  const trocarTenant = useCallback((novoId) => {
    // Ao trocar de empresa, o estado de todas as telas deve ser
    // recarregado do zero — como cada tela busca seus próprios dados em
    // um useEffect que depende de tenantAtivoId, simplesmente mudar este
    // valor já dispara essa releitura em cascata.
    setTenantAtivoId(Number(novoId))
  }, [])

  const tenantAtivo = useMemo(
    () => tenants.find((t) => t.id === tenantAtivoId) || null,
    [tenants, tenantAtivoId]
  )

  const value = useMemo(
    () => ({
      tenants,
      tenantAtivoId,
      tenantAtivo,
      corAtiva,
      carregando,
      erro,
      trocarTenant,
      recarregarTenants: carregarTenants,
    }),
    [tenants, tenantAtivoId, tenantAtivo, corAtiva, carregando, erro, trocarTenant, carregarTenants]
  )

  return <TenantContext.Provider value={value}>{children}</TenantContext.Provider>
}

export function useTenant() {
  const ctx = useContext(TenantContext)
  if (!ctx) throw new Error('useTenant precisa ser usado dentro de <TenantProvider>')
  return ctx
}
