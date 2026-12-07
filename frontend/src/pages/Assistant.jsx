import { useState } from 'react'
import { api } from '../api'

export default function Assistant() {
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [conversationId, setConversationId] = useState(null)
  const [busy, setBusy] = useState(false)

  const send = (e) => {
    e.preventDefault()
    const message = input.trim()
    if (!message) return
    setMessages((m) => [...m, { from: 'Vous', text: message }])
    setInput('')
    setBusy(true)
    api('/chat-bot-service/chat', { method: 'POST', body: { conversationId, message } })
      .then((r) => { setConversationId(r.conversationId); setMessages((m) => [...m, { from: 'Assistant', text: r.answer }]) })
      .catch((err) => setMessages((m) => [...m, { from: 'Erreur', text: err.message }]))
      .finally(() => setBusy(false))
  }

  return (
    <section>
      <h2>Assistant conversationnel (MCP)</h2>
      <div className="chat">
        {messages.length === 0 && <p className="hint">Ex. : « Quels sont mes virements en attente ? », « Liste mes bénéficiaires personnes morales »</p>}
        {messages.map((m, i) => (
          <p key={i} className={m.from === 'Vous' ? 'me' : m.from === 'Erreur' ? 'error' : 'bot'}><strong>{m.from} :</strong> {m.text}</p>
        ))}
        {busy && <p className="hint">L'assistant réfléchit…</p>}
      </div>
      <form onSubmit={send}>
        <input style={{ flex: 1 }} placeholder="Votre question" value={input} onChange={(e) => setInput(e.target.value)} disabled={busy} />
        <button disabled={busy}>Envoyer</button>
      </form>
    </section>
  )
}
