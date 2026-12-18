import { useEffect, useRef, useState } from 'react'
import type { FormEvent, KeyboardEvent } from 'react'
import { apiFetch } from './api'

type AuthStatus = { authenticated: boolean; email?: string; name?: string }
type EmailAccount = { id: string; provider: string; emailAddress: string; connectedAt: string }
type EmailStatus = { connected: boolean; accounts?: EmailAccount[] }
type ChatMessage = { id: number; role: 'user' | 'assistant'; content: string }

const suggestions = ['What upcoming trips can you find in my email?', 'Look for my flight and hotel confirmations.', 'Help me prepare for my next trip.']

export default function App() {
  const [auth, setAuth] = useState<AuthStatus | null>(null)
  const [authError, setAuthError] = useState('')
  const [emailStatus, setEmailStatus] = useState<EmailStatus>({ connected: false })
  const [emailError, setEmailError] = useState('')
  const [messages, setMessages] = useState<ChatMessage[]>([])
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
        if (data.authenticated) fetch('/api/integrations/email/status')
          .then(r => r.ok ? r.json() : { connected: false, accounts: [] })
          .then((status: EmailStatus) => setEmailStatus(status))
          .catch(() => setEmailStatus({ connected: false, accounts: [] }))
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
