import { useEffect, useState, useCallback } from 'react'
import { api, extrairMensagemErro } from '../api/api'
import { useTenant } from '../context/TenantContext'
import { StateBox, ErrorAlert, SuccessAlert } from '../components/Common'

const ESTADO_INICIAL = { nome: '', especialidade: '' }

export default function Profissionais() {
  const { tenantAtivoId } = useTenant()
  const [profissionais, setProfissionais] = useState([])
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
      .get('/profissionais')
      .then(({ data }) => setProfissionais(data))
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
      await api.post('/profissionais', form)
      setSucesso(`Profissional "${form.nome}" cadastrado.`)
      setForm(ESTADO_INICIAL)
      carregar()
    } catch (e) {
      setErro(extrairMensagemErro(e))
    } finally {
      setSalvando(false)
    }
  }

  async function remover(profissional) {
    if (!confirm(`Remover o profissional "${profissional.nome}"?`)) return
    try {
      await api.delete(`/profissionais/${profissional.id}`)
      carregar()
    } catch (e) {
      setErro(extrairMensagemErro(e))
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Profissionais</h1>
          <p className="page-subtitle">Equipe da empresa ativa.</p>
        </div>
      </div>

      <ErrorAlert message={erro} />
      <SuccessAlert message={sucesso} />

      <form className="card" onSubmit={criar} style={{ marginBottom: 20 }}>
        <div className="card-title">Cadastrar novo profissional</div>
        <div className="grid-2">
          <div className="field">
            <label>Nome</label>
            <input
              required
              value={form.nome}
              onChange={(e) => setForm((f) => ({ ...f, nome: e.target.value }))}
              placeholder="Ex: Camila Ferreira"
            />
          </div>
          <div className="field">
            <label>Especialidade</label>
            <input
              required
              value={form.especialidade}
              onChange={(e) => setForm((f) => ({ ...f, especialidade: e.target.value }))}
              placeholder="Ex: Colorista"
            />
          </div>
        </div>
        <button className="btn btn-primary" type="submit" disabled={salvando}>
          {salvando ? 'Salvando…' : '+ Adicionar profissional'}
        </button>
      </form>

      {carregando && <StateBox title="Carregando profissionais…" description="" />}
      {!carregando && profissionais.length === 0 && (
        <StateBox
          title="Nenhum profissional cadastrado"
          description="Use o formulário acima para adicionar o primeiro."
        />
      )}

      {!carregando && profissionais.length > 0 && (
        <div className="card" style={{ padding: 0 }}>
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>Especialidade</th>
                <th style={{ textAlign: 'right' }}>Ações</th>
              </tr>
            </thead>
            <tbody>
              {profissionais.map((p) => (
                <tr key={p.id}>
                  <td>{p.nome}</td>
                  <td>{p.especialidade}</td>
                  <td style={{ textAlign: 'right' }}>
                    <button className="btn btn-ghost btn-sm" onClick={() => remover(p)}>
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
