import { NavLink } from 'react-router-dom'
import { useTenant } from '../context/TenantContext'

const ABAS = [
  { to: '/', label: 'Dashboard', end: true },
  { to: '/agendamentos', label: 'Agendamentos' },
  { to: '/novo-agendamento', label: 'Novo Agendamento' },
  { to: '/servicos', label: 'Serviços' },
  { to: '/profissionais', label: 'Profissionais' },
]

export default function Header() {
  const { tenants, tenantAtivoId, carregando, trocarTenant } = useTenant()

  return (
    <header className="topbar">
      <div style={{ display: 'flex', alignItems: 'center', gap: 28, flexWrap: 'wrap' }}>
        <div className="brand">
          <span className="brand-mark">📅</span>
          Agenda SaaS
          <span className="brand-tag">Demonstração</span>
        </div>
        <nav className="tabnav">
          {ABAS.map((aba) => (
            <NavLink
              key={aba.to}
              to={aba.to}
              end={aba.end}
              className={({ isActive }) => (isActive ? 'active' : '')}
            >
              {aba.label}
            </NavLink>
          ))}
        </nav>
      </div>

      <div className="tenant-picker" title="Empresa simulada ativa">
        <span className="tenant-picker-dot" />
        <div>
          <div className="tenant-picker-label">Empresa simulada</div>
          <select
            value={tenantAtivoId ?? ''}
            onChange={(e) => trocarTenant(e.target.value)}
            disabled={carregando || tenants.length === 0}
          >
            {tenants.length === 0 && <option value="">Carregando…</option>}
            {tenants.map((t) => (
              <option key={t.id} value={t.id}>
                {t.nomeFantasia}
              </option>
            ))}
          </select>
        </div>
      </div>
    </header>
  )
}
