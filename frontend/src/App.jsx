
import { useEffect, useState } from 'react'
import axios from 'axios'
import {
  Activity, LayoutDashboard, GitBranch, PlayCircle,
  AlertTriangle, LogOut, Plus, RefreshCw, X,
  CheckCircle2, Clock3, Building2, LockKeyhole
} from 'lucide-react'
import './App.css'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api'
})
function App() {
  const [token, setToken] = useState(localStorage.getItem('workflowx_token'))
  const [user, setUser] = useState(null)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [tenantId, setTenantId] = useState('1')
  const [loginError, setLoginError] = useState('')
  const [activePage, setActivePage] = useState('Dashboard')
  const [workflows, setWorkflows] = useState([])
  const [incidents, setIncidents] = useState([])
  const [executions, setExecutions] = useState([])
  const [loading, setLoading] = useState(false)
  const [notice, setNotice] = useState('')
  const [showWorkflowForm, setShowWorkflowForm] = useState(false)
  const [showIncidentForm, setShowIncidentForm] = useState(false)
  const [workflowName, setWorkflowName] = useState('')
  const [workflowDescription, setWorkflowDescription] = useState('')
  const [incidentTitle, setIncidentTitle] = useState('')
  const [incidentDescription, setIncidentDescription] = useState('')
  const [incidentPriority, setIncidentPriority] = useState('MEDIUM')

  const headers = token ? { Authorization: `Bearer ${token}` } : {}

  async function login(event) {
    event.preventDefault()
    setLoginError('')
    try {
      const response = await api.post('/auth/login', {
        email,
        password,
        tenantId: Number(tenantId),
      })
      const newToken = response.data.token
      localStorage.setItem('workflowx_token', newToken)
      setToken(newToken)
      setUser({ email, tenantId })
      setNotice('Welcome to WorkFlowX')
    } catch {
      setLoginError('Login failed. Check your email, password and organisation ID.')
    }
  }

  function logout() {
    localStorage.removeItem('workflowx_token')
    setToken(null)
    setUser(null)
    setWorkflows([])
    setIncidents([])
    setExecutions([])
    setPassword('')
  }

  async function loadData() {
    if (!token) return
    setLoading(true)

    const requests = await Promise.allSettled([
      api.get('/manager/workflows', { headers }),
      api.get('/employee/incidents', { headers }),
      api.get('/manager/executions', { headers }),
    ])

    if (requests[0].status === 'fulfilled') setWorkflows(requests[0].value.data)
    if (requests[1].status === 'fulfilled') setIncidents(requests[1].value.data)
    if (requests[2].status === 'fulfilled') setExecutions(requests[2].value.data)

    setLoading(false)
  }

  useEffect(() => {
    if (token) loadData()
  }, [token])

  async function createWorkflow(event) {
    event.preventDefault()
    try {
      await api.post('/manager/workflows', {
        name: workflowName,
        description: workflowDescription,
      }, { headers })
      setWorkflowName('')
      setWorkflowDescription('')
      setShowWorkflowForm(false)
      setNotice('Workflow created successfully')
      loadData()
    } catch {
      setNotice('Could not create workflow. Check your account role.')
    }
  }

  async function startExecution(workflowId) {
    try {
      await api.post('/manager/executions', { workflowId }, { headers })
      setNotice('Workflow execution started')
      loadData()
    } catch {
      setNotice('Could not start execution. Manager access may be required.')
    }
  }
async function updateExecution(id, status) {
  try {
    await api.patch(`/manager/executions/${id}/status`, null, {
      headers,
      params: { status },
    })
    setNotice(`Execution marked as ${status}`)
    loadData()
  } catch {
    setNotice('Could not update execution status')
  }
}
  async function createIncident(event) {
    event.preventDefault()
    try {
      await api.post('/employee/incidents', {
        title: incidentTitle,
        description: incidentDescription,
        priority: incidentPriority,
      }, { headers })
      setIncidentTitle('')
      setIncidentDescription('')
      setIncidentPriority('MEDIUM')
      setShowIncidentForm(false)
      setNotice('Incident reported successfully')
      loadData()
    } catch {
      setNotice('Could not report incident. Please try again.')
    }
  }

  async function updateIncident(id, status) {
    try {
      await api.patch(`/employee/incidents/${id}/status`, null, {
        headers,
        params: { status },
      })
      setNotice('Incident status updated')
      loadData()
    } catch {
      setNotice('Could not update incident status')
    }
  }

  if (!token) {
    return (
      <div className="login-screen">
        <div className="login-decoration">
          <div className="login-brand"><Activity size={25} /> WorkFlowX</div>
          <div className="login-message">
            <span className="eyebrow">WORK SMARTER. STAY IN CONTROL.</span>
            <h1>Every workflow.<br />One intelligent workspace.</h1>
            <p>Manage workflows, monitor execution and resolve incidents across your organisation.</p>
            <div className="login-feature"><CheckCircle2 /> Organised workflow management</div>
            <div className="login-feature"><CheckCircle2 /> Real-time incident tracking</div>
            <div className="login-feature"><CheckCircle2 /> Organisation-level data isolation</div>
          </div>
          <div className="login-footer">WorkFlowX · Workflow Management Platform</div>
        </div>

        <div className="login-panel">
          <form className="login-card" onSubmit={login}>
            <div className="mobile-brand"><Activity /> WorkFlowX</div>
            <div className="login-icon"><LockKeyhole /></div>
            <span className="eyebrow">WELCOME BACK</span>
            <h2>Sign in to your workspace</h2>
            <p className="muted">Enter your organisation account details to continue.</p>

            <label>Email address</label>
            <input type="email" placeholder="you@company.com" value={email}
              onChange={e => setEmail(e.target.value)} required />

            <label>Password</label>
            <input type="password" placeholder="Enter your password" value={password}
              onChange={e => setPassword(e.target.value)} required />

            <label>Organisation ID</label>
            <input type="number" min="1" placeholder="e.g. 1" value={tenantId}
              onChange={e => setTenantId(e.target.value)} required />

            {loginError && <div className="error-message">{loginError}</div>}
            <button className="primary-button login-button" type="submit">Sign in <span>→</span></button>
            <p className="login-note">Secure access powered by JWT authentication.</p>
          </form>
        </div>
      </div>
    )
  }

  const stats = [
    { label: 'Total workflows', value: workflows.length, icon: GitBranch, color: 'blue' },
    { label: 'Executions', value: executions.length, icon: PlayCircle, color: 'purple' },
    { label: 'Open incidents', value: incidents.filter(i => i.status === 'OPEN').length, icon: AlertTriangle, color: 'orange' },
    { label: 'Resolved incidents', value: incidents.filter(i => i.status === 'RESOLVED' || i.status === 'CLOSED').length, icon: CheckCircle2, color: 'green' },
  ]

  const navItems = [
    { name: 'Dashboard', icon: LayoutDashboard },
    { name: 'Workflows', icon: GitBranch },
    { name: 'Executions', icon: PlayCircle },
    { name: 'Incidents', icon: AlertTriangle },
  ]

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><span className="brand-icon"><Activity /></span> WorkFlow<span>X</span></div>
        <div className="workspace-label">WORKSPACE</div>
        <nav>
          {navItems.map(item => (
            <button key={item.name}
              className={`nav-item ${activePage === item.name ? 'active' : ''}`}
              onClick={() => setActivePage(item.name)}>
              <item.icon size={18} /> {item.name}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="tenant-box"><Building2 size={18} /><div><small>Organisation ID</small><strong>{user?.tenantId || tenantId}</strong></div></div>
          <button className="logout-button" onClick={logout}><LogOut size={17} /> Sign out</button>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div><span className="topbar-small">WORKSPACE /</span><strong>{activePage}</strong></div>
          <div className="topbar-right">
            <span className="online-dot"></span><span className="online-text">Connected</span>
            <div className="avatar">{(user?.email || email || 'U')[0].toUpperCase()}</div>
            <span className="user-email">{user?.email || email}</span>
          </div>
        </header>

        <div className="page-content">
          {notice && <div className="notice">{notice}<button onClick={() => setNotice('')}><X size={15} /></button></div>}

          {activePage === 'Dashboard' && <>
            <div className="page-heading">
              <div><span className="eyebrow">OVERVIEW</span><h1>Dashboard</h1><p>Here's what's happening in your workspace.</p></div>
              <button className="secondary-button" onClick={loadData}><RefreshCw size={16} /> Refresh</button>
            </div>
            <div className="stats-grid">
              {stats.map(stat => <div className="stat-card" key={stat.label}>
                <div className={`stat-icon ${stat.color}`}><stat.icon size={20} /></div>
                <span>{stat.label}</span><strong>{stat.value}</strong>
              </div>)}
            </div>
            <div className="section-heading"><div><h2>Recent workflows</h2><p>Your organisation's workflow definitions</p></div><button className="text-button" onClick={() => setActivePage('Workflows')}>View all →</button></div>
            <WorkflowList workflows={workflows.slice(0, 4)} onRun={startExecution} />
            <div className="section-heading"><div><h2>Recent incidents</h2><p>Issues that need attention</p></div><button className="text-button" onClick={() => setActivePage('Incidents')}>View all →</button></div>
            <IncidentList incidents={incidents.slice(0, 4)} onUpdate={updateIncident} />
          </>}

          {activePage === 'Workflows' && <>
            <div className="page-heading"><div><span className="eyebrow">AUTOMATION</span><h1>Workflows</h1><p>Create and manage your organisation's workflows.</p></div><button className="primary-button" onClick={() => setShowWorkflowForm(true)}><Plus size={17} /> New workflow</button></div>
            <WorkflowList workflows={workflows} onRun={startExecution} />
          </>}

          {activePage === 'Executions' && <>
           <div className="data-card">
  {executions.length === 0 ? (
    <EmptyState
      title="No executions yet"
      detail="Start a workflow to see its execution history."
    />
  ) : (
    <table>
      <thead>
        <tr>
          <th>Execution</th>
          <th>Workflow</th>
          <th>Status</th>
          <th>Started</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        {executions.map(e => (
          <tr key={e.executionId}>
            <td>#{e.executionId}</td>
            <td>{e.workflowName || `Workflow #${e.workflowId}`}</td>
            <td><Status value={e.status} /></td>
            <td>{new Date(e.startedAt).toLocaleString()}</td>
            <td>
              {e.status === 'RUNNING' ? (
                <div className="execution-actions">
                  <button
                    className="small-action"
                    onClick={() => updateExecution(e.executionId, 'COMPLETED')}
                  >
                    <CheckCircle2 size={15} /> Complete
                  </button>

                  <button
                    className="small-action"
                    onClick={() => updateExecution(e.executionId, 'FAILED')}
                  >
                    <X size={15} /> Fail
                  </button>
                </div>
              ) : (
                <span className="muted">No actions</span>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )}
</div>
          </>}

          {activePage === 'Incidents' && <>
            <div className="page-heading"><div><span className="eyebrow">ISSUE MANAGEMENT</span><h1>Incidents</h1><p>Report, monitor and resolve operational issues.</p></div><button className="primary-button" onClick={() => setShowIncidentForm(true)}><Plus size={17} /> Report incident</button></div>
            <IncidentList incidents={incidents} onUpdate={updateIncident} />
          </>}
          {loading && <div className="loading-line"><RefreshCw size={15} /> Refreshing workspace data…</div>}
          <footer>WorkFlowX <span>·</span> Workflow Management Platform</footer>
        </div>
      </main>

      {showWorkflowForm && <Modal title="Create a workflow" onClose={() => setShowWorkflowForm(false)}>
        <form onSubmit={createWorkflow}>
          <label>Workflow name</label><input value={workflowName} onChange={e => setWorkflowName(e.target.value)} placeholder="e.g. Employee onboarding" required maxLength="150" />
          <label>Description</label><textarea value={workflowDescription} onChange={e => setWorkflowDescription(e.target.value)} placeholder="What does this workflow do?" maxLength="1000" />
          <button className="primary-button modal-submit">Create workflow</button>
        </form>
      </Modal>}

      {showIncidentForm && <Modal title="Report an incident" onClose={() => setShowIncidentForm(false)}>
        <form onSubmit={createIncident}>
          <label>Incident title</label><input value={incidentTitle} onChange={e => setIncidentTitle(e.target.value)} placeholder="Describe the issue briefly" required maxLength="150" />
          <label>Description</label><textarea value={incidentDescription} onChange={e => setIncidentDescription(e.target.value)} placeholder="Provide more details" maxLength="1000" />
          <label>Priority</label><select value={incidentPriority} onChange={e => setIncidentPriority(e.target.value)}><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>CRITICAL</option></select>
          <button className="primary-button modal-submit">Submit incident</button>
        </form>
      </Modal>}
    </div>
  )
}

function WorkflowList({ workflows, onRun }) {
  if (!workflows.length) return <div className="data-card"><EmptyState title="No workflows found" detail="Create your first workflow to get started." /></div>
  return <div className="data-card"><table><thead><tr><th>Workflow</th><th>Description</th><th>Status</th><th>Action</th></tr></thead>
    <tbody>{workflows.map(w => <tr key={w.id}><td><strong>{w.name}</strong><small className="table-sub">ID #{w.id}</small></td><td>{w.description || '—'}</td><td><Status value={w.status} /></td><td><button className="small-action" onClick={() => onRun(w.id)}><PlayCircle size={15} /> Run</button></td></tr>)}</tbody></table></div>
}

function IncidentList({ incidents, onUpdate }) {
  if (!incidents.length) return <div className="data-card"><EmptyState title="No incidents reported" detail="You're all clear. New incidents will appear here." /></div>
  return <div className="data-card"><table><thead><tr><th>Incident</th><th>Priority</th><th>Status</th><th>Created</th><th>Update</th></tr></thead>
    <tbody>{incidents.map(i => <tr key={i.id}><td><strong>{i.title}</strong><small className="table-sub">#{i.id}</small></td><td><Status value={i.priority} /></td><td><Status value={i.status} /></td><td>{i.createdAt ? new Date(i.createdAt).toLocaleDateString() : '—'}</td><td><select className="status-select" value={i.status} onChange={e => onUpdate(i.id, e.target.value)}><option>OPEN</option><option>IN_PROGRESS</option><option>RESOLVED</option><option>CLOSED</option></select></td></tr>)}</tbody></table></div>
}

function Status({ value }) {
  return <span className={`status-badge ${(value || '').toLowerCase().replace('_', '-')}`}>{value?.replace('_', ' ') || 'UNKNOWN'}</span>
}

function EmptyState({ title, detail }) {
  return <div className="empty-state"><div className="empty-icon"><Clock3 /></div><strong>{title}</strong><p>{detail}</p></div>
}

function Modal({ title, onClose, children }) {
  return <div className="modal-backdrop" onClick={onClose}><div className="modal" onClick={e => e.stopPropagation()}><div className="modal-heading"><h2>{title}</h2><button onClick={onClose}><X /></button></div>{children}</div></div>
}

export default App
