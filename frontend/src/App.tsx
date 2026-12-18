import { useEffect, useRef, useState } from 'react'
import type { FormEvent, KeyboardEvent } from 'react'
import { apiFetch } from './api'

type AuthStatus = { authenticated: boolean; email?: string; name?: string }
type EmailAccount = { id: string; provider: string; emailAddress: string; connectedAt: string }
type EmailStatus = { connected: boolean; accounts?: EmailAccount[] }
type ChatMessage = { id: number; role: 'user' | 'assistant'; content: string }
type Trip = { id: string; name: string; primaryDestination: string; startDate: string | null; endDate: string | null }
type Briefing = { content: string; status: string; briefingDate: string }
type BriefingSection = { title: string; content: string }

const briefingSectionTitles = ['WEATHER', 'FLIGHT STATUS', 'NEARBY PLACES', 'DIRECTIONS', 'RESERVATIONS']
function getBriefingSections(content: string): { overview: string; sections: BriefingSection[] } {
  const lines = content.split('\\n')
  const overview: string[] = []
  const sections: BriefingSection[] = []
  let current: BriefingSection | null = null
  for (const line of lines) {
    const title = line.trim()
    if (briefingSectionTitles.includes(title)) {
      current = { title, content: '' }
      sections.push(current)
    } else if (current) current.content += (current.content ? '\\n' : '') + line
    else overview.push(line)
  }
  return { overview: overview.join('\\n').trim(), sections }
}

const suggestions = ['What upcoming trips can you find in my email?', 'Look for my flight and hotel confirmations.', 'Help me prepare for my next trip.']

export default function App() {
  const [auth, setAuth] = useState<AuthStatus | null>(null)
  const [authError, setAuthError] = useState('')
  const [emailStatus, setEmailStatus] = useState<EmailStatus>({ connected: false })
  const [emailError, setEmailError] = useState('')
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [trips, setTrips] = useState<Trip[]>([])
  const [briefing, setBriefing] = useState<Briefing | null>(null)
  const [briefingBusy, setBriefingBusy] = useState(false)
  const [briefingError, setBriefingError] = useState('')
  const [draft, setDraft] = useState('')
  const [busy, setBusy] = useState(false)
  const [chatError, setChatError] = useState('')
  const nextId = useRef(1)
  const bottomRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    fetch('/api/auth/me')
      .then(r => r.ok ? r.json() : Promise.reject(new Error('Could not check sign-in status. Is the backend running?')))
      .then((data: AuthStatus) => {
        setAuth(data)
        if (data.authenticated) {
          void loadDailyBriefing()
          fetch('/api/integrations/email/status')
          .then(r => r.ok ? r.json() : { connected: false, accounts: [] })
          .then((status: EmailStatus) => setEmailStatus(status))
          .catch(() => setEmailStatus({ connected: false, accounts: [] }))
        }
      })
      .catch(e => { setAuthError(e instanceof Error ? e.message : 'Could not check sign-in status'); setAuth({ authenticated: false }) })

    const result = new URLSearchParams(window.location.search).get('email')
    if (result === 'connected') window.history.replaceState({}, document.title, window.location.pathname)
    else if (result === 'error') {
      setEmailError('Google authorization was cancelled or could not be completed. Try connecting Gmail again.')
      window.history.replaceState({}, document.title, window.location.pathname)
    }
  }, [])

  useEffect(() => bottomRef.current?.scrollIntoView({ behavior: 'smooth' }), [messages, busy])

  async function loadDailyBriefing() {
    setBriefingError('')
    try {
      const response = await fetch('/api/trips')
      if (!response.ok) throw new Error('Could not discover your trips yet.')
      const data: Trip[] = await response.json()
      setTrips(data)
      const today = new Date().toISOString().slice(0, 10)
      const relevant = data.filter(t => (!t.endDate || t.endDate >= today))
        .sort((a, b) => Number(!!b.startDate && b.startDate <= today) - Number(!!a.startDate && a.startDate <= today)
          || (a.startDate ?? '9999').localeCompare(b.startDate ?? '9999'))
      if (!relevant.length) { setBriefing(null); return }
      const latest = await fetch(`/api/trips/${relevant[0].id}/briefings/latest`)
      const latestBody = await latest.text()
      setBriefing(latest.ok && latestBody.trim() ? JSON.parse(latestBody) as Briefing : null)
    } catch (e) {
      setBriefingError(e instanceof Error ? e.message : 'Could not load your daily briefing.')
    }
  }

  async function refreshBriefing() {
    const today = new Date().toISOString().slice(0, 10)
    const trip = trips.filter(t => !t.endDate || t.endDate >= today)
      .sort((a, b) => Number(!!b.startDate && b.startDate <= today) - Number(!!a.startDate && a.startDate <= today)
        || (a.startDate ?? '9999').localeCompare(b.startDate ?? '9999'))[0]
    if (!trip) { setBriefingError('No upcoming or active trip was found in your saved trips. Ask the assistant to search your Gmail for bookings.'); return }
    setBriefingBusy(true); setBriefingError('')
    try {
      const response = await apiFetch(`/api/trips/${trip.id}/briefings/generate`, { method: 'POST' })
      if (!response.ok) throw new Error('Could not generate the briefing.')
      setBriefing(await response.json())
    } catch (e) { setBriefingError(e instanceof Error ? e.message : 'Could not generate the briefing.') }
    finally { setBriefingBusy(false) }
  }

  async function connectEmail() {
    setEmailError('')
    try {
      const response = await fetch('/api/integrations/email/google/authorize')
      const payload = await response.json()
      if (!response.ok || !payload.authorizationUrl) throw new Error(payload.error ?? 'Could not start Google authorization. Check the backend OAuth configuration.')
      window.location.assign(payload.authorizationUrl)
    } catch (e) { setEmailError(e instanceof Error ? e.message : 'Could not connect Gmail') }
  }

  async function logout() {
    await apiFetch('/logout', { method: 'POST' })
    window.location.assign('/')
  }

  async function sendMessage(event?: FormEvent) {
    event?.preventDefault()
    const prompt = draft.trim()
    if (!prompt || busy) return
    const prior = messages.slice(-10)
    const current: ChatMessage = { id: nextId.current++, role: 'user', content: prompt }
    setMessages(items => [...items, current])
    setDraft('')
    setChatError('')
    setBusy(true)
    const conversation = [...prior, current].map(m => `${m.role === 'user' ? 'User' : 'Assistant'}: ${m.content}`).join('\n\n')
    try {
      const response = await apiFetch('/api/assistant/chat', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: conversation })
      })
      const payload = await response.json().catch(() => ({}))
      if (!response.ok) throw new Error(payload.error ?? (response.status === 503
        ? 'The AI model is not configured yet. Connect a model provider such as Ollama to enable responses.'
        : 'The assistant could not process that request. Please try again.'))
      setMessages(items => [...items, { id: nextId.current++, role: 'assistant', content: payload.message || 'I could not generate a response. Please try again.' }])
    } catch (e) { setChatError(e instanceof Error ? e.message : 'Could not reach the assistant') }
    finally { setBusy(false) }
  }

  function handleKeyDown(event: KeyboardEvent<HTMLTextAreaElement>) {
    if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); void sendMessage() }
  }

  if (auth === null) return <main className="shell"><section className="loading-panel">Loading Travel Companion…</section></main>
  if (!auth.authenticated) return <main className="shell auth-shell">
    <header className="topbar"><div className="brand"><div className="logo">✈</div><div><h1>Travel Companion</h1><p>Your personal travel assistant</p></div></div></header>
    <section className="signin-panel"><div className="assistant-mark">✦</div><p className="eyebrow">YOUR TRAVEL ASSISTANT</p>
      <h2>Where would you like to go?</h2><p>Sign in to ask questions about your trips, find travel confirmations in Gmail, and get help preparing for your next journey.</p>
      {authError && <div className="error" role="alert">{authError}</div>}
      <button onClick={() => window.location.assign('/oauth2/authorization/google')}>Continue with Google</button>
      <small>Your Google password is handled by Google. Trip Companion never sees it.</small>
    </section>
  </main>

  return <main className="app-shell">
    <header className="topbar">
      <div className="brand"><div className="logo">✈</div><div><h1>Travel Companion</h1><p>Your personal travel assistant</p></div></div>
      <div className="account-actions"><span className="local-pill"><i />{auth.name ?? auth.email}</span>
        <button className={emailStatus.connected ? 'gmail-button connected-button' : 'gmail-button'} onClick={connectEmail}>
          {emailStatus.connected ? `Gmail · ${emailStatus.accounts?.length ?? 0} connected` : 'Connect Gmail'}
        </button>
        <button className="signout-button" onClick={logout}>Sign out</button>
      </div>
    </header>

    <section className="briefing-panel" aria-label="Daily travel briefing">
      <div className="briefing-heading"><div><p className="eyebrow">PROACTIVE GUIDANCE</p><h2>Your daily travel briefing</h2></div>
        <button className="briefing-refresh" onClick={refreshBriefing} disabled={briefingBusy || trips.length === 0}>{briefingBusy ? 'Refreshing…' : 'Refresh briefing'}</button>
      </div>
      {briefing ? <><p className="briefing-date">Latest briefing · {briefing.briefingDate}</p>
        {(() => { const parsed = getBriefingSections(briefing.content); return <>
          {parsed.overview && <p className="briefing-overview">{parsed.overview}</p>}
          <div className="briefing-cards">{parsed.sections.map(section => <article key={section.title} className={`briefing-card ${section.title === 'WEATHER' ? 'weather-card' : ''}`}>
            <h3>{section.title === 'WEATHER' ? 'Weather' : section.title === 'FLIGHT STATUS' ? 'Flight status' : section.title === 'NEARBY PLACES' ? 'Nearby places' : section.title === 'DIRECTIONS' ? 'Directions' : 'Reservations'}</h3>
            <p>{section.content.trim() || 'No information available yet.'}</p>
          </article>)}</div>
        </> })()}</>
        : <div className="briefing-empty"><strong>{trips.length ? 'No briefing yet for your next trip.' : 'Your travel picture is coming together.'}</strong>
          <p>{trips.length ? 'Refresh to generate a briefing for your active or next upcoming saved trip.' : 'Connect Gmail, then ask the assistant to find your bookings. As trip discovery evolves, this space will surface what needs your attention today.'}</p>
        </div>}
      {briefingError && <div className="error" role="alert">{briefingError}</div>}
    </section>

    <section className="chat-layout">
      <div className="chat-heading"><div className="assistant-mark">✦</div><div>
        <p className="eyebrow">TRAVEL COMPANION</p><h2>How can I help with your travels?</h2>
        <p>Ask me to find bookings, understand your itinerary, or help you prepare for a trip.</p>
      </div></div>

      <section className="chat-panel" aria-label="Conversation with Travel Companion">
        <div className="message-list" aria-live="polite">
          {messages.length === 0 ? <div className="welcome-state"><div className="welcome-icon">✈</div>
            <h3>Let's plan your next journey.</h3>
            <p>I can look through the travel emails in your connected Gmail account and help you make sense of your plans.</p>
            <div className="suggestions">{suggestions.map(s => <button key={s} className="suggestion" onClick={() => setDraft(s)}>{s}<span>↗</span></button>)}</div>
          </div> : messages.map(message => <article key={message.id} className={`message-row ${message.role}`}>
            <div className="message-avatar">{message.role === 'assistant' ? '✦' : (auth.name?.[0] ?? 'Y').toUpperCase()}</div>
            <div className="message-bubble"><span className="message-author">{message.role === 'assistant' ? 'Travel Companion' : 'You'}</span><p>{message.content}</p></div>
          </article>)}
          {busy && <div className="message-row assistant"><div className="message-avatar">✦</div><div className="message-bubble"><span className="message-author">Travel Companion</span><p className="thinking"><i /> Thinking through your request…</p></div></div>}
          <div ref={bottomRef} />
        </div>
        {chatError && <div className="error chat-error" role="alert">{chatError}</div>}
        <form className="composer" onSubmit={sendMessage}>
          <textarea value={draft} onChange={e => setDraft(e.target.value)} onKeyDown={handleKeyDown}
            placeholder="Ask anything about your upcoming travel…" rows={2} aria-label="Your message" />
          <div className="composer-footer"><span>Enter to send · Shift + Enter for a new line</span>
            <button type="submit" disabled={!draft.trim() || busy} aria-label="Send message">{busy ? '…' : '↑'}</button></div>
        </form>
      </section>
      <div className="chat-footnote"><span>{emailStatus.connected
        ? `Gmail connected: ${emailStatus.accounts?.map(a => a.emailAddress).join(', ')}`
        : 'Connect Gmail to let your assistant search your travel confirmations.'}</span>
        {emailError && <span className="inline-error">{emailError}</span>}
      </div>
    </section>
    <footer>Travel Companion · Your travel information stays private to your account</footer>
  </main>
}
