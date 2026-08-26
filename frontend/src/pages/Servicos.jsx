import { useEffect, useState, useCallback } from 'react'
import { api, extrairMensagemErro } from '../api/api'
import { useTenant } from '../context/TenantContext'
import { StateBox, ErrorAlert, SuccessAlert, formatarPreco } from '../components/Common'

const ESTADO_INICIAL = { nome: '', preco: '', duracaoMinutos: '' }

export default function Servicos() {
  const { tenantAtivoId } = useTenant()
  const [servicos, setServicos] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState(null)
  const [sucesso, setSucesso] = useState(null)
  const [form, setForm] = useState(ESTADO_INICIAL)
  const [salvando, setSalvando] = useState(false)

  const carregar = useCallback(() => {
    if (!tenantAtivoId) return
    setCarregando(true)
    setErro(null)
    api
      .get('/servicos')
      .then(({ data }) => setServicos(data))
      .catch((e) => setErro(extrairMensagemErro(e)))
      .finally(() => setCarregando(false))
  }, [tenantAtivoId])

  useEffect(() => {
    setForm(ESTADO_INICIAL)
    setSucesso(null)
    carregar()
  }, [carregar])

  async function criar(e) {
    e.preventDefault()
    setErro(null)
    setSucesso(null)
    setSalvando(true)
    try {
      await api.post('/servicos', {
        nome: form.nome,
        preco: Number(form.preco),
        duracaoMinutos: Number(form.duracaoMinutos),
      })
      setSucesso(`Serviço "${form.nome}" cadastrado.`)
      setForm(ESTADO_INICIAL)
      carregar()
    } catch (e) {
      setErro(extrairMensagemErro(e))
    } finally {
      setSalvando(false)
    }
  }

  async function remover(servico) {
    if (!confirm(`Remover o serviço "${servico.nome}"?`)) return
    try {
      await api.delete(`/servicos/${servico.id}`)
      carregar()
    } catch (e) {
      setErro(extrairMensagemErro(e))
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Serviços</h1>
          <p className="page-subtitle">Catálogo de serviços oferecidos pela empresa ativa.</p>
        </div>
      </div>

      <ErrorAlert message={erro} />
      <SuccessAlert message={sucesso} />

      <form className="card" onSubmit={criar} style={{ marginBottom: 20 }}>
        <div className="card-title">Cadastrar novo serviço</div>
        <div className="grid-2">
          <div className="field">
            <label>Nome do serviço</label>
            <input
              required
              value={form.nome}
              onChange={(e) => setForm((f) => ({ ...f, nome: e.target.value }))}
              placeholder="Ex: Corte Feminino"
            />
          </div>
          <div className="field">
            <label>Preço (R$)</label>
            <input
              required
              type="number"
              min="0"
              step="0.01"
              value={form.preco}
              onChange={(e) => setForm((f) => ({ ...f, preco: e.target.value }))}
              placeholder="120.00"
            />
          </div>
        </div>
        <div className="field" style={{ maxWidth: 220 }}>
          <label>Duração (minutos)</label>
          <input
            required
            type="number"
            min="5"
            value={form.duracaoMinutos}
            onChange={(e) => setForm((f) => ({ ...f, duracaoMinutos: e.target.value }))}
            placeholder="60"
          />
        </div>
        <button className="btn btn-primary" type="submit" disabled={salvando}>
          {salvando ? 'Salvando…' : '+ Adicionar serviço'}
        </button>
      </form>

      {carregando && <StateBox title="Carregando serviços…" description="" />}
      {!carregando && servicos.length === 0 && (
        <StateBox title="Nenhum serviço cadastrado" description="Use o formulário acima para adicionar o primeiro." />
      )}

      {!carregando && servicos.length > 0 && (
        <div className="card" style={{ padding: 0 }}>
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>Preço</th>
                <th>Duração</th>
                <th style={{ textAlign: 'right' }}>Ações</th>
              </tr>
            </thead>
            <tbody>
              {servicos.map((s) => (
                <tr key={s.id}>
                  <td>{s.nome}</td>
                  <td className="mono">{formatarPreco(s.preco)}</td>
                  <td className="mono">{s.duracaoMinutos} min</td>
                  <td style={{ textAlign: 'right' }}>
                    <button className="btn btn-ghost btn-sm" onClick={() => remover(s)}>
                      Remover
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
