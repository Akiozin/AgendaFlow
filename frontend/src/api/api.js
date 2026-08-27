import axios from 'axios'

/**
 * Base da API configurável via variável de ambiente de build do Vite.
 * Em desenvolvimento local, cai para localhost:8080 automaticamente.
 * Em produção, defina VITE_API_URL no host do front-end (Vercel/Netlify)
 * apontando para a URL pública do back-end (Render/Railway/etc.).
 */
export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

export const api = axios.create({
  baseURL: `${API_BASE_URL}/api`,
  timeout: 60000,
})

/**
 * O tenant ativo é injetado aqui, em um único lugar, em toda requisição
 * saindo do front-end — é assim que a "troca de empresa" do seletor do
 * topo se propaga até o back-end via header X-Tenant-ID.
 */
let tenantIdAtual = null

export function setTenantHeaderId(tenantId) {
  tenantIdAtual = tenantId
}

api.interceptors.request.use((config) => {
  if (tenantIdAtual != null) {
    config.headers['X-Tenant-ID'] = tenantIdAtual
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const config = error.config
    const metodoGet = !config?.method || config.method.toLowerCase() === 'get'
    const falhaTemporaria = error.code === 'ECONNABORTED' || error.message === 'Network Error'

    if (config && metodoGet && falhaTemporaria && !config._retriedAposColdStart) {
      config._retriedAposColdStart = true
      await new Promise((resolve) => setTimeout(resolve, 4000))
      return api(config)
    }

    return Promise.reject(error)
  }
)

/**
 * Extrai uma mensagem de erro amigável do formato padronizado de erro da
 * API (ApiErrorResponse), com fallback para erros de rede/timeout.
 */
export function extrairMensagemErro(error) {
  if (error?.response?.data?.message) {
    const detalhes = error.response.data.details
    if (Array.isArray(detalhes) && detalhes.length > 0) {
      return `${error.response.data.message} (${detalhes.join('; ')})`
    }
    return error.response.data.message
  }
  if (error?.code === 'ECONNABORTED') {
    return 'O back-end demorou demais para responder — isso costuma ser a instância "acordando" após um período sem uso. Aguarde alguns segundos e tente novamente.'
  }
  if (error?.message === 'Network Error') {
    return 'Não foi possível conectar à API. Verifique se o back-end está no ar (ou aguarde: a primeira chamada após um tempo parado pode demorar até 1 minuto).'
  }
  return 'Ocorreu um erro inesperado. Tente novamente.'
}
