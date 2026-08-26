export function StatusBadge({ status }) {
  const rotulos = { PENDENTE: 'Pendente', CONFIRMADO: 'Confirmado', CANCELADO: 'Cancelado' }
  return <span className={`badge badge-${status}`}>{rotulos[status] || status}</span>
}

export function StateBox({ title, description }) {
  return (
    <div className="state-box">
      <strong>{title}</strong>
      {description}
    </div>
  )
}

export function ErrorAlert({ message }) {
  if (!message) return null
  return <div className="alert alert-error">{message}</div>
}

export function SuccessAlert({ message }) {
  if (!message) return null
  return <div className="alert alert-success">{message}</div>
}

export function formatarPreco(valor) {
  return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export function formatarDataHora(iso) {
  const data = new Date(iso)
  return data.toLocaleString('pt-BR', {
    weekday: 'short',
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export function formatarHora(iso) {
  const data = new Date(iso)
  return data.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })
}
