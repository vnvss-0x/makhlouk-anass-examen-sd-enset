import { useState } from 'react'
import { api } from '../api'
import { afterProjection, useLoad } from '../useLoad'

const EMPTY = { beneficiaryId: '', sourceRib: '', amount: '', description: '', type: 'NORMAL' }
const BASE = '/transfer-service'

export default function Transfers() {
  const [transfers, reload, error] = useLoad(`${BASE}/queries/transfers`)
  const [beneficiaries] = useLoad('/beneficiary-service/queries/beneficiaries')
  const [form, setForm] = useState(EMPTY)
  const [msg, setMsg] = useState('')
  const [events, setEvents] = useState(null)

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })
  const fail = (err) => setMsg(err.message)
  const name = (id) => { const b = beneficiaries.find((x) => x.id === id); return b ? `${b.nom} ${b.prenom ?? ''}` : id }

  const submit = (e) => {
    e.preventDefault()
    api(`${BASE}/commands/transfers`, { method: 'POST', body: { ...form, amount: Number(form.amount) } })
      .then(() => { setForm(EMPTY); setMsg(''); afterProjection(reload) }).catch(fail)
  }
  const changeStatus = (id, status) =>
    api(`${BASE}/commands/transfers/${id}/status`, { method: 'PUT', body: { status } }).then(() => { setMsg(''); afterProjection(reload) }).catch(fail)
  const showEvents = (id) => api(`${BASE}/commands/transfers/${id}/events`).then(setEvents).catch(fail)

  return (
    <section>
      <h2>Virements</h2>
      <form onSubmit={submit}>
        <select value={form.beneficiaryId} required onChange={set('beneficiaryId')}>
          <option value="">-- Bénéficiaire --</option>
          {beneficiaries.map((b) => <option key={b.id} value={b.id}>{b.nom} {b.prenom}</option>)}
        </select>
        <input placeholder="RIB du compte débité" value={form.sourceRib} required size={28} onChange={set('sourceRib')} />
        <input placeholder="Montant (DH, > 100)" type="number" step="0.01" value={form.amount} required onChange={set('amount')} />
        <input placeholder="Description" value={form.description} onChange={set('description')} />
        <select value={form.type} onChange={set('type')}>
          <option value="NORMAL">Normal</option>
          <option value="INSTANTANE">Instantané</option>
        </select>
        <button>Envoyer</button>
      </form>
      {(msg || error) && <p className="error">{msg || error}</p>}
      <table>
        <thead><tr><th>Date</th><th>Bénéficiaire</th><th>RIB débité</th><th>Montant</th><th>Description</th><th>Type</th><th>État</th><th></th></tr></thead>
        <tbody>
          {transfers.map((t) => (
            <tr key={t.id}>
              <td>{t.date}</td><td>{name(t.beneficiaryId)}</td><td>{t.sourceRib}</td><td>{t.amount} DH</td>
              <td>{t.description}</td><td>{t.type}</td><td><span className={`status ${t.status}`}>{t.status}</span></td>
              <td>
                {t.status === 'PENDING' && ['EXECUTED', 'REJECTED', 'CANCELED'].map((s) => (
                  <button key={s} onClick={() => changeStatus(t.id, s)}>{s}</button>
                ))}
                <button onClick={() => showEvents(t.id)}>Événements</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {events && (
        <>
          <h3>Event Store (Axon Server) <button onClick={() => setEvents(null)}>Fermer</button></h3>
          <pre>{JSON.stringify(events, null, 2)}</pre>
        </>
      )}
    </section>
  )
}
