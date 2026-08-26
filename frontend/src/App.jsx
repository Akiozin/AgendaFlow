import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { TenantProvider, useTenant } from './context/TenantContext'
import Header from './components/Header'
import { StateBox, ErrorAlert } from './components/Common'
import Dashboard from './pages/Dashboard'
import Agendamentos from './pages/Agendamentos'
import NovoAgendamento from './pages/NovoAgendamento'
import Servicos from './pages/Servicos'
import Profissionais from './pages/Profissionais'

function AppShell() {
  const { carregando, erro, tenants } = useTenant()

  return (
    <div className="app-shell">
      <Header />
      <main className="content">
        {carregando && tenants.length === 0 && (
          <StateBox
            title="Carregando empresas…"
            description="Buscando as empresas disponíveis para o seletor no topo da tela."
          />
        )}

        {!carregando && erro && tenants.length === 0 && (
          <>
            <ErrorAlert message={erro} />
            <StateBox
              title="Não foi possível carregar as empresas"
              description="Verifique se o back-end (API Spring Boot) está no ar e acessível a partir deste endereço."
            />
          </>
        )}

        {tenants.length > 0 && (
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/agendamentos" element={<Agendamentos />} />
            <Route path="/novo-agendamento" element={<NovoAgendamento />} />
            <Route path="/servicos" element={<Servicos />} />
            <Route path="/profissionais" element={<Profissionais />} />
          </Routes>
        )}
      </main>
    </div>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <TenantProvider>
        <AppShell />
      </TenantProvider>
    </BrowserRouter>
  )
}
