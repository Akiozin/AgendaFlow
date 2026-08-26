import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, extrairMensagemErro } from '../api/api'
import { useTenant } from '../context/TenantContext'
import { StatusBadge, StateBox, ErrorAlert, formatarHora } from '../components/Common'

function inicioDoDia(date) {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  return d
}

function paraIsoLocal(date) {
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(
    date.getMinutes()
  )}:00`
}

export default function Dashboard() {
  const { tenantAtivoId, tenantAtivo } = useTenant()
  const [agendamentos, setAgendamentos] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState(null)

  useEffect(() => {
    if (!tenantAtivoId) return
    const hoje = inicioDoDia(new Date())
    const fimSemana = new Date(hoje)
    fimSemana.setDate(fimSemana.getDate() + 7)

    setCarregando(true)
    setErro(null)
    api
      .get('/agendamentos', {
        params: {
          dataInicio: paraIsoLocal(hoje),
          dataFim: paraIsoLocal(fimSemana),
          size: 100,
        },
      })
      .then(({ data }) => setAgendamentos(data.content))
      .catch((e) => setErro(extrairMensagemErro(e)))
      .finally(() => setCarregando(false))
  }, [tenantAtivoId])

  const porDia = useMemo(() => {
    const grupos = {}
    for (const ag of agendamentos) {
      const chave = ag.dataHora.slice(0, 10)
      if (!grupos[chave]) grupos[chave] = []
      grupos[chave].push(ag)
    }
    return Object.entries(grupos).sort(([a], [b]) => a.localeCompare(b))
  }, [agendamentos])

  const totais = useMemo(() => {
    const confirmados = agendamentos.filter((a) => a.status === 'CONFIRMADO').length
    const pendentes = agendamentos.filter((a) => a.status === 'PENDENTE').length
    return { total: agendamentos.length, confirmados, pendentes }
  }, [agendamentos])

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Próximos 7 dias</h1>
          <p className="page-subtitle">
            Agenda de <strong>{tenantAtivo?.nomeFantasia ?? '—'}</strong>
          </p>
        </div>
        <Link to="/novo-agendamento" className="btn btn-primary">
          + Novo agendamento
        </Link>
      </div>

      <ErrorAlert message={erro} />

      <div className="grid-2" style={{ marginBottom: 18 }}>
        <div className="card">
          <div className="card-title">Agendamentos na semana</div>
          <div style={{ fontFamily: 'var(--font-display)', fontSize: 28, fontWeight: 800 }}>{totais.total}</div>
        </div>
        <div className="card">
          <div className="card-title">Confirmados / Pendentes</div>
          <div style={{ fontFamily: 'var(--font-display)', fontSize: 28, fontWeight: 800 }}>
            {totais.confirmados} <span style={{ color: 'var(--ink-faint)', fontSize: 18 }}>/ {totais.pendentes}</span>
          </div>
        </div>
      </div>

      {carregando && <StateBox title="Carregando agenda…" description="Buscando os agendamentos da semana." />}

      {!carregando && porDia.length === 0 && !erro && (
        <StateBox
          title="Nenhum agendamento nos próximos 7 dias"
          description="Crie um novo agendamento para começar a preencher a agenda desta empresa."
        />
      )}

      {porDia.map(([dia, lista]) => (
        <div key={dia} className="card">
          <div className="card-title">
            {new Date(dia + 'T00:00:00').toLocaleDateString('pt-BR', {
              weekday: 'long',
              day: '2-digit',
              month: 'long',
            })}
          </div>
          <table>
            <tbody>
              {lista
                .sort((a, b) => a.dataHora.localeCompare(b.dataHora))
                .map((ag) => (
                  <tr key={ag.id}>
                    <td className="mono" style={{ width: 64 }}>
                      {formatarHora(ag.dataHora)}
                    </td>
                    <td>
                      <strong>{ag.clienteNome}</strong>
                      <div style={{ color: 'var(--ink-soft)', fontSize: 12.5 }}>
                        {ag.servicoNome} · {ag.profissionalNome}
                      </div>
                    </td>
                    <td style={{ width: 120, textAlign: 'right' }}>
                      <StatusBadge status={ag.status} />
                    </td>
                  </tr>
                ))}
            </tbody>
          </table>
        </div>
      ))}
    </>
  )
}
