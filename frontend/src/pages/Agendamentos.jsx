import { useEffect, useState, useCallback } from 'react'
import { api, extrairMensagemErro } from '../api/api'
import { useTenant } from '../context/TenantContext'
import { StatusBadge, StateBox, ErrorAlert, SuccessAlert, formatarDataHora } from '../components/Common'

const PAGE_SIZE = 10

export default function Agendamentos() {
  const { tenantAtivoId } = useTenant()
  const [profissionais, setProfissionais] = useState([])
  const [filtroStatus, setFiltroStatus] = useState('')
  const [filtroProfissional, setFiltroProfissional] = useState('')
  const [pagina, setPagina] = useState(0)

  const [resultado, setResultado] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState(null)
  const [sucesso, setSucesso] = useState(null)
  const [atualizandoId, setAtualizandoId] = useState(null)

  useEffect(() => {
    if (!tenantAtivoId) return
    api.get('/profissionais').then(({ data }) => setProfissionais(data)).catch(() => {})
  }, [tenantAtivoId])

  const carregar = useCallback(() => {
    if (!tenantAtivoId) return
    setCarregando(true)
    setErro(null)
    const params = { page: pagina, size: PAGE_SIZE }
    if (filtroStatus) params.status = filtroStatus
    if (filtroProfissional) params.profissionalId = filtroProfissional

    api
      .get('/agendamentos', { params })
      .then(({ data }) => setResultado(data))
      .catch((e) => setErro(extrairMensagemErro(e)))
      .finally(() => setCarregando(false))
  }, [tenantAtivoId, pagina, filtroStatus, filtroProfissional])

  useEffect(() => {
    carregar()
  }, [carregar])

  // Sempre volta para a primeira página quando um filtro muda, para não
  // acabar em uma página vazia por engano.
  useEffect(() => {
    setPagina(0)
  }, [filtroStatus, filtroProfissional, tenantAtivoId])

  async function mudarStatus(agendamento, novoStatus) {
    setAtualizandoId(agendamento.id)
    setErro(null)
    setSucesso(null)
    try {
      await api.patch(`/agendamentos/${agendamento.id}/status`, { status: novoStatus })
      setSucesso(`Agendamento de ${agendamento.clienteNome} atualizado para ${novoStatus}.`)
      carregar()
    } catch (e) {
      setErro(extrairMensagemErro(e))
    } finally {
      setAtualizandoId(null)
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Agendamentos</h1>
          <p className="page-subtitle">Lista completa, com filtros e paginação.</p>
        </div>
      </div>

      <div className="toolbar">
        <select className="pill-select" value={filtroStatus} onChange={(e) => setFiltroStatus(e.target.value)}>
          <option value="">Todos os status</option>
          <option value="PENDENTE">Pendente</option>
          <option value="CONFIRMADO">Confirmado</option>
          <option value="CANCELADO">Cancelado</option>
        </select>
        <select
          className="pill-select"
          value={filtroProfissional}
          onChange={(e) => setFiltroProfissional(e.target.value)}
        >
          <option value="">Todos os profissionais</option>
          {profissionais.map((p) => (
            <option key={p.id} value={p.id}>
              {p.nome}
            </option>
          ))}
        </select>
      </div>

      <ErrorAlert message={erro} />
      <SuccessAlert message={sucesso} />

      {carregando && <StateBox title="Carregando agendamentos…" description="" />}

      {!carregando && resultado && resultado.content.length === 0 && (
        <StateBox title="Nenhum agendamento encontrado" description="Ajuste os filtros ou crie um novo agendamento." />
      )}

      {!carregando && resultado && resultado.content.length > 0 && (
        <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
          <table>
            <thead>
              <tr>
                <th>Data/hora</th>
                <th>Cliente</th>
                <th>Serviço</th>
                <th>Profissional</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Ações</th>
              </tr>
            </thead>
            <tbody>
              {resultado.content.map((ag) => (
                <tr key={ag.id}>
                  <td className="mono">{formatarDataHora(ag.dataHora)}</td>
                  <td>
                    {ag.clienteNome}
                    <div style={{ color: 'var(--ink-faint)', fontSize: 12 }}>{ag.clienteTelefone}</div>
                  </td>
                  <td>{ag.servicoNome}</td>
                  <td>{ag.profissionalNome}</td>
                  <td>
                    <StatusBadge status={ag.status} />
                  </td>
                  <td style={{ textAlign: 'right' }}>
                    <div style={{ display: 'inline-flex', gap: 6 }}>
                      {ag.status !== 'CONFIRMADO' && (
                        <button
                          className="btn btn-ghost btn-sm"
                          disabled={atualizandoId === ag.id}
                          onClick={() => mudarStatus(ag, 'CONFIRMADO')}
                        >
                          Confirmar
                        </button>
                      )}
                      {ag.status !== 'CANCELADO' && (
                        <button
                          className="btn btn-ghost btn-sm"
                          disabled={atualizandoId === ag.id}
                          onClick={() => mudarStatus(ag, 'CANCELADO')}
                        >
                          Cancelar
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {!carregando && resultado && resultado.totalPages > 1 && (
        <div className="toolbar" style={{ marginTop: 18, justifyContent: 'center' }}>
          <button className="btn btn-ghost btn-sm" disabled={pagina === 0} onClick={() => setPagina((p) => p - 1)}>
            ← Anterior
          </button>
          <span style={{ fontSize: 13, color: 'var(--ink-soft)' }}>
            Página {resultado.page + 1} de {resultado.totalPages}
          </span>
          <button
            className="btn btn-ghost btn-sm"
            disabled={resultado.last}
            onClick={() => setPagina((p) => p + 1)}
          >
            Próxima →
          </button>
        </div>
      )}
    </>
  )
}
