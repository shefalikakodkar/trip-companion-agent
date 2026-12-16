import { useEffect, useState } from 'react'

type Trip = {
  id: string
  name: string
  primaryDestination: string
  startDate: string | null
  endDate: string | null
}
type Briefing = { content: string; status: string; briefingDate: string }
type EmailAccount = { id: string; provider: string; emailAddress: string; connectedAt: string }
type EmailStatus = { connected: boolean; accounts?: EmailAccount[] }
type AuthStatus = { authenticated: boolean; email?: string; name?: string }
type EmailMessage = { providerMessageId: string; subject: string; sender: string; receivedAt: string | null; snippet: string }

function formatTripDates(trip: Trip): string {
  if (trip.startDate && trip.endDate) return `${trip.startDate} – ${trip.endDate}`
  if (trip.startDate) return `From ${trip.startDate}`
  if (trip.endDate) return `Until ${trip.endDate}`
  return 'Dates not set'
}

export default function App() {
  const [auth, setAuth] = useState<AuthStatus | null>(null)
  const [authError, setAuthError] = useState('')
  const [trips, setTrips] = useState<Trip[]>([])
  const [selected, setSelected] = useState('')
  const [briefing, setBriefing] = useState<Briefing | null>(null)
  const [error, setError] = useState('')
  const [name, setName] = useState('San Francisco trip')
  const [destination, setDestination] = useState('San Francisco')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [busy, setBusy] = useState(false)
  const [emailStatus, setEmailStatus] = useState<EmailStatus>({ connected: false })
  const [emailMessages, setEmailMessages] = useState<EmailMessage[]>([])
  const [emailBusy, setEmailBusy] = useState(false)
  const [emailError, setEmailError] = useState('')

  async function loadTrips() {
    try {
      const response = await fetch('/api/trips')
      if (!response.ok) throw new Error('Backend did not respond. Is Spring Boot running?')
      const data: Trip[] = await response.json()
      setTrips(data)
      if (!selected && data.length) setSelected(data[0].id)
      setError('')
    } catch (e) { setError(e instanceof Error ? e.message : 'Could not load trips') }
  }

  useEffect(() => {
    void fetch('/api/auth/csrf').catch(() => undefined)
    fetch('/api/auth/me')
      .then(r => r.ok ? r.json() : Promise.reject(new Error('Could not check sign-in status. Is the backend running?')))
      .then((data: AuthStatus) => {
        setAuth(data)
        if (data.authenticated) {
          void loadTrips()
          fetch('/api/integrations/email/status')
            .then(r => r.ok ? r.json() : { connected: false, accounts: [] })
            .then((status: EmailStatus) => setEmailStatus(status))
            .catch(() => setEmailStatus({ connected: false, accounts: [] }))
        }
      })
      .catch(e => {
        setAuthError(e instanceof Error ? e.message : 'Could not check sign-in status')
        setAuth({ authenticated: false })
      })
    const emailResult = new URLSearchParams(window.location.search).get('email')
    if (emailResult === 'connected') window.history.replaceState({}, document.title, window.location.pathname)
    else if (emailResult === 'error') {
      setEmailError('Google authorization was cancelled or could not be completed. Try connecting Gmail again.')
      window.history.replaceState({}, document.title, window.location.pathname)
    }
  }, [])
  useEffect(() => {
    if (!selected) { setBriefing(null); return }
    fetch(`/api/trips/${selected}/briefings/latest`)
      .then(r => r.ok ? r.json() : null)
      .then((data: Briefing | null) => setBriefing(data))
      .catch(() => setBriefing(null))
  }, [selected])

  async function createTrip(e: React.FormEvent) {
    e.preventDefault()
    setError('')
    if (startDate && endDate && endDate < startDate) {
      setError('Trip end date must be on or after its start date.')
      return
    }
    setBusy(true)
    try {
      const response = await fetch('/api/trips', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          name,
          primaryDestination: destination,
          startDate: startDate || null,
          endDate: endDate || null
        })
      })
      if (!response.ok) {
        const payload = await response.json().catch(() => null)
        throw new Error(payload?.error ?? payload?.detail ?? 'Could not create trip. Check the trip details and try again.')
      }
      const trip: Trip = await response.json()
      await loadTrips()
      setSelected(trip.id)
    } catch (e) { setError(e instanceof Error ? e.message : 'Could not create trip') }
    finally { setBusy(false) }
  }

  async function logout() {
    const token = document.cookie.split('; ').find(value => value.startsWith('XSRF-TOKEN='))?.split('=').slice(1).join('=')
    await fetch('/logout', { method: 'POST', headers: token ? { 'X-XSRF-TOKEN': decodeURIComponent(token) } : {} })
    window.location.assign('/')
  }

  async function connectEmail() {
    setEmailError('')
    try {
      const response = await fetch('/api/integrations/email/google/authorize')
      const payload = await response.json()
      if (!response.ok || !payload.authorizationUrl) {
        throw new Error(payload.error ?? 'Could not start Google authorization. Check the backend OAuth configuration.')
      }
      window.location.assign(payload.authorizationUrl)
    } catch (e) {
      setEmailError(e instanceof Error ? e.message : 'Could not connect email account')
    }
  }

  async function findTripEmails() {
    if (!selected) return
    setEmailBusy(true)
    setEmailError('')
    try {
      const response = await fetch(`/api/integrations/email/messages?tripId=${encodeURIComponent(selected)}`)
      const payload = await response.json()
      if (!response.ok) throw new Error(payload.error ?? 'Could not search email messages')
      setEmailMessages(payload as EmailMessage[])
    } catch (e) {
      setEmailError(e instanceof Error ? e.message : 'Could not search Gmail messages')
    } finally {
      setEmailBusy(false)
    }
  }

  async function generateBriefing() {
    if (!selected) return
    setBusy(true)
    try {
      const response = await fetch(`/api/trips/${selected}/briefings/generate`, { method: 'POST' })
      if (!response.ok) throw new Error('Could not generate briefing')
      setBriefing(await response.json())
    } catch (e) { setError(e instanceof Error ? e.message : 'Could not generate briefing') }
    finally { setBusy(false) }
  }

  const trip = trips.find(t => t.id === selected)

  if (auth === null) return <main className="shell"><section className="panel"><h2>Loading Travel Companion…</h2><p>Checking your sign-in status.</p></section></main>
  if (!auth.authenticated) return <main className="shell">
    <header className="topbar"><div className="brand"><div className="logo">✈</div><div><h1>Travel Companion</h1><p>Your household travel assistant</p></div></div></header>
    <section className="hero"><div><p className="eyebrow">WELCOME</p><h2>Your trips, all in one place.</h2><p className="muted">Sign in securely with Google to create trips and connect one or more Gmail accounts.</p></div><div className="hero-icon">⌁</div></section>
    <section className="panel create-form"><h3>Get started</h3><p>Google sign-in creates your private Travel Companion profile. You can separately authorize Gmail read-only access and connect additional Google mailboxes later.</p>
      {authError && <div className="error" role="alert">{authError}</div>}
      <button onClick={() => window.location.assign('/oauth2/authorization/google')}>Continue with Google</button>
      <p className="muted">Your Google password is handled by Google. Trip Companion never sees it.</p>
    </section>
  </main>

  return <main className="shell">
    <header className="topbar">
      <div className="brand"><div className="logo">✈</div><div><h1>Travel Companion</h1><p>Your household travel assistant</p></div></div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}><span className="local-pill"><i /> {auth.name ?? auth.email}</span><button className="secondary" onClick={logout}>Sign out</button></div>
    </header>

    <section className="hero">
      <div>
        <p className="eyebrow">UPCOMING TRIP</p>
        <h2>{trip?.primaryDestination ?? 'Your next adventure'}</h2>
        <p className="muted">{trip ? `${trip.name} · ${formatTripDates(trip)}` : 'Create your first trip to get started.'}</p>
      </div>
      <div className="hero-icon">⌁</div>
    </section>

    {error && <div className="error" role="alert">{error}</div>}

    <section className="stats">
      <article className="stat"><span>Trips</span><strong>{trips.length}</strong></article>
      <article className="stat"><span>Reservations</span><strong>—</strong><small>Next milestone</small></article>
      <article className="stat"><span>Gmail accounts</span><strong>{emailStatus.accounts?.length ?? 0}</strong><small>Connected to your profile</small></article>
      <article className="stat"><span>Trip alerts</span><strong>—</strong><small>Monitoring not enabled</small></article>
    </section>

    <div className="columns">
      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">YOUR TRIPS</p><h3>Trip workspace</h3></div></div>
        {trips.length > 0 && <select value={selected} onChange={e => setSelected(e.target.value)} aria-label="Select a trip">{trips.map(t => <option key={t.id} value={t.id}>{t.name}</option>)}</select>}
        <form onSubmit={createTrip} className="create-form">
          <h4>Create a trip</h4>
          <label>Trip name<input value={name} onChange={e => setName(e.target.value)} required /></label>
          <label>Primary destination<input value={destination} onChange={e => setDestination(e.target.value)} required /></label>
          <label>Start date<input type="date" value={startDate} onChange={e => setStartDate(e.target.value)} /></label>
          <label>End date<input type="date" value={endDate} min={startDate || undefined} onChange={e => setEndDate(e.target.value)} /></label>
          <button disabled={busy}>Create trip</button>
        </form>
      </section>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">YOUR ASSISTANT</p><h3>Daily briefing</h3></div><span className="tag">Prototype</span></div>
        {briefing ? <pre className="briefing">{briefing.content}</pre> : <div className="empty"><div className="empty-icon">☼</div><h4>Your daily plan will appear here</h4><p>Once reservations and live data are connected, the agent will summarize what's next, weather, travel time, and reminders.</p></div>}
        <button className="secondary" disabled={!selected || busy} onClick={generateBriefing}>Generate sample briefing</button>
      </section>
    </div>

    <section className="panel integrations">
      <div className="panel-heading"><div><p className="eyebrow">INTEGRATIONS</p><h3>Connect your travel data</h3></div></div>
      <div className="integration-grid">
        <div className="integration">
          <b>✉</b>
          <div><strong>Gmail</strong><p>{emailStatus.connected ? emailStatus.accounts?.map(account => account.emailAddress).join(', ') : 'Read-only access to reservation emails'}</p></div>
          <span className={emailStatus.connected ? 'connected' : 'pending'}>{emailStatus.connected ? (emailStatus.accounts?.length ?? 0) + ' connected' : 'Not connected'}</span>
        </div>
        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginTop: 14 }}>
          <button onClick={connectEmail}>{emailStatus.connected ? 'Connect another Gmail account' : 'Connect Gmail'}</button>
          {emailStatus.connected && <button className="secondary" onClick={findTripEmails} disabled={!selected || emailBusy}>{emailBusy ? 'Searching email…' : 'Find trip emails across connected accounts'}</button>}
        </div>
        {emailError && <div className="error" role="alert" style={{ marginTop: 12 }}>{emailError}</div>}
        {emailMessages.length > 0 && <div style={{ marginTop: 18 }}>
          <h4>Travel-related emails ({emailMessages.length})</h4>
          {emailMessages.map(message => <article key={message.providerMessageId} style={{ padding: '12px 0', borderTop: '1px solid #e5e7eb' }}>
            <strong>{message.subject || '(No subject)'}</strong>
            <p style={{ margin: '4px 0', fontSize: 13 }}>{message.sender}{message.receivedAt ? ` · ${new Date(message.receivedAt).toLocaleString()}` : ''}</p>
            <p style={{ margin: 0, fontSize: 13, opacity: 0.75 }}>{message.snippet}</p>
          </article>)}
        </div>}
        <div className="integration"><b>☁</b><div><strong>Weather</strong><p>Forecasts for each destination</p></div><span className="pending">Not connected</span></div>
        <div className="integration"><b>⌖</b><div><strong>Maps & Places</strong><p>Routes and nearby recommendations</p></div><span className="pending">Not connected</span></div>
        <div className="integration"><b>✈</b><div><strong>Flight status</strong><p>Schedule and disruption updates</p></div><span className="pending">Not connected</span></div>
      </div>
    </section>
    <footer>Travel Companion · Built for your household · Local data stays on this machine for now</footer>
  </main>
}
