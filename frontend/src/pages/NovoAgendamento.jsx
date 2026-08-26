import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, extrairMensagemErro } from '../api/api'
import { useTenant } from '../context/TenantContext'
import { ErrorAlert, SuccessAlert, formatarPreco } from '../components/Common'

const ESTADO_INICIAL = {
  clienteNome: '',
  clienteTelefone: '',
  data: '',
  hora: '',
  servicoId: '',
  profissionalId: '',
  observacoes: '',
}

export default function NovoAgendamento() {
  const { tenantAtivoId } = useTenant()
  const navigate = useNavigate()

  const [servicos, setServicos] = useState([])
  const [profissionais, setProfissionais] = useState([])
  const [form, setForm] = useState(ESTADO_INICIAL)
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState(null)
  const [sucesso, setSucesso] = useState(null)

  useEffect(() => {
    if (!tenantAtivoId) return
    setForm(ESTADO_INICIAL)
    setErro(null)
    setSucesso(null)
    Promise.all([api.get('/servicos'), api.get('/profissionais')]).then(([s, p]) => {
      setServicos(s.data)
      setProfissionais(p.data)
    })
  }, [tenantAtivoId])

  function atualizar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }))
  }

  async function enviar(e) {
    e.preventDefault()
    setErro(null)
    setSucesso(null)

    if (!form.data || !form.hora) {
      setErro('Informe a data e a hora do agendamento.')
      return
    }

    setEnviando(true)
    try {
      const dataHora = `${form.data}T${form.hora}:00`
      await api.post('/agendamentos', {
        clienteNome: form.clienteNome,
        clienteTelefone: form.clienteTelefone,
        dataHora,
        profissionalId: Number(form.profissionalId),
        servicoId: Number(form.servicoId),
        observacoes: form.observacoes || null,
      })
      setSucesso('Agendamento criado com sucesso!')
      setForm(ESTADO_INICIAL)
      setTimeout(() => navigate('/agendamentos'), 900)
    } catch (e) {
      setErro(extrairMensagemErro(e))
    } finally {
      setEnviando(false)
    }
  }

  const servicoSelecionado = servicos.find((s) => String(s.id) === String(form.servicoId))

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Novo agendamento</h1>
          <p className="page-subtitle">Preencha os dados do cliente, o serviço, o profissional e o horário.</p>
        </div>
      </div>

      <ErrorAlert message={erro} />
      <SuccessAlert message={sucesso} />

      <form className="card" onSubmit={enviar}>
        <div className="grid-2">
          <div className="field">
            <label>Nome do cliente</label>
            <input
              required
              value={form.clienteNome}
              onChange={(e) => atualizar('clienteNome', e.target.value)}
              placeholder="Ex: Ana Beatriz Costa"
            />
          </div>
          <div className="field">
            <label>Telefone do cliente</label>
            <input
              required
              value={form.clienteTelefone}
              onChange={(e) => atualizar('clienteTelefone', e.target.value)}
              placeholder="(11) 91234-5678"
            />
          </div>
        </div>

        <div className="grid-2">
          <div className="field">
            <label>Serviço</label>
            <select required value={form.servicoId} onChange={(e) => atualizar('servicoId', e.target.value)}>
              <option value="">Selecione…</option>
              {servicos.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.nome} · {s.duracaoMinutos} min · {formatarPreco(s.preco)}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Profissional</label>
            <select
              required
              value={form.profissionalId}
              onChange={(e) => atualizar('profissionalId', e.target.value)}
            >
              <option value="">Selecione…</option>
              {profissionais.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nome} · {p.especialidade}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid-2">
          <div className="field">
            <label>Data</label>
            <input required type="date" value={form.data} onChange={(e) => atualizar('data', e.target.value)} />
          </div>
          <div className="field">
            <label>Hora</label>
            <input required type="time" value={form.hora} onChange={(e) => atualizar('hora', e.target.value)} />
          </div>
        </div>

        <div className="field">
          <label>Observações (opcional)</label>
          <textarea
            rows={3}
            value={form.observacoes}
            onChange={(e) => atualizar('observacoes', e.target.value)}
            placeholder="Alguma observação sobre o atendimento…"
          />
        </div>

        {servicoSelecionado && (
          <p className="empty-day-note" style={{ marginBottom: 16 }}>
            Duração prevista: {servicoSelecionado.duracaoMinutos} minutos. O sistema recusa automaticamente
            horários que conflitem com outro agendamento do mesmo profissional.
          </p>
        )}

        <button className="btn btn-primary" type="submit" disabled={enviando}>
          {enviando ? 'Criando…' : 'Criar agendamento'}
        </button>
      </form>
    </>
  )
}
